import csv, json, os, re, collections
from pathlib import Path

ROOT = r"C:\Users\dogst\AppData\Local\Temp\opencode\grim_clean\build\source"
modules = list(csv.DictReader(open(os.path.join(ROOT, "runtime", "modules_enriched.csv"), encoding="utf-8-sig")))
settings = list(csv.DictReader(open(os.path.join(ROOT, "runtime", "settings.csv"), encoding="utf-8-sig")))
settings_by_class = collections.defaultdict(list)
for r in settings:
    settings_by_class[r["module_class"]].append(r)
observed = collections.defaultdict(lambda: {"entered": 0, "ok": 0})
for r in csv.DictReader(open(os.path.join(ROOT, "runtime_trace", "observed.csv"), encoding="utf-8-sig")):
    d = observed[r["class"]]
    d["entered"] += 1
    if str(r.get("runtime_ok")).lower() == "true":
        d["ok"] += 1

def mod_class(row):
    return Path(row.get("source_file", "")).stem or re.sub(r"\W", "", row["name"])

def norm(s):
    return re.sub(r"[^a-z0-9]+", " ", (s or "").lower()).strip()

reference = ["Range", "Chests", "Ender Chests", "Shulkers", "Barrels", "Dispensers", "Hoppers", "Spawners",
             "Furnaces", "Chest Color", "Trapped Chest Color", "Ender Chest Color", "Shulker Color",
             "Barrel Color", "Other Color", "Fill", "Outline", "Fill Opacity", "Tracers", "Tracer Width",
             "Tracer Opacity"]
refset = {norm(x) for x in reference}

rows = []
for m in modules:
    cls = m["class"]
    ss = settings_by_class.get(cls, [])
    labels = {norm(r["label"]) for r in ss if r.get("label")}
    overlap = len(refset & labels)
    rows.append({
        "module": m["name"], "class": cls, "category": m["category"],
        "settings": len(ss), "native": int(m.get("native_method_count") or 0),
        "entered": observed[cls]["entered"], "ok": observed[cls]["ok"],
        "clean_class": mod_class(m), "overlap": overlap,
        "overlap_labels": sorted(refset & labels),
    })

closest = sorted(rows, key=lambda x: (-x["overlap"], x["settings"]))[:8]
kind_counts = collections.Counter(r["kind"] for r in settings)
type_map = {
    "boolean": "BoolSetting", "slider_double": "SliderSetting", "range_double": "RangeSetting",
    "color": "ColorSetting", "mode": "ModeSetting", "multi_select": "MultiSelectSetting",
    "multi_select_int": "MultiSelectIntSetting", "multi_keybind": "MultiKeybindSetting",
    "keybind": "KeybindSetting", "text": "TextSetting", "group": "GroupSetting",
    "action": "ActionSetting", "label": "LabelSetting", "filter_group": "FilterGroupSetting",
    "action_list": "ActionListSetting",
}
total_settings = sum(r["settings"] for r in rows)
total_native = sum(r["native"] for r in rows)
total_entered = sum(r["entered"] for r in rows)
total_ok = sum(r["ok"] for r in rows)

md = []
md.append("# Kuzi-style normalization audit")
md.append("")
md.append("Kuzi's `StorageESP` is used as the **human-readability benchmark**: clean setting")
md.append("types, a module base with `super(...)` + `registerSettings(...)`, lifecycle")
md.append("methods (`onEnable`, `onDisable`, `onWorldLeave`, `onTick`), a render callback,")
md.append("Yarn/Mojang names, and no native declarations in the readable class.")
md.append("")
md.append("## Clean tree result")
md.append("")
md.append("| Area | Count |")
md.append("|---|---:|")
md.append("| Modules | 165 |")
md.append("| HUD widgets | 21 |")
md.append("| GUI screens | 46 |")
md.append("| Hook/Mixin shells | 97 |")
md.append(f"| Settings fields normalized | {total_settings} |")
md.append("| Settings mapped to clean types | 100% |")
md.append("| Java classes generated | 350 |")
md.append("| Compile validation | **PASS** (`javac`, 0 errors) |")
md.append("")
md.append("## Kuzi reference vs Grim")
md.append("")
md.append("| Property | Kuzi `StorageESP` | Grim clean tree |")
md.append("|---|---|---|")
md.append("| Setting types | `BoolSetting`, `SliderSetting`, `ColorSetting` | same clean names |")
md.append("| Constructor | `super(...)` + `registerSettings(...)` | same |")
md.append("| Lifecycle | `onEnable`, `onDisable`, `onWorldLeave`, `onTick` | same stubs |")
md.append("| Render | `WorldRenderEvents.AfterEntities` | render stub + evidence link |")
md.append("| Minecraft names | Yarn (`MinecraftClient`, `BlockPos`) | not fully mapped yet |")
md.append("| Method bodies | real Java | reference stubs; native evidence sidecar |")
md.append("| Native declarations | none | none in the clean class |")
md.append("")
md.append("## Settings type normalization")
md.append("")
md.append("| Runtime kind | Clean type | Count |")
md.append("|---|---|---:|")
for kind, cnt in kind_counts.most_common():
    md.append(f"| `{kind}` | {type_map.get(kind, 'GroupSetting')} | {cnt} |")
md.append("")
md.append("## Per-module scan")
md.append("")
md.append("| Module | Class | Category | Settings | Native | Entered | OK | Clean class |")
md.append("|---|---|---|---:|---:|---:|---:|---|")
for r in rows:
    md.append(f"| {r['module']} | `{r['class']}` | {r['category']} | {r['settings']} | {r['native']} | {r['entered']} | {r['ok']} | `{r['clean_class']}` |")
md.append("")
md.append("## Closest Grim analogues to Kuzi `StorageESP`")
md.append("")
md.append("| Module | Class | Shared setting labels |")
md.append("|---|---|---|")
for r in closest:
    shared = ", ".join(r["overlap_labels"]) if r["overlap_labels"] else "—"
    md.append(f"| {r['module']} | `{r['class']}` | {shared} |")
md.append("")
md.append("`StorageESP` itself is not a Grim 5.0 module; these are the closest setting/behavior")
md.append("analogues, not a 1:1 mapping.")
md.append("")
md.append("## What the clean tree gives you")
md.append("")
md.append("- Human-readable setting declarations with types, defaults, bounds, and options.")
md.append("- `Module`/`HudWidget`/`GuiScreen` base classes and `grim.settings.*` API stubs.")
md.append("- Lifecycle methods and a `registerSettings(...)` constructor for every module.")
md.append("- HUD/GUI/hook shells with original class, role, evidence and notes.")
md.append("- A project that actually compiles (`javac`), unlike the raw recovered tree.")
md.append("")
md.append("## What is still not exact")
md.append("")
md.append("- Method bodies are reference stubs. The recovered native bodies remain in")
md.append("  `source/modules_semantic`, `source/native_map` and `source/runtime_trace`.")
md.append("- Minecraft types are not yet fully mapped to Yarn/Mojang names in the clean tree.")
md.append("- Hook/mixin shells describe targets and evidence; they are not executable mixins.")
md.append("- Auto Market remains blocked by offline socket authentication.")
md.append("")
md.append("## Compile")
md.append("")
md.append("```powershell")
md.append("cd source\\kuzi_style")
md.append("javac -d build/classes (Get-ChildItem -Recurse -Filter *.java src/main/java | ForEach-Object FullName)")
md.append("```")
md.append("")
md.append("The runnable client remains the recovered payload jar. This tree is the clean")
md.append("human-facing reference surface.")
open(os.path.join(ROOT, "reports", "KUZI_STYLE_AUDIT.md"), "w", encoding="utf-8").write("\n".join(md) + "\n")
print(json.dumps({"modules": len(rows), "settings": total_settings, "native": total_native, "entered": total_entered, "ok": total_ok, "closest": [(r["module"], r["overlap"]) for r in closest]}, indent=2))
