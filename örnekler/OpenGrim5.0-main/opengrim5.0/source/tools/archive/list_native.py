import csv
from collections import defaultdict

p = r'C:\Users\dogst\AppData\Local\Temp\opencode\grim_clean\build\source\kuzi_logic\native_modules\MANIFEST.csv'
rows = list(csv.DictReader(open(p, encoding='utf-8-sig')))
mods = {}
for r in rows:
    key = r['module']
    if key not in mods:
        mods[key] = {'cat': r['category'], 'file': r['file'], 'methods': 0, 'lift': 0, 'trace': 0, 'unres': 0}
    mods[key]['methods'] += 1
    decision = r['decision'].lower()
    if decision == 'unresolved':
        decision = 'unres'
    mods[key][decision] += 1

for name, d in sorted(mods.items(), key=lambda kv: (kv[1]['cat'], kv[0])):
    print(f"{d['cat']:9} {name:28} m={d['methods']:3} L={d['lift']:3} T={d['trace']:3} U={d['unres']:2} {d['file']}")
print('TOTAL', len(mods))
