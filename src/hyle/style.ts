type Stop = [number, string];
/** How a shape is lit, always from above: a violet one has a bright top, its own colour where the words sit and a deep foot. A chosen tile keeps its light lower. */
const FILLS: Record<string, [number, Stop[]]> = {
  body: [0.25, [[0, 'pressed'], [0.55, 'control'], [1, 'pane']]],
  lit: [0.22, [[0, 'accent-top'], [0.2, 'accent-lit'], [0.62, 'accent'], [0.84, 'accent-shade'], [1, 'accent-foot']]],
  on: [0.22, [[0, 'accent-top'], [0.45, 'accent-ink'], [0.84, 'accent-held'], [1, 'accent-foot']]],
};
/** The gradients, named hy-body, hy-lit and hy-on. A column is drawn turned, so its own are turned back. */
export const fills = (id = ''): string => Object.entries(FILLS).flatMap(([k, [lean, stops]]) => ['', '-col'].map((col) => `<linearGradient id="hy-${k}${col}${id}" x1="0" y1="0" ${col ? `x2="1" y2="${lean}"` : `x2="${lean}" y2="1"`}>${stops.map(([at, c]) => `<stop offset="${at}" style="stop-color:var(--hy-${c})"/>`).join('')}</linearGradient>`)).join('');
/** Points every fill at one theme's gradients. */
export const filled = (id: string): [string, string][] => Object.keys(FILLS).flatMap((k) => ['', '-col'].map((col): [string, string] => [`fill-${k}${col}`, `url(#hy-${k}${col}${id})`]));

/** One stylesheet for every element here. Colours are roles (--hy-*) from tokens/theme.json, never values. */
export const css = `
@property --hy-t { syntax: '<number>'; inherits: true; initial-value: 0; }
hy-cells, hy-capsule, hy-select, hy-switch, hy-theme, hy-light, hy-mitosis, hy-subsurface { font-family: var(--hy-face, system-ui, sans-serif); -webkit-tap-highlight-color: transparent; }
hy-cells *, hy-capsule *, hy-select *, hy-switch *, hy-theme * { box-sizing: border-box; }

/* Light: a disc was made here, a ring came from elsewhere, a broken ring needs you. */
hy-light { display: inline-block; width: 1em; height: 1em; vertical-align: -.12em; font-size: 14px; }
hy-light svg { display: block; width: 100%; height: 100%; overflow: visible; }
hy-light .mk { fill: var(--hy-mark); }
[data-theme="dark"] hy-light .mk { fill: none; }
hy-light .disc { fill: var(--color-provenance-native); }
hy-light .ring { fill: none; stroke: var(--color-provenance-cloud); stroke-width: 17; }
hy-light .open { fill: none; stroke: var(--hy-signal); stroke-width: 17; stroke-linecap: round; stroke-dasharray: 118 80; }
hy-light .dead { fill: var(--hy-signal); }
hy-light .halo { opacity: .8; }
hy-light[live] .halo { animation: hy-breath var(--duration-pulse, 2400ms) ease-in-out infinite; animation-play-state: var(--hy-loops, running); }
@keyframes hy-breath { 50% { opacity: .3; transform: scale(.86); } }
hy-light .halo { transform-box: fill-box; transform-origin: center; }

/* Cells */
hy-cells { position: relative; display: inline-flex; vertical-align: top; max-width: 100%; touch-action: manipulation; }
hy-cells[data-col] { flex-direction: column; }
hy-cells > svg { position: absolute; inset: 0; width: 100%; height: 100%; overflow: visible; pointer-events: none; }
hy-cells > svg path { fill: var(--hy-fill-body, url(#hy-body)); stroke: var(--hy-edge); stroke-opacity: .55; stroke-width: 1; }
hy-cells[data-col] > svg path.tile { fill: var(--hy-fill-body-col, url(#hy-body-col)); }
hy-cells > svg path.primary { fill: var(--hy-fill-lit, url(#hy-lit)); stroke: none; }
hy-cells > svg path.dormant { fill: none; stroke-opacity: .8; stroke-dasharray: 3 4; }
hy-cells > svg path.body.open { stroke-opacity: .85; }
hy-cells > svg path.twin { fill: var(--hy-pane); stroke-opacity: .8; } hy-cells > svg path.glass { fill: var(--hy-ground); stroke-opacity: .8; } hy-cells > svg path.held { fill: var(--hy-ink-3); stroke: none; } hy-cells > svg path.held.primary { fill: var(--hy-on-accent); }
hy-cells > svg path.loose { fill: none; stroke: var(--hy-signal); stroke-opacity: 1; stroke-width: 1.5; }
hy-cells > svg path.frame { fill: var(--hy-ground); stroke: none; } hy-cells > svg path.rim { fill: none; stroke-opacity: .8; }
hy-cells > svg path.tile { stroke: none; } hy-cells > svg path.tile.on { fill: var(--hy-fill-on, url(#hy-on)); } hy-cells[data-col] > svg path.tile.on { fill: var(--hy-fill-on-col, url(#hy-on-col)); }
/* Violet whose work runs on this device has a radium edge. The role is clear on light, where nothing can glow. */
hy-cells > svg path.local:where(.body.primary, .tile.on) { stroke: var(--hy-local-rim); stroke-opacity: 1; stroke-width: 2; filter: drop-shadow(0 0 7px color-mix(in srgb, var(--hy-local-rim) 60%, transparent)); }
hy-cells > svg path.tile.dormant, hy-cells > svg path.tile.dormant.on { fill: none; }
hy-cells > svg path.join { fill: var(--hy-control); stroke: none; }
hy-cells > svg path.body.focus, hy-cells > svg path.ring { stroke: var(--hy-accent-ink); stroke-opacity: 1; stroke-width: 2; } hy-cells > svg path.ring { fill: none; } hy-cells > svg path.tile.on ~ path.ring { stroke: var(--hy-ink); }
hy-cells { --cell: var(--hy-size, 48px); } hy-cells[size="large"] { --cell: calc(var(--hy-size, 48px) * 4 / 3); }
hy-cells > button { position: relative; flex: 0 0 auto; height: var(--cell); min-width: 52px; margin: 0; padding: 0 calc(var(--cell) * .42); border: 0; background: none; color: var(--hy-ink-2); font: inherit; font-size: calc(var(--cell) * .18 + 6.4px); font-weight: 500; white-space: nowrap; cursor: pointer; display: inline-flex; align-items: center; justify-content: center; gap: 9px; outline: 0; transition: color 120ms, opacity 160ms; user-select: none; -webkit-user-select: none; }
hy-cells > button[data-act="send"] { padding-right: calc(var(--cell) * .5); } hy-cells > button[data-act="back"] { padding-left: calc(var(--cell) * .5); }
hy-cells > button[data-act="reduce"] { padding-right: calc(var(--cell) * .58); } hy-cells > button[data-act="join"], hy-cells > button[data-act="keep"], hy-cells > button[data-act="remove"] { padding-right: calc(var(--cell) * .84); } hy-cells > button[data-form="more"] { padding-right: calc(var(--cell) * .54); }
hy-cells > button[data-act="find"] { padding-left: calc(var(--cell) * .5 - 7px); gap: calc(var(--cell) * .64 - 7px); padding-right: calc(var(--cell) * .3); } hy-cells > button[data-act="find"]:not([data-where]) { padding-left: calc(var(--cell) * 1.14); }
hy-cells[fill] { display: flex; } hy-cells[fill] > button { flex: 1 1 0; min-width: 0; padding-inline: 8px; }
hy-cells[data-col] > button { justify-content: flex-start; } hy-cells[data-tight] > button { padding-inline: 13px; }
hy-cells > button:hover { color: var(--hy-ink); }
hy-cells > button[data-form="primary"] { color: var(--hy-on-accent); }
hy-cells > button[data-form="dormant"] { color: var(--hy-ink-3); cursor: default; }
hy-cells > button > b { font-weight: inherit; }
hy-cells > button:disabled, hy-cells > button[aria-disabled="true"], hy-cells[disabled] > button { color: var(--hy-ink-3); cursor: default; } hy-cells > button:is(:disabled, [aria-disabled="true"]):is([aria-checked="true"], [aria-pressed="true"]), hy-cells[disabled] > button:is([aria-checked="true"], [aria-pressed="true"]) { color: var(--hy-ink); text-decoration: underline; text-underline-offset: .3em; }
hy-cells[data-needed] > svg path.rim { stroke: var(--hy-signal); stroke-opacity: 1; stroke-width: 2; stroke-dasharray: 7 5; }
hy-cells > button[aria-checked="true"], hy-cells > button[aria-pressed="true"] { color: var(--hy-ground); font-weight: 600; }
hy-cells > button[aria-checked="true"] > hy-light, hy-cells > button[aria-pressed="true"] > hy-light { background: var(--color-palette-matter-black-silicon); border-radius: 50%; box-shadow: 0 0 0 4px var(--color-palette-matter-black-silicon); }
hy-cells > button.unborn, hy-cells > button[data-split] > * { opacity: 0; transition: none; }
hy-cells .hy-menu { position: absolute; z-index: 30; top: calc(100% + 10px); left: 0; max-width: none; width: max-content; isolation: isolate; }
hy-cells .hy-menu::before { content: ""; position: absolute; inset: -8px -10px; z-index: -1; border-radius: 30px; background: var(--hy-ground); filter: blur(7px); }

/* Capsule: one silhouette for fields, choices and switches. All sizes hang off --h. */
.hy-cap { --h: calc(var(--hy-size, 48px) * 13 / 12); --reach: 55; position: relative; display: block; height: var(--h); border-radius: 999px; background: var(--hy-pane); color: var(--hy-ink); isolation: isolate; --hy-t: 0; --c: transparent; transition: --hy-t var(--duration-wash, 640ms) cubic-bezier(.22,.7,.2,1); font-size: calc(var(--h) * .35); }
.hy-cap::before { content: ""; position: absolute; inset: 0; z-index: -1; border-radius: inherit; opacity: 0; background: radial-gradient(circle farthest-corner at calc(var(--h) / 2) 50%, var(--c) 0, transparent calc(var(--hy-t) * var(--reach) * 1%)); transition: opacity 360ms; }
.hy-cap[data-wash] { --hy-t: 1; }
.hy-cap[data-wash]::before { opacity: 1; transition: opacity 50ms linear; }
.hy-cap .badge { position: absolute; left: 0; top: 0; width: var(--h); height: var(--h); pointer-events: none; z-index: 2; overflow: visible; }
.hy-cap .badge > g { opacity: 0; transform: scale(.75); transition: opacity 240ms, transform 240ms; }
.hy-cap[data-glyph="dot"] .dot, .hy-cap[data-glyph="off"] .off, .hy-cap[data-glyph="alert"] .alert, .hy-cap[data-glyph="check"] .check, .hy-cap[data-glyph="star"] .star { opacity: 1; transform: none; }
.hy-cap .plain { fill: var(--hy-badge); }
.hy-cap .dot .plain { stroke: var(--hy-edge); stroke-opacity: .55; stroke-width: 5; }
.hy-cap .alert circle.bg { fill: var(--hy-signal); } .hy-cap .check circle.bg { fill: var(--hy-ok); transition: fill 320ms; }
.hy-cap .mk { fill: var(--color-palette-matter-black-silicon); stroke: none; } .hy-cap .check path { stroke: var(--color-palette-matter-black-silicon); fill: none; stroke-width: 14; }
.hy-cap[data-held] .check circle.bg { fill: var(--hy-accent); }
.hy-cap .star path { fill: var(--hy-accent-ink); }
.hy-cap input, .hy-cap .value { position: absolute; inset: 0; width: 100%; height: 100%; margin: 0; border: 0; outline: 0; background: none; color: var(--hy-ink); font: inherit; text-align: left; border-radius: 999px; padding: 0 calc(var(--h) * .5) 0 calc(var(--h) * 1.08); appearance: none; -webkit-appearance: none; }
.hy-cap input::placeholder { color: var(--hy-ink-3); opacity: 1; } .hy-cap .value.empty { color: var(--hy-ink-3); }
.hy-cap input:disabled { color: var(--hy-ink-3); -webkit-text-fill-color: var(--hy-ink-3); opacity: 1; }
.hy-cap .hint { position: absolute; right: calc(var(--h) * .42); top: 50%; max-width: 46%; font-size: 13px; line-height: 1.2; text-align: right; color: var(--hy-ink); opacity: 0; transform: translate(8px, -50%); transition: opacity 320ms, transform 320ms; pointer-events: none; }
.hy-cap[data-glyph="alert"] .hint { opacity: 1; transform: translate(0, -50%); }
.hy-cap[data-glyph="alert"] input { padding-right: 50%; }
.hy-kbd .hy-cap:has(:focus-visible), .hy-kbd .hy-cap:focus-visible, .hy-kbd .hy-round:focus-visible { outline: 2px solid var(--hy-accent-ink); outline-offset: 2px; }
.hy-cap:focus { outline: 0; }

/* Choice: the badge and the arrows stay put, the list runs behind them. */
hy-select .hy-cap { cursor: pointer; } hy-select .value { cursor: pointer; padding-right: calc(var(--h) * 1.1); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
hy-select .chev { position: absolute; right: calc(var(--h) * .22); top: calc(var(--h) * .22); width: calc(var(--h) * .56); height: calc(var(--h) * .56); z-index: 2; pointer-events: none; }
hy-select .chev path { fill: var(--hy-ink-2); }
hy-select .hint { right: calc(var(--h) * 1.05); }
hy-select .pop { position: absolute; inset: 0 0 auto; display: none; overflow: hidden; border-radius: calc(var(--h) / 2); background: var(--hy-pane); touch-action: none; cursor: grab; user-select: none; -webkit-user-select: none; box-shadow: var(--shadow-md); }
hy-select .hy-cap[data-open] { z-index: 20; } hy-select .hy-cap[data-open] .pop { display: block; } hy-select .hy-cap[data-open] .value { color: transparent; }
hy-select .it { position: absolute; inset: 0 0 auto; display: flex; align-items: center; padding: 0 calc(var(--h) * 1.1) 0 calc(var(--h) * 1.08); white-space: nowrap; color: var(--hy-ink); will-change: transform; }
hy-select .it.ph { color: var(--hy-ink-3); } hy-select > option { display: none; } hy-select .value:disabled { color: var(--hy-ink-3); cursor: default; } hy-select .hy-cap:has(.value:disabled) { cursor: default; }
hy-select .hear { position: absolute; width: 1px; height: 1px; overflow: hidden; clip-path: inset(50%); white-space: nowrap; } hy-select .hear[hidden] { display: none; }

/* Switch: the disc is a light coming on, so its colour is instant. Only the pill turns. */
hy-switch { display: block; } hy-switch .hy-cap { cursor: pointer; user-select: none; -webkit-user-select: none; }
hy-switch [aria-disabled="true"] { cursor: default; color: var(--hy-ink-3); } hy-switch [aria-disabled="true"] > .hy-disc { opacity: .45; }
hy-switch .name { position: absolute; inset: 0 calc(var(--h) * 1.05) 0 calc(var(--h) * 1.08); display: flex; align-items: center; overflow: hidden; white-space: nowrap; text-overflow: ellipsis; }
.hy-disc { --d: calc(var(--h) * .85); position: absolute; right: calc((var(--h) - var(--d)) / 2); top: calc((var(--h) - var(--d)) / 2); width: var(--d); height: var(--d); border-radius: 50%; background: var(--hy-off); box-shadow: inset 0 calc(var(--d) * .083) calc(var(--d) * .167) rgba(0,0,0,.25); }
.hy-disc i { position: absolute; left: 50%; top: 50%; width: calc(var(--d) * .167); height: calc(var(--d) * .917); margin: calc(var(--d) * -.4585) 0 0 calc(var(--d) * -.0835); border-radius: 99px; background: #fff; box-shadow: 0 calc(var(--d) * .06) calc(var(--d) * .12) rgba(0,0,0,.3); transform: rotate(90deg); transition: transform var(--duration-turn, 180ms) cubic-bezier(.2,.8,.2,1); }
[aria-checked="true"] > .hy-disc { background: var(--hy-ok); } [aria-checked="true"] > .hy-disc i { transform: rotate(180deg); }
hy-switch[loss] [aria-checked="false"] > .hy-disc { background: var(--hy-signal); }
@media (min-width: 761px) and (pointer: fine) { .hy-disc { --d: calc(var(--h) * .56); } }

/* Light and dark. The sun sets as the moon rises, always the same way round. */
hy-theme { position: relative; display: inline-flex; gap: 4px; }
hy-theme .neck { position: absolute; left: 70px; top: 22px; width: 1px; height: 1px; overflow: visible; pointer-events: none; } hy-theme .neck path { fill: var(--hy-pane); }
hy-theme button { position: relative; height: 44px; border: 0; margin: 0; padding: 0; background: var(--hy-pane); color: var(--hy-ink); font: inherit; font-size: 15px; cursor: pointer; border-radius: 99px; outline: 0; }
hy-theme .sky { width: 92px; padding-left: 44px; text-align: left; overflow: hidden; }
hy-theme .wheel { position: absolute; left: 22px; top: 52px; width: 0; height: 0; transform: rotate(var(--a, 0deg)); transition: transform 900ms cubic-bezier(.45,.05,.3,1); }
hy-theme .wheel i { position: absolute; left: -6px; top: -36px; width: 12px; height: 12px; border-radius: 50%; background: #fff; transform-origin: 6px 36px; }
hy-theme .sun { background: var(--color-provenance-native) !important; box-shadow: 0 0 20px 8px var(--color-provenance-native); } hy-theme .moon { transform: rotate(180deg); box-shadow: 0 0 14px 4px rgba(255,255,255,.55); }
hy-theme .auto { width: 44px; color: var(--hy-ink-2); } hy-theme .auto svg { width: 28px; height: 28px; display: block; margin: auto; fill: none; stroke: currentColor; stroke-width: 2; stroke-linecap: round; overflow: visible; }
hy-theme .auto g { transform-origin: 20px 6px; } hy-theme .auto[aria-pressed="true"] { color: var(--hy-ink); } hy-theme .auto[aria-pressed="true"] g { animation: hy-swing .9s ease-in-out infinite alternate; animation-play-state: var(--hy-loops, running); }
@keyframes hy-swing { from { transform: rotate(-27deg); } to { transform: rotate(27deg); } }

/* Confirm: one large question, one filled answer, one plain way back. */
dialog.hy-sheet { width: 100%; height: 100%; max-width: none; max-height: none; margin: 0; padding: 0 24px max(28px, env(safe-area-inset-bottom)); border: 0; background: var(--hy-ground); color: var(--hy-ink); font-family: var(--hy-face, system-ui, sans-serif); }
dialog.hy-sheet[open] { display: flex; flex-direction: column; align-items: center; animation: hy-in 220ms ease; }
dialog.hy-sheet::backdrop { background: rgba(7,7,10,.6); }
dialog.hy-sheet p { flex: 1; display: grid; place-items: center; text-align: center; max-width: 420px; margin: 0; font-size: 26px; line-height: 1.32; }
dialog.hy-sheet button { width: 100%; max-width: 420px; border: 0; font: inherit; font-size: 21px; cursor: pointer; border-radius: 14px; outline: 0; }
dialog.hy-sheet .go { height: 76px; background: linear-gradient(168deg, var(--hy-accent-top), var(--hy-accent-lit) 20%, var(--hy-accent) 62%, var(--hy-accent-shade) 84%, var(--hy-accent-foot)); color: var(--hy-on-accent); } dialog.hy-sheet .back { height: 60px; background: none; color: var(--hy-ink); }
.hy-kbd dialog.hy-sheet button:focus-visible { outline: 2px solid var(--hy-accent-ink); outline-offset: 3px; }
@media (min-width: 761px) { dialog.hy-sheet { background: var(--hy-pane); width: 400px; height: 484px; margin: auto; padding: 0 22px 18px; border-radius: 32px; box-shadow: var(--shadow-lg); } }
@keyframes hy-in { from { opacity: 0; transform: translateY(8px) scale(.98); } }

hy-mitosis, hy-subsurface { position: absolute; inset: 0; display: block; pointer-events: none; }
hy-mitosis canvas, hy-subsurface canvas { width: 100%; height: 100%; display: block; }
hy-mitosis[data-ask] { pointer-events: auto; cursor: pointer; }

@media (prefers-reduced-motion: reduce) { .hy-cap, .hy-cap *, .hy-cap::before, .hy-disc i, hy-cells *, hy-light *, hy-theme *, dialog.hy-sheet { animation: none !important; transition: none !important; } }
@media (forced-colors: active) { hy-cells > button { border: 1px solid ButtonText; } .hy-cap { border: 1px solid ButtonText; } }
`;

let done = false;
/** Adds the stylesheet and the two shared fills once. */
export function wear(): void {
  if (done || typeof document === 'undefined') return;
  done = true;
  const s = document.createElement('style');
  s.id = 'hy-style';
  s.textContent = css;
  document.head.prepend(s);
  const defs = document.createElement('div');
  defs.setAttribute('aria-hidden', 'true');
  defs.style.cssText = 'position:absolute;width:0;height:0;overflow:hidden';
  defs.innerHTML = `<svg width="0" height="0"><defs>
    ${fills()}
    <radialGradient id="hy-glow-local"><stop offset=".3" style="stop-color:var(--color-provenance-native);stop-opacity:.75"/><stop offset="1" style="stop-color:var(--color-provenance-native);stop-opacity:0"/></radialGradient>
    <radialGradient id="hy-glow-cloud"><stop offset=".3" style="stop-color:var(--color-provenance-cloud);stop-opacity:.65"/><stop offset="1" style="stop-color:var(--color-provenance-cloud);stop-opacity:0"/></radialGradient>
  </defs></svg>`;
  const add = () => document.body.prepend(defs);
  if (document.body) add(); else addEventListener('DOMContentLoaded', add);
  const root = document.documentElement;
  addEventListener('keydown', (e) => { if (e.key === 'Tab' || e.key.startsWith('Arrow')) root.classList.add('hy-kbd'); }, true);
  addEventListener('pointerdown', () => root.classList.remove('hy-kbd'), true);
}

/** Nothing should move here: the person asked for less motion, or the theme's species holds still. */
export const still = (el?: Element): boolean => (!!el && getComputedStyle(el).getPropertyValue('--hy-moves').trim() === '0') || document.documentElement.hasAttribute('data-still') || matchMedia('(prefers-reduced-motion: reduce)').matches;

export function define(name: string, c: CustomElementConstructor): void {
  wear();
  if (!customElements.get(name)) customElements.define(name, c);
}
