import { gene, type Gene } from './gene.js';

/** Geometry only: names and sizes in, SVG path data out. No DOM. */

/** The outside of a group. Square holds states and actions; a capsule holds a value, as every field does. */
export type Shape = 'square' | 'capsule';
/** A vertex: where it is, and how far back its corner starts to turn. An arc corner is a true quarter circle. */
export interface Vertex { x: number; y: number; r: number; arc?: boolean }
export interface Body { d: string; from: number; to: number; length: number }

export const clamp = (v: number, a: number, b: number) => Math.max(a, Math.min(b, v));
export const n2 = (v: number) => Math.round(v * 100) / 100 + 0;
const ease = (x: number) => { const v = clamp(x, 0, 1); return v * v * (3 - 2 * v); };
/** Hard, but not sharp enough to shimmer on a screen. */
export const hard = (unit: number) => Math.max(2, unit * 0.05);

export function soften(pts: Vertex[]): { d: string; length: number } {
  const n = pts.length;
  let d = '', length = 0;
  pts.forEach((V, i) => {
    const A = pts[(i + n - 1) % n], B = pts[(i + 1) % n], la = Math.hypot(A.x - V.x, A.y - V.y) || 1, lb = Math.hypot(B.x - V.x, B.y - V.y) || 1;
    const most = V.arc ? 0.5 : 0.46, r = Math.min(V.r, la * most, lb * most);
    const p = `${n2(V.x + ((A.x - V.x) * r) / la)} ${n2(V.y + ((A.y - V.y) * r) / la)}`, q = `${n2(V.x + ((B.x - V.x) * r) / lb)} ${n2(V.y + ((B.y - V.y) * r) / lb)}`;
    d += `${i ? 'L' : 'M'}${p}${V.arc ? `A${n2(r)} ${n2(r)} 0 0 1 ` : `Q${n2(V.x)} ${n2(V.y)} `}${q}`;
    length += lb - 0.43 * r;
  });
  return { d: `${d}Z`, length };
}

const corner = (x: number, y: number, shape: Shape, unit: number): Vertex => ({ x, y, r: shape === 'capsule' ? unit / 2 : hard(unit), arc: true });

/** The outer line of a group, one shape however many cells it holds. */
export function frame(w: number, h: number, shape: Shape = 'square', unit = h, left = 0): { d: string; length: number } {
  return soften([corner(left, 0, shape, unit), corner(left + w, 0, shape, unit), corner(left + w, h, shape, unit), corner(left, h, shape, unit)]);
}

/** Where a group stands while it grows from one cell into its full width. */
export function stand(w: number, h: number, grown = 1, anchor = 0.5): { now: number; left: number } {
  const least = Math.min(w, h * 1.15), now = least + (w - least) * ease(grown);
  return { now, left: (w - now) * clamp(anchor, 0, 1) };
}

export interface TissueShape {
  names: string[];
  /** Right edge of each cell but the last, in the group's own units. */
  edges: number[];
  w: number;
  h: number;
  shape?: Shape;
  organism?: string;
  /** How far a seam may lean and bend. 0 is straight, 0.55 is Hyle's own. */
  variance?: number;
  gap?: number;
  /** How far each seam has moved under a press, px. */
  shift?: number[];
  /** 0..1, one cell dividing into the group. */
  grown?: number;
  /** Where the first cell stands before it divides, 0..1 of the width. */
  anchor?: number;
  /** 0..1, a lone cell split down the middle while it works. */
  dividing?: number;
  /** What corners and leans are measured against: the height, or one cell in a tall column. */
  unit?: number;
}

/**
 * The cells inside a frame. The outside is hard and the same for everyone; only the seams are irregular, and a
 * seam belongs to the two names beside it, so a group looks the same wherever it appears.
 */
export function tissue(s: TissueShape): Body[] {
  const { names, edges, w, h, shape = 'square', organism = 'hyle', variance = 0.55, gap = 2, shift = [], grown = 1, anchor = 0.5, dividing = 0, unit = h } = s;
  const count = names.length, { now, left } = stand(w, h, grown, anchor), k = now / w;
  const rank: number[] = [];
  let r = 0;
  for (const q: [number, number][] = [[0, count - 2]]; q.length; ) {
    const [a, b] = q.shift() as [number, number];
    if (a > b) continue;
    const m = (a + b) >> 1;
    rank[m] = r++;
    q.push([a, m - 1], [m + 1, b]);
  }
  // Two leaning sides that meet, so neighbours lock together.
  const seam = (x: number, g: Gene, open: number) => ({ x, open, tilt: variance * unit * 0.09 * g.tilt, kink: (variance / 0.55) * unit * (0.055 + 0.05 * Math.abs(g.bow)) * (g.bow < 0 ? -1 : 1), mid: h * (0.5 + 0.17 * g.corners[0]) });
  const seams = edges.map((edge, i) => seam(left + (edge + (shift[i] || 0)) * k, gene(`${names[i]}|${names[i + 1]}`, organism), grown >= 1 ? 1 : ease((grown - 0.16 - (0.45 * rank[i]) / Math.max(1, count - 1)) / 0.3)));
  if (dividing > 0 && count === 1) seams.push(seam(w / 2, gene(names[0], organism), dividing));
  const groups: [number, number][] = [];
  let from = 0;
  seams.forEach((sm, i) => { if (sm.open > 0.01) { groups.push([from, i]); from = i + 1; } });
  groups.push([from, seams.length]);
  const side = (m: (typeof seams)[number], dir: 1 | -1): Vertex[] => { const x = m.x + (dir * gap * m.open) / 2, c = unit * 0.03; return [{ x: x + m.tilt, y: 0, r: c }, { x: x + m.kink * m.open, y: m.mid, r: unit * 0.16 }, { x: x - m.tilt, y: h, r: c }]; };
  return groups.map(([a, b]) => {
    const L = a > 0 ? side(seams[a - 1], 1) : [corner(left, 0, shape, unit), corner(left, h, shape, unit)];
    const R = b < seams.length ? side(seams[b], -1) : [corner(left + now, 0, shape, unit), corner(left + now, h, shape, unit)];
    return { ...soften([L[0], ...R, ...L.slice(1).reverse()]), from: a, to: Math.min(b, count - 1) };
  });
}

/**
 * The join between two controls that work together: a neck whose sides are quarter circles. `hold` runs 0..1, from
 * a thread (they know each other) to a full neck (one is driving the other now). Horizontal, between two round ends
 * of radius r whose centres are `apart` px from each other; the first centre is at 0,0.
 */
export function neck(r: number, apart: number, hold: number): string {
  const a = 0.38 + 0.5 * clamp(hold, 0, 1), y = Math.sin(a) * r, x = Math.cos(a) * r, mid = r * 0.2 + r * 0.38 * clamp(hold, 0, 1), c = 2 * mid - y;
  return `M${n2(x)} ${n2(-y)}Q${n2(apart / 2)} ${n2(-c)} ${n2(apart - x)} ${n2(-y)}L${n2(apart - x)} ${n2(y)}Q${n2(apart / 2)} ${n2(c)} ${n2(x)} ${n2(y)}Z`;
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
