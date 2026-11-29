export type KokizDestination =
  | 'ayarlar'
  | 'ana_menu'
  | 'derslerim'
  | 'profil'
  | 'akis'
  | 'kokiz_lab'
  | 'sahne_3d'
  | 'kokiz_sohbet'
  | 'eksiklerim'
  | 'fetih'
  | 'kutuphane'
  | 'yardim_kvkk';

export interface DestinationMeta {
  id: KokizDestination;
  label: string;
}

/**
 * Exact Android drawer & destination order from KokizChrome.kt / KokizModels.kt
 */
export const KOKIZ_DRAWER_DESTINATIONS: DestinationMeta[] = [
  { id: 'ayarlar', label: 'Ayarlar' },
  { id: 'ana_menu', label: 'Ana Menü' },
  { id: 'derslerim', label: 'Derslerim' },
  { id: 'profil', label: 'Profil' },
  { id: 'akis', label: 'Akış' },
  { id: 'kokiz_lab', label: 'kökiz Lab' },
  { id: 'sahne_3d', label: '3D Lab' },
  { id: 'kokiz_sohbet', label: 'kökiz Sohbet' },
  { id: 'eksiklerim', label: 'Eksiklerim' },
  { id: 'fetih', label: 'Sinaptik' },
  { id: 'kutuphane', label: 'Kütüphane' },
  { id: 'yardim_kvkk', label: 'Yardım / KVKK' }
];

export const DESTINATION_LABELS: Record<KokizDestination, string> = {
  ayarlar: 'Ayarlar',
  ana_menu: 'Ana Menü',
  derslerim: 'Derslerim',
  profil: 'Profil',
  akis: 'Akış',
  kokiz_lab: 'kökiz Lab',
  sahne_3d: '3D Lab',
  kokiz_sohbet: 'kökiz Sohbet',
  eksiklerim: 'Eksiklerim',
  fetih: 'Sinaptik',
  kutuphane: 'Kütüphane',
  yardim_kvkk: 'Yardım / KVKK'
};

export type KokizThemeMode = 'warm_linen' | 'pure_black' | 'light';

export const THEME_LABELS: Record<KokizThemeMode, string> = {
  warm_linen: 'Sıcak Keten',
  pure_black: 'Tam Siyah',
  light: 'Aydınlık'
};

export type AuthSheetTab = 'register' | 'login';

export type LegalDocumentType =
  | 'kvkk_aydinlatma'
  | 'gizlilik_politikasi'
  | 'kullanim_kosullari'
  | 'cerez_tercihleri';

export const LEGAL_DOCUMENT_META: Record<LegalDocumentType, { title: string; subtitle: string }> = {
  kvkk_aydinlatma: {
    title: 'KVKK Aydınlatma ve Açık Rıza Metni',
    subtitle: '6698 Sayılı Kişisel Verilerin Korunması Kanunu Kapsamında Bilgilendirme'
  },
  gizlilik_politikasi: {
    title: 'Gizlilik Politikası',
    subtitle: 'Veri Minimizasyonu, Yerel PBKDF2-SHA256 Koruma ve Anonim AI İletişimi'
  },
  kullanim_kosullari: {
    title: 'Kullanım Koşulları',
    subtitle: 'kökiz Bireysel Öğrenme Platformu Kullanım Şartları'
  },
  cerez_tercihleri: {
    title: 'Çerez ve Yerel Depolama Tercihleri',
    subtitle: 'Oturum ve Analitik Veri Kontrol Merkezi'
  }
};

export type EducationLevel = 'lise' | 'universite';

export const EDUCATION_LEVEL_LABELS: Record<EducationLevel, string> = {
  lise: 'Lise',
  universite: 'Üniversite'
};

export interface LocalMemberProfile {
  firstName: string;
  lastName: string;
  email: string;
  maskedEmail: string;
  age: number;
  schoolName: string;
  educationLevel: EducationLevel;
  avatarUri: string | null;
  kvkkAccepted: boolean;
  registeredAtMillis: number;
}

export type LabMode = 'ikna' | 'kopma' | 'otopsi';

export const LAB_MODE_META: Record<
  LabMode,
  { key: LabMode; title: string; subtitle: string; inputPlaceholder: string }
> = {
  ikna: {
    key: 'ikna',
    title: 'Beni İkna Et',
    subtitle: 'Seçimin veya yanıtın neden doğru ya da yanlış olduğunu savun; yapay zekâ karşı örnekle sınasın.',
    inputPlaceholder: 'Örn: bence türevi 0 olduğu için kesin maksimum olur...'
  },
  kopma: {
    key: 'kopma',
    title: 'Nerede Koptun',
    subtitle: 'Çözüm adımlarından hangisinde akıl yürütmenin koptuğunu seç veya kendi kırılma noktanı yaz.',
    inputPlaceholder: 'Örn: 2. adımda etki-tepkiyi aynı cisim üzerinde topladım...'
  },
  otopsi: {
    key: 'otopsi',
    title: 'Düşünce Otopsisi',
    subtitle: 'Kendi çözümünü yaz; yapay zekâ arkasındaki bilişsel tetikleyiciyi çıkarsın ve adım adım onarsın.',
    inputPlaceholder: 'Örn: cisim duruyorsa kuvvetler birbirini dengeler diye düşündüm ama aynı cisimde mi bakmalıydım...'
  }
};

export type GapStatus = 'active' | 'repairing' | 'repaired';

export const GAP_STATUS_META: Record<
  GapStatus,
  { key: GapStatus; displayLabel: string; goalHint: string }
> = {
  active: {
    key: 'active',
    displayLabel: 'Öncelikli',
    goalHint: 'Hemen çalışılacak hedef'
  },
  repairing: {
    key: 'repairing',
    displayLabel: 'Tekrar Edilecek',
    goalHint: 'Pekiştirme hedefinde'
  },
  repaired: {
    key: 'repaired',
    displayLabel: 'Tamamlandı',
    goalHint: 'Kazanım sağlandı'
  }
};

export type LearningPaceMode = 'steady' | 'balanced' | 'intensive';

export const LEARNING_PACE_META: Record<
  LearningPaceMode,
  { key: LearningPaceMode; label: string; summary: string }
> = {
  steady: {
    key: 'steady',
    label: 'Sakin Tempo',
    summary: 'Günde 1 temel kavram yanılgısını derinlemesine onarmaya odaklanır.'
  },
  balanced: {
    key: 'balanced',
    label: 'Dengeli',
    summary: 'Akış teşhisi ile haftalık programı dengeli ilerletir.'
  },
  intensive: {
    key: 'intensive',
    label: 'Yoğun Odak',
    summary: 'Öncelikli eksikleri kısa sürede Sinaptik ve Lab ile pekiştirir.'
  }
};

export type ChatRoleKey = 'socratic' | 'fast' | 'stem';

export const CHAT_ROLE_META: Record<ChatRoleKey, { title: string; subtitle: string }> = {
  socratic: {
    title: 'Sokratik Koç',
    subtitle: 'Ezberletmez; yönlendirici sorular ve karşı örneklerle düşünmeni sağlar.'
  },
  fast: {
    title: 'Hızlı Kontrol',
    subtitle: 'Kısa ve net kavram özetleri sunar (en fazla 4 cümle).'
  },
  stem: {
    title: 'Türev & Fizik Uzmanı',
    subtitle: 'Matematik ve mekanik yanılgılarını görselleştirerek çözer.'
  }
};

export type AkisSubMode = 'continuous' | 'quick_scan';

export type GuestTrialFeatureKey =
  | 'akis'
  | 'hizli_tarama'
  | 'lab_senaryo'
  | 'lab_ikna'
  | 'lab_kopma'
  | 'lab_otopsi'
  | 'fetih'
  | 'sohbet'
  | 'sahne_3d';

export interface GuestTrialFeatureInfo {
  key: GuestTrialFeatureKey;
  displayName: string;
}

export const GUEST_TRIAL_FEATURES: Record<GuestTrialFeatureKey, GuestTrialFeatureInfo> = {
  akis: { key: 'akis', displayName: 'Akış Teşhis Turu' },
  hizli_tarama: { key: 'hizli_tarama', displayName: 'Hızlı Tarama Denemesi' },
  lab_senaryo: { key: 'lab_senaryo', displayName: 'kökiz Lab • Özel Senaryo' },
  lab_ikna: { key: 'lab_ikna', displayName: 'kökiz Lab • Beni İkna Et' },
  lab_kopma: { key: 'lab_kopma', displayName: 'kökiz Lab • Nerede Koptun' },
  lab_otopsi: { key: 'lab_otopsi', displayName: 'kökiz Lab • Düşünce Otopsisi' },
  fetih: { key: 'fetih', displayName: 'Sinaptik' },
  sohbet: { key: 'sohbet', displayName: 'kökiz Sohbet' },
  sahne_3d: { key: 'sahne_3d', displayName: '3D Lab Keşfi' }
};

export function trialFeatureForLabMode(mode: LabMode): GuestTrialFeatureKey {
  switch (mode) {
    case 'ikna':
      return 'lab_ikna';
    case 'kopma':
      return 'lab_kopma';
    case 'otopsi':
    default:
      return 'lab_otopsi';
  }
}

export interface OptionDiagnostic {
  optionIndex: number;
  misconceptionName: string;
  briefExplanation: string;
}

export interface QuestionCard {
  id: string;
  topic: string;
  subject: string;
  difficulty: string;
  question: string;
  options: string[];
  answer: number;
  rootHint: string;
  learningOutcome: string;
  optionDiagnostics: Record<number, OptionDiagnostic>;
  solutionSteps: string[];
}

export interface LibraryEntry {
  id: string;
  topic: string;
  subject: string;
  commonMistake: string;
  misconceptionName: string;
  rootHint: string;
  learningOutcome: string;
  quickCheck: string;
}

export interface FaqItem {
  id: string;
  question: string;
  answer: string;
}

export interface AiDiagnosisResult {
  misconceptionName: string;
  cognitiveTrigger: string;
  counterExample: string;
  repairSteps: string[];
  confidenceNote: string;
  isLocalFallback?: boolean;
}

export interface UserProfileDoc {
  userId: string;
  kvkkConsent: boolean;
  completedQuestionIds: string[];
  duelBestScore: number;
  duelCount: number;
  bookmarkedTopicIds: string[];
  createdAt?: number;
  updatedAt?: number;
}

export interface MisconceptionGapDoc {
  id: string;
  userId: string;
  questionId: string;
  topic: string;
  misconceptionName: string;
  rootHint: string;
  learningOutcome: string;
  status: GapStatus;
  source: 'akis' | 'lab' | 'fetih';
  aiRepairSummary?: string;
  subjectHint?: string;
  createdAtMillis: number;
}

export interface LabSessionDoc {
  id: string;
  userId: string;
  mode: LabMode;
  topic: string;
  misconceptionName: string;
  summary: string;
  createdAtMillis: number;
}

export interface UserSubject {
  id: string;
  name: string;
  studyHours: number;
  targetHours: number;
  colorIndex: number;
}

export interface SubjectProgressSummary {
  subject: string;
  totalGaps: number;
  activeGaps: number;
  repairingGaps: number;
  repairedGaps: number;
  solvedQuestions: number;
  totalQuestions: number;
  completedProgramSlots: number;
  totalProgramSlots: number;
  masteryPercent: number;
}

export interface StudyProgramItem {
  id: string;
  dayLabel: string;
  timeSlot: string;
  subject: string;
  topic: string;
  goalNote: string;
  isCompleted: boolean;
  source: 'manual' | 'ai';
}

export interface DynamicLabScenario {
  id: string;
  subject: string;
  topic: string;
  question: string;
  solutionSteps: string[];
  rootHint: string;
  learningOutcome: string;
  isAiGenerated: boolean;
}

export interface ChatMessage {
  id: string;
  isFromUser: boolean;
  text: string;
  roleTitle: string;
  isStreaming?: boolean;
  isError?: boolean;
}

export interface SinaptikQuestion {
  id: string;
  area: string;
  educationLevel: EducationLevel;
  question: string;
  options: string[];
  correctIndex: number;
  misconceptionName: string;
  rootHint: string;
  learningOutcome: string;
  isAiGenerated: boolean;
}

export interface SynapseNode {
  id: number;
  area: string;
  angleDeg: number;
  ringLayer: number;
  isDamaged: boolean;
  questionNumber: number;
}

export interface SinaptikLeaderboardEntry {
  rank: number;
  displayName: string;
  score: number;
  level: EducationLevel;
  subject: string;
  isCurrentUser?: boolean;
}

export type Scene3DArchetype =
  | 'surface_plot'
  | 'rigid_forces'
  | 'fluid_wind_flow'
  | 'tank_volume'
  | 'geometric_solids'
  | 'orbital_field';

export type Scene3DColorRole = 'violet' | 'cyan' | 'amber' | 'success' | 'danger' | 'neutral';

export interface Scene3DPrimitive {
  shape: 'box' | 'sphere' | 'cylinder' | 'cone' | 'ramp' | 'ring';
  x: number;
  y: number;
  z: number;
  w: number;
  h: number;
  d: number;
  colorRole: Scene3DColorRole;
  label: string;
  fillLevel?: number;
}

export interface Scene3DVector {
  startX: number;
  startY: number;
  startZ: number;
  dirX: number;
  dirY: number;
  dirZ: number;
  magnitude: number;
  colorRole: Scene3DColorRole;
  label: string;
}

export interface Dynamic3DSceneSpec {
  id: string;
  promptUsed: string;
  title: string;
  subtitle: string;
  principleFormula: string;
  misconceptionNote: string;
  archetype: Scene3DArchetype;
  objects: Scene3DPrimitive[];
  vectors: Scene3DVector[];
  flowAxis: 'x' | 'y' | 'z';
  flowEnabled: boolean;
  sliderLabel: string;
  sliderUnit: string;
  sliderMin: number;
  sliderMax: number;
  sliderDefault: number;
  isAiGenerated: boolean;
}

export interface QuickScanDeficiency {
  questionId: string;
  subject: string;
  topic: string;
  misconceptionName: string;
  rootHint: string;
  learningOutcome: string;
  questionPrompt: string;
  selectedOptionText: string;
  correctOptionText: string;
}

export interface QuickScanReport {
  scopePrompt: string;
  questions: QuestionCard[];
  selectedAnswers: Record<number, number>;
  correctCount: number;
  overallSummary: string;
  deficiencies: QuickScanDeficiency[];
  isAiGenerated: boolean;
}
