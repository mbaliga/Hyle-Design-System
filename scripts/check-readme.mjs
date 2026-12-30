// The README's steps are the files in samples/, and the versions agree. node scripts/check-readme.mjs
import { existsSync, readFileSync } from 'node:fs';
import { join } from 'node:path';
import { root } from './lib/tokens.mjs';

const read = (f) => readFileSync(join(root, f), 'utf8'), readme = read('README.md'), bad = [];
const blocks = [...readme.matchAll(/<!-- (samples\/\S+) -->\n```\w*\n([\s\S]*?)\n```/g)];
if (blocks.length < 6) bad.push('README.md: a quick start is missing');
for (const [, f, said] of blocks) if (!existsSync(join(root, f)) || !said.replace(/^\/\/ (settings|build)\.gradle\.kts.*\n/, '').trim().startsWith(read(f).trim())) bad.push(`README.md and ${f} differ`);
const android = /hyleVersion = "([\d.]+)"/.exec(read('hyle/build.gradle.kts'))[1], web = JSON.parse(read('package.json')).version;
if (android !== web) bad.push(`Android is ${android}, web is ${web}`);
for (const [, v] of (readme + read('samples/android-quick-start/build.gradle.kts')).matchAll(/com\.asystemofcells:hyle:([\d.]+)/g)) if (v !== android) bad.push(`a step names ${v}, the build makes ${android}`);
if (!new RegExp(`^## ${web.replace(/\./g, '\\.')}\\b`, 'm').test(read('CHANGELOG.md'))) bad.push(`CHANGELOG.md has no entry for ${web}`);
for (const [, v] of readme.matchAll(/\]\((?!https?:|#)([^)#]+)/g)) if (!existsSync(join(root, v))) bad.push(`README.md links to ${v}, which is not here`);
if (bad.length) { console.error(bad.join('\n')); process.exit(1); }
console.log(`OK   README steps match samples/, all ${web}`);
