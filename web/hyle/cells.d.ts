import { HyControl } from './control.js';
/**
 * <hy-cells>: buttons as one tissue. Put real <button>s inside.
 *
 *   <hy-cells><button data-form="primary">Publish</button></hy-cells>
 *   <hy-cells choice="one" label="Range"><button>Day</button><button aria-checked="true">Week</button></hy-cells>
 *
 * data-act    send | back | copy | join | reduce | find | share | keep | remove
 *             the body shows what the press will do, in squares and circles (a button on its own)
 * data-form   primary | more | open | dormant   (none: acts now)
 * data-where  local | cloud                     where the work will run, said before the press
 * choice      one | any                         the chosen tile is filled, its name set in contrast
 * shape       square | capsule                  the outside. Without it, a choice is a capsule and actions are square
 * size        large                             64 high in place of 48
 * organism    another tissue from the same rule, one per app
 *
 * A button on its own is the button you wrote: in a form it submits, unless its type says otherwise. A choice goes with its
 * form: name, required and disabled work as on a <select>, `value` can be set before its tiles are there, and a tile's own
 * `value` is sent in place of its words when it has one. The words, `disabled` and every data- attribute can change at any time, and what is in a
 * button stays where it was put. A group that does not fit draws in, and then stands up.
 *
 * Fires input, change and hy-change with { value, label, on } from a choice, hy-pick with { value, label } from a menu. A menu entry may
 * be "value=Label".
 */
export interface HyCells {
    choice: string;
    label: string;
    hint: string;
    shape: string;
    size: string;
    organism: string;
    variance: string;
    fill: boolean;
    mute: boolean;
}
export declare class HyCells extends HyControl {
    static observedAttributes: string[];
    private svg;
    private seen?;
    private first;
    private known;
    private wanted?;
    private lost;
    private note?;
    private hear?;
    private shift;
    private acting;
    private actedAt;
    private pressed;
    private squeeze;
    private grown;
    private grownAt;
    private anchor;
    /** Work that runs, for each button, and how far each has split for it. */
    private jobs;
    private halves;
    private died?;
    private hit?;
    private cue?;
    private last;
    private ro?;
    private ready;
    private shutMenu?;
    /** The button a menu came out of, and what it held then. */
    private from?;
    private held?;
    get opened(): boolean;
    private scrolls;
    /** Too wide for its place, as last measured. */
    over: boolean;
    get cells(): HTMLButtonElement[];
    /** Those that show. An app may hide a tile with `hidden`, a class or v-show: it is not drawn, and no key goes to it. */
    private get seenCells();
    get many(): boolean;
    connectedCallback(): void;
    private reword;
    disconnectedCallback(): void;
    private begin;
    private get extent();
    private fitted;
    private later;
    loosen(how: 'data-tight' | 'data-col' | null): void;
    look(): void;
    /** A menu opens under the start of its button, never off the side of the screen, and above when there is more room there. */
    place(): void;
    /** What is needed is said under the group, as wide as its place allows, and the page makes room for all of it. */
    private speak;
    attributeChangedCallback(k: string, _: string | null, v: string | null): void;
    protected refresh(): void;
    protected focal(): HTMLButtonElement | undefined;
    protected refuse(): void;
    /** ARIA has no word for a group that needs an answer, so it is said beside its name, until it is said as a fault. */
    private ask;
    /** Said to a screen reader, and shown to nobody. */
    private say;
    private forgive;
    /** A reset takes the fault away until the form is sent again. */
    private pardon;
    private start;
    formResetCallback(): void;
    formStateRestoreCallback(was: string | FormData): void;
    /** Chosen tiles were taken away. An app that loads its tiles again puts new ones in their place, so the choice waits for them. */
    private miss;
    private noticed;
    /** Reads the buttons again. It runs by itself when they change. What is in a button is never moved, only a light is added before it. */
    dress(): void;
    /** Tab stops at the chosen tile, or at the first that can be reached when that one is off. */
    private rove;
    private mode;
    /** A chosen tile can be written either way, and `choice` can change. What is kept is the one that is right for it. */
    private sort;
    private get picked();
    private tally;
    /** The chosen tile's `value`, or its words. For a choice of any, `values` has them all. */
    get value(): string;
    set value(v: string | number | readonly (string | number)[] | null);
    get values(): string[];
    set values(v: string[]);
    private pick;
    /** Marks what was asked for. It is remembered until a tile for it arrives, because a value is often set before its tiles are. */
    private take;
    /** What the body will show. A word it does not know, or a name on more than one line, gets the plain body. */
    private deed;
    /** Carry the act out once, from the press. Under 100ms to start, 300ms in all. */
    private perform;
    private asleep;
    /** Work runs from this button. One that stands alone may have been replaced since the work began. */
    private works;
    private fell;
    private dead;
    private choose;
    private tell;
    private act;
    private get rtl();
    private key;
    /** The bud divides into the choices it held. */
    private menu;
    /** Arrive as one cell and divide into the group: 280ms, once. */
    grow(anchor?: number): void;
    /** The button that was pressed divides while a promise runs, then closes, and cannot be pressed again until it does. If the promise fails, it says so until the next press. In a group, `on` names another button. */
    work<T>(job: Promise<T>, on?: HTMLButtonElement | null): Promise<T>;
    private kick;
    /** One frame of whatever is moving. Returns true while there is more to come. */
    step(now: number): boolean;
    /** `col`: a column is the same tissue with its two directions swapped. `turn`: right to left, seen in a mirror. */
    private put;
    private marks;
    draw(): void;
    /** Measures now, and hands back the drawing to be done once everything else has been measured. */
    plan(): (() => void) | undefined;
}
