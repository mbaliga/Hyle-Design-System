// The web controls in a real browser: keyboard, what a screen reader is told, forms, and changes made from outside.
//   node scripts/test-controls.mjs      needs Chrome (CHROME=/path/to/chrome when it is not on the PATH), installs nothing
import { bundle } from './lib/web.mjs';
import { visit } from './lib/chrome.mjs';
import { readFileSync } from 'node:fs';
import { join } from 'node:path';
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
  is([$('#land .hy-cap').dataset.glyph, $('#land .value').getAttribute('aria-invalid')], ['alert', 'true'], 'select'); is($('#post .hy-cap').dataset.glyph, 'alert', 'field');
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
await test('the switch is said and sent', async () => { const c = $('#sw [role=switch]'); is([c.getAttribute('aria-label'), c.getAttribute('aria-checked')], ['Mail me', 'false'], 'off'); key(c, ' '); is([c.getAttribute('aria-checked'), sent().includes('mail=yes')], ['true', true], 'on'); });
await test('an address is not called wrong until it is left', async () => {
  const i = $('#post input'), g = () => $('#post .hy-cap').dataset.glyph, type = (v) => { i.value = v; i.dispatchEvent(new Event('input', { bubbles: true })); };
  f.reset(); await wait(); i.focus(); type('m'); is([g(), i.getAttribute('aria-invalid')], ['dot', 'false'], 'first letter'); type('mira@'); is(g(), 'dot', 'half way'); i.blur(); is([g(), i.getAttribute('aria-invalid')], ['alert', 'true'], 'left');
  i.focus(); type('mira@x'); is(g(), 'check', 'right at once'); i.blur();
});
await test('a reset puts everything back', async () => { $('#sw').on = true; $('#when').value = 'd'; $('#land').value = 'in'; f.reset(); await wait(); is([sent(), $('#when').value, $('#land').value, $('#sw').on, $('#post .hy-cap').dataset.glyph], [['days=2', 'long=C', 'post='], '', '', false, 'star'], 'state'); });
await test('a filled form can go', async () => { let went = 0; f.addEventListener('submit', (e) => { e.preventDefault(); went = sent(); }); $('#when').value = 'w'; $('#land').value = 'lk'; $('#post').value = 'a@b.in'; $('#go button').click(); await wait(); is(went, ['when=w', 'days=2', 'land=lk', 'long=C', 'post=a@b.in'], 'sent'); });
await test('a disabled fieldset switches everything off', async () => {
  $('#set').disabled = true; await wait(); is(sent(), [], 'sent'); is([$('#land .value').disabled, $('#land .hy-cap').dataset.glyph, $('#sw [role=switch]').getAttribute('aria-disabled'), $('#sw [role=switch]').tabIndex], [true, 'off', 'true', -1], 'off');
  $('#sw').click(); is($('#sw').on, false, 'switch'); $('#set').disabled = false; await wait(); is([$('#land .value').disabled, $('#land').value], [false, 'lk'], 'on again');
});
await test('new words in a button are drawn, and disabled looks and acts disabled', async () => {
  const b = $('#act button'), d = () => $('#act path').getAttribute('d'), was = d(); let pressed = 0; b.addEventListener('click', () => pressed++);
  b.textContent = 'Saving everything'; await wait(); is([b.querySelector(':scope > b')?.textContent, b.dataset.name, b.querySelectorAll('hy-light').length, d() !== was], ['Saving everything', 'Saving everything', 1, true], 'words');
  b.disabled = true; await wait(); is([$('#act path').classList.contains('dormant'), getComputedStyle(b).cursor], [true, 'default'], 'look'); b.click(); is(pressed, 0, 'press'); b.disabled = false; await wait(); is($('#act path').classList.contains('dormant'), false, 'awake');
  b.removeAttribute('data-where'); await wait(); is(b.querySelectorAll('hy-light').length, 0, 'light');
});
await test('tiles can be added, taken away and marked from outside', async () => {
  const w = $('#when'), b = document.createElement('button'); b.value = 'q'; b.textContent = 'Quarter'; w.append(b); await wait(); is([b.getAttribute('role'), b.dataset.name, w.querySelectorAll('path.tile').length], ['radio', 'Quarter', 5], 'added');
  b.setAttribute('aria-checked', 'true'); await wait(); is([w.value, w.querySelectorAll('[aria-checked=true]').length, sent().includes('when=q')], ['q', 1, true], 'marked'); b.remove(); await wait(); is([w.value, w.querySelectorAll('path.tile').length], ['', 4], 'gone');
});
await test('options, value and the switch follow their attributes', async () => {
  const s = $('#land'); s.value = 'np'; const o = document.createElement('option'); o.value = 'bt'; o.textContent = 'Bhutan'; s.prepend(o); await wait(); is([s.value, s.querySelectorAll('[role=option]').length], ['np', 5], 'added'); s.setAttribute('value', 'bt'); is([s.value, $('#land .value').textContent], ['bt', 'Bhutan'], 'value');
  $('#long').setAttribute('options', 'X,Y'); is($('#long').value, '', 'gone'); const w = $('#sw'); w.setAttribute('on', ''); is(w.querySelector('[role=switch]').getAttribute('aria-checked'), 'true', 'on'); w.textContent = 'Write to me'; await wait(); is([w.querySelector('[role=switch]')?.getAttribute('aria-label'), w.children.length], ['Write to me', 1], 'words');
});
await test('a menu opens on its first entry, moves with arrows and says which one was taken', async () => {
  const b = $('#more button'); b.focus(); b.click(); await wait(); const m = $('.hy-menu'); is([m.getAttribute('role'), b.getAttribute('aria-expanded'), document.activeElement.textContent], ['menu', 'true', 'Move'], 'open');
  key(document.activeElement, 'ArrowDown'); is(document.activeElement.textContent, 'Remove', 'down'); key(document.activeElement, 'End'); is(document.activeElement.textContent, 'Share', 'end'); key(document.activeElement, 'ArrowDown'); is(document.activeElement.textContent, 'Move', 'round');
  key(document.activeElement, 'ArrowDown'); document.activeElement.click(); is([heard.at(-1), document.activeElement, b.getAttribute('aria-expanded')], [['hy-pick', 'rm', 'Remove'], b, 'false'], 'taken');
  b.click(); await wait(); key(document.activeElement, 'Escape'); is([$('.hy-menu'), document.activeElement], [null, b], 'closed');
});
await test('a choice that does not fit stands up, lit from above, with every tile drawn', async () => {
  const box = document.createElement('div'); box.style.width = '150px'; box.innerHTML = '<hy-cells choice="one" shape="square" foldable label="State"><button>At rest</button><button aria-checked="true" data-where="local">Working here</button><button disabled>Working elsewhere</button></hy-cells>'; document.body.append(box); await wait(80);
  const fill = (q) => { const p = box.querySelector(q); return p && getComputedStyle(p).fill.replace(/"/g, ''); };
  is([box.firstChild.hasAttribute('data-col'), box.querySelectorAll('path.tile').length, fill('path.tile:not(.on):not(.dormant)'), fill('path.tile.on'), fill('path.tile.dormant'), fill('path.rim')], [true, 3, 'url(#hy-body-col)', 'url(#hy-on-col)', 'none', 'none'], 'column');
  const g = document.querySelector('#hy-on-col'); is([g.getAttribute('x2'), Number(g.getAttribute('y2')) < 0.5], ['1', true], 'turned back'); box.remove();
});
await test('a change from outside settles: nothing keeps redrawing', async () => { await wait(900); let n = 0; const o = new MutationObserver((r) => (n += r.length)); o.observe(document.body, { subtree: true, childList: true, attributes: true, characterData: true }); await wait(400); is(n, 0, 'mutations while idle'); });
await fetch('/said', { method: 'POST', body: JSON.stringify(out) });
</script>`;

const out = await visit(html);
for (const [ok, name] of out) console.log(`  ${ok ? 'ok ' : 'NO '} ${name}`);
const bad = out.filter(([ok]) => !ok).length;
console.log(bad ? `${bad} of ${out.length} failed` : `${out.length} passed`);
process.exit(bad ? 1 : 0);
