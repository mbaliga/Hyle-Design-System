var __decorate = (this && this.__decorate) || function (decorators, target, key, desc) {
    var c = arguments.length, r = c < 3 ? target : desc === null ? desc = Object.getOwnPropertyDescriptor(target, key) : desc, d;
    if (typeof Reflect === "object" && typeof Reflect.decorate === "function") r = Reflect.decorate(decorators, target, key, desc);
    else for (var i = decorators.length - 1; i >= 0; i--) if (d = decorators[i]) r = (c < 3 ? d(r) : c > 3 ? d(target, key, r) : d(target, key)) || r;
    return c > 3 && r && Object.defineProperty(target, key, r), r;
};
import { html } from 'lit';
import { customElement, property } from 'lit/decorators.js';
import { KitElement } from '../../kit/kit-element.js';
import { ctx } from '../../kit/kit-runtime.js';
import { slide } from '../../kit/slide.js';
/** The kit's per-variant default value (`data-val`): hsh=30, hsf=60, hsd=45. */
const DEFAULTS = { hairline: 30, channel: 60, minimal: 45 };
/**
 * A horizontal slider — extracted verbatim from the Tactile Kit. Drag anywhere on
 * the track to set the value; a numeric `.cval` read-out sits beside it.
 *
 * Three faithful variants:
 *  - `hairline` — the thin rail with a round thumb (kit `.hsh`, with `makeHSlider`)
 *  - `channel`  — the inset filled track (kit `.hsf`, with `makeFSlider`; PAD=20,
 *                 read-out wraps its value in `<em>`)
 *  - `minimal`  — the rail with an end-cap and a dimple knob (kit `.hsd`, inline IIFE)
 *
 * These sliders carry no per-detent tick in the kit, so no sound is wired — only
 * the shared `ctx()` is resumed on pointerdown, exactly as the kit does.
 *
 * @element hy-slider
 * @fires hy-input  - `detail.value` as it moves.
 * @fires hy-change - `detail.value` on release.
 */
let HySlider = class HySlider extends KitElement {
    constructor() {
        super(...arguments);
        this.variant = 'channel';
        this.value = NaN;
    }
    willUpdate() {
        if (Number.isNaN(this.value))
            this.value = DEFAULTS[this.variant];
    }
    firstUpdated() {
        const root = this.renderRoot;
        const disp = root.querySelector('.cval');
        if (this.variant === 'hairline') {
            const wrap = root.querySelector('.hsh');
            this._makeHSlider(wrap, wrap.querySelector('.fill'), wrap.querySelector('.thumb'), disp);
        }
        else if (this.variant === 'minimal') {
            const wrap = root.querySelector('.hsd');
            this._makeDSlider(wrap, wrap.querySelector('.knob'), disp);
        }
        else {
            const wrap = root.querySelector('.hsf');
            this._makeFSlider(wrap, wrap.querySelector('.fill'), wrap.querySelector('.thumb'), disp);
        }
    }
    _reach(wrap, get, set) {
        this._put = (v) => set(Math.max(0, Math.min(1, v / 100)));
        this._say = slide(wrap, this, { label: 'Slider', min: 0, max: 100, text: (v) => `${v}%`, get: () => get() * 100, set: (v) => { this._put(v); this._emit('hy-input'); }, done: () => this._emit('hy-change') });
    }
    // A value set in code moves the thumb too.
    updated(changed) {
        if (changed.has('value') && !Number.isNaN(this.value))
            this._put?.(this.value);
    }
    _emit(type) {
        this.dispatchEvent(new CustomEvent(type, { detail: { value: this.value }, bubbles: true, composed: true }));
    }
    /** Verbatim from the kit (line 986): the hairline slider. */
    _makeHSlider(wrap, fill, thumb, disp) {
        let val = +wrap.dataset.val / 100, drag = false;
        const render = () => { const w = wrap.clientWidth, px = val * w; fill.style.width = px + 'px'; thumb.style.left = px + 'px'; if (disp)
            disp.textContent = Math.round(val * 100) + '%'; this.value = val * 100; this._say?.(); };
        this._reach(wrap, () => val, (v) => { val = v; render(); });
        const fromE = (e) => { const r = wrap.getBoundingClientRect(); val = Math.max(0, Math.min(1, ((e.touches ? e.touches[0] : e).clientX - r.left) / r.width)); render(); this._emit('hy-input'); };
        wrap.addEventListener('pointerdown', e => { drag = true; fromE(e); ctx(); });
        window.addEventListener('pointermove', e => { if (drag)
            fromE(e); });
        window.addEventListener('pointerup', () => { if (drag) {
            drag = false;
            this._emit('hy-change');
        } });
        requestAnimationFrame(render);
    }
    /** Verbatim from the kit (line 989): the channel slider (PAD=20, `<em>` read-out). */
    _makeFSlider(wrap, fill, thumb, disp) {
        const PAD = 20;
        let val = +wrap.dataset.val / 100, drag = false;
        const render = () => { const w = wrap.clientWidth - PAD * 2, px = PAD + val * w; fill.style.width = (val * 100) + '%'; thumb.style.left = px + 'px'; if (disp)
            disp.innerHTML = `<em>${Math.round(val * 100)}%</em>`; this.value = val * 100; this._say?.(); };
        this._reach(wrap, () => val, (v) => { val = v; render(); });
        const fromE = (e) => { const r = wrap.getBoundingClientRect(); val = Math.max(0, Math.min(1, ((e.touches ? e.touches[0] : e).clientX - r.left - PAD) / (r.width - PAD * 2))); render(); this._emit('hy-input'); };
        wrap.addEventListener('pointerdown', e => { drag = true; fromE(e); ctx(); });
        window.addEventListener('pointermove', e => { if (drag)
            fromE(e); });
        window.addEventListener('pointerup', () => { if (drag) {
            drag = false;
            this._emit('hy-change');
        } });
        requestAnimationFrame(render);
    }
    /** Verbatim from the kit (line 1000): the minimal / dimple slider (inline IIFE). */
    _makeDSlider(wrap, k, d) {
        let val = +wrap.dataset.val / 100, drag = false;
        const render = () => { const px = 10 + val * (wrap.clientWidth - 28); k.style.left = px + 'px'; if (d)
            d.textContent = Math.round(val * 100) + '%'; this.value = val * 100; this._say?.(); };
        this._reach(wrap, () => val, (v) => { val = v; render(); });
        const fromE = (e) => { const r = wrap.getBoundingClientRect(); val = Math.max(0, Math.min(1, ((e.touches ? e.touches[0] : e).clientX - r.left - 10) / (r.width - 28))); render(); this._emit('hy-input'); };
        wrap.addEventListener('pointerdown', e => { drag = true; fromE(e); ctx(); });
        window.addEventListener('pointermove', e => { if (drag)
            fromE(e); });
        window.addEventListener('pointerup', () => { if (drag) {
            drag = false;
            this._emit('hy-change');
        } });
        requestAnimationFrame(render);
    }
    _slider() {
        switch (this.variant) {
            case 'hairline':
                return html `<div class="hsh" data-val=${this.value}><div class="rail"></div><div class="fill"></div><div class="thumb"></div></div>`;
            case 'minimal':
                return html `<div class="hsd" data-val=${this.value}><div class="rail"></div><div class="end"></div><div class="knob"></div></div>`;
            case 'channel':
            default:
                return html `<div class="hsf" data-val=${this.value}><div class="track"><div class="fill"></div></div><div class="thumb"></div></div>`;
        }
    }
    render() {
        return html `
      <div class="col" style="width:100%;gap:6px">
        ${this._slider()}
        <div class="cval" part="value"></div>
      </div>
    `;
    }
};
HySlider.styles = KitElement.kitStyles;
__decorate([
    property({ reflect: true })
], HySlider.prototype, "variant", void 0);
__decorate([
    property({ type: Number, reflect: true })
], HySlider.prototype, "value", void 0);
HySlider = __decorate([
    customElement('hy-slider')
], HySlider);
export { HySlider };
