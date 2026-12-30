/** What the kit left out of its knobs, faders and sliders: the keyboard, and words for a screen reader. The look is untouched. */
export interface Slide { label: string; min: number; max: number; get(): number; set(v: number): void; done(): void; vertical?: boolean; text?(v: number): string }

/** Makes `el` a slider. Arrows move a hundredth, Page Up and Down a tenth, Home and End go to the ends. Call what it returns after every move. */
export function slide(el: HTMLElement, host: HTMLElement, s: Slide): () => void {
  const say = () => {
    const v = Math.round(s.get());
    el.setAttribute('aria-valuenow', String(v));
    if (s.text) el.setAttribute('aria-valuetext', s.text(v));
    el.setAttribute('aria-label', host.getAttribute('label') ?? host.getAttribute('aria-label') ?? s.label);
  };
  el.setAttribute('role', 'slider');
  el.setAttribute('aria-valuemin', String(s.min)); el.setAttribute('aria-valuemax', String(s.max));
  if (s.vertical) el.setAttribute('aria-orientation', 'vertical');
  el.tabIndex = 0;
  el.addEventListener('keydown', (e) => {
    const one = (s.max - s.min) / 100, by = { ArrowUp: one, ArrowRight: one, ArrowDown: -one, ArrowLeft: -one, PageUp: one * 10, PageDown: -one * 10 }[e.key];
    const to = by !== undefined ? s.get() + by : e.key === 'Home' ? s.min : e.key === 'End' ? s.max : undefined;
    if (to === undefined || e.ctrlKey || e.metaKey || e.altKey) return;
    e.preventDefault();
    s.set(Math.max(s.min, Math.min(s.max, to)));
    s.done();
  });
  say();
  return say;
}
