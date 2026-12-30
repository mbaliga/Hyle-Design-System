// Turns src/hyle/*.ts into one plain script, with nothing installed: Node strips the types, and the
// modules are small enough that each becomes a function that hands back its exports.
import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import { stripTypeScriptTypes } from 'node:module';
import { root } from './tokens.mjs';

const ORDER = ['gene', 'membrane', 'acts', 'colour', 'theming', 'voice-pack', 'voice', 'style', 'light', 'control', 'cells', 'capsule', 'theme', 'loaders'];
const id = (f) => `_${f.replace(/-/g, '_')}`;

export function bundle() {
  const all = [];
  const parts = ORDER.map((f) => {
    let js = stripTypeScriptTypes(readFileSync(join(root, 'src/hyle', `${f}.ts`), 'utf8'), { mode: 'strip' });
    js = js.replace(/^import\s*\{([^}]*)\}\s*from\s*'\.\/([\w-]+)\.js';/gm, (_, names, from) => `const {${names}} = ${id(from)};`);
    const names = [];
    js = js.replace(/^export\s+(async\s+function|function|class|const|let)\s+(\w+)/gm, (_, k, n) => { names.push(n); return `${k} ${n}`; });
    if (/^\s*(import|export)\s/m.test(js.replace(/`[\s\S]*?`/g, ''))) throw new Error(`${f}.ts uses an import or export form the page build does not know`);
    all.push(...names.map((n) => `${n}: ${id(f)}.${n}`));
    return `const ${id(f)} = (() => {\n${js.trim()}\nreturn { ${names.join(', ')} };\n})();`;
  });
  return `const Hyle = (() => {\n${parts.join('\n')}\nreturn { ${all.join(', ')} };\n})();\n`.replace(/[ \t]+$/gm, '').replace(/\n{2,}/g, '\n');
}
