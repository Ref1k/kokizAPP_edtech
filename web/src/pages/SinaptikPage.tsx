import React, { useMemo, useState } from 'react';
import { Award, Brain, Clock, Heart, Play, RotateCcw } from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { AiDisclaimerStrip } from '../components/KokizChrome';
import { SINAPTIK_LISE_AREAS, universityAreasFor } from '../data/seedData';
import { EducationLevel } from '../types/kokiz';

export const SinaptikPage: React.FC = () => {
  const {
    isSignedIn,
    educationLevel,
    universityDepartment,
    subjects,
    sinaptikRun,
    sinaptikSelectedSubjectFilter,
    setSinaptikSelectedSubjectFilter,
    startSinaptikRun,
    submitSinaptikOption,
    nextSinaptikQuestion,
    resetSinaptikRun,
    getSinaptikLeaderboard,
    hasUsedGuestTrial
  } = useKokiz();

  const [guestLevel, setGuestLevel] = useState<EducationLevel>(educationLevel);
  const effectiveLevel = isSignedIn ? educationLevel : guestLevel;

  const availableAreas = useMemo(
    () => (effectiveLevel === 'lise' ? SINAPTIK_LISE_AREAS : universityAreasFor(universityDepartment, subjects)),
    [effectiveLevel, universityDepartment, subjects]
  );

  const [selectedAreas, setSelectedAreas] = useState<string[]>(() => availableAreas.slice(0, 3));

  const toggleArea = (area: string) => {
    setSelectedAreas((prev) => {
      if (prev.includes(area)) {
        return prev.length > 1 ? prev.filter((a) => a !== area) : prev;
      }
      if (prev.length >= 3) {
        return [...prev.slice(1), area];
      }
      return [...prev, area];
    });
  };

  const leaderboard = getSinaptikLeaderboard(effectiveLevel, sinaptikSelectedSubjectFilter);
  const trialUsed = hasUsedGuestTrial('fetih');

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
      <section className="kokiz-card" style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 12 }}>
        <div>
          <h1 className="font-display" style={{ fontSize: 24 }}>
            Sinaptik • 30 Saniyelik Beyin Ağı
          </h1>
          <p style={{ margin: '4px 0 0', fontSize: 14, color: 'var(--ink-secondary)' }}>
            Seviyene göre 3 alan seç; doğru yanıtlarla ağını büyüt, her 5 soruda +1 Can kazan. Yanlış veya süre aşımında 1 can eksilir.
          </p>
        </div>
        <span className="kokiz-tag" style={{ background: 'var(--violet-container)', color: 'var(--violet-bright)' }}>
          <Brain size={14} />
          {effectiveLevel === 'lise' ? 'Lise Modu' : `Üniversite (${universityDepartment})`}
        </span>
      </section>

      {!sinaptikRun.active && !sinaptikRun.finished && (
        <div className="kokiz-grid-2">
          <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
            <h2 className="font-display" style={{ fontSize: 19 }}>
              Oturum Ayarları
            </h2>

            {isSignedIn ? (
              <div className="kokiz-card-muted" style={{ fontSize: 13, color: 'var(--ink-secondary)' }}>
                Oturum açtığın için eğitim seviyen profilinden kilitli olarak alınır:{' '}
                <strong>{educationLevel === 'lise' ? 'Lise' : `Üniversite (${universityDepartment})`}</strong>.
                Seviyeyi Profil sayfasından değiştirebilirsin.
              </div>
            ) : (
              <div style={{ display: 'flex', gap: 8 }}>
                <button
                  type="button"
                  className={`kokiz-chip ${guestLevel === 'lise' ? 'selected' : ''}`}
                  onClick={() => {
                    setGuestLevel('lise');
                    setSelectedAreas(SINAPTIK_LISE_AREAS.slice(0, 3));
                  }}
                >
                  Lise
                </button>
                <button
                  type="button"
                  className={`kokiz-chip ${guestLevel === 'universite' ? 'selected' : ''}`}
                  onClick={() => {
                    setGuestLevel('universite');
                    setSelectedAreas(universityAreasFor(universityDepartment, subjects).slice(0, 3));
                  }}
                >
                  Üniversite
                </button>
              </div>
            )}

            <div>
              <div style={{ fontSize: 13, fontWeight: 600, marginBottom: 8 }}>
                3 Alan Seç ({selectedAreas.length}/3):
              </div>
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
                {availableAreas.map((area) => (
                  <button
                    key={area}
                    type="button"
                    className={`kokiz-chip ${selectedAreas.includes(area) ? 'selected' : ''}`}
                    onClick={() => toggleArea(area)}
                  >
                    {area}
                  </button>
                ))}
              </div>
            </div>

            {!isSignedIn && (
              <div style={{ fontSize: 12.5, color: trialUsed ? 'var(--amber-bright)' : 'var(--ink-tertiary)' }}>
                {trialUsed
                  ? 'Sinaptik misafir deneme hakkın doldu. Sınırsız yarışmak için Google ile giriş yap.'
                  : 'Misafir Modu: 1 tam Sinaptik turu ücretsiz oynayabilirsin.'}
              </div>
            )}

            <button
              type="button"
              className="kokiz-btn kokiz-btn-primary"
              onClick={() => void startSinaptikRun(effectiveLevel, selectedAreas)}
            >
              <Play size={16} />
              Sinaptik Turunu Başlat
            </button>
            <AiDisclaimerStrip />
          </section>

          <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 8 }}>
              <h2 className="font-display" style={{ fontSize: 19 }}>
                Alan Sıralaması
              </h2>
              <Award size={18} color="var(--amber-bright)" />
            </div>

            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6 }}>
              {availableAreas.slice(0, 5).map((area) => (
                <button
                  key={area}
                  type="button"
                  className={`kokiz-chip ${sinaptikSelectedSubjectFilter === area ? 'selected' : ''}`}
                  onClick={() => setSinaptikSelectedSubjectFilter(area)}
                >
                  {area}
                </button>
              ))}
            </div>

            <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
              {leaderboard.map((row) => (
                <div
                  key={`${row.rank}_${row.displayName}`}
                  className="kokiz-card-muted"
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    borderColor: row.isCurrentUser ? 'var(--violet)' : 'var(--surface-outline-subtle)',
                    background: row.isCurrentUser ? 'var(--violet-container)' : 'var(--bg-secondary)'
                  }}
                >
                  <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                    <span className="font-mono" style={{ fontWeight: 700 }}>
                      #{row.rank}
                    </span>
                    <span style={{ fontSize: 14, fontWeight: row.isCurrentUser ? 700 : 500 }}>{row.displayName}</span>
                  </div>
                  <span className="font-mono" style={{ fontWeight: 700, color: 'var(--violet-bright)' }}>
                    {row.score} puan
                  </span>
                </div>
              ))}
            </div>
          </section>
        </div>
      )}

      {(sinaptikRun.active || sinaptikRun.finished) && (
        <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
          <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 12 }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
              <span className="kokiz-tag" style={{ background: 'var(--danger-container)', color: 'var(--danger)' }}>
                <Heart size={14} />
                Can: {sinaptikRun.lives} / {sinaptikRun.maxLives}
              </span>
              <span className="kokiz-tag" style={{ background: 'var(--violet-container)', color: 'var(--violet-bright)' }}>
                Puan: {sinaptikRun.score}
              </span>
              <span className="kokiz-tag" style={{ background: 'var(--cyan-container)', color: 'var(--cyan-bright)' }}>
                <Clock size={14} />
                {sinaptikRun.secondsRemaining} sn
              </span>
            </div>
            <button type="button" className="kokiz-btn kokiz-btn-outline" onClick={resetSinaptikRun}>
              <RotateCcw size={15} />
              Turu Sıfırla
            </button>
          </div>

          <div style={{ display: 'flex', justifyContent: 'center' }}>
            <svg width="260" height="170" viewBox="0 0 260 170" aria-label="Büyüyen Sinaptik Beyin Ağı">
              <circle cx="130" cy="85" r="20" fill="var(--violet)" />
              <text x="130" y="89" textAnchor="middle" fill="#fff" fontSize="11" fontWeight="700">
                kökiz
              </text>
              {sinaptikRun.nodes.map((node) => {
                const rad = (node.angleDeg * Math.PI) / 180;
                const radius = 38 + node.ringLayer * 22;
                const nx = 130 + Math.cos(rad) * radius;
                const ny = 85 + Math.sin(rad) * radius * 0.65;
                const stroke = node.isDamaged ? 'var(--danger)' : 'var(--cyan)';
                return (
                  <g key={node.id}>
                    <line x1="130" y1="85" x2={nx} y2={ny} stroke={stroke} strokeWidth="2" strokeOpacity="0.7" />
                    <circle cx={nx} cy={ny} r="7" fill={node.isDamaged ? 'var(--danger)' : 'var(--success)'} />
                  </g>
                );
              })}
            </svg>
          </div>

          {sinaptikRun.finished ? (
            <div className="kokiz-card-muted" style={{ textAlign: 'center', display: 'flex', flexDirection: 'column', gap: 10 }}>
              <h2 className="font-display" style={{ fontSize: 22 }}>
                Sinaptik Turu Tamamlandı
              </h2>
              <p style={{ margin: 0, fontSize: 14, color: 'var(--ink-secondary)' }}>
                Toplam Puan: <strong>{sinaptikRun.score}</strong> • Doğru: {sinaptikRun.correctCount} /{' '}
                {sinaptikRun.answeredCount}
              </p>
              <div style={{ display: 'flex', justifyContent: 'center', gap: 10 }}>
                <button type="button" className="kokiz-btn kokiz-btn-primary" onClick={resetSinaptikRun}>
                  Yeni Tur Başlat
                </button>
              </div>
            </div>
          ) : sinaptikRun.loadingQuestion || !sinaptikRun.currentQuestion ? (
            <div style={{ textAlign: 'center', padding: 24, color: 'var(--ink-secondary)' }}>
              Sonraki sinaptik soru hazırlanıyor...
            </div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              <span className="kokiz-tag" style={{ background: 'var(--amber-container)', color: 'var(--amber-bright)', alignSelf: 'flex-start' }}>
                {sinaptikRun.currentQuestion.area}
              </span>
              <h2 className="font-display" style={{ fontSize: 19, lineHeight: 1.45 }}>
                {sinaptikRun.currentQuestion.question}
              </h2>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                {sinaptikRun.currentQuestion.options.map((opt, idx) => {
                  const isCorrect = sinaptikRun.currentQuestion?.correctIndex === idx;
                  const isSelected = sinaptikRun.selectedOptionIndex === idx;
                  let border = 'var(--surface-outline-subtle)';
                  let bg = 'var(--bg-base)';
                  if (sinaptikRun.answerSubmitted) {
                    if (isCorrect) {
                      border = 'var(--success)';
                      bg = 'var(--success-container)';
                    } else if (isSelected) {
                      border = 'var(--danger)';
                      bg = 'var(--danger-container)';
                    }
                  }
                  return (
                    <button
                      key={idx}
                      type="button"
                      disabled={sinaptikRun.answerSubmitted}
                      onClick={() => submitSinaptikOption(idx)}
                      style={{
                        textAlign: 'left',
                        padding: '13px 16px',
                        borderRadius: 12,
                        border: `1.5px solid ${border}`,
                        background: bg,
                        color: 'var(--ink-primary)',
                        cursor: sinaptikRun.answerSubmitted ? 'default' : 'pointer',
                        fontSize: 14
                      }}
                    >
                      <strong className="font-mono" style={{ marginRight: 10 }}>
                        {String.fromCharCode(65 + idx)})
                      </strong>
                      {opt}
                    </button>
                  );
                })}
              </div>

              {sinaptikRun.answerSubmitted && (
                <div className="kokiz-card-muted" style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                  <strong>{sinaptikRun.lastOutcomeMessage}</strong>
                  {sinaptikRun.lastMisconceptionHint && (
                    <div style={{ fontSize: 13, color: 'var(--ink-secondary)' }}>
                      Kök İpucu: {sinaptikRun.lastMisconceptionHint}
                    </div>
                  )}
                  <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
                    <button
                      type="button"
                      className="kokiz-btn kokiz-btn-primary"
                      onClick={() => void nextSinaptikQuestion()}
                    >
                      Sonraki Sinaptik Soru
                    </button>
                  </div>
                </div>
              )}
            </div>
          )}
          <AiDisclaimerStrip />
        </section>
      )}
    </div>
  );
};
