#!/usr/bin/env python3
"""Clean the mechanical native lift.

- self -> this (and null comparisons)
- add a compact semantic-IR line under every native EA header
- add a pointer to the per-module semantic report
- remove local declarations that are never referenced in their method block
"""
from __future__ import annotations

import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))  # build/source
STEP2 = os.path.abspath(os.path.join(ROOT, "..", "..", "step2_native"))
IR_PATH = os.path.join(STEP2, "ir", "methods.jsonl")
READABLE_PATH = os.path.join(STEP2, "cache", "readable.json")
LIFT_DIR = os.path.join(ROOT, "native_lift", "a")
REPORT = os.path.join(ROOT, "reports", "NATIVE_LIFT_CLEANUP.md")
STATS = os.path.join(ROOT, "native_lift_cleanup.json")

DECL_RE = re.compile(r"^\s*(?:long|int|float|double|short|byte|char|boolean|Object|String)\s+([A-Za-z_]\w*);\s*$")
EA_RE = re.compile(r"// native EA: (0x[0-9a-fA-F]+)")
CONF_RE = re.compile(r"// lift confidence: (\w+)")


def compact(items, limit=6):
    out = []
    seen = set()
    for x in items or []:
        if x is None:
            continue
        s = str(x)
        if s in seen:
            continue
        seen.add(s)
        out.append(s)
    if len(out) > limit:
        return ", ".join(out[:limit]) + f" ... (+{len(out)-limit})"
    return ", ".join(out)


def ir_line(r):
    bits = []
    if r.get("jni"):
        bits.append("jni=[" + compact([j.get("name") for j in r["jni"]], 7) + "]")
    if r.get("fields"):
        bits.append("fields=[" + compact([f"{f.get('owner')}.{f.get('name')}:{f.get('desc')}" for f in r["fields"]], 5) + "]")
    if r.get("methods"):
        bits.append("methods=[" + compact([f"{m.get('owner')}.{m.get('name')}{m.get('desc')}" for m in r["methods"]], 5) + "]")
    if r.get("classes"):
        bits.append("classes=[" + compact([c.get("name") for c in r["classes"] if c.get("name")], 5) + "]")
    if r.get("strings"):
        vals = [s for s in r["strings"] if len(s) <= 60]
        if vals:
            bits.append("strings=[" + compact([repr(s) for s in vals], 4) + "]")
    sem = "full" if (r.get("jni") and r.get("fields") and r.get("methods")) else "partial"
    return f"// IR [{sem}/{r.get('confidence','?')}]: " + ("; ".join(bits) if bits else "no resolved operands")


def main():
    ir = {}
    with open(IR_PATH, encoding="utf-8") as f:
        for line in f:
            r = json.loads(line)
            ir[(r["cls"], r["ea"].lower())] = r
    readable = json.load(open(READABLE_PATH, encoding="utf-8"))
    readable_by_cls = {k: v for k, v in readable.items()}

    files = sorted(os.listdir(LIFT_DIR))
    total_before = 0
    total_after = 0
    methods = 0
    selfs = 0
    removed_decls = 0
    annotated_files = 0
    for n, name in enumerate(files, 1):
        if not name.endswith(".java"):
            continue
        path = os.path.join(LIFT_DIR, name)
        text = open(path, encoding="utf-8").read()
        total_before += len(text)
        original = text

        # self -> this
        before_self = len(re.findall(r"\bself\b", text))
        selfs += before_self
        text = re.sub(r"\bself\s*!=\s*0\b", "this != null", text)
        text = re.sub(r"\bself\s*==\s*0\b", "this == null", text)
        text = re.sub(r"\bif\s*\(\s*self\s*\)", "if (this != null)", text)
        text = re.sub(r"\bif\s*\(\s*!\s*self\s*\)", "if (this == null)", text)
        text = re.sub(r"\bself\b", "this", text)

        # class-level semantic report pointer
        cls = None
        m = re.search(r"^// Recovered native class ([^\s]+)", text, re.M)
        if m:
            cls = m.group(1)
        info = readable_by_cls.get(cls) if cls else None
        if info and "semantic report:" not in text:
            cat = info.get("category", "UNKNOWN")
            readable_name = info.get("readable") or info.get("module", "").replace(" ", "")
            rep = f"source/modules_semantic/{cat}/{readable_name}.md"
            # insert after the module line if possible
            text = text.replace(
                f"// module: {info.get('module')}",
                f"// module: {info.get('module')}\n// semantic report: {rep}",
                1,
            )
            annotated_files += 1

        # split into native method blocks and annotate / clean
        lines = text.splitlines(keepends=True)
        out_lines = []
        i = 0
        while i < len(lines):
            line = lines[i]
            m = EA_RE.search(line)
            if not m:
                out_lines.append(line)
                i += 1
                continue
            ea = m.group(1).lower()
            # gather the block until the next native EA header
            j = i + 1
            while j < len(lines) and not EA_RE.search(lines[j]):
                j += 1
            block = lines[i:j]
            methods += 1
            r = ir.get((cls, ea)) if cls else None
            if r:
                # insert IR line after lift confidence line, if not already present
                if not any("// IR [" in x for x in block):
                    insert_at = None
                    for k, x in enumerate(block):
                        if CONF_RE.search(x):
                            insert_at = k + 1
                            break
                    if insert_at is None:
                        insert_at = 1
                    indent = re.match(r"^(\s*)", block[insert_at - 1]).group(1)
                    block.insert(insert_at, indent + ir_line(r) + "\n")
                # remove unused local declarations
                counts = {}
                for x in block:
                    for dm in re.finditer(r"\b([A-Za-z_]\w*)\b", x):
                        counts[dm.group(1)] = counts.get(dm.group(1), 0) + 1
                kept = []
                for x in block:
                    dm = DECL_RE.match(x.rstrip("\n"))
                    if dm:
                        nm = dm.group(1)
                        if counts.get(nm, 0) <= 1:
                            removed_decls += 1
                            continue
                    kept.append(x)
                block = kept
            out_lines.extend(block)
            i = j

        text = "".join(out_lines)
        if text != original:
            open(path, "w", encoding="utf-8", newline="").write(text)
        total_after += len(text)
        if n % 100 == 0:
            print(f"  {n}/{len(files)} files ...", flush=True)

    stats = {
        "files": len(files),
        "methods_annotated": methods,
        "module_files_linked": annotated_files,
        "self_replaced": selfs,
        "unused_declarations_removed": removed_decls,
        "bytes_before": total_before,
        "bytes_after": total_after,
        "bytes_saved": total_before - total_after,
    }
    json.dump(stats, open(STATS, "w", encoding="utf-8"), indent=2)
    rep = f"""# Native lift cleanup

Generated by `source/tools/clean_native_lift.py`.

| Item | Value |
|---|---:|
| Files processed | {stats['files']} |
| Native methods annotated with semantic IR | {stats['methods_annotated']:,} |
| Module files linked to semantic reports | {stats['module_files_linked']} |
| `self` occurrences replaced with `this` | {stats['self_replaced']:,} |
| Unused local declarations removed | {stats['unused_declarations_removed']:,} |
| Bytes before | {stats['bytes_before']:,} |
| Bytes after | {stats['bytes_after']:,} |
| Bytes saved | {stats['bytes_saved']:,} |

Each native method now carries a compact line such as:

```text
// IR [full/high]: jni=[GetStaticLongField, GetObjectField, ...]; fields=[a/hX.q:La/rR;]; methods=[a/xC.W()V]
```

The IR line states whether the semantic record is `full` (JNI + field + method
operands resolved) or `partial`, and records the lift confidence. It is a
machine-derived annotation, not a claim of reconstructed control flow.
"""
    open(REPORT, "w", encoding="utf-8").write(rep)
    print(json.dumps(stats, indent=2))


if __name__ == "__main__":
    main()
