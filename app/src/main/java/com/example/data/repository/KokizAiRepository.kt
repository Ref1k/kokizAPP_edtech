package com.example.data.repository

import android.util.Log
import com.example.data.model.AiDiagnosisResult
import com.example.data.model.EducationLevel
import com.example.data.model.LabMode
import com.example.data.model.QuestionCard
import com.example.data.model.SinaptikQuestion
import com.example.data.model.StudyProgramItem
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val AI_TAG = "KokizAiRepository"
private const val FAST_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_AI_TIMEOUT_MS = 28_000L
private const val RETRY_AI_TIMEOUT_MS = 22_000L

/**
 * Anonymized cognitive misconception diagnosis & study program engine powered by Firebase AI Logic.
 * Prioritizes the lowest-latency Gemini model (gemini-3.5-flash-lite) with strict JSON schema output.
 * Privacy invariant: NEVER accepts or transmits student first name, last name, email, school, or UID.
 */
class KokizAiRepository {

    private val diagnosisSchema = Schema.obj(
        properties = mapOf(
            "misconceptionName" to Schema.string(
                description = "Kısa, net ve pedagojik Türkçe kök kavram yanılgısı adı (en fazla 6 kelime, emojisiz)."
            ),
            "cognitiveTrigger" to Schema.string(
                description = "Öğrencinin bu hataya neden düştüğünü açıklayan 2-3 cümlelik Türkçe bilişsel analiz."
            ),
            "counterExample" to Schema.string(
                description = "Kavram yanılgısını sarsan somut, kısa bir Türkçe karşı örnek veya zihin deneyi."
            ),
            "repairSteps" to Schema.array(
                items = Schema.string(),
                description = "Yanılgıyı onarmak için 3 kısa, uygulanabilir Türkçe çalışma adımı."
            ),
            "confidenceNote" to Schema.string(
                description = "Öğrenciyi yargılamadan motive eden, 1 cümlelik pedagojik geri bildirim."
            )
        )
    )

    private val studyProgramSchema = Schema.obj(
        properties = mapOf(
            "slots" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "dayLabel" to Schema.string(description = "Haftanın günü (ör. Pazartesi, Salı, Çarşamba)"),
                        "timeSlot" to Schema.string(description = "Saat aralığı (ör. 19:00 - 19:45)"),
                        "subject" to Schema.string(description = "Ders adı (ör. Matematik, Fizik)"),
                        "topic" to Schema.string(description = "Odak konu başlığı"),
                        "goalNote" to Schema.string(description = "Kısa, somut ve emojisiz çalışma hedefi")
                    )
                ),
                description = "4 ile 5 arası haftalık çalışma bloğu"
            )
        )
    )

    private val sinaptikBatchSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "area" to Schema.string(description = "Sorunun ait olduğu seçili 3 alandan biri"),
                        "question" to Schema.string(description = "Net, anlaşılır, kısa (en fazla 2 cümle) Türkçe soru kökü"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Tam olarak 3 kısa ve net seçenek"
                        ),
                        "correctIndex" to Schema.integer(description = "Doğru seçeneğin 0, 1 veya 2 cinsinden indeksi"),
                        "misconceptionName" to Schema.string(description = "Yanlış cevapta adlandırılacak kısa Türkçe kavram yanılgısı (en fazla 6 kelime)"),
                        "rootHint" to Schema.string(description = "1-2 cümlelik pedagojik kök ipucu"),
                        "learningOutcome" to Schema.string(description = "1 cümlelik hedef kazanım")
                    )
                ),
                description = "Seçilen 3 alana dengeli dağılmış 6 benzersiz soru"
            )
        )
    )

    private val structuredModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FAST_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = diagnosisSchema
                temperature = 0.35f
                maxOutputTokens = 900
            }
        )
    }

    private val studyProgramModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FAST_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = studyProgramSchema
                temperature = 0.4f
                maxOutputTokens = 900
            }
        )
    }

    private val sinaptikBatchModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FAST_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = sinaptikBatchSchema
                temperature = 0.55f
                maxOutputTokens = 1800
            }
        )
    }

    suspend fun diagnoseFlowAnswer(
        question: QuestionCard,
        selectedOptionIndex: Int,
        studentReasoning: String
    ): Result<AiDiagnosisResult> {
        val selectedText = question.options.getOrNull(selectedOptionIndex).orEmpty()
        val correctText = question.options.getOrNull(question.answer).orEmpty()
        val cleanReasoning = studentReasoning.trim().take(500)

        val prompt = buildString {
            appendLine("Sen 'kökiz' bilişsel kavram yanılgısı teşhis uzmanısın.")
            appendLine("Görevin: Aynı yanlış cevabın farklı kavram yanılgılarından doğabileceğini bilerek, öğrencinin kök yanılgısını adlandırmak ve onarmaktır.")
            appendLine("Kurallar:")
            appendLine("- Tamamen Türkçe, açık, yargılayıcı olmayan ve net bir dil kullan.")
            appendLine("- Emoji kesinlikle kullanma.")
            appendLine("- Kişisel isim veya hitap kullanma; analiz tamamen anonimdir.")
            appendLine()
            appendLine("Konu: ${question.topic} (${question.subject})")
            appendLine("Soru: ${question.question}")
            appendLine("Seçilen yanlış seçenek: $selectedText")
            appendLine("Doğru seçenek: $correctText")
            appendLine("Referans kök ipucu: ${question.rootHint}")
            appendLine("Hedef kazanım: ${question.learningOutcome}")
            if (cleanReasoning.isNotEmpty()) {
                appendLine("Öğrencinin kendi akıl yürütmesi: \"$cleanReasoning\"")
            } else {
                appendLine("Öğrenci ek açıklama yazmadı; seçilen çeldiricinin tipik bilişsel köküne odaklan.")
            }
        }

        val remote = executeStructuredDiagnosis(prompt)
        return remote.recoverCatching { err ->
            Log.w(AI_TAG, "Returning safe local diagnosis fallback after remote failure: ${err.message}")
            val diag = question.optionDiagnostics[selectedOptionIndex]
            AiDiagnosisResult(
                misconceptionName = diag?.misconceptionName ?: "Kök Kavram Yanılgısı (Yerel Yedek)",
                cognitiveTrigger = diag?.briefExplanation
                    ?: "Çevrimiçi analiz şu an yanıt veremediği için sorunun yerleşik kavram haritasından güvenli yedek özet gösteriliyor.",
                counterExample = question.rootHint,
                repairSteps = question.solutionSteps.take(3).ifEmpty {
                    listOf(
                        "Sorudaki temel koşulları yeniden kontrol et.",
                        "Kök ipucunu kendi cümlelerinle özetle.",
                        "Benzer bir örnek üzerinde adımları doğrula."
                    )
                },
                confidenceNote = "Çevrimdışı/yerel güvenli yedek gösterildi; bağlantı uygun olduğunda yeniden derin analiz alabilirsin.",
                isLocalFallback = true
            )
        }
    }

    suspend fun analyzeLabSession(
        mode: LabMode,
        question: QuestionCard,
        studentInput: String,
        selectedStepIndex: Int?
    ): Result<AiDiagnosisResult> {
        val cleanInput = studentInput.trim().take(700)
        val selectedStepText = selectedStepIndex?.let { question.solutionSteps.getOrNull(it) }

        val modeDirective = when (mode) {
            LabMode.IKNA -> "Mod: BENİ İKNA ET. Öğrenci kendi kavramsal savunmasını yazdı. Savunmasındaki gizli varsayımı, mantık boşluğunu veya doğru sezgileri Sokratik bir dille analiz et ve varsa kök yanılgıyı adlandır."
            LabMode.KOPMA -> "Mod: NEREDE KOPTUN. Öğrenci çözüm adımlarından birinde koptuğunu belirtti. Tam o kopma noktasındaki eksik ön bilgiyi veya bilişsel köprüyü teşhis edip adım adım onar."
            LabMode.OTOPSI -> "Mod: DÜŞÜNCE OTOPSİSİ. Öğrencinin yanlış çözüm sürecine derin bilişsel otopsi yap; hatayı tetikleyen zihinsel kestirmeyi, somut karşı örneği ve onarım protokolünü çıkar."
        }

        val prompt = buildString {
            appendLine("Sen 'kökiz Lab' bilişsel teşhis motorusun.")
            appendLine(modeDirective)
            appendLine("Kurallar: Sadece Türkçe yanıt ver, emoji kullanma, kişisel isim/kimlik kullanma.")
            appendLine()
            appendLine("Konu: ${question.topic} (${question.subject})")
            appendLine("Soru: ${question.question}")
            appendLine("Kök ipucu: ${question.rootHint}")
            appendLine("Kazanım: ${question.learningOutcome}")
            if (selectedStepText != null) {
                appendLine("Öğrencinin koptuğunu seçtiği çözüm adımı: $selectedStepText")
            }
            if (cleanInput.isNotEmpty()) {
                appendLine("Öğrencinin yazdığı akıl yürütme / savunma: \"$cleanInput\"")
            } else {
                appendLine("Öğrenci ek metin girmedi; seçilen soru ve adım üzerinden tipik kök yanılgı otopsisi üret.")
            }
        }

        val remote = executeStructuredDiagnosis(prompt)
        return remote.recoverCatching { err ->
            Log.w(AI_TAG, "Returning safe local lab fallback after remote failure: ${err.message}")
            AiDiagnosisResult(
                misconceptionName = "${mode.title} • Yerel Güvenli Özet",
                cognitiveTrigger = selectedStepText?.let {
                    "Seçilen kopma adımı ($it) üzerinde temel tanım ve sınır koşullarını doğrulamak gerekiyor."
                } ?: "Çevrimiçi yapay zekâ bağlantısı kurulamadı; bu sorunun temel kök ipucu ve çözüm adımları yerel yedek olarak sunuldu.",
                counterExample = question.rootHint,
                repairSteps = question.solutionSteps.take(3),
                confidenceNote = "Yerel güvenli yedek yanıt gösterildi; istersen canlı yapay zekâ analizini tekrar deneyebilirsin.",
                isLocalFallback = true
            )
        }
    }

    /**
     * Generates an anonymized 4-slot weekly study schedule tailored ONLY to education level,
     * target subjects, active misconception topics, and anonymized user goal.
     */
    suspend fun generateStudyProgram(
        educationLevel: EducationLevel,
        focusSubjects: List<String>,
        activeMisconceptionTopics: List<String>,
        anonymizedGoal: String
    ): Result<Pair<List<StudyProgramItem>, Boolean>> {
        val subjectsText = focusSubjects.ifEmpty { listOf("Matematik", "Fizik") }.joinToString(", ")
        val gapsText = activeMisconceptionTopics.ifEmpty {
            listOf("Türev ve Mutlak Maksimum/Minimum", "Newton'un Hareket Yasaları")
        }.joinToString("; ")
        val goalText = anonymizedGoal.trim().take(240)

        val prompt = buildString {
            appendLine("Sen 'kökiz' çalışma programı planlayıcısısın.")
            appendLine("Kurallar:")
            appendLine("- Tamamen Türkçe, gerçekçi, ferah ve uygulanabilir 4 çalışma bloğu üret.")
            appendLine("- Emoji kullanma, öğrenci adı veya kişisel bilgi ekleme.")
            appendLine("- Her blokta dayLabel, timeSlot, subject, topic ve goalNote net olsun.")
            appendLine()
            appendLine("Eğitim kademesi: ${educationLevel.displayLabel}")
            appendLine("Odak dersler: $subjectsText")
            appendLine("Öncelikli kavram eksikleri: $gapsText")
            if (goalText.isNotEmpty()) {
                appendLine("Öğrencinin haftalık hedefi: $goalText")
            }
        }

        return try {
            val response = withContext(Dispatchers.IO) {
                withTimeout(PRIMARY_AI_TIMEOUT_MS) {
                    studyProgramModel.generateContent(prompt)
                }
            }
            val rawJson = response.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Program yanıtı boş döndü.")

            val json = JSONObject(rawJson)
            val arr = json.optJSONArray("slots")
            val now = System.currentTimeMillis()
            val parsed = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val subject = obj.optString("subject").trim().ifBlank { "Matematik" }
                        val topic = obj.optString("topic").trim().ifBlank { "Kavram Tekrarı" }
                        add(
                            StudyProgramItem(
                                id = "ai_prog_${UUID.randomUUID()}",
                                dayLabel = obj.optString("dayLabel").trim().ifBlank { "Hafta İçi" },
                                timeSlot = obj.optString("timeSlot").trim().ifBlank { "19:30 - 20:15" },
                                subject = subject,
                                topic = topic,
                                goalNote = obj.optString("goalNote").trim().ifBlank { "Kök yanılgı kontrolü ve soru pratiği." },
                                isCompleted = false,
                                source = "ai",
                                createdAt = now + i
                            )
                        )
                    }
                }
            }
            if (parsed.isEmpty()) {
                Result.success(buildSafeLocalProgramFallback(focusSubjects, activeMisconceptionTopics) to true)
            } else {
                Result.success(parsed to false)
            }
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Log.w(AI_TAG, "Study program AI timed out; using safe local schedule fallback.")
                Result.success(buildSafeLocalProgramFallback(focusSubjects, activeMisconceptionTopics) to true)
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.e(AI_TAG, "Study program AI failed; using safe local schedule fallback.", e)
            Result.success(buildSafeLocalProgramFallback(focusSubjects, activeMisconceptionTopics) to true)
        }
    }

    private fun buildSafeLocalProgramFallback(
        focusSubjects: List<String>,
        activeTopics: List<String>
    ): List<StudyProgramItem> {
        val now = System.currentTimeMillis()
        val primarySubject = focusSubjects.firstOrNull() ?: "Matematik"
        val secondarySubject = focusSubjects.getOrNull(1) ?: "Fizik"
        val primaryTopic = activeTopics.firstOrNull() ?: "Türev ve Mutlak Maksimum/Minimum"
        val secondaryTopic = activeTopics.getOrNull(1) ?: "Newton'un Hareket Yasaları"

        return listOf(
            StudyProgramItem(
                id = "ai_prog_${UUID.randomUUID()}",
                dayLabel = "Pazartesi",
                timeSlot = "19:00 - 19:45",
                subject = primarySubject,
                topic = primaryTopic,
                goalNote = "Akış sorularıyla kök yanılgı teşhisi yap ve kök ipuçlarını not al.",
                source = "ai",
                createdAt = now
            ),
            StudyProgramItem(
                id = "ai_prog_${UUID.randomUUID()}",
                dayLabel = "Çarşamba",
                timeSlot = "20:00 - 20:45",
                subject = secondarySubject,
                topic = secondaryTopic,
                goalNote = "kökiz Lab içinde Beni İkna Et moduyla kavramsal savunma pratiği yap.",
                source = "ai",
                createdAt = now + 1
            ),
            StudyProgramItem(
                id = "ai_prog_${UUID.randomUUID()}",
                dayLabel = "Cuma",
                timeSlot = "19:30 - 20:15",
                subject = primarySubject,
                topic = "Eksik Onarım Tekrarı",
                goalNote = "Eksiklerim listendeki aktif yanılgıları onarım aşamasına geçir.",
                source = "ai",
                createdAt = now + 2
            ),
            StudyProgramItem(
                id = "ai_prog_${UUID.randomUUID()}",
                dayLabel = "Pazar",
                timeSlot = "17:00 - 17:40",
                subject = secondarySubject,
                topic = "Haftalık Pekiştirme",
                goalNote = "Sinaptik ve 3D Sahne ile haftalık kavram kazanımlarını test et.",
                source = "ai",
                createdAt = now + 3
            )
        )
    }

    /**
     * Generates an anonymized batch of 6 conceptual questions for the Sinaptik infinite brain-network mode.
     * Privacy invariant: NEVER accepts or sends user first name, last name, email, or school name.
     */
    suspend fun generateSinaptikBatch(
        educationLevel: EducationLevel,
        anonymizedDepartment: String,
        selectedAreas: List<String>,
        batchIndex: Int,
        recentQuestionStems: List<String>
    ): Pair<List<SinaptikQuestion>, Boolean> {
        val cleanAreas = selectedAreas
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(3)
            .ifEmpty {
                if (educationLevel == EducationLevel.LISE) {
                    listOf("İngilizce", "Matematik", "Fizik")
                } else {
                    listOf("Matematik", "Fizik", "İngilizce")
                }
            }

        val cleanDepartment = anonymizedDepartment.trim().take(80)
        val avoidList = recentQuestionStems.takeLast(8).joinToString(" | ") { it.take(70) }

        val prompt = buildString {
            appendLine("Sen 'kökiz' Sinaptik bilişsel beyin ağı oyun motorusun.")
            appendLine("Görevin: Öğrencinin kavram yanılgılarını ölçen, net, 3 şıklı 6 yeni soru üretmek.")
            appendLine("Kesin Kurallar:")
            appendLine("- Tamamen Türkçe yaz (sadece İngilizce alanında İngilizce kelime/cümle örneği verilebilir).")
            appendLine("- Emoji kesinlikle kullanma.")
            appendLine("- Öğrenci adı, soyadı, e-posta veya okul bilgisi asla isteme/ekleme.")
            appendLine("- Her soru için tam olarak 3 seçenek üret ve correctIndex 0, 1 veya 2 olsun.")
            appendLine("- Soruları şu 3 alana dengeli dağıt (her alandan 2 soru): ${cleanAreas.joinToString(", ")}.")
            appendLine("- Tur numarası: ${batchIndex + 1}; zorluğu hafifçe artırarak yeni açılar üret.")
            appendLine()
            if (educationLevel == EducationLevel.LISE) {
                appendLine("Eğitim Kademesi: LİSE")
                appendLine("Müfredat: Türkiye Lise müfredatı düzeyinde, kavram yanılgısını test eden sorular üret.")
            } else {
                appendLine("Eğitim Kademesi: ÜNİVERSİTE")
                if (cleanDepartment.isNotEmpty()) {
                    appendLine("Kayıtlı Bölüm: $cleanDepartment")
                    appendLine("Soruları bu üniversite bölümü ve seçilen derslerin akademik seviyesine uygun hazırla.")
                } else {
                    appendLine("Soruları lisans/üniversite düzeyinde analitik kavram bilgisine uygun hazırla.")
                }
            }
            if (avoidList.isNotEmpty()) {
                appendLine("Daha önce sorulan şu soruları tekrar etme: $avoidList")
            }
        }

        return try {
            val response = withContext(Dispatchers.IO) {
                withTimeout(PRIMARY_AI_TIMEOUT_MS) {
                    sinaptikBatchModel.generateContent(prompt)
                }
            }
            val rawJson = response.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Sinaptik soru yanıtı boş döndü.")

            val json = JSONObject(rawJson)
            val arr = json.optJSONArray("questions")
            val existingLower = recentQuestionStems.map { it.trim().lowercase() }.toSet()
            val parsed = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val qText = obj.optString("question").trim()
                        if (qText.isBlank() || qText.lowercase() in existingLower) continue
                        val optsArr = obj.optJSONArray("options") ?: continue
                        val options = buildList {
                            for (j in 0 until optsArr.length()) {
                                val opt = optsArr.optString(j).trim()
                                if (opt.isNotEmpty()) add(opt)
                            }
                        }.take(3)
                        if (options.size < 3) continue
                        val correctIdx = obj.optInt("correctIndex", 0).coerceIn(0, 2)
                        val rawArea = obj.optString("area").trim()
                        val matchedArea = cleanAreas.firstOrNull {
                            it.equals(rawArea, ignoreCase = true) ||
                                rawArea.contains(it, ignoreCase = true)
                        } ?: cleanAreas[i % cleanAreas.size]

                        add(
                            SinaptikQuestion(
                                id = "sin_${batchIndex}_${UUID.randomUUID().toString().take(8)}",
                                area = matchedArea,
                                educationLevel = educationLevel,
                                question = qText,
                                options = options,
                                correctIndex = correctIdx,
                                misconceptionName = obj.optString("misconceptionName")
                                    .trim()
                                    .ifBlank { "$matchedArea Kavram Yanılgısı" },
                                rootHint = obj.optString("rootHint")
                                    .trim()
                                    .ifBlank { "Temel tanım ve sınır koşullarını yeniden kontrol et." },
                                learningOutcome = obj.optString("learningOutcome")
                                    .trim()
                                    .ifBlank { "$matchedArea alanında kavramsal doğruluğu pekiştirir." },
                                isAiGenerated = true
                            )
                        )
                    }
                }
            }

            if (parsed.size >= 3) {
                parsed to false
            } else {
                buildLocalSinaptikFallbackBatch(
                    educationLevel = educationLevel,
                    department = cleanDepartment,
                    selectedAreas = cleanAreas,
                    batchIndex = batchIndex,
                    existingStems = existingLower
                ) to true
            }
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Log.w(AI_TAG, "Sinaptik batch timed out; using safe curriculum fallback.")
                buildLocalSinaptikFallbackBatch(
                    educationLevel = educationLevel,
                    department = cleanDepartment,
                    selectedAreas = cleanAreas,
                    batchIndex = batchIndex,
                    existingStems = recentQuestionStems.map { it.trim().lowercase() }.toSet()
                ) to true
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.w(AI_TAG, "Sinaptik batch generation failed (${e.message}); using curriculum fallback.")
            buildLocalSinaptikFallbackBatch(
                educationLevel = educationLevel,
                department = cleanDepartment,
                selectedAreas = cleanAreas,
                batchIndex = batchIndex,
                existingStems = recentQuestionStems.map { it.trim().lowercase() }.toSet()
            ) to true
        }
    }

    fun buildLocalSinaptikFallbackBatch(
        educationLevel: EducationLevel,
        department: String,
        selectedAreas: List<String>,
        batchIndex: Int,
        existingStems: Set<String> = emptySet()
    ): List<SinaptikQuestion> {
        val areas = selectedAreas.ifEmpty { listOf("İngilizce", "Matematik", "Fizik") }.take(3)
        val result = mutableListOf<SinaptikQuestion>()
        areas.forEachIndexed { areaIdx, area ->
            val pool = fallbackPoolForArea(educationLevel, department, area)
            for (step in 0 until 2) {
                val pick = pool[(batchIndex * 2 + step + areaIdx) % pool.size]
                val uniqueQuestion = if (pick.question.lowercase() in existingStems) {
                    "${pick.question} (Tur ${batchIndex + 1})"
                } else {
                    pick.question
                }
                result.add(
                    pick.copy(
                        id = "sin_fb_${batchIndex}_${areaIdx}_${step}_${UUID.randomUUID().toString().take(6)}",
                        area = area,
                        educationLevel = educationLevel,
                        question = uniqueQuestion,
                        isAiGenerated = false
                    )
                )
            }
        }
        return result.shuffled()
    }

    private fun fallbackPoolForArea(
        level: EducationLevel,
        department: String,
        area: String
    ): List<SinaptikQuestion> {
        val key = area.lowercase()
        if (level == EducationLevel.LISE) {
            return when {
                "ingilizce" in key || "english" in key -> listOf(
                    SinaptikQuestion(
                        id = "fb_ing_1", area = area, educationLevel = level,
                        question = "'She has lived in Ankara ___ 2021.' cümlesindeki boşluğa hangisi gelir?",
                        options = listOf("for", "since", "during"),
                        correctIndex = 1,
                        misconceptionName = "For ve Since Zaman Ayrımı Yanılgısı",
                        rootHint = "Başlangıç noktası verilen yıllardan önce 'since', süre uzunluğundan önce 'for' kullanılır.",
                        learningOutcome = "Present Perfect zamanda başlangıç noktası ile süre ifadesini ayırır."
                    ),
                    SinaptikQuestion(
                        id = "fb_ing_2", area = area, educationLevel = level,
                        question = "'If I ___ more time tomorrow, I would visit the museum.' hangi yapı doğrudur?",
                        options = listOf("had", "have", "will have"),
                        correctIndex = 0,
                        misconceptionName = "Type 2 Koşul Kipi Zaman Yanılgısı",
                        rootHint = "Gerçek dışı şimdiki/gelecek varsayımlarda (Second Conditional) 'if' yan cümlesinde past simple ('had') kullanılır.",
                        learningOutcome = "Second Conditional cümlelerde varsayım zaman uyumunu doğru kurar."
                    ),
                    SinaptikQuestion(
                        id = "fb_ing_3", area = area, educationLevel = level,
                        question = "'Although it was raining heavily, they ___ the match.' boşluğuna en uygun ifade nedir?",
                        options = listOf("continued", "cancelled because", "despite of"),
                        correctIndex = 0,
                        misconceptionName = "Zıtlık Bağlacı Sonuç Karışıklığı",
                        rootHint = "'Although' zıtlık bildirir; yağmura rağmen maçın devam etmesi beklenir.",
                        learningOutcome = "İngilizce zıtlık bağlaçlarında anlamsal bütünlüğü kurar."
                    ),
                    SinaptikQuestion(
                        id = "fb_ing_4", area = area, educationLevel = level,
                        question = "'He suggested ___ early to avoid traffic.' ifadesinde doğru fiil biçimi hangisidir?",
                        options = listOf("to leave", "leaving", "leave to"),
                        correctIndex = 1,
                        misconceptionName = "Gerund Fiil Kalıbı Genellemesi",
                        rootHint = "'suggest' fiili nesne olarak mastar ('to V1') değil, gerund ('V-ing') alır.",
                        learningOutcome = "Gerund ve infinitive alan fiilleri doğru ayırt eder."
                    )
                )
                "matematik" in key -> listOf(
                    SinaptikQuestion(
                        id = "fb_mat_1", area = area, educationLevel = level,
                        question = "f(x) = x^3 - 3x^2 - 9x + 5 fonksiyonunun [-2, 4] aralığındaki mutlak maksimum değeri kaçtır?",
                        options = listOf("10", "17", "5"),
                        correctIndex = 1,
                        misconceptionName = "Uç Nokta Körlüğü",
                        rootHint = "Kapalı aralıkta sadece f'(x)=0 noktalarına değil, f(-2) ve f(4)=17 uç noktalarına da bakılır.",
                        learningOutcome = "Kapalı aralıkta mutlak ekstremumu uç noktalarla birlikte belirler."
                    ),
                    SinaptikQuestion(
                        id = "fb_mat_2", area = area, educationLevel = level,
                        question = "f(x) = |x - 2| + 3 fonksiyonunun [0, 5] aralığında mutlak minimumu var mıdır?",
                        options = listOf("Sivri uç olduğu için yoktur", "x = 2 noktasında değeri 3'tür", "x = 0 noktasında değeri 5'tir"),
                        correctIndex = 1,
                        misconceptionName = "Türev Yoksa Ekstremum Yoktur Yanılgısı",
                        rootHint = "x = 2 noktasında türev olmasa da fonksiyon sürekli ve en küçük değerini 3 olarak alır.",
                        learningOutcome = "Türevsiz kritik noktalarda ekstremum varlığını değerlendirir."
                    ),
                    SinaptikQuestion(
                        id = "fb_mat_3", area = area, educationLevel = level,
                        question = "Bir pozitif reel sayının kendisi ile karesinin toplamı yerine, x > 0 için log_2(8x) ifadesi hangisine eşittir?",
                        options = listOf("3 + log_2(x)", "3 · log_2(x)", "8 + log_2(x)"),
                        correctIndex = 0,
                        misconceptionName = "Logaritma Çarpım Kuralı Karışıklığı",
                        rootHint = "Çarpımın logaritması, logaritmaların toplamıdır: log_2(8) + log_2(x) = 3 + log_2(x).",
                        learningOutcome = "Logaritmanın çarpım özelliğini doğru uygular."
                    ),
                    SinaptikQuestion(
                        id = "fb_mat_4", area = area, educationLevel = level,
                        question = "f'(c) = 0 koşulunu sağlayan her c noktası yerel ekstremum olmak zorunda mıdır?",
                        options = listOf("Evet, türev sıfırsa kesin ekstremumdur", "Hayır, türev işaret değiştirmelidir", "Yalnızca polinomlarda ekstremumdur"),
                        correctIndex = 1,
                        misconceptionName = "Sıfır Türev Otomatik Ekstremumdur Yanılgısı",
                        rootHint = "Örneğin f(x) = x^3 için f'(0)=0 olsa da f'(x)=3x^2 işaret değiştirmediğinden ekstremum değildir.",
                        learningOutcome = "Ekstremum kararında birinci türevin işaret değişimini kontrol eder."
                    )
                )
                "fizik" in key -> listOf(
                    SinaptikQuestion(
                        id = "fb_fiz_1", area = area, educationLevel = level,
                        question = "Sürtünmesiz yatay yolda 12 m/s sabit hızla kayan 4 kg bloğa etkiyen net kuvvet kaç N'dur?",
                        options = listOf("0 N", "48 N", "12 N"),
                        correctIndex = 0,
                        misconceptionName = "Hareket Varsa Kuvvet Vardır Yanılgısı",
                        rootHint = "Hız sabit olduğunda ivme a = 0'dır; F_net = m · a gereği net kuvvet 0 N olur.",
                        learningOutcome = "Newton'un birinci yasası ile sabit hızlı harekette net kuvveti ilişkilendirir."
                    ),
                    SinaptikQuestion(
                        id = "fb_fiz_2", area = area, educationLevel = level,
                        question = "Masa üzerinde duran kitaba etkiyen ağırlık G ve normal tepki N için hangisi doğrudur?",
                        options = listOf("Etki-tepki kuvvet çiftidir", "Aynı cisme etkiyen denge kuvvetleridir", "Sadece ağırlık kuvveti vardır"),
                        correctIndex = 1,
                        misconceptionName = "Denge Kuvvetini Etki-Tepki Sanma",
                        rootHint = "Etki-tepki kuvvetleri farklı iki cisme etkir; G ve N aynı kitaba etki ettiği için denge kuvvetleridir.",
                        learningOutcome = "Etki-tepki çifti ile aynı cisme etkiyen denge kuvvetlerini ayırt eder."
                    ),
                    SinaptikQuestion(
                        id = "fb_fiz_3", area = area, educationLevel = level,
                        question = "Aynı yatay eksende yan yana duran 2 kg ve 4 kg bloklara F = 18 N itme uygulanırsa aralarındaki temas kuvveti kaç N olur?",
                        options = listOf("18 N", "6 N", "12 N"),
                        correctIndex = 2,
                        misconceptionName = "Kuvvetin Kayıpsız Aktarımı Yanılgısı",
                        rootHint = "Ortak ivme a = 18 / 6 = 3 m/s² olur; arkadaki 4 kg bloğu ivmelendiren temas kuvveti 4 · 3 = 12 N'dur.",
                        learningOutcome = "Temaslı sistemlerde serbest cisim diyagramı ile iç kuvveti hesaplar."
                    ),
                    SinaptikQuestion(
                        id = "fb_fiz_4", area = area, educationLevel = level,
                        question = "Hava direncinin ihmal edildiği ortamda yukarı fırlatılan taşın tam tepe noktasındaki ivmesi nedir?",
                        options = listOf("0 m/s²", "Aşağı yönlü g", "Yukarı yönlü g"),
                        correctIndex = 1,
                        misconceptionName = "Tepe Noktasında İvme Sıfırdır Yanılgısı",
                        rootHint = "Tepe noktasında anlık hız sıfırdır ancak yer çekimi kuvveti kesilmediği için ivme aşağı yönlü g'dir.",
                        learningOutcome = "Anlık hızın sıfır olduğu noktada net kuvvet ve ivmenin varlığını açıklar."
                    )
                )
                "spor" in key -> listOf(
                    SinaptikQuestion(
                        id = "fb_spor_1", area = area, educationLevel = level,
                        question = "Dayanıklılık sporlarında maksimum oksijen tüketim kapasitesini ifade eden ölçüt hangisidir?",
                        options = listOf("VO2 max", "Anaerobik eşik laktatı", "Dinlenik nabız"),
                        correctIndex = 0,
                        misconceptionName = "Aerobik Kapasite Ölçütü Karışıklığı",
                        rootHint = "VO2 max, yoğun egzersiz sırasında vücudun kullanabildiği en yüksek oksijen hacmini gösterir.",
                        learningOutcome = "Aerobik dayanıklılık parametrelerini doğru tanımlar."
                    ),
                    SinaptikQuestion(
                        id = "fb_spor_2", area = area, educationLevel = level,
                        question = "Basketbolda hücum takımının topu kendi yarı sahasından rakip yarı sahaya geçirmesi için tanınan süre kaç saniyedir?",
                        options = listOf("5 saniye", "8 saniye", "14 saniye"),
                        correctIndex = 1,
                        misconceptionName = "Basketbol Yarı Saha Süre Yanılgısı",
                        rootHint = "FIBA kurallarına göre topu ön sahaya geçirme süresi 8 saniye, toplam hücum süresi 24 saniyedir.",
                        learningOutcome = "Temel takım sporlarının resmi oyun süresi kurallarını bilir."
                    ),
                    SinaptikQuestion(
                        id = "fb_spor_3", area = area, educationLevel = level,
                        question = "Kuvvet antrenmanı öncesinde yapılan dinamik ısınmanın temel amacı nedir?",
                        options = listOf("Kas sıcaklığını ve eklem hareket açıklığını artırmak", "Kası tamamen yorarak laktik asit biriktirmek", "Nabzı en alt seviyeye düşürmek"),
                        correctIndex = 0,
                        misconceptionName = "Statik ve Dinamik Isınma Karışıklığı",
                        rootHint = "Dinamik ısınma sinir-kas iletimini hızlandırır ve yaralanma riskini azaltır.",
                        learningOutcome = "Egzersiz öncesi güvenli ısınma prensiplerini uygular."
                    ),
                    SinaptikQuestion(
                        id = "fb_spor_4", area = area, educationLevel = level,
                        question = "Olimpiyat halkalarındaki 5 renkli halka neyi simgeler?",
                        options = listOf("5 temel spor branşını", "Katılan 5 kıtanın birliğini", "İlk 5 olimpiyat şehrini"),
                        correctIndex = 1,
                        misconceptionName = "Olimpik Sembol Anlam Yanılgısı",
                        rootHint = "İç içe geçmiş 5 halka dünyadaki 5 kıtanın spor çatısı altındaki birliğini temsil eder.",
                        learningOutcome = "Olimpizm ve spor kültürünün temel sembollerini yorumlar."
                    )
                )
                else -> listOf(
                    SinaptikQuestion(
                        id = "fb_gk_1", area = area, educationLevel = level,
                        question = "Bir araştırma hipotezinin bilimsel kabul edilebilmesi için temel ölçüt hangisidir?",
                        options = listOf("Yanlışlanabilir ve test edilebilir olması", "Herkes tarafından beğenilmesi", "Hiç değişmeyecek kesin yargı olması"),
                        correctIndex = 0,
                        misconceptionName = "Bilimsel Yöntemde Kesinlik Yanılgısı",
                        rootHint = "Karl Popper'ın da vurguladığı gibi bilimsel önermeler gözlem veya deneyle yanlışlanabilir olmalıdır.",
                        learningOutcome = "Bilimsel bilginin yanlışlanabilirlik ölçütünü kavrar."
                    ),
                    SinaptikQuestion(
                        id = "fb_gk_2", area = area, educationLevel = level,
                        question = "İki olay arasında yüksek korelasyon (birlikte değişim) bulunması ne anlama gelir?",
                        options = listOf("Biri kesinlikle diğerinin nedenidir", "İstatistiksel ilişki vardır, nedensellik şart değildir", "Veriler tamamen rastgeledir"),
                        correctIndex = 1,
                        misconceptionName = "Korelasyonu Nedensellik Sanma",
                        rootHint = "Birlikte artan iki değişken üçüncü bir ortak etkenden kaynaklanıyor olabilir; korelasyon nedenselliği kanıtlamaz.",
                        learningOutcome = "Veri okuryazarlığında korelasyon ile nedensellik ayrımını yapar."
                    ),
                    SinaptikQuestion(
                        id = "fb_gk_3", area = area, educationLevel = level,
                        question = "UNESCO Dünya Mirası Listesi'nde yer alan Göbeklitepe hangi ilimiz sınırlarındadır?",
                        options = listOf("Şanlıurfa", "Mardin", "Gaziantep"),
                        correctIndex = 0,
                        misconceptionName = "Tarihi Alan Coğrafi Eşleştirme Hatası",
                        rootHint = "Neolitik dönemin en eski anıtsal yapılarından Göbeklitepe, Şanlıurfa'nın Örencik köyü yakınındadır.",
                        learningOutcome = "Anadolu kültür mirasının önemli merkezlerini doğru eşleştirir."
                    ),
                    SinaptikQuestion(
                        id = "fb_gk_4", area = area, educationLevel = level,
                        question = "Atmosferdeki hangi gaz oranı yaklaşık %78 ile en yüksek paya sahiptir?",
                        options = listOf("Oksijen", "Karbondioksit", "Azot"),
                        correctIndex = 2,
                        misconceptionName = "Solunan Havada Oksijen Çoğunluktadır Yanılgısı",
                        rootHint = "Dünya atmosferinin yaklaşık %78'i azot (N2), %21'i oksijendir.",
                        learningOutcome = "Dünya atmosferinin temel gaz bileşimini doğru bilir."
                    )
                )
            }
        }

        // Üniversite (Bölüm ve ders odaklı yedek sorular)
        val deptLabel = department.ifBlank { "Lisans Programı" }
        return listOf(
            SinaptikQuestion(
                id = "fb_uni_1", area = area, educationLevel = level,
                question = "$deptLabel kapsamında $area alanında bir model kurarken 'aşırı öğrenme (overfitting)' veya aşırı genelleme hangi hataya yol açar?",
                options = listOf("Eğitim verisinde yüksek, yeni örneklerde düşük doğruluk", "Her iki veri kümesinde de sürekli sıfır hata", "Hesaplama karmaşıklığının sıfırlanması"),
                correctIndex = 0,
                misconceptionName = "Eğitim Başarısını Genelleme Sanma",
                rootHint = "Özel örneklere aşırı uymak genel ilkeyi gizler; yeni durumlarda performans düşer.",
                learningOutcome = "Akademik modellemede ezberleme ile genelleme yeteneğini ayırt eder."
            ),
            SinaptikQuestion(
                id = "fb_uni_2", area = area, educationLevel = level,
                question = "$area çalışırken nedensellik kurmak isteyen bir araştırmacı en güçlü kanıtı hangi tasarımla elde eder?",
                options = listOf("Rastgele kontrollü deney tasarımı", "Tekil anekdot derlemesi", "Yalnızca geçmiş kesitsel korelasyon"),
                correctIndex = 0,
                misconceptionName = "Gözlemsel Veriden Doğrudan Nedensellik Çıkarımı",
                rootHint = "Karıştırıcı değişkenleri dengeleyen rastgele atama, neden-sonuç ilişkisi için en güvenilir yoldur.",
                learningOutcome = "Üniversite düzeyinde araştırma metodolojisi ve iç geçerlilik ilkelerini uygular."
            ),
            SinaptikQuestion(
                id = "fb_uni_3", area = area, educationLevel = level,
                question = "$deptLabel öğrencisinin $area dersindeki bir teorem veya ilkeyi test ederken ilk kontrol etmesi gereken unsur nedir?",
                options = listOf("Varsayım ve sınır koşullarının sağlanıp sağlanmadığı", "Yalnızca son formülün kısa görünmesi", "Önceki sorudaki sayıların aynı olması"),
                correctIndex = 0,
                misconceptionName = "Sınır Koşulu İhmali Yanılgısı",
                rootHint = "Her akademik kural belirli tanım kümesi ve ön koşullar altında geçerlidir.",
                learningOutcome = "Bölüm derslerinde kural uygulamadan önce ön koşulları denetler."
            ),
            SinaptikQuestion(
                id = "fb_uni_4", area = area, educationLevel = level,
                question = "$area alanında birden fazla değişken aynı anda değişiyorken tek bir faktörün etkisini ölçmek için hangi ilke uygulanır?",
                options = listOf("Diğer değişkenleri sabit tutma (ceteris paribus)", "Tüm değişkenleri rastgele artırma", "Sadece uç değerleri silme"),
                correctIndex = 0,
                misconceptionName = "Çok Değişkenli Etkiyi Tek Faktöre Bağlama",
                rootHint = "Kontrol edilmeyen değişkenler sonucu bozar; bir etkiyi izole etmek için diğer koşullar sabit tutulur.",
                learningOutcome = "Analitik problem çözmede değişken izolasyonu yöntemini kullanır."
            )
        )
    }

    private suspend fun executeStructuredDiagnosis(prompt: String): Result<AiDiagnosisResult> {
        return try {
            val response = withContext(Dispatchers.IO) {
                try {
                    withTimeout(PRIMARY_AI_TIMEOUT_MS) {
                        structuredModel.generateContent(prompt)
                    }
                } catch (e: CancellationException) {
                    if (e is TimeoutCancellationException) {
                        Log.w(AI_TAG, "Structured diagnosis timed out; retrying once on flash-lite.")
                        withTimeout(RETRY_AI_TIMEOUT_MS) {
                            structuredModel.generateContent(prompt)
                        }
                    } else {
                        throw e
                    }
                } catch (e: Exception) {
                    Log.w(AI_TAG, "Structured diagnosis failed (${e.message}); retrying once on flash-lite.")
                    withTimeout(RETRY_AI_TIMEOUT_MS) {
                        structuredModel.generateContent(prompt)
                    }
                }
            }
            val rawJson = response.text?.takeIf { it.isNotBlank() }
                ?: return Result.failure(IllegalStateException("Yapay zekâ boş yanıt döndürdü."))

            val json = JSONObject(rawJson)
            val stepsArray = json.optJSONArray("repairSteps")
            val repairSteps = buildList {
                if (stepsArray != null) {
                    for (i in 0 until stepsArray.length()) {
                        val step = stepsArray.optString(i).trim()
                        if (step.isNotEmpty()) add(step)
                    }
                }
            }

            Result.success(
                AiDiagnosisResult(
                    misconceptionName = json.optString("misconceptionName").ifBlank { "Kök Kavram Yanılgısı" },
                    cognitiveTrigger = json.optString("cognitiveTrigger").ifBlank { "Akıl yürütme adımlarında kavramsal genelleme hatası tespit edildi." },
                    counterExample = json.optString("counterExample").ifBlank { "Sınır değerleri ve temel tanımları küçük bir test örneğiyle karşılaştır." },
                    repairSteps = repairSteps.ifEmpty {
                        listOf(
                            "Sorunun koşullarını tek tek listeleyip varsayımları ayır.",
                            "Kök ipucunu kendi cümlelerinle yeniden ifade et.",
                            "Benzer bir soru üzerinde aynı adımı tekrar kontrol et."
                        )
                    },
                    confidenceNote = json.optString("confidenceNote").ifBlank { "Yanılgıyı adlandırmak, kalıcı öğrenmenin en hızlı adımıdır." },
                    isLocalFallback = false
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Firebase AI diagnosis timed out after retry", e)
            Result.failure(Exception("Yapay zekâ analizi zaman aşımına uğradı. Lütfen tekrar dene."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Firebase AI diagnosis failed", e)
            Result.failure(Exception(e.localizedMessage ?: "Yapay zekâ analizi şu an tamamlanamadı."))
        }
    }
}
