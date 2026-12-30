import { voice } from './voice.js';
import { accentRamp } from './colour.js';
import { grow } from './theming.js';
import { neck } from './membrane.js';
import { LIT, ON, define, still } from './style.js';
const sys = () => (matchMedia('(prefers-color-scheme: light)').matches ? 'light' : 'dark');
const KEY = 'hyle-mode';
const recall = () => { try {
    const m = localStorage.getItem(KEY);
    return m === 'light' || m === 'dark' ? m : 'auto';
}
catch {
    return 'auto';
} };
let mode = 'auto';
/** The theme in force, set as data-theme on the root. Fires hy-theme on the document when it changes. */
export function setMode(m, keep = true) {
    mode = m;
    if (keep)
        try {
            if (m === 'auto')
                localStorage.removeItem(KEY);
            else
                localStorage.setItem(KEY, m);
        }
        catch { /* private window */ }
    const now = m === 'auto' ? sys() : m, root = document.documentElement;
    if (root.dataset.theme !== now) {
        root.dataset.theme = now;
    }
    document.dispatchEvent(new CustomEvent('hy-theme', { detail: { mode: m, theme: now } }));
}
export const getMode = () => mode;
/** Any accent: its lit and shaded edges, words on it, and words in it are worked out so they stay readable. */
export function setAccent(hex) {
    const root = document.documentElement, id = 'hy-accent';
    document.getElementById(id)?.remove();
    if (hex) {
        const roles = (th) => { const a = accentRamp(hex, th); return `--hy-accent:${a.base};--hy-accent-lit:${a.lit};--hy-accent-shade:${a.shade};--hy-accent-top:${a.top};--hy-accent-foot:${a.foot};--hy-accent-held:${a.held};--hy-on-accent:${a.on};--hy-accent-ink:${a.ink};--hy-wash-focus:${a.base}60;`; };
        const s = document.createElement('style');
        s.id = id;
        s.textContent = `:root[data-theme="dark"]{${roles('dark')}}:root[data-theme="light"]{${roles('light')}}`;
        document.head.append(s);
    }
    root.dispatchEvent(new CustomEvent('hy-theme', { bubbles: true }));
}
/** A grown theme as custom properties, for one ground. */
export function themeRoles(g, th, id = '') {
    const own = [['size', `${g.theme.size}px`], ['lean', g.lean], ['moves', g.moves], ['loops', g.moves > 1 ? 'running' : 'paused'], ['organism', g.theme.organism], ['wash-focus', `${g[th].accent}60`]];
    if (g.theme.face)
        own.push(['face', g.theme.face]);
    if (id)
        own.push(['fill-body', `url(#hy-body-${id})`], ['fill-lit', `url(#hy-lit-${id})`], ['fill-on', `url(#hy-on-${id})`]);
    return [...Object.entries(g[th]), ...own].map(([k, v]) => `--hy-${k}:${v};`).join('');
}
/**
 * Put a theme on the page, or on one part of it. A theme that cannot be worn changes nothing and says why.
 * `wearTheme(null)` takes it off again. Parts can wear their own theme inside a page that wears another.
 */
export function wearTheme(theme, on = document.documentElement) {
    const v = theme ? grow(theme) : null;
    if (v && !v.ok)
        return v;
    const id = (on.dataset.wears ??= `w${Math.random().toString(36).slice(2, 8)}`), mine = `[data-wears="${id}"]`;
    document.getElementById(`hy-worn-${id}`)?.remove();
    document.getElementById(`hy-fills-${id}`)?.remove();
    if (v) {
        const s = document.createElement('style');
        s.id = `hy-worn-${id}`;
        const at = (th) => `[data-theme="${th}"]${mine},[data-theme="${th}"] ${mine}`;
        s.textContent = `${at('dark')}{${themeRoles(v.grown, 'dark', id)}}${at('light')}{${themeRoles(v.grown, 'light', id)}}`;
        document.head.append(s);
        // A gradient takes its colours where it stands, so each theme brings its own three.
        const f = document.createElement('div');
        f.id = `hy-fills-${id}`;
        f.setAttribute('aria-hidden', 'true');
        f.style.cssText = 'position:absolute;width:0;height:0;overflow:hidden';
        const stop = (at, k) => `<stop offset="${at}" style="stop-color:var(--hy-${k})"/>`;
        f.innerHTML = `<svg width="0" height="0"><defs><linearGradient id="hy-body-${id}" x1="0" y1="0" x2=".25" y2="1">${stop(0, 'pressed')}${stop(0.55, 'control')}${stop(1, 'pane')}</linearGradient><linearGradient id="hy-lit-${id}" x1="0" y1="0" x2=".22" y2="1">${LIT.map(([at, k]) => stop(at, k)).join('')}</linearGradient><linearGradient id="hy-on-${id}" x1="0" y1="0" x2=".22" y2="1">${ON.map(([at, k]) => stop(at, k)).join('')}</linearGradient></defs></svg>`;
        (on === document.documentElement ? document.body : on).prepend(f);
    }
    else
        delete on.dataset.wears;
    document.dispatchEvent(new CustomEvent('hy-worn'));
    document.documentElement.dispatchEvent(new CustomEvent('hy-theme', { bubbles: true }));
    return v;
}
/** <hy-theme>: a capsule with the sun or the moon, and a clock that runs while the system decides.
 * The two are fused because one drives the other: the neck is full while Auto sets the switch, and draws thin once a
 * hand has. */
export class HyTheme extends HTMLElement {
    turns = 0;
    hold = -1;
    raf = 0;
    connectedCallback() {
        if (this.firstChild)
            return;
        this.innerHTML = `<svg class="neck" aria-hidden="true"><path/></svg><button class="sky hy-round" type="button"><span class="wheel"><i class="sun"></i><i class="moon"></i></span><span class="w"></span></button>
      <button class="auto hy-round" type="button" aria-label="Follow the system"><svg viewBox="0 0 40 40" aria-hidden="true"><g><path d="M20 6V23.4"/><circle cx="20" cy="28.2" r="4.7"/></g></svg></button>`;
        const [sky, auto] = Array.from(this.querySelectorAll('button'));
        sky.onclick = () => { setMode(document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark'); voice('toggle-on'); };
        auto.onclick = () => { setMode(getMode() === 'auto' ? sys() : 'auto'); voice('detent'); };
        const paint = () => {
            const dark = document.documentElement.dataset.theme !== 'light';
            if (this.turns % 2 !== (dark ? 1 : 0))
                this.turns++;
            this.querySelector('.wheel').style.setProperty('--a', `${-this.turns * 180}deg`);
            this.querySelector('.w').textContent = dark ? 'Dark' : 'Light';
            sky.setAttribute('aria-label', dark ? 'Dark. Press for light.' : 'Light. Press for dark.');
            auto.setAttribute('aria-pressed', String(getMode() === 'auto'));
            this.fuse(getMode() === 'auto' ? 1 : 0);
        };
        document.addEventListener('hy-theme', paint);
        paint();
    }
    fuse(to) {
        const path = this.querySelector('.neck path'), from = this.hold, t0 = performance.now(), show = (v) => { this.hold = v; path.setAttribute('d', neck(22, 48, v)); };
        cancelAnimationFrame(this.raf);
        if (from < 0 || from === to || still()) {
            show(to);
            return;
        }
        const step = (t) => { const k = Math.min(1, Math.max(0, t - t0) / 180), e = 1 - (1 - k) ** 3; show(k === 1 ? to : from + (to - from) * e); if (k < 1)
            this.raf = requestAnimationFrame(step); };
        this.raf = requestAnimationFrame(step);
    }
}
if (typeof document !== 'undefined') {
    // A page that already carries data-theme (an app's own setting, a host's frame) keeps it. data-auto says the system chose it.
    const given = document.documentElement.dataset.theme;
    if (!given)
        setMode(recall(), false);
    else
        mode = document.documentElement.dataset.auto ? 'auto' : given;
    // A host page can change the theme from outside; the switch and the canvases follow.
    new MutationObserver(() => document.dispatchEvent(new CustomEvent('hy-theme'))).observe(document.documentElement, { attributes: true, attributeFilter: ['data-theme'] });
    matchMedia('(prefers-color-scheme: light)').addEventListener('change', () => { if (mode === 'auto')
        setMode('auto', false); });
    define('hy-theme', HyTheme);
}
