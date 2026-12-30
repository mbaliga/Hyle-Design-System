import { Base } from './style.js';
/** Which hints a control already had, with ours added or taken away. */
export declare const describe: (el: Element, id: string, on: boolean) => void;
/** Marks a node as Hyle's own, so that it can be told from the page's. */
export declare const ours: <T extends Element>(e: T) => T;
/** Markup that was copied, or saved and put back, brings Hyle's old nodes with it. They are taken out before new ones are made. */
export declare const tidy: (at: Element, ...told: (Element | null | undefined)[]) => void;
/** True while a point of `el` shows: on the screen, and in everything round it that scrolls or cuts. */
export declare const shows: (el: Element) => boolean;
/** What a page zoomed with CSS multiplies lengths by, so that a place read from the screen can be written back. */
export declare const zoomed: (el: Element) => number;
/** Lifts something over the whole page, so that nothing round it cuts it off. It stays where it is in the document. */
export declare const float: (el: HTMLElement) => boolean;
export declare const sink: (el: HTMLElement) => void;
/** The words of a <label>, without those of a control that stands in it. */
export declare const wordsOf: (label: Node) => string;
/** True while a form or a field is only being asked, with checkValidity(). Nothing is shown then and nothing takes focus, as with the browser's own. */
export declare const asked: () => boolean;
export declare const quiet: <T>(ask: () => T) => T;
/** The browser sends the same event for a quiet check as for a loud one, so a quiet one is marked as it starts. */
export declare const hush: (on: {
    checkValidity(): boolean;
} | null | undefined) => void;
/** Names something for a screen reader, unless the page has named it itself. The name given is kept beside it, so that it is known again in a copy. */
export declare const christen: (el: Element, name: string) => void;
/**
 * What every control that holds a value shares: it is sent with its form under its `name`, it can be `required`,
 * a reset puts it back, and `disabled` on it or on a fieldset around it switches it off.
 */
export declare abstract class HyControl extends Base {
    static formAssociated: boolean;
    protected readonly inside: ElementInternals;
    private off;
    constructor();
    /** The part that takes focus: something in it, or the control itself. */
    protected abstract focal(): HTMLElement | null | undefined;
    /** Show that this is needed and still empty. */
    protected abstract refuse(): void;
    /** Something about the control changed from outside: read it again. */
    protected abstract refresh(): void;
    abstract formResetCallback(): void;
    get form(): HTMLFormElement | null;
    get name(): string;
    set name(v: string | null);
    get required(): boolean;
    set required(v: boolean);
    get disabled(): boolean;
    set disabled(v: boolean);
    /** A fault the page found itself, as on the browser's own: it holds the form back until it is taken away with an empty message. It is shown at once. */
    setCustomValidity(message: string): void;
    private custom;
    private missing;
    /** Something holds the form back. */
    protected get faulty(): boolean;
    get validity(): ValidityState;
    get validationMessage(): string;
    get willValidate(): boolean;
    checkValidity(): boolean;
    reportValidity(): boolean;
    focus(o?: FocusOptions): void;
    /** What is said when it is needed and empty: `hint`, or the word for it. An empty hint is no hint: a page often starts with one. */
    protected get lack(): string;
    /** What a <label> says of it. A label can be round controls, so what changes inside one is not news. */
    protected said(): string;
    private ear?;
    /** A framework hands a control its value before it is in the page, and again whenever its own state changes. A reset then goes back to the last value
     * it gave, not counting those that only repeat what a person chose, and hy-change says what that was, so that the two stay the same. */
    protected led: boolean;
    /** Tells the page in its own words too, so that a listener on the form hears every control. Returns false when the page said no, with preventDefault() on hy-change. */
    protected shout(detail: Record<string, unknown>): boolean;
    /** What was kept, or what a browser fills in by itself. */
    protected kept(was: unknown): string;
    formAssociatedCallback(form: HTMLFormElement | null): void;
    formDisabledCallback(off: boolean): void;
    /** What goes with the form, whether something is missing, and what the browser keeps for when someone comes back to the page. */
    protected carry(value: string | FormData | null, missing: boolean, state: string): void;
}
/** Runs `go` whenever `el` has moved or changed size, until told to stop: something above it can grow with no scroll and no resize. */
export declare function follow(el: Element, go: () => void): () => void;
/** Runs `go` now, or, when a press has just begun, once it is over: what moves the page under a press takes the press away. */
export declare function unpressed(go: () => void): void;
