import os
import sys
import json
import shutil

ROOT_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
TOOLS_DIR = os.path.join(ROOT_DIR, "tools", "multiversion")
MANIFEST_PATH = os.path.join(TOOLS_DIR, "manifest.json")
STATE_PATH = os.path.join(ROOT_DIR, ".active-version")

def get_active_version():
    if os.path.exists(STATE_PATH):
        try:
            with open(STATE_PATH, "r", encoding="utf-8") as f:
                v = f.read().strip()
                if v:
                    return v
        except Exception:
            pass
    # Fallback to inspecting gradle.properties
    gradle_props = os.path.join(ROOT_DIR, "gradle.properties")
    if os.path.exists(gradle_props):
        try:
            with open(gradle_props, "r", encoding="utf-8") as f:
                for line in f:
                    if line.startswith("minecraft_version="):
                        val = line.split("=", 1)[1].strip()
                        if "26.1.2" in val:
                            return "26.1.2"
                        if "1.21.11" in val:
                            return "1.21.11"
        except Exception:
            pass
    return "26.1.2"

def main():
    if len(sys.argv) < 2:
        print("Usage: python switch.py <1.21.11 | 26.1.2> [--force]")
        sys.exit(1)

    target_ver = sys.argv[1].strip()
    force = "--force" in sys.argv

    if target_ver not in ("1.21.11", "26.1.2"):
        print(f"Error: Unknown target version '{target_ver}'. Valid options: 1.21.11, 26.1.2")
        sys.exit(1)

    if not os.path.exists(MANIFEST_PATH):
        print(f"Error: manifest.json not found at {MANIFEST_PATH}")
        sys.exit(1)

    with open(MANIFEST_PATH, "r", encoding="utf-8") as f:
        manifest = json.load(f)

    current_ver = get_active_version()
    if current_ver == target_ver and not force:
        print(f"Workspace is already set to {target_ver}.")
        sys.exit(0)

    print(f"Switching workspace from {current_ver} to {target_ver}...")

    src_dir = os.path.join(TOOLS_DIR, "versions", target_ver)
    if not os.path.isdir(src_dir):
        print(f"Error: Version store directory not found: {src_dir}")
        sys.exit(1)

    # 1. Handle version-exclusive files
    if target_ver == "1.21.11":
        # Remove 26.1.2-only files
        for rel_path in manifest.get("only_26_1_2", []):
            dest = os.path.join(ROOT_DIR, rel_path)
            if os.path.exists(dest):
                try:
                    os.remove(dest)
                except Exception as e:
                    print(f"Warning: could not remove {rel_path}: {e}")
    elif target_ver == "26.1.2":
        # Remove 1.21.11-only files
        for rel_path in manifest.get("only_1_21_11", []):
            dest = os.path.join(ROOT_DIR, rel_path)
            if os.path.exists(dest):
                try:
                    os.remove(dest)
                except Exception as e:
                    print(f"Warning: could not remove {rel_path}: {e}")

    # 2. Copy target version files into workspace
    copied_count = 0
    for root, dirs, files in os.walk(src_dir):
        # Generated Gradle output is never a source file; copying it also
        # breaks on Windows paths longer than MAX_PATH.
        dirs[:] = [d for d in dirs if d not in (".gradle", "build", ".idea")]
        for f in files:
            src_file = os.path.join(root, f)
            rel_file = os.path.relpath(src_file, src_dir)
            dst_file = os.path.join(ROOT_DIR, rel_file)
            os.makedirs(os.path.dirname(dst_file), exist_ok=True)
            shutil.copy2(src_file, dst_file)
            copied_count += 1

    # 3. Update state file
    with open(STATE_PATH, "w", encoding="utf-8") as f:
        f.write(target_ver + "\n")

    print(f"[OK] Successfully switched workspace to {target_ver} ({copied_count} files synchronized).")

if __name__ == "__main__":
    main()
