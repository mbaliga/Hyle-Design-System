// Reads tokens/*.json with nothing installed: used by the checks, the theme stylesheet and the page build.
import { readFileSync, readdirSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

export const root = join(dirname(fileURLToPath(import.meta.url)), '..', '..');

/** { 'a.b.c': { value, type, raw } }, references followed. */
export function readTokens() {
  const raw = {};
  const walk = (node, path) => {
    if (!node || typeof node !== 'object') return;
    if ('$value' in node) { raw[path.join('.')] = node; return; }
    for (const [k, v] of Object.entries(node)) if (!k.startsWith('$')) walk(v, [...path, k]);
  };
  for (const f of readdirSync(join(root, 'tokens')).filter((n) => n.endsWith('.json')).sort()) {
    walk(JSON.parse(readFileSync(join(root, 'tokens', f), 'utf8')), []);
  }
  const follow = (v, seen = []) => {
    const m = typeof v === 'string' && /^\{(.+)\}$/.exec(v);
    if (!m) return v;
    if (!raw[m[1]] || seen.includes(m[1])) throw new Error(`token reference ${v} goes nowhere`);
    return follow(raw[m[1]].$value, [...seen, m[1]]);
  };
  return Object.fromEntries(Object.entries(raw).map(([k, t]) => [k, { value: follow(t.$value), type: t.$type, raw: t.$value }]));
}

const unit = (t) => (t.type === 'dimension' ? `${t.value}px` : t.type === 'duration' ? `${t.value}ms` : t.value);
const kebab = (path) => path.replace(/([a-z0-9])([A-Z])/g, '$1-$2').replace(/\./g, '-').toLowerCase();

/** The same custom properties Style Dictionary writes to build/web/tokens.css. */
export function rootCss(tokens = readTokens(), pick = () => true) {
  return Object.entries(tokens).filter(([k]) => !k.startsWith('theme.') && pick(k)).map(([k, t]) => `  --${kebab(k)}: ${unit(t)};`).join('\n');
}

/** Roles, dark and light: --hy-ground, --hy-accent and the rest. `data-theme` wins, the system setting is next. */
export function themeCss(tokens = readTokens()) {
  const block = (name) => Object.entries(tokens).filter(([k]) => k.startsWith(`theme.${name}.`)).map(([k, t]) => `--hy-${k.split('.')[2]}: ${t.value};`).join(' ');
  return [
    '/* Generated from tokens/theme.json. Do not edit by hand. */',
    `:root, [data-theme="dark"] { color-scheme: dark; ${block('dark')} }`,
    `@media (prefers-color-scheme: light) { :root:not([data-theme]) { color-scheme: light; ${block('light')} } }`,
    `[data-theme="light"] { color-scheme: light; ${block('light')} }`,
    '',
  ].join('\n');
}
