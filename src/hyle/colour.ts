/** Contrast, colour vision and accent maths. Same figures as scripts/lib/colour.mjs, which the checks use. */
type RGB = [number, number, number];
export const rgb = (hex: string): RGB => [1, 3, 5].map((i) => parseInt(hex.slice(i, i + 2), 16) / 255) as RGB;
export const hex = (c: number[]): string => `#${c.slice(0, 3).map((v) => Math.round(Math.max(0, Math.min(1, v)) * 255).toString(16).padStart(2, '0')).join('')}`;
const lin = (c: number) => (c <= 0.04045 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4);
const delin = (c: number) => { const v = Math.max(0, Math.min(1, c)); return v <= 0.0031308 ? 12.92 * v : 1.055 * v ** (1 / 2.4) - 0.055; };
const lum = (h: string) => { const [r, g, b] = rgb(h).map(lin); return 0.2126 * r + 0.7152 * g + 0.0722 * b; };
export function contrast(a: string, b: string): number { const [hi, lo] = [lum(a), lum(b)].sort((x, y) => y - x); return (hi + 0.05) / (lo + 0.05); }

/** Machado, Oliveira and Fernandes 2009, severity 1.0, in linear sRGB. */
export const VISION: Record<string, number[][]> = {
  normal: [[1, 0, 0], [0, 1, 0], [0, 0, 1]],
  protan: [[0.152286, 1.052583, -0.204868], [0.114503, 0.786281, 0.099216], [-0.003882, -0.048116, 1.051998]],
  deutan: [[0.367322, 0.860646, -0.227968], [0.280085, 0.672501, 0.047413], [-0.01182, 0.04294, 0.968881]],
  tritan: [[1.255528, -0.076749, -0.178779], [-0.078411, 0.930809, 0.147602], [0.004733, 0.691367, 0.3039]],
};
export const seenAs = (h: string, v: string): string => { const l = rgb(h).map(lin); return hex(VISION[v].map((r) => delin(r[0] * l[0] + r[1] * l[1] + r[2] * l[2]))); };

export function oklab(h: string): RGB {
  const [r, g, b] = rgb(h).map(lin);
  const l = Math.cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b), m = Math.cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b), s = Math.cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b);
  return [0.2104542553 * l + 0.793617785 * m - 0.0040720468 * s, 1.9779984951 * l - 2.428592205 * m + 0.4505937099 * s, 0.0259040371 * l + 0.7827717662 * m - 0.808675766 * s];
}
export function unlab(L: number, a: number, b: number): string {
  const l = (L + 0.3963377774 * a + 0.2158037573 * b) ** 3, m = (L - 0.1055613458 * a - 0.0638541728 * b) ** 3, s = (L - 0.0894841775 * a - 1.291485548 * b) ** 3;
  return hex([4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s, -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s, -0.0041960863 * l - 0.7034186147 * m + 1.707614701 * s].map(delin));
}
export function apart(a: string, b: string): number {
  return Math.min(...['normal', 'protan', 'deutan'].map((v) => { const p = oklab(seenAs(a, v)), q = oklab(seenAs(b, v)); return 100 * Math.hypot(p[0] - q[0], p[1] - q[1], p[2] - q[2]); }));
}

const shift = (h: string, d: number, k = 1) => { const [L, a, b] = oklab(h); return unlab(Math.max(0, Math.min(1, L + d)), a * k, b * k); };
export interface Accent { base: string; lit: string; shade: string; top: string; foot: string; held: string; on: string; ink: string }
/**
 * One colour in, a readable set out. On a dark ground the fill is the colour itself, lit from above: a bright top edge and
 * a deep foot. On a light ground the fill is the same colour taken down until white can be read on it, because a pale fill
 * cannot stand on white by itself.
 */
export function accentRamp(accent: string, theme: 'dark' | 'light'): Accent {
  const dark = theme === 'dark', ground = dark ? '#212128' : '#e9e9ed', dir = dark ? 0.02 : -0.02;
  // Each step is measured from where it began: stepping from the last rounded colour gets stuck at black.
  let base = accent;
  for (let i = 1; dark && i <= 40 && contrast(base, '#07070a') < 3; i++) base = shift(accent, dir * i);
  let ink = base;
  for (let i = 1; i <= 40 && contrast(ink, ground) < 4.5; i++) ink = shift(base, dir * i);
  if (!dark) base = ink;
  const on = dark && contrast('#07070a', base) >= contrast('#ffffff', base) ? '#07070a' : '#ffffff';
  let lit = shift(base, dark ? 0.06 : 0.045), sh = shift(base, dark ? -0.07 : -0.12);
  for (let i = 0; i < 10 && contrast(on, sh) < 4.5; i++) sh = shift(sh, 0.01);
  for (let i = 0; i < 10 && contrast(on, lit) < 4.5; i++) lit = shift(lit, -0.01);
  // Only the last few pixels at the edges, where no words are.
  return { base, lit, shade: sh, top: dark ? shift(base, 0.19, 0.45) : lit, foot: dark ? shift(base, -0.2) : sh, held: contrast(base, dark ? '#07070a' : '#ffffff') < 4.5 ? ink : base, on, ink };
}
