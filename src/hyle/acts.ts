import { clamp, outline, soften, type Vertex } from './membrane.js';

/**
 * Acts: a button's body shows what it is about to do, at rest, and does it when it is pressed.
 *
 *   send    leans out of its right side          goes out
 *   back    leans out of its left side           goes back
 *   copy    a twin stands behind it              the twin walks off, another takes its place
 *   join    two bodies, one waist                the waist closes
 *   reduce  tall on the left, short on the right it draws in
 *   find    a lens with a handle                 the lens opens and the light looks along it
 *   share   one bud for each way it holds        the buds become the choices
 *   keep    a second wall round the first        the wall closes on it
 *   remove  a piece is already coming loose      it comes apart
 *
 * Geometry only, no DOM. `u` runs 0..1 through the press; 0 and 1 are both at rest.
 */
export type Act = 'send' | 'back' | 'copy' | 'join' | 'reduce' | 'find' | 'share' | 'keep' | 'remove';
export interface Part { d: string; kind: 'body' | 'twin' | 'echo' | 'wall' | 'piece' | 'bud'; opacity: number; length: number }

const wave = (u: number) => Math.sin(Math.PI * clamp(u, 0, 1));
const soft = (x: number) => { const v = clamp(x, 0, 1); return v * v * (3 - 2 * v); };
const by = (p: Vertex[], x: number, y: number): Vertex[] => p.map((q) => ({ ...q, x: q.x + x, y: q.y + y }));
const turn = (p: Vertex[], a: number): Vertex[] => { const cx = p.reduce((m, q) => m + q.x, 0) / p.length, cy = p.reduce((m, q) => m + q.y, 0) / p.length, c = Math.cos(a), s = Math.sin(a); return p.map((q) => ({ ...q, x: cx + (q.x - cx) * c - (q.y - cy) * s, y: cy + (q.x - cx) * s + (q.y - cy) * c })); };

export const ACTS: Act[] = ['send', 'back', 'copy', 'join', 'reduce', 'find', 'share', 'keep', 'remove'];

export function act(verb: Act, name: string, w: number, h: number, u = 0, held = 3, organism = 'hyle', v = 0.55): Part[] {
  const p = outline(name, w, h, organism, v), s = wave(u), out: Part[] = [];
  const add = (kind: Part['kind'], pts: Vertex[], opacity = 1) => out.push({ ...soften(pts), kind, opacity });
  const lean = p[2].y;
  switch (verb) {
    case 'send': case 'back': {
      // A blunt point on the side it is heading for, and the other side drawn in behind it.
      const point = (q: number): Vertex[] => [{ x: h * 0.03, y: p[0].y, r: h * 0.17 }, { x: w - h * 0.4, y: p[1].y, r: h * 0.22 }, { x: w + h * 0.05 + q, y: lean, r: h * 0.16 }, { x: w - h * 0.4, y: p[3].y, r: h * 0.22 }, { x: h * 0.03, y: p[4].y, r: h * 0.17 }, { x: h * 0.15 + q * 0.4, y: lean, r: h * 0.2 }];
      const face = (a: Vertex[]) => (verb === 'send' ? a : a.map((q) => ({ ...q, x: w - q.x })).reverse()), dir = verb === 'send' ? 1 : -1;
      if (u > 0 && u < 1) add('echo', by(face(point(0)), dir * h * (0.08 + 0.95 * soft(u)), 0), 1 - u * u);
      add('body', face(point(h * 0.1 * s)));
      break;
    }
    case 'copy': {
      const gone = soft(u / 0.62), back = soft((u - 0.62) / 0.38), rest = h * 0.12;
      if (u < 0.62) add('twin', by(p, rest + gone * Math.min(w * 0.55, h * 1.5), rest), 1 - gone * gone);
      else add('twin', by(p, rest * back, rest * back), back);
      add('body', p);
      break;
    }
    case 'join': {
      const pinch = h * 0.19 * (1 - s), half = w * (0.5 + 0.05 * (p[0].x / h - 0.23)), r = h * 0.2;
      add('body', [p[0], { x: half - h * 0.24, y: p[0].y, r }, { x: half, y: p[0].y + pinch, r: h * 0.1 }, { x: half + h * 0.24, y: p[1].y, r }, p[1], p[2], p[3], { x: half + h * 0.24, y: p[3].y, r }, { x: half, y: p[3].y - pinch, r: h * 0.1 }, { x: half - h * 0.24, y: p[4].y, r }, p[4], p[5]]);
      break;
    }
    case 'reduce': {
      const small = h * (0.22 + 0.13 * s), x = w - s * h * 0.3;
      add('body', [p[0], { x: w * 0.3, y: p[0].y, r: h * 0.3 }, { x: x - h * 0.12, y: small, r: h * 0.14 }, { x, y: lean, r: h * 0.16 }, { x: x - h * 0.12, y: h - small, r: h * 0.14 }, { x: w * 0.3, y: p[4].y, r: h * 0.3 }, p[4], p[5]]);
      break;
    }
    case 'find': {
      const R = h * (0.54 + 0.05 * s), c = h * 0.5, a0 = 0.74, lens: Vertex[] = [];
      for (let i = 0; i <= 18; i++) { const a = a0 + ((Math.PI * 2 - 2 * a0) * i) / 18; lens.push({ x: c + Math.cos(a) * R, y: h / 2 + Math.sin(a) * R, r: h * 0.06 }); }
      const y = h * 0.2, nx = c + Math.cos(a0) * R + h * 0.1;
      add('body', [{ x: nx, y, r: h * 0.1 }, { x: w - h * 0.16, y, r: h * 0.2 }, { x: w, y: lean, r: h * 0.2 }, { x: w - h * 0.12, y: h - y, r: h * 0.2 }, { x: nx, y: h - y, r: h * 0.1 }, ...lens]);
      break;
    }
    case 'share': {
      const b = h * 0.21, n = clamp(held, 1, 5);
      for (let i = 0; i < n; i++) { const x = w - h * 0.32 - (n - 1 - i) * b * 1.32, y = p[3].y + b * 0.12 + b * 0.5 * s; add('bud', by(outline(`${name}${i}`, b * 1.16, b, 'bud'), x - b / 2, y - b * 0.3)); }
      add('body', p);
      break;
    }
    case 'keep': {
      const m = h * 0.105 * (1 - s), cx = w / 2, cy = h / 2;
      add('wall', p.map((q) => ({ x: q.x + Math.sign(q.x - cx) * m, y: q.y + (Math.abs(q.y - cy) < h * 0.3 ? 0 : Math.sign(q.y - cy) * m), r: q.r * 1.15 })));
      add('body', p);
      break;
    }
    case 'remove': {
      // The crack is the same crack every time: it comes from the name, like the rest.
      const x = w - h * 0.5, j = h * 0.09, crack = (o: number): Vertex[] => [{ x: x + j + o, y: 0, r: 2 }, { x: x - j + o, y: h * 0.34, r: 2 }, { x: x + j * 0.9 + o, y: h * 0.58, r: 2 }, { x: x - j * 0.5 + o, y: h, r: 2 }];
      const near = crack(0), far = crack(0), k = s;
      near[0].y = p[0].y + ((p[1].y - p[0].y) * near[0].x) / w; near[3].y = p[4].y + ((p[3].y - p[4].y) * near[3].x) / w;
      far[0].y = near[0].y; far[3].y = near[3].y;
      const loose = [far[0], p[1], p[2], p[3], far[3], far[2], far[1]];
      add('piece', turn(by(loose, h * (0.1 + 0.22 * k), h * (0.05 + 0.16 * k)), 0.09 + 0.34 * k), 1 - 0.5 * k);
      add('body', [p[0], ...near, p[4], p[5]]);
      break;
    }
  }
  return out;
}
