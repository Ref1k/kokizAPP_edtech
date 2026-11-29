package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DemoSeedData
import com.example.data.local.LocalMemberProfile
import com.example.data.local.SecurityUtils
import com.example.data.model.AiUiState
import com.example.data.model.ChatMessage
import com.example.data.model.ChatRole
import com.example.data.model.EducationLevel
import com.example.data.model.GapStatus
import com.example.data.model.GuestTrialFeature
import com.example.data.model.KokizDestination
import com.example.data.model.KokizThemeMode
import com.example.data.model.LabMode
import com.example.data.model.LabSessionDoc
import com.example.data.model.LearningPaceMode
import com.example.data.model.MisconceptionGapDoc
import com.example.data.model.QuestionCard
import com.example.data.model.SinaptikCatalog
import com.example.data.model.SinaptikLeaderboardEntry
import com.example.data.model.SinaptikQuestion
import com.example.data.model.StudyIntentMode
import com.example.data.model.StudyProgramItem
import com.example.data.model.SubjectProgressSummary
import com.example.data.model.SynapseNode
import com.example.data.model.UserSubject
import com.example.data.notifications.KokizNotificationHelper
import com.example.data.repository.GapNoteRepository
import com.example.data.repository.KokizAiRepository
import com.example.data.repository.KokizChatRepository
import com.example.data.repository.KokizFirestoreRepository
import com.example.data.repository.LocalMemberRepository
import com.example.data.repository.LocalPreferencesRepository
import com.example.data.repository.StudyProgramRepository
import com.example.data.repository.UserSubjectRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val VM_TAG = "KokizViewModel"

data class DuelState(
    val active: Boolean = false,
    val finished: Boolean = false,
    val questions: List<QuestionCard> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val revealed: Boolean = false,
    val score: Int = 0,
    val streak: Int = 0,
    val shields: Int = 3,
    val correctCount: Int = 0,
    val caughtMisconceptions: List<String> = emptyList()
)

data class SinaptikRunState(
    val active: Boolean = false,
    val finished: Boolean = false,
    val paused: Boolean = false,
    val loadingInitial: Boolean = false,
    val loadingMore: Boolean = false,
    val level: EducationLevel = EducationLevel.LISE,
    val department: String = "",
    val selectedAreas: List<String> = listOf("İngilizce", "Matematik", "Fizik"),
    val questions: List<SinaptikQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val batchIndex: Int = 0,
    val lives: Int = 3,
    val questionsAnswered: Int = 0,
    val correctCount: Int = 0,
    val score: Int = 0,
    val streak: Int = 0,
    val connections: List<SynapseNode> = emptyList(),
    val areaScores: Map<String, Int> = emptyMap(),
    val caughtMisconceptions: List<String> = emptyList(),
    val selectedOptionIndex: Int? = null,
    val lastFeedback: String? = null,
    val lastFeedbackGood: Boolean = true,
    val lastLifeBonusAwarded: Boolean = false,
    val usingLocalFallback: Boolean = false
) {
    val currentQuestion: SinaptikQuestion?
        get() = questions.getOrNull(currentIndex)
    val healthyConnectionsCount: Int
        get() = connections.count { !it.isDamaged }
    val damagedConnectionsCount: Int
        get() = connections.count { it.isDamaged }
}

data class KokizUiState(
    val currentDestination: KokizDestination = KokizDestination.ANA_MENU,
    val signedInUid: String? = null,
    val localMember: LocalMemberProfile? = null,
    val universityDepartment: String = "",
    val kvkkConsent: Boolean = true,
    val analyticsCookiesEnabled: Boolean = false,
    val statusBanner: String? = null,

    // Theme, Launch Welcome, Profile, Program & Notifications state
    val themeMode: KokizThemeMode = KokizThemeMode.WARM_LINEN,
    val hasPassedLaunchWelcome: Boolean = false,
    val notificationsEnabled: Boolean = false,
    val reminderTime: String = "20:00",
    val guestAvatarPath: String? = null,
    val profileInitialTab: Int = 0,
    val studyProgramItems: List<StudyProgramItem> = emptyList(),
    val programGenerating: Boolean = false,
    val userSubjects: List<UserSubject> = emptyList(),

    // Guest single-trial tracking
    val guestUsedFeatures: Set<String> = emptySet(),
    val activeGuestLimitPrompt: GuestTrialFeature? = null,

    // Local auth UI feedback
    val localAuthLoading: Boolean = false,
    val localAuthError: String? = null,

    // Intent-first & Akış state
    val flowIntentConfirmed: Boolean = false,
    val selectedIntentSubject: String = "Matematik",
    val customStudyTopic: String = "",
    val selectedFlowTopic: String? = null,
    val flowQuestionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val answerSubmitted: Boolean = false,
    val studentFlowReasoning: String = "",
    val flowAiState: AiUiState = AiUiState.Idle,
    val completedQuestionIds: Set<String> = emptySet(),

    // kökiz Lab state
    val labMode: LabMode = LabMode.IKNA,
    val selectedLabQuestionId: String = DemoSeedData.demoQuestions.first().id,
    val selectedRuptureStepIndex: Int = 1,
    val labStudentInput: String = "",
    val labAiState: AiUiState = AiUiState.Idle,
    val labSessions: List<LabSessionDoc> = emptyList(),

    // Eksiklerim state
    val gaps: List<MisconceptionGapDoc> = DemoSeedData.initialGuestGaps,
    val selectedGapFilter: GapStatus? = null,
    val selectedEksiklerimSubject: String? = null,
    val learningPace: LearningPaceMode = LearningPaceMode.BALANCED,
    val gapNotes: Map<String, String> = emptyMap(),

    // Sinaptik state
    val duel: DuelState = DuelState(),
    val sinaptik: SinaptikRunState = SinaptikRunState(),
    val sinaptikSubjectBestScores: Map<String, Int> = emptyMap(),
    val duelBestScore: Int = 0,
    val duelCount: Int = 0,

    // Kütüphane state
    val librarySearchQuery: String = "",
    val selectedLibraryTopic: String? = null,
    val bookmarkedLibraryIds: Set<String> = setOf("lib_turev_1", "lib_newton_1"),

    // kökiz Sohbet (Gemini multi-turn chat) state
    val selectedChatRole: ChatRole = ChatRole.SOCRATIC_COACH,
    val chatMessages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "welcome_chat",
            isFromUser = false,
            text = "Merhaba, ben kökiz Sokratik Koç. Takıldığın bir soruyu, dersi veya kendi akıl yürütmeni paylaş; kavram yanılgısını birlikte bulup onaralım.",
            roleTitle = ChatRole.SOCRATIC_COACH.title
        )
    ),
    val chatInput: String = "",
    val chatIsStreaming: Boolean = false
) {
    val isCloudSynced: Boolean get() = !signedInUid.isNullOrBlank()
    val isMemberSignedIn: Boolean get() = isCloudSynced || localMember != null

    val activeAvatarPath: String? get() = localMember?.avatarUri ?: guestAvatarPath

    val memberInitials: String
        get() = localMember?.let {
            "${it.firstName.firstOrNull() ?: ""}${it.lastName.firstOrNull() ?: ""}"
        }.orEmpty()

    val memberDisplayShort: String
        get() = when {
            localMember != null -> localMember.firstName.take(14)
            isCloudSynced -> "Bulut Üyesi"
            else -> "Misafir"
        }

    fun hasUsedGuestTrial(feature: GuestTrialFeature): Boolean {
        return !isMemberSignedIn && (feature.key in guestUsedFeatures)
    }

    val filteredFlowQuestions: List<QuestionCard>
        get() = if (selectedFlowTopic == null) {
            DemoSeedData.demoQuestions
        } else {
            DemoSeedData.demoQuestions.filter { it.topic == selectedFlowTopic }
        }

    val activeFlowQuestion: QuestionCard
        get() {
            val list = filteredFlowQuestions
            return list[flowQuestionIndex.coerceIn(0, (list.size - 1).coerceAtLeast(0))]
        }

    val activeLabQuestion: QuestionCard
        get() = DemoSeedData.demoQuestions.firstOrNull { it.id == selectedLabQuestionId }
            ?: DemoSeedData.demoQuestions.first()

    fun resolveSubjectForGap(gap: MisconceptionGapDoc): String {
        val matchedQuestion = DemoSeedData.demoQuestions.firstOrNull { it.id == gap.questionId }
        if (matchedQuestion != null) return matchedQuestion.subject
        val lowerTopic = gap.topic.lowercase()
        return when {
            "türev" in lowerTopic || "limit" in lowerTopic || "integral" in lowerTopic || "matematik" in lowerTopic -> "Matematik"
            "newton" in lowerTopic || "kuvvet" in lowerTopic || "hareket" in lowerTopic || "fizik" in lowerTopic -> "Fizik"
            "kimya" in lowerTopic || "mol" in lowerTopic -> "Kimya"
            "biyoloji" in lowerTopic || "hücre" in lowerTopic -> "Biyoloji"
            "tarih" in lowerTopic -> "Tarih"
            "edebiyat" in lowerTopic || "türkçe" in lowerTopic -> "Türkçe / Edebiyat"
            else -> "Genel"
        }
    }

    fun computeSubjectSummaries(): List<SubjectProgressSummary> {
        val baseSubjects = if (userSubjects.isNotEmpty()) {
            userSubjects.map { it.name }
        } else {
            listOf("Matematik", "Fizik")
        }
        val subjects = (baseSubjects + gaps.map(::resolveSubjectForGap)).distinct()

        return subjects.map { subject ->
            val questionsInSubject = DemoSeedData.demoQuestions.filter {
                it.subject.equals(subject, ignoreCase = true)
            }
            val solvedInSubject = questionsInSubject.count { it.id in completedQuestionIds }
            val gapsInSubject = gaps.filter { resolveSubjectForGap(it).equals(subject, ignoreCase = true) }
            val activeGaps = gapsInSubject.count { GapStatus.fromKey(it.status) == GapStatus.ACTIVE }
            val repairingGaps = gapsInSubject.count { GapStatus.fromKey(it.status) == GapStatus.REPAIRING }
            val repairedGaps = gapsInSubject.count { GapStatus.fromKey(it.status) == GapStatus.REPAIRED }
            val slotsInSubject = studyProgramItems.filter { it.subject.equals(subject, ignoreCase = true) }
            val completedSlots = slotsInSubject.count { it.isCompleted }

            SubjectProgressSummary(
                subject = subject,
                totalQuestions = questionsInSubject.size,
                solvedQuestions = solvedInSubject,
                activeGaps = activeGaps,
                repairingGaps = repairingGaps,
                repairedGaps = repairedGaps,
                completedProgramSlots = completedSlots,
                totalProgramSlots = slotsInSubject.size
            )
        }
    }
}

class KokizViewModel(
    private val appContext: Context,
    private val firestoreRepository: KokizFirestoreRepository,
    private val aiRepository: KokizAiRepository,
    private val chatRepository: KokizChatRepository,
    private val localMemberRepository: LocalMemberRepository,
    private val studyProgramRepository: StudyProgramRepository,
    private val userSubjectRepository: UserSubjectRepository,
    private val gapNoteRepository: GapNoteRepository,
    private val localPrefs: LocalPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(KokizUiState())
    val uiState: StateFlow<KokizUiState> = _uiState.asStateFlow()

    private var profileJob: Job? = null
    private var gapsJob: Job? = null
    private var labSessionsJob: Job? = null
    private var chatStreamJob: Job? = null
    private var sinaptikFetchJob: Job? = null
    private var activeCloudUid: String? = null

    init {
        viewModelScope.launch {
            studyProgramRepository.ensureInitialProgramSeeded()
            userSubjectRepository.ensureDefaultSubjectsSeeded()
        }
        viewModelScope.launch {
            studyProgramRepository.programItemsFlow.collect { items ->
                _uiState.update { it.copy(studyProgramItems = items) }
            }
        }
        viewModelScope.launch {
            userSubjectRepository.subjectsFlow.collect { subjects ->
                _uiState.update { state ->
                    val validEksikSubject = if (
                        state.selectedEksiklerimSubject != null &&
                        subjects.none { it.name.equals(state.selectedEksiklerimSubject, ignoreCase = true) }
                    ) {
                        null
                    } else {
                        state.selectedEksiklerimSubject
                    }
                    val validIntentSubject = if (
                        subjects.any { it.name.equals(state.selectedIntentSubject, ignoreCase = true) } ||
                        state.selectedIntentSubject == "Serbest Konu"
                    ) {
                        state.selectedIntentSubject
                    } else {
                        subjects.firstOrNull()?.name ?: "Serbest Konu"
                    }
                    state.copy(
                        userSubjects = subjects,
                        selectedEksiklerimSubject = validEksikSubject,
                        selectedIntentSubject = validIntentSubject
                    )
                }
            }
        }
        viewModelScope.launch {
            gapNoteRepository.notesMapFlow.collect { notes ->
                _uiState.update { it.copy(gapNotes = notes) }
            }
        }
        viewModelScope.launch {
            localPrefs.themeModeFlow.collect { mode ->
                _uiState.update { it.copy(themeMode = mode) }
            }
        }
        viewModelScope.launch {
            localPrefs.notificationsEnabledFlow.collect { enabled ->
                _uiState.update { it.copy(notificationsEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            localPrefs.reminderTimeFlow.collect { time ->
                _uiState.update { it.copy(reminderTime = time) }
            }
        }
        viewModelScope.launch {
            localPrefs.guestAvatarPathFlow.collect { path ->
                _uiState.update { it.copy(guestAvatarPath = path) }
            }
        }
        viewModelScope.launch {
            localPrefs.learningPaceFlow.collect { pace ->
                _uiState.update { it.copy(learningPace = pace) }
            }
        }
        viewModelScope.launch {
            localPrefs.universityDepartmentFlow.collect { dept ->
                _uiState.update { it.copy(universityDepartment = dept) }
            }
        }
        viewModelScope.launch {
            localPrefs.sinaptikSubjectBestScoresFlow.collect { scores ->
                _uiState.update { it.copy(sinaptikSubjectBestScores = scores) }
            }
        }
        viewModelScope.launch {
            localPrefs.kvkkConsentFlow.collect { localConsent ->
                if (!_uiState.value.isCloudSynced) {
                    _uiState.update { it.copy(kvkkConsent = localConsent) }
                }
            }
        }
        viewModelScope.launch {
            localPrefs.analyticsCookiesFlow.collect { enabled ->
                _uiState.update { it.copy(analyticsCookiesEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            localPrefs.guestUsedFeaturesFlow.collect { usedSet ->
                _uiState.update { it.copy(guestUsedFeatures = usedSet) }
            }
        }
        viewModelScope.launch {
            localMemberRepository.activeMemberFlow.collect { member ->
                _uiState.update { state ->
                    state.copy(
                        localMember = member,
                        activeGuestLimitPrompt = if (member != null) null else state.activeGuestLimitPrompt
                    )
                }
            }
        }
    }

    // --- Theme, Profile, Program & Notification Actions ---

    fun dismissLaunchWelcome() {
        _uiState.update { it.copy(hasPassedLaunchWelcome = true) }
    }

    fun setThemeMode(mode: KokizThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
        viewModelScope.launch {
            localPrefs.setThemeMode(mode)
        }
    }

    fun cycleThemeMode() {
        val nextMode = _uiState.value.themeMode.next()
        setThemeMode(nextMode)
    }

    fun openProfile(initialTab: Int = 0) {
        _uiState.update {
            it.copy(
                currentDestination = KokizDestination.PROFIL,
                profileInitialTab = initialTab,
                statusBanner = null
            )
        }
    }

    fun setNotificationsEnabled(enabled: Boolean, permissionGranted: Boolean) {
        val effective = enabled && permissionGranted
        _uiState.update {
            it.copy(
                notificationsEnabled = effective,
                statusBanner = when {
                    enabled && !permissionGranted -> "Sistem bildirim izni verilmedi. Hatırlatmaları uygulama içinden göstereceğiz."
                    effective -> "Çalışma bildirimleri etkinleştirildi (${it.reminderTime})."
                    else -> "Sistem bildirimleri kapatıldı."
                }
            )
        }
        viewModelScope.launch {
            localPrefs.setNotificationsEnabled(effective)
        }
        if (effective) {
            KokizNotificationHelper.postStudyNotification(
                context = appContext,
                notificationId = 1001,
                title = "kökiz bildirimleri açık",
                body = "Saat ${_uiState.value.reminderTime} için çalışma ve eksik onarım hatırlatmaların aktif."
            )
        }
    }

    fun setReminderTime(time: String) {
        _uiState.update {
            it.copy(
                reminderTime = time,
                statusBanner = "Günlük çalışma hatırlatma saati $time olarak güncellendi."
            )
        }
        viewModelScope.launch {
            localPrefs.setReminderTime(time)
        }
    }

    fun sendStudyReminderPreview() {
        val state = _uiState.value
        val activeGapCount = state.gaps.count { GapStatus.fromKey(it.status) != GapStatus.REPAIRED }
        val nextSlot = state.studyProgramItems.firstOrNull { !it.isCompleted }
        val title = "kökiz Çalışma Hatırlatması"
        val body = if (nextSlot != null) {
            "Sıradaki planın: ${nextSlot.subject} - ${nextSlot.topic} (${nextSlot.dayLabel}, ${nextSlot.timeSlot}). $activeGapCount aktif eksiğin seni bekliyor."
        } else {
            "Bugün kısa bir kavram yanılgısı teşhisi yaparak ilerlemeni güçlendirebilirsin."
        }
        val posted = KokizNotificationHelper.postStudyNotification(
            context = appContext,
            notificationId = 1002,
            title = title,
            body = body
        )
        _uiState.update {
            it.copy(
                statusBanner = if (posted) {
                    "Hatırlatma bildirimi telefonunun bildirim çubuğuna gönderildi."
                } else {
                    "Hatırlatma: $body"
                }
            )
        }
    }

    fun saveProfileAvatarFromUri(uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                try {
                    val avatarsDir = File(appContext.filesDir, "avatars").apply { mkdirs() }
                    val ownerKey = _uiState.value.localMember?.id ?: "guest"
                    val outFile = File(avatarsDir, "avatar_${ownerKey}_${System.currentTimeMillis()}.jpg")
                    appContext.contentResolver.openInputStream(uri)?.use { input ->
                        outFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    } ?: return@withContext null
                    outFile.absolutePath
                } catch (e: Exception) {
                    Log.w(VM_TAG, "Failed to persist profile avatar", e)
                    null
                }
            }
            if (savedPath != null) {
                val member = _uiState.value.localMember
                if (member != null) {
                    localMemberRepository.updateAvatarUri(member.id, savedPath)
                } else {
                    localPrefs.setGuestAvatarPath(savedPath)
                }
                _uiState.update {
                    it.copy(statusBanner = "Profil fotoğrafın güvenle güncellendi.")
                }
            } else {
                _uiState.update {
                    it.copy(statusBanner = "Fotoğraf kaydedilemedi. Lütfen başka bir görsel dene.")
                }
            }
        }
    }

    fun updateUniversityDepartment(department: String) {
        val cleaned = department.trim().take(80)
        _uiState.update { it.copy(universityDepartment = cleaned) }
        viewModelScope.launch {
            localPrefs.setUniversityDepartment(cleaned)
        }
    }

    fun updateEducationProfile(
        ageRaw: String,
        schoolName: String,
        level: EducationLevel,
        department: String = _uiState.value.universityDepartment
    ) {
        val member = _uiState.value.localMember ?: return
        viewModelScope.launch {
            if (level == EducationLevel.UNIVERSITE) {
                localPrefs.setUniversityDepartment(department)
            }
            val result = localMemberRepository.updateEducationProfile(
                memberId = member.id,
                ageRaw = ageRaw,
                schoolName = schoolName,
                educationLevel = level
            )
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            universityDepartment = if (level == EducationLevel.UNIVERSITE) {
                                department.trim().take(80)
                            } else {
                                it.universityDepartment
                            },
                            statusBanner = "Eğitim bilgilerin güncellendi."
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(statusBanner = err.message ?: "Bilgiler güncellenemedi.")
                    }
                }
            )
        }
    }

    fun confirmStudyIntent(mode: StudyIntentMode, subject: String, customTopic: String) {
        val cleanSubject = subject.trim().ifBlank { "Matematik" }
        val cleanTopic = customTopic.trim()

        _uiState.update {
            it.copy(
                selectedIntentSubject = cleanSubject,
                customStudyTopic = cleanTopic
            )
        }

        when (mode) {
            StudyIntentMode.PROGRAM -> {
                openProfile(initialTab = 1)
            }

            StudyIntentMode.LAB -> {
                val matchedQuestion = DemoSeedData.demoQuestions.firstOrNull {
                    it.subject.equals(cleanSubject, ignoreCase = true)
                } ?: DemoSeedData.demoQuestions.first()
                _uiState.update {
                    it.copy(
                        currentDestination = KokizDestination.LAB,
                        selectedLabQuestionId = matchedQuestion.id,
                        labAiState = AiUiState.Idle,
                        statusBanner = if (cleanTopic.isNotBlank()) {
                            "kökiz Lab hazır: $cleanSubject • $cleanTopic"
                        } else {
                            "kökiz Lab açıldı."
                        }
                    )
                }
            }

            StudyIntentMode.CHAT -> {
                val starter = if (cleanTopic.isNotBlank()) {
                    "$cleanSubject dersinde '$cleanTopic' konusunu çalışmak istiyorum. Bu konudaki en yaygın kavram yanılgısını tespit edip bana kısa bir soruyla başlar mısın?"
                } else {
                    "$cleanSubject dersi çalışmak istiyorum. Önemli bir kavram yanılgısı üzerinden kısa bir soruyla başlayalım."
                }
                _uiState.update {
                    it.copy(
                        currentDestination = KokizDestination.SOHBET,
                        chatInput = starter
                    )
                }
            }

            StudyIntentMode.DIAGNOSIS -> {
                val hasBuiltInSet = DemoSeedData.demoQuestions.any {
                    it.subject.equals(cleanSubject, ignoreCase = true)
                }
                if (hasBuiltInSet && cleanTopic.isBlank()) {
                    val topicMatch = DemoSeedData.demoQuestions.firstOrNull {
                        it.subject.equals(cleanSubject, ignoreCase = true)
                    }?.topic
                    _uiState.update {
                        it.copy(
                            flowIntentConfirmed = true,
                            selectedFlowTopic = topicMatch,
                            flowQuestionIndex = 0,
                            selectedOptionIndex = null,
                            answerSubmitted = false,
                            studentFlowReasoning = "",
                            flowAiState = AiUiState.Idle
                        )
                    }
                } else if (hasBuiltInSet && (
                    cleanTopic.contains("türev", ignoreCase = true) ||
                        cleanTopic.contains("newton", ignoreCase = true) ||
                        cleanTopic.contains("kuvvet", ignoreCase = true) ||
                        cleanTopic.contains("hareket", ignoreCase = true)
                    )
                ) {
                    val topicMatch = DemoSeedData.demoQuestions.firstOrNull {
                        it.subject.equals(cleanSubject, ignoreCase = true)
                    }?.topic
                    _uiState.update {
                        it.copy(
                            flowIntentConfirmed = true,
                            selectedFlowTopic = topicMatch,
                            flowQuestionIndex = 0,
                            selectedOptionIndex = null,
                            answerSubmitted = false,
                            studentFlowReasoning = "",
                            flowAiState = AiUiState.Idle
                        )
                    }
                } else {
                    // For any other subject/custom topic, route seamlessly to kökiz Sohbet with a diagnostic prompt
                    val starter = if (cleanTopic.isNotBlank()) {
                        "$cleanSubject - $cleanTopic konusunda kök yanılgımı teşhis etmeni istiyorum. Bana 4 şıklı kısa bir teşhis sorusu sorar mısın?"
                    } else {
                        "$cleanSubject dersinde kök yanılgımı teşhis etmeni istiyorum. Bana 4 şıklı kısa bir teşhis sorusu sorar mısın?"
                    }
                    _uiState.update {
                        it.copy(
                            currentDestination = KokizDestination.SOHBET,
                            chatInput = starter,
                            statusBanner = "$cleanSubject için kişiselleştirilmiş teşhis istemi sohbete hazırlandı."
                        )
                    }
                }
            }
        }
    }

    fun resetStudyIntent() {
        _uiState.update {
            it.copy(
                flowIntentConfirmed = false,
                selectedOptionIndex = null,
                answerSubmitted = false,
                flowAiState = AiUiState.Idle
            )
        }
    }

    fun saveStudyProgramItem(
        id: String?,
        dayLabel: String,
        timeSlot: String,
        subject: String,
        topic: String,
        goalNote: String
    ) {
        viewModelScope.launch {
            val existingCompleted = _uiState.value.studyProgramItems.firstOrNull { it.id == id }?.isCompleted ?: false
            studyProgramRepository.saveItem(
                id = id,
                dayLabel = dayLabel,
                timeSlot = timeSlot,
                subject = subject,
                topic = topic,
                goalNote = goalNote,
                source = "manual",
                isCompleted = existingCompleted
            )
            _uiState.update {
                it.copy(statusBanner = if (id == null) "Yeni çalışma bloğu programına eklendi." else "Çalışma bloğu güncellendi.")
            }
            if (_uiState.value.notificationsEnabled) {
                KokizNotificationHelper.postStudyNotification(
                    context = appContext,
                    notificationId = 1010,
                    title = "Programın güncellendi",
                    body = "${subject.ifBlank { "Genel" }} • ${topic.ifBlank { "Kavram Tekrarı" }} ($dayLabel, $timeSlot)"
                )
            }
        }
    }

    fun saveChatMessageToProgram(messageText: String) {
        val state = _uiState.value
        val cleaned = SecurityUtils.sanitizeFreeText(messageText, maxLength = 220)
        if (cleaned.isBlank()) return
        val firstSentence = cleaned.substringBefore('\n').take(70).ifBlank { "Sohbet Özeti Tekrarı" }
        val inferredSubject = when {
            cleaned.contains("türev", ignoreCase = true) || cleaned.contains("integral", ignoreCase = true) || cleaned.contains("matematik", ignoreCase = true) -> "Matematik"
            cleaned.contains("newton", ignoreCase = true) || cleaned.contains("kuvvet", ignoreCase = true) || cleaned.contains("fizik", ignoreCase = true) -> "Fizik"
            else -> state.selectedIntentSubject.ifBlank { "Genel" }
        }
        viewModelScope.launch {
            studyProgramRepository.saveItem(
                dayLabel = "Bugün / Tekrar",
                timeSlot = state.reminderTime,
                subject = inferredSubject,
                topic = firstSentence,
                goalNote = cleaned.take(180),
                source = "ai"
            )
            _uiState.update {
                it.copy(statusBanner = "Sohbet notu Profil > Program sekmesine kaydedildi.")
            }
            if (state.notificationsEnabled) {
                KokizNotificationHelper.postStudyNotification(
                    context = appContext,
                    notificationId = 1011,
                    title = "Sohbetten programa eklendi",
                    body = "$inferredSubject: $firstSentence"
                )
            }
        }
    }

    fun toggleProgramItemCompleted(id: String, completed: Boolean) {
        val targetItem = _uiState.value.studyProgramItems.firstOrNull { it.id == id }
        viewModelScope.launch {
            studyProgramRepository.toggleCompleted(id, completed)
            if (targetItem != null && targetItem.isCompleted != completed) {
                val delta = if (completed) 0.5 else -0.5
                userSubjectRepository.adjustHoursByName(targetItem.subject, delta)
            }
        }
    }

    fun deleteProgramItem(id: String) {
        viewModelScope.launch {
            studyProgramRepository.deleteItem(id)
            _uiState.update { it.copy(statusBanner = "Program bloğu kaldırıldı.") }
        }
    }

    fun generateAiStudyProgram(rawGoal: String) {
        val state = _uiState.value
        if (state.programGenerating) return
        if (!state.kvkkConsent) {
            _uiState.update {
                it.copy(statusBanner = "Asistanla program oluşturmak için KVKK anonim işleme onayını açmalısın.")
            }
            return
        }

        val anonymizedGoal = SecurityUtils.anonymizeForAi(rawGoal, state.localMember)
        val educationLevel = state.localMember?.educationLevel ?: EducationLevel.LISE
        val focusSubjects = state.computeSubjectSummaries().map { it.subject }
        val activeTopics = state.gaps
            .filter { GapStatus.fromKey(it.status) != GapStatus.REPAIRED }
            .map { "${it.topic}: ${it.misconceptionName}" }

        viewModelScope.launch {
            _uiState.update { it.copy(programGenerating = true) }
            val result = aiRepository.generateStudyProgram(
                educationLevel = educationLevel,
                focusSubjects = focusSubjects,
                activeMisconceptionTopics = activeTopics,
                anonymizedGoal = anonymizedGoal
            )
            result.fold(
                onSuccess = { (items, isFallback) ->
                    studyProgramRepository.replaceAiSchedule(items)
                    _uiState.update {
                        it.copy(
                            programGenerating = false,
                            statusBanner = if (isFallback) {
                                "Çevrimdışı yedek çalışma programı hazırlandı ve kaydedildi."
                            } else {
                                "Asistan haftalık çalışma programını eksiklerime göre oluşturdu."
                            }
                        )
                    }
                    if (_uiState.value.notificationsEnabled) {
                        KokizNotificationHelper.postStudyNotification(
                            context = appContext,
                            notificationId = 1012,
                            title = "Haftalık çalışma programın hazır",
                            body = "${items.size} yeni çalışma bloğu Profil > Program sekmesine eklendi."
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            programGenerating = false,
                            statusBanner = err.message ?: "Çalışma programı oluşturulamadı."
                        )
                    }
                }
            )
        }
    }

    // --- Local Individual Membership Actions ---

    fun clearLocalAuthError() {
        _uiState.update { it.copy(localAuthError = null) }
    }

    fun registerLocalMember(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        ageRaw: String,
        schoolName: String,
        educationLevel: EducationLevel,
        kvkkAccepted: Boolean,
        universityDepartment: String = "",
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(localAuthLoading = true, localAuthError = null) }
            val result = localMemberRepository.register(
                firstName = firstName,
                lastName = lastName,
                email = email,
                password = password,
                ageRaw = ageRaw,
                schoolName = schoolName,
                educationLevel = educationLevel,
                kvkkAccepted = kvkkAccepted
            )
            result.fold(
                onSuccess = { profile ->
                    val cleanedDept = universityDepartment.trim().take(80)
                    if (educationLevel == EducationLevel.UNIVERSITE && cleanedDept.isNotEmpty()) {
                        localPrefs.setUniversityDepartment(cleanedDept)
                    }
                    _uiState.update {
                        it.copy(
                            localAuthLoading = false,
                            localAuthError = null,
                            localMember = profile,
                            universityDepartment = if (educationLevel == EducationLevel.UNIVERSITE && cleanedDept.isNotEmpty()) {
                                cleanedDept
                            } else {
                                it.universityDepartment
                            },
                            kvkkConsent = true,
                            activeGuestLimitPrompt = null,
                            statusBanner = "Hoş geldin ${profile.firstName}! Tüm özellikler sınırsız açıldı."
                        )
                    }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            localAuthLoading = false,
                            localAuthError = err.message ?: "Kayıt tamamlanamadı."
                        )
                    }
                }
            )
        }
    }

    fun loginLocalMember(
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(localAuthLoading = true, localAuthError = null) }
            val result = localMemberRepository.login(email = email, password = password)
            result.fold(
                onSuccess = { profile ->
                    _uiState.update {
                        it.copy(
                            localAuthLoading = false,
                            localAuthError = null,
                            localMember = profile,
                            activeGuestLimitPrompt = null,
                            statusBanner = "Tekrar hoş geldin ${profile.firstName}."
                        )
                    }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            localAuthLoading = false,
                            localAuthError = err.message ?: "Giriş yapılamadı."
                        )
                    }
                }
            )
        }
    }

    fun logoutLocalMember() {
        viewModelScope.launch {
            localMemberRepository.logout()
            _uiState.update {
                it.copy(
                    localMember = null,
                    statusBanner = "Oturum güvenli biçimde kapatıldı."
                )
            }
        }
    }

    // --- Guest 1-Trial Gate Helper ---

    fun consumeGuestTrialOrPrompt(feature: GuestTrialFeature): Boolean {
        val state = _uiState.value
        if (state.isMemberSignedIn) return true

        if (feature.key in state.guestUsedFeatures) {
            _uiState.update { it.copy(activeGuestLimitPrompt = feature) }
            return false
        }

        _uiState.update { it.copy(guestUsedFeatures = it.guestUsedFeatures + feature.key) }
        viewModelScope.launch {
            localPrefs.markGuestFeatureUsed(feature.key)
        }
        return true
    }

    fun promptGuestLimitFor(feature: GuestTrialFeature) {
        if (!_uiState.value.isMemberSignedIn) {
            _uiState.update { it.copy(activeGuestLimitPrompt = feature) }
        }
    }

    fun dismissGuestLimitPrompt() {
        _uiState.update { it.copy(activeGuestLimitPrompt = null) }
    }

    // --- Cloud Firebase Auth + Firestore Sync (Preserved Intact) ---

    fun onAuthStateChanged(uid: String?) {
        if (uid.isNullOrBlank()) {
            detachCloudListeners()
            activeCloudUid = null
            _uiState.update { state ->
                state.copy(
                    signedInUid = null,
                    gaps = if (state.localMember != null) state.gaps else DemoSeedData.initialGuestGaps,
                    labSessions = if (state.localMember != null) state.labSessions else emptyList(),
                    statusBanner = null
                )
            }
            return
        }

        if (activeCloudUid == uid) return
        detachCloudListeners()
        activeCloudUid = uid
        _uiState.update {
            it.copy(
                signedInUid = uid,
                activeGuestLimitPrompt = null,
                statusBanner = null
            )
        }

        viewModelScope.launch {
            val ensureResult = firestoreRepository.ensureUserProfile(_uiState.value.kvkkConsent)
            if (ensureResult.isFailure) {
                Log.w(VM_TAG, "Profile init failed", ensureResult.exceptionOrNull())
            }
        }

        profileJob = viewModelScope.launch {
            firestoreRepository.observeProfile(uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(VM_TAG, "Error observing user profile", rootError)
                    _uiState.update {
                        it.copy(statusBanner = "Bulut profili senkronize edilemedi: ${rootError.message ?: "Bilinmeyen hata"}")
                    }
                }
                .collect { profile ->
                    if (profile != null) {
                        _uiState.update { state ->
                            state.copy(
                                kvkkConsent = profile.kvkkConsent,
                                completedQuestionIds = profile.completedQuestionIds.toSet(),
                                duelBestScore = profile.duelBestScore.toInt(),
                                duelCount = profile.duelCount.toInt(),
                                bookmarkedLibraryIds = profile.bookmarkedTopicIds.toSet()
                            )
                        }
                    }
                }
        }

        gapsJob = viewModelScope.launch {
            firestoreRepository.observeMisconceptions(uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(VM_TAG, "Error observing misconceptions", rootError)
                    _uiState.update {
                        it.copy(statusBanner = "Eksiklerim verisi alınamadı: ${rootError.message ?: "Bağlantı hatası"}")
                    }
                }
                .collect { cloudGaps ->
                    _uiState.update { it.copy(gaps = cloudGaps) }
                }
        }

        labSessionsJob = viewModelScope.launch {
            firestoreRepository.observeLabSessions(uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(VM_TAG, "Error observing lab sessions", firestoreError ?: error)
                }
                .collect { sessions ->
                    _uiState.update { it.copy(labSessions = sessions) }
                }
        }
    }

    fun detachCloudListeners() {
        profileJob?.cancel()
        gapsJob?.cancel()
        labSessionsJob?.cancel()
        profileJob = null
        gapsJob = null
        labSessionsJob = null
    }

    fun navigateTo(destination: KokizDestination) {
        _uiState.update { it.copy(currentDestination = destination, statusBanner = null) }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun showBanner(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
    }

    fun setKvkkConsent(enabled: Boolean) {
        _uiState.update { it.copy(kvkkConsent = enabled) }
        viewModelScope.launch {
            localPrefs.setKvkkConsent(enabled)
            if (_uiState.value.isCloudSynced) {
                val res = firestoreRepository.updateKvkkConsent(enabled)
                if (res.isFailure) {
                    _uiState.update { it.copy(statusBanner = "KVKK tercihi buluta kaydedilemedi.") }
                }
            }
        }
    }

    fun setAnalyticsCookies(enabled: Boolean) {
        _uiState.update { it.copy(analyticsCookiesEnabled = enabled) }
        viewModelScope.launch {
            localPrefs.setAnalyticsCookies(enabled)
        }
    }

    // --- Akış Actions ---

    fun selectFlowTopic(topic: String?) {
        _uiState.update {
            it.copy(
                selectedFlowTopic = topic,
                flowQuestionIndex = 0,
                selectedOptionIndex = null,
                answerSubmitted = false,
                studentFlowReasoning = "",
                flowAiState = AiUiState.Idle
            )
        }
    }

    fun selectFlowOption(index: Int) {
        if (_uiState.value.answerSubmitted) return
        _uiState.update { it.copy(selectedOptionIndex = index) }
    }

    fun updateFlowReasoning(text: String) {
        _uiState.update { it.copy(studentFlowReasoning = text.take(500)) }
    }

    fun submitFlowAnswer() {
        val state = _uiState.value
        val selected = state.selectedOptionIndex ?: return
        // Enforce 1 free Akış question trial for guests
        if (!consumeGuestTrialOrPrompt(GuestTrialFeature.AKIS)) return

        val question = state.activeFlowQuestion
        val isCorrect = selected == question.answer

        val updatedCompleted = if (isCorrect) {
            state.completedQuestionIds + question.id
        } else {
            state.completedQuestionIds
        }

        _uiState.update {
            it.copy(
                answerSubmitted = true,
                completedQuestionIds = updatedCompleted,
                flowAiState = AiUiState.Idle
            )
        }

        if (isCorrect) {
            if (state.isCloudSynced) {
                viewModelScope.launch {
                    firestoreRepository.updateCompletedQuestions(updatedCompleted.toList())
                }
            }
        } else {
            val diag = question.optionDiagnostics[selected]
            val misconceptionName = diag?.misconceptionName ?: "Kavram Yanılgısı Teşhisi"
            recordMisconceptionGap(
                questionId = question.id,
                topic = question.topic,
                misconceptionName = misconceptionName,
                rootHint = question.rootHint,
                learningOutcome = question.learningOutcome,
                source = "akis",
                aiRepairSummary = diag?.briefExplanation
            )
        }
    }

    fun nextFlowQuestion() {
        val state = _uiState.value
        if (state.hasUsedGuestTrial(GuestTrialFeature.AKIS)) {
            promptGuestLimitFor(GuestTrialFeature.AKIS)
            return
        }
        _uiState.update { current ->
            val listSize = current.filteredFlowQuestions.size.coerceAtLeast(1)
            val nextIdx = (current.flowQuestionIndex + 1) % listSize
            current.copy(
                flowQuestionIndex = nextIdx,
                selectedOptionIndex = null,
                answerSubmitted = false,
                studentFlowReasoning = "",
                flowAiState = AiUiState.Idle
            )
        }
    }

    fun requestFlowAiDiagnosis() {
        val state = _uiState.value
        if (!state.kvkkConsent) {
            _uiState.update {
                it.copy(
                    flowAiState = AiUiState.Error(
                        "Yapay zekâ teşhisi için KVKK anonim işleme onayını açmalısın."
                    )
                )
            }
            return
        }
        val selected = state.selectedOptionIndex ?: return
        val question = state.activeFlowQuestion
        val anonymizedReasoning = SecurityUtils.anonymizeForAi(
            rawText = state.studentFlowReasoning,
            activeMember = state.localMember
        )

        viewModelScope.launch {
            _uiState.update { it.copy(flowAiState = AiUiState.Loading) }
            val result = aiRepository.diagnoseFlowAnswer(
                question = question,
                selectedOptionIndex = selected,
                studentReasoning = anonymizedReasoning
            )
            result.fold(
                onSuccess = { diagnosis ->
                    _uiState.update { it.copy(flowAiState = AiUiState.Success(diagnosis)) }
                    recordMisconceptionGap(
                        questionId = question.id,
                        topic = question.topic,
                        misconceptionName = diagnosis.misconceptionName,
                        rootHint = question.rootHint,
                        learningOutcome = question.learningOutcome,
                        source = "akis",
                        aiRepairSummary = diagnosis.cognitiveTrigger
                    )
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            flowAiState = AiUiState.Error(
                                err.message ?: "Yapay zekâ analizi tamamlanamadı."
                            )
                        )
                    }
                }
            )
        }
    }

    // --- kökiz Lab Actions ---

    fun selectLabMode(mode: LabMode) {
        _uiState.update {
            it.copy(
                labMode = mode,
                labAiState = AiUiState.Idle
            )
        }
    }

    fun selectLabQuestion(questionId: String) {
        _uiState.update {
            it.copy(
                selectedLabQuestionId = questionId,
                selectedRuptureStepIndex = 1,
                labAiState = AiUiState.Idle
            )
        }
    }

    fun selectRuptureStep(index: Int) {
        _uiState.update { it.copy(selectedRuptureStepIndex = index) }
    }

    fun updateLabInput(input: String) {
        _uiState.update { it.copy(labStudentInput = input.take(700)) }
    }

    fun openGapInLab(gap: MisconceptionGapDoc) {
        val matchedQuestion = DemoSeedData.demoQuestions.firstOrNull { it.id == gap.questionId }
            ?: DemoSeedData.demoQuestions.firstOrNull { it.topic == gap.topic }
            ?: DemoSeedData.demoQuestions.first()

        _uiState.update {
            it.copy(
                currentDestination = KokizDestination.LAB,
                labMode = LabMode.OTOPSI,
                selectedLabQuestionId = matchedQuestion.id,
                labStudentInput = "Bu soruda '${gap.misconceptionName}' yanılgısına düştüm; kırılma noktamı görmek istiyorum.",
                labAiState = AiUiState.Idle
            )
        }
    }

    fun runLabAnalysis() {
        val state = _uiState.value
        val trialFeature = GuestTrialFeature.forLabMode(state.labMode)
        if (!consumeGuestTrialOrPrompt(trialFeature)) return

        if (!state.kvkkConsent) {
            _uiState.update {
                it.copy(
                    labAiState = AiUiState.Error(
                        "kökiz Lab yapay zekâ analizi için KVKK onayını etkinleştirmen gerekiyor."
                    )
                )
            }
            return
        }
        val question = state.activeLabQuestion
        val stepIndex = if (state.labMode == LabMode.KOPMA) state.selectedRuptureStepIndex else null
        val anonymizedInput = SecurityUtils.anonymizeForAi(
            rawText = state.labStudentInput,
            activeMember = state.localMember
        )

        viewModelScope.launch {
            _uiState.update { it.copy(labAiState = AiUiState.Loading) }
            val result = aiRepository.analyzeLabSession(
                mode = state.labMode,
                question = question,
                studentInput = anonymizedInput,
                selectedStepIndex = stepIndex
            )
            result.fold(
                onSuccess = { diagnosis ->
                    _uiState.update { it.copy(labAiState = AiUiState.Success(diagnosis)) }
                    val summaryText = "${diagnosis.cognitiveTrigger} Karşı örnek: ${diagnosis.counterExample}"
                    if (state.isCloudSynced) {
                        firestoreRepository.addLabSession(
                            mode = state.labMode,
                            topic = question.topic,
                            misconceptionName = diagnosis.misconceptionName,
                            summary = summaryText
                        )
                    } else {
                        val localSession = LabSessionDoc(
                            id = "local_lab_${System.currentTimeMillis()}",
                            userId = state.localMember?.id ?: "guest",
                            mode = state.labMode.key,
                            topic = question.topic,
                            misconceptionName = diagnosis.misconceptionName,
                            summary = summaryText
                        )
                        _uiState.update { s ->
                            s.copy(labSessions = listOf(localSession) + s.labSessions.take(15))
                        }
                    }
                    recordMisconceptionGap(
                        questionId = question.id,
                        topic = question.topic,
                        misconceptionName = diagnosis.misconceptionName,
                        rootHint = question.rootHint,
                        learningOutcome = question.learningOutcome,
                        source = "lab",
                        aiRepairSummary = diagnosis.cognitiveTrigger
                    )
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            labAiState = AiUiState.Error(
                                err.message ?: "kökiz Lab analizi başarısız oldu."
                            )
                        )
                    }
                }
            )
        }
    }

    // --- Derslerim & Sync Actions ---

    fun addUserSubject(
        rawName: String,
        initialHoursRaw: String,
        targetHoursRaw: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val initialHours = initialHoursRaw.replace(',', '.').toDoubleOrNull() ?: 0.0
        val targetHours = targetHoursRaw.replace(',', '.').toDoubleOrNull() ?: 4.0
        val currentCount = _uiState.value.userSubjects.size

        viewModelScope.launch {
            val result = userSubjectRepository.addSubject(
                rawName = rawName,
                initialHours = initialHours,
                targetHours = targetHours,
                existingCount = currentCount
            )
            result.fold(
                onSuccess = { created ->
                    _uiState.update {
                        it.copy(statusBanner = "'${created.name}' dersi eklendi ve grafiklerle senkronize edildi.")
                    }
                    onSuccess()
                },
                onFailure = { err ->
                    onError(err.message ?: "Ders eklenemedi.")
                }
            )
        }
    }

    fun updateUserSubject(
        subjectId: String,
        rawName: String,
        studyHoursRaw: String,
        targetHoursRaw: String,
        colorIndex: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val oldSubject = _uiState.value.userSubjects.firstOrNull { it.id == subjectId }
        val parsedStudy = studyHoursRaw.replace(',', '.').toDoubleOrNull()
        val parsedTarget = targetHoursRaw.replace(',', '.').toDoubleOrNull()
        if (parsedStudy == null || parsedStudy < 0.0) {
            onError("Lütfen geçerli bir çalışma saati gir (0 veya daha büyük).")
            return
        }
        if (parsedTarget == null || parsedTarget < 0.5) {
            onError("Haftalık hedef en az 0.5 saat olmalıdır.")
            return
        }

        viewModelScope.launch {
            val result = userSubjectRepository.updateSubject(
                subjectId = subjectId,
                rawName = rawName,
                studyHours = parsedStudy,
                targetHours = parsedTarget,
                colorIndex = colorIndex
            )
            result.fold(
                onSuccess = { updated ->
                    _uiState.update { state ->
                        val nextIntent = if (
                            oldSubject != null &&
                            state.selectedIntentSubject.equals(oldSubject.name, ignoreCase = true)
                        ) {
                            updated.name
                        } else {
                            state.selectedIntentSubject
                        }
                        val nextEksik = if (
                            oldSubject != null &&
                            state.selectedEksiklerimSubject.equals(oldSubject.name, ignoreCase = true)
                        ) {
                            updated.name
                        } else {
                            state.selectedEksiklerimSubject
                        }
                        state.copy(
                            selectedIntentSubject = nextIntent,
                            selectedEksiklerimSubject = nextEksik,
                            statusBanner = "'${updated.name}' dersi ve hedefi güncellendi."
                        )
                    }
                    onSuccess()
                },
                onFailure = { err ->
                    onError(err.message ?: "Ders güncellenemedi.")
                }
            )
        }
    }

    fun adjustSubjectHours(subjectId: String, deltaHours: Double) {
        val subject = _uiState.value.userSubjects.firstOrNull { it.id == subjectId } ?: return
        val updated = (subject.studyHours + deltaHours).coerceIn(0.0, 500.0)
        viewModelScope.launch {
            userSubjectRepository.updateStudyHours(subjectId, updated)
        }
    }

    fun deleteUserSubject(subject: UserSubject) {
        viewModelScope.launch {
            userSubjectRepository.deleteSubject(subject.id)
            _uiState.update { state ->
                val clearedEksik = if (state.selectedEksiklerimSubject.equals(subject.name, ignoreCase = true)) {
                    null
                } else {
                    state.selectedEksiklerimSubject
                }
                state.copy(
                    selectedEksiklerimSubject = clearedEksik,
                    statusBanner = "'${subject.name}' dersi çıkarıldı ve grafikler güncellendi."
                )
            }
        }
    }

    fun openSubjectInAkis(subjectName: String) {
        _uiState.update {
            it.copy(
                currentDestination = KokizDestination.AKIS,
                selectedIntentSubject = subjectName,
                flowIntentConfirmed = false,
                statusBanner = null
            )
        }
    }

    fun openSubjectInEksiklerim(subjectName: String) {
        _uiState.update {
            it.copy(
                currentDestination = KokizDestination.EKSIKLERIM,
                selectedEksiklerimSubject = subjectName,
                statusBanner = null
            )
        }
    }

    // --- Eksiklerim Actions ---

    fun selectEksiklerimSubject(subject: String?) {
        _uiState.update { it.copy(selectedEksiklerimSubject = subject) }
    }

    fun saveGapNote(gapId: String, noteText: String) {
        viewModelScope.launch {
            gapNoteRepository.saveNote(gapId, noteText)
            _uiState.update {
                it.copy(
                    statusBanner = if (noteText.trim().isEmpty()) {
                        "Kişisel not kaldırıldı."
                    } else {
                        "Kişisel notun kaydedildi."
                    }
                )
            }
        }
    }

    fun selectGapFilter(status: GapStatus?) {
        _uiState.update { it.copy(selectedGapFilter = status) }
    }

    fun setLearningPace(mode: LearningPaceMode) {
        _uiState.update { it.copy(learningPace = mode) }
        viewModelScope.launch {
            localPrefs.setLearningPace(mode)
        }
    }

    fun updateGapStatus(gapId: String, status: GapStatus) {
        val targetGap = _uiState.value.gaps.firstOrNull { it.id == gapId }
        if (_uiState.value.isCloudSynced) {
            viewModelScope.launch {
                val res = firestoreRepository.updateGapStatus(gapId, status)
                if (res.isFailure) {
                    _uiState.update { it.copy(statusBanner = "Durum güncellenemedi.") }
                }
            }
        } else {
            _uiState.update { state ->
                state.copy(
                    gaps = state.gaps.map { gap ->
                        if (gap.id == gapId) gap.copy(status = status.key) else gap
                    }
                )
            }
        }
        if (status == GapStatus.REPAIRED && _uiState.value.notificationsEnabled && targetGap != null) {
            KokizNotificationHelper.postStudyNotification(
                context = appContext,
                notificationId = 1020,
                title = "Kavram yanılgısı onarıldı",
                body = "${targetGap.topic} dersindeki '${targetGap.misconceptionName}' kaydı onarıldı olarak işaretlendi."
            )
        }
    }

    fun deleteGap(gapId: String) {
        if (_uiState.value.isCloudSynced) {
            viewModelScope.launch {
                val res = firestoreRepository.deleteMisconceptionGap(gapId)
                if (res.isFailure) {
                    _uiState.update { it.copy(statusBanner = "Kayıt silinemedi.") }
                }
            }
        } else {
            _uiState.update { state ->
                state.copy(gaps = state.gaps.filterNot { it.id == gapId })
            }
        }
    }

    private fun recordMisconceptionGap(
        questionId: String,
        topic: String,
        misconceptionName: String,
        rootHint: String,
        learningOutcome: String,
        source: String,
        aiRepairSummary: String?
    ) {
        val state = _uiState.value
        val existing = state.gaps.firstOrNull {
            it.questionId == questionId && it.misconceptionName.equals(misconceptionName, ignoreCase = true)
        }

        if (state.isCloudSynced) {
            viewModelScope.launch {
                if (existing != null && existing.id.isNotBlank()) {
                    firestoreRepository.updateGapStatus(
                        gapId = existing.id,
                        status = GapStatus.ACTIVE,
                        aiRepairSummary = aiRepairSummary
                    )
                } else {
                    firestoreRepository.addMisconceptionGap(
                        questionId = questionId,
                        topic = topic,
                        misconceptionName = misconceptionName,
                        rootHint = rootHint,
                        learningOutcome = learningOutcome,
                        source = source,
                        aiRepairSummary = aiRepairSummary
                    )
                }
            }
        } else {
            _uiState.update { s ->
                if (existing != null) {
                    s.copy(
                        gaps = s.gaps.map { gap ->
                            if (gap.id == existing.id) {
                                gap.copy(
                                    status = GapStatus.ACTIVE.key,
                                    aiRepairSummary = aiRepairSummary ?: gap.aiRepairSummary
                                )
                            } else gap
                        }
                    )
                } else {
                    val newGap = MisconceptionGapDoc(
                        id = "local_gap_${System.currentTimeMillis()}",
                        userId = state.localMember?.id ?: "guest",
                        questionId = questionId,
                        topic = topic,
                        misconceptionName = misconceptionName,
                        rootHint = rootHint,
                        learningOutcome = learningOutcome,
                        status = GapStatus.ACTIVE.key,
                        source = source,
                        aiRepairSummary = aiRepairSummary
                    )
                    s.copy(gaps = listOf(newGap) + s.gaps)
                }
            }
        }
    }

    // --- Kütüphane Actions ---

    fun updateLibrarySearch(query: String) {
        _uiState.update { it.copy(librarySearchQuery = query) }
    }

    fun selectLibraryTopic(topic: String?) {
        _uiState.update { it.copy(selectedLibraryTopic = topic) }
    }

    fun toggleLibraryBookmark(entryId: String) {
        val state = _uiState.value
        val updated = if (entryId in state.bookmarkedLibraryIds) {
            state.bookmarkedLibraryIds - entryId
        } else {
            state.bookmarkedLibraryIds + entryId
        }
        _uiState.update { it.copy(bookmarkedLibraryIds = updated) }
        if (state.isCloudSynced) {
            viewModelScope.launch {
                firestoreRepository.updateBookmarks(updated.toList())
            }
        }
    }

    fun resetGuestDemoData() {
        if (_uiState.value.isMemberSignedIn) return
        viewModelScope.launch {
            localPrefs.resetGuestTrials()
            localPrefs.clearSinaptikScores()
        }
        _uiState.update {
            it.copy(
                gaps = DemoSeedData.initialGuestGaps,
                completedQuestionIds = emptySet(),
                labSessions = emptyList(),
                duelBestScore = 0,
                duelCount = 0,
                sinaptik = SinaptikRunState(),
                sinaptikSubjectBestScores = emptyMap(),
                guestUsedFeatures = emptySet(),
                activeGuestLimitPrompt = null,
                answerSubmitted = false,
                selectedOptionIndex = null,
                flowQuestionIndex = 0,
                bookmarkedLibraryIds = setOf("lib_turev_1", "lib_newton_1"),
                statusBanner = "Demo verileri ve misafir deneme hakları başlangıç durumuna sıfırlandı."
            )
        }
    }

    // --- Sinaptik Module Callbacks ---

    fun tryStartFetihRun(): Boolean = consumeGuestTrialOrPrompt(GuestTrialFeature.FETIH)

    fun trySwitch3DScene(): Boolean = consumeGuestTrialOrPrompt(GuestTrialFeature.SAHNE_3D)

    fun startSinaptikRun(
        level: EducationLevel,
        department: String,
        selectedAreas: List<String>
    ) {
        val state = _uiState.value
        val cleanAreas = selectedAreas
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(3)
            .ifEmpty { listOf("İngilizce", "Matematik", "Fizik") }
        val cleanDept = if (level == EducationLevel.UNIVERSITE) department.trim().take(80) else ""

        if (cleanDept.isNotEmpty() && cleanDept != state.universityDepartment) {
            updateUniversityDepartment(cleanDept)
        }

        if (!state.kvkkConsent) {
            _uiState.update {
                it.copy(statusBanner = "Sinaptik sorularını kişiselleştirmek için KVKK anonim işleme onayını açmalısın.")
            }
            return
        }

        if (!tryStartFetihRun()) return

        sinaptikFetchJob?.cancel()
        // Provide immediate playable fallback seed if Gemini takes a moment, OR show crisp loading & launch!
        // Here we fetch fresh Gemini batch 0 directly with a short loading indicator (or fallback if timeout/offline).
        _uiState.update {
            it.copy(
                sinaptik = SinaptikRunState(
                    active = true,
                    finished = false,
                    paused = false,
                    loadingInitial = true,
                    loadingMore = false,
                    level = level,
                    department = cleanDept,
                    selectedAreas = cleanAreas,
                    questions = emptyList(),
                    currentIndex = 0,
                    batchIndex = 0,
                    lives = 3,
                    questionsAnswered = 0,
                    correctCount = 0,
                    score = 0,
                    streak = 0,
                    connections = emptyList(),
                    areaScores = cleanAreas.associateWith { 0 },
                    caughtMisconceptions = emptyList(),
                    selectedOptionIndex = null,
                    lastFeedback = null
                )
            )
        }

        sinaptikFetchJob = viewModelScope.launch {
            val (batch, isFallback) = aiRepository.generateSinaptikBatch(
                educationLevel = level,
                anonymizedDepartment = cleanDept,
                selectedAreas = cleanAreas,
                batchIndex = 0,
                recentQuestionStems = emptyList()
            )
            _uiState.update { current ->
                current.copy(
                    sinaptik = current.sinaptik.copy(
                        loadingInitial = false,
                        questions = batch,
                        batchIndex = 1,
                        usingLocalFallback = isFallback
                    )
                )
            }
        }
    }

    /**
     * Submits the selected answer in Sinaptik.
     * Returns Pair(isCorrect, lifeBonusGranted) so UI can immediately trigger sound + wrong-answer vibration.
     */
    fun submitSinaptikAnswer(optionIndex: Int): Pair<Boolean, Boolean> {
        val run = _uiState.value.sinaptik
        if (!run.active || run.finished || run.paused || run.selectedOptionIndex != null) {
            return false to false
        }
        val q = run.currentQuestion ?: return false to false

        val isCorrect = optionIndex == q.correctIndex
        val newAnswered = run.questionsAnswered + 1
        val nextQuestionNumber = newAnswered

        // Distribute synapses smoothly around the central Brain Core across 3 rings (12 nodes per ring)
        val nodeIndex = run.connections.size
        val ringLayer = nodeIndex / 10
        val goldenStep = 137.508f
        val angleDeg = (nodeIndex * goldenStep) % 360f
        val newNode = SynapseNode(
            id = nodeIndex + 1,
            area = q.area,
            angleDeg = angleDeg,
            ringLayer = ringLayer,
            isDamaged = !isCorrect,
            questionNumber = nextQuestionNumber
        )

        var newLives = if (isCorrect) run.lives else (run.lives - 1).coerceAtLeast(0)
        var lifeBonusGranted = false
        if (newLives > 0 && newAnswered % 5 == 0) {
            newLives += 1
            lifeBonusGranted = true
        }

        val newStreak = if (isCorrect) run.streak + 1 else 0
        val gained = if (isCorrect) 100 + newStreak * 25 else 0
        val newScore = run.score + gained
        val newAreaScores = run.areaScores.toMutableMap().apply {
            this[q.area] = (this[q.area] ?: 0) + gained
        }

        val feedbackText = when {
            isCorrect && lifeBonusGranted ->
                "+$gained Puan  •  Yeni sinaps bağlandı  •  ${newAnswered}. Soru Bonusu: +1 Can"
            isCorrect ->
                "+$gained Puan  •  Yeni sinaps bağlandı (Seri $newStreak)"
            lifeBonusGranted ->
                "Bağlantı hasar aldı: ${q.misconceptionName}  •  ${newAnswered}. Soru Bonusu: +1 Can"
            else ->
                "Bağlantı hasar aldı (-1 Can): ${q.misconceptionName}"
        }

        val updatedCaught = if (isCorrect) {
            run.caughtMisconceptions
        } else {
            (run.caughtMisconceptions + q.misconceptionName).distinct()
        }

        val isGameOver = newLives <= 0

        _uiState.update {
            it.copy(
                sinaptik = it.sinaptik.copy(
                    selectedOptionIndex = optionIndex,
                    lives = newLives,
                    questionsAnswered = newAnswered,
                    correctCount = if (isCorrect) run.correctCount + 1 else run.correctCount,
                    score = newScore,
                    streak = newStreak,
                    connections = run.connections + newNode,
                    areaScores = newAreaScores,
                    caughtMisconceptions = updatedCaught,
                    lastFeedback = feedbackText,
                    lastFeedbackGood = isCorrect,
                    lastLifeBonusAwarded = lifeBonusGranted,
                    finished = isGameOver,
                    active = !isGameOver
                )
            )
        }

        if (!isCorrect) {
            recordArenaMisconception(
                questionId = q.id,
                topic = "${q.area} (${q.educationLevel.displayLabel})",
                misconceptionName = q.misconceptionName,
                rootHint = q.rootHint,
                learningOutcome = q.learningOutcome
            )
        }

        if (isGameOver) {
            recordSinaptikRunScores(
                level = run.level,
                totalScore = newScore,
                areaScores = newAreaScores
            )
        } else {
            maybePrefetchNextSinaptikBatch()
        }

        return isCorrect to lifeBonusGranted
    }

    fun advanceSinaptikQuestion() {
        val state = _uiState.value
        val run = state.sinaptik
        if (run.finished || !run.active) return

        val nextIdx = run.currentIndex + 1
        if (nextIdx >= run.questions.size) {
            // Instant curriculum fallback injection so infinite loop NEVER stalls even while offline
            val emergencyBatch = aiRepository.buildLocalSinaptikFallbackBatch(
                educationLevel = run.level,
                department = run.department,
                selectedAreas = run.selectedAreas,
                batchIndex = run.batchIndex,
                existingStems = run.questions.map { it.question.trim().lowercase() }.toSet()
            )
            _uiState.update {
                it.copy(
                    sinaptik = it.sinaptik.copy(
                        questions = it.sinaptik.questions + emergencyBatch,
                        currentIndex = nextIdx,
                        batchIndex = it.sinaptik.batchIndex + 1,
                        selectedOptionIndex = null,
                        lastFeedback = null,
                        lastLifeBonusAwarded = false
                    )
                )
            }
            maybePrefetchNextSinaptikBatch()
        } else {
            _uiState.update {
                it.copy(
                    sinaptik = it.sinaptik.copy(
                        currentIndex = nextIdx,
                        selectedOptionIndex = null,
                        lastFeedback = null,
                        lastLifeBonusAwarded = false
                    )
                )
            }
            maybePrefetchNextSinaptikBatch()
        }
    }

    private fun maybePrefetchNextSinaptikBatch() {
        val run = _uiState.value.sinaptik
        if (!run.active || run.finished || run.loadingMore) return
        val remaining = run.questions.size - (run.currentIndex + 1)
        if (remaining > 3) return

        val targetBatchIndex = run.batchIndex
        _uiState.update { it.copy(sinaptik = it.sinaptik.copy(loadingMore = true)) }
        viewModelScope.launch {
            val (nextBatch, isFallback) = aiRepository.generateSinaptikBatch(
                educationLevel = run.level,
                anonymizedDepartment = run.department,
                selectedAreas = run.selectedAreas,
                batchIndex = targetBatchIndex,
                recentQuestionStems = run.questions.map { it.question }
            )
            _uiState.update { current ->
                if (!current.sinaptik.active) return@update current
                current.copy(
                    sinaptik = current.sinaptik.copy(
                        loadingMore = false,
                        questions = current.sinaptik.questions + nextBatch,
                        batchIndex = targetBatchIndex + 1,
                        usingLocalFallback = current.sinaptik.usingLocalFallback || isFallback
                    )
                )
            }
        }
    }

    fun setSinaptikPaused(paused: Boolean) {
        _uiState.update {
            it.copy(sinaptik = it.sinaptik.copy(paused = paused))
        }
    }

    fun exitSinaptikToSetup() {
        sinaptikFetchJob?.cancel()
        val run = _uiState.value.sinaptik
        if (run.score > 0) {
            recordSinaptikRunScores(
                level = run.level,
                totalScore = run.score,
                areaScores = run.areaScores
            )
        }
        _uiState.update {
            it.copy(
                sinaptik = SinaptikRunState(
                    level = run.level,
                    department = run.department,
                    selectedAreas = run.selectedAreas
                )
            )
        }
    }

    private fun recordSinaptikRunScores(
        level: EducationLevel,
        totalScore: Int,
        areaScores: Map<String, Int>
    ) {
        recordArenaScore(totalScore)
        viewModelScope.launch {
            localPrefs.recordSinaptikSubjectScore(level.key, "Genel", totalScore)
            areaScores.forEach { (area, areaScore) ->
                if (areaScore > 0) {
                    localPrefs.recordSinaptikSubjectScore(level.key, area, areaScore)
                }
            }
        }
    }

    fun buildSinaptikLeaderboard(
        level: EducationLevel,
        subjectFilter: String
    ): List<SinaptikLeaderboardEntry> {
        val state = _uiState.value
        val key = "${level.key.lowercase()}|${subjectFilter.trim()}"
        val userScore = state.sinaptikSubjectBestScores[key]
            ?: if (subjectFilter.equals("Genel", ignoreCase = true) &&
                (state.localMember?.educationLevel ?: level) == level
            ) {
                state.duelBestScore
            } else {
                0
            }

        val seedHash = "${level.key}_$subjectFilter".hashCode().let { kotlin.math.abs(it) }
        val baseTop = if (subjectFilter.equals("Genel", ignoreCase = true)) {
            if (level == EducationLevel.LISE) listOf(1480, 1190, 940, 680, 420)
            else listOf(1720, 1360, 1080, 790, 510)
        } else {
            if (level == EducationLevel.LISE) listOf(920, 740, 560, 390, 220)
            else listOf(1060, 840, 630, 440, 260)
        }

        val peerHandles = if (level == EducationLevel.LISE) {
            listOf("E.K. • Lise", "Z.T. • Lise", "M.A. • Lise", "B.Y. • Lise", "D.S. • Lise")
        } else {
            listOf("K.Ö. • Üniversite", "S.N. • Üniversite", "C.B. • Üniversite", "İ.D. • Üniversite", "T.E. • Üniversite")
        }

        val peers = baseTop.mapIndexed { idx, base ->
            val jitter = ((seedHash + idx * 37) % 55) - 25
            SinaptikLeaderboardEntry(
                rank = 0,
                displayName = peerHandles[(idx + seedHash) % peerHandles.size],
                score = (base + jitter).coerceAtLeast(100),
                level = level,
                subject = subjectFilter,
                isCurrentUser = false
            )
        }

        val userDisplay = if (state.isMemberSignedIn) {
            "Sen (${state.memberDisplayShort})"
        } else {
            "Sen (Misafir)"
        }
        val combined = (peers + SinaptikLeaderboardEntry(
            rank = 0,
            displayName = userDisplay,
            score = userScore,
            level = level,
            subject = subjectFilter,
            isCurrentUser = true
        )).sortedWith(
            compareByDescending<SinaptikLeaderboardEntry> { it.score }
                .thenByDescending { it.isCurrentUser }
        )

        return combined.mapIndexed { idx, entry ->
            entry.copy(rank = idx + 1)
        }
    }

    fun recordArenaScore(score: Int) {
        val state = _uiState.value
        val newBest = maxOf(state.duelBestScore, score)
        val newCount = state.duelCount + 1
        _uiState.update {
            it.copy(
                duelBestScore = newBest,
                duelCount = newCount
            )
        }
        if (state.isCloudSynced) {
            viewModelScope.launch {
                firestoreRepository.recordDuelResult(newBest.toLong(), newCount.toLong())
            }
        }
    }

    fun recordArenaMisconception(
        questionId: String,
        topic: String,
        misconceptionName: String,
        rootHint: String,
        learningOutcome: String
    ) {
        recordMisconceptionGap(
            questionId = questionId,
            topic = topic,
            misconceptionName = misconceptionName,
            rootHint = rootHint,
            learningOutcome = learningOutcome,
            source = "fetih",
            aiRepairSummary = "Sinaptik modülünde tespit edildi: $rootHint"
        )
    }

    // --- kökiz Sohbet (Gemini Multi-Turn Chat) Actions ---

    fun selectChatRole(role: ChatRole) {
        if (_uiState.value.selectedChatRole == role) return
        chatStreamJob?.cancel()
        _uiState.update {
            it.copy(
                selectedChatRole = role,
                chatIsStreaming = false,
                chatMessages = listOf(
                    ChatMessage(
                        id = "welcome_${role.key}_${System.currentTimeMillis()}",
                        isFromUser = false,
                        text = "${role.title} modu aktif (${role.badge}). Kişisel kimlik bilgisi paylaşmadan kavram sorularını sorabilirsin.",
                        roleTitle = role.title
                    )
                )
            )
        }
    }

    fun updateChatInput(text: String) {
        _uiState.update { it.copy(chatInput = text.take(1200)) }
    }

    fun clearChat() {
        chatStreamJob?.cancel()
        val role = _uiState.value.selectedChatRole
        _uiState.update {
            it.copy(
                chatIsStreaming = false,
                chatInput = "",
                chatMessages = listOf(
                    ChatMessage(
                        id = "welcome_clear_${System.currentTimeMillis()}",
                        isFromUser = false,
                        text = "Sohbet geçmişi temizlendi. ${role.title} olarak yeni bir kavram sorusuyla devam edebiliriz.",
                        roleTitle = role.title
                    )
                )
            )
        }
    }

    fun retryChatMessage(failedMessageId: String, prompt: String) {
        if (_uiState.value.chatIsStreaming) return
        // Remove the failed error bubble (and its immediate preceding user bubble if it matches) so retry looks clean
        _uiState.update { current ->
            val mutable = current.chatMessages.toMutableList()
            val errIndex = mutable.indexOfFirst { it.id == failedMessageId }
            if (errIndex >= 0) {
                mutable.removeAt(errIndex)
                if (errIndex - 1 >= 0 && mutable[errIndex - 1].isFromUser && mutable[errIndex - 1].text == prompt) {
                    mutable.removeAt(errIndex - 1)
                }
            }
            current.copy(chatMessages = mutable)
        }
        sendChatMessage(prompt)
    }

    fun sendChatMessage(rawPrompt: String) {
        val state = _uiState.value
        val prompt = SecurityUtils.sanitizeFreeText(rawPrompt, maxLength = 1200)
        if (prompt.isEmpty() || state.chatIsStreaming) return

        // Pre-check guest limit without consuming credit yet (credit is only consumed on successful reply)
        if (state.hasUsedGuestTrial(GuestTrialFeature.SOHBET)) {
            promptGuestLimitFor(GuestTrialFeature.SOHBET)
            return
        }

        if (!state.kvkkConsent) {
            _uiState.update {
                it.copy(statusBanner = "kökiz Sohbet için KVKK anonim işleme onayını açmalısın.")
            }
            return
        }

        val anonymizedPrompt = SecurityUtils.anonymizeForAi(
            rawText = prompt,
            activeMember = state.localMember
        )

        val role = state.selectedChatRole
        val priorHistory = state.chatMessages.map { msg ->
            if (msg.isFromUser) {
                msg.copy(text = SecurityUtils.anonymizeForAi(msg.text, state.localMember))
            } else msg
        }
        val userMsgId = "user_${System.currentTimeMillis()}"
        val botMsgId = "bot_${System.currentTimeMillis() + 1}"

        _uiState.update {
            it.copy(
                chatInput = "",
                chatIsStreaming = true,
                chatMessages = it.chatMessages + listOf(
                    ChatMessage(id = userMsgId, isFromUser = true, text = prompt),
                    ChatMessage(
                        id = botMsgId,
                        isFromUser = false,
                        text = "",
                        roleTitle = role.title,
                        isStreaming = true
                    )
                )
            )
        }

        chatStreamJob?.cancel()
        chatStreamJob = viewModelScope.launch {
            try {
                chatRepository.streamReply(
                    role = role,
                    history = priorHistory,
                    userPrompt = anonymizedPrompt
                ).collect { accumulated ->
                    _uiState.update { current ->
                        current.copy(
                            chatMessages = current.chatMessages.map { msg ->
                                if (msg.id == botMsgId) {
                                    msg.copy(text = accumulated, isStreaming = true)
                                } else msg
                            }
                        )
                    }
                }
                _uiState.update { current ->
                    current.copy(
                        chatIsStreaming = false,
                        chatMessages = current.chatMessages.map { msg ->
                            if (msg.id == botMsgId) msg.copy(isStreaming = false) else msg
                        }
                    )
                }
                // Consume the guest single-trial credit only after a valid reply succeeds
                if (!_uiState.value.isMemberSignedIn) {
                    _uiState.update {
                        it.copy(guestUsedFeatures = it.guestUsedFeatures + GuestTrialFeature.SOHBET.key)
                    }
                    localPrefs.markGuestFeatureUsed(GuestTrialFeature.SOHBET.key)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Chat stream failed", e)
                val baseErr = e.message ?: "Yanıt alınamadı. Lütfen tekrar dene."
                val fallbackTip = "\n\nÇevrimdışı ipucu: Sorudaki temel kavramı ve neden o adımı seçtiğini tek cümlede yazıp tekrar dene veya kökiz Kütüphane kartlarını incele."
                _uiState.update { current ->
                    current.copy(
                        chatIsStreaming = false,
                        chatMessages = current.chatMessages.map { msg ->
                            if (msg.id == botMsgId) {
                                msg.copy(
                                    text = baseErr + fallbackTip,
                                    isStreaming = false,
                                    isError = true,
                                    retryPrompt = prompt
                                )
                            } else msg
                        }
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        chatStreamJob?.cancel()
        detachCloudListeners()
    }
}
