// The older Lit samples, from web/ as an app gets them: keyboard, screen reader and theme.
//   node scripts/test-samples.mjs      needs npm ci (lit and esbuild) and Chrome
import { execFileSync } from 'node:child_process';
import { mkdtempSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { visit } from './lib/chrome.mjs';
import { root } from './lib/tokens.mjs';

const dir = mkdtempSync(join(tmpdir(), 'hyle-samples-'));
execFileSync(join(root, 'node_modules/.bin/esbuild'), [join(root, 'web/components/index.js'), '--bundle', '--format=iife', '--global-name=Hyle', '--loader:.html=text', `--outfile=${join(dir, 'samples.js')}`], { stdio: ['ignore', 'ignore', 'inherit'], cwd: root });
execFileSync('cp', [join(root, 'web/hyle.css'), dir]);
writeFileSync(join(dir, 'index.html'), `<!doctype html><html data-theme="dark"><meta charset="utf-8"><link rel="stylesheet" href="hyle.css"><body style="width:600px">
<hy-knob value="40" label="Gain"></hy-knob><hy-dial value="60"></hy-dial><hy-fader value="72"></hy-fader>
<hy-slider variant="hairline" value="30"></hy-slider><hy-slider variant="channel" value="60"></hy-slider><hy-slider variant="minimal" value="45"></hy-slider><hy-joystick></hy-joystick><hy-fader id="own" data-acc="orange"></hy-fader>
<script src="samples.js"></script><script type="module">
const out = [], wait = (ms = 60) => new Promise((r) => setTimeout(r, ms)), key = (el, k, t = 'keydown') => el.dispatchEvent(new KeyboardEvent(t, { key: k, bubbles: true, cancelable: true }));
const test = async (name, go) => { try { await go(); out.push([true, name]); } catch (x) { out.push([false, name + ': ' + x.message]); } };
const is = (a, b) => { if (JSON.stringify(a) !== JSON.stringify(b)) throw new Error('got ' + JSON.stringify(a) + ', wanted ' + JSON.stringify(b)); };
await wait(300);
for (const el of document.querySelectorAll('hy-knob, hy-dial, hy-fader:not(#own), hy-slider')) await test(el.localName + ' ' + (el.getAttribute('variant') ?? '') + ' answers the keyboard and says its value', async () => {
  const s = el.shadowRoot.querySelector('[role=slider]'), was = Number(s.getAttribute('aria-valuenow')), told = []; for (const n of ['hy-input', 'hy-change']) el.addEventListener(n, () => told.push(n));
  is([s.tabIndex, was, s.getAttribute('aria-label').length > 2], [0, Math.round(el.value), true]);
  key(s, 'ArrowUp'); await wait(); is([Number(s.getAttribute('aria-valuenow')), Math.round(el.value), told], [was + 1, was + 1, ['hy-input', 'hy-change']]);
  key(s, 'End'); await wait(); is(Math.round(el.value), 100); key(s, 'ArrowRight'); await wait(); is(Math.round(el.value), 100); key(s, 'Home'); await wait(); is(s.getAttribute('aria-valuenow'), '0');
  const at = () => s.querySelector('.rot, .kface, .vf-cap, .thumb, .knob').getAttribute('style'), low = at(); el.value = 50; await wait(); is([s.getAttribute('aria-valuenow'), at() !== low], ['50', true]);
});
await test('hy-knob takes its label', () => is(document.querySelector('hy-knob').shadowRoot.querySelector('[role=slider]').getAttribute('aria-label'), 'Gain'));
await test('hy-joystick is pushed by arrows and springs back', async () => {
  const j = document.querySelector('hy-joystick'), h = j.shadowRoot.querySelector('.j2-housing'), told = []; for (const n of ['hy-input', 'hy-change']) j.addEventListener(n, (e) => told.push([n, Math.round(e.detail.x * 100) / 100, Math.round(e.detail.y * 100) / 100]));
  key(h, 'ArrowUp'); is([told.at(-1), h.getAttribute('aria-valuetext')], [['hy-input', 0, 1], 'up']); key(h, 'ArrowRight'); is([told.at(-1), h.getAttribute('aria-valuetext')], [['hy-input', 0.71, 0.71], 'up and right']);
  key(h, 'ArrowUp', 'keyup'); key(h, 'ArrowRight', 'keyup'); is([told.at(-1), h.getAttribute('aria-valuetext')], [['hy-change', 0, 0], 'centre']);
});
await test('they wear the theme of the page, and a choice made by hand wins', async () => {
  const f = document.querySelector('hy-fader'), acc = (e) => getComputedStyle(e).getPropertyValue('--acc').trim(), role = () => getComputedStyle(document.documentElement).getPropertyValue('--hy-accent').trim();
  is(acc(f), role()); Hyle.wearTheme({ name: 'Mine', species: 'glass', accent: '#d060a0' }); await wait(); is([acc(f), acc(f) !== '#8e7bff', acc(document.querySelector('#own'))], [role(), true, '#ff5c20']);
  Hyle.setMode('light', false); await wait(); is(f.getAttribute('data-theme'), 'white'); Hyle.setMode('dark', false); await wait(); is(f.hasAttribute('data-theme'), false);
});
await fetch('/said', { method: 'POST', body: JSON.stringify(out) });
</script></body></html>`);
try {
  const out = await visit('index.html', { folder: dir });
  for (const [ok, name] of out) console.log(`  ${ok ? 'ok ' : 'NO '} ${name}`);
  if (out.some(([ok]) => !ok)) process.exitCode = 1; else console.log(`${out.length} passed`);
} finally { rmSync(dir, { recursive: true, force: true }); }
