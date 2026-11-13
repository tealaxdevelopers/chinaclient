import csv, json, os, re
from pathlib import Path

ROOT = r"C:\Users\dogst\AppData\Local\Temp\opencode\grim_clean\build\source"
SRC = os.path.join(ROOT, "kuzi_style")
JAVA = os.path.join(SRC, "src", "main", "java")

def write(rel, text):
    p = os.path.join(JAVA, rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    open(p, "w", encoding="utf-8").write(text)

def esc(s):
    return str(s or "").replace("\\", "\\\\").replace('"', '\\"').replace("\n", " ").replace("\r", " ")

def camel(s):
    parts = re.findall(r"[A-Za-z0-9]+", str(s or ""))
    if not parts:
        return "setting"
    out = parts[0].lower() + "".join(p[:1].upper() + p[1:] for p in parts[1:])
    if out and out[0].isdigit():
        out = "_" + out
    if out in {"class", "interface", "enum", "public", "private", "protected", "static", "final", "void", "int", "long", "float", "double", "boolean", "new", "return", "this"}:
        out = "_" + out
    return out

def parse_json_list(s):
    s = (s or "").strip()
    if not s or s == "[]":
        return []
    try:
        v = json.loads(s)
        if isinstance(v, list):
            return [str(x) for x in v]
    except Exception:
        pass
    return [x.strip() for x in s.split(",") if x.strip()]

def parse_color(s):
    s = (s or "").strip()
    if not s.startswith("#"):
        return "Color.WHITE"
    h = s[1:]
    try:
        if len(h) == 6:
            r, g, b = int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16)
            return f"new Color({r}, {g}, {b})"
        if len(h) == 8:
            r, g, b, a = int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), int(h[6:8], 16)
            return f"new Color({r}, {g}, {b}, {a})"
    except Exception:
        pass
    return "Color.WHITE"

def parse_num(s, default=0.0):
    try:
        return float(str(s).strip())
    except Exception:
        return default

# ---------------- API stubs ----------------
write("grim/modules/Category.java", """package grim.modules;

public enum Category {
    COMBAT,
    MOVEMENT,
    PLAYER,
    VISUALS,
    CLIENT
}
""")

write("grim/settings/Setting.java", """package grim.settings;

public abstract class Setting {
    public final Setting parent;
    public final String label;

    protected Setting(String label) {
        this(null, label);
    }

    protected Setting(Setting parent, String label) {
        this.parent = parent;
        this.label = label;
    }
}
""")

setting_classes = {
    "BoolSetting": ("boolean", "boolean def", "def"),
    "SliderSetting": ("double", "double def, double min, double max, double step", "def, min, max, step"),
    "RangeSetting": ("double", "double min, double max, double step", "min, max, step"),
    "ColorSetting": ("java.awt.Color", "java.awt.Color color", "color"),
    "ModeSetting": ("String", "String def, String... options", "def, options"),
    "MultiSelectSetting": ("String", "String... options", "options"),
    "MultiSelectIntSetting": ("int", "int... values", "values"),
    "MultiKeybindSetting": ("String", "String... keys", "keys"),
    "KeybindSetting": ("String", "String def", "def"),
    "TextSetting": ("String", "String def", "def"),
    "GroupSetting": (None, "", ""),
    "ActionSetting": (None, "", ""),
    "LabelSetting": (None, "", ""),
    "FilterGroupSetting": (None, "", ""),
    "ActionListSetting": (None, "", ""),
}
for name, (ftype, params, args) in setting_classes.items():
    imports = "import java.awt.Color;\n" if name == "ColorSetting" else ""
    simple = ""
    if ftype is None:
        simple = f"""    public {name}(String label) {{
        super(label);
    }}

    public {name}(Setting parent, String label) {{
        super(parent, label);
    }}
"""
    else:
        parent_params = (params + ", ") if params else ""
        no_parent_args = args
        parent_args = (args + ", ") if args else ""
        simple = f"""    public {name}(String label{(', ' + params) if params else ''}) {{
        this(null, label{(', ' + no_parent_args) if no_parent_args else ''});
    }}

    public {name}(Setting parent, String label{(', ' + params) if params else ''}) {{
        super(parent, label);
    }}
"""
    write(f"grim/settings/{name}.java", f"""package grim.settings;

{imports}public class {name} extends Setting {{
{simple}}}
""")

write("grim/modules/Module.java", """package grim.modules;

import grim.settings.Setting;

public abstract class Module {
    public final String name;
    public final String description;
    public final Category category;
    protected boolean enabled;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected final void registerSettings(Setting... settings) {
        // Settings are registered with the client at runtime.
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public final void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    public void onWorldLeave() {
    }

    public void onTick() {
    }
}
""")

write("grim/hud/HudWidget.java", """package grim.hud;

import grim.settings.Setting;

public abstract class HudWidget {
    public final String component;
    public final String label;
    public boolean enabled;

    protected HudWidget(String component, String label, boolean enabled) {
        this.component = component;
        this.label = label;
        this.enabled = enabled;
    }

    protected final void registerSettings(Setting... settings) {
    }

    public void render() {
    }

    public void onEnable() {
    }

    public void onDisable() {
    }
}
""")

write("grim/gui/GuiScreen.java", """package grim.gui;\n\nimport grim.settings.Setting;

public abstract class GuiScreen {
    public final String title;

    protected GuiScreen(String title) {
        this.title = title;
    }

    public void render() {
    }

    public void tick() {
    }
}
""")

write("grim/mixin/Mixin.java", """package grim.mixin;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Mixin {
    String target();
}
""")

# ---------------- data ----------------
modules = list(csv.DictReader(open(os.path.join(ROOT, "runtime", "modules_enriched.csv"), encoding="utf-8-sig")))
settings_rows = list(csv.DictReader(open(os.path.join(ROOT, "runtime", "settings.csv"), encoding="utf-8-sig")))
settings_by_class = {}
for r in settings_rows:
    settings_by_class.setdefault(r["module_class"], []).append(r)

observed = {}
with open(os.path.join(ROOT, "runtime_trace", "observed.csv"), encoding="utf-8-sig", newline="") as f:
    for r in csv.DictReader(f):
        cls = r["class"]
        d = observed.setdefault(cls, {"entered": 0, "ok": 0})
        d["entered"] += 1
        if r.get("runtime_ok") in ("True", "true", "1"):
            d["ok"] += 1

used_types = {}
mapped_settings = 0
unmapped_settings = 0
module_count = 0
hud_count = 0
gui_count = 0
hook_count = 0
field_total = 0
module_files = []

TYPE_BY_KIND = {
    "boolean": "BoolSetting",
    "slider_double": "SliderSetting",
    "range_double": "RangeSetting",
    "color": "ColorSetting",
    "mode": "ModeSetting",
    "multi_select": "MultiSelectSetting",
    "multi_select_int": "MultiSelectIntSetting",
    "multi_keybind": "MultiKeybindSetting",
    "keybind": "KeybindSetting",
    "text": "TextSetting",
    "group": "GroupSetting",
    "action": "ActionSetting",
    "label": "LabelSetting",
    "filter_group": "FilterGroupSetting",
    "action_list": "ActionListSetting",
}

def build_setting_fields(rows, owner_expr="this"):
    """Return (field_lines, register_names, used, unmapped)."""
    rows = list(rows)
    # stable parent-first order
    def depth(r):
        pp = r.get("parent_path") or ""
        return pp.count("/")
    rows.sort(key=lambda r: (depth(r), r.get("index") or 0))
    path_to_field = {}
    path_to_row = {r.get("path"): r for r in rows if r.get("path")}
    field_names = set()
    fields = []
    register = []
    used = 0
    unmapped = 0
    # first pass: field names and types
    prepared = []
    for r in rows:
        kind = (r.get("kind") or "").strip()
        typ = TYPE_BY_KIND.get(kind)
        if not typ:
            unmapped += 1
            typ = "GroupSetting"
        label = (r.get("label") or "").strip()
        parent_path = (r.get("parent_path") or "").strip()
        parent_label = ""
        if parent_path:
            prow = path_to_row.get(parent_path) or path_to_row.get(parent_path.split("/")[0])
            if prow:
                parent_label = (prow.get("label") or "").strip()
        base = camel(label) if label else "setting"
        if base in field_names and parent_label:
            base = camel(parent_label + " " + label)
        name = base
        n = 2
        while name in field_names:
            name = base + str(n)
            n += 1
        field_names.add(name)
        path = (r.get("path") or "").strip()
        if path:
            path_to_field[path] = name
        prepared.append((r, typ, name, label))
        used += 1
    # second pass: constructor expression
    for r, typ, name, label in prepared:
        kind = (r.get("kind") or "").strip()
        parent_path = (r.get("parent_path") or "").strip()
        parent_field = None
        if parent_path:
            parent_field = path_to_field.get(parent_path)
            if not parent_field:
                first = parent_path.split("/")[0]
                parent_field = path_to_field.get(first)
        parent = f"this.{parent_field}" if parent_field else None
        default = (r.get("default") or "").strip()
        mn = (r.get("min") or "").strip()
        mx = (r.get("max") or "").strip()
        st = (r.get("step") or "").strip()
        options = parse_json_list(r.get("options"))
        selected = parse_json_list(r.get("selected"))
        if not options and selected:
            options = selected
        if kind == "boolean":
            args = ['"?"', "true" if default.lower() == "true" else "false"]
            args[0] = f'"{esc(label)}"'
        elif kind == "slider_double":
            args = [f'"{esc(label)}"', str(parse_num(default, 0.0)), str(parse_num(mn, 0.0)), str(parse_num(mx, 100.0)), str(parse_num(st, 0.1))]
        elif kind == "range_double":
            if ".." in default:
                parts = default.split("..")
                dmin, dmax = parse_num(parts[0]), parse_num(parts[1])
            else:
                dmin = parse_num(mn, 0.0); dmax = parse_num(mx, 100.0)
            args = [f'"{esc(label)}"', str(parse_num(mn, dmin)), str(parse_num(mx, dmax)), str(parse_num(st, 0.1))]
        elif kind == "color":
            args = [f'"{esc(label)}"', parse_color(default or r.get("value"))]
        elif kind == "mode":
            d = default
            if ":" in d:
                d = d.split(":", 1)[1]
            opts = list(dict.fromkeys(o.split(":", 1)[-1] for o in options))
            if d and d not in opts:
                opts = [d] + opts
            if not opts:
                opts = [d or "Default"]
            args = [f'"{esc(label)}"', f'"{esc(d or opts[0])}"'] + [f'"{esc(o)}"' for o in opts[:24]]
        elif kind == "multi_select":
            args = [f'"{esc(label)}"'] + [f'"{esc(o)}"' for o in options[:20]]
        elif kind == "multi_select_int":
            vals = []
            for o in options[:20]:
                try:
                    vals.append(str(int(float(o.split(":", 1)[-1]))))
                except Exception:
                    pass
            args = [f'"{esc(label)}"'] + vals
        elif kind == "multi_keybind":
            args = [f'"{esc(label)}"'] + [f'"{esc(o)}"' for o in (selected or options)[:10]]
        elif kind == "keybind":
            args = [f'"{esc(label)}"', f'"{esc(default or "Unbound")}"']
        elif kind == "text":
            args = [f'"{esc(label)}"', f'"{esc(default)}"']
        else:
            args = [f'"{esc(label)}"']
        if parent:
            args = [parent] + args
        expr = f"new {typ}(" + ", ".join(args) + ")"
        comment = f" // {kind or 'setting'}"
        fields.append(f"    private final {typ} {name} = {expr};{comment}")
        register.append(name)
    return fields, register, used, unmapped

def module_class_name(row):
    stem = Path(row.get("source_file", "")).stem
    if not stem:
        stem = camel(row.get("name")) or "Module"
    if not re.match(r"^[A-Za-z_]\w*$", stem):
        stem = "Module_" + re.sub(r"\W", "_", stem)
    return stem

# ---------------- modules ----------------
seen_module_classes = set()
for row in modules:
    cls_dot = row["class"]
    name = row["name"]
    cat = row["category"]
    desc = row.get("description", "")
    native = int(row.get("native_method_count") or 0)
    obs = observed.get(cls_dot, {"entered": 0, "ok": 0})
    class_name = module_class_name(row)
    if class_name in seen_module_classes:
        class_name += "_" + re.sub(r"\W", "_", cls_dot)
    seen_module_classes.add(class_name)
    fields, register, used, unmapped = build_setting_fields(settings_by_class.get(cls_dot, []))
    field_total += used
    mapped_settings += used - unmapped
    unmapped_settings += unmapped
    pkg = "grim.modules." + cat.lower()
    lines = []
    lines.append("/*")
    lines.append(" * Grim Client 5.0 â€” clean Kuzi-style reference")
    lines.append(f" * Module: {name} ({cat})")
    lines.append(f" * Original class: {cls_dot}")
    lines.append(f" * Settings: {used}; native methods: {native}; runtime entered: {obs['entered']}/{native}; runtime OK: {obs['ok']}/{native}.")
    lines.append(" * This is a normalized settings/lifecycle surface. Native bodies are evidence in")
    lines.append(" * source/modules_semantic and source/native_map; they are not reconstructed here.")
    lines.append(" */")
    lines.append(f"package {pkg};")
    lines.append("")
    lines.append("import grim.modules.Category;")
    lines.append("import grim.modules.Module;")
    lines.append("import grim.settings.*;")
    if any("ColorSetting" in f for f in fields):
        lines.append("import java.awt.Color;")
    lines.append("")
    lines.append(f"public final class {class_name} extends Module {{")
    if fields:
        lines.append("    // ---- Settings ----")
        lines.extend(fields)
        lines.append("")
    lines.append(f"    public {class_name}() {{")
    lines.append(f'        super("{esc(name)}", "{esc(desc)}", Category.{cat});')
    if register:
        lines.append("        registerSettings(" + ", ".join(register) + ");")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public void onEnable() {")
    lines.append("        super.onEnable();")
    lines.append("        // native lifecycle body: source/modules_semantic/" + cat.title() + "/" + class_name + ".md")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public void onDisable() {")
    lines.append("        super.onDisable();")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public void onWorldLeave() {")
    lines.append("        super.onWorldLeave();")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public void onTick() {")
    lines.append("        super.onTick();")
    lines.append("    }")
    lines.append("}")
    lines.append("")
    write(os.path.join("grim", "modules", cat.lower(), class_name + ".java"), "\n".join(lines))
    module_files.append((class_name, cat, used, native, obs["entered"], obs["ok"]))
    module_count += 1

# ---------------- HUD ----------------
hud_rows = list(csv.DictReader(open(os.path.join(ROOT, "hud", "index.csv"), encoding="utf-8-sig")))
for h in hud_rows:
    file_stem = Path(h["file"]).stem
    class_name = re.sub(r"\W", "_", file_stem) or "HudWidget"
    cls_dot = h["original_class"]
    component = h.get("component") or class_name
    label = h.get("label") or h.get("component") or class_name
    enabled = "true" if str(h.get("enabled", "true")).lower() == "true" else "false"
    fields, register, used, unmapped = build_setting_fields(settings_by_class.get(cls_dot, []))
    field_total += used
    mapped_settings += used - unmapped
    unmapped_settings += unmapped
    lines = ["/*", " * Grim Client 5.0 â€” clean Kuzi-style HUD reference",
             f" * Widget: {component} / {label}", f" * Original class: {cls_dot}",
             f" * Settings: {used}; source hook: {h.get('notes','')}",
             " */", "package grim.hud;", "", "import grim.settings.*;"]
    if any("ColorSetting" in f for f in fields):
        lines.append("import java.awt.Color;")
    lines += ["", f"public final class {class_name} extends HudWidget {{"]
    if fields:
        lines.append("    // ---- Settings ----")
        lines.extend(fields)
        lines.append("")
    lines += [f"    public {class_name}() {{", f'        super("{esc(component)}", "{esc(label)}", {enabled});']
    if register:
        lines.append("        registerSettings(" + ", ".join(register) + ");")
    lines += ["    }", "", "    @Override", "    public void render() {",
              "        // native HUD render body: source/hud/" + file_stem + ".java", "    }", "}", ""]
    write(os.path.join("grim", "hud", class_name + ".java"), "\n".join(lines))
    hud_count += 1

# ---------------- GUI ----------------
gui_rows = list(csv.DictReader(open(os.path.join(ROOT, "gui", "index.csv"), encoding="utf-8-sig")))
seen_gui = set()
for g in gui_rows:
    file_stem = Path(g["file"]).stem
    role = g.get("role") or g.get("original_class") or file_stem
    raw = re.sub(r"[^A-Za-z0-9]+", " ", role).strip()
    words = raw.split()
    base = "".join(w[:1].upper() + w[1:] for w in words[:4]) or ("Gui" + file_stem)
    if not re.match(r"^[A-Za-z_]\w*$", base):
        base = "Gui" + re.sub(r"\W", "_", file_stem)
    class_name = base
    n = 2
    while class_name in seen_gui:
        class_name = base + str(n); n += 1
    fields, register, used, unmapped = build_setting_fields(settings_by_class.get(g.get("original_class", ""), []))
    field_total += used
    mapped_settings += used - unmapped
    unmapped_settings += unmapped
    lines = ["/*", " * Grim Client 5.0 — clean Kuzi-style GUI reference",
             f" * Screen: {role}", f" * Original class: {g.get('original_class','')}",
             f" * Confidence: {g.get('confidence','')}; status: {g.get('status','')}",
             f" * Notes: {g.get('notes','')}", " */", "package grim.gui;", "",
             "import grim.settings.*;"]
    if any("ColorSetting" in f for f in fields):
        lines.append("import java.awt.Color;")
    lines += ["", f"public final class {class_name} extends GuiScreen {{"]
    if fields:
        lines.append("    // ---- Settings ----")
        lines.extend(fields)
        lines.append("")
    lines += [f"    public {class_name}() {{", f'        super("{esc(role)}");']
    if register:
        lines.append("        registerSettings(" + ", ".join(register) + ");")
    lines += ["    }", "", "    @Override", "    public void render() {",
              f"        // native GUI body: source/gui/{g['file']}", "    }", "}", ""]
    write(os.path.join("grim", "gui", class_name + ".java"), "\n".join(lines))
    gui_count += 1

# ---------------- hooks / mixins ----------------
hook_rows = list(csv.DictReader(open(os.path.join(ROOT, "hooks", "index.csv"), encoding="utf-8-sig")))
seen_hooks = set()
for h in hook_rows:
    cls = h.get("class") or Path(h.get("path", "Hook")).stem
    stem = re.sub(r"\W", "_", cls.split(".")[-1]) or "Hook"
    class_name = stem[:1].upper() + stem[1:] + "Mixin"
    base = class_name
    n = 2
    while class_name in seen_hooks:
        class_name = base + str(n); n += 1
    seen_hooks.add(class_name)
    target = cls
    lines = ["/*", " * Grim Client 5.0 â€” clean Kuzi-style hook reference",
             f" * Target: {target}", f" * Original path: {h.get('path','')}",
             f" * Kind: {h.get('kind','')}; hooks: {h.get('hooks','')}; native: {h.get('native','')}",
             f" * Notes: {h.get('notes','')}", " */", "package grim.mixins;", "",
             "import grim.mixin.Mixin;", "",
             f'@Mixin(target = "{esc(target)}")',
             f"public abstract class {class_name} {{",
             "    // Recovered hook/mixin surface. The readable evidence is in source/hooks/.",
             "}",
             ""]
    write(os.path.join("grim", "mixins", class_name + ".java"), "\n".join(lines))
    hook_count += 1

# ---------------- README / report ----------------
stats = {
    "modules": module_count,
    "hud": hud_count,
    "gui": gui_count,
    "hooks": hook_count,
    "settings": field_total,
    "mapped_settings": mapped_settings,
    "unmapped_settings": unmapped_settings,
}
readme = f"""# Kuzi-style clean reference project

This tree is a normalized, human-readable surface for Grim Client 5.0. It is
modeled on the clean Kuzi `StorageESP` class the user supplied: clean setting
types, a module base, lifecycle methods, HUD widgets, GUI screens and mixin
shells. It is a reference project, not the runnable recovered payload.

## Contents

| Area | Count |
|---|---:|
| Modules | {module_count} |
| HUD widgets | {hud_count} |
| GUI screens | {gui_count} |
| Hook/Mixin shells | {hook_count} |
| Settings fields | {field_total} |
| Settings mapped to clean types | {mapped_settings} |
| Unmapped settings | {unmapped_settings} |

## Compile

The project has no external dependencies; all missing client APIs are local
stubs.

```powershell
javac -d build/classes (Get-ChildItem -Recurse -Filter *.java src/main/java | ForEach-Object FullName)
```

The executable client remains `payload/grim-client-5.0.jar`. The normalized tree
does not replace the native bodies; those remain in `source/modules_semantic`,
`source/native_map` and `source/runtime_trace`.
"""
open(os.path.join(SRC, "README.md"), "w", encoding="utf-8-sig").write(readme)
print(json.dumps(stats, indent=2))



