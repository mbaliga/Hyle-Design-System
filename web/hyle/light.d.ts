import { Base } from './style.js';
/**
 * <hy-light kind="local|cloud|open|dead">: where a thing came from, or that it needs you.
 * The shape carries it; the colour repeats it. `live` breathes on the 2.4s watched pulse.
 * On a light ground the light sits inside a dark mark, because it cannot glow on white. `label` is what a screen reader
 * hears; without one it is told nothing.
 */
export interface HyLight {
    kind: string;
    label: string;
    live: boolean;
}
export declare class HyLight extends Base {
    static observedAttributes: string[];
    private said;
    private kept;
    connectedCallback(): void;
    attributeChangedCallback(): void;
    private paint;
}
