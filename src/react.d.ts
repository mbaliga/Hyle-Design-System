// Types for Hyle's elements in React 19: `import type {} from 'hyle-design-system/react'` once, anywhere in the app.
import type { DetailedHTMLProps, HTMLAttributes } from 'react';
import type { HyCapsule, HyCells, HyLight, HyMitosis, HySelect, HySubsurface, HySwitch, HyTheme } from './hyle/index.js';

type On<K extends string, D> = { [E in `on${K}`]?: (event: CustomEvent<D>) => void };
type Hy<T, P = unknown> = DetailedHTMLProps<HTMLAttributes<T>, T> & P;
interface Field { name?: string; required?: boolean; disabled?: boolean; label?: string; hint?: string }

declare module 'react' {
  namespace JSX {
    interface IntrinsicElements {
      'hy-cells': Hy<HyCells, Field & { choice?: 'one' | 'any'; value?: string | number | readonly (string | number)[] | null; values?: string[]; shape?: 'square' | 'capsule'; size?: 'large'; fill?: boolean; mute?: boolean; organism?: string }
        & On<'hy-change', { value: string; label: string; on: boolean }> & On<'hy-pick', { value: string; label: string }>>;
      'hy-capsule': Hy<HyCapsule, { hint?: string; needed?: string; check?: (value: string) => string | null }>;
      'hy-select': Hy<HySelect, Field & { value?: string | number | null; options?: string; placeholder?: string } & On<'hy-change', { value: string; label: string }>>;
      'hy-switch': Hy<HySwitch, Field & { on?: boolean; loss?: boolean; value?: string } & On<'hy-change', { on: boolean; value: string; label: string }>>;
      'hy-light': Hy<HyLight, { kind?: 'local' | 'cloud' | 'open' | 'dead'; label?: string; live?: boolean }>;
      'hy-mitosis': Hy<HyMitosis, { label?: string } & On<'hy-retry', { id: string }> & On<'hy-whole', null>>;
      'hy-subsurface': Hy<HySubsurface, { on?: boolean; kind?: 'local' | 'cloud'; amount?: number | string }>;
      'hy-theme': Hy<HyTheme>;
    }
  }
}
