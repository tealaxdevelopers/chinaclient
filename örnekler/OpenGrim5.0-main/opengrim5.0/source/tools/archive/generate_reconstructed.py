#!/usr/bin/env python3
"""Generate source/modules_reconstructed from the clean module tree + semantic IR.

Each native method is rewritten as a readable operation trace with a default
return. This is deliberately not compiled: it is a readable reconstruction of
the observed native surface, not the original control flow.
"""
from __future__ import annotations

import json
import os
import re
import csv

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))  # build/source
STEP2 = os.path.abspath(os.path.join(ROOT, "..", "..", "step2_native"))
IR_PATH = os.path.join(STEP2, "ir", "methods.jsonl")
READABLE = os.path.join(STEP2, "cache", "readable.json")
OUT = os.path.join(ROOT, "modules_reconstructed")

NATIVE_RE = re.compile(r"^(?P<indent>\s*)(?P<mods>(?:(?:public|private|protected|static|final|synchronized)\s+)*)native\s+(?P<ret>[A-Za-z_$][\w$\.\[\]<>]*)\s+(?P<name>[A-Za-z_$][\w$]*)\s*\((?P<params>[^)]*)\)\s*;\s*$")
EA_RE = re.compile(r"//\s*native EA:\s*(0x[0-9a-fA-F]+)")


def load_ir():
    by_ea = {}
    with open(IR_PATH, encoding="utf-8") as f:
        for line in f:
            r = json.loads(line)
            by_ea[(r["cls"], r["ea"].lower())] = r
    return by_ea


def compact(items, limit=8, fmt=str):
    vals = []
    seen = set()
    for x in items or []:
        v = fmt(x)
        if v in seen:
            continue
        seen.add(v)
        vals.append(v)
    if len(vals) > limit:
        return ", ".join(vals[:limit]) + f" ... (+{len(vals)-limit})"
    return ", ".join(vals)


def default_return(ret):
    ret = ret.strip()
    if ret == "void":
        return None
    if ret == "boolean":
        return "false"
    if ret in ("byte", "short", "int", "char"):
        return "0"
    if ret == "long":
        return "0L"
    if ret == "float":
        return "0f"
    if ret == "double":
        return "0d"
    return "null"


def body_for(r, ret, cfile, observed=False):
    indent = "        "
    lines = []
    if observed:
        lines.append("// runtime: observed in the live module-toggle session")
    if r:
        sem = "full" if (r.get("jni") and r.get("fields") and r.get("methods")) else "partial"
        lines.append(f"// semantic IR: {sem}; confidence: {r.get('confidence','?')}; status: {r.get('status','?')}")
        if r.get("jni"):
            lines.append("// JNI: " + compact([j.get("name") for j in r["jni"]], 12))
        if r.get("fields"):
            lines.append("// Fields: " + compact([f"{f.get('owner')}.{f.get('name')}:{f.get('desc')}" for f in r["fields"]], 8))
        if r.get("methods"):
            lines.append("// Methods: " + compact([f"{m.get('owner')}.{m.get('name')}{m.get('desc')}" for m in r["methods"]], 8))
        if r.get("classes"):
            lines.append("// Classes: " + compact([c.get("name") for c in r["classes"] if c.get("name")], 8))
        if r.get("strings"):
            lines.append("// Strings: " + compact([repr(s) for s in r["strings"] if len(s) <= 80], 8))
        if r.get("cfile"):
            lines.append(f"// Hex-Rays evidence: source/native_map/{r['cfile']}")
        lines.append("// The original native control flow is not reconstructed here; this is the")
        lines.append("// observed JNI/field/method operation trace for the native binding.")
    else:
        lines.append("// semantic IR unavailable (assembly-only or unmapped native binding)")
        lines.append("// Hex-Rays evidence: source/native_map/" + (cfile or "c/"))
    d = default_return(ret)
    if d is not None:
        lines.append("return " + d + ";")
    return lines, indent


def main():
    ir = load_ir()
    readable = json.load(open(READABLE, encoding="utf-8"))
    runtime_path = os.path.join(ROOT, "runtime_trace", "observed.json")
    runtime = json.load(open(runtime_path, encoding="utf-8")) if os.path.isfile(runtime_path) else []
    observed = {(o["class"], o["native_ea"].lower()) for o in runtime if o.get("in_module_methods")}
    os.makedirs(OUT, exist_ok=True)
    index = []
    total_native = 0
    reconstructed = 0
    full = 0
    partial = 0
    missing = 0
    runtime_observed = 0
    files = 0
    for cls, info in sorted(readable.items()):
        cat = info.get("category") or "UNKNOWN"
        if cat not in ("CLIENT", "COMBAT", "MOVEMENT", "PLAYER", "VISUALS"):
            continue
        name = info.get("module") or info.get("readable") or cls
        src_rel = (info.get("source") or "").replace("\\", "/")
        src_file = os.path.join(ROOT, src_rel)
        if not os.path.isfile(src_file):
            continue
        text = open(src_file, encoding="utf-8").read()
        lines = text.splitlines()
        out = []
        pending_ea = None
        class_native = 0
        class_rec = 0
        class_full = 0
        class_partial = 0
        class_missing = 0
        for line in lines:
            m = EA_RE.search(line)
            if m:
                pending_ea = m.group(1).lower()
                out.append(line)
                continue
            nm = NATIVE_RE.match(line)
            if not nm:
                out.append(line)
                continue
            indent = nm.group("indent")
            mods = nm.group("mods").strip()
            ret = nm.group("ret")
            mname = nm.group("name")
            params = nm.group("params")
            sig = f"{' '.join(mods.split()) + ' ' if mods else ''}{ret} {mname}({params})".strip()
            r = ir.get((cls, pending_ea)) if pending_ea else None
            is_obs = bool(pending_ea and (cls, pending_ea.lower()) in observed)
            if is_obs:
                runtime_observed += 1
            class_native += 1
            total_native += 1
            if r:
                reconstructed += 1
                class_rec += 1
                if r.get("jni") and r.get("fields") and r.get("methods"):
                    full += 1
                    class_full += 1
                else:
                    partial += 1
                    class_partial += 1
            else:
                missing += 1
                class_missing += 1
            body, bindent = body_for(r, ret, r.get("cfile") if r else None, is_obs)
            out.append(f"{indent}{sig} {{")
            if pending_ea:
                out.append(f"{indent}    // native EA: {pending_ea}")
            for b in body:
                out.append(f"{indent}    {b}")
            out.append(f"{indent}}}")
            pending_ea = None
        # header
        header = []
        header.append("/*")
        header.append(" * Reconstructed semantic body tree — generated, reference-only.")
        header.append(f" * Module: {name} ({cat}), class {cls}.")
        header.append(f" * Native methods: {class_native}; reconstructed: {class_rec}; full IR: {class_full}; partial: {class_partial}; missing: {class_missing}.")
        header.append(" * Bodies are observed JNI/field/method traces with default returns.")
        header.append(" * They are not the original source and are not compiled.")
        header.append(" */")
        safe = re.sub(r"[^A-Za-z0-9_.-]", "_", name.replace(" ", ""))
        out_path = os.path.join(OUT, cat, safe + ".java")
        os.makedirs(os.path.dirname(out_path), exist_ok=True)
        open(out_path, "w", encoding="utf-8").write("\n".join(header + out) + "\n")
        files += 1
        index.append({
            "class": cls, "module": name, "category": cat,
            "native": class_native, "reconstructed": class_rec,
            "full_ir": class_full, "partial_ir": class_partial, "missing": class_missing,
            "file": os.path.relpath(out_path, ROOT).replace("\\", "/"),
        })

    with open(os.path.join(OUT, "index.csv"), "w", encoding="utf-8", newline="") as f:
        w = csv.DictWriter(f, fieldnames=list(index[0].keys()))
        w.writeheader()
        w.writerows(index)

    stats = {
        "files": files,
        "native_methods": total_native,
        "reconstructed": reconstructed,
        "full_ir": full,
        "partial_ir": partial,
        "missing": missing,
        "runtime_observed": runtime_observed,
        "runtime_pct": round(100.0 * runtime_observed / max(1, total_native), 1),
        "visible_pct": round(100.0 * reconstructed / max(1, total_native), 1),
        "full_pct": round(100.0 * full / max(1, total_native), 1),
    }
    json.dump(stats, open(os.path.join(OUT, "STATS.json"), "w", encoding="utf-8"), indent=2)
    readme = f"""# Reconstructed module bodies

Generated by `source/tools/generate_reconstructed.py` from the clean module tree
and the step-2 semantic IR.

| Metric | Value |
|---|---:|
| Module files | {files} |
| Native methods | {total_native} |
| Reconstructed readable bodies | {reconstructed} ({stats['visible_pct']}%) |
| Runtime-observed in the toggle session | {runtime_observed} ({stats['runtime_pct']}%) |
| Full semantic IR | {full} ({stats['full_pct']}%) |
| Partial IR | {partial} |
| No IR / assembly-only | {missing} |

Each body is a readable **operation trace** — the exact JNI calls, fields and
methods observed for that native binding — followed by a default return. It is
not the original Java control flow and it is not compiled. The point is to make
every module method readable without inventing unobserved behavior.

The raw evidence is still in `source/native_map/` and `source/native_lift/`.
"""
    open(os.path.join(OUT, "README.md"), "w", encoding="utf-8").write(readme)
    print(json.dumps(stats, indent=2))


if __name__ == "__main__":
    main()
