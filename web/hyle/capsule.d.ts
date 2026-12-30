/**
 * <hy-capsule>: a text field. Wraps your own <input>, so forms and autofill work as usual.
 *
 *   <hy-capsule hint="Letters only"><input required pattern="[A-Za-z ]+" placeholder="Name"></hy-capsule>
 *
 * It reads the input's own validity. Set `check` to a function returning a hint to add a rule.
 */
export declare class HyCapsule extends HTMLElement {
    check?: (value: string) => string | null;
    private input;
    private cap;
    private hint;
    private was;
    connectedCallback(): void;
    get value(): string;
    set value(v: string);
    /** Marks an empty required field too. Returns true when the field can go. */
    report(): boolean;
    settle(strict?: boolean): void;
}
/**
 * <hy-select>: the badge and arrows stay still and the list runs behind them.
 *   <hy-select label="Title" options="Mr.,Mrs.,Dr."></hy-select>
 * Short lists stop at their ends; more than eight options loop, four rows either side.
 */
export declare class HySelect extends HTMLElement {
    private cap;
    private btn;
    private pop;
    private hint;
    private list;
    private rows;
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
    get loops(): boolean;
    get value(): string;
    set value(v: string);
    connectedCallback(): void;
    report(): boolean;
    private get h();
    private get row();
    private mod;
    private clamp;
    /** The copy of the chosen row nearest to where the list is now. */
    private near;
    private settle;
    private show;
    private hide;
    private kick;
    private frame;
    private paint;
    private key;
}
/** <hy-switch on loss>Label</hy-switch>. `loss`: off is itself a bad outcome, so off shows carnelian. */
export declare class HySwitch extends HTMLElement {
    private cap;
    connectedCallback(): void;
    get on(): boolean;
    set on(v: boolean);
    private flip;
    private settle;
}
/** One large question. Resolves true only on the filled answer. */
export declare function confirmSheet(question: string, yes?: string, no?: string): Promise<boolean>;
