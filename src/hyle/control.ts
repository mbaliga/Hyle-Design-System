import { Base, words } from './style.js';

/** Which hints a control already had, with ours added or taken away. */
export const describe = (el: Element, id: string, on: boolean): void => {
  const ids = (el.getAttribute('aria-describedby') ?? '').split(/\s+/).filter((x) => x && x !== id);
  if (on) ids.push(id);
  if (ids.length) el.setAttribute('aria-describedby', ids.join(' ')); else el.removeAttribute('aria-describedby');
};

/** Marks a node as Hyle's own, so that it can be told from the page's. */
export const ours = <T extends Element>(e: T): T => { e.setAttribute('data-hy', ''); return e; };
/** Markup that was copied, or saved and put back, brings Hyle's old nodes with it. They are taken out before new ones are made. */
export const tidy = (at: Element, ...told: (Element | null | undefined)[]): void => {
  for (const x of Array.from(at.children).filter((c) => c.hasAttribute('data-hy'))) { x.remove(); if (x.id) for (const t of [at, ...told]) if (t) describe(t, x.id, false); }
};
/** The words of a <label>, without those of a control that stands in it. */
export const wordsOf = (label: Node, but: Node): string => {
  const read = (n: Node): string => (n === but || (n instanceof Element && (n.hasAttribute('hidden') || n.getAttribute('aria-hidden') === 'true')) ? '' : n.nodeType === 3 ? (n as Text).data : Array.from(n.childNodes).map(read).join(''));
  return read(label).replace(/\s+/g, ' ').trim();
};
/** Names something for a screen reader, unless the page has named it itself. The name given is kept beside it, so that it is known again in a copy. */
export const christen = (el: Element, name: string): void => {
  const now = el.getAttribute('aria-label') ?? '';
  if (now && now !== el.getAttribute('data-hy-name')) return;
  if (name) { if (now !== name) { el.setAttribute('data-hy-name', name); el.setAttribute('aria-label', name); } } else if (now) { el.removeAttribute('aria-label'); el.removeAttribute('data-hy-name'); }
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
  set name(v: string | null) { if (v === null || v === undefined) this.removeAttribute('name'); else this.setAttribute('name', v); }
  get required(): boolean { return this.hasAttribute('required'); }
  set required(v: boolean) { this.toggleAttribute('required', !!v); }
  get disabled(): boolean { return this.off || this.hasAttribute('disabled'); }
  set disabled(v: boolean) { this.toggleAttribute('disabled', !!v); }
  get validity(): ValidityState { return this.inside.validity; }
  get validationMessage(): string { return this.inside.validationMessage; }
  get willValidate(): boolean { return this.inside.willValidate; }
  checkValidity(): boolean { return this.inside.checkValidity(); }
  reportValidity(): boolean { return this.inside.reportValidity(); }
  override focus(o?: FocusOptions): void { const at = this.focal(); if (at === this) super.focus(o); else at?.focus(o); }

  /** What is said when it is needed and empty: `hint`, or the word for it. */
  protected get lack(): string { return this.getAttribute('hint') ?? words.needed; }

  /** What a <label> says of it. A label can be round the control, so what changes inside the control itself is not news. */
  protected said(): string {
    const all = Array.from(this.inside.labels) as HTMLElement[];
    this.ear ??= new MutationObserver((r) => { if (r.some((x) => !this.contains(x.target))) this.refresh(); });
    all.forEach((l) => this.ear!.observe(l, { childList: true, characterData: true, subtree: true }));
    return all.map((l) => wordsOf(l, this)).filter(Boolean).join(' ');
  }
  private ear?: MutationObserver;

  /** Tells the page in its own words too, so that a listener on the form hears every control. */
  protected shout(detail: Record<string, unknown>): void {
    for (const n of ['input', 'change']) this.dispatchEvent(new Event(n, { bubbles: true }));
    this.dispatchEvent(new CustomEvent('hy-change', { bubbles: true, detail }));
  }

  /** What was kept, or what a browser fills in by itself. */
  protected kept(was: unknown): string { const t = typeof was === 'string' ? was : ''; return t.startsWith('hy:') ? t.slice(3) : t; }

  formDisabledCallback(off: boolean): void { this.off = off; this.refresh(); }

  /** What goes with the form, whether something is missing, and what the browser keeps for when someone comes back to the page. */
  protected carry(value: string | FormData | null, missing: boolean, state: string): void {
    const at = this.focal();
    this.inside.setFormValue(value, `hy:${state}`);
    if (!missing) this.inside.setValidity({});
    else if (at && at !== this) this.inside.setValidity({ valueMissing: true }, this.lack, at); else this.inside.setValidity({ valueMissing: true }, this.lack);
  }
}
