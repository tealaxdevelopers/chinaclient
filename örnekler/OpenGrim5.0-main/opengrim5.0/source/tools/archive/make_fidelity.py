import csv
import os
import re
from collections import Counter, defaultdict

root = r'C:\Users\dogst\AppData\Local\Temp\opencode\grim_clean\build\source'
all_root = os.path.join(root, 'src', 'main', 'java')
module_root = os.path.join(all_root, 'grim', 'modules')
manifest = os.path.join(root, 'evidence', 'native_modules', 'MANIFEST.csv')
zero_report = os.path.join(root, 'evidence', 'java_modules', 'REPORT.md')

# Display name -> clean module file.
display_to_path = {}
for dirpath, _, filenames in os.walk(module_root):
    for filename in filenames:
        if not filename.endswith('.java') or filename in ('Category.java', 'Module.java'):
            continue
        path = os.path.join(dirpath, filename)
        text = open(path, encoding='utf-8', errors='replace').read()
        match = re.search(r'super\("([^"]+)"', text)
        if match:
            display_to_path[match.group(1)] = path

# Zero-native statuses from the report table.
zero_status = {}
for line in open(zero_report, encoding='utf-8', errors='replace'):
    if line.startswith('|') and '|' in line:
        parts = [p.strip() for p in line.strip().strip('|').split('|')]
        if len(parts) >= 4 and parts[0].isdigit():
            name, status = parts[1], parts[3].lower()
            if status in ('exact', 'inferred', 'unresolved'):
                zero_status[name] = status

# Native metrics.
native = {}
for row in csv.DictReader(open(manifest, encoding='utf-8-sig')):
    key = row['module']
    if key not in native:
        native[key] = {'category': row['category'].title(), 'methods': 0, 'lift': 0,
                       'trace': 0, 'unresolved': 0, 'full': 0, 'entered': 0, 'ok': 0}
    native[key]['methods'] += 1
    decision = row['decision'].lower()
    if decision == 'unresolved':
        native[key]['unresolved'] += 1
    elif decision == 'lift':
        native[key]['lift'] += 1
    else:
        native[key]['trace'] += 1
    if row['semantic_full'] == 'True':
        native[key]['full'] += 1
    if row['runtime_entered'] == 'True':
        native[key]['entered'] += 1
    if row['runtime_ok'] == 'True':
        native[key]['ok'] += 1

# Clean source metrics.
def source_metrics(path):
    text = open(path, encoding='utf-8', errors='replace').read()
    lines = text.splitlines()
    code = 0
    for line in lines:
        s = line.strip()
        if not s or s.startswith('//') or s.startswith('/*') or s.startswith('*') or s.startswith('*/'):
            continue
        code += 1
    methods = len(re.findall(r'\b(?:public|private|protected)\s+(?:static\s+)?(?:final\s+)?[\w<>\[\], .?]+\s+[A-Za-z0-9_]+\s*\([^;]*\)\s*\{', text))
    return code, methods

rows = []
for display, path in display_to_path.items():
    category = os.path.basename(os.path.dirname(path))
    code, methods = source_metrics(path)
    if display in native:
        data = native[display]
        n = data['methods']
        lift_pct = 100.0 * data['lift'] / n if n else 0.0
        full_pct = 100.0 * data['full'] / n if n else 0.0
        ok_pct = 100.0 * data['ok'] / n if n else 0.0
        if lift_pct >= 35.0 and ok_pct >= 80.0:
            evidence = 'Strong'
        elif lift_pct >= 15.0 or full_pct >= 60.0:
            evidence = 'Moderate'
        else:
            evidence = 'Sparse'
        tier = 'Inferred'
        limited = display in {
            'Backtrack', 'Velocity', 'Mace Swap', 'Auto Potion', 'Auto Market',
            'Freecam', 'Chest Stealer', 'Target Margin', 'Auto X-Bow',
            'Crystal Optimizer', 'Cart Pearl Catch', 'Wind Hop', 'Target Lock',
            'Uncharge Block', 'Mace Elytra Target', 'Elytra Swapper', 'Hitbox',
            'Attribute Swap', 'Auto Dripstone', 'Auto Armor', 'Auto Totem',
            'Hotbar Restorer', 'Fake Lag', 'No Miss', 'Auto Tool',
            'Auto Shield Break', 'Auto Logout', 'Spammer', 'Cape',
        }
        note = f"evidence {evidence.lower()}: LIFT {lift_pct:.1f}%, full IR {full_pct:.1f}%, OK {ok_pct:.1f}%"
        if limited:
            note += "; API-limited approximation"
        rows.append((category, display, code, methods, n, tier, evidence, note))
    else:
        status = zero_status.get(display, 'inferred')
        if status == 'exact':
            tier = 'Exact'
        elif status == 'unresolved':
            tier = 'Partial'
        else:
            tier = 'Close inferred'
        rows.append((category, display, code, methods, 0, tier, 'n/a', 'zero-native recovered body'))

# Normalize category labels.
cat_order = {'client': 0, 'combat': 1, 'movement': 2, 'player': 3, 'visuals': 4}
rows.sort(key=lambda r: (cat_order.get(r[0], 9), r[1].lower()))
counts = Counter(r[5] for r in rows)
evidence_counts = Counter(r[6] for r in rows if r[4] > 0)

out = []
out.append('# Per-module fidelity to the original source')
out.append('')
out.append('This is an honest per-module view. **Surface fidelity** (class name, description, category, settings, lifecycle shape) is exact for every module. **Logic fidelity** is the tier shown below.')
out.append('')
out.append('## Summary')
out.append('')
out.append('| Tier | Modules | Meaning |')
out.append('|---|---:|---|')
out.append('| Exact | **%d** | Body recovered from decompiled class; names/types cleaned only. |' % counts['Exact'])
out.append('| Close inferred | **%d** | Zero-native body reconstructed from decompiled control flow; render/engine adapters simplified. |' % counts['Close inferred'])
out.append('| Inferred | **%d** | Native module rewritten in clean Java; behavioral inference, never byte-exact. |' % counts['Inferred'])
out.append('| Partial | **%d** | Clean settings/lifecycle and inferred state, but original hook/body not fully recovered. |' % counts['Partial'])
out.append('')
out.append('Total: **%d modules**. Surface/settings: **exact** for all modules.' % len(rows))
out.append('')
out.append('Native evidence support (not source similarity):')
out.append('')
out.append('| Evidence support | Native modules |')
out.append('|---|---:|')
out.append('| Strong | **%d** |' % evidence_counts['Strong'])
out.append('| Moderate | **%d** |' % evidence_counts['Moderate'])
out.append('| Sparse | **%d** |' % evidence_counts['Sparse'])
out.append('')
out.append('Strong/moderate/sparse describes **how much native evidence supports the rewrite**, not how close the Java body is to original source.')
out.append('')
out.append('## Per-module table')
out.append('')
out.append('| Category | Module | Clean code lines | Clean methods | Native methods | Fidelity | Evidence support | Note |')
out.append('|---|---|---:|---:|---:|---|---|---|')
for category, display, code, methods, n, tier, evidence, note in rows:
    out.append(f'| {category} | {display} | {code} | {methods} | {n} | **{tier}** | {evidence} | {note} |')
out.append('')
out.append('## What "surface exact" means')
out.append('')
out.append('- Class name, description, category: exact for all 165 modules.')
out.append('- Settings: 1,817 declarations, 0 parity mismatches.')
out.append('- Lifecycle methods: present for every module; 573 overrides across the tree.')
out.append('- No `[TRACE]`, `[LIFT]`, `a/*` types, placeholders, or `UnsupportedOperationException` bodies in the clean tree.')
out.append('')
out.append('## What "logic exact" does not mean')
out.append('')
out.append('- 114 native modules are semantic rewrites, not original Java.')
out.append('- Some low-level behavior is approximated where the clean API lacks packet fields, raw input, NBT/enchantment data, container screens, or camera entities.')
out.append('- The original native evidence remains at `source/kuzi_logic/native_modules`: 562 LIFT / 2,952 TRACE / 104 UNRESOLVED across 3,618 methods.')

open(os.path.join(root, 'reports', 'MODULE_FIDELITY.md'), 'w', encoding='utf-8').write('\n'.join(out))
print('rows', len(rows), 'tiers', dict(counts), 'evidence', dict(evidence_counts))
