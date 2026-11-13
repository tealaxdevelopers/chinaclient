import os
import re

root = r'C:\Users\dogst\AppData\Local\Temp\opencode\grim_clean\build\source'
all_root = os.path.join(root, 'kuzi_logic', 'all_modules')
module_root = os.path.join(all_root, 'grim', 'modules')
style_root = os.path.join(root, 'kuzi_style', 'src', 'main', 'java', 'grim', 'modules')

setting_re = re.compile(
    r'private\s+final\s+([A-Za-z0-9_]+Setting)\s+([A-Za-z0-9_]+)\s*=\s*new\s+\1\s*\((.*?)\);',
    re.S,
)


def settings(path):
    text = open(path, encoding='utf-8', errors='replace').read()
    found = []
    for match in setting_re.finditer(text):
        type_name, field_name, args = match.groups()
        args = re.sub(r'\s+', ' ', args.replace('this.', '')).strip()
        args = re.sub(r'(?<![\w.])-?\d+\.\d+(?:[eE][+-]?\d+)?', lambda m: repr(float(m.group())), args)
        found.append((type_name, field_name, args))
    return found


issues = []
rows = []
for dirpath, _, filenames in os.walk(module_root):
    for filename in filenames:
        if not filename.endswith('.java') or filename in ('Category.java', 'Module.java'):
            continue
        path = os.path.join(dirpath, filename)
        category = os.path.basename(dirpath)
        style = os.path.join(style_root, category, filename)
        if not os.path.exists(style):
            continue
        target = settings(path)
        expected = settings(style)
        target_keys = [(s[0], s[1]) for s in target]
        expected_keys = [(s[0], s[1]) for s in expected]
        if sorted(target_keys) != sorted(expected_keys):
            issues.append((os.path.relpath(path, all_root), len(target), len(expected),
                           [s[1] for s in target if (s[0], s[1]) not in expected_keys],
                           [s[1] for s in expected if (s[0], s[1]) not in target_keys]))
        rows.append((category, filename, len(target), len(expected)))

with open(os.path.join(all_root, 'SETTINGS_PARITY.md'), 'w', encoding='utf-8') as out:
    out.write('# Settings parity\n\n')
    out.write(f'- Modules compared: **{len(rows)}**\n')
    out.write(f'- Mismatches: **{len(issues)}**\n\n')
    if issues:
        out.write('| Module | Target | Style | Extra in target | Missing from target |\n')
        out.write('|---|---:|---:|---|---|\n')
        for rel, target_count, expected_count, extra, missing in issues:
            out.write(f'| `{rel}` | {target_count} | {expected_count} | {', '.join(extra)} | {', '.join(missing)} |\n')
    else:
        out.write('Every target module matches the clean style settings declarations exactly.\n')

print(f'compared={len(rows)} mismatches={len(issues)}')
for item in issues[:30]:
    print(item)
