import React, { useMemo } from 'react';
import {
  CheckCircle2,
  FlaskConical,
  GitBranch,
  Lock,
  MessageSquare,
  RefreshCw,
  Sparkles
} from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { AccentTag, AiDisclaimerStrip, KokizWordmarkImg } from '../components/KokizChrome';
import { GuestTrialInlineBanner } from '../components/LegalSecurity';
import { LAB_MODE_META, LabMode, trialFeatureForLabMode } from '../types/kokiz';
import figureArt from '../assets/kokiz_figure_art.jpg';

export const LabPage: React.FC = () => {
  const {
    labMode,
    setLabMode,
    labTopicPrompt,
    setLabTopicPrompt,
    labScenario,
    labScenarioLoading,
    labScenarioError,
    generateCustomLabScenario,
    loadSampleLabScenario,
    clearLabScenario,
    selectedRuptureStep,
    setSelectedRuptureStep,
    labStudentInput,
    setLabStudentInput,
    labAiLoading,
    labAiError,
    labAiResult,
    runLabAnalysis,
    labSessions,
    subjects,
    prefs,
    setKvkkConsent,
    hasUsedGuestTrial,
    openAuthSheet
  } = useKokiz();

  const quickTopics = useMemo(() => {
    const fromSubjects = subjects.map((s) => s.name);
    const merged = [
      ...fromSubjects,
      'Türev Ekstremum',
      'Newton Kuvvetleri',
      'Kimyasal Denge',
      'Elektrik Akımı',
      'Limit ve Süreklilik'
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

  const modePills: {
    mode: LabMode;
    icon: React.ReactNode;
    accent: string;
    container: string;
  }[] = [
    {
      mode: 'ikna',
      icon: <MessageSquare size={17} />,
      accent: 'var(--violet-bright)',
      container: 'var(--violet-container)'
    },
    {
      mode: 'kopma',
      icon: <GitBranch size={17} />,
      accent: 'var(--cyan-bright)',
      container: 'var(--cyan-container)'
    },
    {
      mode: 'otopsi',
      icon: <FlaskConical size={17} />,
      accent: 'var(--amber-bright)',
      container: 'var(--amber-container)'
    }
  ];

  const modeInfo = LAB_MODE_META[labMode];
  const currentLabTrial = trialFeatureForLabMode(labMode);

  const inputLabel =
    labMode === 'ikna'
      ? 'Savunmanı yaz (beni kendi cevabına ikna etmeye çalış):'
      : labMode === 'kopma'
        ? 'Seçtiğin adımda aklına takılan noktayı ekle (isteğe bağlı):'
        : 'Yaptığın çözümü veya düştüğün yanlış akıl yürütmeyi yaz:';

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
      <div
        className="kokiz-art-banner"
        style={{
          padding: '22px 20px 18px',
          borderColor: 'color-mix(in srgb, var(--cyan) 30%, transparent)'
        }}
      >
        <img
          src={figureArt}
          alt=""
          aria-hidden="true"
          className="kokiz-art-banner-img"
          style={{ objectPosition: 'center 25%', opacity: 0.62 }}
        />
        <div
          className="kokiz-art-banner-scrim"
          style={{
            background:
              'linear-gradient(180deg, rgba(6,6,14,0.42) 0%, rgba(7,7,14,0.78) 56%, rgba(8,8,14,0.94) 100%)'
          }}
        />
        <div className="kokiz-art-banner-body kokiz-hero-split" style={{ gap: 18 }}>
          <div>
            <div className="kokiz-eyebrow" style={{ color: '#7DD3FC', marginBottom: 6 }}>
              Anonim Bilişsel Analiz
            </div>
            <div style={{ display: 'flex', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
              <KokizWordmarkImg height={34} />
              <h1
                className="font-headline"
                style={{ fontSize: 24, lineHeight: '30px', fontWeight: 700, color: '#F8FAFC' }}
              >
                Lab
              </h1>
            </div>
          </div>
          <p style={{ fontSize: 13.5, lineHeight: '20px', color: '#D6D8E4' }}>
            Üç teşhis aracından birini seç ve çalışmak istediğin konuyu yaz; yapay zekâ senaryoyu tam olarak senin
            seçtiğin konuya göre oluştursun.
          </p>
        </div>
      </div>

      {/* 3 Lab Mode Pills */}
      <div className="kokiz-chip-scroll">
        {modePills.map(({ mode, icon, accent, container }) => {
          const selected = labMode === mode;
          return (
            <button
              key={mode}
              type="button"
              onClick={() => setLabMode(mode)}
              data-testid={`lab_mode_${mode}`}
              style={{
                display: 'inline-flex',
                alignItems: 'center',
                gap: 8,
                padding: '11px 14px',
                borderRadius: 16,
                background: selected ? container : 'var(--surface-card)',
                border: `${selected ? '1.5px' : '1px'} solid ${selected ? accent : 'var(--surface-outline)'}`,
                color: selected ? 'var(--ink-primary)' : 'var(--ink-secondary)',
                fontFamily: 'Nunito, sans-serif',
                fontSize: 13.5,
                fontWeight: 600,
                whiteSpace: 'nowrap',
                cursor: 'pointer',
                flexShrink: 0
              }}
            >
              <span style={{ color: selected ? accent : 'var(--ink-tertiary)', display: 'flex' }}>{icon}</span>
              <span>{LAB_MODE_META[mode].title}</span>
            </button>
          );
        })}
      </div>

      {/* Main Scenario & Reasoning Card */}
      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <div>
          <h2 className="font-headline" style={{ fontSize: 20, fontWeight: 700, color: 'var(--ink-primary)' }}>
            {modeInfo.title}
          </h2>
          <p style={{ fontSize: 14, lineHeight: '21px', color: 'var(--ink-secondary)', marginTop: 4 }}>
            {modeInfo.subtitle}
          </p>
        </div>

        <hr className="kokiz-divider" />

        <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--violet-bright)' }}>
          HANGİ KONU VEYA SENARYO ÜZERİNDE ÇALIŞMAK İSTERSİN?
        </div>

        <textarea
          className="kokiz-textarea"
          rows={2}
          value={labTopicPrompt}
          onChange={(e) => setLabTopicPrompt(e.target.value)}
          placeholder="Örn: Yatay atış hareketi, İntegralde alan, Asit-baz dengesi, Paragraf çıkarımı..."
          data-testid="lab_topic_prompt_input"
        />

        <div className="kokiz-chip-scroll">
          {quickTopics.map((topic) => {
            const selected = labTopicPrompt.toLowerCase() === topic.toLowerCase();
            return (
              <button
                key={topic}
                type="button"
                className={`kokiz-chip ${selected ? 'cyan-selected' : ''}`}
                onClick={() => {
                  setLabTopicPrompt(topic);
                  void generateCustomLabScenario(topic);
                }}
              >
                {topic}
              </button>
            );
          })}
        </div>

        {labScenarioError && (
          <div style={{ fontSize: 12.5, color: 'var(--danger)' }}>{labScenarioError}</div>
        )}

        <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
          <button
            type="button"
            disabled={labScenarioLoading || !labTopicPrompt.trim()}
            onClick={() => void generateCustomLabScenario(labTopicPrompt)}
            className="kokiz-btn kokiz-btn-cyan"
            style={{ flex: 1 }}
            data-testid="lab_generate_scenario_button"
          >
            {labScenarioLoading ? (
              <>
                <span className="kokiz-spinner" />
                <span>Senaryo hazırlanıyor...</span>
              </>
            ) : (
              <>
                <Sparkles size={17} />
                <span>Senaryoyu Hazırla</span>
              </>
            )}
          </button>

          {labScenario && (
            <button
              type="button"
              onClick={clearLabScenario}
              className="kokiz-btn kokiz-btn-ghost"
              style={{ color: 'var(--ink-secondary)' }}
              data-testid="lab_clear_scenario_button"
            >
              <RefreshCw size={16} />
              <span>Değiştir</span>
            </button>
          )}
        </div>

        {!labScenario && !labScenarioLoading && (
          <div className="kokiz-surface-inner">
            <p style={{ fontSize: 14, color: 'var(--ink-secondary)' }}>
              Konunu yazdığında {modeInfo.title} laboratuvarı burada açılır.
            </p>
            <button
              type="button"
              onClick={loadSampleLabScenario}
              className="kokiz-btn kokiz-btn-ghost"
              style={{ padding: '4px 0', color: 'var(--cyan-bright)', marginTop: 4 }}
            >
              Veya hazır Türev örneğiyle hemen dene
            </button>
          </div>
        )}

        {labScenario && !labScenarioLoading && (
          <>
            <hr className="kokiz-divider" />

            <div className="kokiz-surface-inner" style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 8, flexWrap: 'wrap' }}>
                <span className="font-headline" style={{ fontSize: 12, fontWeight: 700, color: 'var(--cyan-bright)' }}>
                  {labScenario.subject} • {labScenario.topic}
                </span>
                <AccentTag
                  text={labScenario.isAiGenerated ? 'Gemini Uyarlamalı' : 'Senaryo'}
                  accentColor="var(--violet-bright)"
                  containerColor="var(--violet-container)"
                />
              </div>
              <p style={{ fontSize: 14, lineHeight: '21px', color: 'var(--ink-primary)' }}>{labScenario.question}</p>
            </div>

            {labMode === 'kopma' && (
              <div>
                <div
                  className="font-headline"
                  style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--cyan-bright)', marginBottom: 8 }}
                >
                  HANGİ ADIMDA AKLIN KARIŞTI?
                </div>
                <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
                  {labScenario.solutionSteps.map((stepText, idx) => {
                    const isSelected = selectedRuptureStep === idx;
                    return (
                      <button
                        key={idx}
                        type="button"
                        onClick={() => setSelectedRuptureStep(idx)}
                        data-testid={`lab_step_${idx}`}
                        style={{
                          width: '100%',
                          display: 'flex',
                          alignItems: 'center',
                          gap: 10,
                          padding: 12,
                          borderRadius: 12,
                          border: `1px solid ${isSelected ? 'var(--cyan)' : 'var(--surface-outline-subtle)'}`,
                          background: isSelected
                            ? 'color-mix(in srgb, var(--cyan-container) 70%, transparent)'
                            : 'var(--bg-secondary)',
                          color: isSelected ? 'var(--ink-primary)' : 'var(--ink-secondary)',
                          textAlign: 'left',
                          cursor: 'pointer',
                          fontSize: 13
                        }}
                      >
                        <CheckCircle2
                          size={18}
                          style={{ color: isSelected ? 'var(--cyan-bright)' : 'var(--surface-outline)', flexShrink: 0 }}
                        />
                        <span>{stepText}</span>
                      </button>
                    );
                  })}
                </div>
              </div>
            )}

            <div>
              <div style={{ fontSize: 14, fontWeight: 600, color: 'var(--ink-primary)', marginBottom: 8 }}>
                {inputLabel}
              </div>
              <textarea
                className="kokiz-textarea"
                rows={4}
                value={labStudentInput}
                onChange={(e) => setLabStudentInput(e.target.value)}
                placeholder={modeInfo.inputPlaceholder}
                data-testid="lab_reasoning_input"
              />
            </div>

            {!prefs.kvkkConsent && (
              <div
                style={{
                  padding: 12,
                  borderRadius: 12,
                  background: 'var(--amber-container)',
                  border: '1px solid color-mix(in srgb, var(--amber) 50%, transparent)'
                }}
              >
                <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                  <Lock size={17} style={{ color: 'var(--amber-bright)' }} />
                  <span style={{ fontSize: 13.5, fontWeight: 700, color: 'var(--amber-bright)' }}>
                    KVKK Anonim Yapay Zekâ Onayı Kapalı
                  </span>
                </div>
                <p style={{ fontSize: 12.5, color: 'var(--ink-secondary)', marginTop: 6 }}>
                  kökiz Lab analizini çalıştırmak için anonim işleme onayını açabilirsin. İsim veya e-posta gönderilmez.
                </p>
                <button
                  type="button"
                  onClick={() => setKvkkConsent(true)}
                  className="kokiz-btn kokiz-btn-outline kokiz-btn-sm"
                  style={{ marginTop: 8, borderColor: 'var(--amber-bright)', color: 'var(--amber-bright)' }}
                  data-testid="lab_enable_kvkk_button"
                >
                  Onayı Aç
                </button>
              </div>
            )}

            <button
              type="button"
              disabled={labAiLoading || !prefs.kvkkConsent}
              onClick={() => void runLabAnalysis()}
              className="kokiz-btn kokiz-btn-primary kokiz-btn-lg"
              style={{ width: '100%' }}
              data-testid="lab_run_analysis_button"
            >
              {labAiLoading ? (
                <>
                  <span className="kokiz-spinner" />
                  <span>Bilişsel analiz yürütülüyor...</span>
                </>
              ) : (
                <>
                  <Sparkles size={18} />
                  <span>{modeInfo.title} Analizini Başlat</span>
                </>
              )}
            </button>

            {hasUsedGuestTrial(currentLabTrial) && (
              <GuestTrialInlineBanner
                featureName={modeInfo.title}
                onSignUpClick={() => openAuthSheet('register')}
              />
            )}
          </>
        )}
      </section>

      {labAiError && (
        <section
          className="kokiz-card"
          style={{ borderColor: 'color-mix(in srgb, var(--danger) 60%, transparent)' }}
        >
          <h3 className="font-headline" style={{ fontSize: 16, fontWeight: 700, color: 'var(--danger)' }}>
            Analiz Başlatılamadı
          </h3>
          <p style={{ fontSize: 14, color: 'var(--ink-secondary)', marginTop: 6 }}>{labAiError}</p>
        </section>
      )}

      {labAiResult && (
        <section
          className="kokiz-card"
          style={{
            borderColor: 'color-mix(in srgb, var(--cyan) 55%, transparent)',
            display: 'flex',
            flexDirection: 'column',
            gap: 12
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: 8 }}>
            <span className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--cyan-bright)' }}>
              TEŞHİS RAPORU • {modeInfo.title.toUpperCase()}
            </span>
            {labAiResult.isLocalFallback && (
              <AccentTag
                text="YEREL GÜVENLİ YEDEK"
                accentColor="var(--amber-bright)"
                containerColor="var(--amber-container)"
              />
            )}
          </div>

          <h2 className="font-headline" style={{ fontSize: 22, fontWeight: 700, color: 'var(--ink-primary)' }}>
            {labAiResult.misconceptionName}
          </h2>

          <div>
            <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--violet-bright)' }}>
              BİLİŞSEL TETİKLEYİCİ
            </div>
            <p style={{ fontSize: 14, lineHeight: '21px', color: 'var(--ink-secondary)', marginTop: 4 }}>
              {labAiResult.cognitiveTrigger}
            </p>
          </div>

          <div>
            <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--amber-bright)' }}>
              KARŞI ÖRNEK
            </div>
            <p style={{ fontSize: 14, lineHeight: '21px', color: 'var(--ink-primary)', marginTop: 4 }}>
              {labAiResult.counterExample}
            </p>
          </div>

          <div>
            <div className="font-headline" style={{ fontSize: 11.5, fontWeight: 700, color: 'var(--cyan-bright)' }}>
              ONARIM PROTOKOLÜ
            </div>
            <div style={{ marginTop: 6, display: 'flex', flexDirection: 'column', gap: 4 }}>
              {labAiResult.repairSteps.map((step, idx) => (
                <div key={idx} style={{ display: 'flex', alignItems: 'flex-start', gap: 8 }}>
                  <span style={{ fontSize: 13, fontWeight: 700, color: 'var(--violet-bright)' }}>{idx + 1}.</span>
                  <span style={{ fontSize: 13, lineHeight: '19px', color: 'var(--ink-secondary)', flex: 1 }}>
                    {step}
                  </span>
                </div>
              ))}
            </div>
          </div>

          <div
            className="kokiz-surface-inner"
            style={{ borderRadius: 10, padding: 10, fontSize: 12.5, color: 'var(--ink-secondary)' }}
          >
            {labAiResult.confidenceNote}
          </div>

          <AiDisclaimerStrip />
        </section>
      )}

      {labSessions.length > 0 && (
        <section style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
          <div className="kokiz-eyebrow" style={{ color: 'var(--ink-tertiary)' }}>
            Son Lab Oturumları
          </div>
          <div className="kokiz-row-table">
            {labSessions.slice(0, 4).map((session, idx) => (
              <div
                key={session.id}
                className="kokiz-row-item"
                style={{ display: 'flex', flexDirection: 'column', gap: 4 }}
              >
                <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 8 }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 8, minWidth: 0, flex: 1 }}>
                    <span className="font-mono" style={{ fontSize: 11, color: 'var(--ink-tertiary)' }}>
                      {String(idx + 1).padStart(2, '0')}
                    </span>
                    <span
                      className="font-headline"
                      style={{
                        fontSize: 14.5,
                        fontWeight: 700,
                        color: 'var(--ink-primary)',
                        overflow: 'hidden',
                        textOverflow: 'ellipsis',
                        whiteSpace: 'nowrap'
                      }}
                    >
                      {session.misconceptionName}
                    </span>
                  </div>
                  <AccentTag
                    text={LAB_MODE_META[session.mode]?.title ?? session.mode}
                    accentColor="var(--violet-bright)"
                    containerColor="var(--violet-container)"
                  />
                </div>
                <p style={{ fontSize: 12.5, lineHeight: '18px', color: 'var(--ink-secondary)', paddingLeft: 24 }}>
                  {session.summary}
                </p>
              </div>
            ))}
          </div>
        </section>
      )}
    </div>
  );
};
