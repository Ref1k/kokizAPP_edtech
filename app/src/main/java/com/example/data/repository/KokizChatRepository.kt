package com.example.data.repository

import android.util.Log
import com.example.data.model.ChatMessage
import com.example.data.model.ChatRole
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.timeout
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.milliseconds

private const val CHAT_TAG = "KokizChatRepository"
private const val CHUNK_IDLE_TIMEOUT_MS = 20_000L
private const val STREAM_TOTAL_TIMEOUT_MS = 50_000L
private const val UNARY_FALLBACK_TIMEOUT_MS = 25_000L

/**
 * Multi-turn streaming Gemini chatbot powered by Firebase AI Logic.
 * - Uses ultra-fast gemini-3.5-flash-lite across all three pedagogical personas
 *   (Sokratik Koç, Hızlı Kontrol, Türev & Fizik Uzmanı) with role-specific system
 *   instructions, temperatures, and output token caps for sub-2s responsiveness.
 * - Normalizes history to strictly alternating (user -> model) turns.
 * - Streams directly via generateContentStream on Dispatchers.IO with automatic unary
 *   fallback if SSE streaming stalls before emitting content.
 * - Preserves partial streamed content if a later chunk times out.
 * - Privacy invariant: NEVER accepts or sends student name, email, or UID.
 */
class KokizChatRepository {

    private fun buildModel(role: ChatRole): GenerativeModel = Firebase.ai.generativeModel(
        modelName = role.modelName,
        generationConfig = generationConfig {
            temperature = if (role == ChatRole.FAST_CHECK) 0.3f else 0.55f
            maxOutputTokens = when (role) {
                ChatRole.FAST_CHECK -> 512
                ChatRole.SOCRATIC_COACH -> 800
                ChatRole.STEM_SPECIALIST -> 950
            }
        },
        systemInstruction = content {
            text(role.systemPrompt)
        }
    )

    private val socraticModel by lazy { buildModel(ChatRole.SOCRATIC_COACH) }
    private val fastModel by lazy { buildModel(ChatRole.FAST_CHECK) }
    private val stemModel by lazy { buildModel(ChatRole.STEM_SPECIALIST) }

    private fun modelFor(role: ChatRole): GenerativeModel = when (role) {
        ChatRole.SOCRATIC_COACH -> socraticModel
        ChatRole.FAST_CHECK -> fastModel
        ChatRole.STEM_SPECIALIST -> stemModel
    }

    /**
     * Builds strictly valid Gemini multi-turn history:
     * - Drops synthetic UI welcome messages, blank text, streaming placeholders, and error bubbles.
     * - Ensures history begins with a "user" turn and alternates user -> model cleanly.
     * - Drops any trailing unpaired "user" turn because the new userPrompt is sent next.
     */
    internal fun buildValidHistory(rawHistory: List<ChatMessage>): List<Content> {
        val cleaned = rawHistory.filter { msg ->
            !msg.id.startsWith("welcome_") &&
                !msg.isError &&
                !msg.isStreaming &&
                msg.text.isNotBlank()
        }

        val alternating = mutableListOf<ChatMessage>()
        for (msg in cleaned) {
            if (alternating.isEmpty()) {
                // Gemini history must start with a user turn
                if (msg.isFromUser) {
                    alternating.add(msg)
                }
            } else {
                val prev = alternating.last()
                if (prev.isFromUser != msg.isFromUser) {
                    alternating.add(msg)
                } else if (msg.isFromUser) {
                    // Replace consecutive unanswered user message with the newer one
                    alternating[alternating.lastIndex] = msg
                }
            }
        }

        // Must end with a model response before we send the next user message
        if (alternating.isNotEmpty() && alternating.last().isFromUser) {
            alternating.removeAt(alternating.lastIndex)
        }

        // Keep at most 12 messages (6 complete user/model pairs) for low latency
        val bounded = if (alternating.size > 12) {
            alternating.takeLast(12).let { slice ->
                if (slice.firstOrNull()?.isFromUser == true) slice else slice.drop(1)
            }
        } else {
            alternating
        }

        return bounded.map { msg ->
            content(role = if (msg.isFromUser) "user" else "model") {
                text(msg.text)
            }
        }
    }

    private fun buildOfflineCoachReply(role: ChatRole, prompt: String): String {
        val snippet = prompt.take(90)
        return when (role) {
            ChatRole.FAST_CHECK -> """
                Şu an yerel demo modundayız; "$snippet" başlığı için hızlı kontrol adımları:
                1. Sorunun kökünde verilen birim, tanım kümesi ve kısıtları tek satırda sabitle.
                2. Sonucu bulduktan sonra uç değerlerden biriyle (örneğin 0 veya 1) yerine koyup doğrula.
                3. Çeldiricilerin hangi varsayımı kullandığını bir cümleyle karşılaştır.
            """.trimIndent()

            ChatRole.STEM_SPECIALIST -> """
                Yerel analiz modunda "$snippet" konusu için temel kontrol çerçevesi:
                1. Değişkenler arasındaki ilişkiyi (doğrusal, orantısal veya türev/değişim hızı) netleştir.
                2. İşaret ve yön varsayımını her adımda ayrı kontrol et; çoğu kavram yanılgısı burada gizlenir.
                3. İstersen kökiz Lab içinden aynı konuyu seçerek adım adım kopma analizi de yapabilirsin.
            """.trimIndent()

            ChatRole.SOCRATIC_COACH -> """
                Yerel rehberlik modunda birlikte adım adım gidelim. "$snippet" hakkında şu soruyu yanıtlayarak başla:
                Bu durumun doğru olabilmesi için hangi temel kuralın mutlaka sağlanması gerekir? Kendi cümlenle yazdığında bir sonraki adıma geçelim.
            """.trimIndent()
        }
    }

    /**
     * Streams a multi-turn Gemini response preserving valid conversation history.
     * Emits cumulative text chunks as they arrive, with automatic unary fallback and quiet local demo fallback.
     */
    @OptIn(FlowPreview::class)
    fun streamReply(
        role: ChatRole,
        history: List<ChatMessage>,
        userPrompt: String
    ): Flow<String> = flow {
        val cleanPrompt = userPrompt.trim().take(1200)
        require(cleanPrompt.isNotEmpty()) { "Mesaj boş olamaz." }

        val model = try {
            modelFor(role)
        } catch (e: Exception) {
            Log.w(CHAT_TAG, "Firebase AI chat unavailable (${e.message}); using local demo reply.")
            emit(buildOfflineCoachReply(role, cleanPrompt))
            return@flow
        }
        val firebaseHistory = buildValidHistory(history)
        val requestContents: List<Content> = firebaseHistory + content(role = "user") {
            text(cleanPrompt)
        }

        val accumulated = StringBuilder()
        var needsUnaryFallback = false

        val startMs = System.currentTimeMillis()
        Log.d(
            CHAT_TAG,
            "Starting fast chat stream role=${role.key} model=${role.modelName} historyTurns=${firebaseHistory.size}"
        )

        try {
            withTimeout(STREAM_TOTAL_TIMEOUT_MS) {
                model
                    .generateContentStream(requestContents)
                    .timeout(CHUNK_IDLE_TIMEOUT_MS.milliseconds)
                    .collect { chunk ->
                        val piece = chunk.text.orEmpty()
                        if (piece.isNotEmpty()) {
                            accumulated.append(piece)
                            emit(accumulated.toString())
                        }
                    }
            }
            if (accumulated.isBlank()) {
                needsUnaryFallback = true
                Log.w(CHAT_TAG, "Stream completed with empty text; trying unary fallback.")
            }
        } catch (e: TimeoutCancellationException) {
            if (accumulated.isNotBlank()) {
                Log.w(CHAT_TAG, "Stream timed out after partial text (${accumulated.length} chars); preserving reply.")
                emit(accumulated.toString())
                return@flow
            }
            needsUnaryFallback = true
            Log.w(
                CHAT_TAG,
                "Stream timed out before first token (${System.currentTimeMillis() - startMs}ms); trying unary fallback."
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (accumulated.isNotBlank()) {
                Log.w(CHAT_TAG, "Stream errored after partial text; preserving reply.", e)
                emit(accumulated.toString())
                return@flow
            }
            needsUnaryFallback = true
            Log.w(
                CHAT_TAG,
                "Stream failed (${e.javaClass.simpleName}: ${e.message}); trying unary fallback."
            )
        }

        if (needsUnaryFallback) {
            try {
                val fallbackResponse = withTimeout(UNARY_FALLBACK_TIMEOUT_MS) {
                    model.generateContent(requestContents)
                }
                val fallbackText = fallbackResponse.text.orEmpty().trim()
                if (fallbackText.isNotEmpty()) {
                    Log.d(
                        CHAT_TAG,
                        "Unary fallback succeeded in ${System.currentTimeMillis() - startMs}ms total."
                    )
                    emit(fallbackText)
                } else {
                    emit(buildOfflineCoachReply(role, cleanPrompt))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(CHAT_TAG, "Chat unary fallback unavailable (${e.message}); emitting local demo reply.")
                emit(buildOfflineCoachReply(role, cleanPrompt))
            }
        }
    }.flowOn(Dispatchers.IO)
}
