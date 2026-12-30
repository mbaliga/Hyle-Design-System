var __decorate = (this && this.__decorate) || function (decorators, target, key, desc) {
    var c = arguments.length, r = c < 3 ? target : desc === null ? desc = Object.getOwnPropertyDescriptor(target, key) : desc, d;
    if (typeof Reflect === "object" && typeof Reflect.decorate === "function") r = Reflect.decorate(decorators, target, key, desc);
    else for (var i = decorators.length - 1; i >= 0; i--) if (d = decorators[i]) r = (c < 3 ? d(r) : c > 3 ? d(target, key, r) : d(target, key)) || r;
    return c > 3 && r && Object.defineProperty(target, key, r), r;
};
import { css, html } from 'lit';
import { customElement, property } from 'lit/decorators.js';
import { KitElement } from '../../kit/kit-element.js';
/**
 * A speaker grille — a perforated panel surface, lifted verbatim from the kit's
 * Surfaces section (line 808: `<div class="grille" style="width:100%;height:64px"></div>`).
 * The kit's `.grille` class carries the whole perforated look; the element fills
 * the host width and takes its height from the `height` property.
 *
 * @element hy-grille
 */
let HyGrille = class HyGrille extends KitElement {
    constructor() {
        super(...arguments);
        this.height = '64px';
    }
    render() {
        return html `<div class="grille" part="grille" style="width:100%;height:${this.height}"></div>`;
    }
};
HyGrille.styles = [
    KitElement.kitStyles,
    css `
      :host {
        display: block;
      }
    `,
];
__decorate([
    property()
], HyGrille.prototype, "height", void 0);
HyGrille = __decorate([
    customElement('hy-grille')
], HyGrille);
export { HyGrille };
/**
 * A panel jack / socket — lifted verbatim from the kit's Surfaces section
 * (line 811: `<div class="jack"></div>`). The kit's `.jack` class carries the
 * whole machined-socket look, including its size.
 *
 * @element hy-jack
 */
let HyJack = class HyJack extends KitElement {
    render() {
        return html `<div class="jack" part="jack"></div>`;
    }
};
HyJack.styles = [
    KitElement.kitStyles,
    css `
      :host {
        display: inline-block;
      }
    `,
];
HyJack = __decorate([
    customElement('hy-jack')
], HyJack);
export { HyJack };
