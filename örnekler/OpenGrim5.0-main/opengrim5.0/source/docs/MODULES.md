# All-module clean logic tree

This is the canonical compileable logic tree for Grim Client 5.0.

| Area | Count |
|---|---:|
| Modules | **165** |
| Zero-native clean modules | 51 |
| Native modules semantically rewritten | 114 |
| HUD widgets | 21 (reference tree) |
| GUI screens | 46 (reference tree) |
| Hook/Mixin classes | 97 (reference tree) |
| Settings | 1,817 |

The 114 native modules were reconstructed from the recovered native call
graph, JNI operation traces, settings metadata, runtime entry/return data, and
the clean module surface. They are clean-room Java behavior, not mechanical
native lifts. Each file is marked `Confidence: inferred` unless the recovered
body was exact.

## Layout

```
source/src/main/java/grim/
  event/       packet, chat, sound, block-update events
  game/        player, entity, world, inventory, interaction adapters
  modules/
    client/    9 modules
    combat/    63 modules
    movement/  25 modules
    player/    29 modules
    visuals/   39 modules
  render/      render context, boxes, vectors, screen projection
  settings/    clean setting API
  util/        timers, math, color, rotation, visual filters
```

The clean module layout is the source of truth.

## Compile

No external dependencies are required; all game APIs are local adapters.

```powershell
.\compile.ps1
```

or from the project root:

```powershell
.\gradlew.bat compileCleanModules
```

`compileCleanModules` is part of `gradlew build`, so the project build fails if
any clean module stops compiling.

## Status

- 51 zero-native modules: recovered logic, 12 exact / 38 inferred / 1 unresolved.
- 114 native modules: semantic Java rewrite, inferred unless marked exact.
- The runnable recovery jar is unchanged; this tree is the readable logic
  reference and the compile gate for the source surface.
- Remaining exactness limits are documented in
  `source/reports/NATIVE_CLEAN_REWRITE.md`.


