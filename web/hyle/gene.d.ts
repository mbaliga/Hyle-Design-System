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
export declare function fnv(text: string): number;
/** Mulberry32. */
export declare function mulberry(seed: number): () => number;
export declare function gene(name: string, organism?: string): Gene;
