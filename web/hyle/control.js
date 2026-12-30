import { Base, words } from './style.js';
/** Which hints a control already had, with ours added or taken away. */
export const describe = (el, id, on) => {
    const ids = (el.getAttribute('aria-describedby') ?? '').split(/\s+/).filter((x) => x && x !== id);
    if (on)
        ids.push(id);
    if (ids.length)
        el.setAttribute('aria-describedby', ids.join(' '));
    else
        el.removeAttribute('aria-describedby');
};
/**
 * What every control that holds a value shares: it is sent with its form under its `name`, it can be `required`,
 * a reset puts it back, and `disabled` on it or on a fieldset around it switches it off.
 */
export class HyControl extends Base {
    static formAssociated = true;
    inside = this.attachInternals();
    off = false;
    constructor() {
        super();
        // The control says it itself, where it is, so the browser's own bubble stays away. The first one in the form takes focus.
        this.addEventListener('invalid', (e) => {
            e.preventDefault();
            this.refuse();
            const first = Array.from(this.form?.elements ?? []).find((x) => x.localName !== 'fieldset' && x.matches(':invalid'));
            if (!first || first === this)
                this.focus();
        });
    }
    get form() { return this.inside.form; }
    get name() { return this.getAttribute('name') ?? ''; }
    set name(v) { this.setAttribute('name', v); }
    get required() { return this.hasAttribute('required'); }
    set required(v) { this.toggleAttribute('required', v); }
    get disabled() { return this.off || this.hasAttribute('disabled'); }
    set disabled(v) { this.toggleAttribute('disabled', v); }
    get validity() { return this.inside.validity; }
    get validationMessage() { return this.inside.validationMessage; }
    get willValidate() { return this.inside.willValidate; }
    checkValidity() { return this.inside.checkValidity(); }
    reportValidity() { return this.inside.reportValidity(); }
    focus(o) { const at = this.focal(); if (at === this)
        super.focus(o);
    else
        at?.focus(o); }
    /** What is said when it is needed and empty: `hint`, or the word for it. */
    get lack() { return this.getAttribute('hint') ?? words.needed; }
    /** What a <label> says of it. */
    said() {
        const all = Array.from(this.inside.labels);
        this.ear ??= new MutationObserver(() => this.refresh());
        all.forEach((l) => this.ear.observe(l, { childList: true, characterData: true, subtree: true }));
        return all.map((l) => l.innerText.trim()).filter(Boolean).join(' ');
    }
    ear;
    christened = '';
    /** Its name for a screen reader: `label`, or its <label>. One the page gave it with aria-label stays. */
    christen(name) {
        const now = this.getAttribute('aria-label') ?? '';
        if (now && now !== this.christened)
            return;
        this.christened = name;
        if (name) {
            if (now !== name)
                this.setAttribute('aria-label', name);
        }
        else if (now)
            this.removeAttribute('aria-label');
    }
    /** Tells the page in its own words too, so that a listener on the form hears every control. */
    shout(detail) {
        for (const n of ['input', 'change'])
            this.dispatchEvent(new Event(n, { bubbles: true }));
        this.dispatchEvent(new CustomEvent('hy-change', { bubbles: true, detail }));
    }
    formDisabledCallback(off) { this.off = off; this.refresh(); }
    /** What goes with the form, and whether something is missing. */
    carry(value, missing) {
        const at = this.focal();
        this.inside.setFormValue(value);
        if (!missing)
            this.inside.setValidity({});
        else if (at && at !== this)
            this.inside.setValidity({ valueMissing: true }, this.lack, at);
        else
            this.inside.setValidity({ valueMissing: true }, this.lack);
    }
}
