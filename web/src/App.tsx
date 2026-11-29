import React, { useState } from 'react';
import { X } from 'lucide-react';
import { KokizProvider, useKokiz } from './context/KokizContext';
import { GuestLimitModal, SidebarNav, TopBar } from './components/KokizChrome';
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
  const { destination, statusBanner, clearStatusBanner } = useKokiz();
  const [mobileNavOpen, setMobileNavOpen] = useState(false);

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

  return (
    <div className="kokiz-shell">
      <SidebarNav mobileOpen={mobileNavOpen} onCloseMobile={() => setMobileNavOpen(false)} />

      <div className="kokiz-main">
        <TopBar onOpenMobileNav={() => setMobileNavOpen(true)} />

        <main className="kokiz-content">
          {statusBanner && (
            <div
              className="kokiz-card-muted"
              style={{
                marginBottom: 16,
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
                className="kokiz-btn kokiz-btn-ghost"
                style={{ minHeight: 32, padding: '0 8px' }}
                onClick={clearStatusBanner}
                aria-label="Bildirimi Kapat"
              >
                <X size={16} />
              </button>
            </div>
          )}

          {renderPage()}
        </main>
      </div>

      <GuestLimitModal />
    </div>
  );
};

export const App: React.FC = () => {
  return (
    <KokizProvider>
      <KokizAppShell />
    </KokizProvider>
  );
};

export default App;
