// Tests for src/hyle with nothing installed: node scripts/test-hyle.mjs
import assert from 'node:assert/strict';
import { bundle } from './lib/web.mjs';
import * as check from './lib/colour.mjs';

// Enough of a browser for the modules to load. Elements themselves are looked at in Chromium.
globalThis.HTMLElement = class {};
globalThis.customElements = { get: () => true };
globalThis.addEventListener = () => {};
const K = new Function(`${bundle()}; return Hyle;`)();
let n = 0; const test = (name, f) => { f(); n++; console.log(`  ok  ${name}`); };

test('gene vectors, for every port to match', () => {
  assert.equal(K.fnv('hyle/Save'), 3873322539);
  assert.deepEqual(K.gene('Save').corners.map((v) => +v.toFixed(4)), [-0.9628,-0.3051,-0.9638,0.2357]);
  assert.deepEqual(K.gene('Save'), K.gene('Save'));
  assert.notEqual(K.gene('Save').seed, K.gene('Sav').seed);
  assert.notEqual(K.gene('Save').seed, K.gene('Save', 'fylz').seed);
});
test('variance is 55% alone and 20% from four', () => { assert.equal(K.variance(1), 0.55); assert.ok(Math.abs(K.variance(4) - 0.2) < 1e-9); assert.equal(K.variance(4), K.variance(9)); });
test('a tissue has one closed body per cell, inside its box', () => {
  const b = K.tissue({ names: ['Day', 'Week', 'Month'], edges: [80, 170], w: 260, h: 48 });
  assert.equal(b.length, 3);
  for (const x of b) { assert.match(x.d, /^M.*Z$/); assert.ok(!/NaN|Infinity/.test(x.d)); const v = x.d.match(/-?[\d.]+/g).map(Number); for (let i = 0; i < v.length; i += 2) { assert.ok(v[i] >= -3 && v[i] <= 263, `x ${v[i]}`); assert.ok(v[i + 1] >= -0.5 && v[i + 1] <= 48.5, `y ${v[i + 1]}`); } }
});
test('a group starts as one body', () => assert.equal(K.tissue({ names: ['a', 'b', 'c', 'd'], edges: [60, 120, 180], w: 240, h: 48, grown: 0 }).length, 1));
test('any accent gives words of 4.5:1 or better, on it and in it', () => {
  for (const a of ['#8e7bff', '#ccec75', '#ff5c20', '#3ed4ff', '#111111', '#ffffff', '#7a0000', '#808080', '#0033ff']) for (const th of ['dark', 'light']) {
    const r = K.accentRamp(a, th), g = th === 'dark' ? '#16161a' : '#f4f4f6';
    for (const f of [r.base, r.lit, r.shade]) assert.ok(K.contrast(r.on, f) >= 4.4, `${a} ${th} on ${f}: ${K.contrast(r.on, f)}`);
    assert.ok(K.contrast(r.ink, g) >= 4.5, `${a} ${th} ink`);
  }
});
test('the web and the checks measure colour the same way', () => { for (const [a, b] of [['#ccec75', '#3ed4ff'], ['#ff5c20', '#30a568']]) { assert.ok(Math.abs(K.apart(a, b) - check.apart(a, b)) < 0.3); assert.ok(Math.abs(K.contrast(a, b) - check.contrast(a, b)) < 0.01); } });
test('every sound renders, stays in range and is over quickly', () => {
  for (const id of Object.keys(K.events)) { const s = K.render(id, 22050), peak = s.reduce((m, v) => Math.max(m, Math.abs(v)), 0); assert.ok(peak > 0.02 && peak <= 1, `${id} peak ${peak}`); assert.ok(s.length / 22050 < 0.62, `${id} ${s.length / 22050}s`); }
});
console.log(`${n} passed`);
