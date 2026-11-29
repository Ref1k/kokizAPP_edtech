package com.example.data.repository

import android.util.Log
import com.example.data.DemoSeedData
import com.example.data.model.AiDiagnosisResult
import com.example.data.model.Dynamic3DSceneSpec
import com.example.data.model.DynamicLabScenario
import com.example.data.model.EducationLevel
import com.example.data.model.LabMode
import com.example.data.model.OptionDiagnostic
import com.example.data.model.QuestionCard
import com.example.data.model.Scene3DArchetype
import com.example.data.model.Scene3DPrimitive
import com.example.data.model.Scene3DVector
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

    private val labScenarioSchema = Schema.obj(
        properties = mapOf(
            "subject" to Schema.string(description = "Ders adı (ör. Matematik, Fizik, Biyoloji, Tarih, Kimya, İngilizce)"),
            "topic" to Schema.string(description = "Odak konu başlığı"),
            "question" to Schema.string(description = "Kullanıcının girdiği konuya özel net senaryo veya problem metni (en fazla 3 cümle)"),
            "solutionSteps" to Schema.array(
                items = Schema.string(),
                description = "4 ile 5 arası numaralı çözüm adımı (1. ..., 2. ...)"
            ),
            "rootHint" to Schema.string(description = "Bu konudaki yaygın yanılgıyı aydınlatan 1-2 cümlelik kök ipucu"),
            "learningOutcome" to Schema.string(description = "1 cümlelik hedef kazanım")
        )
    )

    private val dynamic3DSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Kısa ve net 3B sahne başlığı"),
            "subtitle" to Schema.string(description = "1 cümlelik sahne açıklaması"),
            "principleFormula" to Schema.string(description = "Kısa fizik/matematik ilkesi veya formülü"),
            "misconceptionNote" to Schema.string(description = "Bu sahnede sık yapılan 1 cümlelik kavram yanılgısı uyarısı"),
            "archetype" to Schema.enumeration(
                values = listOf(
                    "surface_plot",
                    "rigid_forces",
                    "fluid_wind_flow",
                    "tank_volume",
                    "geometric_solids",
                    "orbital_field"
                ),
                description = "Sahneye en uygun 3B görselleştirme arketipi"
            ),
            "flowEnabled" to Schema.boolean(description = "Rüzgar, akışkan veya akım parçacıkları gösterilsin mi"),
            "flowAxis" to Schema.enumeration(
                values = listOf("x", "y", "radial", "none"),
                description = "Akış veya rüzgar yönü"
            ),
            "surfaceFormulaType" to Schema.enumeration(
                values = listOf("cubic", "paraboloid", "wave", "saddle"),
                description = "surface_plot seçilirse kullanılacak yüzey tipi"
            ),
            "sliderLabel" to Schema.string(description = "Etkileşimli sürgü etiketi (en fazla 2 kelime, ör. Hız v, Kuvvet F, Debi Q, Yarıçap r)"),
            "sliderUnit" to Schema.string(description = "Birim (ör. N, m/s, L/s, cm, rad)"),
            "sliderMin" to Schema.double(description = "Sürgü alt sınırı"),
            "sliderMax" to Schema.double(description = "Sürgü üst sınırı"),
            "sliderDefault" to Schema.double(description = "Varsayılan başlangıç değeri"),
            "objects" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "shape" to Schema.enumeration(values = listOf("box", "cylinder", "sphere", "cone")),
                        "x" to Schema.double(description = "-2.2 ile 2.2 arası merkez X"),
                        "y" to Schema.double(description = "-1.2 ile 1.8 arası taban/merkez Y"),
                        "z" to Schema.double(description = "-1.8 ile 1.8 arası merkez Z"),
                        "w" to Schema.double(description = "0.4 ile 2.6 arası genişlik/çap"),
                        "h" to Schema.double(description = "0.4 ile 2.6 arası yükseklik"),
                        "d" to Schema.double(description = "0.4 ile 2.6 arası derinlik"),
                        "colorRole" to Schema.enumeration(values = listOf("violet", "cyan", "amber", "success", "danger", "neutral")),
                        "label" to Schema.string(description = "Kısa nesne etiketi (ör. Kanat, Tank, Kütle m)"),
                        "fillLevel" to Schema.double(description = "0.0 ile 1.0 arası doluluk oranı")
                    )
                ),
                description = "Sahnede çizilecek 1 ile 5 arası 3B nesne"
            ),
            "vectors" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "startX" to Schema.double(),
                        "startY" to Schema.double(),
                        "startZ" to Schema.double(),
                        "dirX" to Schema.double(),
                        "dirY" to Schema.double(),
                        "dirZ" to Schema.double(),
                        "magnitude" to Schema.double(description = "0.5 ile 2.0 arası göreli ok uzunluğu"),
                        "colorRole" to Schema.enumeration(values = listOf("violet", "cyan", "amber", "success", "danger")),
                        "label" to Schema.string(description = "Kısa vektör etiketi (ör. F, N, G, v, Q)")
                    )
                ),
                description = "0 ile 6 arası 3B vektör oku"
            )
        )
    )

    private val akisQuestionsSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "subject" to Schema.string(description = "Ders adı"),
                        "topic" to Schema.string(description = "Alt konu başlığı"),
                        "difficulty" to Schema.string(description = "Kısa seviye etiketi"),
                        "question" to Schema.string(description = "Net, anlaşılır Türkçe soru kökü"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Tam olarak 4 kısa seçenek"
                        ),
                        "answer" to Schema.integer(description = "Doğru seçeneğin 0..3 arası indeksi"),
                        "rootHint" to Schema.string(description = "1-2 cümlelik kök ipucu"),
                        "learningOutcome" to Schema.string(description = "1 cümlelik hedef kazanım"),
                        "wrongMisconceptionName" to Schema.string(description = "Bu soruda sık yapılan kök yanılgı adı (en fazla 6 kelime)"),
                        "wrongBriefExplanation" to Schema.string(description = "Yanlış seçeneğin neden hatalı olduğunu anlatan 1-2 cümle")
                    )
                ),
                description = "İstenen sayıda 4 şıklı kavram sorusu"
            )
        )
    )

    private val labScenarioModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FAST_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = labScenarioSchema
                temperature = 0.45f
                maxOutputTokens = 1000
            }
        )
    }

    private val dynamic3DModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FAST_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = dynamic3DSchema
                temperature = 0.45f
                maxOutputTokens = 1600
            }
        )
    }

    private val akisBatchModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FAST_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = akisQuestionsSchema
                temperature = 0.5f
                maxOutputTokens = 3200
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
                goalNote = "Sinaptik ve 3D Lab ile haftalık kavram kazanımlarını test et.",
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

    /**
     * Generates an open-ended, mode-calibrated scenario for kökiz Lab (Beni İkna Et / Nerede Koptun / Düşünce Otopsisi).
     * Privacy invariant: NEVER accepts or transmits student name, surname, email, or school.
     */
    suspend fun generateLabScenario(
        mode: LabMode,
        topicPrompt: String,
        educationLevel: EducationLevel
    ): DynamicLabScenario {
        val cleanTopic = topicPrompt.trim().take(240).ifBlank { "Türev ve Mutlak Maksimum/Minimum" }
        val modeInstructions = when (mode) {
            LabMode.IKNA -> "Mod: BENİ İKNA ET. Öğrencinin kavramsal olarak savunması veya çürütmesi gereken iddialı bir senaryo/soru üret."
            LabMode.KOPMA -> "Mod: NEREDE KOPTUN. Bir problem üret ve çözümünü 4-5 net adıma böl; adımlardan birinde ince bir bilişsel geçiş olsun."
            LabMode.OTOPSI -> "Mod: DÜŞÜNCE OTOPSİSİ. Öğrencinin sık yanlış yaptığı bir problem kur ve hangi adımda yanılgı doğduğunu incelemesine imkan tanı."
        }
        val prompt = buildString {
            appendLine("Sen 'kökiz Lab' dinamik senaryo üreticisisin.")
            appendLine(modeInstructions)
            appendLine("Eğitim kademesi: ${educationLevel.displayLabel}")
            appendLine("Kullanıcının çalışmak istediği konu/senaryo: \"$cleanTopic\"")
            appendLine("Kurallar: Sadece Türkçe yaz, emoji kullanma, kişisel veri isteme.")
        }

        return try {
            val response = withContext(Dispatchers.IO) {
                withTimeout(PRIMARY_AI_TIMEOUT_MS) {
                    labScenarioModel.generateContent(prompt)
                }
            }
            val raw = response.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Boş senaryo yanıtı")
            val json = JSONObject(raw)
            val stepsArr = json.optJSONArray("solutionSteps")
            val steps = buildList {
                if (stepsArr != null) {
                    for (i in 0 until stepsArr.length()) {
                        val s = stepsArr.optString(i).trim()
                        if (s.isNotEmpty()) add(s)
                    }
                }
            }
            DynamicLabScenario(
                id = "lab_dyn_${UUID.randomUUID().toString().take(8)}",
                subject = json.optString("subject").trim().ifBlank { inferSubjectFromPrompt(cleanTopic) },
                topic = json.optString("topic").trim().ifBlank { cleanTopic.take(64) },
                question = json.optString("question").trim().ifBlank {
                    "$cleanTopic konusunda temel varsayım ve sınır koşullarını nasıl doğrulamalıyız?"
                },
                solutionSteps = steps.ifEmpty { defaultLabStepsFor(cleanTopic) },
                rootHint = json.optString("rootHint").trim().ifBlank {
                    "$cleanTopic incelenirken tanım kümesi ve ön koşullar mutlaka baştan kontrol edilmelidir."
                },
                learningOutcome = json.optString("learningOutcome").trim().ifBlank {
                    "$cleanTopic konusunda kavramsal akıl yürütme adımlarını doğru kurar."
                },
                isAiGenerated = true
            )
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                buildLocalLabScenarioFallback(cleanTopic, mode)
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.w(AI_TAG, "Lab scenario generation failed (${e.message}); using local topic fallback.")
            buildLocalLabScenarioFallback(cleanTopic, mode)
        }
    }

    private fun buildLocalLabScenarioFallback(topic: String, mode: LabMode): DynamicLabScenario {
        val matched = DemoSeedData.demoQuestions.firstOrNull {
            it.topic.contains(topic, ignoreCase = true) ||
                it.subject.contains(topic, ignoreCase = true) ||
                topic.contains(it.subject, ignoreCase = true)
        }
        if (matched != null) {
            return DynamicLabScenario(
                id = "lab_fb_${matched.id}",
                subject = matched.subject,
                topic = topic.take(64),
                question = matched.question,
                solutionSteps = matched.solutionSteps,
                rootHint = matched.rootHint,
                learningOutcome = matched.learningOutcome,
                isAiGenerated = false
            )
        }
        val subject = inferSubjectFromPrompt(topic)
        val promptQuestion = when (mode) {
            LabMode.IKNA -> "'$topic' konusunda iki farklı değişken aynı anda değişirken yalnızca tek bir etkene bakarak genel kural çıkarılabilir mi? Savunmanı yaz."
            LabMode.KOPMA -> "'$topic' probleminde verilen koşulları adım adım kurarken hangi geçişte kuralın geçerlilik sınırı değişir?"
            LabMode.OTOPSI -> "'$topic' ile ilgili bir çözümde yüzeysel formül ezberi hangi gizli varsayımı gözden kaçırmaya yol açar?"
        }
        return DynamicLabScenario(
            id = "lab_fb_${UUID.randomUUID().toString().take(8)}",
            subject = subject,
            topic = topic.take(64),
            question = promptQuestion,
            solutionSteps = defaultLabStepsFor(topic),
            rootHint = "'$topic' konusunda ezber formül yerine önce sistemin ön koşullarını ve birim/tanım tutarlılığını kontrol et.",
            learningOutcome = "'$topic' konusunda kavramsal kırılma noktasını tespit edip doğru temelle onarır.",
            isAiGenerated = false
        )
    }

    private fun defaultLabStepsFor(topic: String): List<String> = listOf(
        "1. '$topic' problemindeki bilinenler ve geçerlilik sınırları belirlenir.",
        "2. Temel ilke veya bağıntı yüzeysel kısayol yerine doğrudan tanımından yazılır.",
        "3. Sınır/uç durumlar ve işaret/birim uyumu kontrol edilir.",
        "4. Elde edilen sonuç somut bir karşı örnekle sınanır."
    )

    /**
     * Converts ANY open-ended user description into a structured, rotatable, interactive 3D Lab specification.
     */
    suspend fun generateDynamic3DScene(scenePrompt: String): Dynamic3DSceneSpec {
        val cleanPrompt = scenePrompt.trim().take(280).ifBlank { "Newton serbest cisim kuvvet diyagramı" }
        val prompt = buildString {
            appendLine("Sen 'kökiz 3D Lab' etkileşimli 3 boyutlu sahne mimarısın.")
            appendLine("Kullanıcının 3 boyutlu görmek istediği sahne/konu: \"$cleanPrompt\"")
            appendLine("Görevin: Bu konuyu 3 boyutlu koordinat uzayında (x in [-2.2, 2.2], y in [-1.2, 1.8], z in [-1.8, 1.8]) temel 3D cisimler (box, cylinder, sphere, cone), 3D vektör okları, isteğe bağlı akış/rüzgar parçacıkları veya 3D yüzey grafiği ve 1 canlı parametre sürgüsü ile modellemek.")
            appendLine("Örnek eşleştirmeler:")
            appendLine("- Rüzgar/hava akışı/aerodinamik/kanat -> archetype='fluid_wind_flow', flowEnabled=true, flowAxis='x', nesne + hız/kaldırma vektörleri.")
            appendLine("- Tank/depo dolumu/sıvı basıncı/hacim akışı -> archetype='tank_volume', cylinder veya box ile fillLevel 0.6, giriş/çıkış debi vektörleri, flowEnabled=true.")
            appendLine("- Serbest cisim/kuvvet/eğik düzlem/blok/denge -> archetype='rigid_forces', box cisimler + F, N, G, fs vektörleri.")
            appendLine("- Türev/fonksiyon/yüzey/dalga -> archetype='surface_plot', uygun surfaceFormulaType ('cubic','paraboloid','wave','saddle').")
            appendLine("- Koni/küre/silindir/geometri/prizma -> archetype='geometric_solids', ilgili geometrik cisimler ve boyut vektörleri.")
            appendLine("- Yörünge/gezegen/atom/manyetik alan/sarkaç -> archetype='orbital_field', merkez ve yörünge küreleri + merkezcil/alan vektörleri.")
            appendLine("Kurallar: Sadece Türkçe etiket ve açıklamalar üret, emoji kullanma, kişisel veri isteme.")
        }

        return try {
            val response = withContext(Dispatchers.IO) {
                withTimeout(PRIMARY_AI_TIMEOUT_MS) {
                    dynamic3DModel.generateContent(prompt)
                }
            }
            val raw = response.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("3D sahne yanıtı boş döndü")
            val json = JSONObject(raw)
            val archetype = Scene3DArchetype.fromKey(json.optString("archetype"))

            val objArr = json.optJSONArray("objects")
            val objects = buildList {
                if (objArr != null) {
                    for (i in 0 until objArr.length()) {
                        val o = objArr.optJSONObject(i) ?: continue
                        add(
                            Scene3DPrimitive(
                                shape = o.optString("shape", "box").lowercase(),
                                x = o.optDouble("x", 0.0).toFloat().coerceIn(-2.5f, 2.5f),
                                y = o.optDouble("y", -0.5).toFloat().coerceIn(-1.5f, 2.0f),
                                z = o.optDouble("z", 0.0).toFloat().coerceIn(-2.0f, 2.0f),
                                w = o.optDouble("w", 1.0).toFloat().coerceIn(0.25f, 3.0f),
                                h = o.optDouble("h", 1.0).toFloat().coerceIn(0.25f, 3.0f),
                                d = o.optDouble("d", 1.0).toFloat().coerceIn(0.25f, 3.0f),
                                colorRole = o.optString("colorRole", "violet").lowercase(),
                                label = o.optString("label", "").trim().take(24),
                                fillLevel = o.optDouble("fillLevel", 0.0).toFloat().coerceIn(0f, 1f)
                            )
                        )
                    }
                }
            }

            val vecArr = json.optJSONArray("vectors")
            val vectors = buildList {
                if (vecArr != null) {
                    for (i in 0 until vecArr.length()) {
                        val v = vecArr.optJSONObject(i) ?: continue
                        add(
                            Scene3DVector(
                                startX = v.optDouble("startX", 0.0).toFloat().coerceIn(-3f, 3f),
                                startY = v.optDouble("startY", 0.0).toFloat().coerceIn(-2f, 2.5f),
                                startZ = v.optDouble("startZ", 0.0).toFloat().coerceIn(-2.5f, 2.5f),
                                dirX = v.optDouble("dirX", 1.0).toFloat(),
                                dirY = v.optDouble("dirY", 0.0).toFloat(),
                                dirZ = v.optDouble("dirZ", 0.0).toFloat(),
                                magnitude = v.optDouble("magnitude", 1.2).toFloat().coerceIn(0.4f, 2.4f),
                                colorRole = v.optString("colorRole", "amber").lowercase(),
                                label = v.optString("label", "V").trim().take(18)
                            )
                        )
                    }
                }
            }

            val sMin = json.optDouble("sliderMin", 0.0).toFloat()
            val sMax = json.optDouble("sliderMax", 20.0).toFloat().let { if (it <= sMin) sMin + 10f else it }
            val sDef = json.optDouble("sliderDefault", ((sMin + sMax) * 0.5f).toDouble()).toFloat().coerceIn(sMin, sMax)

            Dynamic3DSceneSpec(
                id = "scene3d_${UUID.randomUUID().toString().take(8)}",
                promptUsed = cleanPrompt,
                title = json.optString("title").trim().ifBlank { cleanPrompt.take(40) },
                subtitle = json.optString("subtitle").trim().ifBlank { "Etkileşimli 3B kavramsal model." },
                principleFormula = json.optString("principleFormula").trim().ifBlank { "Sistem parametrelerini sürgüyle test et." },
                misconceptionNote = json.optString("misconceptionNote").trim().ifBlank { "Vektör yönlerini ve büyüklüklerini 3B döndürerek doğrula." },
                archetype = archetype,
                objects = if (objects.isEmpty() && archetype != Scene3DArchetype.SURFACE_PLOT) {
                    buildLocalDynamic3DScene(cleanPrompt).objects
                } else {
                    objects
                },
                vectors = vectors,
                flowAxis = json.optString("flowAxis", "none").lowercase(),
                flowEnabled = json.optBoolean("flowEnabled", false),
                surfaceFormulaType = json.optString("surfaceFormulaType", "cubic").lowercase(),
                sliderLabel = json.optString("sliderLabel").trim().ifBlank { "Şiddet" }.take(18),
                sliderUnit = json.optString("sliderUnit").trim().take(8),
                sliderMin = sMin,
                sliderMax = sMax,
                sliderDefault = sDef,
                isAiGenerated = true
            )
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                buildLocalDynamic3DScene(cleanPrompt)
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.w(AI_TAG, "Dynamic 3D scene generation failed (${e.message}); using domain fallback.")
            buildLocalDynamic3DScene(cleanPrompt)
        }
    }

    fun buildLocalDynamic3DScene(scenePrompt: String): Dynamic3DSceneSpec {
        val lower = scenePrompt.trim().lowercase()
        return when {
            "türev" in lower || "ekstremum" in lower || "parabol" in lower || "dalga" in lower || "yüzey" in lower || "fonksiyon" in lower -> {
                val formulaType = when {
                    "dalga" in lower -> "wave"
                    "parabol" in lower -> "paraboloid"
                    "eyer" in lower || "saddle" in lower -> "saddle"
                    else -> "cubic"
                }
                Dynamic3DSceneSpec(
                    id = "fb_3d_surface",
                    promptUsed = scenePrompt,
                    title = if (formulaType == "wave") "3D Dalga Yüzeyi ve Eğim" else "Türev 3D Yüzeyi ve Ekstremum",
                    subtitle = "f(x) = x³ - 3x² - 9x + 5  |  [-2, 4] aralığı",
                    principleFormula = "f'(x) = 3x² - 6x - 9  |  Yerel Maks f(-1)=10, Mutlak Maks f(4)=17",
                    misconceptionNote = "Sadece f'(x)=0 noktalarına bakmak uç nokta f(4)=17 değerini kaçırmaya yol açar.",
                    archetype = Scene3DArchetype.SURFACE_PLOT,
                    objects = emptyList(),
                    vectors = emptyList(),
                    flowAxis = "none",
                    flowEnabled = false,
                    surfaceFormulaType = formulaType,
                    sliderLabel = "Teğet x",
                    sliderUnit = "",
                    sliderMin = -2f,
                    sliderMax = 4f,
                    sliderDefault = 1.2f,
                    isAiGenerated = false
                )
            }

            "rüzgar" in lower || "hava" in lower || "akış" in lower || "kanat" in lower || "bernoulli" in lower || "aerodinamik" in lower -> {
                Dynamic3DSceneSpec(
                    id = "fb_3d_wind",
                    promptUsed = scenePrompt,
                    title = "3D Rüzgar ve Kanat Akışı",
                    subtitle = "Hava akışının kanat/engel etrafındaki hız ve basınç farkı",
                    principleFormula = "Bernoulli: P + ½ρv² = sabit  (Üst akış hızlı -> basınç düşük)",
                    misconceptionNote = "Kaldırma kuvveti yalnızca alt yüzey çarpmasından değil üst-alt basınç farkından doğar.",
                    archetype = Scene3DArchetype.FLUID_WIND_FLOW,
                    objects = listOf(
                        Scene3DPrimitive("box", 0f, -0.15f, 0f, 1.9f, 0.34f, 1.6f, "cyan", "Kanat Profili", 0f),
                        Scene3DPrimitive("cylinder", -0.2f, 0.05f, 0f, 0.45f, 0.36f, 1.6f, "violet", "Hücum Kenarı", 0f)
                    ),
                    vectors = listOf(
                        Scene3DVector(-2.2f, 0.35f, 0f, 1f, 0f, 0f, 1.5f, "cyan", "v_akış"),
                        Scene3DVector(0f, 0.1f, 0f, 0f, 1f, 0f, 1.4f, "success", "F_kaldırma"),
                        Scene3DVector(0f, -0.2f, 0f, 0f, -1f, 0f, 0.8f, "amber", "G_ağırlık")
                    ),
                    flowAxis = "x",
                    flowEnabled = true,
                    sliderLabel = "Rüzgar v",
                    sliderUnit = "m/s",
                    sliderMin = 2f,
                    sliderMax = 30f,
                    sliderDefault = 14f,
                    isAiGenerated = false
                )
            }

            "dolum" in lower || "depo" in lower || "tank" in lower || "hacim" in lower || "sıvı" in lower || "basınç" in lower || "su" in lower -> {
                Dynamic3DSceneSpec(
                    id = "fb_3d_tank",
                    promptUsed = scenePrompt,
                    title = "3D Tank Dolum ve Sıvı Dinamiği",
                    subtitle = "Silindirik tankta dolum oranına bağlı hidrostatik basınç artışı",
                    principleFormula = "V = πr²h  •  Hidrostatik Basınç P = h · d · g",
                    misconceptionNote = "Taban basıncı kabın toplam hacmine değil yalnızca sıvı yüksekliği h'ye bağlıdır.",
                    archetype = Scene3DArchetype.TANK_VOLUME,
                    objects = listOf(
                        Scene3DPrimitive("cylinder", 0f, -0.45f, 0f, 1.8f, 2.2f, 1.8f, "cyan", "Silindir Tank", 0.62f),
                        Scene3DPrimitive("box", -1.45f, 1.1f, 0f, 0.9f, 0.25f, 0.28f, "violet", "Giriş Borusu", 0f)
                    ),
                    vectors = listOf(
                        Scene3DVector(-1.55f, 1.15f, 0f, 1f, 0f, 0f, 1.1f, "cyan", "Q_giriş"),
                        Scene3DVector(0f, -0.9f, 0.95f, 0f, 0f, 1f, 1.15f, "amber", "P_taban")
                    ),
                    flowAxis = "y",
                    flowEnabled = true,
                    sliderLabel = "Doluluk",
                    sliderUnit = "%",
                    sliderMin = 10f,
                    sliderMax = 100f,
                    sliderDefault = 62f,
                    isAiGenerated = false
                )
            }

            "yörünge" in lower || "gezegen" in lower || "çekim" in lower || "atom" in lower || "elektrik" in lower || "manyetik" in lower || "sarkaç" in lower -> {
                Dynamic3DSceneSpec(
                    id = "fb_3d_orbital",
                    promptUsed = scenePrompt,
                    title = "3D Merkezcil Alan ve Yörünge",
                    subtitle = "Merkez kütle etrafında dönen cisim ve dik hız-kuvvet vektörleri",
                    principleFormula = "F_merkezcil = m·v² / r  (Hız teğetsel, net kuvvet merkeze dönük)",
                    misconceptionNote = "Dönme hareketinde dışa savuran gerçek bir merkezkaç kuvveti yoktur; net kuvvet merkeze yöneliktir.",
                    archetype = Scene3DArchetype.ORBITAL_FIELD,
                    objects = listOf(
                        Scene3DPrimitive("sphere", 0f, 0.1f, 0f, 1.1f, 1.1f, 1.1f, "amber", "Merkez Odak", 0f),
                        Scene3DPrimitive("sphere", 1.75f, 0.1f, 0f, 0.55f, 0.55f, 0.55f, "cyan", "Uydu Kütle", 0f)
                    ),
                    vectors = listOf(
                        Scene3DVector(1.75f, 0.1f, 0f, -1f, 0f, 0f, 1.2f, "danger", "F_merkezcil"),
                        Scene3DVector(1.75f, 0.1f, 0f, 0f, 0f, 1f, 1.3f, "success", "v_teğetsel")
                    ),
                    flowAxis = "radial",
                    flowEnabled = true,
                    sliderLabel = "Yörünge Hızı",
                    sliderUnit = "km/s",
                    sliderMin = 2f,
                    sliderMax = 20f,
                    sliderDefault = 10f,
                    isAiGenerated = false
                )
            }

            "koni" in lower || "küre" in lower || "silindir" in lower || "prizma" in lower || "geometri" in lower || "piramit" in lower -> {
                Dynamic3DSceneSpec(
                    id = "fb_3d_geo",
                    promptUsed = scenePrompt,
                    title = "3D Katı Cisimler ve Hacim Oranı",
                    subtitle = "Eşit taban ve yükseklikteki silindir, koni ve küre hacim kıyaslaması",
                    principleFormula = "V_silindir = πr²h  •  V_koni = (1/3)πr²h  •  V_küre = (4/3)πr³",
                    misconceptionNote = "Aynı taban ve yükseklikteki koni, silindirin yarısı değil üçte biridir.",
                    archetype = Scene3DArchetype.GEOMETRIC_SOLIDS,
                    objects = listOf(
                        Scene3DPrimitive("cylinder", -1.55f, -0.6f, 0f, 1.0f, 1.6f, 1.0f, "violet", "Silindir", 0f),
                        Scene3DPrimitive("cone", 0f, -0.6f, 0f, 1.0f, 1.6f, 1.0f, "amber", "Koni (1/3)", 0f),
                        Scene3DPrimitive("sphere", 1.55f, 0.2f, 0f, 1.05f, 1.05f, 1.05f, "cyan", "Küre", 0f)
                    ),
                    vectors = listOf(
                        Scene3DVector(0f, -0.6f, 0.65f, 0f, 1f, 0f, 1.45f, "cyan", "h_yükseklik"),
                        Scene3DVector(-1.55f, 1.05f, 0f, 1f, 0f, 0f, 0.65f, "amber", "r_yarıçap")
                    ),
                    flowAxis = "none",
                    flowEnabled = false,
                    sliderLabel = "Ölçek r",
                    sliderUnit = "br",
                    sliderMin = 1f,
                    sliderMax = 5f,
                    sliderDefault = 2.5f,
                    isAiGenerated = false
                )
            }

            else -> {
                Dynamic3DSceneSpec(
                    id = "fb_3d_newton",
                    promptUsed = scenePrompt,
                    title = if (scenePrompt.length > 36) "3D Serbest Cisim ve Kuvvetler" else scenePrompt,
                    subtitle = "m₁ = 2 kg ve m₂ = 4 kg temas blokları  |  Sürtünmesiz yatay düzlem",
                    principleFormula = "F_net = (m₁ + m₂)·a  •  İç Temas T = m₂·a = (2/3)F",
                    misconceptionNote = "Uygulanan F kuvvetinin tamamı ikinci bloğa aktarılmaz; kütle oranıyla paylaşılır.",
                    archetype = Scene3DArchetype.RIGID_FORCES,
                    objects = listOf(
                        Scene3DPrimitive("box", -0.75f, -1.0f, 0f, 1.0f, 1.0f, 1.1f, "violet", "m1 = 2 kg", 0f),
                        Scene3DPrimitive("box", 0.55f, -0.82f, 0f, 1.55f, 1.35f, 1.35f, "cyan", "m2 = 4 kg", 0f)
                    ),
                    vectors = listOf(
                        Scene3DVector(-2.35f, -0.95f, 0f, 1f, 0f, 0f, 1.1f, "amber", "F_itme"),
                        Scene3DVector(-0.22f, -0.65f, 0.78f, 1f, 0f, 0f, 0.8f, "success", "T_12"),
                        Scene3DVector(-0.22f, -1.05f, 0.78f, -1f, 0f, 0f, 0.8f, "danger", "T_21"),
                        Scene3DVector(0.55f, -0.1f, 0f, 0f, 1f, 0f, 0.9f, "cyan", "N_tepki"),
                        Scene3DVector(0.55f, -1.45f, 0f, 0f, -1f, 0f, 0.9f, "violet", "G_ağırlık")
                    ),
                    flowAxis = "none",
                    flowEnabled = false,
                    sliderLabel = "Kuvvet F",
                    sliderUnit = "N",
                    sliderMin = 0f,
                    sliderMax = 36f,
                    sliderDefault = 18f,
                    isAiGenerated = false
                )
            }
        }
    }

    /**
     * Generates continuous Akış batches (count = 5) or a 10-question Hızlı Tarama Denemesi test.
     * Privacy invariant: NEVER sends student name, surname, email, or school.
     */
    suspend fun generateAkisQuestionBatch(
        topicOrSubject: String,
        educationLevel: EducationLevel,
        count: Int,
        batchIndex: Int,
        recentStems: List<String>
    ): Pair<List<QuestionCard>, Boolean> {
        val cleanScope = topicOrSubject.trim().take(220).ifBlank { "Matematik ve Fizik Karışık" }
        val targetCount = count.coerceIn(4, 10)
        val avoidList = recentStems.takeLast(8).joinToString(" | ") { it.take(65) }

        val prompt = buildString {
            appendLine("Sen 'kökiz' kavram yanılgısı teşhis soru yazarısın.")
            appendLine("Görevin: Aşağıdaki konu/kapsam için tam olarak $targetCount adet benzersiz, 4 şıklı kavram sorusu üretmek.")
            appendLine("Eğitim kademesi: ${educationLevel.displayLabel}")
            appendLine("Konu / Kapsam: \"$cleanScope\"")
            appendLine("Tur: ${batchIndex + 1}")
            appendLine("Kurallar:")
            appendLine("- Tamamen Türkçe yaz (sadece İngilizce konusunda İngilizce örnek olabilir).")
            appendLine("- Emoji kesinlikle kullanma.")
            appendLine("- Kişisel ad, soyad, okul veya kimlik bilgisi ekleme.")
            appendLine("- Her soruda tam 4 kısa seçenek ve 0..3 arası doğru cevap indeksi (answer) ver.")
            appendLine("- Çeldiriciler gerçek kavram yanılgılarını ölçecek şekilde tasarlanmalı.")
            if (avoidList.isNotEmpty()) {
                appendLine("Şu soruları tekrar etme: $avoidList")
            }
        }

        return try {
            val response = withContext(Dispatchers.IO) {
                withTimeout(if (targetCount >= 8) 38_000L else PRIMARY_AI_TIMEOUT_MS) {
                    akisBatchModel.generateContent(prompt)
                }
            }
            val raw = response.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Soru paketi boş döndü.")
            val json = JSONObject(raw)
            val arr = json.optJSONArray("questions")
            val existingLower = recentStems.map { it.trim().lowercase() }.toSet()

            val parsed = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val qText = obj.optString("question").trim()
                        if (qText.isBlank() || qText.lowercase() in existingLower) continue
                        val optsArr = obj.optJSONArray("options") ?: continue
                        val opts = buildList {
                            for (j in 0 until optsArr.length()) {
                                val opt = optsArr.optString(j).trim()
                                if (opt.isNotEmpty()) add(opt)
                            }
                        }.take(4)
                        if (opts.size < 4) continue
                        val ansIdx = obj.optInt("answer", 0).coerceIn(0, 3)
                        val subject = obj.optString("subject").trim().ifBlank { inferSubjectFromPrompt(cleanScope) }
                        val topic = obj.optString("topic").trim().ifBlank { cleanScope.take(48) }
                        val wrongName = obj.optString("wrongMisconceptionName").trim()
                            .ifBlank { "$topic Kavram Yanılgısı" }
                        val wrongExp = obj.optString("wrongBriefExplanation").trim()
                            .ifBlank { "Seçilen şık, temel tanım ve sınır koşullarından sapma gösteriyor." }

                        val diagMap = (0..3).filter { it != ansIdx }.associateWith { idx ->
                            OptionDiagnostic(
                                optionIndex = idx,
                                misconceptionName = wrongName,
                                briefExplanation = wrongExp
                            )
                        }

                        add(
                            QuestionCard(
                                id = "akis_ai_${batchIndex}_${i}_${UUID.randomUUID().toString().take(6)}",
                                topic = topic,
                                subject = subject,
                                difficulty = obj.optString("difficulty").trim().ifBlank { "Gemini Teşhis" },
                                question = qText,
                                options = opts,
                                answer = ansIdx,
                                rootHint = obj.optString("rootHint").trim()
                                    .ifBlank { "Sorunun ön koşullarını ve temel tanımını yeniden doğrula." },
                                learningOutcome = obj.optString("learningOutcome").trim()
                                    .ifBlank { "$topic konusunda doğru kavramsal kararı uygular." },
                                optionDiagnostics = diagMap,
                                solutionSteps = listOf(
                                    "1. Konunun temel tanımını ve verilen koşulları kontrol et.",
                                    "2. Çeldiricilerdeki yüzeysel kestirmeleri ele.",
                                    "3. Doğru kavramsal sonuca ulaş."
                                )
                            )
                        )
                    }
                }
            }

            if (parsed.size >= targetCount) {
                parsed.take(targetCount) to false
            } else if (parsed.isNotEmpty()) {
                val pad = buildLocalAkisFallbackQuestions(
                    scope = cleanScope,
                    count = targetCount - parsed.size,
                    batchIndex = batchIndex + 10,
                    existingLower = existingLower + parsed.map { it.question.lowercase() }
                )
                (parsed + pad) to false
            } else {
                buildLocalAkisFallbackQuestions(cleanScope, targetCount, batchIndex, existingLower) to true
            }
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Log.w(AI_TAG, "Akis batch timed out; using local fallback questions.")
                buildLocalAkisFallbackQuestions(
                    cleanScope,
                    targetCount,
                    batchIndex,
                    recentStems.map { it.trim().lowercase() }.toSet()
                ) to true
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.w(AI_TAG, "Akis batch generation failed (${e.message}); using local fallback questions.")
            buildLocalAkisFallbackQuestions(
                cleanScope,
                targetCount,
                batchIndex,
                recentStems.map { it.trim().lowercase() }.toSet()
            ) to true
        }
    }

    fun buildLocalAkisFallbackQuestions(
        scope: String,
        count: Int,
        batchIndex: Int,
        existingLower: Set<String> = emptySet()
    ): List<QuestionCard> {
        val lower = scope.lowercase()
        val matchedSeeds = DemoSeedData.demoQuestions.filter {
            lower in it.topic.lowercase() ||
                lower in it.subject.lowercase() ||
                it.subject.lowercase() in lower ||
                ("türev" in lower && "türev" in it.topic.lowercase()) ||
                ("newton" in lower && "newton" in it.topic.lowercase()) ||
                ("kuvvet" in lower && "newton" in it.topic.lowercase())
        }
        val pool = (matchedSeeds + DemoSeedData.demoQuestions).distinctBy { it.id }
        val sinaptikConverted = buildLocalSinaptikFallbackBatch(
            educationLevel = EducationLevel.LISE,
            department = "",
            selectedAreas = listOf(inferSubjectFromPrompt(scope), "Matematik", "Fizik"),
            batchIndex = batchIndex,
            existingStems = existingLower
        ).mapIndexed { idx, sq ->
            val opts4 = (sq.options + "Yukarıdakilerin hiçbiri geçerli değildir").take(4)
            QuestionCard(
                id = "akis_fb_sin_${batchIndex}_${idx}_${UUID.randomUUID().toString().take(6)}",
                topic = if (scope.isNotBlank()) scope.take(44) else sq.area,
                subject = sq.area,
                difficulty = "Kazanım Kontrolü",
                question = sq.question,
                options = opts4,
                answer = sq.correctIndex.coerceIn(0, 3),
                rootHint = sq.rootHint,
                learningOutcome = sq.learningOutcome,
                optionDiagnostics = (0..3).filter { it != sq.correctIndex }.associateWith { optIdx ->
                    OptionDiagnostic(
                        optionIndex = optIdx,
                        misconceptionName = sq.misconceptionName,
                        briefExplanation = sq.rootHint
                    )
                },
                solutionSteps = listOf(
                    "1. Temel tanımı kontrol et.",
                    "2. Kök ipucunu uygula: ${sq.rootHint}"
                )
            )
        }

        val combined = (pool + sinaptikConverted)
        return List(count) { i ->
            val base = combined[(batchIndex * count + i) % combined.size]
            val uniqueQ = if (base.question.trim().lowercase() in existingLower && i > 0) {
                "${base.question} [Alıştırma ${batchIndex + 1}.${i + 1}]"
            } else {
                base.question
            }
            base.copy(
                id = "akis_fb_${batchIndex}_${i}_${UUID.randomUUID().toString().take(6)}",
                question = uniqueQ
            )
        }
    }

    private fun inferSubjectFromPrompt(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            "türev" in lower || "integral" in lower || "limit" in lower || "logaritma" in lower || "mat" in lower || "geometri" in lower || "koni" in lower -> "Matematik"
            "newton" in lower || "kuvvet" in lower || "fizik" in lower || "rüzgar" in lower || "basınç" in lower || "elektrik" in lower || "optik" in lower -> "Fizik"
            "kimya" in lower || "mol" in lower || "asit" in lower || "denge" in lower -> "Kimya"
            "biyoloji" in lower || "hücre" in lower || "kalıtım" in lower -> "Biyoloji"
            "ingilizce" in lower || "english" in lower || "tense" in lower -> "İngilizce"
            "tarih" in lower || "coğrafya" in lower -> "Sosyal Bilimler"
            "türkçe" in lower || "paragraf" in lower || "edebiyat" in lower -> "Türkçe / Edebiyat"
            else -> "Genel"
        }
    }
}
