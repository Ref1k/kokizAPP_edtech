import React from 'react';
import { ArrowRight, Camera, Hand, PieChart, User } from 'lucide-react';
import { SubjectProgressSummary, UserSubject } from '../types/kokiz';

export function subjectPieColor(colorIndex: number): string {
  const idx = ((colorIndex % 6) + 6) % 6;
  switch (idx) {
    case 0:
      return 'var(--violet-bright)';
    case 1:
      return 'var(--cyan-bright)';
    case 2:
      return 'var(--amber-bright)';
    case 3:
      return 'var(--success)';
    case 4:
      return 'var(--violet)';
    default:
      return 'var(--cyan)';
  }
}

export function formatTrDecimal(value: number): string {
  return value.toFixed(1).replace('.', ',');
}

export const ProfileAvatarCircle: React.FC<{
  avatarUri: string | null;
  initials: string;
  size?: number;
  showEditBadge?: boolean;
  onClick?: () => void;
}> = ({ avatarUri, initials, size = 76, showEditBadge = false, onClick }) => {
  const Tag = onClick ? 'button' : 'div';
  return (
    <Tag
      {...(onClick ? { type: 'button' as const, onClick } : {})}
      style={{
        position: 'relative',
        width: size,
        height: size,
        padding: 0,
        border: 'none',
        background: 'transparent',
        cursor: onClick ? 'pointer' : 'default',
        flexShrink: 0,
        display: 'inline-flex',
        alignItems: 'center',
        justifyContent: 'center'
      }}
    >
      <div
        style={{
          width: '100%',
          height: '100%',
          borderRadius: '50%',
          overflow: 'hidden',
          background: 'var(--violet-container)',
          border: '2px solid color-mix(in srgb, var(--violet) 55%, transparent)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center'
        }}
      >
        {avatarUri ? (
          <img
            src={avatarUri}
            alt="Profil fotoğrafı"
            style={{ width: '100%', height: '100%', objectFit: 'cover' }}
          />
        ) : initials.trim() ? (
          <span
            className="font-headline"
            style={{
              fontSize: size >= 60 ? 19 : Math.max(11, Math.round(size * 0.4)),
              fontWeight: 700,
              color: 'var(--violet-bright)'
            }}
          >
            {initials.toUpperCase()}
          </span>
        ) : (
          <User size={Math.round(size * 0.56)} style={{ color: 'var(--violet-bright)' }} />
        )}
      </div>

      {showEditBadge && (
        <span
          style={{
            position: 'absolute',
            right: 0,
            bottom: 0,
            width: 28,
            height: 28,
            borderRadius: '50%',
            background: 'var(--violet)',
            border: '2px solid var(--surface-card)',
            color: '#ffffff',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center'
          }}
        >
          <Camera size={14} />
        </span>
      )}
    </Tag>
  );
};

export const SubjectStatusBarCard: React.FC<{ summary: SubjectProgressSummary }> = ({ summary }) => {
  const lower = summary.subject.toLowerCase();
  const subjectAccent =
    lower === 'matematik'
      ? 'var(--violet-bright)'
      : lower === 'fizik'
        ? 'var(--cyan-bright)'
        : lower === 'kimya'
          ? 'var(--amber-bright)'
          : lower === 'biyoloji'
            ? 'var(--success)'
            : 'var(--violet-bright)';

  const r = 24;
  const circ = 2 * Math.PI * r;
  const fraction = Math.max(0.03, summary.masteryPercent / 100);
  const dash = circ * fraction;

  const totalSeg = Math.max(1, summary.repairedGaps + summary.repairingGaps + summary.activeGaps);
  const pctRepaired = (summary.repairedGaps / totalSeg) * 100;
  const pctRepairing = (summary.repairingGaps / totalSeg) * 100;
  const pctActive = (summary.activeGaps / totalSeg) * 100;

  return (
    <div
      className="kokiz-card"
      style={{ borderColor: `color-mix(in srgb, ${subjectAccent} 30%, transparent)` }}
    >
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 12 }}>
        <div style={{ flex: 1, minWidth: 0 }}>
          <h3 style={{ fontSize: 18, fontWeight: 600, color: 'var(--ink-primary)' }}>
            {summary.subject}
          </h3>
          <p style={{ fontSize: 12, color: 'var(--ink-tertiary)', marginTop: 3 }}>
            Çözülen: {summary.solvedQuestions}/{Math.max(summary.totalQuestions, 1)} • Program:{' '}
            {summary.completedProgramSlots}/{summary.totalProgramSlots}
          </p>
        </div>

        {/* Radial Mastery Ring */}
        <div style={{ position: 'relative', width: 58, height: 58, flexShrink: 0 }}>
          <svg width={58} height={58} viewBox="0 0 58 58">
            <circle
              cx={29}
              cy={29}
              r={r}
              fill="none"
              stroke="var(--surface-highlight)"
              strokeWidth={6}
            />
            <circle
              cx={29}
              cy={29}
              r={r}
              fill="none"
              stroke={subjectAccent}
              strokeWidth={6}
              strokeLinecap="round"
              strokeDasharray={`${dash} ${circ}`}
              transform="rotate(-90 29 29)"
            />
          </svg>
          <span
            className="font-headline"
            style={{
              position: 'absolute',
              inset: 0,
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              fontSize: 12,
              fontWeight: 700,
              color: 'var(--ink-primary)'
            }}
          >
            %{summary.masteryPercent}
          </span>
        </div>
      </div>

      <div style={{ height: 14 }} />

      {/* Multi-segment horizontal bar */}
      <div
        style={{
          width: '100%',
          height: 12,
          borderRadius: 6,
          background: 'var(--surface-highlight)',
          overflow: 'hidden',
          display: 'flex'
        }}
      >
        {summary.totalGaps === 0 ? (
          <div
            style={{
              width: `${Math.max(12, summary.masteryPercent)}%`,
              height: '100%',
              background: 'var(--success)',
              borderRadius: 6
            }}
          />
        ) : (
          <>
            {pctRepaired > 0 && (
              <div style={{ width: `${pctRepaired}%`, height: '100%', background: 'var(--success)' }} />
            )}
            {pctRepairing > 0 && (
              <div style={{ width: `${pctRepairing}%`, height: '100%', background: 'var(--cyan)' }} />
            )}
            {pctActive > 0 && (
              <div style={{ width: `${pctActive}%`, height: '100%', background: 'var(--amber)' }} />
            )}
          </>
        )}
      </div>

      <div style={{ height: 12 }} />

      <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: 8 }}>
        <StatusLegendDot label={`Onarıldı: ${summary.repairedGaps}`} color="var(--success)" />
        <StatusLegendDot label={`Onarılıyor: ${summary.repairingGaps}`} color="var(--cyan)" />
        <StatusLegendDot label={`Aktif: ${summary.activeGaps}`} color="var(--amber)" />
      </div>
    </div>
  );
};

const StatusLegendDot: React.FC<{ label: string; color: string }> = ({ label, color }) => (
  <div style={{ display: 'inline-flex', alignItems: 'center', gap: 6 }}>
    <span style={{ width: 8, height: 8, borderRadius: '50%', background: color, flexShrink: 0 }} />
    <span className="font-headline" style={{ fontSize: 11.5, color: 'var(--ink-secondary)' }}>
      {label}
    </span>
  </div>
);

/**
 * Exact 1-to-1 port of Android SubjectPieStatusCard (SubjectStatusComponents.kt)
 */
export const SubjectPieStatusCard: React.FC<{
  subjects: UserSubject[];
  onOpenDerslerim: () => void;
  showTouchHint?: boolean;
}> = ({ subjects, onOpenDerslerim, showTouchHint = true }) => {
  const totalHours = subjects.reduce((sum, s) => sum + Math.max(0, s.studyHours), 0);
  const hasRecordedHours = totalHours > 0.0001;

  const size = 132;
  const strokeWidth = 22;
  const r = (size - strokeWidth) / 2;
  const cx = size / 2;
  const cy = size / 2;
  const circ = 2 * Math.PI * r;

  const activeSliceCount = subjects.filter((s) => s.studyHours > 0).length;
  const gapPx = activeSliceCount > 1 ? (3 / 360) * circ : 0;

  let cumulativeFraction = 0;
  const slices =
    hasRecordedHours && subjects.length > 0
      ? subjects
          .filter((s) => s.studyHours > 0)
          .map((subj) => {
            const frac = subj.studyHours / totalHours;
            const rawLen = frac * circ;
            const len = Math.max(4, rawLen - gapPx);
            const startAngleDeg = -90 + cumulativeFraction * 360;
            cumulativeFraction += frac;
            return {
              id: subj.id,
              color: subjectPieColor(subj.colorIndex),
              len,
              startAngleDeg
            };
          })
      : [];

  const innerContent = (
    <>
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          gap: 10
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: 12, flex: 1, minWidth: 0 }}>
          <div
            style={{
              width: 38,
              height: 38,
              borderRadius: 11,
              background: 'var(--cyan-container)',
              color: 'var(--cyan-bright)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              flexShrink: 0
            }}
          >
            <PieChart size={20} />
          </div>
          <div style={{ minWidth: 0 }}>
            <div style={{ fontSize: 15, fontWeight: 600, color: 'var(--ink-primary)' }}>
              Ders Çalışma Dağılımı
            </div>
            <div style={{ fontSize: 12, color: 'var(--ink-tertiary)' }}>
              {subjects.length === 0
                ? 'Henüz aktif ders yok • Toplam 0,0 saat'
                : `${subjects.length} aktif ders • Toplam ${formatTrDecimal(totalHours)} saat`}
            </div>
          </div>
        </div>

        {showTouchHint && (
          <div
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: 4,
              background: 'var(--violet-container)',
              color: 'var(--violet-bright)',
              borderRadius: 12,
              padding: '6px 10px',
              fontSize: 11.5,
              fontWeight: 600,
              flexShrink: 0
            }}
          >
            <span>Derslerim</span>
            <ArrowRight size={14} />
          </div>
        )}
      </div>

      <div style={{ height: 18 }} />

      <div style={{ display: 'flex', alignItems: 'center', gap: 18, flexWrap: 'wrap' }}>
        <div style={{ position: 'relative', width: size, height: size, flexShrink: 0 }}>
          <svg width={size} height={size} viewBox={`0 0 ${size} ${size}`}>
            <circle
              cx={cx}
              cy={cy}
              r={r}
              fill="none"
              stroke="var(--surface-highlight)"
              strokeWidth={strokeWidth}
            />
            {slices.map((slice) => (
              <circle
                key={slice.id}
                cx={cx}
                cy={cy}
                r={r}
                fill="none"
                stroke={slice.color}
                strokeWidth={strokeWidth}
                strokeDasharray={`${slice.len} ${circ}`}
                transform={`rotate(${slice.startAngleDeg} ${cx} ${cy})`}
              />
            ))}
          </svg>
          <div
            style={{
              position: 'absolute',
              inset: 0,
              display: 'flex',
              flexDirection: 'column',
              alignItems: 'center',
              justifyContent: 'center'
            }}
          >
            <span
              style={{ fontSize: 15, fontWeight: 700, color: 'var(--ink-primary)' }}
              data-testid="pie_chart_total_hours"
            >
              {formatTrDecimal(totalHours)} sa
            </span>
            <span className="font-headline" style={{ fontSize: 11.5, color: 'var(--ink-tertiary)' }}>
              Toplam
            </span>
          </div>
        </div>

        <div
          style={{
            flex: 1,
            minWidth: 170,
            display: 'flex',
            flexDirection: 'column',
            gap: 8
          }}
        >
          {!hasRecordedHours && (
            <>
              <div
                style={{ fontSize: 14, fontWeight: 500, color: 'var(--ink-primary)' }}
                data-testid="pie_chart_empty_message"
              >
                Henüz çalışma süresi kaydedilmedi
              </div>
              <div style={{ fontSize: 12, color: 'var(--ink-tertiary)' }}>
                {subjects.length === 0
                  ? 'Derslerim sekmesinden ders ekleyip süreni kaydedebilirsin.'
                  : "Derslerim'den süre ekleyerek veya modüllerde çalışarak grafiği canlandır."}
              </div>
            </>
          )}
          {subjects.map((subj) => {
            const sliceColor =
              hasRecordedHours && subj.studyHours > 0
                ? subjectPieColor(subj.colorIndex)
                : 'var(--surface-outline)';
            const percent = hasRecordedHours ? Math.round((subj.studyHours / totalHours) * 100) : 0;
            return (
              <div
                key={subj.id}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  gap: 8
                }}
              >
                <div style={{ display: 'flex', alignItems: 'center', gap: 8, minWidth: 0, flex: 1 }}>
                  <span
                    style={{
                      width: 10,
                      height: 10,
                      borderRadius: '50%',
                      background: sliceColor,
                      flexShrink: 0
                    }}
                  />
                  <span
                    style={{
                      fontSize: 12,
                      fontWeight: 500,
                      color: 'var(--ink-primary)',
                      whiteSpace: 'nowrap',
                      overflow: 'hidden',
                      textOverflow: 'ellipsis'
                    }}
                  >
                    {subj.name}
                  </span>
                </div>
                <span
                  className="font-headline"
                  style={{ fontSize: 11.5, color: 'var(--ink-secondary)', flexShrink: 0 }}
                >
                  {formatTrDecimal(subj.studyHours)} sa (%{percent})
                </span>
              </div>
            );
          })}
        </div>
      </div>

      {showTouchHint && (
        <div
          style={{
            marginTop: 14,
            background: 'var(--bg-secondary)',
            border: '1px solid var(--surface-outline-subtle)',
            borderRadius: 12,
            padding: '9px 12px',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            gap: 8,
            color: 'var(--cyan-bright)',
            fontSize: 12,
            fontWeight: 600
          }}
        >
          <Hand size={15} />
          <span>Ders detayları ve ders yönetimi için dokun</span>
        </div>
      )}
    </>
  );

  if (showTouchHint) {
    return (
      <button
        type="button"
        onClick={onOpenDerslerim}
        className="kokiz-card kokiz-clickable-card"
        style={{ borderColor: 'color-mix(in srgb, var(--cyan) 35%, transparent)' }}
        data-testid="home_pie_status_card"
      >
        {innerContent}
      </button>
    );
  }

  return (
    <div
      className="kokiz-card"
      style={{ borderColor: 'color-mix(in srgb, var(--cyan) 35%, transparent)' }}
      data-testid="derslerim_pie_status_card"
    >
      {innerContent}
    </div>
  );
};
