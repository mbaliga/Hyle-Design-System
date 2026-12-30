import { pack } from './voice-pack.js';

/** Sound and touch, from the same pack HAfx Studio and Android read. Sound is off until someone turns it on. */
export interface VoiceEvent {
  name: string; about: string; voice: string;
  /** [seconds, primitive, strength] */
  haptic: [number, string, number][];
  /** [start, attack, decay, Hz (0 is noise), gain, filter Hz (negative is low-pass)] */
  audio: number[][];
}
export type Pack = Record<string, VoiceEvent>;
export const events: Pack = pack as Pack;

const KEY = 'hyle-sound';
let sound = false;
let touch = true;
let ctx: AudioContext | null = null;
let gestured = false;
const made = new Map<string, AudioBuffer>();

try { sound = localStorage.getItem(KEY) === 'on'; } catch { /* private window */ }
if (typeof addEventListener === 'function') addEventListener('pointerdown', () => { gestured = true; if (sound) wake(); }, { capture: true, passive: true });

function wake(): AudioContext | null {
  try {
    ctx ??= new AudioContext({ latencyHint: 'interactive' });
    if (ctx.state === 'suspended') void ctx.resume();
    return ctx;
  } catch { return null; }
}

export const soundOn = () => sound;
export function setSound(on: boolean) {
  sound = on;
  try { localStorage.setItem(KEY, on ? 'on' : 'off'); } catch { /* private window */ }
  if (on) wake();
  if (typeof document !== 'undefined') document.dispatchEvent(new CustomEvent('hy-sound', { detail: { on } }));
}
export const touchOn = () => touch;
export function setTouch(on: boolean) { touch = on; }

/** The samples of one event, worked out once. Exported so a page can draw what it plays. */
export function render(id: string, rate = 44100): Float32Array {
  const e = events[id], end = Math.max(...e.audio.map((a) => a[0] + a[1] + a[2])) + 0.01, out = new Float32Array(Math.ceil(end * rate));
  let seed = 1;
  for (const [at, attack, decay, hz, gain, cut] of e.audio) {
    const from = Math.floor(at * rate), n = Math.floor((attack + decay) * rate);
    const k = cut ? 1 - Math.exp((-2 * Math.PI * Math.abs(cut)) / rate) : 1;
    let low = 0;
    for (let i = 0; i < n && from + i < out.length; i++) {
      const t = i / rate, env = t < attack ? t / attack : (1 - (t - attack) / decay) ** 2;
      let s: number;
      if (hz) s = Math.sin(2 * Math.PI * hz * t); else { seed = (Math.imul(seed, 1664525) + 1013904223) | 0; s = seed / 2147483648; }
      if (cut) { low += (s - low) * k; s = cut < 0 ? low : s - low; }
      out[from + i] += s * gain * env;
    }
  }
  return out;
}

const SCALE = [0, 2, 4, 7, 9, 12, 14, 16];

/** Play one event. `step` walks a five-note scale, so moving through a menu climbs and falls. `force` is for a press that asks to hear it. */
export function voice(id: string, opt: { step?: number; force?: boolean } = {}) {
  const e = events[id];
  if (!e) return;
  if (touch && gestured && typeof navigator !== 'undefined' && navigator.vibrate) {
    const p: number[] = [];
    let at = 0;
    for (const [t, , s] of e.haptic) { const ms = Math.round(t * 1000); if (p.length) p.push(Math.max(8, ms - at)); const len = Math.round(4 + s * 14); p.push(len); at = ms + len; }
    try { navigator.vibrate(p); } catch { /* not allowed here */ }
  }
  if (!(sound || opt.force) || !gestured) return;
  const c = wake();
  if (!c) return;
  let b = made.get(id);
  if (!b) { const d = render(id, c.sampleRate); b = c.createBuffer(1, d.length, c.sampleRate); b.getChannelData(0).set(d); made.set(id, b); }
  const s = c.createBufferSource(), g = c.createGain();
  s.buffer = b;
  if (opt.step !== undefined) s.playbackRate.value = 2 ** (SCALE[((opt.step % 8) + 8) % 8] / 12);
  g.gain.value = 0.9;
  s.connect(g).connect(c.destination);
  s.start();
}
