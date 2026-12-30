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
 * Fires hy-change with { value } from a choice, hy-pick with { value } from a menu.
 */
export declare class HyCells extends HTMLElement {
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
    /** Call after adding or removing buttons. */
    dress(): void;
    get value(): string;
    set value(name: string);
    private deed;
    /** Carry the act out once, from the press. Under 100ms to start, 300ms in all. */
    private perform;
    private dead;
    private choose;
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
