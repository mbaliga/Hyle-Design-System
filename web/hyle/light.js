import { Base, define, lift, mended, reflect, wear } from './style.js';
export class HyLight extends Base {
    static observedAttributes = ['kind', 'label'];
    said = false;
    kept = false;
    connectedCallback() { lift(this); wear(this.getRootNode()); this.paint(); if (!this.kept) {
        this.kept = true;
        mended(this, () => !!this.querySelector(':scope > svg') && (!this.getAttribute('label') || this.hasAttribute('role')), () => this.paint());
    } }
    attributeChangedCallback() { if (this.isConnected)
        this.paint(); }
    paint() {
        const k = this.getAttribute('kind') ?? 'local';
        const halo = (id) => `<circle class="halo" r="92" fill="url(#hy-glow-${id})"/>`;
        const art = {
            local: `${halo('local')}<circle class="mk" r="50"/><circle class="disc" r="35"/>`,
            cloud: `${halo('cloud')}<circle class="mk" r="50"/><circle class="ring" r="31"/>`,
            open: '<circle class="open" r="31" transform="rotate(-20)"/>',
            dead: '<circle class="dead" r="17"/>',
        };
        this.innerHTML = `<svg viewBox="-50 -50 100 100" aria-hidden="true">${art[k] ?? art.local}</svg>`;
        const label = this.getAttribute('label');
        if (label) {
            this.said = true;
            this.setAttribute('role', 'img');
            this.setAttribute('aria-label', label);
        }
        else if (this.said) {
            this.said = false;
            this.removeAttribute('role');
            this.removeAttribute('aria-label');
        }
    }
}
reflect(HyLight, ['kind', 'label'], ['live']);
define('hy-light', HyLight);
