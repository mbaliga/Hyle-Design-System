import { HyControl, asked, christen, describe, float, follow, hush, ours, shows, sink, tidy, unpressed, wordsOf, zoomed } from './control.js';
import { Base, define, lift, mended, reflect, still, wear, words } from './style.js';
import { voice } from './voice.js';
const STAR = 'M506.916 719.965C504.277 723.401 499.382 724.112 495.875 721.569C492.241 718.934 491.485 713.825 494.201 710.251L516.585 680.798C518.239 678.621 517.271 675.464 514.682 674.588L483.272 663.964C479.214 662.592 476.968 658.254 478.192 654.147C479.47 649.855 484.035 647.461 488.293 648.849L519.88 659.15C522.466 659.993 525.12 658.066 525.12 655.347V622C525.12 617.582 528.781 614 533.2 614C537.618 614 541.279 617.582 541.279 622V655.334C541.279 658.057 543.94 659.984 546.527 659.134L578.032 648.786C582.198 647.418 586.71 649.72 588.123 653.871C589.547 658.052 587.333 662.659 583.152 664.084L552.319 674.59C549.743 675.468 548.777 678.606 550.412 680.781L572.58 710.259C575.268 713.834 574.469 718.943 570.847 721.568C567.353 724.102 562.446 723.43 559.799 720.02L536.376 689.835C534.77 687.765 531.64 687.773 530.044 689.851L506.916 719.965Z';
/** The badge, from Madhav's field drawing: 320 units tall, everything centred on 0,0. */
const BADGE = `<svg class="badge" viewBox="-160 -160 320 320" aria-hidden="true">
<g class="dot"><circle r="45" class="plain"/></g>
<g class="off"><rect x="-65" y="-22.67" width="130" height="45.33" rx="22.67" class="plain"/></g>
<g class="alert"><circle r="85" class="bg"/><rect x="-5.5" y="-37" width="11" height="50" rx="5.5" class="mk"/><circle cy="29" r="7" class="mk"/></g>
<g class="check"><circle r="85" class="bg"/><path d="M-28 18.4L-4.75 31.9L28 -25"/></g>
<g class="star"><path transform="scale(.88) translate(-533 -670)" d="${STAR}"/></g></svg>`;
const REACH = { focus: 55, ok: 55, signal: 78 };
/** The colour is set only when the light comes on, so it drains in the colour it had. */
function show(cap, glyph, wash) {
    cap.dataset.glyph = glyph;
    if (wash) {
        cap.style.setProperty('--c', `var(--hy-wash-${wash})`);
        cap.style.setProperty('--reach', String(REACH[wash]));
        cap.dataset.wash = wash;
    }
    else
        delete cap.dataset.wash;
}
let uid = 0;
const fits = new WeakMap();
/** A message that does not fit beside the value goes under it, though not while something is being pressed: it would move away. */
function fit(cap, hint) {
    let go = fits.get(cap);
    if (!go)
        fits.set(cap, go = () => place(cap, hint));
    unpressed(go);
}
function place(cap, hint) {
    cap.removeAttribute('data-below');
    // A date cannot be moved along to read its end, so nothing is put beside it.
    const date = !!cap.querySelector('input:is([type=date], [type=time], [type=datetime-local], [type=month], [type=week])');
    if (cap.dataset.glyph !== 'alert' || (!date && hint.scrollHeight <= cap.clientHeight - 8 && hint.scrollWidth <= hint.clientWidth + 1))
        return;
    cap.setAttribute('data-below', '');
    cap.style.setProperty('--said', `${hint.offsetHeight}px`);
}
/** The badge, the hint and whatever else is Hyle's own, as nodes to add beside what the page put there. */
const parts = (html) => { const t = document.createElement('template'); t.innerHTML = html.replace(/>\s+</g, '><'); return Array.from(t.content.children).map(ours); };
/** The words stay while they fade, and are then taken away. The same words again are said again. */
function speak(hint, text, again = false) {
    if (text === null) {
        if (hint.textContent)
            setTimeout(() => { if (!hint.dataset.on)
                hint.textContent = ''; }, 340);
        delete hint.dataset.on;
        return;
    }
    hint.dataset.on = '1';
    if (hint.textContent !== text)
        hint.textContent = text;
    else if (again) {
        hint.textContent = '';
        setTimeout(() => { if (hint.dataset.on && !hint.textContent)
            hint.textContent = text; }, 50);
    }
}
export class HyCapsule extends Base {
    rule;
    get check() { return this.rule; }
    set check(f) { this.rule = f; if (this.input)
        this.watch(this.input); this.settle(); }
    /** With a `check`, a value written by the page has to be judged before the form is. The browser says nothing of it, so it is listened for. */
    watch(i) {
        if (!this.rule || this.watched === i)
            return;
        this.watched = i;
        const was = Object.getOwnPropertyDescriptor(i, 'value') ?? Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value');
        Object.defineProperty(i, 'value', { configurable: true, enumerable: was.enumerable, get() { return was.get.call(i); }, set: (v) => { was.set.call(i, v); if (this.input === i)
                this.settle(); } });
    }
    mineToo = [];
    watched;
    heeded;
    mine = '';
    fitted = '';
    input = null;
    note;
    was = 'dot';
    judged = false;
    late = null;
    seen;
    ro;
    connectedCallback() {
        lift(this);
        wear(this.getRootNode());
        if (!this.note) {
            tidy(this, this.querySelector('input'));
            this.ro = new ResizeObserver(() => { if (this.fitted && !this.fitted.endsWith(`|${this.offsetWidth}`))
                requestAnimationFrame(() => this.settle()); });
            const [badge, hint] = parts(`${BADGE}<span class="hint" aria-live="polite"></span>`);
            this.mineToo = [badge, hint];
            this.note = hint;
            hint.id = `hy-hint-${++uid}`;
            this.append(badge, hint);
            this.seen = new MutationObserver((all) => { if (all.some((r) => r.type === 'childList'))
                this.adopt();
            else
                this.settle(); });
            for (const e of ['input', 'focusin', 'focusout'])
                this.addEventListener(e, () => this.settle());
            this.addEventListener('animationstart', (e) => { if (e.target === this.input && /^hy-(right|wrong|shut)$/.test(e.animationName))
                this.settle(); });
            this.addEventListener('invalid', (e) => {
                const i = this.input;
                if (e.target !== i || !i || asked())
                    return;
                e.preventDefault();
                this.settle(true);
                if (Array.from(i.form?.elements ?? []).find((x) => x.localName !== 'fieldset' && x.matches(':invalid')) === i)
                    i.focus();
            }, true);
        }
        this.seen.observe(this, { childList: true, subtree: true });
        this.ro.observe(this);
        this.root = this.getRootNode();
        this.root.addEventListener('reset', this.cleared);
        this.adopt();
    }
    root;
    disconnectedCallback() { this.seen?.disconnect(); this.ro?.disconnect(); this.root?.removeEventListener('reset', this.cleared); }
    cleared = (e) => { if (this.input && e.target === this.input.form)
        setTimeout(() => { this.judged = false; this.settle(); }); };
    /** Finds the input, now or when it changes. */
    adopt() {
        for (const x of this.mineToo)
            if (x.parentNode !== this)
                this.append(x); // everything in it was replaced
        const i = this.querySelector('input');
        if (i !== this.input) {
            this.input = i;
            this.judged = false;
            if (i && this.late !== null) {
                i.value = this.late;
                this.late = null;
            }
        }
        if (i)
            this.watch(i);
        if (i && this.heeded !== i) {
            this.heeded = i;
            const set = i.setCustomValidity;
            i.setCustomValidity = (m) => { set.call(i, m); if (this.input === i)
                this.settle(); };
        } // the browser says nothing when one message takes the place of another
        if (i)
            this.seen.observe(i, { attributes: true, attributeFilter: ['disabled', 'readonly', 'required', 'type', 'pattern', 'value', 'min', 'max', 'minlength', 'maxlength'] });
        this.settle();
    }
    get value() { return this.input ? this.input.value : this.late ?? ''; }
    set value(x) { const v = String(x ?? ''); if (!this.input) {
        this.late = v;
        return;
    } this.input.value = v; if (!v)
        this.judged = false; this.settle(); }
    /** What the field has to say now: the page's own message first, then `check`, then the browser's rules. */
    fault(i) {
        const v = i.value, theirs = i.validity.customError && i.validationMessage !== this.mine;
        if (!theirs) {
            const own = (v && this.rule?.(v)) || '';
            if (own !== this.mine) {
                this.mine = own;
                HTMLInputElement.prototype.setCustomValidity.call(i, own);
            }
        }
        if (!i.willValidate)
            return null; // off, or only to be read: the browser asks nothing of it either
        if (i.validity.customError)
            return i.validationMessage;
        if (i.validity.valid)
            return null;
        if (!v && !i.validity.badInput && i.validity.valueMissing)
            return this.judged ? this.getAttribute('needed') || words.needed : null;
        return this.getAttribute('hint') || i.validationMessage || words.dead;
    }
    /** Marks an empty required field too. Returns true when the field can go. */
    report() { if (!this.input)
        return true; this.settle(true); return this.input.validity.valid || !this.input.willValidate; }
    settling = false;
    /** Reads the field again. A `check` may write in the field itself; that is not read a second time. */
    settle(strict = false) {
        if (this.settling)
            return;
        this.settling = true;
        try {
            this.read(strict);
        }
        finally {
            this.settling = false;
        }
    }
    read(strict) {
        const i = this.input, hint = this.note;
        if (!i || !hint)
            return;
        hush(i.form);
        hush(i);
        if (strict)
            this.judged = true;
        const fault = this.fault(i), v = i.value, focus = i.matches(':focus');
        this.toggleAttribute('data-held', focus);
        const ruled = i.willValidate && (!!this.rule || !!i.pattern || i.type === 'email' || i.type === 'url');
        let wrong = fault;
        if (wrong && !focus)
            this.judged = true;
        else if (!wrong && (v || !focus))
            this.judged = false;
        const unsaid = !!wrong && !this.judged;
        if (unsaid)
            wrong = null;
        if (i.matches(':disabled'))
            show(this, 'off', null);
        else if (wrong)
            show(this, 'alert', 'signal');
        else if (v && ruled && !unsaid)
            show(this, 'check', focus ? 'focus' : 'ok');
        else
            show(this, i.required && !v ? 'star' : 'dot', focus ? 'focus' : null);
        speak(hint, wrong, strict);
        const now = wrong ? `${wrong}|${this.offsetWidth}` : '';
        if (now !== this.fitted) {
            this.fitted = now;
            fit(this, hint);
        }
        i.setAttribute('aria-invalid', String(!!wrong));
        describe(i, hint.id, !!wrong);
        // In a <label> what is said of a fault would become part of the name.
        const label = this.closest('label');
        if (label && !i.hasAttribute('aria-labelledby'))
            christen(i, wordsOf(label));
        const g = this.dataset.glyph;
        if (g !== this.was) {
            if (g === 'alert')
                voice('limit');
            else if (g === 'check')
                voice('detent', { step: 5 });
        }
        this.was = g;
    }
}
export class HySelect extends HyControl {
    static observedAttributes = ['options', 'value', 'label', 'placeholder', 'required', 'disabled', 'hint', 'name'];
    cap;
    btn;
    pop;
    note;
    hear;
    list = [];
    worth = [];
    shut = [];
    rows = [];
    wanted = null;
    marked = '';
    at = 0;
    pos = 0;
    to = 0;
    e = 0;
    eTo = 0;
    raf = 0;
    last = 0;
    open = false;
    ticked = 0;
    drag = null;
    typed = '';
    typedAt = 0;
    wheel = 0;
    id_ = `hy-list-${++uid}`;
    seen;
    ro;
    wide = 0;
    of = [];
    roomUp = 1e9;
    roomDown = 1e9;
    lift = 0;
    get loops() { return this.list.length > 9; }
    get value() { return this.worth[this.at] ?? ''; }
    set value(x) { const v = String(x ?? ''); if (!this.cap)
        this.led = true; if (this.led && v !== (this.cap ? this.value : null))
        this.start = v; this.wanted = v; if (!this.cap)
        return; this.at = this.find(v); this.settle(); }
    find(v) { if (!v)
        return 0; const i = this.worth.indexOf(v); return Math.max(0, i >= 0 ? i : this.list.indexOf(v, 1)); }
    connectedCallback() {
        lift(this);
        wear(this.getRootNode());
        document.addEventListener('hy-words', this.reword);
        if (this.cap) {
            this.ro?.observe(this.cap);
            this.refresh();
            return;
        }
        // Options written as children may still be arriving while the page is being read.
        if (!this.hasAttribute('options') && !this.own.length && document.readyState === 'loading') {
            addEventListener('DOMContentLoaded', () => this.connectedCallback(), { once: true });
            return;
        }
        tidy(this);
        this.cap = ours(document.createElement('div'));
        this.cap.className = 'hy-cap';
        this.cap.innerHTML = `${BADGE}<button type="button" class="value empty" role="combobox" aria-haspopup="listbox" aria-expanded="false" aria-controls="${this.id_}"></button><div class="pop" aria-hidden="true"></div>
      <svg class="chev" viewBox="-100 -100 200 200" aria-hidden="true"><path d="M-48 -14L0 -62L48 -14Z"/><path d="M-48 14L0 62L48 14Z"/></svg><span class="hint" id="${this.id_}-hint" aria-live="polite"></span>
      <div class="hear" role="listbox" id="${this.id_}" hidden></div>`;
        this.append(this.cap);
        this.ro = new ResizeObserver(() => { const w = this.cap.offsetWidth; if (w !== this.wide) {
            this.wide = w;
            requestAnimationFrame(() => fit(this.cap, this.note));
        } });
        this.ro.observe(this.cap);
        this.seen = new MutationObserver(() => this.refresh());
        this.btn = this.querySelector('.value');
        this.pop = this.querySelector('.pop');
        this.note = this.querySelector('.hint');
        this.hear = this.querySelector('.hear');
        for (let i = 0; i < 12; i++) {
            const d = document.createElement('div');
            d.className = 'it';
            this.pop.append(d);
            this.rows.push(d);
        }
        // The moving rows are reused as they pass, so a screen reader is given a still copy of the list.
        this.hear.addEventListener('click', (ev) => { const i = Array.from(this.hear.children).indexOf(ev.target); if (this.open && i >= 0)
            this.hide(this.near(i), true); });
        this.wanted ??= this.getAttribute('value') ?? this.chosen() ?? null;
        this.refresh();
        // A press on its <label> arrives here.
        this.addEventListener('click', (ev) => { if (ev.target === this)
            this.btn.focus(); });
        this.btn.addEventListener('click', () => { if (!this.open)
            this.show(); });
        this.btn.addEventListener('keydown', (ev) => this.key(ev));
        this.btn.addEventListener('blur', () => { if (this.open)
            this.hide(this.near(), false); });
        this.pop.addEventListener('pointerdown', (ev) => { if (!this.open || ev.button > 0)
            return; this.pop.setPointerCapture(ev.pointerId); this.drag = { y: ev.clientY, p: this.pos, moved: false, t: ev.timeStamp, v: 0 }; ev.preventDefault(); });
        this.pop.addEventListener('pointermove', (ev) => {
            const d = this.drag;
            if (!d)
                return;
            const dy = ev.clientY - d.y;
            if (Math.abs(dy) > 5)
                d.moved = true;
            if (!d.moved)
                return;
            const p = this.clamp(d.p - dy / this.row);
            d.v = (p - this.pos) / Math.max(8, ev.timeStamp - d.t);
            d.t = ev.timeStamp;
            this.pos = this.to = p;
            this.kick();
        });
        const up = (ev) => {
            const d = this.drag;
            this.drag = null;
            if (!d)
                return;
            if (!d.moved) {
                const r = this.cap.getBoundingClientRect();
                this.hide(this.clamp(Math.round(this.pos) + Math.round((ev.clientY - r.top - this.h / 2 + this.lift) / this.row)), true);
                return;
            }
            this.to = this.clamp(Math.round(this.pos + d.v * 160));
            this.kick();
        };
        this.pop.addEventListener('pointerup', up);
        this.pop.addEventListener('pointercancel', up);
        this.pop.addEventListener('wheel', (ev) => { ev.preventDefault(); this.wheel += ev.deltaY; const k = Math.trunc(this.wheel / (this.row * 0.8)); if (k) {
            this.wheel = 0;
            this.to = this.clamp(Math.round(this.to) + k);
            this.kick();
        } }, { passive: false });
    }
    reword = () => this.refresh();
    disconnectedCallback() { this.seen?.disconnect(); this.ro?.disconnect(); document.removeEventListener('hy-words', this.reword); document.removeEventListener('pointerdown', this.away, true); if (this.open)
        this.hide(this.near(), false); cancelAnimationFrame(this.raf); this.raf = 0; this.e = 0; this.cap?.removeAttribute('data-open'); this.rest(); }
    away = (ev) => { if (this.open && !ev.composedPath().includes(this))
        this.hide(this.near(), false); };
    get own() { return Array.from(this.querySelectorAll(':scope > option:not([hidden]), :scope > optgroup:not([hidden]) > option:not([hidden])')); }
    known = new WeakSet();
    built = false;
    chosen(all = this.own) { const o = all.filter((x) => x.selected || x.hasAttribute('selected')).pop(); return o ? o.getAttribute('value') ?? o.textContent.trim() : null; }
    attributeChangedCallback(name, _, now) { if (!this.cap)
        return; if (name === 'value')
        this.value = now ?? '';
    else
        this.refresh(); }
    focal() { return this.btn; }
    refuse() { this.report(); }
    start = '';
    formResetCallback() {
        this.wrong = false;
        const was = this.value;
        this.value = this.getAttribute('value') ?? (this.led ? this.start : this.chosen()) ?? '';
        if (this.led && was !== this.value)
            this.dispatchEvent(new CustomEvent('hy-change', { bubbles: true, detail: { value: this.value, label: this.value ? this.list[this.at] : '' } }));
    }
    formStateRestoreCallback(was) { this.value = this.kept(was); }
    /** What is sent. An option that cannot be chosen, like "Choose a country", is shown and not sent. */
    get sent() { return this.shut[this.at] ? '' : this.value; }
    /** Marks an empty required choice. Returns true when it can go. */
    report() { if (!this.cap || !this.faulty || this.disabled)
        return true; this.wrong = true; this.accuse(true); return false; }
    /** It was refused, and says so until something is chosen or the form is reset. */
    wrong = false;
    accuse(again) { show(this.cap, 'alert', 'signal'); speak(this.note, this.lack, again); fit(this.cap, this.note); this.btn.setAttribute('aria-invalid', 'true'); describe(this.btn, this.note.id, true); }
    /** Reads the options again, keeping what was chosen if it is still there. */
    refresh() {
        if (!this.cap)
            return;
        if (this.isConnected && this.cap.parentNode !== this) {
            this.rest();
            this.append(this.cap);
        } // everything in it was replaced
        if (this.disabled && this.open)
            this.hide(this.near(), false);
        const own = this.own, said = (this.getAttribute('options') ?? '').split(',').map((t) => t.trim()).filter(Boolean);
        const worth = (o) => o.getAttribute('value') ?? o.textContent.trim(), blank = !said.length && own.length > 0 && !worth(own[0]);
        // An option that arrives selected is the choice, as in a <select>.
        const fresh = own.filter((o) => !this.known.has(o)), come = this.built ? this.chosen(fresh) : null;
        fresh.forEach((o) => this.known.add(o));
        this.built = true;
        const over = this.open ? this.worth[this.mod(Math.round(this.to))] : undefined;
        const before = this.value ? come ?? this.value : this.wanted || come;
        this.list = [...(blank ? [] : [this.getAttribute('placeholder') || words.select]), ...said, ...own.map((o) => o.getAttribute('label') || o.textContent.trim())];
        this.worth = [...(blank ? [] : ['']), ...said, ...own.map(worth)];
        this.shut = [...(blank ? [] : [false]), ...said.map(() => false), ...own.map((o, i) => (o.hasAttribute('disabled') || !!o.closest('optgroup[disabled]')) && !(blank && !i))];
        this.of = [...(blank ? [] : ['']), ...said.map(() => ''), ...own.map((o) => (o.closest('optgroup')?.getAttribute('label')) ?? '')];
        this.seen.observe(this, { childList: true, attributes: true, attributeFilter: ['aria-label', 'aria-labelledby'] });
        for (const o of Array.from(this.querySelectorAll(':scope > :is(option, optgroup)')))
            this.seen.observe(o, { childList: true, characterData: true, subtree: true, attributes: true, attributeFilter: ['value', 'disabled', 'label', 'hidden'] });
        this.hear.replaceChildren(...this.list.map((t, i) => { const d = document.createElement('div'); d.id = `${this.id_}-${i}`; d.setAttribute('role', 'option'); d.setAttribute('aria-selected', 'false'); if (this.shut[i])
            d.setAttribute('aria-disabled', 'true'); d.textContent = this.of[i] ? `${t}, ${this.of[i]}` : t; return d; }));
        this.marked = '';
        const by = this.getAttribute('aria-labelledby'), label = this.getAttribute('label') || this.getAttribute('aria-label') || this.said() || words.choose;
        for (const x of [this.btn, this.hear]) {
            x.setAttribute('aria-label', label);
            if (by)
                x.setAttribute('aria-labelledby', by);
            else
                x.removeAttribute('aria-labelledby');
        }
        this.btn.disabled = this.disabled;
        this.btn.setAttribute('aria-required', String(this.required));
        this.at = this.find(before);
        // An open list stays on the row it was on, if that is still there.
        if (this.open) {
            const i = over === undefined ? -1 : this.worth.indexOf(over);
            this.pos = this.to = i >= 0 ? this.near(i) : this.at;
            this.mark();
            this.kick();
        }
        this.settle();
    }
    /** Tell a screen reader which option the list is on. */
    mark() {
        const id = `${this.id_}-${this.mod(Math.round(this.to))}`;
        if (id === this.marked)
            return;
        this.marked = id;
        this.btn.setAttribute('aria-activedescendant', id);
        for (const o of Array.from(this.hear.children))
            o.setAttribute('aria-selected', String(o.id === id));
    }
    get h() { return this.cap.offsetHeight; }
    get row() { return this.h * 0.91; }
    mod(v) { const n = this.list.length; return ((v % n) + n) % n; }
    clamp(v) { return this.loops ? v : Math.max(0, Math.min(this.list.length - 1, v)); }
    /** The copy of a row nearest to where the list is now. */
    near(i = this.at) { return this.loops ? i + this.list.length * Math.round((this.pos - i) / this.list.length) : i; }
    /** From `v`, the next row that can be chosen in a direction; where there is none, where it was. */
    free(v, d, was = v) { for (let k = 0, x = v; k <= this.list.length; k++, x += d) {
        if (!this.loops && (x < 0 || x > this.list.length - 1))
            return was;
        if (!this.shut[this.mod(x)])
            return x;
    } return was; }
    settle() {
        this.btn.textContent = this.list[this.at];
        this.btn.classList.toggle('empty', !this.sent);
        this.btn.removeAttribute('aria-invalid');
        describe(this.btn, this.note.id, false);
        show(this.cap, this.disabled ? 'off' : this.sent || !this.required ? 'dot' : 'star', null);
        this.cap.removeAttribute('data-below');
        speak(this.note, null);
        this.carry(this.sent || null, this.required && !this.sent, this.value);
        if (!this.faulty)
            this.wrong = false;
        else if (this.wrong && !this.disabled && !this.open)
            this.accuse(false);
    }
    show() {
        this.open = true;
        this.pos = this.to = this.at;
        this.eTo = 1;
        this.ticked = this.at;
        this.rise();
        this.settle();
        this.cap.setAttribute('data-open', '');
        this.btn.setAttribute('aria-expanded', 'true');
        this.hear.hidden = false;
        this.mark();
        document.addEventListener('pointerdown', this.away, true);
        this.btn.focus({ preventScroll: true });
        voice('press');
        this.paint();
        this.kick();
    }
    /** The field and its list go over the page together while the list is open, and its place is kept for it. */
    up = false;
    held = '';
    unfollow;
    rise() {
        if (!this.up) {
            const b = this.cap.getBoundingClientRect(), below = getComputedStyle(this.cap).marginBottom;
            if (float(this.cap)) {
                this.up = true;
                this.held = this.style.minHeight;
                this.style.minHeight = `${b.height / zoomed(this) + parseFloat(below)}px`;
                addEventListener('scroll', this.move, true);
                addEventListener('resize', this.move);
                this.unfollow = follow(this, () => this.move());
            }
        }
        this.lie();
    }
    lie() {
        const b = (this.up ? this : this.cap).getBoundingClientRect(), h = this.h;
        if (this.up) {
            const z = zoomed(this.cap);
            this.cap.style.left = `${b.left / z}px`;
            this.cap.style.top = `${b.top / z}px`;
            this.cap.style.width = `${b.width / z}px`;
        }
        // The list ends at the edge of the screen. What is past it runs in as the list is moved.
        this.roomUp = b.top + h / 2 - 8;
        this.roomDown = innerHeight - b.top - h / 2 - 8;
    }
    rest() {
        if (!this.up)
            return;
        this.up = false;
        if (this.open)
            this.hide(this.near(), false);
        removeEventListener('scroll', this.move, true);
        removeEventListener('resize', this.move);
        this.unfollow?.();
        this.unfollow = undefined;
        const on = this.btn.matches(':focus');
        sink(this.cap);
        for (const k of ['left', 'top', 'width'])
            this.cap.style[k] = '';
        this.style.minHeight = this.held;
        if (!this.getAttribute('style'))
            this.removeAttribute('style');
        if (on && !this.btn.matches(':focus'))
            this.btn.focus({ preventScroll: true });
    }
    move = (e) => { if (this.open && e?.type !== 'resize' && !shows(this)) {
        this.hide(this.near(), false);
        return;
    } this.lie(); this.paint(); };
    hide(v, take) {
        if (take && this.disabled)
            take = false;
        if (take && this.shut[this.mod(v)]) {
            voice('limit');
            return;
        }
        this.open = false;
        this.drag = null;
        this.to = v;
        this.eTo = 0;
        this.btn.setAttribute('aria-expanded', 'false');
        this.btn.removeAttribute('aria-activedescendant');
        this.hear.hidden = true;
        this.marked = '';
        document.removeEventListener('pointerdown', this.away, true);
        if (take && this.mod(v) !== this.at) {
            const was = this.at;
            this.at = this.mod(v);
            this.wanted = this.value;
            this.settle();
            if (this.shout({ value: this.value, label: this.value ? this.list[this.at] : '' }))
                voice('commit');
            else {
                this.at = was;
                this.wanted = this.value;
                this.to = this.near();
                this.settle();
                voice('limit');
            }
        }
        else if (this.wrong)
            this.settle();
        this.kick();
    }
    kick() { if (this.open)
        this.mark(); if (!this.raf && this.isConnected) {
        this.last = 0;
        this.raf = requestAnimationFrame((t) => this.frame(t));
    } }
    frame(t) {
        const dt = Math.min(48, t - (this.last || t - 16));
        this.last = t;
        this.raf = 0;
        const jump = still();
        if (!this.drag) {
            const d = this.to - this.pos;
            this.pos = jump || Math.abs(d) < 0.002 ? this.to : this.pos + d * (1 - Math.exp(-dt / 70));
        }
        const de = this.eTo - this.e;
        this.e = jump || Math.abs(de) < 0.001 ? this.eTo : this.e + Math.sign(de) * Math.min(Math.abs(de), dt / (de > 0 ? 220 : 160));
        const now = this.mod(Math.round(this.pos));
        if (this.open && now !== this.ticked) {
            this.ticked = now;
            voice('detent', { step: now });
        }
        this.paint();
        if (this.pos !== this.to || this.e !== this.eTo)
            this.kick();
        else if (!this.open) {
            this.cap.removeAttribute('data-open');
            this.rest();
        }
    }
    paint() {
        const H = this.h, R = this.row, n = this.list.length, k = 1 - (1 - this.e) ** 3;
        const reach = (rows) => ((this.loops ? 4 : Math.min(4, rows)) + 0.5) * R + 0.05 * H, above = reach(this.pos), below = reach(n - 1 - this.pos);
        // Near an edge of the screen the whole list moves away from it, badge and arrows with it.
        const s = below > this.roomDown ? Math.min(below - this.roomDown, Math.max(0, this.roomUp - above)) : above > this.roomUp ? -Math.min(above - this.roomUp, Math.max(0, this.roomDown - below)) : 0;
        const up = Math.max(H / 2, Math.min(this.roomUp - s, above)), dn = Math.max(H / 2, Math.min(this.roomDown + s, below));
        this.lift = s * k;
        for (const e of [this.cap.querySelector('.badge'), this.cap.querySelector('.chev')])
            e.style.transform = this.lift ? `translateY(${-this.lift}px)` : '';
        const u = H / 2 + (up - H / 2) * k, d = H / 2 + (dn - H / 2) * k, sel = Math.round(this.pos), base = Math.floor(this.pos) - 5;
        this.pop.style.top = `${H / 2 - u - this.lift}px`;
        this.pop.style.height = `${u + d}px`;
        this.rows.forEach((r, j) => {
            const v = base + j;
            if (!this.loops && (v < 0 || v > n - 1)) {
                r.style.display = 'none';
                return;
            }
            const i = this.mod(v);
            r.style.display = '';
            if (r.textContent !== this.list[i])
                r.textContent = this.list[i];
            if (this.of[i])
                r.dataset.of = this.of[i];
            else
                delete r.dataset.of;
            r.classList.toggle('ph', !this.worth[i]);
            r.classList.toggle('no', !!this.shut[i]);
            r.style.height = r.style.lineHeight = `${R}px`;
            r.style.transform = `translateY(${u + (v - this.pos) * R - R / 2}px)`;
            r.style.opacity = String(v === sel ? 1 : this.worth[i] ? k * 0.62 : k);
        });
    }
    key(ev) {
        const k = ev.key, cur = Math.round(this.open ? this.to : this.at), typing = !!this.typed && ev.timeStamp - this.typedAt < 700;
        if (k === 'ArrowDown' || k === 'ArrowUp') {
            ev.preventDefault();
            const d = k === 'ArrowDown' ? 1 : -1;
            if (!this.open)
                this.show();
            else {
                this.to = this.free(this.clamp(cur + d), d, cur);
                this.kick();
            }
        }
        else if ((k === 'Home' || k === 'End') && this.open) {
            ev.preventDefault();
            this.to = k === 'Home' ? this.free(this.near(0), 1) : this.free(this.near(this.list.length - 1), -1);
            this.kick();
        }
        else if (k === 'Enter' || (k === ' ' && !typing)) {
            ev.preventDefault();
            if (this.open)
                this.hide(cur, true);
            else
                this.show();
        }
        else if (k === 'Escape' && this.open) {
            ev.preventDefault();
            this.hide(this.near(), false);
        }
        else if (k === 'Tab' && this.open)
            this.hide(this.shut[this.mod(cur)] ? this.near() : cur, true);
        else if (k.length === 1 && !ev.metaKey && !ev.ctrlKey) {
            if (k === ' ')
                ev.preventDefault();
            this.typed = (typing ? this.typed : '') + k.toLowerCase();
            this.typedAt = ev.timeStamp;
            // The same letter again goes on to the next one that starts with it, as in a <select>.
            const same = new Set(this.typed).size === 1, seek = same ? this.typed[0] : this.typed;
            for (let s = same ? 1 : 0; s <= this.list.length; s++) {
                const v = cur + s, i = this.mod(v);
                if (this.worth[i] && !this.shut[i] && this.list[i].toLowerCase().startsWith(seek)) {
                    if (!this.open)
                        this.show();
                    this.to = this.loops ? v : i;
                    this.kick();
                    break;
                }
            }
        }
    }
}
export class HySwitch extends HyControl {
    static observedAttributes = ['on', 'disabled', 'required', 'value', 'name', 'label', 'hint'];
    own;
    first = false;
    ro;
    connectedCallback() {
        lift(this);
        wear(this.getRootNode());
        if (!this.own) {
            tidy(this);
            this.own = parts(`${BADGE}<span class="hint" aria-hidden="true" id="hy-hint-${++uid}"></span><span class="hy-disc" aria-hidden="true"><i></i></span>`);
            if (!this.led)
                this.first = this.on;
            this.dataset.glyph = 'dot';
            // A link in its words is a link: following it switches nothing.
            this.addEventListener('click', (e) => { const on = e.target.closest('a[href], button, input, select, textarea, summary'); if (!on || !this.contains(on))
                this.flip(); });
            this.addEventListener('keydown', (e) => { if (e.target === this && (e.key === ' ' || e.key === 'Enter')) {
                e.preventDefault();
                if (!e.repeat)
                    this.flip();
            } });
            mended(this, () => this.own.every((p) => p.parentNode === this) && ['role', 'tabindex', 'aria-checked', 'data-glyph'].every((a) => this.hasAttribute(a)), () => { this.whole(); this.refresh(); });
            this.ro = new ResizeObserver(() => this.reach());
        }
        this.ro?.observe(this);
        this.whole();
        this.refresh();
    }
    disconnectedCallback() { this.ro?.disconnect(); }
    /** New words put in the switch may have swept the badge and the disc out. */
    whole() { if (!this.hasAttribute('role'))
        this.setAttribute('role', 'switch'); for (const p of this.own)
        if (p.parentNode !== this)
            this.append(p); }
    attributeChangedCallback() { this.refresh(); }
    focal() { return this; }
    /** It was refused, and says so until it is on or the form is reset. */
    wrong = false;
    refuse() {
        const hint = this.own[1];
        this.wrong = true;
        show(this, 'alert', 'signal');
        hint.textContent = this.lack;
        fit(this, hint);
        // Beside the words only if they keep their lines.
        if (!this.hasAttribute('data-below')) {
            const h = this.offsetHeight;
            this.setAttribute('data-below', '');
            if (this.offsetHeight < h)
                this.style.setProperty('--said', `${hint.offsetHeight}px`);
            else
                this.removeAttribute('data-below');
        }
        this.setAttribute('aria-invalid', 'true');
        describe(this, hint.id, true);
    }
    /** The page's own words in it. */
    get says() { return Array.from(this.childNodes).filter((n) => !this.own.includes(n)).map((n) => n.textContent).join('').trim(); }
    formResetCallback() {
        this.wrong = false;
        const was = this.on;
        this.toggleAttribute('on', this.first);
        this.refresh();
        if (this.led && was !== this.on)
            this.dispatchEvent(new CustomEvent('hy-change', { bubbles: true, detail: { on: this.on, value: this.value, label: this.says } }));
    }
    formStateRestoreCallback(was) { const t = this.kept(was); this.toggleAttribute('on', !!t && t !== 'off'); }
    get on() { return this.hasAttribute('on'); }
    set on(v) { if (!this.own)
        this.led = true; if (this.led && (!this.own || !!v !== this.on))
        this.first = !!v; this.toggleAttribute('on', !!v); }
    get checked() { return this.on; }
    set checked(v) { this.on = v; }
    get value() { return this.getAttribute('value') ?? 'on'; }
    set value(v) { if (v === null || v === undefined)
        this.removeAttribute('value');
    else
        this.setAttribute('value', v); }
    flip() { if (this.disabled)
        return; this.toggleAttribute('on'); voice(this.on ? 'toggle-on' : 'toggle-off'); const on = this.on; if (!this.shout({ on, value: this.value, label: this.says }) && this.on === on)
        this.toggleAttribute('on'); }
    refresh() {
        if (!this.own)
            return;
        const name = this.getAttribute('label') || (this.says ? '' : this.said());
        christen(this, name);
        this.setAttribute('aria-checked', String(this.on));
        this.setAttribute('aria-disabled', String(this.disabled));
        this.tabIndex = this.disabled ? -1 : 0;
        if (this.required)
            this.setAttribute('aria-required', 'true');
        else
            this.removeAttribute('aria-required');
        show(this, this.disabled ? 'off' : this.required && !this.on ? 'star' : 'dot', this.on ? 'ok' : null);
        if (this.on)
            this.reach();
        this.carry(this.on ? this.value : null, this.required && !this.on, this.on ? 'on' : 'off');
        this.removeAttribute('aria-invalid');
        this.removeAttribute('data-below');
        describe(this, this.own[1].id, false);
        if (!this.faulty)
            this.wrong = false;
        else if (this.wrong && !this.disabled)
            this.refuse();
    }
    /** The glow round the dot stops at 222 of the drawing's 320 units, whatever the row's width. */
    reach() { if (!this.on)
        return; const w = this.offsetWidth, h = this.own[0].getBoundingClientRect().height; this.style.setProperty('--reach', String(((h * 0.69) / Math.hypot(w - h / 2, this.offsetHeight - h / 2)) * 100 || 20)); }
}
/** One large question. Resolves true only on the filled answer. */
export function confirmSheet(question, yes = words.yes, no = words.no) {
    if (typeof document === 'undefined')
        return Promise.resolve(false);
    return new Promise((done) => {
        wear(document);
        const d = document.createElement('dialog');
        d.className = 'hy-sheet';
        d.innerHTML = '<p></p><button class="go"></button><button class="back" autofocus></button>';
        const [p, go, back] = Array.from(d.children);
        p.textContent = question;
        go.textContent = yes;
        back.textContent = no;
        d.setAttribute('aria-label', question);
        let ok = false;
        go.onclick = () => { ok = true; voice('commit'); d.close(); };
        back.onclick = () => { voice('press'); d.close(); };
        d.onclose = () => { gone.disconnect(); d.remove(); done(ok); };
        document.body.append(d);
        // A page that is swapped while the question is open has answered it.
        const gone = new MutationObserver(() => { if (!d.isConnected) {
            gone.disconnect();
            done(false);
        } });
        gone.observe(document, { childList: true, subtree: true });
        voice('needs-you');
        d.showModal();
    });
}
reflect(HyCapsule, ['hint', 'needed']);
reflect(HySelect, ['options', 'label', 'placeholder', 'hint']);
reflect(HySwitch, ['label', 'hint'], ['loss']);
define('hy-capsule', HyCapsule);
define('hy-select', HySelect);
define('hy-switch', HySwitch);
