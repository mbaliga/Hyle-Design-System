{
const $ = (s, r = document) => r.querySelector(s), $$ = (s, r = document) => Array.from(r.querySelectorAll(s));
const { voice, events, render, setSound, soundOn, setAccent, tissue, frame, cellPath, gene, mulberry, fnv, seenAs, VISION, contrast, confirmSheet, wearTheme, SPECIES, tray } = Hyle;
const calm = () => matchMedia('(prefers-reduced-motion: reduce)').matches;
const wait = (ms) => new Promise((r) => setTimeout(r, ms));
/* Neutral specimens: a cell with a nucleus, one face per name. No borrowed drawings. */
const specimen = (name, w = 100, h = 100) => `<path class="a" d="${cellPath(name, w, h)}"/><path class="b" transform="translate(${w * 0.36} ${h * 0.4})" d="${cellPath(name + '/n', w * 0.24, h * 0.2)}"/>`;

/* Grain, made once: one small tile of noise, so nothing is downloaded and nothing is filtered while you scroll. */
{ const c = document.createElement('canvas'), n = 192, g = c.getContext('2d'), r = mulberry(7); c.width = c.height = n; const d = g.createImageData(n, n); for (let i = 0; i < d.data.length; i += 4) { d.data[i] = d.data[i + 1] = d.data[i + 2] = 128; d.data[i + 3] = 255 * Math.min(1, (r() + r()) * 0.42); } g.putImageData(d, 0, 0); document.documentElement.style.setProperty('--grain', `url(${c.toDataURL()})`); }

/* ---- info cells: short words on the page, the rest behind a press */
$$('.i').forEach((b, k) => {
  b.innerHTML = `<svg viewBox="0 0 24 23" aria-hidden="true"><path d="${cellPath(`info${k}`, 24, 23)}"/><text x="12" y="16">i</text></svg>`;
  const tip = b.closest('.lead')?.nextElementSibling ?? b.closest('.drive').nextElementSibling;
  b.setAttribute('aria-expanded', 'false');
  b.onclick = () => { tip.hidden = !tip.hidden; b.setAttribute('aria-expanded', String(!tip.hidden)); voice(tip.hidden ? 'press' : 'cell-divides'); };
});

/* ---- sound, and the menu that climbs a scale */
const snd = $('#sound');
const paintSound = () => snd.setAttribute('aria-pressed', String(soundOn()));
snd.onclick = () => { setSound(!soundOn()); paintSound(); voice('toggle-on'); };
paintSound();
const links = $$('#nav a');
links.forEach((a, i) => { a.onclick = () => voice('detent', { step: i }); a.onpointerenter = (e) => { if (e.pointerType === 'mouse') voice('detent', { step: i }); }; });
const parts = links.map((a) => $(a.getAttribute('href')));
let marked = null;
function mark() {
  const y = innerHeight * 0.4;
  let now = null;
  parts.forEach((p, i) => { const r = p.getBoundingClientRect(); if (r.top < y && r.bottom > y) now = links[i]; });
  if (now === marked) return;
  marked?.removeAttribute('aria-current'); marked = now;
  if (now) { now.setAttribute('aria-current', 'true'); const n = $('#nav'); n.scrollTo({ left: now.offsetLeft - n.clientWidth / 2 + now.offsetWidth / 2, behavior: calm() ? 'auto' : 'smooth' }); }
}
let queued = false;
addEventListener('scroll', () => { if (!queued) { queued = true; requestAnimationFrame(() => { queued = false; mark(); tick(); }); } }, { passive: true });
/* One tick for every hand's width, once its switch is on. */
let ticked = 0;
function tick() { const n = Math.round(scrollY / 90); if (n === ticked) return; ticked = n; if ($('#s-tick').on) voice('detent', { step: ((n % 8) + 8) % 8 }); }
$('#s-tick').addEventListener('hy-change', (e) => { if (e.detail.on && !soundOn()) { setSound(true); paintSound(); } });

/* ---- the plate: a wall of cells under one moving light. Press one and it divides. */
const FRAG = `precision highp float;
uniform vec2 R; uniform vec4 S[36]; uniform int N; uniform vec3 L; uniform float T, D, Z; uniform vec2 HIT;
float h1(vec2 p){ p = fract(p * vec2(123.34, 456.21)); p += dot(p, p + 45.32); return fract(p.x * p.y); }
float vn(vec2 p){ vec2 i = floor(p), f = fract(p); f = f*f*(3.-2.*f); return mix(mix(h1(i),h1(i+vec2(1,0)),f.x),mix(h1(i+vec2(0,1)),h1(i+vec2(1,1)),f.x),f.y); }
void main(){
  vec2 p = (gl_FragCoord.xy - .5*R) / R.y * Z;
  float d1 = 1e9; vec4 c = vec4(0.); float id = 0.;
  for (int i = 0; i < 36; i++) { if (i >= N) break; vec2 q = S[i].xy - p; float d = dot(q,q); if (d < d1) { d1 = d; c = S[i]; id = float(i); } }
  float k = .034, sum = 0.; vec2 g = vec2(0.);
  for (int i = 0; i < 36; i++) { if (i >= N) break; vec2 q = S[i].xy - c.xy; float l = length(q); if (l < 1e-4) continue; vec2 n = q / l; float e = dot(.5*(S[i].xy + c.xy) - p, n); float w = exp(-max(e, -.2) / k); sum += w; g += w * n; }
  float e = -k * log(max(sum, 1e-9)); g /= max(sum, 1e-9);
  float gap = .0125, in1 = smoothstep(gap, gap + 1.6*Z/R.y, e), x = max(0., e - gap);
  float hit = HIT.x == id ? HIT.y : 0.;
  float slope = 1.9 * exp(-x * 15.) + .34 * exp(-x * 4.2) - hit * .9 * exp(-x * 7.);
  float tooth = vn(p * 26. + id * 7.) * .6 + vn(p * 71.) * .4, tx = vn(p * 26. + vec2(.35,0.) + id * 7.) - vn(p * 26. + id * 7.), ty = vn(p * 26. + vec2(0.,.35) + id * 7.) - vn(p * 26. + id * 7.);
  vec3 n = normalize(vec3(g * slope + vec2(tx, ty) * .16, 1.));
  vec3 l = normalize(vec3(L.xy - p, L.z)), v = vec3(0.,0.,1.), hv = normalize(l + v);
  float fall = 1. / (1. + .85 * dot(L.xy - p, L.xy - p)), dif = max(dot(n, l), 0.), sp = pow(max(dot(n, hv), 0.), 46.), sp2 = pow(max(dot(n, hv), 0.), 7.);
  float rim = smoothstep(.030, .004, x) * max(dot(normalize(g + 1e-5), -normalize(L.xy - p + 1e-5)) * -1., 0.);
  vec3 dark = mix(vec3(.040,.040,.052), vec3(.215,.215,.255), dif * dif * (.55 + .45 * tooth)) * (.34 + 1.9 * fall) + vec3(.93,.91,.89) * (sp * .30 * fall * (.35 + .65*tooth) + sp2 * .10 * fall + rim * .34 * fall);
  vec3 lite = mix(vec3(.700,.700,.735), vec3(.985,.985,.992), dif) - (1. - tooth) * .05 + sp * .1;
  vec3 col = mix(dark, lite, D);
  /* the nucleus: a disc was made here, a ring came from elsewhere, the rest are asleep */
  vec2 q = p - c.xy - vec2(cos(T*.31 + id), sin(T*.27 + id*1.7)) * .006;
  float r = length(q) * (1. + .02 * sin(atan(q.y,q.x)*3. + id)), aa = 1.5*Z/R.y, a = abs(c.w), on = step(.5, a);
  vec3 lamp = a < 1.5 ? vec3(.800,.925,.459) : vec3(.243,.831,1.);
  float br = .86 + .14 * sin(T * 2.618 + id * 1.9), seep = exp(-r * 8.5) * (.55 + .75 * vn(p * 7. + vec2(T * .12, id))) * br;
  col += on * lamp * seep * mix(.62, 0., D) * in1;
  col = mix(col, vec3(.027,.027,.039), on * D * (1. - smoothstep(.064, .064 + aa, r)));
  float disc = 1. - smoothstep(.047, .047 + aa, r), ring = smoothstep(.034 - aa, .034, r) * (1. - smoothstep(.054, .054 + aa, r));
  col = mix(col, lamp * (.93 + .1 * tooth), on * (a < 1.5 ? disc : ring));
  col = mix(col, mix(vec3(.040,.040,.050), vec3(.62,.62,.66), D), (1. - on) * .75 * (1. - smoothstep(.030, .042, r)));
  vec3 wall = mix(vec3(.016,.016,.022), vec3(.47,.47,.52), D);
  col += mix(vec3(.557,.482,1.) * 1.1, vec3(-.2,-.24,.02), D) * hit * exp(-x * 11.) * in1;
  col = mix(wall, col, in1);
  col += (h1(gl_FragCoord.xy + fract(T)) - .5) * mix(.055, .04, D);
  gl_FragColor = vec4(col, 1.);
}`;
const plate = $('#plate');
const wall = (() => {
  const gl = plate.getContext('webgl', { antialias: false, alpha: false, powerPreference: 'low-power' });
  const r = mulberry(fnv('hyle/plate')), seeds = [];
  /* A loose grid pushed about by its own gene, so the wall is the same wall every time. */
  const kinds = { 6: 1, 9: 2, 12: 1, 17: 1 };
  for (let y = 0, i = 0; y < 4; y++) for (let x = 0; x < 6; x++, i++) seeds.push({ x: (x - 2.5 + (y % 2 ? 0.25 : -0.25)) * 0.46 + (r() - 0.5) * 0.24, y: (y - 1.5) * 0.42 + (r() - 0.5) * 0.2, k: kinds[i] ?? 0 });
  const light = { x: -0.7, y: 0.55, tx: -0.7, ty: 0.55 }, hit = { id: -1, v: 0 };
  let zoom = 1.45, sleepy = 0, frames = 0, ms = 0;
  const size = () => { const b = plate.getBoundingClientRect(), s = Math.min(devicePixelRatio || 1, 1.25) * Math.min(1, Math.sqrt(1500000 / Math.max(1, b.width * b.height * 1.56))); plate.width = Math.round(b.width * s); plate.height = Math.round(b.height * s); zoom = b.width < b.height ? 1.55 : 1.4; };
  const at = (e) => { const b = plate.getBoundingClientRect(); return [((e.clientX - b.left - b.width / 2) / b.height) * zoom, (-(e.clientY - b.top - b.height / 2) / b.height) * zoom]; };
  const nearest = (x, y) => seeds.reduce((m, s, i) => { const d = (s.x - x) ** 2 + (s.y - y) ** 2; return d < m[1] ? [i, d] : m; }, [0, 1e9])[0];
  /* Neighbours keep their distance; nothing else moves them. */
  function settle(n) { for (let q = 0; q < n; q++) for (let i = 0; i < seeds.length; i++) for (let j = i + 1; j < seeds.length; j++) { const a = seeds[i], b = seeds[j], dx = b.x - a.x, dy = b.y - a.y, d = Math.hypot(dx, dy) || 1e-3, near = 0.31; if (d < near) { const f = ((near - d) / d) * 0.09; a.x -= dx * f; a.y -= dy * f; b.x += dx * f; b.y += dy * f; } } }
  settle(40);
  const divide = (i) => { const s = seeds[i]; if (seeds.length >= 36) { seeds.splice(24); voice('limit'); return; } const a = r() * 6.283, d = 0.045; seeds.push({ x: s.x + Math.cos(a) * d, y: s.y + Math.sin(a) * d, k: s.k }); s.x -= Math.cos(a) * d; s.y -= Math.sin(a) * d; voice('cell-divides'); };
  let down = null;
  plate.addEventListener('pointermove', (e) => { [light.tx, light.ty] = at(e); });
  plate.addEventListener('pointerleave', () => { light.tx = -0.7; light.ty = 0.55; if (hit.id >= 0) hit.off = true; });
  plate.addEventListener('pointerdown', (e) => { const [x, y] = at(e); down = [e.clientX, e.clientY, nearest(x, y)]; hit.id = down[2]; hit.v = 1; hit.off = false; light.tx = x; light.ty = y; if (calm()) draw(performance.now()); });
  plate.addEventListener('pointerup', (e) => { if (down && Math.hypot(e.clientX - down[0], e.clientY - down[1]) < 10) { divide(down[2]); if (calm()) { settle(60); hit.v = 0; draw(performance.now()); } } hit.off = true; down = null; });
  plate.addEventListener('pointercancel', () => { hit.off = true; down = null; });
  if (!gl) { still2d(); return { frames: 0, ok: false }; }
  const sh = (t, src) => { const s = gl.createShader(t); gl.shaderSource(s, src); gl.compileShader(s); if (!gl.getShaderParameter(s, gl.COMPILE_STATUS)) console.warn(gl.getShaderInfoLog(s)); return s; };
  const pr = gl.createProgram();
  gl.attachShader(pr, sh(gl.VERTEX_SHADER, 'attribute vec2 a;void main(){gl_Position=vec4(a,0.,1.);}')); gl.attachShader(pr, sh(gl.FRAGMENT_SHADER, FRAG)); gl.linkProgram(pr);
  if (!gl.getProgramParameter(pr, gl.LINK_STATUS)) { still2d(); return { frames: 0, ok: false }; }
  gl.useProgram(pr); gl.bindBuffer(gl.ARRAY_BUFFER, gl.createBuffer()); gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1, -1, 3, -1, -1, 3]), gl.STATIC_DRAW); gl.enableVertexAttribArray(0); gl.bindAttribLocation(pr, 0, 'a'); gl.vertexAttribPointer(gl.getAttribLocation(pr, 'a'), 2, gl.FLOAT, false, 0, 0);
  const u = Object.fromEntries(['R', 'S', 'N', 'L', 'T', 'D', 'Z', 'HIT'].map((n) => [n, gl.getUniformLocation(pr, n)])), buf = new Float32Array(36 * 4);
  let last = 0, day = document.documentElement.dataset.theme === 'light' ? 1 : 0;
  function draw(t) {
    const dt = Math.min(0.05, (t - last) / 1000); last = t;
    light.x += (light.tx - light.x) * Math.min(1, dt * 7); light.y += (light.ty - light.y) * Math.min(1, dt * 7);
    if (hit.off) { hit.v *= Math.exp(-dt / 0.16); if (hit.v < 0.01) { hit.v = 0; hit.id = -1; } }
    settle(2);
    const to = document.documentElement.dataset.theme === 'light' ? 1 : 0; day += (to - day) * (calm() ? 1 : Math.min(1, dt * 9));
    seeds.forEach((s, i) => { buf[i * 4] = s.x + Math.sin(t * 0.00021 + i * 1.7) * 0.012; buf[i * 4 + 1] = s.y + Math.cos(t * 0.00017 + i * 2.3) * 0.012; buf[i * 4 + 3] = s.k; });
    gl.viewport(0, 0, plate.width, plate.height);
    gl.uniform2f(u.R, plate.width, plate.height); gl.uniform4fv(u.S, buf); gl.uniform1i(u.N, seeds.length); gl.uniform3f(u.L, light.x, light.y, 0.42); gl.uniform1f(u.T, (t / 1000) % 1000); gl.uniform1f(u.D, day); gl.uniform1f(u.Z, zoom); gl.uniform2f(u.HIT, hit.id, hit.v);
    gl.drawArrays(gl.TRIANGLES, 0, 3); frames++;
  }
  function loop(t) { requestAnimationFrame(loop); if (scrollY > innerHeight || calm()) return; const a = performance.now(); draw(t); ms = performance.now() - a; }
  size(); draw(performance.now()); draw(performance.now() + 50);
  new ResizeObserver(() => { size(); draw(performance.now()); }).observe(plate);
  document.addEventListener('hy-theme', () => { if (calm()) draw(performance.now()); });
  requestAnimationFrame(loop);
  return { get frames() { return frames; }, get ms() { return ms; }, ok: true, divide, get count() { return seeds.length; } };
  function still2d() { plate.outerHTML = `<svg id="plate" viewBox="0 0 1200 800" preserveAspectRatio="xMidYMid slice" style="position:absolute;inset:0;width:100%;height:100%" class="spec">${Array.from({ length: 12 }, (_, i) => `<g transform="translate(${(i % 4) * 300} ${Math.floor(i / 4) * 270})">${specimen(`plate${i}`, 296, 266)}</g>`).join('')}</svg>`; }
})();

/* ---- one state, five bodies */
const stage = $('#stage'), STATE = { 'At rest': 'rest', 'Working here': 'here', 'Working elsewhere': 'away', 'Needs you': 'needs', Whole: 'done' };
$('#specimen').setAttribute('viewBox', '0 0 100 120'); $('#specimen').setAttribute('preserveAspectRatio', 'xMidYMid slice');
$('#specimen').innerHTML = `<g transform="translate(-22 14)" class="spec">${specimen('Armoured visitor', 126, 118)}</g>`;
$('#glassRows').innerHTML = [['Harvestman on a leaf', '04 Oct'], ['Fly in the open', '02 Oct']].map(([a, b]) => `<div class="spec"><svg viewBox="0 0 100 100" aria-hidden="true">${specimen(a)}</svg><p style="margin:0">${a}<span>${b}</span></p></div>`).join('');
$('#meters').innerHTML = Array.from({ length: 5 }, () => `<div>${'<i></i>'.repeat(14)}</div>`).join('');
$('#faceCell').setAttribute('d', '');
const bars = $$('#meters div').map((d) => $$('i', d));
let state = 'rest', beat = 0;
const face = (split) => {
  const w = 122, h = 122, b = tissue({ names: ['Glance'], edges: [], w, h, dividing: split, gap: 4 });
  ['#faceCell', '#faceCell2'].forEach((id, i) => { const p = $(id); p.setAttribute('d', b[i]?.d ?? ''); p.setAttribute('transform', 'translate(-61 -61)'); });
};
function meters(t) {
  const lamp = { here: 'var(--color-provenance-native)', away: 'var(--color-provenance-cloud)', needs: 'var(--color-palette-signal-danger)' }[state] ?? '#ece8e4';
  bars.forEach((row, j) => {
    const level = state === 'rest' ? 0 : state === 'done' ? 14 : state === 'needs' ? 14 : 7 + 5 * Math.sin(t / 300 + j * 1.3) * Math.sin(t / 830 + j * 2.1);
    /* here fills up from the near end; elsewhere runs as separate points; needs-you leaves a gap */
    row.forEach((c, i) => { const lit = state === 'away' ? (i + Math.floor(t / 90) + j * 3) % 5 === 0 : state === 'needs' ? i < level && (i < 8 || i > 9) : i < level; c.classList.toggle('lit', lit); if (lit) c.style.setProperty('--lamp', lamp); });
  });
}
function drive(name, quiet) {
  state = STATE[name]; stage.dataset.state = state;
  const kind = { here: 'local', away: 'cloud', needs: 'open' }[state];
  $$('hy-light', stage).forEach((l) => { if (kind) l.setAttribute('kind', kind); l.toggleAttribute('live', state === 'here' || state === 'away'); });
  const s = $('hy-subsurface', stage); s.setAttribute('kind', state === 'away' ? 'cloud' : 'local'); s.toggleAttribute('on', state === 'here' || state === 'away');
  $('.dialr').style.setProperty('--turn', { rest: '-130deg', here: '20deg', away: '75deg', needs: '130deg', done: '0deg' }[state]);
  face(state === 'here' || state === 'away' ? 1 : 0);
  if (!quiet) voice({ rest: 'press', here: 'work-begins', away: 'leaves-device', needs: 'needs-you', done: 'done' }[state]);
  clearInterval(beat); meters(performance.now());
  if ((state === 'here' || state === 'away') && !calm()) beat = setInterval(() => meters(performance.now()), 90);
}
$('#drive').addEventListener('hy-change', (e) => drive(e.detail.value));
$('#drive').setAttribute('mute', '');
drive('At rest', true);

/* ---- light */
/* Pressed, each does once what it means: it glows, it comes in from elsewhere, it looks for its missing part, it sinks. */
const DEEDS = {
  local: [{ transform: 'scale(1)' }, { transform: 'scale(1.12)', filter: 'brightness(1.25)' }, { transform: 'scale(1)' }],
  cloud: [{ transform: 'none', opacity: 1 }, { transform: 'translateX(22px)', opacity: 0 }, { transform: 'translateX(-22px)', opacity: 0, offset: 0.51 }, { transform: 'none', opacity: 1 }],
  open: [{ transform: 'rotate(0)' }, { transform: 'rotate(360deg)' }],
  dead: [{ transform: 'none' }, { transform: 'translateY(9px) scaleY(.8)' }, { transform: 'none' }],
};
$$('.four button').forEach((b) => { b.onclick = () => { voice(b.dataset.say); const big = b.querySelector('.big'); if (!calm()) big.animate(DEEDS[big.classList[1]], { duration: 520, easing: 'cubic-bezier(.3,.7,.2,1)' }); }; });

/* ---- cells */
const nameIn = $('#cellName'), big = $('#bigCell');
const drawName = () => {
  const box = $('.face1'), letters = [...nameIn.value], h = box.offsetHeight, room = box.parentElement.clientWidth, f = getComputedStyle(nameIn), probe = document.createElement('canvas').getContext('2d');
  const at = (fs) => { probe.font = `${f.fontWeight} ${fs}px ${f.fontFamily}`; const pad = fs * 0.36, gap = fs * 0.3; return { fs, pad, gap, ends: letters.map((_, i) => pad + probe.measureText(letters.slice(0, i + 1).join('')).width + gap * (i + 0.5)) }; };
  let m = at(h * 0.46); const wide = (m.ends.at(-1) ?? 0) + m.pad;
  if (wide > room) m = at((m.fs * room) / wide * 0.98);
  const w = Math.max(h, (m.ends.at(-1) ?? 0) - m.gap / 2 + m.pad);
  box.style.width = `${w}px`; nameIn.style.fontSize = `${m.fs}px`; nameIn.style.letterSpacing = `${m.gap}px`; nameIn.style.paddingLeft = `${letters.length < 2 && w === h ? (w - (m.ends[0] ?? 0) + m.gap / 2 + m.pad) / 2 : m.pad}px`;
  big.setAttribute('viewBox', `0 0 ${w} ${h}`);
  const line = frame(w, h, 'square', 64).d;
  big.innerHTML = `<path class="frame" d="${line}"/>${tissue({ names: letters.length ? letters : [' '], edges: m.ends.slice(0, -1), w, h, unit: h * 0.62, gap: 3 }).map((b) => `<path d="${b.d}"/>`).join('')}<path class="rim" d="${line}"/>`;
};
let typed = 0;
nameIn.addEventListener('input', () => { drawName(); voice('detent', { step: typed++ }); });
new ResizeObserver(drawName).observe($('.namer'));
document.fonts.ready.then(drawName);
$$('[data-work]').forEach((b) => b.addEventListener('click', () => { const c = b.closest('hy-cells'); if (b.getAttribute('aria-busy') !== 'true') c.work(wait(Number(b.dataset.work))); }));
$('[data-ask]').addEventListener('click', async (e) => { const b = e.currentTarget, c = b.closest('hy-cells'); if (await confirmSheet('This lets it go for good.', 'Let it go')) { voice('failed'); c.animate([{ opacity: 1, transform: 'none' }, { opacity: 0, transform: 'scale(.6)' }], { duration: calm() ? 0 : 260, fill: 'forwards' }); await wait(1400); c.getAnimations().forEach((a) => a.cancel()); c.grow(0.5); } });

/* ---- hands: whatever the field in use is showing, very large */
const macro = $('#macro'), first = $('#hands hy-capsule');
macro.innerHTML = first.querySelector('.badge').outerHTML;
let watched = null;
const mirror = (cap) => { watched = cap; for (const a of ['data-glyph', 'data-wash', 'data-held']) { const v = cap.getAttribute(a); if (v === null) macro.removeAttribute(a); else macro.setAttribute(a, v); } macro.style.setProperty('--c', cap.style.getPropertyValue('--c')); macro.style.setProperty('--reach', cap.closest('hy-switch') ? '46' : cap.style.getPropertyValue('--reach') || '55'); };
const eye = new MutationObserver((l) => { const c = l[l.length - 1].target; if (c === watched || !watched) mirror(c); });
$$('#hands .work :is(hy-capsule, hy-select .hy-cap, hy-switch)').forEach((c) => { eye.observe(c, { attributes: true, attributeFilter: ['data-glyph', 'data-wash', 'data-held'] }); c.addEventListener('focusin', () => mirror(c)); c.addEventListener('click', () => requestAnimationFrame(() => mirror(c))); });
mirror($('#s-glow'));
$('#s-glow').addEventListener('hy-change', (e) => { $('#s-glow').setAttribute('data-on', e.detail.on); });
const form = $('#form'), said = $('#said'), clear = $('#clear'), fields = $$('hy-capsule', form);
form.addEventListener('submit', (e) => e.preventDefault());
$('#go').addEventListener('click', async () => {
  const bad = [...fields.filter((f) => !f.querySelector('input').disabled), $('#f-order')].filter((f) => !f.report());
  if (bad.length) { voice('failed'); said.textContent = bad.length === 1 ? 'One field needs you.' : `${bad.length} fields need you.`; bad[0].querySelector('input, button').focus(); return; }
  said.textContent = ''; await $('#go').closest('hy-cells').work(wait(1100)); said.textContent = 'Filed. Nothing left this page.';
});
let undo = null;
clear.addEventListener('click', async () => {
  if (undo) { undo(); undo = null; relabel('Clear'); voice('toggle-off'); return; }
  if (!(await confirmSheet('This empties every field.', 'That’s ok'))) return;
  const was = fields.map((f) => f.value), order = $('#f-order').value;
  fields.forEach((f) => { if (!f.querySelector('input').disabled) f.value = ''; }); $('#f-order').value = ''; said.textContent = '';
  undo = () => { fields.forEach((f, i) => { if (!f.querySelector('input').disabled) f.value = was[i]; }); $('#f-order').value = order; };
  relabel('Undo'); setTimeout(() => { if (undo) { undo = null; relabel('Clear'); } }, 6000);
});
function relabel(t) { clear.textContent = t; const back = t === 'Undo'; clear.dataset.act = back ? 'back' : 'remove'; if (back) clear.removeAttribute('data-form'); else clear.dataset.form = 'open'; }

/* ---- arrival */
const grid = $('#grid'), mito = $('#mito'), under = $('#under');
const bits = {
  title: '<h3>FIELD NOTES</h3>', plate: `<svg class="spec" viewBox="0 0 400 300" preserveAspectRatio="xMidYMid slice" aria-hidden="true"><g transform="translate(70 20)">${specimen('Armoured visitor', 300, 290)}</g></svg>`,
  a: '<b>214</b><span>specimens</span>', b: '<b>37</b><span>notes</span>',
  ...Object.fromEntries([['r1', 'Harvestman on a leaf', 'Opiliones, 04 Oct'], ['r2', 'Fly in the open', 'unsorted, 02 Oct'], ['r3', 'Explorer on a pebble', 'unsorted, 29 Sep']].map(([k, n, s]) => [k, `<svg class="spec" viewBox="0 0 100 100" aria-hidden="true">${specimen(n)}</svg><div>${n}<span>${s}</span></div>`])),
};
const CLS = { plate: 'pic', a: 'num', b: 'num', r1: 'row', r2: 'row', r3: 'row' };
Object.entries(bits).forEach(([k, h]) => { const d = document.createElement('div'); d.dataset.k = k; d.className = `${CLS[k] ?? ''} on`; d.innerHTML = h; grid.append(d); });
let regions = {};
function lay() {
  const W = grid.offsetWidth, H = grid.offsetHeight, g = 14, narrow = W < 620;
  const R = narrow
    ? { title: [0, 0, W, 60], plate: [0, 60 + g, W, H * 0.36], a: [0, 74 + H * 0.36 + g, W / 2 - g / 2, 84], b: [W / 2 + g / 2, 74 + H * 0.36 + g, W / 2 - g / 2, 84] }
    : { title: [0, 0, W * 0.6 - g, 74], plate: [0, 74 + g, W * 0.6 - g, H - 74 - g], a: [W * 0.6 + g, 0, W * 0.2 - g * 1.5, H * 0.3], b: [W * 0.8 + g / 2, 0, W * 0.2 - g / 2, H * 0.3] };
  const x = narrow ? 0 : W * 0.6 + g, y0 = narrow ? R.a[1] + 84 + g : H * 0.3 + g, w = W - x, h = (H - y0 - g * 2) / 3;
  ['r1', 'r2', 'r3'].forEach((k, i) => { R[k] = [x, y0 + i * (h + g), w, h]; });
  regions = Object.fromEntries(Object.entries(R).map(([k, [a, b, c, d]]) => [k, { x: a, y: b, w: c, h: d }]));
  $$('div[data-k]', grid).forEach((d) => { const r = regions[d.dataset.k]; d.style.cssText = `left:${r.x}px;top:${r.y}px;width:${r.w}px;height:${r.h}px`; });
}
new ResizeObserver(lay).observe(grid); lay();
let run = 0;
const tell = (t) => { $('#count').textContent = t; };
async function load(how) {
  const me = ++run; under.removeAttribute('on');
  if (how === 'Work inside') { mito.clear(); $$('div[data-k]', grid).forEach((d) => d.classList.add('on')); under.setAttribute('on', ''); voice('work-begins'); tell('The content is here. The light under it is the work.'); await wait(3600); if (me === run) { under.removeAttribute('on'); voice('done'); tell('Done, so the light stops and nothing is drawn.'); } return; }
  const cells = $$('div[data-k]', grid); grid.classList.add('cut'); cells.forEach((d) => d.classList.remove('on')); void grid.offsetWidth; grid.classList.remove('cut');
  const away = how === 'From elsewhere' || how === 'One stalls' || how === 'One dies', T = how === 'Quick' ? 180 : how === 'Slow' ? 3200 : 2400, t0 = performance.now();
  const map = Object.fromEntries(Object.entries(regions).map(([k, r]) => [k, { ...r, cloud: how === 'From elsewhere' ? /plate|r\d/.test(k) : away && k === 'plate' }]));
  mito.start(map); voice(how === 'From elsewhere' ? 'leaves-device' : 'work-begins'); tell('Growing.');
  const n = Object.keys(map).length - 1, hold = async (ms) => { await wait(Math.max(0, t0 + ms - performance.now())); return me === run; };
  const show = (k) => { $(`div[data-k="${k}"]`, grid).classList.add('on'); mito.land(k); };
  if (how === 'Quick') { if (await hold(T)) { Object.keys(map).forEach(show); tell('Here in 0.18 seconds, so no loader was shown.'); } return; }
  for (let i = 0; i < n; i++) { if (!(await hold(T * (0.12 + 0.4 * (i / n))))) return; mito.stage(); }
  const order = ['title', 'a', 'b', 'r1', 'r2', 'r3', 'plate'], lost = how === 'One stalls' || how === 'One dies' ? 'plate' : null;
  for (const [i, k] of order.entries()) { if (!(await hold(T * (0.62 + 0.38 * (i / (order.length - 1)))))) return; if (k !== lost) show(k); }
  if (lost) { mito[how === 'One stalls' ? 'stall' : 'fail'](lost); tell(how === 'One stalls' ? 'It went still. Press it.' : 'It died. Press what is left and it grows back.'); } else tell(`Here in ${(T / 1000).toFixed(1)} seconds. ${mito.frames} frames drawn, and none since.`);
}
mito.addEventListener('hy-retry', async (e) => { const me = run; tell('Growing back.'); await wait(900); if (me !== run) return; $(`div[data-k="${e.detail.id}"]`, grid).classList.add('on'); mito.land(e.detail.id); tell('Whole.'); });
$('#load').addEventListener('click', (e) => { const b = e.target.closest('button'); if (b) load(b.dataset.name); });

/* ---- absence: failed, empty, waiting. Each ends as the same screen of notes. */
const NOTES = /*{notes}*/ [];
const day = (d) => (d ? new Date(`${d}T12:00`).toLocaleDateString(undefined, { day: '2-digit', month: 'short' }) : 'No date');
const line = (n) => `<svg class="spec" viewBox="0 0 100 100" aria-hidden="true">${specimen(n.latin || n.id)}</svg><div>${n.name || 'No name yet'}<span>${[n.place, day(n.seen)].filter(Boolean).join(', ')}</span></div>`;
const PICTURES = /*{pictures}*/ {};
const GONE = {
  Failed: { art: 'failed', said: 'THE NOTES<br>DID NOT LOAD', way: 'Try again' }, Offline: { art: 'offline', said: 'NO CONNECTION', way: 'Try again' },
  'Nothing found': { art: 'nothing-found', said: 'NOTHING FOUND<br>FOR MOTH', way: 'Clear the search' }, 'No permission': { art: 'no-permission', said: 'PHOTOS<br>ARE CLOSED', way: 'Open settings' },
  'Picture missing': { art: 'picture-missing', said: 'THE PICTURE<br>IS MISSING', way: 'Load it again' },
};
$$('#absence figure').forEach((fig) => {
  const kind = fig.dataset.k, shot = $('.shot', fig), first = NOTES.find((n) => n.id === 'cicada');
  let run = 0, held = 0;
  const parts = { title: '<h3>FIELD NOTES</h3>', plate: `<svg class="spec" viewBox="0 0 300 230" preserveAspectRatio="xMidYMid slice" aria-hidden="true"><g transform="translate(46 16)">${specimen(first.latin, 210, 200)}</g></svg>`, r1: line(NOTES[0]), r2: line(NOTES[1]), r3: line(NOTES[2]) };
  const where = () => {
    const w = shot.clientWidth, h = shot.clientHeight, p = 22, t = 56, r = Math.min(78, h * 0.13), g = 12, y3 = h - p - r, all = (y, hh) => ({ x: p, y, w: w - p * 2, h: hh });
    return { title: all(p, t), plate: all(p + t + g, y3 - (r + g) * 2 - (p + t + g) - g), r1: all(y3 - (r + g) * 2, r), r2: all(y3 - r - g, r), r3: all(y3, r) };
  };
  async function grow(hold) {
    const me = ++run; shot.className = 'shot';
    shot.innerHTML = `${Object.entries(parts).map(([k, v]) => `<div class="part ${{ plate: 'pic', title: '' }[k] ?? 'row'}" data-k="${k}">${v}</div>`).join('')}<hy-mitosis></hy-mitosis>`;
    const at = where(), m = $('hy-mitosis', shot);
    for (const [k, r] of Object.entries(at)) $(`[data-k="${k}"]`, shot).style.cssText = `left:${r.x}px;top:${r.y}px;width:${r.w}px;height:${r.h}px`;
    m.start(at, { quiet: true });
    for (let i = 0; i < 4; i++) { await wait(i ? 260 : 380); if (me !== run) return; m.stage(); }
    if (hold) { const b = document.createElement('button'); b.type = 'button'; b.className = 'press'; b.setAttribute('aria-label', 'Waiting. Let the notes arrive'); b.onclick = () => { b.remove(); land(m, me); }; shot.append(b); return; }
    await wait(500); land(m, me);
  }
  async function land(m, me) { for (const k of Object.keys(parts)) { if (me !== run) return; $(`[data-k="${k}"]`, shot).classList.add('on'); m.land(k); await wait(110); } }
  function failed() {
    const why = GONE[$('#why').value] ?? GONE.Failed, art = PICTURES[why.art];
    run++; shot.className = `shot gone${art ? ' has' : ''}`; shot.setAttribute('data-theme', 'dark'); shot.style.setProperty('--art', art ? `url(${art})` : 'none');
    shot.innerHTML = `${art ? '' : `<svg class="husk" viewBox="0 0 200 200" aria-hidden="true"><path d="${cellPath(why.art, 200, 200)}"/><circle cx="100" cy="100" r="5"/></svg>`}<div class="say"><h3>${why.said}</h3><hy-cells size="large" mute><button data-form="primary">${why.way}</button></hy-cells></div>`;
    $('hy-cells', shot).addEventListener('click', (e) => { if (e.target.closest('button')) { shot.removeAttribute('data-theme'); grow(false); } });
  }
  function empty() {
    run++; held = 0; shot.className = 'shot';
    const w = shot.clientWidth - 44, h = shot.clientHeight - 44 - 68, places = NOTES.slice(0, 12), at = tray(places.map((n) => n.latin || n.id), 3, w, h);
    shot.innerHTML = `<h3 class="ttl2">FIELD NOTES</h3><svg class="tray" viewBox="0 0 ${w} ${h}" width="${w}" height="${h}">${at.map((c, i) => `<g data-i="${i}"><path class="well" d="${c.d}"/><g class="bug spec" transform="translate(${c.x - 31} ${c.y - 31})">${specimen(places[i].latin || places[i].id, 62, 62)}</g><path class="plus" d="M${c.x - 11} ${c.y}h22M${c.x} ${c.y - 11}v22"/></g>`).join('')}</svg>`;
    const svg = $('.tray', shot), cells = $$('g[data-i]', svg);
    const next = () => cells.forEach((g, i) => { g.classList.toggle('full', i < held); g.classList.toggle('next', i === held); if (i === held) { g.setAttribute('role', 'button'); g.setAttribute('tabindex', '0'); g.setAttribute('aria-label', held ? 'Add another note' : 'Add the first note'); } else for (const a of ['role', 'tabindex', 'aria-label']) g.removeAttribute(a); });
    const add = (g) => { if (!g?.classList.contains('next')) return; const on = document.activeElement === g; held++; next(); voice('commit'); if (on) cells[held]?.focus(); };
    svg.addEventListener('click', (e) => add(e.target.closest('g[data-i]')));
    svg.addEventListener('keydown', (e) => { if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); add(e.target.closest('g[data-i]')); } });
    next();
  }
  const set = { failed, empty, waiting: () => grow(true) }[kind];
  if (kind === 'failed') $('#why').addEventListener('hy-change', () => failed());
  // Back to nothing once it is out of sight, and drawn again when it returns, so a page at rest draws nothing.
  let seen = false, width = 0;
  new IntersectionObserver(([e]) => { if (e.isIntersecting && !seen) { seen = true; shot.removeAttribute('data-theme'); set(); } else if (!e.isIntersecting && seen) { seen = false; run++; shot.innerHTML = ''; } }).observe(shot);
  new ResizeObserver(([e]) => { const w = Math.round(e.contentRect.width); if (width && w !== width && seen) { shot.removeAttribute('data-theme'); set(); } width = w; }).observe(shot);
});

/* ---- voice: sound above, touch below, drawn from the same data that plays */
const traces = $('#traces'), ids = Object.keys(events);
ids.forEach((id, i) => { const b = document.createElement('button'); b.type = 'button'; b.dataset.id = id; b.innerHTML = '<canvas aria-hidden="true"></canvas><b></b>'; b.lastChild.textContent = events[id].name; b.title = events[id].about; b.onclick = () => { voice(id, { force: true }); b.classList.add('hit'); play(b, id); }; b.onkeydown = (e) => { const d = { ArrowRight: 1, ArrowLeft: -1 }[e.key]; if (d) { e.preventDefault(); traces.children[(i + d + ids.length) % ids.length].focus(); } }; traces.append(b); });
const wave = {};
function trace(b, id, head = 2) {
  const c = $('canvas', b), d = Math.min(devicePixelRatio || 1, 2), w = c.clientWidth, h = c.clientHeight; if (!w) return;
  if (c.width !== Math.round(w * d) || c.height !== Math.round(h * d)) { c.width = Math.round(w * d); c.height = Math.round(h * d); }
  const g = c.getContext('2d'), s = (wave[id] ??= render(id, 11025)), css = getComputedStyle(document.documentElement), inkc = css.getPropertyValue('--hy-ink').trim(), hot = css.getPropertyValue('--hy-accent-ink').trim(), SPAN = 0.5 * 11025, H = h * 0.74;
  g.setTransform(d, 0, 0, d, 0, 0); g.clearRect(0, 0, w, h);
  /* time runs down the strip, 3px a stroke */
  for (let y = 0; y < H; y += 3) { const a = Math.floor((y / H) * SPAN), z = Math.floor(((y + 3) / H) * SPAN); let m = 0; for (let k = a; k < z && k < s.length; k++) m = Math.max(m, Math.abs(s[k])); const L = Math.max(1, Math.min(1, m ** 0.6 * 1.35) * w); g.fillStyle = y / H < head && head < 2 ? hot : inkc; g.globalAlpha = m < 0.002 ? 0.22 : 1; g.fillRect((w - L) / 2, y, L, 1.6); }
  g.globalAlpha = 1; g.fillStyle = inkc;
  for (const [t, , f] of events[id].haptic) { const bh = Math.max(4, h * 0.2 * f), x = (t / 0.16) * w * 0.8; g.fillRect(x, h - bh, Math.max(3, w * 0.13), bh); }
}
const drawTraces = () => $$('button', traces).forEach((b) => trace(b, b.dataset.id));
function play(b, id) { const t0 = performance.now(), go = () => { const k = (performance.now() - t0) / 500; if (k >= 1 || calm()) { b.classList.remove('hit'); trace(b, id); return; } trace(b, id, k); requestAnimationFrame(go); }; go(); }
new ResizeObserver(drawTraces).observe(traces);

/* ---- colour */
const css = (n) => getComputedStyle(document.documentElement).getPropertyValue(n).trim();
const STRATA = [['Silica', '--color-palette-matter-silica', 7, 'words, and paper'], ['Silicon', '--color-palette-matter-silicon', 5, 'second voice'], ['Radium', '--color-provenance-native', 13, 'made here'], ['Alien', '--color-provenance-cloud', 6, 'came from elsewhere'], ['Oxide violet', '--color-palette-accent-violet', 17, 'press this'], ['Carnelian', '--color-palette-signal-danger', 5, 'needs you'], ['Olivine', '--color-palette-signal-success', 5, 'on, and right'], ['Scribe', '--color-palette-matter-scribe', 4, 'lines'], ['Pad', '--color-palette-matter-pad', 4, 'pressed'], ['Die', '--color-palette-matter-die', 5, 'controls'], ['Wafer', '--color-palette-matter-wafer', 6, 'panes'], ['Black silicon', '--color-palette-matter-black-silicon', 12, 'the ground']];
STRATA.forEach(([n, v, th, use]) => { const hex = css(v).toUpperCase(), b = document.createElement('button'); b.type = 'button'; b.style.cssText = `--th:clamp(${th * 6.4}px, ${th * 0.92}vw, ${th * 14}px);--bg:${v.includes('violet') ? 'linear-gradient(175deg,#A593FF,#8E7BFF 45%,#7867E6)' : hex};--fg:${contrast(hex, '#07070a') > contrast(hex, '#ece8e4') ? '#07070a' : '#ece8e4'}`; b.innerHTML = '<b></b><span></span>'; b.firstChild.textContent = n.toUpperCase(); const s = b.lastChild; s.textContent = `${use}  ${hex}`; b.setAttribute('aria-label', `Copy ${n}, ${hex}`); b.onclick = () => { voice('commit'); const back = () => setTimeout(() => { s.textContent = `${use}  ${hex}`; }, 1100); navigator.clipboard?.writeText(hex).then(() => { s.textContent = 'Copied'; back(); }, () => { s.textContent = hex; back(); }); }; $('#strata').append(b); });
/* Machado 2009, as a filter over the page. color-interpolation-filters is linear by default, which is what it wants. */
const EYES = { 'No red': VISION.protan, 'No green': VISION.deutan, Grey: [[0.2126, 0.7152, 0.0722], [0.2126, 0.7152, 0.0722], [0.2126, 0.7152, 0.0722]] };
$('#visions').innerHTML = Object.entries(EYES).map(([n, m], i) => `<filter id="eye${i}" x="0" y="0" width="100%" height="100%"><feColorMatrix values="${m.map((r) => `${r.join(' ')} 0 0`).join(' ')} 0 0 0 1 0"/></filter>`).join('');
$('#eyes').addEventListener('hy-change', (e) => { const i = Object.keys(EYES).indexOf(e.detail.value), f = i < 0 ? '' : `url(#eye${i})`; $$('main > section, footer').forEach((s) => { s.style.filter = f; }); });
const ACC = [['Violet', null, '#8E7BFF'], ['Radium', '#CCEC75'], ['Clay', '#E08A5B'], ['Ink', '#ECE8E4'], ['Rose', '#FF7FA8'], ['Lagoon', '#2BB6A3']], acc = $('#accents');
const pick = (b, hex) => { $$('button', acc).forEach((x) => x.setAttribute('aria-pressed', String(x === b))); setAccent(hex); };
ACC.forEach(([n, hex, showHex], i) => { const b = document.createElement('button'); b.type = 'button'; b.setAttribute('aria-label', n); b.setAttribute('aria-pressed', String(i === 0)); b.innerHTML = `<svg viewBox="0 0 62 58"><path fill="${showHex ?? hex}" d="${cellPath(n, 62, 58)}"/></svg>`; b.onclick = () => { voice('detent', { step: i }); pick(b, hex); }; acc.append(b); });
{ const l = document.createElement('label'); l.innerHTML = `<svg viewBox="0 0 62 58"><path fill="none" stroke-dasharray="3 4" d="${cellPath('Any', 62, 58)}"/><path d="M31 22V36M24 29H38" style="stroke:var(--hy-ink);stroke-width:2"/></svg><input type="color" id="anyAccent" value="#8e7bff" aria-label="Any colour">`; $('input', l).oninput = (e) => { pick(null, e.target.value); $('path', l).setAttribute('fill', e.target.value); }; acc.append(l); }

/* ---- themes: seven choices in a flat file, grown on the spot */
{
  const THEMES = /*{themes}*/ [], band = $('#themes'), all = $('#gAll'), fill = (el, names, on) => { el.replaceChildren(...names.map((n) => { const b = document.createElement('button'); b.textContent = n; b.setAttribute('aria-checked', String(n === on)); return b; })); if (el.isConnected) el.connectedCallback(); };
  const title = (s) => s[0].toUpperCase() + s.slice(1), wells = { accent: $('#gAccent'), matter: $('#gMatter') };
  let t = { ...THEMES[0] };
  fill($('#gThemes'), THEMES.map((x) => x.name), t.name); fill($('#gBody'), Object.keys(SPECIES).map(title), title(t.species));
  const paint = (k, hex) => { const p = $('path', wells[k].parentElement); p.setAttribute('d', cellPath(title(k), 62, 58)); p.setAttribute('fill', hex); wells[k].value = hex; };
  const wear = () => {
    const v = wearTheme(t, band), note = $('#gMoved');
    if (all.cells[0].getAttribute('aria-pressed') === 'true') wearTheme(t);
    note.replaceChildren();
    const say = (words) => note.append(words), chip = (hex) => { const i = document.createElement('i'); i.style.background = hex; note.append(i); };
    if (!v.ok) { say(v.problems[0]); return; }
    const c = v.grown.changes[0];
    if (c) { chip(c.from); chip(c.to); say(c.what === 'accent' ? `Moved. It ${c.why}` : `${c.what.endsWith('dark') ? 'Lighter in dark' : 'Darker in light'}, so it can be seen`); }
    $('#wornName').textContent = t.name;
  };
  const show = () => { paint('accent', t.accent); paint('matter', t.matter ?? '#6b6b78'); $('#gBody').value = title(t.species); $('#gSize').value = String([40, 48, 56].reduce((a, b) => (Math.abs(b - (t.size ?? 48)) < Math.abs(a - (t.size ?? 48)) ? b : a))); $('#gTribe').value = t.organism ?? ''; wear(); };
  const edit = (part) => { Object.assign(t, part); if (THEMES.some((x) => x.name === t.name)) { t.name = 'Yours'; $('#gThemes').value = ''; $$('button', $('#gThemes')).forEach((b) => b.setAttribute('aria-checked', 'false')); $('#gThemes').draw(); } wear(); };
  $('#gThemes').addEventListener('hy-change', (e) => { t = { ...THEMES.find((x) => x.name === e.detail.value) }; show(); });
  $('#gBody').addEventListener('hy-change', (e) => edit({ species: e.detail.value.toLowerCase() }));
  $('#gSize').addEventListener('hy-change', (e) => edit({ size: Number(e.detail.value) }));
  for (const k of ['accent', 'matter']) wells[k].oninput = (e) => { paint(k, e.target.value); edit({ [k]: e.target.value }); };
  $('#gTribe').oninput = (e) => edit({ organism: e.target.value.toLowerCase().replace(/[^\w-]+/g, '-').replace(/^-+|-+$/g, '') || 'hyle' });
  all.addEventListener('hy-change', (e) => { if (e.detail.on) wearTheme(t); else wearTheme(null); });
  $('#gCopy').onclick = async () => { try { await navigator.clipboard.writeText(`${JSON.stringify(t, null, 2)}\n`); voice('cell-divides'); $('#gMoved').textContent = 'Copied'; } catch { voice('failed'); $('#gMoved').textContent = JSON.stringify(t); } };
  show();
}

/* ---- worlds: a slot, dormant until it is filled */
const wc = $('#worldCell'), world = () => { const w = wc.clientWidth, h = wc.clientHeight; if (!w) return; wc.setAttribute('viewBox', `0 0 ${w} ${h}`); $('path', wc).setAttribute('d', cellPath('Worlds', w * 1.04, $('#worlds h2').offsetTop - 28 + h * 0.32)); $('path', wc).setAttribute('transform', `translate(${w * 0.18} ${-h * 0.32})`); };
new ResizeObserver(world).observe($('#worlds'));
document.addEventListener('hy-theme', () => { drawTraces(); drawName(); });
drawTraces(); mark();
if (/[?&#]debug/.test(location.href)) window.__hyle = { wall, mito, under };
}
