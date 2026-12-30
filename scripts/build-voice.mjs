// Writes the Hyle sound and touch pack, one source for three readers:
//   voice/hyle.registry.json      HAfx Studio opens this as a RegistryIndex; the web player reads the same file
//   src/hyle/voice-pack.ts        the same data for the web build
//   .../cells/HyleVoicePack.kt    the touch half for Android
// Nothing to install: node scripts/build-voice.mjs   (--check fails if the files are out of date)
import { readFileSync, writeFileSync, mkdirSync } from 'node:fs';
import { join, dirname } from 'node:path';
import { root } from './lib/tokens.mjs';

// HAfx's own modal synthesiser (core/design/ModalSynth.kt), so a material sounds the same in both.
const RATIO = [1, 2.04, 3.18, 4.42, 5.78, 7.22];
const MATERIAL = {
  glass: { stiffness: 0.95, density: 0.4, damping: 0.12, brightness: 0.95 },
  metal: { stiffness: 0.9, density: 0.6, damping: 0.07, brightness: 0.85 },
  stone: { stiffness: 0.42, density: 0.95, damping: 0.72, brightness: 0.3 },
  sand: { stiffness: 0.6, density: 0.5, damping: 0.95, brightness: 0.8 },
  ferrofluid: { stiffness: 0.22, density: 0.62, damping: 0.66, brightness: 0.12 },
};
const n = (v, d = 4) => +v.toFixed(d);
const fundamental = (m) => 120 * Math.exp((Math.min(1.2, m.stiffness * 0.8 + (1 - m.density) * 0.4) / 1.2) * Math.log(1400 / 120));

/** One strike. `ring` caps the tail in seconds: a transient stays inside 120ms. */
function strike(voice, { at = 0, pitch = 1, gain = 0.5, ring = 0.11, modes = 4 } = {}) {
  const m = MATERIAL[voice], f0 = fundamental(m) * pitch, fall = 0.45 + m.brightness * 0.5, raw = [];
  for (let i = 0; i < modes; i++) raw.push({ f: f0 * RATIO[i], d: Math.max(0.012, ring / (1 + i * (1.2 - m.brightness * 0.6))), a: fall ** i });
  const sum = raw.reduce((s, x) => s + x.a, 0), out = [];
  for (const x of raw) if (x.f < 16000) out.push({ type: 'osc', time: n(at), duration: n(0.002 + x.d), waveform: 'SINE', frequencyHz: n(x.f, 1), gain: n((x.a / sum) * gain), envelope: { attack: 0.002, decay: n(x.d), sustain: 0, release: 0 } });
  // The contact itself: a grain of noise. Sand is nearly all grain.
  const grain = voice === 'sand' ? 0.5 : 0.12 * m.brightness;
  out.push({ type: 'osc', time: n(at), duration: voice === 'sand' ? 0.05 : 0.008, waveform: 'NOISE', frequencyHz: 0, gain: n(grain * gain), envelope: { attack: 0.0005, decay: voice === 'sand' ? 0.048 : 0.007, sustain: 0, release: 0 }, filter: { type: voice === 'stone' || voice === 'ferrofluid' ? 'LOWPASS' : 'HIGHPASS', cutoffHz: voice === 'stone' ? 900 : voice === 'ferrofluid' ? 420 : 3200, resonance: 0.7 } });
  return out;
}
/** Distance: the same strike again, later, duller and quieter. This is how the cloud sounds. */
const distant = (ev) => [0.09, 0.17, 0.27].flatMap((dt, i) => ev.filter((e) => e.waveform === 'SINE').slice(0, 2).map((e) => ({ ...e, time: n(e.time + dt), duration: n(e.duration * 1.6), gain: n(e.gain * [0.34, 0.2, 0.11][i]), envelope: { ...e.envelope, attack: 0.012, decay: n(e.envelope.decay * 1.5) }, filter: { type: 'LOWPASS', cutoffHz: [2400, 1500, 900][i], resonance: 0.7 } })));
const touch = (...steps) => steps.map(([time, primitiveType, scale]) => ({ type: 'primitive', time, primitiveType, scale }));

const EVENTS = [
  ['press', 'Press', 'The control under your finger gives.', 'ferrofluid', touch([0, 'LOW_TICK', 0.5]), strike('ferrofluid', { pitch: 1.7, gain: 0.34, ring: 0.04 })],
  ['commit', 'Commit', 'You meant it.', 'metal', touch([0, 'CLICK', 0.8]), strike('metal', { pitch: 1, gain: 0.42, ring: 0.09 })],
  ['detent', 'Detent', 'One notch along. Steps climb a scale.', 'metal', touch([0, 'TICK', 0.45]), strike('metal', { pitch: 0.75, gain: 0.26, ring: 0.05, modes: 3 })],
  ['toggle-on', 'On', 'Turns clockwise, rises.', 'metal', touch([0, 'QUICK_RISE', 0.5], [0.06, 'TICK', 0.7]), [...strike('metal', { pitch: 0.6, gain: 0.26, ring: 0.05, modes: 3 }), ...strike('metal', { at: 0.055, pitch: 0.9, gain: 0.34, ring: 0.06, modes: 3 })]],
  ['toggle-off', 'Off', 'Turns back, falls.', 'metal', touch([0, 'TICK', 0.6], [0.05, 'QUICK_FALL', 0.45]), [...strike('metal', { pitch: 0.9, gain: 0.26, ring: 0.05, modes: 3 }), ...strike('metal', { at: 0.055, pitch: 0.6, gain: 0.3, ring: 0.06, modes: 3 })]],
  ['work-begins', 'Work begins', 'A dry tap, close by.', 'glass', touch([0, 'LOW_TICK', 0.8]), strike('glass', { pitch: 0.75, gain: 0.34, ring: 0.06 })],
  ['work-deepens', 'Work deepens', 'A knock from further in.', 'stone', touch([0, 'THUD', 0.45]), strike('stone', { pitch: 0.8, gain: 0.55, ring: 0.1 })],
  ['cell-divides', 'A cell divides', 'One becomes two.', 'ferrofluid', touch([0, 'LOW_TICK', 0.4], [0.05, 'LOW_TICK', 0.65]), [...strike('ferrofluid', { pitch: 2.1, gain: 0.3, ring: 0.05 }), ...strike('ferrofluid', { at: 0.045, pitch: 2.8, gain: 0.26, ring: 0.05 })]],
  ['done', 'Done', 'It rings, because it is whole.', 'glass', touch([0, 'TICK', 0.5], [0.07, 'CLICK', 0.75]), [...strike('glass', { pitch: 1, gain: 0.3, ring: 0.1, modes: 3 }), ...strike('glass', { at: 0.07, pitch: 1.5, gain: 0.34, ring: 0.36, modes: 3 })]],
  ['failed', 'Failed', 'It does not ring.', 'stone', touch([0, 'THUD', 0.7], [0.11, 'THUD', 0.7]), [...strike('stone', { pitch: 0.62, gain: 0.6, ring: 0.07 }), ...strike('stone', { at: 0.11, pitch: 0.55, gain: 0.6, ring: 0.08 })]],
  ['needs-you', 'Needs you', 'A knock on the door, once.', 'stone', touch([0, 'CLICK', 0.9], [0.13, 'CLICK', 0.6]), [...strike('stone', { pitch: 1.5, gain: 0.55, ring: 0.06 }), ...strike('stone', { at: 0.13, pitch: 1.5, gain: 0.42, ring: 0.08 })]],
  ['leaves-device', 'Leaves the device', 'The same tap, heard from a distance.', 'glass', touch([0, 'LOW_TICK', 0.8], [0.09, 'LOW_TICK', 0.35]), (() => { const s = strike('glass', { pitch: 0.75, gain: 0.34, ring: 0.06 }); return [...s, ...distant(s)]; })()],
  ['limit', 'Limit reached', 'Sand. It goes no further.', 'sand', touch([0, 'THUD', 0.35], [0.03, 'LOW_TICK', 0.6]), strike('sand', { pitch: 0.5, gain: 0.5, ring: 0.05, modes: 2 })],
];

const registry = {
  version: 1,
  title: 'Hyle',
  entries: EVENTS.map(([id, name, description, voice, haptic, audio]) => ({
    id: `hyle-${id}`, name, author: 'A System of Cells', tags: ['hyle', voice], description,
    pattern: { version: 1, name, tracks: [{ type: 'haptic', id: 'h1', events: haptic }, { type: 'audio', id: 'a1', events: audio }], metadata: { event: id, voice } },
  })),
};
const json = JSON.stringify(registry, null, 1);

const ts = `// Generated by scripts/build-voice.mjs. Do not edit by hand.\nimport type { Pack } from './voice.js';\n\nexport const pack: Pack = ${JSON.stringify(Object.fromEntries(EVENTS.map(([id, name, about, voice, h, a]) => [id, { name, about, voice, haptic: h.map((x) => [x.time, x.primitiveType, x.scale]), audio: a.map((x) => [x.time, x.envelope.attack, x.envelope.decay, x.waveform === 'NOISE' ? 0 : x.frequencyHz, x.gain, ...(x.filter ? [x.filter.type === 'LOWPASS' ? -x.filter.cutoffHz : x.filter.cutoffHz] : [])]) }]))).replace(/\],\["/g, '], ["').replace(/},"/g, '},\n  "')};\n`;

const K = (s) => s.toUpperCase().replace(/-/g, '_');
const kt = `// Generated by scripts/build-voice.mjs. Do not edit by hand.
package com.asystemofcells.hyle.cells

/** One device-tuned pulse: [primitive] is a VibrationEffect.Composition primitive name, [delayMs] is the pause before it. */
data class HyleTouchStep(val primitive: HyleTouch, val scale: Float, val delayMs: Int)

enum class HyleTouch { CLICK, TICK, LOW_TICK, THUD, QUICK_RISE, QUICK_FALL }

/** The Hyle vocabulary, the same thirteen events the web and HAfx Studio read from voice/hyle.registry.json. */
enum class HyleEvent(val id: String, val steps: List<HyleTouchStep>) {
${EVENTS.map(([id, , about, , h]) => { let end = 0; return `    /** ${about} */\n    ${K(id)}(\n        "${id}",\n        listOf(${h.map((x) => { const d = Math.round((x.time - end) * 1000); end = x.time; return `HyleTouchStep(HyleTouch.${x.primitiveType}, ${x.scale}f, ${d})`; }).join(', ')}),\n    ),`; }).join('\n')}
}
`;
const out = { 'voice/hyle.registry.json': json + '\n', 'src/hyle/voice-pack.ts': ts, 'hyle/src/main/java/com/asystemofcells/hyle/cells/HyleVoicePack.kt': kt };
let stale = 0;
for (const [f, text] of Object.entries(out)) {
  const p = join(root, f);
  if (process.argv.includes('--check')) { let now = ''; try { now = readFileSync(p, 'utf8'); } catch { /* missing */ } if (now !== text) { console.error(`out of date: ${f}`); stale = 1; } } else { mkdirSync(dirname(p), { recursive: true }); writeFileSync(p, text); }
}
const long = EVENTS.filter(([id, , , , , a]) => !['done', 'leaves-device'].includes(id) && Math.max(...a.map((e) => e.duration)) > 0.121);
if (long.length) { console.error('a strike runs past 120ms:', long.map((e) => e[0]).join(', ')); stale = 1; }
console.log(`${EVENTS.length} events, ${stale ? 'not ' : ''}ok`);
process.exit(stale);
