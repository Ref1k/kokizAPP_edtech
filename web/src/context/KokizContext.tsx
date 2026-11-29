import React, { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { User } from 'firebase/auth';
import {
  AiDiagnosisResult,
  AkisSubMode,
  AuthSheetTab,
  CHAT_ROLE_META,
  ChatMessage,
  ChatRoleKey,
  Dynamic3DSceneSpec,
  DynamicLabScenario,
  EducationLevel,
  GapStatus,
  GuestTrialFeatureKey,
  KokizDestination,
  KokizThemeMode,
  LabMode,
  LabSessionDoc,
  LearningPaceMode,
  LegalDocumentType,
  LocalMemberProfile,
  MisconceptionGapDoc,
  QuestionCard,
  QuickScanDeficiency,
  QuickScanReport,
  SinaptikLeaderboardEntry,
  SinaptikQuestion,
  StudyProgramItem,
  SubjectProgressSummary,
  SynapseNode,
  trialFeatureForLabMode,
  UserSubject
} from '../types/kokiz';
import {
  DEFAULT_3D_SCENE,
  DEMO_QUESTIONS,
  INITIAL_GUEST_GAPS,
  INITIAL_PROGRAM_ITEMS,
  INITIAL_SUBJECTS,
  SINAPTIK_LISE_AREAS,
  universityAreasFor
} from '../data/seedData';
import {
  addCloudGap,
  addCloudLabSession,
  deleteCloudGap,
  ensureCloudUserProfile,
  isFirebaseWebConfigured,
  observeCloudGaps,
  observeCloudLabSessions,
  observeCloudProfile,
  signInWithGooglePopup,
  signOutFirebase,
  subscribeAuth,
  updateCloudGapStatus,
  updateCloudProfileFields
} from '../services/firebase';
import {
  analyzeLabModeAi,
  diagnoseFlowAnswerAi,
  generate3DSceneAi,
  generateAiStudyProgramAi,
  generateAkisQuestionBatchAi,
  generateChatReplyAi,
  generateLabScenarioAi,
  generateSinaptikQuestionAi
} from '../services/ai';
import { kokizAudio } from '../services/audio';
import {
  anonymizeForAi,
  hashPasswordPbkdf2,
  isValidEmail,
  isValidPassword,
  maskEmail,
  sanitizeFreeText,
  verifyPasswordPbkdf2
} from '../services/security';

interface ScopedLocalStore {
  subjects: UserSubject[];
  programItems: StudyProgramItem[];
  gapNotes: Record<string, string>;
  gaps: MisconceptionGapDoc[];
  labSessions: LabSessionDoc[];
  universityDepartment: string;
  sinaptikBestByLevelSubject: Record<string, number>;
  educationLevel: EducationLevel;
  completedQuestionIds: string[];
  bookmarkedTopicIds: string[];
  learningPace: LearningPaceMode;
}

const PREFS_KEY = 'kokiz_web_prefs_v2';
const LOCAL_CRED_KEY = 'kokiz_local_member_credential_v1';
const LOCAL_SESSION_KEY = 'kokiz_local_session_active_v1';
const REMEMBER_ME_KEY = 'kokiz_remember_me_v1';

interface StoredLocalCredential {
  profile: LocalMemberProfile;
  saltB64: string;
  hashB64: string;
}

interface GlobalPrefs {
  themeMode: KokizThemeMode;
  kvkkConsent: boolean;
  analyticsCookiesEnabled: boolean;
  soundEnabled: boolean;
  ttsEnabled: boolean;
  vibrationEnabled: boolean;
  notificationsEnabled: boolean;
  reminderTime: string;
  guestUsedFeatures: GuestTrialFeatureKey[];
}

const DEFAULT_PREFS: GlobalPrefs = {
  themeMode: 'pure_black',
  kvkkConsent: true,
  analyticsCookiesEnabled: false,
  soundEnabled: true,
  ttsEnabled: true,
  vibrationEnabled: true,
  notificationsEnabled: false,
  reminderTime: '20:00',
  guestUsedFeatures: []
};

function readPrefs(): GlobalPrefs {
  try {
    const raw = localStorage.getItem(PREFS_KEY);
    if (!raw) return DEFAULT_PREFS;
    return { ...DEFAULT_PREFS, ...(JSON.parse(raw) as Partial<GlobalPrefs>) };
  } catch {
    return DEFAULT_PREFS;
  }
}

function readRememberMePref(): boolean {
  try {
    const raw = localStorage.getItem(REMEMBER_ME_KEY);
    if (raw === null) return true;
    return raw === '1';
  } catch {
    return true;
  }
}

function readStoredCredential(): StoredLocalCredential | null {
  try {
    const raw = localStorage.getItem(LOCAL_CRED_KEY);
    if (!raw) return null;
    return JSON.parse(raw) as StoredLocalCredential;
  } catch {
    return null;
  }
}

function readActiveLocalMember(): LocalMemberProfile | null {
  try {
    const persistent = localStorage.getItem(LOCAL_SESSION_KEY) === '1';
    const sessionOnly = sessionStorage.getItem(LOCAL_SESSION_KEY) === '1';
    if (!persistent && !sessionOnly) return null;
    const cred = readStoredCredential();
    return cred?.profile ?? null;
  } catch {
    return null;
  }
}

function persistLocalSessionFlag(active: boolean, rememberMe: boolean) {
  try {
    localStorage.setItem(REMEMBER_ME_KEY, rememberMe ? '1' : '0');
    if (!active) {
      localStorage.removeItem(LOCAL_SESSION_KEY);
      sessionStorage.removeItem(LOCAL_SESSION_KEY);
      return;
    }
    if (rememberMe) {
      localStorage.setItem(LOCAL_SESSION_KEY, '1');
      sessionStorage.removeItem(LOCAL_SESSION_KEY);
    } else {
      sessionStorage.setItem(LOCAL_SESSION_KEY, '1');
      localStorage.removeItem(LOCAL_SESSION_KEY);
    }
  } catch {
    // Ignore storage errors
  }
}

function scopeKey(uid: string | null, localEmail: string | null): string {
  if (uid) return `kokiz_web_scope_cloud_${uid}`;
  if (localEmail) return `kokiz_web_scope_member_${localEmail.toLowerCase()}`;
  return 'kokiz_web_scope_guest';
}

function readScopedStore(uid: string | null, localEmail: string | null): ScopedLocalStore {
  try {
    const raw = localStorage.getItem(scopeKey(uid, localEmail));
    if (raw) {
      return JSON.parse(raw) as ScopedLocalStore;
    }
  } catch {
    // Ignore parse errors
  }
  return {
    subjects: INITIAL_SUBJECTS,
    programItems: INITIAL_PROGRAM_ITEMS,
    gapNotes: {},
    gaps: uid ? [] : INITIAL_GUEST_GAPS,
    labSessions: [],
    universityDepartment: 'Bilgisayar Mühendisliği',
    sinaptikBestByLevelSubject: {},
    educationLevel: 'lise',
    completedQuestionIds: [],
    bookmarkedTopicIds: [],
    learningPace: 'balanced'
  };
}

function saveScopedStore(uid: string | null, localEmail: string | null, store: ScopedLocalStore) {
  try {
    localStorage.setItem(scopeKey(uid, localEmail), JSON.stringify(store));
  } catch {
    // Ignore quota errors
  }
}

export interface ContinuousAkisState {
  topicPrompt: string;
  sessionActive: boolean;
  sessionFinished: boolean;
  loadingInitial: boolean;
  loadingMore: boolean;
  questions: QuestionCard[];
  currentIndex: number;
  batchIndex: number;
  selectedOptionIndex: number | null;
  answerSubmitted: boolean;
  studentReasoning: string;
  solvedCount: number;
  correctCount: number;
  caughtMisconceptions: string[];
  aiLoading: boolean;
  aiError: string | null;
  aiResult: AiDiagnosisResult | null;
}

export interface QuickScanState {
  scopePrompt: string;
  active: boolean;
  loading: boolean;
  questions: QuestionCard[];
  currentIndex: number;
  selectedAnswers: Record<number, number>;
  report: QuickScanReport | null;
  isAiGenerated: boolean;
}

export interface SinaptikRunState {
  active: boolean;
  finished: boolean;
  paused: boolean;
  educationLevel: EducationLevel;
  selectedAreas: string[];
  lives: number;
  maxLives: number;
  score: number;
  answeredCount: number;
  correctCount: number;
  secondsRemaining: number;
  currentQuestion: SinaptikQuestion | null;
  selectedOptionIndex: number | null;
  answerSubmitted: boolean;
  lastOutcomeMessage: string | null;
  lastMisconceptionHint: string | null;
  loadingQuestion: boolean;
  nodes: SynapseNode[];
  caughtMisconceptions: string[];
}

export interface AuthSheetState {
  open: boolean;
  tab: AuthSheetTab;
  loading: boolean;
  error: string | null;
}

interface KokizContextValue {
  hasPassedLaunchWelcome: boolean;
  finishLaunchWelcome: (targetDest?: KokizDestination) => void;
  resetToWelcome: () => void;

  destination: KokizDestination;
  navigate: (dest: KokizDestination) => void;
  canGoBack: boolean;
  canGoForward: boolean;
  goBack: () => void;
  goForward: () => void;

  cloudUser: User | null;
  localMember: LocalMemberProfile | null;
  isSignedIn: boolean;
  isCloudSynced: boolean;
  firebaseConfigured: boolean;
  authLoading: boolean;
  memberBadgeLabel: string;
  memberInitials: string;
  rememberMe: boolean;
  setRememberMe: (val: boolean) => void;

  authSheet: AuthSheetState;
  openAuthSheet: (tab?: AuthSheetTab) => void;
  closeAuthSheet: () => void;
  clearAuthError: () => void;
  registerLocalMember: (params: {
    firstName: string;
    lastName: string;
    email: string;
    password: string;
    ageRaw: string;
    schoolName: string;
    educationLevel: EducationLevel;
    kvkkAccepted: boolean;
    universityDepartment: string;
  }) => Promise<void>;
  loginLocalMember: (email: string, password: string, remember?: boolean) => Promise<void>;
  signInWithGoogle: () => Promise<void>;
  signOutUser: () => Promise<void>;
  updateProfileDetails: (ageRaw: string, schoolName: string, level: EducationLevel, department: string) => void;
  updateAvatarDataUrl: (dataUrl: string | null) => void;

  activeLegalDoc: LegalDocumentType | null;
  openLegalDoc: (doc: LegalDocumentType) => void;
  closeLegalDoc: () => void;

  statusBanner: string | null;
  showBanner: (msg: string) => void;
  clearStatusBanner: () => void;

  prefs: GlobalPrefs;
  setThemeMode: (mode: KokizThemeMode) => void;
  toggleThemeMode: () => void;
  setKvkkConsent: (enabled: boolean) => void;
  setAnalyticsCookiesEnabled: (enabled: boolean) => void;
  setSoundEnabled: (enabled: boolean) => void;
  setTtsEnabled: (enabled: boolean) => void;
  setVibrationEnabled: (enabled: boolean) => void;
  setNotificationsEnabled: (enabled: boolean) => void;
  setReminderTime: (time: string) => void;
  sendReminderPreview: () => void;
  resetGuestDemo: () => void;

  hasUsedGuestTrial: (feature: GuestTrialFeatureKey) => boolean;
  activeGuestLimitPrompt: GuestTrialFeatureKey | null;
  dismissGuestLimitPrompt: () => void;

  // Scoped user state
  educationLevel: EducationLevel;
  setEducationLevel: (level: EducationLevel) => void;
  universityDepartment: string;
  setUniversityDepartment: (dept: string) => void;
  subjects: UserSubject[];
  adjustSubjectHours: (subjectId: string, deltaHours: number) => void;
  resetSubjectHours: (subjectId: string) => void;
  addSubjectValidated: (name: string, studyRaw: string, targetRaw: string) => string | null;
  editSubjectValidated: (
    subjectId: string,
    name: string,
    studyRaw: string,
    targetRaw: string,
    colorIndex: number
  ) => string | null;
  deleteSubject: (subjectId: string) => void;

  programItems: StudyProgramItem[];
  saveProgramItem: (
    existingId: string | null,
    dayLabel: string,
    timeSlot: string,
    subject: string,
    topic: string,
    goalNote: string
  ) => void;
  generateAiProgram: () => Promise<void>;
  toggleProgramItem: (id: string) => void;
  deleteProgramItem: (id: string) => void;

  gaps: MisconceptionGapDoc[];
  gapNotes: Record<string, string>;
  saveGapNote: (gapId: string, note: string) => void;
  updateGapStatus: (gapId: string, status: GapStatus) => void;
  removeGap: (gapId: string) => void;
  resolveSubjectForGap: (gap: MisconceptionGapDoc) => string;
  selectedEksiklerimSubject: string | null;
  setSelectedEksiklerimSubject: (subj: string | null) => void;
  selectedGapFilter: GapStatus | null;
  setSelectedGapFilter: (status: GapStatus | null) => void;

  learningPace: LearningPaceMode;
  setLearningPace: (pace: LearningPaceMode) => void;
  labSessions: LabSessionDoc[];
  bookmarkedTopicIds: string[];
  toggleBookmark: (topicId: string) => void;
  completedQuestionIds: string[];
  duelBestScore: number;
  subjectSummaries: SubjectProgressSummary[];

  // Akış & Hızlı Tarama
  akisSubMode: AkisSubMode;
  setAkisSubMode: (mode: AkisSubMode) => void;
  continuousAkis: ContinuousAkisState;
  setContinuousTopicPrompt: (val: string) => void;
  startContinuousAkis: (topic: string) => Promise<void>;
  selectContinuousOption: (idx: number) => void;
  setContinuousReasoning: (val: string) => void;
  submitContinuousAnswer: () => void;
  requestContinuousDiagnosis: () => Promise<void>;
  nextContinuousQuestion: () => Promise<void>;
  finishContinuousAkis: () => void;
  resetContinuousAkis: () => void;
  quickScan: QuickScanState;
  setQuickScanScope: (val: string) => void;
  startQuickScan: (scope: string) => Promise<void>;
  selectQuickScanOption: (idx: number) => void;
  nextQuickScanOrFinish: () => void;
  resetQuickScan: () => void;

  // kökiz Lab
  labMode: LabMode;
  setLabMode: (mode: LabMode) => void;
  labTopicPrompt: string;
  setLabTopicPrompt: (val: string) => void;
  labScenario: DynamicLabScenario | null;
  labScenarioLoading: boolean;
  labScenarioError: string | null;
  generateCustomLabScenario: (topic: string) => Promise<void>;
  loadSampleLabScenario: () => void;
  clearLabScenario: () => void;
  selectedRuptureStep: number;
  setSelectedRuptureStep: (idx: number) => void;
  labStudentInput: string;
  setLabStudentInput: (val: string) => void;
  labAiLoading: boolean;
  labAiError: string | null;
  labAiResult: AiDiagnosisResult | null;
  runLabAnalysis: () => Promise<void>;
  openGapInLab: (gap: MisconceptionGapDoc) => void;
  openQuestionInLab: (q: QuestionCard) => void;

  // 3D Lab
  scene3DPrompt: string;
  setScene3DPrompt: (val: string) => void;
  activeScene3D: Dynamic3DSceneSpec;
  scene3DLoading: boolean;
  scene3DError: string | null;
  generate3DScene: (prompt: string) => Promise<void>;

  // Sinaptik
  sinaptikRun: SinaptikRunState;
  sinaptikSelectedSubjectFilter: string;
  setSinaptikSelectedSubjectFilter: (subj: string) => void;
  startSinaptikRun: (level: EducationLevel, areas: string[]) => Promise<void>;
  submitSinaptikOption: (idx: number) => void;
  nextSinaptikQuestion: () => Promise<void>;
  setSinaptikPaused: (paused: boolean) => void;
  resetSinaptikRun: () => void;
  getSinaptikLeaderboard: (level: EducationLevel, subject: string) => SinaptikLeaderboardEntry[];

  // kökiz Sohbet
  chatRole: ChatRoleKey;
  setChatRole: (role: ChatRoleKey) => void;
  chatMessages: ChatMessage[];
  chatLoading: boolean;
  sendChatMessage: (prompt: string) => Promise<void>;
  retryChatMessage: (messageId: string) => Promise<void>;
  saveMessageToProgram: (msg: ChatMessage) => void;
  clearChatHistory: () => void;
}

const KokizContext = createContext<KokizContextValue | null>(null);

const INITIAL_CONTINUOUS: ContinuousAkisState = {
  topicPrompt: 'Türev ve Mutlak Maksimum/Minimum',
  sessionActive: false,
  sessionFinished: false,
  loadingInitial: false,
  loadingMore: false,
  questions: [],
  currentIndex: 0,
  batchIndex: 0,
  selectedOptionIndex: null,
  answerSubmitted: false,
  studentReasoning: '',
  solvedCount: 0,
  correctCount: 0,
  caughtMisconceptions: [],
  aiLoading: false,
  aiError: null,
  aiResult: null
};

const INITIAL_QUICK_SCAN: QuickScanState = {
  scopePrompt: 'TYT Matematik ve Fizik Karma',
  active: false,
  loading: false,
  questions: [],
  currentIndex: 0,
  selectedAnswers: {},
  report: null,
  isAiGenerated: false
};

const INITIAL_SINAPTIK: SinaptikRunState = {
  active: false,
  finished: false,
  paused: false,
  educationLevel: 'lise',
  selectedAreas: ['Matematik', 'Fizik', 'İngilizce'],
  lives: 3,
  maxLives: 5,
  score: 0,
  answeredCount: 0,
  correctCount: 0,
  secondsRemaining: 30,
  currentQuestion: null,
  selectedOptionIndex: null,
  answerSubmitted: false,
  lastOutcomeMessage: null,
  lastMisconceptionHint: null,
  loadingQuestion: false,
  nodes: [],
  caughtMisconceptions: []
};

export const KokizProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [hasPassedLaunchWelcome, setHasPassedLaunchWelcome] = useState(false);
  const [navState, setNavState] = useState<{ history: KokizDestination[]; index: number }>({
    history: ['ana_menu'],
    index: 0
  });
  const navRef = useRef(navState);
  navRef.current = navState;
  const destination = navState.history[navState.index] ?? 'ana_menu';
  const canGoBack = navState.index > 0;
  const canGoForward = navState.index < navState.history.length - 1;
  const [cloudUser, setCloudUser] = useState<User | null>(null);
  const [localMember, setLocalMember] = useState<LocalMemberProfile | null>(() => readActiveLocalMember());
  const [rememberMe, setRememberMeState] = useState<boolean>(() => readRememberMePref());
  const [authLoading, setAuthLoading] = useState(true);
  const [statusBanner, setStatusBanner] = useState<string | null>(null);
  const [prefs, setPrefs] = useState<GlobalPrefs>(() => readPrefs());
  const [activeGuestLimitPrompt, setActiveGuestLimitPrompt] = useState<GuestTrialFeatureKey | null>(null);
  const [activeLegalDoc, setActiveLegalDoc] = useState<LegalDocumentType | null>(null);

  const [authSheet, setAuthSheet] = useState<AuthSheetState>({
    open: false,
    tab: 'register',
    loading: false,
    error: null
  });

  const uid = cloudUser?.uid ?? null;
  const localEmail = localMember?.email ?? null;
  const isSignedIn = Boolean(uid || localMember);
  const isCloudSynced = Boolean(uid);

  const [scoped, setScoped] = useState<ScopedLocalStore>(() => readScopedStore(uid, localEmail));
  const [duelBestScore, setDuelBestScore] = useState(0);

  const [selectedEksiklerimSubject, setSelectedEksiklerimSubject] = useState<string | null>(null);
  const [selectedGapFilter, setSelectedGapFilter] = useState<GapStatus | null>(null);

  // Module states
  const [akisSubMode, setAkisSubMode] = useState<AkisSubMode>('continuous');
  const [continuousAkis, setContinuousAkis] = useState<ContinuousAkisState>(INITIAL_CONTINUOUS);
  const [quickScan, setQuickScan] = useState<QuickScanState>(INITIAL_QUICK_SCAN);

  const [labMode, setLabModeState] = useState<LabMode>('otopsi');
  const [labTopicPrompt, setLabTopicPrompt] = useState('');
  const [labScenario, setLabScenario] = useState<DynamicLabScenario | null>(null);
  const [labScenarioLoading, setLabScenarioLoading] = useState(false);
  const [labScenarioError, setLabScenarioError] = useState<string | null>(null);
  const [selectedRuptureStep, setSelectedRuptureStep] = useState(0);
  const [labStudentInput, setLabStudentInput] = useState('');
  const [labAiLoading, setLabAiLoading] = useState(false);
  const [labAiError, setLabAiError] = useState<string | null>(null);
  const [labAiResult, setLabAiResult] = useState<AiDiagnosisResult | null>(null);

  const [scene3DPrompt, setScene3DPrompt] = useState(DEFAULT_3D_SCENE.promptUsed);
  const [activeScene3D, setActiveScene3D] = useState<Dynamic3DSceneSpec>(DEFAULT_3D_SCENE);
  const [scene3DLoading, setScene3DLoading] = useState(false);
  const [scene3DError, setScene3DError] = useState<string | null>(null);

  const [sinaptikRun, setSinaptikRun] = useState<SinaptikRunState>(INITIAL_SINAPTIK);
  const [sinaptikSelectedSubjectFilter, setSinaptikSelectedSubjectFilter] = useState('Matematik');

  const [chatRole, setChatRole] = useState<ChatRoleKey>('socratic');
  const [chatMessages, setChatMessages] = useState<ChatMessage[]>([
    {
      id: 'welcome_chat',
      isFromUser: false,
      text: 'Merhaba. Anlamakta zorlandığın kavramı veya çözüm adımını yaz; ezberletmeden kök nedeni birlikte bulalım.',
      roleTitle: 'Sokratik Koç'
    }
  ]);
  const [chatLoading, setChatLoading] = useState(false);

  // Sync theme attribute to <html>
  useEffect(() => {
    document.documentElement.setAttribute('data-theme', prefs.themeMode);
    try {
      localStorage.setItem(PREFS_KEY, JSON.stringify(prefs));
    } catch {
      // Ignore
    }
  }, [prefs]);

  // Reload scoped data when scope changes
  useEffect(() => {
    setScoped(readScopedStore(uid, localEmail));
  }, [uid, localEmail]);

  // Persist scoped store changes
  useEffect(() => {
    saveScopedStore(uid, localEmail, scoped);
  }, [uid, localEmail, scoped]);

  // Auto-dismiss status banner after 8s so API errors remain readable
  useEffect(() => {
    if (!statusBanner) return;
    const t = window.setTimeout(() => setStatusBanner(null), 8000);
    return () => window.clearTimeout(t);
  }, [statusBanner]);

  // Firebase Auth & Firestore real-time sync
  useEffect(() => {
    let unsubProfile = () => {};
    let unsubGaps = () => {};
    let unsubLab = () => {};

    const unsubAuth = subscribeAuth(async (user) => {
      unsubProfile();
      unsubGaps();
      unsubLab();
      setCloudUser(user);
      setAuthLoading(false);

      if (!user) {
        setDuelBestScore(0);
        return;
      }

      try {
        const profile = await ensureCloudUserProfile(user.uid, prefs.kvkkConsent);
        if (!profile) return;
        setDuelBestScore(profile.duelBestScore);
        setPrefs((p) => ({ ...p, kvkkConsent: profile.kvkkConsent }));

        unsubProfile = observeCloudProfile(
          user.uid,
          (docData) => {
            setDuelBestScore(docData.duelBestScore);
            setScoped((prev) => ({
              ...prev,
              completedQuestionIds: docData.completedQuestionIds,
              bookmarkedTopicIds: docData.bookmarkedTopicIds
            }));
          },
          () => {}
        );

        unsubGaps = observeCloudGaps(
          user.uid,
          (cloudGaps) => {
            setScoped((prev) => ({ ...prev, gaps: cloudGaps }));
          },
          () => {}
        );

        unsubLab = observeCloudLabSessions(
          user.uid,
          (sessions) => {
            setScoped((prev) => ({ ...prev, labSessions: sessions }));
          },
          () => {}
        );
      } catch {
        // Silently keep local/guest state if cloud is unreachable or unconfigured
      }
    });

    return () => {
      unsubAuth();
      unsubProfile();
      unsubGaps();
      unsubLab();
    };
  }, []);

  // Sinaptik 30-second countdown timer when active, unpaused, & unanswered
  useEffect(() => {
    if (
      !sinaptikRun.active ||
      sinaptikRun.finished ||
      sinaptikRun.paused ||
      sinaptikRun.answerSubmitted ||
      sinaptikRun.loadingQuestion
    ) {
      return;
    }
    if (destination !== 'fetih') return;

    const timer = window.setInterval(() => {
      setSinaptikRun((prev) => {
        if (!prev.active || prev.finished || prev.paused || prev.answerSubmitted || prev.loadingQuestion) {
          return prev;
        }
        if (prev.secondsRemaining > 1) {
          return { ...prev, secondsRemaining: prev.secondsRemaining - 1 };
        }
        kokizAudio.playWrong(prefs.soundEnabled, prefs.vibrationEnabled);
        const q = prev.currentQuestion;
        const nextLives = Math.max(0, prev.lives - 1);
        const nextAnswered = prev.answeredCount + 1;
        const area = q?.area || prev.selectedAreas[0] || 'Genel';
        const damagedNode: SynapseNode = {
          id: nextAnswered,
          area,
          angleDeg: ((nextAnswered - 1) * 47) % 360,
          ringLayer: Math.floor((nextAnswered - 1) / 5) + 1,
          isDamaged: true,
          questionNumber: nextAnswered
        };
        const updatedCaught =
          q?.misconceptionName && !prev.caughtMisconceptions.includes(q.misconceptionName)
            ? [...prev.caughtMisconceptions, q.misconceptionName]
            : prev.caughtMisconceptions;
        return {
          ...prev,
          lives: nextLives,
          answeredCount: nextAnswered,
          secondsRemaining: 0,
          answerSubmitted: true,
          finished: nextLives <= 0,
          active: nextLives > 0,
          lastOutcomeMessage: 'Süre doldu (30 sn). Sinaptik bağlantı hasar aldı (-1 can).',
          lastMisconceptionHint: q?.rootHint ?? null,
          nodes: [...prev.nodes, damagedNode],
          caughtMisconceptions: updatedCaught
        };
      });
    }, 1000);

    return () => window.clearInterval(timer);
  }, [
    sinaptikRun.active,
    sinaptikRun.finished,
    sinaptikRun.paused,
    sinaptikRun.answerSubmitted,
    sinaptikRun.loadingQuestion,
    destination,
    prefs.soundEnabled,
    prefs.vibrationEnabled
  ]);

  useEffect(() => {
    if (typeof window === 'undefined') return;
    try {
      window.history.replaceState({ kokizIndex: 0, kokizDest: 'ana_menu' }, '');
    } catch {
      // Ignore history API restrictions
    }
    const onPopState = (event: PopStateEvent) => {
      const idx = (event.state as { kokizIndex?: number } | null)?.kokizIndex;
      if (typeof idx === 'number') {
        const cur = navRef.current;
        if (idx >= 0 && idx < cur.history.length && idx !== cur.index) {
          kokizAudio.stopSpeaking();
          const next = { history: cur.history, index: idx };
          navRef.current = next;
          setNavState(next);
        }
      }
    };
    window.addEventListener('popstate', onPopState);
    return () => window.removeEventListener('popstate', onPopState);
  }, []);

  const navigate = useCallback((dest: KokizDestination) => {
    kokizAudio.stopSpeaking();
    const cur = navRef.current;
    if (cur.history[cur.index] === dest) return;
    const nextHistory = [...cur.history.slice(0, cur.index + 1), dest];
    const nextIndex = nextHistory.length - 1;
    const next = { history: nextHistory, index: nextIndex };
    navRef.current = next;
    setNavState(next);
    if (typeof window !== 'undefined') {
      try {
        window.history.pushState({ kokizIndex: nextIndex, kokizDest: dest }, '');
      } catch {
        // Ignore
      }
    }
  }, []);

  const goBack = useCallback(() => {
    const cur = navRef.current;
    if (cur.index <= 0) return;
    kokizAudio.stopSpeaking();
    const next = { history: cur.history, index: cur.index - 1 };
    navRef.current = next;
    setNavState(next);
  }, []);

  const goForward = useCallback(() => {
    const cur = navRef.current;
    if (cur.index >= cur.history.length - 1) return;
    kokizAudio.stopSpeaking();
    const next = { history: cur.history, index: cur.index + 1 };
    navRef.current = next;
    setNavState(next);
  }, []);

  const finishLaunchWelcome = useCallback((targetDest: KokizDestination = 'ana_menu') => {
    setHasPassedLaunchWelcome(true);
    const next: { history: KokizDestination[]; index: number } =
      targetDest === 'ana_menu'
        ? { history: ['ana_menu'], index: 0 }
        : { history: ['ana_menu', targetDest], index: 1 };
    navRef.current = next;
    setNavState(next);
    if (typeof window !== 'undefined') {
      try {
        window.history.replaceState({ kokizIndex: next.index, kokizDest: targetDest }, '');
      } catch {
        // Ignore
      }
    }
  }, []);

  const resetToWelcome = useCallback(() => {
    kokizAudio.stopSpeaking();
    setHasPassedLaunchWelcome(false);
    const next: { history: KokizDestination[]; index: number } = { history: ['ana_menu'], index: 0 };
    navRef.current = next;
    setNavState(next);
  }, []);

  const hasUsedGuestTrial = useCallback(
    (feature: GuestTrialFeatureKey) => !isSignedIn && prefs.guestUsedFeatures.includes(feature),
    [isSignedIn, prefs.guestUsedFeatures]
  );

  const consumeGuestTrialOrPrompt = useCallback(
    (feature: GuestTrialFeatureKey): boolean => {
      if (isSignedIn) return true;
      if (prefs.guestUsedFeatures.includes(feature)) {
        setActiveGuestLimitPrompt(feature);
        return false;
      }
      setPrefs((prev) => ({
        ...prev,
        guestUsedFeatures: Array.from(new Set([...prev.guestUsedFeatures, feature]))
      }));
      return true;
    },
    [isSignedIn, prefs.guestUsedFeatures]
  );

  const recordInAppStudyHours = useCallback((subjectOrTopic: string, deltaHours: number) => {
    const cleanName = subjectOrTopic.trim();
    if (!cleanName || deltaHours <= 0) return;
    setScoped((prev) => {
      const idx = prev.subjects.findIndex(
        (s) =>
          s.name.toLowerCase() === cleanName.toLowerCase() ||
          cleanName.toLowerCase().includes(s.name.toLowerCase())
      );
      if (idx >= 0) {
        const nextSubjects = prev.subjects.map((s, i) =>
          i === idx ? { ...s, studyHours: Number((s.studyHours + deltaHours).toFixed(2)) } : s
        );
        return { ...prev, subjects: nextSubjects };
      }
      const added: UserSubject = {
        id: `sub_${crypto.randomUUID().slice(0, 8)}`,
        name: cleanName.slice(0, 32),
        studyHours: Number(deltaHours.toFixed(2)),
        targetHours: 4,
        colorIndex: prev.subjects.length % 6
      };
      return { ...prev, subjects: [...prev.subjects, added] };
    });
  }, []);

  const recordMisconceptionGap = useCallback(
    async (params: {
      questionId: string;
      topic: string;
      misconceptionName: string;
      rootHint: string;
      learningOutcome: string;
      source: 'akis' | 'lab' | 'fetih';
      aiRepairSummary?: string;
      subjectHint?: string;
    }) => {
      if (uid) {
        try {
          await addCloudGap(uid, {
            questionId: params.questionId,
            topic: params.topic,
            misconceptionName: params.misconceptionName,
            rootHint: params.rootHint,
            learningOutcome: params.learningOutcome,
            status: 'active',
            source: params.source,
            aiRepairSummary: params.aiRepairSummary,
            subjectHint: params.subjectHint
          });
          return;
        } catch {
          // Fall through silently to local scoped storage if Firestore write fails
        }
      }
      const localGap: MisconceptionGapDoc = {
        id: `local_gap_${crypto.randomUUID()}`,
        userId: localMember ? 'local_member' : 'guest',
        questionId: params.questionId,
        topic: params.topic,
        misconceptionName: params.misconceptionName,
        rootHint: params.rootHint,
        learningOutcome: params.learningOutcome,
        status: 'active',
        source: params.source,
        aiRepairSummary: params.aiRepairSummary,
        subjectHint: params.subjectHint,
        createdAtMillis: Date.now()
      };
      setScoped((prev) => ({
        ...prev,
        gaps: [
          localGap,
          ...prev.gaps.filter(
            (g) => !(g.topic === params.topic && g.misconceptionName === params.misconceptionName)
          )
        ]
      }));
    },
    [uid, localMember]
  );

  // --- Auth & Local Member ---

  const setRememberMe = useCallback((val: boolean) => {
    setRememberMeState(val);
    if (localMember) {
      persistLocalSessionFlag(true, val);
    } else {
      try {
        localStorage.setItem(REMEMBER_ME_KEY, val ? '1' : '0');
      } catch {
        // Ignore
      }
    }
  }, [localMember]);

  const openAuthSheet = useCallback((tab: AuthSheetTab = 'register') => {
    setAuthSheet({ open: true, tab, loading: false, error: null });
  }, []);

  const closeAuthSheet = useCallback(() => {
    setAuthSheet((prev) => ({ ...prev, open: false, error: null, loading: false }));
  }, []);

  const clearAuthError = useCallback(() => {
    setAuthSheet((prev) => (prev.error ? { ...prev, error: null } : prev));
  }, []);

  const registerLocalMember = useCallback(
    async (params: {
      firstName: string;
      lastName: string;
      email: string;
      password: string;
      ageRaw: string;
      schoolName: string;
      educationLevel: EducationLevel;
      kvkkAccepted: boolean;
      universityDepartment: string;
    }) => {
      const fName = sanitizeFreeText(params.firstName, 40);
      const lName = sanitizeFreeText(params.lastName, 40);
      const email = params.email.trim().toLowerCase();
      const school = sanitizeFreeText(params.schoolName, 80);
      const dept = sanitizeFreeText(params.universityDepartment, 80);
      const age = Number.parseInt(params.ageRaw, 10);

      if (fName.length < 2) {
        setAuthSheet((p) => ({ ...p, error: 'Lütfen en az 2 karakterlik geçerli bir ad gir.' }));
        return;
      }
      if (lName.length < 2) {
        setAuthSheet((p) => ({ ...p, error: 'Lütfen en az 2 karakterlik geçerli bir soyad gir.' }));
        return;
      }
      if (!Number.isFinite(age) || age < 7 || age > 99) {
        setAuthSheet((p) => ({ ...p, error: 'Lütfen 7 ile 99 arasında geçerli bir yaş gir.' }));
        return;
      }
      if (school.length < 2) {
        setAuthSheet((p) => ({ ...p, error: 'Lütfen okul adını gir.' }));
        return;
      }
      if (!isValidEmail(email)) {
        setAuthSheet((p) => ({ ...p, error: 'Geçerli bir e-posta adresi girmelisin.' }));
        return;
      }
      if (!isValidPassword(params.password)) {
        setAuthSheet((p) => ({
          ...p,
          error: 'Şifren en az 8 karakter olmalı, en az 1 harf ve 1 rakam içermelidir.'
        }));
        return;
      }
      if (!params.kvkkAccepted) {
        setAuthSheet((p) => ({
          ...p,
          error: 'Ücretsiz hesap oluşturmak için KVKK Aydınlatma Metni ve Açık Rıza onayını işaretlemelisin.'
        }));
        return;
      }

      setAuthSheet((p) => ({ ...p, loading: true, error: null }));
      const { saltB64, hashB64 } = await hashPasswordPbkdf2(params.password);
      const profile: LocalMemberProfile = {
        firstName: fName,
        lastName: lName,
        email,
        maskedEmail: maskEmail(email),
        age,
        schoolName: school,
        educationLevel: params.educationLevel,
        avatarUri: null,
        kvkkAccepted: true,
        registeredAtMillis: Date.now()
      };

      const stored: StoredLocalCredential = { profile, saltB64, hashB64 };
      try {
        localStorage.setItem(LOCAL_CRED_KEY, JSON.stringify(stored));
      } catch {
        // Ignore
      }
      persistLocalSessionFlag(true, rememberMe);

      // Copy current guest study data into member scope if member scope doesn't exist yet
      const memberScopeKey = scopeKey(null, email);
      if (!localStorage.getItem(memberScopeKey)) {
        saveScopedStore(null, email, {
          ...scoped,
          educationLevel: params.educationLevel,
          universityDepartment: dept || scoped.universityDepartment
        });
      }

      setLocalMember(profile);
      setPrefs((p) => ({ ...p, kvkkConsent: true }));
      setActiveGuestLimitPrompt(null);
      setAuthSheet({ open: false, tab: 'register', loading: false, error: null });
      setStatusBanner(`Hoş geldiniz ${profile.firstName}! Ücretsiz bireysel üyeliğin oluşturuldu.`);
    },
    [rememberMe, scoped]
  );

  const loginLocalMember = useCallback(
    async (rawEmail: string, password: string, remember?: boolean) => {
      const email = rawEmail.trim().toLowerCase();
      if (!isValidEmail(email)) {
        setAuthSheet((p) => ({ ...p, error: 'Lütfen geçerli bir e-posta adresi gir.' }));
        return;
      }
      if (!password) {
        setAuthSheet((p) => ({ ...p, error: 'Lütfen şifreni gir.' }));
        return;
      }
      setAuthSheet((p) => ({ ...p, loading: true, error: null }));

      const cred = readStoredCredential();
      if (!cred || cred.profile.email.toLowerCase() !== email) {
        setAuthSheet((p) => ({
          ...p,
          loading: false,
          error: 'Bu e-posta ile kayıtlı yerel bir hesap bulunamadı. Ücretsiz Üye Ol sekmesinden oluşturabilirsin.'
        }));
        return;
      }

      const ok = await verifyPasswordPbkdf2(password, cred.saltB64, cred.hashB64);
      if (!ok) {
        setAuthSheet((p) => ({ ...p, loading: false, error: 'E-posta veya şifre hatalı.' }));
        return;
      }

      const effectiveRemember = remember ?? rememberMe;
      setRememberMeState(effectiveRemember);
      persistLocalSessionFlag(true, effectiveRemember);
      setLocalMember(cred.profile);
      setActiveGuestLimitPrompt(null);
      setAuthSheet({ open: false, tab: 'login', loading: false, error: null });
      setStatusBanner(`Hoş geldiniz ${cred.profile.firstName}! Oturumun açıldı.`);
    },
    [rememberMe]
  );

  const signInWithGoogle = useCallback(async () => {
    setAuthSheet((p) => ({ ...p, loading: true, error: null }));
    try {
      const user = await signInWithGooglePopup();
      if (!user) {
        setAuthSheet((p) => ({ ...p, open: false, loading: false, error: null }));
        return;
      }
      setActiveGuestLimitPrompt(null);
      setAuthSheet((p) => ({ ...p, open: false, loading: false, error: null }));
      setStatusBanner('Google hesabınla oturum açıldı; verilerin bulutla eşitleniyor.');
    } catch {
      setAuthSheet((p) => ({ ...p, open: false, loading: false, error: null }));
    }
  }, []);

  const signOutUser = useCallback(async () => {
    persistLocalSessionFlag(false, rememberMe);
    setLocalMember(null);
    if (cloudUser) {
      await signOutFirebase();
    }
    setAuthSheet((p) => ({ ...p, open: false, error: null, loading: false }));
    setStatusBanner('Oturum güvenli biçimde kapatıldı.');
  }, [cloudUser, rememberMe]);

  const updateProfileDetails = useCallback(
    (ageRaw: string, schoolRaw: string, level: EducationLevel, departmentRaw: string) => {
      const parsedAge = Number.parseInt(ageRaw, 10);
      const cleanSchool = sanitizeFreeText(schoolRaw, 80);
      const cleanDept = sanitizeFreeText(departmentRaw, 80);

      setScoped((prev) => ({
        ...prev,
        educationLevel: level,
        universityDepartment: cleanDept || prev.universityDepartment
      }));

      if (localMember) {
        const updatedProfile: LocalMemberProfile = {
          ...localMember,
          age: Number.isFinite(parsedAge) && parsedAge >= 7 && parsedAge <= 99 ? parsedAge : localMember.age,
          schoolName: cleanSchool || localMember.schoolName,
          educationLevel: level
        };
        setLocalMember(updatedProfile);
        const cred = readStoredCredential();
        if (cred) {
          try {
            localStorage.setItem(LOCAL_CRED_KEY, JSON.stringify({ ...cred, profile: updatedProfile }));
          } catch {
            // Ignore
          }
        }
      }
      setStatusBanner('Eğitim ve profil bilgilerin güncellendi.');
    },
    [localMember]
  );

  const updateAvatarDataUrl = useCallback(
    (dataUrl: string | null) => {
      if (!localMember) {
        setStatusBanner('Profil fotoğrafını kaydetmek için önce ücretsiz bireysel üyelik oluşturmalısın.');
        return;
      }
      const updatedProfile: LocalMemberProfile = { ...localMember, avatarUri: dataUrl };
      setLocalMember(updatedProfile);
      const cred = readStoredCredential();
      if (cred) {
        try {
          localStorage.setItem(LOCAL_CRED_KEY, JSON.stringify({ ...cred, profile: updatedProfile }));
        } catch {
          // Ignore
        }
      }
      setStatusBanner(dataUrl ? 'Profil fotoğrafın güncellendi.' : 'Profil fotoğrafı kaldırıldı.');
    },
    [localMember]
  );

  const setKvkkConsent = useCallback(
    (enabled: boolean) => {
      setPrefs((p) => ({ ...p, kvkkConsent: enabled }));
      if (uid) {
        void updateCloudProfileFields(uid, { kvkkConsent: enabled }).catch(() => {});
      }
    },
    [uid]
  );

  const sendReminderPreview = useCallback(() => {
    const msg = `Çalışma hatırlatıcısı (${prefs.reminderTime}): Bugünkü Eksiklerim listenden 1 kök yanılgıyı onarmaya hazır mısın?`;
    setStatusBanner(msg);
    if (typeof window !== 'undefined' && 'Notification' in window && Notification.permission === 'granted') {
      try {
        new Notification('kökiz Çalışma Hatırlatıcısı', { body: msg });
      } catch {
        // Ignore notification errors in sandboxed browsers
      }
    }
  }, [prefs.reminderTime]);

  const resetGuestDemo = useCallback(() => {
    setPrefs((p) => ({ ...p, guestUsedFeatures: [] }));
    const freshGuest: ScopedLocalStore = {
      subjects: INITIAL_SUBJECTS,
      programItems: INITIAL_PROGRAM_ITEMS,
      gapNotes: {},
      gaps: uid ? scoped.gaps : INITIAL_GUEST_GAPS,
      labSessions: [],
      universityDepartment: 'Bilgisayar Mühendisliği',
      sinaptikBestByLevelSubject: {},
      educationLevel: 'lise',
      completedQuestionIds: [],
      bookmarkedTopicIds: [],
      learningPace: 'balanced'
    };
    setScoped(freshGuest);
    setContinuousAkis(INITIAL_CONTINUOUS);
    setQuickScan(INITIAL_QUICK_SCAN);
    setSinaptikRun(INITIAL_SINAPTIK);
    setStatusBanner('Misafir demo verileri ve deneme hakları yenilendi.');
  }, [uid, scoped.gaps]);

  // --- Subjects & Program ---

  const addSubjectValidated = useCallback((rawName: string, studyRaw: string, targetRaw: string): string | null => {
    const clean = sanitizeFreeText(rawName, 42);
    if (clean.length < 2) return 'Lütfen en az 2 karakterlik bir ders adı gir.';
    const studyVal = Number.parseFloat(studyRaw.replace(',', '.'));
    const targetVal = Number.parseFloat(targetRaw.replace(',', '.'));
    if (!Number.isFinite(studyVal) || studyVal < 0 || studyVal > 200) {
      return 'Başlangıç çalışma saati 0 ile 200 arasında olmalıdır.';
    }
    if (!Number.isFinite(targetVal) || targetVal < 0.5 || targetVal > 200) {
      return 'Haftalık hedef saati 0.5 ile 200 arasında olmalıdır.';
    }
    const exists = scoped.subjects.some((s) => s.name.toLowerCase() === clean.toLowerCase());
    if (exists) return `'${clean}' dersi zaten listende bulunuyor.`;

    setScoped((p) => ({
      ...p,
      subjects: [
        ...p.subjects,
        {
          id: `sub_${crypto.randomUUID().slice(0, 8)}`,
          name: clean,
          studyHours: Number(studyVal.toFixed(1)),
          targetHours: Number(targetVal.toFixed(1)),
          colorIndex: p.subjects.length % 6
        }
      ]
    }));
    setStatusBanner(`'${clean}' ders listene eklendi.`);
    return null;
  }, [scoped.subjects]);

  const editSubjectValidated = useCallback(
    (subjectId: string, rawName: string, studyRaw: string, targetRaw: string, colorIndex: number): string | null => {
      const clean = sanitizeFreeText(rawName, 42);
      if (clean.length < 2) return 'Lütfen en az 2 karakterlik bir ders adı gir.';
      const studyVal = Number.parseFloat(studyRaw.replace(',', '.'));
      const targetVal = Number.parseFloat(targetRaw.replace(',', '.'));
      if (!Number.isFinite(studyVal) || studyVal < 0 || studyVal > 200) {
        return 'Çalışma saati 0 ile 200 arasında olmalıdır.';
      }
      if (!Number.isFinite(targetVal) || targetVal < 0.5 || targetVal > 200) {
        return 'Haftalık hedef saati 0.5 ile 200 arasında olmalıdır.';
      }
      const conflict = scoped.subjects.some((s) => s.id !== subjectId && s.name.toLowerCase() === clean.toLowerCase());
      if (conflict) return `'${clean}' adında başka bir ders zaten var.`;

      setScoped((p) => ({
        ...p,
        subjects: p.subjects.map((s) =>
          s.id === subjectId
            ? {
                ...s,
                name: clean,
                studyHours: Number(studyVal.toFixed(1)),
                targetHours: Number(targetVal.toFixed(1)),
                colorIndex
              }
            : s
        )
      }));
      setStatusBanner(`'${clean}' güncellendi.`);
      return null;
    },
    [scoped.subjects]
  );

  const deleteSubject = useCallback((subjectId: string) => {
    setScoped((p) => ({
      ...p,
      subjects: p.subjects.filter((s) => s.id !== subjectId)
    }));
    setStatusBanner('Ders listeden çıkarıldı.');
  }, []);

  const saveProgramItem = useCallback(
    (
      existingId: string | null,
      dayLabel: string,
      timeSlot: string,
      subject: string,
      topic: string,
      goalNote: string
    ) => {
      const cleanDay = sanitizeFreeText(dayLabel, 24) || 'Salı';
      const cleanTime = sanitizeFreeText(timeSlot, 24) || '19:30 - 20:15';
      const cleanSubject = sanitizeFreeText(subject, 40) || 'Matematik';
      const cleanTopic = sanitizeFreeText(topic, 80) || 'Kavram Onarım Tekrarı';
      const cleanNote = sanitizeFreeText(goalNote, 200) || 'Akış teşhisinden gelen eksiği pekiştir';

      setScoped((p) => {
        if (existingId) {
          return {
            ...p,
            programItems: p.programItems.map((it) =>
              it.id === existingId
                ? {
                    ...it,
                    dayLabel: cleanDay,
                    timeSlot: cleanTime,
                    subject: cleanSubject,
                    topic: cleanTopic,
                    goalNote: cleanNote
                  }
                : it
            )
          };
        }
        const newItem: StudyProgramItem = {
          id: `prog_${crypto.randomUUID().slice(0, 8)}`,
          dayLabel: cleanDay,
          timeSlot: cleanTime,
          subject: cleanSubject,
          topic: cleanTopic,
          goalNote: cleanNote,
          isCompleted: false,
          source: 'manual'
        };
        return { ...p, programItems: [newItem, ...p.programItems] };
      });
      setStatusBanner(existingId ? 'Program bloğu güncellendi.' : 'Yeni program bloğu eklendi.');
    },
    []
  );

  const generateAiProgram = useCallback(async () => {
    setStatusBanner('Eksiklerim ve tempona göre çalışma programı hazırlanıyor...');
    try {
      const generated = await generateAiStudyProgramAi(
        scoped.gaps,
        scoped.subjects,
        scoped.learningPace,
        prefs.reminderTime,
        localMember
      );

      setScoped((p) => ({
        ...p,
        programItems: [...generated, ...p.programItems.filter((it) => it.source !== 'ai')]
      }));
      setStatusBanner('Eksiklerim ve tempon doğrultusunda asistan program önerisi hazırlandı.');
    } catch (err) {
      setStatusBanner(err instanceof Error ? err.message : 'Çalışma programı hazırlanırken Gemini API hatası oluştu.');
    }
  }, [scoped.gaps, scoped.subjects, scoped.learningPace, prefs.reminderTime, localMember]);

  const resolveSubjectForGap = useCallback((gap: MisconceptionGapDoc): string => {
    if (gap.subjectHint && gap.subjectHint.trim()) return gap.subjectHint.trim();
    const matchedQ = DEMO_QUESTIONS.find((q) => q.id === gap.questionId);
    if (matchedQ?.subject) return matchedQ.subject;
    const lowerTopic = gap.topic.toLowerCase();
    if (lowerTopic.includes('türev') || lowerTopic.includes('integral') || lowerTopic.includes('limit')) {
      return 'Matematik';
    }
    if (lowerTopic.includes('newton') || lowerTopic.includes('kuvvet') || lowerTopic.includes('fizik')) {
      return 'Fizik';
    }
    if (lowerTopic.includes('mol') || lowerTopic.includes('kimya') || lowerTopic.includes('denge')) {
      return 'Kimya';
    }
    return 'Genel';
  }, []);

  const subjectSummaries = useMemo<SubjectProgressSummary[]>(() => {
    const names = Array.from(
      new Set([
        ...scoped.subjects.map((s) => s.name),
        ...scoped.gaps.map((g) => resolveSubjectForGap(g))
      ])
    ).filter(Boolean);

    return names.map((subject) => {
      const subGaps = scoped.gaps.filter(
        (g) => resolveSubjectForGap(g).toLowerCase() === subject.toLowerCase()
      );
      const activeGaps = subGaps.filter((g) => g.status === 'active').length;
      const repairingGaps = subGaps.filter((g) => g.status === 'repairing').length;
      const repairedGaps = subGaps.filter((g) => g.status === 'repaired').length;
      const totalGaps = subGaps.length;

      const subQuestions = DEMO_QUESTIONS.filter(
        (q) => q.subject.toLowerCase() === subject.toLowerCase()
      );
      const solvedQuestions = subQuestions.filter((q) =>
        scoped.completedQuestionIds.includes(q.id)
      ).length;

      const subProgram = scoped.programItems.filter(
        (p) => p.subject.toLowerCase() === subject.toLowerCase()
      );
      const completedProgramSlots = subProgram.filter((p) => p.isCompleted).length;

      const userSub = scoped.subjects.find((s) => s.name.toLowerCase() === subject.toLowerCase());
      const hoursRatio = userSub && userSub.targetHours > 0 ? Math.min(1, userSub.studyHours / userSub.targetHours) : 0;
      const gapRepairRatio =
        totalGaps > 0
          ? (repairedGaps + repairingGaps * 0.45) / totalGaps
          : hoursRatio > 0
            ? hoursRatio
            : 0.45;
      const masteryPercent = Math.round(Math.min(100, Math.max(12, gapRepairRatio * 100)));

      return {
        subject,
        totalGaps,
        activeGaps,
        repairingGaps,
        repairedGaps,
        solvedQuestions,
        totalQuestions: Math.max(subQuestions.length, 1),
        completedProgramSlots,
        totalProgramSlots: subProgram.length,
        masteryPercent
      };
    });
  }, [scoped.subjects, scoped.gaps, scoped.completedQuestionIds, scoped.programItems, resolveSubjectForGap]);

  // --- Akış & Hızlı Tarama ---

  const startContinuousAkis = useCallback(
    async (rawTopic: string) => {
      if (!prefs.kvkkConsent) {
        setStatusBanner('Konu bazlı soru üretimi için KVKK anonim işleme onayını açmalısın.');
        return;
      }
      if (hasUsedGuestTrial('akis')) {
        setActiveGuestLimitPrompt('akis');
        return;
      }
      const cleanTopic = anonymizeForAi(rawTopic, localMember) || 'Matematik';
      setAkisSubMode('continuous');
      setContinuousAkis({
        ...INITIAL_CONTINUOUS,
        topicPrompt: cleanTopic,
        sessionActive: true,
        loadingInitial: true
      });
      try {
        const { questions } = await generateAkisQuestionBatchAi(
          cleanTopic,
          scoped.educationLevel,
          5,
          0,
          localMember
        );
        setContinuousAkis((prev) =>
          prev.sessionActive ? { ...prev, loadingInitial: false, questions, batchIndex: 1 } : prev
        );
      } catch (err) {
        setContinuousAkis(INITIAL_CONTINUOUS);
        setStatusBanner(err instanceof Error ? err.message : 'Akış soruları üretilirken Gemini API hatası oluştu.');
      }
    },
    [prefs.kvkkConsent, hasUsedGuestTrial, localMember, scoped.educationLevel]
  );

  const submitContinuousAnswer = useCallback(() => {
    const selected = continuousAkis.selectedOptionIndex;
    const question = continuousAkis.questions[continuousAkis.currentIndex];
    if (selected === null || !question) return;
    if (!consumeGuestTrialOrPrompt('akis')) return;

    const isCorrect = selected === question.answer;
    if (isCorrect) {
      kokizAudio.playCorrect(prefs.soundEnabled);
    } else {
      kokizAudio.playWrong(prefs.soundEnabled, prefs.vibrationEnabled);
      const diag = question.optionDiagnostics[selected];
      void recordMisconceptionGap({
        questionId: question.id,
        topic: question.topic,
        misconceptionName: diag?.misconceptionName || `${question.topic} Kavram Yanılgısı`,
        rootHint: question.rootHint,
        learningOutcome: question.learningOutcome,
        source: 'akis',
        aiRepairSummary: diag?.briefExplanation,
        subjectHint: question.subject
      });
    }

    setScoped((p) => ({
      ...p,
      completedQuestionIds: p.completedQuestionIds.includes(question.id)
        ? p.completedQuestionIds
        : [...p.completedQuestionIds, question.id]
    }));

    recordInAppStudyHours(question.subject || continuousAkis.topicPrompt, 0.1);
    setContinuousAkis((prev) => ({
      ...prev,
      answerSubmitted: true,
      solvedCount: prev.solvedCount + 1,
      correctCount: isCorrect ? prev.correctCount + 1 : prev.correctCount,
      caughtMisconceptions: isCorrect
        ? prev.caughtMisconceptions
        : Array.from(
            new Set([
              ...prev.caughtMisconceptions,
              question.optionDiagnostics[selected]?.misconceptionName || `${question.topic} Kavram Yanılgısı`
            ])
          )
    }));
  }, [
    continuousAkis,
    consumeGuestTrialOrPrompt,
    prefs.soundEnabled,
    prefs.vibrationEnabled,
    recordMisconceptionGap,
    recordInAppStudyHours
  ]);

  const requestContinuousDiagnosis = useCallback(async () => {
    if (!prefs.kvkkConsent) {
      setContinuousAkis((prev) => ({
        ...prev,
        aiError: 'Yapay zekâ teşhisi için KVKK anonim işleme onayını açmalısın.'
      }));
      return;
    }
    const question = continuousAkis.questions[continuousAkis.currentIndex];
    const selected = continuousAkis.selectedOptionIndex;
    if (!question || selected === null) return;

    setContinuousAkis((prev) => ({ ...prev, aiLoading: true, aiError: null }));
    const cleanReason = anonymizeForAi(continuousAkis.studentReasoning, localMember);
    try {
      const res = await diagnoseFlowAnswerAi(question, selected, cleanReason, localMember);
      setContinuousAkis((prev) => ({ ...prev, aiLoading: false, aiResult: res }));
    } catch (err) {
      setContinuousAkis((prev) => ({
        ...prev,
        aiLoading: false,
        aiError: err instanceof Error ? err.message : 'Teşhis analizi sırasında Gemini API hatası oluştu.'
      }));
    }
  }, [prefs.kvkkConsent, continuousAkis, localMember]);

  const nextContinuousQuestion = useCallback(async () => {
    if (hasUsedGuestTrial('akis')) {
      setActiveGuestLimitPrompt('akis');
      return;
    }
    const nextIdx = continuousAkis.currentIndex + 1;
    if (nextIdx >= continuousAkis.questions.length) {
      setContinuousAkis((prev) => ({ ...prev, loadingMore: true, aiError: null }));
      try {
        const { questions: extra } = await generateAkisQuestionBatchAi(
          continuousAkis.topicPrompt,
          scoped.educationLevel,
          4,
          continuousAkis.batchIndex,
          localMember
        );
        setContinuousAkis((prev) => ({
          ...prev,
          loadingMore: false,
          questions: [...prev.questions, ...extra],
          currentIndex: nextIdx,
          batchIndex: prev.batchIndex + 1,
          selectedOptionIndex: null,
          answerSubmitted: false,
          studentReasoning: '',
          aiError: null,
          aiResult: null
        }));
      } catch (err) {
        setContinuousAkis((prev) => ({
          ...prev,
          loadingMore: false,
          aiError: err instanceof Error ? err.message : 'Yeni sorular alınırken Gemini API hatası oluştu.'
        }));
      }
    } else {
      setContinuousAkis((prev) => ({
        ...prev,
        currentIndex: nextIdx,
        selectedOptionIndex: null,
        answerSubmitted: false,
        studentReasoning: '',
        aiError: null,
        aiResult: null
      }));
    }
  }, [hasUsedGuestTrial, continuousAkis, scoped.educationLevel, localMember]);

  const startQuickScan = useCallback(
    async (rawScope: string) => {
      if (!prefs.kvkkConsent) {
        setStatusBanner('Hızlı Tarama Denemesi oluşturmak için KVKK anonim işleme onayını açmalısın.');
        return;
      }
      if (hasUsedGuestTrial('hizli_tarama')) {
        setActiveGuestLimitPrompt('hizli_tarama');
        return;
      }

      const cleanScope = anonymizeForAi(rawScope, localMember) || 'Matematik ve Fizik Temelleri';
      setAkisSubMode('quick_scan');
      setQuickScan({
        scopePrompt: cleanScope,
        active: true,
        loading: true,
        questions: [],
        currentIndex: 0,
        selectedAnswers: {},
        report: null,
        isAiGenerated: false
      });

      try {
        const { questions, isFallback } = await generateAkisQuestionBatchAi(
          cleanScope,
          scoped.educationLevel,
          10,
          0,
          localMember
        );
        consumeGuestTrialOrPrompt('hizli_tarama');
        setQuickScan((prev) => ({
          ...prev,
          loading: false,
          questions: questions.slice(0, 10),
          isAiGenerated: !isFallback
        }));
      } catch (err) {
        setQuickScan(INITIAL_QUICK_SCAN);
        setStatusBanner(err instanceof Error ? err.message : 'Hızlı tarama soruları oluşturulurken Gemini API hatası oluştu.');
      }
    },
    [prefs.kvkkConsent, hasUsedGuestTrial, consumeGuestTrialOrPrompt, localMember, scoped.educationLevel]
  );

  const nextQuickScanOrFinish = useCallback(() => {
    if (!quickScan.active || quickScan.questions.length === 0) return;
    if (quickScan.currentIndex < quickScan.questions.length - 1) {
      setQuickScan((prev) => ({ ...prev, currentIndex: prev.currentIndex + 1 }));
      return;
    }

    let correctCount = 0;
    const deficiencies: QuickScanDeficiency[] = [];
    quickScan.questions.forEach((q, idx) => {
      const selected = quickScan.selectedAnswers[idx];
      if (selected === q.answer) {
        correctCount++;
      } else {
        const diag = selected !== undefined ? q.optionDiagnostics[selected] : undefined;
        const misconceptionName = diag?.misconceptionName || `${q.topic} Kavram Eksikliği`;
        deficiencies.push({
          questionId: q.id,
          subject: q.subject,
          topic: q.topic,
          misconceptionName,
          rootHint: q.rootHint,
          learningOutcome: q.learningOutcome,
          questionPrompt: q.question,
          selectedOptionText: selected !== undefined ? q.options[selected] || 'Boş' : 'Boş bırakıldı',
          correctOptionText: q.options[q.answer] || ''
        });
        void recordMisconceptionGap({
          questionId: q.id,
          topic: q.topic,
          misconceptionName,
          rootHint: q.rootHint,
          learningOutcome: q.learningOutcome,
          source: 'akis',
          aiRepairSummary: `Hızlı Tarama (${quickScan.scopePrompt}) sonucunda tespit edildi: ${q.rootHint}`,
          subjectHint: q.subject
        });
      }
      recordInAppStudyHours(q.subject || quickScan.scopePrompt, 0.1);
    });

    const total = quickScan.questions.length;
    const summary =
      deficiencies.length === 0
        ? `'${quickScan.scopePrompt}' taramasında ${total}/${total} tam başarı!`
        : `'${quickScan.scopePrompt}' taramasında ${correctCount}/${total} doğru yaptın. Tespit edilen ${deficiencies.length} eksik konu Eksiklerim listene eklendi.`;

    setQuickScan((prev) => ({
      ...prev,
      active: false,
      report: {
        scopePrompt: prev.scopePrompt,
        questions: prev.questions,
        selectedAnswers: prev.selectedAnswers,
        correctCount,
        overallSummary: summary,
        deficiencies,
        isAiGenerated: prev.isAiGenerated
      }
    }));
  }, [quickScan, recordMisconceptionGap, recordInAppStudyHours]);

  // --- kökiz Lab ---

  const generateCustomLabScenario = useCallback(
    async (rawTopic: string) => {
      if (!prefs.kvkkConsent) {
        setLabScenarioError('Senaryoyu yapay zekâ ile hazırlamak için KVKK onayını açmalısın.');
        return;
      }
      const cleaned = anonymizeForAi(rawTopic, localMember);
      if (!cleaned) {
        setLabScenarioError('Lütfen üzerinde çalışmak istediğin bir konu veya senaryo yaz.');
        return;
      }
      if (hasUsedGuestTrial('lab_senaryo')) {
        setActiveGuestLimitPrompt('lab_senaryo');
        return;
      }

      setLabTopicPrompt(cleaned);
      setLabScenarioLoading(true);
      setLabScenarioError(null);
      setLabAiResult(null);
      setLabAiError(null);
      try {
        const scenario = await generateLabScenarioAi(labMode, cleaned, scoped.educationLevel, localMember);
        consumeGuestTrialOrPrompt('lab_senaryo');
        setLabScenario(scenario);
        setSelectedRuptureStep(0);
      } catch (err) {
        setLabScenarioError(
          err instanceof Error ? err.message : 'Senaryo oluşturulurken Gemini API hatası oluştu.'
        );
      } finally {
        setLabScenarioLoading(false);
      }
    },
    [prefs.kvkkConsent, localMember, hasUsedGuestTrial, consumeGuestTrialOrPrompt, labMode, scoped.educationLevel]
  );

  const loadSampleLabScenario = useCallback(() => {
    const q = DEMO_QUESTIONS[0];
    setLabTopicPrompt(q.topic);
    setLabScenario({
      id: q.id,
      subject: q.subject,
      topic: q.topic,
      question: q.question,
      solutionSteps: q.solutionSteps,
      rootHint: q.rootHint,
      learningOutcome: q.learningOutcome,
      isAiGenerated: false
    });
    setSelectedRuptureStep(0);
    setLabAiResult(null);
    setLabAiError(null);
  }, []);

  const runLabAnalysis = useCallback(async () => {
    if (!prefs.kvkkConsent) {
      setLabAiError('kökiz Lab yapay zekâ analizi için KVKK onayını etkinleştirmen gerekiyor.');
      return;
    }
    const trialKey = trialFeatureForLabMode(labMode);
    if (hasUsedGuestTrial(trialKey)) {
      setActiveGuestLimitPrompt(trialKey);
      return;
    }

    const scenario: DynamicLabScenario = labScenario ?? {
      id: DEMO_QUESTIONS[0].id,
      subject: DEMO_QUESTIONS[0].subject,
      topic: DEMO_QUESTIONS[0].topic,
      question: DEMO_QUESTIONS[0].question,
      solutionSteps: DEMO_QUESTIONS[0].solutionSteps,
      rootHint: DEMO_QUESTIONS[0].rootHint,
      learningOutcome: DEMO_QUESTIONS[0].learningOutcome,
      isAiGenerated: false
    };

    setLabAiLoading(true);
    setLabAiError(null);
    const cleanInput = anonymizeForAi(labStudentInput, localMember);
    let res: AiDiagnosisResult;
    try {
      res = await analyzeLabModeAi(
        labMode,
        scenario,
        selectedRuptureStep,
        cleanInput,
        localMember
      );
      consumeGuestTrialOrPrompt(trialKey);
    } catch (err) {
      setLabAiLoading(false);
      setLabAiError(err instanceof Error ? err.message : 'Laboratuvar analizi sırasında Gemini API hatası oluştu.');
      return;
    }
    setLabAiLoading(false);
    setLabAiResult(res);
    recordInAppStudyHours(scenario.subject || scenario.topic, 0.2);

    const summary = `${res.cognitiveTrigger} Karşı örnek: ${res.counterExample}`;
    if (uid) {
      void addCloudLabSession(uid, {
        mode: labMode,
        topic: scenario.topic,
        misconceptionName: res.misconceptionName,
        summary
      });
    } else {
      setScoped((prev) => ({
        ...prev,
        labSessions: [
          {
            id: `local_lab_${crypto.randomUUID()}`,
            userId: localMember ? 'local_member' : 'guest',
            mode: labMode,
            topic: scenario.topic,
            misconceptionName: res.misconceptionName,
            summary,
            createdAtMillis: Date.now()
          },
          ...prev.labSessions.slice(0, 15)
        ]
      }));
    }

    await recordMisconceptionGap({
      questionId: scenario.id,
      topic: scenario.topic,
      misconceptionName: res.misconceptionName,
      rootHint: scenario.rootHint,
      learningOutcome: scenario.learningOutcome,
      source: 'lab',
      aiRepairSummary: res.cognitiveTrigger,
      subjectHint: scenario.subject
    });
  }, [
    prefs.kvkkConsent,
    labMode,
    hasUsedGuestTrial,
    consumeGuestTrialOrPrompt,
    labScenario,
    selectedRuptureStep,
    labStudentInput,
    localMember,
    recordInAppStudyHours,
    uid,
    recordMisconceptionGap
  ]);

  const openGapInLab = useCallback((gap: MisconceptionGapDoc) => {
    setLabModeState('otopsi');
    setLabTopicPrompt(gap.topic);
    setLabScenario({
      id: `lab_gap_${gap.id}`,
      subject: gap.subjectHint || 'Matematik',
      topic: gap.topic,
      question: `'${gap.topic}' konusunda tespit edilen '${gap.misconceptionName}' yanılgısını inceleyelim: Bu kavramı hangi temel varsayım altında uygularsın?`,
      solutionSteps: [
        `1. '${gap.topic}' için temel tanım ve geçerlilik koşulunu yaz.`,
        `2. '${gap.misconceptionName}' hatasının tetiklendiği adımı incele.`,
        `3. Kök ipucu ile doğrula: ${gap.rootHint}`
      ],
      rootHint: gap.rootHint,
      learningOutcome: gap.learningOutcome,
      isAiGenerated: false
    });
    setLabStudentInput(`Bu konuda '${gap.misconceptionName}' yanılgısına düştüm; kırılma noktamı görmek istiyorum.`);
    setLabAiResult(null);
    setLabAiError(null);
    navigate('kokiz_lab');
  }, [navigate]);

  const openQuestionInLab = useCallback((q: QuestionCard) => {
    setLabModeState('kopma');
    setLabTopicPrompt(q.topic);
    setLabScenario({
      id: `lab_q_${q.id}`,
      subject: q.subject,
      topic: q.topic,
      question: q.question,
      solutionSteps: q.solutionSteps,
      rootHint: q.rootHint,
      learningOutcome: q.learningOutcome,
      isAiGenerated: false
    });
    setSelectedRuptureStep(0);
    setLabStudentInput('');
    setLabAiResult(null);
    setLabAiError(null);
    navigate('kokiz_lab');
  }, [navigate]);

  // --- 3D Lab ---

  const generate3DScene = useCallback(
    async (rawPrompt: string) => {
      if (!prefs.kvkkConsent) {
        setScene3DError('3D sahne üretimi için KVKK anonim işleme onayını açmalısın.');
        return;
      }
      if (hasUsedGuestTrial('sahne_3d')) {
        setActiveGuestLimitPrompt('sahne_3d');
        return;
      }
      const clean = anonymizeForAi(rawPrompt, localMember) || DEFAULT_3D_SCENE.promptUsed;
      setScene3DPrompt(clean);
      setScene3DLoading(true);
      setScene3DError(null);
      try {
        const spec = await generate3DSceneAi(clean, localMember);
        consumeGuestTrialOrPrompt('sahne_3d');
        setActiveScene3D(spec);
      } catch (err) {
        setScene3DError(
          err instanceof Error ? err.message : '3D sahne üretilirken Gemini API hatası oluştu.'
        );
      } finally {
        setScene3DLoading(false);
      }
    },
    [prefs.kvkkConsent, hasUsedGuestTrial, consumeGuestTrialOrPrompt, localMember]
  );

  // --- Sinaptik ---

  const startSinaptikRun = useCallback(
    async (level: EducationLevel, areas: string[]) => {
      if (!prefs.kvkkConsent) {
        setStatusBanner('Sinaptik oyununu başlatmak için KVKK onayını açmalısın.');
        return;
      }
      if (hasUsedGuestTrial('fetih')) {
        setActiveGuestLimitPrompt('fetih');
        return;
      }
      const effectiveLevel = isSignedIn && localMember ? localMember.educationLevel : level;
      const chosenAreas =
        areas.length >= 3
          ? areas.slice(0, 3)
          : (effectiveLevel === 'lise'
              ? SINAPTIK_LISE_AREAS
              : universityAreasFor(scoped.universityDepartment, scoped.subjects)
            ).slice(0, 3);

      setSinaptikRun({
        ...INITIAL_SINAPTIK,
        active: true,
        paused: false,
        educationLevel: effectiveLevel,
        selectedAreas: chosenAreas,
        loadingQuestion: true
      });

      try {
        const firstQ = await generateSinaptikQuestionAi(
          chosenAreas[0],
          effectiveLevel,
          scoped.universityDepartment,
          1,
          localMember
        );
        consumeGuestTrialOrPrompt('fetih');
        setSinaptikRun((prev) => ({
          ...prev,
          loadingQuestion: false,
          currentQuestion: firstQ,
          secondsRemaining: 30
        }));
      } catch (err) {
        setSinaptikRun(INITIAL_SINAPTIK);
        setStatusBanner(err instanceof Error ? err.message : 'Sinaptik sorusu üretilirken Gemini API hatası oluştu.');
      }
    },
    [
      prefs.kvkkConsent,
      hasUsedGuestTrial,
      consumeGuestTrialOrPrompt,
      isSignedIn,
      localMember,
      scoped.universityDepartment,
      scoped.subjects
    ]
  );

  const submitSinaptikOption = useCallback(
    (idx: number) => {
      const q = sinaptikRun.currentQuestion;
      if (!q || sinaptikRun.answerSubmitted || !sinaptikRun.active || sinaptikRun.paused) return;

      const isCorrect = idx === q.correctIndex;
      const nextAnswered = sinaptikRun.answeredCount + 1;
      const earnedLifeBonus = isCorrect && nextAnswered % 5 === 0;
      let nextLives = isCorrect ? sinaptikRun.lives : Math.max(0, sinaptikRun.lives - 1);
      if (earnedLifeBonus) {
        nextLives = Math.min(sinaptikRun.maxLives, nextLives + 1);
      }
      const nextScore = isCorrect ? sinaptikRun.score + 20 : sinaptikRun.score;

      if (isCorrect) {
        if (earnedLifeBonus) kokizAudio.playLifeBonus(prefs.soundEnabled);
        else kokizAudio.playCorrect(prefs.soundEnabled);
      } else {
        kokizAudio.playWrong(prefs.soundEnabled, prefs.vibrationEnabled);
        void recordMisconceptionGap({
          questionId: q.id,
          topic: q.area,
          misconceptionName: q.misconceptionName,
          rootHint: q.rootHint,
          learningOutcome: q.learningOutcome,
          source: 'fetih',
          aiRepairSummary: `Sinaptik oyununda tespit edildi: ${q.rootHint}`,
          subjectHint: q.area
        });
      }

      recordInAppStudyHours(q.area, 0.05);

      const newNode: SynapseNode = {
        id: nextAnswered,
        area: q.area,
        angleDeg: ((nextAnswered - 1) * 47) % 360,
        ringLayer: Math.floor((nextAnswered - 1) / 5) + 1,
        isDamaged: !isCorrect,
        questionNumber: nextAnswered
      };

      const scoreKey = `${sinaptikRun.educationLevel}|${q.area}`;
      setScoped((prev) => ({
        ...prev,
        sinaptikBestByLevelSubject:
          nextScore > (prev.sinaptikBestByLevelSubject[scoreKey] || 0)
            ? { ...prev.sinaptikBestByLevelSubject, [scoreKey]: nextScore }
            : prev.sinaptikBestByLevelSubject
      }));

      if (uid && nextScore > duelBestScore) {
        setDuelBestScore(nextScore);
        void updateCloudProfileFields(uid, { duelBestScore: nextScore }).catch(() => {});
      }

      setSinaptikRun((prev) => ({
        ...prev,
        selectedOptionIndex: idx,
        answerSubmitted: true,
        lives: nextLives,
        score: nextScore,
        answeredCount: nextAnswered,
        correctCount: isCorrect ? prev.correctCount + 1 : prev.correctCount,
        finished: nextLives <= 0,
        active: nextLives > 0,
        lastOutcomeMessage: isCorrect
          ? earnedLifeBonus
            ? 'Doğru cevap! 5. soruya ulaştığın için +1 Can eklendi.'
            : 'Doğru! Beyin ağına yeni sinaptik bağlantı eklendi.'
          : 'Yanlış cevap. Sinaptik bağlantı hasar aldı (-1 can).',
        lastMisconceptionHint: q.rootHint,
        nodes: [...prev.nodes, newNode],
        caughtMisconceptions: isCorrect
          ? prev.caughtMisconceptions
          : Array.from(new Set([...prev.caughtMisconceptions, q.misconceptionName]))
      }));
    },
    [
      sinaptikRun,
      prefs.soundEnabled,
      prefs.vibrationEnabled,
      recordMisconceptionGap,
      recordInAppStudyHours,
      uid,
      duelBestScore
    ]
  );

  const nextSinaptikQuestion = useCallback(async () => {
    if (sinaptikRun.lives <= 0) return;
    const nextNum = sinaptikRun.answeredCount + 1;
    const area = sinaptikRun.selectedAreas[(nextNum - 1) % sinaptikRun.selectedAreas.length] || 'Genel Kültür';
    setSinaptikRun((prev) => ({
      ...prev,
      loadingQuestion: true,
      selectedOptionIndex: null,
      answerSubmitted: false,
      lastOutcomeMessage: null,
      lastMisconceptionHint: null,
      secondsRemaining: 30
    }));
    try {
      const q = await generateSinaptikQuestionAi(
        area,
        sinaptikRun.educationLevel,
        scoped.universityDepartment,
        nextNum,
        localMember
      );
      setSinaptikRun((prev) => ({
        ...prev,
        loadingQuestion: false,
        currentQuestion: q,
        secondsRemaining: 30
      }));
    } catch (err) {
      setSinaptikRun((prev) => ({
        ...prev,
        loadingQuestion: false,
        paused: true
      }));
      setStatusBanner(err instanceof Error ? err.message : 'Sonraki Sinaptik sorusu alınırken Gemini API hatası oluştu.');
    }
  }, [sinaptikRun, scoped.universityDepartment, localMember]);

  const getSinaptikLeaderboard = useCallback(
    (level: EducationLevel, subject: string): SinaptikLeaderboardEntry[] => {
      const userScore = scoped.sinaptikBestByLevelSubject[`${level}|${subject}`] || duelBestScore;
      const baseRivals: Omit<SinaptikLeaderboardEntry, 'rank'>[] =
        level === 'lise'
          ? [
              { displayName: 'Sinaptik Öğrenci #104', score: 240, level, subject },
              { displayName: 'Sinaptik Öğrenci #219', score: 180, level, subject },
              { displayName: 'Sinaptik Öğrenci #382', score: 120, level, subject }
            ]
          : [
              { displayName: 'Üniversite Adayı #407', score: 260, level, subject },
              { displayName: 'Üniversite Adayı #512', score: 160, level, subject },
              { displayName: 'Üniversite Adayı #691', score: 100, level, subject }
            ];

      const merged = [
        ...baseRivals,
        {
          displayName: isSignedIn ? 'Sen (Hesabın)' : 'Sen (Misafir)',
          score: userScore,
          level,
          subject,
          isCurrentUser: true
        }
      ].sort((a, b) => b.score - a.score);

      return merged.map((entry, idx) => ({ ...entry, rank: idx + 1 }));
    },
    [scoped.sinaptikBestByLevelSubject, duelBestScore, isSignedIn]
  );

  // --- kökiz Sohbet ---

  const sendChatMessage = useCallback(
    async (rawPrompt: string) => {
      if (!prefs.kvkkConsent) {
        setStatusBanner('kökiz Sohbet için KVKK anonim işleme onayını açmalısın.');
        return;
      }
      if (hasUsedGuestTrial('sohbet')) {
        setActiveGuestLimitPrompt('sohbet');
        return;
      }
      const cleanPrompt = anonymizeForAi(rawPrompt, localMember);
      if (!cleanPrompt) return;

      const roleTitle = CHAT_ROLE_META[chatRole].title;
      const userMsg: ChatMessage = {
        id: `u_${crypto.randomUUID().slice(0, 8)}`,
        isFromUser: true,
        text: cleanPrompt,
        roleTitle
      };
      setChatMessages((prev) => [...prev, userMsg]);
      setChatLoading(true);

      const historySnapshot = [...chatMessages, userMsg];
      try {
        const reply = await generateChatReplyAi(chatRole, cleanPrompt, historySnapshot, localMember);
        consumeGuestTrialOrPrompt('sohbet');
        setChatLoading(false);
        setChatMessages((prev) => [
          ...prev,
          {
            id: `a_${crypto.randomUUID().slice(0, 8)}`,
            isFromUser: false,
            text: reply,
            roleTitle
          }
        ]);
      } catch (err) {
        setChatLoading(false);
        const detail =
          err instanceof Error && err.message.trim()
            ? err.message
            : 'Gemini API yanıtı alınamadı. API anahtarını veya bağlantını kontrol edip tekrar dene.';
        setChatMessages((prev) => [
          ...prev,
          {
            id: `err_${crypto.randomUUID().slice(0, 8)}`,
            isFromUser: false,
            text: detail,
            roleTitle,
            isError: true
          }
        ]);
      }
    },
    [prefs.kvkkConsent, hasUsedGuestTrial, localMember, chatRole, chatMessages, consumeGuestTrialOrPrompt]
  );

  const retryChatMessage = useCallback(
    async (messageId: string) => {
      const idx = chatMessages.findIndex((m) => m.id === messageId);
      if (idx <= 0) return;
      const prevUser = [...chatMessages.slice(0, idx)].reverse().find((m) => m.isFromUser);
      if (!prevUser) return;
      setChatMessages((prev) => prev.filter((m) => m.id !== messageId));
      await sendChatMessage(prevUser.text);
    },
    [chatMessages, sendChatMessage]
  );

  const saveMessageToProgram = useCallback((msg: ChatMessage) => {
    const newItem: StudyProgramItem = {
      id: `prog_chat_${crypto.randomUUID().slice(0, 6)}`,
      dayLabel: 'Bu Hafta',
      timeSlot: '20:00 - 20:45',
      subject: msg.roleTitle,
      topic: 'Sohbet Kavram Tekrarı',
      goalNote: msg.text.slice(0, 140),
      isCompleted: false,
      source: 'ai'
    };
    setScoped((p) => ({ ...p, programItems: [newItem, ...p.programItems] }));
    setStatusBanner('Asistan notu Profilindeki Çalışma Programına eklendi.');
  }, []);

  const memberBadgeLabel = useMemo(() => {
    if (localMember?.firstName) return localMember.firstName;
    if (cloudUser) return 'Bulut Üyesi';
    return 'Misafir';
  }, [localMember, cloudUser]);

  const memberInitials = useMemo(() => {
    if (localMember) {
      return `${localMember.firstName.charAt(0)}${localMember.lastName.charAt(0)}`.toUpperCase();
    }
    if (cloudUser?.displayName) {
      const parts = cloudUser.displayName.trim().split(/\s+/);
      return parts
        .slice(0, 2)
        .map((p) => p.charAt(0).toUpperCase())
        .join('');
    }
    return '';
  }, [localMember, cloudUser]);

  const toggleThemeMode = useCallback(() => {
    setPrefs((p) => ({
      ...p,
      themeMode:
        p.themeMode === 'warm_linen'
          ? 'pure_black'
          : p.themeMode === 'pure_black'
            ? 'light'
            : 'warm_linen'
    }));
  }, []);

  const value = useMemo<KokizContextValue>(
    () => ({
      hasPassedLaunchWelcome,
      finishLaunchWelcome,
      resetToWelcome,
      destination,
      navigate,
      canGoBack,
      canGoForward,
      goBack,
      goForward,
      cloudUser,
      localMember,
      isSignedIn,
      isCloudSynced,
      firebaseConfigured: isFirebaseWebConfigured,
      authLoading,
      memberBadgeLabel,
      memberInitials,
      rememberMe,
      setRememberMe,
      authSheet,
      openAuthSheet,
      closeAuthSheet,
      clearAuthError,
      registerLocalMember,
      loginLocalMember,
      signInWithGoogle,
      signOutUser,
      updateProfileDetails,
      updateAvatarDataUrl,
      activeLegalDoc,
      openLegalDoc: (doc) => setActiveLegalDoc(doc),
      closeLegalDoc: () => setActiveLegalDoc(null),
      statusBanner,
      showBanner: (msg) => setStatusBanner(msg),
      clearStatusBanner: () => setStatusBanner(null),
      prefs,
      setThemeMode: (themeMode) => setPrefs((p) => ({ ...p, themeMode })),
      toggleThemeMode,
      setKvkkConsent,
      setAnalyticsCookiesEnabled: (analyticsCookiesEnabled) =>
        setPrefs((p) => ({ ...p, analyticsCookiesEnabled })),
      setSoundEnabled: (soundEnabled) => setPrefs((p) => ({ ...p, soundEnabled })),
      setTtsEnabled: (ttsEnabled) => setPrefs((p) => ({ ...p, ttsEnabled })),
      setVibrationEnabled: (vibrationEnabled) => setPrefs((p) => ({ ...p, vibrationEnabled })),
      setNotificationsEnabled: (notificationsEnabled) =>
        setPrefs((p) => ({ ...p, notificationsEnabled })),
      setReminderTime: (reminderTime) => setPrefs((p) => ({ ...p, reminderTime })),
      sendReminderPreview,
      resetGuestDemo,
      hasUsedGuestTrial,
      activeGuestLimitPrompt,
      dismissGuestLimitPrompt: () => setActiveGuestLimitPrompt(null),
      educationLevel: localMember?.educationLevel ?? scoped.educationLevel,
      setEducationLevel: (educationLevel) => setScoped((p) => ({ ...p, educationLevel })),
      universityDepartment: scoped.universityDepartment,
      setUniversityDepartment: (universityDepartment) =>
        setScoped((p) => ({ ...p, universityDepartment })),
      subjects: scoped.subjects,
      adjustSubjectHours: (id, delta) =>
        setScoped((p) => ({
          ...p,
          subjects: p.subjects.map((s) =>
            s.id === id
              ? { ...s, studyHours: Math.max(0, Number((s.studyHours + delta).toFixed(2))) }
              : s
          )
        })),
      resetSubjectHours: (id) =>
        setScoped((p) => ({
          ...p,
          subjects: p.subjects.map((s) => (s.id === id ? { ...s, studyHours: 0 } : s))
        })),
      addSubjectValidated,
      editSubjectValidated,
      deleteSubject,
      programItems: scoped.programItems,
      saveProgramItem,
      generateAiProgram,
      toggleProgramItem: (id) =>
        setScoped((p) => ({
          ...p,
          programItems: p.programItems.map((it) =>
            it.id === id ? { ...it, isCompleted: !it.isCompleted } : it
          )
        })),
      deleteProgramItem: (id) =>
        setScoped((p) => ({
          ...p,
          programItems: p.programItems.filter((it) => it.id !== id)
        })),
      gaps: scoped.gaps,
      gapNotes: scoped.gapNotes,
      saveGapNote: (gapId, note) =>
        setScoped((p) => ({
          ...p,
          gapNotes: { ...p.gapNotes, [gapId]: note.slice(0, 1000) }
        })),
      updateGapStatus: (gapId, status) => {
        if (uid) {
          void updateCloudGapStatus(uid, gapId, status).catch(() => {});
        } else {
          setScoped((p) => ({
            ...p,
            gaps: p.gaps.map((g) => (g.id === gapId ? { ...g, status } : g))
          }));
        }
      },
      removeGap: (gapId) => {
        if (uid) {
          void deleteCloudGap(uid, gapId).catch(() => {});
        } else {
          setScoped((p) => ({
            ...p,
            gaps: p.gaps.filter((g) => g.id !== gapId)
          }));
        }
      },
      resolveSubjectForGap,
      selectedEksiklerimSubject,
      setSelectedEksiklerimSubject,
      selectedGapFilter,
      setSelectedGapFilter,
      learningPace: scoped.learningPace,
      setLearningPace: (learningPace) => setScoped((p) => ({ ...p, learningPace })),
      labSessions: scoped.labSessions,
      bookmarkedTopicIds: scoped.bookmarkedTopicIds,
      toggleBookmark: (topicId) => {
        const next = scoped.bookmarkedTopicIds.includes(topicId)
          ? scoped.bookmarkedTopicIds.filter((id) => id !== topicId)
          : [...scoped.bookmarkedTopicIds, topicId];
        setScoped((p) => ({ ...p, bookmarkedTopicIds: next }));
        if (uid) {
          void updateCloudProfileFields(uid, { bookmarkedTopicIds: next }).catch(() => {});
        }
      },
      completedQuestionIds: scoped.completedQuestionIds,
      duelBestScore,
      subjectSummaries,
      akisSubMode,
      setAkisSubMode,
      continuousAkis,
      setContinuousTopicPrompt: (val) =>
        setContinuousAkis((p) => ({ ...p, topicPrompt: val.slice(0, 220) })),
      startContinuousAkis,
      selectContinuousOption: (idx) =>
        setContinuousAkis((p) => (p.answerSubmitted ? p : { ...p, selectedOptionIndex: idx })),
      setContinuousReasoning: (val) =>
        setContinuousAkis((p) => ({ ...p, studentReasoning: val.slice(0, 500) })),
      submitContinuousAnswer,
      requestContinuousDiagnosis,
      nextContinuousQuestion,
      finishContinuousAkis: () =>
        setContinuousAkis((p) => ({ ...p, sessionActive: false, sessionFinished: true })),
      resetContinuousAkis: () =>
        setContinuousAkis((p) => ({ ...INITIAL_CONTINUOUS, topicPrompt: p.topicPrompt })),
      quickScan,
      setQuickScanScope: (val) =>
        setQuickScan((p) => ({ ...p, scopePrompt: val.slice(0, 240) })),
      startQuickScan,
      selectQuickScanOption: (idx) =>
        setQuickScan((p) =>
          p.active && !p.loading && !p.report
            ? { ...p, selectedAnswers: { ...p.selectedAnswers, [p.currentIndex]: idx } }
            : p
        ),
      nextQuickScanOrFinish,
      resetQuickScan: () =>
        setQuickScan((p) => ({ ...INITIAL_QUICK_SCAN, scopePrompt: p.scopePrompt })),
      labMode,
      setLabMode: (mode) => {
        setLabModeState(mode);
        setLabAiResult(null);
        setLabAiError(null);
        setSelectedRuptureStep(0);
      },
      labTopicPrompt,
      setLabTopicPrompt: (val) => {
        setLabTopicPrompt(val.slice(0, 240));
        setLabScenarioError(null);
      },
      labScenario,
      labScenarioLoading,
      labScenarioError,
      generateCustomLabScenario,
      loadSampleLabScenario,
      clearLabScenario: () => {
        setLabScenario(null);
        setLabStudentInput('');
        setLabAiResult(null);
        setLabAiError(null);
      },
      selectedRuptureStep,
      setSelectedRuptureStep,
      labStudentInput,
      setLabStudentInput: (val) => setLabStudentInput(val.slice(0, 700)),
      labAiLoading,
      labAiError,
      labAiResult,
      runLabAnalysis,
      openGapInLab,
      openQuestionInLab,
      scene3DPrompt,
      setScene3DPrompt,
      activeScene3D,
      scene3DLoading,
      scene3DError,
      generate3DScene,
      sinaptikRun,
      sinaptikSelectedSubjectFilter,
      setSinaptikSelectedSubjectFilter,
      startSinaptikRun,
      submitSinaptikOption,
      nextSinaptikQuestion,
      setSinaptikPaused: (paused) => setSinaptikRun((p) => ({ ...p, paused })),
      resetSinaptikRun: () => setSinaptikRun(INITIAL_SINAPTIK),
      getSinaptikLeaderboard,
      chatRole,
      setChatRole: (role) => {
        setChatRole(role);
        setChatMessages([
          {
            id: `welcome_${role}`,
            isFromUser: false,
            text:
              role === 'socratic'
                ? 'Sokratik Koç hazır. Sorunu veya aklına takılan adımı yaz.'
                : role === 'fast'
                  ? 'Hızlı Kontrol hazır. Kavramı yaz, en fazla 4 net cümleyle özetleyeyim.'
                  : 'Türev & Fizik Uzmanı hazır. Matematik veya mekanik problemini paylaş.',
            roleTitle: CHAT_ROLE_META[role].title
          }
        ]);
      },
      chatMessages,
      chatLoading,
      sendChatMessage,
      retryChatMessage,
      saveMessageToProgram,
      clearChatHistory: () => setChatMessages([])
    }),
    [
      hasPassedLaunchWelcome,
      finishLaunchWelcome,
      resetToWelcome,
      destination,
      navigate,
      canGoBack,
      canGoForward,
      goBack,
      goForward,
      cloudUser,
      localMember,
      isSignedIn,
      isCloudSynced,
      authLoading,
      memberBadgeLabel,
      memberInitials,
      rememberMe,
      setRememberMe,
      authSheet,
      openAuthSheet,
      closeAuthSheet,
      clearAuthError,
      registerLocalMember,
      loginLocalMember,
      signInWithGoogle,
      signOutUser,
      updateProfileDetails,
      updateAvatarDataUrl,
      activeLegalDoc,
      statusBanner,
      prefs,
      toggleThemeMode,
      setKvkkConsent,
      sendReminderPreview,
      resetGuestDemo,
      hasUsedGuestTrial,
      activeGuestLimitPrompt,
      scoped,
      addSubjectValidated,
      editSubjectValidated,
      deleteSubject,
      saveProgramItem,
      generateAiProgram,
      resolveSubjectForGap,
      selectedEksiklerimSubject,
      selectedGapFilter,
      duelBestScore,
      subjectSummaries,
      akisSubMode,
      continuousAkis,
      startContinuousAkis,
      submitContinuousAnswer,
      requestContinuousDiagnosis,
      nextContinuousQuestion,
      quickScan,
      startQuickScan,
      nextQuickScanOrFinish,
      labMode,
      labTopicPrompt,
      labScenario,
      labScenarioLoading,
      labScenarioError,
      generateCustomLabScenario,
      loadSampleLabScenario,
      selectedRuptureStep,
      labStudentInput,
      labAiLoading,
      labAiError,
      labAiResult,
      runLabAnalysis,
      openGapInLab,
      openQuestionInLab,
      scene3DPrompt,
      activeScene3D,
      scene3DLoading,
      scene3DError,
      generate3DScene,
      sinaptikRun,
      sinaptikSelectedSubjectFilter,
      startSinaptikRun,
      submitSinaptikOption,
      nextSinaptikQuestion,
      getSinaptikLeaderboard,
      chatRole,
      chatMessages,
      chatLoading,
      sendChatMessage,
      retryChatMessage,
      saveMessageToProgram,
      uid
    ]
  );

  return <KokizContext.Provider value={value}>{children}</KokizContext.Provider>;
};

export function useKokiz(): KokizContextValue {
  const ctx = useContext(KokizContext);
  if (!ctx) throw new Error('useKokiz must be used within KokizProvider');
  return ctx;
}
