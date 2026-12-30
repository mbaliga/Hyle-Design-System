/** The ground a part of the page stands on, light or dark, through any shadow roots around it. */
export declare const ground: (el: Element) => "dark" | "light";
/**
 * Every documented attribute is a property as well. React and Vue write the property when an element has one of that name,
 * so none of these names may be used for anything else inside an element. `flags` are on or off.
 */
export declare const reflect: (on: {
    prototype: HTMLElement;
}, names: string[], flags?: string[]) => void;
/** A property the page set before the element was defined lies on top of the real one. It is taken off and set again. */
export declare const lift: (el: HTMLElement) => void;
/** What an element extends. On a server there is no HTMLElement: the file still loads there, and the elements start in the browser. */
export declare const Base: typeof HTMLElement;
declare const SAID: {
    local: string;
    cloud: string;
    open: string;
    dead: string;
    needed: string;
    select: string;
    choose: string;
    yes: string;
    no: string;
    dark: string;
    light: string;
    toLight: string;
    toDark: string;
    system: string;
    working: string;
    done: string;
    loading: string;
    stalled: string;
    failed: string;
    whole: string;
};
/** Every word Hyle says by itself. Set your own at any time, `Object.assign(words, { needed: 'Requis' })`, and what is on the page follows. */
export declare const words: typeof SAID;
/** The gradients, named hy-body, hy-lit and hy-on. A column is drawn turned, so its own are turned back. */
export declare const fills: (id?: string) => string;
/** Points every fill at one theme's gradients. */
export declare const filled: (id: string) => [string, string][];
/** One stylesheet for every element here. Colours are roles (--hy-*) from tokens/theme.json, never values. */
export declare const css: string;
/** Puts gradients in a part of the page, or in its body, under a name, or with null takes them away. */
export declare function hang(id: string, all: HTMLElement[] | null, on?: HTMLElement | null): void;
/** Puts a stylesheet of Hyle's own on the page under a name, changes it, or with null takes it off. A page whose rules allow no <style> gets it another way. */
export declare function dress(id: string, text: string | null, first?: boolean): void;
/** One ground's gradients, in a box of that ground. */
export declare const lamps: (th: "dark" | "light", id?: string) => HTMLElement;
/** Adds the stylesheet and the shared fills: once to the page, and once to each shadow root a control is put in. */
export declare function wear(at?: Node): void;
/** Nothing should move here: the person asked for less motion, or the theme's species holds still. */
export declare const still: (el?: Element) => boolean;
export declare function define(name: string, c: CustomElementConstructor): void;
/** A page brought up to date by comparing it with the server's (Turbo, htmx, Livewire) takes out what the server never sent. This puts it back. */
export declare function mended(el: HTMLElement, whole: () => boolean, mend: () => void): void;
export {};
