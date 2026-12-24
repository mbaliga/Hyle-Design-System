// Builds page/index.html into one self-contained file: public/hyle/index.html. Nothing to install.
//   node scripts/build-page.mjs            write it
//   node scripts/build-page.mjs --check    fail if it is out of date
//   DECO=new.woff2 OUT=preview.html node scripts/build-page.mjs   try a face that is not in this repository yet
import { readFileSync, writeFileSync, mkdirSync } from 'node:fs';
import { join } from 'node:path';
import { root, readTokens, rootCss, themeCss } from './lib/tokens.mjs';
import { bundle } from './lib/web.mjs';

const read = (f) => readFileSync(join(root, 'page', f), 'utf8');
const font = (f) => `data:font/woff2;base64,${readFileSync(f === 'HyleDeco.woff2' && process.env.DECO ? process.env.DECO : join(root, 'page/fonts', f)).toString('base64')}`;
const tokens = readTokens();
const wanted = (k) => /^color\.(palette\.(matter|accent|provenance|signal)|provenance)\.|^duration\.|^shadow\./.test(k);
const css = read('page.css').replace(/font\(([\w.-]+)\)/g, (_, f) => `url(${font(f)}) format("woff2")`);
const html = read('index.html')
  .replace('/*{tokens}*/', () => `:root {\n${rootCss(tokens, wanted)}\n}\n${themeCss(tokens)}`)
  .replace('/*{page.css}*/', () => css)
  .replace('/*{hyle.js}*/', () => bundle())
  .replace('/*{page.js}*/', () => read('page.js'));
const out = process.env.OUT ?? join(root, 'public/hyle/index.html');
if (process.argv.includes('--check')) {
  let now = ''; try { now = readFileSync(out, 'utf8'); } catch { /* missing */ }
  if (now !== html) { console.error('public/hyle/index.html is out of date: run node scripts/build-page.mjs'); process.exit(1); }
} else { mkdirSync(join(root, 'public/hyle'), { recursive: true }); writeFileSync(out, html); }
console.log(`page ${(html.length / 1024).toFixed(0)} KB`);
