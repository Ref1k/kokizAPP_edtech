import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { User } from 'firebase/auth';
import {
  AiDiagnosisResult,
  AkisSubMode,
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
  MisconceptionGapDoc,
  QuestionCard,
  QuickScanDeficiency,
  QuickScanReport,
  SinaptikLeaderboardEntry,
  SinaptikQuestion,
  StudyProgramItem,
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
  diagnoseFlowAnswerAi,
  generate3DSceneAi,
  generateAkisQuestionBatchAi,
  generateChatReplyAi,
  generateLabScenarioAi,
  generateSinaptikQuestionAi
} from '../services/ai';
import { kokizAudio } from '../services/audio';
import { anonymizeForAi } from '../services/security';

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

const PREFS_KEY = 'kokiz_web_prefs_v1';

interface GlobalPrefs {
  themeMode: KokizThemeMode;
  kvkkConsent: boolean;
  soundEnabled: boolean;
  ttsEnabled: boolean;
  vibrationEnabled: boolean;
  guestUsedFeatures: GuestTrialFeatureKey[];
}

const DEFAULT_PREFS: GlobalPrefs = {
  themeMode: 'warm_linen',
  kvkkConsent: true,
  soundEnabled: true,
  ttsEnabled: true,
  vibrationEnabled: true,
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

function scopeKey(uid: string | null): string {
  return `kokiz_web_scope_${uid ? `cloud_${uid}` : 'guest'}`;
}

function readScopedStore(uid: string | null): ScopedLocalStore {
  try {
    const raw = localStorage.getItem(scopeKey(uid));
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

function saveScopedStore(uid: string | null, store: ScopedLocalStore) {
  try {
    localStorage.setItem(scopeKey(uid), JSON.stringify(store));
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
}

interface KokizContextValue {
  destination: KokizDestination;
  navigate: (dest: KokizDestination) => void;
  cloudUser: User | null;
  isSignedIn: boolean;
  authLoading: boolean;
  statusBanner: string | null;
  clearStatusBanner: () => void;
  prefs: GlobalPrefs;
  setThemeMode: (mode: KokizThemeMode) => void;
  setKvkkConsent: (enabled: boolean) => void;
  setSoundEnabled: (enabled: boolean) => void;
  setTtsEnabled: (enabled: boolean) => void;
  setVibrationEnabled: (enabled: boolean) => void;
  hasUsedGuestTrial: (feature: GuestTrialFeatureKey) => boolean;
  activeGuestLimitPrompt: GuestTrialFeatureKey | null;
  dismissGuestLimitPrompt: () => void;
  signInWithGoogle: () => Promise<void>;
  signOutUser: () => Promise<void>;

  // Scoped user state
  educationLevel: EducationLevel;
  setEducationLevel: (level: EducationLevel) => void;
  universityDepartment: string;
  setUniversityDepartment: (dept: string) => void;
  subjects: UserSubject[];
  adjustSubjectHours: (subjectId: string, deltaHours: number) => void;
  resetSubjectHours: (subjectId: string) => void;
  addSubject: (name: string, targetHours: number) => void;
  programItems: StudyProgramItem[];
  addProgramItem: (item: Omit<StudyProgramItem, 'id' | 'isCompleted'>) => void;
  toggleProgramItem: (id: string) => void;
  deleteProgramItem: (id: string) => void;
  gaps: MisconceptionGapDoc[];
  gapNotes: Record<string, string>;
  saveGapNote: (gapId: string, note: string) => void;
  updateGapStatus: (gapId: string, status: GapStatus) => void;
  removeGap: (gapId: string) => void;
  learningPace: LearningPaceMode;
  setLearningPace: (pace: LearningPaceMode) => void;
  labSessions: LabSessionDoc[];
  bookmarkedTopicIds: string[];
  toggleBookmark: (topicId: string) => void;
  duelBestScore: number;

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
  resetSinaptikRun: () => void;
  getSinaptikLeaderboard: (level: EducationLevel, subject: string) => SinaptikLeaderboardEntry[];

  // kökiz Sohbet
  chatRole: ChatRoleKey;
  setChatRole: (role: ChatRoleKey) => void;
  chatMessages: ChatMessage[];
  chatLoading: boolean;
  sendChatMessage: (prompt: string) => Promise<void>;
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
  nodes: []
};

export const KokizProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [destination, setDestination] = useState<KokizDestination>('ana_menu');
  const [cloudUser, setCloudUser] = useState<User | null>(null);
  const [authLoading, setAuthLoading] = useState(true);
  const [statusBanner, setStatusBanner] = useState<string | null>(null);
  const [prefs, setPrefs] = useState<GlobalPrefs>(() => readPrefs());
  const [activeGuestLimitPrompt, setActiveGuestLimitPrompt] = useState<GuestTrialFeatureKey | null>(null);

  const uid = cloudUser?.uid ?? null;
  const isSignedIn = Boolean(uid);

  const [scoped, setScoped] = useState<ScopedLocalStore>(() => readScopedStore(null));
  const [duelBestScore, setDuelBestScore] = useState(0);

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

  // Persist scoped store changes
  useEffect(() => {
    saveScopedStore(uid, scoped);
  }, [uid, scoped]);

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

      const nextScoped = readScopedStore(user?.uid ?? null);
      setScoped(nextScoped);

      if (!user) {
        setDuelBestScore(0);
        return;
      }

      try {
        const profile = await ensureCloudUserProfile(user.uid, prefs.kvkkConsent);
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
          (err) => setStatusBanner(`Bulut profil hatası: ${err}`)
        );

        unsubGaps = observeCloudGaps(
          user.uid,
          (cloudGaps) => {
            setScoped((prev) => ({ ...prev, gaps: cloudGaps }));
          },
          (err) => setStatusBanner(`Eksiklerim senkronizasyon hatası: ${err}`)
        );

        unsubLab = observeCloudLabSessions(
          user.uid,
          (sessions) => {
            setScoped((prev) => ({ ...prev, labSessions: sessions }));
          },
          () => {}
        );
      } catch (err) {
        setStatusBanner(err instanceof Error ? err.message : 'Bulut bağlantısı kurulamadı.');
      }
    });

    return () => {
      unsubAuth();
      unsubProfile();
      unsubGaps();
      unsubLab();
    };
  }, []);

  // Sinaptik 30-second countdown timer when active & unanswered
  useEffect(() => {
    if (!sinaptikRun.active || sinaptikRun.finished || sinaptikRun.answerSubmitted || sinaptikRun.loadingQuestion) {
      return;
    }
    if (destination !== 'fetih') return;

    const timer = window.setInterval(() => {
      setSinaptikRun((prev) => {
        if (!prev.active || prev.finished || prev.answerSubmitted || prev.loadingQuestion) return prev;
        if (prev.secondsRemaining > 1) {
          return { ...prev, secondsRemaining: prev.secondsRemaining - 1 };
        }
        // Timeout! Damage synapse + -1 life + sound/vibration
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
          nodes: [...prev.nodes, damagedNode]
        };
      });
    }, 1000);

    return () => window.clearInterval(timer);
  }, [
    sinaptikRun.active,
    sinaptikRun.finished,
    sinaptikRun.answerSubmitted,
    sinaptikRun.loadingQuestion,
    destination,
    prefs.soundEnabled,
    prefs.vibrationEnabled
  ]);

  const navigate = useCallback((dest: KokizDestination) => {
    kokizAudio.stopSpeaking();
    setDestination(dest);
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
        colorIndex: prev.subjects.length % 5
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
        } catch (err) {
          setStatusBanner(err instanceof Error ? err.message : 'Eksik kaydı buluta yazılamadı.');
        }
      } else {
        const localGap: MisconceptionGapDoc = {
          id: `local_gap_${crypto.randomUUID()}`,
          userId: 'guest',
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
          gaps: [localGap, ...prev.gaps.filter((g) => !(g.topic === params.topic && g.misconceptionName === params.misconceptionName))]
        }));
      }
    },
    [uid]
  );

  // --- Auth & Preferences ---

  const signInWithGoogle = useCallback(async () => {
    try {
      await signInWithGooglePopup();
      setActiveGuestLimitPrompt(null);
      setStatusBanner('Google hesabınla oturum açıldı; verilerin bulutla eşitleniyor.');
    } catch (err) {
      setStatusBanner(err instanceof Error ? err.message : 'Google oturumu açılamadı.');
    }
  }, []);

  const signOutUser = useCallback(async () => {
    await signOutFirebase();
    setStatusBanner('Oturum güvenli biçimde kapatıldı.');
  }, []);

  const setKvkkConsent = useCallback(
    (enabled: boolean) => {
      setPrefs((p) => ({ ...p, kvkkConsent: enabled }));
      if (uid) {
        void updateCloudProfileFields(uid, { kvkkConsent: enabled }).catch(() => {});
      }
    },
    [uid]
  );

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
      const cleanTopic = anonymizeForAi(rawTopic) || 'Matematik';
      setAkisSubMode('continuous');
      setContinuousAkis({
        ...INITIAL_CONTINUOUS,
        topicPrompt: cleanTopic,
        sessionActive: true,
        loadingInitial: true
      });
      const { questions } = await generateAkisQuestionBatchAi(cleanTopic, scoped.educationLevel, 5, 0);
      setContinuousAkis((prev) =>
        prev.sessionActive
          ? { ...prev, loadingInitial: false, questions, batchIndex: 1 }
          : prev
      );
    },
    [prefs.kvkkConsent, hasUsedGuestTrial, scoped.educationLevel]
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
  }, [continuousAkis, consumeGuestTrialOrPrompt, prefs.soundEnabled, prefs.vibrationEnabled, recordMisconceptionGap, recordInAppStudyHours]);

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
    const res = await diagnoseFlowAnswerAi(question, selected, continuousAkis.studentReasoning);
    setContinuousAkis((prev) => ({ ...prev, aiLoading: false, aiResult: res }));
  }, [prefs.kvkkConsent, continuousAkis]);

  const nextContinuousQuestion = useCallback(async () => {
    if (hasUsedGuestTrial('akis')) {
      setActiveGuestLimitPrompt('akis');
      return;
    }
    const nextIdx = continuousAkis.currentIndex + 1;
    if (nextIdx >= continuousAkis.questions.length) {
      const { questions: extra } = await generateAkisQuestionBatchAi(
        continuousAkis.topicPrompt,
        scoped.educationLevel,
        4,
        continuousAkis.batchIndex
      );
      setContinuousAkis((prev) => ({
        ...prev,
        questions: [...prev.questions, ...extra],
        currentIndex: nextIdx,
        batchIndex: prev.batchIndex + 1,
        selectedOptionIndex: null,
        answerSubmitted: false,
        studentReasoning: '',
        aiError: null,
        aiResult: null
      }));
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
  }, [hasUsedGuestTrial, continuousAkis, scoped.educationLevel]);

  const startQuickScan = useCallback(
    async (rawScope: string) => {
      if (!prefs.kvkkConsent) {
        setStatusBanner('Hızlı Tarama Denemesi oluşturmak için KVKK anonim işleme onayını açmalısın.');
        return;
      }
      if (!consumeGuestTrialOrPrompt('hizli_tarama')) return;

      const cleanScope = anonymizeForAi(rawScope) || 'Matematik ve Fizik Temelleri';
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

      const { questions, isFallback } = await generateAkisQuestionBatchAi(
        cleanScope,
        scoped.educationLevel,
        10,
        0
      );
      setQuickScan((prev) => ({
        ...prev,
        loading: false,
        questions: questions.slice(0, 10),
        isAiGenerated: !isFallback
      }));
    },
    [prefs.kvkkConsent, consumeGuestTrialOrPrompt, scoped.educationLevel]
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
      const cleaned = anonymizeForAi(rawTopic);
      if (!cleaned) {
        setLabScenarioError('Lütfen üzerinde çalışmak istediğin bir konu veya senaryo yaz.');
        return;
      }
      if (!consumeGuestTrialOrPrompt('lab_senaryo')) return;

      setLabTopicPrompt(cleaned);
      setLabScenarioLoading(true);
      setLabScenarioError(null);
      setLabAiResult(null);
      setLabAiError(null);
      const scenario = await generateLabScenarioAi(labMode, cleaned, scoped.educationLevel);
      setLabScenario(scenario);
      setSelectedRuptureStep(0);
      setLabScenarioLoading(false);
    },
    [prefs.kvkkConsent, consumeGuestTrialOrPrompt, labMode, scoped.educationLevel]
  );

  const runLabAnalysis = useCallback(async () => {
    if (!prefs.kvkkConsent) {
      setLabAiError('kökiz Lab yapay zekâ analizi için KVKK onayını etkinleştirmen gerekiyor.');
      return;
    }
    const trialKey = trialFeatureForLabMode(labMode);
    if (!consumeGuestTrialOrPrompt(trialKey)) return;

    const question: QuestionCard = labScenario
      ? {
          id: labScenario.id,
          topic: labScenario.topic,
          subject: labScenario.subject,
          difficulty: 'kökiz Lab',
          question: labScenario.question,
          options: ['Senaryo Adımı'],
          answer: 0,
          rootHint: labScenario.rootHint,
          learningOutcome: labScenario.learningOutcome,
          optionDiagnostics: {},
          solutionSteps: labScenario.solutionSteps
        }
      : DEMO_QUESTIONS[0];

    setLabAiLoading(true);
    setLabAiError(null);
    const res = await diagnoseFlowAnswerAi(question, 0, labStudentInput);
    setLabAiLoading(false);
    setLabAiResult(res);
    recordInAppStudyHours(question.subject || question.topic, 0.2);

    const summary = `${res.cognitiveTrigger} Karşı örnek: ${res.counterExample}`;
    if (uid) {
      void addCloudLabSession(uid, {
        mode: labMode,
        topic: question.topic,
        misconceptionName: res.misconceptionName,
        summary
      });
    } else {
      setScoped((prev) => ({
        ...prev,
        labSessions: [
          {
            id: `local_lab_${crypto.randomUUID()}`,
            userId: 'guest',
            mode: labMode,
            topic: question.topic,
            misconceptionName: res.misconceptionName,
            summary,
            createdAtMillis: Date.now()
          },
          ...prev.labSessions.slice(0, 15)
        ]
      }));
    }

    await recordMisconceptionGap({
      questionId: question.id,
      topic: question.topic,
      misconceptionName: res.misconceptionName,
      rootHint: question.rootHint,
      learningOutcome: question.learningOutcome,
      source: 'lab',
      aiRepairSummary: res.cognitiveTrigger,
      subjectHint: question.subject
    });
  }, [
    prefs.kvkkConsent,
    labMode,
    consumeGuestTrialOrPrompt,
    labScenario,
    labStudentInput,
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
    setDestination('kokiz_lab');
  }, []);

  // --- 3D Lab ---

  const generate3DScene = useCallback(
    async (rawPrompt: string) => {
      if (!prefs.kvkkConsent) {
        setScene3DError('3D sahne üretimi için KVKK anonim işleme onayını açmalısın.');
        return;
      }
      if (!consumeGuestTrialOrPrompt('sahne_3d')) return;
      const clean = anonymizeForAi(rawPrompt) || DEFAULT_3D_SCENE.promptUsed;
      setScene3DPrompt(clean);
      setScene3DLoading(true);
      setScene3DError(null);
      const spec = await generate3DSceneAi(clean);
      setActiveScene3D(spec);
      setScene3DLoading(false);
    },
    [prefs.kvkkConsent, consumeGuestTrialOrPrompt]
  );

  // --- Sinaptik ---

  const startSinaptikRun = useCallback(
    async (level: EducationLevel, areas: string[]) => {
      if (!prefs.kvkkConsent) {
        setStatusBanner('Sinaptik oyununu başlatmak için KVKK onayını açmalısın.');
        return;
      }
      if (!consumeGuestTrialOrPrompt('fetih')) return;
      const effectiveLevel = isSignedIn ? scoped.educationLevel : level;
      const chosenAreas =
        areas.length >= 3
          ? areas.slice(0, 3)
          : (effectiveLevel === 'lise' ? SINAPTIK_LISE_AREAS : universityAreasFor(scoped.universityDepartment, scoped.subjects)).slice(0, 3);

      setSinaptikRun({
        ...INITIAL_SINAPTIK,
        active: true,
        educationLevel: effectiveLevel,
        selectedAreas: chosenAreas,
        loadingQuestion: true
      });

      const firstQ = await generateSinaptikQuestionAi(
        chosenAreas[0],
        effectiveLevel,
        scoped.universityDepartment,
        1
      );
      setSinaptikRun((prev) => ({
        ...prev,
        loadingQuestion: false,
        currentQuestion: firstQ,
        secondsRemaining: 30
      }));
    },
    [prefs.kvkkConsent, consumeGuestTrialOrPrompt, isSignedIn, scoped.educationLevel, scoped.universityDepartment, scoped.subjects]
  );

  const submitSinaptikOption = useCallback(
    (idx: number) => {
      const q = sinaptikRun.currentQuestion;
      if (!q || sinaptikRun.answerSubmitted || !sinaptikRun.active) return;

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
        nodes: [...prev.nodes, newNode]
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
    const q = await generateSinaptikQuestionAi(
      area,
      sinaptikRun.educationLevel,
      scoped.universityDepartment,
      nextNum
    );
    setSinaptikRun((prev) => ({
      ...prev,
      loadingQuestion: false,
      currentQuestion: q,
      secondsRemaining: 30
    }));
  }, [sinaptikRun, scoped.universityDepartment]);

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
      const cleanPrompt = anonymizeForAi(rawPrompt);
      if (!cleanPrompt) return;

      const roleTitle =
        chatRole === 'socratic' ? 'Sokratik Koç' : chatRole === 'fast' ? 'Hızlı Kontrol' : 'Türev & Fizik Uzmanı';

      const userMsg: ChatMessage = {
        id: `u_${crypto.randomUUID().slice(0, 8)}`,
        isFromUser: true,
        text: cleanPrompt,
        roleTitle
      };
      setChatMessages((prev) => [...prev, userMsg]);
      setChatLoading(true);

      const reply = await generateChatReplyAi(chatRole, cleanPrompt);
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
    },
    [prefs.kvkkConsent, hasUsedGuestTrial, chatRole, consumeGuestTrialOrPrompt]
  );

  const value = useMemo<KokizContextValue>(
    () => ({
      destination,
      navigate,
      cloudUser,
      isSignedIn,
      authLoading,
      statusBanner,
      clearStatusBanner: () => setStatusBanner(null),
      prefs,
      setThemeMode: (mode) => setPrefs((p) => ({ ...p, themeMode: mode })),
      setKvkkConsent,
      setSoundEnabled: (soundEnabled) => setPrefs((p) => ({ ...p, soundEnabled })),
      setTtsEnabled: (ttsEnabled) => setPrefs((p) => ({ ...p, ttsEnabled })),
      setVibrationEnabled: (vibrationEnabled) => setPrefs((p) => ({ ...p, vibrationEnabled })),
      hasUsedGuestTrial,
      activeGuestLimitPrompt,
      dismissGuestLimitPrompt: () => setActiveGuestLimitPrompt(null),
      signInWithGoogle,
      signOutUser,
      educationLevel: scoped.educationLevel,
      setEducationLevel: (educationLevel) => setScoped((p) => ({ ...p, educationLevel })),
      universityDepartment: scoped.universityDepartment,
      setUniversityDepartment: (universityDepartment) => setScoped((p) => ({ ...p, universityDepartment })),
      subjects: scoped.subjects,
      adjustSubjectHours: (id, delta) =>
        setScoped((p) => ({
          ...p,
          subjects: p.subjects.map((s) =>
            s.id === id ? { ...s, studyHours: Math.max(0, Number((s.studyHours + delta).toFixed(2))) } : s
          )
        })),
      resetSubjectHours: (id) =>
        setScoped((p) => ({
          ...p,
          subjects: p.subjects.map((s) => (s.id === id ? { ...s, studyHours: 0 } : s))
        })),
      addSubject: (name, targetHours) => {
        const clean = name.trim().slice(0, 40);
        if (!clean) return;
        setScoped((p) => ({
          ...p,
          subjects: [
            ...p.subjects,
            {
              id: `sub_${crypto.randomUUID().slice(0, 8)}`,
              name: clean,
              studyHours: 0,
              targetHours: Math.max(1, targetHours),
              colorIndex: p.subjects.length % 5
            }
          ]
        }));
      },
      programItems: scoped.programItems,
      addProgramItem: (item) =>
        setScoped((p) => ({
          ...p,
          programItems: [
            { ...item, id: `prog_${crypto.randomUUID().slice(0, 8)}`, isCompleted: false },
            ...p.programItems
          ]
        })),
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
          gapNotes: { ...p.gapNotes, [gapId]: note.slice(0, 500) }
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
      duelBestScore,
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
            roleTitle:
              role === 'socratic' ? 'Sokratik Koç' : role === 'fast' ? 'Hızlı Kontrol' : 'Türev & Fizik Uzmanı'
          }
        ]);
      },
      chatMessages,
      chatLoading,
      sendChatMessage,
      clearChatHistory: () => setChatMessages([])
    }),
    [
      destination,
      navigate,
      cloudUser,
      isSignedIn,
      authLoading,
      statusBanner,
      prefs,
      setKvkkConsent,
      hasUsedGuestTrial,
      activeGuestLimitPrompt,
      signInWithGoogle,
      signOutUser,
      scoped,
      duelBestScore,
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
      selectedRuptureStep,
      labStudentInput,
      labAiLoading,
      labAiError,
      labAiResult,
      runLabAnalysis,
      openGapInLab,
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
      sendChatMessage
    ]
  );

  return <KokizContext.Provider value={value}>{children}</KokizContext.Provider>;
};

export function useKokiz(): KokizContextValue {
  const ctx = useContext(KokizContext);
  if (!ctx) throw new Error('useKokiz must be used within KokizProvider');
  return ctx;
}
