import {
  Dynamic3DSceneSpec,
  EducationLevel,
  FaqItem,
  LibraryEntry,
  MisconceptionGapDoc,
  QuestionCard,
  StudyProgramItem,
  UserSubject
} from '../types/kokiz';

export const TOPIC_TUREV = 'Türev ve Mutlak Maksimum/Minimum';
export const TOPIC_NEWTON = "Newton'un Hareket Yasaları";

export const DEMO_QUESTIONS: QuestionCard[] = [
  {
    id: 'turev_1',
    topic: TOPIC_TUREV,
    subject: 'Matematik',
    difficulty: 'AYT Temel-Orta',
    question:
      'f(x) = x^3 - 3x^2 - 9x + 5 fonksiyonunun [-2, 4] kapalı aralığındaki mutlak maksimum değeri kaçtır?',
    options: [
      '10 (yalnızca x = -1 kritik noktasına bakılarak)',
      '17 (sınır noktası x = 4 dahil edilerek hesaplanan)',
      '-22 (yerel minimum noktası x = 3 seçilerek)',
      '5 (x = 0 başlangıç değeri alınarak)'
    ],
    answer: 1,
    rootHint:
      "Kapalı [a, b] aralığında mutlak ekstremum yalnızca f'(x) = 0 yapan kritik noktalarda değil, aralığın uç noktalarında da ortaya çıkabilir. f(-2) = 3, f(-1) = 10, f(3) = -22, f(4) = 17 değerlerinin tümü karşılaştırılmalıdır.",
    learningOutcome:
      'Kapalı aralıkta sürekli bir fonksiyonun mutlak maksimum ve minimumunu bulurken kritik noktalar ile uç noktaları sistematik biçimde karşılaştırır.',
    optionDiagnostics: {
      0: {
        optionIndex: 0,
        misconceptionName: 'Uç Nokta Körlüğü',
        briefExplanation:
          'Yerel maksimum f(-1) = 10 bulunduktan sonra kapalı aralığın sınır değeri f(4) = 17 kontrol edilmemiş.'
      },
      2: {
        optionIndex: 2,
        misconceptionName: 'Ekstremum İşaret Tersliği',
        briefExplanation:
          "f'(x) = 0 kökü olan x = 3 noktası yerel minimum üretir; işaret tablosu kontrolü atlanmış."
      },
      3: {
        optionIndex: 3,
        misconceptionName: 'Sabit Terimi Tepe Sanma',
        briefExplanation: 'Polinomun y-kesişim noktası f(0) = 5, aralık içindeki en büyük değerle karıştırılmış.'
      }
    },
    solutionSteps: [
      "1. Türev alınır: f'(x) = 3x^2 - 6x - 9 = 3(x - 3)(x + 1).",
      "2. f'(x) = 0 yapan ve [-2, 4] içinde kalan kritik noktalar bulunur: x = -1 ve x = 3.",
      '3. Kapalı aralığın uç noktaları aday listesine eklenir: x = -2 ve x = 4.',
      '4. Tüm adaylarda f(x) hesaplanır: f(-2) = 3, f(-1) = 10, f(3) = -22, f(4) = 17.',
      '5. En büyük değer f(4) = 17 olduğundan mutlak maksimum 17 olarak belirlenir.'
    ]
  },
  {
    id: 'turev_2',
    topic: TOPIC_TUREV,
    subject: 'Matematik',
    difficulty: 'AYT Orta',
    question:
      'f(x) = |x - 2| + 3 fonksiyonunun [0, 5] kapalı aralığındaki mutlak minimum değeri ve gerçekleştiği x noktası aşağıdakilerden hangisidir?',
    options: [
      'Mutlak minimum yoktur, çünkü x = 2 noktasında türev tanımsızdır',
      'x = 0 noktasında mutlak minimum 5 olur',
      'x = 2 noktasında mutlak minimum 3 olur',
      'x = 5 noktasında mutlak minimum 6 olur'
    ],
    answer: 2,
    rootHint:
      "Kritik nokta yalnızca f'(x) = 0 olan yerler değil, f'(x)'in tanımsız olduğu sivri uç noktalarını da kapsar. f(x) = |x - 2| + 3 fonksiyonu x = 2'de süreklidir ve en küçük değeri olan 3'ü burada alır.",
    learningOutcome:
      'Türevin tanımsız olduğu sürekli kırılma noktalarının da kritik nokta ve mutlak ekstremum adayı olduğunu ayırt eder.',
    optionDiagnostics: {
      0: {
        optionIndex: 0,
        misconceptionName: 'Türev Yoksa Ekstremum Yoktur Yanılgısı',
        briefExplanation:
          'Ekstremum varlığını türevlenebilirlikle özdeşleştirmişsin; oysa sürekli sivri uçlar mutlak ekstremum olabilir.'
      },
      1: {
        optionIndex: 1,
        misconceptionName: 'Kritik Noktayı Atlayıp Uç Noktaya Sığınma',
        briefExplanation: 'x = 2 sivri ucu aday listesinden elendiği için yalnızca sınır noktaları kıyaslanmış.'
      },
      3: {
        optionIndex: 3,
        misconceptionName: 'Maksimum-Minimum Hedef Karışıklığı',
        briefExplanation: 'x = 5 noktası bu aralıktaki mutlak maksimumu (6) verir, minimumu değil.'
      }
    },
    solutionSteps: [
      '1. Mutlak değerin içini sıfır yapan x = 2 noktası incelenir.',
      "2. x < 2 için f'(x) = -1, x > 2 için f'(x) = +1 olduğundan x = 2'de türev yoktur ama fonksiyon süreklidir.",
      '3. Türevin sıfır veya tanımsız olduğu noktalar kritik noktadır; bu yüzden x = 2 adaydır.',
      '4. Adaylar hesaplanır: f(0) = 5, f(2) = 3, f(5) = 6.',
      '5. En küçük değer x = 2 noktasında 3 olarak bulunur.'
    ]
  },
  {
    id: 'newton_1',
    topic: TOPIC_NEWTON,
    subject: 'Fizik',
    difficulty: 'TYT-AYT Temel',
    question:
      'Sürtünmesiz yatay bir düzlemde doğu yönünde 12 m/s sabit hızla kaymakta olan 4 kg kütleli bir bloğa etki eden yatay net kuvvet nedir?',
    options: [
      'Doğu yönünde 48 N (hareketin sürmesi için kuvvet gerekir)',
      'Doğu yönünde 12 N (hız büyüklüğüne eşit kuvvet)',
      '0 N (hız sabit olduğu için ivme ve net kuvvet sıfırdır)',
      'Batı yönünde 40 N (ağırlığı dengeleyen kuvvet)'
    ],
    answer: 2,
    rootHint:
      "Newton'un 1. Yasası (Eylemsizlik) ve F_net = m.a gereği, kuvvet hareketi değil hızdaki değişimi (ivmeyi) üretir. Hız sabit (a = 0) ise cisme etki eden net kuvvet 0 N'dur.",
    learningOutcome:
      'Sabit hızlı hareket ile ivmeli hareket arasındaki farkı ayırt ederek sabit hızda net kuvvetin sıfır olduğunu açıklar.',
    optionDiagnostics: {
      0: {
        optionIndex: 0,
        misconceptionName: 'Hareket Varsa Kuvvet Vardır (Aristotelesçi Yanılgı)',
        briefExplanation:
          'm ve v değerlerini çarparak (4 x 12) momentumu net kuvvet yerine koymuşsun; sabit hızda ivme sıfırdır.'
      },
      1: {
        optionIndex: 1,
        misconceptionName: 'Hız-Kuvvet Özdeşleştirme',
        briefExplanation: 'Kuvvetin doğrudan hızla orantılı olduğu varsayılmış; oysa kuvvet ivmeyle orantılıdır.'
      },
      3: {
        optionIndex: 3,
        misconceptionName: 'Düşey ve Yatay Kuvvet Eksenlerini Karıştırma',
        briefExplanation:
          'Bloğun 40 N ağırlığı düşey eksendedir ve normal kuvvetle dengelenir; yatay net kuvvete girmez.'
      }
    },
    solutionSteps: [
      '1. Cisim sürtünmesiz yatay düzlemde sabit 12 m/s hızla hareket ediyor.',
      '2. Hız vektörü değişmediği için ivme a = Δv / Δt = 0 m/s^2 olur.',
      "3. Newton'un 2. Yasası uygulanır: F_net = m · a = 4 · 0 = 0 N.",
      '4. Hareketin devamı için net kuvvet gerekmez; net kuvvet yalnızca hızı değiştirmek için gerekir.'
    ]
  },
  {
    id: 'newton_2',
    topic: TOPIC_NEWTON,
    subject: 'Fizik',
    difficulty: 'TYT-AYT Orta',
    question:
      "Yatay bir masa üzerinde hareketsiz duran bir kitaba Dünya'nın uyguladığı ağırlık kuvveti (G) ile masanın kitaba uyguladığı normal kuvvet (N) hakkında hangi ifade doğrudur?",
    options: [
      "G ve N eşit büyüklükte ve zıt yönlü oldukları için Newton'un 3. Yasasına göre etki-tepki çiftidir",
      'G ve N aynı cisme (kitaba) etki ettikleri için etki-tepki çifti değil, dengeleyici kuvvetlerdir',
      "Normal kuvvet N, ağırlık G'den büyük olduğu için kitap düşmez",
      'Kitap hareketsiz olduğundan G ve N kuvvetleri sıfırdır'
    ],
    answer: 1,
    rootHint:
      'Etki-tepki çiftleri her zaman iki FARKLI cisme etki eder ve birbirini götürmez. G (Dünya -> kitap) ve N (masa -> kitap) aynı cisme etki ettiğinden 3. yasa çifti değil, 1. yasa dengesi kuvvetleridir.',
    learningOutcome:
      'Aynı cisme etki eden dengeleyici kuvvetler ile farklı cisimlere etki eden etki-tepki kuvvet çiftlerini ayırt eder.',
    optionDiagnostics: {
      0: {
        optionIndex: 0,
        misconceptionName: 'Eşit ve Zıt Her Çift Etki-Tepkidir Yanılgısı',
        briefExplanation:
          'Büyüklük eşitliği ve zıt yön tek başına yetmez; etki-tepki çiftleri farklı iki cisim üzerinde olmalıdır.'
      },
      2: {
        optionIndex: 2,
        misconceptionName: 'Normal Kuvveti Üstün Sanma',
        briefExplanation: 'N > G olsaydı kitap yukarı doğru ivmelenirdi; durgunluk için N = G olmalıdır.'
      },
      3: {
        optionIndex: 3,
        misconceptionName: 'Net Kuvvet Sıfırını Tekil Kuvvet Sıfırı Sanma',
        briefExplanation: 'Net kuvvetin sıfır olması tek tek G ve N kuvvetlerinin yok olduğu anlamına gelmez.'
      }
    },
    solutionSteps: [
      "1. Ağırlık G, Dünya'nın kitaba uyguladığı yerçekimi kuvvetidir (etki edilen cisim: kitap).",
      '2. Normal kuvvet N, masanın kitaba uyguladığı temas kuvvetidir (etki edilen cisim: kitap).',
      '3. İki kuvvet de aynı cisme etki edip toplamı sıfırladığı için denge çiftidir.',
      "4. G'nin gerçek tepki çifti kitabın Dünya'ya uyguladığı çekim kuvvetidir; N'nin tepki çifti kitabın masaya uyguladığı basma kuvvetidir."
    ]
  }
];

export const LIBRARY_ENTRIES: LibraryEntry[] = [
  {
    id: 'lib_turev_1',
    topic: TOPIC_TUREV,
    subject: 'Matematik',
    commonMistake:
      "Kapalı [a, b] aralığında sadece f'(x) = 0 köklerini hesaplayıp aralığın uç noktalarını kontrol etmemek.",
    misconceptionName: 'Uç Nokta Körlüğü',
    rootHint:
      'Mutlak maksimum veya minimum, fonksiyonun artıp azalmaya devam ettiği sınır noktalarında oluşabilir. Aday kümesi = {kritik noktalar} U {a, b}.',
    learningOutcome: 'Kapalı aralıkta sürekli fonksiyonlarda uç değer kontrolünü standart adım haline getirir.',
    quickCheck: 'f(x) = 2x + 1 fonksiyonunun [0, 3] aralığında türevi hiç sıfır olmaz ama mutlak maksimumu f(3) = 7 olur.'
  },
  {
    id: 'lib_turev_2',
    topic: TOPIC_TUREV,
    subject: 'Matematik',
    commonMistake: 'Bir noktada türev yoksa o noktada ekstremum olamayacağını varsaymak.',
    misconceptionName: 'Türev Yoksa Ekstremum Yoktur Yanılgısı',
    rootHint:
      'Sürekli bir fonksiyonda sivri uçlar (mutlak değer veya kesirli üs kırılmaları) türevsiz olsa da kritik noktadır.',
    learningOutcome: "Kritik nokta tanımını 'f'(x) = 0 veya f'(x) tanımsız' şeklinde eksiksiz uygular.",
    quickCheck: "f(x) = |x - 2| + 3 fonksiyonunun x = 2'de türevi yoktur ancak mutlak minimumu tam oradadır."
  },
  {
    id: 'lib_newton_1',
    topic: TOPIC_NEWTON,
    subject: 'Fizik',
    commonMistake: 'Sabit hızla ilerleyen bir cismin hareket yönünde net bir kuvvete ihtiyaç duyduğunu düşünmek.',
    misconceptionName: 'Hareket Varsa Kuvvet Vardır (Aristotelesçi Yanılgı)',
    rootHint: 'Kuvvet hızı değil ivmeyi (hız değişimini) belirler. Sabit hızda Δv = 0 olduğundan F_net = 0 olur.',
    learningOutcome: 'Eylemsizlik ilkesini sürtünmesiz sabit hızlı hareket senaryolarına uygular.',
    quickCheck: 'Uzay boşluğunda motoru kapatılan araç sabit hızla doğrusal hareketine devam eder.'
  },
  {
    id: 'lib_newton_2',
    topic: TOPIC_NEWTON,
    subject: 'Fizik',
    commonMistake:
      'Masa üstündeki kitaba etki eden ağırlık (G) ile normal kuvveti (N) etki-tepki çifti sanmak.',
    misconceptionName: 'Eşit ve Zıt Her Çift Etki-Tepkidir Yanılgısı',
    rootHint:
      "Etki-tepki kuvvetleri her zaman farklı iki cisme etki eder (A'dan B'ye ve B'den A'ya). Aynı cisme etki edenler denge çiftidir.",
    learningOutcome: 'Serbest cisim diyagramında iç denge kuvvetleri ile 3. yasa etkileşim çiftlerini ayırır.',
    quickCheck: 'G ve N ikisi de kitaba etki eder; bu yüzden birbirini dengelerler ama etki-tepki çifti değildirler.'
  }
];

export const FAQ_ITEMS: FaqItem[] = [
  {
    id: 'faq_1',
    question: 'Aynı yanlış cevap neden farklı kavram yanılgılarına işaret edebilir?',
    answer:
      'İki öğrenci aynı yanlış şıkkı tamamen farklı akıl yürütmelerle seçebilir. kökiz sadece doğru veya yanlış demez; hatanın kök nedenini adlandırır.'
  },
  {
    id: 'faq_2',
    question: 'kökiz Lab içindeki üç araç arasındaki fark nedir?',
    answer:
      'Beni İkna Et kavramsal savunmanı Sokratik sorularla test eder. Nerede Koptun adım adım çözümde kırılma anını yakalar. Düşünce Otopsisi ise bilişsel tetikleyiciyi ve karşı örneği çıkarır.'
  },
  {
    id: 'faq_3',
    question: 'Android ve Web sürümleri aynı verileri paylaşır mı?',
    answer:
      'Evet. Google hesabınla oturum açtığında Eksiklerim kayıtların, kökiz Lab oturumların ve ilerleme profilin ortak Cloud Firestore veritabanında gerçek zamanlı eşitlenir.'
  },
  {
    id: 'faq_4',
    question: 'Yapay zekâ isteklerine adım veya kişisel verilerim gönderiliyor mu?',
    answer:
      'Hayır. kökiz veri minimizasyonu ilkesiyle çalışır; ad, soyad ve e-posta bilgisi hiçbir yapay zekâ isteğine eklenmez. KVKK onay anahtarını istediğin zaman kapatabilirsin.'
  }
];

export const INITIAL_GUEST_GAPS: MisconceptionGapDoc[] = [
  {
    id: 'demo_gap_1',
    userId: 'guest',
    questionId: 'turev_1',
    topic: TOPIC_TUREV,
    misconceptionName: 'Uç Nokta Körlüğü',
    rootHint: "Kapalı [a, b] aralığında mutlak ekstremum adayları hem f'(x) = 0 kökleri hem de a ve b uç noktalarıdır.",
    learningOutcome: 'Sınır noktalarını kritik noktalarla birlikte karşılaştırır.',
    status: 'active',
    source: 'akis',
    subjectHint: 'Matematik',
    createdAtMillis: Date.now() - 86_400_000
  },
  {
    id: 'demo_gap_2',
    userId: 'guest',
    questionId: 'newton_1',
    topic: TOPIC_NEWTON,
    misconceptionName: 'Hareket Varsa Kuvvet Vardır (Aristotelesçi Yanılgı)',
    rootHint: 'Sabit hızlı harekette ivme sıfırdır; dolayısıyla cisme etki eden net kuvvet de 0 N olur.',
    learningOutcome: 'Sabit hız ile net kuvvet arasındaki ilişkiyi eylemsizlik yasasıyla açıklar.',
    status: 'repairing',
    source: 'lab',
    subjectHint: 'Fizik',
    createdAtMillis: Date.now() - 43_200_000
  }
];

export const INITIAL_SUBJECTS: UserSubject[] = [
  { id: 'sub_mat', name: 'Matematik', studyHours: 0, targetHours: 6, colorIndex: 0 },
  { id: 'sub_fiz', name: 'Fizik', studyHours: 0, targetHours: 5, colorIndex: 1 },
  { id: 'sub_kim', name: 'Kimya', studyHours: 0, targetHours: 4, colorIndex: 2 }
];

export const INITIAL_PROGRAM_ITEMS: StudyProgramItem[] = [
  {
    id: 'prog_1',
    dayLabel: 'Pazartesi',
    timeSlot: '19:00 - 20:00',
    subject: 'Matematik',
    topic: 'Türev Ekstremum ve Uç Değerler',
    goalNote: 'Uç Nokta Körlüğü yanılgısını 5 karma soruyla onar',
    isCompleted: false,
    source: 'manual'
  },
  {
    id: 'prog_2',
    dayLabel: 'Çarşamba',
    timeSlot: '20:00 - 21:00',
    subject: 'Fizik',
    topic: "Newton'un Hareket Yasaları",
    goalNote: '3D Lab serbest cisim vektörleriyle denge pratiği yap',
    isCompleted: false,
    source: 'manual'
  }
];

export const DEFAULT_3D_SCENE: Dynamic3DSceneSpec = {
  id: 'default_rigid_forces',
  promptUsed: 'Serbest cisim diyagramı ve eğik düzlem kuvvetleri',
  title: 'Eğik Düzlem ve Serbest Cisim Vektörleri',
  subtitle: 'Sürtünmesiz eğik düzlemde ağırlık bileşenleri ve normal kuvvet dengesi',
  principleFormula: 'N = m·g·cos(θ)   |   F_net = m·g·sin(θ)',
  misconceptionNote:
    'Normal kuvvet her zaman ağırlığa eşit değildir; eğik düzlemde yalnızca yüzeye dik bileşeni dengeler.',
  archetype: 'rigid_forces',
  objects: [
    { shape: 'ramp', x: 0, y: -0.6, z: 0, w: 3.4, h: 1.5, d: 2.2, colorRole: 'violet', label: 'Eğik Düzlem' },
    { shape: 'box', x: 0, y: 0.45, z: 0, w: 0.9, h: 0.65, d: 0.9, colorRole: 'cyan', label: 'Kütle (m)' }
  ],
  vectors: [
    { startX: 0, startY: 0.45, startZ: 0, dirX: 0, dirY: -1, dirZ: 0, magnitude: 1.6, colorRole: 'danger', label: 'G = m·g' },
    { startX: 0, startY: 0.45, startZ: 0, dirX: -0.45, dirY: 0.89, dirZ: 0, magnitude: 1.4, colorRole: 'success', label: 'Normal (N)' },
    { startX: 0, startY: 0.45, startZ: 0, dirX: 0.88, dirY: -0.46, dirZ: 0, magnitude: 1.2, colorRole: 'amber', label: 'm·g·sin(θ)' }
  ],
  flowAxis: 'x',
  flowEnabled: false,
  sliderLabel: 'Eğim Açısı (θ)',
  sliderUnit: 'deg',
  sliderMin: 10,
  sliderMax: 60,
  sliderDefault: 30,
  isAiGenerated: false
};

export const SINAPTIK_LISE_AREAS = ['İngilizce', 'Matematik', 'Fizik', 'Spor', 'Genel Kültür'];

export const UNIVERSITY_DEPARTMENT_PRESETS = [
  'Bilgisayar Mühendisliği',
  'Tıp Fakültesi',
  'Hukuk Fakültesi',
  'İşletme & İktisat',
  'Endüstri Mühendisliği',
  'Psikoloji',
  'Mimarlık'
];

export function universityAreasFor(department: string, subjects: UserSubject[]): string[] {
  const lower = department.toLowerCase();
  let suggested: string[];
  if (lower.includes('bilgisayar') || lower.includes('yazılım')) {
    suggested = ['Algoritmalar & Veri Yapıları', 'Ayrık Matematik', 'İşletim Sistemleri'];
  } else if (lower.includes('tıp') || lower.includes('sağlık')) {
    suggested = ['Anatomi & Fizyoloji', 'Biyokimya', 'Patoloji Temelleri'];
  } else if (lower.includes('hukuk')) {
    suggested = ['Anayasa Hukuku', 'Borçlar Hukuku', 'Ceza Hukuku Temelleri'];
  } else if (lower.includes('işletme') || lower.includes('iktisat') || lower.includes('ekonomi')) {
    suggested = ['Mikroekonomi', 'Finansal Analiz', 'Stratejik Yönetim'];
  } else if (lower.includes('psikoloji')) {
    suggested = ['Bilişsel Psikoloji', 'Araştırma Yöntemleri', 'Gelişim Psikolojisi'];
  } else if (lower.includes('mimar')) {
    suggested = ['Yapı Statiği', 'Mimarlık Tarihi', 'Tasarım Geometrisi'];
  } else {
    suggested = ['Akademik Analiz', 'Sayısal Yöntemler', 'Alan Metodolojisi'];
  }
  const combined = [...subjects.map((s) => s.name), ...suggested, 'İngilizce', 'Genel Kültür']
    .map((s) => s.trim())
    .filter(Boolean);
  const seen = new Set<string>();
  return combined.filter((item) => {
    const key = item.toLowerCase();
    if (seen.has(key)) return false;
    seen.add(key);
    return true;
  });
}

export function buildYouTubeSearchUrl(query: string): string {
  const cleaned = query.trim().replace(/\s+/g, ' ');
  return `https://www.youtube.com/results?search_query=${encodeURIComponent(cleaned)}`;
}
