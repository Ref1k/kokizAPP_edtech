import React, { useState } from 'react';
import { X } from 'lucide-react';
import { KokizProvider, useKokiz } from './context/KokizContext';
import {
  KokizAuthSheet,
  KokizBackdrop,
  KokizDrawerSheet,
  KokizProjectLinksFooter,
  KokizTopBar
} from './components/KokizChrome';
import { KokizLaunchWelcomeScreen } from './components/LaunchWelcome';
import { GuestTrialLimitSheet, LegalDocumentSheet } from './components/LegalSecurity';
import { LandingPage } from './pages/LandingPage';
import { AkisPage } from './pages/AkisPage';
import { LabPage } from './pages/LabPage';
import { Scene3DPage } from './pages/Scene3DPage';
import { SinaptikPage } from './pages/SinaptikPage';
import { ChatPage } from './pages/ChatPage';
import { EksiklerimPage } from './pages/EksiklerimPage';
import { DerslerimPage, ProfilPage } from './pages/DerslerimProfilPage';
import { AyarlarPage, KutuphanePage, YardimKvkkPage } from './pages/KutuphaneAyarlarPages';

const KokizAppShell: React.FC = () => {
  const {
    hasPassedLaunchWelcome,
    finishLaunchWelcome,
    destination,
    navigate,
    canGoBack,
    canGoForward,
    goBack,
    goForward,
    localMember,
    isSignedIn,
    isCloudSynced,
    firebaseConfigured,
    memberBadgeLabel,
    memberInitials,
    rememberMe,
    setRememberMe,
    authSheet,
    openAuthSheet,
    closeAuthSheet,
    clearAuthError,
    registerLocalMember,
    loginLocalMember,
    signInWithGoogle,
    signOutUser,
    activeLegalDoc,
    openLegalDoc,
    closeLegalDoc,
    prefs,
    toggleThemeMode,
    setAnalyticsCookiesEnabled,
    subjects,
    gaps,
    statusBanner,
    clearStatusBanner,
    activeGuestLimitPrompt,
    dismissGuestLimitPrompt
  } = useKokiz();

  const [drawerOpen, setDrawerOpen] = useState(false);

  const activeGapCount = gaps.filter((g) => g.status !== 'repaired').length;

  const renderPage = () => {
    switch (destination) {
      case 'ana_menu':
        return <LandingPage />;
      case 'akis':
        return <AkisPage />;
      case 'kokiz_lab':
        return <LabPage />;
      case 'sahne_3d':
        return <Scene3DPage />;
      case 'fetih':
        return <SinaptikPage />;
      case 'kokiz_sohbet':
        return <ChatPage />;
      case 'eksiklerim':
        return <EksiklerimPage />;
      case 'derslerim':
        return <DerslerimPage />;
      case 'kutuphane':
        return <KutuphanePage />;
      case 'profil':
        return <ProfilPage />;
      case 'yardim_kvkk':
        return <YardimKvkkPage />;
      case 'ayarlar':
        return <AyarlarPage />;
      default:
        return <LandingPage />;
    }
  };

  const renderGlobalModals = () => (
    <>
      <KokizAuthSheet
        open={authSheet.open}
        initialTab={authSheet.tab}
        isSignedIn={isSignedIn}
        localMember={localMember}
        isCloudSynced={isCloudSynced}
        firebaseConfigured={firebaseConfigured}
        avatarUri={localMember?.avatarUri ?? null}
        memberInitials={memberInitials}
        isLoading={authSheet.loading}
        errorMessage={authSheet.error}
        rememberMe={rememberMe}
        onRememberMeChange={setRememberMe}
        onDismiss={closeAuthSheet}
        onRegisterLocal={registerLocalMember}
        onLoginLocal={loginLocalMember}
        onGoogleSignIn={signInWithGoogle}
        onSignOut={signOutUser}
        onOpenProfile={() => navigate('profil')}
        onOpenLegalDocument={openLegalDoc}
        onClearError={clearAuthError}
      />

      {activeLegalDoc && (
        <LegalDocumentSheet
          documentType={activeLegalDoc}
          analyticsCookiesEnabled={prefs.analyticsCookiesEnabled}
          onToggleAnalyticsCookies={setAnalyticsCookiesEnabled}
          onDismiss={closeLegalDoc}
        />
      )}

      {activeGuestLimitPrompt && (
        <GuestTrialLimitSheet
          feature={activeGuestLimitPrompt}
          onSignUpClick={() => {
            dismissGuestLimitPrompt();
            openAuthSheet('register');
          }}
          onSignInClick={() => {
            dismissGuestLimitPrompt();
            openAuthSheet('login');
          }}
          onDismiss={dismissGuestLimitPrompt}
        />
      )}
    </>
  );

  if (!hasPassedLaunchWelcome) {
    return (
      <KokizBackdrop>
        <KokizLaunchWelcomeScreen
          isSignedIn={isSignedIn}
          userSubjects={subjects}
          onFinishToHome={() => finishLaunchWelcome('ana_menu')}
          onStartSignUp={() => {
            finishLaunchWelcome('ana_menu');
            openAuthSheet('register');
          }}
          onNavigateToDestination={(dest) => finishLaunchWelcome(dest)}
        />
        {renderGlobalModals()}
      </KokizBackdrop>
    );
  }

  const contentClass =
    destination === 'sahne_3d'
      ? 'kokiz-content-fullbleed'
      : destination === 'fetih' || destination === 'kokiz_sohbet'
        ? 'kokiz-content kokiz-content-wide'
        : 'kokiz-content';

  return (
    <KokizBackdrop>
      <KokizTopBar
        currentDestination={destination}
        themeMode={prefs.themeMode}
        isSignedIn={isSignedIn}
        memberBadgeLabel={memberBadgeLabel}
        avatarUri={localMember?.avatarUri ?? null}
        memberInitials={memberInitials}
        canGoBack={canGoBack}
        canGoForward={canGoForward}
        onGoBack={goBack}
        onGoForward={goForward}
        onOpenDrawer={() => setDrawerOpen(true)}
        onToggleTheme={toggleThemeMode}
        onOpenProfileClick={() => navigate('profil')}
        onSignUpClick={() => openAuthSheet('register')}
        onSignInClick={() => openAuthSheet('login')}
      />

      <KokizDrawerSheet
        open={drawerOpen}
        currentDestination={destination}
        isSignedIn={isSignedIn}
        localMember={localMember}
        isCloudSynced={isCloudSynced}
        activeGapCount={activeGapCount}
        onSelectDestination={navigate}
        onOpenAuthSheet={() => openAuthSheet('register')}
        onClose={() => setDrawerOpen(false)}
      />

      <div className="kokiz-main-scroll">
        <main className={contentClass}>
          {statusBanner && (
            <div
              className="kokiz-card-muted"
              style={{
                marginBottom: 14,
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                gap: 12,
                borderColor: 'var(--violet)'
              }}
            >
              <span style={{ fontSize: 13.5, color: 'var(--ink-primary)' }}>{statusBanner}</span>
              <button
                type="button"
                className="kokiz-icon-btn"
                style={{ width: 34, height: 34 }}
                onClick={clearStatusBanner}
                aria-label="Bildirimi Kapat"
              >
                <X size={16} />
              </button>
            </div>
          )}

          <div key={destination} className="kokiz-page-enter">
            {renderPage()}
          </div>
        </main>
      </div>

      {destination !== 'sahne_3d' && <KokizProjectLinksFooter />}

      {renderGlobalModals()}
    </KokizBackdrop>
  );
};

export const App: React.FC = () => (
  <KokizProvider>
    <KokizAppShell />
  </KokizProvider>
);

export default App;
