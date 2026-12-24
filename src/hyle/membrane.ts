import { gene, variance, type Gene } from './gene.js';

/** Geometry only: names and sizes in, SVG path data out. No DOM. */

/** A vertex: where it is, and how far back its corner starts to turn. */
export interface Vertex { x: number; y: number; r: number }
export interface Seam { x: number; tilt: number; kink: number; mid: number; gap: number; open: number }
export interface Body { d: string; from: number; to: number; length: number }

export const clamp = (v: number, a: number, b: number) => Math.max(a, Math.min(b, v));
const n2 = (v: number) => Math.round(v * 100) / 100;
const ease = (x: number) => { const v = clamp(x, 0, 1); return v * v * (3 - 2 * v); };

/** Straight sides, soft corners: the one way every cell here is drawn. */
export function soften(pts: Vertex[]): { d: string; length: number } {
  const n = pts.length;
  let d = '', length = 0;
  pts.forEach((V, i) => {
    const A = pts[(i + n - 1) % n], B = pts[(i + 1) % n], la = Math.hypot(A.x - V.x, A.y - V.y) || 1, lb = Math.hypot(B.x - V.x, B.y - V.y) || 1;
    const ta = Math.min(V.r, la * 0.46) / la, tb = Math.min(V.r, lb * 0.46) / lb;
    d += `${i ? 'L' : 'M'}${n2(V.x + (A.x - V.x) * ta)} ${n2(V.y + (A.y - V.y) * ta)}Q${n2(V.x)} ${n2(V.y)} ${n2(V.x + (B.x - V.x) * tb)} ${n2(V.y + (B.y - V.y) * tb)}`;
    length += lb;
  });
  return { d: `${d}Z`, length: length * 0.96 };
}

/**
 * The free end of a tissue, top corner first: two leaning sides that meet, or one that does not.
 * `out` is +1 for a right end, -1 for a left end. No two ends match, and neither end is a mirror of the other.
 */
function end(at: number, out: 1 | -1, h: number, unit: number, g: Gene, v: number, top: number, foot: number): Vertex[] {
  const c = out > 0 ? [g.corners[1], g.corners[2]] : [g.corners[0], g.corners[3]], k = v / 0.55;
  const cut = (q: number) => unit * clamp(0.23 + 0.17 * k * q, 0.05, 0.4), mid = h * clamp(0.5 + 0.2 * k * (out > 0 ? g.tilt : g.bow), 0.28, 0.72);
  return [
    { x: at - out * cut(c[0]), y: top, r: unit * 0.24 },
    { x: at, y: mid, r: unit * 0.26 },
    { x: at - out * cut(c[1]), y: foot, r: unit * 0.24 },
  ];
}

/** The outline of a cell alone, clockwise from its top left corner. Acts start from this. */
export function outline(name: string, w: number, h: number, organism = 'hyle', v = 0.55, unit = h): Vertex[] {
  const g = gene(name, organism), lift = (q: number) => unit * 0.07 * (v / 0.55) * (0.5 + 0.5 * q);
  const L = end(0, -1, h, unit, g, v, lift(g.corners[2]), h - lift(g.corners[1])), R = end(w, 1, h, unit, g, v, lift(g.corners[3]), h - lift(g.corners[0]));
  return [L[0], R[0], R[1], R[2], L[2], L[1]];
}

export interface TissueShape {
  names: string[];
  /** Right edge of each cell but the last, in the group's own units. */
  edges: number[];
  w: number;
  h: number;
  organism?: string;
  variance?: number;
  gap?: number;
  /** How far each seam has moved, px. */
  shift?: number[];
  /** 0..1 for each cell: a chosen cell fills out while the rest draw in. */
  swell?: number[];
  /** 0..1, one cell dividing into the group. */
  grown?: number;
  /** Where the first cell stands before it divides, 0..1 of the width. */
  anchor?: number;
  /** 0..1, pressed inwards (a cell alone). */
  squeeze?: number;
  /** 0..1, a lone cell split down the middle while it works. */
  dividing?: number;
  /** What corners and leans are measured against: the height, or 48 in a tall column. */
  unit?: number;
}

/** The bodies of one tissue: usually one per cell, fewer while it is still dividing. */
export function tissue(s: TissueShape): Body[] {
  const { names, edges, w, h, organism = 'hyle', gap = 3, shift = [], swell = [], grown = 1, anchor = 0.5, squeeze = 0, dividing = 0, unit = h } = s;
  const count = names.length, alone = s.variance ?? 0.55, v = variance(count, alone);
  const g = gene(names.join('+'), organism), e = ease(grown);
  const now = Math.min(w, h * 1.15) + (w - Math.min(w, h * 1.15)) * e, left = (w - now) * clamp(anchor, 0, 1), k = now / w;
  const rank: number[] = [];
  let r = 0;
  for (const q: [number, number][] = [[0, count - 2]]; q.length; ) {
    const [a, b] = q.shift() as [number, number];
    if (a > b) continue;
    const m = (a + b) >> 1;
    rank[m] = r++;
    q.push([a, m - 1], [m + 1, b]);
  }
  // A shared wall is two leaning sides, like every other side of a cell, so neighbours lock together.
  const wall = (x: number, sg: Gene, gp: number, open: number): Seam => ({ x, tilt: alone * unit * 0.09 * sg.tilt, kink: (alone / 0.55) * unit * (0.055 + 0.05 * Math.abs(sg.bow)) * (sg.bow < 0 ? -1 : 1), mid: h * (0.5 + 0.17 * sg.corners[0]), gap: gp, open });
  const seams = edges.map((edge, i) => {
    const open = grown >= 1 ? 1 : ease((grown - 0.16 - (0.45 * rank[i]) / Math.max(1, count - 1)) / 0.3);
    // Two chosen neighbours close the gap between them.
    return wall(left + (edge + (shift[i] || 0)) * k, gene(`${names[i]}|${names[i + 1]}`, organism), gap - (gap - 1.2) * Math.min(swell[i] || 0, swell[i + 1] || 0), open);
  });
  if (dividing > 0 && count === 1) seams.push(wall(w / 2, g, 3.4 * dividing, 1));
  const groups: [number, number][] = [];
  let from = 0;
  seams.forEach((sm, i) => { if (sm.open > 0.01) { groups.push([from, i]); from = i + 1; } });
  groups.push([from, seams.length]);
  const lone = count === 1 ? outline(names[0], now, h, organism, v, unit) : null;
  const chosen = swell.some((q) => q > 0.001);
  return groups.map(([a, b]) => {
    // In a group every tile keeps its own height, a pixel or two either way; the chosen one stands proud of the rest.
    const own = gene(names[Math.min(a, count - 1)], organism), up = swell[a] || 0, slack = (q: number) => unit * 0.022 * (0.5 + 0.5 * q);
    const rest = lone ? 0 : 1 + slack(own.corners[0]) + (chosen ? 1.2 : 0), low = lone ? 0 : 1 + slack(own.corners[2]) + (chosen ? 1.2 : 0);
    const top = rest * (1 - up) - 2.4 * up * (unit / 48), foot = h - low * (1 - up) + 2.4 * up * (unit / 48);
    const near = lone ? [lone[0], lone[5], lone[4]].map((p) => ({ ...p, x: p.x + left })) : end(left, -1, h, unit, g, v, top, foot);
    const far = lone ? [lone[1], lone[2], lone[3]].map((p) => ({ ...p, x: p.x + left })) : end(left + now, 1, h, unit, g, v, top, foot);
    const side = (m: Seam, dir: 1 | -1): Vertex[] => { const o = (dir * m.gap * m.open) / 2, x = m.x + o; return [{ x: x + m.tilt, y: top, r: unit * 0.17 }, { x: x + m.kink * m.open, y: m.mid, r: unit * 0.2 }, { x: x - m.tilt, y: foot, r: unit * 0.17 }]; };
    const L = a > 0 ? side(seams[a - 1], 1) : near, R = b < seams.length ? side(seams[b], -1) : far;
    if (lone && a > 0) { L[0].y = lone[0].y; L[2].y = lone[4].y; }
    if (lone && b < seams.length) { R[0].y = lone[1].y; R[2].y = lone[3].y; }
    let pts = [L[0], ...R, L[2], L[1]];
    if (squeeze) { const f = 1 - (squeeze * 3.2) / h, cx = left + now / 2; pts = pts.map((p) => ({ x: cx + (p.x - cx) * (1 - (squeeze * 3.2) / now), y: h / 2 + (p.y - h / 2) * f, r: p.r })); }
    return { ...soften(pts), from: a, to: Math.min(b, count - 1) };
  });
}

/** A free-standing cell, five to seven straight sides with rounded corners: swatches, marks, info buttons. */
export function cellPath(name: string, w: number, h: number, organism = 'cell'): string {
  const { seed } = gene(name, organism);
  let a = seed >>> 0;
  const r = () => { a = (a + 0x6d2b79f5) | 0; let t = Math.imul(a ^ (a >>> 15), 1 | a); t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t; return ((t ^ (t >>> 14)) >>> 0) / 4294967296; };
  const n = 5 + Math.floor(r() * 3), a0 = r() * 6.283, pts: [number, number][] = [];
  for (let i = 0; i < n; i++) { const an = a0 + ((i + (r() - 0.5) * 0.45) / n) * 6.283, k = 0.93 + 0.07 * r(); pts.push([w / 2 + Math.cos(an) * (w / 2 - 1) * k, h / 2 + Math.sin(an) * (h / 2 - 1) * k]); }
  return `${pts.map((V, i) => {
    const A = pts[(i + n - 1) % n], B = pts[(i + 1) % n], t = 0.24;
    return `${i ? 'L' : 'M'}${n2(V[0] + (A[0] - V[0]) * t)} ${n2(V[1] + (A[1] - V[1]) * t)}Q${n2(V[0])} ${n2(V[1])} ${n2(V[0] + (B[0] - V[0]) * t)} ${n2(V[1] + (B[1] - V[1]) * t)}`;
  }).join('')}Z`;
}
