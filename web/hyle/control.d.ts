import { Base } from './style.js';
/** Which hints a control already had, with ours added or taken away. */
export declare const describe: (el: Element, id: string, on: boolean) => void;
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
    set name(v: string);
    get required(): boolean;
    set required(v: boolean);
    get disabled(): boolean;
    set disabled(v: boolean);
    get validity(): ValidityState;
    get validationMessage(): string;
    get willValidate(): boolean;
    checkValidity(): boolean;
    reportValidity(): boolean;
    focus(o?: FocusOptions): void;
    /** What is said when it is needed and empty: `hint`, or the word for it. */
    protected get lack(): string;
    /** What a <label> says of it. */
    protected said(): string;
    private ear?;
    private christened;
    /** Its name for a screen reader: `label`, or its <label>. One the page gave it with aria-label stays. */
    protected christen(name: string): void;
    /** Tells the page in its own words too, so that a listener on the form hears every control. */
    protected shout(detail: Record<string, unknown>): void;
    formDisabledCallback(off: boolean): void;
    /** What goes with the form, and whether something is missing. */
    protected carry(value: string | FormData | null, missing: boolean): void;
}
