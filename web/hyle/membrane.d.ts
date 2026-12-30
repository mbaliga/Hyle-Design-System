/** Geometry only: names and sizes in, SVG path data out. No DOM. */
/** The outside of a group. Square holds states and actions; a capsule holds a value, as every field does. */
export type Shape = 'square' | 'capsule';
/** A vertex: where it is, and how far back its corner starts to turn. An arc corner is a true quarter circle. */
export interface Vertex {
    x: number;
    y: number;
    r: number;
    arc?: boolean;
}
export interface Body {
    d: string;
    from: number;
    to: number;
    length: number;
}
export declare const clamp: (v: number, a: number, b: number) => number;
export declare const n2: (v: number) => number;
/** Hard, but not sharp enough to shimmer on a screen. */
export declare const hard: (unit: number) => number;
export declare function soften(pts: Vertex[]): {
    d: string;
    length: number;
};
/** The outer line of a group, one shape however many cells it holds. */
export declare function frame(w: number, h: number, shape?: Shape, unit?: number, left?: number): {
    d: string;
    length: number;
};
/** Where a group stands while it grows from one cell into its full width. */
export declare function stand(w: number, h: number, grown?: number, anchor?: number): {
    now: number;
    left: number;
};
export interface TissueShape {
    names: string[];
    /** Right edge of each cell but the last, in the group's own units. */
    edges: number[];
    w: number;
    h: number;
    shape?: Shape;
    organism?: string;
    /** How far a seam may lean and bend. 0 is straight, 0.55 is Hyle's own. */
    variance?: number;
    gap?: number;
    /** How far each seam has moved under a press, px. */
    shift?: number[];
    /** 0..1, one cell dividing into the group. */
    grown?: number;
    /** Where the first cell stands before it divides, 0..1 of the width. */
    anchor?: number;
    /** 0..1, a lone cell split down the middle while it works. */
    dividing?: number;
    /** The same for each cell of a group: how far it is split, 0..1. */
    split?: number[];
    /** What corners and leans are measured against: the height, or one cell in a tall column. */
    unit?: number;
}
/**
 * The cells inside a frame. The outside is hard and the same for everyone; only the seams are irregular, and a
 * seam belongs to the two names beside it, so a group looks the same wherever it appears.
 */
export declare function tissue(s: TissueShape): Body[];
/**
 * The join between two controls that work together: a neck whose sides are quarter circles. `hold` runs 0..1, from
 * a thread (they know each other) to a full neck (one is driving the other now). Horizontal, between two round ends
 * of radius r whose centres are `apart` px from each other; the first centre is at 0,0.
 */
export declare function neck(r: number, apart: number, hold: number): string;
/** A free-standing cell, five to seven straight sides with rounded corners: swatches, marks, info buttons. */
export declare function cellPath(name: string, w: number, h: number, organism?: string): string;
/**
 * A tray: places for things, in rows. The outside is one hard square; the walls inside lean by the names beside
 * them, and rows are staggered so three walls meet, never four. An empty place has the same shape as a full one.
 */
export declare function tray(names: string[], cols: number, w: number, h: number, gap?: number, organism?: string): {
    d: string;
    x: number;
    y: number;
}[];
