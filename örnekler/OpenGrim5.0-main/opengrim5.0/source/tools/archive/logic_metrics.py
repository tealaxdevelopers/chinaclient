import os
import re
from collections import Counter

root = r'C:\Users\dogst\AppData\Local\Temp\opencode\grim_clean\build\source'
all_root = os.path.join(root, 'src', 'main', 'java', 'grim', 'modules')
native_manifest = os.path.join(root, 'evidence', 'native_modules', 'MANIFEST.csv')
native_modules = set()
for line in open(native_manifest, encoding='utf-8-sig'):
    if line.strip() and not line.startswith('module,'):
        native_modules.add(line.split(',')[0].strip())

method_re = re.compile(r'\b(?:public|private|protected)\s+(?:static\s+)?(?:final\s+)?[\w<>\[\], .?]+\s+([A-Za-z0-9_]+)\s*\([^;]*\)\s*\{')
lines_total = 0
lines_code = 0
methods = 0
lifecycle = 0
files = 0
by_kind = {'native': {'files': 0, 'lines': 0, 'code': 0, 'methods': 0},
           'zero': {'files': 0, 'lines': 0, 'code': 0, 'methods': 0}}
lifecycle_counts = Counter()
module_names = set()

for dirpath, _, filenames in os.walk(all_root):
    for filename in filenames:
        if not filename.endswith('.java') or filename in ('Category.java', 'Module.java'):
            continue
        path = os.path.join(dirpath, filename)
        text = open(path, encoding='utf-8', errors='replace').read()
        name = filename[:-5]
        module_names.add(name)
        # display name from super(...)
        m = re.search(r'super\("([^"]+)"', text)
        display = m.group(1) if m else name
        kind = 'native' if display in native_modules else 'zero'
        files += 1
        ls = text.splitlines()
        total = len(ls)
        code = 0
        for line in ls:
            s = line.strip()
            if not s or s.startswith('//') or s.startswith('/*') or s.startswith('*') or s.startswith('*/'):
                continue
            code += 1
        ms = method_re.findall(text)
        lines_total += total
        lines_code += code
        methods += len(ms)
        by_kind[kind]['files'] += 1
        by_kind[kind]['lines'] += total
        by_kind[kind]['code'] += code
        by_kind[kind]['methods'] += len(ms)
        for hook in ('onEnable', 'onDisable', 'onWorldLeave', 'onTick', 'onRender', 'onPacket', 'onChat', 'onSound', 'onEntitySpawn', 'onEntityRemove', 'onEntityDeath', 'onPlayerJoin', 'onPlayerLeave', 'onBlockUpdate', 'onAttack', 'onUseItem', 'onBlockBreak', 'onBlockPlace', 'onKey', 'onMouse', 'onRender2D', 'onHudRender'):
            if re.search(r'@Override\s+public\s+void\s+' + hook + r'\s*\(', text):
                lifecycle_counts[hook] += 1
                lifecycle += 1

print('module_files', files)
print('lines_total', lines_total)
print('lines_code', lines_code)
print('method_decls', methods)
print('lifecycle_overrides', lifecycle)
print('by_kind', by_kind)
print('lifecycle_counts', dict(lifecycle_counts))
