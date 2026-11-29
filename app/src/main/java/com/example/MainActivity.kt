package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.configureAppCheck
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.firebase.signOutFromGoogle
import com.example.data.local.KokizLocalDatabase
import com.example.data.model.AuthSheetTab
import com.example.data.model.GapStatus
import com.example.data.model.KokizDestination
import com.example.data.model.KokizThemeMode
import com.example.data.model.LegalDocumentType
import com.example.data.notifications.KokizNotificationHelper
import com.example.data.repository.GapNoteRepository
import com.example.data.repository.KokizAiRepository
import com.example.data.repository.KokizChatRepository
import com.example.data.repository.KokizFirestoreRepository
import com.example.data.repository.LocalMemberRepository
import com.example.data.repository.LocalPreferencesRepository
import com.example.data.repository.StudyProgramRepository
import com.example.data.repository.UserSubjectRepository
import com.example.ui.components.GuestTrialLimitSheet
import com.example.ui.components.KokizAuthSheet
import com.example.ui.components.KokizBackdrop
import com.example.ui.components.KokizDrawerSheetContent
import com.example.ui.components.KokizTopBar
import com.example.ui.components.LegalDocumentSheet
import com.example.ui.screens.AkisScreen
import com.example.ui.screens.AyarlarScreen
import com.example.ui.screens.DerslerimScreen
import com.example.ui.screens.EksiklerimScreen
import com.example.ui.screens.SinaptikScreen
import com.example.ui.screens.KokizChatScreen
import com.example.ui.screens.KokizLabScreen
import com.example.ui.screens.KokizLaunchWelcomeScreen
import com.example.ui.screens.KutuphaneScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.ProfilScreen
import com.example.ui.screens.Scene3DScreen
import com.example.ui.screens.YardimKvkkScreen
import com.example.ui.theme.KokizTheme
import com.example.viewmodel.KokizViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModel, or Firebase call
        configureAppCheck(this, intent)

        // STEP 2: Ensure notification channel exists for Android 8+
        KokizNotificationHelper.ensureChannel(this)

        // STEP 3: Default Pure Black dark edge-to-edge system bar styling (updated dynamically on theme switch)
        applyEdgeToEdgeTheme(isDark = KokizThemeMode.PURE_BLACK.isDark)

        setContent {
            KokizAppRoot(
                onThemeChanged = { isDark -> applyEdgeToEdgeTheme(isDark) }
            )
        }
    }

    private fun applyEdgeToEdgeTheme(isDark: Boolean) {
        if (isDark) {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
            )
        } else {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            )
        }
    }
}

@Composable
private fun KokizAppRoot(
    onThemeChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val auth = remember(context) {
        runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            if (FirebaseApp.getApps(context).isNotEmpty()) Firebase.auth else null
        }.getOrNull()
    }
    val authFlow = remember(auth) { auth?.authStateFlow() ?: flowOf(null) }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = auth?.currentUser)

    val viewModel: KokizViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val cloudDb = runCatching {
                    if (FirebaseApp.getApps(app).isEmpty()) {
                        FirebaseApp.initializeApp(app)
                    }
                    if (FirebaseApp.getApps(app).isNotEmpty()) {
                        val databaseId = app.getString(R.string.firestore_database_id)
                        FirebaseFirestore.getInstance(databaseId)
                    } else {
                        null
                    }
                }.getOrNull()
                val localPrefs = LocalPreferencesRepository(app)
                val localDb = KokizLocalDatabase.getInstance(app)
                KokizViewModel(
                    appContext = app.applicationContext,
                    firestoreRepository = KokizFirestoreRepository(db = cloudDb, auth = auth),
                    aiRepository = KokizAiRepository(),
                    chatRepository = KokizChatRepository(),
                    localMemberRepository = LocalMemberRepository(
                        memberDao = localDb.localMemberDao(),
                        localPrefs = localPrefs
                    ),
                    studyProgramRepository = StudyProgramRepository(localDb.studyProgramDao()),
                    userSubjectRepository = UserSubjectRepository(localDb.userSubjectDao()),
                    gapNoteRepository = GapNoteRepository(localDb.gapNoteDao()),
                    localPrefs = localPrefs
                )
            }
        }
    )

    // Silent Credential Manager auto sign-in attempt on launch (optional cloud sync; guest stays active if none)
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = { },
            onUnauthenticated = { }
        )
    }

    // Bind or detach Firestore snapshot listeners strictly based on authenticated UID
    LaunchedEffect(currentUser?.uid) {
        viewModel.onAuthStateChanged(currentUser?.uid)
    }

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.themeMode) {
        onThemeChanged(state.themeMode.isDark)
    }

    KokizTheme(themeMode = state.themeMode) {
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val snackbarHostState = remember { SnackbarHostState() }

        var showAuthSheet by remember { mutableStateOf(false) }
        var authSheetTab by remember { mutableStateOf(AuthSheetTab.REGISTER) }
        var googleAuthLoading by remember { mutableStateOf(false) }
        var googleAuthError by remember { mutableStateOf<String?>(null) }
        var activeLegalDoc by remember { mutableStateOf<LegalDocumentType?>(null) }

        fun openAuth(tab: AuthSheetTab) {
            authSheetTab = tab
            googleAuthError = null
            viewModel.clearLocalAuthError()
            showAuthSheet = true
        }

        LaunchedEffect(state.statusBanner) {
            val msg = state.statusBanner
            if (!msg.isNullOrBlank()) {
                snackbarHostState.showSnackbar(msg)
                viewModel.dismissBanner()
            }
        }

        // Handle system Back press cleanly: close drawer first, or return to Ana Menü from sub-screens
        BackHandler(enabled = drawerState.isOpen) {
            scope.launch { drawerState.close() }
        }
        BackHandler(
            enabled = state.hasPassedLaunchWelcome &&
                !drawerState.isOpen &&
                state.currentDestination != KokizDestination.ANA_MENU
        ) {
            viewModel.navigateTo(KokizDestination.ANA_MENU)
        }

        val activeGapCount = remember(state.gaps) {
            state.gaps.count { GapStatus.fromKey(it.status) != GapStatus.REPAIRED }
        }

        AnimatedContent(
            targetState = state.hasPassedLaunchWelcome,
            transitionSpec = {
                (fadeIn(animationSpec = tween(520, easing = FastOutSlowInEasing)) +
                    slideInVertically(animationSpec = tween(520, easing = FastOutSlowInEasing)) { it / 16 }) togetherWith
                    (fadeOut(animationSpec = tween(360, easing = FastOutSlowInEasing)) +
                        scaleOut(targetScale = 0.98f, animationSpec = tween(360, easing = FastOutSlowInEasing)))
            },
            label = "kokiz_launch_welcome_transition"
        ) { hasPassedWelcome ->
            if (!hasPassedWelcome) {
                KokizBackdrop {
                    KokizLaunchWelcomeScreen(
                        isSignedIn = state.isMemberSignedIn,
                        userSubjects = state.userSubjects,
                        onFinishToHome = { viewModel.dismissLaunchWelcome() },
                        onStartSignUp = {
                            viewModel.dismissLaunchWelcome()
                            openAuth(AuthSheetTab.REGISTER)
                        },
                        onNavigateToDestination = { destination ->
                            viewModel.dismissLaunchWelcome()
                            if (destination == KokizDestination.PROFIL) {
                                viewModel.openProfile(0)
                            } else {
                                viewModel.navigateTo(destination)
                            }
                        }
                    )
                }
            } else {
                ModalNavigationDrawer(
                    drawerState = drawerState,
                    gesturesEnabled = true,
                    drawerContent = {
                        KokizDrawerSheetContent(
                            currentDestination = state.currentDestination,
                            isSignedIn = state.isMemberSignedIn,
                            localMember = state.localMember,
                            isCloudSynced = state.isCloudSynced,
                            activeGapCount = activeGapCount,
                            onSelectDestination = { destination ->
                                if (destination == KokizDestination.PROFIL) {
                                    viewModel.openProfile(0)
                                } else {
                                    viewModel.navigateTo(destination)
                                }
                                scope.launch { drawerState.close() }
                            },
                            onOpenAuthSheet = {
                                openAuth(AuthSheetTab.REGISTER)
                                scope.launch { drawerState.close() }
                            },
                            onCloseDrawer = {
                                scope.launch { drawerState.close() }
                            }
                        )
                    }
                ) {
                    KokizBackdrop {
                        Scaffold(
                            containerColor = ComposeColor.Transparent,
                            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                            topBar = {
                                KokizTopBar(
                                    currentDestination = state.currentDestination,
                                    themeMode = state.themeMode,
                                    isSignedIn = state.isMemberSignedIn,
                                    memberBadgeLabel = state.memberDisplayShort,
                                    avatarPath = state.activeAvatarPath,
                                    memberInitials = state.memberInitials,
                                    onOpenDrawer = { scope.launch { drawerState.open() } },
                                    onToggleTheme = { viewModel.cycleThemeMode() },
                                    onOpenProfileClick = { viewModel.openProfile(0) },
                                    onSignUpClick = { openAuth(AuthSheetTab.REGISTER) },
                                    onSignInClick = { openAuth(AuthSheetTab.LOGIN) }
                                )
                            }
                        ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = state.currentDestination,
                            transitionSpec = {
                                (fadeIn(animationSpec = tween(260, easing = FastOutSlowInEasing)) +
                                    slideInVertically(animationSpec = tween(260, easing = FastOutSlowInEasing)) { it / 28 }) togetherWith
                                    fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing))
                            },
                            label = "kokiz_screen_transition"
                        ) { destination ->
                            when (destination) {
                                KokizDestination.ANA_MENU -> LandingScreen(
                                    kvkkConsent = state.kvkkConsent,
                                    analyticsCookiesEnabled = state.analyticsCookiesEnabled,
                                    isSignedIn = state.isMemberSignedIn,
                                    localMember = state.localMember,
                                    userSubjects = state.userSubjects,
                                    onStartLearning = { viewModel.navigateTo(KokizDestination.AKIS) },
                                    onNavigate = { target ->
                                        if (target == KokizDestination.PROFIL) {
                                            viewModel.openProfile(0)
                                        } else {
                                            viewModel.navigateTo(target)
                                        }
                                    },
                                    onSignUpClick = { openAuth(AuthSheetTab.REGISTER) },
                                    onSignInClick = { openAuth(AuthSheetTab.LOGIN) },
                                    onToggleKvkkConsent = { viewModel.setKvkkConsent(it) },
                                    onOpenLegalDocument = { activeLegalDoc = it }
                                )

                                KokizDestination.DERSLERIM -> DerslerimScreen(
                                    state = state,
                                    onAddSubject = { name, initialHours, targetHours, onDone, onErr ->
                                        viewModel.addUserSubject(name, initialHours, targetHours, onDone, onErr)
                                    },
                                    onEditSubject = { subjectId, name, studyHours, targetHours, colorIndex, onDone, onErr ->
                                        viewModel.updateUserSubject(
                                            subjectId = subjectId,
                                            rawName = name,
                                            studyHoursRaw = studyHours,
                                            targetHoursRaw = targetHours,
                                            colorIndex = colorIndex,
                                            onSuccess = onDone,
                                            onError = onErr
                                        )
                                    },
                                    onAdjustHours = { id, delta ->
                                        viewModel.adjustSubjectHours(id, delta)
                                    },
                                    onResetHours = { id ->
                                        viewModel.resetSubjectHours(id)
                                    },
                                    onDeleteSubject = { subject ->
                                        viewModel.deleteUserSubject(subject)
                                    },
                                    onOpenInAkis = { subjectName ->
                                        viewModel.openSubjectInAkis(subjectName)
                                    },
                                    onOpenInEksiklerim = { subjectName ->
                                        viewModel.openSubjectInEksiklerim(subjectName)
                                    }
                                )

                                KokizDestination.PROFIL -> ProfilScreen(
                                    state = state,
                                    initialTab = state.profileInitialTab,
                                    onPickAvatarUri = { uri -> viewModel.saveProfileAvatarFromUri(uri) },
                                    onUpdateProfileDetails = { ageRaw, school, level, dept ->
                                        viewModel.updateEducationProfile(ageRaw, school, level, dept)
                                    },
                                    onOpenAuthSheet = { openAuth(AuthSheetTab.REGISTER) },
                                    onSaveProgramItem = { id, day, time, subject, topic, note ->
                                        viewModel.saveStudyProgramItem(id, day, time, subject, topic, note)
                                    },
                                    onToggleProgramCompleted = { id, completed ->
                                        viewModel.toggleProgramItemCompleted(id, completed)
                                    },
                                    onDeleteProgramItem = { id -> viewModel.deleteProgramItem(id) },
                                    onGenerateAiProgram = { goal -> viewModel.generateAiStudyProgram(goal) },
                                    onSetNotificationsEnabled = { enabled, granted ->
                                        viewModel.setNotificationsEnabled(enabled, granted)
                                    },
                                    onSetReminderTime = { time -> viewModel.setReminderTime(time) },
                                    onSendReminderPreview = { viewModel.sendStudyReminderPreview() },
                                    onOpenDerslerim = { viewModel.navigateTo(KokizDestination.DERSLERIM) }
                                )

                                KokizDestination.AKIS -> AkisScreen(
                                    state = state,
                                    onSelectSubMode = { viewModel.selectAkisSubMode(it) },
                                    onContinuousTopicChanged = { viewModel.updateContinuousTopicPrompt(it) },
                                    onStartContinuous = { viewModel.startContinuousAkis(it) },
                                    onSelectContinuousOption = { viewModel.selectContinuousOption(it) },
                                    onContinuousReasoningChanged = { viewModel.updateContinuousReasoning(it) },
                                    onSubmitContinuousAnswer = { viewModel.submitContinuousAnswer() },
                                    onRequestContinuousAiDiagnosis = { viewModel.requestContinuousAiDiagnosis() },
                                    onNextContinuousQuestion = { viewModel.nextContinuousQuestion() },
                                    onFinishContinuous = { viewModel.finishContinuousAkis() },
                                    onResetContinuous = { viewModel.resetContinuousAkis() },
                                    onQuickScanScopeChanged = { viewModel.updateQuickScanScope(it) },
                                    onStartQuickScan = { viewModel.startQuickScan(it) },
                                    onSelectQuickScanOption = { viewModel.selectQuickScanOption(it) },
                                    onNextQuickScanOrFinish = { viewModel.nextQuickScanQuestionOrFinish() },
                                    onResetQuickScan = { viewModel.resetQuickScan() },
                                    onOpenQuestionInLab = { question ->
                                        viewModel.openQuestionInLab(question)
                                    },
                                    onGoToEksiklerim = { viewModel.navigateTo(KokizDestination.EKSIKLERIM) },
                                    onShowMessage = { msg -> viewModel.showBanner(msg) },
                                    onOpenSignUp = { openAuth(AuthSheetTab.REGISTER) }
                                )

                                KokizDestination.LAB -> KokizLabScreen(
                                    state = state,
                                    onSelectMode = { viewModel.selectLabMode(it) },
                                    onTopicPromptChanged = { viewModel.updateLabTopicPrompt(it) },
                                    onGenerateScenario = { viewModel.generateCustomLabScenario(it) },
                                    onClearScenario = { viewModel.clearCustomLabScenario() },
                                    onSelectQuestion = { viewModel.selectLabQuestion(it) },
                                    onSelectRuptureStep = { viewModel.selectRuptureStep(it) },
                                    onInputChanged = { viewModel.updateLabInput(it) },
                                    onRunAnalysis = { viewModel.runLabAnalysis() },
                                    onEnableKvkkConsent = { viewModel.setKvkkConsent(true) },
                                    onOpenSignUp = { openAuth(AuthSheetTab.REGISTER) }
                                )

                                KokizDestination.SAHNE_3D -> Scene3DScreen(
                                    state = state,
                                    onPromptChanged = { viewModel.updateScene3DPrompt(it) },
                                    onGenerateScene = { viewModel.generateDynamic3DScene(it) }
                                )

                                KokizDestination.SOHBET -> KokizChatScreen(
                                    state = state,
                                    onSelectRole = { viewModel.selectChatRole(it) },
                                    onInputChanged = { viewModel.updateChatInput(it) },
                                    onSendMessage = { viewModel.sendChatMessage(it) },
                                    onRetryMessage = { id, prompt -> viewModel.retryChatMessage(id, prompt) },
                                    onClearChat = { viewModel.clearChat() },
                                    onSaveMessageToProgram = { text -> viewModel.saveChatMessageToProgram(text) },
                                    onEnableKvkkConsent = { viewModel.setKvkkConsent(true) },
                                    onOpenSignUp = { openAuth(AuthSheetTab.REGISTER) }
                                )

                                KokizDestination.EKSIKLERIM -> EksiklerimScreen(
                                    state = state,
                                    onSelectSubjectFilter = { viewModel.selectEksiklerimSubject(it) },
                                    onSelectFilter = { viewModel.selectGapFilter(it) },
                                    onSelectLearningPace = { viewModel.setLearningPace(it) },
                                    onUpdateStatus = { id, status -> viewModel.updateGapStatus(id, status) },
                                    onDeleteGap = { id -> viewModel.deleteGap(id) },
                                    onSaveGapNote = { gapId, noteText -> viewModel.saveGapNote(gapId, noteText) },
                                    onOpenInLab = { gap -> viewModel.openGapInLab(gap) },
                                    onGoToAkis = { viewModel.navigateTo(KokizDestination.AKIS) },
                                    onShowMessage = { msg -> viewModel.showBanner(msg) }
                                )

                                KokizDestination.FETIH -> SinaptikScreen(
                                    state = state,
                                    onStartRun = { level, dept, areas ->
                                        viewModel.startSinaptikRun(level, dept, areas)
                                    },
                                    onSubmitAnswer = { idx -> viewModel.submitSinaptikAnswer(idx) },
                                    onTimeoutQuestion = { viewModel.timeoutSinaptikQuestion() },
                                    onNextQuestion = { viewModel.advanceSinaptikQuestion() },
                                    onSetPaused = { paused -> viewModel.setSinaptikPaused(paused) },
                                    onExitToSetup = { viewModel.exitSinaptikToSetup() },
                                    onUpdateDepartment = { dept -> viewModel.updateUniversityDepartment(dept) },
                                    onBuildLeaderboard = { level, subject ->
                                        viewModel.buildSinaptikLeaderboard(level, subject)
                                    },
                                    onOpenSignUp = { openAuth(AuthSheetTab.REGISTER) },
                                    onGoToEksiklerim = { viewModel.navigateTo(KokizDestination.EKSIKLERIM) }
                                )

                                KokizDestination.KUTUPHANE -> KutuphaneScreen(
                                    state = state,
                                    onSearchChanged = { viewModel.updateLibrarySearch(it) },
                                    onSelectTopic = { viewModel.selectLibraryTopic(it) },
                                    onToggleBookmark = { viewModel.toggleLibraryBookmark(it) }
                                )

                                KokizDestination.YARDIM_KVKK -> YardimKvkkScreen(
                                    kvkkConsent = state.kvkkConsent,
                                    analyticsCookiesEnabled = state.analyticsCookiesEnabled,
                                    onToggleKvkkConsent = { viewModel.setKvkkConsent(it) },
                                    onOpenLegalDocument = { activeLegalDoc = it }
                                )

                                KokizDestination.AYARLAR -> AyarlarScreen(
                                    state = state,
                                    onSelectThemeMode = { mode -> viewModel.setThemeMode(mode) },
                                    onSetNotificationsEnabled = { enabled, granted ->
                                        viewModel.setNotificationsEnabled(enabled, granted)
                                    },
                                    onOpenProfile = { viewModel.openProfile(0) },
                                    onToggleKvkkConsent = { viewModel.setKvkkConsent(it) },
                                    onOpenAuthSheet = { openAuth(AuthSheetTab.REGISTER) },
                                    onOpenLegalDocument = { activeLegalDoc = it },
                                    onResetGuestDemo = { viewModel.resetGuestDemoData() }
                                )
                            }
                        }
                    }
                }
            }
        }
            }
        }

        // Non-intrusive Guest 1-Trial Limit Invitation Sheet
        state.activeGuestLimitPrompt?.let { limitedFeature ->
            GuestTrialLimitSheet(
                feature = limitedFeature,
                onSignUpClick = {
                    viewModel.dismissGuestLimitPrompt()
                    openAuth(AuthSheetTab.REGISTER)
                },
                onSignInClick = {
                    viewModel.dismissGuestLimitPrompt()
                    openAuth(AuthSheetTab.LOGIN)
                },
                onDismiss = { viewModel.dismissGuestLimitPrompt() }
            )
        }

        // Registration / Login / Account Management Bottom Sheet
        if (showAuthSheet) {
            KokizAuthSheet(
                initialTab = authSheetTab,
                isSignedIn = state.isMemberSignedIn,
                localMember = state.localMember,
                isCloudSynced = state.isCloudSynced,
                isLoading = state.localAuthLoading || googleAuthLoading,
                errorMessage = state.localAuthError ?: googleAuthError,
                onDismiss = {
                    googleAuthLoading = false
                    showAuthSheet = false
                },
                onRegisterLocal = { first, last, mail, pass, ageRaw, school, level, kvkk, dept ->
                    googleAuthError = null
                    viewModel.registerLocalMember(
                        firstName = first,
                        lastName = last,
                        email = mail,
                        password = pass,
                        ageRaw = ageRaw,
                        schoolName = school,
                        educationLevel = level,
                        kvkkAccepted = kvkk,
                        universityDepartment = dept,
                        onSuccess = { showAuthSheet = false }
                    )
                },
                onLoginLocal = { mail, pass ->
                    googleAuthError = null
                    viewModel.loginLocalMember(
                        email = mail,
                        password = pass,
                        onSuccess = { showAuthSheet = false }
                    )
                },
                onGoogleSignIn = {
                    googleAuthLoading = true
                    googleAuthError = null
                    viewModel.clearLocalAuthError()
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                        onAuthSuccess = {
                            googleAuthLoading = false
                            showAuthSheet = false
                            viewModel.showBanner("Google hesabınla güvenli giriş yapıldı.")
                        },
                        onAuthError = { msg ->
                            googleAuthLoading = false
                            googleAuthError = msg
                        },
                        onAuthCancelled = {
                            googleAuthLoading = false
                        }
                    )
                },
                onSignOut = {
                    viewModel.logoutLocalMember()
                    if (state.isCloudSynced) {
                        viewModel.detachCloudListeners()
                        signOutFromGoogle(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = {
                                showAuthSheet = false
                                viewModel.showBanner("Oturum güvenli biçimde kapatıldı.")
                            }
                        )
                    } else {
                        showAuthSheet = false
                    }
                },
                onOpenProfile = {
                    showAuthSheet = false
                    viewModel.openProfile(0)
                },
                onContinueGuest = {
                    showAuthSheet = false
                    viewModel.showBanner("Misafir modunda her aracı 1 kez ücretsiz deneyebilirsin.")
                },
                onOpenLegalDocument = { doc ->
                    activeLegalDoc = doc
                },
                onClearError = {
                    googleAuthError = null
                    viewModel.clearLocalAuthError()
                }
            )
        }

        // Readable Legal Document & Cookie Preferences Modal
        activeLegalDoc?.let { doc ->
            LegalDocumentSheet(
                documentType = doc,
                analyticsCookiesEnabled = state.analyticsCookiesEnabled,
                onToggleAnalyticsCookies = { viewModel.setAnalyticsCookies(it) },
                onDismiss = { activeLegalDoc = null }
            )
        }
    }
}

