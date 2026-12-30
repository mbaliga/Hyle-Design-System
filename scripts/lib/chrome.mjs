// Opens a page in Chrome and hands back what the page posts to /said. No packages: node:http and the Chrome that is there.
import { execFileSync, spawn } from 'node:child_process';
import { existsSync, mkdtempSync, readFileSync, rmSync } from 'node:fs';
import { createServer } from 'node:http';
import { tmpdir } from 'node:os';
import { extname, join } from 'node:path';

const TYPES = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css' };
const found = () => ['google-chrome', 'chromium', 'chromium-browser'].find((c) => { try { execFileSync('which', [c], { stdio: 'ignore' }); return true; } catch { return false; } });

/** `page` is HTML, or a path inside `folder`; `add` is put at the end of the body of a page read from the folder. `headers` go with every page, `flags` to Chrome. */
export async function visit(page, { folder, add = '', headers = {}, flags = [] } = {}) {
  const chrome = process.env.CHROME ?? found(), mine = mkdtempSync(join(tmpdir(), 'hyle-chrome-'));
  if (!chrome) throw new Error('no Chrome found: set CHROME');
  let hear, fail, browser, late;
  const watch = (html) => html.replace(/<!doctype html>(<html[^>]*>)?/i, (m) => `${m}<script>addEventListener('error', (e) => fetch('/broke', { method: 'POST', body: JSON.stringify(e.message ?? 'a file did not load') }))</script>`);
  const server = createServer((q, r) => {
    if (q.method === 'POST') { let t = ''; q.on('data', (d) => (t += d)).on('end', () => { r.end(); if (q.url === '/broke') fail(new Error(`in the page: ${JSON.parse(t)}`)); else hear(JSON.parse(t)); }); return; }
    const path = decodeURIComponent(new URL(q.url, 'http://x').pathname), ext = extname(path), f = folder && join(folder, path);
    if (path === '/' || ext === '.html') for (const [k, v] of Object.entries(headers)) r.setHeader(k, v);
    if (!folder && path === '/') { r.setHeader('content-type', 'text/html'); r.end(watch(page)); return; }
    if (!f || !TYPES[ext] || !existsSync(f)) { r.statusCode = 404; r.end(); return; }
    r.setHeader('content-type', TYPES[ext]);
    r.end(ext === '.html' ? watch(readFileSync(f, 'utf8')).replace('</body>', () => `${add}</body>`) : readFileSync(f));
  });
  await new Promise((r) => server.listen(0, '127.0.0.1', r));
  try {
    return await new Promise((ok, no) => {
      hear = ok; fail = no;
      late = setTimeout(() => no(new Error('the page said nothing for 40 seconds')), 40000);
      browser = spawn(chrome, ['--headless=new', '--no-sandbox', '--disable-gpu', '--no-first-run', ...flags, `--user-data-dir=${mine}`, `http://127.0.0.1:${server.address().port}/${folder ? page : ''}`], { stdio: 'ignore' });
      browser.on('error', no);
    });
  } finally {
    clearTimeout(late); browser?.kill('SIGKILL'); server.close(); server.closeAllConnections();
    await new Promise((r) => setTimeout(r, 200));
    rmSync(mine, { recursive: true, force: true, maxRetries: 5, retryDelay: 200 });
  }
}
