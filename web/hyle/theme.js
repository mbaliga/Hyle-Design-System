import { voice } from './voice.js';
import { accentRamp } from './colour.js';
import { grow } from './theming.js';
import { neck } from './membrane.js';
import { Base, define, dress, filled, hang, lamps, mended, still, words } from './style.js';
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
/** One hy-theme on the document each time the theme, the accent or the light changes, always with what is worn now. */
let told;
const tell = () => { const now = document.documentElement.dataset.theme === 'light' ? 'light' : 'dark'; told = document.documentElement.dataset.theme; document.dispatchEvent(new CustomEvent('hy-theme', { detail: { mode, theme: now } })); };
/** The theme in force, set as data-theme on the root. Fires hy-theme on the document. */
export function setMode(m, keep = true) {
    if (typeof document === 'undefined')
        return;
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
    if (root.dataset.theme !== now)
        root.dataset.theme = now;
    tell();
}
export const getMode = () => mode;
/** Any accent: its lit and shaded edges, words on it, and words in it are worked out so they stay readable. */
export function setAccent(hex) {
    if (typeof document === 'undefined')
        return;
    if (!hex)
        dress('hy-accent', null);
    else {
        const roles = (th) => { const a = accentRamp(hex, th); return `--hy-accent:${a.base};--hy-accent-lit:${a.lit};--hy-accent-shade:${a.shade};--hy-accent-top:${a.top};--hy-accent-foot:${a.foot};--hy-accent-held:${a.held};--hy-on-accent:${a.on};--hy-accent-ink:${a.ink};--hy-wash-focus:${a.base}60;`; };
        dress('hy-accent', `[data-theme="dark"][data-theme]{${roles('dark')}}[data-theme="light"][data-theme]{${roles('light')}}`);
    }
    tell();
}
/** A grown theme as custom properties, for one ground. */
export function themeRoles(g, th, id = '') {
    const own = [['size', `${g.theme.size}px`], ['lean', g.lean], ['moves', g.moves], ['loops', g.moves > 1 ? 'running' : 'paused'], ['organism', g.theme.organism], ['wash-focus', `${g[th].accent}60`]];
    if (g.theme.face)
        own.push(['face', g.theme.face]);
    if (id)
        own.push(...filled(`-${id}-${th}`));
    return [...Object.entries(g[th]), ...own].map(([k, v]) => `--hy-${k}:${v};`).join('');
}
/**
 * Put a theme on the page, or on one part of it. A theme that cannot be worn changes nothing and says why.
 * `wearTheme(null)` takes it off again. Parts can wear their own theme inside a page that wears another.
 */
export function wearTheme(theme, on) {
    const v = theme ? grow(theme) : null;
    if ((v && !v.ok) || typeof document === 'undefined')
        return v;
    const root = document.documentElement;
    on ??= root;
    const id = (on.dataset.wears ??= `w${Math.random().toString(36).slice(2, 8)}`), mine = `[data-wears="${id}"]`;
    if (v) {
        // The ground nearest to it: the part's own first, and a dark part of a light page before the page.
        // Then a part of it on the other ground, and the box its own gradients stand in.
        const at = (th, other = th === 'dark' ? 'light' : 'dark') => `[data-theme="${th}"]${mine.repeat(5)},[data-theme="${th}"]:not(:has([data-theme="${other}"] ${mine})) ${mine},${mine} [data-theme="${th}"],.hy-defs[data-theme="${th}"]${on === root ? '' : `[data-for="${id}"]`}`;
        dress(`hy-worn-${id}`, `${at('dark')}{${themeRoles(v.grown, 'dark', id)}}${at('light')}{${themeRoles(v.grown, 'light', id)}}`);
        // A gradient takes its colours where it stands, so each theme brings its own.
        hang(id, ['dark', 'light'].map((th) => { const f = lamps(th, `-${id}`); f.dataset.for = id; return f; }), on === root ? null : on);
    }
    else {
        hang(id, null);
        dress(`hy-worn-${id}`, null);
        delete on.dataset.wears;
    }
    document.dispatchEvent(new CustomEvent('hy-worn'));
    tell();
    return v;
}
/** <hy-theme>: a capsule with the sun or the moon, and a clock that runs while the system decides.
 * The two are fused because one drives the other: the neck is full while Auto sets the switch, and draws thin once a
 * hand has. */
export class HyTheme extends Base {
    turns = 0;
    hold = -1;
    raf = 0;
    paint;
    kept = false;
    disconnectedCallback() { if (this.paint)
        document.removeEventListener('hy-theme', this.paint); if (this.paint)
        document.removeEventListener('hy-words', this.paint); cancelAnimationFrame(this.raf); }
    connectedCallback() {
        if (this.paint) {
            document.addEventListener('hy-theme', this.paint);
            document.addEventListener('hy-words', this.paint);
            this.paint();
            return;
        }
        if (!this.kept) {
            this.kept = true;
            mended(this, () => !!this.querySelector(':scope > .sky') && !!this.querySelector(':scope > .auto'), () => { this.disconnectedCallback(); this.paint = undefined; this.hold = -1; this.turns = 0; this.connectedCallback(); });
        }
        this.innerHTML = `<svg class="neck" aria-hidden="true"><path/></svg><button class="sky hy-round" type="button"><span class="wheel"><i class="sun"></i><i class="moon"></i></span><span class="w"></span></button>
      <button class="auto hy-round" type="button"><svg viewBox="0 0 40 40" aria-hidden="true"><g><path d="M20 6V23.4"/><circle cx="20" cy="28.2" r="4.7"/></g></svg></button>`;
        // Where someone can choose, their choice is kept, also when the page came with a data-theme of its own.
        const kept = recall();
        if (kept !== 'auto' && (mode !== kept || document.documentElement.dataset.theme !== kept))
            setMode(kept, false);
        const [sky, auto] = Array.from(this.querySelectorAll('button'));
        sky.onclick = () => { setMode(document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark'); voice('toggle-on'); };
        auto.onclick = () => { setMode(getMode() === 'auto' ? sys() : 'auto'); voice('detent'); };
        const paint = this.paint = () => {
            const dark = document.documentElement.dataset.theme !== 'light';
            if (this.turns % 2 !== (dark ? 1 : 0))
                this.turns++;
            this.querySelector('.wheel').style.setProperty('--a', `${-this.turns * 180}deg`);
            this.querySelector('.w').textContent = dark ? words.dark : words.light;
            sky.setAttribute('aria-label', dark ? words.toLight : words.toDark);
            auto.setAttribute('aria-label', words.system);
            auto.setAttribute('aria-pressed', String(getMode() === 'auto'));
            this.fuse(getMode() === 'auto' ? 1 : 0);
        };
        document.addEventListener('hy-theme', paint);
        document.addEventListener('hy-words', paint);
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
    told = document.documentElement.dataset.theme;
    new MutationObserver(() => { if (document.documentElement.dataset.theme !== told)
        tell(); }).observe(document.documentElement, { attributes: true, attributeFilter: ['data-theme'] });
    matchMedia('(prefers-color-scheme: light)').addEventListener('change', () => { if (mode === 'auto')
        setMode('auto', false); });
    define('hy-theme', HyTheme);
}
