import { LitElement, css, unsafeCSS } from 'lit';
import { KIT_CSS } from './kit-css.js';
/**
 * Base class for every control lifted verbatim from the Tactile Kit.
 *
 * The kit is a single self-contained document: one `:root` token block, a body
 * of exact markup, and one script. To reproduce a control *byte-for-byte* rather
 * than reinterpret it, each Hyle component:
 *
 *   1. adopts the kit's exact CSS (`KIT_CSS`, extracted verbatim — `:root`→`:host`,
 *      selectable-accent skins host-scoped, default accent violet #8E7BFF), so it
 *      renders pixel-identically;
 *   2. renders the kit's exact markup fragment; and
 *   3. runs the kit's exact init JS, scoped to its shadow root.
 *
 * CSS custom properties inherit *through* the shadow boundary, so the kit tokens
 * declared on `:host` cascade to the lifted markup exactly as they do in the kit.
 *
 * Core law: state is SHOWN by material behavior, never SAID by language.
 */
export class KitElement extends LitElement {
    constructor() {
        super(...arguments);
        /**
         * On a page that wears a Hyle theme the kit takes its accent, and its white skin on a light ground. `data-acc` and
         * `data-theme` on the element are a choice made by hand, so they win.
         */
        this._skinned = false;
        this._wear = () => {
            const on = getComputedStyle(this), role = (k) => on.getPropertyValue(`--hy-${k}`).trim().toLowerCase(), hex = /^#[0-9a-f]{6}$/;
            const [base, lit, shade, ground] = ['accent', 'accent-lit', 'accent-shade', 'ground'].map(role), own = !this.hasAttribute('data-acc') && hex.test(base);
            const parts = (h) => [1, 3, 5].map((i) => parseInt(h.slice(i, i + 2), 16));
            for (const [k, v] of [['--acc', base], ['--acc-hi', lit], ['--acc-lo', shade], ['--acc-rgb', own ? parts(base).join(',') : '']])
                if (own)
                    this.style.setProperty(k, v);
                else
                    this.style.removeProperty(k);
            if (this.hasAttribute('data-theme') && !this._skinned)
                return;
            this._skinned = hex.test(ground) && parts(ground).every((v) => v > 128);
            if (this._skinned)
                this.setAttribute('data-theme', 'white');
            else
                this.removeAttribute('data-theme');
        };
    }
    connectedCallback() {
        super.connectedCallback();
        for (const n of ['hy-worn', 'hy-theme'])
            document.addEventListener(n, this._wear);
        this._wear();
    }
    disconnectedCallback() {
        super.disconnectedCallback();
        for (const n of ['hy-worn', 'hy-theme'])
            document.removeEventListener(n, this._wear);
    }
}
/**
 * The kit CSS, shared as one constructable stylesheet across every instance
 * (parsed once, adopted many times). Subclasses add their own scoped rules via
 * the normal static `styles` — this base sheet is prepended to them.
 */
KitElement.kitStyles = [unsafeCSS(KIT_CSS), css `[role='slider'] { outline: 0; } [role='slider']:focus-visible { outline: 2px solid var(--hy-accent-ink, var(--acc-hi)); outline-offset: 4px; border-radius: 12px; }`];
KitElement.styles = KitElement.kitStyles;
