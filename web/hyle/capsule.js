import { HyControl } from './control.js';
import { define, still } from './style.js';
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
/**
 * <hy-capsule>: a text field. Wraps your own <input>, so forms and autofill work as usual.
 *
 *   <hy-capsule hint="Letters only"><input required pattern="[A-Za-z ]+" placeholder="Name"></hy-capsule>
 *
 * It reads the input's own validity. Set `check` to a function returning a hint to add a rule. Nothing is called wrong
 * while it is still being typed: that waits until the field is left, and clears the moment it is right.
 */
export class HyCapsule extends HTMLElement {
    check;
    input;
    cap;
    hint;
    was = 'dot';
    judged = false;
    late = null;
    connectedCallback() {
        if (this.cap)
            return;
        const input = this.querySelector('input');
        if (!input)
            return;
        this.input = input;
        this.cap = document.createElement('div');
        this.cap.className = 'hy-cap';
        this.cap.innerHTML = BADGE;
        this.hint = document.createElement('span');
        this.hint.className = 'hint';
        this.hint.id = `hy-hint-${++uid}`;
        this.hint.setAttribute('aria-live', 'polite');
        this.append(this.cap);
        this.cap.append(input, this.hint);
        for (const e of ['input', 'focus', 'blur'])
            input.addEventListener(e, () => this.settle());
        input.addEventListener('invalid', (e) => { e.preventDefault(); this.report(); if (Array.from(input.form?.elements ?? []).find((x) => x.localName !== 'fieldset' && x.matches(':invalid')) === input)
            input.focus(); });
        document.addEventListener('reset', (e) => { if (e.target === input.form)
            setTimeout(() => { this.judged = false; this.settle(); }); });
        new MutationObserver(() => this.settle()).observe(input, { attributes: true, attributeFilter: ['disabled', 'required', 'type', 'pattern', 'value', 'min', 'max', 'minlength', 'maxlength'] });
        if (this.late !== null)
            input.value = this.late;
        this.settle();
    }
    get value() { return this.input ? this.input.value : this.late ?? ''; }
    set value(v) { if (!this.input) {
        this.late = v;
        return;
    } this.input.value = v; this.settle(); }
    /** Marks an empty required field too. Returns true when the field can go. */
    report() { this.settle(true); return this.input.getAttribute('aria-invalid') !== 'true'; }
    settle(strict = false) {
        const i = this.input, v = i.value, focus = document.activeElement === i;
        this.cap.toggleAttribute('data-held', focus);
        const ruled = !!this.check || !!i.pattern || i.type === 'email' || i.type === 'url';
        let wrong = null;
        if (v)
            wrong = this.check?.(v) ?? (i.validity.valid ? null : this.getAttribute('hint') ?? i.validationMessage);
        else if (strict && i.required)
            wrong = 'Needed';
        if (wrong && !focus)
            this.judged = true;
        else if (!wrong && (v || !focus))
            this.judged = false;
        const unsaid = wrong && !strict && !this.judged;
        if (unsaid)
            wrong = null;
        if (i.disabled)
            show(this.cap, 'off', null);
        else if (wrong) {
            this.hint.textContent = wrong;
            show(this.cap, 'alert', 'signal');
        }
        else if (v && ruled && !unsaid)
            show(this.cap, 'check', focus ? 'focus' : 'ok');
        else
            show(this.cap, i.required && !v ? 'star' : 'dot', focus ? 'focus' : null);
        i.setAttribute('aria-invalid', String(!!wrong));
        if (wrong)
            i.setAttribute('aria-describedby', this.hint.id);
        else
            i.removeAttribute('aria-describedby');
        const g = this.cap.dataset.glyph;
        if (g !== this.was) {
            if (g === 'alert')
                voice('limit');
            else if (g === 'check')
                voice('detent', { step: 5 });
        }
        this.was = g;
    }
}
/**
 * <hy-select>: the badge and arrows stay still and the list runs behind them.
 *
 *   <hy-select label="Title" options="Mr.,Mrs.,Dr."></hy-select>
 *   <hy-select label="Country" name="country" required><option value="in">India</option><option value="np">Nepal</option></hy-select>
 *
 * Short lists stop at their ends; more than eight options loop, four rows either side. It goes with its form like a
 * <select>, and its options, value and disabled can change at any time. Fires hy-change with { value, label }.
 */
export class HySelect extends HyControl {
    static observedAttributes = ['options', 'value', 'label', 'placeholder', 'required', 'disabled', 'hint', 'name'];
    cap;
    btn;
    pop;
    hint;
    hear;
    list = [];
    worth = [];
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
    seen = new MutationObserver(() => this.refresh());
    get loops() { return this.list.length > 9; }
    get value() { return this.at ? this.worth[this.at] : ''; }
    set value(v) { this.wanted = v; if (!this.cap)
        return; this.at = this.find(v); this.settle(); }
    find(v) { if (!v)
        return 0; const i = this.worth.indexOf(v, 1); return Math.max(0, i > 0 ? i : this.list.indexOf(v, 1)); }
    connectedCallback() {
        if (this.cap)
            return;
        // Options written as children may still be arriving while the page is being read.
        if (!this.hasAttribute('options') && !this.querySelector('option') && document.readyState === 'loading') {
            addEventListener('DOMContentLoaded', () => this.connectedCallback(), { once: true });
            return;
        }
        this.cap = document.createElement('div');
        this.cap.className = 'hy-cap';
        this.cap.innerHTML = `${BADGE}<button type="button" class="value empty" role="combobox" aria-haspopup="listbox" aria-expanded="false" aria-controls="${this.id_}"></button><div class="pop" aria-hidden="true"></div>
      <svg class="chev" viewBox="-100 -100 200 200" aria-hidden="true"><path d="M-48 -14L0 -62L48 -14Z"/><path d="M-48 14L0 62L48 14Z"/></svg><span class="hint" id="${this.id_}-hint" aria-live="polite"></span>
      <div class="hear" role="listbox" id="${this.id_}" hidden></div>`;
        this.append(this.cap);
        this.btn = this.querySelector('.value');
        this.pop = this.querySelector('.pop');
        this.hint = this.querySelector('.hint');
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
        this.wanted ??= this.getAttribute('value') ?? this.querySelector('option[selected]')?.value ?? null;
        this.refresh();
        this.btn.addEventListener('click', () => { if (!this.open)
            this.show(); });
        this.btn.addEventListener('keydown', (ev) => this.key(ev));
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
                this.hide(this.clamp(Math.round(this.pos) + Math.round((ev.clientY - r.top - this.h / 2) / this.row)), true);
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
    disconnectedCallback() { document.removeEventListener('pointerdown', this.away); }
    away = (ev) => { if (this.open && !this.contains(ev.target))
        this.hide(this.near(), false); };
    attributeChangedCallback(name, _, now) { if (!this.cap)
        return; if (name === 'value')
        this.value = now ?? '';
    else
        this.refresh(); }
    focal() { return this.btn; }
    refuse() { this.report(); }
    formResetCallback() { this.value = this.getAttribute('value') ?? this.querySelector('option[selected]')?.value ?? ''; }
    formStateRestoreCallback(was) { this.value = was; }
    /** Marks an empty required choice. Returns true when it can go. */
    report() { if (this.at || !this.required || this.disabled)
        return true; show(this.cap, 'alert', 'signal'); this.btn.setAttribute('aria-invalid', 'true'); this.btn.setAttribute('aria-describedby', this.hint.id); return false; }
    /** Reads the options again, keeping what was chosen if it is still there. */
    refresh() {
        if (!this.cap)
            return;
        const own = Array.from(this.querySelectorAll(':scope > option')), words = (this.getAttribute('options') ?? '').split(',').map((t) => t.trim()).filter(Boolean);
        const chosen = this.value || this.wanted;
        this.list = [this.getAttribute('placeholder') ?? 'Select', ...words, ...own.map((o) => o.textContent.trim())];
        this.worth = ['', ...words, ...own.map((o) => o.getAttribute('value') ?? o.textContent.trim())];
        this.seen.observe(this, { childList: true });
        own.forEach((o) => this.seen.observe(o, { childList: true, characterData: true, subtree: true, attributes: true, attributeFilter: ['value'] }));
        this.hear.replaceChildren(...this.list.map((t, i) => { const d = document.createElement('div'); d.id = `${this.id_}-${i}`; d.setAttribute('role', 'option'); d.setAttribute('aria-selected', 'false'); d.textContent = t; return d; }));
        this.marked = '';
        const label = this.getAttribute('label') ?? 'Choose';
        this.btn.setAttribute('aria-label', label);
        this.hear.setAttribute('aria-label', label);
        this.btn.disabled = this.disabled;
        this.btn.setAttribute('aria-required', String(this.required));
        this.at = this.find(chosen);
        if (this.open) {
            this.pos = this.to = this.at;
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
    /** The copy of the chosen row nearest to where the list is now. */
    near(i = this.at) { return this.loops ? i + this.list.length * Math.round((this.pos - i) / this.list.length) : i; }
    settle() {
        this.btn.textContent = this.list[this.at];
        this.btn.classList.toggle('empty', !this.at);
        this.btn.removeAttribute('aria-invalid');
        this.btn.removeAttribute('aria-describedby');
        show(this.cap, this.disabled ? 'off' : this.at || !this.required ? 'dot' : 'star', null);
        this.hint.textContent = this.getAttribute('hint') ?? 'Needed';
        this.carry(this.at ? this.value : null, this.required && !this.at);
    }
    show() {
        this.open = true;
        this.pos = this.to = this.at;
        this.eTo = 1;
        this.ticked = this.at;
        this.settle();
        this.cap.setAttribute('data-open', '');
        this.btn.setAttribute('aria-expanded', 'true');
        this.hear.hidden = false;
        this.mark();
        document.addEventListener('pointerdown', this.away);
        voice('press');
        this.paint();
        this.kick();
    }
    hide(v, take) {
        this.open = false;
        this.drag = null;
        this.to = v;
        this.eTo = 0;
        this.btn.setAttribute('aria-expanded', 'false');
        this.btn.removeAttribute('aria-activedescendant');
        this.hear.hidden = true;
        this.marked = '';
        document.removeEventListener('pointerdown', this.away);
        if (take && this.mod(v) !== this.at) {
            this.at = this.mod(v);
            this.wanted = this.value;
            this.settle();
            this.dispatchEvent(new CustomEvent('hy-change', { bubbles: true, detail: { value: this.value, label: this.at ? this.list[this.at] : '' } }));
            voice('commit');
        }
        this.kick();
    }
    kick() { if (this.open)
        this.mark(); if (!this.raf) {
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
        else if (!this.open)
            this.cap.removeAttribute('data-open');
    }
    paint() {
        const H = this.h, R = this.row, n = this.list.length, k = 1 - (1 - this.e) ** 3;
        const up = Math.max(H / 2, ((this.loops ? 4 : Math.min(4, this.pos)) + 0.5) * R + 0.05 * H), dn = Math.max(H / 2, ((this.loops ? 4 : Math.min(4, n - 1 - this.pos)) + 0.5) * R + 0.05 * H);
        const u = H / 2 + (up - H / 2) * k, d = H / 2 + (dn - H / 2) * k, sel = Math.round(this.pos), base = Math.floor(this.pos) - 5;
        this.pop.style.top = `${H / 2 - u}px`;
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
            r.classList.toggle('ph', i === 0);
            r.style.height = `${R}px`;
            r.style.transform = `translateY(${u + (v - this.pos) * R - R / 2}px)`;
            r.style.opacity = String(v === sel ? 1 : k * 0.62);
        });
    }
    key(ev) {
        const k = ev.key, cur = Math.round(this.open ? this.to : this.at);
        if (k === 'ArrowDown' || k === 'ArrowUp') {
            ev.preventDefault();
            if (!this.open)
                this.show();
            else {
                this.to = this.clamp(cur + (k === 'ArrowDown' ? 1 : -1));
                this.kick();
            }
        }
        else if ((k === 'Home' || k === 'End') && this.open) {
            ev.preventDefault();
            this.to = this.near(k === 'Home' ? 0 : this.list.length - 1);
            this.kick();
        }
        else if (k === 'Enter' || k === ' ') {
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
            this.hide(cur, true);
        else if (k.length === 1 && /\S/.test(k) && !ev.metaKey && !ev.ctrlKey) {
            this.typed = (ev.timeStamp - this.typedAt < 700 ? this.typed : '') + k.toLowerCase();
            this.typedAt = ev.timeStamp;
            for (let s = this.typed.length === 1 ? 1 : 0; s <= this.list.length; s++) {
                const v = cur + s, i = this.mod(v);
                if (i && (this.loops || v < this.list.length) && this.list[i].toLowerCase().startsWith(this.typed)) {
                    if (!this.open)
                        this.show();
                    this.to = v;
                    this.kick();
                    break;
                }
            }
        }
    }
}
/**
 * <hy-switch on loss>Label</hy-switch>. `loss`: off is itself a bad outcome, so off shows carnelian.
 * It goes with its form like a checkbox: `name`, and `value` ("on" without one) when it is on.
 */
export class HySwitch extends HyControl {
    static observedAttributes = ['on', 'disabled', 'required', 'value', 'name', 'label'];
    cap;
    words;
    first = false;
    seen = new MutationObserver(() => this.read());
    connectedCallback() {
        if (this.cap)
            return;
        this.first = this.on;
        this.cap = document.createElement('div');
        this.cap.className = 'hy-cap';
        this.cap.dataset.glyph = 'dot';
        this.cap.setAttribute('role', 'switch');
        this.cap.innerHTML = `${BADGE}<span class="name"></span><span class="hy-disc"><i></i></span>`;
        this.words = this.cap.querySelector('.name');
        this.cap.style.setProperty('--c', 'var(--hy-wash-ok)');
        this.addEventListener('click', () => this.flip());
        this.cap.addEventListener('keydown', (e) => { if (e.key === ' ' || e.key === 'Enter') {
            e.preventDefault();
            this.flip();
        } });
        this.read();
        this.seen.observe(this, { childList: true, characterData: true, subtree: true });
    }
    /** New words put in the switch move to where its words sit. */
    read() {
        const loose = Array.from(this.childNodes).filter((c) => c !== this.cap);
        if (loose.length)
            this.words.replaceChildren(...loose);
        if (this.cap.parentNode !== this)
            this.append(this.cap);
        this.refresh();
    }
    attributeChangedCallback() { this.refresh(); }
    focal() { return this.cap; }
    refuse() { this.cap.setAttribute('aria-invalid', 'true'); this.cap.dataset.glyph = 'star'; }
    formResetCallback() { this.on = this.first; }
    formStateRestoreCallback(was) { this.on = was !== null; }
    get on() { return this.hasAttribute('on'); }
    set on(v) { this.toggleAttribute('on', v); }
    get value() { return this.getAttribute('value') ?? 'on'; }
    set value(v) { this.setAttribute('value', v); }
    flip() { if (this.disabled)
        return; this.on = !this.on; voice(this.on ? 'toggle-on' : 'toggle-off'); this.dispatchEvent(new CustomEvent('hy-change', { bubbles: true, detail: { on: this.on, value: this.value } })); }
    refresh() {
        const c = this.cap;
        if (!c)
            return;
        const name = this.getAttribute('label') ?? (this.words.textContent.trim() || this.inside.labels[0]?.textContent?.trim() || '');
        if (c.getAttribute('aria-label') !== name)
            c.setAttribute('aria-label', name);
        c.setAttribute('aria-checked', String(this.on));
        c.setAttribute('aria-disabled', String(this.disabled));
        c.tabIndex = this.disabled ? -1 : 0;
        c.dataset.glyph = this.disabled ? 'off' : 'dot';
        this.carry(this.on ? this.value : null, this.required && !this.on);
        if (this.on || !this.required)
            c.removeAttribute('aria-invalid');
        // The glow round the dot stops at 222 of the drawing's 320 units, whatever the row's width.
        c.style.setProperty('--reach', String(((c.offsetHeight * 0.69) / Math.hypot(c.offsetWidth - c.offsetHeight / 2, c.offsetHeight / 2)) * 100 || 20));
        if (this.on)
            c.dataset.wash = 'ok';
        else
            delete c.dataset.wash;
    }
}
/** One large question. Resolves true only on the filled answer. */
export function confirmSheet(question, yes = 'That’s ok', no = 'Take me back') {
    return new Promise((done) => {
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
        d.onclose = () => { d.remove(); done(ok); };
        document.body.append(d);
        voice('needs-you');
        d.showModal();
    });
}
define('hy-capsule', HyCapsule);
define('hy-select', HySelect);
define('hy-switch', HySwitch);
