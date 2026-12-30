// Fails when a colour stops being readable or stops being tellable apart. Nothing to install: node scripts/check-colour.mjs
import { readTokens } from './lib/tokens.mjs';
import { contrast, apart } from './lib/colour.mjs';

const t = readTokens(), bad = [], rows = [];
const need = (what, got, min) => { rows.push([what, got, min]); if (got < min) bad.push(`${what}: ${got.toFixed(2)}, needs ${min}`); };

for (const th of ['dark', 'light']) {
  const c = (k) => t[`theme.${th}.${k}`].value;
  for (const g of ['ground', 'pane', 'control']) {
    for (const k of ['ink', 'ink-2', 'ink-3', 'accent-ink', 'signal-ink', 'ok-ink', 'local-ink', 'cloud-ink']) need(`${th} ${k} on ${g}`, contrast(c(k), c(g)), 4.5);
    need(`${th} edge on ${g}`, contrast(c('edge'), c(g)), 3);
  }
  need(`${th} words on accent`, contrast(c('on-accent'), c('accent')), 4.5);
  need(`${th} words on the lit accent`, contrast(c('on-accent'), c('accent-lit')), 4.5);
  need(`${th} words on the shaded accent`, contrast(c('on-accent'), c('accent-shade')), 4.5);
  need(`${th} accent on the ground`, contrast(c('accent'), c('ground')), 3);
  need(`${th} words on a chosen tile`, Math.min(contrast(c('ground'), c('accent-ink')), contrast(c('ground'), c('accent-held'))), 4.5);
  need(`${th} radium in its mark`, contrast(t['color.palette.provenance.native'].value, c('mark')), 3);
  need(`${th} alien in its mark`, contrast(t['color.palette.provenance.cloud'].value, c('mark')), 3);
}

const P = Object.fromEntries(Object.entries({
  violet: 'accent.violet', radium: 'provenance.native', alien: 'provenance.cloud', carnelian: 'signal.danger', olivine: 'signal.success',
  silica: 'matter.silica', silicon: 'matter.silicon',
}).map(([k, v]) => [k, t[`color.palette.${v}`].value]));
const ids = Object.keys(P);
ids.forEach((a, i) => ids.slice(i + 1).forEach((b) => need(`${a} from ${b}, normal and red-green vision`, apart(P[a], P[b]), 10)));

rows.sort((a, b) => a[1] / a[2] - b[1] / b[2]);
console.log(`${rows.length} checks. The five with least room:`);
for (const [w, g, m] of rows.slice(0, 5)) console.log(`  ${g.toFixed(2)} of ${m}  ${w}`);
if (bad.length) { console.error(`\nFAIL (${bad.length})`); bad.forEach((b) => console.error(`  ${b}`)); process.exit(1); }
console.log('OK');
