var __decorate = (this && this.__decorate) || function (decorators, target, key, desc) {
    var c = arguments.length, r = c < 3 ? target : desc === null ? desc = Object.getOwnPropertyDescriptor(target, key) : desc, d;
    if (typeof Reflect === "object" && typeof Reflect.decorate === "function") r = Reflect.decorate(decorators, target, key, desc);
    else for (var i = decorators.length - 1; i >= 0; i--) if (d = decorators[i]) r = (c < 3 ? d(r) : c > 3 ? d(target, key, r) : d(target, key)) || r;
    return c > 3 && r && Object.defineProperty(target, key, r), r;
};
import { LitElement, css, html } from 'lit';
import { customElement, property } from 'lit/decorators.js';
/**
 * "Heartbeat, not weather" — the ambient-emission primitive. Wraps content
 * (typically a provenance light) and breathes its glow on a slow, regular,
 * low-amplitude cycle that *means* alive / connected / watched — never churn.
 *
 * The web counterpart of the Kotlin `Pulse` contract:
 *   watched ≈ Pulse.WATCHED (2.4 s, 42–78% alpha) · still ≈ Pulse.STILL.
 *
 * @element hy-pulse
 * @slot - The element that should breathe (e.g. a coloured dot).
 * @attr state - still | watched | active.
 */
let HyPulse = class HyPulse extends LitElement {
    constructor() {
        super(...arguments);
        this.state = 'watched';
    }
    render() {
        return html `<span class="breath" part="breath"><slot></slot></span>`;
    }
};
HyPulse.styles = css `
    :host {
      display: inline-flex;
    }
    .breath {
      display: inline-flex;
      animation: hy-breathe var(--_period, 2400ms) ease-in-out infinite;
    }
    :host([state='still']) .breath {
      animation: none;
      opacity: 1;
    }
    :host([state='watched']) .breath {
      --_period: var(--duration-pane, 2400ms);
      --_min: 0.42;
      --_max: 0.78;
    }
    :host([state='active']) .breath {
      --_period: 1000ms;
      --_min: 0.55;
      --_max: 1;
    }
    @keyframes hy-breathe {
      0%,
      100% {
        opacity: var(--_min, 0.42);
      }
      50% {
        opacity: var(--_max, 0.78);
      }
    }
    @media (prefers-reduced-motion: reduce) {
      .breath {
        animation: none;
        opacity: var(--_max, 1);
      }
    }
  `;
__decorate([
    property({ reflect: true })
], HyPulse.prototype, "state", void 0);
HyPulse = __decorate([
    customElement('hy-pulse')
], HyPulse);
export { HyPulse };
