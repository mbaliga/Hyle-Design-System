import { Base, words } from './style.js';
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
    said() { return Array.from(this.inside.labels, (l) => l.innerText.trim()).filter(Boolean).join(' '); }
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
