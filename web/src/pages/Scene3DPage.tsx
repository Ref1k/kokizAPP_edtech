import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  Box,
  ChevronDown,
  ChevronUp,
  Crosshair,
  RefreshCw,
  Sparkles
} from 'lucide-react';
import { useKokiz } from '../context/KokizContext';
import { GuestTrialInlineBanner } from '../components/LegalSecurity';
import { Scene3DColorRole, Scene3DPrimitive } from '../types/kokiz';
import vortexArt from '../assets/kokiz_vortex_art.jpg';

const QUICK_3D_IDEAS = [
  'Rüzgar ve kanat akışı',
  'Tank dolum dinamiği',
  'Serbest cisim diyagramı',
  'Türev 3D yüzeyi',
  'Koni ve silindir hacmi',
  'Yörünge ve çekim alanı'
];

interface Vec3 {
  x: number;
  y: number;
  z: number;
}

interface ProjectedPoint {
  x: number;
  y: number;
  depth: number;
}

interface ShadedQuad {
  p0: ProjectedPoint;
  p1: ProjectedPoint;
  p2: ProjectedPoint;
  p3: ProjectedPoint;
  avgDepth: number;
  fill: string;
  stroke: string | null;
}

interface ProjectedLabel {
  text: string;
  x: number;
  y: number;
  color: string;
}

function roleRgb(role: Scene3DColorRole): [number, number, number] {
  switch (role) {
    case 'cyan':
      return [56, 189, 248];
    case 'amber':
      return [251, 191, 36];
    case 'success':
      return [16, 185, 129];
    case 'danger':
      return [244, 63, 94];
    case 'neutral':
      return [148, 163, 184];
    case 'violet':
    default:
      return [139, 92, 246];
  }
}

function roleLabelColor(role: Scene3DColorRole): string {
  switch (role) {
    case 'cyan':
      return '#7dd3fc';
    case 'amber':
      return '#fde68a';
    case 'success':
      return '#6ee7b7';
    case 'danger':
      return '#fda4af';
    case 'neutral':
      return '#e2e8f0';
    case 'violet':
    default:
      return '#c4b5fd';
  }
}

function shadedRgba(rgb: [number, number, number], shade: number, alpha: number): string {
  const r = Math.max(0, Math.min(255, Math.round(rgb[0] * shade)));
  const g = Math.max(0, Math.min(255, Math.round(rgb[1] * shade)));
  const b = Math.max(0, Math.min(255, Math.round(rgb[2] * shade)));
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}

function clamp(v: number, min: number, max: number): number {
  return Math.max(min, Math.min(max, v));
}

function surfaceHeight(formulaType: string, x: number, z: number, sliderNorm: number, simTime: number): Vec3 {
  switch (formulaType.toLowerCase()) {
    case 'wave': {
      const freq = 1.2 + sliderNorm * 2.2;
      const wy = 0.65 * Math.sin(x * freq - simTime * 3.0) * Math.cos(z * 1.1);
      return { x, y: wy, z };
    }
    case 'paraboloid': {
      const k = 0.14 + sliderNorm * 0.25;
      return { x, y: (x * x + z * z) * k - 0.85, z };
    }
    case 'saddle': {
      const k = 0.14 + sliderNorm * 0.2;
      return { x, y: (x * x - z * z) * k, z };
    }
    default: {
      const mathX = x + 1;
      const mathY = mathX * mathX * mathX - 3 * mathX * mathX - 9 * mathX + 5;
      const wy = mathY / 13.5 - 0.1 + 0.08 * Math.cos(z * 1.4);
      return { x: x * 0.95, y: wy, z };
    }
  }
}

export const Scene3DPage: React.FC = () => {
  const {
    scene3DPrompt,
    setScene3DPrompt,
    activeScene3D,
    scene3DLoading,
    scene3DError,
    generate3DScene,
    hasUsedGuestTrial,
    openAuthSheet
  } = useKokiz();

  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const [autoOrbit, setAutoOrbit] = useState(true);
  const [promptExpanded, setPromptExpanded] = useState(true);
  const [dockExpanded, setDockExpanded] = useState(true);
  const [sliderValue, setSliderValue] = useState(activeScene3D.sliderDefault);

  const cameraRef = useRef({
    targetYaw: -0.62,
    targetPitch: 0.46,
    currentYaw: -0.62,
    currentPitch: 0.46,
    zoom: 1.0,
    simTime: 0,
    motionOffset: 0,
    dragging: false,
    lastX: 0,
    lastY: 0
  });

  useEffect(() => {
    setSliderValue(clamp(activeScene3D.sliderDefault, activeScene3D.sliderMin, activeScene3D.sliderMax));
  }, [activeScene3D]);

  const sliderNorm = useMemo(() => {
    const span = Math.max(0.001, activeScene3D.sliderMax - activeScene3D.sliderMin);
    return clamp((sliderValue - activeScene3D.sliderMin) / span, 0, 1);
  }, [sliderValue, activeScene3D.sliderMin, activeScene3D.sliderMax]);

  useEffect(() => {
    let rafId = 0;
    let lastTs = performance.now();

    const renderFrame = (now: number) => {
      const dt = clamp((now - lastTs) / 1000, 0.001, 0.05);
      lastTs = now;
      const cam = cameraRef.current;
      cam.simTime += dt;

      if (autoOrbit && !cam.dragging) {
        cam.targetYaw += dt * 0.22;
      }

      const alpha = 1 - Math.exp(-8.5 * dt);
      cam.currentYaw += (cam.targetYaw - cam.currentYaw) * alpha;
      cam.currentPitch += (cam.targetPitch - cam.currentPitch) * alpha;

      if (activeScene3D.archetype === 'rigid_forces') {
        cam.motionOffset = (cam.motionOffset + dt * (0.2 + sliderNorm * 0.85)) % 1.8;
      } else {
        cam.motionOffset = 0;
      }

      const canvas = canvasRef.current;
      if (canvas) {
        const dpr = window.devicePixelRatio || 1;
        const rect = canvas.getBoundingClientRect();
        if (rect.width > 0 && rect.height > 0) {
          const targetW = Math.round(rect.width * dpr);
          const targetH = Math.round(rect.height * dpr);
          if (canvas.width !== targetW || canvas.height !== targetH) {
            canvas.width = targetW;
            canvas.height = targetH;
          }
          const ctx = canvas.getContext('2d');
          if (ctx) {
            ctx.save();
            ctx.scale(dpr, dpr);
            const w = rect.width;
            const h = rect.height;

            // Deep studio backdrop matching Android Scene3DScreen.kt with subtle vortex depth bleed
            ctx.clearRect(0, 0, w, h);
            const bgGrad = ctx.createLinearGradient(0, 0, 0, h);
            bgGrad.addColorStop(0, 'rgba(6, 8, 17, 0.84)');
            bgGrad.addColorStop(0.5, 'rgba(13, 20, 38, 0.72)');
            bgGrad.addColorStop(1, 'rgba(5, 5, 8, 0.90)');
            ctx.fillStyle = bgGrad;
            ctx.fillRect(0, 0, w, h);

            const glowColor =
              activeScene3D.archetype === 'surface_plot' || activeScene3D.archetype === 'orbital_field'
                ? 'rgba(139, 92, 246, 0.20)'
                : activeScene3D.archetype === 'tank_volume' || activeScene3D.archetype === 'fluid_wind_flow'
                  ? 'rgba(56, 189, 248, 0.20)'
                  : 'rgba(245, 158, 11, 0.16)';

            const radGlow = ctx.createRadialGradient(
              w * 0.5,
              h * 0.48,
              0,
              w * 0.5,
              h * 0.48,
              Math.min(w, h) * 0.55
            );
            radGlow.addColorStop(0, glowColor);
            radGlow.addColorStop(1, 'transparent');
            ctx.fillStyle = radGlow;
            ctx.fillRect(0, 0, w, h);

            const centerX = w * 0.5;
            const centerY = h * 0.52;
            const focal = Math.min(w, h) * 0.78 * cam.zoom;
            const camDist = 8.6;
            const cosY = Math.cos(cam.currentYaw);
            const sinY = Math.sin(cam.currentYaw);
            const cosP = Math.cos(cam.currentPitch);
            const sinP = Math.sin(cam.currentPitch);

            const project = (p: Vec3): ProjectedPoint => {
              const rx = p.x * cosY - p.z * sinY;
              const rz1 = p.x * sinY + p.z * cosY;
              const ry = p.y * cosP - rz1 * sinP;
              const rz = p.y * sinP + rz1 * cosP + camDist;
              const safeZ = Math.max(1.2, rz);
              const s = focal / safeZ;
              return { x: centerX + rx * s, y: centerY - ry * s, depth: safeZ };
            };

            // Ground perspective grid
            for (let g = -4; g <= 4; g++) {
              const a1 = project({ x: g, y: -1.55, z: -4 });
              const a2 = project({ x: g, y: -1.55, z: 4 });
              ctx.strokeStyle = 'rgba(56, 189, 248, 0.15)';
              ctx.lineWidth = 1;
              ctx.beginPath();
              ctx.moveTo(a1.x, a1.y);
              ctx.lineTo(a2.x, a2.y);
              ctx.stroke();

              const b1 = project({ x: -4, y: -1.55, z: g });
              const b2 = project({ x: 4, y: -1.55, z: g });
              ctx.strokeStyle = 'rgba(139, 92, 246, 0.13)';
              ctx.beginPath();
              ctx.moveTo(b1.x, b1.y);
              ctx.lineTo(b2.x, b2.y);
              ctx.stroke();
            }

            const quads: ShadedQuad[] = [];
            const labels: ProjectedLabel[] = [];
            const floorY = -1.55;

            // Surface mesh if surface_plot
            if (activeScene3D.archetype === 'surface_plot') {
              const xSteps = 22;
              const zSteps = 8;
              const lightDir: Vec3 = { x: 0.45, y: 0.78, z: -0.42 };
              for (let ix = 0; ix < xSteps; ix++) {
                const x0 = -2.8 + (5.6 * ix) / xSteps;
                const x1 = -2.8 + (5.6 * (ix + 1)) / xSteps;
                for (let iz = 0; iz < zSteps; iz++) {
                  const z0 = -1.6 + (3.2 * iz) / zSteps;
                  const z1 = -1.6 + (3.2 * (iz + 1)) / zSteps;
                  const v0 = surfaceHeight('cubic', x0, z0, sliderNorm, cam.simTime);
                  const v1 = surfaceHeight('cubic', x1, z0, sliderNorm, cam.simTime);
                  const v2 = surfaceHeight('cubic', x1, z1, sliderNorm, cam.simTime);
                  const v3 = surfaceHeight('cubic', x0, z1, sliderNorm, cam.simTime);

                  const ux = v1.x - v0.x;
                  const uy = v1.y - v0.y;
                  const uz = v1.z - v0.z;
                  const vx = v3.x - v0.x;
                  const vy = v3.y - v0.y;
                  const vz = v3.z - v0.z;
                  const nx = uy * vz - uz * vy;
                  const ny = uz * vx - ux * vz;
                  const nz = ux * vy - uy * vx;
                  const nLen = Math.max(0.001, Math.hypot(nx, ny, nz));
                  const dot = Math.abs((nx * lightDir.x + ny * lightDir.y + nz * lightDir.z) / nLen);
                  const shade = clamp(0.42 + 0.58 * dot, 0.35, 1);

                  const avgY = (v0.y + v1.y + v2.y + v3.y) * 0.25;
                  const rgb: [number, number, number] =
                    avgY > 0.65 ? [245, 158, 11] : avgY > 0.05 ? [139, 92, 246] : [56, 189, 248];
                  const p0 = project(v0);
                  const p1 = project(v1);
                  const p2 = project(v2);
                  const p3 = project(v3);
                  quads.push({
                    p0,
                    p1,
                    p2,
                    p3,
                    avgDepth: (p0.depth + p1.depth + p2.depth + p3.depth) * 0.25,
                    fill: shadedRgba(rgb, shade, 0.78),
                    stroke: 'rgba(248, 250, 252, 0.22)'
                  });
                }
              }
            }

            const shiftX =
              activeScene3D.archetype === 'rigid_forces' ? (cam.motionOffset - 0.9) * 0.45 : 0;

            const spheres: Array<{ obj: Scene3DPrimitive; cx: number; cy: number; cz: number; p: ProjectedPoint }> = [];

            const addBoxQuads = (
              minX: number,
              maxX: number,
              minY: number,
              maxY: number,
              minZ: number,
              maxZ: number,
              rgb: [number, number, number]
            ) => {
              const corners: Vec3[] = [
                { x: minX, y: minY, z: minZ },
                { x: maxX, y: minY, z: minZ },
                { x: maxX, y: maxY, z: minZ },
                { x: minX, y: maxY, z: minZ },
                { x: minX, y: minY, z: maxZ },
                { x: maxX, y: minY, z: maxZ },
                { x: maxX, y: maxY, z: maxZ },
                { x: minX, y: maxY, z: maxZ }
              ];
              const faces: Array<[number[], number, string]> = [
                [[3, 2, 6, 7], 1.0, 'rgba(255,255,255,0.40)'],
                [[0, 1, 2, 3], 0.78, 'rgba(255,255,255,0.26)'],
                [[4, 5, 6, 7], 0.62, 'rgba(255,255,255,0.20)'],
                [[1, 5, 6, 2], 0.86, 'rgba(255,255,255,0.26)'],
                [[0, 4, 7, 3], 0.56, 'rgba(255,255,255,0.20)']
              ];
              faces.forEach(([idx, shade, edge]) => {
                const p0 = project(corners[idx[0]]);
                const p1 = project(corners[idx[1]]);
                const p2 = project(corners[idx[2]]);
                const p3 = project(corners[idx[3]]);
                quads.push({
                  p0,
                  p1,
                  p2,
                  p3,
                  avgDepth: (p0.depth + p1.depth + p2.depth + p3.depth) * 0.25,
                  fill: shadedRgba(rgb, shade, 0.92),
                  stroke: edge
                });
              });
            };

            const addCylinderQuads = (
              cx: number,
              bottomY: number,
              cz: number,
              radius: number,
              height: number,
              rgb: [number, number, number],
              alphaVal: number
            ) => {
              const segments = 12;
              const topY = bottomY + height;
              const topPts: ProjectedPoint[] = [];
              for (let i = 0; i < segments; i++) {
                const a0 = (2 * Math.PI * i) / segments;
                const a1 = (2 * Math.PI * (i + 1)) / segments;
                const b0 = project({ x: cx + Math.cos(a0) * radius, y: bottomY, z: cz + Math.sin(a0) * radius });
                const b1 = project({ x: cx + Math.cos(a1) * radius, y: bottomY, z: cz + Math.sin(a1) * radius });
                const t1 = project({ x: cx + Math.cos(a1) * radius, y: topY, z: cz + Math.sin(a1) * radius });
                const t0 = project({ x: cx + Math.cos(a0) * radius, y: topY, z: cz + Math.sin(a0) * radius });
                topPts.push(t0);
                const shade = clamp(0.55 + 0.45 * Math.abs(Math.cos(a0)), 0.4, 1);
                quads.push({
                  p0: b0,
                  p1: b1,
                  p2: t1,
                  p3: t0,
                  avgDepth: (b0.depth + b1.depth + t1.depth + t0.depth) * 0.25,
                  fill: shadedRgba(rgb, shade, alphaVal),
                  stroke: 'rgba(255,255,255,0.25)'
                });
              }
              const pTopCenter = project({ x: cx, y: topY, z: cz });
              for (let i = 0; i < segments; i += 2) {
                const p1 = topPts[i];
                const p2 = topPts[(i + 1) % segments];
                const p3 = topPts[(i + 2) % segments];
                quads.push({
                  p0: pTopCenter,
                  p1,
                  p2,
                  p3,
                  avgDepth: (pTopCenter.depth + p1.depth + p2.depth + p3.depth) * 0.25,
                  fill: shadedRgba(rgb, 1, Math.min(0.96, alphaVal + 0.1)),
                  stroke: 'rgba(255,255,255,0.33)'
                });
              }
            };

            const addConeQuads = (
              cx: number,
              bottomY: number,
              cz: number,
              radius: number,
              height: number,
              rgb: [number, number, number]
            ) => {
              const segments = 12;
              const apex = project({ x: cx, y: bottomY + height, z: cz });
              for (let i = 0; i < segments; i++) {
                const a0 = (2 * Math.PI * i) / segments;
                const a1 = (2 * Math.PI * (i + 1)) / segments;
                const b0 = project({ x: cx + Math.cos(a0) * radius, y: bottomY, z: cz + Math.sin(a0) * radius });
                const b1 = project({ x: cx + Math.cos(a1) * radius, y: bottomY, z: cz + Math.sin(a1) * radius });
                const shade = clamp(0.52 + 0.48 * Math.abs(Math.cos(a0)), 0.45, 1);
                quads.push({
                  p0: b0,
                  p1: b1,
                  p2: apex,
                  p3: apex,
                  avgDepth: (b0.depth + b1.depth + apex.depth) / 3,
                  fill: shadedRgba(rgb, shade, 0.9),
                  stroke: 'rgba(255,255,255,0.27)'
                });
              }
            };

            activeScene3D.objects.forEach((obj) => {
              const rgb = roleRgb(obj.colorRole);
              const cx = clamp(obj.x + shiftX, -3.2, 3.2);
              const cy = clamp(obj.y, -1.55, 2.2);
              const cz = clamp(obj.z, -2.5, 2.5);
              const ow = clamp(obj.w, 0.35, 3.4);
              const oh = clamp(obj.h, 0.35, 3.2);
              const od = clamp(obj.d, 0.35, 3.4);

              if (obj.shape === 'cylinder') {
                const radius = clamp(Math.min(ow, od) * 0.5, 0.3, 1.7);
                const liveFill =
                  activeScene3D.archetype === 'tank_volume'
                    ? clamp(sliderNorm, 0.06, 0.96)
                    : obj.fillLevel && obj.fillLevel > 0
                      ? clamp(obj.fillLevel, 0.06, 0.96)
                      : 0;
                if (liveFill > 0) {
                  addCylinderQuads(cx, cy, cz, radius, oh, rgb, 0.28);
                  const liquidH = Math.max(0.14, oh * liveFill);
                  const waveBob = 0.03 * Math.sin(cam.simTime * 3.6);
                  addCylinderQuads(
                    cx,
                    cy + 0.02,
                    cz,
                    radius * 0.88,
                    clamp(liquidH + waveBob, 0.1, oh * 0.97),
                    [56, 189, 248],
                    0.88
                  );
                } else {
                  addCylinderQuads(cx, cy, cz, radius, oh, rgb, 0.9);
                }
              } else if (obj.shape === 'cone') {
                const radius = clamp(Math.min(ow, od) * 0.5, 0.3, 1.7);
                const scaledH =
                  activeScene3D.archetype === 'geometric_solids' ? oh * (0.7 + 0.5 * sliderNorm) : oh;
                addConeQuads(cx, cy, cz, radius, scaledH, rgb);
              } else if (obj.shape === 'sphere' || obj.shape === 'ring') {
                const pCenter = project({ x: cx, y: cy + oh * 0.5, z: cz });
                spheres.push({ obj, cx, cy: cy + oh * 0.5, cz, p: pCenter });
              } else {
                addBoxQuads(
                  cx - ow * 0.5,
                  cx + ow * 0.5,
                  Math.max(floorY, cy),
                  Math.max(floorY + 0.25, cy + oh),
                  cz - od * 0.5,
                  cz + od * 0.5,
                  rgb
                );
              }

              if (obj.label) {
                const labelPos = project({ x: cx, y: cy + oh + 0.35, z: cz });
                labels.push({ text: obj.label, x: labelPos.x, y: labelPos.y, color: roleLabelColor(obj.colorRole) });
              }
            });

            // Painter's algorithm sort
            quads.sort((a, b) => b.avgDepth - a.avgDepth);
            quads.forEach((q) => {
              ctx.beginPath();
              ctx.moveTo(q.p0.x, q.p0.y);
              ctx.lineTo(q.p1.x, q.p1.y);
              ctx.lineTo(q.p2.x, q.p2.y);
              ctx.lineTo(q.p3.x, q.p3.y);
              ctx.closePath();
              ctx.fillStyle = q.fill;
              ctx.fill();
              if (q.stroke) {
                ctx.strokeStyle = q.stroke;
                ctx.lineWidth = 1.1;
                ctx.stroke();
              }
            });

            // Shaded spheres
            spheres.sort((a, b) => b.p.depth - a.p.depth);
            spheres.forEach(({ obj, p }) => {
              const rPx = clamp(
                (clamp(Math.min(obj.w, obj.h), 0.4, 2.2) * 0.5 * (Math.min(w, h) * 0.72)) / p.depth,
                16,
                110
              );
              const rgb = roleRgb(obj.colorRole);
              const g = ctx.createRadialGradient(
                p.x - rPx * 0.28,
                p.y - rPx * 0.28,
                rPx * 0.08,
                p.x,
                p.y,
                rPx * 1.2
              );
              g.addColorStop(0, 'rgba(255,255,255,0.85)');
              g.addColorStop(0.55, `rgb(${rgb[0]},${rgb[1]},${rgb[2]})`);
              g.addColorStop(1, `rgba(${rgb[0]},${rgb[1]},${rgb[2]},0.35)`);
              ctx.beginPath();
              ctx.arc(p.x, p.y, rPx, 0, Math.PI * 2);
              ctx.fillStyle = g;
              ctx.fill();
              ctx.strokeStyle = 'rgba(255,255,255,0.3)';
              ctx.lineWidth = 1.5;
              ctx.stroke();
            });

            // Surface probe
            if (activeScene3D.archetype === 'surface_plot') {
              const probeX = (sliderValue - 1) >= -3 && (sliderValue - 1) <= 3 ? sliderValue - 1 : -2.4 + sliderNorm * 4.8;
              const probePos = surfaceHeight('cubic', probeX, 0, sliderNorm, cam.simTime);
              const delta = 0.08;
              const nextPos = surfaceHeight('cubic', probeX + delta, 0, sliderNorm, cam.simTime);
              const slopeY = (nextPos.y - probePos.y) / delta;
              const dx = 0.7;
              const tL = project({ x: probePos.x - dx, y: probePos.y - slopeY * dx, z: 0 });
              const tR = project({ x: probePos.x + dx, y: probePos.y + slopeY * dx, z: 0 });
              const pProbe = project(probePos);
              ctx.strokeStyle = '#f8fafc';
              ctx.lineWidth = 3;
              ctx.beginPath();
              ctx.moveTo(tL.x, tL.y);
              ctx.lineTo(tR.x, tR.y);
              ctx.stroke();
              ctx.beginPath();
              ctx.arc(pProbe.x, pProbe.y, 7, 0, Math.PI * 2);
              ctx.fillStyle = '#38bdf8';
              ctx.fill();
              ctx.beginPath();
              ctx.arc(pProbe.x, pProbe.y, 3.2, 0, Math.PI * 2);
              ctx.fillStyle = '#ffffff';
              ctx.fill();
            }

            // Flow streamlines
            if (activeScene3D.flowEnabled || activeScene3D.archetype === 'fluid_wind_flow') {
              const speed = 0.45 + sliderNorm * 1.55;
              for (let i = 0; i < 18; i++) {
                const lane = (i % 6) - 2.5;
                const depthLane = (Math.floor(i / 6) - 1) * 0.9;
                const phase = (cam.simTime * speed + i * 0.23) % 1;
                let sVec: Vec3;
                let eVec: Vec3;
                if (activeScene3D.flowAxis === 'y') {
                  const py = -1.2 + phase * 2.8;
                  sVec = { x: lane * 0.55, y: py - 0.35, z: depthLane };
                  eVec = { x: lane * 0.55, y: py + 0.15, z: depthLane };
                } else {
                  const px = -3.2 + phase * 6.4;
                  const lift = 0.25 * Math.sin(px * 0.9);
                  sVec = { x: px - 0.45, y: lane * 0.45 + 0.35 + lift, z: depthLane };
                  eVec = { x: px + 0.15, y: lane * 0.45 + 0.35 + lift, z: depthLane };
                }
                const pA = project(sVec);
                const pB = project(eVec);
                ctx.strokeStyle = 'rgba(56, 189, 248, 0.67)';
                ctx.lineWidth = 2.4;
                ctx.beginPath();
                ctx.moveTo(pA.x, pA.y);
                ctx.lineTo(pB.x, pB.y);
                ctx.stroke();
                ctx.beginPath();
                ctx.arc(pB.x, pB.y, 3, 0, Math.PI * 2);
                ctx.fillStyle = '#e0f2fe';
                ctx.fill();
              }
            }

            // Vectors
            const vecScale = 0.55 + 0.95 * sliderNorm;
            activeScene3D.vectors.forEach((vec) => {
              const len = Math.max(0.01, Math.hypot(vec.dirX, vec.dirY, vec.dirZ));
              const ux = vec.dirX / len;
              const uy = vec.dirY / len;
              const uz = vec.dirZ / len;
              const dispMag = clamp(vec.magnitude / 12, 0.65, 1.9) * vecScale;
              const start: Vec3 = { x: vec.startX + shiftX, y: vec.startY, z: vec.startZ };
              const end: Vec3 = {
                x: start.x + ux * dispMag,
                y: start.y + uy * dispMag,
                z: start.z + uz * dispMag
              };
              const pS = project(start);
              const pE = project(end);
              const rgb = roleRgb(vec.colorRole);
              const col = `rgb(${rgb[0]},${rgb[1]},${rgb[2]})`;
              ctx.strokeStyle = col;
              ctx.lineWidth = 3.2;
              ctx.lineCap = 'round';
              ctx.beginPath();
              ctx.moveTo(pS.x, pS.y);
              ctx.lineTo(pE.x, pE.y);
              ctx.stroke();

              const dx = pE.x - pS.x;
              const dy = pE.y - pS.y;
              const pxLen = Math.max(1, Math.hypot(dx, dy));
              const pxUx = dx / pxLen;
              const pxUy = dy / pxLen;
              const headLen = 12;
              ctx.fillStyle = col;
              ctx.beginPath();
              ctx.moveTo(pE.x, pE.y);
              ctx.lineTo(pE.x - pxUx * headLen - pxUy * 5.5, pE.y - pxUy * headLen + pxUx * 5.5);
              ctx.lineTo(pE.x - pxUx * headLen + pxUy * 5.5, pE.y - pxUy * headLen - pxUx * 5.5);
              ctx.closePath();
              ctx.fill();

              if (vec.label) {
                labels.push({
                  text: vec.label,
                  x: pE.x,
                  y: pE.y - 14,
                  color: roleLabelColor(vec.colorRole)
                });
              }
            });

            // Floating labels on canvas
            ctx.font = '700 12px "Plus Jakarta Sans", sans-serif';
            ctx.textAlign = 'center';
            ctx.textBaseline = 'middle';
            labels.forEach((lbl) => {
              const tw = ctx.measureText(lbl.text).width + 16;
              ctx.fillStyle = 'rgba(9, 13, 24, 0.82)';
              ctx.beginPath();
              ctx.roundRect(lbl.x - tw * 0.5, lbl.y - 11, tw, 22, 8);
              ctx.fill();
              ctx.fillStyle = lbl.color;
              ctx.fillText(lbl.text, lbl.x, lbl.y);
            });

            ctx.restore();
          }
        }
      }

      rafId = window.requestAnimationFrame(renderFrame);
    };

    rafId = window.requestAnimationFrame(renderFrame);
    return () => window.cancelAnimationFrame(rafId);
  }, [activeScene3D, autoOrbit, sliderNorm, sliderValue]);

  return (
    <div
      style={{
        position: 'relative',
        flex: 1,
        width: '100%',
        minHeight: 'calc(100vh - 66px)',
        overflow: 'hidden'
      }}
      data-testid="scene_3d_viewport"
    >
      <img
        src={vortexArt}
        alt=""
        aria-hidden="true"
        style={{
          position: 'absolute',
          inset: 0,
          width: '100%',
          height: '100%',
          objectFit: 'cover',
          opacity: 0.34,
          pointerEvents: 'none'
        }}
      />
      {/* Full-bleed Interactive 3D Viewport */}
      <canvas
        ref={canvasRef}
        onPointerDown={(e) => {
          setAutoOrbit(false);
          cameraRef.current.dragging = true;
          cameraRef.current.lastX = e.clientX;
          cameraRef.current.lastY = e.clientY;
        }}
        onPointerMove={(e) => {
          const cam = cameraRef.current;
          if (!cam.dragging) return;
          const dx = e.clientX - cam.lastX;
          const dy = e.clientY - cam.lastY;
          cam.lastX = e.clientX;
          cam.lastY = e.clientY;
          cam.targetYaw += dx * 0.0085;
          cam.targetPitch = clamp(cam.targetPitch + dy * 0.0065, 0.08, 1.2);
        }}
        onPointerUp={() => {
          cameraRef.current.dragging = false;
        }}
        onPointerLeave={() => {
          cameraRef.current.dragging = false;
        }}
        onWheel={(e) => {
          cameraRef.current.zoom = clamp(cameraRef.current.zoom + (e.deltaY < 0 ? 0.08 : -0.08), 0.65, 1.75);
        }}
        style={{
          position: 'absolute',
          inset: 0,
          width: '100%',
          height: '100%',
          cursor: 'grab',
          touchAction: 'none'
        }}
      />

      {/* Top HUD Overlay */}
      <div
        style={{
          position: 'relative',
          zIndex: 10,
          maxWidth: 680,
          margin: '0 auto',
          padding: '10px 12px 0'
        }}
      >
        <div
          className="kokiz-card"
          style={{
            padding: '10px 12px',
            borderRadius: 18,
            background: 'color-mix(in srgb, var(--surface-card) 94%, transparent)',
            borderColor: 'var(--surface-outline)'
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 8 }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8, minWidth: 0, flex: 1 }}>
              <span
                className="font-headline"
                style={{ fontSize: 12, fontWeight: 700, color: 'var(--cyan-bright)', flexShrink: 0 }}
              >
                3D Lab
              </span>
              <span style={{ color: 'var(--ink-tertiary)', fontSize: 12 }}>•</span>
              <span
                className="font-headline"
                style={{
                  fontSize: 13.5,
                  fontWeight: 700,
                  color: 'var(--ink-primary)',
                  overflow: 'hidden',
                  textOverflow: 'ellipsis',
                  whiteSpace: 'nowrap'
                }}
              >
                {activeScene3D.title}
              </span>
            </div>
            <button
              type="button"
              className="kokiz-icon-btn"
              onClick={() => setPromptExpanded((v) => !v)}
              aria-label="3D sahne komutunu aç/kapat"
              data-testid="scene3d_toggle_prompt_button"
            >
              {promptExpanded ? <ChevronUp size={20} /> : <ChevronDown size={20} />}
            </button>
          </div>

          {promptExpanded && (
            <div style={{ marginTop: 8, display: 'flex', flexDirection: 'column', gap: 8 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <input
                  className="kokiz-input"
                  value={scene3DPrompt}
                  onChange={(e) => setScene3DPrompt(e.target.value)}
                  placeholder="Neyi 3B görmek istersin? (örn: rüzgar akışı, tank dolumu)"
                  data-testid="scene3d_prompt_input"
                />
                <button
                  type="button"
                  disabled={scene3DLoading || !scene3DPrompt.trim()}
                  onClick={() => void generate3DScene(scene3DPrompt)}
                  className="kokiz-btn kokiz-btn-primary"
                  style={{ flexShrink: 0 }}
                  data-testid="scene3d_generate_button"
                >
                  {scene3DLoading ? (
                    <span className="kokiz-spinner" />
                  ) : (
                    <>
                      <Sparkles size={17} />
                      <span>Oluştur</span>
                    </>
                  )}
                </button>
              </div>

              <div className="kokiz-chip-scroll">
                {QUICK_3D_IDEAS.map((idea) => {
                  const selected = activeScene3D.promptUsed.toLowerCase() === idea.toLowerCase();
                  return (
                    <button
                      key={idea}
                      type="button"
                      className={`kokiz-chip ${selected ? 'selected' : ''}`}
                      onClick={() => {
                        setScene3DPrompt(idea);
                        void generate3DScene(idea);
                      }}
                    >
                      {idea}
                    </button>
                  );
                })}
              </div>

              {scene3DError && (
                <div style={{ fontSize: 12.5, color: 'var(--danger)' }}>{scene3DError}</div>
              )}

              <div>
                <div className="font-mono" style={{ fontSize: 12, fontWeight: 600, color: 'var(--cyan-bright)' }}>
                  {activeScene3D.principleFormula}
                </div>
                <p style={{ fontSize: 12.5, lineHeight: '18px', color: 'var(--ink-secondary)', marginTop: 3 }}>
                  {activeScene3D.misconceptionNote}
                </p>
              </div>

              {hasUsedGuestTrial('sahne_3d') && (
                <GuestTrialInlineBanner
                  featureName="3D Lab"
                  onSignUpClick={() => openAuthSheet('register')}
                />
              )}
            </div>
          )}
        </div>
      </div>

      {/* Bottom Floating Camera & Parameter Dock */}
      <div
        style={{
          position: 'absolute',
          left: 0,
          right: 0,
          bottom: 12,
          zIndex: 10,
          maxWidth: 680,
          margin: '0 auto',
          padding: '0 12px'
        }}
      >
        <div
          className="kokiz-card"
          style={{
            padding: '8px 14px',
            borderRadius: 18,
            background: 'color-mix(in srgb, var(--surface-card) 94%, transparent)',
            borderColor: 'var(--surface-outline)'
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 8 }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8, minWidth: 0, flex: 1 }}>
              <Box size={18} style={{ color: 'var(--violet-bright)', flexShrink: 0 }} />
              <span
                style={{
                  fontSize: 12,
                  color: 'var(--ink-secondary)',
                  whiteSpace: 'nowrap',
                  overflow: 'hidden',
                  textOverflow: 'ellipsis'
                }}
              >
                Sürükle: Döndür • {activeScene3D.subtitle}
              </span>
            </div>
            <div style={{ display: 'flex', alignItems: 'center', flexShrink: 0 }}>
              <button
                type="button"
                className="kokiz-icon-btn"
                onClick={() => setAutoOrbit((v) => !v)}
                aria-label="Otomatik döndürme"
              >
                <RefreshCw size={17} style={{ color: autoOrbit ? 'var(--cyan-bright)' : 'var(--ink-tertiary)' }} />
              </button>
              <button
                type="button"
                className="kokiz-icon-btn"
                onClick={() => {
                  cameraRef.current.targetYaw = -0.62;
                  cameraRef.current.targetPitch = 0.46;
                  cameraRef.current.zoom = 1.0;
                  setAutoOrbit(false);
                }}
                aria-label="Kamerayı sıfırla"
              >
                <Crosshair size={17} style={{ color: 'var(--ink-secondary)' }} />
              </button>
              <button
                type="button"
                className="kokiz-icon-btn"
                onClick={() => setDockExpanded((v) => !v)}
                aria-label="Kontrolleri aç/kapat"
              >
                {dockExpanded ? <ChevronDown size={19} /> : <ChevronUp size={19} />}
              </button>
            </div>
          </div>

          {dockExpanded && (
            <div style={{ display: 'flex', alignItems: 'center', gap: 12, paddingBottom: 6, marginTop: 4 }}>
              <span
                className="font-headline"
                style={{ fontSize: 12, fontWeight: 600, color: 'var(--ink-primary)', minWidth: 130 }}
              >
                {activeScene3D.sliderLabel}: {sliderValue.toFixed(1)} {activeScene3D.sliderUnit}
              </span>
              <input
                type="range"
                className="kokiz-slider"
                min={activeScene3D.sliderMin}
                max={Math.max(activeScene3D.sliderMin + 0.1, activeScene3D.sliderMax)}
                step={0.5}
                value={sliderValue}
                onChange={(e) => setSliderValue(Number(e.target.value))}
                data-testid="scene3d_dynamic_slider"
              />
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
