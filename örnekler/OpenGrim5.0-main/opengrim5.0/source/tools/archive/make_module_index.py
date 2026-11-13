import csv
import os

root = r'C:\Users\dogst\AppData\Local\Temp\opencode\grim_clean\build\source'
manifest = os.path.join(root, 'kuzi_logic', 'native_modules', 'MANIFEST.csv')
style_root = os.path.join(root, 'kuzi_style', 'src', 'main', 'java')
all_root = os.path.join(root, 'kuzi_logic', 'all_modules')
rows = list(csv.DictReader(open(manifest, encoding='utf-8-sig')))

mods = {}
for r in rows:
    key = r['module']
    if key not in mods:
        mods[key] = {
            'category': r['category'],
            'file': r['file'],
            'methods': 0,
            'lift': 0,
            'trace': 0,
            'unresolved': 0,
            'settings': 0,
        }
    mods[key]['methods'] += 1
    decision = r['decision'].lower()
    if decision == 'unresolved':
        decision = 'unresolved'
    mods[key][decision] += 1

# Map module display name to kuzi_style source by scanning package/class names.
style_files = {}
for dirpath, _, filenames in os.walk(os.path.join(style_root, 'grim', 'modules')):
    for filename in filenames:
        if filename.endswith('.java'):
            path = os.path.join(dirpath, filename)
            text = open(path, encoding='utf-8', errors='replace').read()
            import re
            match = re.search(r'super\("([^"]+)"', text)
            if match:
                style_files[match.group(1)] = path

lines = [
    '# Native module rewrite index',
    '',
    'Every module below belongs in `all_modules/grim/modules/<category>/<Class>.java`.',
    'The `kuzi_style` file is the settings/lifecycle source of truth; the native',
    'evidence file contains the recovered native method surface, JNI operations,',
    'and runtime status. Implement the behavior in clean Java, not by copying the',
    'evidence comments.',
    '',
    '| Category | Module | Class file | Native methods | Settings file | Evidence file |',
    '|---|---|---|---:|---|---|',
]

# Map categories to lower-case package names.
package = {
    'CLIENT': 'client',
    'COMBAT': 'combat',
    'MOVEMENT': 'movement',
    'PLAYER': 'player',
    'VISUALS': 'visuals',
}

for name, data in sorted(mods.items(), key=lambda kv: (kv[1]['category'], kv[0])):
    cat = data['category'].lower()
    pkg = package.get(data['category'], cat)
    class_name = os.path.basename(data['file']).replace('.java', '')
    target = f'all_modules/grim/modules/{pkg}/{class_name}.java'
    style = style_files.get(name)
    style_rel = os.path.relpath(style, root) if style else 'MISSING'
    evidence = data['file']
    lines.append(f"| {data['category']} | {name} | `{target}` | {data['methods']} | `{style_rel}` | `{evidence}` |")

lines += [
    '',
    f'Total: **{len(mods)} modules**.',
    '',
    '## Method mix',
    '',
    '| Category | Modules | Methods | LIFT | TRACE | UNRESOLVED |',
    '|---|---:|---:|---:|---:|---:|',
]
for cat in ['CLIENT', 'COMBAT', 'MOVEMENT', 'PLAYER', 'VISUALS']:
    selected = [m for m in mods.values() if m['category'] == cat]
    lines.append(
        f"| {cat} | {len(selected)} | {sum(m['methods'] for m in selected)} | "
        f"{sum(m['lift'] for m in selected)} | {sum(m['trace'] for m in selected)} | "
        f"{sum(m['unresolved'] for m in selected)} |"
    )
lines.append('')

open(os.path.join(all_root, 'NATIVE_MODULE_INDEX.md'), 'w', encoding='utf-8').write('\n'.join(lines))
print('wrote', len(mods), 'modules')
