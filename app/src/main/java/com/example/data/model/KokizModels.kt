package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class KokizDestination(val routeId: String, val label: String) {
    ANA_MENU("ana_menu", "Ana Menü"),
    DERSLERIM("derslerim", "Derslerim"),
    PROFIL("profil", "Profil"),
    AKIS("akis", "Akış"),
    LAB("kokiz_lab", "kökiz Lab"),
    SAHNE_3D("sahne_3d", "3D Lab"),
    SOHBET("kokiz_sohbet", "kökiz Sohbet"),
    EKSIKLERIM("eksiklerim", "Eksiklerim"),
    FETIH("fetih", "Sinaptik"),
    KUTUPHANE("kutuphane", "Kütüphane"),
    YARDIM_KVKK("yardim_kvkk", "Yardım / KVKK"),
    AYARLAR("ayarlar", "Ayarlar")
}

enum class KokizThemeMode(
    val key: String,
    val label: String,
    val isDark: Boolean
) {
    WARM_LINEN("warm_linen", "Sıcak Keten", false),
    PURE_BLACK("pure_black", "Tam Siyah", true),
    LIGHT("light", "Aydınlık", false);

    fun next(): KokizThemeMode = when (this) {
        WARM_LINEN -> PURE_BLACK
        PURE_BLACK -> LIGHT
        LIGHT -> WARM_LINEN
    }

    companion object {
        fun fromKey(raw: String?): KokizThemeMode =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: PURE_BLACK
    }
}

enum class EducationLevel(val key: String, val displayLabel: String) {
    LISE("lise", "Lise"),
    UNIVERSITE("universite", "Üniversite");

    companion object {
        fun fromKey(raw: String?): EducationLevel =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: LISE
    }
}

enum class StudyIntentMode(val key: String, val title: String, val subtitle: String) {
    DIAGNOSIS(
        key = "diagnosis",
        title = "Kök Yanılgı Teşhisi",
        subtitle = "Seçtiğin derste soru çöz, hatanın kökünü adlandır ve anında onar."
    ),
    LAB(
        key = "lab",
        title = "kökiz Lab Analizi",
        subtitle = "Beni İkna Et, Nerede Koptun veya Düşünce Otopsisi ile derinleş."
    ),
    CHAT(
        key = "chat",
        title = "Serbest Kavram Sohbeti",
        subtitle = "İstediğin ders veya konuyu Sokratik koça ya da hızlı kontrole sor."
    ),
    PROGRAM(
        key = "program",
        title = "Çalışma Programıma Git",
        subtitle = "Profilindeki haftalık çalışma planını gör, düzenle veya güncelle."
    )
}

data class StudyProgramItem(
    val id: String,
    val dayLabel: String,
    val timeSlot: String,
    val subject: String,
    val topic: String,
    val goalNote: String,
    val isCompleted: Boolean = false,
    val source: String = "manual",
    val createdAt: Long = System.currentTimeMillis()
)

data class UserSubject(
    val id: String,
    val name: String,
    val studyHours: Double = 0.0,
    val targetHours: Double = 4.0,
    val colorIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val targetProgress: Float
        get() = if (targetHours > 0.0) {
            (studyHours / targetHours).toFloat().coerceIn(0f, 1f)
        } else {
            0f
        }
}

data class SubjectProgressSummary(
    val subject: String,
    val totalQuestions: Int,
    val solvedQuestions: Int,
    val activeGaps: Int,
    val repairingGaps: Int,
    val repairedGaps: Int,
    val completedProgramSlots: Int,
    val totalProgramSlots: Int
) {
    val totalGaps: Int get() = activeGaps + repairingGaps + repairedGaps
    val masteryPercent: Int
        get() {
            val questionScore = if (totalQuestions > 0) {
                (solvedQuestions.toFloat() / totalQuestions.toFloat())
            } else {
                0.5f
            }
            val gapScore = if (totalGaps > 0) {
                (repairedGaps.toFloat() + repairingGaps * 0.45f) / totalGaps.toFloat()
            } else {
                1f
            }
            val programScore = if (totalProgramSlots > 0) {
                completedProgramSlots.toFloat() / totalProgramSlots.toFloat()
            } else {
                questionScore
            }
            val combined = (questionScore * 0.45f + gapScore * 0.40f + programScore * 0.15f)
            return (combined.coerceIn(0f, 1f) * 100f).toInt()
        }
}

enum class AuthSheetTab {
    REGISTER,
    LOGIN
}

enum class LegalDocumentType(val title: String, val subtitle: String) {
    KVKK_AYDINLATMA(
        title = "KVKK Aydınlatma ve Açık Rıza Metni",
        subtitle = "6698 sayılı Kanun kapsamında kişisel veri işleme ve anonimleştirme esasları"
    ),
    GIZLILIK_POLITIKASI(
        title = "Gizlilik Politikası",
        subtitle = "Veri minimizasyonu, yerel şifreleme ve yapay zekâ veri izolasyonu"
    ),
    KULLANIM_KOSULLARI(
        title = "Kullanım Koşulları",
        subtitle = "Bireysel öğrenme kullanımı, sorumluluk sınırları ve akademik doğrulama"
    ),
    CEREZ_TERCIHLERI(
        title = "Çerez ve Yerel Depolama Tercihleri",
        subtitle = "Zorunlu oturum verileri ile isteğe bağlı analitik tercihlerin yönetimi"
    )
}

enum class GuestTrialFeature(val key: String, val displayName: String) {
    AKIS("akis", "Akış Teşhis Turu"),
    HIZLI_TARAMA("hizli_tarama", "Hızlı Tarama Denemesi"),
    LAB_SENARYO("lab_senaryo", "kökiz Lab • Özel Senaryo"),
    LAB_IKNA("lab_ikna", "kökiz Lab • Beni İkna Et"),
    LAB_KOPMA("lab_kopma", "kökiz Lab • Nerede Koptun"),
    LAB_OTOPSI("lab_otopsi", "kökiz Lab • Düşünce Otopsisi"),
    FETIH("fetih", "Sinaptik"),
    SOHBET("sohbet", "kökiz Sohbet"),
    SAHNE_3D("sahne_3d", "3D Lab Keşfi");

    companion object {
        fun forLabMode(mode: LabMode): GuestTrialFeature = when (mode) {
            LabMode.IKNA -> LAB_IKNA
            LabMode.KOPMA -> LAB_KOPMA
            LabMode.OTOPSI -> LAB_OTOPSI
        }
    }
}

enum class ChatRole(
    val key: String,
    val title: String,
    val badge: String,
    val modelName: String,
    val systemPrompt: String
) {
    SOCRATIC_COACH(
        key = "socratic",
        title = "Sokratik Koç",
        badge = "Gemini 3.5 Flash-Lite",
        modelName = "gemini-3.5-flash-lite",
        systemPrompt = "Sen 'kökiz' öğrenme uygulamasının Sokratik bilişsel koçusun. Öğrencinin yanıtının ardındaki kavram yanılgısını teşhis et, adlandır ve doğrudan cevabı ezberletmek yerine 1-2 yönlendirici soru ve somut bir karşı örnekle onar. Tamamen Türkçe konuş, emoji kullanma, öğrenci adı veya kimlik bilgisi isteme."
    ),
    FAST_CHECK(
        key = "fast",
        title = "Hızlı Kontrol",
        badge = "Gemini 3.5 Flash-Lite",
        modelName = "gemini-3.5-flash-lite",
        systemPrompt = "Sen 'kökiz' hızlı kavram kontrol asistanısın. Öğrencinin sorduğu Matematik, Fizik veya diğer ders kavramlarındaki sık yapılan yanılgıları en fazla 4 kısa cümleyle, net ve hızlı biçimde açıkla. Tamamen Türkçe konuş, emoji kullanma, kişisel veri isteme."
    ),
    STEM_SPECIALIST(
        key = "stem",
        title = "Türev & Fizik Uzmanı",
        badge = "Gemini 3.5 Flash-Lite",
        modelName = "gemini-3.5-flash-lite",
        systemPrompt = "Sen 'kökiz' Türev, Mutlak Ekstremum ve Newton'un Hareket Yasaları uzmanısın. Matematiksel ve fiziksel akıl yürütmeleri adım adım açıkla, her açıklamada olası kök kavram yanılgısını ve hedef kazanımı vurgula. Tamamen Türkçe konuş, emoji kullanma, kişisel veri isteme."
    )
}

data class ChatMessage(
    val id: String,
    val isFromUser: Boolean,
    val text: String,
    val roleTitle: String = "",
    val isStreaming: Boolean = false,
    val isError: Boolean = false,
    val retryPrompt: String? = null
)

enum class LabMode(val key: String, val title: String, val subtitle: String) {
    IKNA(
        key = "ikna",
        title = "Beni İkna Et",
        subtitle = "Kavramı kendi cümlelerinle savun; gizli varsayımları birlikte test edelim."
    ),
    KOPMA(
        key = "kopma",
        title = "Nerede Koptun",
        subtitle = "Çözüm zincirinde aklının karıştığı adımı seç; tam kırılma noktasını onaralım."
    ),
    OTOPSI(
        key = "otopsi",
        title = "Düşünce Otopsisi",
        subtitle = "Yanlış yanıtın arkasındaki bilişsel tetikleyiciyi katman katman incele."
    );

    companion object {
        fun fromKey(raw: String?): LabMode =
            entries.firstOrNull { it.key == raw } ?: OTOPSI
    }
}

enum class GapStatus(
    val key: String,
    val displayLabel: String,
    val goalHint: String
) {
    ACTIVE("active", "Öncelikli", "Hemen odaklan"),
    REPAIRING("repairing", "Tekrar Edilecek", "Pekiştirme zamanı"),
    REPAIRED("repaired", "Tamamlandı", "Hedef ulaşıldı");

    companion object {
        fun fromKey(raw: String?): GapStatus =
            entries.firstOrNull { it.key == raw } ?: ACTIVE
    }
}

enum class LearningPaceMode(
    val key: String,
    val label: String,
    val dailyTargetNote: String
) {
    STEADY(
        key = "steady",
        label = "Sakin ve Derin",
        dailyTargetNote = "Günde 1 öncelikli eksiği kişisel notlarınla sindirerek onar."
    ),
    BALANCED(
        key = "balanced",
        label = "Dengeli Tempo",
        dailyTargetNote = "Günde 1 öncelikli onarım ve 1 tekrar edilecek konu hedefle."
    ),
    INTENSIVE(
        key = "intensive",
        label = "Hızlı Hedef",
        dailyTargetNote = "Öncelikli açıkları hızla kapatıp tekrar turuna geç."
    );

    companion object {
        fun fromKey(raw: String?): LearningPaceMode =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: BALANCED
    }
}

data class OptionDiagnostic(
    val optionIndex: Int,
    val misconceptionName: String,
    val briefExplanation: String
)

data class QuestionCard(
    val id: String,
    val topic: String,
    val subject: String,
    val difficulty: String,
    val question: String,
    val options: List<String>,
    val answer: Int,
    val rootHint: String,
    val learningOutcome: String,
    val optionDiagnostics: Map<Int, OptionDiagnostic>,
    val solutionSteps: List<String>
)

data class LibraryEntry(
    val id: String,
    val topic: String,
    val subject: String,
    val commonMistake: String,
    val misconceptionName: String,
    val rootHint: String,
    val learningOutcome: String,
    val quickCheck: String
)

data class FaqItem(
    val id: String,
    val question: String,
    val answer: String
)

data class AiDiagnosisResult(
    val misconceptionName: String,
    val cognitiveTrigger: String,
    val counterExample: String,
    val repairSteps: List<String>,
    val confidenceNote: String,
    val isLocalFallback: Boolean = false
)

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Success(val result: AiDiagnosisResult) : AiUiState
    data class Error(val message: String) : AiUiState
}

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val kvkkConsent: Boolean = true,
    val completedQuestionIds: List<String> = emptyList(),
    val duelBestScore: Long = 0L,
    val duelCount: Long = 0L,
    val bookmarkedTopicIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MisconceptionGapDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val questionId: String = "",
    val topic: String = "",
    val misconceptionName: String = "",
    val rootHint: String = "",
    val learningOutcome: String = "",
    val status: String = GapStatus.ACTIVE.key,
    val source: String = "akis",
    val aiRepairSummary: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LabSessionDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mode: String = LabMode.OTOPSI.key,
    val topic: String = "",
    val misconceptionName: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object SinaptikCatalog {
    val liseAreas: List<String> = listOf(
        "İngilizce",
        "Matematik",
        "Fizik",
        "Spor",
        "Genel Kültür"
    )

    val universityDepartmentPresets: List<String> = listOf(
        "Bilgisayar Mühendisliği",
        "Tıp Fakültesi",
        "Hukuk Fakültesi",
        "İşletme & İktisat",
        "Endüstri Mühendisliği",
        "Psikoloji",
        "Mimarlık"
    )

    fun universityAreasFor(department: String, userSubjects: List<UserSubject>): List<String> {
        val deptLower = department.lowercase()
        val deptSuggested = when {
            "bilgisayar" in deptLower || "yazılım" in deptLower -> listOf(
                "Algoritmalar & Veri Yapıları",
                "Ayrık Matematik",
                "İşletim Sistemleri"
            )
            "tıp" in deptLower || "sağlık" in deptLower -> listOf(
                "Anatomi & Fizyoloji",
                "Biyokimya",
                "Patoloji Temelleri"
            )
            "hukuk" in deptLower -> listOf(
                "Anayasa Hukuku",
                "Borçlar Hukuku",
                "Ceza Hukuku Temelleri"
            )
            "işletme" in deptLower || "iktisat" in deptLower || "ekonomi" in deptLower -> listOf(
                "Mikroekonomi",
                "Finansal Analiz",
                "Stratejik Yönetim"
            )
            "psikoloji" in deptLower -> listOf(
                "Bilişsel Psikoloji",
                "Araştırma Yöntemleri",
                "Gelişim Psikolojisi"
            )
            "mimar" in deptLower -> listOf(
                "Yapı Statiği",
                "Mimarlık Tarihi",
                "Tasarım Geometrisi"
            )
            else -> listOf(
                "Akademik Analiz",
                "Sayısal Yöntemler",
                "Alan Metodolojisi"
            )
        }
        return (userSubjects.map { it.name } + deptSuggested + listOf("İngilizce", "Genel Kültür"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
    }
}

data class SinaptikQuestion(
    val id: String,
    val area: String,
    val educationLevel: EducationLevel,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val misconceptionName: String,
    val rootHint: String,
    val learningOutcome: String,
    val isAiGenerated: Boolean = true
)

data class SynapseNode(
    val id: Int,
    val area: String,
    val angleDeg: Float,
    val ringLayer: Int,
    val isDamaged: Boolean,
    val questionNumber: Int
)

data class SinaptikLeaderboardEntry(
    val rank: Int,
    val displayName: String,
    val score: Int,
    val level: EducationLevel,
    val subject: String,
    val isCurrentUser: Boolean = false
)

data class DynamicLabScenario(
    val id: String,
    val subject: String,
    val topic: String,
    val question: String,
    val solutionSteps: List<String>,
    val rootHint: String,
    val learningOutcome: String,
    val isAiGenerated: Boolean = false
) {
    fun toQuestionCard(): QuestionCard = QuestionCard(
        id = id,
        topic = topic,
        subject = subject,
        difficulty = if (isAiGenerated) "Gemini Uyarlamalı" else "Kavramsal Senaryo",
        question = question,
        options = listOf("Senaryo Adımı"),
        answer = 0,
        rootHint = rootHint,
        learningOutcome = learningOutcome,
        optionDiagnostics = emptyMap(),
        solutionSteps = solutionSteps
    )
}

enum class Scene3DArchetype(val key: String) {
    SURFACE_PLOT("surface_plot"),
    RIGID_FORCES("rigid_forces"),
    FLUID_WIND_FLOW("fluid_wind_flow"),
    TANK_VOLUME("tank_volume"),
    GEOMETRIC_SOLIDS("geometric_solids"),
    ORBITAL_FIELD("orbital_field");

    companion object {
        fun fromKey(raw: String?): Scene3DArchetype =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: RIGID_FORCES
    }
}

data class Scene3DPrimitive(
    val shape: String,
    val x: Float,
    val y: Float,
    val z: Float,
    val w: Float,
    val h: Float,
    val d: Float,
    val colorRole: String,
    val label: String,
    val fillLevel: Float = 0f
)

data class Scene3DVector(
    val startX: Float,
    val startY: Float,
    val startZ: Float,
    val dirX: Float,
    val dirY: Float,
    val dirZ: Float,
    val magnitude: Float,
    val colorRole: String,
    val label: String
)

data class Dynamic3DSceneSpec(
    val id: String,
    val promptUsed: String,
    val title: String,
    val subtitle: String,
    val principleFormula: String,
    val misconceptionNote: String,
    val archetype: Scene3DArchetype,
    val objects: List<Scene3DPrimitive>,
    val vectors: List<Scene3DVector>,
    val flowAxis: String = "x",
    val flowEnabled: Boolean = false,
    val surfaceFormulaType: String = "cubic",
    val sliderLabel: String = "Parametre",
    val sliderUnit: String = "",
    val sliderMin: Float = 0f,
    val sliderMax: Float = 10f,
    val sliderDefault: Float = 5f,
    val isAiGenerated: Boolean = false
)

enum class AkisSubMode(val key: String, val label: String) {
    CONTINUOUS("continuous", "Sürekli Akış"),
    QUICK_SCAN("quick_scan", "Hızlı Tarama Denemesi")
}

data class QuickScanDeficiency(
    val questionId: String,
    val subject: String,
    val topic: String,
    val misconceptionName: String,
    val rootHint: String,
    val learningOutcome: String,
    val questionPrompt: String,
    val selectedOptionText: String,
    val correctOptionText: String
)

data class QuickScanReport(
    val scopePrompt: String,
    val questions: List<QuestionCard>,
    val selectedAnswers: Map<Int, Int>,
    val correctCount: Int,
    val overallSummary: String,
    val deficiencies: List<QuickScanDeficiency>,
    val isAiGenerated: Boolean
)

