package com.example.data

import com.example.data.model.FaqItem
import com.example.data.model.GapStatus
import com.example.data.model.LibraryEntry
import com.example.data.model.MisconceptionGapDoc
import com.example.data.model.OptionDiagnostic
import com.example.data.model.QuestionCard

object DemoSeedData {

    const val TOPIC_TUREV = "Türev ve Mutlak Maksimum/Minimum"
    const val TOPIC_NEWTON = "Newton'un Hareket Yasaları"

    val topics = listOf(TOPIC_TUREV, TOPIC_NEWTON)

    val demoQuestions: List<QuestionCard> = listOf(
        // 1. Türev ve Mutlak Maksimum/Minimum - Uç nokta körlüğü
        QuestionCard(
            id = "turev_1",
            topic = TOPIC_TUREV,
            subject = "Matematik",
            difficulty = "AYT Temel-Orta",
            question = "f(x) = x³ - 3x² - 9x + 5 fonksiyonunun [-2, 4] kapalı aralığındaki mutlak maksimum değeri kaçtır?",
            options = listOf(
                "10 (yalnızca x = -1 kritik noktasına bakılarak)",
                "17 (sınır noktası x = 4 dahil edilerek hesaplanan)",
                "-22 (yerel minimum noktası x = 3 seçilerek)",
                "5 (x = 0 başlangıç değeri alınarak)"
            ),
            answer = 1,
            rootHint = "Kapalı [a, b] aralığında mutlak ekstremum yalnızca f'(x) = 0 yapan kritik noktalarda değil, aralığın uç noktalarında da ortaya çıkabilir. f(-2) = 3, f(-1) = 10, f(3) = -22, f(4) = 17 değerlerinin tümü karşılaştırılmalıdır.",
            learningOutcome = "Kapalı aralıkta sürekli bir fonksiyonun mutlak maksimum ve minimumunu bulurken kritik noktalar ile uç noktaları sistematik biçimde karşılaştırır.",
            optionDiagnostics = mapOf(
                0 to OptionDiagnostic(
                    optionIndex = 0,
                    misconceptionName = "Uç Nokta Körlüğü",
                    briefExplanation = "Yerel maksimum f(-1) = 10 bulunduktan sonra kapalı aralığın sınır değeri f(4) = 17 kontrol edilmemiş."
                ),
                2 to OptionDiagnostic(
                    optionIndex = 2,
                    misconceptionName = "Ekstremum İşaret Tersliği",
                    briefExplanation = "f'(x) = 0 kökü olan x = 3 noktası yerel minimum üretir; ikinci türev veya işaret tablosu kontrolü atlanmış."
                ),
                3 to OptionDiagnostic(
                    optionIndex = 3,
                    misconceptionName = "Sabit Terimi Tepe Sanma",
                    briefExplanation = "Polinomun y-kesişim noktası f(0) = 5, aralık içindeki en büyük değerle karıştırılmış."
                )
            ),
            solutionSteps = listOf(
                "1. Türev alınır: f'(x) = 3x² - 6x - 9 = 3(x - 3)(x + 1).",
                "2. f'(x) = 0 yapan ve [-2, 4] içinde kalan kritik noktalar bulunur: x = -1 ve x = 3.",
                "3. Kapalı aralığın uç noktaları aday listesine eklenir: x = -2 ve x = 4.",
                "4. Tüm adaylarda f(x) hesaplanır: f(-2) = 3, f(-1) = 10, f(3) = -22, f(4) = 17.",
                "5. En büyük değer f(4) = 17 olduğundan mutlak maksimum 17 olarak belirlenir."
            )
        ),

        // 2. Türev ve Mutlak Maksimum/Minimum - Türevsiz kırılma noktası
        QuestionCard(
            id = "turev_2",
            topic = TOPIC_TUREV,
            subject = "Matematik",
            difficulty = "AYT Orta",
            question = "f(x) = |x - 2| + 3 fonksiyonunun [0, 5] kapalı aralığındaki mutlak minimum değeri ve gerçekleştiği x noktası aşağıdakilerden hangisidir?",
            options = listOf(
                "Mutlak minimum yoktur, çünkü x = 2 noktasında türev tanımsızdır",
                "x = 0 noktasında mutlak minimum 5 olur",
                "x = 2 noktasında mutlak minimum 3 olur",
                "x = 5 noktasında mutlak minimum 6 olur"
            ),
            answer = 2,
            rootHint = "Kritik nokta yalnızca f'(x) = 0 olan yerler değil, f'(x)'in tanımsız olduğu sivri uç noktalarını da kapsar. f(x) = |x - 2| + 3 fonksiyonu x = 2'de süreklidir ve en küçük değeri olan 3'ü burada alır.",
            learningOutcome = "Türevin tanımsız olduğu sürekli kırılma noktalarının da kritik nokta ve mutlak ekstremum adayı olduğunu ayırt eder.",
            optionDiagnostics = mapOf(
                0 to OptionDiagnostic(
                    optionIndex = 0,
                    misconceptionName = "Türev Yoksa Ekstremum Yoktur Yanılgısı",
                    briefExplanation = "Ekstremum varlığını türevlenebilirlikle özdeşleştirmişsin; oysa sürekli sivri uçlar mutlak ekstremum olabilir."
                ),
                1 to OptionDiagnostic(
                    optionIndex = 1,
                    misconceptionName = "Kritik Noktayı Atlayıp Uç Noktaya Sığınma",
                    briefExplanation = "x = 2 sivri ucu aday listesinden elendiği için yalnızca sınır noktaları kıyaslanmış."
                ),
                3 to OptionDiagnostic(
                    optionIndex = 3,
                    misconceptionName = "Maksimum-Minimum Hedef Karışıklığı",
                    briefExplanation = "x = 5 noktası bu aralıktaki mutlak maksimumu (6) verir, minimumu değil."
                )
            ),
            solutionSteps = listOf(
                "1. Mutlak değerin içini sıfır yapan x = 2 noktası incelenir.",
                "2. x < 2 için f'(x) = -1, x > 2 için f'(x) = +1 olduğundan x = 2'de türev yoktur ama fonksiyon süreklidir.",
                "3. Türevin sıfır veya tanımsız olduğu noktalar kritik noktadır; bu yüzden x = 2 adaydır.",
                "4. Adaylar hesaplanır: f(0) = 5, f(2) = 3, f(5) = 6.",
                "5. En küçük değer x = 2 noktasında 3 olarak bulunur."
            )
        ),

        // 3. Türev ve Mutlak Maksimum/Minimum - Durağan nokta != Ekstremum
        QuestionCard(
            id = "turev_3",
            topic = TOPIC_TUREV,
            subject = "Matematik",
            difficulty = "AYT Orta-İleri",
            question = "f(x) = x³ + 1 fonksiyonu için [-1, 2] aralığında x = 0 noktası ile ilgili aşağıdaki yargılardan hangisi doğrudur?",
            options = listOf(
                "f'(0) = 0 olduğu için x = 0 yerel maksimum noktasıdır",
                "f'(0) = 0 olduğu için x = 0 yerel minimum noktasıdır",
                "f'(0) = 0 olmasına rağmen türev işaret değiştirmediği için ekstremum değildir; mutlak minimum x = -1'dedir",
                "x = 0 noktasında fonksiyon azalandır"
            ),
            answer = 2,
            rootHint = "f'(c) = 0 koşulu ekstremum için gerekli olabilir ancak tek başına yeterli değildir. f'(x) = 3x² her zaman >= 0 olduğundan x = 0'da işaret değişmez; fonksiyon sürekli artar ve mutlak ekstremumlar uç noktalarda oluşur.",
            learningOutcome = "Birinci türevin sıfır olduğu noktalarda işaret değişimi koşulunu inceleyerek büküm noktası ile ekstremum noktasını ayırır.",
            optionDiagnostics = mapOf(
                0 to OptionDiagnostic(
                    optionIndex = 0,
                    misconceptionName = "Sıfır Türev Otomatik Ekstremumdur Yanılgısı",
                    briefExplanation = "f'(0) = 0 eşitliğini doğrudan yerel maksimum garantisi olarak yorumlamışsın."
                ),
                1 to OptionDiagnostic(
                    optionIndex = 1,
                    misconceptionName = "İşaret Tablosuz Durağan Nokta Yorumu",
                    briefExplanation = "x = 0 çevresinde türevin negatiften pozitife geçip geçmediğini test etmeden minimum kararı verilmiş."
                ),
                3 to OptionDiagnostic(
                    optionIndex = 3,
                    misconceptionName = "Türev Sıfırını Azalanlıkla Karıştırma",
                    briefExplanation = "f'(x) = 3x² hiç negatif olmaz; x = 0 sadece anlık yatay teğet oluşturur."
                )
            ),
            solutionSteps = listOf(
                "1. Birinci türev hesaplanır: f'(x) = 3x².",
                "2. f'(x) = 0 denklemi x = 0 çift katlı kökünü verir.",
                "3. x < 0 için f'(x) > 0 ve x > 0 için f'(x) > 0 olduğundan işaret değişimi yoktur.",
                "4. Bu nedenle x = 0 yerel ekstremum değil, yatay teğetli dönüm noktasıdır.",
                "5. Fonksiyon [-1, 2] aralığında artan olduğu için mutlak minimum f(-1) = 0, mutlak maksimum f(2) = 9 olur."
            )
        ),

        // 4. Newton'un Hareket Yasaları - Hareket için kuvvet gerekir yanılgısı
        QuestionCard(
            id = "newton_1",
            topic = TOPIC_NEWTON,
            subject = "Fizik",
            difficulty = "TYT-AYT Temel",
            question = "Sürtünmesiz yatay bir düzlemde doğu yönünde 12 m/s sabit hızla kaymakta olan 4 kg kütleli bir bloğa etki eden yatay net kuvvet nedir?",
            options = listOf(
                "Doğu yönünde 48 N (hareketin sürmesi için kuvvet gerekir)",
                "Doğu yönünde 12 N (hız büyüklüğüne eşit kuvvet)",
                "0 N (hız sabit olduğu için ivme ve net kuvvet sıfırdır)",
                "Batı yönünde 40 N (ağırlığı dengeleyen kuvvet)"
            ),
            answer = 2,
            rootHint = "Newton'un 1. Yasası (Eylemsizlik) ve F_net = m.a gereği, kuvvet hareketi değil hızdaki değişimi (ivmeyi) üretir. Hız sabit (a = 0) ise cisme etki eden net kuvvet 0 N'dur.",
            learningOutcome = "Sabit hızlı hareket ile ivmeli hareket arasındaki farkı ayırt ederek sabit hızda net kuvvetin sıfır olduğunu açıklar.",
            optionDiagnostics = mapOf(
                0 to OptionDiagnostic(
                    optionIndex = 0,
                    misconceptionName = "Hareket Varsa Kuvvet Vardır (Aristotelesçi Yanılgı)",
                    briefExplanation = "m ve v değerlerini çarparak (4 x 12) momentumu net kuvvet yerine koymuşsun; sabit hızda ivme sıfırdır."
                ),
                1 to OptionDiagnostic(
                    optionIndex = 1,
                    misconceptionName = "Hız-Kuvvet Özdeşleştirme",
                    briefExplanation = "Kuvvetin doğrudan hızla orantılı olduğu varsayılmış; oysa kuvvet ivmeyle orantılıdır."
                ),
                3 to OptionDiagnostic(
                    optionIndex = 3,
                    misconceptionName = "Düşey ve Yatay Kuvvet Eksenlerini Karıştırma",
                    briefExplanation = "Bloğun 40 N ağırlığı düşey eksendedir ve normal kuvvetle dengelenir; yatay net kuvvete girmez."
                )
            ),
            solutionSteps = listOf(
                "1. Cisim sürtünmesiz yatay düzlemde sabit 12 m/s hızla hareket ediyor.",
                "2. Hız vektörü değişmediği için ivme a = Δv / Δt = 0 m/s² olur.",
                "3. Newton'un 2. Yasası uygulanır: F_net = m · a = 4 · 0 = 0 N.",
                "4. Hareketin devamı için net kuvvet gerekmez; net kuvvet yalnızca hızı değiştirmek için gerekir."
            )
        ),

        // 5. Newton'un Hareket Yasaları - Etki-Tepki vs Denge Kuvvetleri
        QuestionCard(
            id = "newton_2",
            topic = TOPIC_NEWTON,
            subject = "Fizik",
            difficulty = "TYT-AYT Orta",
            question = "Yatay bir masa üzerinde hareketsiz duran bir kitaba Dünya'nın uyguladığı ağırlık kuvveti (G) ile masanın kitaba uyguladığı normal kuvvet (N) hakkında hangi ifade doğrudur?",
            options = listOf(
                "G ve N eşit büyüklükte ve zıt yönlü oldukları için Newton'un 3. Yasasına göre etki-tepki çiftidir",
                "G ve N aynı cisme (kitaba) etki ettikleri için etki-tepki çifti değil, dengeleyici kuvvetlerdir",
                "Normal kuvvet N, ağırlık G'den büyük olduğu için kitap düşmez",
                "Kitap hareketsiz olduğundan G ve N kuvvetleri sıfırdır"
            ),
            answer = 1,
            rootHint = "Etki-tepki çiftleri her zaman iki FARKLI cisme etki eder ve birbirini götürmez. G (Dünya -> kitap) ve N (masa -> kitap) aynı cisme etki ettiğinden 3. yasa çifti değil, 1. yasa dengesi kuvvetleridir.",
            learningOutcome = "Aynı cisme etki eden dengeleyici kuvvetler ile farklı cisimlere etki eden etki-tepki kuvvet çiftlerini ayırt eder.",
            optionDiagnostics = mapOf(
                0 to OptionDiagnostic(
                    optionIndex = 0,
                    misconceptionName = "Eşit ve Zıt Her Çift Etki-Tepkidir Yanılgısı",
                    briefExplanation = "Büyüklük eşitliği ve zıt yön tek başına yetmez; etki-tepki çiftleri farklı iki cisim üzerinde olmalıdır."
                ),
                2 to OptionDiagnostic(
                    optionIndex = 2,
                    misconceptionName = "Normal Kuvveti Üstün Sanma",
                    briefExplanation = "N > G olsaydı kitap yukarı doğru ivmelenirdi; durgunluk için N = G olmalıdır."
                ),
                3 to OptionDiagnostic(
                    optionIndex = 3,
                    misconceptionName = "Net Kuvvet Sıfırını Tekil Kuvvet Sıfırı Sanma",
                    briefExplanation = "Net kuvvetin sıfır olması tek tek G ve N kuvvetlerinin yok olduğu anlamına gelmez."
                )
            ),
            solutionSteps = listOf(
                "1. Ağırlık G, Dünya'nın kitaba uyguladığı yerçekimi kuvvetidir (etki edilen cisim: kitap).",
                "2. Normal kuvvet N, masanın kitaba uyguladığı temas kuvvetidir (etki edilen cisim: kitap).",
                "3. İki kuvvet de aynı cisme etki edip toplamı sıfırladığı için denge çiftidir.",
                "4. G'nin gerçek tepki çifti kitabın Dünya'ya uyguladığı çekim kuvvetidir; N'nin tepki çifti kitabın masaya uyguladığı basma kuvvetidir."
            )
        ),

        // 6. Newton'un Hareket Yasaları - Temas eden bloklarda iç kuvvet
        QuestionCard(
            id = "newton_3",
            topic = TOPIC_NEWTON,
            subject = "Fizik",
            difficulty = "AYT Orta-İleri",
            question = "Sürtünmesiz yatay düzlemde birbirine temas eden m = 2 kg (solda) ve 2m = 4 kg (sağda) kütleli iki bloktan soldakine sağa doğru F = 18 N yatay kuvvet uygulanıyor. Blokların birbirine uyguladığı temas kuvvetinin büyüklüğü kaç N'dur?",
            options = listOf(
                "18 N (uygulanan kuvvet temas eden bloğa aynen aktarılır)",
                "6 N (yalnızca küçük kütlenin payı aktarılır)",
                "12 N (sistemin ivmesi a = 3 m/s² olup sağdaki 4 kg bloğu iten kuvvet 4 x 3 = 12 N'dur)",
                "9 N (kuvvet iki blok arasında eşit paylaşılır)"
            ),
            answer = 2,
            rootHint = "Dış kuvvet F = 18 N tüm sistemi (6 kg) a = 18 / 6 = 3 m/s² ivmeyle hızlandırır. Sağdaki 4 kg bloğu iten tek yatay kuvvet temas kuvvetidir: T = 4 · 3 = 12 N. Ayrıca 3. yasa gereği iki bloğun birbirine uyguladığı temas kuvveti eşit ve 12 N'dur.",
            learningOutcome = "Birbirine temas eden cisimler sisteminde ortak ivmeyi bularak serbest cisim diyagramıyla iç temas kuvvetini hesaplar.",
            optionDiagnostics = mapOf(
                0 to OptionDiagnostic(
                    optionIndex = 0,
                    misconceptionName = "Kuvvetin Kayıpsız Aktarımı Yanılgısı",
                    briefExplanation = "Soldaki bloğun kendi ivmelenmesi için net kuvvet (2 x 3 = 6 N) harcanır; bu yüzden F'nin tamamı ikinci bloğa geçmez."
                ),
                1 to OptionDiagnostic(
                    optionIndex = 1,
                    misconceptionName = "Yanlış Blok İçin Serbest Cisim Seçimi",
                    briefExplanation = "6 N, soldaki bloğun net kuvvetidir (F - T); temas kuvveti T sağdaki 4 kg bloğa etki eden 12 N'dur."
                ),
                3 to OptionDiagnostic(
                    optionIndex = 3,
                    misconceptionName = "Kütleden Bağımsız Eşit Kuvvet Paylaşımı",
                    briefExplanation = "Kuvvet cisim sayısına göre yarı yarıya değil, kütle oranına göre dağılır."
                )
            ),
            solutionSteps = listOf(
                "1. Toplam kütle: m_toplam = 2 + 4 = 6 kg.",
                "2. Sistemin ortak ivmesi: a = F / m_toplam = 18 / 6 = 3 m/s².",
                "3. Sağdaki 4 kg kütleli bloğun serbest cisim diyagramında tek yatay kuvvet temas kuvveti T'dir.",
                "4. T = m_sağ · a = 4 · 3 = 12 N bulunur (soldaki bloğun da tepki kuvveti eşit ve 12 N'dur)."
            )
        )
    )

    val libraryEntries: List<LibraryEntry> = listOf(
        LibraryEntry(
            id = "lib_turev_1",
            topic = TOPIC_TUREV,
            subject = "Matematik",
            commonMistake = "Kapalı [a, b] aralığında sadece f'(x) = 0 köklerini hesaplayıp aralığın uç noktalarını kontrol etmemek.",
            misconceptionName = "Uç Nokta Körlüğü",
            rootHint = "Mutlak maksimum veya minimum, fonksiyonun artıp azalmaya devam ettiği sınır noktalarında oluşabilir. Aday kümesi = {kritik noktalar} U {a, b}.",
            learningOutcome = "Kapalı aralıkta sürekli fonksiyonlarda uç değer kontrolünü standart adım haline getirir.",
            quickCheck = "f(x) = 2x + 1 fonksiyonunun [0, 3] aralığında türevi hiç sıfır olmaz ama mutlak maksimumu f(3) = 7'dir."
        ),
        LibraryEntry(
            id = "lib_turev_2",
            topic = TOPIC_TUREV,
            subject = "Matematik",
            commonMistake = "Bir noktada türev yoksa o noktada ekstremum olamayacağını varsaymak.",
            misconceptionName = "Türev Yoksa Ekstremum Yoktur Yanılgısı",
            rootHint = "Sürekli bir fonksiyonda sivri uçlar (mutlak değer veya kesirli üs kırılmaları) türevsiz olsa da kritik noktadır.",
            learningOutcome = "Kritik nokta tanımını 'f'(x) = 0 veya f'(x) tanımsız' şeklinde eksiksiz uygular.",
            quickCheck = "f(x) = |x - 2| + 3 fonksiyonunun x = 2'de türevi yoktur ancak mutlak minimumu tam oradadır."
        ),
        LibraryEntry(
            id = "lib_turev_3",
            topic = TOPIC_TUREV,
            subject = "Matematik",
            commonMistake = "f'(c) = 0 bulunan her noktayı otomatik yerel maksimum veya minimum kabul etmek.",
            misconceptionName = "Sıfır Türev Otomatik Ekstremumdur Yanılgısı",
            rootHint = "Türevin işaret tablosunda (+ -> - veya - -> +) geçişi yoksa c noktası ekstremum değil yatay dönüm noktasıdır.",
            learningOutcome = "Çift katlı türev köklerinde ekstremum oluşmadığını işaret incelemesiyle doğrular.",
            quickCheck = "f(x) = x³ için f'(0) = 0 olmasına rağmen x = 0'da yerel ekstremum bulunmaz."
        ),
        LibraryEntry(
            id = "lib_newton_1",
            topic = TOPIC_NEWTON,
            subject = "Fizik",
            commonMistake = "Sabit hızla ilerleyen bir cismin hareket yönünde net bir kuvvete ihtiyaç duyduğunu düşünmek.",
            misconceptionName = "Hareket Varsa Kuvvet Vardır (Aristotelesçi Yanılgı)",
            rootHint = "Kuvvet hızı değil ivmeyi (hız değişimini) belirler. Sabit hızda Δv = 0 olduğundan F_net = 0'dır.",
            learningOutcome = "Eylemsizlik ilkesini sürtünmesiz sabit hızlı hareket senaryolarına uygular.",
            quickCheck = "Uzay boşluğunda motoru kapatılan araç sabit hızla doğrusal hareketine devam eder."
        ),
        LibraryEntry(
            id = "lib_newton_2",
            topic = TOPIC_NEWTON,
            subject = "Fizik",
            commonMistake = "Masa üstündeki kitaba etki eden ağırlık (G) ile normal kuvveti (N) etki-tepki çifti sanmak.",
            misconceptionName = "Eşit ve Zıt Her Çift Etki-Tepkidir Yanılgısı",
            rootHint = "Etki-tepki kuvvetleri her zaman farklı iki cisme etki eder (A'dan B'ye ve B'den A'ya). Aynı cisme etki edenler denge çiftidir.",
            learningOutcome = "Serbest cisim diyagramında iç denge kuvvetleri ile 3. yasa etkileşim çiftlerini ayırır.",
            quickCheck = "G ve N ikisi de kitaba etki eder; bu yüzden birbirini dengelerler ama etki-tepki çifti değildirler."
        ),
        LibraryEntry(
            id = "lib_newton_3",
            topic = TOPIC_NEWTON,
            subject = "Fizik",
            commonMistake = "Temas eden iki bloktan ilkine uygulanan F kuvvetinin ikinci bloğa eksiksiz aktarıldığını düşünmek.",
            misconceptionName = "Kuvvetin Kayıpsız Aktarımı Yanılgısı",
            rootHint = "Her blok kendi kütlesiyle orantılı net kuvvete ihtiyaç duyar. Önce ortak ivme a = F / m_toplam bulunur, sonra her blok ayrı incelenir.",
            learningOutcome = "Çok cisimli sistemlerde ortak ivme ve serbest cisim diyagramı ile temas kuvvetini çözer.",
            quickCheck = "m ve 2m kütleleri F ile itildiğinde 2m bloğuna aktarılan temas kuvveti F değil (2/3)F olur."
        )
    )

    val faqItems: List<FaqItem> = listOf(
        FaqItem(
            id = "faq_1",
            question = "Aynı yanlış cevap neden farklı kavram yanılgılarına işaret edebilir?",
            answer = "İki öğrenci aynı yanlış şıkkı tamamen farklı akıl yürütmelerle seçebilir. Örneğin bir öğrenci uç noktayı unuttuğu için, diğeri türev işaret tablosunu ters okuduğu için aynı sonuca varabilir. kökiz sadece doğru/yanlış demez; hatanın kök nedenini adlandırır."
        ),
        FaqItem(
            id = "faq_2",
            question = "kökiz Lab içindeki üç araç arasındaki fark nedir?",
            answer = "Beni İkna Et kavramsal savunmanı Sokratik sorularla test eder. Nerede Koptun adım adım çözümde tam kırılma anını yakalar. Düşünce Otopsisi ise yanlış cevabının bilişsel tetikleyicisini ve karşı örneğini çıkarır."
        ),
        FaqItem(
            id = "faq_3",
            question = "Üyelik zorunlu mu? Misafir modunda neler yapabilirim?",
            answer = "Üyelik tamamen isteğe bağlıdır. Misafir/demo modunda Akış, kökiz Lab, Eksiklerim, Sinaptik ve Kütüphane ekranlarını hemen kullanabilirsin. Üye olduğunda eksiklerin ve ilerlemen güvenli bulut hesabınla eşitlenir."
        ),
        FaqItem(
            id = "faq_4",
            question = "Yapay zekâ isteklerine adım veya kişisel verilerim gönderiliyor mu?",
            answer = "Hayır. kökiz veri minimizasyonu ilkesiyle çalışır; yapay zekâ analiz isteklerine öğrenci adı, e-posta adresi veya kullanıcı kimliği eklenmez. Ayrıca KVKK onay anahtarını istediğin zaman kapatabilirsin."
        )
    )

    val initialGuestGaps: List<MisconceptionGapDoc> = listOf(
        MisconceptionGapDoc(
            id = "demo_gap_1",
            userId = "guest",
            questionId = "turev_1",
            topic = TOPIC_TUREV,
            misconceptionName = "Uç Nokta Körlüğü",
            rootHint = "Kapalı [a, b] aralığında mutlak ekstremum aranırken f'(x) = 0 noktalarına ek olarak f(a) ve f(b) sınır değerleri mutlaka karşılaştırılmalıdır.",
            learningOutcome = "Kapalı aralıkta kritik noktalar ile uç noktaları sistematik biçimde karşılaştırır.",
            status = GapStatus.ACTIVE.key,
            source = "akis"
        ),
        MisconceptionGapDoc(
            id = "demo_gap_2",
            userId = "guest",
            questionId = "newton_1",
            topic = TOPIC_NEWTON,
            misconceptionName = "Hareket Varsa Kuvvet Vardır (Aristotelesçi Yanılgı)",
            rootHint = "Sabit hızlı hareket ivmesizdir; net kuvvet sıfırken cisim sabit hızla hareketini sürdürür.",
            learningOutcome = "Sabit hızlı harekette net kuvvetin sıfır olduğunu eylemsizlik yasasıyla açıklar.",
            status = GapStatus.REPAIRING.key,
            source = "lab"
        )
    )
}
