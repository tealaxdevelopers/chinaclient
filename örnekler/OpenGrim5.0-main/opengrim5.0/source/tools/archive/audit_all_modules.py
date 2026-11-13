import os
import re
from collections import Counter

root = r'C:\Users\dogst\AppData\Local\Temp\opencode\grim_clean\build\source'
all_root = os.path.join(root, 'src', 'main', 'java')
module_root = os.path.join(all_root, 'grim', 'modules')

forbidden = ['[TRACE]', '[LIFT]', '[UNRESOLVED]', 'UnsupportedOperationException',
             'PLACEHOLDER', 'NativeSupport.raw', 'TODO', 'FIXME']
settings_re = re.compile(r'new\s+([A-Za-z0-9_]+Setting)\s*\(')
override_re = re.compile(r'@Override\s+public\s+void\s+([A-Za-z0-9_]+)\s*\([^)]*\)\s*\{')
field_re = re.compile(r'private\s+final\s+[A-Za-z0-9_<>.]+\s+([A-Za-z0-9_]+)\s*=\s*new\s+[A-Za-z0-9_]+Setting')

files = []
for dirpath, _, filenames in os.walk(module_root):
    for filename in filenames:
        if filename.endswith('.java'):
            files.append(os.path.join(dirpath, filename))
files.sort()

# Native module names from the evidence manifest, mapped to their clean files.
display_to_path = {}
for path in files:
    text = open(path, encoding='utf-8', errors='replace').read()
    match = re.search(r'super\("([^"]+)"', text)
    if match:
        display_to_path[match.group(1)] = path
native_names = set()
manifest = os.path.join(root, 'evidence', 'native_modules', 'MANIFEST.csv')
if os.path.exists(manifest):
    import csv
    for row in csv.DictReader(open(manifest, encoding='utf-8-sig')):
        native_names.add(row['module'])
expected = set(os.path.normpath(display_to_path[name]) for name in native_names if name in display_to_path)
actual = set(os.path.normpath(path) for path in files)
missing = sorted(path for name, path in display_to_path.items()
                 if name in native_names and os.path.normpath(path) not in actual)
missing = sorted(expected - actual)
extra_native = sorted(path for path in actual - expected
                      if os.path.basename(path) not in ('Category.java', 'Module.java'))

issues = []
rows = []
for path in files:
    rel = os.path.relpath(path, all_root)
    text = open(path, encoding='utf-8', errors='replace').read()
    category = os.path.basename(os.path.dirname(path))
    class_name = os.path.basename(path)[:-5]
    if class_name in ('Category', 'Module'):
        continue
    bad = [item for item in forbidden if item in text]
    if bad:
        issues.append((rel, 'forbidden: ' + ', '.join(bad)))
    settings = len(settings_re.findall(text))
    fields = sorted(set(field_re.findall(text)))
    overrides = override_re.findall(text)
    # Find the body of each override and require at least one statement beyond super.
    bodies = {}
    for match in override_re.finditer(text):
        name = match.group(1)
        start = match.end()
        depth = 1
        index = start
        while index < len(text) and depth:
            if text[index] == '{':
                depth += 1
            elif text[index] == '}':
                depth -= 1
            index += 1
        body = text[start:index - 1]
        body = re.sub(r'//.*', '', body)
        body = re.sub(r'/\*.*?\*/', '', body, flags=re.S)
        body = body.replace('super.' + name + '();', '').strip()
        bodies[name] = len(re.sub(r'\s+', '', body)) > 10
    has_logic = any(bodies.get(name) for name in ('onTick', 'onPacket', 'onChat', 'onRender',
                                                  'onEntitySpawn', 'onEntityRemove', 'onEntityDeath',
                                                  'onPlayerJoin', 'onPlayerLeave', 'onSound',
                                                  'onBlockUpdate', 'onEnable', 'onDisable'))
    if not has_logic:
        public_re = re.compile(r'public\s+(?!final\s+class|class|record|enum|interface)([\w<>\[\], .?]+)\s+([A-Za-z0-9_]+)\s*\([^)]*\)\s*\{')
        for match in public_re.finditer(text):
            name = match.group(2)
            if name == class_name:
                continue
            start = match.end()
            depth = 1
            index = start
            while index < len(text) and depth:
                if text[index] == '{':
                    depth += 1
                elif text[index] == '}':
                    depth -= 1
                index += 1
            body = re.sub(r'//.*', '', text[start:index - 1])
            body = re.sub(r'/\*.*?\*/', '', body, flags=re.S)
            if len(re.sub(r'\s+', '', body)) > 10:
                has_logic = True
                break
    if not has_logic:
        issues.append((rel, 'no non-trivial lifecycle body'))
    if settings == 0 and not has_logic and class_name not in ('Category', 'Module'):
        issues.append((rel, 'no settings and no lifecycle logic'))
    rows.append((category, class_name, settings, len(overrides), ','.join(sorted(set(overrides))), has_logic))

with open(os.path.join(root, 'reports', 'AUDIT.md'), 'w', encoding='utf-8') as out:
    out.write('# All-module audit\n\n')
    out.write(f'- Module files: **{len(rows)}**\n')
    out.write(f'- Expected native targets: **{len(expected)}**\n')
    out.write(f'- Missing native targets: **{len(missing)}**\n')
    out.write(f'- Settings declarations: **{sum(r[2] for r in rows)}**\n')
    out.write(f'- Issues: **{len(issues)}**\n\n')
    if missing:
        out.write('## Missing native targets\n\n')
        for path in missing:
            out.write(f'- `{os.path.relpath(path, all_root)}`\n')
        out.write('\n')
    out.write('## Categories\n\n')
    counts = Counter(r[0] for r in rows)
    for category, count in sorted(counts.items()):
        out.write(f'- {category}: {count}\n')
    out.write('\n## Issues\n\n')
    if issues:
        for rel, issue in issues:
            out.write(f'- `{rel}`: {issue}\n')
    else:
        out.write('None.\n')
    out.write('\n## Modules\n\n')
    out.write('| Category | Class | Settings | Overrides | Lifecycle methods | Logic |\n')
    out.write('|---|---|---:|---:|---|---|\n')
    for category, class_name, settings, overrides, methods, has_logic in rows:
        out.write(f'| {category} | {class_name} | {settings} | {overrides} | {methods} | {has_logic} |\n')

print(f'modules={len(rows)} issues={len(issues)}')
for rel, issue in issues[:80]:
    print(rel, '->', issue)
