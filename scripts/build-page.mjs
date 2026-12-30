// Builds page/index.html into one self-contained file: page/built/index.html. Nothing to install.
//   node scripts/build-page.mjs            write it
//   node scripts/build-page.mjs --check    fail if it is out of date
//   DECO=new.woff2 OUT=preview.html node scripts/build-page.mjs   try a face that is not in this repository yet
import { readFileSync, readdirSync, writeFileSync, mkdirSync } from 'node:fs';
import { join } from 'node:path';
import { root, readTokens, rootCss, themeCss } from './lib/tokens.mjs';
import { bundle } from './lib/web.mjs';

const read = (f) => readFileSync(join(root, 'page', f), 'utf8');
const font = (f) => `data:font/woff2;base64,${readFileSync(f === 'HyleDeco.woff2' && process.env.DECO ? process.env.DECO : join(root, 'page/fonts', f)).toString('base64')}`;
const tokens = readTokens();
const wanted = (k) => /^color\.(palette\.(matter|accent|provenance|signal)|provenance)\.|^duration\.|^shadow\./.test(k);
// Hyle first, then the others by name.
const themes = readdirSync(join(root, 'themes')).filter((f) => f.endsWith('.json')).sort((a, b) => (b === 'hyle.json') - (a === 'hyle.json') || a.localeCompare(b)).map((f) => JSON.parse(readFileSync(join(root, 'themes', f), 'utf8')));
const css = read('page.css').replace(/font\(([\w.-]+)\)/g, (_, f) => `url(${font(f)}) format("woff2")`);
const sample = JSON.parse(readFileSync(join(root, 'samples/field-notes.json'), 'utf8')).notes;
// Pictures for screens with nothing to show, by name. page/pictures/README.md says which. None yet: a dead cell stands in.
const pictures = Object.fromEntries(readdirSync(join(root, 'page/pictures')).filter((f) => /\.(jpe?g|webp|avif)$/.test(f)).sort().map((f) => [f.replace(/\.\w+$/, ''), `data:image/${f.split('.').pop().replace('jpg', 'jpeg')};base64,${readFileSync(join(root, 'page/pictures', f)).toString('base64')}`]));
const html = read('index.html')
  .replace('/*{tokens}*/', () => `:root {\n${rootCss(tokens, wanted)}\n}\n${themeCss(tokens)}`)
  .replace('/*{page.css}*/', () => css)
  .replace('/*{hyle.js}*/', () => bundle())
  .replace('/*{page.js}*/', () => read('page.js').replace('/*{themes}*/ []', () => JSON.stringify(themes)).replace('/*{notes}*/ []', () => JSON.stringify(sample)).replace('/*{pictures}*/ {}', () => JSON.stringify(pictures)));
const out = process.env.OUT ?? join(root, 'page/built/index.html');
if (process.argv.includes('--check')) {
  let now = ''; try { now = readFileSync(out, 'utf8'); } catch { /* missing */ }
  if (now !== html) { console.error('page/built/index.html is out of date: run node scripts/build-page.mjs'); process.exit(1); }
} else { mkdirSync(join(root, 'page/built'), { recursive: true }); writeFileSync(out, html); }
console.log(`page ${(html.length / 1024).toFixed(0)} KB`);
