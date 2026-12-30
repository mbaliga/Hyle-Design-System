import { ACTS, act } from './acts.js';
import { HyControl, christen, describe, float, follow, ours, shows, tidy, zoomed } from './control.js';
import { frame, stand, tissue } from './membrane.js';
import { define, lift, reflect, still, wear, words } from './style.js';
import { voice } from './voice.js';
const NS = 'http://www.w3.org/2000/svg';
const NAMED = ['hidden', 'style', 'class', 'disabled', 'aria-disabled', 'aria-checked', 'aria-pressed', 'data-form', 'data-where', 'data-act', 'data-menu', 'value', 'type'];
const keep = (e, k, v) => { if (e.getAttribute(k) !== v)
    e.setAttribute(k, v); };
const named = (b) => b.textContent.trim().replace(/\s+/g, ' ') || (b.getAttribute('aria-label') ?? '');
const worth = (b) => b.getAttribute('value') ?? named(b);
const there = (b) => getComputedStyle(b).display !== 'none';
/** Round a violet button the ring stands off, because violet on violet cannot be seen. */
const halo = (d) => `<path class="gap out" d="${d}"/><path class="gap" d="${d}"/>`;
let uid = 0;
// Many can arrive at once. They are measured together and then drawn together, so the page is laid out a few times, not once each.
const queue = new Set();
function flush() {
    const all = Array.from(queue).filter((c) => c.isConnected);
    queue.clear();
    for (const how of [null, 'data-tight', 'data-col']) {
        const now = all.filter((c) => !c.opened && (how ? c.over : c.many)); // an open menu would be measured as part of its group
        now.forEach((c) => c.loosen(how));
        now.forEach((c) => c.look());
    }
    all.forEach((c) => { c.removeAttribute('data-loose'); c.place(); });
    const ink = all.map((c) => c.plan());
    ink.forEach((f) => f?.());
}
// Those that move share one frame, for the same reason.
const moving = new Set();
let beat = 0;
function run(now) {
    beat = 0;
    const all = Array.from(moving);
    moving.clear();
    all.forEach((c) => { if (c.step(now))
        moving.add(c); });
    all.map((c) => c.plan()).forEach((ink) => ink?.());
    if (moving.size && !beat)
        beat = requestAnimationFrame(run);
}
let listening = false;
/** Words change width when their typeface arrives. */
function faces() {
    if (listening)
        return;
    listening = true;
    document.fonts?.addEventListener('loadingdone', () => document.dispatchEvent(new CustomEvent('hy-worn')));
    // The reading direction can change while the page is open, on any part of it.
    new MutationObserver(() => document.dispatchEvent(new CustomEvent('hy-worn'))).observe(document, { subtree: true, attributes: true, attributeFilter: ['dir'] });
}
export class HyCells extends HyControl {
    static observedAttributes = ['choice', 'label', 'shape', 'size', 'organism', 'variance', 'required', 'name', 'disabled', 'value', 'hint'];
    svg;
    seen;
    first = [];
    known = new WeakSet();
    wanted;
    lost = false;
    note;
    hear;
    shift = [];
    acting = 0;
    actedAt = 0;
    pressed = -1;
    squeeze = 0;
    grown = 1;
    grownAt = 0;
    anchor = 0.5;
    /** Work that runs, for each button, and how far each has split for it. */
    jobs = new Map();
    halves = new WeakMap();
    died;
    hit;
    cue;
    last = 0;
    ro;
    ready = false;
    shutMenu;
    /** The button a menu came out of, and what it held then. */
    from;
    held;
    get opened() { return !!this.shutMenu; }
    scrolls = false;
    /** Too wide for its place, as last measured. */
    over = false;
    get cells() { return Array.from(this.children).filter((c) => c.tagName === 'BUTTON'); }
    /** Those that show. An app may hide a tile with `hidden`, a class or v-show: it is not drawn, and no key goes to it. */
    get seenCells() { return this.cells.filter(there); }
    get many() { return this.seenCells.length > 1; }
    connectedCallback() {
        // Children may still be arriving while the page is being read.
        if (!this.ready && !this.cells.length && document.readyState === 'loading') {
            addEventListener('DOMContentLoaded', () => this.connectedCallback(), { once: true });
            return;
        }
        lift(this);
        wear(this.getRootNode());
        if (!this.ready)
            this.begin();
        this.ro?.observe(this);
        if (this.parentElement)
            this.ro?.observe(this.parentElement);
        document.addEventListener('hy-worn', this.later);
        document.addEventListener('hy-words', this.reword);
        this.later();
        this.kick(); // it may have been taken away in the middle of something
    }
    reword = () => this.refresh();
    disconnectedCallback() { this.shutMenu?.(); this.ro?.disconnect(); document.removeEventListener('hy-worn', this.later); document.removeEventListener('hy-words', this.reword); moving.delete(this); }
    begin() {
        this.ready = true;
        tidy(this);
        this.removeAttribute('data-needed');
        if (this.hasAttribute('choice'))
            this.removeAttribute('aria-invalid');
        for (const b of this.cells) {
            ['data-acting', 'data-split', 'aria-busy'].forEach((k) => b.removeAttribute(k));
            b.classList.remove('unborn');
            if (b.dataset.form === 'more')
                b.removeAttribute('aria-expanded');
        }
        this.svg = ours(document.createElementNS(NS, 'svg'));
        this.svg.setAttribute('aria-hidden', 'true');
        this.prepend(this.svg);
        this.seen = new MutationObserver((r) => this.noticed(r));
        this.seen.observe(this, { childList: true });
        this.dress();
        const at = (e) => this.cells.indexOf(e.target.closest('button'));
        // Before anything on the button itself hears it: what is asleep, switched off or already working does not act.
        this.addEventListener('click', (e) => { const i = at(e); if (i >= 0 && this.dead(i)) {
            e.preventDefault();
            e.stopImmediatePropagation();
        }
        else if (i >= 0)
            this.hit = this.cells[i]; }, true);
        this.addEventListener('pointerdown', (e) => { const i = at(e); if (i >= 0 && !this.dead(i)) {
            this.pressed = this.seenCells.indexOf(this.cells[i]);
            this.kick();
        } });
        for (const n of ['pointerup', 'pointerleave', 'pointercancel'])
            this.addEventListener(n, () => { if (this.pressed >= 0) {
                this.pressed = -1;
                this.kick();
            } });
        this.addEventListener('focusin', () => this.draw());
        this.addEventListener('focusout', () => this.draw());
        this.addEventListener('click', (e) => { const i = at(e); if (i >= 0)
            this.act(i); });
        this.addEventListener('keydown', (e) => this.key(e));
        // Its own fitting is not news, and fitting inside the browser's measuring would make it measure again.
        this.ro = new ResizeObserver(() => { if (this.extent !== this.fitted)
            requestAnimationFrame(this.later); });
        faces();
    }
    get extent() { return `${this.offsetWidth} ${this.offsetHeight} ${this.parentElement?.clientWidth}`; }
    fitted = '';
    later = () => { if (!this.ready)
        return; if (!queue.size)
        queueMicrotask(flush); queue.add(this); };
    // Fitting. On a narrow screen a row draws in; if that is not enough, it stands up. Called for all of them, step by step.
    loosen(how) {
        // A menu is measured out of the way, so that it cannot bring up a scroll bar and shift what it is measured against.
        if (!how && this.classList.contains('hy-menu'))
            this.style.cssText = 'position:fixed;left:0;right:auto';
        if (!how) {
            this.removeAttribute('data-col');
            this.removeAttribute('data-tight');
            this.setAttribute('data-loose', '');
            return;
        }
        if (how === 'data-col') {
            this.removeAttribute('data-tight');
            this.removeAttribute('data-loose');
        }
        this.setAttribute(how, '');
    }
    look() {
        const menu = this.classList.contains('hy-menu'), col = this.hasAttribute('data-col');
        // To a fraction: a name that lacks half a pixel is cut like one that lacks ten.
        const wide = () => { const own = this.getBoundingClientRect().width; return this.cells.reduce((n, b) => n + b.getBoundingClientRect().width, 0) > own + 0.05; };
        this.over = !col && (menu ? this.offsetWidth > document.documentElement.clientWidth - 24 : wide());
    }
    /** A menu opens under the start of its button, never off the side of the screen, and above when there is more room there. */
    place() {
        const host = this.parentElement;
        if (!host)
            return;
        if (!this.classList.contains('hy-menu')) {
            this.speak(host);
            return;
        }
        this.scrolls = false;
        const kept = this.scrollTop, free = this.hasAttribute('popover') && this.matches(':popover-open'), all = free ? { left: 0, top: 0, bottom: innerHeight } : host.getBoundingClientRect(), own = (this.from ?? host).getBoundingClientRect(), w = this.offsetWidth, h = this.offsetHeight, room = document.documentElement.clientWidth;
        const left = Math.max(12, Math.min(this.rtl ? own.right - w : own.left, room - 12 - w));
        const up = own.bottom + 10 + h > innerHeight && own.top > innerHeight - own.bottom, over = h > innerHeight - 24;
        this.toggleAttribute('data-up', up && !over);
        // A menu taller than the screen draws its cells closer and starts at the top of it.
        const z = zoomed(this);
        this.style.cssText = `${free ? 'position:fixed;' : ''}left:${(left - all.left) / z}px;right:auto;${over ? `--cell:${Math.max(24, Math.floor((innerHeight - 24) / this.seenCells.length))}px;top:${(12 - all.top) / z}px` : up ? `bottom:${(all.bottom - own.top) / z + 10}px` : `top:${(own.bottom - all.top) / z + 10}px`}`;
        // Too many even then: it scrolls.
        if (over && this.offsetHeight > innerHeight - 24) {
            this.scrolls = true;
            this.style.cssText += `;max-height:${innerHeight - 24}px;overflow-y:auto;overscroll-behavior:contain`;
            this.scrollTop = kept;
        }
        this.svg.style.height = this.scrolls ? `${this.scrollHeight}px` : '';
    }
    /** What is needed is said under the group, as wide as its place allows, and the page makes room for all of it. */
    speak(host) {
        if (!this.note || !this.hasAttribute('data-needed'))
            return;
        const own = this.getBoundingClientRect(), at = host.getBoundingClientRect(), view = document.documentElement.clientWidth, loose = getComputedStyle(host).display.startsWith('inline');
        const room = this.rtl ? own.right - (loose ? 12 : Math.max(12, at.left)) : (loose ? view - 12 : Math.min(view - 12, at.right)) - own.left;
        this.style.setProperty('--wide', `${Math.max(own.width, room)}px`);
        this.style.setProperty('--said', `${this.note.offsetHeight}px`);
    }
    attributeChangedCallback(k, _, v) { if (k === 'value' && v !== _) {
        const led = this.led;
        this.value = v ?? '';
        this.led = led;
    }
    else
        this.refresh(); }
    refresh() { if (this.ready) {
        this.dress();
        this.later();
    } }
    focal() { return this.cells.find((b) => b.tabIndex >= 0 && !b.matches(':disabled') && there(b)); }
    refuse() {
        if (!this.hasAttribute('choice'))
            return;
        if (!this.note) {
            this.note = ours(document.createElement('span'));
            this.note.className = 'hint';
            this.note.id = `hy-need-${++uid}`;
            this.note.setAttribute('aria-live', 'polite');
        }
        if (this.note.parentNode !== this)
            this.append(this.note);
        this.note.textContent = this.lack;
        this.setAttribute('data-needed', '');
        describe(this, this.note.id, true);
        if (this.getAttribute('choice') === 'one')
            this.setAttribute('aria-invalid', 'true');
        if (this.parentElement)
            this.speak(this.parentElement);
        this.ask();
    }
    /** ARIA has no word for a group that needs an answer, so it is said beside its name, until it is said as a fault. */
    ask() {
        const on = this.getAttribute('choice') === 'any' && this.required && !this.hasAttribute('data-needed');
        if (on && !this.cue) {
            this.cue = ours(document.createElement('span'));
            this.cue.className = 'hy-heard';
            this.cue.id = `hy-cue-${++uid}`;
        }
        if (!this.cue)
            return;
        if (on && this.cue.parentNode !== this)
            this.append(this.cue);
        if (this.cue.textContent !== words.needed)
            this.cue.textContent = words.needed;
        if (on !== (this.getAttribute('aria-describedby') ?? '').split(' ').includes(this.cue.id))
            describe(this, this.cue.id, on);
    }
    /** Said to a screen reader, and shown to nobody. */
    say(t, of) {
        const said = `${of}. ${t}`;
        // A region that arrives with its words in it may not be read. It arrives empty, and the words come after.
        if (!this.hear)
            setTimeout(() => { if (this.hear && !this.hear.textContent)
                this.hear.textContent = said; }, 60);
        else
            this.hear.textContent = said;
        if (!this.hear) {
            this.hear = ours(document.createElement('span'));
            this.hear.className = 'hy-heard';
            this.hear.setAttribute('role', 'status');
        }
        if (this.hear.parentNode !== this)
            this.append(this.hear);
    }
    forgive() { if (!this.hasAttribute('data-needed') || this.faulty)
        return; this.removeAttribute('data-needed'); this.removeAttribute('aria-invalid'); describe(this, this.note.id, false); this.note.textContent = ''; this.ask(); }
    /** A reset takes the fault away until the form is sent again. */
    pardon() { if (!this.hasAttribute('data-needed'))
        return; this.removeAttribute('data-needed'); this.removeAttribute('aria-invalid'); describe(this, this.note.id, false); this.note.textContent = ''; this.ask(); }
    start = [];
    formResetCallback() {
        const v = this.getAttribute('value'), was = this.values, any = this.getAttribute('choice') === 'any';
        if (v !== null)
            this.value = v;
        else
            this.values = this.led ? this.start : this.first;
        this.pardon();
        if (!this.led || String(was) === String(this.values))
            return;
        const say = (detail) => this.dispatchEvent(new CustomEvent('hy-change', { bubbles: true, detail }));
        if (any) {
            for (const b of this.cells) {
                const x = worth(b), on = this.values.includes(x);
                if (on !== was.includes(x))
                    say({ value: x, label: named(b), on });
            }
        }
        else {
            const b = this.picked[0];
            say({ value: this.value, label: b ? named(b) : '', on: !!b });
        }
    }
    formStateRestoreCallback(was) { const t = this.kept(was); this.values = t.startsWith('[') ? JSON.parse(t) : t ? [t] : []; }
    /** Chosen tiles were taken away. An app that loads its tiles again puts new ones in their place, so the choice waits for them. */
    miss(all) {
        const k = this.getAttribute('choice') === 'any' ? 'aria-pressed' : 'aria-checked';
        const gone = all.flatMap((r) => Array.from(r.removedNodes)).filter((n) => n instanceof HTMLButtonElement && n.parentNode !== this && n.getAttribute(k) === 'true').map(worth);
        if (!gone.length || !this.hasAttribute('choice') || (this.wanted && !this.lost) || (k === 'aria-checked' && this.picked.length))
            return;
        this.wanted = k === 'aria-checked' ? gone.slice(-1) : [...new Set([...(this.wanted ?? []), ...this.values, ...gone])];
        this.lost = true;
    }
    noticed(all) {
        this.miss(all);
        if (this.svg.parentNode !== this)
            this.prepend(this.svg); // everything in it was replaced
        // Someone else marked a tile: in a choice of one, the others give way.
        const told = this.getAttribute('choice') === 'one' ? all.filter((r) => r.attributeName === 'aria-checked').map((r) => r.target).reverse().find((b) => b.getAttribute('aria-checked') === 'true') : undefined;
        if (told)
            this.wanted = undefined;
        if (told && this.cells.some((b) => b !== told && b.getAttribute('aria-checked') === 'true'))
            this.choose(this.cells.indexOf(told), false);
        this.refresh();
    }
    /** Reads the buttons again. It runs by itself when they change. What is in a button is never moved, only a light is added before it. */
    dress() {
        const one = this.getAttribute('choice') === 'one', any = this.getAttribute('choice') === 'any', cells = this.cells;
        // New tiles that say themselves whether they are chosen know better than what is remembered.
        if (this.lost && cells.some((b) => !this.known.has(b) && (b.hasAttribute('aria-checked') || b.hasAttribute('aria-pressed')))) {
            this.wanted = undefined;
            this.lost = false;
        }
        this.sort(one, any);
        // A tile that arrives chosen is chosen again after a reset.
        for (const b of cells) {
            if (this.known.has(b))
                continue;
            this.known.add(b);
            if ((one || any) && this.picked.includes(b))
                this.first = one ? (this.first.length ? this.first : [worth(b)]) : [...this.first, worth(b)];
        }
        this.take();
        const label = this.getAttribute('label') || (this.hasAttribute('choice') ? this.said() : '');
        if (!this.classList.contains('hy-menu')) {
            if (one)
                keep(this, 'role', 'radiogroup');
            else if (cells.length > 1 || label)
                keep(this, 'role', 'group');
        }
        if (!this.classList.contains('hy-menu'))
            christen(this, label);
        if (one && this.required)
            keep(this, 'aria-required', 'true');
        else
            this.removeAttribute('aria-required');
        this.ask();
        const chosen = cells.findIndex((x) => x.getAttribute('aria-checked') === 'true');
        cells.forEach((b, i) => {
            this.seen?.observe(b, { childList: true, characterData: true, subtree: true, attributes: true, attributeFilter: NAMED });
            if (!b.hasAttribute('type') && (one || any || b.dataset.form === 'more'))
                b.type = 'button';
            let light = b.querySelector(':scope > hy-light[data-hy]'); // a light the page put there is the page's
            const name = named(b), mark = this.fell(b) ? 'dead' : b.dataset.form === 'open' ? 'open' : b.dataset.where;
            if (!mark)
                light?.remove();
            else {
                if (!light) {
                    light = ours(document.createElement('hy-light'));
                    b.prepend(light);
                }
                keep(light, 'kind', mark);
                keep(light, 'label', name === words[mark] ? '' : words[mark] ?? ''); // not twice, when its own words say it
            }
            if (b.dataset.name !== name)
                b.dataset.name = name;
            if (b.dataset.form === 'dormant' || this.disabled) {
                if (!b.hasAttribute('aria-disabled')) {
                    b.setAttribute('data-hy-slept', '');
                    b.setAttribute('aria-disabled', 'true');
                }
            }
            else if (b.hasAttribute('data-hy-slept')) {
                b.removeAttribute('data-hy-slept');
                b.removeAttribute('aria-disabled');
            }
            if (b.dataset.form === 'more') {
                keep(b, 'aria-haspopup', 'menu');
                if (!b.hasAttribute('aria-expanded'))
                    b.setAttribute('aria-expanded', 'false');
            }
            if (one) {
                keep(b, 'role', 'radio');
                keep(b, 'aria-checked', String(i === chosen));
            }
            if (any)
                keep(b, 'aria-pressed', String(b.getAttribute('aria-pressed') === 'true'));
        });
        if (one)
            this.rove();
        else
            for (const b of cells) { // what is off is passed over by Tab
                if (this.disabled && !b.hasAttribute('data-hy-out') && !this.classList.contains('hy-menu')) {
                    b.setAttribute('data-hy-out', b.getAttribute('tabindex') ?? '');
                    b.tabIndex = -1;
                }
                else if (!this.disabled && b.hasAttribute('data-hy-out')) {
                    const t = b.getAttribute('data-hy-out');
                    b.removeAttribute('data-hy-out');
                    if (t)
                        b.setAttribute('tabindex', t);
                    else
                        b.removeAttribute('tabindex');
                }
            }
        this.tally();
        if (this.shutMenu && (!this.from?.isConnected || this.asleep(this.from) || this.from.dataset.menu !== this.held)) {
            const b = this.from, back = this.contains(document.activeElement);
            this.shutMenu();
            if (back && b?.isConnected)
                b.focus();
        }
    }
    /** Tab stops at the chosen tile, or at the first that can be reached when that one is off. */
    rove() {
        const all = this.cells, can = this.disabled ? [] : all.filter((b) => !b.matches(':disabled') && there(b)), at = can.find((b) => b.getAttribute('aria-checked') === 'true') ?? can[0];
        for (const b of all) {
            const t = b === at ? 0 : -1;
            if (b.tabIndex !== t)
                b.tabIndex = t;
        }
    }
    mode = null;
    /** A chosen tile can be written either way, and `choice` can change. What is kept is the one that is right for it. */
    sort(one, any) {
        const now = this.getAttribute('choice'), was = this.mode;
        this.mode = now;
        for (const b of this.cells) {
            if (any && b.hasAttribute('aria-checked')) {
                keep(b, 'aria-pressed', String(b.getAttribute('aria-checked') === 'true'));
                b.removeAttribute('aria-checked');
            }
            if (one && b.hasAttribute('aria-pressed')) {
                if (!b.hasAttribute('aria-checked'))
                    b.setAttribute('aria-checked', b.getAttribute('aria-pressed'));
                b.removeAttribute('aria-pressed');
            }
            if (!one && b.getAttribute('role') === 'radio') {
                b.removeAttribute('role');
                b.removeAttribute('tabindex');
            }
            if (was !== now && was && !one && !any) {
                b.removeAttribute('aria-checked');
                b.removeAttribute('aria-pressed');
            }
        }
        if (was !== now && was && !one && !any) {
            for (const k of ['aria-required', 'aria-invalid'])
                this.removeAttribute(k);
            if (this.cells.length < 2)
                this.removeAttribute('role');
            this.carry(null, false, '[]');
        }
    }
    get picked() { const k = this.getAttribute('choice') === 'any' ? 'aria-pressed' : 'aria-checked'; return this.cells.filter((b) => b.getAttribute(k) === 'true'); }
    tally() {
        if (!this.hasAttribute('choice'))
            return;
        const on = this.picked.filter((b) => !this.asleep(b)), missing = this.required && !on.length;
        let sent = on.length ? worth(on[0]) : null;
        if (this.getAttribute('choice') === 'any') {
            sent = new FormData();
            for (const b of on)
                if (this.name)
                    sent.append(this.name, worth(b));
        }
        this.carry(sent, missing, JSON.stringify(this.picked.map(worth)));
        this.forgive();
    }
    /** The chosen tile's `value`, or its words. For a choice of any, `values` has them all. */
    get value() { return this.values[0] ?? ''; }
    set value(v) { this.values = Array.isArray(v) ? v.map(String) : v === null || v === undefined ? [] : this.getAttribute('choice') === 'any' ? (v === '' ? [] : String(v).split(',')) : [String(v)]; }
    get values() { return this.picked.map(worth); }
    set values(v) { if (!this.ready)
        this.led = true; if (this.led && (!this.ready || String(v) !== String(this.values)))
        this.start = v.map(String); this.pick(v); }
    pick(v) { this.lost = false; this.wanted = v.map(String); if (this.ready) {
        this.dress();
        this.kick();
    } }
    /** Marks what was asked for. It is remembered until a tile for it arrives, because a value is often set before its tiles are. */
    take() {
        const v = this.wanted, cells = this.cells, is = (b, x) => worth(b) === x || (!!x && named(b) === x);
        if (!v || !this.hasAttribute('choice'))
            return;
        if (this.getAttribute('choice') === 'any')
            for (const b of cells)
                keep(b, 'aria-pressed', String(v.some((x) => is(b, x))));
        else {
            const i = cells.findIndex((b) => v.some((x) => is(b, x)));
            cells.forEach((b, j) => keep(b, 'aria-checked', String(i === j)));
            if (i >= 0)
                this.wanted = undefined;
        }
        // An empty value is a tile's when one has it ("All"), and otherwise means none.
        if (v.every((x) => cells.some((b) => is(b, x))) || (cells.length && v.length === 1 && !v[0]))
            this.wanted = undefined;
    }
    /** What the body will show. A word it does not know, or a name on more than one line, gets the plain body. */
    deed(b) {
        const a = ACTS.find((x) => x === b.dataset.act) ?? (b.dataset.form === 'more' ? 'share' : undefined);
        return a && b.offsetHeight > (parseFloat(getComputedStyle(b).minHeight) || 48) * 1.3 ? undefined : a;
    }
    /** Carry the act out once, from the press. Under 100ms to start, 300ms in all. */
    perform(b) {
        if (this.acting || !this.deed(b) || this.many || still(this))
            return;
        this.acting = 1e-6;
        this.actedAt = performance.now();
        b.setAttribute('data-acting', '');
        this.kick();
    }
    asleep(b) { return this.disabled || b.getAttribute('aria-disabled') === 'true' || b.matches(':disabled'); }
    /** Work runs from this button. One that stands alone may have been replaced since the work began. */
    works(b) { return this.jobs.has(b) || (this.jobs.size > 0 && !this.many); }
    fell(b) { return !!this.died && (this.died === b || !this.many); }
    dead(i) { return this.works(this.cells[i]) || this.asleep(this.cells[i]); }
    choose(i, tell = true) {
        const was = this.values;
        this.wanted = undefined;
        this.cells.forEach((b, j) => keep(b, 'aria-checked', String(i === j)));
        this.rove();
        this.tally();
        this.kick();
        if (tell && !this.tell(this.cells[i])) {
            voice('limit');
            this.pick(was);
            if (this.contains(document.activeElement))
                this.focal()?.focus();
        }
    }
    tell(b, on = true) { return this.shout({ value: worth(b), label: b.dataset.name, on }); }
    act(i) {
        const b = this.cells[i], mode = this.getAttribute('choice');
        if (mode === 'one') {
            if (b.getAttribute('aria-checked') !== 'true') {
                voice('detent', { step: i });
                this.choose(i);
            }
            return;
        }
        if (mode === 'any') {
            this.wanted = undefined;
            const on = b.getAttribute('aria-pressed') !== 'true';
            b.setAttribute('aria-pressed', String(on));
            voice(on ? 'toggle-on' : 'toggle-off');
            this.tally();
            this.kick();
            if (!this.tell(b, on) && b.getAttribute('aria-pressed') === String(on)) {
                b.setAttribute('aria-pressed', String(!on));
                voice('limit');
                this.tally();
                this.kick();
            }
            return;
        }
        if (b.dataset.form === 'more') {
            this.perform(b);
            this.menu(b);
            return;
        }
        if (this.works(b))
            return; // the button's own handler has started the work, and the work shows itself
        if (this.died) {
            this.died = undefined;
            this.refresh();
        }
        this.perform(b);
        if (!this.hasAttribute('mute'))
            voice(b.dataset.form === 'primary' ? 'commit' : b.dataset.act === 'copy' ? 'cell-divides' : 'press');
    }
    get rtl() { return getComputedStyle(this).direction === 'rtl'; }
    key(e) {
        const opens = e.target.closest('button');
        if (opens?.dataset.form === 'more' && !this.shutMenu && (e.key === 'ArrowDown' || e.key === 'ArrowUp') && !this.asleep(opens)) {
            e.preventDefault();
            this.act(this.cells.indexOf(opens));
            if (e.key === 'ArrowUp')
                this.querySelector(':scope > .hy-menu > button:last-of-type')?.focus();
            return;
        }
        if (this.getAttribute('choice') !== 'one')
            return;
        const cells = this.cells, n = cells.length, at = cells.indexOf(e.target);
        if (at < 0 || e.ctrlKey || e.metaKey || e.altKey)
            return;
        const ahead = this.rtl && !this.hasAttribute('data-col') ? -1 : 1, d = { ArrowRight: ahead, ArrowLeft: -ahead, ArrowDown: 1, ArrowUp: -1, Home: 1, End: -1 }[e.key];
        if (!d)
            return;
        e.preventDefault();
        let i = e.key === 'Home' ? n - 1 : e.key === 'End' ? 0 : at;
        for (let k = 0; k < n; k++) {
            i = (i + d + n) % n;
            if (!this.dead(i) && there(cells[i]))
                break;
        }
        if (this.dead(i) || i === at || !there(cells[i]))
            return;
        cells[i].focus();
        voice('detent', { step: i });
        this.choose(i);
    }
    /** The bud divides into the choices it held. */
    menu(b) {
        const again = this.from === b, entries = (b.dataset.menu ?? '').split(',').map((t) => t.trim()).filter((t) => t && !t.endsWith('='));
        if (this.shutMenu) {
            this.shutMenu();
            if (again) {
                voice('press');
                return;
            }
        }
        if (!entries.length)
            return;
        const m = ours(document.createElement('hy-cells'));
        this.from = m.from = b;
        this.held = b.dataset.menu;
        m.className = 'hy-menu';
        m.setAttribute('role', 'menu');
        m.setAttribute('aria-label', b.dataset.name ?? '');
        m.setAttribute('mute', '');
        for (const t of entries) {
            const [, v, l] = /^(?:([^=]*)=)?([^]*)$/.exec(t), x = document.createElement('button');
            x.type = 'button';
            x.textContent = l;
            if (v !== undefined)
                x.value = v;
            x.setAttribute('role', 'menuitem');
            x.tabIndex = -1;
            m.append(x);
        }
        b.setAttribute('aria-expanded', 'true');
        this.append(m);
        float(m);
        queue.add(m);
        flush();
        m.grow(0.1);
        voice('cell-divides');
        // Anywhere else is outside it, another button of the same group too.
        const out = (e) => { const on = e.composedPath(); if (!on.includes(m) && !on.includes(b))
            this.shutMenu?.(); };
        const move = (e) => { if (e?.target === m)
            return; if (e?.type !== 'resize' && !shows(b))
            this.shutMenu?.();
        else
            m.later(); }, unfollow = follow(b, () => move());
        const left = (e) => { const to = e.relatedTarget; if (to && !m.contains(to) && !b.contains(to))
            this.shutMenu?.(); };
        this.addEventListener('focusout', left);
        this.shutMenu = () => { this.shutMenu = this.from = undefined; this.removeEventListener('focusout', left); m.remove(); b.setAttribute('aria-expanded', 'false'); removeEventListener('pointerdown', out, true); removeEventListener('scroll', move, true); removeEventListener('resize', move); unfollow(); this.draw(); this.later(); };
        addEventListener('pointerdown', out, true);
        addEventListener('scroll', move, true);
        addEventListener('resize', move);
        m.addEventListener('click', (e) => { e.stopPropagation(); const c = e.target.closest('button'); if (c && !this.asleep(b)) {
            voice('commit');
            this.shutMenu?.();
            b.focus();
            this.dispatchEvent(new CustomEvent('hy-pick', { bubbles: true, detail: { value: worth(c), label: c.dataset.name } }));
        } });
        m.addEventListener('keydown', (e) => {
            const all = m.cells, at = all.indexOf(e.target), n = all.length, ahead = m.rtl ? -1 : 1;
            const to = { ArrowRight: at + ahead, ArrowDown: at + 1, ArrowLeft: at - ahead, ArrowUp: at - 1, Home: 0, End: n - 1 }[e.key];
            if (e.repeat && (e.key === 'Enter' || e.key === ' '))
                e.preventDefault(); // still the press that opened it
            else if (e.key === 'Escape') {
                e.preventDefault();
                this.shutMenu?.();
                b.focus();
            }
            else if (e.key === 'Tab') {
                b.focus();
                this.shutMenu?.();
            }
            else if (to !== undefined) {
                e.preventDefault();
                all[(to + n) % n].focus();
            }
            else if (e.key.length === 1 && e.key !== ' ' && !e.ctrlKey && !e.metaKey && !e.altKey) {
                const k = e.key.toLowerCase();
                for (let i = 1; i <= n; i++) {
                    const c = all[(at + i) % n];
                    if (named(c).toLowerCase().startsWith(k)) {
                        c.focus();
                        break;
                    }
                }
            }
            e.stopPropagation();
        });
        this.draw();
        m.cells[0]?.focus({ preventScroll: true });
    }
    /** Arrive as one cell and divide into the group: 280ms, once. */
    grow(anchor = 0.5) {
        if (still()) {
            this.grown = 1;
            this.draw();
            return;
        }
        this.anchor = anchor;
        this.grown = 0;
        this.grownAt = performance.now();
        this.cells.forEach((c) => c.classList.add('unborn'));
        this.draw();
        this.kick();
    }
    /** The button that was pressed divides while a promise runs, then closes, and cannot be pressed again until it does. If the promise fails, it says so until the next press. In a group, `on` names another button. */
    async work(job, on) {
        const all = this.cells, b = [on, this.hit].find((x) => !!x && all.includes(x)) ?? all[0];
        if (!b)
            return job;
        const name = named(b);
        this.jobs.set(b, (this.jobs.get(b) ?? 0) + 1);
        if (this.died) {
            this.died = undefined;
            this.refresh();
        }
        this.perform(b);
        b.setAttribute('aria-busy', 'true');
        this.say(words.working, name);
        voice(b.dataset.where === 'cloud' ? 'leaves-device' : 'work-begins');
        this.kick();
        try {
            const r = await job;
            voice('done');
            this.say(words.done, name);
            return r;
        }
        catch (x) {
            voice('failed');
            this.say(words.dead, name);
            this.died = b;
            throw x;
        }
        finally {
            const left = this.jobs.get(b) - 1;
            if (left)
                this.jobs.set(b, left);
            else {
                this.jobs.delete(b);
                b.removeAttribute('aria-busy');
            }
            this.refresh();
            this.kick();
        }
    }
    kick() { if (!this.isConnected || moving.has(this))
        return; this.last = performance.now(); moving.add(this); if (!beat)
        beat = requestAnimationFrame(run); }
    /** One frame of whatever is moving. Returns true while there is more to come. */
    step(now) {
        const dt = Math.min(0.05, Math.max(0, now - this.last) / 1000), a = still() ? 1 : 1 - Math.exp(-dt / 0.035), cells = this.seenCells;
        this.last = now;
        let moving = false;
        for (let k = 0; k < cells.length - 1; k++) {
            const want = (this.pressed === k + 1 ? 2 : 0) - (this.pressed === k ? 2 : 0);
            const cur = (this.shift[k] || 0) + (want - (this.shift[k] || 0)) * a;
            if (Math.abs(want - cur) > 0.04) {
                this.shift[k] = cur;
                moving = true;
            }
            else
                this.shift[k] = want;
        }
        if (this.acting) {
            this.acting = Math.min(1, (now - this.actedAt) / 300);
            if (this.acting >= 1) {
                this.acting = 0;
                cells[0]?.removeAttribute('data-acting');
            }
            else
                moving = true;
        }
        const sq = this.pressed >= 0 && cells.length === 1 ? 1 : 0;
        this.squeeze += (sq - this.squeeze) * a;
        if (Math.abs(sq - this.squeeze) > 0.02)
            moving = true;
        else
            this.squeeze = sq;
        for (const b of cells) {
            const to = this.works(b) && !this.acting ? 1 : 0, was = this.halves.get(b) ?? 0; // the act first, then the work
            if (!to && !was)
                continue;
            let half = was + (to - was) * a;
            if (Math.abs(to - half) > 0.01)
                moving = true;
            else
                half = to;
            this.halves.set(b, half);
            if (to)
                b.setAttribute('data-split', '');
            else if (half < 0.3)
                b.removeAttribute('data-split');
        }
        if (this.grown < 1) {
            this.grown = Math.min(1, (now - this.grownAt) / 280);
            moving = true;
            if (this.grown > 0.72)
                cells.forEach((c) => c.classList.remove('unborn'));
        }
        return moving;
    }
    /** `col`: a column is the same tissue with its two directions swapped. `turn`: right to left, seen in a mirror. */
    put(inner, W, H, col = false, turn = false) {
        const f = 1 - (this.squeeze * 2.4) / H;
        this.svg.setAttribute('viewBox', `0 0 ${W} ${H}`);
        this.svg.innerHTML = `<g transform="translate(${(W / 2) * (1 - f)} ${(H / 2) * (1 - f)}) scale(${f})">${col ? `<g transform="matrix(0 1 1 0 0 0)">${inner}</g>` : turn ? `<g transform="matrix(-1 0 0 1 ${W} 0)">${inner}</g>` : inner}</g>`;
    }
    marks(c) {
        const form = this.asleep(c) ? 'dormant' : c.dataset.form ?? '';
        const on = c.getAttribute('aria-checked') === 'true' || c.getAttribute('aria-pressed') === 'true';
        return [form === 'more' ? '' : form, on ? 'on' : '', c.offsetHeight > (parseFloat(getComputedStyle(c).minHeight) || 48) * 1.3 ? 'tall' : '', c.dataset.where === 'local' ? 'local' : '', this.fell(c) ? 'died' : '', c.matches(':focus-visible') ? 'focus' : ''].filter(Boolean).join(' ');
    }
    draw() { this.plan()?.(); }
    /** Measures now, and hands back the drawing to be done once everything else has been measured. */
    plan() {
        this.fitted = this.extent;
        const W = this.scrolls ? this.clientWidth : this.offsetWidth, H = this.scrolls ? this.scrollHeight : this.offsetHeight, cells = this.seenCells;
        if (this.ready && !cells.length)
            return () => this.svg.replaceChildren();
        if (!this.ready || W < 2)
            return undefined;
        const worn = getComputedStyle(this), col = this.hasAttribute('data-col'), turn = !col && worn.direction === 'rtl', w = col ? H : W, h = col ? W : H, lone = cells.length === 1, first = cells[0], split = cells.map((c) => this.halves.get(c) ?? 0), dividing = lone ? split[0] : 0;
        const deed = lone && dividing < 0.02 && this.grown >= 1 ? this.deed(first) : undefined;
        if (deed) {
            const parts = act(deed, W, H, this.acting, (first.dataset.menu ?? ',,').split(',').length), marks = this.marks(first);
            const glow = /primary|\bon\b/.test(marks) && /focus/.test(marks) ? halo(parts.find((x) => x.kind === 'body')?.d ?? '') : '';
            return () => this.put(glow + parts.map((x) => `<path class="${x.kind} ${marks}" d="${x.d}"${x.opacity < 1 ? ` opacity="${x.opacity.toFixed(3)}"` : ''}/>`).join(''), W, H, false, turn);
        }
        const lean = parseFloat(worn.getPropertyValue('--hy-lean')), tribe = worn.getPropertyValue('--hy-organism').trim();
        const unit = Math.min(h, parseFloat(getComputedStyle(first).minHeight) || 48), said = this.getAttribute('shape'), shape = said ?? (this.hasAttribute('choice') ? 'capsule' : 'square');
        const edges = cells.slice(0, -1).map((c) => (col ? c.offsetTop + c.offsetHeight : turn ? W - c.offsetLeft : c.offsetLeft + c.offsetWidth));
        const { now, left } = stand(w, h, this.grown, this.anchor), line = frame(now, h, shape, unit, left);
        if (lone && dividing < 0.02) {
            const nick = first.dataset.form === 'open' && !this.asleep(first) ? ` stroke-dasharray="${(line.length - 11).toFixed(1)} 11" stroke-dashoffset="${(-line.length * 0.2).toFixed(1)}"` : '', marks = this.marks(first);
            return () => this.put(`${/primary|\bon\b/.test(marks) && /focus/.test(marks) ? halo(line.d) : ''}<path class="body ${marks}" d="${line.d}"${nick}/>`, W, H, false, turn);
        }
        const bodies = tissue({ names: cells.map((c) => c.dataset.name ?? ''), edges, w, h, shape, unit, organism: this.getAttribute('organism') ?? (tribe || undefined), variance: this.hasAttribute('variance') ? Number(this.getAttribute('variance')) : Number.isNaN(lean) ? undefined : lean, shift: this.shift, grown: this.grown, anchor: this.anchor, dividing, split });
        let out = `<path class="frame" d="${line.d}"/>`, over = '';
        bodies.forEach((b, i) => {
            const c = cells[Math.min(b.from, cells.length - 1)], m = lone || b.from === b.to ? this.marks(c) : '';
            out += `<path class="tile ${m}" d="${b.d}"/>`;
            if (/focus/.test(m))
                over += `<path class="ring" d="${b.d}"/>`;
            if (split[b.from] && bodies[i + 1] && Math.min(bodies[i + 1].from, cells.length - 1) === b.from) {
                const x0 = edges[b.from - 1] ?? 0, wide = (edges[b.from] ?? w) - x0;
                for (const at of [0.27, 0.73])
                    over += `<circle class="bead ${c.dataset.where === 'cloud' ? 'away' : /primary|on/.test(m) ? 'onto' : ''}" cx="${x0 + wide * at}" cy="${h / 2}" r="${4.5 * split[b.from]}"/>`;
            }
        });
        // An open menu is joined to the button it came out of.
        if (this.classList.contains('hy-menu') && this.from) {
            const p = this.from.getBoundingClientRect(), own = this.getBoundingClientRect(), up = this.hasAttribute('data-up'), at = p.left + p.width * (turn ? 0.6 : 0.4) - own.left, g = Math.round(up ? p.top - own.bottom : own.top - p.bottom), y = g / 2 + 0.5, x = turn ? W - at : at;
            if (g > 0 && g < 40) {
                const neck = col ? (up ? `matrix(0 1 -1 0 ${w} 0)` : 'matrix(0 1 1 0 0 0)') : up ? `matrix(1 0 0 -1 0 ${h})` : '';
                over += `<path class="join"${neck ? ` transform="${neck}"` : ''} d="M${x - 13} ${-g - 1}A${y} ${y} 0 0 1 ${x - 13} 1L${x + 13} 1A${y} ${y} 0 0 1 ${x + 13} ${-g - 1}Z"/>`;
            }
        }
        return () => this.put(`${out}<path class="rim" d="${line.d}"/>${over}`, W, H, col, turn);
    }
}
reflect(HyCells, ['choice', 'label', 'hint', 'shape', 'size', 'organism', 'variance'], ['fill', 'mute']);
define('hy-cells', HyCells);
