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
    on: string;
    ink: string;
}
/** One colour in, a readable set out: 4.5:1 for words on it and in it, 3:1 for the fill against the ground. */
export declare function accentRamp(accent: string, theme: 'dark' | 'light'): Accent;
export {};
