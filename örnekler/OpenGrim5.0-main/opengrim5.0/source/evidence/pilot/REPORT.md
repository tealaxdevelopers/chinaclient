# Base Finder clean-logic pilot

**Module:** Base Finder (`VISUALS`, id 178)  
**Original class:** `a.U2`  
**Pilot source:** `source/kuzi_logic/pilot/grim/logic/BaseFinder.java`  
**Status:** compiles cleanly against the local `source/kuzi_style` API; smoke-tested with a fake world. This is an executable clean reconstruction of the module's orchestration, evidence model and render decisions. It is **not** a byte-for-byte clone of the native `a.WJ` scanner; the remaining scanner gap is documented below.

---

## 1. Result summary

| Check | Result |
|---|---|
| `javac -Xlint:all` against `source/kuzi_style` settings/module API | **PASS**, 0 errors, 0 warnings |
| Settings count | 17 (2 groups + 15 leaves), matching `settings.csv` |
| Smoke test: scan, candidate ranking, nearest selection, HUD, render payload | **PASS** |
| Minecraft imports in the pilot | none (adapter interfaces only) |
| Files added under `source/kuzi_logic/pilot` | `grim/logic/BaseFinder.java`, `REPORT.md` |
| Other trees modified | none |

The pilot is deliberately self-contained: `WorldView`, `ChunkView`, `EntityView`, `Block`, `BlockChange`, `SeedTerrain` and `RenderSink` are the loader-facing boundaries. A Minecraft adapter supplies the data; the module owns the scan, evidence, ranking, height and render decisions.

---

## 2. Evidence used

| Input | Use |
|---|---|
| `source/modules/VISUALS/BaseFinder.java` | Recovered `a.U2` field/method surface, constructor setting graph, flow-flattened method bodies |
| `source/runtime/settings.csv` | Exact setting labels, kinds, defaults, bounds, option lists and current selections |
| `source/runtime/modules_enriched.csv` | Module id/category/subgroup/description |
| `source/runtime/decrypted_strings.csv` | `CFr`, `Sm`, `jw`, `d7` display strings and option labels |
| `source/native_lift/a/jw.java` | Recovered growth-enum weights |
| `source/hud/BaseFinderPanel.java` | Consumer contract: `finder.p()` = candidate list, `finder.D()` = selected candidate, `CFj.F()` = chunk key |
| `source/kuzi_style/src/main/java/grim/...` | Clean `Module`, `Category`, `Setting` types and style |
| `source/reports/KUZI_STYLE_AUDIT.md` | Style constraints and the prior stub-only state |

### Runtime trace caveat

`source/runtime_trace/observed.csv` contains no `Base Finder` rows. Its `a.u2` rows are **Safe Walk** (`MOVEMENT`), a different, lower-case class. The recovered module is the case-sensitive `a/U2.class` (49,925 bytes), and the 17 settings under `a.U2::*` match the recovered constructor exactly. The missing trace is therefore expected for this class, not evidence that the module is absent.

---

## 3. Exact settings ported

These are taken from `source/runtime/settings.csv`; the declarations in `BaseFinder.java` use the clean constructor shape `new XSetting(parent, label, ...)`.

| # | Label | Runtime kind | Clean type | Default | Bounds / options | Parent |
|---:|---|---|---|---|---|---|
| 1 | Tracers | group | `GroupSetting` | - | - | - |
| 2 | Width | slider_double | `SliderSetting` | 1.0 | 1.0..3.0 step 0.1 | Tracers |
| 3 | Overlay | group | `GroupSetting` | - | - | - |
| 4 | Outline | boolean | `BoolSetting` | true | - | Overlay |
| 5 | Custom Height | slider_double | `SliderSetting` | 64.0 | -64.0..320.0 step 1.0 | Overlay |
| 6 | Color | color | `ColorSetting` | `#8C52FFFF` | - | Overlay |
| 7 | Height | mode | `ModeSetting` | Ground | Player Level, Sea Level, Custom, Ground | Overlay |
| 8 | Markers | boolean | `BoolSetting` | true | - | - |
| 9 | Details | boolean | `BoolSetting` | true | - | - |
| 10 | Marker Color | color | `ColorSetting` | `#B45AFFFF` | - | - |
| 11 | Seed | text | `TextSetting` | `""` | placeholder: World seed, if known | - |
| 12 | Range | slider_double | `SliderSetting` | 32.0 | 4.0..64.0 step 1.0 | - |
| 13 | Growth | multi_keybind | `MultiKeybindSetting` | Kelp, Bee Nests, Cave Vines, Amethyst, Stems | options: Kelp, Bee Nests, Cave Vines, Vines, Amethyst, Stems | - |
| 14 | Sensitivity | slider_double | `SliderSetting` | 8.0 | 1.0..60.0 step 1.0 | - |
| 15 | Placed Blocks | multi_keybind | `MultiKeybindSetting` | all 12 | Rotated Deepslate, Raised Deepslate, Beehives, Crafted Blocks, Storage, Redstone, Deepslate Bricks, Spawners, Dug Shafts, Cobble Lines, Deep Obsidian, Deep Stairs | - |
| 16 | Mobs | multi_keybind | `MultiKeybindSetting` | all 4 | Wandering Traders, Pets, Named Mobs, Mob Crowds | - |
| 17 | Activity | multi_keybind | `MultiKeybindSetting` | Players, Dropped Items | options: Players, Dropped Items, Live Activity | - |

Notes:

- `Growth` has six options but only five selected by default (`Vines` is off). The original settings stub in `source/kuzi_style/.../BaseFinder.java` passed only the selected keys and therefore lost `Vines` as an option. The pilot keeps both `options()` and `selected()`.
- The original settings stub also truncated `Placed Blocks` before `Deep Obsidian` and `Deep Stairs`. The pilot restores all 12 options.
- `Live Activity` is an option inside `Activity`, not a top-level boolean. It is off by default (selected set is Players + Dropped Items).

### Setting value binding

The clean `grim.settings.*` classes are value-less reference shells. The pilot adds thin value-bearing subclasses (`BoundSlider`, `BoundBool`, `BoundColor`, `BoundMode`, `BoundText`, `BoundMultiKeybind`) that still extend the clean types. `BaseFinder.settings()` returns the 17 registered objects, and the bound types expose public `value()` / `set(...)` / `selected(...)` methods. When merging into a real client, replace these subclasses with the client's actual value-bearing setting implementation; the module logic reads through the same accessor names.

---

## 4. Recovered control flow and method mapping

| Recovered `a.U2` member | Clean pilot member | Status |
|---|---|---|
| `R()` | `onEnable()` | exact shape: reset + start cooldown |
| `W()` | `onDisable()` | exact shape: unregister/reset |
| `p(Object[])` | `resetState()` | exact: clear state and cooldown |
| `X(Y5)` | `onTick()` | exact orchestration; scan period inferred |
| `o(Object[])` | `updateSeed()` | exact seed parsing/reset shape |
| `Z(Object[])` | selection-set rebuild | exact option-to-enum mapping, folded into runtime `selected(...)` checks |
| `Y(Object[])` | `collectEvidence()` | exact entity/block-change orchestration; native density/scan body unavailable |
| `s(SI)` | `classifyEntity()` | exact entity order and weights |
| `H(long,d7)` | `ActivityKind.liveActivity()` | exact five-of-seven split |
| `h(Object[])` | `rebuildCandidates()` | exact score/sensitivity/sort shaping |
| `V(Object[])` | `updateSelection()` | gated by `Details`; distance metric inferred |
| `i(Object[])` | `resolveHeight()` | exact height-mode switch |
| `x(cC,J,Dw)` | `render(float, RenderSink)` | exact render decisions; sink primitives adapted |
| `g(Object[])` | box construction in `render` | exact min/max formula; animation simplified |
| `J(Object[])` | detail visibility in `render` | `Details` gates detail labels |
| `S(Object[])` | `resetState()` | exact: clear candidates, best, nearest, evidence |
| `t(Object[])` | `Candidate.chunkKey` comparison | exact identity by chunk key |
| `H(Object[])` | `parseSeed(String)` | exact: empty / long / `hashCode()` |

The original tick shape is preserved:

1. If disabled: clear and return.
2. Decrement the scan cooldown. On expiry: reset cooldown, apply seed changes, collect evidence.
3. Rebuild candidates from the current evidence map every tick.
4. Re-select the detail candidate and update HUD info.

`best` (`a.U2.h4`) is the highest-scoring candidate and feeds the tracer/HUD. `nearest` (`a.U2.D`) is the selected/detail candidate and feeds the overlay box. This split is visible in the original: `h()` assigns `h4 = clues.getFirst()` after sorting, while `X()` assigns `D = V(...)`.

---

## 5. Evidence model

### 5.1 Categories (`a.CFr`)

Exact display names from the decrypted constant pool:

| `CFr` | Clean `EvidenceType` | Display |
|---|---|---|
| `S` | `GROWN` | Lived In |
| `K` | `BUILT` | Build |
| `z` | `STASH` | Stash |
| `v` | `REDSTONE` | Redstone |
| `e` | `SPAWNERS` | Spawners |
| `o` | `DUG` | Dug Shaft |
| `b` | `MOBS` | Mobs |
| `n` | `ACTIVE` | Active |
| `W` | `CLUSTER` | Cluster |

`EvidenceType` declaration order matches `CFr`'s enum order, which matters for the `CFj.Y()` tie scan.

### 5.2 Entity clues (`a.U2.s`)

| Selected option | Condition | Category | Count | Weight | Status |
|---|---|---|---|---:|---|
| Wandering Traders | type is `minecraft:wandering_trader` or `minecraft:trader_llama` (`li.h` / `li.c`) | MOBS | 1 | 5.0 | exact bytecode |
| Pets | entity implements `zr` and `zr.Z()` is true | MOBS | 1 | 5.0 | exact bytecode/interface role |
| Players | entity implements `CEs` and is not the local player | ACTIVE | 1 | 4.0 | exact bytecode |
| Named Mobs | entity has a custom name (`SI.T()`) | MOBS | 1 | 3.0 | exact bytecode |
| Mob Crowds | living, non-player entity counter per chunk | MOBS | count | `count * 0.5` | **inferred threshold/weight** |
| Dropped Items | item entity with `y < 0.0` | ACTIVE | count | `count * 0.5` | **inferred condition/weight** |

`Mob Crowds` and `Dropped Items` are collected into the `JU`-equivalent counter map in `collectEvidence()`; their native `JU.k` conversion body was not recovered.

### 5.3 Growth clues (`a.jw`)

Weights are exact from `native_lift/a/jw.java`:

| `jw` | Option | Weight | Predicate status |
|---|---|---:|---|
| `d` | Kelp | 1.0 | age >= 20 (inferred threshold) |
| `v` | Bee Nests | 3.0 | honey_level == 5 (inferred) |
| `M` | Cave Vines | 0.5 | berries == true (inferred) |
| `S` | Vines | 0.5 | lowest vine block above ground (inferred) |
| `H` | Amethyst | 0.5 | amethyst cluster (inferred) |
| `y` | Stems | 3.0 | attached melon/pumpkin stem (inferred) |

A growth clue's count is the number of matching blocks in the chunk and its weight is `count * enumWeight`, matching the `C0x(CFr.S, jw.z(), round(density / jw.H()), density)` shape in the recovered `WJ.K(int,int,int,Set<jw>,List<C0x>)` helper.

### 5.4 Live activity (`a.d7`)

Exact labels and the recovered five-of-seven live filter:

| `d7` role | Clean `ActivityKind` | Label | Live? |
|---|---|---|---|
| `x` | `LIGHT_UPDATE` | light worked out again | yes |
| `B` | `BLOCK_CHANGE` | blocks changed lately | yes |
| `I` | `GROWTH` | plants ticked lately | yes |
| `Z` | `BLOCK_BREAK` | blocks broken out of sight | yes |
| `K` | `CONTAINER_OPEN` | containers opened | yes |
| `N` | `WORKED_LEFTOVER` | blocks gone while it stayed loaded | no |
| `r` | `TICKED_LEFTOVER` | plants grown while it stayed loaded | no |

Per-event weights (`1.0`, `2.0`, `3.0`, etc.) are inferred; the native `d7.t()` values are not recovered.

### 5.5 Placed-block clues (`a.Sm`)

The 12 user-selectable categories are exact. Their block predicates are inferred from the decrypted `Sm` descriptions; they are isolated in `PlacedRule` so an exact native predicate can replace one without touching the rest of the module.

| Option | `Sm` | Intended evidence | Predicate status |
|---|---|---|---|
| Rotated Deepslate | `m` | deepslate laid on its side | `axis != y` (inferred) |
| Raised Deepslate | `a` | deepslate above its generation layer | `y >= 0` (inferred) |
| Beehives | `A` | crafted beehives | `minecraft:beehive` (inferred) |
| Crafted Blocks | `U` | shulkers, beacons, anvils, mineral blocks | set of crafted/mineral blocks (inferred) |
| Storage | `G` | chests, barrels or hoppers | exact block set from description (inferred as a rule) |
| Redstone | `N` | redstone parts | broad redstone component set (inferred) |
| Deepslate Bricks | `o` | deepslate somebody cut | bricks/tiles/polished/chiseled (inferred) |
| Spawners | `d` | spawners somebody placed | `spawner`, `trial_spawner` (inferred) |
| Dug Shafts | `t` | hand-dug shafts | ladder/scaffolding/torch over an air column (heuristic) |
| Cobble Lines | `z` | cobblestone laid in lines underground | horizontal 3-block run below surface (heuristic) |
| Deep Obsidian | `l` | obsidian below height 20 | obsidian/crying obsidian at `y < 20` (inferred) |
| Deep Stairs | `F` | stairs below height 0 | any `_stairs` at `y < 0` (inferred) |

Two further `Sm` values are not user-selectable:

- `n` MISPLACED_DEEPSLATE is added only when the Seed text is non-empty. The pilot exposes `SeedTerrain.expectedStone(x,y,z,seed)`; without an oracle it does not fabricate hits.
- `c` MOVED_AMETHYST is controlled by the Growth/Amethyst option in `a.U2.Z`, not by a Placed Blocks option. The pilot implements it as an amethyst block with no budding amethyst within 3 blocks.

### 5.6 Candidate math

These are exact from `a.CFj`/`a.C0x`:

- one candidate per chunk (`CFj.Qo/QR` are chunk coordinates);
- `score = sum of evidence weights` (`CFj.V`);
- candidate discarded when `score < Sensitivity`;
- candidates sorted by score descending;
- `alpha = clamp((score - sensitivity) / (sensitivity * 3), 0, 1)` (`CFj.C`);
- `categoryShare(type) = typeWeight / totalWeight` (`CFj.c`);
- dominant category is the highest-weight type; a tie produces `null` and renders as `"Mixed"` (`CFj.Y`/`CFj.v`);
- tie icon is `"magnifyingglass"` (`CFj.l`);
- centre is `chunkX * 16 + 8`, `chunkZ * 16 + 8` (`CFj.I`/`CFj.g`);
- y-range text is `min` or `min..max` (`CFj.O`);
- chunk key is `ChunkPos.asLong` layout: `(z << 32) | (x & 0xFFFFFFFF)`.

---

## 6. Height and render logic

### Height modes (`a.Ah.S`)

| Mode | Result | Status |
|---|---|---|
| Ground | scanner surface height at candidate x/z | exact branch |
| Sea Level | `63.0` | exact constant |
| Custom | Custom Height slider | exact branch |
| Player Level | `floor(playerY)` | exact branch |

The original `i(CFj)` calls `R.S(this.s, WJ.h(candidate.F(), floor(this.s)))`; the pilot replaces `WJ.h` with `WorldView.surfaceY(x,z)` and uses `playerY` for the player-level branch.

### Render decisions (`a.U2.x`)

| Setting | Effect | Status |
|---|---|---|
| Tracers/Width | line from camera toward `best` | exact decision; sink primitive adapted |
| Markers | emit a marker per candidate using Marker Color | exact decision |
| Details | gate the selected candidate, detail box and labels | inferred from `hB` branch in `V`/`J` |
| Overlay/Color | line, overlay and box color | exact value |
| Overlay/Outline | box outline flag | exact value |
| Overlay/Height | vertical target for tracer/markers/box | exact modes |

Box vertical range follows `a.U2.g`: `min(structureMin, resolvedHeight)` through `max(structureMax + 1, resolvedHeight)`. The structure min/max is the `a.vl` record; the pilot records it from placed-block evidence positions and exposes `hasBounds()`.

---

## 7. Exact / inferred / unresolved

### Exact

- Module identity, category, description, 17 settings and their defaults/bounds/options/selection from the runtime dump.
- Entity clue branch order, categories, counts and weights 5/5/4/3. The concrete `li.h`/`li.c` entity IDs, `zr.Z()` = tamed and `SI.T()` = custom name are inferred from the interface roles.
- Growth enum weights 1.0/3.0/0.5/0.5/0.5/3.0 and the six option labels.
- `CFr` category display names and enum order.
- `d7` labels and the five live-activity cases.
- `Seed` parsing (`trim`, empty, `parseLong`, `hashCode` fallback).
- Score, sensitivity filter, descending sort, alpha, category share, dominant-tie handling, chunk centre, y-range text and chunk key.
- Height modes and the 63.0 sea-level constant.
- `best` vs `nearest` split and the tracer/box assignment.
- The original marker-iteration path converts `Range` to blocks with `Range * 16`; the pilot applies the same range as a chunk-radius candidate filter.
- No decoder/reflection/native declarations remain in the readable module.

### Inferred

| Item | Why inferred |
|---|---|
| Scan interval 20 ticks | The reset constant is encrypted behind `BaseFinder.b("r", 20937, ...)`; 20 is the readable one-second default. |
| `li.h` / `li.c` entity IDs | The branch is exact (Wandering Traders checks two entity types), but the exact registry IDs are inferred as wandering trader and trader llama from the option semantics. |
| `zr.Z()` = tamed, `SI.T()` = custom name | Interface roles are inferred from the surrounding Pets/Named Mobs branches. |
| `PlacedRule` predicates and weights | `Sm` descriptions are decrypted, but the exact native block predicates and per-category weights are inside `a.WJ.v`/`a.Sm` native bodies. |
| Growth thresholds | Enum descriptions are known; exact age/berry/support thresholds are not. |
| Mob Crowd threshold 4 and weight 0.5 per mob | `a.JU` conversion is native. |
| Dropped Item condition `y < 0` and weight 0.5 per item | `a.JU` conversion is native; `SI.a()` role is inferred. |
| Live-activity weights | `a.d7.t()` values are native. |
| Nearest selection by Euclidean distance | `a.vU.N` is native. Details gating is read from the `hB` branch, but the distance metric is a readable substitute. |
| Marker icons, label formatting, compass arrow | `CFr.L()` icon names and `CFj.A(mz)` direction helper are not recovered. |
| Render primitive shapes/box width | `a.BW` is a renderer helper; the pilot emits equivalent data through `RenderSink`. |
| Simple block predicates for natural-vs-placed cases (`spawner`, `beehive`, deepslate) | The native scanner may use additional chunk/history context; the pilot uses readable state predicates. |
| `range` rounded with `Math.round` | The original passes `bN.c()` (int); rounding matches the recovered integer width shape. |

### Unresolved / remaining blockers

| Blocker | Impact |
|---|---|
| Native `a.WJ.K(...)` candidate scanner | This is the core base-detection body. The pilot implements the readable per-chunk evidence scan and the exact candidate shaping, but cannot claim byte-identical base detection. |
| Native `a.WJ.v(...)` structure extraction (`a.vl`) | Exact building bounds / structure classification are unavailable; the pilot derives bounds from placed evidence. |
| Native `a.WJ.h(...)` ground-height sampling | Replaced by `WorldView.surfaceY`; the adapter must provide the same terrain height. |
| Native `a.WJ.S(...)`, `a.WJ.X(...)`, `a.WJ.J(...)` | Chunk eligibility, seed cache and post-filter details are unrecovered. |
| Native `a.Gn` density terrain model | Used for deepslate/worldgen comparisons; `MISPLACED_DEEPSLATE` is behind `SeedTerrain`. |
| Native `a.H6` block tracker | The pilot accepts a drained `BlockChange` list; the real event stream must be adapted. |
| Native `a.JU` counters | Mob-crowd/dropped-item thresholds and weights are inferred. |
| Native `a.vU.N` distance | Nearest selection is Euclidean, not the original metric. |
| Encrypted integer table `BaseFinder.b("r", 20937, ...)` | Scan period remains inferred until the table is decrypted or observed. |
| Native `CFr.L()` icon strings | Non-tie marker icons are inferred. |
| Renderer `a.BW` | `RenderSink` is an adapter, not the original draw call. |

---

## 8. Compile validation

Command used (generated output went to a temporary build directory, removed afterwards):

```powershell
$settings = Get-ChildItem source\kuzi_style\src\main\java\grim\settings\*.java | ForEach-Object FullName
javac -Xlint:all -d <temp> $settings `
  source\kuzi_style\src\main\java\grim\modules\Module.java `
  source\kuzi_style\src\main\java\grim\modules\Category.java `
  source\kuzi_logic\pilot\grim\logic\BaseFinder.java
```

Result:

```text
exit code 0
0 errors
0 warnings
```

Settings dump from the compiled module:

```text
count=17
GroupSetting        | Tracers
BoundSlider         | Width          | parent=Tracers
GroupSetting        | Overlay
BoundBool           | Outline        | parent=Overlay
BoundSlider         | Custom Height  | parent=Overlay
BoundColor          | Color          | parent=Overlay
BoundMode           | Height         | parent=Overlay
BoundBool           | Markers
BoundBool           | Details
BoundColor          | Marker Color
BoundText           | Seed
BoundSlider         | Range
BoundMultiKeybind   | Growth
BoundSlider         | Sensitivity
BoundMultiKeybind   | Placed Blocks
BoundMultiKeybind   | Mobs
BoundMultiKeybind   | Activity
```

Smoke test (fake chunk with 20 chests, 4 redstone blocks, one block-change event and one other player):

```text
candidates=1 score=42.0 title=Stash evidence=3 bounds=true
tracers=1 markers=1 boxes=1 overlays=1
OK
```

The smoke test verified: non-empty candidate list, score above Sensitivity, nearest selection, HUD info, one tracer, markers, one detail box and overlay emission, and full state clear on `onDisable()`.

---

## 9. Integration notes

1. Implement `BaseFinder.WorldView` on the client side:
   - `playerX/Y/Z()`, `tick()`, `worldSeed()`, `surfaceY(x,z)`;
   - `loadedChunks()` with `ChunkView.blocks()` returning **non-air** `BlockEntry`s;
   - `loadedEntities()` with the `EntityView` flags;
   - `blockAt(x,y,z)` for neighbour/property checks;
   - `drainBlockChanges()` fed by the client's block tracker (`a.H6`/`a.QC` equivalent).
2. Implement `RenderSink` with the client's world renderer. The module emits world-space tracer, marker, box and overlay data; it does not call renderer internals.
3. Register `BaseFinder` with the module manager and call `bindWorld(world)` when joining a level, `unbindWorld()`/`onWorldLeave()` when leaving.
4. Bind the 17 settings through `settings()` / the bound setting objects. Replace `Bound*` with the production setting implementation when merging.
5. If the exact native scanner is later lifted, replace `PlacedRule`/`GrowthRule` predicates and `collectEvidence()`'s per-chunk scan with the recovered `a.WJ.K` calls; the surrounding candidate math, height modes, selection and render logic can stay.

---

## 10. Scaffolding removed

The readable module no longer contains:

- `rec.support.NativeMember` `c(...)`/`a(...)` decoder wrappers;
- `BaseFinder.b("r", ...)` encrypted integer/string constants where the runtime tables are already decrypted;
- `CallSite`, `BaseFinder.d("u", ...)` anti-tamper branches and their synthetic `NumberFormatException`/`MatchException` wrappers;
- `N9.N(int[])` setting-key arrays and reflection/native accessor scaffolding;
- flow-flattened `Object[]` parameter plumbing (replaced by typed method parameters and records);
- renamed/duplicated fields (`groupSetting`..`groupOption25`, `KillAura`, `WTap`, `Criticals`, etc.) replaced by names tied to their recovered roles;
- unrecoverable `throw new IllegalStateException("Decompilation failed")` bodies replaced with either a readable implementation or a documented port boundary.

It intentionally does **not** pretend that the unrecovered native scanner was decompiled. The untouched sources remain under `source/modules`, `source/modules_semantic`, `source/native_map` and `source/native_lift`.

---

## 11. Files that ship

- `source/kuzi_logic/pilot/grim/logic/BaseFinder.java`
- `source/kuzi_logic/pilot/REPORT.md`

Temporary compilation output, test harnesses and logs under `source/kuzi_logic/pilot/build` were removed after validation.
