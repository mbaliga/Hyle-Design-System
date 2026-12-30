var __decorate = (this && this.__decorate) || function (decorators, target, key, desc) {
    var c = arguments.length, r = c < 3 ? target : desc === null ? desc = Object.getOwnPropertyDescriptor(target, key) : desc, d;
    if (typeof Reflect === "object" && typeof Reflect.decorate === "function") r = Reflect.decorate(decorators, target, key, desc);
    else for (var i = decorators.length - 1; i >= 0; i--) if (d = decorators[i]) r = (c < 3 ? d(r) : c > 3 ? d(target, key, r) : d(target, key)) || r;
    return c > 3 && r && Object.defineProperty(target, key, r), r;
};
import { html } from 'lit';
import { customElement } from 'lit/decorators.js';
import { KitElement } from '../../kit/kit-element.js';
import { SFX, HX, ctx } from '../../kit/kit-runtime.js';
/**
 * An analogue joystick — extracted verbatim from the Tactile Kit's
 * "Dial & Joystick" section (line 778, behaviour lines 843–869). Drag the knob
 * within its bowl; the four direction arrows glow as you push and the knob
 * springs back to centre on release. Held arrow keys push it as far as it goes. The travel edge ticks (haptic); the
 * release clicks (audio).
 *
 * @element hy-joystick
 * @fires hy-input  - `detail.{x,y}` normalised -1..1 as the stick moves.
 * @fires hy-change - `detail.{x:0,y:0}` on release.
 */
let HyJoystick = class HyJoystick extends KitElement {
    firstUpdated() {
        const emit = (type, x, y) => this.dispatchEvent(new CustomEvent(type, { detail: { x, y }, bubbles: true, composed: true }));
        // Verbatim from the kit (lines 843–857), scoped to the shadow root.
        this.renderRoot.querySelectorAll('.joy2').forEach((stickEl) => {
            const stick = stickEl;
            var housing = stick.querySelector('.j2-housing'), bowl = stick.querySelector('.j2-bowl'), knob = stick.querySelector('.j2-knob'), knobSh = stick.querySelector('.j2-ksh');
            var A = {
                up: stick.querySelector('.j2a-up'),
                down: stick.querySelector('.j2a-down'),
                left: stick.querySelector('.j2a-left'),
                right: stick.querySelector('.j2a-right'),
            };
            A.up.dataset.base = 'translate(-50%,-50%)';
            A.down.dataset.base = 'translate(-50%,-50%) rotate(180deg)';
            A.left.dataset.base = 'translate(-50%,-50%) rotate(-90deg)';
            A.right.dataset.base = 'translate(-50%,-50%) rotate(90deg)';
            var cx = 0, cy = 0, maxTravel = 0, baseDrop = 0, active = false, atEdge = false, curx = 0, cury = 0;
            function measure() {
                var r = housing.getBoundingClientRect();
                cx = r.left + r.width / 2;
                cy = r.top + r.height / 2;
                var bR = bowl.getBoundingClientRect().width / 2, kR = knob.getBoundingClientRect().width / 2;
                maxTravel = bR - kR * 0.8;
                baseDrop = kR * 0.16;
                place(0, 0);
            }
            function place(dx, dy) {
                knob.style.transform =
                    'translate(-50%,-50%) translate(' + dx.toFixed(1) + 'px,' + dy.toFixed(1) + 'px)';
                knobSh.style.transform =
                    'translate(-50%,-50%) translate(' +
                        (dx * 1.12).toFixed(1) +
                        'px,' +
                        (dy * 1.12 + baseDrop).toFixed(1) +
                        'px)';
            }
            function setArrow(el, t) {
                el.style.filter =
                    'drop-shadow(0 0 ' +
                        (5 + t * 15).toFixed(1) +
                        'px rgba(var(--acc-rgb),.6)) drop-shadow(0 0 ' +
                        (3 + t * 4).toFixed(1) +
                        'px rgba(var(--acc-rgb),.6)) brightness(' +
                        (1 + t * 0.45).toFixed(2) +
                        ')';
                el.style.transform = el.dataset.base + ' scale(' + (1 + t * 0.16).toFixed(2) + ')';
            }
            function render() {
                setArrow(A.up, Math.max(0, cury));
                setArrow(A.down, Math.max(0, -cury));
                setArrow(A.right, Math.max(0, curx));
                setArrow(A.left, Math.max(0, -curx));
            }
            function update(px, py) {
                var dx = px - cx, dy = py - cy;
                var d = Math.hypot(dx, dy);
                if (maxTravel > 0 && d > maxTravel) {
                    var k = maxTravel / d;
                    dx *= k;
                    dy *= k;
                    if (!atEdge) {
                        HX.tick();
                        atEdge = true;
                    }
                }
                else
                    atEdge = false;
                place(dx, dy);
                curx = maxTravel > 0 ? dx / maxTravel : 0;
                cury = maxTravel > 0 ? -dy / maxTravel : 0;
                render();
                emit('hy-input', curx, cury);
            }
            function onDown(e) {
                measure();
                active = true;
                atEdge = false;
                stick.classList.add('active');
                stick.classList.remove('snapping');
                try {
                    housing.setPointerCapture(e.pointerId);
                }
                catch (_) { }
                ctx();
                HX.tick();
                var p = e.touches ? e.touches[0] : e;
                update(p.clientX, p.clientY);
                e.preventDefault();
            }
            function onMove(e) {
                if (!active)
                    return;
                var p = e.touches ? e.touches[0] : e;
                update(p.clientX, p.clientY);
            }
            function onUp() {
                if (!active)
                    return;
                active = false;
                stick.classList.remove('active');
                stick.classList.add('snapping');
                place(0, 0);
                curx = 0;
                cury = 0;
                render();
                SFX.click(0.12);
                emit('hy-change', 0, 0);
            }
            housing.addEventListener('pointerdown', onDown);
            housing.addEventListener('pointermove', onMove);
            housing.addEventListener('pointerup', onUp);
            housing.addEventListener('pointercancel', onUp);
            housing.addEventListener('lostpointercapture', onUp);
            // The keyboard: a held arrow is a full push, two make a diagonal, letting go springs back.
            const held = new Set(), WAY = { ArrowUp: [0, -1, 'up'], ArrowDown: [0, 1, 'down'], ArrowLeft: [-1, 0, 'left'], ArrowRight: [1, 0, 'right'] };
            const push = () => {
                const x = [...held].reduce((a, k) => a + WAY[k][0], 0), y = [...held].reduce((a, k) => a + WAY[k][1], 0), n = Math.hypot(x, y) || 1;
                housing.setAttribute('aria-valuetext', [...held].map((k) => WAY[k][2]).join(' and ') || 'centre');
                if (!held.size) {
                    onUp();
                    return;
                }
                if (!active) {
                    measure();
                    active = true;
                    stick.classList.add('active');
                    stick.classList.remove('snapping');
                    HX.tick();
                }
                update(cx + (x / n) * maxTravel, cy + (y / n) * maxTravel);
            };
            housing.tabIndex = 0;
            for (const [k, v] of [['role', 'slider'], ['aria-roledescription', 'joystick'], ['aria-label', this.getAttribute('label') ?? 'Joystick'], ['aria-valuemin', '-1'], ['aria-valuemax', '1'], ['aria-valuenow', '0'], ['aria-valuetext', 'centre']])
                housing.setAttribute(k, v);
            housing.addEventListener('keydown', (e) => { if (!(e.key in WAY) || e.ctrlKey || e.metaKey || e.altKey)
                return; e.preventDefault(); if (!held.has(e.key)) {
                held.add(e.key);
                push();
            } });
            housing.addEventListener('keyup', (e) => { if (held.delete(e.key))
                push(); });
            housing.addEventListener('blur', () => { if (held.size) {
                held.clear();
                push();
            } });
            window.addEventListener('resize', measure);
            measure();
        });
    }
    render() {
        return html `
      <div class="joy2">
        <span class="j2a j2a-up"
          ><svg viewBox="0 0 28 26">
            <polygon points="14,5 23.5,22 4.5,22" stroke-width="4" stroke-linejoin="round" /></svg
        ></span>
        <span class="j2a j2a-down"
          ><svg viewBox="0 0 28 26">
            <polygon points="14,5 23.5,22 4.5,22" stroke-width="4" stroke-linejoin="round" /></svg
        ></span>
        <span class="j2a j2a-left"
          ><svg viewBox="0 0 28 26">
            <polygon points="14,5 23.5,22 4.5,22" stroke-width="4" stroke-linejoin="round" /></svg
        ></span>
        <span class="j2a j2a-right"
          ><svg viewBox="0 0 28 26">
            <polygon points="14,5 23.5,22 4.5,22" stroke-width="4" stroke-linejoin="round" /></svg
        ></span>
        <div class="j2-housing">
          <div class="j2-bowl"></div>
          <div class="j2-ksh"></div>
          <div class="j2-knob"></div>
        </div>
      </div>
    `;
    }
};
HyJoystick.styles = KitElement.kitStyles;
HyJoystick = __decorate([
    customElement('hy-joystick')
], HyJoystick);
export { HyJoystick };
