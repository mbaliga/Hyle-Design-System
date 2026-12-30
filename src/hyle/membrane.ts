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
  /** The same for each cell of a group: how far it is split, 0..1. */
  split?: number[];
  /** What corners and leans are measured against: the height, or one cell in a tall column. */
  unit?: number;
}

/**
 * The cells inside a frame. The outside is hard and the same for everyone; only the seams are irregular, and a
 * seam belongs to the two names beside it, so a group looks the same wherever it appears.
 */
export function tissue(s: TissueShape): Body[] {
  const { names, edges, w, h, shape = 'square', organism = 'hyle', variance = 0.55, gap = 2, shift = [], grown = 1, anchor = 0.5, dividing = 0, split = [], unit = h } = s;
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
  // The cells that work are split too, so there can be more bodies than names. `of` says whose each one is.
  const of = names.map((_, i) => i);
  if (count > 1) for (let i = count - 1; i >= 0; i--) if (split[i] > 0) { seams.splice(i, 0, seam(left + (((edges[i - 1] ?? 0) + (edges[i] ?? w)) / 2) * k, gene(names[i], organism), split[i])); of.splice(i, 0, i); }
  const groups: [number, number][] = [];
  let from = 0;
  seams.forEach((sm, i) => { if (sm.open > 0.01) { groups.push([from, i]); from = i + 1; } });
  groups.push([from, seams.length]);
  const side = (m: (typeof seams)[number], dir: 1 | -1): Vertex[] => { const x = m.x + (dir * gap * m.open) / 2, c = unit * 0.03; return [{ x: x + m.tilt, y: 0, r: c }, { x: x + m.kink * m.open, y: m.mid, r: unit * 0.16 }, { x: x - m.tilt, y: h, r: c }]; };
  return groups.map(([a, b]) => {
    const L = a > 0 ? side(seams[a - 1], 1) : [corner(left, 0, shape, unit), corner(left, h, shape, unit)];
    const R = b < seams.length ? side(seams[b], -1) : [corner(left + now, 0, shape, unit), corner(left + now, h, shape, unit)];
    return { ...soften([L[0], ...R, ...L.slice(1).reverse()]), from: of[a] ?? a, to: of[Math.min(b, of.length - 1)] };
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

/** Push every side of a shape inwards, each by its own amount. */
function inset(p: [number, number][], by: number[]): [number, number][] {
  const n = p.length, line = p.map((a, i) => {
    const b = p[(i + 1) % n], dx = b[0] - a[0], dy = b[1] - a[1], l = Math.hypot(dx, dy) || 1, k = by[i] / l;
    return [a[0] - dy * k, a[1] + dx * k, dx, dy];
  });
  return p.map((_, i) => {
    const [ax, ay, ux, uy] = line[(i + n - 1) % n], [bx, by2, vx, vy] = line[i], den = ux * vy - uy * vx;
    if (Math.abs(den) < 1e-6) return [bx, by2];
    const t = ((bx - ax) * vy - (by2 - ay) * vx) / den;
    return [ax + ux * t, ay + uy * t];
  });
}

/**
 * A tray: places for things, in rows. The outside is one hard square; the walls inside lean by the names beside
 * them, and rows are staggered so three walls meet, never four. An empty place has the same shape as a full one.
 */
export function tray(names: string[], cols: number, w: number, h: number, gap = 6, organism = 'hyle'): { d: string; x: number; y: number }[] {
  const rows = Math.ceil(names.length / cols), cw = w / cols, rh = h / rows, id = (r: number, c: number) => names[r * cols + c] ?? `${r},${c}`;
  const walls = Array.from({ length: rows }, (_, r) => Array.from({ length: cols + 1 }, (_, c) => (c === 0 ? 0 : c === cols ? w : (c + (r % 2 ? 0.17 : -0.17) + gene(`${id(r, c - 1)}|${id(r, c)}`, organism).corners[0] * 0.07) * cw)));
  const floors = Array.from({ length: rows + 1 }, (_, r) => {
    const xs = r === 0 ? walls[0] : r === rows ? walls[rows - 1] : [...new Set([...walls[r - 1], ...walls[r]])].sort((a, b) => a - b);
    return xs.map((x, i): [number, number] => [x, r * rh + (r === 0 || r === rows ? 0 : gene(`${r}/${i}/${id(r, 0)}`, organism).corners[1] * rh * 0.09)]);
  });
  const edge = hard(Math.min(cw, rh)), soft = Math.min(cw, rh) * 0.13;
  return names.map((_, k) => {
    const r = Math.floor(k / cols), c = k % cols, a = walls[r][c], b = walls[r][c + 1], on = (f: [number, number][]) => f.filter(([x]) => x >= a && x <= b);
    const top = on(floors[r]), low = on(floors[r + 1]).reverse(), pts = [...top, ...low];
    const g = gap / 2, by = pts.map((_, i) => (i < top.length - 1 ? (r ? g : 0) : i === top.length - 1 ? (c < cols - 1 ? g : 0) : i < pts.length - 1 ? (r < rows - 1 ? g : 0) : c ? g : 0));
    const inn = inset(pts, by), out = (x: number, y: number) => (x < 0.5 || x > w - 0.5) && (y < 0.5 || y > h - 0.5);
    return { d: soften(inn.map(([x, y]) => ({ x, y, r: out(x, y) ? edge : soft, arc: out(x, y) }))).d, x: n2(inn.reduce((s, q) => s + q[0], 0) / inn.length), y: n2(inn.reduce((s, q) => s + q[1], 0) / inn.length) };
  });
}
