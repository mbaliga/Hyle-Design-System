import { gene, variance } from './gene.js';

/** Geometry only: names and sizes in, SVG path data out. No DOM. */

interface P { x: number; y: number; tag: number | null }
export interface Seam { x: number; tilt: number; bow: number; gap: number; open: number }
export interface Body { d: string; from: number; to: number; length: number }

const clamp = (v: number, a: number, b: number) => Math.max(a, Math.min(b, v));
const n2 = (v: number) => Math.round(v * 100) / 100;

/** The outer line of a group: straight walls, each corner its own radius. */
function envelope(w: number, h: number, unit: number, corners: number[], v: number, inset: number, left: number): P[] {
  const r = corners.map((c) => clamp(unit * 0.4 * (1 + 0.5 * v * c), 3, h / 2 - 0.01));
  const out: P[] = [];
  const put = (x: number, y: number) => out.push({ x: left + inset + (x / w) * (w - 2 * inset), y: inset + (y / h) * (h - 2 * inset), tag: null });
  const arc = (cx: number, cy: number, rr: number, a0: number) => {
    const n = Math.max(4, Math.round((rr * Math.PI) / 2 / 2.5));
    for (let k = 0; k <= n; k++) { const a = a0 + (Math.PI / 2) * (k / n); put(cx + rr * Math.cos(a), cy + rr * Math.sin(a)); }
  };
  arc(w - r[1], r[1], r[1], -Math.PI / 2);
  arc(w - r[2], h - r[2], r[2], 0);
  arc(r[3], h - r[3], r[3], Math.PI / 2);
  arc(r[0], r[0], r[0], Math.PI);
  return out;
}

/** Keep one side of a seam. The two new corners remember which seam cut them. */
function cut(poly: P[], ax: number, bx: number, h: number, keepLeft: boolean, tag: number): P[] {
  const side = (p: P) => (keepLeft ? 1 : -1) * ((bx - ax) * p.y - h * (p.x - ax));
  const out: P[] = [];
  poly.forEach((p, i) => {
    const q = poly[(i + 1) % poly.length], sp = side(p), sq = side(q);
    if (sp >= 0) out.push(p);
    if (sp >= 0 !== sq >= 0) { const t = sp / (sp - sq); out.push({ x: p.x + (q.x - p.x) * t, y: p.y + (q.y - p.y) * t, tag }); }
  });
  return out;
}

/** Trace a cell: straight along the membrane, a small round where a seam meets it, a slight bow along the seam. */
function trace(poly: P[], bows: number[], round: number): { d: string; length: number } {
  const n = poly.length;
  if (n < 3) return { d: '', length: 0 };
  const walk = (from: number, dir: number) => {
    let cur = poly[from], j = from, acc = 0;
    for (let g = 0; g < n; g++) {
      const k = (j + dir + n) % n, nx = poly[k], seg = Math.hypot(nx.x - cur.x, nx.y - cur.y);
      if (nx.tag !== null || acc + seg >= round) { const t = seg > 0 ? Math.min(1, (round - acc) / seg) : 1; return { x: cur.x + (nx.x - cur.x) * t, y: cur.y + (nx.y - cur.y) * t, to: j }; }
      acc += seg; cur = nx; j = k;
    }
    return { x: cur.x, y: cur.y, to: j };
  };
  const skip = new Set<number>();
  const drop = (from: number, dir: number, to: number) => { for (let j = from, g = 0; g < n && j !== to; g++) { j = (j + dir + n) % n; if (poly[j].tag !== null) break; skip.add(j); } };
  const seams = new Map<number, { a: P; b: P; e1: { x: number; y: number }; e2: { x: number; y: number }; bow: number }>();
  for (let i = 0; i < n; i++) {
    const nx = (i + 1) % n;
    if (poly[i].tag === null || poly[nx].tag !== poly[i].tag) continue;
    const e1 = walk(i, -1), e2 = walk(nx, 1);
    drop(i, -1, e1.to); drop(nx, 1, e2.to); skip.add(nx);
    seams.set(i, { a: poly[i], b: poly[nx], e1, e2, bow: bows[poly[i].tag as number] || 0 });
  }
  let start = 0;
  for (let i = 0; i < n; i++) if (poly[i].tag === null && !skip.has(i)) { start = i; break; }
  let d = '', len = 0, last: { x: number; y: number } | null = null;
  const to = (p: { x: number; y: number }) => { if (last) len += Math.hypot(p.x - last.x, p.y - last.y); last = p; };
  const L = (p: { x: number; y: number }) => { d += `${d ? 'L' : 'M'}${n2(p.x)} ${n2(p.y)}`; to(p); };
  const Q = (c: { x: number; y: number }, p: { x: number; y: number }) => { d += `Q${n2(c.x)} ${n2(c.y)} ${n2(p.x)} ${n2(p.y)}`; to(p); };
  for (let c = 0; c < n; c++) {
    const i = (start + c) % n, s = seams.get(i);
    if (s) {
      const ls = Math.hypot(s.b.x - s.a.x, s.b.y - s.a.y) || 1, k = Math.min(round, ls * 0.3) / ls;
      const p1 = { x: s.a.x + (s.b.x - s.a.x) * k, y: s.a.y + (s.b.y - s.a.y) * k };
      const p2 = { x: s.b.x + (s.a.x - s.b.x) * k, y: s.b.y + (s.a.y - s.b.y) * k };
      L(s.e1); Q(s.a, p1); Q({ x: (p1.x + p2.x) / 2 + s.bow * 2, y: (p1.y + p2.y) / 2 }, p2); Q(s.b, s.e2);
    } else if (!skip.has(i)) L(poly[i]);
  }
  return { d: `${d}Z`, length: len };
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
  round?: number;
  /** How far each seam has moved, px. */
  shift?: number[];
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

const ease = (x: number) => { const v = clamp(x, 0, 1); return v * v * (3 - 2 * v); };

/** The bodies of one tissue: usually one per cell, fewer while it is still dividing. */
export function tissue(s: TissueShape): Body[] {
  const { names, edges, w, h, organism = 'hyle', gap = 3, round = 8, shift = [], grown = 1, anchor = 0.5, squeeze = 0, dividing = 0, unit = h } = s;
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
  const seams: Seam[] = edges.map((edge, i) => {
    const sg = gene(`${names[i]}|${names[i + 1]}`, organism);
    const open = grown >= 1 ? 1 : ease((grown - 0.16 - (0.45 * rank[i]) / Math.max(1, count - 1)) / 0.3);
    return { x: left + (edge + (shift[i] || 0)) * k, tilt: alone * unit * 0.12 * sg.tilt, bow: alone * 1.5 * sg.bow, gap, open };
  });
  if (dividing > 0 && count === 1) seams.push({ x: w / 2, tilt: v * h * 0.1 * g.tilt, bow: 0, gap: 3.4 * dividing, open: 1 });
  const groups: [number, number][] = [];
  let from = 0;
  seams.forEach((sm, i) => { if (sm.open > 0.01) { groups.push([from, i]); from = i + 1; } });
  groups.push([from, seams.length]);
  const env = envelope(now, h, unit, g.corners, v, squeeze * 1.6, left), bows = seams.map((x) => x.bow);
  return groups.map(([a, b]) => {
    let poly = env;
    if (a > 0) { const m = seams[a - 1], o = (m.gap * m.open) / 2; poly = cut(poly, m.x + m.tilt + o, m.x - m.tilt + o, h, false, a - 1); }
    if (b < seams.length) { const m = seams[b], o = (m.gap * m.open) / 2; poly = cut(poly, m.x + m.tilt - o, m.x - m.tilt - o, h, true, b); }
    return { ...trace(poly, bows, Math.min(round, h * 0.3)), from: a, to: Math.min(b, count - 1) };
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
