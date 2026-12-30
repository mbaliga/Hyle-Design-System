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
/** True while a point of `el` shows: on the screen, and in everything round it that scrolls or cuts. */
export const shows = (el: Element): boolean => {
  const r = el.getBoundingClientRect(), x = r.left + r.width / 2, y = r.top + r.height / 2;
  if (x < 0 || y < 0 || x > innerWidth || y > innerHeight) return false;
  for (let p: Element | null = el; (p = p.assignedSlot ?? p.parentElement ?? (p.getRootNode() as ShadowRoot).host ?? null) && p !== document.body && p !== document.documentElement; ) {
    if (getComputedStyle(p).overflow.split(' ').every((o) => o === 'visible')) continue;
    const b = p.getBoundingClientRect();
    if (x < b.left || x > b.right || y < b.top || y > b.bottom) return false;
  }
  return true;
};
/** What a page zoomed with CSS multiplies lengths by, so that a place read from the screen can be written back. */
export const zoomed = (el: Element): number => (el as Element & { currentCSSZoom?: number }).currentCSSZoom || 1;
/** Lifts something over the whole page, so that nothing round it cuts it off. It stays where it is in the document. */
export const float = (el: HTMLElement): boolean => { if (!el.showPopover || !el.isConnected) return false; el.setAttribute('popover', 'manual'); try { el.showPopover(); return true; } catch { el.removeAttribute('popover'); return false; } };
export const sink = (el: HTMLElement): void => { if (!el.hasAttribute('popover')) return; try { el.hidePopover(); } catch { /* it was not up */ } el.removeAttribute('popover'); };
const CONTROLS = 'hy-cells, hy-select, hy-switch, hy-capsule';
/** The words of a <label>, without those of a control that stands in it. */
export const wordsOf = (label: Node): string => {
  const read = (n: Node): string => ((n instanceof Element && (n.matches(CONTROLS) || n.hasAttribute('hidden') || n.getAttribute('aria-hidden') === 'true')) ? '' : n.nodeType === 3 ? (n as Text).data : Array.from(n.childNodes).map(read).join(''));
  return read(label).replace(/\s+/g, ' ').trim();
};
let quietly = 0;
/** True while a form or a field is only being asked, with checkValidity(). Nothing is shown then and nothing takes focus, as with the browser's own. */
export const asked = (): boolean => quietly > 0;
export const quiet = <T>(ask: () => T): T => { quietly++; try { return ask(); } finally { quietly--; } };
const hushed = new WeakSet<object>();
/** The browser sends the same event for a quiet check as for a loud one, so a quiet one is marked as it starts. */
export const hush = (on: { checkValidity(): boolean } | null | undefined): void => { if (!on || hushed.has(on)) return; hushed.add(on); const ask = on.checkValidity; on.checkValidity = () => quiet(() => ask.call(on)); };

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
      if (asked()) return;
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
  /** A fault the page found itself, as on the browser's own: it holds the form back until it is taken away with an empty message. It is shown at once. */
  setCustomValidity(message: string): void { this.custom = String(message ?? ''); this.refresh(); if (this.custom && this.isConnected) this.refuse(); }
  private custom = '';
  private missing = false;
  /** Something holds the form back. */
  protected get faulty(): boolean { return this.missing || !!this.custom; }
  get validity(): ValidityState { return this.inside.validity; }
  get validationMessage(): string { return this.inside.validationMessage; }
  get willValidate(): boolean { return this.inside.willValidate; }
  checkValidity(): boolean { return quiet(() => this.inside.checkValidity()); }
  reportValidity(): boolean { return this.inside.reportValidity(); }
  override focus(o?: FocusOptions): void { const at = this.focal(); if (at === this) super.focus(o); else at?.focus(o); }

  /** What is said when it is needed and empty: `hint`, or the word for it. An empty hint is no hint: a page often starts with one. */
  protected get lack(): string { return this.custom || this.getAttribute('hint') || words.needed || 'Needed'; }

  /** What a <label> says of it. A label can be round controls, so what changes inside one is not news. */
  protected said(): string {
    const all = Array.from(this.inside.labels) as HTMLElement[];
    this.ear ??= new MutationObserver((r) => { if (r.some((x) => !(x.target instanceof Element ? x.target : x.target.parentElement)?.closest(CONTROLS))) this.refresh(); });
    all.forEach((l) => this.ear!.observe(l, { childList: true, characterData: true, subtree: true }));
    return all.map(wordsOf).filter(Boolean).join(' ');
  }
  private ear?: MutationObserver;

  /** A framework hands a control its value before it is in the page, and again whenever its own state changes. A reset then goes back to the last value
   * it gave, not counting those that only repeat what a person chose, and hy-change says what that was, so that the two stay the same. */
  protected led = false;
  /** Tells the page in its own words too, so that a listener on the form hears every control. Returns false when the page said no, with preventDefault() on hy-change. */
  protected shout(detail: Record<string, unknown>): boolean {
    for (const n of ['input', 'change']) this.dispatchEvent(new Event(n, { bubbles: true }));
    return this.dispatchEvent(new CustomEvent('hy-change', { bubbles: true, cancelable: true, detail }));
  }

  /** What was kept, or what a browser fills in by itself. */
  protected kept(was: unknown): string { const t = typeof was === 'string' ? was : ''; return t.startsWith('hy:') ? t.slice(3) : t; }

  formAssociatedCallback(form: HTMLFormElement | null): void { hush(form); }
  formDisabledCallback(off: boolean): void { this.off = off; this.refresh(); }

  /** What goes with the form, whether something is missing, and what the browser keeps for when someone comes back to the page. */
  protected carry(value: string | FormData | null, missing: boolean, state: string): void {
    const at = this.focal(), faults = { valueMissing: missing, customError: !!this.custom };
    this.missing = missing;
    this.inside.setFormValue(value, `hy:${state}`);
    if (!this.faulty) this.inside.setValidity({});
    else if (at && at !== this) this.inside.setValidity(faults, this.lack, at); else this.inside.setValidity(faults, this.lack);
  }
}

/** Runs `go` whenever `el` has moved or changed size, until told to stop: something above it can grow with no scroll and no resize. */
export function follow(el: Element, go: () => void): () => void {
  const at = () => { const b = el.getBoundingClientRect(); return `${b.left}|${b.top}|${b.width}|${b.height}`; };
  let was = at(), raf = requestAnimationFrame(function look() { const now = at(); if (now !== was) { was = now; go(); } raf = requestAnimationFrame(look); });
  return () => cancelAnimationFrame(raf);
}

let since = -Infinity;
const waiting = new Set<() => void>();
if (typeof document !== 'undefined') {
  const down = () => { since = performance.now(); }, up = () => { setTimeout(() => { since = -Infinity; for (const go of [...waiting]) { waiting.delete(go); go(); } }); };
  for (const n of ['pointerdown', 'mousedown']) addEventListener(n, down, true);
  for (const n of ['pointerup', 'pointercancel', 'mouseup', 'contextmenu', 'dragend', 'keydown']) addEventListener(n, up, true);
  // A release outside the window may never be heard of. The next move with nothing held says it.
  addEventListener('pointermove', (e) => { if (waiting.size && !e.buttons) up(); }, { capture: true, passive: true });
}
/** Runs `go` now, or, when a press has just begun, once it is over: what moves the page under a press takes the press away. */
export function unpressed(go: () => void) { if (performance.now() - since < 300) waiting.add(go); else go(); }
