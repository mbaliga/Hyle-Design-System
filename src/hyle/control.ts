import { Base, words } from './style.js';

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
  protected said(): string { return Array.from(this.inside.labels, (l) => (l as HTMLElement).innerText.trim()).filter(Boolean).join(' '); }

  formDisabledCallback(off: boolean): void { this.off = off; this.refresh(); }

  /** What goes with the form, and whether something is missing. */
  protected carry(value: string | FormData | null, missing: boolean): void {
    const at = this.focal();
    this.inside.setFormValue(value);
    if (!missing) this.inside.setValidity({});
    else if (at && at !== this) this.inside.setValidity({ valueMissing: true }, this.lack, at); else this.inside.setValidity({ valueMissing: true }, this.lack);
  }
}
