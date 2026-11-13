import csv
import os

root = r'C:\Users\dogst\AppData\Local\Temp\opencode\grim_clean\build\source'
manifest = os.path.join(root, 'kuzi_logic', 'native_modules', 'MANIFEST.csv')
rows = list(csv.DictReader(open(manifest, encoding='utf-8-sig')))

mods = {}
for r in rows:
    mods.setdefault(r['module'], {'category': r['category'], 'file': r['file']})

by_cat = {}
for name, data in mods.items():
    by_cat.setdefault(data['category'], []).append((name, data['file']))

for cat in by_cat:
    by_cat[cat].sort()

package = {
    'CLIENT': 'client',
    'COMBAT': 'combat',
    'MOVEMENT': 'movement',
    'PLAYER': 'player',
    'VISUALS': 'visuals',
}

batches = []
# Client + the single visual module.
batches.append(('client', by_cat['CLIENT'] + by_cat['VISUALS']))
# Movement: two batches.
movement = by_cat['MOVEMENT']
batches.append(('movement_a', movement[:10]))
batches.append(('movement_b', movement[10:]))
# Player: two batches.
player = by_cat['PLAYER']
batches.append(('player_a', player[:13]))
batches.append(('player_b', player[13:]))
# Combat: six batches.
combat = by_cat['COMBAT']
sizes = [11, 11, 10, 10, 10, 10]
start = 0
for index, size in enumerate(sizes, 1):
    batches.append((f'combat_{chr(64 + index)}', combat[start:start + size]))
    start += size

lines = ['# Native rewrite batches', '']
for batch, items in batches:
    lines.append(f'## {batch} ({len(items)} modules)')
    lines.append('')
    for name, path in items:
        cat = mods[name]['category']
        pkg = package[cat]
        class_name = os.path.basename(path)
        lines.append(f'- `{name}` -> `all_modules/grim/modules/{pkg}/{class_name}`')
    lines.append('')

open(os.path.join(root, 'kuzi_logic', 'all_modules', 'BATCHES.md'), 'w', encoding='utf-8').write('\n'.join(lines))
print('batches:', [(b, len(i)) for b, i in batches])
print('total', sum(len(i) for _, i in batches))
