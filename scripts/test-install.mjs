// Follows the README in an empty folder: packs Hyle, installs it, builds the web quick start and looks at the button.
//   node scripts/test-install.mjs           needs npm and Chrome (CHROME=/path/to/chrome when it is not on the PATH)
//   node scripts/test-install.mjs --git     installs from git instead of a packed copy, as the README says to today
import assert from 'node:assert/strict';
import { execFileSync, spawn } from 'node:child_process';
import { cpSync, existsSync, mkdtempSync, readFileSync, readdirSync, rmSync, writeFileSync } from 'node:fs';
import { createServer } from 'node:http';
import { tmpdir } from 'node:os';
import { extname, join } from 'node:path';
import { root } from './lib/tokens.mjs';

const run = (cmd, args, cwd) => execFileSync(cmd, args, { cwd, encoding: 'utf8', stdio: ['ignore', 'pipe', 'inherit'] });
const app = mkdtempSync(join(tmpdir(), 'hyle-app-'));
cpSync(join(root, 'samples/web-quick-start'), app, { recursive: true });
writeFileSync(join(app, 'package.json'), '{ "name": "empty", "private": true, "type": "module" }\n');

let from;
if (process.argv.includes('--git')) from = `git+file://${root}#${run('git', ['rev-parse', 'HEAD'], root).trim()}`;
else from = join(app, JSON.parse(run('npm', ['pack', '--json', '--ignore-scripts', '--pack-destination', app], root))[0].filename);
run('npm', ['install', '--no-audit', '--no-fund', from], app);
const got = readdirSync(join(app, 'node_modules')).filter((n) => !n.startsWith('.'));
assert.deepEqual(got, ['hyle-design-system'], `installing Hyle brought in ${got.join(', ')}`);
run('npm', ['install', '--no-audit', '--no-fund', '--save-dev', 'esbuild@0.25'], app);
run('npx', ['esbuild', 'main.js', '--bundle', '--format=esm', '--outdir=built'], app);
// What a bundler's own plugin does to the page: the built script, and the stylesheet it pulled out.
writeFileSync(join(app, 'bundled.html'), readFileSync(join(app, 'index.html'), 'utf8').replace('./main.js', './built/main.js').replace('<body', '<head><link rel="stylesheet" href="./built/main.css"></head>\n  <body'));

const probe = `<script type="module">
  await new Promise((r) => setTimeout(r, 600));
  const b = document.querySelector('hy-cells'), p = b?.querySelector('svg path.primary'), s = getComputedStyle(document.documentElement);
  await fetch('/said', { method: 'POST', body: JSON.stringify({ drawn: !!p && p.getBoundingClientRect().width > 60, name: b?.querySelector('button')?.textContent, violet: s.getPropertyValue('--hy-accent').trim(), ground: getComputedStyle(document.body).backgroundColor, tall: b?.offsetHeight }) });
</script>`;
const TYPES = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css' };
let hear = () => {};
const server = createServer((q, r) => {
  if (q.method === 'POST') { let t = ''; q.on('data', (d) => (t += d)).on('end', () => { r.end(); hear(JSON.parse(t)); }); return; }
  const f = join(app, decodeURIComponent(new URL(q.url, 'http://x').pathname));
  if (!existsSync(f) || !TYPES[extname(f)]) { r.statusCode = 404; r.end(); return; }
  r.setHeader('content-type', TYPES[extname(f)]);
  r.end(extname(f) === '.html' ? readFileSync(f, 'utf8').replace('</body>', `${probe}</body>`) : readFileSync(f));
});
await new Promise((r) => server.listen(0, '127.0.0.1', r));
const chrome = process.env.CHROME ?? ['google-chrome', 'chromium', 'chromium-browser'].find((c) => { try { execFileSync('which', [c], { stdio: 'ignore' }); return true; } catch { return false; } });
assert.ok(chrome, 'no Chrome found: set CHROME');
try {
  for (const page of ['bundled.html', 'no-bundler.html']) {
    const said = await new Promise((ok, no) => {
      const c = spawn(chrome, ['--headless=new', '--no-sandbox', '--disable-gpu', '--no-first-run', `--user-data-dir=${join(app, `profile-${page}`)}`, `http://127.0.0.1:${server.address().port}/${page}`], { stdio: 'ignore' });
      const late = setTimeout(() => { c.kill('SIGKILL'); no(new Error(`${page}: nothing came back in 30 seconds`)); }, 30000);
      hear = (v) => { clearTimeout(late); c.kill('SIGKILL'); ok(v); };
    });
    assert.equal(said.drawn, true, `${page}: the button was not drawn. ${JSON.stringify(said)}`);
    assert.equal(said.name, 'Publish'); assert.match(said.violet, /^#[0-9a-f]{6}$/i); assert.notEqual(said.ground, 'rgba(0, 0, 0, 0)'); assert.ok(said.tall >= 44, `${said.tall} high`);
    console.log(`OK   ${page}: a themed button, ${JSON.stringify(said)}`);
  }
} finally { server.close(); server.closeAllConnections(); rmSync(app, { recursive: true, force: true, maxRetries: 5 }); }
