import React from 'react';
import { Activity, Cpu, FlaskConical, RotateCcw, Sparkles } from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { AiDisclaimerStrip } from '../components/KokizChrome';
import { DEMO_QUESTIONS } from '../data/seedData';
import { LabMode, trialFeatureForLabMode } from '../types/kokiz';

const LAB_MODES: Array<{ mode: LabMode; title: string; subtitle: string; icon: React.ReactNode }> = [
  {
    mode: 'ikna',
    title: 'Beni İkna Et',
    subtitle: 'Kavramsal iddianı savun; kökiz Sokratik karşı örnekle çelişkiyi göstersin.',
    icon: <Sparkles size={17} />
  },
  {
    mode: 'kopma',
    title: 'Nerede Koptun',
    subtitle: 'Çözüm adımlarından hangisinde aklının karıştığını seç, tam o noktayı onar.',
    icon: <Activity size={17} />
  },
  {
    mode: 'otopsi',
    title: 'Düşünce Otopsisi',
    subtitle: 'Düşünme sürecini yaz; bilişsel tetikleyici ve karşı örnek raporu çıkarılsın.',
    icon: <Cpu size={17} />
  }
];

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
    hasUsedGuestTrial,
    isSignedIn
  } = useKokiz();

  const activeScenario = labScenario ?? {
    id: DEMO_QUESTIONS[0].id,
    subject: DEMO_QUESTIONS[0].subject,
    topic: DEMO_QUESTIONS[0].topic,
    question: DEMO_QUESTIONS[0].question,
    solutionSteps: DEMO_QUESTIONS[0].solutionSteps,
    rootHint: DEMO_QUESTIONS[0].rootHint,
    learningOutcome: DEMO_QUESTIONS[0].learningOutcome,
    isAiGenerated: false
  };

  const scenarioTrialUsed = hasUsedGuestTrial('lab_senaryo');
  const analysisTrialUsed = hasUsedGuestTrial(trialFeatureForLabMode(labMode));

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
        <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 12 }}>
          <div>
            <h1 className="font-display" style={{ fontSize: 24 }}>
              kökiz Lab
            </h1>
            <p style={{ margin: '4px 0 0', fontSize: 14, color: 'var(--ink-secondary)' }}>
              İstediğin konudan senaryo oluştur ve 3 teşhis aracından biriyle düşünme hatanı incele.
            </p>
          </div>
          {!isSignedIn && (
            <span className="kokiz-tag" style={{ background: 'var(--cyan-container)', color: 'var(--cyan-bright)' }}>
              {analysisTrialUsed || scenarioTrialUsed ? 'Misafir Deneme Kotası İzleniyor' : 'Misafir Denemesi Hazır'}
            </span>
          )}
        </div>

        <div className="kokiz-grid-3">
          {LAB_MODES.map((m) => (
            <button
              key={m.mode}
              type="button"
              onClick={() => setLabMode(m.mode)}
              className="kokiz-card-muted"
              style={{
                textAlign: 'left',
                cursor: 'pointer',
                borderColor: labMode === m.mode ? 'var(--violet)' : 'var(--surface-outline-subtle)',
                background: labMode === m.mode ? 'var(--violet-container)' : 'var(--bg-secondary)',
                color: 'var(--ink-primary)',
                display: 'flex',
                flexDirection: 'column',
                gap: 6
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: 8, fontWeight: 700, fontSize: 15 }}>
                {m.icon}
                {m.title}
              </div>
              <div style={{ fontSize: 12.5, color: 'var(--ink-secondary)', lineHeight: 1.45 }}>{m.subtitle}</div>
            </button>
          ))}
        </div>
      </section>

      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <h2 className="font-display" style={{ fontSize: 18 }}>
          Özel Lab Senaryosu Üret (İsteğe Bağlı)
        </h2>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 10 }}>
          <input
            type="text"
            className="kokiz-input"
            style={{ flex: 1, minWidth: 240 }}
            value={labTopicPrompt}
            onChange={(e) => setLabTopicPrompt(e.target.value)}
            placeholder="Örn: Eğik atışta tepe noktası hızı, İntegralde değişken değiştirme..."
          />
          <button
            type="button"
            className="kokiz-btn kokiz-btn-cyan"
            disabled={labScenarioLoading}
            onClick={() => void generateCustomLabScenario(labTopicPrompt)}
          >
            <Sparkles size={16} />
            {labScenarioLoading ? 'Hazırlanıyor...' : 'Senaryo Oluştur'}
          </button>
          {labScenario && (
            <button type="button" className="kokiz-btn kokiz-btn-outline" onClick={clearLabScenario}>
              <RotateCcw size={15} />
              Varsayılana Dön
            </button>
          )}
        </div>
        {labScenarioError && <div style={{ fontSize: 13, color: 'var(--danger)' }}>{labScenarioError}</div>}
      </section>

      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
        <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 8 }}>
          <span className="kokiz-tag" style={{ background: 'var(--amber-container)', color: 'var(--amber-bright)' }}>
            {activeScenario.subject} • {activeScenario.topic}
          </span>
          <span style={{ fontSize: 12, color: 'var(--ink-tertiary)' }}>
            {activeScenario.isAiGenerated ? 'Özel Üretilmiş Senaryo' : 'Örnek Teşhis Senaryosu'}
          </span>
        </div>

        <p style={{ margin: 0, fontSize: 16, fontWeight: 600, lineHeight: 1.5 }}>{activeScenario.question}</p>

        {labMode === 'kopma' && activeScenario.solutionSteps.length > 0 && (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
            <div style={{ fontSize: 13, fontWeight: 600, color: 'var(--ink-secondary)' }}>
              Tam olarak hangi adımda takıldığını veya şüphelendiğini seç:
            </div>
            {activeScenario.solutionSteps.map((step, idx) => (
              <button
                key={idx}
                type="button"
                onClick={() => setSelectedRuptureStep(idx)}
                style={{
                  textAlign: 'left',
                  padding: '11px 14px',
                  borderRadius: 12,
                  border: `1.5px solid ${selectedRuptureStep === idx ? 'var(--violet)' : 'var(--surface-outline-subtle)'}`,
                  background: selectedRuptureStep === idx ? 'var(--violet-container)' : 'var(--bg-base)',
                  color: 'var(--ink-primary)',
                  cursor: 'pointer',
                  fontSize: 13.5
                }}
              >
                {step}
              </button>
            ))}
          </div>
        )}

        <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
          <label htmlFor="lab_student_input" style={{ fontSize: 13, fontWeight: 600, color: 'var(--ink-secondary)' }}>
            {labMode === 'ikna'
              ? 'Savunduğun fikri veya cevabı yaz:'
              : labMode === 'kopma'
                ? 'Seçtiğin adımda kafanı karıştıran şeyi anlat:'
                : 'Soruyu çözerken izlediğin düşünce adımlarını yaz:'}
          </label>
          <textarea
            id="lab_student_input"
            rows={4}
            className="kokiz-textarea"
            value={labStudentInput}
            onChange={(e) => setLabStudentInput(e.target.value)}
            placeholder="Düşünme şeklini birkaç cümleyle yaz (ad-soyad yazma)..."
          />
        </div>

        {labAiError && <div style={{ color: 'var(--danger)', fontSize: 13 }}>{labAiError}</div>}

        <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
          <button
            type="button"
            className="kokiz-btn kokiz-btn-primary"
            disabled={labAiLoading}
            onClick={() => void runLabAnalysis()}
          >
            <FlaskConical size={16} />
            {labAiLoading ? 'Lab Analizi Yapılıyor...' : 'Teşhisi Çalıştır'}
          </button>
        </div>

        {labAiResult && (
          <div className="kokiz-card-muted" style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
            <span className="kokiz-tag" style={{ background: 'var(--danger-container)', color: 'var(--danger)', alignSelf: 'flex-start' }}>
              TEŞHİS: {labAiResult.misconceptionName}
            </span>
            <p style={{ margin: 0, fontSize: 14, color: 'var(--ink-primary)' }}>
              <strong>Bilişsel Tetikleyici:</strong> {labAiResult.cognitiveTrigger}
            </p>
            <p style={{ margin: 0, fontSize: 14, color: 'var(--ink-secondary)' }}>
              <strong>Karşı Örnek:</strong> {labAiResult.counterExample}
            </p>
            <div>
              <strong style={{ fontSize: 13 }}>Onarım Adımları:</strong>
              <ol style={{ margin: '6px 0 0', paddingLeft: 20, fontSize: 13.5, color: 'var(--ink-secondary)', lineHeight: 1.55 }}>
                {labAiResult.repairSteps.map((s, idx) => (
                  <li key={idx}>{s}</li>
                ))}
              </ol>
            </div>
            <div style={{ fontSize: 12, color: 'var(--ink-tertiary)' }}>{labAiResult.confidenceNote}</div>
          </div>
        )}
        <AiDisclaimerStrip />
      </section>

      {labSessions.length > 0 && (
        <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
          <h2 className="font-display" style={{ fontSize: 18 }}>
            Son Lab Oturumların ({labSessions.length})
          </h2>
          {labSessions.slice(0, 6).map((sess) => (
            <div key={sess.id} className="kokiz-card-muted" style={{ display: 'flex', flexDirection: 'column', gap: 4 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8, fontSize: 13 }}>
                <strong>{sess.misconceptionName}</strong>
                <span className="kokiz-tag" style={{ background: 'var(--violet-container)', color: 'var(--violet-bright)' }}>
                  {sess.topic}
                </span>
              </div>
              <div style={{ fontSize: 13, color: 'var(--ink-secondary)' }}>{sess.summary}</div>
            </div>
          ))}
        </section>
      )}
    </div>
  );
};
