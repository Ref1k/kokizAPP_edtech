import React, { useEffect, useRef, useState } from 'react';
import { Box, Pause, Play, RotateCcw, Sparkles, ZoomIn, ZoomOut } from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { AiDisclaimerStrip } from '../components/KokizChrome';
import { Scene3DColorRole } from '../types/kokiz';

const PRESET_PROMPTS = [
  'Serbest cisim diyagramı ve eğik düzlem kuvvetleri',
  'Rüzgar akışı ve basınç farkı',
  'Silindirik su tankı dolum hacmi',
  'Küp ve silindir kesit geometrisi',
  'Yörünge ve merkezkaç çekim alanı'
];

function resolveCanvasColor(role: Scene3DColorRole): string {
  switch (role) {
    case 'cyan':
      return '#38bdf8';
    case 'amber':
      return '#f59e0b';
    case 'success':
      return '#34d399';
    case 'danger':
      return '#fb7185';
    case 'neutral':
      return '#94a3b8';
    case 'violet':
    default:
      return '#8b5cf6';
  }
}

export const Scene3DPage: React.FC = () => {
  const { scene3DPrompt, setScene3DPrompt, activeScene3D, scene3DLoading, scene3DError, generate3DScene } = useKokiz();

  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const [yaw, setYaw] = useState(0.58);
  const [pitch, setPitch] = useState(0.38);
  const [zoom, setZoom] = useState(1.0);
  const [autoOrbit, setAutoOrbit] = useState(true);
  const [showVectors, setShowVectors] = useState(true);
  const [paramValue, setParamValue] = useState(activeScene3D.sliderDefault);
  const dragRef = useRef<{ active: boolean; lastX: number; lastY: number }>({ active: false, lastX: 0, lastY: 0 });

  useEffect(() => {
    setParamValue(activeScene3D.sliderDefault);
  }, [activeScene3D]);

  useEffect(() => {
    let rafId = 0;
    let phase = 0;

    const renderFrame = () => {
      const canvas = canvasRef.current;
      if (canvas) {
        const dpr = window.devicePixelRatio || 1;
        const rect = canvas.getBoundingClientRect();
        if (rect.width > 0 && rect.height > 0) {
          canvas.width = Math.round(rect.width * dpr);
          canvas.height = Math.round(rect.height * dpr);
          const ctx = canvas.getContext('2d');
          if (ctx) {
            ctx.save();
            ctx.scale(dpr, dpr);
            const w = rect.width;
            const h = rect.height;

            // Background grid
            ctx.fillStyle = '#090b14';
            ctx.fillRect(0, 0, w, h);

            const cx = w / 2;
            const cy = h / 2 + 20;
            const scale = Math.min(w, h) * 0.145 * zoom;

            const cosY = Math.cos(yaw);
            const sinY = Math.sin(yaw);
            const cosP = Math.cos(pitch);
            const sinP = Math.sin(pitch);

            const project = (px: number, py: number, pz: number) => {
              const rx = px * cosY - pz * sinY;
              const rz1 = px * sinY + pz * cosY;
              const ry = py * cosP - rz1 * sinP;
              const rz = py * sinP + rz1 * cosP;
              const depth = 6.2 / Math.max(1.8, 6.2 - rz);
              return {
                x: cx + rx * scale * depth,
                y: cy - ry * scale * depth,
                z: rz
              };
            };

            // Floor plane grid
            ctx.strokeStyle = 'rgba(139, 92, 246, 0.22)';
            ctx.lineWidth = 1;
            for (let g = -3; g <= 3; g++) {
              const a = project(g, -1.35, -3);
              const b = project(g, -1.35, 3);
              ctx.beginPath();
              ctx.moveTo(a.x, a.y);
              ctx.lineTo(b.x, b.y);
              ctx.stroke();

              const c = project(-3, -1.35, g);
              const d = project(3, -1.35, g);
              ctx.beginPath();
              ctx.moveTo(c.x, c.y);
              ctx.lineTo(d.x, d.y);
              ctx.stroke();
            }

            // Parameter factor (e.g. slope angle / fill level / flow speed)
            const span = Math.max(1, activeScene3D.sliderMax - activeScene3D.sliderMin);
            const paramRatio = (paramValue - activeScene3D.sliderMin) / span;

            // Draw wireframe boxes / shapes
            activeScene3D.objects.forEach((obj) => {
              const color = resolveCanvasColor(obj.colorRole);
              const hw = obj.w / 2;
              const hh = obj.h / 2;
              const hd = obj.d / 2;

              if (obj.shape === 'sphere' || obj.shape === 'ring') {
                const center = project(obj.x, obj.y, obj.z);
                const radius = Math.max(14, (obj.w * scale) / 2.2);
                ctx.beginPath();
                ctx.arc(center.x, center.y, radius, 0, Math.PI * 2);
                ctx.fillStyle = `${color}33`;
                ctx.fill();
                ctx.strokeStyle = color;
                ctx.lineWidth = 2.2;
                ctx.stroke();

                ctx.fillStyle = '#e2e8f0';
                ctx.font = '600 12px Inter, sans-serif';
                ctx.fillText(obj.label, center.x - 24, center.y - radius - 8);
              } else {
                const yShift = obj.shape === 'box' && activeScene3D.archetype === 'tank_volume' ? 0 : 0;
                const tiltOffset = obj.shape === 'ramp' ? (paramRatio - 0.5) * 0.7 : 0;
                const vertices = [
                  [-hw, -hh, -hd],
                  [hw, -hh - tiltOffset, -hd],
                  [hw, hh - tiltOffset, -hd],
                  [-hw, hh, -hd],
                  [-hw, -hh, hd],
                  [hw, -hh - tiltOffset, hd],
                  [hw, hh - tiltOffset, hd],
                  [-hw, hh, hd]
                ].map(([vx, vy, vz]) => project(obj.x + vx, obj.y + vy + yShift, obj.z + vz));

                const edges: Array<[number, number]> = [
                  [0, 1],
                  [1, 2],
                  [2, 3],
                  [3, 0],
                  [4, 5],
                  [5, 6],
                  [6, 7],
                  [7, 4],
                  [0, 4],
                  [1, 5],
                  [2, 6],
                  [3, 7]
                ];

                ctx.strokeStyle = color;
                ctx.lineWidth = 2;
                edges.forEach(([i, j]) => {
                  ctx.beginPath();
                  ctx.moveTo(vertices[i].x, vertices[i].y);
                  ctx.lineTo(vertices[j].x, vertices[j].y);
                  ctx.stroke();
                });

                const labelPos = project(obj.x, obj.y + hh + 0.3, obj.z);
                ctx.fillStyle = '#f8fafc';
                ctx.font = '600 12px Inter, sans-serif';
                ctx.fillText(obj.label, labelPos.x - 28, labelPos.y);
              }
            });

            // Optional flow particles
            if (activeScene3D.flowEnabled) {
              phase += 0.03 * (0.5 + paramRatio);
              ctx.fillStyle = '#38bdf8';
              for (let p = 0; p < 16; p++) {
                const t = ((p / 16 + phase) % 1) * 5 - 2.5;
                const lane = ((p % 4) - 1.5) * 0.65;
                const pt =
                  activeScene3D.flowAxis === 'y'
                    ? project(lane, t, 0)
                    : activeScene3D.flowAxis === 'z'
                      ? project(lane, 0, t)
                      : project(t, (p % 2 === 0 ? 0.35 : -0.35), lane);
                ctx.beginPath();
                ctx.arc(pt.x, pt.y, 3.2, 0, Math.PI * 2);
                ctx.fill();
              }
            }

            // Force / Field vectors
            if (showVectors) {
              activeScene3D.vectors.forEach((vec) => {
                const vColor = resolveCanvasColor(vec.colorRole);
                const scaleFactor = vec.magnitude * (0.75 + paramRatio * 0.5);
                const start = project(vec.startX, vec.startY, vec.startZ);
                const end = project(
                  vec.startX + vec.dirX * scaleFactor,
                  vec.startY + vec.dirY * scaleFactor,
                  vec.startZ + vec.dirZ * scaleFactor
                );

                ctx.strokeStyle = vColor;
                ctx.lineWidth = 3;
                ctx.beginPath();
                ctx.moveTo(start.x, start.y);
                ctx.lineTo(end.x, end.y);
                ctx.stroke();

                const angle = Math.atan2(end.y - start.y, end.x - start.x);
                ctx.fillStyle = vColor;
                ctx.beginPath();
                ctx.moveTo(end.x, end.y);
                ctx.lineTo(end.x - 10 * Math.cos(angle - 0.42), end.y - 10 * Math.sin(angle - 0.42));
                ctx.lineTo(end.x - 10 * Math.cos(angle + 0.42), end.y - 10 * Math.sin(angle + 0.42));
                ctx.closePath();
                ctx.fill();

                ctx.fillStyle = vColor;
                ctx.font = '700 12px JetBrains Mono, monospace';
                ctx.fillText(vec.label, end.x + 8, end.y + 4);
              });
            }

            ctx.restore();
          }
        }
      }

      if (autoOrbit && !dragRef.current.active) {
        setYaw((y) => y + 0.0045);
      }
      rafId = window.requestAnimationFrame(renderFrame);
    };

    rafId = window.requestAnimationFrame(renderFrame);
    return () => window.cancelAnimationFrame(rafId);
  }, [activeScene3D, autoOrbit, pitch, showVectors, yaw, zoom, paramValue]);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 10 }}>
          <div>
            <h1 className="font-display" style={{ fontSize: 24 }}>
              3D Lab • Kavram Görselleştirici
            </h1>
            <p style={{ margin: '4px 0 0', fontSize: 14, color: 'var(--ink-secondary)' }}>
              Fizik ve matematik konularını sürükle-döndür 3 boyutlu sahneye dönüştür; parametre kaydırıcısı ile kuvvetleri izle.
            </p>
          </div>
          <span className="kokiz-tag" style={{ background: 'var(--amber-container)', color: 'var(--amber-bright)' }}>
            <Box size={14} />
            {activeScene3D.archetype}
          </span>
        </div>

        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
          {PRESET_PROMPTS.map((preset) => (
            <button
              key={preset}
              type="button"
              className={`kokiz-chip ${scene3DPrompt === preset ? 'selected' : ''}`}
              onClick={() => setScene3DPrompt(preset)}
            >
              {preset}
            </button>
          ))}
        </div>

        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 10 }}>
          <input
            type="text"
            className="kokiz-input"
            style={{ flex: 1, minWidth: 240 }}
            value={scene3DPrompt}
            onChange={(e) => setScene3DPrompt(e.target.value)}
            placeholder="Örn: Kütleçekimi yörünge vektörleri, Rüzgar tüneli basınç..."
          />
          <button
            type="button"
            className="kokiz-btn kokiz-btn-primary"
            disabled={scene3DLoading}
            onClick={() => void generate3DScene(scene3DPrompt)}
          >
            <Sparkles size={16} />
            {scene3DLoading ? 'Sahne Üretiliyor...' : '3D Sahne Oluştur'}
          </button>
        </div>
        {scene3DError && <div style={{ color: 'var(--danger)', fontSize: 13 }}>{scene3DError}</div>}
      </section>

      <section className="kokiz-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
        <div style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'space-between', alignItems: 'center', gap: 10 }}>
          <div>
            <h2 className="font-display" style={{ fontSize: 20 }}>
              {activeScene3D.title}
            </h2>
            <p style={{ margin: '2px 0 0', fontSize: 13, color: 'var(--ink-secondary)' }}>{activeScene3D.subtitle}</p>
          </div>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
            <button type="button" className="kokiz-btn kokiz-btn-outline" onClick={() => setAutoOrbit((v) => !v)}>
              {autoOrbit ? <Pause size={15} /> : <Play size={15} />}
              {autoOrbit ? 'Döndürmeyi Durdur' : 'Otomatik Döndür'}
            </button>
            <button type="button" className="kokiz-btn kokiz-btn-outline" onClick={() => setShowVectors((v) => !v)}>
              {showVectors ? 'Vektörleri Gizle' : 'Vektörleri Göster'}
            </button>
            <button type="button" className="kokiz-btn kokiz-btn-outline" onClick={() => setZoom((z) => Math.min(1.8, z + 0.15))} aria-label="Yakınlaştır">
              <ZoomIn size={16} />
            </button>
            <button type="button" className="kokiz-btn kokiz-btn-outline" onClick={() => setZoom((z) => Math.max(0.6, z - 0.15))} aria-label="Uzaklaştır">
              <ZoomOut size={16} />
            </button>
            <button
              type="button"
              className="kokiz-btn kokiz-btn-outline"
              onClick={() => {
                setYaw(0.58);
                setPitch(0.38);
                setZoom(1.0);
              }}
              aria-label="Kamerayı Sıfırla"
            >
              <RotateCcw size={16} />
            </button>
          </div>
        </div>

        <canvas
          ref={canvasRef}
          onPointerDown={(e) => {
            dragRef.current = { active: true, lastX: e.clientX, lastY: e.clientY };
          }}
          onPointerMove={(e) => {
            if (!dragRef.current.active) return;
            const dx = e.clientX - dragRef.current.lastX;
            const dy = e.clientY - dragRef.current.lastY;
            dragRef.current.lastX = e.clientX;
            dragRef.current.lastY = e.clientY;
            setYaw((v) => v + dx * 0.01);
            setPitch((v) => Math.max(-1.1, Math.min(1.1, v + dy * 0.01)));
          }}
          onPointerUp={() => {
            dragRef.current.active = false;
          }}
          onPointerLeave={() => {
            dragRef.current.active = false;
          }}
          style={{
            width: '100%',
            height: 360,
            borderRadius: 16,
            border: '1px solid var(--surface-outline)',
            cursor: 'grab',
            touchAction: 'none'
          }}
        />

        <div className="kokiz-card-muted" style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', fontSize: 13 }}>
            <strong>{activeScene3D.sliderLabel}</strong>
            <span className="font-mono" style={{ color: 'var(--cyan-bright)' }}>
              {paramValue.toFixed(1)} {activeScene3D.sliderUnit}
            </span>
          </div>
          <input
            type="range"
            min={activeScene3D.sliderMin}
            max={activeScene3D.sliderMax}
            step={0.5}
            value={paramValue}
            onChange={(e) => setParamValue(Number(e.target.value))}
          />
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: 12, justifyContent: 'space-between', fontSize: 13 }}>
            <span className="font-mono" style={{ color: 'var(--violet-bright)' }}>
              {activeScene3D.principleFormula}
            </span>
            <span style={{ color: 'var(--ink-secondary)' }}>{activeScene3D.misconceptionNote}</span>
          </div>
        </div>
        <AiDisclaimerStrip />
      </section>
    </div>
  );
};
