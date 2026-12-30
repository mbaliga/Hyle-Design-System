var __decorate = (this && this.__decorate) || function (decorators, target, key, desc) {
    var c = arguments.length, r = c < 3 ? target : desc === null ? desc = Object.getOwnPropertyDescriptor(target, key) : desc, d;
    if (typeof Reflect === "object" && typeof Reflect.decorate === "function") r = Reflect.decorate(decorators, target, key, desc);
    else for (var i = decorators.length - 1; i >= 0; i--) if (d = decorators[i]) r = (c < 3 ? d(r) : c > 3 ? d(target, key, r) : d(target, key)) || r;
    return c > 3 && r && Object.defineProperty(target, key, r), r;
};
import { LitElement, css, html, nothing } from 'lit';
import { customElement, property } from 'lit/decorators.js';
/**
 * A device screen — the lit glass panel that carries displays (waveform, timer,
 * status). Warm-dark backlight with monospace ink. A `recording` flag breathes.
 *
 * @element hy-screen
 * @slot - Screen content.
 * @attr clock - Optional clock string in the status bar.
 * @attr status - Optional right-aligned status word.
 * @attr recording - Show a breathing REC dot.
 */
let HyScreen = class HyScreen extends LitElement {
    constructor() {
        super(...arguments);
        this.clock = '';
        this.status = '';
        this.recording = false;
    }
    render() {
        const showBar = this.clock || this.status || this.recording;
        return html `
      <div class="screen" part="screen">
        ${showBar
            ? html `<div class="bar">
              <span>${this.clock}</span>
              ${this.recording
                ? html `<span class="rec"><span class="dot"></span>REC</span>`
                : html `<span>${this.status}</span>`}
            </div>`
            : nothing}
        <slot></slot>
      </div>
    `;
    }
};
HyScreen.styles = css `
    :host {
      display: block;
    }
    .screen {
      border-radius: var(--radius-md, 8px);
      padding: 12px 14px;
      background: linear-gradient(180deg, #161310, #100e0b);
      color: #dddbd6;
      box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.05), inset 0 0 24px rgba(0, 0, 0, 0.6);
      font-family: var(--font-family-mono, ui-monospace, monospace);
    }
    .bar {
      display: flex;
      align-items: center;
      justify-content: space-between;
      font-size: 11px;
      letter-spacing: 0.12em;
      color: #8d8a84;
      margin-bottom: 10px;
    }
    .rec {
      display: inline-flex;
      align-items: center;
      gap: 6px;
      color: var(--color-feedback-danger, #e5564b);
    }
    .dot {
      width: 7px;
      height: 7px;
      border-radius: 50%;
      background: currentColor;
      box-shadow: 0 0 6px currentColor;
      animation: breathe var(--duration-pane, 2400ms) ease-in-out infinite;
    }
    @keyframes breathe {
      0%, 100% { opacity: 0.42; }
      50% { opacity: 0.9; }
    }
    @media (prefers-reduced-motion: reduce) {
      .dot { animation: none; }
    }
  `;
__decorate([
    property()
], HyScreen.prototype, "clock", void 0);
__decorate([
    property()
], HyScreen.prototype, "status", void 0);
__decorate([
    property({ type: Boolean, reflect: true })
], HyScreen.prototype, "recording", void 0);
HyScreen = __decorate([
    customElement('hy-screen')
], HyScreen);
export { HyScreen };
