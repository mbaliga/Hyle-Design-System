// Writes the points every port of Hyle's shapes has to match, taken from src/hyle: node scripts/build-vectors.mjs
// --check fails if the file is out of date. HyleTissueTest.kt reads it.
import { readFileSync, writeFileSync, mkdirSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { root } from './lib/tokens.mjs';
import { bundle } from './lib/web.mjs';

const FILE = join(root, 'hyle/src/test/resources/hyle-vectors.tsv');

/** One line each: what was asked for, then what came back. Tabs between, commas inside. */
export function vectors(K) {
  const out = [];
  const row = (...c) => out.push(c.join('\t'));
  const NAMES = ['Save', 'Day', 'Week', 'Month', 'Working here', 'Needs you', 'Été', '日本'];
  for (const org of ['hyle', 'fylz']) for (const n of NAMES) { const g = K.gene(n, org); row('gene', org, n, [g.seed, ...[...g.corners, g.tilt, g.bow, g.mouth].map((v) => v.toFixed(9))].join(',')); }
  for (const shape of ['square', 'capsule']) for (const [w, h, unit, left] of [[260, 48, 48, 0], [160.5, 64, 64, 0], [48, 48, 48, 0], [30, 48, 48, 0], [240, 96, 48, 12.25]]) { const f = K.frame(w, h, shape, unit, left); row('frame', shape, [w, h, unit, left], f.length.toFixed(4), f.d); }
  const groups = [[['Day', 'Week', 'Month', 'Year'], [61.4, 133.9, 214.2], 290.7, 48, 48], [['At rest', 'Working here', 'Working elsewhere', 'Needs you', 'Whole'], [88, 210, 371, 474], 556, 48, 48], [['Files', 'Dates', 'Sizes'], [48, 96], 144, 180, 48], [['Send'], [], 120, 64, 64]];
  for (const [names, edges, w, h, unit] of groups) for (const shape of ['square', 'capsule']) {
    const lone = names.length === 1;
    for (const [grown, anchor, dividing, shift] of lone ? [[1, 0.5, 0, []], [1, 0.5, 0.4, []], [1, 0.5, 1, []]] : [[1, 0.5, 0, []], [1, 0.5, 0, [2, -2]], [0, 0.1, 0, []], [0.35, 0.1, 0, []], [0.7, 0.5, 0, []]])
      row('tissue', shape, names, edges, [w, h, unit, grown, anchor, dividing], shift, K.tissue({ names, edges, w, h, unit, shape, grown, anchor, dividing, shift }).map((b) => `${b.from}-${b.to}:${b.d}`).join(';'));
  }
  for (const [w, h] of [[150, 48], [203.7, 64]]) for (const v of K.ACTS) for (const u of [0, 0.25, 0.5, 0.8, 1]) row('act', v, [w, h, u, 4], K.act(v, w, h, u, 4).map((x) => `${x.kind}@${x.opacity.toFixed(4)}:${x.d}`).join(';'));
  for (const n of [1, 2, 3, 5, 9]) row('act', 'share', [150, 48, 0, n], K.act('share', 150, 48, 0, n).map((x) => `${x.kind}@${x.opacity.toFixed(4)}:${x.d}`).join(';'));
  for (const hold of [0, 0.3, 0.5, 1, 2]) row('neck', [22, 48, hold], K.neck(22, 48, hold));
  const kinds = Object.keys(K.SPECIES), some = ['#8e7bff', '#ffa500', '#742253', '#ff5db5', '#ff5c20', '#a3472a', '#2b4bd8', '#1f6f5c', '#ccec75', '#e08a5b', '#000000', '#ffffff', '#0b7f8c', '#808080', '#775f0d', '#971491'], stuff = ['', '#2f8aa8', '#b98a4e', '#7b2fa8', '#00ff00'];
  some.forEach((accent, i) => { const matter = stuff[i % 5], species = kinds[i % 5], v = K.grow({ name: 'T', species, accent, ...(matter ? { matter } : {}) }); row('theme', species, accent, matter || '-', v.ok ? ['dark', 'light'].map((th) => Object.entries(v.grown[th]).map(([k, c]) => `${k}=${c}`).join(',')).join(';') : `no:${v.problems[0]}`, v.ok ? v.grown.changes.map((c) => `${c.what}|${c.to}|${c.why}`).join(';') || '-' : '-'); });
  return `${out.join('\n')}\n`;
}

if (process.argv[1]?.endsWith('build-vectors.mjs')) {
  globalThis.HTMLElement = class {};
  globalThis.customElements = { get: () => true };
  globalThis.addEventListener = () => {};
  const now = vectors(new Function(`${bundle()}; return Hyle;`)());
  if (process.argv.includes('--check')) { if (readFileSync(FILE, 'utf8') !== now) { console.error('hyle-vectors.tsv is out of date: node scripts/build-vectors.mjs'); process.exit(1); } console.log('OK   the shape points are current'); }
  else { mkdirSync(dirname(FILE), { recursive: true }); writeFileSync(FILE, now); console.log(`${now.trimEnd().split('\n').length} rows`); }
}
