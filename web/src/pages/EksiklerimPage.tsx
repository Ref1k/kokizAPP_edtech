import React, { useMemo, useState } from 'react';
import {
  CheckCircle2,
  ChevronDown,
  ChevronUp,
  ExternalLink,
  Flag,
  FlaskConical,
  NotebookPen,
  PlayCircle,
  RefreshCw,
  Target,
  Trash2
} from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { buildYouTubeSearchUrl, DEMO_QUESTIONS } from '../data/seedData';
import {
  GAP_STATUS_META,
  GapStatus,
  LEARNING_PACE_META,
  LearningPaceMode,
  MisconceptionGapDoc
} from '../types/kokiz';
import { AccentTag } from '../components/KokizChrome';
import { SubjectStatusBarCard } from '../components/SubjectStatus';

export const EksiklerimPage: React.FC = () => {
  const {
    gaps,
    gapNotes,
    saveGapNote,
    updateGapStatus,
    removeGap,
    openGapInLab,
    resolveSubjectForGap,
    subjects,
    subjectSummaries,
    selectedEksiklerimSubject,
    setSelectedEksiklerimSubject,
    selectedGapFilter,
    setSelectedGapFilter,
    learningPace,
    setLearningPace,
    navigate
  } = useKokiz();

  const [expandedSubjects, setExpandedSubjects] = useState<Record<string, boolean>>({});
  const [expandedTopics, setExpandedTopics] = useState<Record<string, boolean>>({});

  const priorityCount = gaps.filter((g) => g.status === 'active').length;
  const reviewCount = gaps.filter((g) => g.status === 'repairing').length;
  const completedCount = gaps.filter((g) => g.status === 'repaired').length;

  const subjectChips = useMemo(() => {
    const fromUser = subjects.map((s) => s.name);
    const fromGaps = gaps.map((g) => resolveSubjectForGap(g));
    return Array.from(new Set([...fromUser, ...fromGaps])).filter(Boolean);
  }, [subjects, gaps, resolveSubjectForGap]);

  const filteredGaps = useMemo(() => {
    return gaps.filter((g) => {
      const subj = resolveSubjectForGap(g);
      const matchesSubject =
        !selectedEksiklerimSubject ||
        subj.toLowerCase() === selectedEksiklerimSubject.toLowerCase();
      const matchesStatus = !selectedGapFilter || g.status === selectedGapFilter;
      return matchesSubject && matchesStatus;
    });
  }, [gaps, resolveSubjectForGap, selectedEksiklerimSubject, selectedGapFilter]);

  const groupedBySubject = useMemo(() => {
    const map = new Map<string, Map<string, MisconceptionGapDoc[]>>();
    for (const gap of filteredGaps) {
      const subj = resolveSubjectForGap(gap);
      if (!map.has(subj)) map.set(subj, new Map());
      const topicMap = map.get(subj)!;
      if (!topicMap.has(gap.topic)) topicMap.set(gap.topic, []);
      topicMap.get(gap.topic)!.push(gap);
    }
    return map;
  }, [filteredGaps, resolveSubjectForGap]);

  const activeSubjectSummary = useMemo(() => {
    if (!selectedEksiklerimSubject) return null;
    return (
      subjectSummaries.find(
        (s) => s.subject.toLowerCase() === selectedEksiklerimSubject.toLowerCase()
      ) ?? null
    );
  }, [selectedEksiklerimSubject, subjectSummaries]);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
      <div className="kokiz-header-split">
        <div>
          <div className="kokiz-eyebrow" style={{ color: 'var(--amber-bright)' }}>
            Onarım ve Kavram Takibi
          </div>
          <h1
            className="font-headline"
            style={{ fontSize: 26, lineHeight: '32px', fontWeight: 700, color: 'var(--ink-primary)', marginTop: 4 }}
          >
            Eksiklerim
          </h1>
          <p style={{ fontSize: 13.5, lineHeight: '20px', color: 'var(--ink-secondary)', marginTop: 4 }}>
            Akış ve Sinaptik sırasında yakalanan kavram yanılgılarını ders ve konu başlıklarına göre
            takip et, not al ve kökiz Lab&apos;da derinlemesine onar.
          </p>
        </div>

        <div className="kokiz-grid-3">
          <MetricBox
            label={GAP_STATUS_META.active.displayLabel}
            value={String(priorityCount)}
            accent="var(--amber-bright)"
            container="var(--amber-container)"
          />
          <MetricBox
            label={GAP_STATUS_META.repairing.displayLabel}
            value={String(reviewCount)}
            accent="var(--cyan-bright)"
            container="var(--cyan-container)"
          />
          <MetricBox
            label={GAP_STATUS_META.repaired.displayLabel}
            value={String(completedCount)}
            accent="var(--success)"
            container="var(--success-container)"
          />
        </div>
      </div>

      {/* Control Panel Card: Learning Pace + 2x2 Filter Grid */}
      <div className="kokiz-card" style={{ padding: 18 }}>
        <div style={{ fontSize: 14, fontWeight: 600, color: 'var(--ink-primary)' }}>
          Öğrenme Hızın
        </div>
        <p style={{ fontSize: 12, color: 'var(--ink-secondary)', marginTop: 4 }}>
          {LEARNING_PACE_META[learningPace].summary}
        </p>
        <div className="kokiz-chip-scroll" style={{ marginTop: 10 }}>
          {(['steady', 'balanced', 'intensive'] as LearningPaceMode[]).map((pace) => (
            <button
              key={pace}
              type="button"
              onClick={() => setLearningPace(pace)}
              className={`kokiz-chip ${learningPace === pace ? 'selected' : ''}`}
            >
              {LEARNING_PACE_META[pace].label}
            </button>
          ))}
        </div>

        <hr className="kokiz-divider" style={{ margin: '14px 0' }} />

        <div className="font-headline" style={{ fontSize: 11.5, color: 'var(--ink-tertiary)', marginBottom: 10 }}>
          HEDEF VE DURUM FİLTRESİ
        </div>

        <div className="kokiz-grid-2" style={{ gap: 10 }}>
          <ControlFilterTile
            title="Tümü"
            subtitle="Tüm içerikler"
            count={gaps.length}
            icon={<Target size={18} />}
            accentColor="var(--violet-bright)"
            containerColor="var(--violet-container)"
            selected={selectedGapFilter === null}
            onClick={() => setSelectedGapFilter(null)}
          />
          <ControlFilterTile
            title={GAP_STATUS_META.active.displayLabel}
            subtitle={GAP_STATUS_META.active.goalHint}
            count={priorityCount}
            icon={<Flag size={18} />}
            accentColor="var(--amber-bright)"
            containerColor="var(--amber-container)"
            selected={selectedGapFilter === 'active'}
            onClick={() => setSelectedGapFilter('active')}
          />
          <ControlFilterTile
            title={GAP_STATUS_META.repairing.displayLabel}
            subtitle={GAP_STATUS_META.repairing.goalHint}
            count={reviewCount}
            icon={<RefreshCw size={18} />}
            accentColor="var(--cyan-bright)"
            containerColor="var(--cyan-container)"
            selected={selectedGapFilter === 'repairing'}
            onClick={() => setSelectedGapFilter('repairing')}
          />
          <ControlFilterTile
            title={GAP_STATUS_META.repaired.displayLabel}
            subtitle={GAP_STATUS_META.repaired.goalHint}
            count={completedCount}
            icon={<CheckCircle2 size={18} />}
            accentColor="var(--success)"
            containerColor="var(--success-container)"
            selected={selectedGapFilter === 'repaired'}
            onClick={() => setSelectedGapFilter('repaired')}
          />
        </div>
      </div>

      {/* Minimalist Subject Filter Bar */}
      <div className="kokiz-filter-bar">
        <div className="kokiz-chip-scroll">
          <button
            type="button"
            onClick={() => setSelectedEksiklerimSubject(null)}
            className={`kokiz-chip ${selectedEksiklerimSubject === null ? 'selected' : ''}`}
          >
            Tüm Dersler
          </button>
          {subjectChips.map((subj) => (
            <button
              key={subj}
              type="button"
              onClick={() => setSelectedEksiklerimSubject(subj)}
              className={`kokiz-chip ${selectedEksiklerimSubject === subj ? 'cyan-selected' : ''}`}
            >
              {subj}
            </button>
          ))}
        </div>
      </div>

      {activeSubjectSummary && <SubjectStatusBarCard summary={activeSubjectSummary} />}

      {/* Grouped Subject -> Topic -> Gap Cards */}
      {groupedBySubject.size === 0 ? (
        <div className="kokiz-card" style={{ textAlign: 'center', padding: 24 }}>
          <h3 style={{ fontSize: 16, fontWeight: 600, color: 'var(--ink-primary)' }}>
            Bu filtrede bekleyen yanılgı yok
          </h3>
          <p style={{ fontSize: 13, color: 'var(--ink-secondary)', marginTop: 6 }}>
            Akış veya Sinaptik modüllerinde yeni sorular çözdükçe kavram yanılgıların otomatik olarak
            ders ve konu başlıkları altında burada birikir.
          </p>
          <button
            type="button"
            onClick={() => navigate('akis')}
            className="kokiz-btn kokiz-btn-primary"
            style={{ marginTop: 14 }}
          >
            Akış&apos;a Git
          </button>
        </div>
      ) : (
        Array.from(groupedBySubject.entries()).map(([subject, topicMap]) => {
          const isSubjectOpen = expandedSubjects[subject] ?? true;
          const totalInSubject = Array.from(topicMap.values()).reduce((s, arr) => s + arr.length, 0);

          return (
            <div key={subject} className="kokiz-card" style={{ padding: 16 }}>
              <button
                type="button"
                onClick={() =>
                  setExpandedSubjects((p) => ({ ...p, [subject]: !isSubjectOpen }))
                }
                style={{
                  width: '100%',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  border: 'none',
                  background: 'transparent',
                  padding: 0,
                  cursor: 'pointer',
                  color: 'inherit',
                  minHeight: 40
                }}
              >
                <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                  <span style={{ fontSize: 17, fontWeight: 700, color: 'var(--ink-primary)' }}>
                    {subject}
                  </span>
                  <AccentTag
                    text={`${totalInSubject} kayıt`}
                    accentColor="var(--violet-bright)"
                    containerColor="var(--violet-container)"
                  />
                </div>
                {isSubjectOpen ? <ChevronUp size={18} /> : <ChevronDown size={18} />}
              </button>

              {isSubjectOpen && (
                <div style={{ display: 'flex', flexDirection: 'column', gap: 12, marginTop: 14 }}>
                  {Array.from(topicMap.entries()).map(([topic, topicGaps]) => {
                    const topicKey = `${subject}|${topic}`;
                    const isTopicOpen = expandedTopics[topicKey] ?? true;
                    return (
                      <div
                        key={topicKey}
                        className="kokiz-surface-inner"
                        style={{ padding: 14 }}
                      >
                        <button
                          type="button"
                          onClick={() =>
                            setExpandedTopics((p) => ({ ...p, [topicKey]: !isTopicOpen }))
                          }
                          style={{
                            width: '100%',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'space-between',
                            border: 'none',
                            background: 'transparent',
                            padding: 0,
                            cursor: 'pointer',
                            color: 'inherit',
                            textAlign: 'left'
                          }}
                        >
                          <div>
                            <div style={{ fontSize: 14, fontWeight: 600, color: 'var(--cyan-bright)' }}>
                              {topic}
                            </div>
                            <div style={{ fontSize: 11.5, color: 'var(--ink-tertiary)' }}>
                              {topicGaps.length} yanılgı kaydı
                            </div>
                          </div>
                          {isTopicOpen ? <ChevronUp size={16} /> : <ChevronDown size={16} />}
                        </button>

                        {isTopicOpen && (
                          <div style={{ display: 'flex', flexDirection: 'column', gap: 10, marginTop: 12 }}>
                            <PopularYouTubeVideoButtonCard
                              title={`${topic} — Popüler YouTube Anlatımı`}
                              subtitle={`${subject} • ${topic} için en çok izlenen konu anlatımlarını aç`}
                              href={buildYouTubeSearchUrl(`${subject} ${topic} konu anlatımı`)}
                            />
                            {topicGaps.map((gap) => {
                              const matchedQ = DEMO_QUESTIONS.find((q) => q.id === gap.questionId);
                              return (
                                <GapDetailCard
                                  key={gap.id}
                                  subject={subject}
                                  gap={gap}
                                  questionText={matchedQ?.question ?? null}
                                  savedNote={gapNotes[gap.id] ?? ''}
                                  onUpdateStatus={(st) => updateGapStatus(gap.id, st)}
                                  onDelete={() => removeGap(gap.id)}
                                  onSaveNote={(note) => saveGapNote(gap.id, note)}
                                  onOpenInLab={() => openGapInLab(gap)}
                                />
                              );
                            })}
                          </div>
                        )}
                      </div>
                    );
                  })}
                </div>
              )}
            </div>
          );
        })
      )}
    </div>
  );
};

const MetricBox: React.FC<{
  label: string;
  value: string;
  accent: string;
  container: string;
}> = ({ label, value, accent, container }) => (
  <div
    style={{
      background: `color-mix(in srgb, ${container} 72%, transparent)`,
      border: `1px solid color-mix(in srgb, ${accent} 35%, transparent)`,
      borderRadius: 14,
      padding: '10px 8px',
      textAlign: 'center'
    }}
  >
    <div className="font-mono" style={{ fontSize: 20, fontWeight: 700, color: accent }}>
      {value}
    </div>
    <div
      className="kokiz-eyebrow"
      style={{
        fontSize: 9.5,
        color: 'var(--ink-secondary)',
        marginTop: 2,
        whiteSpace: 'nowrap',
        overflow: 'hidden',
        textOverflow: 'ellipsis'
      }}
    >
      {label}
    </div>
  </div>
);

const ControlFilterTile: React.FC<{
  title: string;
  subtitle: string;
  count: number;
  icon: React.ReactNode;
  accentColor: string;
  containerColor: string;
  selected: boolean;
  onClick: () => void;
}> = ({ title, subtitle, count, icon, accentColor, containerColor, selected, onClick }) => (
  <button
    type="button"
    onClick={onClick}
    style={{
      background: selected ? containerColor : 'var(--bg-secondary)',
      border: `${selected ? '1.5px' : '1px'} solid ${
        selected ? `color-mix(in srgb, ${accentColor} 70%, transparent)` : 'var(--surface-outline-subtle)'
      }`,
      borderRadius: 14,
      padding: '11px 12px',
      cursor: 'pointer',
      textAlign: 'left',
      color: 'inherit'
    }}
  >
    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
      <span style={{ color: selected ? accentColor : 'var(--ink-tertiary)', display: 'flex' }}>
        {icon}
      </span>
      <span
        className="font-headline"
        style={{
          background: selected ? `color-mix(in srgb, ${accentColor} 16%, transparent)` : 'var(--surface-card)',
          color: selected ? accentColor : 'var(--ink-secondary)',
          borderRadius: 999,
          padding: '2px 8px',
          fontSize: 12,
          fontWeight: 600
        }}
      >
        {count}
      </span>
    </div>
    <div
      style={{
        marginTop: 6,
        fontSize: 13,
        fontWeight: 600,
        color: selected ? 'var(--ink-primary)' : 'var(--ink-secondary)'
      }}
    >
      {title}
    </div>
    <div style={{ fontSize: 11.5, color: selected ? accentColor : 'var(--ink-tertiary)' }}>
      {subtitle}
    </div>
  </button>
);

export const PopularYouTubeVideoButtonCard: React.FC<{
  title: string;
  subtitle: string;
  href: string;
}> = ({ title, subtitle, href }) => (
  <a
    href={href}
    target="_blank"
    rel="noopener noreferrer"
    style={{
      display: 'flex',
      alignItems: 'center',
      gap: 10,
      width: '100%',
      padding: '12px',
      borderRadius: 12,
      background: 'color-mix(in srgb, var(--danger-container) 45%, transparent)',
      border: '1px solid color-mix(in srgb, var(--danger) 40%, transparent)',
      textDecoration: 'none',
      color: 'inherit'
    }}
  >
    <PlayCircle size={24} style={{ color: 'var(--danger)', flexShrink: 0 }} />
    <div style={{ flex: 1, minWidth: 0 }}>
      <div style={{ fontSize: 13.5, fontWeight: 600, color: 'var(--ink-primary)' }}>{title}</div>
      <div style={{ fontSize: 12, color: 'var(--ink-secondary)' }}>{subtitle}</div>
    </div>
    <ExternalLink size={17} style={{ color: 'var(--ink-secondary)', flexShrink: 0 }} />
  </a>
);

const GapDetailCard: React.FC<{
  subject: string;
  gap: MisconceptionGapDoc;
  questionText: string | null;
  savedNote: string;
  onUpdateStatus: (status: GapStatus) => void;
  onDelete: () => void;
  onSaveNote: (note: string) => void;
  onOpenInLab: () => void;
}> = ({
  subject,
  gap,
  questionText,
  savedNote,
  onUpdateStatus,
  onDelete,
  onSaveNote,
  onOpenInLab
}) => {
  const [editingNote, setEditingNote] = useState(false);
  const [noteDraft, setNoteDraft] = useState(savedNote);

  const statusMeta = GAP_STATUS_META[gap.status];
  const statusAccent =
    gap.status === 'active'
      ? 'var(--amber-bright)'
      : gap.status === 'repairing'
        ? 'var(--cyan-bright)'
        : 'var(--success)';
  const statusContainer =
    gap.status === 'active'
      ? 'var(--amber-container)'
      : gap.status === 'repairing'
        ? 'var(--cyan-container)'
        : 'var(--success-container)';

  return (
    <div
      style={{
        padding: '14px 0',
        borderTop: '1px solid var(--surface-outline-subtle)'
      }}
    >
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8 }}>
        <AccentTag
          text={statusMeta.displayLabel}
          accentColor={statusAccent}
          containerColor={statusContainer}
        />
        <div style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
          <AccentTag
            text={gap.source}
            accentColor="var(--ink-secondary)"
            containerColor="var(--surface-card)"
          />
          <button type="button" className="kokiz-icon-btn" onClick={onDelete} aria-label="Kaydı sil">
            <Trash2 size={17} style={{ color: 'var(--ink-tertiary)' }} />
          </button>
        </div>
      </div>

      <div className="font-headline" style={{ fontSize: 11.5, color: statusAccent, marginTop: 6 }}>
        Teşhis Edilen Kök Yanılgı
      </div>
      <h4 style={{ fontSize: 15, fontWeight: 600, color: 'var(--ink-primary)', marginTop: 3 }}>
        {gap.misconceptionName}
      </h4>

      {questionText && (
        <div
          className="kokiz-card"
          style={{ marginTop: 10, padding: 10, borderRadius: 12 }}
        >
          <div className="font-headline" style={{ fontSize: 11.5, color: 'var(--violet-bright)' }}>
            Takılınan Soru
          </div>
          <p style={{ fontSize: 12, color: 'var(--ink-primary)', marginTop: 4 }}>{questionText}</p>
        </div>
      )}

      <p style={{ fontSize: 12.5, color: 'var(--ink-secondary)', marginTop: 10 }}>
        <strong>Kök İpucu:</strong> {gap.rootHint}
      </p>
      <p style={{ fontSize: 12, color: 'var(--ink-tertiary)', marginTop: 6 }}>
        Hedef Kazanım: {gap.learningOutcome}
      </p>

      {gap.aiRepairSummary && (
        <div
          style={{
            marginTop: 8,
            background: 'var(--surface-card)',
            borderRadius: 10,
            padding: 10,
            fontSize: 12,
            color: 'var(--cyan-bright)'
          }}
        >
          {gap.aiRepairSummary}
        </div>
      )}

      <div style={{ marginTop: 12 }}>
        <PopularYouTubeVideoButtonCard
          title="Popüler YouTube Konu Anlatımı"
          subtitle={`${subject} • ${gap.topic} için en çok izlenen video anlatımını aç`}
          href={buildYouTubeSearchUrl(`${subject} ${gap.topic} ${gap.misconceptionName} konu anlatımı`)}
        />
      </div>

      {/* Personal Notes */}
      <div
        className="kokiz-card"
        style={{
          marginTop: 12,
          padding: 12,
          borderRadius: 12,
          borderColor: 'color-mix(in srgb, var(--violet) 25%, transparent)'
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 8 }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
            <NotebookPen size={16} style={{ color: 'var(--violet-bright)' }} />
            <span className="font-headline" style={{ fontSize: 12, fontWeight: 600, color: 'var(--violet-bright)' }}>
              Kişisel Notlarım
            </span>
          </div>
          {!editingNote && (
            <button
              type="button"
              onClick={() => {
                setNoteDraft(savedNote);
                setEditingNote(true);
              }}
              style={{
                border: 'none',
                background: 'transparent',
                color: 'var(--cyan-bright)',
                fontSize: 12,
                fontWeight: 600,
                cursor: 'pointer',
                padding: '6px 8px'
              }}
            >
              {savedNote.trim() ? 'Notu Düzenle' : 'Not Ekle'}
            </button>
          )}
        </div>

        {editingNote ? (
          <div style={{ marginTop: 8 }}>
            <textarea
              className="kokiz-textarea"
              rows={3}
              placeholder="Kendin için çözüm püf noktası, formül veya hatırlatma yaz..."
              value={noteDraft}
              onChange={(e) => setNoteDraft(e.target.value.slice(0, 1000))}
            />
            <div style={{ display: 'flex', gap: 8, marginTop: 8 }}>
              {savedNote.trim() && (
                <button
                  type="button"
                  onClick={() => {
                    onSaveNote('');
                    setNoteDraft('');
                    setEditingNote(false);
                  }}
                  className="kokiz-btn kokiz-btn-outline kokiz-btn-sm"
                  style={{ borderColor: 'color-mix(in srgb, var(--danger) 50%, transparent)', color: 'var(--danger)' }}
                >
                  Sil
                </button>
              )}
              <button
                type="button"
                onClick={() => {
                  setNoteDraft(savedNote);
                  setEditingNote(false);
                }}
                className="kokiz-btn kokiz-btn-outline kokiz-btn-sm"
                style={{ flex: 1 }}
              >
                Vazgeç
              </button>
              <button
                type="button"
                onClick={() => {
                  onSaveNote(noteDraft);
                  setEditingNote(false);
                }}
                className="kokiz-btn kokiz-btn-primary kokiz-btn-sm"
                style={{ flex: 1 }}
              >
                Kaydet
              </button>
            </div>
          </div>
        ) : savedNote.trim() ? (
          <p style={{ fontSize: 13.5, color: 'var(--ink-primary)', marginTop: 6 }}>{savedNote}</p>
        ) : (
          <p style={{ fontSize: 12, color: 'var(--ink-tertiary)', marginTop: 4 }}>
            Henüz bu eksik için kişisel bir not eklemedin.
          </p>
        )}
      </div>

      <hr className="kokiz-divider" style={{ margin: '12px 0 10px' }} />

      <div className="font-headline" style={{ fontSize: 11.5, color: 'var(--ink-tertiary)', marginBottom: 6 }}>
        Hedef ve Öncelik Durumu
      </div>

      <div className="kokiz-grid-3" style={{ gap: 6 }}>
        {(['active', 'repairing', 'repaired'] as GapStatus[]).map((st) => {
          const isCurrent = gap.status === st;
          const accent =
            st === 'active'
              ? 'var(--amber-bright)'
              : st === 'repairing'
                ? 'var(--cyan-bright)'
                : 'var(--success)';
          const container =
            st === 'active'
              ? 'var(--amber-container)'
              : st === 'repairing'
                ? 'var(--cyan-container)'
                : 'var(--success-container)';
          return (
            <button
              key={st}
              type="button"
              onClick={() => onUpdateStatus(st)}
              style={{
                minHeight: 48,
                borderRadius: 12,
                padding: '6px',
                background: isCurrent ? container : 'var(--surface-card)',
                border: `${isCurrent ? '1.5px' : '1px'} solid ${
                  isCurrent ? accent : 'var(--surface-outline-subtle)'
                }`,
                color: isCurrent ? accent : 'var(--ink-secondary)',
                fontFamily: 'Nunito, sans-serif',
                fontSize: 11.5,
                fontWeight: isCurrent ? 600 : 500,
                cursor: 'pointer'
              }}
            >
              {GAP_STATUS_META[st].displayLabel}
            </button>
          );
        })}
      </div>

      <button
        type="button"
        onClick={onOpenInLab}
        className="kokiz-btn kokiz-btn-outline"
        style={{
          width: '100%',
          marginTop: 8,
          borderColor: 'color-mix(in srgb, var(--cyan) 45%, transparent)'
        }}
      >
        <FlaskConical size={16} style={{ color: 'var(--cyan-bright)' }} />
        <span>kökiz Lab&apos;da Derin Analiz Et</span>
      </button>
    </div>
  );
};
