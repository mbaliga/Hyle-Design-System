import { Base, define, wear } from './style.js';
/**
 * <hy-light kind="local|cloud|open|dead">: where a thing came from, or that it needs you.
 * The shape carries it; the colour repeats it. `live` breathes on the 2.4s watched pulse.
 * On a light ground the light sits inside a dark mark, because it cannot glow on white. `label` is what a screen reader
 * hears; without one it is told nothing.
 */
export class HyLight extends Base {
    static observedAttributes = ['kind', 'label'];
    said = false;
    connectedCallback() { wear(this.getRootNode()); this.paint(); }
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
define('hy-light', HyLight);
