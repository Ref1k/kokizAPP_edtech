import React from 'react';
import {
  CheckCircle2,
  ExternalLink,
  FlaskConical,
  Layers,
  Play,
  RotateCcw,
  Sparkles,
  Volume2,
  XCircle
} from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { AiDisclaimerStrip } from '../components/KokizChrome';
import { buildYouTubeSearchUrl } from '../data/seedData';
import { kokizAudio } from '../services/audio';

const SUGGESTED_TOPICS = [
  'Türev ve Mutlak Maksimum/Minimum',
  "Newton'un Hareket Yasaları",
  'İntegral Alan Hesabı',
  'Elektrik Alan ve Potansiyel',
  'Kimyasal Denge (Le Chatelier)'
];

export const AkisPage: React.FC = () => {
  const {
    akisSubMode,
    setAkisSubMode,
    continuousAkis,
    setContinuousTopicPrompt,
    startContinuousAkis,
    selectContinuousOption,
    setContinuousReasoning,
    submitContinuousAnswer,
    requestContinuousDiagnosis,
    nextContinuousQuestion,
    finishContinuousAkis,
    resetContinuousAkis,
    quickScan,
    setQuickScanScope,
    startQuickScan,
    selectQuickScanOption,
    nextQuickScanOrFinish,
    resetQuickScan,
    hasUsedGuestTrial,
    isSignedIn,
    prefs,
    navigate
  } = useKokiz();

  const currentQ = continuousAkis.questions[continuousAkis.currentIndex];
  const akisTrialUsed = hasUsedGuestTrial('akis');
  const quickScanTrialUsed = hasUsedGuestTrial('hizli_tarama');

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
      <div className="kokiz-card" style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 12 }}>
        <div>
          <h1 className="font-display" style={{ fontSize: 24 }}>
            Akış & Hızlı Tarama
          </h1>
          <p style={{ margin: '4px 0 0', fontSize: 14, color: 'var(--ink-secondary)' }}>
            Sürekli Akış ile her yanlışın arkasındaki kavram yanılgısını teşhis et veya 10 soruluk Hızlı Tarama Denemesi çöz.
          </p>
        </div>

        <div style={{ display: 'flex', gap: 8 }}>
          <button
            type="button"
            className={`kokiz-chip ${akisSubMode === 'continuous' ? 'selected' : ''}`}
            onClick={() => setAkisSubMode('continuous')}
          >
            <Layers size={15} />
            Sürekli Akış
          </button>
          <button
            type="button"
            className={`kokiz-chip ${akisSubMode === 'quick_scan' ? 'selected' : ''}`}
            onClick={() => setAkisSubMode('quick_scan')}
          >
            <Sparkles size={15} />
            Hızlı Tarama Denemesi (10 Soru)
          </button>
        </div>
      </div>

      {akisSubMode === 'continuous' ? (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
          {!isSignedIn && (
            <div
              className="kokiz-card-muted"
              style={{
                borderColor: akisTrialUsed ? 'var(--amber)' : 'var(--cyan)',
                fontSize: 13,
                color: 'var(--ink-secondary)'
              }}
            >
              {akisTrialUsed
                ? 'Sürekli Akış misafir deneme hakkın tamamlandı. Hızlı Tarama Denemesi ayrı misafir hakkıyla denenebilir veya Google ile giriş yaparak sınırsız çözebilirsin.'
                : 'Misafir Modu: Sürekli Akış turunda 1 ücretsiz soru çözüm ve kök teşhis hakkın bulunur (Hızlı Tarama kotasından ayrıdır).'}
            </div>
          )}

          {!continuousAkis.sessionActive && !continuousAkis.sessionFinished && (
            <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
              <div>
                <h2 className="font-display" style={{ fontSize: 19 }}>
                  Konu veya Kazanım Belirle
                </h2>
                <p style={{ margin: '4px 0 0', fontSize: 13, color: 'var(--ink-tertiary)' }}>
                  Yazdığın konuya özel çeldirici-yanılgı eşleşmeli sorular üretilir. KVKK gereği ad ve soyad gönderilmez.
                </p>
              </div>

              <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
                {SUGGESTED_TOPICS.map((t) => (
                  <button
                    key={t}
                    type="button"
                    className={`kokiz-chip ${continuousAkis.topicPrompt === t ? 'selected' : ''}`}
                    onClick={() => setContinuousTopicPrompt(t)}
                  >
                    {t}
                  </button>
                ))}
              </div>

              <div style={{ display: 'flex', flexWrap: 'wrap', gap: 10 }}>
                <input
                  type="text"
                  className="kokiz-input"
                  style={{ flex: 1, minWidth: 240 }}
                  value={continuousAkis.topicPrompt}
                  onChange={(e) => setContinuousTopicPrompt(e.target.value)}
                  placeholder="Örn: Türev ekstremum noktaları, Newton eylemsizlik..."
                />
                <button
                  type="button"
                  className="kokiz-btn kokiz-btn-primary"
                  onClick={() => void startContinuousAkis(continuousAkis.topicPrompt)}
                >
                  <Play size={16} />
                  Akışı Başlat
                </button>
              </div>
              <AiDisclaimerStrip />
            </section>
          )}

          {continuousAkis.sessionActive && continuousAkis.loadingInitial && (
            <div className="kokiz-card" style={{ textAlign: 'center', padding: 32 }}>
              <div className="font-display" style={{ fontSize: 18 }}>
                Teşhis soruları hazırlanıyor...
              </div>
              <p style={{ color: 'var(--ink-tertiary)', fontSize: 13 }}>
                Seçilen konudaki tipik kavram yanılgıları çeldiricilere işleniyor.
              </p>
            </div>
          )}

          {continuousAkis.sessionActive && !continuousAkis.loadingInitial && currentQ && (
            <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
              <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 10 }}>
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
                  <span className="kokiz-tag" style={{ background: 'var(--violet-container)', color: 'var(--violet-bright)' }}>
                    {currentQ.subject} • {currentQ.topic}
                  </span>
                  <span className="kokiz-tag" style={{ background: 'var(--bg-secondary)', color: 'var(--ink-secondary)' }}>
                    Soru #{continuousAkis.currentIndex + 1} • {currentQ.difficulty}
                  </span>
                </div>
                <div style={{ display: 'flex', gap: 8 }}>
                  <button
                    type="button"
                    className="kokiz-btn kokiz-btn-outline"
                    onClick={() => kokizAudio.speakTurkish(currentQ.question, prefs.ttsEnabled)}
                  >
                    <Volume2 size={16} />
                    Soruyu Dinle
                  </button>
                  <button type="button" className="kokiz-btn kokiz-btn-outline" onClick={finishContinuousAkis}>
                    Turu Bitir
                  </button>
                </div>
              </div>

              <h2 className="font-display" style={{ fontSize: 20, lineHeight: 1.45 }}>
                {currentQ.question}
              </h2>

              <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                {currentQ.options.map((opt, idx) => {
                  const isSelected = continuousAkis.selectedOptionIndex === idx;
                  const isCorrectOpt = currentQ.answer === idx;
                  let borderColor = isSelected ? 'var(--violet)' : 'var(--surface-outline-subtle)';
                  let bgColor = isSelected ? 'var(--violet-container)' : 'var(--bg-base)';

                  if (continuousAkis.answerSubmitted) {
                    if (isCorrectOpt) {
                      borderColor = 'var(--success)';
                      bgColor = 'var(--success-container)';
                    } else if (isSelected) {
                      borderColor = 'var(--danger)';
                      bgColor = 'var(--danger-container)';
                    }
                  }

                  return (
                    <button
                      key={`${currentQ.id}_opt_${idx}`}
                      type="button"
                      disabled={continuousAkis.answerSubmitted}
                      onClick={() => selectContinuousOption(idx)}
                      style={{
                        textAlign: 'left',
                        padding: '14px 16px',
                        borderRadius: 14,
                        border: `1.5px solid ${borderColor}`,
                        background: bgColor,
                        color: 'var(--ink-primary)',
                        cursor: continuousAkis.answerSubmitted ? 'default' : 'pointer',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'space-between',
                        gap: 12,
                        fontSize: 14,
                        lineHeight: 1.45
                      }}
                    >
                      <span>
                        <strong className="font-mono" style={{ marginRight: 10 }}>
                          {String.fromCharCode(65 + idx)})
                        </strong>
                        {opt}
                      </span>
                      {continuousAkis.answerSubmitted && isCorrectOpt && (
                        <CheckCircle2 size={18} color="var(--success)" />
                      )}
                      {continuousAkis.answerSubmitted && isSelected && !isCorrectOpt && (
                        <XCircle size={18} color="var(--danger)" />
                      )}
                    </button>
                  );
                })}
              </div>

              {!continuousAkis.answerSubmitted ? (
                <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                  <textarea
                    rows={2}
                    className="kokiz-textarea"
                    value={continuousAkis.studentReasoning}
                    onChange={(e) => setContinuousReasoning(e.target.value)}
                    placeholder="İsteğe bağlı: Bu şıkkı neden düşündüğünü kısaca yaz (kökiz analiz eder)..."
                  />
                  <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
                    <button
                      type="button"
                      className="kokiz-btn kokiz-btn-primary"
                      disabled={continuousAkis.selectedOptionIndex === null}
                      onClick={submitContinuousAnswer}
                    >
                      Cevabı Kontrol Et
                    </button>
                  </div>
                </div>
              ) : (
                <div className="kokiz-card-muted" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                  {continuousAkis.selectedOptionIndex !== null &&
                    continuousAkis.selectedOptionIndex !== currentQ.answer && (
                      <div style={{ padding: 12, borderRadius: 12, background: 'var(--danger-container)' }}>
                        <div style={{ fontSize: 12, fontWeight: 700, color: 'var(--danger)' }}>
                          TEŞHİS EDİLEN KAVRAM YANILGISI
                        </div>
                        <div className="font-display" style={{ fontSize: 17, marginTop: 4 }}>
                          {currentQ.optionDiagnostics[continuousAkis.selectedOptionIndex]?.misconceptionName ||
                            `${currentQ.topic} Kavram Yanılgısı`}
                        </div>
                        <p style={{ margin: '6px 0 0', fontSize: 13, color: 'var(--ink-secondary)' }}>
                          {currentQ.optionDiagnostics[continuousAkis.selectedOptionIndex]?.briefExplanation ||
                            currentQ.rootHint}
                        </p>
                      </div>
                    )}

                  <div>
                    <div style={{ fontSize: 12, fontWeight: 700, color: 'var(--cyan-bright)' }}>KÖK İPUCU & ÇÖZÜM</div>
                    <p style={{ margin: '4px 0 8px', fontSize: 14, color: 'var(--ink-primary)' }}>{currentQ.rootHint}</p>
                    {currentQ.solutionSteps.length > 0 && (
                      <ol style={{ margin: 0, paddingLeft: 20, fontSize: 13, color: 'var(--ink-secondary)', lineHeight: 1.55 }}>
                        {currentQ.solutionSteps.map((step, i) => (
                          <li key={i}>{step}</li>
                        ))}
                      </ol>
                    )}
                  </div>

                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: 10 }}>
                    <button
                      type="button"
                      className="kokiz-btn kokiz-btn-cyan"
                      disabled={continuousAkis.aiLoading}
                      onClick={() => void requestContinuousDiagnosis()}
                    >
                      <FlaskConical size={16} />
                      {continuousAkis.aiLoading ? 'Derin Teşhis Çalışıyor...' : 'Yapay Zekâ Kök Teşhisi Al'}
                    </button>
                    <a
                      href={buildYouTubeSearchUrl(`${currentQ.topic} konu anlatımı`)}
                      target="_blank"
                      rel="noreferrer"
                      className="kokiz-btn kokiz-btn-outline"
                      style={{ textDecoration: 'none' }}
                    >
                      YouTube'da Konuyu Ara
                      <ExternalLink size={15} />
                    </a>
                    <button
                      type="button"
                      className="kokiz-btn kokiz-btn-primary"
                      onClick={() => void nextContinuousQuestion()}
                    >
                      Sonraki Soru
                    </button>
                  </div>

                  {continuousAkis.aiError && (
                    <div style={{ color: 'var(--danger)', fontSize: 13 }}>{continuousAkis.aiError}</div>
                  )}

                  {continuousAkis.aiResult && (
                    <div className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                      <span className="kokiz-tag" style={{ background: 'var(--violet-container)', color: 'var(--violet-bright)', alignSelf: 'flex-start' }}>
                        {continuousAkis.aiResult.misconceptionName}
                      </span>
                      <p style={{ margin: 0, fontSize: 13, color: 'var(--ink-secondary)' }}>
                        <strong>Bilişsel Tetikleyici:</strong> {continuousAkis.aiResult.cognitiveTrigger}
                      </p>
                      <p style={{ margin: 0, fontSize: 13, color: 'var(--ink-secondary)' }}>
                        <strong>Karşı Örnek:</strong> {continuousAkis.aiResult.counterExample}
                      </p>
                      <ul style={{ margin: 0, paddingLeft: 18, fontSize: 13, color: 'var(--ink-secondary)' }}>
                        {continuousAkis.aiResult.repairSteps.map((s, idx) => (
                          <li key={idx}>{s}</li>
                        ))}
                      </ul>
                      <div style={{ fontSize: 12, color: 'var(--ink-tertiary)' }}>{continuousAkis.aiResult.confidenceNote}</div>
                    </div>
                  )}
                  <AiDisclaimerStrip />
                </div>
              )}
            </section>
          )}

          {continuousAkis.sessionFinished && (
            <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
              <h2 className="font-display" style={{ fontSize: 22 }}>
                Akış Teşhis Özeti
              </h2>
              <p style={{ margin: 0, fontSize: 14, color: 'var(--ink-secondary)' }}>
                Çözülen soru: <strong>{continuousAkis.solvedCount}</strong> | Doğru yanıt:{' '}
                <strong>{continuousAkis.correctCount}</strong>
              </p>
              {continuousAkis.caughtMisconceptions.length > 0 && (
                <div>
                  <div style={{ fontSize: 13, fontWeight: 600, marginBottom: 6 }}>
                    Tespit Edilip Eksiklerim Listesine Eklenen Yanılgılar:
                  </div>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
                    {continuousAkis.caughtMisconceptions.map((m) => (
                      <span
                        key={m}
                        className="kokiz-tag"
                        style={{ background: 'var(--amber-container)', color: 'var(--amber-bright)' }}
                      >
                        {m}
                      </span>
                    ))}
                  </div>
                </div>
              )}
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: 10 }}>
                <button type="button" className="kokiz-btn kokiz-btn-primary" onClick={resetContinuousAkis}>
                  <RotateCcw size={16} />
                  Yeni Akış Başlat
                </button>
                <button type="button" className="kokiz-btn kokiz-btn-outline" onClick={() => navigate('eksiklerim')}>
                  Eksiklerim Defterine Git
                </button>
              </div>
            </section>
          )}
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
          {!isSignedIn && (
            <div
              className="kokiz-card-muted"
              style={{
                borderColor: quickScanTrialUsed ? 'var(--amber)' : 'var(--cyan)',
                fontSize: 13,
                color: 'var(--ink-secondary)'
              }}
            >
              {quickScanTrialUsed
                ? 'Hızlı Tarama Denemesi misafir hakkın kullanıldı. Sürekli Akış ayrı hakkıyla devam edebilir veya Google ile oturum açabilirsin.'
                : 'Misafir Modu: 10 soruluk tam Hızlı Tarama Denemesi başlatmak için ayrı 1 ücretsiz misafir hakkın var.'}
            </div>
          )}

          {!quickScan.active && !quickScan.report && (
            <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
              <h2 className="font-display" style={{ fontSize: 20 }}>
                10 Soruluk Hızlı Tarama Denemesi
              </h2>
              <p style={{ margin: 0, fontSize: 14, color: 'var(--ink-secondary)' }}>
                Belirlediğin ders veya konu kapsamından 10 soruluk deneme üretilir. Bitirdiğinde yanlışlarından doğan eksik
                konular otomatik olarak Eksiklerim listene eklenir.
              </p>
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: 10 }}>
                <input
                  type="text"
                  className="kokiz-input"
                  style={{ flex: 1, minWidth: 240 }}
                  value={quickScan.scopePrompt}
                  onChange={(e) => setQuickScanScope(e.target.value)}
                  placeholder="Örn: TYT Matematik ve Fizik Karma, Limit-Türev..."
                />
                <button
                  type="button"
                  className="kokiz-btn kokiz-btn-cyan"
                  onClick={() => void startQuickScan(quickScan.scopePrompt)}
                >
                  <Sparkles size={16} />
                  10 Soruluk Tarama Başlat
                </button>
              </div>
              <AiDisclaimerStrip />
            </section>
          )}

          {quickScan.active && quickScan.loading && (
            <div className="kokiz-card" style={{ textAlign: 'center', padding: 32 }}>
              <div className="font-display" style={{ fontSize: 18 }}>
                10 soruluk tarama paketi hazırlanıyor...
              </div>
            </div>
          )}

          {quickScan.active && !quickScan.loading && quickScan.questions[quickScan.currentIndex] && (
            <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
              {(() => {
                const q = quickScan.questions[quickScan.currentIndex];
                const chosen = quickScan.selectedAnswers[quickScan.currentIndex];
                return (
                  <>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10 }}>
                      <span className="kokiz-tag" style={{ background: 'var(--cyan-container)', color: 'var(--cyan-bright)' }}>
                        Soru {quickScan.currentIndex + 1} / {quickScan.questions.length} • {q.topic}
                      </span>
                      <span className="font-mono" style={{ fontSize: 13, color: 'var(--ink-tertiary)' }}>
                        {q.subject}
                      </span>
                    </div>
                    <h2 className="font-display" style={{ fontSize: 19, lineHeight: 1.45 }}>
                      {q.question}
                    </h2>
                    <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                      {q.options.map((opt, idx) => (
                        <button
                          key={idx}
                          type="button"
                          onClick={() => selectQuickScanOption(idx)}
                          style={{
                            textAlign: 'left',
                            padding: '13px 16px',
                            borderRadius: 12,
                            border: `1.5px solid ${chosen === idx ? 'var(--cyan)' : 'var(--surface-outline-subtle)'}`,
                            background: chosen === idx ? 'var(--cyan-container)' : 'var(--bg-base)',
                            color: 'var(--ink-primary)',
                            cursor: 'pointer',
                            fontSize: 14
                          }}
                        >
                          <strong className="font-mono" style={{ marginRight: 10 }}>
                            {String.fromCharCode(65 + idx)})
                          </strong>
                          {opt}
                        </button>
                      ))}
                    </div>
                    <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
                      <button type="button" className="kokiz-btn kokiz-btn-primary" onClick={nextQuickScanOrFinish}>
                        {quickScan.currentIndex < quickScan.questions.length - 1 ? 'Sonraki Soru' : 'Taramayı Bitir ve Raporla'}
                      </button>
                    </div>
                  </>
                );
              })()}
            </section>
          )}

          {quickScan.report && (
            <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
              <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 12 }}>
                <div>
                  <span className="kokiz-tag" style={{ background: 'var(--success-container)', color: 'var(--success)' }}>
                    Hızlı Tarama Raporu
                  </span>
                  <h2 className="font-display" style={{ fontSize: 22, marginTop: 8 }}>
                    {quickScan.report.correctCount} / {quickScan.report.questions.length} Doğru
                  </h2>
                </div>
                <button type="button" className="kokiz-btn kokiz-btn-outline" onClick={resetQuickScan}>
                  <RotateCcw size={16} />
                  Yeni Tarama
                </button>
              </div>
              <p style={{ margin: 0, fontSize: 14, color: 'var(--ink-secondary)' }}>{quickScan.report.overallSummary}</p>

              {quickScan.report.deficiencies.length > 0 && (
                <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                  <h3 className="font-display" style={{ fontSize: 17 }}>
                    Tespit Edilen Eksik Noktalar
                  </h3>
                  {quickScan.report.deficiencies.map((def, idx) => (
                    <div key={`${def.questionId}_${idx}`} className="kokiz-card-muted" style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
                      <div style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'space-between', gap: 8 }}>
                        <strong>{def.misconceptionName}</strong>
                        <span className="kokiz-tag" style={{ background: 'var(--amber-container)', color: 'var(--amber-bright)' }}>
                          {def.subject} • {def.topic}
                        </span>
                      </div>
                      <div style={{ fontSize: 13, color: 'var(--ink-secondary)' }}>{def.rootHint}</div>
                      <div style={{ display: 'flex', flexWrap: 'wrap', gap: 12, fontSize: 12, color: 'var(--ink-tertiary)' }}>
                        <span>Seçilen: {def.selectedOptionText}</span>
                        <span>Doğru: {def.correctOptionText}</span>
                      </div>
                    </div>
                  ))}
                </div>
              )}
              <AiDisclaimerStrip />
            </section>
          )}
        </div>
      )}
    </div>
  );
};
