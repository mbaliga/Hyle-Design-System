/** Contrast, colour vision and accent maths. Same figures as scripts/lib/colour.mjs, which the checks use. */
type RGB = [number, number, number];
export declare const rgb: (hex: string) => RGB;
export declare const hex: (c: number[]) => string;
export declare function contrast(a: string, b: string): number;
/** Machado, Oliveira and Fernandes 2009, severity 1.0, in linear sRGB. */
export declare const VISION: Record<string, number[][]>;
export declare const seenAs: (h: string, v: string) => string;
export declare function oklab(h: string): RGB;
export declare function unlab(L: number, a: number, b: number): string;
export declare function apart(a: string, b: string): number;
export interface Accent {
    base: string;
    lit: string;
    shade: string;
    top: string;
    foot: string;
    held: string;
    on: string;
    ink: string;
}
/**
 * One colour in, a readable set out. On a dark ground the fill is the colour itself, lit from above: a bright top edge and
 * a deep foot. On a light ground the fill is the same colour taken down until white can be read on it, because a pale fill
 * cannot stand on white by itself.
 */
export declare function accentRamp(accent: string, theme: 'dark' | 'light'): Accent;
export {};
