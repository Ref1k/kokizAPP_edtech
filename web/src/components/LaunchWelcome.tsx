import React, { useEffect, useMemo, useRef, useState } from 'react';
import { Activity, ArrowLeft, ArrowRight, FlaskConical, Zap } from 'lucide-react';
import { KokizDestination, UserSubject } from '../types/kokiz';

interface StarSpec {
  xFraction: number;
  yFraction: number;
  radius: number;
  baseAlpha: number;
  phaseRad: number;
  speedFactor: number;
}

const INTRO_AREAS = [
  {
    title: 'Akış ve Hızlı Tarama',
    subtitle: 'Soruları çözerken hatanın ardındaki kavram yanılgısını anında teşhis et ve adlandır.',
    accent: 'var(--violet-bright)',
    container: 'var(--violet-container)',
    icon: <Activity size={21} />
  },
  {
    title: 'kökiz Lab ve 3D Lab',
    subtitle:
      'Beni İkna Et, Nerede Koptun ve Düşünce Otopsisi modlarıyla çalış; kavramları 3 boyutlu incele.',
    accent: 'var(--cyan-bright)',
    container: 'var(--cyan-container)',
    icon: <FlaskConical size={21} />
  },
  {
    title: 'Sinaptik, Eksiklerim ve Derslerim',
    subtitle:
      '30 saniyelik pratik turlarla bilgini pekiştir; eksik başlıkları ve ders saatlerini tek yerden takip et.',
    accent: 'var(--amber-bright)',
    container: 'var(--amber-container)',
    icon: <Zap size={21} />
  }
];

export const KokizLaunchWelcomeScreen: React.FC<{
  isSignedIn: boolean;
  userSubjects: UserSubject[];
  onFinishToHome: () => void;
  onStartSignUp: () => void;
  onNavigateToDestination: (dest: KokizDestination) => void;
}> = ({ onFinishToHome }) => {
  // Stage 0: Hoş Geldiniz | Stage 1: kökiz Nedir & Öğrenme Alanları | Stage 2: Yıldızlı Hilal & Kaydırınca "Haydi başlayalım"
  const [stage, setStage] = useState<0 | 1 | 2>(0);

  if (stage === 0) {
    return (
      <div
        style={{
          minHeight: '100vh',
          width: '100%',
          background: '#000000',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          padding: '32px 26px'
        }}
        data-testid="launch_welcome_screen"
      >
        <div
          style={{
            width: '100%',
            maxWidth: 480,
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            textAlign: 'center',
            animation: 'kokizSlideUp 580ms cubic-bezier(0.22, 1, 0.36, 1)'
          }}
        >
          <h1
            className="font-wordmark"
            style={{
              fontSize: 'clamp(36px, 7vw, 44px)',
              lineHeight: '48px',
              fontWeight: 600,
              color: '#F8FAFC'
            }}
            data-testid="launch_welcome_title"
          >
            Hoş geldiniz
          </h1>

          <div
            style={{
              width: 64,
              height: 2,
              marginTop: 14,
              borderRadius: 999,
              background: 'linear-gradient(90deg, var(--violet), var(--cyan-bright))'
            }}
          />

          <p
            style={{
              marginTop: 18,
              fontSize: 15,
              lineHeight: '25px',
              color: '#A1A1B5'
            }}
            data-testid="launch_welcome_summary"
          >
            kökiz öğrenme alanına adım at.
          </p>

          <button
            type="button"
            onClick={() => setStage(1)}
            className="kokiz-btn kokiz-btn-primary kokiz-btn-lg"
            style={{ width: '100%', marginTop: 38, height: 56 }}
            data-testid="launch_welcome_cta"
          >
            <span>Devam Et</span>
            <ArrowRight size={20} />
          </button>
        </div>
      </div>
    );
  }

  if (stage === 1) {
    return (
      <div
        style={{
          minHeight: '100vh',
          width: '100%',
          background: '#000000',
          display: 'flex',
          justifyContent: 'center',
          padding: '28px 24px'
        }}
        data-testid="guided_onboarding_flow"
      >
        <div
          style={{
            width: '100%',
            maxWidth: 580,
            display: 'flex',
            flexDirection: 'column',
            justifyContent: 'space-between',
            minHeight: 'calc(100vh - 56px)',
            animation: 'kokizSlideUp 420ms cubic-bezier(0.22, 1, 0.36, 1)'
          }}
        >
          <div>
            <h2
              className="font-wordmark"
              style={{
                fontSize: 'clamp(28px, 6vw, 34px)',
                lineHeight: '40px',
                fontWeight: 600,
                color: '#F8FAFC'
              }}
            >
              kökiz ne işe yarar?
            </h2>

            <p
              style={{
                marginTop: 12,
                fontSize: 15,
                lineHeight: '24px',
                color: '#A1A1B5'
              }}
            >
              kökiz, yanlış cevabı yalnızca işaretlemek yerine hatanın kaynağındaki gizli varsayımı bulur,
              kavram yanılgısını adlandırır ve somut karşı örneklerle kalıcı olarak onarır.
            </p>

            <div style={{ display: 'flex', flexDirection: 'column', gap: 12, marginTop: 22 }}>
              {INTRO_AREAS.map((area) => (
                <div
                  key={area.title}
                  style={{
                    background: '#0C0C10',
                    border: '1px solid #22222C',
                    borderRadius: 18,
                    padding: 16,
                    display: 'flex',
                    alignItems: 'flex-start',
                    gap: 14
                  }}
                >
                  <div
                    style={{
                      width: 40,
                      height: 40,
                      borderRadius: 12,
                      background: `color-mix(in srgb, ${area.accent} 14%, transparent)`,
                      color: area.accent,
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      flexShrink: 0
                    }}
                  >
                    {area.icon}
                  </div>
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <div style={{ fontSize: 15, fontWeight: 600, color: '#F8FAFC' }}>{area.title}</div>
                    <p style={{ marginTop: 4, fontSize: 13.5, lineHeight: '20px', color: '#A1A1B5' }}>
                      {area.subtitle}
                    </p>
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginTop: 24 }}>
            <button
              type="button"
              onClick={() => setStage(0)}
              className="kokiz-btn kokiz-btn-outline"
              style={{
                height: 54,
                borderRadius: 16,
                borderColor: '#2E2E3A',
                color: '#F8FAFC'
              }}
              data-testid="onboarding_prev_button"
            >
              <ArrowLeft size={18} />
              <span>Geri</span>
            </button>

            <button
              type="button"
              onClick={() => setStage(2)}
              className="kokiz-btn kokiz-btn-primary kokiz-btn-lg"
              style={{ flex: 1, height: 54, borderRadius: 16 }}
              data-testid="intro_continue_cta"
            >
              <span>Devam Et</span>
              <ArrowRight size={19} />
            </button>
          </div>
        </div>
      </div>
    );
  }

  return <StarryCrescentEntryStage onStartApp={onFinishToHome} />;
};

const StarryCrescentEntryStage: React.FC<{ onStartApp: () => void }> = ({ onStartApp }) => {
  const scrollContainerRef = useRef<HTMLDivElement | null>(null);
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const touchStartYRef = useRef<number | null>(null);
  const [hasScrolledReveal, setHasScrolledReveal] = useState(false);

  const stars = useMemo<StarSpec[]>(() => {
    return Array.from({ length: 76 }, (_, idx) => {
      const h1 = ((idx * 73856093) ^ (idx * 19349663)) >>> 0;
      const h2 = ((idx * 83492791) ^ (idx * 297121507)) >>> 0;
      const h3 = ((idx * 49979687) ^ (idx * 15485863)) >>> 0;
      return {
        xFraction: (h1 % 1000) / 1000,
        yFraction: (h2 % 1000) / 1000,
        radius: 0.75 + (h3 % 13) / 10,
        baseAlpha: 0.3 + (h1 % 45) / 100,
        phaseRad: (h2 % 628) / 100,
        speedFactor: idx % 3 === 0 ? 1.8 : 1.0
      };
    });
  }, []);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const prefersReducedMotion =
      typeof window !== 'undefined' &&
      window.matchMedia &&
      window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    let rafId = 0;
    const startMs = performance.now();

    const resize = () => {
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      const w = window.innerWidth;
      const h = window.innerHeight;
      canvas.width = Math.floor(w * dpr);
      canvas.height = Math.floor(h * dpr);
      canvas.style.width = `${w}px`;
      canvas.style.height = `${h}px`;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    };

    resize();
    window.addEventListener('resize', resize);

    const drawFrame = (nowMs: number) => {
      const w = window.innerWidth;
      const h = window.innerHeight;
      ctx.fillStyle = '#000000';
      ctx.fillRect(0, 0, w, h);

      const tSec = (nowMs - startMs) / 1000;
      for (const star of stars) {
        const pulse = prefersReducedMotion
          ? 0.8
          : 0.55 + 0.45 * Math.sin(tSec * 1.3 * star.speedFactor + star.phaseRad);
        const alpha = Math.max(0.12, Math.min(0.96, star.baseAlpha * pulse));
        ctx.fillStyle = `rgba(255, 255, 255, ${alpha.toFixed(3)})`;
        ctx.beginPath();
        ctx.arc(star.xFraction * w, star.yFraction * h, star.radius, 0, Math.PI * 2);
        ctx.fill();
      }

      if (!prefersReducedMotion) {
        rafId = window.requestAnimationFrame(drawFrame);
      }
    };

    rafId = window.requestAnimationFrame(drawFrame);
    return () => {
      window.cancelAnimationFrame(rafId);
      window.removeEventListener('resize', resize);
    };
  }, [stars]);

  const triggerReveal = () => {
    if (!hasScrolledReveal) {
      setHasScrolledReveal(true);
    }
  };

  return (
    <div
      ref={scrollContainerRef}
      onScroll={(e) => {
        if (e.currentTarget.scrollTop > 12) {
          triggerReveal();
        }
      }}
      onWheel={(e) => {
        if (Math.abs(e.deltaY) > 6) {
          triggerReveal();
        }
      }}
      onTouchStart={(e) => {
        touchStartYRef.current = e.touches[0]?.clientY ?? null;
      }}
      onTouchMove={(e) => {
        if (touchStartYRef.current !== null && e.touches[0]) {
          const delta = Math.abs(e.touches[0].clientY - touchStartYRef.current);
          if (delta > 12) {
            triggerReveal();
          }
        }
      }}
      style={{
        position: 'relative',
        width: '100%',
        height: '100vh',
        overflowY: 'auto',
        background: '#000000'
      }}
      data-testid="starry_crescent_screen"
    >
      <canvas
        ref={canvasRef}
        aria-hidden="true"
        style={{
          position: 'fixed',
          inset: 0,
          pointerEvents: 'none',
          zIndex: 0
        }}
      />

      <div
        style={{
          position: 'relative',
          zIndex: 1,
          minHeight: 'calc(100vh + 160px)',
          width: '100%',
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center'
        }}
      >
        {/* Full viewport centerpiece: pure white crescent behind ONLY "kökiz" */}
        <div
          style={{
            position: 'sticky',
            top: 0,
            height: '100vh',
            width: '100%',
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            padding: '24px'
          }}
        >
          <div
            style={{
              position: 'relative',
              width: 240,
              height: 240,
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center'
            }}
          >
            {/* Soft white glow behind crescent */}
            <div
              aria-hidden="true"
              style={{
                position: 'absolute',
                inset: -32,
                borderRadius: '50%',
                background: 'radial-gradient(circle, rgba(255,255,255,0.09) 0%, rgba(255,255,255,0) 68%)',
                pointerEvents: 'none'
              }}
            />

            {/* Crisp white crescent SVG */}
            <svg
              width="210"
              height="210"
              viewBox="0 0 210 210"
              aria-hidden="true"
              style={{ position: 'absolute', inset: '15px', pointerEvents: 'none' }}
            >
              <defs>
                <mask id="kokiz-crescent-mask">
                  <rect width="210" height="210" fill="black" />
                  <circle cx="105" cy="105" r="82" fill="white" />
                  <circle cx="133" cy="87" r="69" fill="black" />
                </mask>
              </defs>
              <circle cx="105" cy="105" r="82" fill="#FFFFFF" mask="url(#kokiz-crescent-mask)" />
            </svg>

            <h1
              className="font-wordmark"
              style={{
                position: 'relative',
                zIndex: 2,
                fontSize: 'clamp(56px, 11vw, 66px)',
                lineHeight: '72px',
                fontWeight: 600,
                letterSpacing: '-1.2px',
                color: '#FFFFFF',
                textShadow: '0 3px 18px rgba(0, 0, 0, 0.92), 0 0 8px rgba(0, 0, 0, 0.85)',
                margin: 0
              }}
              data-testid="starry_kokiz_wordmark"
            >
              kökiz
            </h1>
          </div>

          {/* Scroll-revealed "Haydi başlayalım" button */}
          <div
            style={{
              position: 'absolute',
              left: 24,
              right: 24,
              bottom: 52,
              display: 'flex',
              justifyContent: 'center',
              opacity: hasScrolledReveal ? 1 : 0,
              transform: hasScrolledReveal ? 'translateY(0)' : 'translateY(18px)',
              pointerEvents: hasScrolledReveal ? 'auto' : 'none',
              transition: 'opacity 360ms cubic-bezier(0.22, 1, 0.36, 1), transform 360ms cubic-bezier(0.22, 1, 0.36, 1)'
            }}
          >
            <button
              type="button"
              onClick={onStartApp}
              className="kokiz-btn kokiz-btn-primary kokiz-btn-lg"
              style={{
                width: '100%',
                maxWidth: 420,
                height: 56
              }}
              data-testid="starry_start_button"
            >
              <span>Haydi başlayalım</span>
              <ArrowRight size={20} />
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
