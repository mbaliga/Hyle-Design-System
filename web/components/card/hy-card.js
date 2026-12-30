var __decorate = (this && this.__decorate) || function (decorators, target, key, desc) {
    var c = arguments.length, r = c < 3 ? target : desc === null ? desc = Object.getOwnPropertyDescriptor(target, key) : desc, d;
    if (typeof Reflect === "object" && typeof Reflect.decorate === "function") r = Reflect.decorate(decorators, target, key, desc);
    else for (var i = decorators.length - 1; i >= 0; i--) if (d = decorators[i]) r = (c < 3 ? d(r) : c > 3 ? d(target, key, r) : d(target, key)) || r;
    return c > 3 && r && Object.defineProperty(target, key, r), r;
};
import { LitElement, css, html } from 'lit';
import { customElement, property, state } from 'lit/decorators.js';
/**
 * A surface container for grouping related content.
 *
 * @element hy-card
 * @slot header - Optional header region.
 * @slot - Default body content.
 * @slot footer - Optional footer region.
 */
let HyCard = class HyCard extends LitElement {
    constructor() {
        super(...arguments);
        /** Shadow depth. `flat` uses a border instead of a shadow. */
        this.elevation = 'sm';
        this._hasHeader = false;
        this._hasFooter = false;
    }
    _onHeaderSlotChange(event) {
        this._hasHeader = event.target.assignedNodes().length > 0;
    }
    _onFooterSlotChange(event) {
        this._hasFooter = event.target.assignedNodes().length > 0;
    }
    render() {
        return html `
      <div class="card" part="card">
        <div class="header ${this._hasHeader ? '' : 'hidden'}">
          <slot name="header" @slotchange=${this._onHeaderSlotChange}></slot>
        </div>
        <div class="body"><slot></slot></div>
        <div class="footer ${this._hasFooter ? '' : 'hidden'}">
          <slot name="footer" @slotchange=${this._onFooterSlotChange}></slot>
        </div>
      </div>
    `;
    }
};
HyCard.styles = css `
    :host {
      display: block;
    }
    .card {
      background: var(--color-background-surface, #fff);
      border-radius: var(--radius-lg, 12px);
      overflow: hidden;
    }
    :host([elevation='flat']) .card {
      border: var(--size-border-thin, 1px) solid var(--color-border-hairline, rgba(255, 255, 255, 0.08));
    }
    :host([elevation='sm']) .card {
      box-shadow: var(--shadow-sm, 0 1px 2px rgba(16, 24, 40, 0.06));
    }
    :host([elevation='md']) .card {
      box-shadow: var(--shadow-md, 0 4px 8px -2px rgba(16, 24, 40, 0.1));
    }
    :host([elevation='lg']) .card {
      box-shadow: var(--shadow-lg, 0 12px 24px -6px rgba(16, 24, 40, 0.14));
    }
    .header,
    .body,
    .footer {
      padding: var(--spacing-5, 20px);
    }
    .header {
      border-bottom: var(--size-border-thin, 1px) solid var(--color-border-hairline, rgba(255, 255, 255, 0.08));
      font-weight: var(--font-weight-semibold, 600);
      color: var(--color-text-primary, #161a23);
    }
    .footer {
      border-top: var(--size-border-thin, 1px) solid var(--color-border-hairline, rgba(255, 255, 255, 0.08));
    }
    .body {
      color: var(--color-text-secondary, #5f6b80);
      font-family: var(--font-family-sans);
      line-height: var(--font-line-height-normal, 1.5);
    }
    .hidden {
      display: none;
    }
    ::slotted([slot='header']) {
      margin: 0;
    }
  `;
__decorate([
    property({ reflect: true })
], HyCard.prototype, "elevation", void 0);
__decorate([
    state()
], HyCard.prototype, "_hasHeader", void 0);
__decorate([
    state()
], HyCard.prototype, "_hasFooter", void 0);
HyCard = __decorate([
    customElement('hy-card')
], HyCard);
export { HyCard };
