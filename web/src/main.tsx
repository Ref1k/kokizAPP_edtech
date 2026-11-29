import React from 'react';
import ReactDOM from 'react-dom/client';
import App from './App';
import './styles/themes.css';

interface ErrorBoundaryState {
  hasError: boolean;
  message: string;
}

class KokizErrorBoundary extends React.Component<{ children: React.ReactNode }, ErrorBoundaryState> {
  constructor(props: { children: React.ReactNode }) {
    super(props);
    this.state = { hasError: false, message: '' };
  }

  static getDerivedStateFromError(error: Error): ErrorBoundaryState {
    return {
      hasError: true,
      message: error?.message || 'Beklenmeyen bir arayüz hatası oluştu.'
    };
  }

  render() {
    if (this.state.hasError) {
      return (
        <div
          className="kokiz-backdrop"
          style={{
            minHeight: '100vh',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            padding: 24
          }}
        >
          <div className="kokiz-card" style={{ maxWidth: 460, textAlign: 'center' }}>
            <div className="font-wordmark" style={{ fontSize: 28, fontWeight: 700, color: 'var(--violet-bright)' }}>
              kökiz
            </div>
            <h1 className="font-headline" style={{ fontSize: 18, fontWeight: 700, marginTop: 10 }}>
              Uygulama Kurtarma Modu
            </h1>
            <p style={{ fontSize: 13.5, color: 'var(--ink-secondary)', marginTop: 8 }}>
              {this.state.message}
            </p>
            <button
              type="button"
              onClick={() => window.location.reload()}
              className="kokiz-btn kokiz-btn-primary"
              style={{ width: '100%', marginTop: 16 }}
            >
              Sayfayı Yenile
            </button>
          </div>
        </div>
      );
    }

    return this.props.children;
  }
}

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <KokizErrorBoundary>
      <App />
    </KokizErrorBoundary>
  </React.StrictMode>
);
