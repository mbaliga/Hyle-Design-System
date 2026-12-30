/**
 * Acts: what a button is about to do, in plain geometry. One rule makes every one of them:
 *
 *   The square is the thing. The round part is what happens to it.
 *
 *   send    its right end is round               it goes out that way
 *   back    its left end is round                it comes back that way
 *   copy    a second square, rounded where it leaves
 *   join    a round end sits in a round hollow   two become one
 *   reduce  its right end runs down small        much becomes little
 *   find    a disc and a bar                     a lens and its handle
 *   share   one round outlet for each way out    the outlets become the choices
 *   keep    a disc inside the square             it is held
 *   remove  a disc bitten out of the square      it is let go
 *
 * They come in opposites: send and back, copy and join, keep and remove, reduce and share.
 * Geometry only, no DOM. `u` runs 0..1 through the press; 0 and 1 are both at rest, and nothing moves further than
 * a quarter of the height.
 */
export type Act = 'send' | 'back' | 'copy' | 'join' | 'reduce' | 'find' | 'share' | 'keep' | 'remove';
export interface Part {
    d: string;
    kind: 'body' | 'twin' | 'part' | 'glass' | 'held' | 'loose';
    opacity: number;
}
export declare const ACTS: Act[];
export declare function act(verb: Act, w: number, h: number, u?: number, held?: number): Part[];
