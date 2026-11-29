import React, { useState } from 'react';
import {
  Activity,
  ArrowLeft,
  ArrowRight,
  BookOpen,
  Box,
  Check,
  ExternalLink,
  Eye,
  EyeOff,
  FlaskConical,
  HelpCircle,
  Home,
  Lock,
  LogIn,
  LogOut,
  Menu,
  MessageSquare,
  Moon,
  Palette,
  PieChart,
  School,
  Settings,
  Shield,
  ShieldCheck,
  Sun,
  Target,
  User,
  UserPlus,
  X,
  Zap
} from 'lucide-react';
import {
  AuthSheetTab,
  DESTINATION_LABELS,
  EDUCATION_LEVEL_LABELS,
  EducationLevel,
  KOKIZ_DRAWER_DESTINATIONS,
  KokizDestination,
  KokizThemeMode,
  LegalDocumentType,
  LocalMemberProfile,
  THEME_LABELS
} from '../types/kokiz';
import { AiTransparencyBadge } from './LegalSecurity';
import { ProfileAvatarCircle } from './SubjectStatus';
import vortexArt from '../assets/kokiz_vortex_art.jpg';
import milkwayGif from '../assets/milkwayy.gif';
import kokizWordmarkPng from '../assets/kökizyazısı.png';

export const KokizWordmarkImg: React.FC<{
  height?: number;
  testId?: string;
  className?: string;
}> = ({ height = 44, testId, className = '' }) => (
  <span className={`kokiz-wordmark-wrap ${className}`} data-testid={testId}>
    <img
      src={kokizWordmarkPng}
      alt="kökiz"
      className="kokiz-wordmark-img"
      style={{ height }}
    />
  </span>
);

export const AccentTag: React.FC<{
  text: string;
  accentColor: string;
  containerColor: string;
}> = ({ text, accentColor, containerColor }) => (
  <span
    className="kokiz-tag"
    style={{
      background: containerColor,
      color: accentColor,
      border: `1px solid color-mix(in srgb, ${accentColor} 22%, transparent)`
    }}
  >
    {text}
  </span>
);

export const AiDisclaimerStrip: React.FC = () => <AiTransparencyBadge compact />;

export const KokizBackdrop: React.FC<{ children: React.ReactNode }> = ({ children }) => (
  <div className="kokiz-backdrop">
    <div className="kokiz-depth-layer" aria-hidden="true">
      <img src={milkwayGif} alt="" className="kokiz-gif-backdrop-img" />
      <img src={vortexArt} alt="" className="kokiz-depth-vortex-img" />
      <div className="kokiz-depth-scrim" />
    </div>
    <div className="kokiz-backdrop-content">{children}</div>
  </div>
);

export const KokizTopBar: React.FC<{
  currentDestination: KokizDestination;
  themeMode: KokizThemeMode;
  isSignedIn: boolean;
  memberBadgeLabel: string;
  avatarUri: string | null;
  memberInitials: string;
  canGoBack: boolean;
  canGoForward: boolean;
  onGoBack: () => void;
  onGoForward: () => void;
  onOpenDrawer: () => void;
  onToggleTheme: () => void;
  onOpenProfileClick: () => void;
  onSignUpClick: () => void;
  onSignInClick: () => void;
}> = ({
  currentDestination,
  themeMode,
  isSignedIn,
  memberBadgeLabel,
  avatarUri,
  memberInitials,
  canGoBack,
  canGoForward,
  onGoBack,
  onGoForward,
  onOpenDrawer,
  onToggleTheme,
  onOpenProfileClick,
  onSignUpClick,
  onSignInClick
}) => {
  const themeIcon =
    themeMode === 'warm_linen' ? (
      <Palette size={20} style={{ color: 'var(--violet)' }} />
    ) : themeMode === 'pure_black' ? (
      <Moon size={20} style={{ color: 'var(--amber-bright)' }} />
    ) : (
      <Sun size={20} style={{ color: 'var(--cyan-bright)' }} />
    );

  const breadcrumbLabel =
    currentDestination === 'kokiz_lab'
      ? 'Lab'
      : currentDestination === 'kokiz_sohbet'
        ? 'Sohbet'
        : DESTINATION_LABELS[currentDestination];

  return (
    <header className="kokiz-topbar">
      <div className="kokiz-topbar-inner">
        <div style={{ display: 'flex', alignItems: 'center', gap: 4, minWidth: 0, flex: 1 }}>
          <button
            type="button"
            className="kokiz-icon-btn"
            onClick={onOpenDrawer}
            aria-label="Menüyü aç"
            data-testid="drawer_menu_button"
          >
            <Menu size={22} />
          </button>

          <div className="kokiz-nav-pair" role="group" aria-label="Sayfa gezinme kontrolleri">
            <button
              type="button"
              className="kokiz-nav-step-btn"
              onClick={onGoBack}
              disabled={!canGoBack}
              aria-label="Geri git"
              title="Geri"
              data-testid="nav_back_button"
            >
              <ArrowLeft size={16} />
            </button>
            <button
              type="button"
              className="kokiz-nav-step-btn"
              onClick={onGoForward}
              disabled={!canGoForward}
              aria-label="İleri git"
              title="İleri"
              data-testid="nav_forward_button"
            >
              <ArrowRight size={16} />
            </button>
          </div>

          <div
            style={{
              display: 'flex',
              alignItems: 'center',
              gap: 6,
              minWidth: 0,
              overflow: 'hidden',
              marginLeft: 2
            }}
          >
            <KokizWordmarkImg height={currentDestination === 'ana_menu' ? 23 : 19} />
            {currentDestination !== 'ana_menu' && (
              <>
                <span
                  className="font-mono"
                  style={{ color: 'var(--ink-tertiary)', fontSize: 13, flexShrink: 0 }}
                >
                  /
                </span>
                <span
                  className="font-headline"
                  style={{
                    fontSize: 14.5,
                    lineHeight: '22px',
                    fontWeight: 600,
                    color: 'var(--ink-primary)',
                    whiteSpace: 'nowrap',
                    overflow: 'hidden',
                    textOverflow: 'ellipsis'
                  }}
                >
                  {breadcrumbLabel}
                </span>
              </>
            )}
          </div>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: 6, flexShrink: 0 }}>
          <button
            type="button"
            className="kokiz-icon-btn"
            onClick={onToggleTheme}
            aria-label={`Tema değiştir: ${THEME_LABELS[themeMode]}`}
            title={`Tema: ${THEME_LABELS[themeMode]}`}
            data-testid="top_theme_toggle"
          >
            {themeIcon}
          </button>

          {isSignedIn ? (
            <button
              type="button"
              onClick={onOpenProfileClick}
              data-testid="member_status_button"
              style={{
                display: 'inline-flex',
                alignItems: 'center',
                gap: 6,
                minHeight: 40,
                padding: '4px 10px',
                borderRadius: 8,
                border: '1px solid color-mix(in srgb, var(--cyan) 45%, transparent)',
                background: 'transparent',
                color: 'var(--cyan-bright)',
                fontFamily: 'Plus Jakarta Sans, sans-serif',
                fontSize: 13,
                fontWeight: 600,
                cursor: 'pointer'
              }}
            >
              <ProfileAvatarCircle
                avatarUri={avatarUri}
                initials={memberInitials}
                size={24}
              />
              <span style={{ maxWidth: 110, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                {memberBadgeLabel}
              </span>
            </button>
          ) : (
            <>
              {currentDestination !== 'ana_menu' && (
                <button
                  type="button"
                  className="kokiz-icon-btn"
                  onClick={onOpenProfileClick}
                  aria-label="Profili aç"
                  data-testid="top_profile_button"
                >
                  <ProfileAvatarCircle avatarUri={avatarUri} initials="" size={30} />
                </button>
              )}
              <button
                type="button"
                onClick={onSignUpClick}
                className="kokiz-btn kokiz-btn-primary kokiz-btn-sm"
                data-testid="top_sign_up_button"
              >
                Üye Ol
              </button>
              <button
                type="button"
                onClick={onSignInClick}
                className="kokiz-btn kokiz-btn-outline kokiz-btn-sm"
                data-testid="top_sign_in_button"
              >
                Giriş Yap
              </button>
            </>
          )}
        </div>
      </div>
    </header>
  );
};

function drawerIconFor(dest: KokizDestination): { icon: React.ReactNode; accent: string } {
  switch (dest) {
    case 'ayarlar':
      return { icon: <Settings size={20} />, accent: 'var(--ink-secondary)' };
    case 'ana_menu':
      return { icon: <Home size={20} />, accent: 'var(--violet-bright)' };
    case 'derslerim':
      return { icon: <PieChart size={20} />, accent: 'var(--cyan-bright)' };
    case 'profil':
      return { icon: <User size={20} />, accent: 'var(--cyan-bright)' };
    case 'akis':
      return { icon: <Activity size={20} />, accent: 'var(--violet)' };
    case 'kokiz_lab':
      return { icon: <FlaskConical size={20} />, accent: 'var(--cyan)' };
    case 'sahne_3d':
      return { icon: <Box size={20} />, accent: 'var(--cyan-bright)' };
    case 'kokiz_sohbet':
      return { icon: <MessageSquare size={20} />, accent: 'var(--violet-bright)' };
    case 'eksiklerim':
      return { icon: <Target size={20} />, accent: 'var(--amber)' };
    case 'fetih':
      return { icon: <Zap size={20} />, accent: 'var(--amber-bright)' };
    case 'kutuphane':
      return { icon: <BookOpen size={20} />, accent: 'var(--cyan-bright)' };
    case 'yardim_kvkk':
    default:
      return { icon: <HelpCircle size={20} />, accent: 'var(--ink-secondary)' };
  }
}

export const KokizDrawerSheet: React.FC<{
  open: boolean;
  currentDestination: KokizDestination;
  isSignedIn: boolean;
  localMember: LocalMemberProfile | null;
  isCloudSynced: boolean;
  activeGapCount: number;
  onSelectDestination: (dest: KokizDestination) => void;
  onOpenAuthSheet: () => void;
  onClose: () => void;
}> = ({
  open,
  currentDestination,
  isSignedIn,
  localMember,
  isCloudSynced,
  activeGapCount,
  onSelectDestination,
  onOpenAuthSheet,
  onClose
}) => {
  if (!open) return null;

  const memberSubLabel = localMember
    ? `${localMember.firstName} ${localMember.lastName}`
    : isCloudSynced
      ? 'Bulut Üyeliği Aktif'
      : 'Misafir Deneme Modu';

  return (
    <div
      className="kokiz-drawer-backdrop"
      onClick={onClose}
      role="dialog"
      aria-modal="true"
      aria-label="Navigasyon Menüsü"
    >
      <aside className="kokiz-drawer" onClick={(e) => e.stopPropagation()} data-testid="kokiz_navigation_drawer">
        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            gap: 8
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', gap: 12, minWidth: 0 }}>
            <div style={{ minWidth: 0 }}>
              <KokizWordmarkImg height={28} />
              <div
                className="kokiz-eyebrow"
                style={{
                  fontSize: 10,
                  marginTop: 4,
                  color: isSignedIn ? 'var(--cyan-bright)' : 'var(--amber-bright)',
                  whiteSpace: 'nowrap',
                  overflow: 'hidden',
                  textOverflow: 'ellipsis'
                }}
              >
                {memberSubLabel}
              </div>
            </div>
          </div>

          <button
            type="button"
            className="kokiz-icon-btn"
            onClick={onClose}
            aria-label="Menüyü kapat"
          >
            <X size={20} style={{ color: 'var(--ink-tertiary)' }} />
          </button>
        </div>

        <hr className="kokiz-divider" style={{ margin: '14px 0' }} />

        <nav style={{ display: 'flex', flexDirection: 'column' }}>
          {KOKIZ_DRAWER_DESTINATIONS.map((item) => {
            const selected = currentDestination === item.id;
            const { icon, accent } = drawerIconFor(item.id);
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => {
                  onSelectDestination(item.id);
                  onClose();
                }}
                className={`kokiz-drawer-item ${selected ? 'active' : ''}`}
                data-testid={`drawer_item_${item.id}`}
              >
                <span
                  style={{
                    color: selected ? 'var(--violet-bright)' : accent,
                    display: 'flex',
                    flexShrink: 0
                  }}
                >
                  {icon}
                </span>
                <span style={{ flex: 1, display: 'inline-flex', alignItems: 'center', gap: 6, minWidth: 0, overflow: 'hidden' }}>
                  {item.id === 'kokiz_lab' ? (
                    <>
                      <KokizWordmarkImg height={15} />
                      <span>Lab</span>
                    </>
                  ) : item.id === 'kokiz_sohbet' ? (
                    <>
                      <KokizWordmarkImg height={15} />
                      <span>Sohbet</span>
                    </>
                  ) : (
                    <span style={{ whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                      {item.label}
                    </span>
                  )}
                </span>
                {item.id === 'eksiklerim' && activeGapCount > 0 && (
                  <span
                    className="font-mono"
                    style={{
                      background: 'var(--amber-container)',
                      color: 'var(--amber-bright)',
                      borderRadius: 6,
                      padding: '2px 7px',
                      fontSize: 11,
                      fontWeight: 600
                    }}
                  >
                    {activeGapCount}
                  </span>
                )}
              </button>
            );
          })}
        </nav>

        <hr className="kokiz-divider" style={{ margin: '16px 0' }} />

        <div
          className="kokiz-card"
          style={{ padding: 14, borderRadius: 10 }}
        >
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <Shield size={18} style={{ color: 'var(--cyan-bright)' }} />
            <span style={{ fontSize: 13, fontWeight: 600, color: 'var(--ink-primary)' }}>
              {isSignedIn ? 'Sınırsız Üyelik Aktif' : 'Ücretsiz Üyelik'}
            </span>
          </div>
          <p style={{ fontSize: 12, lineHeight: '18px', color: 'var(--ink-tertiary)', marginTop: 6 }}>
            {isSignedIn
              ? 'Tüm araçlara sınırsız erişimin açık. Yapay zekâya kişisel adın ve e-postan asla gönderilmez.'
              : 'Misafir olarak her aracı 1 kez deneyebilir, ücretsiz üye olarak sınırsız devam edebilirsin.'}
          </p>
          <button
            type="button"
            onClick={() => {
              onClose();
              onOpenAuthSheet();
            }}
            className="kokiz-btn kokiz-btn-outline"
            style={{
              width: '100%',
              marginTop: 12,
              borderColor: 'color-mix(in srgb, var(--violet) 50%, transparent)'
            }}
            data-testid="drawer_auth_button"
          >
            {isSignedIn ? (
              <LogOut size={18} style={{ color: 'var(--violet-bright)' }} />
            ) : (
              <LogIn size={18} style={{ color: 'var(--violet-bright)' }} />
            )}
            <span>{isSignedIn ? 'Hesap ve Güvenli Çıkış' : 'Üye Ol / Giriş Yap'}</span>
          </button>
        </div>
      </aside>
    </div>
  );
};

export const KokizAuthSheet: React.FC<{
  open: boolean;
  initialTab: AuthSheetTab;
  isSignedIn: boolean;
  localMember: LocalMemberProfile | null;
  isCloudSynced: boolean;
  firebaseConfigured: boolean;
  avatarUri: string | null;
  memberInitials: string;
  isLoading: boolean;
  errorMessage: string | null;
  rememberMe: boolean;
  onRememberMeChange: (val: boolean) => void;
  onDismiss: () => void;
  onRegisterLocal: (params: {
    firstName: string;
    lastName: string;
    email: string;
    password: string;
    ageRaw: string;
    schoolName: string;
    educationLevel: EducationLevel;
    kvkkAccepted: boolean;
    universityDepartment: string;
  }) => Promise<void>;
  onLoginLocal: (email: string, password: string, remember?: boolean) => Promise<void>;
  onGoogleSignIn: () => Promise<void>;
  onSignOut: () => Promise<void>;
  onOpenProfile: () => void;
  onOpenLegalDocument: (doc: LegalDocumentType) => void;
  onClearError: () => void;
}> = ({
  open,
  initialTab,
  isSignedIn,
  localMember,
  isCloudSynced,
  firebaseConfigured,
  avatarUri,
  memberInitials,
  isLoading,
  errorMessage,
  rememberMe,
  onRememberMeChange,
  onDismiss,
  onRegisterLocal,
  onLoginLocal,
  onGoogleSignIn,
  onSignOut,
  onOpenProfile,
  onOpenLegalDocument,
  onClearError
}) => {
  const [activeTab, setActiveTab] = useState<AuthSheetTab>(initialTab);
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [ageRaw, setAgeRaw] = useState('');
  const [schoolName, setSchoolName] = useState('');
  const [universityDepartment, setUniversityDepartment] = useState('');
  const [educationLevel, setEducationLevel] = useState<EducationLevel>('lise');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [passwordVisible, setPasswordVisible] = useState(false);
  const [kvkkChecked, setKvkkChecked] = useState(false);

  React.useEffect(() => {
    if (open) {
      setActiveTab(initialTab);
    }
  }, [open, initialTab]);

  if (!open) return null;

  return (
    <div className="kokiz-sheet-backdrop" onClick={onDismiss} role="dialog" aria-modal="true">
      <div className="kokiz-sheet" onClick={(e) => e.stopPropagation()}>
        <div className="kokiz-sheet-handle" />

        {isSignedIn ? (
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: 14 }}>
              <ProfileAvatarCircle
                avatarUri={avatarUri}
                initials={memberInitials}
                size={52}
              />
              <div>
                {localMember ? (
                  <h2 style={{ fontSize: 19, fontWeight: 600, color: 'var(--ink-primary)' }}>
                    {localMember.firstName} {localMember.lastName}
                  </h2>
                ) : (
                  <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                    <KokizWordmarkImg height={20} />
                    <h2 style={{ fontSize: 18, fontWeight: 600, color: 'var(--ink-primary)' }}>
                      Bulut Üyesi
                    </h2>
                  </div>
                )}
                {localMember && (
                  <>
                    <div className="font-headline" style={{ fontSize: 12, color: 'var(--cyan-bright)', marginTop: 2 }}>
                      {EDUCATION_LEVEL_LABELS[localMember.educationLevel]} • {localMember.age} yaş
                    </div>
                    {localMember.schoolName && (
                      <div style={{ fontSize: 12, color: 'var(--ink-secondary)' }}>
                        {localMember.schoolName}
                      </div>
                    )}
                  </>
                )}
                <div className="font-headline" style={{ fontSize: 11.5, color: 'var(--ink-tertiary)' }}>
                  {localMember?.maskedEmail || 'Google ile doğrulanmış oturum'}
                </div>
              </div>
            </div>

            <div className="kokiz-card" style={{ marginTop: 16, padding: 16, borderRadius: 10 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <ShieldCheck size={18} style={{ color: 'var(--success)' }} />
                <span style={{ fontSize: 13, fontWeight: 600, color: 'var(--ink-primary)' }}>
                  {localMember
                    ? 'Yerel Bireysel Üyelik (PBKDF2-SHA256)'
                    : 'Bulut Senkronizasyonu Aktif'}
                </span>
              </div>
              <p style={{ fontSize: 12, lineHeight: '18px', color: 'var(--ink-secondary)', marginTop: 6 }}>
                Akış, kökiz Lab, 3D Lab, kökiz Sohbet ve Sinaptik modüllerine sınırsız erişimin açık.
                Yapay zekâya gönderilen hiçbir analiz isteğine adın, soyadın, okul adın veya e-posta
                adresin dahil edilmez.
              </p>
            </div>

            <button
              type="button"
              onClick={() => {
                onDismiss();
                onOpenProfile();
              }}
              className="kokiz-btn kokiz-btn-outline"
              style={{
                width: '100%',
                marginTop: 12,
                borderColor: 'color-mix(in srgb, var(--cyan) 50%, transparent)'
              }}
            >
              <User size={18} style={{ color: 'var(--cyan-bright)' }} />
              <span>Profil, Ders Durumu ve Programı Aç</span>
            </button>

            {localMember && !isCloudSynced && firebaseConfigured && (
              <button
                type="button"
                disabled={isLoading}
                onClick={() => void onGoogleSignIn()}
                className="kokiz-btn kokiz-btn-outline"
                style={{ width: '100%', marginTop: 10 }}
              >
                İsteğe Bağlı: Google ile Buluta Yedekle
              </button>
            )}

            <button
              type="button"
              onClick={() => void onSignOut()}
              className="kokiz-btn kokiz-btn-danger"
              style={{ width: '100%', marginTop: 14 }}
              data-testid="sheet_sign_out_button"
            >
              <LogOut size={18} />
              <span>Güvenli Çıkış</span>
            </button>
          </div>
        ) : (
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
              <div
                style={{
                  width: 42,
                  height: 42,
                  borderRadius: 8,
                  background: 'var(--violet-container)',
                  color: 'var(--violet-bright)',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  flexShrink: 0
                }}
              >
                {activeTab === 'register' ? <UserPlus size={20} /> : <LogIn size={20} />}
              </div>
              <div>
                {activeTab === 'register' ? (
                  <div style={{ display: 'flex', alignItems: 'center', gap: 6, flexWrap: 'wrap' }}>
                    <KokizWordmarkImg height={20} />
                    <h2 style={{ fontSize: 18, fontWeight: 600, color: 'var(--ink-primary)' }}>
                      &apos;e Ücretsiz Katıl
                    </h2>
                  </div>
                ) : (
                  <h2 style={{ fontSize: 19, fontWeight: 600, color: 'var(--ink-primary)' }}>
                    Hesabına Giriş Yap
                  </h2>
                )}
                <div className="font-mono" style={{ fontSize: 11, color: 'var(--cyan-bright)', marginTop: 2 }}>
                  Sınırsız öğrenme • Anonim yapay zekâ koruması
                </div>
              </div>
            </div>

            <div className="kokiz-segmented" style={{ marginTop: 16 }}>
              <button
                type="button"
                onClick={() => {
                  setActiveTab('register');
                  onClearError();
                }}
                className={`kokiz-segmented-btn ${activeTab === 'register' ? 'active' : ''}`}
                data-testid="auth_tab_register"
              >
                Üye Ol
              </button>
              <button
                type="button"
                onClick={() => {
                  setActiveTab('login');
                  onClearError();
                }}
                className={`kokiz-segmented-btn ${activeTab === 'login' ? 'active' : ''}`}
                data-testid="auth_tab_login"
              >
                Giriş Yap
              </button>
            </div>

            <div style={{ display: 'flex', flexDirection: 'column', gap: 12, marginTop: 16 }}>
              {activeTab === 'register' && (
                <>
                  <div className="kokiz-grid-2">
                    <input
                      className="kokiz-input"
                      placeholder="Ad"
                      value={firstName}
                      onChange={(e) => {
                        setFirstName(e.target.value.slice(0, 40));
                        onClearError();
                      }}
                      data-testid="auth_first_name_input"
                    />
                    <input
                      className="kokiz-input"
                      placeholder="Soyad"
                      value={lastName}
                      onChange={(e) => {
                        setLastName(e.target.value.slice(0, 40));
                        onClearError();
                      }}
                      data-testid="auth_last_name_input"
                    />
                  </div>

                  <div style={{ display: 'flex', gap: 10, alignItems: 'center', flexWrap: 'wrap' }}>
                    <input
                      className="kokiz-input"
                      style={{ width: 92 }}
                      placeholder="Yaş"
                      inputMode="numeric"
                      value={ageRaw}
                      onChange={(e) => {
                        setAgeRaw(e.target.value.replace(/\D/g, '').slice(0, 2));
                        onClearError();
                      }}
                      data-testid="auth_age_input"
                    />
                    <div style={{ flex: 1, minWidth: 180 }}>
                      <div className="font-headline" style={{ fontSize: 11.5, color: 'var(--ink-tertiary)', marginBottom: 4 }}>
                        Eğitim Kademesi
                      </div>
                      <div style={{ display: 'flex', gap: 8 }}>
                        {(['lise', 'universite'] as EducationLevel[]).map((lvl) => (
                          <button
                            key={lvl}
                            type="button"
                            onClick={() => {
                              setEducationLevel(lvl);
                              onClearError();
                            }}
                            className={`kokiz-chip ${educationLevel === lvl ? 'cyan-selected' : ''}`}
                          >
                            {EDUCATION_LEVEL_LABELS[lvl]}
                          </button>
                        ))}
                      </div>
                    </div>
                  </div>

                  <div style={{ position: 'relative' }}>
                    <School
                      size={16}
                      style={{
                        position: 'absolute',
                        left: 14,
                        top: '50%',
                        transform: 'translateY(-50%)',
                        color: 'var(--ink-tertiary)'
                      }}
                    />
                    <input
                      className="kokiz-input"
                      style={{ paddingLeft: 38 }}
                      placeholder={
                        educationLevel === 'lise'
                          ? 'Okul Adı (Örn: Atatürk Anadolu Lisesi)'
                          : 'Okul Adı (Örn: İstanbul Teknik Üniversitesi)'
                      }
                      value={schoolName}
                      onChange={(e) => {
                        setSchoolName(e.target.value.slice(0, 80));
                        onClearError();
                      }}
                      data-testid="auth_school_name_input"
                    />
                  </div>

                  {educationLevel === 'universite' && (
                    <input
                      className="kokiz-input"
                      placeholder="Bölüm (Örn: Bilgisayar Mühendisliği)"
                      value={universityDepartment}
                      onChange={(e) => {
                        setUniversityDepartment(e.target.value.slice(0, 80));
                        onClearError();
                      }}
                      data-testid="auth_department_input"
                    />
                  )}
                </>
              )}

              <input
                className="kokiz-input"
                type="email"
                placeholder="E-posta adresi"
                value={email}
                onChange={(e) => {
                  setEmail(e.target.value.slice(0, 120));
                  onClearError();
                }}
                data-testid="auth_email_input"
              />

              <div>
                <div style={{ position: 'relative' }}>
                  <input
                    className="kokiz-input"
                    style={{ paddingRight: 48 }}
                    type={passwordVisible ? 'text' : 'password'}
                    placeholder="Şifre"
                    value={password}
                    onChange={(e) => {
                      setPassword(e.target.value.slice(0, 72));
                      onClearError();
                    }}
                    data-testid="auth_password_input"
                  />
                  <button
                    type="button"
                    onClick={() => setPasswordVisible((v) => !v)}
                    aria-label={passwordVisible ? 'Şifreyi gizle' : 'Şifreyi göster'}
                    style={{
                      position: 'absolute',
                      right: 4,
                      top: '50%',
                      transform: 'translateY(-50%)',
                      width: 40,
                      height: 40,
                      border: 'none',
                      background: 'transparent',
                      color: 'var(--ink-tertiary)',
                      cursor: 'pointer',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center'
                    }}
                  >
                    {passwordVisible ? <EyeOff size={18} /> : <Eye size={18} />}
                  </button>
                </div>
                {activeTab === 'register' && (
                  <p style={{ fontSize: 11.5, color: 'var(--ink-tertiary)', marginTop: 4 }}>
                    En az 8 karakter, bir harf ve bir rakam. Şifren yerel olarak tuzlanıp özetlenir.
                  </p>
                )}
              </div>

              {/* Beni Hatırla Checkbox */}
              <button
                type="button"
                onClick={() => onRememberMeChange(!rememberMe)}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: 10,
                  padding: '8px 12px',
                  borderRadius: 8,
                  border: '1px solid var(--surface-outline-subtle)',
                  background: 'var(--surface-card)',
                  cursor: 'pointer',
                  textAlign: 'left',
                  color: 'var(--ink-primary)'
                }}
                data-testid="auth_remember_me_toggle"
              >
                <span
                  style={{
                    width: 20,
                    height: 20,
                    borderRadius: 6,
                    border: `1.5px solid ${rememberMe ? 'var(--violet)' : 'var(--ink-tertiary)'}`,
                    background: rememberMe ? 'var(--violet)' : 'transparent',
                    color: '#ffffff',
                    display: 'inline-flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    flexShrink: 0
                  }}
                >
                  {rememberMe && <Check size={13} />}
                </span>
                <div>
                  <div style={{ fontSize: 13, fontWeight: 600 }}>Beni Hatırla</div>
                  <div style={{ fontSize: 11.5, color: 'var(--ink-tertiary)' }}>
                    Oturumunu tarayıcı yeniden açıldığında da aktif tutar.
                  </div>
                </div>
              </button>

              {activeTab === 'register' && (
                <>
                  <div
                    className="kokiz-card"
                    style={{
                      padding: 12,
                      borderRadius: 10,
                      borderColor: kvkkChecked
                        ? 'color-mix(in srgb, var(--violet) 55%, transparent)'
                        : 'var(--surface-outline)',
                      display: 'flex',
                      alignItems: 'flex-start',
                      gap: 10
                    }}
                  >
                    <input
                      type="checkbox"
                      checked={kvkkChecked}
                      onChange={(e) => {
                        setKvkkChecked(e.target.checked);
                        onClearError();
                      }}
                      aria-label="KVKK Aydınlatma Metni ve Açık Rıza Onayı"
                      style={{
                        width: 20,
                        height: 20,
                        marginTop: 2,
                        accentColor: 'var(--violet)',
                        cursor: 'pointer',
                        flexShrink: 0
                      }}
                      data-testid="auth_kvkk_checkbox"
                    />
                    <div style={{ flex: 1 }}>
                      <button
                        type="button"
                        onClick={() => onOpenLegalDocument('kvkk_aydinlatma')}
                        style={{
                          padding: 0,
                          border: 'none',
                          background: 'transparent',
                          color: 'var(--cyan-bright)',
                          textDecoration: 'underline',
                          fontSize: 13,
                          fontWeight: 600,
                          cursor: 'pointer',
                          textAlign: 'left'
                        }}
                      >
                        KVKK Aydınlatma Metni ve Açık Rıza Onayı
                      </button>
                      <p style={{ fontSize: 12, lineHeight: '17px', color: 'var(--ink-secondary)', marginTop: 3 }}>
                        Okudum, anladım ve kabul ediyorum. Adım ve soyadım yapay zekâ isteklerine
                        gönderilmeden anonim analiz yapılmasına açık rıza veriyorum.
                      </p>
                    </div>
                  </div>
                  <AiTransparencyBadge compact />
                </>
              )}

              {errorMessage && (
                <div
                  style={{
                    background: 'var(--danger-container)',
                    border: '1px solid color-mix(in srgb, var(--danger) 50%, transparent)',
                    borderRadius: 8,
                    padding: 12,
                    fontSize: 12,
                    color: 'var(--ink-primary)'
                  }}
                >
                  {errorMessage}
                </div>
              )}

              <button
                type="button"
                disabled={isLoading}
                onClick={() => {
                  if (activeTab === 'register') {
                    void onRegisterLocal({
                      firstName,
                      lastName,
                      email,
                      password,
                      ageRaw,
                      schoolName,
                      educationLevel,
                      kvkkAccepted: kvkkChecked,
                      universityDepartment
                    });
                  } else {
                    void onLoginLocal(email, password, rememberMe);
                  }
                }}
                className="kokiz-btn kokiz-btn-primary kokiz-btn-lg"
                style={{ width: '100%' }}
                data-testid="auth_primary_submit_button"
              >
                {isLoading ? (
                  <span className="kokiz-spinner" />
                ) : (
                  <>
                    {activeTab === 'register' ? <Lock size={18} /> : <LogIn size={18} />}
                    <span>{activeTab === 'register' ? 'Ücretsiz Hesap Oluştur' : 'Giriş Yap'}</span>
                  </>
                )}
              </button>

              {firebaseConfigured && (
                <>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 12, margin: '2px 0' }}>
                    <hr className="kokiz-divider" style={{ flex: 1 }} />
                    <span className="font-headline" style={{ fontSize: 11.5, color: 'var(--ink-tertiary)' }}>
                      veya
                    </span>
                    <hr className="kokiz-divider" style={{ flex: 1 }} />
                  </div>

                  <button
                    type="button"
                    disabled={isLoading}
                    onClick={() => void onGoogleSignIn()}
                    className="kokiz-btn kokiz-btn-outline"
                    style={{ width: '100%' }}
                    data-testid="google_sign_in_button"
                  >
                    Google ile Devam Et
                  </button>
                </>
              )}

              <button
                type="button"
                onClick={onDismiss}
                className="kokiz-btn kokiz-btn-ghost"
                style={{ width: '100%' }}
              >
                Misafir Olarak 1 Kez Dene
              </button>
            </div>
          </div>
        )}

        <button
          type="button"
          onClick={onDismiss}
          className="kokiz-btn kokiz-btn-ghost"
          style={{ width: '100%', marginTop: 4 }}
        >
          Kapat
        </button>
      </div>
    </div>
  );
};

export const KOKIZ_PROJECT_LINKS = [
  {
    id: 'live_web',
    label: 'Canlı Web',
    subtitle: 'Vercel Canlı Sürüm',
    href: 'https://kokiz-app-edtech-jjtf4jpwu-refik-the-ng-ineer.vercel.app/'
  },
  {
    id: 'ai_studio',
    label: 'AI Studio',
    subtitle: 'Google AI Studio Projesi',
    href: 'https://ai.studio/apps/3bbdb1bc-c6c9-41e5-9aa3-32ac1a782777?fullscreenApplet=true'
  }
] as const;

export const KokizProjectLinksFooter: React.FC = () => (
  <footer className="kokiz-footer" aria-label="Proje Bağlantıları">
    <div className="kokiz-footer-inner">
      <div style={{ display: 'flex', alignItems: 'center', gap: 10, minWidth: 0 }}>
        <span className="font-headline" style={{ fontSize: 13, fontWeight: 600, color: 'var(--ink-primary)' }}>
          kökiz
        </span>
        <span className="font-mono" style={{ fontSize: 11, color: 'var(--ink-tertiary)' }}>
          PROJE BAĞLANTILARI
        </span>
      </div>
      <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
        {KOKIZ_PROJECT_LINKS.map((link) => (
          <a
            key={link.id}
            href={link.href}
            target="_blank"
            rel="noopener noreferrer"
            className="kokiz-ext-link"
            data-testid={`footer_link_${link.id}`}
          >
            <span>{link.label}</span>
            <ExternalLink size={13} style={{ color: 'var(--ink-tertiary)', flexShrink: 0 }} />
          </a>
        ))}
      </div>
    </div>
  </footer>
);
