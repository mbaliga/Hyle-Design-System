/** FNV-1a, 32 bit. */
export function fnv(text) {
    let h = 2166136261 >>> 0;
    for (let i = 0; i < text.length; i++) {
        h ^= text.charCodeAt(i);
        h = Math.imul(h, 16777619) >>> 0;
    }
    return h >>> 0;
}
/** Mulberry32. */
export function mulberry(seed) {
    let a = seed >>> 0;
    return () => {
        a = (a + 0x6d2b79f5) | 0;
        let t = Math.imul(a ^ (a >>> 15), 1 | a);
        t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
        return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
}
export function gene(name, organism = 'hyle') {
    const seed = fnv(`${organism}/${name}`);
    const r = mulberry(seed);
    const two = () => r() * 2 - 1;
    return { seed, corners: [two(), two(), two(), two()], tilt: two(), bow: two(), mouth: r() };
}
