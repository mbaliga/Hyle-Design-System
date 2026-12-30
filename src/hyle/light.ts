import { Base, define, lift, mended, reflect, wear } from './style.js';

/**
 * <hy-light kind="local|cloud|open|dead">: where a thing came from, or that it needs you.
 * The shape carries it; the colour repeats it. `live` breathes on the 2.4s watched pulse.
 * On a light ground the light sits inside a dark mark, because it cannot glow on white. `label` is what a screen reader
 * hears; without one it is told nothing.
 */
export interface HyLight { kind: string; label: string; live: boolean }
export class HyLight extends Base {
  static observedAttributes = ['kind', 'label'];
  private said = false; private kept = false;
  connectedCallback() { lift(this); wear(this.getRootNode()); this.paint(); if (!this.kept) { this.kept = true; mended(this, () => !!this.querySelector(':scope > svg') && (!this.getAttribute('label') || this.hasAttribute('role')), () => this.paint()); } }
  attributeChangedCallback() { if (this.isConnected) this.paint(); }
  private paint() {
    const k = this.getAttribute('kind') ?? 'local';
    const halo = (id: string) => `<circle class="halo" r="92" fill="url(#hy-glow-${id})"/>`;
    const art: Record<string, string> = {
      local: `${halo('local')}<circle class="mk" r="50"/><circle class="disc" r="35"/>`,
      cloud: `${halo('cloud')}<circle class="mk" r="50"/><circle class="ring" r="31"/>`,
      open: '<circle class="open" r="31" transform="rotate(-20)"/>',
      dead: '<circle class="dead" r="17"/>',
    };
    this.innerHTML = `<svg viewBox="-50 -50 100 100" aria-hidden="true">${art[k] ?? art.local}</svg>`;
    const label = this.getAttribute('label');
    if (label) { this.said = true; this.setAttribute('role', 'img'); this.setAttribute('aria-label', label); } else if (this.said) { this.said = false; this.removeAttribute('role'); this.removeAttribute('aria-label'); }
  }
}
reflect(HyLight, ['kind', 'label'], ['live']);
define('hy-light', HyLight);
