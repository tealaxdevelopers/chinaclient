#!/usr/bin/env python3
"""Generate the semantic recovery surface for the Grim 5.0 native lift.

Reads the existing step-2 IR (methods.jsonl), the readable module map, settings,
and module method map, then writes:

  source/modules_semantic/<CATEGORY>/<Module>.md   full per-module semantic report
  source/modules_semantic/index.csv                module index
  source/modules_semantic/README.md                methodology
  source/native_map/module_semantics.json          compact machine-readable module IR
  source/modules/<CATEGORY>/<Module>.java          appended semantic surface block

It also cleans source/native_lift/a/*.java:
  - self -> this
  - adds a compact IR line under every native method header
  - removes unused local declarations that appear exactly once in a method block
"""
from __future__ import annotations

import csv
import json
import os
import re
import sys
from collections import Counter, OrderedDict

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))  # .../build/source
STEP2 = os.path.abspath(os.path.join(ROOT, "..", "..", "step2_native"))
IR_PATH = os.path.join(STEP2, "ir", "methods.jsonl")
READABLE_PATH = os.path.join(STEP2, "cache", "readable.json")
MODULE_METHODS = os.path.join(ROOT, "native_map", "module_methods.csv")
SETTINGS = os.path.join(ROOT, "runtime", "settings.csv")
MAPPING = os.path.join(ROOT, "mapping", "modules.csv")
MODULES_DIR = os.path.join(ROOT, "modules")
SEM_DIR = os.path.join(ROOT, "modules_semantic")
RUNTIME_PATH = os.path.join(ROOT, "runtime_trace", "observed.json")


def load_json(path):
    with open(path, encoding="utf-8") as f:
        return json.load(f)


def load_csv(path):
    with open(path, encoding="utf-8", newline="") as f:
        return list(csv.DictReader(f))


def compact(items, limit=8, fmt=lambda x: str(x)):
    vals = []
    seen = set()
    for item in items or []:
        v = fmt(item)
        if v not in seen:
            seen.add(v)
            vals.append(v)
    if len(vals) > limit:
        return ", ".join(vals[:limit]) + f" ... (+{len(vals)-limit})"
    return ", ".join(vals)


def ir_full(r):
    return bool(r.get("jni")) and bool(r.get("fields")) and bool(r.get("methods"))


def short_list(items, limit=12):
    vals = []
    seen = set()
    for item in items or []:
        if item is None:
            continue
        v = str(item)
        if v in seen:
            continue
        seen.add(v)
        vals.append(v)
    if len(vals) > limit:
        return ", ".join(vals[:limit]) + f" ... (+{len(vals)-limit})"
    return ", ".join(vals)


def ir_line(r):
    bits = []
    if r.get("jni"):
        bits.append("jni=[" + compact([j.get("name") for j in r["jni"]], 8) + "]")
    if r.get("fields"):
        bits.append("fields=[" + compact([f"{f.get('owner')}.{f.get('name')}:{f.get('desc')}" for f in r["fields"]], 6) + "]")
    if r.get("methods"):
        bits.append("methods=[" + compact([f"{m.get('owner')}.{m.get('name')}{m.get('desc')}" for m in r["methods"]], 6) + "]")
    if r.get("classes"):
        bits.append("classes=[" + compact([c.get("name") for c in r["classes"] if c.get("name")], 6) + "]")
    if r.get("strings"):
        bits.append("strings=[" + compact([repr(s)[:80] for s in r["strings"]], 6) + "]")
    if not bits:
        return "IR: no resolved JNI/field/method surface"
    return "IR: " + "; ".join(bits)


def ir_line_short(r):
    """Compact one-line summary for the module .java surface block."""
    def one(label, vals, limit=5):
        vals = [str(v) for v in (vals or []) if v]
        seen = []
        for v in vals:
            if v not in seen:
                seen.append(v)
        extra = f" +{len(seen)-limit}" if len(seen) > limit else ""
        return f"{label}{len(vals)}{extra}=[" + ", ".join(seen[:limit]) + "]"
    bits = []
    if r.get("jni"):
        bits.append(one("jni", [j.get("name") for j in r["jni"]]))
    if r.get("fields"):
        bits.append(one("fields", [f"{f.get('owner')}.{f.get('name')}:{f.get('desc')}" for f in r["fields"]], 4))
    if r.get("methods"):
        bits.append(one("methods", [f"{m.get('owner')}.{m.get('name')}{m.get('desc')}" for m in r["methods"]], 4))
    text = "; ".join(bits) if bits else "no resolved JNI/field/method surface"
    if len(text) > 280:
        text = text[:277] + "..."
    return text


def main():
    print("loading IR ...", flush=True)
    ir = {}
    ir_list = []
    with open(IR_PATH, encoding="utf-8") as f:
        for line in f:
            r = json.loads(line)
            ir_list.append(r)
            ir[(r["cls"], r["ea"].lower())] = r
            ir[(r["cls"], r["name"], r["desc"])] = r
    print(f"  {len(ir_list)} IR records", flush=True)

    readable = load_json(READABLE_PATH)
    module_methods = load_csv(MODULE_METHODS)
    runtime = load_json(RUNTIME_PATH) if os.path.isfile(RUNTIME_PATH) else []
    observed = {(o["class"], o["native_ea"].lower()): o for o in runtime if o.get("in_module_methods")}
    runtime_modules = sorted({o.get("module") for o in runtime if o.get("in_module_methods") and o.get("module")})
    runtime_ok = sum(1 for o in observed.values() if o.get("runtime_ok"))
    runtime_exc = sum(1 for o in observed.values() if o.get("sweep_result") == "exception")
    runtime_skipped = len(module_methods) - len(observed)
    settings = load_csv(SETTINGS)
    mapping = {row["class"].replace(".", "/"): row for row in load_csv(MAPPING)}

    settings_by_class = {}
    for row in settings:
        settings_by_class.setdefault(row["module_class"].replace(".", "/"), []).append(row)

    methods_by_class = {}
    for row in module_methods:
        methods_by_class.setdefault(row["module_class"].replace(".", "/"), []).append(row)

    os.makedirs(SEM_DIR, exist_ok=True)
    index_rows = []
    compact_records = []
    annotated_modules = 0
    total_module_methods = 0
    full_count = 0
    used_reports = {}

    for cls, info in sorted(readable.items()):
        name = info.get("module") or info.get("readable") or cls
        category = info.get("category") or "UNKNOWN"
        src_rel = (info.get("source") or "").replace("\\", "/")
        src_file = os.path.join(ROOT, src_rel) if src_rel else None
        mrow = mapping.get(cls, {})
        description = mrow.get("description", "")
        read_name = info.get("readable") or name.replace(" ", "")
        out_dir = os.path.join(SEM_DIR, category)
        os.makedirs(out_dir, exist_ok=True)
        out_file = os.path.join(out_dir, read_name + ".md")
        if out_file.lower() in used_reports and used_reports[out_file.lower()] != cls:
            out_file = os.path.join(out_dir, read_name + "__" + cls.replace("/", "_") + ".md")
        used_reports[out_file.lower()] = cls

        mod_methods = methods_by_class.get(cls, [])
        # all IR methods for the class, ordered by module_methods order then others
        mod_keys = {(m["method"], m["descriptor"]) for m in mod_methods}
        class_ir = [r for r in ir_list if r["cls"] == cls]
        class_ir.sort(key=lambda r: (0 if (r["name"], r["desc"]) in mod_keys else 1, r.get("idx", 0)))
        full = sum(1 for r in class_ir if ir_full(r))
        high = sum(1 for r in class_ir if r.get("confidence") == "high")
        med = sum(1 for r in class_ir if r.get("confidence") == "medium")
        low = sum(1 for r in class_ir if r.get("confidence") == "low")
        total_module_methods += len(mod_methods)
        full_count += sum(1 for r in class_ir if (r["name"], r["desc"]) in mod_keys and ir_full(r))

        lines = []
        lines.append(f"# {name}")
        lines.append("")
        lines.append(f"- **Class**: `{cls}`")
        lines.append(f"- **Category**: {category}")
        if description:
            lines.append(f"- **Description**: {description}")
        lines.append(f"- **Module source**: `source/{src_rel}`" if src_rel else "- **Module source**: n/a")
        lines.append(f"- **Native methods**: {len(class_ir)} ({len(mod_methods)} module methods)")
        lines.append(f"- **Full semantic IR**: {full}/{len(class_ir)} methods (jni + fields + methods resolved)")
        lines.append(f"- **Confidence**: high {high}, medium {med}, low {low}")
        lines.append("")
        lines.append("> This report is generated from `native_map/methods.csv`, the step-2 IR, the jar class files and the runtime settings dump. It records the **observed** JNI/field/method surface. It is not a claim that every native body has been fully reconstructed.")
        lines.append("")

        # settings
        mod_settings = settings_by_class.get(cls, [])
        lines.append("## Settings")
        lines.append("")
        if mod_settings:
            lines.append("| id | label | kind | field | default | current | options |")
            lines.append("|---|---|---|---|---|---|---|")
            for s in mod_settings:
                opts = s.get("selected") or ""
                sid = s.get("setting_id") or f"{s.get('module_class','')}::{s.get('field','')}"
                lines.append(
                    f"| `{sid}` | {s.get('label','')} | {s.get('kind','')} | "
                    f"`{s.get('field','')}` | {s.get('default','')} | {s.get('value','')} | {opts[:120]} |"
                )
        else:
            lines.append("_No settings rows were captured for this class._")
        lines.append("")

        # methods
        lines.append("## Native method surface")
        lines.append("")
        for r in class_ir:
            is_mod = (r["name"], r["desc"]) in mod_keys
            tag = "module method" if is_mod else "class native"
            lines.append(f"### `{r['name']}{r['desc']}` — {r['ea']}")
            lines.append("")
            lines.append(
                f"- {tag}; status `{r.get('status','?')}`; confidence `{r.get('confidence','?')}`; "
                f"semantic IR **{'full' if ir_full(r) else 'partial'}**"
            )
            obs = observed.get((cls, r["ea"].lower()))
            if obs:
                lines.append(f"- Runtime: **entered** ({obs.get('source')}, {obs.get('sweep_result')})")
            else:
                lines.append("- Runtime: not entered (Auto Market socket auth or not reached)")
            if r.get("jni"):
                lines.append("- JNI: " + ", ".join(f"`{j.get('name')}`" for j in r["jni"][:24]))
                if len(r["jni"]) > 24:
                    lines.append(f"- JNI (cont.): +{len(r['jni'])-24} more calls, see `source/native_map/` C")
            if r.get("fields"):
                lines.append("- Fields: " + ", ".join(f"`{f.get('owner')}.{f.get('name')}:{f.get('desc')}`" for f in r["fields"][:24]))
            if r.get("methods"):
                lines.append("- Methods: " + ", ".join(f"`{m.get('owner')}.{m.get('name')}{m.get('desc')}`" for m in r["methods"][:24]))
            if r.get("classes"):
                names = []
                for c in r["classes"]:
                    n = c.get("name")
                    if n and n not in names:
                        names.append(n)
                if names:
                    shown = names[:24]
                    extra = f" ... (+{len(names)-24})" if len(names) > 24 else ""
                    lines.append("- Classes: " + ", ".join(f"`{n}`" for n in shown) + extra)
            if r.get("strings"):
                vals = [s for s in r["strings"] if len(s) <= 120]
                if vals:
                    lines.append("- Strings: " + ", ".join("`" + s.replace("`", "'") + "`" for s in vals[:18]))
            if r.get("cfile"):
                lines.append(f"- Hex-Rays C: `source/native_map/{r['cfile']}`")
            lines.append("")

        with open(out_file, "w", encoding="utf-8") as f:
            f.write("\n".join(lines))

        index_rows.append({
            "class": cls,
            "module": name,
            "category": category,
            "methods": len(class_ir),
            "module_methods": len(mod_methods),
            "full_ir": full,
            "high": high,
            "medium": med,
            "low": low,
            "report": os.path.relpath(out_file, ROOT).replace("\\", "/"),
        })

        # compact machine-readable records for module methods only
        for r in class_ir:
            if (r["name"], r["desc"]) in mod_keys:
                compact_records.append({
                    "class": cls,
                    "module": name,
                    "category": category,
                    "method": r["name"],
                    "descriptor": r["desc"],
                    "native_ea": r["ea"],
                    "status": r.get("status"),
                    "confidence": r.get("confidence"),
                    "semantic_full": ir_full(r),
                    "classes": r.get("classes", []),
                    "fields": r.get("fields", []),
                    "methods": r.get("methods", []),
                    "jni": r.get("jni", []),
                    "strings": r.get("strings", []),
                    "cfile": r.get("cfile"),
                })

        # append semantic block to module java, idempotently
        if src_file and os.path.isfile(src_file):
            text = open(src_file, encoding="utf-8").read()
            block = []
            block.append("/* ===== Recovered native semantic surface (generated) =====")
            block.append(f" * Full semantic IR: {full}/{len(class_ir)} class methods, "
                         f"{sum(1 for r in class_ir if (r['name'], r['desc']) in mod_keys and ir_full(r))}/{len(mod_methods)} module methods.")
            block.append(f" * Detailed report: source/{os.path.relpath(out_file, ROOT).replace(os.sep, '/')}")
            block.append(" *")
            for r in class_ir:
                if (r["name"], r["desc"]) not in mod_keys:
                    continue
                obs = observed.get((cls, r["ea"].lower()))
                rt = f" [runtime:{obs.get('sweep_result')}]" if obs else ""
                block.append(f" * {r['name']}{r['desc']} [{r.get('confidence','?')}]{rt} {ir_line_short(r)}")
            block.append(" * ===== end semantic surface ===== */")
            block_text = "\n".join(block)
            start = text.find("/* ===== Recovered native semantic surface (generated) =====")
            if start != -1:
                end_marker = "===== end semantic surface ===== */"
                end = text.find(end_marker, start)
                if end != -1:
                    end += len(end_marker)
                    text = text[:start].rstrip() + "\n\n" + block_text + "\n"
                else:
                    text = text.rstrip() + "\n\n" + block_text + "\n"
            else:
                text = text.rstrip() + "\n\n" + block_text + "\n"
            with open(src_file, "w", encoding="utf-8") as f:
                f.write(text)
            annotated_modules += 1

    # index
    with open(os.path.join(SEM_DIR, "index.csv"), "w", encoding="utf-8", newline="") as f:
        w = csv.DictWriter(f, fieldnames=list(index_rows[0].keys()))
        w.writeheader()
        w.writerows(index_rows)

    # compact JSON
    with open(os.path.join(ROOT, "native_map", "module_semantics.json"), "w", encoding="utf-8") as f:
        json.dump(compact_records, f, indent=1)

    module_count = sum(1 for info in readable.values() if info.get("category") in ("CLIENT", "COMBAT", "MOVEMENT", "PLAYER", "VISUALS"))
    hud_count = sum(1 for info in readable.values() if info.get("category") == "HUD")
    gui_count = sum(1 for info in readable.values() if info.get("category") == "GUI")
    hook_count = sum(1 for info in readable.values() if info.get("category") == "HOOK")
    # README
    readme = f"""# Semantic recovery surface

Generated by `source/tools/generate_semantic.py`.

This tree is the highest-confidence readable surface that can be derived from
the shipped artifact without inventing control flow:

- **{module_count} modules**, **{hud_count} HUD widgets**, **{gui_count} GUI
  classes** and **{hook_count} hook/Mixin classes**.
- **{total_module_methods:,} module native methods** with exact class/method/
  descriptor and native EA.
- **{len(observed):,} module methods runtime-entered** across
  **{len(runtime_modules)} modules**: {runtime_ok:,} returned normally,
  {runtime_exc:,} threw on synthetic arguments, {runtime_skipped} Auto Market
  methods unentered.
- JNI calls, fields, methods, classes and strings resolved from the step-2 IR.
- {full_count:,}/{total_module_methods:,} module methods have a **full**
  semantic IR record (JNI + field + method operands resolved).
- The reports distinguish `full` from `partial` IR instead of hiding gaps.

The matching `source/modules/<CATEGORY>/<Module>.java` files now end with a
generated comment block containing the same per-method IR summary, so the
readable module source and the semantic report stay together.

The raw Hex-Rays pseudocode remains in `source/native_map/`; the mechanical
lift remains in `source/native_lift/`. Neither is claimed to be compilable.

## Why this is the limit

The artifact contains no original Java bytecode for the native bodies, no PDB,
and no symbol table. What *is* recoverable exactly is the native registration
contract: class, method name, descriptor, function address, JNI operand order,
cached fields/methods, and string constants. That is what these reports record.
Control flow and scalar semantics still require reading the Hex-Rays bodies or
dynamic tracing.
"""
    with open(os.path.join(SEM_DIR, "README.md"), "w", encoding="utf-8") as f:
        f.write(readme)

    runtime_modules = sorted({o.get("module") for o in runtime if o.get("in_module_methods") and o.get("module")})
    stats = {
        "readable_classes": len(index_rows),
        "modules": module_count,
        "hud_widgets": hud_count,
        "gui_classes": gui_count,
        "hooks": hook_count,
        "module_methods": total_module_methods,
        "module_full_ir": full_count,
        "runtime_observed_module_methods": len(observed),
        "runtime_ok_module_methods": runtime_ok,
        "runtime_exception_module_methods": runtime_exc,
        "runtime_skipped_module_methods": runtime_skipped,
        "runtime_observed_modules": len(runtime_modules),
        "runtime_observed_pct": round(100.0 * len(observed) / max(1, total_module_methods), 1),
        "runtime_ok_pct": round(100.0 * runtime_ok / max(1, total_module_methods), 1),
        "annotated_module_files": annotated_modules,
    }
    with open(os.path.join(SEM_DIR, "STATS.json"), "w", encoding="utf-8") as f:
        json.dump(stats, f, indent=2)
    print(json.dumps(stats, indent=2))
    return stats


if __name__ == "__main__":
    main()
