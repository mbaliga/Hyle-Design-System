// Writes web/, the part of this repository a web project installs: the stylesheets and the controls as plain
// JavaScript with their types. It is committed, so an install from git works with no build step and nothing else to
// fetch.   node scripts/build-web.mjs          write it (needs `tsc`, from npm ci or already on the machine)
//          node scripts/build-web.mjs --check  fail if it is out of date
import { execFileSync } from 'node:child_process';
import { existsSync, mkdirSync, mkdtempSync, readFileSync, readdirSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join, relative } from 'node:path';
import { readTokens, root, rootCss, themeCss } from './lib/tokens.mjs';

const OUT = join(root, 'web'), files = {};
const tokens = readTokens(), tokensCss = `/* Generated from tokens/*.json. Do not edit by hand. */\n:root {\n${rootCss(tokens)}\n}\n`, themesCss = themeCss(tokens);
files['tokens.css'] = tokensCss;
files['themes.css'] = themesCss;
files['hyle.css'] = `/* Everything Hyle's controls read: tokens, then the dark and light roles. */\n${tokensCss}${themesCss}`;
const camel = (k) => k.split(/[.-]/).map((w, i) => (i ? w[0].toUpperCase() + w.slice(1) : w)).join('');
const said = (t) => (t.type === 'dimension' ? `${t.value}px` : t.type === 'duration' ? `${t.value}ms` : t.value);
const names = Object.entries(tokens).map(([k, t]) => [camel(k), said(t)]);
files['tokens.js'] = `// Generated from tokens/*.json. Do not edit by hand.\n${names.map(([k, v]) => `export const ${k} = ${JSON.stringify(v)};`).join('\n')}\n`;
files['react.d.ts'] = readFileSync(join(root, 'src/react.d.ts'), 'utf8');
files['css.d.ts'] = readFileSync(join(root, 'src/css.d.ts'), 'utf8');
files['tokens.d.ts'] = `// Generated from tokens/*.json. Do not edit by hand.\n${names.map(([k]) => `export declare const ${k}: string;`).join('\n')}\n`;

const own = join(root, 'node_modules/.bin/tsc'), tsc = existsSync(own) ? own : 'tsc', newer = Number(/\d+/.exec(execFileSync(tsc, ['--version'], { encoding: 'utf8' }))[0]) > 5 ? ['--ignoreConfig'] : [];
/** Compile from src/ and take what lands in these folders. */
function compile(entry, folders, ...how) {
  const tmp = mkdtempSync(join(tmpdir(), 'hyle-web-'));
  execFileSync(tsc, [...newer, '--module', 'esnext', '--moduleResolution', 'bundler', '--lib', 'es2022,dom,dom.iterable', '--outDir', tmp, '--rootDir', join(root, 'src'), ...how, join(root, 'src', entry)], { cwd: tmp, stdio: 'inherit' });
  for (const e of readdirSync(tmp, { recursive: true, withFileTypes: true })) { const f = relative(tmp, join(e.parentPath, e.name)); if (e.isFile() && folders.includes(f.split('/')[0])) files[f] = readFileSync(join(tmp, f), 'utf8'); }
  rmSync(tmp, { recursive: true });
}
compile('hyle/index.ts', ['hyle'], '--strict', '--target', 'es2022', '--declaration');
// The older Lit samples. Their types need Lit, so only the JavaScript is kept, and it is not checked again here.
compile('components/index.ts', ['components', 'kit', 'theme'], '--noCheck', '--skipLibCheck', '--target', 'es2021', '--experimentalDecorators', '--useDefineForClassFields', 'false');

const list = (d) => (existsSync(d) ? readdirSync(d, { recursive: true, withFileTypes: true }).filter((e) => e.isFile()).map((e) => relative(OUT, join(e.parentPath, e.name))) : []);
if (process.argv.includes('--check')) {
  const bad = [...new Set([...Object.keys(files), ...list(OUT)])].filter((f) => !files[f] || !existsSync(join(OUT, f)) || readFileSync(join(OUT, f), 'utf8') !== files[f]);
  if (bad.length) { console.error(`web/ is out of date: ${bad.join(', ')}. Run node scripts/build-web.mjs`); process.exit(1); }
  console.log('OK   web/ is current');
} else {
  rmSync(OUT, { recursive: true, force: true });
  for (const [f, s] of Object.entries(files)) { mkdirSync(dirname(join(OUT, f)), { recursive: true }); writeFileSync(join(OUT, f), s); }
  console.log(`${Object.keys(files).length} files in web/, ${Math.round(Object.values(files).join('').length / 1024)} KB`);
}
