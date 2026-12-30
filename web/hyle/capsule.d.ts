import { HyControl } from './control.js';
import { Base } from './style.js';
/**
 * <hy-capsule>: a text field. Wraps your own <input>, so forms and autofill work as usual.
 *
 *   <hy-capsule hint="Letters only"><input required pattern="[A-Za-z ]+" placeholder="Name"></hy-capsule>
 *
 * It reads the input's own validity, setCustomValidity included. Set `check` to a function returning a hint to add a rule;
 * the form waits for that rule too. `hint` is said in place of the browser's own words. Nothing is called wrong while it is
 * still being typed: that waits until the field is left, and clears the moment it is right. The input stays
 * where it was put, and can be replaced or added later.
 */
export interface HyCapsule {
    hint: string;
    needed: string;
}
export declare class HyCapsule extends Base {
    private rule?;
    get check(): ((value: string) => string | null) | undefined;
    set check(f: ((value: string) => string | null) | undefined);
    /** With a `check`, a value written by the page has to be judged before the form is. The browser says nothing of it, so it is listened for. */
    private watch;
    private mineToo;
    private watched?;
    private heeded?;
    private mine;
    private fitted;
    private input;
    private note?;
    private was;
    private judged;
    private late;
    private seen?;
    private ro?;
    connectedCallback(): void;
    private root?;
    disconnectedCallback(): void;
    private cleared;
    /** Finds the input, now or when it changes. */
    private adopt;
    get value(): string;
    set value(x: string | number | null);
    /** What the field has to say now: the page's own message first, then `check`, then the browser's rules. */
    private fault;
    /** Marks an empty required field too. Returns true when the field can go. */
    report(): boolean;
    private settling;
    /** Reads the field again. A `check` may write in the field itself; that is not read a second time. */
    settle(strict?: boolean): void;
    private read;
}
/**
 * <hy-select>: the badge and arrows stay still and the list runs behind them.
 *
 *   <hy-select label="Title" options="Mr.,Mrs.,Dr."></hy-select>
 *   <hy-select label="Country" name="country" required><option value="in">India</option><option value="np">Nepal</option></hy-select>
 *   <hy-select label="Unit"><optgroup label="Metric"><option selected>cm</option></optgroup></hy-select>
 *
 * Short lists stop at their ends; more than eight options loop, four rows either side. It goes with its form like a
 * <select>, takes a <label>, and its options, value and disabled can change at any time. A first option with an empty
 * value is the empty choice; without one, there is one called "Select". Fires input, change and hy-change with { value, label }.
 */
export interface HySelect {
    options: string;
    label: string;
    placeholder: string;
    hint: string;
}
export declare class HySelect extends HyControl {
    static observedAttributes: string[];
    private cap;
    private btn;
    private pop;
    private note;
    private hear;
    private list;
    private worth;
    private shut;
    private rows;
    private wanted;
    private marked;
    private at;
    private pos;
    private to;
    private e;
    private eTo;
    private raf;
    private last;
    private open;
    private ticked;
    private drag;
    private typed;
    private typedAt;
    private wheel;
    private id_;
    private seen?;
    private ro?;
    private wide;
    private of;
    private roomUp;
    private roomDown;
    private lift;
    get loops(): boolean;
    get value(): string;
    set value(x: string | number | null);
    private find;
    connectedCallback(): void;
    private reword;
    disconnectedCallback(): void;
    private away;
    private get own();
    private known;
    private built;
    private chosen;
    attributeChangedCallback(name: string, _: string | null, now: string | null): void;
    protected focal(): HTMLButtonElement;
    protected refuse(): void;
    private start;
    formResetCallback(): void;
    formStateRestoreCallback(was: string): void;
    /** What is sent. An option that cannot be chosen, like "Choose a country", is shown and not sent. */
    private get sent();
    /** Marks an empty required choice. Returns true when it can go. */
    report(): boolean;
    /** It was refused, and says so until something is chosen or the form is reset. */
    private wrong;
    private accuse;
    /** Reads the options again, keeping what was chosen if it is still there. */
    protected refresh(): void;
    /** Tell a screen reader which option the list is on. */
    private mark;
    private get h();
    private get row();
    private mod;
    private clamp;
    /** The copy of a row nearest to where the list is now. */
    private near;
    /** From `v`, the next row that can be chosen in a direction; where there is none, where it was. */
    private free;
    private settle;
    private show;
    /** The field and its list go over the page together while the list is open, and its place is kept for it. */
    private up;
    private held;
    private unfollow?;
    private rise;
    private lie;
    private rest;
    private move;
    private hide;
    private kick;
    private frame;
    private paint;
    private key;
}
/**
 * <hy-switch on loss>Label</hy-switch>. `loss`: off is itself a bad outcome, so off shows carnelian.
 * It goes with its form like a checkbox: `name`, `checked` (the same as `on`), and `value` ("on" without one) when it is on.
 * Its words stay where they were put; a <label> or `label` names it when it has none. Fires input, change and hy-change with
 * { on, value, label }.
 */
export interface HySwitch {
    label: string;
    hint: string;
    loss: boolean;
}
export declare class HySwitch extends HyControl {
    static observedAttributes: string[];
    private own?;
    private first;
    private ro?;
    connectedCallback(): void;
    disconnectedCallback(): void;
    /** New words put in the switch may have swept the badge and the disc out. */
    private whole;
    attributeChangedCallback(): void;
    protected focal(): this;
    /** It was refused, and says so until it is on or the form is reset. */
    private wrong;
    protected refuse(): void;
    /** The page's own words in it. */
    private get says();
    formResetCallback(): void;
    formStateRestoreCallback(was: string | null): void;
    get on(): boolean;
    set on(v: boolean);
    get checked(): boolean;
    set checked(v: boolean);
    get value(): string | null;
    set value(v: string | null);
    private flip;
    protected refresh(): void;
    /** The glow round the dot stops at 222 of the drawing's 320 units, whatever the row's width. */
    private reach;
}
/** One large question. Resolves true only on the filled answer. */
export declare function confirmSheet(question: string, yes?: string, no?: string): Promise<boolean>;
