import React from 'react';
import {
  BookOpen,
  Box,
  Brain,
  FlaskConical,
  HelpCircle,
  Home,
  Layers,
  ListChecks,
  LogIn,
  LogOut,
  Menu,
  MessageSquare,
  Palette,
  Settings,
  User,
  X
} from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { GUEST_TRIAL_FEATURES, KokizDestination, KokizThemeMode, UserSubject } from '../types/kokiz';
import { isFirebaseWebConfigured } from '../services/firebase';

const NAV_ITEMS: Array<{ dest: KokizDestination; label: string; icon: React.ReactNode }> = [
  { dest: 'ana_menu', label: 'Ana Menü', icon: <Home size={18} /> },
  { dest: 'akis', label: 'Akış', icon: <Layers size={18} /> },
  { dest: 'kokiz_lab', label: 'kökiz Lab', icon: <FlaskConical size={18} /> },
  { dest: 'sahne_3d', label: '3D Lab', icon: <Box size={18} /> },
  { dest: 'fetih', label: 'Sinaptik', icon: <Brain size={18} /> },
  { dest: 'kokiz_sohbet', label: 'kökiz Sohbet', icon: <MessageSquare size={18} /> },
  { dest: 'eksiklerim', label: 'Eksiklerim', icon: <ListChecks size={18} /> },
  { dest: 'derslerim', label: 'Derslerim', icon: <BookOpen size={18} /> },
  { dest: 'kutuphane', label: 'Kütüphane', icon: <BookOpen size={18} /> },
  { dest: 'profil', label: 'Profil & Program', icon: <User size={18} /> },
  { dest: 'yardim_kvkk', label: 'Yardım / KVKK', icon: <HelpCircle size={18} /> },
  { dest: 'ayarlar', label: 'Ayarlar', icon: <Settings size={18} /> }
];

const THEME_LABELS: Record<KokizThemeMode, string> = {
  warm_linen: 'Sıcak Keten',
  pure_black: 'Tam Siyah',
  light: 'Aydınlık'
};

export const SidebarNav: React.FC<{ mobileOpen: boolean; onCloseMobile: () => void }> = ({
  mobileOpen,
  onCloseMobile
}) => {
  const { destination, navigate, isSignedIn, signInWithGoogle, signOutUser, gaps } = useKokiz();
  const activeGapCount = gaps.filter((g) => g.status === 'active').length;

  return (
    <aside className={`kokiz-sidebar ${mobileOpen ? 'mobile-open' : ''}`}>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 12 }}>
        <div>
          <div className="font-display" style={{ fontSize: 22, fontWeight: 800, color: 'var(--ink-primary)' }}>
            kökiz
          </div>
          <div style={{ fontSize: 11, color: 'var(--ink-tertiary)' }}>Yanılgıyı Teşhis Et, Onar</div>
        </div>
        {mobileOpen && (
          <button type="button" className="kokiz-btn kokiz-btn-ghost" onClick={onCloseMobile} aria-label="Menüyü Kapat">
            <X size={18} />
          </button>
        )}
      </div>

      <div style={{ flex: 1, display: 'flex', flexDirection: 'column', gap: 4 }}>
        {NAV_ITEMS.map((item) => (
          <button
            key={item.dest}
            type="button"
            className={`kokiz-nav-btn ${destination === item.dest ? 'active' : ''}`}
            onClick={() => {
              navigate(item.dest);
              onCloseMobile();
            }}
          >
            {item.icon}
            <span style={{ flex: 1 }}>{item.label}</span>
            {item.dest === 'eksiklerim' && activeGapCount > 0 && (
              <span
                className="kokiz-tag"
                style={{ background: 'var(--amber-container)', color: 'var(--amber-bright)' }}
              >
                {activeGapCount}
              </span>
            )}
          </button>
        ))}
      </div>

      <div style={{ borderTop: '1px solid var(--surface-outline-subtle)', paddingTop: 12 }}>
        {isSignedIn ? (
          <button type="button" className="kokiz-btn kokiz-btn-outline" style={{ width: '100%' }} onClick={signOutUser}>
            <LogOut size={16} />
            Güvenli Çıkış
          </button>
        ) : (
          <button type="button" className="kokiz-btn kokiz-btn-primary" style={{ width: '100%' }} onClick={signInWithGoogle}>
            <LogIn size={16} />
            Google ile Giriş Yap
          </button>
        )}
      </div>
    </aside>
  );
};

export const TopBar: React.FC<{ onOpenMobileNav: () => void }> = ({ onOpenMobileNav }) => {
  const { destination, prefs, setThemeMode, isSignedIn } = useKokiz();
  const title = NAV_ITEMS.find((n) => n.dest === destination)?.label ?? 'kökiz';

  const cycleTheme = () => {
    const next: KokizThemeMode =
      prefs.themeMode === 'warm_linen' ? 'pure_black' : prefs.themeMode === 'pure_black' ? 'light' : 'warm_linen';
    setThemeMode(next);
  };

  return (
    <header className="kokiz-topbar">
      <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
        <button
          type="button"
          className="kokiz-btn kokiz-btn-outline kokiz-mobile-only"
          onClick={onOpenMobileNav}
          aria-label="Gezinme Menüsü"
        >
          <Menu size={18} />
        </button>
        <div>
          <div className="font-display" style={{ fontSize: 18, fontWeight: 700 }}>
            {title}
          </div>
          <div style={{ fontSize: 12, color: 'var(--ink-tertiary)' }}>
            {isSignedIn ? 'Bulut Eşleme Açık' : 'Misafir Deneme Modu'}
          </div>
        </div>
      </div>

      <button type="button" className="kokiz-btn kokiz-btn-outline" onClick={cycleTheme}>
        <Palette size={16} />
        <span>Tema: {THEME_LABELS[prefs.themeMode]}</span>
      </button>
    </header>
  );
};

export const AiDisclaimerStrip: React.FC = () => (
  <div
    style={{
      fontSize: 12,
      color: 'var(--ink-tertiary)',
      borderTop: '1px solid var(--surface-outline-subtle)',
      paddingTop: 10,
      marginTop: 12
    }}
  >
    Yapay zekâ hata yapabilir; önerilen adımları ders kaynaklarınla doğrula. Ad, soyad ve e-posta gönderilmez.
  </div>
);

export const GuestLimitModal: React.FC = () => {
  const { activeGuestLimitPrompt, dismissGuestLimitPrompt, signInWithGoogle } = useKokiz();
  if (!activeGuestLimitPrompt) return null;
  const info = GUEST_TRIAL_FEATURES[activeGuestLimitPrompt];

  return (
    <div className="kokiz-modal-backdrop" role="dialog" aria-modal="true">
      <div className="kokiz-modal">
        <span className="kokiz-tag" style={{ background: 'var(--cyan-container)', color: 'var(--cyan-bright)' }}>
          DENEYİMLENEN ARAÇ: {info.displayName}
        </span>
        <h2 style={{ fontSize: 22, marginTop: 12 }}>Ücretsiz deneme hakkın tamamlandı</h2>
        <p style={{ color: 'var(--ink-secondary)', fontSize: 14, lineHeight: 1.5 }}>
          Google hesabınla giriş yaparak Akış, Hızlı Tarama, kökiz Lab, 3D Lab, Sinaptik ve kökiz Sohbet araçlarını
          sınırsız kullanabilir ve Android uygulamanla verilerini eşleyebilirsin.
        </p>
        {!isFirebaseWebConfigured && (
          <p style={{ color: 'var(--amber-bright)', fontSize: 12 }}>
            Not: Canlı Google girişi için web/.env dosyasında Firebase Web anahtarlarını tanımlaman gerekir.
          </p>
        )}
        <div style={{ display: 'flex', gap: 10, marginTop: 18 }}>
          <button type="button" className="kokiz-btn kokiz-btn-primary" style={{ flex: 1 }} onClick={signInWithGoogle}>
            Google ile Giriş Yap
          </button>
          <button type="button" className="kokiz-btn kokiz-btn-outline" onClick={dismissGuestLimitPrompt}>
            Kapat
          </button>
        </div>
      </div>
    </div>
  );
};

const CHART_PALETTE = ['var(--violet)', 'var(--cyan)', 'var(--amber)', 'var(--success)', 'var(--danger)'];

export const StudyPieChart: React.FC<{ subjects: UserSubject[] }> = ({ subjects }) => {
  const active = subjects.filter((s) => s.studyHours > 0);
  const total = active.reduce((sum, s) => sum + s.studyHours, 0);

  if (total <= 0) {
    return (
      <div className="kokiz-card-muted" style={{ textAlign: 'center', padding: 24 }}>
        <div className="font-display" style={{ fontSize: 24, fontWeight: 700 }}>
          0,0 sa
        </div>
        <div style={{ fontSize: 13, color: 'var(--ink-tertiary)', marginTop: 4 }}>
          Henüz çalışma süresi kaydedilmedi. Akış, Lab veya Derslerim üzerinden süre ekledikçe grafik güncellenir.
        </div>
      </div>
    );
  }

  let cumulative = 0;
  const size = 160;
  const cx = 80;
  const cy = 80;
  const r = 60;
  const circumference = 2 * Math.PI * r;

  return (
    <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', gap: 24 }}>
      <svg width={size} height={size} viewBox={`0 0 ${size} ${size}`} aria-label="Ders Çalışma Dağılımı">
        <circle cx={cx} cy={cy} r={r} fill="none" stroke="var(--surface-outline-subtle)" strokeWidth={22} />
        {active.map((sub) => {
          const frac = sub.studyHours / total;
          const dash = frac * circumference;
          const offset = -cumulative * circumference;
          cumulative += frac;
          return (
            <circle
              key={sub.id}
              cx={cx}
              cy={cy}
              r={r}
              fill="none"
              stroke={CHART_PALETTE[sub.colorIndex % CHART_PALETTE.length]}
              strokeWidth={22}
              strokeDasharray={`${dash} ${circumference - dash}`}
              strokeDashoffset={offset}
              transform={`rotate(-90 ${cx} ${cy})`}
            />
          );
        })}
        <text x={cx} y={cy - 4} textAnchor="middle" fill="var(--ink-primary)" fontSize="18" fontWeight="700">
          {total.toFixed(1).replace('.', ',')} sa
        </text>
        <text x={cx} y={cy + 14} textAnchor="middle" fill="var(--ink-tertiary)" fontSize="11">
          Toplam
        </text>
      </svg>

      <div style={{ flex: 1, minWidth: 200, display: 'flex', flexDirection: 'column', gap: 8 }}>
        {active.map((sub) => {
          const pct = Math.round((sub.studyHours / total) * 100);
          return (
            <div key={sub.id} style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', fontSize: 13 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <span
                  style={{
                    width: 10,
                    height: 10,
                    borderRadius: 999,
                    background: CHART_PALETTE[sub.colorIndex % CHART_PALETTE.length]
                  }}
                />
                <span>{sub.name}</span>
              </div>
              <span className="font-mono" style={{ color: 'var(--ink-secondary)' }}>
                {sub.studyHours.toFixed(1).replace('.', ',')} sa (%{pct})
              </span>
            </div>
          );
        })}
      </div>
    </div>
  );
};
