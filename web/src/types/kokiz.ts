export type KokizDestination =
  | 'ana_menu'
  | 'akis'
  | 'kokiz_lab'
  | 'sahne_3d'
  | 'fetih'
  | 'kokiz_sohbet'
  | 'eksiklerim'
  | 'derslerim'
  | 'kutuphane'
  | 'profil'
  | 'yardim_kvkk'
  | 'ayarlar';

export type KokizThemeMode = 'warm_linen' | 'pure_black' | 'light';

export type EducationLevel = 'lise' | 'universite';

export type LabMode = 'ikna' | 'kopma' | 'otopsi';

export type GapStatus = 'active' | 'repairing' | 'repaired';

export type LearningPaceMode = 'steady' | 'balanced' | 'intensive';

export type ChatRoleKey = 'socratic' | 'fast' | 'stem';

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
