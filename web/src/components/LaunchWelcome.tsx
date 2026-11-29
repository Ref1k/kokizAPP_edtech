import React, { useEffect, useMemo, useRef, useState } from 'react';
import { Activity, ArrowLeft, ArrowRight, FlaskConical, Zap } from 'lucide-react';
import { KokizDestination, UserSubject } from '../types/kokiz';
import figureArt from '../assets/kokiz_figure_art.jpg';
import vortexArt from '../assets/kokiz_vortex_art.jpg';
import milkwayGif from '../assets/milkwayy.gif';
import { KokizWordmarkImg } from './KokizChrome';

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
    code: '01',
    hasBrandPrefix: false,
    title: 'Akış ve Hızlı Tarama',
    subtitle: 'Soruları çözerken hatanın ardındaki kavram yanılgısını anında teşhis et ve adlandır.',
    accent: 'var(--violet-bright)',
    icon: <Activity size={19} />
  },
  {
    code: '02',
    hasBrandPrefix: true,
    title: 'Lab ve 3D Lab',
    subtitle:
      'Beni İkna Et, Nerede Koptun ve Düşünce Otopsisi modlarıyla çalış; kavramları 3 boyutlu incele.',
    accent: 'var(--cyan-bright)',
    icon: <FlaskConical size={19} />
  },
  {
    code: '03',
    hasBrandPrefix: false,
    title: 'Sinaptik, Eksiklerim ve Derslerim',
    subtitle:
      '30 saniyelik pratik turlarla bilgini pekiştir; eksik başlıkları ve ders saatlerini tek yerden takip et.',
    accent: 'var(--amber-bright)',
    icon: <Zap size={19} />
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
  const [exiting, setExiting] = useState(false);

  const handleComplete = () => {
    if (exiting) return;
    setExiting(true);
    window.setTimeout(() => {
      onFinishToHome();
    }, 260);
  };

  if (stage === 0) {
    return (
      <div
        style={{
          position: 'relative',
          minHeight: '100vh',
          width: '100%',
          background: '#000000',
          overflow: 'hidden',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          padding: '32px 24px'
        }}
        data-testid="launch_welcome_screen"
      >
        {/* Fixed Milky Way GIF + subtle vortex depth fading smoothly into dark balance scrim */}
        <div
          aria-hidden="true"
          style={{
            position: 'fixed',
            inset: 0,
            pointerEvents: 'none',
            overflow: 'hidden'
          }}
        >
          <img
            src={milkwayGif}
            alt=""
            style={{
              position: 'fixed',
              inset: 0,
              width: '100%',
              height: '100%',
              objectFit: 'cover',
              opacity: 0.44
            }}
          />
          <img
            src={vortexArt}
            alt=""
            style={{
              position: 'absolute',
              inset: 0,
              width: '100%',
              height: '100%',
              objectFit: 'cover',
              opacity: 0.24,
              mixBlendMode: 'screen',
              transform: 'scale(1.08)',
              animation: 'kokizVortexFloat 24s ease-in-out infinite alternate',
              willChange: 'transform'
            }}
          />
          <div
            style={{
              position: 'absolute',
              inset: 0,
              background:
                'radial-gradient(circle at 50% 45%, rgba(0,0,0,0.44) 0%, rgba(0,0,0,0.84) 64%, rgba(0,0,0,0.96) 100%)'
            }}
          />
        </div>

        <div
          style={{
            position: 'relative',
            zIndex: 1,
            width: '100%',
            maxWidth: 520,
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            textAlign: 'center',
            animation: 'kokizSlideUp 580ms cubic-bezier(0.22, 1, 0.36, 1)'
          }}
        >
          <KokizWordmarkImg height={68} />

          <div
            className="kokiz-eyebrow"
            style={{
              marginTop: 18,
              color: '#7DD3FC'
            }}
          >
            Kavram Yanılgısı Laboratuvarı
          </div>

          <h1
            className="font-headline"
            style={{
              marginTop: 8,
              fontSize: 'clamp(34px, 6.5vw, 44px)',
              lineHeight: '48px',
              fontWeight: 700,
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
              marginTop: 16,
              fontSize: 15,
              lineHeight: '24px',
              color: '#C7C9DA'
            }}
            data-testid="launch_welcome_summary"
          >
            kökiz öğrenme alanına adım at.
          </p>

          <button
            type="button"
            onClick={() => setStage(1)}
            className="kokiz-btn kokiz-btn-primary kokiz-btn-lg"
            style={{ width: '100%', maxWidth: 380, marginTop: 34, height: 56 }}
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
          position: 'relative',
          minHeight: '100vh',
          width: '100%',
          background: '#000000',
          display: 'flex',
          justifyContent: 'center',
          padding: '28px 24px',
          overflow: 'hidden'
        }}
        data-testid="guided_onboarding_flow"
      >
        <div
          aria-hidden="true"
          style={{
            position: 'fixed',
            inset: 0,
            pointerEvents: 'none',
            overflow: 'hidden'
          }}
        >
          <img
            src={milkwayGif}
            alt=""
            style={{
              position: 'fixed',
              inset: 0,
              width: '100%',
              height: '100%',
              objectFit: 'cover',
              opacity: 0.3
            }}
          />
          <div
            style={{
              position: 'absolute',
              inset: 0,
              background: 'rgba(4, 4, 10, 0.78)'
            }}
          />
        </div>

        <div
          style={{
            position: 'relative',
            zIndex: 1,
            width: '100%',
            maxWidth: 720,
            display: 'flex',
            flexDirection: 'column',
            justifyContent: 'space-between',
            minHeight: 'calc(100vh - 56px)',
            animation: 'kokizSlideUp 420ms cubic-bezier(0.22, 1, 0.36, 1)'
          }}
        >
          <div>
            {/* Two-column top balance showcase */}
            <div
              className="kokiz-art-banner"
              style={{
                marginBottom: 20,
                borderColor: 'rgba(139, 92, 246, 0.28)',
                padding: '22px 24px'
              }}
            >
              <img
                src={figureArt}
                alt="kökiz akıl yürütme katmanı"
                className="kokiz-art-banner-img"
                style={{ objectPosition: 'center 26%', opacity: 0.56 }}
              />
              <div className="kokiz-art-banner-scrim" />
              <div className="kokiz-art-banner-body kokiz-hero-split" style={{ gap: 20 }}>
                <div>
                  <div className="kokiz-eyebrow" style={{ color: '#7DD3FC', marginBottom: 8 }}>
                    Çalışma Mantığı
                  </div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 12, flexWrap: 'wrap' }}>
                    <KokizWordmarkImg height={42} />
                    <h2
                      className="font-headline"
                      style={{
                        fontSize: 'clamp(22px, 4vw, 28px)',
                        lineHeight: '32px',
                        fontWeight: 700,
                        color: '#F8FAFC'
                      }}
                    >
                      ne işe yarar?
                    </h2>
                  </div>
                </div>
                <p
                  style={{
                    fontSize: 14,
                    lineHeight: '22px',
                    color: '#D4D6E4'
                  }}
                >
                  kökiz, yanlış cevabı yalnızca işaretlemek yerine hatanın kaynağındaki gizli
                  varsayımı bulur, kavram yanılgısını adlandırır ve somut karşı örneklerle kalıcı
                  olarak onarır.
                </p>
              </div>
            </div>

            {/* Hairline-divided rows for the 3 core areas */}
            <div
              className="kokiz-row-table"
              style={{
                background: 'rgba(9, 9, 13, 0.84)',
                borderColor: '#1e1e26'
              }}
            >
              {INTRO_AREAS.map((area) => (
                <div
                  key={area.title}
                  className="kokiz-row-item"
                  style={{
                    borderBottomColor: '#1e1e26',
                    display: 'grid',
                    gridTemplateColumns: '36px 34px minmax(0, 1fr)',
                    gap: 12,
                    alignItems: 'center'
                  }}
                >
                  <span
                    className="font-mono"
                    style={{ fontSize: 12, fontWeight: 600, color: '#8e8ea0' }}
                  >
                    {area.code}
                  </span>
                  <div
                    style={{
                      width: 34,
                      height: 34,
                      borderRadius: 8,
                      background: `color-mix(in srgb, ${area.accent} 16%, transparent)`,
                      color: area.accent,
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center'
                    }}
                  >
                    {area.icon}
                  </div>
                  <div style={{ minWidth: 0 }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 6, flexWrap: 'wrap' }}>
                      {area.hasBrandPrefix && <KokizWordmarkImg height={16} />}
                      <span
                        className="font-headline"
                        style={{ fontSize: 15, fontWeight: 700, color: '#F8FAFC' }}
                      >
                        {area.title}
                      </span>
                    </div>
                    <p style={{ marginTop: 3, fontSize: 13, lineHeight: '19px', color: '#A9ACC0' }}>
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
                height: 52,
                borderRadius: 8,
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
              style={{ flex: 1, height: 52, borderRadius: 8 }}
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

  return (
    <div
      style={{
        opacity: exiting ? 0 : 1,
        transform: exiting ? 'scale(0.985)' : 'scale(1)',
        transition: 'opacity 260ms cubic-bezier(0.22, 1, 0.36, 1), transform 260ms cubic-bezier(0.22, 1, 0.36, 1)'
      }}
    >
      <StarryCrescentEntryStage onBack={() => setStage(1)} onStartApp={handleComplete} />
    </div>
  );
};

const StarryCrescentEntryStage: React.FC<{ onBack: () => void; onStartApp: () => void }> = ({
  onBack,
  onStartApp
}) => {
  const scrollContainerRef = useRef<HTMLDivElement | null>(null);
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const touchStartYRef = useRef<number | null>(null);
  const [hasScrolledReveal, setHasScrolledReveal] = useState(false);

  const stars = useMemo<StarSpec[]>(() => {
    return Array.from({ length: 82 }, (_, idx) => {
      const h1 = ((idx * 73856093) ^ (idx * 19349663)) >>> 0;
      const h2 = ((idx * 83492791) ^ (idx * 297121507)) >>> 0;
      const h3 = ((idx * 49979687) ^ (idx * 15485863)) >>> 0;
      return {
        xFraction: (h1 % 1000) / 1000,
        yFraction: (h2 % 1000) / 1000,
        radius: 0.75 + (h3 % 13) / 10,
        baseAlpha: 0.32 + (h1 % 48) / 100,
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
      ctx.clearRect(0, 0, w, h);

      const tSec = (nowMs - startMs) / 1000;
      for (const star of stars) {
        const pulse = prefersReducedMotion
          ? 0.8
          : 0.55 + 0.45 * Math.sin(tSec * 1.3 * star.speedFactor + star.phaseRad);
        const alpha = Math.max(0.14, Math.min(0.96, star.baseAlpha * pulse));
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

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'ArrowDown' || e.key === 'PageDown' || e.key === ' ') {
        setHasScrolledReveal(true);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, []);

  return (
    <div
      ref={scrollContainerRef}
      onScroll={(e) => {
        if (e.currentTarget.scrollTop > 10) {
          triggerReveal();
        }
      }}
      onWheel={(e) => {
        if (Math.abs(e.deltaY) > 4) {
          triggerReveal();
        }
      }}
      onTouchStart={(e) => {
        touchStartYRef.current = e.touches[0]?.clientY ?? null;
      }}
      onTouchMove={(e) => {
        if (touchStartYRef.current !== null && e.touches[0]) {
          const delta = Math.abs(e.touches[0].clientY - touchStartYRef.current);
          if (delta > 10) {
            triggerReveal();
          }
        }
      }}
      style={{
        position: 'relative',
        width: '100%',
        height: '100vh',
        overflowY: 'auto',
        background: '#000000',
        overscrollBehavior: 'contain'
      }}
      data-testid="starry_crescent_screen"
    >
      {/* Fixed Milky Way GIF + dark balance scrim beneath twinkling white stars */}
      <div
        aria-hidden="true"
        style={{
          position: 'fixed',
          inset: 0,
          pointerEvents: 'none',
          zIndex: 0
        }}
      >
        <img
          src={milkwayGif}
          alt=""
          style={{
            position: 'fixed',
            inset: 0,
            width: '100%',
            height: '100%',
            objectFit: 'cover',
            opacity: 0.38
          }}
        />
        <div
          style={{
            position: 'absolute',
            inset: 0,
            background:
              'radial-gradient(circle at 50% 48%, rgba(0,0,0,0.42) 0%, rgba(0,0,0,0.82) 72%, rgba(0,0,0,0.95) 100%)'
          }}
        />
      </div>

      <canvas
        ref={canvasRef}
        aria-hidden="true"
        style={{
          position: 'fixed',
          inset: 0,
          pointerEvents: 'none',
          zIndex: 1
        }}
      />

      <button
        type="button"
        onClick={onBack}
        className="kokiz-btn kokiz-btn-outline kokiz-btn-sm"
        style={{
          position: 'fixed',
          top: 16,
          left: 16,
          zIndex: 5,
          minHeight: 40,
          height: 40,
          padding: '6px 12px',
          background: 'rgba(9, 9, 13, 0.72)',
          borderColor: '#2E2E3A',
          color: '#E6E7F2',
          backdropFilter: 'blur(10px)'
        }}
        data-testid="starry_prev_button"
      >
        <ArrowLeft size={16} />
        <span>Geri</span>
      </button>

      <div
        style={{
          position: 'relative',
          zIndex: 2,
          minHeight: 'calc(100vh + 160px)',
          width: '100%',
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center'
        }}
      >
        {/* Full viewport centerpiece: pure white crescent behind kökiz PNG wordmark */}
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
              width: 268,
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
              style={{
                position: 'absolute',
                left: '50%',
                top: '50%',
                transform: 'translate(-50%, -50%)',
                pointerEvents: 'none'
              }}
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

            <div
              style={{
                position: 'relative',
                zIndex: 2,
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                filter: 'drop-shadow(0 6px 24px rgba(0, 0, 0, 0.92))'
              }}
            >
              <KokizWordmarkImg height={76} testId="starry_kokiz_wordmark" />
            </div>
          </div>

          {/* Minimal scroll cue hairline before reveal */}
          <div
            aria-hidden="true"
            style={{
              position: 'absolute',
              bottom: 34,
              width: 1.5,
              height: 30,
              borderRadius: 999,
              background: 'linear-gradient(180deg, rgba(255,255,255,0), rgba(255,255,255,0.72))',
              opacity: hasScrolledReveal ? 0 : 1,
              animation: hasScrolledReveal ? 'none' : 'kokizScrollCue 1.8s ease-in-out infinite',
              transition: 'opacity 220ms ease',
              pointerEvents: 'none'
            }}
          />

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
              willChange: 'opacity, transform',
              transition: 'opacity 340ms cubic-bezier(0.22, 1, 0.36, 1), transform 340ms cubic-bezier(0.22, 1, 0.36, 1)'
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
