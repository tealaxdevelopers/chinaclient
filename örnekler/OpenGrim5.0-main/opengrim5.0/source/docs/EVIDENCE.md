# Evidence tree (non-native)

Native evidence was removed from this deliverable; the clean native module
logic remains in `src/main/java`.

The clean Java source is in `source/src/main/java`. The evidence behind it is
kept here so the readable tree stays uncluttered.

| Tree | Purpose | Status |
|---|---|---|
| `recovered/modules/` | raw recovered module source | evidence |
| `recovered/hud/` | raw recovered HUD source | evidence |
| `recovered/gui/` | raw recovered GUI source | evidence |
| `recovered/hooks/` | raw recovered hook source | evidence |
| `hud_gui/` | 21 HUD + 46 GUI recovered logic classes | parse PASS; dependency blockers |
| `mixins/` | 97 hook/Mixin classes + support | 19 exact / 74 inferred / 4 unresolved |
| `java_modules/` | 51 zero-native module logic source | compile PASS |
| `pilot/` | Base Finder actual-logic pilot | compile PASS |
| `runtime/` | runtime traces and metadata | reference |

The historical rewrite contract is under `docs/historical/`.
