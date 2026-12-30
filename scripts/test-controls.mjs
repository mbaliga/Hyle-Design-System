// The web controls in a real browser: keyboard, what a screen reader is told, forms, and changes made from outside.
//   node scripts/test-controls.mjs      needs Chrome (CHROME=/path/to/chrome when it is not on the PATH), installs nothing
import { bundle } from './lib/web.mjs';
import { visit } from './lib/chrome.mjs';
import { mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { pathToFileURL } from 'node:url';
import { root } from './lib/tokens.mjs';

const html = `<!doctype html><meta charset="utf-8"><style>${readFileSync(join(root, 'web/hyle.css'), 'utf8')}</style>
<body>
<form id="f">
  <fieldset id="set">
    <hy-cells id="when" name="when" choice="one" required label="When"><button value="d">Day</button><button value="w">Week</button><button value="m" disabled>Month</button><button value="y">Year</button></hy-cells>
    <hy-cells id="any" name="days" choice="any" label="Days"><button value="1">Mon</button><button value="2" aria-pressed="true">Tue</button><button>Wed</button></hy-cells>
    <hy-select id="land" name="land" label="Country" required><option value="in">India</option><option value="np">Nepal</option><option value="lk">Sri Lanka</option></hy-select>
    <hy-select id="long" name="long" label="Letter" value="C" options="A,B,C,D,E,F,G,H,I,J,K,L"></hy-select>
    <hy-switch id="sw" name="mail" value="yes">Mail me</hy-switch>
    <hy-capsule id="post"><input type="email" name="post" required placeholder="Email"></hy-capsule>
    <hy-cells id="go"><button type="submit" data-form="primary">Send</button></hy-cells>
  </fieldset>
</form>
<hy-cells id="act"><button data-act="keep" data-where="local">Save</button></hy-cells>
<hy-cells id="more"><button data-form="more" data-menu="mv=Move,rm=Remove,Share">More</button></hy-cells>
<script>${bundle()}</script>
<script type="module">
const $ = (s) => document.querySelector(s), f = $('#f'), out = [], wait = (ms = 30) => new Promise((r) => setTimeout(r, ms));
const key = (el, k) => { const e = new KeyboardEvent('keydown', { key: k, bubbles: true, cancelable: true }); el.dispatchEvent(e); return e; };
const is = (a, b, why) => { if (JSON.stringify(a) !== JSON.stringify(b)) throw new Error(why + ': got ' + JSON.stringify(a) + ', wanted ' + JSON.stringify(b)); };
const test = async (name, go) => { try { await go(); out.push([true, name]); } catch (x) { out.push([false, name + '\\n        ' + x.message]); } };
const sent = () => [...new FormData(f)].map((p) => p.join('='));
const spoken = (el) => { const b = $('#' + el + ' .value'), o = document.getElementById(b.getAttribute('aria-activedescendant')); return o && !o.parentNode.hidden ? [o.getAttribute('role'), o.textContent, o.getAttribute('aria-selected')] : null; };
const heard = []; for (const n of ['hy-change', 'hy-pick']) document.addEventListener(n, (e) => heard.push([n, e.detail.value, e.detail.label ?? e.detail.on]));
await wait(80);

await test('a form sends values, not words, and only what is chosen', () => is(sent(), ['days=2', 'long=C', 'post='], 'sent'));
await test('an empty required choice stops the form, shows it and takes focus', async () => {
  is(f.checkValidity(), false, 'valid'); $('#go button').click(); await wait();
  is([$('#when').hasAttribute('data-needed'), $('#when').getAttribute('aria-invalid')], [true, 'true'], 'choice'); is(document.activeElement, $('#when button'), 'focus');
  is([$('#land .hy-cap').dataset.glyph, $('#land .value').getAttribute('aria-invalid')], ['alert', 'true'], 'select'); is($('#post').dataset.glyph, 'alert', 'field');
});
await test('arrows move a choice and pass over a disabled tile', () => { $('#when button').focus(); key(document.activeElement, 'ArrowRight'); is($('#when').value, 'w', 'one step'); key(document.activeElement, 'ArrowRight'); is([$('#when').value, document.activeElement.textContent], ['y', 'Year'], 'two steps'); is($('#when').hasAttribute('data-needed'), false, 'mark cleared'); });
await test('a disabled tile does not answer', () => { $('#when').children[3].click(); is($('#when').value, 'y', 'value'); });
await test('any of several sends each one', () => { $('#any').children[1].click(); $('#any').children[3].click(); is(sent().filter((x) => x.startsWith('days')), ['days=1', 'days=2', 'days=Wed'], 'sent'); });
await test('the select says it is a list, and says each option as the arrows pass it', async () => {
  const b = $('#land .value'); is([b.getAttribute('role'), b.getAttribute('aria-expanded'), b.getAttribute('aria-required'), document.getElementById(b.getAttribute('aria-controls')).getAttribute('role')], ['combobox', 'false', 'true', 'listbox'], 'closed');
  b.focus(); key(b, 'Enter'); is([b.getAttribute('aria-expanded'), spoken('land')], ['true', ['option', 'Select', 'true']], 'open');
  key(b, 'ArrowDown'); is(spoken('land'), ['option', 'India', 'true'], 'first'); key(b, 'End'); is(spoken('land'), ['option', 'Sri Lanka', 'true'], 'end'); key(b, 'ArrowUp'); is(spoken('land'), ['option', 'Nepal', 'true'], 'back');
  is(document.querySelectorAll('#land [role=option][aria-selected=true]').length, 1, 'one selected');
  key(b, 'Enter'); is([b.getAttribute('aria-expanded'), b.hasAttribute('aria-activedescendant'), b.textContent, $('#land').value], ['false', false, 'Nepal', 'np'], 'taken'); is(heard.at(-1), ['hy-change', 'np', 'Nepal'], 'told');
});
await test('Escape closes the select and keeps what was there', () => { const b = $('#land .value'); key(b, 'Enter'); key(b, 'ArrowDown'); key(b, 'Escape'); is([$('#land').value, b.getAttribute('aria-expanded')], ['np', 'false'], 'value'); });
await test('typing finds an option, and a long list goes round', () => { const b = $('#long .value'); b.focus(); key(b, 'k'); is(spoken('long')[1], 'K', 'typed'); key(b, 'ArrowDown'); key(b, 'ArrowDown'); is(spoken('long')[1], 'Select', 'round'); key(b, 'ArrowDown'); key(b, 'Enter'); is($('#long').value, 'A', 'taken'); });
await test('a screen reader can press an option', () => { const b = $('#land .value'); key(b, 'Enter'); document.querySelectorAll('#land [role=option]')[1].click(); is($('#land').value, 'in', 'value'); });
await test('the switch is said and sent', async () => { const c = $('#sw'); is([c.getAttribute('role'), c.textContent.trim(), c.getAttribute('aria-checked')], ['switch', 'Mail me', 'false'], 'off'); key(c, ' '); is([c.getAttribute('aria-checked'), sent().includes('mail=yes')], ['true', true], 'on'); });
await test('an address is not called wrong until it is left', async () => {
  const i = $('#post input'), g = () => $('#post').dataset.glyph, type = (v) => { i.value = v; i.dispatchEvent(new Event('input', { bubbles: true })); };
  f.reset(); await wait(); i.focus(); type('m'); is([g(), i.getAttribute('aria-invalid')], ['dot', 'false'], 'first letter'); type('mira@'); is(g(), 'dot', 'half way'); i.blur(); is([g(), i.getAttribute('aria-invalid')], ['alert', 'true'], 'left');
  i.focus(); type('mira@x'); is(g(), 'check', 'right at once'); i.blur();
});
await test('a reset puts everything back', async () => { $('#sw').on = true; $('#when').value = 'd'; $('#land').value = 'in'; f.reset(); await wait(); is([sent(), $('#when').value, $('#land').value, $('#sw').on, $('#post').dataset.glyph], [['days=2', 'long=C', 'post='], '', '', false, 'star'], 'state'); });
await test('a filled form can go', async () => { let went = 0; f.addEventListener('submit', (e) => { e.preventDefault(); went = sent(); }); $('#when').value = 'w'; $('#land').value = 'lk'; $('#post').value = 'a@b.in'; $('#go button').click(); await wait(); is(went, ['when=w', 'days=2', 'land=lk', 'long=C', 'post=a@b.in'], 'sent'); });
await test('a disabled fieldset switches everything off', async () => {
  $('#set').disabled = true; await wait(); is(sent(), [], 'sent'); is([$('#land .value').disabled, $('#land .hy-cap').dataset.glyph, $('#sw').getAttribute('aria-disabled'), $('#sw').tabIndex], [true, 'off', 'true', -1], 'off');
  $('#sw').click(); is($('#sw').on, false, 'switch'); $('#set').disabled = false; await wait(); is([$('#land .value').disabled, $('#land').value], [false, 'lk'], 'on again');
});
await test('new words in a button are drawn, and disabled looks and acts disabled', async () => {
  const b = $('#act button'), d = () => $('#act path').getAttribute('d'), was = d(); let pressed = 0; b.addEventListener('click', () => pressed++);
  b.textContent = 'Saving everything'; await wait(); is([b.textContent, b.dataset.name, b.querySelectorAll('hy-light').length, d() !== was], ['Saving everything', 'Saving everything', 1, true], 'words');
  b.disabled = true; await wait(); is([$('#act path').classList.contains('dormant'), getComputedStyle(b).cursor], [true, 'default'], 'look'); b.click(); is(pressed, 0, 'press'); b.disabled = false; await wait(); is($('#act path').classList.contains('dormant'), false, 'awake');
  b.removeAttribute('data-where'); await wait(); is(b.querySelectorAll('hy-light').length, 0, 'light');
});
await test('tiles can be added, taken away and marked from outside', async () => {
  const w = $('#when'), b = document.createElement('button'); b.value = 'q'; b.textContent = 'Quarter'; w.append(b); await wait(); is([b.getAttribute('role'), b.dataset.name, w.querySelectorAll('path.tile').length], ['radio', 'Quarter', 5], 'added');
  b.setAttribute('aria-checked', 'true'); await wait(); is([w.value, w.querySelectorAll('[aria-checked=true]').length, sent().includes('when=q')], ['q', 1, true], 'marked'); b.remove(); await wait(); is([w.value, w.querySelectorAll('path.tile').length], ['', 4], 'gone');
});
await test('options, value and the switch follow their attributes', async () => {
  const s = $('#land'); s.value = 'np'; const o = document.createElement('option'); o.value = 'bt'; o.textContent = 'Bhutan'; s.prepend(o); await wait(); is([s.value, s.querySelectorAll('[role=option]').length], ['np', 5], 'added'); s.setAttribute('value', 'bt'); is([s.value, $('#land .value').textContent], ['bt', 'Bhutan'], 'value');
  $('#long').setAttribute('options', 'X,Y'); is($('#long').value, '', 'gone'); const w = $('#sw'); w.setAttribute('on', ''); is(w.getAttribute('aria-checked'), 'true', 'on'); w.textContent = 'Write to me'; await wait(); is([w.textContent, w.querySelectorAll('.badge').length, w.querySelectorAll('.hy-disc').length], ['Write to me', 1, 1], 'words');
});
await test('a menu opens on its first entry, moves with arrows and says which one was taken', async () => {
  const b = $('#more button'); b.focus(); b.click(); await wait(); const m = $('.hy-menu'); is([m.getAttribute('role'), b.getAttribute('aria-expanded'), document.activeElement.textContent], ['menu', 'true', 'Move'], 'open');
  key(document.activeElement, 'ArrowDown'); is(document.activeElement.textContent, 'Remove', 'down'); key(document.activeElement, 'End'); is(document.activeElement.textContent, 'Share', 'end'); key(document.activeElement, 'ArrowDown'); is(document.activeElement.textContent, 'Move', 'round');
  key(document.activeElement, 'ArrowDown'); document.activeElement.click(); is([heard.at(-1), document.activeElement, b.getAttribute('aria-expanded')], [['hy-pick', 'rm', 'Remove'], b, 'false'], 'taken');
  b.click(); await wait(); key(document.activeElement, 'Escape'); is([$('.hy-menu'), document.activeElement], [null, b], 'closed');
});
await test('a choice that does not fit stands up, lit from above, with every tile drawn', async () => {
  const box = document.createElement('div'); box.style.width = '190px'; box.innerHTML = '<hy-cells choice="one" shape="square" label="State"><button>At rest</button><button aria-checked="true" data-where="local">Working here</button><button disabled>Working elsewhere</button></hy-cells>'; document.body.append(box); await wait(80);
  const fill = (q) => { const p = box.querySelector(q); return p && getComputedStyle(p).fill.replace(/"/g, '').replace(/-(dark|light)[)]/, ')'); };
  is([box.firstChild.hasAttribute('data-col'), box.querySelectorAll('path.tile').length, fill('path.tile:not(.on):not(.dormant)'), fill('path.tile.on'), fill('path.tile.dormant'), fill('path.rim')], [true, 3, 'url(#hy-body-col)', 'url(#hy-on-col)', 'none', 'none'], 'column');
  const g = document.querySelector('#hy-on-col'); is([g.getAttribute('x2'), Number(g.getAttribute('y2')) < 0.5], ['1', true], 'turned back'); box.remove();
});
// A tiny stand-in for what React and Vue do: they keep the nodes they made and move them by hand.
const put = (h, css = '') => { const d = document.createElement('div'); d.style.cssText = css; d.innerHTML = h; document.body.append(d); return d; };
await test('what is switched off, asleep or working never reaches the button’s own listener', async () => {
  const d = put('<hy-cells><button aria-disabled="true">A</button></hy-cells><hy-cells><button data-form="dormant">B</button></hy-cells><hy-cells disabled><button>C</button></hy-cells><hy-cells><button data-act="send">D</button></hy-cells>'); await wait();
  const got = [], [a, b, c, w] = d.querySelectorAll('button'); for (const x of [a, b, c, w]) { x.addEventListener('click', () => got.push(x.dataset.name)); x.onclick = () => got.push(x.dataset.name); }
  for (const x of [a, b, c]) x.click(); is(got, [], 'pressed');
  let end; const run = w.parentNode.work(new Promise((r) => (end = r))); w.click(); is(got, [], 'while working'); is(w.getAttribute('aria-busy'), 'true', 'busy'); end(); await run; w.click(); is(got, ['D', 'D'], 'after'); d.remove();
});
await test('work that fails says so until the next press', async () => {
  const d = put('<hy-cells><button>Sync</button></hy-cells>'), c = d.firstChild; await wait(); await c.work(Promise.reject(new Error('no'))).catch(() => {}); await wait(500);
  is([c.querySelector('hy-light')?.getAttribute('aria-label'), c.querySelector('path').classList.contains('died')], ['Did not work', true], 'shown'); c.querySelector('button').click(); await wait(400); is([c.querySelector('hy-light'), c.querySelector('path').classList.contains('died')], [null, false], 'cleared'); d.remove();
});
await test('the first field to be wrong shows it too, also one that is empty', async () => {
  const d = put('<form><hy-capsule><input required name="a"></hy-capsule><hy-capsule><input required name="b"></hy-capsule><button>Go</button></form>'), all = [...d.querySelectorAll('hy-capsule')]; await wait(); d.querySelector('button').click(); await wait();
  is(all.map((c) => [c.dataset.glyph, c.querySelector('input').getAttribute('aria-invalid'), c.querySelector('.hint').textContent]), [['alert', 'true', 'Needed'], ['alert', 'true', 'Needed']], 'both'); is(document.activeElement.name, 'a', 'focus');
  const i = all[0].querySelector('input'); i.value = 'x'; i.dispatchEvent(new Event('input', { bubbles: true })); is([all[0].dataset.glyph, i.hasAttribute('aria-describedby')], ['dot', false], 'filled'); d.firstChild.reset(); await wait(); is(all.map((c) => c.dataset.glyph), ['star', 'star'], 'reset'); d.remove();
});
await test('a field keeps the hints the page gave it', async () => {
  const d = put('<p id="own">Yours</p><hy-capsule><input required aria-describedby="own"></hy-capsule>'), c = d.querySelector('hy-capsule'), i = c.querySelector('input'); await wait(); is(i.getAttribute('aria-describedby'), 'own', 'before'); c.report(); is(i.getAttribute('aria-describedby').split(' ').length, 2, 'both'); c.value = 'x'; is(i.getAttribute('aria-describedby'), 'own', 'after'); d.remove();
});
await test('a framework can go on moving the nodes it made', async () => {
  const d = put('<hy-cells id="r"></hy-cells><hy-capsule id="q"></hy-capsule><hy-switch id="z"></hy-switch>'), r = d.querySelector('#r'), q = d.querySelector('#q'), z = d.querySelector('#z'); await wait();
  const a = document.createElement('button'), t = document.createTextNode('One'), b = document.createElement('button'); a.append(t); b.textContent = 'Two'; r.appendChild(b); r.insertBefore(a, b); await wait(); is(r.cells.map((x) => x.dataset.name), ['One', 'Two'], 'added');
  t.nodeValue = 'Won'; await wait(); is([a.dataset.name, t.parentNode === a], ['Won', true], 'text'); r.removeChild(a); await wait(); is(r.querySelectorAll('path.body').length, 1, 'one left'); r.replaceChildren(a); await wait(); is([r.querySelectorAll('svg').length, r.cells.length], [1, 1], 'all replaced');
  const i = document.createElement('input'); i.required = true; q.appendChild(i); await wait(); is([q.dataset.glyph, i.parentNode === q], ['star', true], 'field'); q.removeChild(i); await wait(); const j = document.createElement('input'); j.value = 'v'; q.appendChild(j); await wait(); is([q.value, q.dataset.glyph], ['v', 'dot'], 'another field');
  const w = document.createTextNode('Glow'); z.appendChild(w); await wait(); w.nodeValue = 'Dim'; is(z.textContent, 'Dim', 'switch'); z.removeChild(w); d.remove();
});
await test('right to left, the chosen tile is under its own word', async () => {
  const d = put('<hy-cells choice="one" shape="square" label="x"><button aria-checked="true">First</button><button>Second one</button><button>Third</button></hy-cells>', 'direction:rtl;width:500px'); await wait();
  const b = d.querySelector('button').getBoundingClientRect(), p = d.querySelector('path.tile.on').getBoundingClientRect(); is(Math.abs(b.left - p.left) < 14 && Math.abs(b.right - p.right) < 14, true, ['tile', p.left, p.right, 'word', b.left, b.right].join(' '));
  d.querySelector('button').focus(); key(document.activeElement, 'ArrowLeft'); is(document.activeElement.textContent, 'Second one', 'left is forward'); d.remove();
});
await test('Home and End reach the ends of a choice', () => { const d = put('<hy-cells choice="one" label="x"><button disabled>A</button><button>B</button><button aria-checked="true">C</button><button>D</button></hy-cells>'), c = d.firstChild; c.cells[2].focus(); key(document.activeElement, 'Home'); is(c.value, 'B', 'home'); key(document.activeElement, 'End'); is(c.value, 'D', 'end'); d.remove(); });
await test('a <label> names a control and a press on it lands', async () => {
  const d = put('<label for="s1">Wake me</label><hy-switch id="s1"></hy-switch><label for="s2">Land</label><hy-select id="s2" options="A,B"></hy-select><label for="s3">Span</label><hy-cells id="s3" choice="one"><button>A</button><button>B</button></hy-cells>'); await wait(); const [a, b] = d.querySelectorAll('label');
  is([$('#s1').getAttribute('aria-label'), $('#s2 .value').getAttribute('aria-label'), $('#s3').getAttribute('aria-label')], ['Wake me', 'Land', 'Span'], 'names'); a.click(); is($('#s1').on, true, 'switch'); b.click(); is(document.activeElement === $('#s2 .value'), true, 'select'); d.remove();
});
await test('a select reads its options as a <select> does', async () => {
  const d = put('<form><hy-select name="c" required label="C"><option value="">Pick a coat</option><option value="r">Red</option><option value="g" disabled>Green</option><option value="b">Blue</option></hy-select></form>'), s = d.querySelector('hy-select'), b = s.querySelector('.value'); await wait();
  is([b.textContent, s.value, s.checkValidity(), s.querySelectorAll('[role=option]').length], ['Pick a coat', '', false, 4], 'empty'); b.focus(); key(b, 'Enter'); key(b, 'ArrowDown'); key(b, 'ArrowDown'); key(b, 'Enter'); is(s.value, 'b', 'over the disabled one');
  key(b, 'Enter'); s.querySelectorAll('[role=option]')[2].click(); is([s.value, s.querySelectorAll('[role=option]')[2].getAttribute('aria-disabled')], ['b', 'true'], 'cannot be taken'); key(b, 'Escape'); d.remove();
});
await test('inside a shadow root everything is dressed', async () => {
  const d = put('<div></div>'), root = d.firstChild.attachShadow({ mode: 'open' }); root.innerHTML = '<hy-cells choice="one" label="x"><button aria-checked="true">A</button><button>B</button></hy-cells><hy-capsule><input placeholder="Name"></hy-capsule><hy-light kind="local"></hy-light>'; await wait();
  const c = root.querySelector('hy-cells'), cap = root.querySelector('hy-capsule'); is([getComputedStyle(c).display, getComputedStyle(cap).borderRadius, getComputedStyle(cap.querySelector('input')).borderTopWidth], ['inline-flex', '999px', '0px'], 'style');
  const f = getComputedStyle(root.querySelector('path.on')).fill; is([f.includes('#hy-on'), !!root.querySelector('#hy-on'), getComputedStyle(root.querySelector('#hy-on stop')).stopColor !== 'rgb(0, 0, 0)'], [true, true, true], 'gradient ' + f); d.remove();
});
await test('a region that did not load can be tried again from the keyboard, and is said', async () => {
  const d = put('<hy-mitosis label="Notes"></hy-mitosis>', 'position:relative;width:400px;height:300px'), m = d.firstChild, again = []; m.addEventListener('hy-retry', (e) => again.push(e.detail.id)); await wait();
  m.start({ a: { x: 0, y: 0, w: 190, h: 300, label: 'Photo' }, b: { x: 210, y: 0, w: 190, h: 300 } }); is([m.querySelector('canvas').getAttribute('aria-busy'), m.querySelector('[role=progressbar]').getAttribute('aria-label')], ['true', 'Notes'], 'loading'); m.fail('a'); m.land('b'); await wait(900);
  const b = m.querySelector('button'); is([b.getAttribute('aria-label'), m.querySelector('canvas').getAttribute('aria-busy'), m.querySelector('[role=status]').textContent], ['Photo. Did not load. Try again', 'false', 'Photo. Did not load. Try again'], 'said'); b.focus(); b.click(); is([again, m.querySelector('button'), m.querySelector('canvas').getAttribute('aria-busy')], [['a'], null, 'true'], 'tried'); m.land('a'); await wait(500); is([m.querySelector('canvas').getAttribute('aria-busy'), m.querySelector('[role=status]').textContent], ['false', 'Loaded'], 'whole'); d.remove();
});
await test('long words are cut with an ellipsis and stay inside', async () => {
  const d = put('<hy-cells><button data-form="primary">Save every single change to the whole collection</button></hy-cells><hy-cells choice="one" label="x"><button>Everything that was ever collected here</button><button>None</button></hy-cells>', 'width:180px'); await wait(80);
  is([...d.querySelectorAll('hy-cells')].map((c) => c.offsetWidth <= 180 && c.cells.every((b) => b.getBoundingClientRect().right <= d.getBoundingClientRect().right + 0.5)), [true, true], 'inside'); d.remove();
});
await test('a label on a light can come later', async () => { const l = document.createElement('hy-light'); document.body.append(l); l.setAttribute('label', 'Here'); is([l.getAttribute('role'), l.getAttribute('aria-label')], ['img', 'Here'], 'said'); l.removeAttribute('label'); is(l.hasAttribute('role'), false, 'gone'); l.remove(); });
await test('a switch that has to be on holds the form back, shows it and says it', async () => {
  const d = put('<form><hy-switch name="terms" required>I agree</hy-switch><button>Go</button></form>'), fm = d.firstChild, w = d.querySelector('hy-switch'); let went = 0; fm.addEventListener('submit', (e) => { e.preventDefault(); went++; }); await wait();
  is([fm.checkValidity(), w.getAttribute('aria-required'), w.validity.valueMissing], [false, 'true', true], 'needed'); fm.reset(); d.querySelector('button').click(); await wait(); is([went, document.activeElement === w, w.dataset.glyph, document.getElementById(w.getAttribute('aria-describedby'))?.textContent], [0, true, 'alert', 'Needed'], 'held');
  w.click(); is([w.checkValidity(), w.hasAttribute('aria-invalid'), w.hasAttribute('aria-describedby')], [true, false, false], 'on'); d.querySelector('button').click(); is(went, 1, 'gone'); d.remove();
});
await test('a value set before the tiles, or before the page has the control, is kept', async () => {
  const fm = document.createElement('form'), c = document.createElement('hy-cells'); c.setAttribute('choice', 'one'); c.setAttribute('name', 'r'); for (const t of ['Day', 'Week']) { const b = document.createElement('button'); b.textContent = t; c.append(b); } c.value = 'Week'; fm.append(c); document.body.append(fm); await wait(); is([...new FormData(fm)], [['r', 'Week']], 'before');
  c.value = 'Year'; await wait(); is(c.value, '', 'not there'); const y = document.createElement('button'); y.textContent = 'Year'; c.append(y); await wait(); is(c.value, 'Year', 'arrived'); fm.remove();
  const d = put('<form><hy-cells choice="one" name="a" value="w"><button value="d">Day</button><button value="w">Week</button></hy-cells><hy-cells choice="any" name="b" value="x,z"><button>x</button><button>y</button><button>z</button></hy-cells></form>'); await wait(); is([...new FormData(d.firstChild)], [['a', 'w'], ['b', 'x'], ['b', 'z']], 'attribute'); d.querySelectorAll('button')[0].click(); d.firstChild.reset(); is(new FormData(d.firstChild).get('a'), 'w', 'reset'); d.remove();
});
await test('a field never holds a form back without a word', async () => {
  const d = put('<form><hy-capsule><input name="n"></hy-capsule><hy-capsule hint="Letters only"><input name="m" value="mira" pattern="[a-z]+"></hy-capsule><hy-capsule id="own"><input name="o" value="ab"></hy-capsule><button>Go</button></form>'), [a, b, c] = d.querySelectorAll('hy-capsule'), says = (x) => [x.dataset.glyph, x.querySelector('.hint').textContent, x.querySelector('input').getAttribute('aria-invalid')]; await wait();
  a.querySelector('input').setCustomValidity('Taken'); b.querySelector('input').setCustomValidity('That name is taken'); d.querySelector('button').click(); await wait(60); is([says(a), says(b)], [['alert', 'Taken', 'true'], ['alert', 'That name is taken', 'true']], 'the page’s own words');
  a.querySelector('input').setCustomValidity(''); b.querySelector('input').setCustomValidity(''); await wait(80); is([a.dataset.glyph, b.dataset.glyph], ['dot', 'check'], 'taken back');
  c.check = (v) => (v.length < 3 ? 'Three letters' : null); is(d.firstChild.checkValidity(), false, 'check holds the form'); c.value = 'abc'; is(d.firstChild.checkValidity(), true, 'and lets it go'); d.remove();
});
await test('a value put in by the page clears what was wrong', async () => { const d = put('<form><hy-capsule><input required></hy-capsule></form>'), c = d.querySelector('hy-capsule'); await wait(); c.report(); is(c.dataset.glyph, 'alert', 'wrong'); c.querySelector('input').value = 'Paris'; await wait(80); is([c.dataset.glyph, c.querySelector('input').getAttribute('aria-invalid')], ['dot', 'false'], 'right'); d.remove(); });
await test('a choice says that it is needed', async () => { const d = put('<form><hy-cells choice="any" name="q" required hint="Pick a day"><button>Mon</button></hy-cells></form>'), c = d.querySelector('hy-cells'); await wait(); d.firstChild.reportValidity(); await wait(); const h = c.querySelector('.hint'); is([h.textContent, c.getAttribute('aria-describedby') === h.id, c.hasAttribute('aria-invalid')], ['Pick a day', true, false], 'shown'); c.cells[0].click(); is([c.hasAttribute('data-needed'), c.getAttribute('aria-describedby').includes(h.id)], [false, false], 'cleared'); d.remove(); });
await test('a message never covers the arrows, and a long one goes under', async () => {
  const d = put('<hy-select required label="x" options="A"></hy-select><hy-capsule><input required></hy-capsule>', 'width:260px'), s = d.querySelector('hy-select'); await wait(); s.report(); await wait(400); const h = s.querySelector('.hint').getBoundingClientRect(), v = s.querySelector('.chev').getBoundingClientRect(); is(h.right <= v.left, true, h.right + ' then ' + v.left);
  const c = d.querySelector('hy-capsule'); c.querySelector('input').setCustomValidity('Please include an @ in the address, because mira is missing one of them'); c.report(); await wait(400); const t = c.querySelector('.hint').getBoundingClientRect(), b = c.getBoundingClientRect(); is([t.top >= b.bottom, t.right <= b.right + 1], [true, true], 'under'); d.remove();
});
await test('a plain button in a form sends it, a tile does not', async () => { const d = put('<form><hy-cells><button>Send</button></hy-cells><hy-cells choice="one" label="x"><button>A</button></hy-cells></form>'); let n = 0; d.firstChild.addEventListener('submit', (e) => { e.preventDefault(); n++; }); await wait(); d.querySelectorAll('button')[1].click(); is(n, 0, 'tile'); d.querySelectorAll('button')[0].click(); is(n, 1, 'button'); d.remove(); });
await test('work is said while it runs and when it ends, and the words come back after a remount', async () => {
  const d = put('<hy-cells><button>Sync</button></hy-cells>'), c = d.firstChild, b = c.querySelector('button'); await wait(); let end; const run = c.work(new Promise((r) => (end = r))); const st = () => c.querySelector('[role=status]').textContent; is(st(), '', 'the region is there first'); await wait(120); is(st(), 'Sync. Working', 'running'); c.remove(); end(); await run; d.append(c); await wait(300); is([st(), b.hasAttribute('data-split'), getComputedStyle(b).color !== 'rgba(0, 0, 0, 0)'], ['Sync. Done', false, true], 'back'); d.remove();
});
await test('a dark part of a light page is lit as dark', async () => {
  const was = document.documentElement.dataset.theme; Hyle.setMode('light', false); const d = put('<div data-theme="dark"><hy-cells><button data-form="primary">Go</button></hy-cells></div><hy-cells><button data-form="primary">Go</button></hy-cells>'); await wait();
  const stop = (p) => getComputedStyle(document.querySelector(getComputedStyle(p).fill.match(/#[a-z-]+/)[0] + ' stop:nth-child(3)')).stopColor, [a, b] = [...d.querySelectorAll('path')].map(stop); is(a !== b, true, a + ' and ' + b); Hyle.setMode(was, false); d.remove();
});
await test('new words reach what is already there', async () => { const d = put('<hy-select options="A"></hy-select><hy-theme></hy-theme>'), was = { ...Hyle.words }; await wait(); Object.assign(Hyle.words, { select: 'Choisir', dark: 'Sombre', light: 'Clair' }); await wait(); is([d.querySelector('.value').textContent, /Sombre|Clair/.test(d.querySelector('.w').textContent)], ['Choisir', true], 'said'); Object.assign(Hyle.words, was); await wait(); d.remove(); });
await test('a menu in a shadow root answers a real press', async () => { const d = put('<div></div>'), root = d.firstChild.attachShadow({ mode: 'open' }); root.innerHTML = '<hy-cells><button data-form="more" data-menu="Move,Copy">More</button></hy-cells>'; await wait(); let got = ''; root.addEventListener('hy-pick', (e) => (got = e.detail.value)); root.querySelector('button').click(); await wait(); const m = root.querySelectorAll('.hy-menu button')[1]; m.dispatchEvent(new PointerEvent('pointerdown', { bubbles: true, composed: true })); is(!!root.querySelector('.hy-menu'), true, 'still open'); m.click(); is(got, 'Copy', 'picked'); d.remove(); });
await test('a loader with nothing to load does nothing', () => { const d = put('<hy-mitosis></hy-mitosis>'); d.firstChild.start({}); d.remove(); });
await test('a new body for the page leaves every control lit', async () => {
  const f = document.createElement('iframe'); document.body.append(f); const w = f.contentWindow, doc = f.contentDocument, s = doc.createElement('script'); s.textContent = [...document.scripts].find((x) => x.textContent.startsWith('const Hyle')).textContent; doc.body.append(s); await wait();
  const lit = () => { const p = doc.querySelector('path.primary'), id = w.getComputedStyle(p).fill.match(/#[a-z-]+/)[0]; return !!doc.querySelector(id) && w.getComputedStyle(doc.querySelector('hy-cells')).display === 'inline-flex'; };
  const mark = '<hy-cells><button data-form="primary">Publish</button></hy-cells>'; doc.body.innerHTML = mark; await wait(); is(lit(), true, 'innerHTML'); const b = doc.createElement('body'); b.innerHTML = mark; doc.body.replaceWith(b); await wait(); is(lit(), true, 'replaceWith');
  doc.head.replaceChildren(); doc.body.innerHTML = mark; await wait(); is(lit(), true, 'and the head'); f.remove();
});
await test('a select keeps what a <select> keeps', async () => {
  const d = put('<form><hy-select name="n"><option value="7">Seven</option><option value="9">Nine</option></hy-select><hy-select name="g"><optgroup label="Metric"><option>cm</option></optgroup><optgroup label="Other" disabled><option>inch</option></optgroup></hy-select></form>'), [s, g] = d.querySelectorAll('hy-select'); await wait(); s.value = 9; is([s.value, new FormData(d.firstChild).get('n')], ['9', '9'], 'number');
  const o = document.createElement('option'); o.value = 'x'; o.textContent = 'Late'; o.setAttribute('selected', ''); s.append(o); await wait(); is(s.value, 'x', 'arrives selected'); s.value = 7; const p = document.createElement('option'); p.value = 'y'; p.textContent = 'Y'; s.append(p); await wait(); is(s.value, '7', 'kept'); s.value = null; is(s.value, '', 'null');
  g.value = 'cm'; is([g.value, g.querySelectorAll('[role=option]')[2].getAttribute('aria-disabled')], ['cm', 'true'], 'groups'); const c = document.createElement('hy-select'), q = document.createElement('option'); q.value = 'b'; q.textContent = 'B'; q.selected = true; c.append(document.createElement('option'), q); d.append(c); await wait(); is(c.value, 'b', 'property before it is put in'); d.remove();
  const e = put('<hy-cells choice="one"><button value="0">None</button><button value="1">One</button></hy-cells><hy-cells choice="any"><button>a</button><button>b</button></hy-cells>'), [x, y] = e.children; await wait(); x.value = 0; y.value = ['a', 'b']; is([x.value, y.values], ['0', ['a', 'b']], 'cells'); e.remove();
});
await test('names: the page’s own stay, and a label that changes is followed', async () => {
  const d = put('<hy-switch id="n1" aria-label="Wake me"></hy-switch><hy-select id="n2" aria-label="Land" options="A"></hy-select><label for="n3">Country</label><hy-select id="n3" options="A"></hy-select><label for="n4">Glow</label><hy-switch id="n4"></hy-switch>'), n = (q) => d.querySelector(q).getAttribute('aria-label'); await wait(); is([n('#n1'), n('#n2 .value'), n('#n3 .value'), n('#n4')], ['Wake me', 'Land', 'Country', 'Glow'], 'names');
  for (const [l, t] of [[0, 'Pays'], [1, 'Lueur']]) d.querySelectorAll('label')[l].textContent = t; await wait(); is([n('#n3 .value'), n('#n4')], ['Pays', 'Lueur'], 'followed'); d.remove();
});
await test('a space belongs to the word being typed', async () => { const d = put('<hy-select label="x" options="United Arab Emirates,United Kingdom,United States"></hy-select>'), s = d.firstChild, b = s.querySelector('.value'); await wait(); b.focus(); for (const k of 'united s') key(b, k); is(b.getAttribute('aria-expanded'), 'true', 'open'); await wait(720); key(b, 'Enter'); is(s.value, 'United States', 'found'); d.remove(); });
await test('a held key and a link do not flip a switch', async () => {
  const d = put('<hy-switch>I agree to the <a href="#x">terms</a></hy-switch>'), s = d.firstChild; await wait(); s.querySelector('a').addEventListener('click', (e) => e.preventDefault()); s.querySelector('a').click(); is(s.on, false, 'link'); let n = 0; s.addEventListener('change', () => n++); for (let i = 0; i < 5; i++) s.dispatchEvent(new KeyboardEvent('keydown', { key: ' ', repeat: i > 0, bubbles: true, cancelable: true })); is([s.on, s.checked, n], [true, true, 1], 'held'); d.remove();
});
await test('what is switched off while open closes and does nothing', async () => {
  const d = put('<hy-select label="x" options="A,B"></hy-select><hy-cells><button data-form="more" data-menu="Move,Delete">More</button></hy-cells>'), [s, c] = d.children; await wait(); let n = 0; d.addEventListener('hy-change', () => n++); d.addEventListener('hy-pick', () => n++);
  key(s.querySelector('.value'), 'Enter'); const row = s.querySelectorAll('[role=option]')[1]; s.disabled = true; row.click(); is([s.querySelector('.value').getAttribute('aria-expanded'), s.value, n], ['false', '', 0], 'select'); c.cells[0].click(); await wait(); const del = c.querySelectorAll('.hy-menu button')[1]; c.cells[0].disabled = true; del.click(); await wait(); is([n, c.querySelector('.hy-menu')], [0, null], 'menu'); d.remove();
});
await test('an error is taken away when it is over, and said again when it is back', async () => { const d = put('<form><hy-capsule><input required></hy-capsule></form>'), c = d.querySelector('hy-capsule'), h = c.querySelector('.hint'); await wait(); c.report(); is(h.textContent, 'Needed', 'said'); c.report(); is(h.textContent, '', 'cleared'); await wait(80); is(h.textContent, 'Needed', 'again'); c.value = 'x'; await wait(400); is(h.textContent, '', 'over'); d.remove(); });
await test('a check judges what the page writes in', async () => { const d = put('<form><hy-capsule><input value="abc"></hy-capsule></form>'), c = d.querySelector('hy-capsule'); await wait(); c.check = (v) => (v.length < 3 ? 'Three letters' : null); c.querySelector('input').value = 'ab'; is(d.firstChild.checkValidity(), false, 'held'); c.querySelector('input').value = 'abcd'; is(d.firstChild.checkValidity(), true, 'gone'); d.remove(); });
await test('a switch says what is wrong clear of its disc', async () => {
  const d = put('<hy-switch required>I agree</hy-switch><hy-switch required hint="This has to be on before anything can be sent to the people you chose">I agree to everything that is written in the terms of this place</hy-switch>', 'width:320px'); await wait(); for (const s of d.children) { s.reportValidity(); await wait(380); const h = s.querySelector('.hint').getBoundingClientRect(), o = s.querySelector('.hy-disc').getBoundingClientRect(); is(h.right <= o.left || h.top >= o.bottom, true, [h.right, o.left, h.top, o.bottom].join(' ')); is(d.scrollWidth <= 321, true, 'inside ' + d.scrollWidth); } d.remove();
});
await test('a listener on the form hears every control', async () => { const d = put('<form><hy-cells choice="one"><button>A</button></hy-cells><hy-switch>B</hy-switch><hy-select label="x" options="A"></hy-select></form>'), got = []; d.firstChild.addEventListener('change', (e) => got.push(e.target.localName)); await wait(); d.querySelector('button').click(); d.querySelector('hy-switch').click(); const b = d.querySelector('.value'); key(b, 'Enter'); key(b, 'ArrowDown'); key(b, 'Enter'); is(got, ['hy-cells', 'hy-switch', 'hy-select'], 'heard'); d.remove(); });
await test('two pieces of work end together', async () => { const d = put('<hy-cells><button>S</button></hy-cells>'), c = d.firstChild, b = c.querySelector('button'); await wait(); let one, two; const p = c.work(new Promise((r) => (one = r))), q = c.work(new Promise((r) => (two = r))); one(); await p; is(b.hasAttribute('aria-busy'), true, 'still'); two(); await q; is(b.hasAttribute('aria-busy'), false, 'done'); d.remove(); });
await test('what is taken off the page stops listening to it', async () => {
  let n = 0; const add = document.addEventListener, off = document.removeEventListener; document.addEventListener = function (...a) { n++; return add.apply(this, a); }; document.removeEventListener = function (...a) { n--; return off.apply(this, a); };
  try { for (const t of ['hy-cells', 'hy-capsule', 'hy-theme', 'hy-mitosis']) { const d = put('<' + t + '>' + (t === 'hy-cells' ? '<button>A</button>' : '<input>') + '</' + t + '>'); await wait(10); d.remove(); await wait(10); is(n, 0, t); } } finally { document.addEventListener = add; document.removeEventListener = off; }
});
await test('a label can be put round any control', async () => {
  const d = put('<form><label>Country <hy-select required><option value="in">India</option></hy-select></label><label>Range <hy-cells choice="one"><button>Day</button><button>Week</button></hy-cells></label><label>Mail <hy-switch required></hy-switch></label><label>Name <hy-capsule><input required></hy-capsule></label></form>'), f = d.firstChild, [s, c, w, n] = f.querySelectorAll('hy-select, hy-cells, hy-switch, hy-capsule'); await wait(80);
  const names = () => [s.querySelector('.value'), c, w, n.querySelector('input')].map((x) => x.getAttribute('aria-label')); is(names(), ['Country', 'Range', 'Mail', 'Name'], 'names');
  f.requestSubmit(); await wait(80); is([s.querySelector('.hy-cap').dataset.glyph, w.dataset.glyph, w.getAttribute('aria-invalid'), n.dataset.glyph], ['alert', 'alert', 'true', 'alert'], 'faults stay'); is(names(), ['Country', 'Range', 'Mail', 'Name'], 'names after');
  s.parentNode.firstChild.data = 'Pays '; await wait(); is(names()[0], 'Pays', 'follows'); w.click(); is(w.on, true, 'one press, one turn'); w.parentNode.firstChild.parentNode.click(); is(w.on, false, 'and from its words'); d.remove();
});
await test('a chosen tile that is off gives its place to the first that is not', async () => {
  const d = put('<form><hy-cells choice="one" name="t" required label="Time"><button aria-checked="true" disabled>9</button><button>10</button><button>11</button></hy-cells></form>'), c = d.querySelector('hy-cells'), at = () => c.cells.map((b) => b.tabIndex); await wait();
  is(at(), [-1, 0, -1], 'at first'); is(d.firstChild.reportValidity(), false, 'needed'); is(document.activeElement.textContent, '10', 'focus'); c.cells[2].click(); is(at(), [-1, -1, 0], 'chosen'); c.cells[2].disabled = true; await wait(); is(at(), [-1, 0, -1], 'sold out'); d.remove();
});
await test('markup that was copied or put back holds one of everything', async () => {
  const d = put('<form><hy-cells choice="one" required label="R"><button data-where="local">A</button><button data-form="dormant">B</button></hy-cells><hy-cells><button data-form="more" data-menu="X,Y">M</button></hy-cells><hy-select label="S" required options="A,B"></hy-select><hy-switch required>W</hy-switch><hy-capsule><input required></hy-capsule><hy-theme></hy-theme></form><hy-mitosis></hy-mitosis><hy-subsurface></hy-subsurface>'); await wait();
  const count = (r) => ['svg', '.hint', '.hy-cap', '.badge', '.hy-disc', 'hy-light', 'canvas', '.hy-heard', '[role=menu]', 'button'].map((q) => r.querySelectorAll(q).length), was = count(d); d.firstChild.requestSubmit(); d.querySelectorAll('hy-cells')[1].cells[0].click(); await wait();
  const copy = d.cloneNode(true), text = d.innerHTML; document.body.append(copy); await wait(); const again = put(text); await wait(); d.querySelectorAll('hy-cells')[1].cells[0].click(); await wait();
  for (const x of [copy, again]) { is(count(x).filter((_, i) => i !== 1), was.filter((_, i) => i !== 1), 'parts'); is([...x.querySelectorAll('[aria-describedby]')].map((e) => e.getAttribute('aria-describedby')), [], 'no old hints'); const c = x.querySelector('hy-cells'), b = c.cells[1]; b.removeAttribute('data-form'); c.setAttribute('label', 'New'); await wait(); is([b.hasAttribute('aria-disabled'), c.getAttribute('aria-label')], [false, 'New'], 'still Hyle’s'); }
  copy.remove(); again.remove(); d.remove();
});
await test('a menu opens under its own button in a group', async () => {
  const d = put('<hy-cells><button>Save it</button><button data-form="more" data-menu="Move,Copy">More</button><button data-form="more" data-menu="A,B">Else</button></hy-cells>'), c = d.firstChild; await wait(); const [, b, e] = c.cells; b.click(); await wait();
  const m = () => c.querySelector('.hy-menu').getBoundingClientRect(), near = (x) => Math.abs(m().left - x.getBoundingClientRect().left) < 2; is([near(b), c.hasAttribute('data-col')], [true, false], 'first'); e.click(); await wait(); is([near(e), b.getAttribute('aria-expanded'), e.getAttribute('aria-expanded'), c.querySelectorAll('.hy-menu').length], [true, 'false', 'true', 1], 'second'); e.disabled = true; await wait(); is(c.querySelector('.hy-menu'), null, 'shut with its own'); d.remove();
});
await test('what a choice needs is said inside its place', async () => {
  const d = put('<hy-cells choice="one" required hint="Pick the day that suits you and everyone who is coming along with you"><button>A</button><button>B</button></hy-cells><p>Next</p>', 'width:200px'), c = d.firstChild; await wait(); c.reportValidity(); await wait();
  const h = c.querySelector('.hint').getBoundingClientRect(), p = d.querySelector('p').getBoundingClientRect(); is([h.right <= d.getBoundingClientRect().right + 1, h.height > 30, h.bottom <= p.top + 1], [true, true, true], 'room'); d.remove();
});
await test('a message is fitted again when its field changes width', async () => {
  const d = put('<hy-capsule hint="Letters only, and at least three of them if you can"><input pattern="[a-z]+" value="9"></hy-capsule><hy-select required hint="Pick the country you live in most of the year" options="A" label="x"></hy-select>', 'width:900px'), c = d.firstChild, s = d.lastChild; await wait(); c.report(); s.report(); await wait(); is([c.hasAttribute('data-below'), s.querySelector('.hy-cap').hasAttribute('data-below')], [false, false], 'wide'); d.style.width = '260px'; await wait(80); is([c.hasAttribute('data-below'), s.querySelector('.hy-cap').hasAttribute('data-below')], [true, true], 'narrow'); d.remove();
});
await test('groups are named, the same letter goes round, and a list stays on the screen', async () => {
  const d = put('<hy-select label="Unit"><optgroup label="Metric"><option value="mt">tonne</option></optgroup><optgroup label="Imperial"><option value="it">tonne</option><option>ton</option></optgroup></hy-select>', 'position:fixed;top:4px;left:0;width:300px'), s = d.firstChild, b = s.querySelector('.value'); await wait();
  is([...s.querySelectorAll('[role=option]')].map((o) => o.textContent), ['Select', 'tonne, Metric', 'tonne, Imperial', 'ton, Imperial'], 'said'); for (const v of ['mt', 'it', 'ton', 'mt']) { key(b, 't'); key(b, 'Enter'); is(s.value, v, 'round'); }
  s.value = 'ton'; key(b, 'Enter'); await wait(400); const r = s.querySelector('.pop').getBoundingClientRect(); is(r.top >= 0, true, 'top ' + r.top); is(s.querySelector('.it[data-of]') !== null, true, 'shown'); key(b, 'Escape'); d.remove();
});
await test('a tile that says what its light says is not read twice', async () => { const d = put('<hy-cells><button data-form="open">Needs you</button><button data-form="open">Delete</button></hy-cells>'); await wait(); is([...d.querySelectorAll('hy-light')].map((l) => l.getAttribute('aria-label')), [null, 'Needs you'], 'said'); d.remove(); });
await test('a tile written as chosen either way can be switched off, and choice can change', async () => {
  const d = put('<form><hy-cells choice="any" name="a"><button value="x" aria-checked="true">X</button><button value="y" aria-pressed="true">Y</button><button value="z">Z</button></hy-cells></form>'), c = d.querySelector('hy-cells'), sent = () => new FormData(d.firstChild).getAll('a'); await wait();
  is(sent(), ['x', 'y'], 'at first'); c.cells[0].click(); is([sent(), c.values], [['y'], ['y']], 'off'); c.values = ['z']; is(sent(), ['z'], 'set'); c.cells[0].setAttribute('aria-checked', 'true'); await wait(); is(sent(), ['x', 'z'], 'from outside');
  c.setAttribute('choice', 'one'); await wait(); is([sent(), c.cells.map((b) => b.getAttribute('role') + b.hasAttribute('aria-pressed'))], [['x'], ['radiofalse', 'radiofalse', 'radiofalse']], 'one'); c.removeAttribute('choice'); await wait(); is([sent(), c.cells.map((b) => [b.getAttribute('role'), b.hasAttribute('aria-checked'), b.tabIndex])], [[], [[null, false, 0], [null, false, 0], [null, false, 0]]], 'none'); d.remove();
});
await test('a long switch label is read whole', async () => { const d = put('<div style="display:grid"><hy-switch on>Send me an email when a new version is out and ready to be used</hy-switch></div><hy-switch>Short</hy-switch>', 'width:300px'), [a, b] = d.querySelectorAll('hy-switch'); await wait(); is([d.scrollWidth <= 300, a.offsetHeight > b.offsetHeight, b.offsetHeight, a.scrollHeight <= a.offsetHeight], [true, true, 52, true], 'lines'); d.remove(); });
await test('a part that wears a theme keeps its own ground', async () => {
  const root = document.documentElement, was = root.dataset.theme, d = put('<div data-theme="dark"><p>a</p><section>b</section></div><div data-theme="light"><section>c</section></div>'), at = (e) => getComputedStyle(e).getPropertyValue('--hy-ground').trim(), dark = d.firstChild, light = d.lastChild;
  try { for (const th of ['light', 'dark']) { root.dataset.theme = th; const own = [at(dark), at(light)]; for (const e of [dark, dark.lastChild, light.firstChild]) Hyle.wearTheme(Hyle.HYLE, e); is([at(dark), at(dark.firstChild), at(dark.lastChild), at(light.firstChild)], [own[0], own[0], own[0], own[1]], th); for (const e of [dark, dark.lastChild, light.firstChild]) Hyle.wearTheme(null, e); } } finally { root.dataset.theme = was; } d.remove();
});
await test('a message that takes the place of another is shown', async () => { const d = put('<hy-capsule><input value="a"></hy-capsule>'), c = d.firstChild, i = c.querySelector('input'); await wait(); i.setCustomValidity('Taken'); is(c.querySelector('.hint').textContent, 'Taken', 'one'); i.setCustomValidity('Too short'); is(c.querySelector('.hint').textContent, 'Too short', 'two'); i.setCustomValidity(''); is(i.getAttribute('aria-invalid'), 'false', 'none'); d.remove(); });
await test('work outlives its button, a menu opens by arrow and letter, and a value comes back on reset', async () => {
  const d = put('<form><hy-cells><button>S</button></hy-cells><hy-cells><button data-form="more" data-menu="Move,Copy,Remove">M</button></hy-cells><hy-cells choice="one" value="b"></hy-cells></form>'), [w, m, c] = d.querySelectorAll('hy-cells'); await wait(); let done; const job = w.work(new Promise((r) => (done = r))); w.cells[0].remove(); done(7); is(await job, 7, 'work');
  key(m.cells[0], 'ArrowDown'); is(document.activeElement.textContent, 'Move', 'down'); key(document.activeElement, 'r'); is(document.activeElement.textContent, 'Remove', 'letter'); key(document.activeElement, 'Escape'); key(m.cells[0], 'ArrowUp'); is(document.activeElement.textContent, 'Remove', 'up'); key(document.activeElement, 'Escape');
  c.innerHTML = '<button value="a">A</button><button value="b">B</button>'; await wait(); is(c.value, 'b', 'early'); c.cells[0].click(); d.firstChild.reset(); await wait(); is(c.value, 'b', 'reset'); d.remove();
});
await test('a violet button shows where the keyboard is', async () => { const d = put('<hy-cells><button data-form="primary">Go</button></hy-cells><hy-cells><button data-form="primary" data-act="send">Go</button></hy-cells>'); await wait(); for (const c of d.children) { c.cells[0].focus({ focusVisible: true }); await wait(); is(c.querySelectorAll('path.gap').length, 2, 'ring'); } d.remove(); });
await test('every documented attribute can be set as a property, before and after, the way React and Vue do', async () => {
  const all = { 'hy-cells': { choice: 'one', name: 'n', required: true, disabled: true, label: 'L', hint: 'Pick', shape: 'square', size: 'large', fill: true, mute: true, organism: 'x' }, 'hy-capsule': { hint: 'H', needed: 'N' }, 'hy-select': { options: 'A,B', name: 'n', required: true, disabled: true, label: 'L', placeholder: 'P', hint: 'H' }, 'hy-switch': { on: true, loss: true, name: 'n', value: 'v', required: true, disabled: true, label: 'L', hint: 'H' }, 'hy-light': { kind: 'cloud', label: 'L', live: true }, 'hy-mitosis': { label: 'L' }, 'hy-subsurface': { on: true, kind: 'cloud', amount: '0.5' } };
  for (const [tag, props] of Object.entries(all)) for (const [k, v] of Object.entries(props)) for (const late of [false, true]) {
    const e = document.createElement(tag); if (tag === 'hy-cells') e.innerHTML = '<button>A</button><button>B</button>'; if (tag === 'hy-capsule') e.innerHTML = '<input required>';
    if (late) { document.body.append(e); await wait(0); } if (!(k in e)) throw new Error(tag + ' has no ' + k); e[k] = v; if (!late) document.body.append(e); await wait(0);
    is([e.getAttribute(k), e[k]], [v === true ? '' : v, v], tag + ' ' + k); e[k] = null; is(e.hasAttribute(k), false, tag + ' ' + k + ' off'); e.remove();
  }
  const f = document.createElement('form'), c = document.createElement('hy-cells'), t = document.createElement('hy-capsule'); c.innerHTML = '<button>A</button><button>B</button>'; Object.assign(c, { choice: 'one', required: true, hint: 'Pick one' }); t.innerHTML = '<input pattern="[a-z]+" value="9">'; t.hint = 'Letters only'; f.append(c, t); document.body.append(f); await wait(); f.reportValidity(); await wait(); is([c.querySelector('.hint').textContent, t.querySelector('.hint').textContent], ['Pick one', 'Letters only'], 'said'); f.remove();
});
await test('a field and a select have a width wherever they stand', async () => {
  for (const css of ['display:flex', 'display:grid;justify-items:start', 'display:inline-flex', 'display:table-cell', 'float:left', 'width:120px']) { const d = put('<hy-capsule><input></hy-capsule><hy-select options="A"></hy-select><button>Go</button>', css); await wait(0); for (const e of [d.children[0], d.children[1]]) if (e.offsetWidth < 100 || e.offsetWidth > (css === 'width:120px' ? 120 : 1e4)) throw new Error(css + ' ' + e.localName + ' ' + e.offsetWidth); d.remove(); }
});
await test('nothing is asked of a field that is off or only to be read', async () => {
  const d = put('<fieldset disabled><hy-capsule><input pattern="[a-z]+" value="9"></hy-capsule><hy-capsule><input required></hy-capsule></fieldset><hy-capsule><input pattern="[a-z]+" value="9" readonly></hy-capsule>'), all = [...d.querySelectorAll('hy-capsule')]; await wait(60);
  is(all.map((c) => [c.report(), c.dataset.glyph, c.querySelector('input').getAttribute('aria-invalid')]), [[true, 'off', 'false'], [true, 'off', 'false'], [true, 'dot', 'false']], 'quiet'); d.firstChild.disabled = false; await wait(80); is(all[0].dataset.glyph, 'alert', 'on again'); d.firstChild.disabled = true; await wait(80); is(all[0].dataset.glyph, 'off', 'off again'); d.remove();
});
await test('an option that is off is shown and not sent, one that is hidden is not shown, and an open list keeps its place', async () => {
  const d = put('<form><hy-select name="c" required label="C"><option disabled selected>Choose a country</option><option>India</option><option hidden>Atlantis</option><option label="Sri Lanka">lk</option></hy-select></form>'), f = d.firstChild, s = f.firstChild, b = s.querySelector('.value'); await wait();
  is([b.textContent, [...new FormData(f)], f.checkValidity()], ['Choose a country', [], false], 'waiting'); is([...s.querySelectorAll('[role=option]')].map((o) => o.textContent), ['Select', 'Choose a country', 'India', 'Sri Lanka'], 'list');
  key(b, 'Enter'); key(b, 'End'); s.setAttribute('label', 'Land'); await wait(); key(b, 'Enter'); is([...new FormData(f)], [['c', 'lk']], 'kept its place'); d.remove();
});
await test('Tab passes over a choice that is off, and what arrives chosen comes back on reset', async () => {
  const d = put('<form><hy-cells choice="any" disabled><button>A</button><button tabindex="0">B</button></hy-cells><hy-cells choice="one"></hy-cells></form>'), [a, b] = d.querySelectorAll('hy-cells'); await wait(); is(a.cells.map((x) => x.tabIndex), [-1, -1], 'off'); a.disabled = false; is(a.cells.map((x) => x.getAttribute('tabindex')), [null, '0'], 'on');
  b.innerHTML = '<button>X</button><button aria-checked="true">Y</button>'; await wait(); b.cells[0].click(); d.firstChild.reset(); await wait(); is(b.value, 'Y', 'reset'); d.remove();
});
await test('asking whether a form is ready shows nothing and moves nobody', async () => {
  const d = put('<form><hy-capsule><input id="q1" required></hy-capsule><hy-capsule><input id="q2" required></hy-capsule><hy-select required options="A" label="x"></hy-select><hy-cells choice="one" required><button>A</button></hy-cells><hy-switch required>S</hy-switch></form>'), f = d.firstChild, two = d.querySelector('#q2'); await wait();
  two.focus(); two.value = 'M'; two.dispatchEvent(new Event('input', { bubbles: true })); is(f.checkValidity(), false, 'not ready'); for (const s of 'hy-select,hy-cells,hy-switch,#q1'.split(',')) is(d.querySelector(s).checkValidity(), false, s); await wait();
  is([document.activeElement.id, d.querySelectorAll('[aria-invalid=true]').length, d.querySelectorAll('[data-glyph=alert],[data-needed]').length], ['q2', 0, 0], 'quiet'); f.reportValidity(); await wait(); is([document.activeElement.id, d.querySelectorAll('[aria-invalid=true]').length], ['q1', 4], 'loud'); d.remove();
});
await test('a stretched group answers over all of its width, and a full one stands up when it must', async () => {
  for (const css of ['display:flex;flex-direction:column;width:420px', 'display:grid;width:420px']) { const d = put('<hy-cells><button data-form="primary">Publish</button></hy-cells><hy-cells choice="one"><button>Day</button><button aria-checked="true">Week</button></hy-cells>', css); await wait(); for (const c of d.children) is(Math.round(c.cells.reduce((w, b) => w + b.offsetWidth, 0)), 420, css); d.remove(); }
  const d = put('<hy-cells fill choice="one"><button>Overview</button><button>Settings</button><button>Members</button><button>Billing</button><button>Security</button></hy-cells><hy-cells fill><button>A</button><button>B</button></hy-cells>', 'width:272px'), [a, b] = d.children; await wait(80); is([a.hasAttribute('data-col'), a.cells.every((x) => x.scrollWidth <= x.clientWidth), b.hasAttribute('data-col'), b.cells.map((x) => x.offsetWidth)], [true, true, false, [136, 136]], 'fill'); d.remove();
});
await test('a list near the foot of the screen moves up, and a press still lands on what is seen', async () => {
  const d = put('<hy-select label="x" options="One,Two,Three,Four"></hy-select>', 'position:fixed;left:0;bottom:4px;width:300px'), s = d.firstChild; await wait(); key(s.querySelector('.value'), 'Enter'); await wait(500); const r = s.querySelector('.pop').getBoundingClientRect(), rows = [...s.querySelectorAll('.it')].filter((x) => x.style.display !== 'none').map((x) => [x.textContent, x.getBoundingClientRect()]).filter(([, q]) => q.top >= r.top - 2 && q.bottom <= innerHeight);
  is(rows.map((x) => x[0]), ['Select', 'One', 'Two', 'Three', 'Four'], 'seen'); const q = rows[2][1], y = q.top + q.height / 2, pop = s.querySelector('.pop'); pop.setPointerCapture = () => {}; for (const t of ['pointerdown', 'pointerup']) pop.dispatchEvent(new PointerEvent(t, { clientX: 50, clientY: y, bubbles: true, pointerId: 1 })); is(s.value, 'Two', 'pressed'); await wait(400); is(s.querySelector('.badge').style.transform, '', 'back'); d.remove();
});
await test('an empty value can be a choice of its own, and an icon is known by its name', async () => {
  const d = put('<hy-cells choice="one"><button value="">All</button><button value="d">Day</button></hy-cells><hy-cells choice="any"><button aria-label="Bold"><svg></svg></button><button aria-label="Italic"><svg></svg></button></hy-cells>'), [a, b] = d.children; await wait(); const on = () => a.cells.map((x) => x.getAttribute('aria-checked')).join(); a.value = ''; is(on(), 'true,false', 'all'); a.value = 'd'; is(on(), 'false,true', 'day'); a.value = null; is(on(), 'false,false', 'none'); a.cells[0].click(); a.value = a.value; await wait(); is(on(), 'true,false', 'held');
  b.values = ['Bold']; is(b.values, ['Bold'], 'icon'); d.remove();
});
await test('the drawing follows a change of reading direction, a menu follows its button, and two labels cannot chase each other', async () => {
  const d = put('<hy-cells choice="one"><button aria-checked="true">First of them</button><button>B</button></hy-cells><hy-cells><button data-form="more" data-menu="A,B">M</button></hy-cells><label for="lb">One <hy-select id="la" options="A"></hy-select></label><label for="la">Two <hy-select id="lb" options="B"></hy-select></label>'), [c, m] = d.children; await wait(80); const turned = () => c.querySelector('svg').innerHTML.includes('matrix(-1'); is(turned(), false, 'before'); d.dir = 'rtl'; await wait(80); is(turned(), true, 'after'); d.dir = ''; 
  m.cells[0].click(); await wait(); m.cells[0].dataset.menu = 'C'; await wait(); is([m.querySelector('.hy-menu'), document.activeElement === m.cells[0]], [null, true], 'menu'); is([d.querySelector('#la .value').getAttribute('aria-label'), d.querySelector('#lb .value').getAttribute('aria-label')], ['Two', 'One'], 'labels'); d.remove();
});
await test('a choice waits for its tiles when they are loaded again', async () => {
  const d = put('<form><hy-cells choice="one" name="o" value="b"></hy-cells><hy-cells choice="any" name="a"></hy-cells></form>'), [o, a] = d.querySelectorAll('hy-cells'), sent = () => [...new FormData(d.firstChild)].map((x) => x.join('=')).join('&'), fill = (c, extra = '') => { c.innerHTML = 'abc'.split('').map((x) => '<button value="' + x + '"' + extra + '>' + x + '</button>').join(''); };
  fill(o); fill(a); await wait(); a.cells[0].click(); a.cells[2].click(); is(sent(), 'o=b&a=a&a=c', 'first'); fill(o); fill(a); await wait(); is(sent(), 'o=b&a=a&a=c', 'replaced'); o.innerHTML = a.innerHTML = ''; await wait(); fill(o); fill(a); await wait(); is(sent(), 'o=b&a=a&a=c', 'emptied and filled');
  o.append(o.cells[1]); await wait(); is(o.value, 'b', 'moved'); fill(a, ' aria-pressed="false"'); fill(o, ' aria-checked="false"'); await wait(); is(sent(), '', 'new tiles know better'); d.remove();
});
await test('a loader put back in the page goes on', async () => {
  const d = put('<hy-mitosis></hy-mitosis>', 'position:relative;width:200px;height:100px'), m = d.firstChild; await wait(); let whole = 0; m.addEventListener('hy-whole', () => whole++); m.start({ a: { x: 0, y: 0, w: 200, h: 100 } }, { quiet: true }); await wait(60); m.remove(); m.land('a'); await wait(60); d.append(m); await wait(500); is([whole, m.querySelector('canvas').getAttribute('aria-busy')], [1, 'false'], 'whole'); d.remove();
});
await test('a long name takes more lines, and all of it can be read and pressed', async () => {
  const t = 'Zahlungsinformationen speichern und weiter zur Kasse', d = put('<hy-cells><button data-act="send">' + t + '</button></hy-cells><hy-cells choice="one"><button aria-checked="true">Everyone in the organisation, including guests</button><button>Me</button></hy-cells><hy-cells><button data-act="delete">Plain</button></hy-cells>', 'width:260px'), [a, b, c] = d.children; await wait(80);
  for (const x of [a.cells[0], ...b.cells]) is([x.scrollWidth <= x.clientWidth + 1, x.scrollHeight <= x.clientHeight + 1], [true, true], x.textContent.slice(0, 12)); is([a.cells[0].offsetHeight > 48, b.hasAttribute('data-col'), b.cells[1].offsetHeight, c.querySelectorAll('path.body').length], [true, true, 48, 1], 'sizes'); d.remove();
});
await test('a check may write in the field, and an open list shuts when focus leaves it', async () => {
  const d = put('<hy-capsule><input></hy-capsule><hy-select label="x" options="A,B"></hy-select><input id="else">'), c = d.firstChild, i = c.querySelector('input'); await wait(); let n = 0; c.check = (v) => { n++; i.value = v.toUpperCase(); return v.length < 2 ? 'Two' : null; }; i.value = 'ab'; is([i.value, n < 5], ['AB', true], 'check'); const b = d.querySelector('.value'); b.click(); is(b.getAttribute('aria-expanded'), 'true', 'open'); d.querySelector('#else').focus(); is(b.getAttribute('aria-expanded'), 'false', 'shut'); d.remove();
});
await test('an empty hint is no hint: what is needed is still enforced and still said', async () => {
  const d = put('<form><hy-cells choice="one" name="c" required hint=""><button>Free</button><button>Paid</button></hy-cells><hy-cells choice="any" name="m" required hint=""><button>A</button><button>B</button></hy-cells><hy-select name="s" label="" required hint="" options="A,B"></hy-select><hy-switch name="w" required hint="">Agree</hy-switch><hy-capsule hint="" needed=""><input type="email" name="e" required></hy-capsule></form>'), f = d.firstChild, [c, m, s, w, e] = f.children; await wait(80);
  is(f.checkValidity(), false, 'held back'); f.requestSubmit(); await wait(80); for (const x of [c, m, s, w]) is(!!x.validationMessage && !!x.querySelector('.hint').textContent, true, x.localName); is([e.dataset.glyph, !!e.querySelector('.hint').textContent], ['alert', true], 'empty field'); e.value = 'foo'; e.report(); await wait(80); is([e.dataset.glyph, !!e.querySelector('.hint').textContent], ['alert', true], 'a wrong field'); c.hint = ''; c.values = []; c.cells[1].click(); is(new FormData(f).get('c'), 'Paid', 'it answers'); d.remove();
});
await test('a control that was refused says so through changes round it, until it has an answer or is reset', async () => {
  const d = put('<form><fieldset><hy-select name="s" label="S" required options="A,B"></hy-select><hy-switch name="w" required>Agree</hy-switch></fieldset></form>'), f = d.firstChild, [s, w] = d.querySelectorAll('hy-select, hy-switch'), b = s.querySelector('.value'), bad = () => [b.getAttribute('aria-invalid'), w.getAttribute('aria-invalid')]; await wait(80); f.requestSubmit(); is(bad(), ['true', 'true'], 'refused');
  s.label = 'T'; w.hint = 'Please'; s.setAttribute('options', 'A,B,C'); await wait(); is([...bad(), w.querySelector('.hint').textContent], ['true', 'true', 'Please'], 'changed'); f.firstChild.disabled = true; await wait(); is(bad(), [null, null], 'off'); f.firstChild.disabled = false; await wait(); is(bad(), ['true', 'true'], 'on again');
  b.click(); b.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true })); await wait(); is(bad()[0], 'true', 'opened and left'); f.reset(); await wait(); is(bad(), [null, null], 'reset'); f.requestSubmit(); s.value = 'A'; w.on = true; await wait(); is(bad(), [null, null], 'answered'); d.remove();
});
await test('in a group, the button that was pressed is the one that works and the one that fails', async () => {
  const d = put('<hy-cells><button>Cancel</button><button data-form="primary">Publish</button><button>Later</button></hy-cells>'), g = d.firstChild, [x, y, z] = g.cells; await wait(80); let no, other = 0; y.onclick = () => g.work(new Promise((_, r) => { no = r; })).catch(() => {}); x.onclick = () => other++;
  y.click(); await wait(400); is([x.hasAttribute('aria-busy'), y.getAttribute('aria-busy'), g.querySelectorAll('.bead').length, g.querySelectorAll('path.tile').length], [false, 'true', 2, 4], 'working'); x.click(); is(other, 1, 'the others still answer'); no(new Error('x')); await wait(400); is([g.querySelector('[role=status]').textContent, !!x.querySelector('hy-light'), !!y.querySelector('hy-light'), g.querySelectorAll('.bead').length], ['Publish. ' + Hyle.words.dead, false, true, 0], 'failed');
  let yes; g.work(new Promise((r) => { yes = r; }), z); await wait(); is([z.getAttribute('aria-busy'), y.querySelector('hy-light')], ['true', null], 'named'); yes(); await wait(300); d.remove();
});
await test('the main button of a group stays violet when the group stands up', async () => { const d = put('<hy-cells><button>Cancel</button><button data-form="primary">Publish</button><button>Later</button></hy-cells>', 'width:120px'), g = d.firstChild; await wait(80); is([g.hasAttribute('data-col'), /lit-col/.test(getComputedStyle(g.querySelector('path.primary')).fill)], [true, true], 'fill'); d.remove(); });
await test('a group that needs an answer says so, and a name on one button has something to stand on', async () => {
  const d = put('<hy-cells choice="any" required label="Days"><button>Mon</button><button>Tue</button></hy-cells><hy-cells label="Save it"><button>Save</button></hy-cells>'), [a, b] = d.children; await wait(80); const says = () => (a.getAttribute('aria-describedby') ?? '').split(' ').map((i) => document.getElementById(i)?.textContent).join('|'); is([says(), b.getAttribute('role')], [Hyle.words.needed, 'group'], 'first'); a.reportValidity(); is(says(), Hyle.words.needed, 'once, as a fault'); a.cells[0].click(); is(says(), Hyle.words.needed, 'back'); a.required = false; await wait(); is(says(), '', 'gone'); d.remove();
});
await test('a menu shuts when another button beside it is used, and over the page nothing cuts it off', async () => {
  const d = put('<dialog style="padding:12px"><p>Row</p><hy-select label="L" options="A,B,C,D"></hy-select><hy-cells><button>Back</button><button data-form="more" data-menu="Move,Copy,Remove,Share">More</button></hy-cells></dialog><div style="height:90px;overflow:auto"><div style="height:40px"></div><hy-cells><button data-form="more" data-menu="Move,Copy">More</button></hy-cells><div style="height:300px"></div></div>'), dlg = d.firstChild, [s, g] = dlg.querySelectorAll('hy-select, hy-cells'), [back, more] = g.cells, clear = (e) => { const r = e.getBoundingClientRect(), t = document.elementFromPoint(r.left + r.width / 2, r.top + r.height / 2); return !!t && (e.contains(t) || t.contains(e)); }; dlg.showModal(); await wait(80);
  more.click(); await wait(400); is(g.querySelectorAll('.hy-menu button').length && [...g.querySelectorAll('.hy-menu button')].every(clear), true, 'all seen'); back.dispatchEvent(new PointerEvent('pointerdown', { bubbles: true, composed: true })); is([!!g.querySelector('.hy-menu'), more.getAttribute('aria-expanded')], [false, 'false'], 'pressed'); more.click(); await wait(60); back.focus(); is(!!g.querySelector('.hy-menu'), false, 'focus moved');
  const b = s.querySelector('.value'), at = JSON.stringify(s.getBoundingClientRect()); b.focus(); b.click(); await wait(400); is([JSON.stringify(s.getBoundingClientRect()) === at, s.querySelector('.pop').getBoundingClientRect().bottom > dlg.getBoundingClientRect().bottom, [...s.querySelectorAll('.it')].filter((x) => x.style.display !== 'none').every(clear), document.activeElement === b], [true, true, true, true], 'the list'); b.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true })); await wait(400); is([JSON.stringify(s.getBoundingClientRect()) === at, s.hasAttribute('style'), s.firstElementChild.hasAttribute('popover'), document.activeElement === b], [true, false, false, true], 'and back'); dlg.close();
  const box = d.lastChild, c = box.querySelector('hy-cells'); c.cells[0].click(); await wait(400); const m = c.querySelector('.hy-menu'), y = m.getBoundingClientRect().top; is([...m.querySelectorAll('button')].every(clear), true, 'in a box that scrolls'); box.scrollTop = 20; await wait(80); is(Math.round(y - m.getBoundingClientRect().top), 20, 'it follows'); box.scrollTop = 200; await wait(80); is(!!c.querySelector('.hy-menu'), false, 'and goes with its button'); d.remove();
});
await test('a part between two grounds can wear a theme', async () => { const d = put('<div data-theme="dark"><div data-theme="light"><div data-theme="dark"><p id="deep"><hy-cells><button>x</button></hy-cells></p></div></div></div>'), p = d.querySelector('#deep'), now = () => getComputedStyle(d.querySelector('hy-cells')).getPropertyValue('--hy-accent').trim(); await wait(); const was = now(); Hyle.wearTheme({ name: 'T', species: 'paper', accent: '#c07a2c' }, p); is(now() !== was, true, now()); Hyle.wearTheme(null, p); d.remove(); });
await test('one button on its own can be chosen, and its name can be read', async () => {
  const d = put('<hy-cells choice="any"><button aria-pressed="true">Mute</button></hy-cells><hy-cells choice="one"><button aria-checked="true">Day</button></hy-cells><hy-cells choice="any"><button data-act="keep" aria-pressed="true">Keep</button></hy-cells><hy-cells choice="any"><button>Mute</button></hy-cells>'); await wait(80);
  is([...d.children].map((c) => /hy-on/.test(getComputedStyle(c.querySelector('path.body')).fill)), [true, true, true, false], 'filled'); d.remove();
});
await test('a cell of several lines keeps its deep foot under the words', async () => { const d = put('<hy-cells><button data-form="primary">one two three four five six seven eight nine ten</button></hy-cells><hy-cells><button data-form="primary">one</button></hy-cells>', 'width:150px'); await wait(80); is([...d.children].map((c) => /lit-tall/.test(getComputedStyle(c.querySelector('path.body')).fill)), [true, false], 'fill'); d.remove(); });
await test('a list and a field keep working when everything in them is replaced', async () => {
  const d = put('<form><hy-select name="s" label="S" required><option value="a">A</option></hy-select><hy-capsule><input required></hy-capsule></form>'), f = d.firstChild, [s, c] = f.children; await wait(); s.innerHTML = '<option value="">Choose</option><option value="1">Pune</option><option value="2">Goa</option>'; c.innerHTML = '<input name="t" required>'; await wait(60);
  is([s.offsetHeight > 40, s.querySelectorAll('[role=combobox]').length, s.querySelectorAll('[role=option]').length], [true, 1, 3], 'there'); f.requestSubmit(); await wait(60); is([s.querySelector('.hint').textContent, c.querySelector('.hint').textContent, c.dataset.glyph], [Hyle.words.needed, Hyle.words.needed, 'alert'], 'and says why'); s.value = '2'; is(new FormData(f).get('s'), '2', 'sent');
  s.querySelector('.value').click(); await wait(60); s.replaceChildren(new Option('Agra', '3')); await wait(400); is([s.querySelector('.value').getAttribute('aria-expanded'), s.querySelectorAll('.hy-cap').length, s.offsetHeight > 40], ['false', 1, true], 'open while replaced'); d.remove();
});
await test('a value a framework gives is what a reset goes back to, and it is told', async () => {
  const d = put('<form></form>'), f = d.firstChild, said = [], make = (n, o, html) => { const e = document.createElement(n); Object.assign(e, o); e.innerHTML = html; e.addEventListener('hy-change', (x) => said.push(e.name + ':' + (x.detail.on ?? '') + ':' + x.detail.value)); f.append(e); return e; };
  const p = make('hy-cells', { choice: 'one', name: 'p', value: 'pro' }, '<button value="free">F</button><button value="pro">P</button>'), a = make('hy-cells', { choice: 'any', name: 'a', values: ['1', '3'] }, '<button value="1">1</button><button value="2">2</button><button value="3">3</button>'), s = make('hy-select', { name: 's', value: 'np' }, '<option value="in">India</option><option value="np">Nepal</option>'), w = make('hy-switch', { name: 'w', on: true }, 'W'); await wait(80); const sent = () => [...new FormData(f)].map((x) => x.join('=')).join('&'), all = 'p=pro&a=1&a=3&s=np&w=on'; is(sent(), all, 'first'); f.reset(); await wait(); is([sent(), said.length], [all, 0], 'a reset changes nothing');
  p.cells[0].click(); p.value = 'free'; a.cells[1].click(); a.values = ['1', '2', '3']; w.click(); w.on = false; said.length = 0; f.reset(); await wait(); is([sent(), said.join()], [all, 'p:true:pro,a:false:2,w:true:on'], 'back, and told'); p.value = 'free'; f.reset(); await wait(); is(p.value, 'free', 'a new value from the app'); d.remove();
  const e = put('<form><hy-cells choice="one" name="q"><button>A</button><button>B</button></hy-cells></form>'), q = e.querySelector('hy-cells'); await wait(); q.value = 'B'; e.firstChild.reset(); is(q.value, '', 'as the browser does for one the page sets later'); e.remove();
});
await test('a light the page puts in a button stays its own, and an empty menu does not open', async () => {
  const d = put('<hy-cells><button><hy-light kind="cloud"></hy-light><span>Sync</span></button></hy-cells><hy-cells><button data-form="more" data-menu="A,,b=,c=C">M</button></hy-cells><hy-cells><button data-form="more">M</button></hy-cells>'), [a, b, c] = d.children, l = a.querySelector('hy-light'); await wait(60); is(l.isConnected, true, 'kept'); a.cells[0].dataset.where = 'local'; await wait(); is(a.querySelectorAll('hy-light').length, 2, 'beside ours'); delete a.cells[0].dataset.where; await wait(); is([a.querySelectorAll('hy-light').length, l.isConnected], [1, true], 'ours goes'); b.cells[0].click(); is([...b.querySelectorAll('.hy-menu button')].map((x) => x.textContent), ['A', 'C'], 'no blanks'); c.cells[0].click(); is(!!c.querySelector('.hy-menu'), false, 'nothing to open'); d.remove();
});
await test('the question fits a phone without help from the page', async () => { const answer = Hyle.confirmSheet('Do you really want to let it go?', 'Endgültig löschen und alle Kopien entfernen', 'Nein, bitte alles so behalten wie es ist'), g = document.querySelector('dialog.hy-sheet'); await wait(320); const r = g.getBoundingClientRect(); is([r.left >= 0, r.right <= innerWidth, r.top >= 0, r.bottom <= innerHeight + 1], [true, true, true, true], [r.left, r.right, r.top, r.bottom, innerWidth, innerHeight].join(' ')); for (const x of g.querySelectorAll('button')) is([x.scrollHeight <= x.clientHeight + 1, x.getBoundingClientRect().right <= innerWidth], [true, true], x.textContent); g.close(); is(await answer, false, 'closed'); });
await test('a loader can start before it is in the page, and in a part that is not shown', async () => {
  const m = document.createElement('hy-mitosis'), at = { a: { x: 0, y: 0, w: 200, h: 100 } }; m.start(at, { quiet: true }); const d = put('', 'position:relative;width:200px;height:100px;display:none'); d.append(m); await wait(); is(m.querySelector('canvas').getAttribute('aria-busy'), 'true', 'begun'); d.style.display = ''; await wait(400); is([m.querySelector('canvas').width > 0, m.frames > 1], [true, true], 'drawn'); m.land('a'); await wait(500); is(m.querySelector('canvas').getAttribute('aria-busy'), 'false', 'whole'); d.remove();
});
await test('a menu taller than the screen fits in it', async () => { const d = put('<hy-cells><button data-form="more" data-menu="' + Array.from({ length: 22 }, (_, i) => 'Entry number ' + i).join() + '">M</button></hy-cells>', 'position:fixed;top:4px;left:4px'), c = d.firstChild; await wait(); c.cells[0].click(); await wait(80); const r = c.querySelector('.hy-menu').getBoundingClientRect(); is([r.top >= 0, r.bottom <= innerHeight], [true, true], [r.top, r.bottom, innerHeight].join(' ')); d.remove(); });
await test('a loader takes the ground it stands on', async () => { const d = put('<div data-theme="light"><hy-mitosis></hy-mitosis></div><div data-theme="dark"><hy-mitosis></hy-mitosis></div>'), [a, b] = d.querySelectorAll('hy-mitosis'); await wait(); for (const x of [a, b]) x.start({ a: { x: 0, y: 0, w: 50, h: 50 } }); is([a.pale, b.pale], [true, false], 'ground'); d.remove(); });
await test('a thousand buttons cost four times what a quarter of them do, not sixteen', async () => { const cost = async (n) => { const t0 = performance.now(), d = put(Array.from({ length: n }, (_, i) => '<hy-cells><button>Item ' + i + '</button></hy-cells>').join('')); await new Promise((r) => requestAnimationFrame(() => setTimeout(r))); const ms = performance.now() - t0; d.remove(); return ms; }; await cost(250); const a = await cost(250), b = await cost(1000); if (b > a * 9 + 60) throw new Error(Math.round(a) + ' ms, then ' + Math.round(b)); });
await test('three hundred buttons are laid out in a moment', async () => { const t0 = performance.now(), d = put(Array.from({ length: 300 }, (_, i) => '<hy-cells><button>Item ' + i + '</button></hy-cells>').join('')); await new Promise((r) => setTimeout(r)); const ms = performance.now() - t0; is(d.querySelectorAll('path.body').length, 300, 'drawn'); d.remove(); if (ms > 1500) throw new Error(Math.round(ms) + ' ms'); });
await test('a change from outside settles: nothing keeps redrawing', async () => { await wait(900); let n = 0; const o = new MutationObserver((r) => (n += r.length)); o.observe(document.body, { subtree: true, childList: true, attributes: true, characterData: true }); await wait(400); is(n, 0, 'mutations while idle'); });
await fetch('/said', { method: 'POST', body: JSON.stringify(out) });
</script>`;

const out = await visit(html);

// Other pages: a phone 320 wide, one that allows no <style>, and one in the person's own few colours.
const check = `const out = [], test = (name, ok) => out.push([!!ok, name]), $ = (s) => document.querySelector(s), wait = (ms) => new Promise((r) => setTimeout(r, ms));`;
const said = `await fetch('/said', { method: 'POST', body: JSON.stringify(out) });`, sheet = readFileSync(join(root, 'web/hyle.css'), 'utf8');
const small = `<!doctype html><meta name="viewport" content="width=device-width"><style>${sheet} body { margin: 10px; }</style><body>
<hy-cells id="w" choice="one" label="x"><button>Day</button><button>Week</button><button>Month</button><button>Quarter</button><button>Year</button><button>All of it</button></hy-cells>
<div style="position:absolute;right:10px;top:330px"><hy-cells id="m"><button data-form="more" data-menu="Move to another place,Remove">More</button></hy-cells></div>
<script>${bundle()}</script><script type="module">${check}
{ const m = $('#m'), b = $('#m button'), was = b.dataset.menu; await wait(60); b.dataset.menu = Array.from({ length: 40 }, (_, i) => 'Entry ' + i).join(); await wait(60); b.click(); await wait(400); const p = $('.hy-menu'), r = p.getBoundingClientRect(); test('a menu with more than fits at its smallest scrolls, on the screen', r.top >= 0 && r.bottom <= innerHeight && p.scrollHeight > p.clientHeight && Math.abs(p.querySelector('svg').getBoundingClientRect().height - p.scrollHeight) < 2); b.click(); b.dataset.menu = was; await wait(60); }
await wait(100); test('at 320 a choice that does not fit stands up', $('#w').hasAttribute('data-col') && document.documentElement.scrollWidth <= innerWidth);
for (const face of ['sans-serif', 'serif', 'monospace']) { $('#m').style.setProperty('--hy-face', face); await wait(60); $('#m button').click(); await wait(400); const r = $('.hy-menu').getBoundingClientRect(); test(\`at 320 a menu in \${face} stays on the screen, above its button when there is no room below (\${Math.round(r.left)} to \${Math.round(r.right)}, \${Math.round(r.top)} to \${Math.round(r.bottom)})\`, r.left >= 0 && r.right <= innerWidth && r.top >= 0 && r.bottom <= innerHeight && $('.hy-menu').hasAttribute('data-up')); $('#m > button').click(); }
${said}</script>`;
out.push(...await visit(`<!doctype html><body><iframe id="f" width="320" height="400"></iframe><script>document.getElementById('f').srcdoc = ${JSON.stringify(small).replace(/<\//g, '<\\/')};</script>`));

const dir = mkdtempSync(join(tmpdir(), 'hyle-strict-'));
writeFileSync(join(dir, 'hyle.css'), sheet); writeFileSync(join(dir, 'hyle.js'), `${bundle()}\nwindow.Hyle = Hyle;`);
writeFileSync(join(dir, 'page.html'), `<!doctype html><link rel="stylesheet" href="hyle.css"><body><hy-cells id="c"><button data-form="primary">Go</button></hy-cells><hy-capsule id="p"><input></hy-capsule><hy-theme></hy-theme><script src="hyle.js"></script><script type="module" src="said.js"></script></body>`);
writeFileSync(join(dir, 'said.js'), `${check}
await wait(100); const stop = $('#hy-lit stop'), look = () => getComputedStyle(stop).stopColor, was = look();
test('a page that allows no <style> still gets every one of ours', getComputedStyle($('#c')).display === 'inline-flex' && getComputedStyle($('#p input')).borderTopWidth === '0px' && was !== 'rgb(0, 0, 0)');
Hyle.setAccent('#5cc0a8'); const now = look(); Hyle.setAccent(null); test('an accent goes on and comes off there too', now !== was && look() === was);
const v = Hyle.wearTheme({ name: 'T', species: 'paper', accent: '#c07a2c' }); const worn = getComputedStyle($('#c')).getPropertyValue('--hy-accent'); Hyle.wearTheme(null); test('and a theme', v.ok && worn && getComputedStyle($('#c')).getPropertyValue('--hy-accent') !== worn);
${said}`);
out.push(...await visit('page.html', { folder: dir, headers: { 'content-security-policy': "default-src 'none'; script-src 'self'; style-src 'self'; connect-src 'self'" } }));
rmSync(dir, { recursive: true, force: true });

out.push(...await visit(`<!doctype html><style>${sheet}</style><body><hy-cells id="c" choice="one" label="x"><button aria-checked="true">On</button><button>Off</button><button disabled>No</button></hy-cells><hy-switch id="a" on>A</hy-switch><hy-switch id="b">B</hy-switch>
<script>${bundle()}</script><script type="module">${check}
await wait(100); const bg = (s) => getComputedStyle($(s)).backgroundColor, [on, off, no] = $('#c').cells;
test('the few-colours setting is on in this test', matchMedia('(forced-colors: active)').matches);
test('there, the chosen tile is filled, the others are not, and one that is off looks it', getComputedStyle(on).backgroundColor !== getComputedStyle(off).backgroundColor && getComputedStyle(no).borderTopStyle === 'dashed');
test('there, a switch that is on differs from one that is off', bg('#a .hy-disc') !== bg('#b .hy-disc'));
${said}</script>`, { flags: ['--force-high-contrast'] }));

// On a server there is no page at all: the package has to load and do nothing.
try { const m = await import(pathToFileURL(join(root, 'web/hyle/index.js')).href); m.setMode('dark'); m.setAccent('#5cc0a8'); m.wearTheme(m.HYLE); m.setSound(false); m.words.yes = 'Oui'; out.push([m.grow(m.HYLE).ok && (await m.confirmSheet('?')) === false, 'it loads on a server, and nothing there throws']); } catch (x) { out.push([false, `it loads on a server\n        ${x.message}`]); }

for (const [ok, name] of out) console.log(`  ${ok ? 'ok ' : 'NO '} ${name}`);
const bad = out.filter(([ok]) => !ok).length;
console.log(bad ? `${bad} of ${out.length} failed` : `${out.length} passed`);
process.exit(bad ? 1 : 0);
