var __decorate = (this && this.__decorate) || function (decorators, target, key, desc) {
    var c = arguments.length, r = c < 3 ? target : desc === null ? desc = Object.getOwnPropertyDescriptor(target, key) : desc, d;
    if (typeof Reflect === "object" && typeof Reflect.decorate === "function") r = Reflect.decorate(decorators, target, key, desc);
    else for (var i = decorators.length - 1; i >= 0; i--) if (d = decorators[i]) r = (c < 3 ? d(r) : c > 3 ? d(target, key, r) : d(target, key)) || r;
    return c > 3 && r && Object.defineProperty(target, key, r), r;
};
import { html } from 'lit';
import { customElement, property, query, state } from 'lit/decorators.js';
import { KitElement } from '../../kit/kit-element.js';
import { ctx } from '../../kit/kit-runtime.js';
import { slide } from '../../kit/slide.js';
/**
 * A vertical channel fader — extracted verbatim from the Tactile Kit's Faders
 * section (line 727). Drag the cap along its slot to set a level; the numeric
 * read-out below mirrors the kit's `.cval`.
 *
 * The kit's `makeVFader` (line 992) has no per-detent sound — only a single
 * `ctx()` on grab — so this control stays silent while moving, faithfully.
 *
 * @element hy-fader
 * @fires hy-input  - `detail.value` as the cap moves.
 * @fires hy-change - `detail.value` on release.
 */
let HyFader = class HyFader extends KitElement {
    constructor() {
        super(...arguments);
        this.value = 72;
        // The rendered read-out (the kit shows a numeric `.cval` beneath each fader).
        this._display = 0;
    }
    firstUpdated() {
        this._makeVFader(this._el, this._cap, (v) => {
            this._display = Math.round(v);
        });
    }
    /** Verbatim from the kit (line 992): drag the cap along its slot. */
    _makeVFader(wrap, cap, onChg) {
        const CAP_H = 22;
        let val = +wrap.dataset.val / 100, drag = false;
        const render = () => {
            const slot = wrap.querySelector('.vf-slot'), h = slot.clientHeight || 180, travel = h - CAP_H;
            cap.style.top = (1 - val) * travel + 'px';
            this.value = val * 100;
            onChg(val * 100);
            this._say?.();
        };
        this._put = (v) => { val = Math.max(0, Math.min(1, v / 100)); render(); };
        this._say = slide(wrap, this, { label: 'Fader', min: 0, max: 100, vertical: true, get: () => val * 100, set: (v) => { this._put(v); this._emit('hy-input'); }, done: () => this._emit('hy-change') });
        const fromE = (e) => {
            const slot = wrap.querySelector('.vf-slot'), r = slot.getBoundingClientRect();
            val = Math.max(0, Math.min(1, 1 - ((e.touches ? e.touches[0] : e).clientY - r.top) / (r.height - CAP_H)));
            render();
        };
        wrap.addEventListener('pointerdown', (e) => {
            drag = true;
            fromE(e);
            ctx();
            this._emit('hy-input');
        });
        window.addEventListener('pointermove', (e) => {
            if (drag) {
                fromE(e);
                this._emit('hy-input');
            }
        });
        window.addEventListener('pointerup', () => {
            if (drag) {
                drag = false;
                this._emit('hy-change');
            }
        });
        requestAnimationFrame(render);
    }
    _emit(type) {
        this.dispatchEvent(new CustomEvent(type, { detail: { value: this.value }, bubbles: true, composed: true }));
    }
    render() {
        return html `
      <div class="col">
        <div class="vf" data-val=${this.value}>
          <div class="vf-body">
            <div class="vf-slot"><div class="vf-cap"></div></div>
            <div class="vf-scale">
              <span>10</span><span>8</span><span>6</span><span>4</span><span>2</span><span>0</span>
            </div>
          </div>
        </div>
        <div class="cval" part="value">${this._display}</div>
      </div>
    `;
    }
    // A value set in code moves the cap too.
    updated(changed) {
        if (changed.has('value') && !Number.isNaN(this.value)) {
            this._display = Math.round(this.value);
            this._put?.(this.value);
        }
    }
};
HyFader.styles = KitElement.kitStyles;
__decorate([
    property({ type: Number, reflect: true })
], HyFader.prototype, "value", void 0);
__decorate([
    query('.vf')
], HyFader.prototype, "_el", void 0);
__decorate([
    query('.vf-cap')
], HyFader.prototype, "_cap", void 0);
__decorate([
    state()
], HyFader.prototype, "_display", void 0);
HyFader = __decorate([
    customElement('hy-fader')
], HyFader);
export { HyFader };
