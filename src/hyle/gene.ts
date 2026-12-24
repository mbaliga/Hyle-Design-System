/**
 * The gene. A cell's shape comes from its name and its organism, never from position, time
 * or chance, so the same button has the same face on every screen and in every port.
 * scripts/test-hyle.mjs holds the test vectors a Kotlin or Swift port must match.
 */
export interface Gene {
  seed: number;
  /** One number per corner, -1..1. */
  corners: number[];
  tilt: number;
  bow: number;
  /** Where along the membrane an opening sits, 0..1. */
  mouth: number;
}

/** FNV-1a, 32 bit. */
export function fnv(text: string): number {
  let h = 2166136261 >>> 0;
  for (let i = 0; i < text.length; i++) {
    h ^= text.charCodeAt(i);
    h = Math.imul(h, 16777619) >>> 0;
  }
  return h >>> 0;
}

/** Mulberry32. */
export function mulberry(seed: number): () => number {
  let a = seed >>> 0;
  return () => {
    a = (a + 0x6d2b79f5) | 0;
    let t = Math.imul(a ^ (a >>> 15), 1 | a);
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

export function gene(name: string, organism = 'hyle'): Gene {
  const seed = fnv(`${organism}/${name}`);
  const r = mulberry(seed);
  const two = () => r() * 2 - 1;
  return { seed, corners: [two(), two(), two(), two()], tilt: two(), bow: two(), mouth: r() };
}

/** 55% for a cell alone, falling in a straight line to 20% from four in a row. */
export function variance(count: number, alone = 0.55): number {
  const t = Math.max(0, Math.min(1, (count - 1) / 3));
  return alone * (1 + (20 / 55 - 1) * t);
}
