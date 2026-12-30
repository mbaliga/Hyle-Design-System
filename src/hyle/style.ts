/** The ground a part of the page stands on, light or dark, through any shadow roots around it. */
export const ground = (el: Element): 'dark' | 'light' => {
  for (let at: Element | null = el; at; ) { const on = at.closest('[data-theme]'); if (on) return on.getAttribute('data-theme') === 'light' ? 'light' : 'dark'; const r = at.getRootNode(); at = r instanceof ShadowRoot ? r.host : null; }
  return 'dark';
};

/**
 * Every documented attribute is a property as well. React and Vue write the property when an element has one of that name,
 * so none of these names may be used for anything else inside an element. `flags` are on or off.
 */
export const reflect = (on: { prototype: HTMLElement }, names: string[], flags: string[] = []): void => {
  const at = on.prototype;
  for (const k of names) Object.defineProperty(at, k, { configurable: true, enumerable: true, get(this: HTMLElement) { return this.getAttribute(k) ?? ''; }, set(this: HTMLElement, v: unknown) { if (v === null || v === undefined || v === false) this.removeAttribute(k); else this.setAttribute(k, v === true ? '' : String(v)); } });
  for (const k of flags) Object.defineProperty(at, k, { configurable: true, enumerable: true, get(this: HTMLElement) { return this.hasAttribute(k); }, set(this: HTMLElement, v: unknown) { this.toggleAttribute(k, v === '' || !!v); } });
};
/** A property the page set before the element was defined lies on top of the real one. It is taken off and set again. */
export const lift = (el: HTMLElement): void => {
  const own = el as unknown as Record<string, unknown>;
  for (const k of Object.keys(el)) for (let p = Object.getPrototypeOf(el); p; p = Object.getPrototypeOf(p)) { const d = Object.getOwnPropertyDescriptor(p, k); if (!d) continue; if (d.set) { const v = own[k]; delete own[k]; own[k] = v; } break; }
};

/** What an element extends. On a server there is no HTMLElement: the file still loads there, and the elements start in the browser. */
export const Base = (typeof HTMLElement === 'undefined' ? class {} : HTMLElement) as typeof HTMLElement;

const SAID = {
  local: 'On this device', cloud: 'Elsewhere', open: 'Needs you', dead: 'Did not work',
  needed: 'Needed', select: 'Select', choose: 'Choose', yes: 'Yes', no: 'No',
  dark: 'Dark', light: 'Light', toLight: 'Dark. Press for light.', toDark: 'Light. Press for dark.', system: 'Follow the system',
  working: 'Working', done: 'Done', loading: 'Loading', stalled: 'Still waiting. Try again', failed: 'Did not load. Try again', whole: 'Loaded',
};
let telling = false;
/** Every word Hyle says by itself. Set your own at any time, `Object.assign(words, { needed: 'Requis' })`, and what is on the page follows. */
export const words: typeof SAID = new Proxy(SAID, {
  set(all, k, v) {
    (all as Record<string | symbol, string>)[k] = v;
    if (!telling && typeof document !== 'undefined') { telling = true; queueMicrotask(() => { telling = false; document.dispatchEvent(new CustomEvent('hy-words')); }); }
    return true;
  },
});

type Stop = [number, string];
/** How a shape is lit, always from above: a violet one has a bright top, its own colour where the words sit and a deep foot. A chosen tile keeps its light lower. */
const FILLS: Record<string, [number, Stop[]]> = {
  body: [0.25, [[0, 'pressed'], [0.55, 'control'], [1, 'pane']]],
  lit: [0.22, [[0, 'accent-top'], [0.2, 'accent-lit'], [0.62, 'accent'], [0.84, 'accent-shade'], [1, 'accent-foot']]],
  on: [0.22, [[0, 'accent-top'], [0.45, 'accent-ink'], [0.84, 'accent-held'], [1, 'accent-foot']]],
  // A cell of several lines keeps its deep foot under the words, not behind the last of them.
  'lit-tall': [0.05, [[0, 'accent-top'], [0.1, 'accent-lit'], [0.9, 'accent'], [0.96, 'accent-shade'], [1, 'accent-foot']]],
  'on-tall': [0.05, [[0, 'accent-top'], [0.3, 'accent-ink'], [0.9, 'accent-ink'], [0.96, 'accent-held'], [1, 'accent-foot']]],
};
/** The gradients, named hy-body, hy-lit and hy-on. A column is drawn turned, so its own are turned back. */
export const fills = (id = ''): string => Object.entries(FILLS).flatMap(([k, [lean, stops]]) => ['', '-col'].map((col) => `<linearGradient id="hy-${k}${col}${id}" x1="0" y1="0" ${col ? `x2="1" y2="${lean}"` : `x2="${lean}" y2="1"`}>${stops.map(([at, c]) => `<stop offset="${at}" class="hy-at-${c}"/>`).join('')}</linearGradient>`)).join('');
/** Points every fill at one theme's gradients. */
export const filled = (id: string): [string, string][] => Object.keys(FILLS).flatMap((k) => ['', '-col'].map((col): [string, string] => [`fill-${k}${col}`, `url(#hy-${k}${col}${id})`]));
const pointed = (id: string) => filled(id).map(([k, v]) => `--hy-${k}: ${v};`).join(' ');

const STOPS = [...new Set(Object.values(FILLS).flatMap(([, stops]) => stops.map(([, c]) => c)))].map((c) => `.hy-at-${c} { stop-color: var(--hy-${c}); }`).join(' ');

/** One stylesheet for every element here. Colours are roles (--hy-*) from tokens/theme.json, never values. */
export const css = `
@property --hy-t { syntax: '<number>'; inherits: true; initial-value: 0; }
hy-cells, hy-capsule, hy-select, hy-switch, hy-theme, hy-light, hy-mitosis, hy-subsurface { font-family: var(--hy-face, system-ui, sans-serif); -webkit-tap-highlight-color: transparent; }
hy-cells, hy-cells *, hy-capsule, hy-capsule *, hy-select *, hy-switch, hy-switch *, hy-theme * { box-sizing: border-box; }
:where(hy-cells, hy-capsule, hy-select, hy-switch, hy-theme, hy-light, hy-mitosis, hy-subsurface, hy-cells > button)[hidden] { display: none !important; }
.hy-defs { position: absolute; width: 0; height: 0; overflow: hidden; } ${STOPS} .hy-at-native { stop-color: var(--color-provenance-native); } .hy-at-cloud { stop-color: var(--color-provenance-cloud); }
/* A gradient takes its colours where it stands, so each ground has its own: a dark part of a light page is lit as dark. */
[data-theme="dark"] { ${pointed('-dark')} } [data-theme="light"] { ${pointed('-light')} }
/* The ring round what has focus is drawn from the first key until a pointer is used. */
:root { --hy-ring: 0px; } .hy-kbd { --hy-ring: 2px; }

/* Light: a disc was made here, a ring came from elsewhere, a broken ring needs you. */
hy-light { display: inline-block; width: 1em; height: 1em; vertical-align: -.12em; font-size: 14px; }
hy-light svg { display: block; width: 100%; height: 100%; overflow: visible; }
hy-light .mk { fill: var(--hy-mark-fill, var(--hy-mark)); }
[data-theme="dark"] { --hy-mark-fill: none; } [data-theme="light"] { --hy-mark-fill: initial; }
hy-light .disc { fill: var(--color-provenance-native); }
hy-light .ring { fill: none; stroke: var(--color-provenance-cloud); stroke-width: 17; }
hy-light .open { fill: none; stroke: var(--hy-signal); stroke-width: 17; stroke-linecap: round; stroke-dasharray: 118 80; }
hy-light .dead { fill: var(--hy-signal); }
hy-light .halo { opacity: .8; }
hy-light[live] .halo { animation: hy-breath var(--duration-pulse, 2400ms) ease-in-out infinite; animation-play-state: var(--hy-loops, running); }
@keyframes hy-breath { 50% { opacity: .3; transform: scale(.86); } }
hy-light .halo { transform-box: fill-box; transform-origin: center; }

/* Cells */
hy-cells { position: relative; display: inline-flex; vertical-align: top; min-width: 0; max-width: 100%; touch-action: manipulation; }
hy-cells[data-col] { flex-direction: column; }
/* Beside other things a button is never narrower than its longest word. A group is, for a moment, so that it can be seen to stand up. */
hy-cells:is([data-col], :not(:has(> button ~ button))) { min-width: auto; }
hy-cells > svg { position: absolute; inset: 0; width: 100%; height: 100%; overflow: visible; pointer-events: none; }
hy-cells > svg path { fill: var(--hy-fill-body, url(#hy-body)); stroke: var(--hy-edge); stroke-opacity: .55; stroke-width: 1; }
hy-cells[data-col] > svg path.tile { fill: var(--hy-fill-body-col, url(#hy-body-col)); }
hy-cells > svg path.primary { fill: var(--hy-fill-lit, url(#hy-lit)); stroke: none; } hy-cells[data-col] > svg path.tile.primary { fill: var(--hy-fill-lit-col, url(#hy-lit-col)); } hy-cells > svg path.primary.tall { fill: var(--hy-fill-lit-tall, url(#hy-lit-tall)); } hy-cells[data-col] > svg path.tile.primary.tall { fill: var(--hy-fill-lit-tall-col, url(#hy-lit-tall-col)); }
hy-cells > svg path.dormant { fill: none; stroke-opacity: .8; stroke-dasharray: 3 4; }
hy-cells > svg path.body.open { stroke-opacity: .85; }
hy-cells > svg path.twin { fill: var(--hy-pane); stroke-opacity: .8; } hy-cells > svg path.glass { fill: var(--hy-ground); stroke-opacity: .8; } hy-cells > svg path.held { fill: var(--hy-ink-3); stroke: none; } hy-cells > svg path.held.primary { fill: var(--hy-on-accent); } hy-cells > svg path.held.on { fill: var(--hy-ground); }
hy-cells > svg path:is(.body, .tile).died { stroke: var(--hy-signal); stroke-opacity: 1; stroke-width: 1.5; stroke-dasharray: 7 5; }
hy-cells > svg .bead { fill: var(--hy-local-ink); } hy-cells > svg .bead.onto { fill: var(--hy-on-accent); } hy-cells > svg .bead.away { fill: none; stroke: var(--hy-cloud-ink); stroke-width: 2; }
hy-cells > svg path.loose { fill: none; stroke: var(--hy-signal); stroke-opacity: 1; stroke-width: 1.5; }
hy-cells > svg path.frame { fill: var(--hy-ground); stroke: none; } hy-cells > svg path.rim { fill: none; stroke-opacity: .8; }
hy-cells > svg path.tile { stroke: none; } hy-cells > svg path:is(.tile, .body, .part).on { fill: var(--hy-fill-on, url(#hy-on)); } hy-cells > svg path:where(.body, .part).on { stroke: none; } hy-cells[data-col] > svg path.tile.on { fill: var(--hy-fill-on-col, url(#hy-on-col)); }
hy-cells > svg path:is(.tile, .body).on.tall { fill: var(--hy-fill-on-tall, url(#hy-on-tall)); } hy-cells[data-col] > svg path.tile.on.tall { fill: var(--hy-fill-on-tall-col, url(#hy-on-tall-col)); }
/* Violet whose work runs on this device has a radium edge. The role is clear on light, where nothing can glow. */
hy-cells > svg path.local:where(.body.primary, .body.on, .tile.on) { stroke: var(--hy-local-rim); stroke-opacity: 1; stroke-width: 2; filter: drop-shadow(0 0 7px color-mix(in srgb, var(--hy-local-rim) 60%, transparent)); }
hy-cells > svg path.tile.dormant, hy-cells > svg path:is(.tile, .body, .part).dormant.on.on { fill: none; } hy-cells > svg path:is(.body, .part).dormant.on { stroke: var(--hy-edge); }
hy-cells > svg path.join { fill: var(--hy-control); stroke: none; }
hy-cells > svg path.gap { fill: none; stroke: var(--hy-ground); stroke-opacity: 1; stroke-width: 4; } hy-cells > svg path.gap.out { stroke: var(--hy-ink); stroke-width: 8; }
hy-cells > svg path.body.focus:not(.primary, .on), hy-cells > svg path.ring { stroke: var(--hy-accent-ink); stroke-opacity: 1; stroke-width: 2; } hy-cells > svg path.ring { fill: none; } hy-cells > svg path.tile:is(.on, .primary) ~ path.ring { stroke: var(--hy-ink); }
hy-cells { --cell: var(--hy-size, 48px); } hy-cells[size="large"] { --cell: calc(var(--hy-size, 48px) * 4 / 3); }
hy-cells > button { position: relative; display: block; flex: 1 1 auto; min-height: var(--cell); line-height: var(--cell); min-width: 52px; max-width: 100%; margin: 0; padding: 0 calc(var(--cell) * .42); overflow: hidden; text-overflow: ellipsis; text-align: center; border: 0; background: none; color: var(--hy-ink-2); font: inherit; font-size: calc(var(--cell) * .18 + 6.4px); font-weight: 500; white-space: nowrap; cursor: pointer; outline: 0; transition: color 120ms, opacity 160ms; user-select: none; -webkit-user-select: none; }
/* On its own, or standing in a column, a button takes as many lines as its name needs. */
hy-cells > button:only-of-type, hy-cells[data-col] > button { white-space: normal; overflow-wrap: break-word; line-height: 1.25; padding-block: calc((var(--cell) - 1.25em) / 2); }
hy-cells > button > hy-light { margin-inline-end: 9px; } hy-cells[data-loose] > button { flex: 0 0 auto; }
hy-cells > button[data-act="send"] { padding-inline-end: calc(var(--cell) * .5); } hy-cells > button[data-act="back"] { padding-inline-start: calc(var(--cell) * .5); }
hy-cells > button[data-act="reduce"] { padding-inline-end: calc(var(--cell) * .58); } hy-cells > button[data-act="join"], hy-cells > button[data-act="keep"], hy-cells > button[data-act="remove"] { padding-inline-end: calc(var(--cell) * .84); } hy-cells > button[data-form="more"] { padding-inline-end: calc(var(--cell) * .54); }
hy-cells > button[data-act="find"] { padding-inline: calc(var(--cell) * .5 - 7px) calc(var(--cell) * .3); } hy-cells > button[data-act="find"] > hy-light { margin-inline-end: calc(var(--cell) * .64 - 7px); } hy-cells > button[data-act="find"]:not([data-where]) { padding-inline-start: calc(var(--cell) * 1.14); }
hy-cells[fill] { display: flex; } hy-cells[fill]:not([data-loose], [data-col]) > button { flex: 1 1 0; min-width: min-content; padding-inline: 8px; }
hy-cells[data-col] > button { flex: none; text-align: start; } hy-cells[data-tight] > button { padding-inline: 13px; }
hy-cells > button:hover { color: var(--hy-ink); }
hy-cells > button[data-form="primary"] { color: var(--hy-on-accent); }
hy-cells > button[data-form="dormant"] { color: var(--hy-ink-3); cursor: default; }
hy-cells > button:disabled, hy-cells > button[aria-disabled="true"], hy-cells[disabled] > button { color: var(--hy-ink-3); cursor: default; } hy-cells > button:is(:disabled, [aria-disabled="true"]):is([aria-checked="true"], [aria-pressed="true"]), hy-cells[disabled] > button:is([aria-checked="true"], [aria-pressed="true"]) { color: var(--hy-ink); text-decoration: underline; text-underline-offset: .3em; }
hy-cells > .hint { position: absolute; top: calc(100% + 7px); inset-inline-start: 0; width: max-content; max-width: var(--wide, 100%); white-space: normal; text-align: start; font-size: 13px; line-height: 1.2; color: var(--hy-ink); } hy-cells[data-needed] { margin-bottom: calc(var(--said, 16px) + 14px); } hy-cells:not([data-needed]) > .hint { display: none; }
hy-cells[data-needed] > svg path.rim { stroke: var(--hy-signal); stroke-opacity: 1; stroke-width: 2; stroke-dasharray: 7 5; }
hy-cells > button[aria-checked="true"], hy-cells > button[aria-pressed="true"] { color: var(--hy-ground); font-weight: 600; }
hy-cells > button[aria-checked="true"] > hy-light, hy-cells > button[aria-pressed="true"] > hy-light { background: var(--color-palette-matter-black-silicon); border-radius: 50%; box-shadow: 0 0 0 4px var(--color-palette-matter-black-silicon); }
hy-cells > button.unborn, hy-cells > button[data-split] > * { opacity: 0; transition: none; } hy-cells > button[data-split][data-split] { color: transparent; transition: none; }
hy-cells .hy-menu { position: absolute; z-index: 30; top: calc(100% + 10px); inset-inline-start: 0; max-width: none; width: max-content; isolation: isolate; } hy-cells .hy-menu[data-up] { top: auto; bottom: calc(100% + 10px); }
hy-cells .hy-menu[popover] { inset: auto; margin: 0; padding: 0; border: 0; height: auto; overflow: visible; background: none; color: inherit; } hy-cells .hy-menu[data-col] { max-width: calc(100vw - 24px); }
hy-cells .hy-menu::before { content: ""; position: absolute; inset: -8px -10px; z-index: -1; border-radius: 30px; background: var(--hy-ground); filter: blur(7px); }

/* Capsule: one silhouette for fields, choices and switches. All sizes hang off --h. */
:is(.hy-cap, hy-capsule, hy-switch) { --h: calc(var(--hy-size, 48px) * 13 / 12); --reach: 55; --from: calc(var(--h) / 2); position: relative; display: block; height: var(--h); border-radius: 999px; background: var(--hy-pane); color: var(--hy-ink); isolation: isolate; --hy-t: 0; --c: transparent; transition: --hy-t var(--duration-wash, 640ms) cubic-bezier(.22,.7,.2,1); font-size: calc(var(--h) * .35); }
:is(.hy-cap, hy-capsule, hy-switch)::before { content: ""; position: absolute; inset: 0; z-index: -1; border-radius: inherit; opacity: 0; background: radial-gradient(circle farthest-corner at var(--from) calc(var(--h) / 2), var(--c) 0, transparent calc(var(--hy-t) * var(--reach) * 1%)); transition: opacity 360ms; }
:is(.hy-cap, hy-capsule, hy-switch)[data-wash] { --hy-t: 1; }
:is(.hy-cap, hy-capsule, hy-switch)[data-wash]::before { opacity: 1; transition: opacity 50ms linear; }
:is(.hy-cap, hy-capsule, hy-switch) .badge { position: absolute; inset-inline-start: 0; top: 0; width: var(--h); height: var(--h); pointer-events: none; z-index: 2; overflow: visible; }
:is(.hy-cap, hy-capsule, hy-switch) .badge > g { opacity: 0; transform: scale(.75); transition: opacity 240ms, transform 240ms; }
:is(.hy-cap, hy-capsule, hy-switch)[data-glyph="dot"] .dot, :is(.hy-cap, hy-capsule, hy-switch)[data-glyph="off"] .off, :is(.hy-cap, hy-capsule, hy-switch)[data-glyph="alert"] .alert, :is(.hy-cap, hy-capsule, hy-switch)[data-glyph="check"] .check, :is(.hy-cap, hy-capsule, hy-switch)[data-glyph="star"] .star { opacity: 1; transform: none; }
:is(.hy-cap, hy-capsule, hy-switch) .plain { fill: var(--hy-badge); }
:is(.hy-cap, hy-capsule, hy-switch) :is(.dot, .off) .plain { stroke: var(--hy-edge); stroke-width: 6; }
/* Tells the field when what the page put in it becomes right or wrong, however that came about. */
@keyframes hy-right { from { outline-color: transparent; } } @keyframes hy-wrong { from { outline-color: transparent; } } @keyframes hy-shut { from { outline-color: transparent; } }
hy-capsule input:valid { animation: hy-right 1ms !important; } hy-capsule input:invalid { animation: hy-wrong 1ms !important; } hy-capsule input:disabled { animation: hy-shut 1ms !important; }
:is(.hy-cap, hy-capsule, hy-switch) .alert circle.bg { fill: var(--hy-signal); } :is(.hy-cap, hy-capsule, hy-switch) .check circle.bg { fill: var(--hy-ok); transition: fill 320ms; }
:is(.hy-cap, hy-capsule, hy-switch) .mk { fill: var(--color-palette-matter-black-silicon); stroke: none; } :is(.hy-cap, hy-capsule, hy-switch) .check path { stroke: var(--color-palette-matter-black-silicon); fill: none; stroke-width: 14; }
:is(.hy-cap, hy-capsule, hy-switch)[data-held] .check circle.bg { fill: var(--hy-accent); }
:is(.hy-cap, hy-capsule, hy-switch) .star path { fill: var(--hy-accent-ink); }
:is(.hy-cap, hy-capsule, hy-switch) input, :is(.hy-cap, hy-capsule, hy-switch) .value { position: absolute; inset: 0; width: 100%; height: 100%; margin: 0; border: 0; outline: 0; background: none; color: var(--hy-ink); font: inherit; text-align: start; border-radius: 999px; padding: 0; padding-inline: calc(var(--h) * 1.08) calc(var(--h) * .5); appearance: none; -webkit-appearance: none; }
:is(.hy-cap, hy-capsule, hy-switch) input::placeholder { color: var(--hy-ink-3); opacity: 1; } :is(hy-capsule)[data-wash] input::placeholder { color: var(--hy-ink-2); } :is(.hy-cap, hy-capsule, hy-switch) .value.empty { color: var(--hy-ink-3); }
:is(.hy-cap, hy-capsule, hy-switch) input:disabled { color: var(--hy-ink-3); -webkit-text-fill-color: var(--hy-ink-3); opacity: 1; }
:is(.hy-cap, hy-capsule, hy-switch) .hint { position: absolute; inset-inline-end: calc(var(--h) * .42); top: 50%; max-width: 46%; font-size: 13px; line-height: 1.2; text-align: end; color: var(--hy-ink); opacity: 0; transform: translate(8px, -50%); transition: opacity 320ms, transform 320ms; pointer-events: none; }
:is(.hy-cap, hy-capsule, hy-switch)[data-glyph="alert"] .hint { opacity: 1; transform: translate(0, -50%); }
:is(.hy-cap, hy-capsule, hy-switch)[data-glyph="alert"]:not([data-below]) :is(input, .value) { padding-inline-end: 50%; }
/* A message with no room beside the value goes under the field, whole. */
:is(.hy-cap, hy-capsule, hy-switch)[data-below] { margin-bottom: calc(var(--said, 16px) + 13px); } :is(.hy-cap, hy-capsule, hy-switch)[data-below] .hint { top: calc(100% + 7px); inset-inline: calc(var(--h) * .5) 0; max-width: none; text-align: start; transform: none; }
:is(.hy-cap, hy-capsule, hy-switch):has(:focus-visible), :is(.hy-cap, hy-capsule, hy-switch):focus-visible, .hy-round:focus-visible { outline: var(--hy-ring) solid var(--hy-accent-ink); outline-offset: 2px; }
:is(.hy-cap, hy-capsule, hy-switch):dir(rtl) { --from: calc(100% - var(--h) / 2); }

/* All that is in a field is laid over it, so its own width is said here: as wide as its place, and 12em where a place asks. */
:is(hy-capsule, .hy-cap)::after { content: ""; display: block; width: 12em; max-width: 100%; height: 0; }

/* Choice: the badge and the arrows stay put, the list runs behind them. */
hy-select .hy-cap { cursor: pointer; } hy-select .hy-cap .value { cursor: pointer; padding-inline-end: calc(var(--h) * 1.1); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
hy-select { display: block; } hy-select .chev { position: absolute; inset-inline-end: calc(var(--h) * .22); top: calc(var(--h) * .22); width: calc(var(--h) * .56); height: calc(var(--h) * .56); z-index: 2; pointer-events: none; }
hy-select .chev path { fill: var(--hy-ink-2); }
hy-select .hy-cap:not([data-below]) .hint { inset-inline-end: calc(var(--h) * 1.05); }
hy-select .pop { position: absolute; inset: 0 0 auto; display: none; overflow: hidden; border-radius: calc(var(--h) / 2); background: var(--hy-pane); touch-action: none; cursor: grab; user-select: none; -webkit-user-select: none; box-shadow: var(--shadow-md); }
hy-select .hy-cap[data-open] { z-index: 20; } hy-select .hy-cap[data-open] .pop { display: block; } hy-select .hy-cap[data-open] .value { color: transparent; }
hy-select .hy-cap[popover] { position: fixed; inset: auto; margin: 0; padding: 0; border: 0; overflow: visible; } hy-select:has(> .hy-cap[popover])::after { content: ""; display: block; width: calc(var(--hy-size, 48px) * 4.55); max-width: 100%; height: 0; } hy-select .it { position: absolute; inset: 0 0 auto; overflow: hidden; text-overflow: ellipsis; padding-inline: calc(var(--h) * 1.08) calc(var(--h) * 1.1); white-space: nowrap; color: var(--hy-ink); will-change: transform; }
hy-select .it.ph, hy-select .it.no { color: var(--hy-ink-3); } hy-select .it[data-of]::after { content: attr(data-of); margin-inline-start: .7em; font-size: .78em; } hy-select .it.no { text-decoration: line-through; } hy-select > :is(option, optgroup) { display: none; } hy-select .value:disabled { color: var(--hy-ink-3); cursor: default; } hy-select .hy-cap:has(.value:disabled) { cursor: default; }
hy-select .hear { position: absolute; width: 1px; height: 1px; overflow: hidden; clip-path: inset(50%); white-space: nowrap; } hy-select .hear[hidden] { display: none; }

/* Switch: the disc is a light coming on, so its colour is instant. Only the pill turns. */
:is(hy-switch, .hy-switch) { height: auto; min-height: var(--h); min-width: auto; border-radius: calc(var(--h) / 2); line-height: 1.25; padding-block: calc((var(--h) - 1.25em) / 2); padding-inline: calc(var(--h) * 1.08) calc(var(--h) * 1.05); overflow-x: clip; overflow-wrap: break-word; text-align: start; cursor: pointer; user-select: none; -webkit-user-select: none; }
hy-switch[data-glyph="alert"] { padding-inline-end: 50%; } hy-switch > .hint.hint { white-space: normal; } hy-switch:not([data-below]) > .hint.hint { inset-inline-end: calc(var(--h) * 1.05); max-width: calc(50% - var(--h) * 1.05); } hy-switch[data-below][data-below] { padding-inline-end: calc(var(--h) * 1.05); }
/* Off, where off is the bad outcome: a broken ring as well as the colour. */
hy-switch[loss][aria-checked="false"]:not([aria-disabled="true"]) > .hy-disc { outline: 2px dashed var(--hy-signal); outline-offset: 1px; }
hy-switch[aria-disabled="true"] { cursor: default; color: var(--hy-ink-3); } hy-switch[aria-disabled="true"] > .hy-disc { opacity: .45; }
.hy-disc { --d: calc(var(--h) * .85); position: absolute; inset-inline-end: calc((var(--h) - var(--d)) / 2); top: calc((var(--h) - var(--d)) / 2); width: var(--d); height: var(--d); border-radius: 50%; background: var(--hy-off); box-shadow: inset 0 calc(var(--d) * .083) calc(var(--d) * .167) rgba(0,0,0,.25); }
.hy-disc i { position: absolute; left: 50%; top: 50%; width: calc(var(--d) * .167); height: calc(var(--d) * .917); margin: calc(var(--d) * -.4585) 0 0 calc(var(--d) * -.0835); border-radius: 99px; background: #fff; box-shadow: 0 calc(var(--d) * .06) calc(var(--d) * .12) rgba(0,0,0,.3); transform: rotate(90deg); transition: transform var(--duration-turn, 180ms) cubic-bezier(.2,.8,.2,1); }
[aria-checked="true"] > .hy-disc { background: var(--hy-ok); } [aria-checked="true"] > .hy-disc i { transform: rotate(180deg); }
hy-switch[loss][aria-checked="false"] > .hy-disc { background: var(--hy-signal); }
@media (min-width: 761px) and (pointer: fine) { .hy-disc { --d: calc(var(--h) * .56); } }

/* Light and dark. The sun sets as the moon rises, always the same way round. */
hy-theme { position: relative; display: inline-flex; gap: 4px; direction: ltr; }
hy-theme .neck { position: absolute; left: 70px; top: 22px; width: 1px; height: 1px; overflow: visible; pointer-events: none; } hy-theme .neck path { fill: var(--hy-pane); }
hy-theme button { position: relative; height: 44px; border: 0; margin: 0; padding: 0; background: var(--hy-pane); color: var(--hy-ink); font: inherit; font-size: 15px; cursor: pointer; border-radius: 99px; outline: 0; }
hy-theme .sky { width: 92px; padding-left: 44px; text-align: left; overflow: hidden; }
hy-theme .wheel { position: absolute; left: 22px; top: 52px; width: 0; height: 0; transform: rotate(var(--a, 0deg)); transition: transform 900ms cubic-bezier(.45,.05,.3,1); }
hy-theme .wheel i { position: absolute; left: -6px; top: -36px; width: 12px; height: 12px; border-radius: 50%; background: #fff; transform-origin: 6px 36px; }
hy-theme .sun { background: var(--color-provenance-native) !important; box-shadow: 0 0 20px 8px var(--color-provenance-native); } hy-theme .moon { transform: rotate(180deg); box-shadow: 0 0 14px 4px rgba(255,255,255,.55); }
hy-theme .auto { width: 44px; color: var(--hy-ink-2); } hy-theme .auto svg { width: 28px; height: 28px; display: block; margin: auto; fill: none; stroke: currentColor; stroke-width: 2; stroke-linecap: round; overflow: visible; }
hy-theme .auto g { transform-origin: 20px 6px; } hy-theme .auto[aria-pressed="true"] { color: var(--hy-ink); } hy-theme .auto[aria-pressed="true"] g { animation: hy-swing 4.8s ease-in-out; animation-play-state: var(--hy-loops, running); }
@keyframes hy-swing { 10% { transform: rotate(27deg); } 28% { transform: rotate(-24deg); } 46% { transform: rotate(18deg); } 64% { transform: rotate(-11deg); } 82% { transform: rotate(5deg); } }

/* Confirm: one large question, one filled answer, one plain way back. */
dialog.hy-sheet { width: 100%; height: 100%; max-width: none; max-height: none; margin: 0; padding: 0 24px max(28px, env(safe-area-inset-bottom)); border: 0; background: var(--hy-ground); color: var(--hy-ink); font-family: var(--hy-face, system-ui, sans-serif); }
dialog.hy-sheet[open] { display: flex; flex-direction: column; align-items: center; animation: hy-in 220ms ease; }
dialog.hy-sheet::backdrop { background: rgba(7,7,10,.6); }
dialog.hy-sheet p { flex: 1 0 auto; padding-block: 16px; display: grid; place-items: center; text-align: center; max-width: 420px; margin: 0; font-size: 26px; line-height: 1.32; }
dialog.hy-sheet, dialog.hy-sheet * { box-sizing: border-box; }
dialog.hy-sheet button { flex: none; padding: 10px 16px; line-height: 1.25; width: 100%; max-width: 420px; border: 0; font: inherit; font-size: 21px; cursor: pointer; border-radius: 14px; outline: 0; }
dialog.hy-sheet .go { min-height: 76px; background: linear-gradient(168deg, var(--hy-accent-top), var(--hy-accent-lit) 20%, var(--hy-accent) 62%, var(--hy-accent-shade) 84%, var(--hy-accent-foot)); color: var(--hy-on-accent); } dialog.hy-sheet .back { min-height: 60px; background: none; color: var(--hy-ink); }
dialog.hy-sheet button:focus-visible { outline: var(--hy-ring) solid var(--hy-accent-ink); outline-offset: 3px; }
@media (min-width: 761px) { dialog.hy-sheet { background: var(--hy-pane); width: 400px; height: fit-content; min-height: min(484px, 100dvh); max-height: 100dvh; margin: auto; padding: 0 22px 18px; border-radius: 32px; box-shadow: var(--shadow-lg); } }
@keyframes hy-in { from { opacity: 0; transform: translateY(8px) scale(.98); } }

hy-mitosis, hy-subsurface { position: absolute; inset: 0; display: block; pointer-events: none; }
hy-mitosis canvas, hy-subsurface canvas { width: 100%; height: 100%; display: block; }
hy-mitosis > button { position: absolute; margin: 0; padding: 0; border: 0; border-radius: 16px; background: none; cursor: pointer; pointer-events: auto; outline: 0; } hy-mitosis > button:focus-visible { outline: var(--hy-ring) solid var(--hy-accent-ink); outline-offset: 2px; }
.hy-heard { position: absolute; width: 1px; height: 1px; overflow: hidden; clip-path: inset(50%); white-space: nowrap; }

@media (prefers-reduced-motion: reduce) { .hy-cap, .hy-cap *, .hy-cap::before, hy-capsule, hy-capsule *, hy-capsule::before, hy-switch, hy-switch::before, .hy-disc i, hy-cells *, hy-light *, hy-theme *, dialog.hy-sheet { animation: none !important; transition: none !important; } }
/* The person's own few colours: no light and no drawing, so an outline and a filled box say what is chosen and what is off. */
@media (forced-colors: active) {
  hy-cells > svg, hy-theme .neck { display: none; }
  hy-cells > button { border: 1px solid ButtonText; color: ButtonText; background: ButtonFace; } hy-cells > button:focus-visible { outline: 2px solid Highlight; outline-offset: 2px; }
  hy-cells > button:is([aria-checked="true"], [aria-pressed="true"]) { forced-color-adjust: none; background: Highlight; color: HighlightText; border-color: Highlight; }
  hy-cells > button:is(:disabled, [aria-disabled="true"]) { color: GrayText; border-color: GrayText; border-style: dashed; } hy-cells > button:is(:disabled, [aria-disabled="true"]):is([aria-checked="true"], [aria-pressed="true"]) { background: ButtonFace; border-style: double; border-width: 4px; }
  hy-cells > button[data-split][data-split] { color: GrayText; } hy-cells[data-needed] { outline: 2px dashed Mark; outline-offset: 3px; }
  :is(.hy-cap, hy-capsule, hy-switch) { border: 1px solid ButtonText; } :is(.hy-cap, hy-capsule, hy-switch)[data-glyph="alert"] { border: 2px dashed; }
  :is(.hy-cap, hy-capsule, hy-switch) .badge :is(circle, rect, path) { fill: CanvasText; stroke: none; } :is(.hy-cap, hy-capsule, hy-switch) .badge circle.bg { fill: none; stroke: CanvasText; stroke-width: 8; } :is(.hy-cap, hy-capsule, hy-switch) .check path { fill: none; stroke: CanvasText; } hy-select .chev path { fill: ButtonText; } hy-select .pop { border: 1px solid ButtonText; }
  .hy-disc { forced-color-adjust: none; background: ButtonFace; border: 1px solid ButtonText; box-shadow: none; } .hy-disc i { background: ButtonText; box-shadow: none; } [aria-checked="true"] > .hy-disc { background: Highlight; border-color: Highlight; } [aria-checked="true"] > .hy-disc i { background: HighlightText; } [aria-disabled="true"] > .hy-disc { border-color: GrayText; opacity: 1; } [aria-disabled="true"][aria-checked="false"] > .hy-disc i { background: GrayText; }
  hy-light .halo, hy-light .mk { display: none; } hy-light .disc, hy-light .dead { fill: currentColor; } hy-light .ring, hy-light .open { stroke: currentColor; } hy-cells > button > hy-light { background: none; box-shadow: none; }
  hy-theme button { border: 1px solid ButtonText; } hy-theme .auto[aria-pressed="true"] { forced-color-adjust: none; background: Highlight; color: HighlightText; } dialog.hy-sheet button { border: 1px solid ButtonText; }
}
`;

let sheet: CSSStyleSheet | undefined;
const worn = (text: string) => { const c = new CSSStyleSheet(); c.replaceSync(text); return c; };
const strict = new Map<string, CSSStyleSheet>();
/** What Hyle has put on the page, so that it can be put back when a router swaps the head or the body for another. */
const styles = new Map<string, { text: string; first: boolean; el: HTMLStyleElement | null }>();
const boxes = new Map<string, { on: HTMLElement | null; all: HTMLElement[] }>();
/** Puts gradients in a part of the page, or in its body, under a name, or with null takes them away. */
export function hang(id: string, all: HTMLElement[] | null, on: HTMLElement | null = null): void {
  boxes.get(id)?.all.forEach((x) => x.remove());
  boxes.delete(id);
  if (!all) return;
  boxes.set(id, { on, all }); mend();
}
function mend() {
  // A body that was saved and put back holds a copy of these.
  for (const [id, b] of boxes) { const at = b.on ?? document.body; if (!at || b.all[0].parentNode === at) continue; Array.from(at.children).forEach((x) => { if (x.getAttribute('data-hy-box') === id) x.remove(); }); b.all.forEach((x) => x.setAttribute('data-hy-box', id)); at.prepend(...b.all); }
  for (const [id, s] of Array.from(styles)) if (s.el && !s.el.isConnected) dress(id, s.text, s.first);
}
/** Puts a stylesheet of Hyle's own on the page under a name, changes it, or with null takes it off. A page whose rules allow no <style> gets it another way. */
export function dress(id: string, text: string | null, first = false): void {
  document.getElementById(id)?.remove();
  const old = strict.get(id);
  if (old) { document.adoptedStyleSheets = document.adoptedStyleSheets.filter((x) => x !== old); strict.delete(id); }
  styles.delete(id);
  if (text === null) return;
  styles.set(id, { text, first, el: null });
  if (!document.documentElement.hasAttribute('data-hy-strict')) {
    const s = document.createElement('style');
    s.id = id; s.textContent = text;
    if (first) document.head.prepend(s); else document.head.append(s);
    if (s.sheet) { styles.get(id)!.el = s; return; }
    s.remove();
  }
  const c = worn(text);
  strict.set(id, c); document.adoptedStyleSheets = first ? [c, ...document.adoptedStyleSheets] : [...document.adoptedStyleSheets, c];
}

/** One ground's gradients, in a box of that ground. */
export const lamps = (th: 'dark' | 'light', id = ''): HTMLElement => {
  const d = document.createElement('div');
  d.className = 'hy-defs'; d.dataset.theme = th; d.setAttribute('aria-hidden', 'true');
  d.innerHTML = `<svg width="0" height="0"><defs>${fills(`${id}-${th}`)}</defs></svg>`;
  return d;
};
/** The gradients, where the shapes that use them can find them. */
const defs = (): HTMLElement => {
  const d = document.createElement('div');
  d.className = 'hy-defs'; d.setAttribute('aria-hidden', 'true');
  d.innerHTML = `<svg width="0" height="0"><defs>${fills()}
    <radialGradient id="hy-glow-local"><stop offset=".3" class="hy-at-native" stop-opacity=".75"/><stop offset="1" class="hy-at-native" stop-opacity="0"/></radialGradient>
    <radialGradient id="hy-glow-cloud"><stop offset=".3" class="hy-at-cloud" stop-opacity=".65"/><stop offset="1" class="hy-at-cloud" stop-opacity="0"/></radialGradient>
  </defs></svg>`;
  return d;
};
const OWNED = Object.keys(FILLS).flatMap((k) => ['', '-col'].map((col) => `--hy-fill-${k}${col}:url(#hy-${k}${col});`)).join('');

let done = false;
/** Adds the stylesheet and the shared fills: once to the page, and once to each shadow root a control is put in. */
export function wear(at?: Node): void {
  if (typeof document === 'undefined') return;
  if (!done) {
    done = true;
    dress('hy-style', css, true);
    hang('hyle', [defs(), lamps('dark'), lamps('light')]);
    if (!document.body) addEventListener('DOMContentLoaded', mend);
    const root = document.documentElement;
    root.classList.add('hy-kbd');
    addEventListener('keydown', (e) => { if (e.key === 'Tab' || e.key.startsWith('Arrow')) root.classList.add('hy-kbd'); }, true);
    addEventListener('pointerdown', () => root.classList.remove('hy-kbd'), true);
  }
  mend();
  if (typeof ShadowRoot === 'undefined' || !(at instanceof ShadowRoot)) return;
  sheet ??= worn(`${css}\nhy-cells{${OWNED}}`);
  if (!at.adoptedStyleSheets.includes(sheet)) at.adoptedStyleSheets = [sheet, ...at.adoptedStyleSheets];
  if (!at.querySelector(':scope > .hy-defs')) at.append(defs());
}

/** Nothing should move here: the person asked for less motion, or the theme's species holds still. */
export const still = (el?: Element): boolean => (!!el && getComputedStyle(el).getPropertyValue('--hy-moves').trim() === '0') || document.documentElement.hasAttribute('data-still') || matchMedia('(prefers-reduced-motion: reduce)').matches;

export function define(name: string, c: CustomElementConstructor): void {
  if (typeof customElements === 'undefined') return;
  wear();
  if (!customElements.get(name)) customElements.define(name, c);
}

/** A page brought up to date by comparing it with the server's (Turbo, htmx, Livewire) takes out what the server never sent. This puts it back. */
export function mended(el: HTMLElement, whole: () => boolean, mend: () => void) {
  new MutationObserver(() => { if (el.isConnected && !whole()) mend(); }).observe(el, { childList: true, attributes: true, attributeFilter: ['role', 'tabindex', 'aria-checked', 'data-glyph'] });
}
