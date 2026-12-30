import { Base } from './style.js';
export interface Region {
    x: number;
    y: number;
    w: number;
    h: number;
    cloud?: boolean; /** What it is, in a word or two, for a screen reader. */
    label?: string;
}
/**
 * <hy-mitosis>: for a thing that is not here yet. One cell grows and divides into the regions
 * the screen will have; each region lets go of its cell the moment its content lands.
 *
 *   loader.start(regions)      regions in the element's own pixels
 *   loader.stage()             a stage of the work finished: one division
 *   loader.land(id)            that region's content is here; show it now, the cell dissolves over it
 *   loader.stall(id) / fail(id)  it goes still, or it dies; a press there, or Enter from the keyboard, fires hy-retry with { id }
 *
 * `label` says what is loading. A screen reader hears that it is, that it is done, and what needs another try.
 * Nothing is drawn before 80ms and nothing divides before 300ms, so a quick load shows nothing.
 */
export interface HyMitosis {
    label: string;
}
export declare class HyMitosis extends Base {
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
    private hear;
    private ask;
    /** Frames drawn since start. Idle adds none. */
    frames: number;
    connectedCallback(): void;
    private christen;
    /** What is still coming, for a screen reader. The drawing is what is busy: a region that is busy may keep back what is said in it. Once nothing is, only the regions that need another try are left. */
    private tell;
    private say;
    /** A real button over each region that went still or died. The page can name a region with `label` in what it gives start(). */
    private offer;
    private unask;
    private themed;
    disconnectedCallback(): void;
    private get busy();
    private pale;
    private paint;
    private due?;
    private sized;
    /** It can be called before the element is in the page. The work then begins when it is. */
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
export interface HySubsurface {
    on: boolean;
    kind: string;
    amount: string | number;
}
export declare class HySubsurface extends Base {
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
