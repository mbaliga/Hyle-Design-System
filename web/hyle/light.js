import { define } from './style.js';
/**
 * <hy-light kind="local|cloud|open|dead">: where a thing came from, or that it needs you.
 * The shape carries it; the colour repeats it. `live` breathes on the 2.4s watched pulse.
 * On a light ground the light sits inside a dark mark, because it cannot glow on white.
 */
export class HyLight extends HTMLElement {
    static observedAttributes = ['kind'];
    connectedCallback() { this.paint(); }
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
        if (!this.hasAttribute('role') && this.getAttribute('label')) {
            this.setAttribute('role', 'img');
            this.setAttribute('aria-label', this.getAttribute('label'));
        }
    }
}
define('hy-light', HyLight);
