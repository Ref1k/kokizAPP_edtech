import React, { useState } from 'react';
import { CheckCircle2, ExternalLink, FlaskConical, ListChecks, Trash2 } from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { buildYouTubeSearchUrl } from '../data/seedData';
import { GapStatus, LearningPaceMode } from '../types/kokiz';

const STATUS_TABS: Array<{ key: GapStatus; label: string }> = [
  { key: 'active', label: 'Öncelikli' },
  { key: 'repairing', label: 'Tekrar Edilecek' },
  { key: 'repaired', label: 'Tamamlandı' }
];

const PACE_OPTIONS: Array<{ key: LearningPaceMode; label: string; hint: string }> = [
  { key: 'steady', label: 'Sakin Tempo', hint: 'Günde 1 temel yanılgıyı örneklerle sindir.' },
  { key: 'balanced', label: 'Dengeli Tempo', hint: 'Günde 2 yanılgı + 1 Lab senaryosu ile ilerle.' },
  { key: 'intensive', label: 'Yoğun Onarım', hint: 'Tüm aktif eksikleri peş peşe test ederek kapat.' }
];

export const EksiklerimPage: React.FC = () => {
  const {
    gaps,
    gapNotes,
    saveGapNote,
    updateGapStatus,
    removeGap,
    learningPace,
    setLearningPace,
    openGapInLab
  } = useKokiz();

  const [statusFilter, setStatusFilter] = useState<GapStatus>('active');
  const filteredGaps = gaps.filter((g) => g.status === statusFilter);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
        <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 10 }}>
          <div>
            <h1 className="font-display" style={{ fontSize: 24 }}>
              Eksiklerim • Kavram Yanılgısı Defteri
            </h1>
            <p style={{ margin: '4px 0 0', fontSize: 14, color: 'var(--ink-secondary)' }}>
              Akış, kökiz Lab ve Sinaptik üzerinden yakalanan yanılgıları önceliklendir, not al ve onar.
            </p>
          </div>
          <span className="kokiz-tag" style={{ background: 'var(--violet-container)', color: 'var(--violet-bright)' }}>
            <ListChecks size={14} />
            Toplam {gaps.length} Kayıt
          </span>
        </div>

        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
          {PACE_OPTIONS.map((p) => (
            <button
              key={p.key}
              type="button"
              className={`kokiz-chip ${learningPace === p.key ? 'selected' : ''}`}
              onClick={() => setLearningPace(p.key)}
            >
              {p.label}
            </button>
          ))}
        </div>
        <div style={{ fontSize: 13, color: 'var(--ink-tertiary)' }}>
          {PACE_OPTIONS.find((p) => p.key === learningPace)?.hint}
        </div>
      </section>

      <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
        {STATUS_TABS.map((tab) => {
          const count = gaps.filter((g) => g.status === tab.key).length;
          return (
            <button
              key={tab.key}
              type="button"
              className={`kokiz-chip ${statusFilter === tab.key ? 'selected' : ''}`}
              onClick={() => setStatusFilter(tab.key)}
            >
              {tab.label} ({count})
            </button>
          );
        })}
      </div>

      {filteredGaps.length === 0 ? (
        <div className="kokiz-card" style={{ textAlign: 'center', padding: 32, color: 'var(--ink-secondary)' }}>
          Bu sekmede kayıt bulunmuyor. Akış veya kökiz Lab çalışırken tespit edilen yanılgılar buraya otomatik eklenir.
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          {filteredGaps.map((gap) => (
            <article key={gap.id} className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 8 }}>
                <div>
                  <span className="kokiz-tag" style={{ background: 'var(--amber-container)', color: 'var(--amber-bright)' }}>
                    {gap.subjectHint || 'Genel'} • {gap.topic}
                  </span>
                  <h2 className="font-display" style={{ fontSize: 19, marginTop: 8 }}>
                    {gap.misconceptionName}
                  </h2>
                </div>
                <span className="font-mono" style={{ fontSize: 11, color: 'var(--ink-tertiary)' }}>
                  Kaynak: {gap.source.toUpperCase()}
                </span>
              </div>

              <p style={{ margin: 0, fontSize: 14, color: 'var(--ink-secondary)', lineHeight: 1.55 }}>
                <strong>Kök İpucu:</strong> {gap.rootHint}
              </p>
              {gap.aiRepairSummary && (
                <p style={{ margin: 0, fontSize: 13, color: 'var(--ink-tertiary)' }}>
                  <strong>Teşhis Notu:</strong> {gap.aiRepairSummary}
                </p>
              )}

              <div>
                <label
                  htmlFor={`note_${gap.id}`}
                  style={{ display: 'block', fontSize: 12, fontWeight: 600, color: 'var(--ink-tertiary)', marginBottom: 4 }}
                >
                  Kişisel Çalışma Notun:
                </label>
                <textarea
                  id={`note_${gap.id}`}
                  rows={2}
                  className="kokiz-textarea"
                  value={gapNotes[gap.id] || ''}
                  onChange={(e) => saveGapNote(gap.id, e.target.value)}
                  placeholder="Bu hatayı bir daha yapmamak için kendine hatırlatma notu yaz..."
                />
              </div>

              <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8, justifyContent: 'space-between', alignItems: 'center' }}>
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
                  <button type="button" className="kokiz-btn kokiz-btn-primary" onClick={() => openGapInLab(gap)}>
                    <FlaskConical size={15} />
                    Lab'da İncele
                  </button>
                  <a
                    href={buildYouTubeSearchUrl(`${gap.topic} ${gap.misconceptionName}`)}
                    target="_blank"
                    rel="noreferrer"
                    className="kokiz-btn kokiz-btn-outline"
                    style={{ textDecoration: 'none' }}
                  >
                    YouTube Konu Ara
                    <ExternalLink size={14} />
                  </a>
                </div>

                <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
                  {gap.status !== 'repairing' && (
                    <button
                      type="button"
                      className="kokiz-btn kokiz-btn-outline"
                      onClick={() => updateGapStatus(gap.id, 'repairing')}
                    >
                      Tekrara Al
                    </button>
                  )}
                  {gap.status !== 'repaired' && (
                    <button
                      type="button"
                      className="kokiz-btn kokiz-btn-cyan"
                      onClick={() => updateGapStatus(gap.id, 'repaired')}
                    >
                      <CheckCircle2 size={15} />
                      Tamamlandı
                    </button>
                  )}
                  <button
                    type="button"
                    className="kokiz-btn kokiz-btn-ghost"
                    onClick={() => removeGap(gap.id)}
                    aria-label="Kaydı Sil"
                  >
                    <Trash2 size={16} color="var(--danger)" />
                  </button>
                </div>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
};
