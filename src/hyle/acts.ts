import { clamp, frame, hard, n2 } from './membrane.js';

/**
 * Acts: what a button is about to do, in plain geometry. One rule makes every one of them:
 *
 *   The square is the thing. The round part is what happens to it.
 *
 *   send    its right end is round               it goes out that way
 *   back    its left end is round                it comes back that way
 *   copy    a second square, rounded where it leaves
 *   join    a round end sits in a round hollow   two become one
 *   reduce  its right end runs down small        much becomes little
 *   find    a disc and a bar                     a lens and its handle
 *   share   one round outlet for each way out    the outlets become the choices
 *   keep    a disc inside the square             it is held
 *   remove  a disc bitten out of the square      it is let go
 *
 * They come in opposites: send and back, copy and join, keep and remove, reduce and share.
 * Geometry only, no DOM. `u` runs 0..1 through the press; 0 and 1 are both at rest, and nothing moves further than
 * a quarter of the height.
 */
export type Act = 'send' | 'back' | 'copy' | 'join' | 'reduce' | 'find' | 'share' | 'keep' | 'remove';
export interface Part { d: string; kind: 'body' | 'twin' | 'part' | 'glass' | 'held' | 'loose'; opacity: number }

export const ACTS: Act[] = ['send', 'back', 'copy', 'join', 'reduce', 'find', 'share', 'keep', 'remove'];

const disc = (x: number, y: number, r: number) => `M${n2(x - r)} ${n2(y)}A${n2(r)} ${n2(r)} 0 1 1 ${n2(x + r)} ${n2(y)}A${n2(r)} ${n2(r)} 0 1 1 ${n2(x - r)} ${n2(y)}Z`;

export function act(verb: Act, w: number, h: number, u = 0, held = 3): Part[] {
  const s = u > 0 && u < 1 ? Math.sin(Math.PI * u) : 0, r = h / 2, c = hard(h), out: Part[] = [];
  const add = (kind: Part['kind'], d: string, opacity = 1) => out.push({ kind, d, opacity });
  /** Two hard corners on the left, then whatever the right side is. Starts at the top right, ends at the foot. */
  const left = (x: number, right: string) => `M${n2(c)} 0L${n2(x)} 0${right}L${n2(c)} ${n2(h)}A${n2(c)} ${n2(c)} 0 0 1 0 ${n2(h - c)}L0 ${n2(c)}A${n2(c)} ${n2(c)} 0 0 1 ${n2(c)} 0Z`;
  switch (verb) {
    case 'send': { const x = w - r + s * h * 0.12; add('body', left(x, `A${n2(r)} ${n2(r)} 0 0 1 ${n2(x)} ${n2(h)}`)); break; }
    case 'back': { const x = r - s * h * 0.12; add('body', `M${n2(x)} 0L${n2(w - c)} 0A${n2(c)} ${n2(c)} 0 0 1 ${n2(w)} ${n2(c)}L${n2(w)} ${n2(h - c)}A${n2(c)} ${n2(c)} 0 0 1 ${n2(w - c)} ${n2(h)}L${n2(x)} ${n2(h)}A${n2(r)} ${n2(r)} 0 0 1 ${n2(x)} 0Z`); break; }
    case 'copy': {
      const o = h * (0.11 + 0.12 * s), R = h * 0.42;
      add('twin', `M${n2(o + c)} ${n2(o)}L${n2(o + w - c)} ${n2(o)}A${n2(c)} ${n2(c)} 0 0 1 ${n2(o + w)} ${n2(o + c)}L${n2(o + w)} ${n2(o + h - R)}A${n2(R)} ${n2(R)} 0 0 1 ${n2(o + w - R)} ${n2(o + h)}L${n2(o + c)} ${n2(o + h)}A${n2(c)} ${n2(c)} 0 0 1 ${n2(o)} ${n2(o + h - c)}L${n2(o)} ${n2(o + c)}A${n2(c)} ${n2(c)} 0 0 1 ${n2(o + c)} ${n2(o)}Z`);
      add('body', frame(w, h).d);
      break;
    }
    case 'join': {
      // The hollow is cut to the round end that goes into it, less the gap that closes.
      const g = h * 0.075 * (1 - s), x = w - h * 0.86;
      add('part', `M${n2(x + g)} 0L${n2(w - c)} 0A${n2(c)} ${n2(c)} 0 0 1 ${n2(w)} ${n2(c)}L${n2(w)} ${n2(h - c)}A${n2(c)} ${n2(c)} 0 0 1 ${n2(w - c)} ${n2(h)}L${n2(x + g)} ${n2(h)}A${n2(r)} ${n2(r)} 0 0 0 ${n2(x + g)} 0Z`);
      add('body', left(x, `A${n2(r)} ${n2(r)} 0 0 1 ${n2(x)} ${n2(h)}`));
      break;
    }
    case 'reduce': {
      // The full height runs down two quarter circles into a small round end, which gets smaller still.
      const R = h * (0.17 - 0.06 * s), q = r - R, x = w - r;
      add('body', left(x, `A${n2(q)} ${n2(q)} 0 0 0 ${n2(x + q)} ${n2(q)}A${n2(R)} ${n2(R)} 0 0 1 ${n2(x + q)} ${n2(h - q)}A${n2(q)} ${n2(q)} 0 0 0 ${n2(x)} ${n2(h)}`));
      break;
    }
    case 'find': {
      const t = h * 0.17, x = r + Math.sqrt(r * r - (r - t) * (r - t));
      add('body', `M${n2(x)} ${n2(t)}L${n2(w - c)} ${n2(t)}A${n2(c)} ${n2(c)} 0 0 1 ${n2(w)} ${n2(t + c)}L${n2(w)} ${n2(h - t - c)}A${n2(c)} ${n2(c)} 0 0 1 ${n2(w - c)} ${n2(h - t)}L${n2(x)} ${n2(h - t)}A${n2(r)} ${n2(r)} 0 1 1 ${n2(x)} ${n2(t)}Z`);
      add('glass', disc(r, r, r * (0.62 + 0.14 * s)));
      break;
    }
    case 'share': {
      const n = clamp(Math.round(held), 2, 5), q = h / n / 2, x = w - h / 6;
      add('body', left(x, Array.from({ length: n }, (_, i) => `A${n2(q * (1 + 0.5 * s))} ${n2(q)} 0 0 1 ${n2(x)} ${n2((i + 1) * 2 * q)}`).join('')));
      break;
    }
    case 'keep': add('body', frame(w, h).d); add('held', disc(w - h * 0.42 + s * h * 0.16, h / 2, h * 0.24)); break;
    case 'remove': {
      const R = h * 0.29, x = w - R - h * 0.05, b = R + h * 0.06, m = r - b;
      add('body', left(x, `L${n2(x)} ${n2(m)}A${n2(b)} ${n2(b)} 0 0 0 ${n2(x)} ${n2(h - m)}L${n2(x)} ${n2(h)}`));
      add('loose', disc(x + h * (0.05 + 0.18 * s), h / 2, R), 1 - 0.35 * s);
      break;
    }
  }
  return out;
}
