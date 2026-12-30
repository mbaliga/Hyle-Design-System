import { act } from './acts.js';
import { frame, stand, tissue } from './membrane.js';
import { define, still } from './style.js';
import { voice } from './voice.js';
const NS = 'http://www.w3.org/2000/svg';
/**
 * <hy-cells>: buttons as one tissue. Put real <button>s inside.
 *
 *   <hy-cells><button data-form="primary">Publish</button></hy-cells>
 *   <hy-cells choice="one" label="Range"><button>Day</button><button aria-checked="true">Week</button></hy-cells>
 *
 * data-act    send | back | copy | join | reduce | find | share | keep | remove
 *             the body shows what the press will do, in squares and circles (a button on its own)
 * data-form   primary | more | open | dormant   (none: acts now)
 * data-where  local | cloud                     where the work will run, said before the press
 * choice      one | any                         the chosen tile is filled, its name set in contrast
 * shape       square | capsule                  the outside. Without it, a choice is a capsule and actions are square
 * size        large                             64 high in place of 48
 * organism    another tissue from the same rule, one per app
 *
 * Fires hy-change with { value } from a choice, hy-pick with { value } from a menu.
 */
export class HyCells extends HTMLElement {
    svg;
    shift = [];
    acting = 0;
    actedAt = 0;
    pressed = -1;
    squeeze = 0;
    grown = 1;
    grownAt = 0;
    anchor = 0.5;
    dividing = 0;
    working = false;
    raf = 0;
    last = 0;
    ro;
    ready = false;
    get cells() { return Array.from(this.children).filter((c) => c.tagName === 'BUTTON'); }
    connectedCallback() {
        if (this.ready) {
            this.ro?.observe(this);
            document.addEventListener('hy-worn', this.reworn);
            return;
        }
        // Children may still be arriving while the page is being read.
        if (!this.cells.length && document.readyState === 'loading') {
            addEventListener('DOMContentLoaded', () => this.connectedCallback(), { once: true });
            return;
        }
        this.ready = true;
        this.svg = document.createElementNS(NS, 'svg');
        this.svg.setAttribute('aria-hidden', 'true');
        this.prepend(this.svg);
        this.dress();
        const at = (e) => this.cells.indexOf(e.target.closest('button'));
        this.addEventListener('pointerdown', (e) => { const i = at(e); if (i >= 0 && !this.dead(i)) {
            this.pressed = i;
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
            this.act(i, e); });
        this.addEventListener('keydown', (e) => this.key(e));
        this.ro = new ResizeObserver(() => this.fold());
        this.ro.observe(this);
        document.addEventListener('hy-worn', this.reworn);
        if (this.parentElement)
            this.ro.observe(this.parentElement);
        document.fonts?.ready.then(() => this.fold());
        this.fold();
    }
    reworn = () => this.fold();
    disconnectedCallback() { this.ro?.disconnect(); document.removeEventListener('hy-worn', this.reworn); cancelAnimationFrame(this.raf); this.raf = 0; }
    /** Call after adding or removing buttons. */
    dress() {
        const one = this.getAttribute('choice') === 'one', any = this.getAttribute('choice') === 'any';
        if (one)
            this.setAttribute('role', 'radiogroup');
        else if (this.cells.length > 1)
            this.setAttribute('role', 'group');
        const label = this.getAttribute('label');
        if (label)
            this.setAttribute('aria-label', label);
        this.cells.forEach((b, i) => {
            b.type = 'button';
            if (!b.dataset.name) {
                b.dataset.name = b.textContent.trim();
                b.innerHTML = '';
                const mark = b.dataset.form === 'open' ? 'open' : b.dataset.where;
                if (mark) {
                    const l = document.createElement('hy-light');
                    l.setAttribute('kind', mark);
                    b.append(l);
                }
                const t = document.createElement('b');
                t.textContent = b.dataset.name;
                b.append(t);
            }
            if (b.dataset.form === 'dormant')
                b.setAttribute('aria-disabled', 'true');
            if (b.dataset.form === 'more') {
                b.setAttribute('aria-haspopup', 'menu');
                b.setAttribute('aria-expanded', 'false');
            }
            if (one) {
                b.setAttribute('role', 'radio');
                const on = b.getAttribute('aria-checked') === 'true';
                b.setAttribute('aria-checked', String(on));
                b.tabIndex = on || (i === 0 && !this.cells.some((x) => x.getAttribute('aria-checked') === 'true')) ? 0 : -1;
            }
            if (any)
                b.setAttribute('aria-pressed', String(b.getAttribute('aria-pressed') === 'true'));
        });
    }
    get value() { return this.cells.find((b) => b.getAttribute('aria-checked') === 'true')?.dataset.name ?? ''; }
    set value(name) { const i = this.cells.findIndex((b) => b.dataset.name === name); if (i >= 0)
        this.choose(i, false); }
    deed(b) { return b.dataset.act ?? (b.dataset.form === 'more' ? 'share' : undefined); }
    /** Carry the act out once, from the press. Under 100ms to start, 300ms in all. */
    perform(b) {
        if (this.acting || !this.deed(b) || this.cells.length !== 1 || still(this))
            return;
        this.acting = 1e-6;
        this.actedAt = performance.now();
        b.setAttribute('data-acting', '');
        this.kick();
    }
    dead(i) { return this.cells[i].getAttribute('aria-disabled') === 'true' || this.working; }
    choose(i, tell = true) {
        this.cells.forEach((b, j) => { b.setAttribute('aria-checked', String(i === j)); b.tabIndex = i === j ? 0 : -1; });
        this.kick();
        if (tell)
            this.dispatchEvent(new CustomEvent('hy-change', { bubbles: true, detail: { value: this.cells[i].dataset.name } }));
    }
    act(i, e) {
        const b = this.cells[i], mode = this.getAttribute('choice');
        if (this.dead(i)) {
            e.stopImmediatePropagation();
            return;
        }
        if (mode === 'one') {
            if (b.getAttribute('aria-checked') !== 'true') {
                voice('detent', { step: i });
                this.choose(i);
            }
            return;
        }
        if (mode === 'any') {
            const on = b.getAttribute('aria-pressed') !== 'true';
            b.setAttribute('aria-pressed', String(on));
            voice(on ? 'toggle-on' : 'toggle-off');
            this.kick();
            this.dispatchEvent(new CustomEvent('hy-change', { bubbles: true, detail: { value: b.dataset.name, on } }));
            return;
        }
        this.perform(b);
        if (b.dataset.form === 'more') {
            this.menu(b);
            return;
        }
        if (!this.hasAttribute('mute'))
            voice(b.dataset.form === 'primary' ? 'commit' : b.dataset.act === 'copy' ? 'cell-divides' : 'press');
    }
    key(e) {
        if (this.getAttribute('choice') !== 'one')
            return;
        const n = this.cells.length, at = this.cells.indexOf(document.activeElement);
        const d = e.key === 'ArrowRight' || e.key === 'ArrowDown' ? 1 : e.key === 'ArrowLeft' || e.key === 'ArrowUp' ? -1 : 0;
        if (at < 0 || !d)
            return;
        e.preventDefault();
        let i = at;
        do
            i = (i + d + n) % n;
        while (this.dead(i) && i !== at);
        this.cells[i].focus();
        voice('detent', { step: i });
        this.choose(i);
    }
    /** The bud divides into the choices it held. */
    menu(b) {
        const old = this.querySelector('.hy-menu');
        if (old) {
            old.remove();
            b.setAttribute('aria-expanded', 'false');
            voice('press');
            this.draw();
            return;
        }
        const m = document.createElement('hy-cells');
        m.className = 'hy-menu';
        m.setAttribute('mute', '');
        m.innerHTML = (b.dataset.menu ?? '').split(',').map((t) => `<button role="menuitem">${t.trim().replace(/[<&]/g, '')}</button>`).join('');
        b.setAttribute('aria-expanded', 'true');
        this.append(m);
        m.setAttribute('role', 'menu');
        // Never off the side of the screen.
        const over = m.getBoundingClientRect().right - document.documentElement.clientWidth + 12;
        if (over > 0)
            m.style.left = `${-Math.min(over, this.getBoundingClientRect().left - 12)}px`;
        m.grow(0.1);
        voice('cell-divides');
        const shut = () => { m.remove(); b.setAttribute('aria-expanded', 'false'); removeEventListener('pointerdown', out, true); this.draw(); };
        const out = (e) => { if (!this.contains(e.target))
            shut(); };
        addEventListener('pointerdown', out, true);
        m.addEventListener('click', (e) => { e.stopPropagation(); const v = e.target.closest('button')?.dataset.name; if (v) {
            voice('commit');
            shut();
            b.focus();
            this.dispatchEvent(new CustomEvent('hy-pick', { bubbles: true, detail: { value: v } }));
        } });
        m.addEventListener('keydown', (e) => { if (e.key === 'Escape') {
            shut();
            b.focus();
        } });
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
    /** A lone cell divides while a promise runs, then closes. */
    async work(job) {
        this.working = true;
        this.perform(this.cells[0]);
        this.cells[0].setAttribute('aria-busy', 'true');
        voice(this.cells[0].dataset.where === 'cloud' ? 'leaves-device' : 'work-begins');
        this.kick();
        try {
            const r = await job;
            voice('done');
            return r;
        }
        catch (x) {
            voice('failed');
            throw x;
        }
        finally {
            this.working = false;
            this.kick();
        }
    }
    /** On a narrow screen a row draws in; if that is not enough and it asked to, it stands up. */
    fold() {
        if (this.hasAttribute('foldable') && this.parentElement) {
            this.removeAttribute('data-col');
            this.removeAttribute('data-tight');
            const p = getComputedStyle(this.parentElement), room = this.parentElement.clientWidth - parseFloat(p.paddingLeft) - parseFloat(p.paddingRight) + 1;
            const need = () => this.cells.reduce((a, b) => a + b.offsetWidth, 0);
            if (need() > room) {
                this.setAttribute('data-tight', '');
                if (need() > room) {
                    this.removeAttribute('data-tight');
                    this.setAttribute('data-col', '');
                }
            }
        }
        this.draw();
    }
    kick() { if (!this.raf) {
        this.last = performance.now();
        this.raf = requestAnimationFrame((t) => this.frame(t));
    } }
    frame(now) {
        this.raf = 0;
        const dt = Math.min(0.05, Math.max(0, now - this.last) / 1000), a = still() ? 1 : 1 - Math.exp(-dt / 0.035), cells = this.cells;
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
        const dv = this.working && !this.acting ? 1 : 0; // the act first, then the work
        if (dv)
            cells[0].setAttribute('data-split', '');
        else if (this.dividing < 0.3)
            cells[0]?.removeAttribute('data-split');
        this.dividing += (dv - this.dividing) * a;
        if (Math.abs(dv - this.dividing) > 0.01)
            moving = true;
        else {
            this.dividing = dv;
            if (!dv && !this.working) {
                cells[0]?.removeAttribute('aria-busy');
                cells[0]?.removeAttribute('data-split');
            }
        }
        if (this.grown < 1) {
            this.grown = Math.min(1, (now - this.grownAt) / 280);
            moving = true;
            if (this.grown > 0.72)
                cells.forEach((c) => c.classList.remove('unborn'));
        }
        this.draw();
        if (moving)
            this.raf = requestAnimationFrame((t) => this.frame(t));
    }
    put(inner, W, H, col = false) {
        const f = 1 - (this.squeeze * 2.4) / H;
        this.svg.setAttribute('viewBox', `0 0 ${W} ${H}`);
        this.svg.innerHTML = `<g transform="translate(${(W / 2) * (1 - f)} ${(H / 2) * (1 - f)}) scale(${f})">${col ? `<g transform="matrix(0 1 1 0 0 0)">${inner}</g>` : inner}</g>`;
    }
    marks(c) {
        const form = c.dataset.form ?? '', kbd = document.documentElement.classList.contains('hy-kbd') && document.activeElement === c;
        const on = c.getAttribute('aria-checked') === 'true' || c.getAttribute('aria-pressed') === 'true';
        return [form === 'more' ? '' : form, on ? 'on' : '', kbd ? 'focus' : ''].filter(Boolean).join(' ');
    }
    draw() {
        const W = this.offsetWidth, H = this.offsetHeight, cells = this.cells;
        if (!this.ready || W < 2 || !cells.length)
            return;
        const col = this.hasAttribute('data-col'), w = col ? H : W, h = col ? W : H, lone = cells.length === 1, first = cells[0];
        const deed = lone && this.dividing < 0.02 && this.grown >= 1 ? this.deed(first) : undefined;
        if (deed) {
            const parts = act(deed, W, H, this.acting, (first.dataset.menu ?? ',,').split(',').length);
            this.put(parts.map((x) => `<path class="${x.kind} ${this.marks(first)}" d="${x.d}"${x.opacity < 1 ? ` opacity="${x.opacity.toFixed(3)}"` : ''}/>`).join(''), W, H);
            return;
        }
        const worn = getComputedStyle(this), lean = parseFloat(worn.getPropertyValue('--hy-lean')), tribe = worn.getPropertyValue('--hy-organism').trim();
        const unit = Math.min(h, first.offsetHeight || 48), said = this.getAttribute('shape'), shape = said ?? (this.hasAttribute('choice') ? 'capsule' : 'square');
        const edges = cells.slice(0, -1).map((c) => (col ? c.offsetTop + c.offsetHeight : c.offsetLeft + c.offsetWidth));
        const { now, left } = stand(w, h, this.grown, this.anchor), line = frame(now, h, shape, unit, left);
        const bodies = tissue({ names: cells.map((c) => c.dataset.name ?? ''), edges, w, h, shape, unit, organism: this.getAttribute('organism') ?? (tribe || undefined), variance: this.hasAttribute('variance') ? Number(this.getAttribute('variance')) : Number.isNaN(lean) ? undefined : lean, shift: this.shift, grown: this.grown, anchor: this.anchor, dividing: this.dividing });
        if (lone && this.dividing < 0.02) {
            const nick = first.dataset.form === 'open' ? ` style="stroke-dasharray:${(line.length - 11).toFixed(1)} 11;stroke-dashoffset:${(-line.length * 0.2).toFixed(1)}"` : '';
            this.put(`<path class="body ${this.marks(first)}" d="${line.d}"${nick}/>`, W, H);
            return;
        }
        let out = `<path class="frame" d="${line.d}"/>`, over = '';
        bodies.forEach((b, i) => {
            const c = cells[Math.min(b.from, cells.length - 1)], m = lone || b.from === b.to ? this.marks(c) : '';
            out += `<path class="tile ${m}" d="${b.d}"/>`;
            if (/focus/.test(m))
                over += `<path class="ring" d="${b.d}"/>`;
            if (lone) {
                const cx = i === 0 ? w * 0.27 : w * 0.73, r = 4.5 * this.dividing;
                over += c.dataset.where === 'cloud' ? `<circle cx="${cx}" cy="${h / 2}" r="${r}" style="fill:none;stroke:var(--color-provenance-cloud);stroke-width:2"/>` : `<circle cx="${cx}" cy="${h / 2}" r="${r}" style="fill:${c.dataset.form === 'primary' ? 'var(--hy-on-accent)' : 'var(--color-provenance-native)'}"/>`;
            }
        });
        // An open menu is joined to the button it came out of.
        if (this.classList.contains('hy-menu') && this.parentElement) {
            const x = this.parentElement.offsetWidth * 0.4 - this.offsetLeft, g = this.offsetTop - this.parentElement.offsetHeight, y = g / 2 + 0.5;
            over += `<path class="join" d="M${x - 13} ${-g - 1}A${y} ${y} 0 0 1 ${x - 13} 1L${x + 13} 1A${y} ${y} 0 0 1 ${x + 13} ${-g - 1}Z"/>`;
        }
        this.put(`${out}<path class="rim" d="${line.d}"/>${over}`, W, H, col);
    }
}
define('hy-cells', HyCells);
