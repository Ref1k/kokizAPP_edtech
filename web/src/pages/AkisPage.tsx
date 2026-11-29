import React, { useMemo } from 'react';
import {
  Activity,
  ArrowRight,
  CheckCircle2,
  ExternalLink,
  Flag,
  FlaskConical,
  Info,
  Lightbulb,
  Play,
  RotateCcw,
  Sparkles,
  Youtube
} from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { AccentTag, AiDisclaimerStrip, KokizWordmarkImg } from '../components/KokizChrome';
import { GuestTrialInlineBanner } from '../components/LegalSecurity';
import { buildYouTubeSearchUrl, TOPIC_NEWTON, TOPIC_TUREV } from '../data/seedData';
import { AkisSubMode } from '../types/kokiz';

const OPTION_LETTERS = ['A', 'B', 'C', 'D'];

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
    openQuestionInLab,
    subjects,
    hasUsedGuestTrial,
    openAuthSheet,
    navigate,
    showBanner
  } = useKokiz();

  const suggestedTopics = useMemo(() => {
    const fromSubjects = subjects.map((s) => s.name);
    const merged = [
      ...fromSubjects,
      TOPIC_TUREV,
      TOPIC_NEWTON,
      'Kimyasal Denge',
      'Elektrik Akımı',
      'Paragrafta Anlam'
    ];
    const seen = new Set<string>();
    return merged
      .filter((t) => {
        const k = t.toLowerCase();
        if (seen.has(k)) return false;
        seen.add(k);
        return true;
      })
      .slice(0, 8);
  }, [subjects]);

  const quickScopeChips = useMemo(() => {
    const fromSubjects = subjects.map((s) => s.name);
    const merged = [
      ...fromSubjects,
      'TYT Matematik',
      'AYT Fizik',
      'Kimyasal Denge',
      'İngilizce Dil Bilgisi'
    ];
    const seen = new Set<string>();
    return merged
      .filter((t) => {
        const k = t.toLowerCase();
        if (seen.has(k)) return false;
        seen.add(k);
        return true;
      })
      .slice(0, 7);
  }, [subjects]);

  const subModes: { key: AkisSubMode; label: string; icon: React.ReactNode }[] = [
    { key: 'continuous', label: 'Sürekli Akış', icon: <Activity size={17} /> },
    { key: 'quick_scan', label: 'Hızlı Tarama Denemesi', icon: <CheckCircle2 size={17} /> }
  ];

  const currentQuestion = continuousAkis.questions[continuousAkis.currentIndex] ?? null;
  const quickCurrent = quickScan.questions[quickScan.currentIndex] ?? null;
  const continuousAccuracy =
    continuousAkis.solvedCount > 0
      ? Math.round((continuousAkis.correctCount * 100) / continuousAkis.solvedCount)
      : 0;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
      <div className="kokiz-header-split">
        <div>
          <div className="kokiz-eyebrow" style={{ color: 'var(--cyan-bright)' }}>
            Doğrudan Akış • Kavramsal Çözüm
          </div>
          <h1
            className="font-headline"
            style={{ fontSize: 26, lineHeight: '32px', fontWeight: 700, marginTop: 4, color: 'var(--ink-primary)' }}
          >
            Akış
          </h1>
        </div>
        <p style={{ fontSize: 13.5, lineHeight: '20px', color: 'var(--ink-secondary)' }}>
          İster Bitir diyene kadar kesintisiz soru çöz, ister 10 soruluk Hızlı Tarama Denemesiyle zayıf noktalarını çıkar.
        </p>
      </div>

      {/* Mode Switcher */}
      <div className="kokiz-segmented">
        {subModes.map((m) => {
          const active = akisSubMode === m.key;
          return (
            <button
              key={m.key}
              type="button"
              onClick={() => setAkisSubMode(m.key)}
              className={`kokiz-segmented-btn ${active ? 'active' : ''}`}
              data-testid={`akis_mode_${m.key}`}
            >
              <span style={{ color: active ? 'var(--violet-bright)' : 'var(--ink-tertiary)', display: 'flex' }}>
                {m.icon}
              </span>
              <span style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{m.label}</span>
            </button>
          );
        })}
      </div>

      {/* CONTINUOUS AKIS MODE */}
      {akisSubMode === 'continuous' && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
          {!continuousAkis.sessionActive && !continuousAkis.sessionFinished && (
            <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--violet-bright)' }}>
                NEREDEN SORU ÇÖZMEK İSTERSİN?
              </div>
              <p style={{ fontSize: 14, lineHeight: '21px', color: 'var(--ink-secondary)' }}>
                Çalışmak istediğin konuyu veya dersi seç ya da aşağıya yaz. Bitir diyene kadar art arda yeni sorular gelir.
              </p>

              <div className="kokiz-chip-scroll">
                {suggestedTopics.map((topic) => {
                  const selected = continuousAkis.topicPrompt.toLowerCase() === topic.toLowerCase();
                  return (
                    <button
                      key={topic}
                      type="button"
                      className={`kokiz-chip ${selected ? 'selected' : ''}`}
                      onClick={() => setContinuousTopicPrompt(topic)}
                    >
                      {topic}
                    </button>
                  );
                })}
              </div>

              <div>
                <label
                  htmlFor="akis_continuous_topic_input"
                  style={{ display: 'block', fontSize: 12, fontWeight: 600, color: 'var(--ink-tertiary)', marginBottom: 6 }}
                >
                  Konu veya Ders Adı
                </label>
                <input
                  id="akis_continuous_topic_input"
                  className="kokiz-input"
                  value={continuousAkis.topicPrompt}
                  onChange={(e) => setContinuousTopicPrompt(e.target.value)}
                  placeholder="Örn: Türev ekstremum, Newton yasaları, Olasılık, Optikler..."
                  data-testid="akis_continuous_topic_input"
                />
              </div>

              <button
                type="button"
                className="kokiz-btn kokiz-btn-primary kokiz-btn-lg"
                style={{ width: '100%', marginTop: 4 }}
                onClick={() => void startContinuousAkis(continuousAkis.topicPrompt)}
                data-testid="akis_continuous_start_button"
              >
                <Play size={19} />
                <span>Sürekli Çözüme Başla</span>
              </button>

              {hasUsedGuestTrial('akis') && (
                <GuestTrialInlineBanner
                  featureName="Sürekli Akış"
                  onSignUpClick={() => openAuthSheet('register')}
                />
              )}
            </section>
          )}

          {continuousAkis.sessionFinished && (
            <section
              className="kokiz-card"
              style={{ borderColor: 'color-mix(in srgb, var(--cyan) 55%, transparent)', display: 'flex', flexDirection: 'column', gap: 14 }}
            >
              <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--cyan-bright)' }}>
                SÜREKLİ AKIŞ ÖZETİ
              </div>
              <div>
                <h2 className="font-headline" style={{ fontSize: 22, fontWeight: 700, color: 'var(--ink-primary)' }}>
                  Oturum Tamamlandı
                </h2>
                <p style={{ fontSize: 14, color: 'var(--ink-secondary)', marginTop: 4 }}>
                  Konu: {continuousAkis.topicPrompt}
                </p>
              </div>

              <div className="kokiz-grid-3">
                <SummaryStatBox label="Çözülen" value={`${continuousAkis.solvedCount}`} accent="var(--violet-bright)" />
                <SummaryStatBox label="Doğru" value={`${continuousAkis.correctCount}`} accent="var(--success)" />
                <SummaryStatBox label="İsabet" value={`%${continuousAccuracy}`} accent="var(--cyan-bright)" />
              </div>

              {continuousAkis.caughtMisconceptions.length > 0 && (
                <div
                  className="kokiz-surface-inner"
                  style={{ borderColor: 'color-mix(in srgb, var(--amber) 45%, transparent)' }}
                >
                  <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--amber-bright)' }}>
                    EKSİKLERİM'E KAYDEDİLEN YANILGILAR
                  </div>
                  <div style={{ marginTop: 6, display: 'flex', flexDirection: 'column', gap: 4 }}>
                    {continuousAkis.caughtMisconceptions.map((name) => (
                      <div key={name} style={{ fontSize: 12.5, color: 'var(--ink-primary)' }}>
                        - {name}
                      </div>
                    ))}
                  </div>
                </div>
              )}

              <div className="kokiz-grid-2">
                <button
                  type="button"
                  className="kokiz-btn kokiz-btn-outline"
                  onClick={() => navigate('eksiklerim')}
                >
                  Eksiklerim'e Git
                </button>
                <button
                  type="button"
                  className="kokiz-btn kokiz-btn-primary"
                  onClick={resetContinuousAkis}
                >
                  <RotateCcw size={17} />
                  <span>Yeni Konu Seç</span>
                </button>
              </div>
            </section>
          )}

          {continuousAkis.sessionActive && (
            <>
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 10 }}>
                <div style={{ minWidth: 0, flex: 1 }}>
                  <div
                    className="font-headline"
                    style={{
                      fontSize: 11.5,
                      fontWeight: 700,
                      color: 'var(--cyan-bright)',
                      overflow: 'hidden',
                      textOverflow: 'ellipsis',
                      whiteSpace: 'nowrap'
                    }}
                  >
                    {continuousAkis.topicPrompt.toUpperCase()}
                  </div>
                  <div style={{ fontSize: 12, color: 'var(--ink-tertiary)', marginTop: 2 }}>
                    Soru #{continuousAkis.currentIndex + 1} • Çözülen: {continuousAkis.solvedCount} • Doğru:{' '}
                    {continuousAkis.correctCount}
                  </div>
                </div>

                <button
                  type="button"
                  className="kokiz-btn kokiz-btn-outline"
                  style={{
                    borderColor: 'color-mix(in srgb, var(--danger) 60%, transparent)',
                    color: 'var(--danger)'
                  }}
                  onClick={finishContinuousAkis}
                  data-testid="akis_finish_button"
                >
                  <Flag size={16} />
                  <span>Bitir</span>
                </button>
              </div>

              {continuousAkis.loadingInitial ? (
                <div className="kokiz-card" style={{ textAlign: 'center', padding: '32px 20px' }}>
                  <span className="kokiz-spinner" style={{ color: 'var(--violet-bright)' }} />
                  <p style={{ fontSize: 14, color: 'var(--ink-primary)', marginTop: 12 }}>
                    Gemini '{continuousAkis.topicPrompt}' konusunda sürekli soru akışını hazırlıyor...
                  </p>
                </div>
              ) : currentQuestion ? (
                <>
                  <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
                    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 8, flexWrap: 'wrap' }}>
                      <AccentTag
                        text={currentQuestion.subject.toUpperCase()}
                        accentColor="var(--violet-bright)"
                        containerColor="var(--violet-container)"
                      />
                      <AccentTag
                        text={currentQuestion.difficulty}
                        accentColor="var(--cyan-bright)"
                        containerColor="var(--cyan-container)"
                      />
                    </div>

                    <div style={{ fontSize: 12.5, fontWeight: 600, color: 'var(--ink-tertiary)' }}>
                      {currentQuestion.topic}
                    </div>

                    <h2
                      className="font-headline"
                      style={{ fontSize: 19, lineHeight: '27px', fontWeight: 700, color: 'var(--ink-primary)' }}
                    >
                      {currentQuestion.question}
                    </h2>

                    <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                      {currentQuestion.options.map((optText, idx) => {
                        const isSelected = continuousAkis.selectedOptionIndex === idx;
                        const isCorrectOpt = idx === currentQuestion.answer;
                        const border = continuousAkis.answerSubmitted
                          ? isCorrectOpt
                            ? 'var(--success)'
                            : isSelected
                              ? 'var(--danger)'
                              : 'var(--surface-outline)'
                          : isSelected
                            ? 'var(--violet)'
                            : 'var(--surface-outline)';
                        const bg = continuousAkis.answerSubmitted
                          ? isCorrectOpt
                            ? 'color-mix(in srgb, var(--success-container) 70%, transparent)'
                            : isSelected
                              ? 'color-mix(in srgb, var(--danger-container) 70%, transparent)'
                              : 'var(--bg-secondary)'
                          : isSelected
                            ? 'color-mix(in srgb, var(--violet-container) 75%, transparent)'
                            : 'var(--bg-secondary)';

                        return (
                          <button
                            key={idx}
                            type="button"
                            disabled={continuousAkis.answerSubmitted}
                            onClick={() => selectContinuousOption(idx)}
                            data-testid={`akis_option_${idx}`}
                            style={{
                              width: '100%',
                              display: 'flex',
                              alignItems: 'flex-start',
                              gap: 12,
                              padding: '13px 14px',
                              borderRadius: 14,
                              border: `1.2px solid ${border}`,
                              background: bg,
                              color: 'var(--ink-primary)',
                              textAlign: 'left',
                              cursor: continuousAkis.answerSubmitted ? 'default' : 'pointer',
                              fontSize: 14,
                              lineHeight: '20px'
                            }}
                          >
                            <span
                              className="font-headline"
                              style={{
                                width: 28,
                                height: 28,
                                borderRadius: '50%',
                                background:
                                  isSelected || (continuousAkis.answerSubmitted && isCorrectOpt)
                                    ? `color-mix(in srgb, ${border} 24%, transparent)`
                                    : 'var(--surface-card)',
                                color:
                                  isSelected || (continuousAkis.answerSubmitted && isCorrectOpt)
                                    ? 'var(--ink-primary)'
                                    : 'var(--ink-tertiary)',
                                fontSize: 12,
                                fontWeight: 700,
                                display: 'inline-flex',
                                alignItems: 'center',
                                justifyContent: 'center',
                                flexShrink: 0
                              }}
                            >
                              {OPTION_LETTERS[idx] ?? String(idx + 1)}
                            </span>
                            <span style={{ flex: 1, paddingTop: 3 }}>{optText}</span>
                          </button>
                        );
                      })}
                    </div>

                    {!continuousAkis.answerSubmitted && (
                      <button
                        type="button"
                        disabled={continuousAkis.selectedOptionIndex === null}
                        onClick={submitContinuousAnswer}
                        className="kokiz-btn kokiz-btn-primary kokiz-btn-lg"
                        style={{ width: '100%' }}
                        data-testid="akis_submit_button"
                      >
                        Yanıtı Kontrol Et
                      </button>
                    )}
                  </section>

                  {continuousAkis.answerSubmitted && (() => {
                    const selected = continuousAkis.selectedOptionIndex ?? -1;
                    const isCorrect = selected === currentQuestion.answer;
                    const diagnostic = currentQuestion.optionDiagnostics[selected];

                    return (
                      <section
                        className="kokiz-card"
                        style={{
                          borderColor: isCorrect
                            ? 'color-mix(in srgb, var(--success) 60%, transparent)'
                            : 'color-mix(in srgb, var(--amber) 60%, transparent)',
                          display: 'flex',
                          flexDirection: 'column',
                          gap: 14
                        }}
                      >
                        <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                          {isCorrect ? (
                            <CheckCircle2 size={24} style={{ color: 'var(--success)', flexShrink: 0 }} />
                          ) : (
                            <Info size={24} style={{ color: 'var(--amber-bright)', flexShrink: 0 }} />
                          )}
                          <div>
                            <div
                              className="font-headline"
                              style={{
                                fontSize: 16,
                                fontWeight: 700,
                                color: isCorrect ? 'var(--success)' : 'var(--amber-bright)'
                              }}
                            >
                              {isCorrect
                                ? 'Doğru Kavramsal Karar'
                                : `Kök Yanılgı Teşhisi: ${diagnostic?.misconceptionName ?? 'Kavram Yanılgısı'}`}
                            </div>
                            {!isCorrect && (
                              <div style={{ fontSize: 12, color: 'var(--ink-tertiary)', marginTop: 2 }}>
                                Bu teşhis Eksiklerim haritana eklendi.
                              </div>
                            )}
                          </div>
                        </div>

                        {!isCorrect && diagnostic && (
                          <p style={{ fontSize: 14, lineHeight: '21px', color: 'var(--ink-primary)' }}>
                            {diagnostic.briefExplanation}
                          </p>
                        )}

                        <hr className="kokiz-divider" />

                        <div style={{ display: 'flex', alignItems: 'flex-start', gap: 8 }}>
                          <Lightbulb size={18} style={{ color: 'var(--cyan-bright)', flexShrink: 0, marginTop: 2 }} />
                          <div>
                            <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--cyan-bright)' }}>
                              KÖK İPUCU
                            </div>
                            <p style={{ fontSize: 14, lineHeight: '21px', color: 'var(--ink-secondary)', marginTop: 4 }}>
                              {currentQuestion.rootHint}
                            </p>
                          </div>
                        </div>

                        <div className="kokiz-surface-inner">
                          <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--violet-bright)' }}>
                            HEDEF KAZANIM
                          </div>
                          <p style={{ fontSize: 12.5, lineHeight: '19px', color: 'var(--ink-secondary)', marginTop: 4 }}>
                            {currentQuestion.learningOutcome}
                          </p>
                        </div>

                        {currentQuestion.solutionSteps.length > 0 && (
                          <div className="kokiz-surface-inner">
                            <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--cyan-bright)' }}>
                              ÇÖZÜM ADIMLARI
                            </div>
                            <div style={{ marginTop: 6, display: 'flex', flexDirection: 'column', gap: 4 }}>
                              {currentQuestion.solutionSteps.map((step, stepIdx) => (
                                <div key={stepIdx} style={{ fontSize: 12.5, lineHeight: '19px', color: 'var(--ink-secondary)' }}>
                                  {step}
                                </div>
                              ))}
                            </div>
                          </div>
                        )}

                        {!isCorrect && (
                          <>
                            <hr className="kokiz-divider" />
                            <div>
                              <div style={{ fontSize: 14, fontWeight: 600, color: 'var(--ink-primary)', marginBottom: 8 }}>
                                Neden bu şıkkı seçtin? (İsteğe bağlı, anonim analiz)
                              </div>
                              <textarea
                                className="kokiz-textarea"
                                rows={3}
                                value={continuousAkis.studentReasoning}
                                onChange={(e) => setContinuousReasoning(e.target.value)}
                                placeholder="Kısa açıklamanı yaz; AI neden bu yanılgıya düştüğünü açsın."
                                data-testid="akis_reasoning_input"
                              />
                              <button
                                type="button"
                                disabled={continuousAkis.aiLoading}
                                onClick={() => void requestContinuousDiagnosis()}
                                className="kokiz-btn kokiz-btn-cyan"
                                style={{ width: '100%', marginTop: 10 }}
                                data-testid="akis_ai_diagnose_button"
                              >
                                {continuousAkis.aiLoading ? (
                                  <>
                                    <span className="kokiz-spinner" />
                                    <span>Kök yanılgı analiz ediliyor...</span>
                                  </>
                                ) : (
                                  <>
                                    <Sparkles size={17} />
                                    <span>Kök Yanılgıyı Derin Analiz Et</span>
                                  </>
                                )}
                              </button>

                              {continuousAkis.aiError && (
                                <div
                                  style={{
                                    marginTop: 10,
                                    padding: 12,
                                    borderRadius: 12,
                                    background: 'var(--danger-container)',
                                    border: '1px solid color-mix(in srgb, var(--danger) 50%, transparent)',
                                    fontSize: 12.5,
                                    color: 'var(--ink-primary)'
                                  }}
                                >
                                  {continuousAkis.aiError}
                                </div>
                              )}

                              {continuousAkis.aiResult && (
                                <div
                                  className="kokiz-surface-inner"
                                  style={{
                                    marginTop: 12,
                                    borderColor: 'color-mix(in srgb, var(--cyan) 45%, transparent)',
                                    display: 'flex',
                                    flexDirection: 'column',
                                    gap: 10
                                  }}
                                >
                                  <div>
                                    <AccentTag
                                      text={continuousAkis.aiResult.misconceptionName}
                                      accentColor="var(--cyan-bright)"
                                      containerColor="var(--cyan-container)"
                                    />
                                  </div>
                                  <p style={{ fontSize: 14, color: 'var(--ink-primary)' }}>
                                    {continuousAkis.aiResult.cognitiveTrigger}
                                  </p>
                                  <div>
                                    <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--amber-bright)' }}>
                                      KARŞI ÖRNEK
                                    </div>
                                    <p style={{ fontSize: 13, color: 'var(--ink-secondary)', marginTop: 3 }}>
                                      {continuousAkis.aiResult.counterExample}
                                    </p>
                                  </div>
                                  <div>
                                    <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--violet-bright)' }}>
                                      ONARIM ADIMLARI
                                    </div>
                                    <div style={{ marginTop: 4, display: 'flex', flexDirection: 'column', gap: 3 }}>
                                      {continuousAkis.aiResult.repairSteps.map((step, stepIdx) => (
                                        <div key={stepIdx} style={{ fontSize: 13, color: 'var(--ink-secondary)' }}>
                                          {stepIdx + 1}. {step}
                                        </div>
                                      ))}
                                    </div>
                                  </div>
                                  <AiDisclaimerStrip />
                                </div>
                              )}
                            </div>
                          </>
                        )}

                        <div className="kokiz-grid-2">
                          <button
                            type="button"
                            className="kokiz-btn kokiz-btn-outline"
                            onClick={() => openQuestionInLab(currentQuestion)}
                            data-testid="akis_open_lab_button"
                          >
                            <FlaskConical size={17} style={{ color: 'var(--cyan-bright)' }} />
                            <KokizWordmarkImg height={15} />
                            <span>Lab</span>
                          </button>
                          <button
                            type="button"
                            className="kokiz-btn kokiz-btn-primary"
                            onClick={() => void nextContinuousQuestion()}
                            data-testid="akis_next_button"
                          >
                            <span>Sonraki Soru</span>
                            <ArrowRight size={17} />
                          </button>
                        </div>

                        {hasUsedGuestTrial('akis') && (
                          <GuestTrialInlineBanner
                            featureName="Akış"
                            onSignUpClick={() => openAuthSheet('register')}
                          />
                        )}
                      </section>
                    );
                  })()}
                </>
              ) : null}
            </>
          )}
        </div>
      )}

      {/* QUICK SCAN MODE (HIZLI TARAMA DENEMESI) */}
      {akisSubMode === 'quick_scan' && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
          {quickScan.report ? (
            <section
              className="kokiz-card"
              style={{ borderColor: 'color-mix(in srgb, var(--cyan) 55%, transparent)', display: 'flex', flexDirection: 'column', gap: 12 }}
              data-testid="quick_scan_report_card"
            >
              <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--cyan-bright)' }}>
                HIZLI TARAMA DENEMESİ RAPORU
              </div>

              <div>
                <h2 className="font-headline" style={{ fontSize: 24, fontWeight: 700, color: 'var(--ink-primary)' }}>
                  {quickScan.report.correctCount} / {quickScan.report.questions.length} Doğru
                </h2>
                <div style={{ fontSize: 13, fontWeight: 600, color: 'var(--violet-bright)', marginTop: 4 }}>
                  Kapsam: {quickScan.report.scopePrompt}
                </div>
                <p style={{ fontSize: 14, lineHeight: '21px', color: 'var(--ink-secondary)', marginTop: 8 }}>
                  {quickScan.report.overallSummary}
                </p>
              </div>

              {quickScan.report.deficiencies.length > 0 && (
                <>
                  <div
                    style={{
                      padding: 12,
                      borderRadius: 12,
                      background: 'var(--amber-container)',
                      border: '1px solid color-mix(in srgb, var(--amber) 45%, transparent)',
                      fontSize: 12.5,
                      lineHeight: '18px',
                      color: 'var(--ink-primary)'
                    }}
                  >
                    Tespit edilen {quickScan.report.deficiencies.length} eksik konu otomatik olarak Eksiklerim listene
                    eklendi. Aşağıdaki YouTube kartlarından doğrudan konu anlatımı açabilirsin.
                  </div>

                  <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--amber-bright)' }}>
                    EKSİK KONULAR VE YOUTUBE KONU ANLATIMLARI
                  </div>

                  <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                    {quickScan.report.deficiencies.map((def, idx) => {
                      const ytUrl = buildYouTubeSearchUrl(
                        `${def.subject} ${def.topic} ${def.misconceptionName} konu anlatımı`
                      );
                      return (
                        <div
                          key={`${def.questionId}_${idx}`}
                          className="kokiz-surface-inner"
                          style={{ borderColor: 'var(--surface-outline)', display: 'flex', flexDirection: 'column', gap: 6 }}
                        >
                          <div>
                            <AccentTag
                              text={`${def.subject} • ${def.topic}`}
                              accentColor="var(--violet-bright)"
                              containerColor="var(--violet-container)"
                            />
                          </div>
                          <div style={{ fontSize: 14.5, fontWeight: 700, color: 'var(--ink-primary)' }}>
                            {def.misconceptionName}
                          </div>
                          <div style={{ fontSize: 12, color: 'var(--ink-tertiary)' }}>
                            Seçimin: {def.selectedOptionText} | Doğru: {def.correctOptionText}
                          </div>
                          <p style={{ fontSize: 13, lineHeight: '19px', color: 'var(--ink-secondary)' }}>
                            {def.rootHint}
                          </p>
                          <a
                            href={ytUrl}
                            target="_blank"
                            rel="noreferrer"
                            onClick={() => showBanner(`${def.topic} için YouTube konu anlatımı yeni sekmede açıldı.`)}
                            data-testid={`quick_scan_youtube_${idx}`}
                            style={{
                              marginTop: 4,
                              display: 'flex',
                              alignItems: 'center',
                              justifyContent: 'space-between',
                              gap: 12,
                              padding: '10px 12px',
                              borderRadius: 12,
                              background: 'var(--surface-card)',
                              border: '1px solid color-mix(in srgb, var(--danger) 40%, transparent)',
                              color: 'var(--ink-primary)',
                              textDecoration: 'none'
                            }}
                          >
                            <div style={{ display: 'flex', alignItems: 'center', gap: 10, minWidth: 0 }}>
                              <Youtube size={20} style={{ color: 'var(--danger)', flexShrink: 0 }} />
                              <div style={{ minWidth: 0 }}>
                                <div style={{ fontSize: 13, fontWeight: 600 }}>{def.topic} — Konu Anlatımı</div>
                                <div style={{ fontSize: 11.5, color: 'var(--ink-tertiary)' }}>
                                  {def.misconceptionName} için en popüler YouTube anlatımlarını aç.
                                </div>
                              </div>
                            </div>
                            <ExternalLink size={16} style={{ color: 'var(--ink-tertiary)', flexShrink: 0 }} />
                          </a>
                        </div>
                      );
                    })}
                  </div>
                </>
              )}

              <AiDisclaimerStrip />

              <div className="kokiz-grid-2">
                <button
                  type="button"
                  className="kokiz-btn kokiz-btn-outline"
                  onClick={() => navigate('eksiklerim')}
                  data-testid="quick_scan_go_eksiklerim_button"
                >
                  Eksiklerim'e Git
                </button>
                <button
                  type="button"
                  className="kokiz-btn kokiz-btn-primary"
                  onClick={resetQuickScan}
                  data-testid="quick_scan_reset_button"
                >
                  <RotateCcw size={17} />
                  <span>Yeni Tarama</span>
                </button>
              </div>
            </section>
          ) : quickScan.active ? (
            quickScan.loading ? (
              <div className="kokiz-card" style={{ textAlign: 'center', padding: '32px 20px' }}>
                <span className="kokiz-spinner" style={{ color: 'var(--cyan-bright)' }} />
                <p style={{ fontSize: 14.5, color: 'var(--ink-primary)', marginTop: 12 }}>
                  10 soruluk Hızlı Tarama Denemesi hazırlanıyor...
                </p>
                <div style={{ fontSize: 13, fontWeight: 600, color: 'var(--violet-bright)', marginTop: 4 }}>
                  {quickScan.scopePrompt}
                </div>
              </div>
            ) : quickCurrent ? (
              <>
                <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                  <span className="font-headline" style={{ fontSize: 12.5, fontWeight: 700, color: 'var(--cyan-bright)' }}>
                    SORU {quickScan.currentIndex + 1} / {quickScan.questions.length}
                  </span>
                  <button type="button" className="kokiz-btn kokiz-btn-ghost" onClick={resetQuickScan}>
                    Taramayı İptal Et
                  </button>
                </div>

                <div
                  style={{
                    width: '100%',
                    height: 6,
                    borderRadius: 3,
                    background: 'var(--surface-highlight)',
                    overflow: 'hidden'
                  }}
                >
                  <div
                    style={{
                      height: '100%',
                      width: `${((quickScan.currentIndex + 1) / Math.max(1, quickScan.questions.length)) * 100}%`,
                      background: 'var(--cyan-bright)',
                      transition: 'width 200ms ease'
                    }}
                  />
                </div>

                <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 8 }}>
                    <AccentTag
                      text={quickCurrent.subject.toUpperCase()}
                      accentColor="var(--violet-bright)"
                      containerColor="var(--violet-container)"
                    />
                    <span style={{ fontSize: 12, color: 'var(--ink-tertiary)' }}>{quickCurrent.topic}</span>
                  </div>

                  <h2
                    className="font-headline"
                    style={{ fontSize: 19, lineHeight: '27px', fontWeight: 700, color: 'var(--ink-primary)' }}
                  >
                    {quickCurrent.question}
                  </h2>

                  <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                    {quickCurrent.options.map((opt, idx) => {
                      const chosen = quickScan.selectedAnswers[quickScan.currentIndex] === idx;
                      return (
                        <button
                          key={idx}
                          type="button"
                          onClick={() => selectQuickScanOption(idx)}
                          data-testid={`quick_scan_option_${idx}`}
                          style={{
                            width: '100%',
                            display: 'flex',
                            alignItems: 'flex-start',
                            gap: 12,
                            padding: '13px 14px',
                            borderRadius: 14,
                            border: `1.2px solid ${chosen ? 'var(--violet)' : 'var(--surface-outline)'}`,
                            background: chosen
                              ? 'color-mix(in srgb, var(--violet-container) 72%, transparent)'
                              : 'var(--bg-secondary)',
                            color: 'var(--ink-primary)',
                            textAlign: 'left',
                            cursor: 'pointer',
                            fontSize: 14,
                            lineHeight: '20px'
                          }}
                        >
                          <span
                            className="font-headline"
                            style={{
                              width: 28,
                              height: 28,
                              borderRadius: '50%',
                              background: chosen ? 'var(--violet)' : 'var(--surface-card)',
                              color: chosen ? '#ffffff' : 'var(--ink-tertiary)',
                              fontSize: 12,
                              fontWeight: 700,
                              display: 'inline-flex',
                              alignItems: 'center',
                              justifyContent: 'center',
                              flexShrink: 0
                            }}
                          >
                            {OPTION_LETTERS[idx] ?? String(idx + 1)}
                          </span>
                          <span style={{ flex: 1, paddingTop: 3 }}>{opt}</span>
                        </button>
                      );
                    })}
                  </div>

                  {(() => {
                    const isLast = quickScan.currentIndex >= quickScan.questions.length - 1;
                    const hasSelection = quickScan.selectedAnswers[quickScan.currentIndex] !== undefined;
                    return (
                      <button
                        type="button"
                        disabled={!hasSelection}
                        onClick={nextQuickScanOrFinish}
                        className={`kokiz-btn ${isLast ? 'kokiz-btn-cyan' : 'kokiz-btn-primary'} kokiz-btn-lg`}
                        style={{ width: '100%' }}
                        data-testid="quick_scan_next_button"
                      >
                        {isLast
                          ? `Taramayı Tamamla (${quickScan.questions.length}/${quickScan.questions.length})`
                          : `Sonraki Soru (${quickScan.currentIndex + 1}/${quickScan.questions.length})`}
                      </button>
                    );
                  })()}
                </section>
              </>
            ) : null
          ) : (
            <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--amber-bright)' }}>
                10 SORULUK KISA TESPİT
              </div>
              <h2 className="font-headline" style={{ fontSize: 20, fontWeight: 700, color: 'var(--ink-primary)' }}>
                Hızlı Tarama Denemesi
              </h2>
              <p style={{ fontSize: 14, lineHeight: '21px', color: 'var(--ink-secondary)' }}>
                Kısa bir kapsam veya konu yaz. Gemini 10 soruluk tanı denemesi oluşturur; bitirdiğinde eksik konuların
                otomatik Eksiklerim'e eklenir ve YouTube anlatım videoları listelenir.
              </p>

              <div className="kokiz-chip-scroll">
                {quickScopeChips.map((chip) => (
                  <button
                    key={chip}
                    type="button"
                    className={`kokiz-chip ${quickScan.scopePrompt.toLowerCase() === chip.toLowerCase() ? 'selected' : ''}`}
                    onClick={() => setQuickScanScope(chip)}
                  >
                    {chip}
                  </button>
                ))}
              </div>

              <div>
                <label
                  htmlFor="quick_scan_topic_input"
                  style={{ display: 'block', fontSize: 12, fontWeight: 600, color: 'var(--ink-tertiary)', marginBottom: 6 }}
                >
                  Tarama Kapsamı / Konu
                </label>
                <input
                  id="quick_scan_topic_input"
                  className="kokiz-input"
                  value={quickScan.scopePrompt}
                  onChange={(e) => setQuickScanScope(e.target.value)}
                  placeholder="Örn: Türev ve Limit Karma, Newton Dinamiği, Kimyasal Denge..."
                  data-testid="quick_scan_topic_input"
                />
              </div>

              <button
                type="button"
                className="kokiz-btn kokiz-btn-primary kokiz-btn-lg"
                style={{ width: '100%', marginTop: 4 }}
                onClick={() => void startQuickScan(quickScan.scopePrompt)}
                data-testid="quick_scan_start_button"
              >
                <CheckCircle2 size={19} />
                <span>10 Soruluk Taramayı Başlat</span>
              </button>

              {hasUsedGuestTrial('hizli_tarama') && (
                <GuestTrialInlineBanner
                  featureName="Hızlı Tarama Denemesi"
                  onSignUpClick={() => openAuthSheet('register')}
                />
              )}
            </section>
          )}
        </div>
      )}
    </div>
  );
};

const SummaryStatBox: React.FC<{ label: string; value: string; accent: string }> = ({
  label,
  value,
  accent
}) => (
  <div
    className="kokiz-surface-inner"
    style={{
      textAlign: 'center',
      padding: '12px 10px',
      borderColor: `color-mix(in srgb, ${accent} 35%, transparent)`
    }}
  >
    <div style={{ fontSize: 11.5, color: 'var(--ink-tertiary)' }}>{label}</div>
    <div className="font-headline" style={{ fontSize: 20, fontWeight: 700, color: accent, marginTop: 2 }}>
      {value}
    </div>
  </div>
);
