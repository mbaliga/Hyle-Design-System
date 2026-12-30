import { HyControl } from './control.js';
export declare class HyCells extends HyControl {
    static observedAttributes: string[];
    private seen?;
    private first;
    private slept;
    private svg;
    private shift;
    private acting;
    private actedAt;
    private pressed;
    private squeeze;
    private grown;
    private grownAt;
    private anchor;
    private dividing;
    private working;
    private raf;
    private last;
    private ro?;
    private ready;
    get cells(): HTMLButtonElement[];
    connectedCallback(): void;
    private reworn;
    disconnectedCallback(): void;
    attributeChangedCallback(): void;
    protected refresh(): void;
    protected focal(): HTMLButtonElement | undefined;
    protected refuse(): void;
    formResetCallback(): void;
    formStateRestoreCallback(was: string | FormData): void;
    private noticed;
    /** Reads the buttons again. It runs by itself when they change. */
    dress(): void;
    private get picked();
    private tally;
    /** The chosen tile's `value`, or its words. For a choice of any, `values` has them all. */
    get value(): string;
    set value(v: string);
    get values(): string[];
    set values(v: string[]);
    private deed;
    /** Carry the act out once, from the press. Under 100ms to start, 300ms in all. */
    private perform;
    private dead;
    private choose;
    private tell;
    private act;
    private key;
    /** The bud divides into the choices it held. */
    private menu;
    /** Arrive as one cell and divide into the group: 280ms, once. */
    grow(anchor?: number): void;
    /** A lone cell divides while a promise runs, then closes. */
    work<T>(job: Promise<T>): Promise<T>;
    /** On a narrow screen a row draws in; if that is not enough and it asked to, it stands up. */
    private fold;
    private kick;
    private frame;
    private put;
    private marks;
    draw(): void;
}
