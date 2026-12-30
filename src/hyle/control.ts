import { Base, words } from './style.js';

/** Which hints a control already had, with ours added or taken away. */
export const describe = (el: Element, id: string, on: boolean): void => {
  const ids = (el.getAttribute('aria-describedby') ?? '').split(/\s+/).filter((x) => x && x !== id);
  if (on) ids.push(id);
  if (ids.length) el.setAttribute('aria-describedby', ids.join(' ')); else el.removeAttribute('aria-describedby');
};

/**
 * What every control that holds a value shares: it is sent with its form under its `name`, it can be `required`,
 * a reset puts it back, and `disabled` on it or on a fieldset around it switches it off.
 */
export abstract class HyControl extends Base {
  static formAssociated = true;
  protected readonly inside: ElementInternals = this.attachInternals();
  private off = false;

  constructor() {
    super();
    // The control says it itself, where it is, so the browser's own bubble stays away. The first one in the form takes focus.
    this.addEventListener('invalid', (e) => {
      e.preventDefault();
      this.refuse();
      const first = Array.from(this.form?.elements ?? []).find((x) => x.localName !== 'fieldset' && x.matches(':invalid'));
      if (!first || first === this) this.focus();
    });
  }

  /** The part that takes focus: something in it, or the control itself. */
  protected abstract focal(): HTMLElement | null | undefined;
  /** Show that this is needed and still empty. */
  protected abstract refuse(): void;
  /** Something about the control changed from outside: read it again. */
  protected abstract refresh(): void;
  abstract formResetCallback(): void;

  get form(): HTMLFormElement | null { return this.inside.form; }
  get name(): string { return this.getAttribute('name') ?? ''; }
  set name(v: string) { this.setAttribute('name', v); }
  get required(): boolean { return this.hasAttribute('required'); }
  set required(v: boolean) { this.toggleAttribute('required', v); }
  get disabled(): boolean { return this.off || this.hasAttribute('disabled'); }
  set disabled(v: boolean) { this.toggleAttribute('disabled', v); }
  get validity(): ValidityState { return this.inside.validity; }
  get validationMessage(): string { return this.inside.validationMessage; }
  get willValidate(): boolean { return this.inside.willValidate; }
  checkValidity(): boolean { return this.inside.checkValidity(); }
  reportValidity(): boolean { return this.inside.reportValidity(); }
  override focus(o?: FocusOptions): void { const at = this.focal(); if (at === this) super.focus(o); else at?.focus(o); }

  /** What is said when it is needed and empty: `hint`, or the word for it. */
  protected get lack(): string { return this.getAttribute('hint') ?? words.needed; }

  /** What a <label> says of it. */
  protected said(): string {
    const all = Array.from(this.inside.labels) as HTMLElement[];
    this.ear ??= new MutationObserver(() => this.refresh());
    all.forEach((l) => this.ear!.observe(l, { childList: true, characterData: true, subtree: true }));
    return all.map((l) => l.innerText.trim()).filter(Boolean).join(' ');
  }
  private ear?: MutationObserver;
  private christened = '';
  /** Its name for a screen reader: `label`, or its <label>. One the page gave it with aria-label stays. */
  protected christen(name: string): void {
    const now = this.getAttribute('aria-label') ?? '';
    if (now && now !== this.christened) return;
    this.christened = name;
    if (name) { if (now !== name) this.setAttribute('aria-label', name); } else if (now) this.removeAttribute('aria-label');
  }

  /** Tells the page in its own words too, so that a listener on the form hears every control. */
  protected shout(detail: Record<string, unknown>): void {
    for (const n of ['input', 'change']) this.dispatchEvent(new Event(n, { bubbles: true }));
    this.dispatchEvent(new CustomEvent('hy-change', { bubbles: true, detail }));
  }

  formDisabledCallback(off: boolean): void { this.off = off; this.refresh(); }

  /** What goes with the form, and whether something is missing. */
  protected carry(value: string | FormData | null, missing: boolean): void {
    const at = this.focal();
    this.inside.setFormValue(value);
    if (!missing) this.inside.setValidity({});
    else if (at && at !== this) this.inside.setValidity({ valueMissing: true }, this.lack, at); else this.inside.setValidity({ valueMissing: true }, this.lack);
  }
}
