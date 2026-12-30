/** Sound and touch, from the same pack HAfx Studio and Android read. Sound is off until someone turns it on. */
export interface VoiceEvent {
    name: string;
    about: string;
    voice: string;
    /** [seconds, primitive, strength] */
    haptic: [number, string, number][];
    /** [start, attack, decay, Hz (0 is noise), gain, filter Hz (negative is low-pass)] */
    audio: number[][];
}
export type Pack = Record<string, VoiceEvent>;
export declare const events: Pack;
export declare const soundOn: () => boolean;
export declare function setSound(on: boolean): void;
export declare const touchOn: () => boolean;
export declare function setTouch(on: boolean): void;
/** The samples of one event, worked out once. Exported so a page can draw what it plays. */
export declare function render(id: string, rate?: number): Float32Array;
/** Play one event. `step` walks a five-note scale, so moving through a menu climbs and falls. `force` is for a press that asks to hear it. */
export declare function voice(id: string, opt?: {
    step?: number;
    force?: boolean;
}): void;
