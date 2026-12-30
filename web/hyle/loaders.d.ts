export interface Region {
    x: number;
    y: number;
    w: number;
    h: number;
    cloud?: boolean;
}
/**
 * <hy-mitosis>: for a thing that is not here yet. One cell grows and divides into the regions
 * the screen will have; each region lets go of its cell the moment its content lands.
 *
 *   loader.start(regions)      regions in the element's own pixels
 *   loader.stage()             a stage of the work finished: one division
 *   loader.land(id)            that region's content is here; show it now, the cell dissolves over it
 *   loader.stall(id) / fail(id)  it goes still, or it dies; a tap fires hy-retry with { id }
 *
 * Nothing is drawn before 80ms and nothing divides before 300ms, so a quick load shows nothing.
 */
export declare class HyMitosis extends HTMLElement {
    private c;
    private g;
    private map;
    private root;
    private order;
    private cells;
    private st;
    private W;
    private H;
    private t0;
    private divided;
    private wanted;
    private lastDiv;
    private grow;
    private formedAt;
    private raf;
    private ky;
    private quiet;
    private col;
    /** Frames drawn since start. Idle adds none. */
    frames: number;
    connectedCallback(): void;
    disconnectedCallback(): void;
    private get busy();
    private paint;
    start(regions: Record<string, Region>, opt?: {
        quiet?: boolean;
    }): void;
    /** Drop everything at once: the work was called off. */
    clear(): void;
    /** In two halves: Chromium 158's software canvas drops a lone clear that covers all of it. */
    private wipe;
    stage(): void;
    land(id: string): void;
    stall(id: string): void;
    fail(id: string): void;
    private end;
    private regrow;
    private cell;
    private divide;
    private size;
    private kick;
    private frame;
    private draw;
    private nucleus;
}
/**
 * <hy-subsurface kind="local|cloud" amount="0..1">: for a thing that is here while work goes on in it.
 * Light moves under the surface: an eighth of the size, at most 20 draws a second, none at rest.
 */
export declare class HySubsurface extends HTMLElement {
    static observedAttributes: string[];
    private c?;
    private g;
    private img?;
    private env;
    private stir;
    private ox;
    private last;
    private raf;
    frames: number;
    connectedCallback(): void;
    disconnectedCallback(): void;
    attributeChangedCallback(n: string): void;
    private wake;
    private frame;
    private paint;
}
