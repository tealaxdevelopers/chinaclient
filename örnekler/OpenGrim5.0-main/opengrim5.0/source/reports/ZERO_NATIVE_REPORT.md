# Grim 5.0 â€” Kuzi-style logic reconstruction for zero-native modules

## Scope

This tree contains clean, logic-bearing Java classes for the **51 Grim modules that have zero native methods**. The work is based on the exact-case class files in `payload/grim-client-5.0.jar`, the per-class CFR evidence, `source/modules_semantic`, the runtime settings dump and the clean `source/kuzi_style` API.

Only `source/evidence/java_modules/` was written. No existing source tree was modified.

## Result

| Metric | Value |
|---|---:|
| Zero-native modules covered | **51 / 51** |
| Module classes with recovered logic or selection logic | **50** |
| Modules with settings/lifecycle only (body unresolved) | **1** (`SwingAnimations`) |
| Java files in final tree | **102** (51 modules + 51 base/API files) |
| Supporting clean API classes | 49 (`grim.settings`, `grim.render`, `grim.game`, `grim.event`, `grim.util`; plus `Module`/`Category`) |
| `javac -Xlint:all` compile | **PASS** (0 errors, 0 warnings) |
| Reflection smoke test | **PASS** (51/51 modules instantiated, settings registered) |

Status definitions:

- **exact** â€” the body was read from the decompiled class and translated directly; only names/types were made clean.
- **inferred** â€” the body was reconstructed from decompiled control flow, call surface, settings and runtime evidence. Shader/geometry/prediction internals that live outside the module class are simplified through the clean render adapter.
- **unresolved** â€” settings and lifecycle are clean/exact, but the behaviour lives in a render/input hook that could not be recovered from the class file. No behaviour is invented.

## Important correction: case-collision recovery

The pre-existing `source/modules/<CATEGORY>/<Module>.java` tree contains wrong case variants for several modules. For example, `source/modules/VISUALS/BlockESP.java` is a native class with 22 native methods, while the actual module `a/Ug` (Block ESP) has zero native methods and a normal Java render/tick body. Windows case-insensitive extraction silently picked `a/UG`/another variant.

For this pass every zero-native class was re-extracted by its **exact zip entry path** and decompiled individually with CFR 0.152. That corrected the input for Block ESP and avoided the same failure mode for the rest of the set. The evidence files are kept under `_evidence/` only as working material and are removed from the final tree (see cleanup note).

## Per-module status

| # | Module | Category | Status | Recovered logic | Blocker / simplification |
|---:|---|---|---|---|---|
| 1 | Activity Radar | VISUALS | inferred | Per-chunk block-change counter, source position, area/source rendering, chat logging, clear-on-toggle | Exact chunk key/area data structures simplified; render is adapter-level |
| 2 | Ambience | VISUALS | inferred | Time presets/custom value, weather override, fog mode/colour/range, particles group | Fog/particle post-processing belongs to the render pipeline |
| 3 | Anti Blind | VISUALS | exact | Darkness look-vector offset (`Low Shield`), Disable effect predicates | Overlay suppression is queried by client mixins |
| 4 | Arrows | VISUALS | inferred | 2D edge arrows, friend colour, radius/size, filter group | Screen projection is an adapter method |
| 5 | Aspect Ratio | VISUALS | exact | Preset ratio selection (`16:9`, `16:10`, `4:3`) and custom ratio | None |
| 6 | Base Finder | VISUALS | inferred | Chunk evidence scan (placed/growth/mobs/activity), sensitivity threshold, marker/tracer/overlay/detail rendering | Original multi-scan scheduler and marker data model reduced to one scanner |
| 7 | Block ESP | VISUALS | inferred | Block-id filter, range search, per-chunk cache, outline boxes | Corrected `a/Ug` case variant; original async scan engine simplified |
| 8 | Chams | VISUALS | inferred | Entity filter, hide-original flag, effect selection and colour resolution | Shader bodies live in the render pipeline |
| 9 | China Hat | VISUALS | inferred | Self/friend/other selection, hat colour, bloom settings | Hat geometry and bloom simplified |
| 10 | Circle ESP | VISUALS | inferred | Ground circle, animation, scale, style, filter group | Texture sampling simplified |
| 11 | Entity ESP | VISUALS | exact | Outline/fill layers, friend colours, target-hitbox expansion, `Filled` pass | None |
| 12 | Firework Spots | VISUALS | inferred | Firework-spawn capture, expiry, quantity limit, marker render | Firework entity type check is name-based in the adapter |
| 13 | Friend Indicator | VISUALS | exact | Friend lookup, head marker at configured height | None |
| 14 | Glow | VISUALS | exact | Entity-id predicate and shared visual filter | Actual glow flag is consumed by a client mixin |
| 15 | Hand Chams | VISUALS | inferred | Effect/colour/mode selection, item-colour flag, post effects | First-person hand matrix and shader submission are in a hook |
| 16 | Health Indicators | VISUALS | exact | Debug-HUD guard, player filter, hearts-per-row rendering, ignore-walls flag | Text renderer is an adapter |
| 17 | Hole ESP | VISUALS | inferred | 1x1/2x1 hole scan, floor/side material classification, colours, box/fade modes | Original hole cache and quad renderer simplified |
| 18 | Jump Circle | VISUALS | inferred | Jump detection, ring spawn, expand/fade, glass style settings | Dome/glass render simplified |
| 19 | Leak ESP | VISUALS | inferred | Storage/spawner/light scan, hidden test, visible/hidden/light colours, tracers/labels | Original chunk multi-scan and light-engine integration reduced |
| 20 | Logout Spots | VISUALS | inferred | Leave capture, join removal, login notification, box/label render | Refresh timer/clear keybind are exposed but input hook is external |
| 21 | Nametags | VISUALS | inferred | Name/health/absorption/distance lines, friend colour, background, scale, connected line | 2D text/measurement is adapter-level |
| 22 | Outlines | VISUALS | inferred | Filtered entity outline, colour modes, brightness/glow/saturation settings | Glow/bloom shader pass is external |
| 23 | Particles | VISUALS | inferred | Ambient particle emission, physics Fly/Drop, amount/scale/colour | Particle shape/atlas rendering simplified to spheres |
| 24 | Pop Chams | VISUALS | inferred | Death ghost capture, fly speed, fade timeout, effect colour | Shader/model ghost rendering simplified to a box |
| 25 | Predictions | VISUALS | inferred | Projectile classification, trajectory simulation, line/label render | Exact entity/projectile class mapping is adapter-level |
| 26 | Shield Status | VISUALS | exact | Using/enabled/disabled colour state, only-self filter | None |
| 27 | Skeleton ESP | VISUALS | exact | Entity filter and delegated skeleton render (bone layout in adapter) | Bone renderer is a clean adapter |
| 28 | Soul Effects | VISUALS | inferred | Death burst, particle count/duration/dispersion, colour/fade | Soul particle texture pipeline simplified |
| 29 | Sound ESP | VISUALS | exact | Sound spot capture, max distance, expiry, quantity trim, labels | None |
| 30 | Swing Animations | VISUALS | unresolved | Action setting and lifecycle only | Original body forwards `M3.i`/`M3.x` to a hand-render hook; state machine did not survive decompilation |
| 31 | Target ESP | VISUALS | inferred | Target-only render, mode shapes, hurt colour, visibility/ignore-walls | Soul/ghost/crystal/wave shaders simplified to geometry primitives |
| 32 | Tracers | VISUALS | inferred | Entity filter, head/chest/legs/feet anchor, friend colour, line width | CFR failed the original render switch; reconstructed from settings/call surface |
| 33 | Trails | VISUALS | inferred | Position sampling, length/fade, ribbon vs particles, self/friend/other selection | Model sampling and bloom simplified |
| 34 | Trajectories | VISUALS | inferred | Held-projectile simulation, drag/gravity, impact box, line colour | Item-to-projectile speed table inferred from vanilla constants |
| 35 | Trap ESP | VISUALS | inferred | Entity-type scan, distance clustering, minimal count, cluster boxes | Cluster algorithm simplified to greedy grouping |
| 36 | Tunnel ESP | VISUALS | inferred | Horizontal tunnel and vertical shaft runs, min length, height range, shape selection | Chunk-section engine simplified to bounded scan |
| 37 | 2D ESP | VISUALS | inferred | World-to-screen projection, 2D outline/fill, shared filter | Projection adapter |
| 38 | XRay | VISUALS | inferred | Selected-block/water/lava visibility test, chunk rebuild hooks, opacity | Chunk mesh rebuild is adapter-level |
| 39 | Teams | CLIENT | exact | Scoreboard team/colour comparison, teammate set, static team-check flag | Scoreboard is modelled through player team fields |
| 40 | Transactions | CLIENT | inferred | Enabled guard, incoming transaction packet capture, bounded history | Exact transaction packet class/action-id mapping not recovered |
| 41 | Protect | CLIENT | inferred | Text/skin protection selections, name replacement decisions | Original string-rewrite body heavily obfuscated; decisions preserved |
| 42 | Clutch | MOVEMENT | inferred | Fall/damage/backwards activation, block slot selection, placement below feet, switch-back | Rotation/prediction engine unresolved; interaction is adapter-level |
| 43 | Fast Accel | MOVEMENT | inferred | Ground-only horizontal acceleration, weapon/damage conditions | Original movement event body partially recovered |
| 44 | Scaffold | MOVEMENT | inferred | Auto-block selection, delay/min-distance gates, placement below player | Large prediction/eagle/sprint-control engine unresolved |
| 45 | Speed | MOVEMENT | inferred | Ground/jump/fall multiplier, power impulse, yaw offset, mode selection | Collision/target prediction internals simplified |
| 46 | Sprint | MOVEMENT | inferred | Motion range, chance, stop-on ground/air, hurt-motion window, keep-sprint | Collision/blindness/hunger ignore hooks are external |
| 47 | Anti Invisible | PLAYER | exact | Invisible-entity set refresh, filter, opacity accessor | Render mixin uses the set |
| 48 | Custom Camera Distance | PLAYER | exact | Distance and No Clip accessors | Camera mixin consumes them |
| 49 | Full Bright | PLAYER | inferred | Gamma/Effect/Dynamic modes, cave check, gamma restore | Night-vision effect application is a mixin |
| 50 | Nuker | PLAYER | inferred | Shape/range block collection, block filter, fluid avoidance, FOV limit, break interaction | Mining-speed/rotation internals simplified |
| 51 | Auto Drain | COMBAT | inferred | Drain-block/fluid scan, bucket slot selection, switch-back | Exact steal/cancel semantics and packet timing simplified |

Totals: **12 exact**, **38 inferred**, **1 unresolved**.

## What was preserved from the artifact

- **Every setting** from the clean Kuzi surface: label, type, default, bounds/step, group parent and option list.
- **Real class names and descriptions** from `mapping/modules.csv`.
- **Recovered control flow** where the decompiled body was readable: entity filters, colour-state decisions, scan ranges, timeouts, quantity limits, friend/team handling, lifecycle resets.
- **Actual method/field semantics** recovered from exact-case CFR output, including the corrected Block ESP class.
- **Kuzi-style API**: `Module` base with `super(...)` + `registerSettings(...)`, `onEnable`/`onDisable`/`onWorldLeave`/`onTick`, and `onRender(RenderContext, tickDelta)` as the render callback.

## Adapter layer

The modules use a small clean API under `grim/` so the recovered logic is readable and compiles without the obfuscated client:

- `grim.modules.Module`, `Category`;
- `grim.settings.*` â€” the Kuzi setting types plus value accessors;
- `grim.render.*` â€” `RenderContext`, `Box`, `Vec3d`, `ScreenPos`, `SkeletonRenderer`;
- `grim.game.*` â€” `MinecraftClient`, `World`, `Entity`, `LivingEntity`, `PlayerEntity`, `BlockPos`, `BlockState`, `Blocks`, `ItemStack`, `InteractionManager`, `TargetManager`, `FriendManager`, `TeamManager`;
- `grim.event.*` â€” sound/block/packet/chat events;
- `grim.util.*` â€” filter, colour, rotation, math and timer helpers.

The adapter is deliberately thin. It is not claimed to be the original client API; it is the clean boundary through which the recovered module logic is expressed.

## Validation

```text
javac -Xlint:all -d _build/classes <all non-evidence .java files>
=> PASS (0 errors, 0 warnings)

java -cp _build/classes Smoke
=> OK 51/51 modules instantiated
```

The compile includes all 51 module classes and all 49 support classes. `Smoke.java` instantiates every module and verifies that `getSettings()` is populated (except the two modules that legitimately have no settings: `Teams`, `Transactions`).

## Unresolved / honest blockers

1. **Swing Animations** â€” the class only exposes `Edit Animation`; the actual state machine is `M3.i`/`M3.x` inside the hand-render hook. No behaviour was invented.
2. **Shader/geometry modules** (Chams, Hand Chams, Outlines, Pop Chams, Target ESP, China Hat, Jump Circle, Circle ESP, Soul Effects, Particles, Trails) â€” the recovered class bodies contain the selection, timing and colour decisions, but the actual shader/post-process/model pipeline is in native/render code outside the module class. These are marked inferred.
3. **Prediction/rotation engines** (Clutch, Scaffold, Nuker, Speed, Sprint, Fast Accel) â€” the setting semantics and high-level gates are recovered; the large internal prediction/rotation state machines are simplified and marked inferred.
4. **Transactions** â€” the exact transaction packet class and action-id mapping were not recoverable from the obfuscated class; the enabled guard and bounded capture are preserved.
5. **Protect** â€” text rewriting is present in the original but heavily obfuscated; the clean class preserves the protection selections and replacement decisions.
6. **Case collisions** â€” every zero-native class was re-extracted by exact zip entry path to avoid Windows case-insensitive mismatches. This corrected Block ESP; other modules were checked the same way.
7. **String decryption** â€” encrypted option labels that the runtime dump did not expose remain only as their clean setting labels. No decoder scaffolding is present in the output.

## Final cleanup

Build classes, smoke-test classes, CFR working copies and the extraction scripts are removed from the delivered tree. The final tree is:

```text
source/evidence/java_modules/
  REPORT.md
  grim/
    modules/{client,combat,movement,player,visuals}/*.java
    settings/*.java
    render/*.java
    game/*.java
    event/*.java
    util/*.java
```

