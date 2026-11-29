import { getAI, getGenerativeModel, GoogleAIBackend } from 'firebase/ai';
import {
  AiDiagnosisResult,
  ChatRoleKey,
  Dynamic3DSceneSpec,
  DynamicLabScenario,
  EducationLevel,
  LabMode,
  QuestionCard,
  SinaptikQuestion
} from '../types/kokiz';
import { DEFAULT_3D_SCENE, DEMO_QUESTIONS } from '../data/seedData';
import { getFirebaseApp } from './firebase';
import { anonymizeForAi, AnonymousMemberTokens } from './security';

const AI_MODEL = 'gemini-2.5-flash-lite';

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
  const model = getAiModel(
    "Sen 'kökiz' bilişsel teşhis motorusun. Öğrencinin yanlış cevabını adlandır, bilişsel tetikleyicisini bul, karşı örnek ver ve 3 adımlı onarım planı üret. Yanıtı yalnızca geçerli JSON olarak ver; emoji kullanma, kişisel veri isteme."
  );

  if (model) {
    try {
      const prompt = [
        `Konu: ${question.topic} (${question.subject})`,
        `Soru: ${question.question}`,
        `Seçilen yanlış şık: ${chosenText}`,
        `Doğru şık: ${question.options[question.answer] ?? ''}`,
        `Öğrenci açıklaması: ${cleanReasoning || 'Belirtilmedi'}`,
        `JSON şeması: {"misconceptionName": string, "cognitiveTrigger": string, "counterExample": string, "repairSteps": [string, string, string], "confidenceNote": string}`
      ].join('\n');
      const res = await model.generateContent(prompt);
      const parsed = extractJsonObject(res.response.text());
      if (parsed && typeof parsed.misconceptionName === 'string') {
        const steps = Array.isArray(parsed.repairSteps)
          ? parsed.repairSteps.map((s) => String(s)).slice(0, 3)
          : [];
        return {
          misconceptionName: parsed.misconceptionName,
          cognitiveTrigger: String(parsed.cognitiveTrigger || question.rootHint),
          counterExample: String(parsed.counterExample || question.learningOutcome),
          repairSteps:
            steps.length > 0
              ? steps
              : [
                  '1. Kavramın geçerlilik koşulunu baştan yaz.',
                  '2. Seçtiğin şıktaki gizli varsayımı kontrol et.',
                  '3. Karşı örnekle doğrulama yap.'
                ],
          confidenceNote: String(parsed.confidenceNote || 'Yapay zekâ hata yapabilir; çözümü adımlarla doğrula.'),
          isLocalFallback: false
        };
      }
    } catch {
      // Fallback below
    }
  }

  const diag = question.optionDiagnostics[selectedOptionIndex];
  return {
    misconceptionName: diag?.misconceptionName || `${question.topic} Kavram Yanılgısı`,
    cognitiveTrigger: diag?.briefExplanation || question.rootHint,
    counterExample: `Karşı örnek kontrolü: ${question.learningOutcome}`,
    repairSteps: [
      `1. '${question.topic}' için tanım ve sınır koşullarını kontrol et.`,
      '2. Seçtiğin şıkkın dayandığı gizli varsayımı test et.',
      `3. Kök ipucunu uygula: ${question.rootHint}`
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
  const model = getAiModel(
    "Sen 'kökiz Lab' senaryo üreticisisin. Sadece Türkçe ve geçerli JSON döndür, emoji kullanma."
  );

  if (model) {
    try {
      const prompt = [
        `Mod: ${mode} | Kademe: ${educationLevel}`,
        `Konu: "${cleanTopic}"`,
        `JSON şeması: {"subject": string, "topic": string, "question": string, "solutionSteps": [string, string, string, string], "rootHint": string, "learningOutcome": string}`
      ].join('\n');
      const res = await model.generateContent(prompt);
      const parsed = extractJsonObject(res.response.text());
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
    } catch {
      // Fallback below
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
  const model = getAiModel(
    "Sen 'kökiz' soru yazarısın. Kavram yanılgılarını ölçen çoktan seçmeli Türkçe sorular üret. Sadece JSON döndür, emoji kullanma."
  );

  if (model) {
    try {
      const prompt = [
        `Kapsam: "${cleanScope}" | Kademe: ${educationLevel} | Adet: ${count} | Tur: ${batchIndex}`,
        `JSON şeması: {"questions": [{"topic": string, "subject": string, "difficulty": string, "question": string, "options": [string, string, string, string], "answer": number, "rootHint": string, "learningOutcome": string}]}`
      ].join('\n');
      const res = await model.generateContent(prompt);
      const parsed = extractJsonObject(res.response.text());
      if (parsed && Array.isArray(parsed.questions) && parsed.questions.length > 0) {
        const mapped: QuestionCard[] = parsed.questions.slice(0, count).map((item, idx) => {
          const obj = item as Record<string, unknown>;
          const options = Array.isArray(obj.options) ? obj.options.map((o) => String(o)).slice(0, 4) : [];
          return {
            id: `ai_q_${batchIndex}_${idx}_${crypto.randomUUID().slice(0, 6)}`,
            topic: String(obj.topic || cleanScope),
            subject: String(obj.subject || inferSubject(cleanScope)),
            difficulty: String(obj.difficulty || (educationLevel === 'lise' ? 'Lise' : 'Üniversite')),
            question: String(obj.question || ''),
            options: options.length === 4 ? options : ['Seçenek A', 'Seçenek B', 'Seçenek C', 'Seçenek D'],
            answer: Math.min(3, Math.max(0, Number(obj.answer) || 0)),
            rootHint: String(obj.rootHint || 'Temel tanım ve sınır koşullarını kontrol et.'),
            learningOutcome: String(obj.learningOutcome || `${cleanScope} kavramını doğru uygular.`),
            optionDiagnostics: {},
            solutionSteps: []
          };
        });
        return { questions: mapped.filter((q) => q.question.length > 8), isFallback: false };
      }
    } catch {
      // Fallback below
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
  const model = getAiModel(
    "Sen 'kökiz Sinaptik' soru motorusun. Hızlı yanıtlanabilir, kavram yanılgısı içeren 1 Türkçe çoktan seçmeli soru üret. Yalnızca JSON döndür, emoji kullanma."
  );

  if (model) {
    try {
      const prompt = [
        `Alan: ${cleanArea} | Kademe: ${level} | Bölüm: ${cleanDept || 'Genel'} | Soru #${questionNumber}`,
        `JSON: {"question": string, "options": [string, string, string, string], "correctIndex": number, "misconceptionName": string, "rootHint": string, "learningOutcome": string}`
      ].join('\n');
      const res = await model.generateContent(prompt);
      const parsed = extractJsonObject(res.response.text());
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
    } catch {
      // Fallback below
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
  const model = getAiModel(
    "Sen 'kökiz 3D Lab' sahne tasarımcısısın. Kullanıcının yazdığı konuyu 3 boyutlu nesneler ve vektörlerle tanımla. Sadece geçerli JSON döndür, emoji kullanma."
  );

  if (model) {
    try {
      const prompt = [
        `İstenen 3D sahne: "${cleanPrompt}"`,
        `JSON şeması: {"title": string, "subtitle": string, "principleFormula": string, "misconceptionNote": string, "archetype": "rigid_forces"|"fluid_wind_flow"|"tank_volume"|"surface_plot"|"geometric_solids"|"orbital_field", "objects": [{"shape":"box"|"sphere"|"cylinder"|"cone"|"ramp"|"ring","x":number,"y":number,"z":number,"w":number,"h":number,"d":number,"colorRole":"violet"|"cyan"|"amber"|"success"|"danger"|"neutral","label":string}], "vectors": [{"startX":number,"startY":number,"startZ":number,"dirX":number,"dirY":number,"dirZ":number,"magnitude":number,"colorRole":"violet"|"cyan"|"amber"|"success"|"danger"|"neutral","label":string}], "flowEnabled": boolean, "sliderLabel": string, "sliderUnit": string, "sliderMin": number, "sliderMax": number, "sliderDefault": number}`
      ].join('\n');
      const res = await model.generateContent(prompt);
      const parsed = extractJsonObject(res.response.text());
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
    } catch {
      // Fallback below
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
  member?: AnonymousMemberTokens | null
): Promise<string> {
  const cleanPrompt = anonymizeForAi(rawPrompt, member);
  const roleInstruction =
    role === 'socratic'
      ? "Sen 'kökiz' uygulamasının Sokratik bilişsel koçusun. Cevabı ezberletmek yerine 1-2 yönlendirici soru ve somut karşı örnekle öğrenciyi düşündür. Sadece Türkçe yaz, emoji kullanma."
      : role === 'fast'
        ? "Sen 'kökiz' hızlı kavram kontrol asistanısın. En fazla 4 kısa cümleyle sık yapılan yanılgıyı net açıkla. Sadece Türkçe yaz, emoji kullanma."
        : "Sen 'kökiz' Türev ve Fizik uzmanısın. Matematiksel ve fiziksel adımları net sırala, olası kavram yanılgısını vurgula. Sadece Türkçe yaz, emoji kullanma.";

  const model = getAiModel(roleInstruction);
  if (model) {
    try {
      const res = await model.generateContent(cleanPrompt);
      const text = res.response.text().trim();
      if (text) return text;
    } catch {
      // Fallback below
    }
  }

  return [
    `'${cleanPrompt}' sorusu için adım adım kontrol önerisi:`,
    '1. Problemi çözmeden önce hangi fiziksel veya matematiksel ön koşulun geçerli olduğunu yaz.',
    '2. Formülü uyguladığın adımda sınır değerleri veya işaret değişimini kontrol et.',
    'Not: Canlı Gemini yanıtı için Firebase Web yapılandırmasını .env dosyasından bağlayabilirsin. Yapay zekâ hata yapabilir.'
  ].join('\n');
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
