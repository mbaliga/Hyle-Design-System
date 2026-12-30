import { accentRamp, apart, contrast, hex, oklab, rgb, unlab } from './colour.js';

/**
 * Themes. A theme is seven plain choices in a flat JSON file; everything else is worked out from them, the same way on
 * the web and on Android. What makes it Hyle is not a choice: the square and round rule, seams that belong to two
 * names, a form for every state, the four lights that carry meaning, and words that can be read.
 * No DOM here. `wearTheme` in theme.ts puts a grown theme on a page or on a part of one.
 */
export type Species = 'glass' | 'instrument' | 'paper' | 'glance' | 'plate';
export interface Theme {
  name: string;
  /** Which of the five bodies this surface has: how far seams lean, how much may move, which grounds it stands on. */
  species: Species;
  /** Press this. Any colour; moved if it could be mistaken for one of the four lights. */
  accent: string;
  /** What the neutrals are made of. A colour whose hue tints them. Leave it out for Hyle's own silicon. */
  matter?: string;
  /** Height of a control, 40 to 64. */
  size?: number;
  /** Typeface for the interface, as CSS writes a font family. Android looks the first name up. */
  face?: string;
  /** Whose tissue this is: the same names under another organism get other seams. One per app. */
  organism?: string;
}

/** A theme as it comes out of a JSON file, where `species` is only known to be text. It is checked when it is worn. */
export type ThemeFile = Omit<Partial<Theme>, 'species'> & { species?: string };

/** `moves`: 3 the whole field, 2 a loop, 1 one transition, 0 still. `lift`: how far below white the light ground stands. */
export const SPECIES: Record<Species, { lean: number; moves: number; grounds: 'both' | 'dark' | 'void'; lift: number }> = {
  glass: { lean: 0.55, moves: 3, grounds: 'both', lift: 0 },
  instrument: { lean: 0.2, moves: 2, grounds: 'dark', lift: 0 },
  paper: { lean: 0.05, moves: 1, grounds: 'both', lift: 0.035 },
  glance: { lean: 0, moves: 1, grounds: 'void', lift: 0 },
  plate: { lean: 0, moves: 0, grounds: 'dark', lift: 0 },
};

export const HYLE: Theme = { name: 'Hyle', species: 'glass', accent: '#8e7bff', size: 48, organism: 'hyle' };
/** They say where a thing came from, that it needs you, that it is on. No theme changes them. */
export const LIGHTS = { local: '#ccec75', cloud: '#3ed4ff', signal: '#ff5c20', ok: '#30a568' } as const;

type Roles = Record<string, string>;
const SURFACES = ['ground', 'pane', 'control', 'pressed', 'line', 'edge', 'badge'], INKS = ['ink', 'ink-2', 'ink-3'], WORDS = ['local-ink', 'cloud-ink', 'signal-ink', 'ok-ink'];
/** Hyle's own values from tokens/theme.json. scripts/test-hyle.mjs fails if the two drift apart. */
export const OWN: Record<'dark' | 'light', Roles> = {
  dark: { ground: '#07070a', pane: '#16161a', control: '#212128', pressed: '#2c2c34', line: '#3a3a44', edge: '#74747f', badge: '#34343d', ink: '#ece8e4eb', 'ink-2': '#ece8e4ad', 'ink-3': '#ece8e48f', accent: '#8e7bff', 'accent-lit': '#a593ff', 'accent-shade': '#7867e6', 'accent-top': '#cfc6ff', 'accent-foot': '#4b36c4', 'accent-held': '#8e7bff', 'on-accent': '#07070a', 'accent-ink': '#a593ff', 'local-ink': '#ccec75', 'local-rim': '#ccec75', 'cloud-ink': '#3ed4ff', 'signal-ink': '#ff7a47', 'ok-ink': '#4fc486' },
  light: { ground: '#ffffff', pane: '#f4f4f6', control: '#e9e9ed', pressed: '#dcdce2', line: '#cfcfd7', edge: '#7c7c87', badge: '#ffffff', ink: '#17171c', 'ink-2': '#4d4d57', 'ink-3': '#65656f', accent: '#5b45d6', 'accent-lit': '#6a55e0', 'accent-shade': '#38249e', 'accent-top': '#6a55e0', 'accent-foot': '#38249e', 'accent-held': '#5b45d6', 'on-accent': '#ffffff', 'accent-ink': '#5b45d6', 'local-ink': '#4a5f00', 'local-rim': '#ccec7500', 'cloud-ink': '#00617d', 'signal-ink': '#b23400', 'ok-ink': '#1a6e43' },
};

export interface Change { what: string; from: string; to: string; why: string }
export interface Grown { theme: Required<Omit<Theme, 'matter' | 'face'>> & Pick<Theme, 'matter' | 'face'>; dark: Roles; light: Roles; lean: number; moves: number; changes: Change[] }
export type Verdict = { ok: true; grown: Grown } | { ok: false; problems: string[] };

const alpha = (h: string) => (h.length === 9 ? parseInt(h.slice(7), 16) / 255 : 1);
/** A colour with alpha, as it looks on a ground. */
export const onto = (h: string, ground: string) => { const a = alpha(h), f = rgb(h), g = rgb(ground); return hex(f.map((v, i) => v * a + g[i] * (1 - a))); };
const reads = (ink: string, ground: string) => contrast(onto(ink, ground), ground);
const two = (v: number) => Math.round(v * 255).toString(16).padStart(2, '0');
const HEX = /^#[0-9a-f]{6}$/;

/** What is wrong with a theme before anything is grown from it. Empty when it can be tried. */
export function faults(t: ThemeFile): string[] {
  const out: string[] = [];
  if (!t.name || typeof t.name !== 'string' || t.name.length > 40) out.push('name: a few words, 40 letters at most');
  if (!t.species || !(t.species in SPECIES)) out.push(`species: one of ${Object.keys(SPECIES).join(', ')}`);
  for (const k of ['accent', 'matter'] as const) if ((k === 'accent' || t[k] !== undefined) && !HEX.test(String(t[k]).toLowerCase())) out.push(`${k}: a colour like #8e7bff`);
  if (t.size !== undefined && !(typeof t.size === 'number' && t.size >= 40 && t.size <= 64)) out.push('size: 40 to 64');
  if (t.face !== undefined && !/^[\w\s,"'-]{1,120}$/.test(t.face)) out.push('face: the name of a typeface');
  if (t.organism !== undefined && !/^[\w-]{1,40}$/.test(t.organism)) out.push('organism: one word');
  return out;
}

const NAMES: Record<string, string> = { local: 'radium', cloud: 'alien', signal: 'carnelian', ok: 'olivine' };
/** The light an accent is closest to, over ordinary and red-green vision, as it is drawn in both themes. */
function nearest(accent: string): { light: string; gap: number } {
  let light = '', gap = Infinity;
  for (const th of ['dark', 'light'] as const) {
    const r = accentRamp(accent, th);
    // The fill has to stand ten away on dark. In words, in a chosen cell and on light it is deeper and sits in a square,
    // never in a disc or a ring, so six is enough there.
    for (const [k, v] of Object.entries(LIGHTS)) for (const d of th === 'dark' ? [apart(r.base, v), apart(r.ink, v) + 4] : [apart(r.ink, v) + 4]) if (d < gap) { gap = d; light = k; }
  }
  return { light, gap };
}

/** The closest colour that cannot be mistaken for a light, or null when there is none nearby. */
function separate(accent: string): string | null {
  const [L, a, b] = oklab(accent), C = Math.hypot(a, b), h = Math.atan2(b, a);
  const tries: { c: string; cost: number }[] = [];
  for (let dl = -10; dl <= 10; dl++) for (let dh = -7; dh <= 7; dh++) for (const k of [1, 0.75, 1.25]) {
    const l = L + dl * 0.02, t = h + (dh * 6 * Math.PI) / 180;
    if (l < 0.3 || l > 0.93) continue;
    const c = unlab(l, Math.cos(t) * C * k, Math.sin(t) * C * k), q = oklab(c);
    tries.push({ c, cost: Math.round(1e6 * Math.hypot(q[0] - L, q[1] - a, q[2] - b)) });
  }
  tries.sort((x, y) => x.cost - y.cost || (x.c < y.c ? -1 : x.c > y.c ? 1 : 0));
  // A little over ten, so rounding in a port cannot undo it.
  for (const t of tries) { if (t.cost > 260000) break; if (nearest(t.c).gap >= 10.3) return t.c; }
  return null;
}

/** Move a colour's lightness, and nothing else, until it can be read on every one of these. */
function until(c: string, grounds: string[], min: number, up: boolean): string {
  const [L, a, b] = oklab(c);
  let now = c;
  for (let i = 1; i <= 90 && grounds.some((g) => contrast(now, g) < min); i++) now = unlab(Math.max(0, Math.min(1, L + (up ? 0.01 : -0.01) * i)), a, b);
  return now;
}

function roles(t: Theme, th: 'dark' | 'light', accent: string, changes: Change[]): Roles {
  const kind = SPECIES[t.species], base = kind.grounds === 'both' ? th : 'dark', own = OWN[base], up = base === 'dark', out: Roles = {};
  const [, ma, mb] = t.matter ? oklab(t.matter.toLowerCase()) : [0, 0, 0], mc = Math.hypot(ma, mb), hue: [number, number] = mc > 0.004 ? [ma / mc, mb / mc] : [0, 0];
  const tint = (h: string, k: number, drop = 0) => {
    const o = oklab(h), l = o[0] - drop;
    if (!t.matter) return drop ? unlab(l, o[1], o[2]) : h.slice(0, 7);
    // Tint goes in by hue. Near black and near white hold less of it, as real material does.
    const c = Math.min(mc, 0.11) * k * Math.min(1, 4 * l * (1.06 - l));
    return unlab(l, hue[0] * c, hue[1] * c);
  };
  for (const k of SURFACES) out[k] = tint(own[k], up ? 0.36 : 0.3, up ? 0 : kind.lift);
  if (kind.grounds === 'void') out.ground = '#000000';
  const under = [out.ground, out.pane, out.control];
  out.edge = until(out.edge, under, 3, up);
  for (const k of INKS) {
    const a0 = Math.round(alpha(own[k]) * 255), c = tint(own[k], 0.16);
    let a = a0, ink = `${c}${a0 < 255 ? two(a / 255) : ''}`;
    if (a0 < 255) while (a < 255 && under.some((g) => reads(ink, g) < 4.5)) { a++; ink = `${c}${two(a / 255)}`; }
    else ink = until(c, under, 4.5, up);
    out[k] = ink;
  }
  for (const k of WORDS) out[k] = until(own[k], under, 4.5, up);
  if (accent === OWN.dark.accent) for (const k of ['accent', 'accent-lit', 'accent-shade', 'accent-top', 'accent-foot', 'accent-held', 'on-accent', 'accent-ink']) out[k] = own[k];
  else { const r = accentRamp(accent, base); Object.assign(out, { accent: r.base, 'accent-lit': r.lit, 'accent-shade': r.shade, 'accent-top': r.top, 'accent-foot': r.foot, 'on-accent': r.on, 'accent-ink': r.ink }); }
  const said = out['accent-ink'];
  out['accent-ink'] = until(said, under, 4.5, up);
  if (contrast(out.accent, out.ground) < 4.5) out['accent-held'] = out['accent-ink']; else out['accent-held'] = out.accent;
  out['local-rim'] = own['local-rim'];
  if (th === 'dark' && out.accent !== accent) changes.push({ what: 'accent, dark', from: accent, to: out.accent, why: 'could not be seen on the dark ground' });
  return out;
}

/** Everything a theme decides, or why it cannot be worn. */
export function grow(raw: ThemeFile): Verdict {
  const problems = faults(raw);
  if (problems.length) return { ok: false, problems };
  const t = raw as Theme, asked = t.accent.toLowerCase(), changes: Change[] = [];
  let accent = asked;
  const near = nearest(asked);
  if (near.gap < 10) {
    const moved = separate(asked);
    if (!moved) return { ok: false, problems: [`accent: cannot be told from ${NAMES[near.light]}${accentRamp(asked, 'dark').base === asked ? '' : ' once it is light enough to be seen on dark'}, and no colour near it can`] };
    changes.push({ what: 'accent', from: asked, to: moved, why: `could be mistaken for ${NAMES[near.light]}` });
    accent = moved;
  }
  const kind = SPECIES[t.species];
  return { ok: true, grown: { theme: { ...t, accent: asked, size: t.size ?? 48, organism: t.organism ?? 'hyle' }, dark: roles(t, 'dark', accent, changes), light: roles(t, 'light', accent, changes), lean: kind.lean, moves: kind.moves, changes } };
}
