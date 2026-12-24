// Contrast and colour-vision maths. The web copy is src/hyle/colour.ts; scripts/test-hyle.mjs checks that they agree.
export const parse = (c) => {
  let m = /^#([0-9a-f]{6})$/i.exec(c);
  if (m) return [...[0, 2, 4].map((i) => parseInt(m[1].slice(i, i + 2), 16) / 255), 1];
  m = /^rgba?\(([^)]+)\)$/.exec(c);
  if (!m) throw new Error(`cannot read colour ${c}`);
  const a = m[1].split(',').map(Number);
  return [a[0] / 255, a[1] / 255, a[2] / 255, a[3] ?? 1];
};
const lin = (c) => (c <= 0.04045 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4);
const delin = (c) => { const v = Math.max(0, Math.min(1, c)); return v <= 0.0031308 ? 12.92 * v : 1.055 * v ** (1 / 2.4) - 0.055; };
export const over = (fg, bg) => fg.slice(0, 3).map((v, i) => v * fg[3] + bg[i] * (1 - fg[3])).concat(1);
const lum = ([r, g, b]) => 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b);
/** WCAG contrast; a translucent foreground is laid over the background first. */
export function contrast(fg, bg) {
  const b = parse(bg), f = over(parse(fg), b);
  const [hi, lo] = [lum(f), lum(b)].sort((x, y) => y - x);
  return (hi + 0.05) / (lo + 0.05);
}
/** Machado, Oliveira and Fernandes 2009, severity 1.0, in linear sRGB. */
export const VISION = {
  normal: [[1, 0, 0], [0, 1, 0], [0, 0, 1]],
  protan: [[0.152286, 1.052583, -0.204868], [0.114503, 0.786281, 0.099216], [-0.003882, -0.048116, 1.051998]],
  deutan: [[0.367322, 0.860646, -0.227968], [0.280085, 0.672501, 0.047413], [-0.01182, 0.04294, 0.968881]],
};
const oklab = (l) => {
  const a = Math.cbrt(0.4122214708 * l[0] + 0.5363325363 * l[1] + 0.0514459929 * l[2]);
  const b = Math.cbrt(0.2119034982 * l[0] + 0.6806995451 * l[1] + 0.1073969566 * l[2]);
  const c = Math.cbrt(0.0883024619 * l[0] + 0.2817188376 * l[1] + 0.6299787005 * l[2]);
  return [0.2104542553 * a + 0.793617785 * b - 0.0040720468 * c, 1.9779984951 * a - 2.428592205 * b + 0.4505937099 * c, 0.0259040371 * a + 0.7827717662 * b - 0.808675766 * c];
};
const seen = (c, v) => { const l = parse(c).slice(0, 3).map(lin); return oklab(VISION[v].map((r) => lin(delin(r[0] * l[0] + r[1] * l[1] + r[2] * l[2])))); };
/** Smallest OKLab distance (x100) between two colours across normal, protan and deutan vision. */
export const apart = (a, b) => Math.min(...Object.keys(VISION).map((v) => { const p = seen(a, v), q = seen(b, v); return 100 * Math.hypot(p[0] - q[0], p[1] - q[1], p[2] - q[2]); }));
