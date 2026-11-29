import { getAI, getGenerativeModel, GoogleAIBackend } from 'firebase/ai';
import {
  AiDiagnosisResult,
  ChatMessage,
  ChatRoleKey,
  Dynamic3DSceneSpec,
  DynamicLabScenario,
  EducationLevel,
  LabMode,
  LearningPaceMode,
  MisconceptionGapDoc,
  OptionDiagnostic,
  QuestionCard,
  SinaptikQuestion,
  StudyProgramItem,
  UserSubject
} from '../types/kokiz';
import { DEFAULT_3D_SCENE, DEMO_QUESTIONS } from '../data/seedData';
import { getFirebaseApp } from './firebase';
import { anonymizeForAi, AnonymousMemberTokens } from './security';

const AI_MODEL = 'gemini-2.5-flash';
const AI_REQUEST_TIMEOUT_MS = 25000;
const SESSION_API_KEY_STORAGE = 'kokiz_session_gemini_api_key';
let inMemorySessionApiKey = '';

export type AiRuntimeMode = 'session' | 'env' | 'firebase' | 'demo';

export interface AiRuntimeStatus {
  mode: AiRuntimeMode;
  hasLiveAi: boolean;
  label: string;
}

export function getSessionGeminiApiKey(): string {
  if (typeof window !== 'undefined') {
    try {
      const stored = window.sessionStorage.getItem(SESSION_API_KEY_STORAGE);
      if (stored && stored.trim()) {
        return stored.trim();
      }
    } catch {
      // Fallback to in-memory key when sessionStorage is blocked
    }
  }
  return inMemorySessionApiKey;
}

export function getEnvGeminiApiKey(): string {
  const raw = import.meta.env.VITE_GEMINI_API_KEY;
  return typeof raw === 'string' ? raw.trim() : '';
}

export function getEffectiveGeminiApiKey(): { key: string; source: 'session' | 'env' | null } {
  const sessionKey = getSessionGeminiApiKey();
  if (sessionKey) return { key: sessionKey, source: 'session' };
  const envKey = getEnvGeminiApiKey();
  if (envKey) return { key: envKey, source: 'env' };
  return { key: '', source: null };
}

export function setSessionGeminiApiKey(rawKey: string): boolean {
  const cleaned = rawKey.trim();
  if (!cleaned) {
    clearSessionGeminiApiKey();
    return false;
  }
  inMemorySessionApiKey = cleaned;
  if (typeof window !== 'undefined') {
    try {
      window.sessionStorage.setItem(SESSION_API_KEY_STORAGE, cleaned);
    } catch {
      // In-memory key remains active for this session
    }
  }
  return true;
}

export function clearSessionGeminiApiKey(): void {
  inMemorySessionApiKey = '';
  if (typeof window !== 'undefined') {
    try {
      window.sessionStorage.removeItem(SESSION_API_KEY_STORAGE);
    } catch {
      // Ignore storage errors
    }
  }
}

export function hasSessionGeminiApiKey(): boolean {
  return getSessionGeminiApiKey().length > 0;
}

export function getMaskedSessionGeminiApiKey(): string {
  const key = getSessionGeminiApiKey();
  if (!key) return '';
  if (key.length <= 8) return '••••••••';
  return `${key.slice(0, 4)}••••${key.slice(-4)}`;
}

export function getAiRuntimeStatus(): AiRuntimeStatus {
  const { source } = getEffectiveGeminiApiKey();
  if (source === 'session') {
    return { mode: 'session', hasLiveAi: true, label: 'Oturum Anahtarı Aktif' };
  }
  if (source === 'env') {
    return { mode: 'env', hasLiveAi: true, label: 'Ortam Anahtarı Aktif' };
  }
  if (getFirebaseApp()) {
    return { mode: 'firebase', hasLiveAi: true, label: 'Firebase AI Aktif' };
  }
  return { mode: 'demo', hasLiveAi: false, label: 'Demo Modu' };
}

function getAiModel(systemInstruction?: string) {
  const app = getFirebaseApp();
  if (!app) return null;
  try {
    const ai = getAI(app, { backend: new GoogleAIBackend() });
    return getGenerativeModel(ai, {
      model: AI_MODEL,
      ...(systemInstruction ? { systemInstruction } : {})
    });
  } catch {
    return null;
  }
}

interface GeminiTurn {
  role: 'user' | 'model';
  parts: Array<{ text: string }>;
}

export class GeminiApiError extends Error {
  readonly status?: number;

  constructor(message: string, status?: number) {
    super(message);
    this.name = 'GeminiApiError';
    this.status = status;
  }
}

function formatGeminiHttpError(status: number, apiMessage?: string): string {
  const trimmed = apiMessage?.trim();
  const detail = trimmed ? ` (${trimmed.slice(0, 140)})` : '';
  if (status === 400) {
    return `Gemini API hatası (400): Geçersiz istek veya model parametresi.${detail}`;
  }
  if (status === 401 || status === 403) {
    return `Gemini API hatası (${status}): API anahtarı geçersiz veya yetkisiz.${detail}`;
  }
  if (status === 404) {
    return `Gemini API hatası (404): Model (${AI_MODEL}) bulunamadı.${detail}`;
  }
  if (status === 429) {
    return `Gemini API hatası (429): Kota veya hız sınırı aşıldı; kısa süre sonra tekrar dene.${detail}`;
  }
  return `Gemini API hatası (${status}): İstek başarısız oldu.${detail}`;
}

async function fetchGeminiWithKey(
  apiKey: string,
  systemInstruction: string,
  contents: GeminiTurn[],
  options?: { jsonMode?: boolean; temperature?: number }
): Promise<string> {
  if (typeof fetch !== 'function') {
    throw new GeminiApiError('Bu tarayıcı ortamında fetch API kullanılamıyor.');
  }
  const controller = typeof AbortController !== 'undefined' ? new AbortController() : null;
  const timeoutId = controller
    ? globalThis.setTimeout(() => controller.abort(), AI_REQUEST_TIMEOUT_MS)
    : null;

  try {
    const generationConfig: Record<string, unknown> = {
      temperature: options?.temperature ?? 0.45,
      maxOutputTokens: 2048
    };
    if (options?.jsonMode) {
      generationConfig.responseMimeType = 'application/json';
    }

    const response = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/${AI_MODEL}:generateContent`,
      {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'x-goog-api-key': apiKey
        },
        signal: controller?.signal,
        body: JSON.stringify({
          systemInstruction: { parts: [{ text: systemInstruction }] },
          contents,
          generationConfig
        })
      }
    );

    if (!response.ok) {
      let apiMessage = '';
      try {
        const errJson = (await response.json()) as { error?: { message?: string } };
        apiMessage = errJson?.error?.message || '';
      } catch {
        // Ignore non-JSON error body
      }
      throw new GeminiApiError(formatGeminiHttpError(response.status, apiMessage), response.status);
    }

    const data = (await response.json()) as {
      candidates?: Array<{
        content?: { parts?: Array<{ text?: string }> };
        finishReason?: string;
      }>;
      promptFeedback?: { blockReason?: string };
    };
    const text = data.candidates?.[0]?.content?.parts
      ?.map((p) => p.text || '')
      .join('')
      .trim();
    if (!text) {
      const reason = data.promptFeedback?.blockReason || data.candidates?.[0]?.finishReason;
      throw new GeminiApiError(
        reason ? `Gemini API yanıt üretemedi (${reason}).` : 'Gemini API boş yanıt döndürdü.'
      );
    }
    return text;
  } catch (err) {
    if (err instanceof GeminiApiError) throw err;
    if (err instanceof Error && err.name === 'AbortError') {
      throw new GeminiApiError('Gemini API isteği zaman aşımına uğradı. Lütfen tekrar dene.');
    }
    throw new GeminiApiError(
      `Gemini API bağlantı hatası: ${err instanceof Error ? err.message : 'Bilinmeyen ağ hatası'}`
    );
  } finally {
    if (timeoutId !== null) {
      globalThis.clearTimeout(timeoutId);
    }
  }
}

async function generateWithHybridAi(
  systemInstruction: string,
  prompt: string,
  options?: { jsonMode?: boolean; temperature?: number }
): Promise<string | null> {
  const contents: GeminiTurn[] = [{ role: 'user', parts: [{ text: prompt }] }];

  // 1. When VITE_GEMINI_API_KEY or session key is present, strictly call Gemini directly and surface any API error
  const { key } = getEffectiveGeminiApiKey();
  if (key) {
    return await fetchGeminiWithKey(key, systemInstruction, contents, options);
  }

  // 2. Firebase AI Logic fallback when Firebase Web is configured
  const model = getAiModel(systemInstruction);
  if (model) {
    try {
      const res = await model.generateContent(prompt);
      const text = res.response.text().trim();
      if (text) return text;
    } catch {
      // Gracefully fall back to local pedagogical demo response when unconfigured with direct key
    }
  }

  return null;
}

async function generateMultiTurnChatWithHybridAi(
  systemInstruction: string,
  turns: GeminiTurn[]
): Promise<string | null> {
  if (turns.length === 0) return null;

  // 1. When VITE_GEMINI_API_KEY or session key is present, strictly call Gemini directly and surface any API error
  const { key } = getEffectiveGeminiApiKey();
  if (key) {
    return await fetchGeminiWithKey(key, systemInstruction, turns, {
      jsonMode: false,
      temperature: 0.55
    });
  }

  const model = getAiModel(systemInstruction);
  if (model) {
    try {
      if (turns.length > 1) {
        const chat = model.startChat({ history: turns.slice(0, -1) });
        const latest = turns[turns.length - 1]?.parts?.[0]?.text || '';
        const res = await chat.sendMessage(latest);
        const text = res.response.text().trim();
        if (text) return text;
      } else {
        const res = await model.generateContent(turns[0]?.parts?.[0]?.text || '');
        const text = res.response.text().trim();
        if (text) return text;
      }
    } catch {
      // Gracefully fall back to local demo response when unconfigured with direct key
    }
  }

  return null;
}

function extractJsonObject(raw: string): Record<string, unknown> | null {
  const cleaned = raw.trim().replace(/^```json\s*/i, '').replace(/```$/i, '').trim();
  const start = cleaned.indexOf('{');
  const end = cleaned.lastIndexOf('}');
  if (start < 0 || end <= start) return null;
  try {
    return JSON.parse(cleaned.slice(start, end + 1)) as Record<string, unknown>;
  } catch {
    return null;
  }
}

export async function diagnoseFlowAnswerAi(
  question: QuestionCard,
  selectedOptionIndex: number,
  rawReasoning: string,
  member?: AnonymousMemberTokens | null
): Promise<AiDiagnosisResult> {
  const cleanReasoning = anonymizeForAi(rawReasoning, member);
  const chosenText = question.options[selectedOptionIndex] || 'Belirtilmedi';
  const systemInstruction =
    "Sen 'kökiz' bilişsel teşhis motorusun. Öğrencinin yanlış cevabını adlandır, bilişsel tetikleyicisini bul, karşı örnek ver ve 3 adımlı onarım planı üret. Yanıtı yalnızca geçerli JSON olarak ver; emoji kullanma, kişisel veri isteme.";
  const prompt = [
    `Konu: ${question.topic} (${question.subject})`,
    `Soru: ${question.question}`,
    `Seçilen yanlış şık: ${chosenText}`,
    `Doğru şık: ${question.options[question.answer] ?? ''}`,
    `Öğrenci açıklaması: ${cleanReasoning || 'Belirtilmedi'}`,
    `JSON şeması: {"misconceptionName": string, "cognitiveTrigger": string, "counterExample": string, "repairSteps": [string, string, string], "confidenceNote": string}`
  ].join('\n');

  const rawText = await generateWithHybridAi(systemInstruction, prompt, { jsonMode: true });
  if (rawText) {
    const parsed = extractJsonObject(rawText);
    if (parsed && typeof parsed.misconceptionName === 'string') {
      const steps = Array.isArray(parsed.repairSteps)
        ? parsed.repairSteps.map((s) => String(s)).filter(Boolean).slice(0, 3)
        : [];
      return {
        misconceptionName: parsed.misconceptionName,
        cognitiveTrigger: String(parsed.cognitiveTrigger || question.rootHint),
        counterExample: String(parsed.counterExample || question.learningOutcome),
        repairSteps:
          steps.length > 0
            ? steps
            : [
                'Kavramın geçerlilik koşulunu baştan yaz.',
                'Seçtiğin şıktaki gizli varsayımı kontrol et.',
                'Karşı örnekle doğrulama yap.'
              ],
        confidenceNote: String(parsed.confidenceNote || 'Yapay zekâ hata yapabilir; çözümü adımlarla doğrula.'),
        isLocalFallback: false
      };
    }
    if (getEffectiveGeminiApiKey().key) {
      throw new GeminiApiError('Gemini API teşhis yanıtı beklenen JSON biçiminde değil.');
    }
  }

  const diag = question.optionDiagnostics[selectedOptionIndex];
  return {
    misconceptionName: diag?.misconceptionName || `${question.topic} Kavram Yanılgısı`,
    cognitiveTrigger: diag?.briefExplanation || question.rootHint,
    counterExample: `Karşı örnek kontrolü: ${question.learningOutcome}`,
    repairSteps: [
      `'${question.topic}' için tanım ve sınır koşullarını kontrol et.`,
      'Seçtiğin şıkkın dayandığı gizli varsayımı test et.',
      `Kök ipucunu uygula: ${question.rootHint}`
    ],
    confidenceNote: 'Yerel pedagojik yedek analizi gösteriliyor. Yapay zekâ hata yapabilir.',
    isLocalFallback: true
  };
}

export async function analyzeLabModeAi(
  mode: LabMode,
  scenario: DynamicLabScenario,
  selectedStepIndex: number,
  rawReasoning: string,
  member?: AnonymousMemberTokens | null
): Promise<AiDiagnosisResult> {
  const cleanReasoning = anonymizeForAi(rawReasoning, member);
  const selectedStepText = scenario.solutionSteps[selectedStepIndex] || scenario.solutionSteps[0] || '';

  const modeDirective =
    mode === 'ikna'
      ? "Mod: 'Beni İkna Et'. Öğrencinin kendi savunmasındaki mantıksal boşluğu ve gizli varsayımı yakala; ezber söylemeden somut bir karşı örnekle çürüt."
      : mode === 'kopma'
        ? `Mod: 'Nerede Koptun?'. Öğrencinin işaretlediği kırılma adımı (${selectedStepIndex + 1}. adım: "${selectedStepText}") üzerinde düşünme zincirinin neden koptuğunu açıkla ve sonraki adıma köprü kur.`
        : "Mod: 'Düşünce Otopsisi'. Öğrencinin yaptığı çözümü adım adım otopsi yaparak ilk hatalı geçişi ve kök kavram yanılgısını adlandır.";

  const systemInstruction =
    "Sen 'kökiz Lab' derin bilişsel analiz uzmanısın. Türkçe, net, yapılandırılmış ve pedagojik olarak güçlü yanıt ver. Yalnızca geçerli JSON döndür, emoji kullanma, kişisel veri isteme.";

  const prompt = [
    modeDirective,
    `Ders / Konu: ${scenario.subject} / ${scenario.topic}`,
    `Senaryo / Soru: ${scenario.question}`,
    scenario.solutionSteps.length > 0 ? `Çözüm Adımları:\n- ${scenario.solutionSteps.join('\n- ')}` : '',
    `Öğrenci Girdisi: ${cleanReasoning || 'Öğrenci ek açıklama yazmadı; seçili adım ve senaryo üzerinden temel yanılgıyı incele.'}`,
    `JSON şeması: {"misconceptionName": string, "cognitiveTrigger": string, "counterExample": string, "repairSteps": [string, string, string], "confidenceNote": string}`
  ]
    .filter(Boolean)
    .join('\n');

  const rawText = await generateWithHybridAi(systemInstruction, prompt, { jsonMode: true });
  if (rawText) {
    const parsed = extractJsonObject(rawText);
    if (parsed && typeof parsed.misconceptionName === 'string') {
      const steps = Array.isArray(parsed.repairSteps)
        ? parsed.repairSteps.map((s) => String(s)).filter(Boolean).slice(0, 3)
        : [];
      return {
        misconceptionName: parsed.misconceptionName,
        cognitiveTrigger: String(parsed.cognitiveTrigger || scenario.rootHint),
        counterExample: String(parsed.counterExample || scenario.learningOutcome),
        repairSteps:
          steps.length > 0
            ? steps
            : [
                'Senaryodaki temel varsayımı açıkça yaz.',
                'Seçili adımın geçerlilik sınırını test et.',
                'Kök ipucunu kullanarak yeni bir örnekle doğrula.'
              ],
        confidenceNote: String(parsed.confidenceNote || 'Yapay zekâ hata yapabilir; adımları ders notlarınla karşılaştır.'),
        isLocalFallback: false
      };
    }
    if (getEffectiveGeminiApiKey().key) {
      throw new GeminiApiError('Gemini API laboratuvar analizi beklenen JSON biçiminde değil.');
    }
  }

  const fallbackPrefix =
    mode === 'ikna'
      ? 'Savunmadaki Gizli Varsayım'
      : mode === 'kopma'
        ? `${selectedStepIndex + 1}. Adımda Akıl Yürütme Kopması`
        : 'Çözüm Zinciri Yanılgısı';

  return {
    misconceptionName: `${scenario.topic}: ${fallbackPrefix}`,
    cognitiveTrigger:
      mode === 'kopma' && selectedStepText
        ? `Kırılma odağı (${selectedStepText}): ${scenario.rootHint}`
        : scenario.rootHint,
    counterExample: `Karşı örnek kontrolü: ${scenario.learningOutcome}`,
    repairSteps: [
      `'${scenario.topic}' için formül veya kuralın hangi koşullarda geçerli olduğunu yeniden yaz.`,
      cleanReasoning
        ? 'Kendi açıklamanın içindeki tek yönlü genellemeyi sınır değerle test et.'
        : 'İlk iki çözüm adımı arasındaki mantıksal geçişi kontrol et.',
      `Kök ipucunu uygula: ${scenario.rootHint}`
    ],
    confidenceNote: 'Yerel pedagojik yedek analizi gösteriliyor. Yapay zekâ hata yapabilir.',
    isLocalFallback: true
  };
}

export async function generateLabScenarioAi(
  mode: LabMode,
  rawTopic: string,
  educationLevel: EducationLevel,
  member?: AnonymousMemberTokens | null
): Promise<DynamicLabScenario> {
  const cleanTopic = anonymizeForAi(rawTopic, member) || 'Türev ve Mutlak Maksimum/Minimum';
  const systemInstruction =
    "Sen 'kökiz Lab' senaryo üreticisisin. Sadece Türkçe ve geçerli JSON döndür, emoji kullanma.";
  const prompt = [
    `Mod: ${mode} | Kademe: ${educationLevel}`,
    `Konu: "${cleanTopic}"`,
    `JSON şeması: {"subject": string, "topic": string, "question": string, "solutionSteps": [string, string, string, string], "rootHint": string, "learningOutcome": string}`
  ].join('\n');

  const rawText = await generateWithHybridAi(systemInstruction, prompt, { jsonMode: true });
  if (rawText) {
    const parsed = extractJsonObject(rawText);
    if (parsed && typeof parsed.question === 'string') {
      const steps = Array.isArray(parsed.solutionSteps)
        ? parsed.solutionSteps.map((s) => String(s)).filter(Boolean)
        : [];
      return {
        id: `lab_${crypto.randomUUID().slice(0, 8)}`,
        subject: String(parsed.subject || inferSubject(cleanTopic)),
        topic: String(parsed.topic || cleanTopic),
        question: parsed.question,
        solutionSteps:
          steps.length > 0
            ? steps
            : [
                `1. ${cleanTopic} temel varsayımını belirle.`,
                '2. Sınır veya kırılma adımını incele.',
                '3. Karşı örnekle doğruluğu test et.'
              ],
        rootHint: String(parsed.rootHint || `${cleanTopic} için ön koşulları baştan denetle.`),
        learningOutcome: String(parsed.learningOutcome || `${cleanTopic} akıl yürütmesini doğru kurar.`),
        isAiGenerated: true
      };
    }
    if (getEffectiveGeminiApiKey().key) {
      throw new GeminiApiError('Gemini API senaryo yanıtı beklenen JSON biçiminde değil.');
    }
  }

  return {
    id: `lab_local_${crypto.randomUUID().slice(0, 8)}`,
    subject: inferSubject(cleanTopic),
    topic: cleanTopic,
    question: `'${cleanTopic}' konusunda sık yapılan bir varsayım hatasını düşünelim: Hangi koşul sağlandığında standart formül geçerliliğini yitirir?`,
    solutionSteps: [
      `1. '${cleanTopic}' için temel tanım ve geçerlilik aralığını yaz.`,
      '2. Gizli varsayım içeren adımı işaretle.',
      '3. Sınır değer veya özel durum üzerinde kontrol yap.',
      '4. Kök nedeni adlandırarak çözümü doğrula.'
    ],
    rootHint: `${cleanTopic} problemlerinde formülü uygulamadan önce geçerlilik koşulunu kontrol etmek gerekir.`,
    learningOutcome: `${cleanTopic} konusunda kavram yanılgısını tespit edip doğru koşulla çözer.`,
    isAiGenerated: false
  };
}

export async function generateAkisQuestionBatchAi(
  rawScope: string,
  educationLevel: EducationLevel,
  count: number,
  batchIndex: number,
  member?: AnonymousMemberTokens | null
): Promise<{ questions: QuestionCard[]; isFallback: boolean }> {
  const cleanScope = anonymizeForAi(rawScope, member) || 'Matematik ve Fizik';
  const systemInstruction =
    "Sen 'kökiz' soru yazarısın. Kavram yanılgılarını ölçen çoktan seçmeli Türkçe sorular üret. Her yanlış şık için neden o şıkkın seçilebileceğini adlandıran optionDiagnostics ver. Sadece geçerli JSON döndür, emoji kullanma.";
  const prompt = [
    `Kapsam: "${cleanScope}" | Kademe: ${educationLevel} | Adet: ${count} | Tur: ${batchIndex}`,
    `JSON şeması: {"questions": [{"topic": string, "subject": string, "difficulty": string, "question": string, "options": [string, string, string, string], "answer": number, "rootHint": string, "learningOutcome": string, "solutionSteps": [string, string, string], "optionDiagnostics": {"0"?: {"misconceptionName": string, "briefExplanation": string}, "1"?: {"misconceptionName": string, "briefExplanation": string}, "2"?: {"misconceptionName": string, "briefExplanation": string}, "3"?: {"misconceptionName": string, "briefExplanation": string}}}]}`
  ].join('\n');

  const rawText = await generateWithHybridAi(systemInstruction, prompt, { jsonMode: true, temperature: 0.6 });
  if (rawText) {
    const parsed = extractJsonObject(rawText);
    if (parsed && Array.isArray(parsed.questions) && parsed.questions.length > 0) {
      const mapped: QuestionCard[] = parsed.questions.slice(0, count).map((item, idx) => {
        const obj = item as Record<string, unknown>;
        const options = Array.isArray(obj.options) ? obj.options.map((o) => String(o)).slice(0, 4) : [];
        const answer = Math.min(3, Math.max(0, Number(obj.answer) || 0));
        const rawDiag =
          obj.optionDiagnostics && typeof obj.optionDiagnostics === 'object'
            ? (obj.optionDiagnostics as Record<string, unknown>)
            : {};
        const optionDiagnostics: Record<number, OptionDiagnostic> = {};
        for (let optIdx = 0; optIdx < 4; optIdx++) {
          if (optIdx === answer) continue;
          const entry = rawDiag[String(optIdx)] as Record<string, unknown> | undefined;
          if (entry && typeof entry === 'object') {
            optionDiagnostics[optIdx] = {
              optionIndex: optIdx,
              misconceptionName: String(
                entry.misconceptionName || `${String(obj.topic || cleanScope)} Kavram Yanılgısı`
              ),
              briefExplanation: String(
                entry.briefExplanation || obj.rootHint || 'Bu seçenek gizli varsayım veya sınır koşulu hatası içerir.'
              )
            };
          }
        }
        const solutionSteps = Array.isArray(obj.solutionSteps)
          ? obj.solutionSteps.map((s) => String(s)).filter(Boolean).slice(0, 5)
          : [];

        return {
          id: `ai_q_${batchIndex}_${idx}_${crypto.randomUUID().slice(0, 6)}`,
          topic: String(obj.topic || cleanScope),
          subject: String(obj.subject || inferSubject(cleanScope)),
          difficulty: String(obj.difficulty || (educationLevel === 'lise' ? 'Lise' : 'Üniversite')),
          question: String(obj.question || ''),
          options: options.length === 4 ? options : ['Seçenek A', 'Seçenek B', 'Seçenek C', 'Seçenek D'],
          answer,
          rootHint: String(obj.rootHint || 'Temel tanım ve sınır koşullarını kontrol et.'),
          learningOutcome: String(obj.learningOutcome || `${cleanScope} kavramını doğru uygular.`),
          optionDiagnostics,
          solutionSteps
        };
      });
      const valid = mapped.filter((q) => q.question.length > 8);
      if (valid.length > 0) return { questions: valid, isFallback: false };
    }
    if (getEffectiveGeminiApiKey().key) {
      throw new GeminiApiError('Gemini API soru üretimi beklenen JSON biçiminde değil.');
    }
  }

  const seeded = DEMO_QUESTIONS.filter(
    (q) =>
      q.subject.toLowerCase().includes(cleanScope.toLowerCase()) ||
      q.topic.toLowerCase().includes(cleanScope.toLowerCase())
  );
  const pool = seeded.length > 0 ? seeded : DEMO_QUESTIONS;
  const result: QuestionCard[] = [];
  for (let i = 0; i < count; i++) {
    const base = pool[(batchIndex * count + i) % pool.length];
    result.push({
      ...base,
      id: `${base.id}_local_${batchIndex}_${i}`
    });
  }
  return { questions: result, isFallback: true };
}

export async function generateSinaptikQuestionAi(
  area: string,
  level: EducationLevel,
  department: string,
  questionNumber: number,
  member?: AnonymousMemberTokens | null
): Promise<SinaptikQuestion> {
  const cleanArea = anonymizeForAi(area, member) || 'Genel Kültür';
  const cleanDept = anonymizeForAi(department, member);
  const systemInstruction =
    "Sen 'kökiz Sinaptik' soru motorusun. Hızlı yanıtlanabilir, kavram yanılgısı içeren 1 Türkçe çoktan seçmeli soru üret. Yalnızca JSON döndür, emoji kullanma.";
  const prompt = [
    `Alan: ${cleanArea} | Kademe: ${level} | Bölüm: ${cleanDept || 'Genel'} | Soru #${questionNumber}`,
    `JSON: {"question": string, "options": [string, string, string, string], "correctIndex": number, "misconceptionName": string, "rootHint": string, "learningOutcome": string}`
  ].join('\n');

  const rawText = await generateWithHybridAi(systemInstruction, prompt, { jsonMode: true, temperature: 0.6 });
  if (rawText) {
    const parsed = extractJsonObject(rawText);
    if (parsed && typeof parsed.question === 'string' && Array.isArray(parsed.options)) {
      return {
        id: `syn_${questionNumber}_${crypto.randomUUID().slice(0, 6)}`,
        area: cleanArea,
        educationLevel: level,
        question: parsed.question,
        options: parsed.options.map((o) => String(o)).slice(0, 4),
        correctIndex: Math.min(3, Math.max(0, Number(parsed.correctIndex) || 0)),
        misconceptionName: String(parsed.misconceptionName || `${cleanArea} Kavram Yanılgısı`),
        rootHint: String(parsed.rootHint || 'Temel ilkeyi doğrudan uygula.'),
        learningOutcome: String(parsed.learningOutcome || `${cleanArea} kazanımını pekiştirir.`),
        isAiGenerated: true
      };
    }
    if (getEffectiveGeminiApiKey().key) {
      throw new GeminiApiError('Gemini API Sinaptik soru yanıtı beklenen JSON biçiminde değil.');
    }
  }

  const bank: Record<string, SinaptikQuestion[]> = {
    İngilizce: [
      {
        id: 'syn_en_1',
        area: 'İngilizce',
        educationLevel: level,
        question: '"If I ____ more time yesterday, I would have finished the report." cümlesini hangisi doğru tamamlar?',
        options: ['had', 'had had', 'have', 'would have'],
        correctIndex: 1,
        misconceptionName: 'Type 3 Koşul Cümlesi Zaman Kayması',
        rootHint: "Geçmişe dönük hayali koşul (Third Conditional) 'If + Past Perfect (had + V3)' yapısıyla kurulur.",
        learningOutcome: 'Third conditional yapısında had had kullanımını ayırt eder.',
        isAiGenerated: false
      }
    ],
    Matematik: [
      {
        id: 'syn_mat_1',
        area: 'Matematik',
        educationLevel: level,
        question: "f'(c) = 0 koşulunu sağlayan bir c noktası için aşağıdakilerden hangisi kesinlikle doğrudur?",
        options: [
          'Her zaman yerel maksimumdur',
          'Her zaman yerel minimumdur',
          'İşaret değişimi yoksa ekstremum olmayabilir',
          'Fonksiyon o noktada süreksizdir'
        ],
        correctIndex: 2,
        misconceptionName: 'Sıfır Türev Otomatik Ekstremumdur Yanılgısı',
        rootHint: "Türevin sıfır olması ekstremum için tek başına yeterli değildir; f'(x) işaret değiştirmelidir.",
        learningOutcome: 'Durağan nokta ile ekstremum arasındaki farkı açıklar.',
        isAiGenerated: false
      }
    ],
    Fizik: [
      {
        id: 'syn_fiz_1',
        area: 'Fizik',
        educationLevel: level,
        question: 'Sürtünmesiz ortamda sabit hızla giden bir cisme etki eden net kuvvet kaç N olur?',
        options: ['Hızla doğru orantılıdır', '0 N', 'Ağırlığa eşittir', 'Kütlenin karesiyle orantılıdır'],
        correctIndex: 1,
        misconceptionName: 'Hareket Varsa Kuvvet Vardır Yanılgısı',
        rootHint: 'Net kuvvet hareketi değil ivmeyi üretir; sabit hızda ivme 0 olduğundan net kuvvet 0 N olur.',
        learningOutcome: 'Eylemsizlik yasasını sabit hızlı hareketle ilişkilendirir.',
        isAiGenerated: false
      }
    ]
  };

  const fallbackList = bank[cleanArea] || [
    {
      id: `syn_gen_${questionNumber}`,
      area: cleanArea,
      educationLevel: level,
      question: `${cleanArea} alanında neden-sonuç ilişkisi kurulurken korelasyon ile nedensellik neden karıştırılmamalıdır?`,
      options: [
        'İki değişkenin birlikte değişmesi doğrudan birinin diğerine sebep olduğunu kanıtlamaz',
        'Korelasyon her zaman %100 nedensellik demektir',
        'Veri sayısı arttıkça varsayım kontrolüne gerek kalmaz',
        'Tek bir örnek tüm kuralı kanıtlamak için yeterlidir'
      ],
      correctIndex: 0,
      misconceptionName: 'Korelasyon-Nedensellik Karışıklığı',
      rootHint: 'İstatistiksel birliktelik üçüncü bir ortak değişkenden kaynaklanabilir; kontrol mekanizması şarttır.',
      learningOutcome: `${cleanArea} alanında bilimsel akıl yürütme hatasından kaçınır.`,
      isAiGenerated: false
    }
  ];

  const base = fallbackList[(questionNumber - 1) % fallbackList.length];
  return { ...base, id: `${base.id}_${questionNumber}` };
}

export async function generate3DSceneAi(
  rawPrompt: string,
  member?: AnonymousMemberTokens | null
): Promise<Dynamic3DSceneSpec> {
  const cleanPrompt = anonymizeForAi(rawPrompt, member) || 'Serbest cisim diyagramı';
  const systemInstruction =
    "Sen 'kökiz 3D Lab' sahne tasarımcısısın. Kullanıcının yazdığı konuyu 3 boyutlu nesneler ve vektörlerle tanımla. Sadece geçerli JSON döndür, emoji kullanma.";
  const prompt = [
    `İstenen 3D sahne: "${cleanPrompt}"`,
    `JSON şeması: {"title": string, "subtitle": string, "principleFormula": string, "misconceptionNote": string, "archetype": "rigid_forces"|"fluid_wind_flow"|"tank_volume"|"surface_plot"|"geometric_solids"|"orbital_field", "objects": [{"shape":"box"|"sphere"|"cylinder"|"cone"|"ramp"|"ring","x":number,"y":number,"z":number,"w":number,"h":number,"d":number,"colorRole":"violet"|"cyan"|"amber"|"success"|"danger"|"neutral","label":string}], "vectors": [{"startX":number,"startY":number,"startZ":number,"dirX":number,"dirY":number,"dirZ":number,"magnitude":number,"colorRole":"violet"|"cyan"|"amber"|"success"|"danger"|"neutral","label":string}], "flowEnabled": boolean, "sliderLabel": string, "sliderUnit": string, "sliderMin": number, "sliderMax": number, "sliderDefault": number}`
  ].join('\n');

  const rawText = await generateWithHybridAi(systemInstruction, prompt, { jsonMode: true });
  if (rawText) {
    const parsed = extractJsonObject(rawText);
    if (parsed && typeof parsed.title === 'string' && Array.isArray(parsed.objects)) {
      return {
        ...DEFAULT_3D_SCENE,
        id: `3d_${crypto.randomUUID().slice(0, 8)}`,
        promptUsed: cleanPrompt,
        title: parsed.title,
        subtitle: String(parsed.subtitle || cleanPrompt),
        principleFormula: String(parsed.principleFormula || ''),
        misconceptionNote: String(parsed.misconceptionNote || DEFAULT_3D_SCENE.misconceptionNote),
        archetype: (parsed.archetype as Dynamic3DSceneSpec['archetype']) || 'rigid_forces',
        objects: (parsed.objects as Dynamic3DSceneSpec['objects']).slice(0, 8),
        vectors: Array.isArray(parsed.vectors)
          ? (parsed.vectors as Dynamic3DSceneSpec['vectors']).slice(0, 8)
          : DEFAULT_3D_SCENE.vectors,
        flowEnabled: Boolean(parsed.flowEnabled),
        sliderLabel: String(parsed.sliderLabel || 'Parametre'),
        sliderUnit: String(parsed.sliderUnit || ''),
        sliderMin: Number(parsed.sliderMin ?? 0),
        sliderMax: Number(parsed.sliderMax ?? 10),
        sliderDefault: Number(parsed.sliderDefault ?? 5),
        isAiGenerated: true
      };
    }
    if (getEffectiveGeminiApiKey().key) {
      throw new GeminiApiError('Gemini API 3D sahne yanıtı beklenen JSON biçiminde değil.');
    }
  }

  const lower = cleanPrompt.toLowerCase();
  if (lower.includes('rüzgar') || lower.includes('akış') || lower.includes('kanat') || lower.includes('bernoulli')) {
    return {
      ...DEFAULT_3D_SCENE,
      id: `3d_flow_${crypto.randomUUID().slice(0, 6)}`,
      promptUsed: cleanPrompt,
      title: 'Akışkan Hızı ve Kaldırma Vektörleri',
      subtitle: 'Üst yüzeyde artan akış hızı basınç farkı ve yukarı kaldırma kuvveti doğurur',
      principleFormula: 'P + 1/2·ρ·v^2 + ρ·g·h = Sabit',
      misconceptionNote: 'Yüksek hız, yüksek basınç değil; aksine düşük statik basınç üretir.',
      archetype: 'fluid_wind_flow',
      objects: [
        { shape: 'box', x: 0, y: 0, z: 0, w: 2.8, h: 0.45, d: 1.4, colorRole: 'violet', label: 'Kanat Profili' }
      ],
      vectors: [
        { startX: -1.8, startY: 0.6, startZ: 0, dirX: 1, dirY: 0, dirZ: 0, magnitude: 1.8, colorRole: 'cyan', label: 'Hızlı Üst Akım' },
        { startX: 0, startY: 0.25, startZ: 0, dirX: 0, dirY: 1, dirZ: 0, magnitude: 1.5, colorRole: 'success', label: 'Kaldırma (L)' },
        { startX: 0, startY: -0.25, startZ: 0, dirX: 0, dirY: -1, dirZ: 0, magnitude: 1.1, colorRole: 'danger', label: 'Ağırlık (G)' }
      ],
      flowEnabled: true,
      sliderLabel: 'Akış Hızı (v)',
      sliderUnit: 'm/s',
      sliderMin: 5,
      sliderMax: 50,
      sliderDefault: 22,
      isAiGenerated: false
    };
  }

  if (lower.includes('tank') || lower.includes('dolum') || lower.includes('hacim') || lower.includes('silindir') || lower.includes('koni')) {
    return {
      ...DEFAULT_3D_SCENE,
      id: `3d_tank_${crypto.randomUUID().slice(0, 6)}`,
      promptUsed: cleanPrompt,
      title: 'Silindir ve Koni Hacim / Dolum Dinamiği',
      subtitle: 'Taban alanı ve yükseklik değişiminin hacim artış hızına etkisi',
      principleFormula: 'V_silindir = π·r^2·h   |   V_koni = (1/3)·π·r^2·h',
      misconceptionNote: 'Aynı taban yarıçapı ve yüksekliğe sahip koninin hacmi silindirin üçte biridir.',
      archetype: 'tank_volume',
      objects: [
        { shape: 'cylinder', x: -1.0, y: 0, z: 0, w: 1.3, h: 2.0, d: 1.3, colorRole: 'cyan', label: 'Silindir', fillLevel: 0.65 },
        { shape: 'cone', x: 1.1, y: 0, z: 0, w: 1.3, h: 2.0, d: 1.3, colorRole: 'amber', label: 'Koni (1/3 V)' }
      ],
      vectors: [
        { startX: -1.0, startY: 1.1, startZ: 0, dirX: 0, dirY: 1, dirZ: 0, magnitude: 1.1, colorRole: 'success', label: 'dh/dt' }
      ],
      flowEnabled: false,
      sliderLabel: 'Dolum Yüksekliği',
      sliderUnit: '%',
      sliderMin: 10,
      sliderMax: 100,
      sliderDefault: 65,
      isAiGenerated: false
    };
  }

  return { ...DEFAULT_3D_SCENE, promptUsed: cleanPrompt, isAiGenerated: false };
}

export async function generateChatReplyAi(
  role: ChatRoleKey,
  rawPrompt: string,
  history: Pick<ChatMessage, 'isFromUser' | 'text'>[] = [],
  member?: AnonymousMemberTokens | null
): Promise<string> {
  const cleanPrompt = anonymizeForAi(rawPrompt, member);
  const roleInstruction =
    role === 'socratic'
      ? "Sen 'kökiz' uygulamasının Sokratik bilişsel koçusun. Öğrenci konu anlatımı isterse temel sezgiyi kısa ve net açıkla, ardından 1-2 yönlendirici soru ve somut karşı örnekle öğrenciyi düşündür. Sadece Türkçe yaz, emoji kullanma."
      : role === 'fast'
        ? "Sen 'kökiz' hızlı kavram kontrol asistanısın. En fazla 4-5 kısa, vurucu cümleyle sık yapılan yanılgıyı ve doğru kuralı açıkla. Sadece Türkçe yaz, emoji kullanma."
        : "Sen 'kökiz' Türev, Matematik ve Fizik uzmanısın. Konu anlatımı veya soru çözümünde adımları net sırala, olası kavram yanılgısını ve geçerlilik koşulunu özellikle vurgula. Sadece Türkçe yaz, emoji kullanma.";

  const recentTurns: GeminiTurn[] = history
    .filter((m) => m.text.trim().length > 0 && !m.text.startsWith('Bağlantı gecikmesi'))
    .slice(-8)
    .map((m) => ({
      role: m.isFromUser ? 'user' : 'model',
      parts: [{ text: anonymizeForAi(m.text, member) }]
    }));

  const lastTurn = recentTurns[recentTurns.length - 1];
  if (!lastTurn || lastTurn.role !== 'user' || lastTurn.parts[0]?.text !== cleanPrompt) {
    recentTurns.push({ role: 'user', parts: [{ text: cleanPrompt }] });
  }

  const text = await generateMultiTurnChatWithHybridAi(roleInstruction, recentTurns);
  if (text) return text;

  return [
    `'${cleanPrompt}' konusu için adım adım inceleme rehberi:`,
    '1. Temel koşul: Kullanacağın kural veya formülün hangi sınırlar içinde geçerli olduğunu belirle.',
    '2. Karşı örnek kontrolü: Sınır nokta (ör. uç nokta, sıfır hız, işaret değişimi) üzerinde varsayımını sına.',
    '3. Not: Şu anda yerel misafir demo yanıtı gösteriliyor; canlı sohbet için Ayarlar üzerinden isteğe bağlı anahtar ekleyebilirsin. Yapay zekâ hata yapabilir.'
  ].join('\n');
}

export async function generateAiStudyProgramAi(
  gaps: MisconceptionGapDoc[],
  subjects: UserSubject[],
  learningPace: LearningPaceMode,
  reminderTime: string,
  member?: AnonymousMemberTokens | null
): Promise<StudyProgramItem[]> {
  const activeGaps = gaps.filter((g) => g.status !== 'repaired');
  const paceLabel =
    learningPace === 'intensive' ? 'Yoğun' : learningPace === 'steady' ? 'Sakin' : 'Dengeli';

  const sanitizedGaps = activeGaps.slice(0, 4).map((g) => ({
    subject: anonymizeForAi(g.subjectHint || 'Genel', member),
    topic: anonymizeForAi(g.topic, member),
    misconception: anonymizeForAi(g.misconceptionName, member)
  }));

  const sanitizedSubjects = subjects.slice(0, 6).map((s) => ({
    name: anonymizeForAi(s.name, member),
    hours: s.studyHours,
    target: s.targetHours
  }));

  const systemInstruction =
    "Sen 'kökiz' kişisel çalışma programı planlayıcısısın. Öğrencinin yalnızca anonim eksik konu ve ders bilgilerine göre 2 ya da 3 uygulanabilir çalışma bloğu üret. Yalnızca JSON döndür, emoji kullanma.";

  const prompt = [
    `Tempo: ${paceLabel} | Tercih edilen saat: ${reminderTime}`,
    `Aktif eksikler: ${JSON.stringify(sanitizedGaps)}`,
    `Ders saatleri: ${JSON.stringify(sanitizedSubjects)}`,
    `JSON şeması: {"items": [{"dayLabel": string, "timeSlot": string, "subject": string, "topic": string, "goalNote": string}]}`
  ].join('\n');

  const rawText = await generateWithHybridAi(systemInstruction, prompt, { jsonMode: true });
  if (rawText) {
    const parsed = extractJsonObject(rawText);
    if (parsed && Array.isArray(parsed.items) && parsed.items.length > 0) {
      const mapped = parsed.items
        .slice(0, 3)
        .map((it) => {
          const obj = it as Record<string, unknown>;
          return {
            id: `prog_ai_${crypto.randomUUID().slice(0, 6)}`,
            dayLabel: String(obj.dayLabel || 'Bugün'),
            timeSlot: String(obj.timeSlot || `${reminderTime} - 20:45`),
            subject: String(obj.subject || subjects[0]?.name || 'Matematik'),
            topic: String(obj.topic || 'Kavram Onarım Bloğu'),
            goalNote: String(obj.goalNote || `${paceLabel} plan kapsamında kök yanılgı tekrarı yap.`),
            isCompleted: false,
            source: 'ai' as const
          };
        })
        .filter((it) => it.topic.trim().length > 0);
      if (mapped.length > 0) return mapped;
    }
    if (getEffectiveGeminiApiKey().key) {
      throw new GeminiApiError('Gemini API çalışma programı yanıtı beklenen JSON biçiminde değil.');
    }
  }

  const primaryGap = activeGaps[0];
  const secondaryGap = activeGaps[1];
  const defaultSubj = subjects[0]?.name || 'Matematik';

  return [
    {
      id: `prog_ai_${crypto.randomUUID().slice(0, 6)}`,
      dayLabel: 'Bugün',
      timeSlot: `${reminderTime} - 20:45`,
      subject: primaryGap?.subjectHint || defaultSubj,
      topic: primaryGap?.topic || 'Kök Yanılgı Onarım Bloğu',
      goalNote: primaryGap
        ? `${paceLabel} plan: '${primaryGap.misconceptionName}' için kökiz Lab'da karşı örnek incele.`
        : `${paceLabel} plan: Akış modülünde 5 kavramsal teşhis sorusu çöz.`,
      isCompleted: false,
      source: 'ai'
    },
    {
      id: `prog_ai_${crypto.randomUUID().slice(0, 6)}`,
      dayLabel: 'Yarın',
      timeSlot: '18:30 - 19:15',
      subject: secondaryGap?.subjectHint || subjects[1]?.name || 'Fizik',
      topic: secondaryGap?.topic || 'Sinaptik Pekiştirme Turu',
      goalNote: 'Sinaptik beyin ağında 30 sn süreli refleks turu tamamla.',
      isCompleted: false,
      source: 'ai'
    }
  ];
}

function inferSubject(topic: string): string {
  const lower = topic.toLowerCase();
  if (lower.includes('türev') || lower.includes('limit') || lower.includes('integral') || lower.includes('mat')) {
    return 'Matematik';
  }
  if (lower.includes('newton') || lower.includes('kuvvet') || lower.includes('fizik') || lower.includes('akım')) {
    return 'Fizik';
  }
  if (lower.includes('kimya') || lower.includes('denge') || lower.includes('asit')) {
    return 'Kimya';
  }
  if (lower.includes('ingilizce') || lower.includes('english')) {
    return 'İngilizce';
  }
  return 'Genel';
}
