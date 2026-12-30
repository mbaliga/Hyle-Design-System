// Every typeface and every borrowed piece of code or art carries its licence, and NOTICE says the same. node scripts/check-licences.mjs
import { execFileSync } from 'node:child_process';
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
// Borrowed code and art, known by something only it holds: the file has to carry the notice, and NOTICE has to name the file.
const BORROWED = [
  ['Three.js', /WebGLRenderer=|THREE\.REVISION|REVISION="\d+"/, ['Copyright 2010-2021 Three.js Authors', 'Permission is hereby granted, free of charge']],
  ['circle-flags', /var FLAG = \{/, ['github.com/HatScripts/circle-flags', 'Copyright (c) 2026 HatScripts']],
];
const files = execFileSync('git', ['ls-files', '*.html', '*.js', '*.mjs', '*.ts', '*.css', '*.svg'], { cwd: root, encoding: 'utf8' }).split('\n').filter((f) => f && f !== 'scripts/check-licences.mjs');
for (const f of files) {
  const s = read(f);
  for (const [name, sign, says] of BORROWED) if (sign.test(s)) { for (const w of says) if (!s.includes(w)) bad.push(`${f}: holds ${name} without "${w}"`); if (!notice.includes(`\`${f}\``)) bad.push(`${f}: holds ${name} and is not in NOTICE`); }
  // Anything else that came with a copyright line of its own has to be in NOTICE too.
  for (const [, who] of s.matchAll(/@license[^]{0,40}?Copyright (?:\([cC]\) )?[\d, -]*([A-Z][^\n*]{2,40})/g)) if (!notice.includes(who.trim())) bad.push(`${f}: holds work of ${who.trim()} that NOTICE does not name`);
}
if (bad.length) { console.error(bad.join('\n')); process.exit(1); }
console.log('OK   every typeface and every borrowed piece carries its licence, and NOTICE agrees');
