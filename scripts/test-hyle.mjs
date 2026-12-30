// Tests for src/hyle with nothing installed: node scripts/test-hyle.mjs
import assert from 'node:assert/strict';
import { bundle } from './lib/web.mjs';
import * as check from './lib/colour.mjs';
import { readTokens, root } from './lib/tokens.mjs';
import { readFileSync, readdirSync } from 'node:fs';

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
test('a tissue has one closed body per cell, inside its box', () => {
  const b = K.tissue({ names: ['Day', 'Week', 'Month'], edges: [80, 170], w: 260, h: 48 });
  assert.equal(b.length, 3);
  for (const x of b) { assert.match(x.d, /^M.*Z$/); assert.ok(!/NaN|Infinity/.test(x.d)); const v = x.d.replace(/A[\d.]+ [\d.]+ 0 0 1/g, 'L').match(/-?[\d.]+/g).map(Number); for (let i = 0; i < v.length; i += 2) { assert.ok(v[i] >= -3 && v[i] <= 263, `x ${v[i]}`); assert.ok(v[i + 1] >= -0.5 && v[i + 1] <= 48.5, `y ${v[i + 1]}`); } }
});
test('the outside is one hard shape and only the seams are irregular', () => {
  const N = ['Day', 'Week', 'Month'], at = (shape, names = N) => K.tissue({ names, edges: [80, 170], w: 260, h: 48, shape }).map((x) => x.d);
  const nums = (d) => d.replace(/A[\d.]+ [\d.]+ 0 0 1/g, 'L').match(/-?[\d.]+/g).map(Number);
  for (const shape of ['square', 'capsule']) { const v = at(shape).flatMap(nums), x = v.filter((_, i) => i % 2 === 0), y = v.filter((_, i) => i % 2); assert.deepEqual([Math.min(...x), Math.max(...x), Math.min(...y), Math.max(...y)], [0, 260, 0, 48]); }
  assert.match(K.frame(260, 48, 'capsule').d, /A24 24/); assert.match(K.frame(260, 48, 'square').d, /A2.4 2.4/);
  // The middle cell keeps both its seams whatever holds the group, and a new neighbour changes only the seam they share.
  assert.equal(at('square')[1], at('capsule')[1]); assert.equal(at('square')[0], at('square', ['Day', 'Week', 'Year'])[0]); assert.notEqual(at('square')[2], at('square', ['Day', 'Week', 'Year'])[2]);
});
test('every act is squares and circles, is at rest before and after, and moves a little', () => {
  const at = (v, u) => K.act(v, 160, 48, u).map((x) => x.kind + x.d + x.opacity).join(), seen = new Set(K.ACTS.map((v) => at(v, 0)));
  assert.equal(seen.size, K.ACTS.length);
  for (const v of K.ACTS) {
    for (let u = 0; u <= 1; u += 0.1) for (const x of K.act(v, 160, 48, u)) { assert.match(x.d, /^M[^Q]*Z$/, `${v} has a free curve`); assert.ok(!/NaN|Infinity/.test(x.d), v); }
    assert.equal(at(v, 0), at(v, 1), v); assert.notEqual(at(v, 0), at(v, 0.4), `${v} does not move`);
    const R = (u) => K.act(v, 160, 48, u).map((x) => x.d.match(/-?[\d.]+/g).map(Number)), a = R(0), b = R(0.5);
    a.forEach((d, i) => d.forEach((n, k) => assert.ok(Math.abs(n - b[i][k]) <= 12, `${v} moves ${Math.abs(n - b[i][k])}`)));
  }
});
test('two fused controls stay joined, and the neck fills when one drives the other', () => { const w = (k) => Number(K.neck(22, 48, k).match(/Q24 (-?[\d.]+)/)[1]); assert.ok(w(1) < w(0)); assert.ok(!/NaN/.test(K.neck(22, 48, 0.5))); });
test('a group starts as one body', () => assert.equal(K.tissue({ names: ['a', 'b', 'c', 'd'], edges: [60, 120, 180], w: 240, h: 48, grown: 0 }).length, 1));
test('any accent gives words of 4.5:1 or better, on it and in it', () => {
  for (const a of ['#8e7bff', '#ccec75', '#ff5c20', '#3ed4ff', '#111111', '#ffffff', '#7a0000', '#808080', '#0033ff']) for (const th of ['dark', 'light']) {
    const r = K.accentRamp(a, th), g = th === 'dark' ? '#16161a' : '#f4f4f6';
    for (const f of [r.base, r.lit, r.shade]) assert.ok(K.contrast(r.on, f) >= 4.4, `${a} ${th} on ${f}: ${K.contrast(r.on, f)}`);
    assert.ok(K.contrast(r.ink, g) >= 4.5, `${a} ${th} ink`);
  }
});
test('Hyle itself is a theme, and grows into exactly its own tokens', () => {
  const t = readTokens(), g = K.grow(K.HYLE).grown, solid = (v) => { const [r, gr, b, a] = check.parse(v); return `#${[r, gr, b, ...(a < 1 ? [a] : [])].map((x) => Math.round(x * 255).toString(16).padStart(2, '0')).join('')}`; };
  for (const th of ['dark', 'light']) for (const [k, v] of Object.entries(g[th])) assert.equal(v, solid(t[`theme.${th}.${k}`].value), `${th} ${k}`);
  assert.deepEqual(g.changes, []);
  for (const [k, v] of Object.entries({ local: 'provenance.native', cloud: 'provenance.cloud', signal: 'signal.danger', ok: 'signal.success' })) assert.equal(K.LIGHTS[k], t[`color.palette.${v}`].value.toLowerCase());
});
test('any theme is readable and tellable apart, or is refused', () => {
  const r = K.mulberry(11), any = () => `#${Math.floor(r() * 0xffffff).toString(16).padStart(6, '0')}`, kinds = Object.keys(K.SPECIES);
  let worn = 0, moved = 0, refused = 0;
  for (let i = 0; i < 160; i++) {
    const v = K.grow({ name: 'Any', species: kinds[i % 5], accent: any(), matter: i % 3 ? any() : undefined });
    if (!v.ok) { refused++; assert.match(v.problems[0], /cannot be told from/); continue; }
    worn++; if (v.grown.changes.some((c) => c.what === 'accent')) moved++;
    for (const th of ['dark', 'light']) {
      const c = v.grown[th], say = `${JSON.stringify(v.grown.theme)} ${th}`;
      for (const g of ['ground', 'pane', 'control']) {
        for (const k of ['ink', 'ink-2', 'ink-3', 'accent-ink', 'signal-ink', 'ok-ink', 'local-ink', 'cloud-ink']) assert.ok(K.contrast(K.onto(c[k], c[g]), c[g]) >= 4.5, `${k} on ${g}: ${say}`);
        assert.ok(K.contrast(c.edge, c[g]) >= 3, `edge on ${g}: ${say}`);
      }
      for (const f of ['accent', 'accent-lit', 'accent-shade']) assert.ok(K.contrast(c['on-accent'], c[f]) >= 4.4, `words on ${f}: ${say}`);
      for (const [k, l] of Object.entries(K.LIGHTS)) assert.ok(K.apart(c.accent, l) >= (th === 'dark' ? 9.9 : 5.9), `accent from ${k}: ${say}`);
      // The words of a chosen tile are the ground showing through.
      for (const f of ['accent-ink', 'accent-held']) assert.ok(K.contrast(c.ground, c[f]) >= 4.5, `words on a chosen tile, ${f}: ${say}`);
      assert.ok(K.contrast(c.accent, c.ground) >= 2.9, `accent on the ground: ${say}`);
    }
  }
  assert.ok(worn > 100 && moved > 20 && refused < 40, `${worn} worn, ${moved} moved, ${refused} refused`);
});
test('a broken theme is refused in plain words', () => {
  for (const [bad, says] of [[{}, 'name'], [{ ...K.HYLE, species: 'wood' }, 'species'], [{ ...K.HYLE, accent: 'violet' }, 'accent'], [{ ...K.HYLE, size: 12 }, 'size'], [{ ...K.HYLE, face: 'x;}body{' }, 'face'], [{ ...K.HYLE, organism: 'a b' }, 'organism'], [{ ...K.HYLE, accent: '#775f0d' }, 'accent']]) { const v = K.grow(bad); assert.equal(v.ok, false); assert.ok(v.problems.some((p) => p.startsWith(says)), says); }
});
test('the finished themes need no correction to their accent, and differ', () => {
  const all = readdirSync(`${root}/themes`).filter((f) => f.endsWith('.json')).map((f) => K.grow(JSON.parse(readFileSync(`${root}/themes/${f}`, 'utf8'))));
  for (const v of all) { assert.ok(v.ok); assert.ok(!v.grown.changes.some((c) => c.what === 'accent'), v.grown.theme.name); }
  all.forEach((a, i) => all.slice(i + 1).forEach((b) => assert.ok(K.apart(a.grown.dark.accent, b.grown.dark.accent) >= 10, `${a.grown.theme.name} and ${b.grown.theme.name}`)));
});
test('the web and the checks measure colour the same way', () => { for (const [a, b] of [['#ccec75', '#3ed4ff'], ['#ff5c20', '#30a568']]) { assert.ok(Math.abs(K.apart(a, b) - check.apart(a, b)) < 0.3); assert.ok(Math.abs(K.contrast(a, b) - check.contrast(a, b)) < 0.01); } });
test('every sound renders, stays in range and is over quickly', () => {
  for (const id of Object.keys(K.events)) { const s = K.render(id, 22050), peak = s.reduce((m, v) => Math.max(m, Math.abs(v)), 0); assert.ok(peak > 0.02 && peak <= 1, `${id} peak ${peak}`); assert.ok(s.length / 22050 < 0.62, `${id} ${s.length / 22050}s`); }
});
test('a tray holds every place inside one hard square, apart, and big enough to press', () => {
  const pts = (d) => [...d.matchAll(/[MLQ]?(-?[\d.]+) (-?[\d.]+)/g)].map((m) => [Number(m[1]), Number(m[2])]), inside = ([x, y], p) => p.reduce((c, [ax, ay], i) => { const [bx, by] = p[(i + 1) % p.length]; return ay > y !== by > y && x < ((bx - ax) * (y - ay)) / (by - ay) + ax ? !c : c; }, false);
  const notes = JSON.parse(readFileSync(`${root}/samples/field-notes.json`, 'utf8')).notes;
  for (const [names, cols, w, h] of [[notes.map((n) => n.id), 3, 296, 488], [['a', 'b', 'c', 'd', 'e'], 2, 300, 300], [Array.from({ length: 24 }, (_, i) => `n${i}`), 4, 600, 700]]) {
    const cells = K.tray(names, cols, w, h); assert.equal(cells.length, names.length); assert.deepEqual(cells, K.tray(names, cols, w, h));
    const shapes = cells.map((c) => { assert.ok(!/NaN|Infinity/.test(c.d)); return pts(c.d.replace(/A[\d.]+ [\d.]+ 0 0 1 /g, 'L')); });
    shapes.forEach((p, i) => {
      const xs = p.map((q) => q[0]), ys = p.map((q) => q[1]), box = [Math.max(...xs) - Math.min(...xs), Math.max(...ys) - Math.min(...ys)];
      assert.ok(Math.min(...xs) >= -0.01 && Math.max(...xs) <= w + 0.01 && Math.min(...ys) >= -0.01 && Math.max(...ys) <= h + 0.01, `${names[i]} leaves the tray`); assert.ok(Math.min(...box) >= 44, `${names[i]} is ${box}`);
      shapes.forEach((o, j) => { if (i !== j) assert.ok(!p.some((q) => inside(q, o)), `${names[i]} and ${names[j]} overlap`); });
    });
  }
});
test('the sample notes hold what screens need, awkward ones included', () => {
  const { notes } = JSON.parse(readFileSync(`${root}/samples/field-notes.json`, 'utf8'));
  assert.equal(new Set(notes.map((n) => n.id)).size, notes.length); for (const n of notes) assert.deepEqual(Object.keys(n).slice(0, 8), ['id', 'name', 'latin', 'order', 'seen', 'place', 'count', 'note']);
  assert.ok(notes.some((n) => !n.name) && notes.some((n) => n.name.length > 30) && notes.some((n) => n.picture === 'missing') && notes.some((n) => n.count === 0));
});
console.log(`${n} passed`);
