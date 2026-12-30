import { tidy, ours } from './control.js';
import { mended, Base, define, ground, lift, reflect, still, wear, words } from './style.js';
import { voice } from './voice.js';
const clamp = (v, a, b) => Math.max(a, Math.min(b, v));
const lerp = (a, b, t) => a + (b - a) * t;
const ease = (x) => { const v = clamp(x, 0, 1); return v * v * (3 - 2 * v); };
const rgba = (c, a) => `rgba(${c[0]},${c[1]},${c[2]},${a})`;
/** Resolve a role to numbers, so a canvas follows the theme too. */
function ink(el, name) {
    const v = getComputedStyle(el).getPropertyValue(name).trim();
    const h = /^#([0-9a-f]{6})/i.exec(v);
    if (h)
        return [0, 2, 4].map((i) => parseInt(h[1].slice(i, i + 2), 16));
    const m = /rgba?\(([^)]+)\)/.exec(v);
    return (m ? m[1].split(',').slice(0, 3).map(Number) : [128, 128, 128]);
}
function pillPoints(w, h, r, n) {
    const q = Math.min(r, w / 2, h / 2), sw = w - 2 * q, sh = h - 2 * q, arc = (Math.PI * q) / 2, per = 2 * sw + 2 * sh + 4 * arc;
    return Array.from({ length: n }, (_, i) => {
        let d = (i / n) * per;
        const on = (cx, cy, a0) => { const a = a0 + d / q; return [cx + Math.cos(a) * q, cy + Math.sin(a) * q]; };
        if (d < sw)
            return [-sw / 2 + d, -h / 2];
        d -= sw;
        if (d < arc)
            return on(sw / 2, -sh / 2, -Math.PI / 2);
        d -= arc;
        if (d < sh)
            return [w / 2, -sh / 2 + d];
        d -= sh;
        if (d < arc)
            return on(sw / 2, sh / 2, 0);
        d -= arc;
        if (d < sw)
            return [sw / 2 - d, h / 2];
        d -= sw;
        if (d < arc)
            return on(-sw / 2, sh / 2, Math.PI / 2);
        d -= arc;
        if (d < sh)
            return [-w / 2, sh / 2 - d];
        d -= sh;
        return on(-sw / 2, -sh / 2, Math.PI);
    });
}
/** Divide a set of regions into a tree, always across the longer side. */
function plant(ids, map) {
    if (ids.length === 1)
        return ids[0];
    const x0 = Math.min(...ids.map((i) => map[i].x)), x1 = Math.max(...ids.map((i) => map[i].x + map[i].w)), y0 = Math.min(...ids.map((i) => map[i].y)), y1 = Math.max(...ids.map((i) => map[i].y + map[i].h));
    const k = x1 - x0 > y1 - y0 ? 'x' : 'y', s = k === 'x' ? 'w' : 'h';
    const by = [...ids].sort((a, b) => map[a][k] + map[a][s] / 2 - map[b][k] - map[b][s] / 2), m = by.length >> 1;
    return [plant(by.slice(0, m), map), plant(by.slice(m), map)];
}
export class HyMitosis extends Base {
    c;
    g;
    map = {};
    root;
    order = [];
    cells = [];
    st = {};
    W = 0;
    H = 0;
    t0 = 0;
    divided = 0;
    wanted = 0;
    lastDiv = 0;
    grow = { a: 0, b: 0, t: 0, d: 300 };
    formedAt = 0;
    raf = 0;
    ky = 1;
    quiet = false;
    col = {};
    hear;
    ask = {};
    /** Frames drawn since start. Idle adds none. */
    frames = 0;
    connectedCallback() {
        lift(this);
        wear(this.getRootNode());
        document.addEventListener('hy-theme', this.themed);
        if (this.c) {
            if (this.root && this.busy) {
                this.paint();
                this.kick();
            }
            return;
        } // it was taken away in the middle, and goes on
        tidy(this);
        this.c = ours(document.createElement('canvas'));
        this.g = this.c.getContext('2d');
        this.append(this.c);
        this.hear = ours(document.createElement('span'));
        this.hear.className = 'hy-heard';
        this.hear.setAttribute('role', 'status');
        this.append(this.hear);
        mended(this, () => this.c.parentNode === this && this.hear.parentNode === this && this.hasAttribute('role'), () => { this.append(this.c, this.hear); this.setAttribute('role', 'group'); this.christen(); if (this.root) {
            this.paint();
            this.kick();
        } });
        this.setAttribute('role', 'group');
        this.c.setAttribute('role', 'progressbar');
        this.christen();
        // Started in a tab that is not shown, it has no size yet. It is drawn once it has one.
        new ResizeObserver(() => { if (this.root && this.busy && !(this.W && this.H) && this.offsetWidth && this.offsetHeight) {
            this.sized();
            this.kick();
        } }).observe(this);
        if (this.due) {
            const [r, o] = this.due;
            this.due = undefined;
            this.start(r, o);
        }
    }
    christen() { const l = this.getAttribute('label') || words.loading; this.setAttribute('aria-label', l); this.c.setAttribute('aria-label', l); }
    /** What is still coming, for a screen reader. The drawing is what is busy: a region that is busy may keep back what is said in it. Once nothing is, only the regions that need another try are left. */
    tell() { const on = Object.values(this.st).some((s) => /pending|resolving|dying/.test(s.s)); this.c.setAttribute('aria-busy', String(on)); if (on)
        this.c.removeAttribute('aria-hidden');
    else
        this.c.setAttribute('aria-hidden', 'true'); }
    say(t) { if (this.hear.textContent !== t)
        this.hear.textContent = t; }
    /** A real button over each region that went still or died. The page can name a region with `label` in what it gives start(). */
    offer(id) {
        this.ask[id]?.remove();
        const r = this.map[id], b = ours(document.createElement('button')), what = this.st[id].s === 'stalled' ? words.stalled : words.failed;
        b.type = 'button';
        b.setAttribute('aria-label', r.label ? `${r.label}. ${what}` : what);
        b.style.left = `${r.x}px`;
        b.style.top = `${r.y}px`;
        b.style.width = `${r.w}px`;
        b.style.height = `${r.h}px`;
        b.addEventListener('click', () => { this.regrow(id); this.dispatchEvent(new CustomEvent('hy-retry', { bubbles: true, detail: { id } })); });
        this.ask[id] = b;
        this.append(b);
        this.say(b.getAttribute('aria-label'));
    }
    unask(id) { for (const k of id ? [id] : Object.keys(this.ask)) {
        const b = this.ask[k];
        delete this.ask[k];
        if (!b)
            continue;
        if (b.matches(':focus')) {
            const next = Object.values(this.ask)[0];
            if (next)
                next.focus();
            else {
                this.tabIndex = -1;
                this.focus({ preventScroll: true });
            }
        }
        b.remove();
    } }
    themed = () => { if (this.root) {
        this.paint();
        if (!this.raf && this.busy)
            this.draw(performance.now());
    } };
    disconnectedCallback() { document.removeEventListener('hy-theme', this.themed); cancelAnimationFrame(this.raf); this.raf = 0; }
    get busy() { return Object.values(this.st).some((s) => s.s !== 'done'); }
    pale = false;
    paint() { this.pale = ground(this) === 'light'; this.col = { top: ink(this, '--hy-pressed'), low: ink(this, '--hy-pane'), ink: ink(this, '--hy-ink'), mark: ink(this, '--hy-mark'), local: ink(this, '--color-provenance-native'), cloud: ink(this, '--color-provenance-cloud'), signal: ink(this, '--hy-signal') }; }
    due;
    sized() { this.W = this.offsetWidth; this.H = this.offsetHeight; const d = Math.min(devicePixelRatio || 1, 2); this.c.width = Math.round(this.W * d); this.c.height = Math.round(this.H * d); this.g.setTransform(d, 0, 0, d, 0, 0); }
    /** It can be called before the element is in the page. The work then begins when it is. */
    start(regions, opt = {}) {
        if (!this.c) {
            this.due = [regions, opt];
            return;
        }
        if (!Object.keys(regions).length) {
            if (this.root)
                this.clear();
            return;
        }
        this.map = regions;
        this.quiet = !!opt.quiet;
        this.paint();
        this.frames = 0;
        this.sized();
        let n = 0;
        const build = (t) => {
            const kids = typeof t === 'string' ? [] : [build(t[0]), build(t[1])];
            const r = typeof t === 'string' ? regions[t] : (() => { const [a, b] = kids.map((k) => k.r), x = Math.min(a.x, b.x), y = Math.min(a.y, b.y); return { x, y, w: Math.max(a.x + a.w, b.x + b.w) - x, h: Math.max(a.y + a.h, b.y + b.h) - y }; })();
            return { id: typeof t === 'string' ? t : `g${n++}`, leaf: typeof t === 'string', kids, r, cx: r.x + r.w / 2, cy: r.y + r.h / 2, outline: pillPoints(r.w, r.h, 16, 56), phase: (n * 2.4 + r.x * 0.07 + r.y * 0.03) % 6.283 };
        };
        const ids = Object.keys(regions);
        this.root = build(plant(ids, regions));
        this.order = [];
        for (const q = [this.root]; q.length;) {
            const nd = q.shift();
            if (!nd.leaf) {
                this.order.push(nd);
                q.push(...nd.kids);
            }
        }
        this.ky = clamp(Math.sqrt(Math.exp(ids.reduce((s, i) => s + Math.log(regions[i].w / regions[i].h), 0) / ids.length)), 1, 2.4);
        const now = performance.now();
        this.t0 = now;
        this.divided = this.wanted = 0;
        this.lastDiv = -1e9;
        this.formedAt = 0;
        this.st = Object.fromEntries(ids.map((i) => [i, { s: 'pending', t: 0 }]));
        this.grow = { a: 0, b: 0, t: now, d: 300 };
        this.cells = [this.cell(this.root, now)];
        if (still()) {
            const leaves = (nd) => (nd.leaf ? [nd] : nd.kids.flatMap(leaves));
            this.cells = leaves(this.root).map((x) => this.cell(x, now));
            this.divided = this.order.length;
            this.grow = { a: 1, b: 1, t: now, d: 1 };
            this.formedAt = now - 1000;
        }
        this.unask();
        this.christen();
        this.tell();
        this.say(this.quiet ? '' : this.getAttribute('label') || words.loading);
        this.kick();
    }
    /** Drop everything at once: the work was called off. */
    clear() { this.due = undefined; if (!this.c)
        return; this.st = {}; this.cells = []; cancelAnimationFrame(this.raf); this.raf = 0; this.wipe(); this.unask(); this.tell(); this.say(''); }
    /** In two halves: Chromium 158's software canvas drops a lone clear that covers all of it. */
    wipe() { const m = Math.ceil(this.W / 2); this.g.clearRect(0, 0, m, this.H); this.g.clearRect(m, 0, this.W, this.H); }
    stage() { this.wanted = Math.min(this.order.length, this.wanted + 1); this.kick(); }
    land(id) { const s = this.st[id]; if (s && s.s !== 'done' && s.s !== 'resolving') {
        this.unask(id);
        s.s = 'resolving';
        s.t = performance.now();
        if (this.divided)
            while (this.divided < this.order.length)
                this.divide(performance.now(), true);
        this.kick();
    } }
    stall(id) { this.end(id, 'stalled'); if (this.st[id] && !this.quiet)
        voice('needs-you'); }
    fail(id) { this.end(id, 'dying'); if (this.st[id] && !this.quiet)
        voice('failed'); }
    end(id, s) { if (!this.st[id])
        return; while (this.divided < this.order.length)
        this.divide(performance.now(), true); this.st[id] = { s, t: performance.now() }; this.offer(id); this.tell(); this.kick(); }
    regrow(id) { const now = performance.now(); this.st[id] = { s: 'pending', t: 0, born: this.st[id].s === 'dead' ? now : undefined }; this.unask(id); this.tell(); this.say(words.loading); if (!this.quiet)
        voice('work-begins'); this.kick(); }
    cell(node, t0, from, dur = 260) { const [x, y] = from ?? [node.cx, node.cy]; return { node, x, y, fx: x, fy: y, t0, dur }; }
    divide(now, quick) {
        const nd = this.order[this.divided], i = this.cells.findIndex((c) => c.node === nd);
        if (i >= 0) {
            const c = this.cells[i], [a, b] = nd.kids, dx = b.cx - a.cx, dy = b.cy - a.cy, l = Math.hypot(dx, dy) || 1, d = quick ? 150 : 260;
            this.cells.splice(i, 1, this.cell(a, now, [c.x - (dx / l) * 1.5, c.y - (dy / l) * 1.5], d), this.cell(b, now, [c.x + (dx / l) * 1.5, c.y + (dy / l) * 1.5], d));
        }
        this.divided++;
        this.lastDiv = now;
        this.grow = { a: this.size(now), b: (this.divided / this.order.length) ** 0.85, t: now, d: quick ? 150 : 300 };
        if (this.divided === this.order.length)
            this.formedAt = now + (quick ? 0 : 80);
        if (!quick && !this.quiet)
            voice('cell-divides');
    }
    size(now) { return lerp(this.grow.a, this.grow.b, ease((now - this.grow.t) / this.grow.d)); }
    kick() { if (!this.raf && this.isConnected)
        this.raf = requestAnimationFrame((t) => this.frame(t)); }
    frame(now) {
        this.raf = 0;
        const t = now - this.t0, ss = Object.values(this.st);
        if (this.divided < Math.min(this.wanted, this.order.length) && t >= 300 && now - this.lastDiv >= 50)
            this.divide(now, false);
        let moving = !still() || t < 260 || now - this.grow.t < 340;
        for (const s of ss) {
            if (s.s === 'resolving') {
                moving = true;
                if (now - s.t > 220)
                    s.s = 'done';
            }
            if (s.s === 'dying') {
                moving = true;
                if (now - s.t > 300)
                    s.s = 'dead';
            }
            if (s.born && now - s.born < 260)
                moving = true;
        }
        this.draw(now);
        const pending = ss.some((s) => /pending|resolving|dying/.test(s.s));
        if (!pending) {
            const busy = this.c.getAttribute('aria-busy') === 'true';
            this.tell();
            if (!ss.some((s) => /stalled|dead/.test(s.s))) {
                this.wipe();
                if (busy) {
                    this.say(this.quiet || t < 300 ? '' : words.whole);
                    if (!this.quiet && t > 300)
                        voice('done');
                    this.dispatchEvent(new CustomEvent('hy-whole', { bubbles: true }));
                }
            }
            return;
        }
        if (moving)
            this.kick();
    }
    draw(now) {
        const { g, W, H, cells, col } = this, gap = clamp(W * 0.027, 4, 10);
        if (!W || !H)
            return;
        this.frames++;
        g.clearRect(0, 0, W, H);
        const on = clamp((now - this.t0 - 80) / 120, 0, 1);
        if (on <= 0)
            return;
        const gr = this.size(now), m = this.formedAt ? ease((now - this.formedAt) / 220) : 0, r0 = Math.min(W, H) * 0.29, hw = lerp(r0, W / 2 - 2, gr), hh = lerp(r0, H / 2 - 2, gr), R = lerp(r0, 26, gr), sx = hw / (W / 2), sy = hh / (H / 2), wig = still() ? 0 : 1 - m * 0.75, k2 = this.ky ** 2;
        const at = cells.map((c) => {
            const e = ease((now - c.t0) / c.dur);
            c.x = lerp(c.fx, c.node.cx, e);
            c.y = lerp(c.fy, c.node.cy, e);
            const dim = Math.min(c.node.r.w * sx, c.node.r.h * sy), a = clamp(dim * 0.022, 0.6, 4.5) * wig * 0.2 * (1 - m);
            return { x: (c.x - W / 2) * sx + a * Math.sin(now * 0.0017 + c.node.phase), y: (c.y - H / 2) * sy + a * Math.cos(now * 0.0013 + c.node.phase), dim };
        });
        cells.forEach((c, i) => {
            const nd = c.node, s = nd.leaf ? this.st[nd.id] : { s: 'pending', t: 0, born: undefined };
            const one = !this.divided && Object.values(this.st).every((x) => x.s === 'resolving' || x.s === 'done');
            if (s.s === 'done')
                return;
            const res = s.s === 'resolving' ? ease((now - s.t) / 200) : one ? 1 : 0, death = s.s === 'dying' ? ease((now - s.t) / 280) : s.s === 'dead' ? 1 : s.born ? 1 - ease((now - s.born) / 220) : 0;
            const { x: px, y: py, dim } = at[i], K = nd.outline.length, rad = [], dir = [];
            for (let q = 0; q < K; q++) {
                const tx = nd.outline[q][0] * sx, ty = nd.outline[q][1] * sy, l = Math.hypot(tx, ty) || 1, ux = tx / l, uy = ty / l;
                let best = edge(px, py, ux, uy, hw, hh, R) - gap * 0.5 * (1 - gr);
                for (let j = 0; j < cells.length; j++) {
                    if (j === i)
                        continue;
                    const dx = at[j].x - px, dy = at[j].y - py, wy = dy * k2, den = 2 * (dx * ux + wy * uy);
                    if (den > 1e-6) {
                        const dd = dx * dx + wy * dy, wl = Math.hypot(dx, wy);
                        best = Math.min(best, (dd - Math.min(gap, (dd / wl) * 0.5) * wl) / den);
                    }
                }
                rad.push(best);
                dir.push([ux, uy, l]);
            }
            const pts = rad.map((r, q) => {
                const sm = (rad[(q + K - 3) % K] + 2 * rad[(q + K - 2) % K] + 3 * rad[(q + K - 1) % K] + 4 * r + 3 * rad[(q + 1) % K] + 2 * rad[(q + 2) % K] + rad[(q + 3) % K]) / 16, [ux, uy, full] = dir[q];
                let v = lerp(Math.max(1, Math.min(r, sm)), full, m);
                if (death) {
                    const a = Math.atan2(uy, ux), rc = clamp(dim * 0.26, 5, 22);
                    v = lerp(v, rc * (1 + 0.14 * Math.sin(2 * a + nd.phase) + 0.12 * Math.sin(5 * a + nd.phase * 2.3) + 0.09 * Math.sin(8 * a - nd.phase)), death);
                }
                return [W / 2 + px + ux * (v + res * 6), H / 2 + py + uy * (v + res * 6)];
            });
            const al = on * (1 - res);
            if (al < 0.004)
                return;
            g.beginPath();
            pts.forEach((p, q) => { const nx = pts[(q + 1) % K]; if (!q) {
                const pr = pts[K - 1];
                g.moveTo((pr[0] + p[0]) / 2, (pr[1] + p[1]) / 2);
            } g.quadraticCurveTo(p[0], p[1], (p[0] + nx[0]) / 2, (p[1] + nx[1]) / 2); });
            g.closePath();
            const cx = W / 2 + px, cy = H / 2 + py, ext = Math.max(nd.r.w * sx, nd.r.h * sy) * 0.6 + 20, f = g.createLinearGradient(cx - ext, cy - ext, cx + ext, cy + ext);
            f.addColorStop(0, rgba(col.top, al));
            f.addColorStop(1, rgba(col.low, al));
            g.fillStyle = f;
            g.fill();
            g.lineWidth = 1;
            g.setLineDash(s.s === 'stalled' ? [5, 5] : []);
            g.strokeStyle = rgba(col.ink, (s.s === 'stalled' ? 0.55 : 0.24 + 0.3 * death) * al);
            g.stroke();
            g.setLineDash([]);
            this.nucleus(cx, cy, clamp(dim * 0.11, 2.4, 12), s.s === 'stalled' ? 'open' : nd.leaf && this.map[nd.id].cloud ? 'cloud' : 'local', al * (1 - death), now);
            if (death) {
                g.fillStyle = rgba(col.signal, 0.95 * al * death);
                g.beginPath();
                g.arc(cx, cy, clamp(dim * 0.05, 2, 4.5), 0, 6.283);
                g.fill();
            }
        });
    }
    nucleus(x, y, r, kind, a, now) {
        const { g, col } = this;
        if (a <= 0.01)
            return;
        if (kind === 'open') {
            g.lineWidth = 2;
            g.lineCap = 'round';
            g.strokeStyle = rgba(col.signal, a);
            g.beginPath();
            g.arc(x, y, r * 1.15, 0.5, 0.5 + Math.PI * 1.45);
            g.stroke();
            g.lineCap = 'butt';
            return;
        }
        const c = col[kind], h = g.createRadialGradient(x, y, 0, x, y, r * 3.1);
        h.addColorStop(0, rgba(c, 0.32 * a));
        h.addColorStop(1, rgba(c, 0));
        g.fillStyle = h;
        g.beginPath();
        g.arc(x, y, r * 3.1, 0, 6.283);
        g.fill();
        if (this.pale) {
            g.fillStyle = rgba(col.mark, a);
            g.beginPath();
            g.arc(x, y, r * 1.55, 0, 6.283);
            g.fill();
        }
        if (kind === 'local') {
            g.fillStyle = rgba(c, 0.96 * a);
            g.beginPath();
            g.arc(x, y, r, 0, 6.283);
            g.fill();
        }
        else {
            g.lineWidth = Math.max(1.6, r * 0.3);
            g.strokeStyle = rgba(c, a * (still() ? 0.9 : 0.8 + 0.18 * Math.sin((now / 2400) * 6.283)));
            g.beginPath();
            g.arc(x, y, r, 0, 6.283);
            g.stroke();
        }
    }
}
function edge(ox, oy, ux, uy, hw, hh, R) {
    let t = 1e9;
    if (Math.abs(ux) > 1e-9)
        t = Math.min(t, (Math.sign(ux) * hw - ox) / ux);
    if (Math.abs(uy) > 1e-9)
        t = Math.min(t, (Math.sign(uy) * hh - oy) / uy);
    const hx = ox + ux * t, hy = oy + uy * t, ix = hw - R, iy = hh - R;
    if (Math.abs(hx) > ix && Math.abs(hy) > iy) {
        const dx = ox - Math.sign(hx) * ix, dy = oy - Math.sign(hy) * iy, b = dx * ux + dy * uy, d = b * b - (dx * dx + dy * dy - R * R);
        if (d >= 0) {
            const t2 = -b + Math.sqrt(d);
            if (t2 > 0)
                t = Math.min(t, t2);
        }
    }
    return t;
}
/** Value noise. */
function vn(x, y) {
    const ix = Math.floor(x), iy = Math.floor(y), f = (v) => v * v * (3 - 2 * v), fx = f(x - ix), fy = f(y - iy);
    const h = (a, b) => { const s = Math.sin(a * 127.1 + b * 311.7) * 43758.5453; return s - Math.floor(s); };
    const a = h(ix, iy), b = h(ix + 1, iy), c = h(ix, iy + 1);
    return a + (b - a) * fx + (c - a) * fy + (a - b - c + h(ix + 1, iy + 1)) * fx * fy;
}
export class HySubsurface extends Base {
    static observedAttributes = ['on', 'kind', 'amount'];
    c;
    g;
    img;
    env = 0;
    stir = 0;
    ox = 0;
    last = 0;
    raf = 0;
    frames = 0;
    connectedCallback() { lift(this); if (!this.c) {
        tidy(this);
        this.c = ours(document.createElement('canvas'));
        this.g = this.c.getContext('2d');
        this.append(this.c);
        mended(this, () => this.c.parentNode === this, () => { this.append(this.c); this.setAttribute('aria-hidden', 'true'); this.wake(); });
    } this.setAttribute('aria-hidden', 'true'); this.wake(); }
    disconnectedCallback() { cancelAnimationFrame(this.raf); this.raf = 0; }
    attributeChangedCallback(n) { if (n === 'on' && this.hasAttribute('on'))
        this.stir = 1; if (this.isConnected)
        this.wake(); }
    wake() {
        if (!this.c)
            return;
        if (still()) {
            this.env = this.hasAttribute('on') ? 1 : 0;
            this.paint();
            return;
        }
        if (!this.raf && (this.hasAttribute('on') || this.env > 0)) {
            this.last = 0;
            this.raf = requestAnimationFrame((t) => this.frame(t));
        }
    }
    frame(t) {
        this.raf = 0;
        if (!this.last)
            this.last = t - 50;
        if (t - this.last >= 49) {
            const dt = Math.min(0.1, (t - this.last) / 1000), to = this.hasAttribute('on') ? 1 : 0;
            this.last = t;
            this.env += (to - this.env) * (1 - Math.exp(-dt / (to > this.env ? 0.045 : 0.11)));
            this.stir *= Math.exp(-dt / 0.14);
            this.ox += (20 + 110 * Number(this.getAttribute('amount') || 0.6)) * this.env * (1 + 4 * this.stir) * 0.0078 * dt;
            if (!to && this.env < 0.03) {
                this.env = 0;
                this.paint();
                return;
            }
            this.paint();
        }
        this.raf = requestAnimationFrame((x) => this.frame(x));
    }
    paint() {
        const c = this.c, w = Math.max(8, Math.round(this.offsetWidth / 8)), h = Math.max(8, Math.round(this.offsetHeight / 8));
        if (c.width !== w || c.height !== h || !this.img) {
            c.width = w;
            c.height = h;
            this.img = this.g.createImageData(w, h);
        }
        this.frames++;
        const kind = this.getAttribute('kind') === 'cloud', light = ground(this) === 'light';
        const col = ink(this, light ? (kind ? '--hy-cloud-ink' : '--hy-local-ink') : kind ? '--color-provenance-cloud' : '--color-provenance-native');
        const d = this.img.data, amt = Number(this.getAttribute('amount') || 0.6), peak = this.env * (0.1 + 0.16 * amt), fe = Math.max(4, Math.min(w, h) * 0.22), { ox } = this;
        // The movement keeps its shape on a big surface: the noise is measured against the surface, not the pixel.
        const z = Math.min(1, 46 / Math.max(w, h));
        for (let row = 0, i = 0; row < h; row++)
            for (let colm = 0; colm < w; colm++, i += 4) {
                const x = colm * z, y = row * z, wx = vn(x * 0.045 + 3.1, y * 0.045 + ox * 0.2 + 1.7) - 0.5, wy = vn(x * 0.045 + 9.2 - ox * 0.4, y * 0.045 + 5.3) - 0.5;
                let b = clamp((vn(x * 0.062 - ox + wx * 1.7, y * 0.062 + ox * 0.25 + wy * 1.7) * 0.72 + vn(x * 0.136 - ox * 1.5 + 4.2, y * 0.136 + 7.7 + wy) * 0.28 - 0.33) / 0.46, 0, 1);
                b *= b * (3 - 2 * b) * ease(clamp((Math.min(colm, w - 1 - colm, row, h - 1 - row) + 1) / fe, 0, 1));
                d[i] = col[0];
                d[i + 1] = col[1];
                d[i + 2] = col[2];
                d[i + 3] = 255 * b * peak;
            }
        this.g.putImageData(this.img, 0, 0);
    }
}
reflect(HyMitosis, ['label']);
reflect(HySubsurface, ['kind', 'amount'], ['on']);
define('hy-mitosis', HyMitosis);
define('hy-subsurface', HySubsurface);
