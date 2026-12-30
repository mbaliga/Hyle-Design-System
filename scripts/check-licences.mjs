// Every typeface carries its whole licence and NOTICE says the same. node scripts/check-licences.mjs
import { existsSync, readFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';
import { root } from './lib/tokens.mjs';

const bad = [], read = (f) => (existsSync(join(root, f)) ? readFileSync(join(root, f), 'utf8') : ''), notice = read('NOTICE');
// The first and last things each licence says, and a clause from the middle: a stub or a cut copy has not got them all.
const WHOLE = {
  'OFL.txt': ['Copyright 20', 'SIL OPEN FONT LICENSE Version 1.1 - 26 February 2007', 'PREAMBLE', '5) The Font Software, modified or unmodified, in part or in whole,', 'TERMINATION', 'OTHER DEALINGS IN THE FONT SOFTWARE.'],
  'LICENSE-DEJAVU.txt': ['Bitstream Vera Fonts Copyright', 'The Font Software may be sold as part of a larger software package', 'Arev Fonts Copyright', 'Tavmjong Bah'],
};
for (const f of readdirSync(join(root, 'fonts'))) {
  const row = new RegExp(`^\\| ${f} \\| ([^|]+) \\| ([^|]+) \\|`, 'm').exec(notice), note = read(`fonts/${f}/LICENSE-NOTE.txt`);
  if (!row) { bad.push(`${f}: not in NOTICE`); continue; }
  if (!note) bad.push(`${f}: no LICENSE-NOTE.txt`);
  const texts = row[2].split(',').map((t) => t.trim());
  for (const t of texts) { const s = read(`fonts/${f}/${t}`); for (const w of WHOLE[t] ?? [`unknown licence file ${t}`]) if (!s.replace(/\s+/g, ' ').includes(w)) bad.push(`${f}/${t}: missing "${w}"`); if (/\[Full|CONFIRM|SCAFFOLD/.test(s)) bad.push(`${f}/${t}: still a stub`); if (!note.includes(t)) bad.push(`${f}: its note does not name ${t}`); }
  if (/Vera/.test(row[1]) !== texts.includes('LICENSE-DEJAVU.txt') || /Vera/.test(row[1]) !== /NOT open under the OFL alone/.test(note)) bad.push(`${f}: its note and NOTICE disagree`);
}
if (bad.length) { console.error(bad.join('\n')); process.exit(1); }
console.log('OK   every typeface carries its whole licence, and NOTICE agrees');
