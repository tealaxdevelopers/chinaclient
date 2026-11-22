# Multi-Version Build System

Both Minecraft versions are built from a single `main` branch. Scripts copy the active version's files into the repository root, run Gradle there, then put the workspace back to its default.

## Version matrix

| Minecraft | Client version | Java | Fabric Loader | Fabric API | Output JAR |
| --- | --- | --- | --- | --- | --- |
| 26.1.2 (default) | `2.4.5` | 25 | 0.18.6 | `0.155.3+26.1.2` | `release/cnclient-fabric-2.4.5.jar` |
| 1.21.11 | `2.4.5-1.21.11` | 21 | 0.18.6 | `0.141.6+1.21.11` | `release/cnclient-fabric-2.4.5-1.21.11.jar` |

## Build commands

Build both versions, then restore the default workspace:

```powershell
# Windows
.\build-all.ps1
```

```bash
# Linux / macOS
./build-all.sh
```

Build a single version without restoring the default:

```powershell
# Windows
.\build-version.ps1 26.1.2
.\build-version.ps1 1.21.11
```

```bash
# Linux / macOS
./build-version.sh 26.1.2
./build-version.sh 1.21.11
```

Pass `-KeepVersion` to `build-all.ps1` to leave the workspace on 1.21.11 after the run.

## Layout

- `versions/1.21.11/` — sources and build config for Minecraft 1.21.11.
- `versions/26.1.2/` — sources and build config for Minecraft 26.1.2 (default).
- `manifest.json` — files shared by both versions, plus `only_26_1_2` / `only_1_21_11` lists.
- `switch.py` — copies a version's files into the repository root and records the active version in `.active-version`.

## How switching works

1. Version-exclusive files from the other version are removed from the root.
2. Every file in the target version's store is copied into the root. Generated `.gradle`, `build` and `.idea` directories are skipped.
3. `.active-version` is updated.

Edit version-specific code in `versions/<version>/`, not in the root while a different version is active. Changes to shared code must be applied to both trees to keep parity.

The root `README.md` is the shared README; keep `versions/26.1.2/README.md` identical to it.
