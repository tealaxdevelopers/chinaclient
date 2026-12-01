#!/usr/bin/env python3
"""Rewrite the CubeConverter nested jar's fabric.mod.json version inside
ViaFabricPlus jars (and any jar nesting them, e.g. the built cnclient jar)
so Fabric Loader stops warning about a non-SemVer git-hash version."""
import io
import json
import sys
import zipfile

CUBE_NAME_PART = "cubeconverter"
NEW_VERSION = "1.0.0"


def is_cube_jar(data: bytes) -> bool:
    try:
        zin = zipfile.ZipFile(io.BytesIO(data))
        if "fabric.mod.json" not in zin.namelist():
            return False
        meta = json.loads(zin.read("fabric.mod.json"))
        return CUBE_NAME_PART in str(meta.get("id", "")).lower()
    except Exception:
        return False


def patch_cube_jar(data: bytes) -> tuple[bytes, bool]:
    zin = zipfile.ZipFile(io.BytesIO(data))
    meta = json.loads(zin.read("fabric.mod.json"))
    if meta.get("version") == NEW_VERSION:
        zin.close()
        return data, False
    meta["version"] = NEW_VERSION
    out = io.BytesIO()
    with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as zout:
        for item in zin.infolist():
            content = zin.read(item.filename)
            if item.filename == "fabric.mod.json":
                content = json.dumps(meta, indent=2).encode("utf-8")
            zout.writestr(item, content)
    zin.close()
    return out.getvalue(), True


def process_jar_bytes(data: bytes, depth: int = 0) -> tuple[bytes, list[str]]:
    """Returns (possibly-new bytes, list of changed nested entry paths)."""
    if depth > 0 and is_cube_jar(data):
        patched, did = patch_cube_jar(data)
        return (patched, ["fabric.mod.json"]) if did else (data, [])

    try:
        zin = zipfile.ZipFile(io.BytesIO(data))
    except zipfile.BadZipFile:
        return data, []

    changed = []
    out = io.BytesIO()
    touched = False
    with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as zout:
        for item in zin.infolist():
            content = zin.read(item.filename)
            if item.filename.endswith(".jar") and depth < 4:
                new_content, sub = process_jar_bytes(content, depth + 1)
                if sub:
                    content = new_content
                    changed.extend(f"{item.filename}!{s}" for s in sub)
                    touched = True
            zout.writestr(item, content)
    zin.close()
    return (out.getvalue() if touched else data), changed


def process_file(path: str) -> None:
    with open(path, "rb") as f:
        data = f.read()
    new_data, changed = process_jar_bytes(data)
    if changed:
        with open(path, "wb") as f:
            f.write(new_data)
        print(f"PATCHED {path}")
        for c in changed:
            print(f"    - {c}")
    else:
        print(f"ok      {path}")


if __name__ == "__main__":
    for p in sys.argv[1:]:
        process_file(p)
