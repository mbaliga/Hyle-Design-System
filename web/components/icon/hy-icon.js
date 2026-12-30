var __decorate = (this && this.__decorate) || function (decorators, target, key, desc) {
    var c = arguments.length, r = c < 3 ? target : desc === null ? desc = Object.getOwnPropertyDescriptor(target, key) : desc, d;
    if (typeof Reflect === "object" && typeof Reflect.decorate === "function") r = Reflect.decorate(decorators, target, key, desc);
    else for (var i = decorators.length - 1; i >= 0; i--) if (d = decorators[i]) r = (c < 3 ? d(r) : c > 3 ? d(target, key, r) : d(target, key)) || r;
    return c > 3 && r && Object.defineProperty(target, key, r), r;
};
import { LitElement, css, html, nothing } from 'lit';
import { customElement, property } from 'lit/decorators.js';
import { ICONS } from './icons.js';
/**
 * A sharp-edged icon. Inherits `currentColor`, so it follows the surrounding
 * text colour (and the accent when placed on accent surfaces).
 *
 * @element hy-icon
 * @attr name - One of the registered icon names (see ICON_NAMES).
 * @attr size - Pixel size (square). Defaults to 24.
 * @attr label - Accessible label; when omitted the icon is decorative.
 */
let HyIcon = class HyIcon extends LitElement {
    constructor() {
        super(...arguments);
        this.name = '';
        this.size = 24;
        this.label = '';
    }
    render() {
        const glyph = ICONS[this.name];
        const labelled = this.label.length > 0;
        return html `
      <svg
        viewBox="0 0 24 24"
        width=${this.size}
        height=${this.size}
        role=${labelled ? 'img' : 'presentation'}
        aria-label=${labelled ? this.label : nothing}
        aria-hidden=${labelled ? nothing : 'true'}
      >
        ${glyph ?? nothing}
      </svg>
    `;
    }
};
HyIcon.styles = css `
    :host {
      display: inline-flex;
      color: inherit;
      vertical-align: middle;
    }
    svg {
      display: block;
      fill: none;
      stroke: currentColor;
      stroke-width: 2;
      stroke-linecap: butt;
      stroke-linejoin: miter;
    }
  `;
__decorate([
    property()
], HyIcon.prototype, "name", void 0);
__decorate([
    property({ type: Number })
], HyIcon.prototype, "size", void 0);
__decorate([
    property()
], HyIcon.prototype, "label", void 0);
HyIcon = __decorate([
    customElement('hy-icon')
], HyIcon);
export { HyIcon };
