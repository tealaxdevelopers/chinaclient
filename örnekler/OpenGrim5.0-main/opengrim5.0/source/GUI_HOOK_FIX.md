# GUI + Hooks structural repair

- Date: 2026-11-08
- Scope: `final_source/gui/**` and `final_source/hooks/**`
- Not touched: `modules/**`, `hud/**`, `native_map/**`, `build/**`
- Minecraft was not launched.

## Result summary

| Check | Before | After |
|---|---:|---:|
| GUI Java files | 46 | 46 |
| Hook Java files | 97 | 97 |
| Files with negative brace depth | 14 (hooks) | **0** |
| Files with unclosed braces | 0 | 0 |
| Invalid sealed permitted subclasses | 11 | **0** |
| Duplicate method signatures in GUI | 3 reported (+2 found) | **0** |
| Additional duplicate method signature in hooks (`a/Li.S(Object[])`) | 1 | **0** |
| Cross-tree duplicate fully-qualified class | 1 (`a.Li`) | **0** |
| Case-only class-name pairs retained | 2 | 2 (separate directories) |
| Hook unrecovered bodies marked `UnsupportedOperationException("not recovered")` | 0 | 3 |
| Hook `LambdaMetafactory` pseudo-calls | 5 | 2 (both legitimate) |
| GUI `javac` errors | not recorded in QA | 692 semantic, **0 syntax/duplicate/sealed** |
| Hook `javac` errors | 2,319 (from `FINAL_QA.md`) | 1,294 (illegal names / CFR switch maps / catch artifacts) |

The GUI tree is structurally valid; its remaining `javac` errors are missing support
types because the delivered GUI directory is only the 46-file reference slice.
The hook tree is no longer structurally broken by mismatched braces, but it is still
reference-only because of obfuscated method names and CFR control-flow artifacts.

## 1. GUI sealed hierarchy (11 fixes)

The sealed bases already declared their permitted subclasses. Every permitted
subclass now carries `final`, because no further subclass exists in the source tree.

| Base | Permitted subclass | File | Modifier added |
|---|---|---|---|
| `HQ` | `HO` | `gui/HO.java` | `final` |
| `HG` | `LE` | `gui/LE.java` | `final` |
| `LF` | `LP` | `gui/LP.java` | `final` |
| `LF` | `Lu` | `gui/Lu.java` | `final` |
| `LN` | `L0` | `gui/widgets/L0.java` | `final` |
| `LN` | `LJ` | `gui/LJ.java` | `final` |
| `LZ` | `L2` | `gui/L2.java` | `final` |
| `LZ` | `Lt` | `gui/Lt.java` | `final` |
| `LZ` | `Lv` | `gui/Lv.java` | `final` |
| `HQ` | `LA` | `gui/LA.java` | `final` |
| `HQ` | `LM` | `gui/LM.java` | `final` |

`HQ`, `HG`, `LF`, `LN` and `LZ` remain `sealed`; `LA` and `LM` are direct
permitted subclasses of `HQ` and are now `final`.

## 2. Duplicate method signatures (3 reported + 2 found)

The less-used overload in each pair was renamed. No call sites for the renamed
overloads existed in the GUI tree, so there were no internal references to update.
A full-class scan found two more return-type-only collisions that the QA list did
not mention; they are fixed the same way.

| Class | Original collision | Rename | Retained overload |
|---|---|---|---|
| `gui/OB.java` | `boolean a()` / `float a()` | `boolean a()` -> `isEmpty()` (line 197) | `float a()` (Y position, line 347) |
| `gui/LiGui.java` (was `Li.java`) | `Object m(Object)` / `boolean m(Object)` | `boolean m(Object)` -> `mFlag(Object)` (line 217) | `Object m(Object)` (line 174) |
| `gui/ru.java` | `void N(Object[])` / `Lu N(Object[])` | `Lu N(Object[])` -> `NIcon(Object[])` (line 249) | `void N(Object[])` (line 244, used by `r()`) |
| `gui/II.java` | `void q(Object[])` / `ln q(Object[])` | `ln q(Object[])` -> `qLayout(Object[])` (line 148) | `void q(Object[])` (line 132) |
| `gui/ru.java` | `b1 Y(Object[])` / `void Y(Object[])` | `b1 Y(Object[])` -> `YPage(Object[])` (line 272) | `void Y(Object[])` (line 278) |

All five classes now pass `javac` name/duplicate checking; no remaining
`already defined` diagnostics were produced.

A full scan also found one return-type-only collision in the hook tree:
`hooks/a/Li.java` had `void S(Object[])` and `Runnable S(Object[])`. The void
variant is now `SAvatar(Object[])` (line 312), and its single call site was
updated to `Li.SAvatar(...)` (line 268). The `Runnable S(Object[])` variant keeps
the original name and its two call sites.

## 3. Cross-tree duplicate `a.Li`

- Kept the hook class: `final_source/hooks/a/Li.java` (package `a`, class `Li`).
- Renamed the GUI facade: `final_source/gui/Li.java` -> `final_source/gui/LiGui.java`.
  - `public class Li` -> `public class LiGui`.
  - Header records the original class (`a/Li`) and the recovered name (`a/LiGui`).
  - `gui/J0.java` comment now refers to `a/LiGui`.
  - `gui/index.csv` row 11 now records `gui/LiGui.java,a/LiGui`, with the original
    class in the note.
- No other GUI file referenced `Li`; no hook file referenced the GUI facade.

## 4. Case-only class-name pairs (kept in separate directories)

| Pair | Locations | Why they stay separate |
|---|---|---|
| `a.LA` / `a.La` | `final_source/gui/LA.java` / `final_source/hooks/a/La.java` | Both are package `a`; a case-insensitive filesystem cannot hold `LA.java` and `La.java` in one directory. |
| `a.L0` / `a.l0` | `final_source/gui/widgets/L0.java` / `final_source/gui/hud_scene/l0.java` | Both are package `a`; `widgets/` and `hud_scene/` keep the case-only names apart. |

The GUI `LA.java`, `gui/hud_scene/l0.java` and hook `a/La.java` headers now carry a
short note pointing at the case-only neighbour. `gui/widgets/L0.java` already had
that note.

## 5. Hook brace repair (14 files)

Each broken file was a strict subset of the corresponding file in the companion
`hooks/` tree; the companion diff contained additions only. Restoring those lines
added exactly the number of opening-brace/label lines equal to the negative depth,
so no hook body was removed or rewritten during the brace repair.

| File | Minimum depth before | Opening-brace/label lines restored |
|---|---:|---:|
| `a/La.java` | -43 | 43 |
| `a/Li.java` | -127 | 127 |
| `a/QO.java` | -29 | 29 |
| `com/mojang/blaze3d/opengl/GlCommandEncoder.java` | -2 | 2 |
| `com/mojang/blaze3d/vulkan/glsl/IntermediaryShaderModule.java` | -1 | 1 |
| `net/minecraft/client/KeyboardHandler.java` | -2 | 2 |
| `net/minecraft/client/MouseHandler.java` | -1 | 1 |
| `net/minecraft/client/gui/screens/ChatScreen.java` | -1 | 1 |
| `net/minecraft/client/player/LocalPlayer.java` | -2 | 2 |
| `net/minecraft/client/renderer/GameRenderer.java` | -1 | 1 |
| `net/minecraft/resources/RegistryLoadTask$PendingRegistration.java` | -1 | 1 |
| `net/minecraft/world/entity/Entity.java` | -5 | 5 |
| `net/minecraft/world/entity/LivingEntity.java` | -2 | 2 |
| `net/minecraft/world/level/block/Block.java` | -2 | 2 |
| **Total** | | **219** |

After repair every hook file starts at depth 0, never goes below 0, and ends at 0.
`a/La.java` and `a/Li.java` were subsequently edited for the stub and pseudo-call
cleanup described below.

## 6. Unsupported-operation and unrecovered bodies

`FINAL_QA.md` reported 40 `UnsupportedOperationException`-related findings. They
break down as 24 real `throw new UnsupportedOperationException(...)` statements
plus 16 `catch (UnsupportedOperationException ...)` clauses in `a/La.java`.
Review result:

- **3 unrecovered bodies were given the requested marker** in `hooks/a/La.java`:
  - `public CEq w()` (line 439)
  - `private static GpuFormat A(Object[])` (line 718)
  - `private static GpuSampler S(Object[])` (line 722)

  All three now `throw new UnsupportedOperationException("not recovered")` and
  have balanced braces. Their original bodies depend on removed decoder helpers,
  so no behaviour was invented.

- **24 throws retained as legitimate vanilla/Blaze3D guards**:
  `CommandEncoder` 10, `RenderPass` 12, `ClientLevel` 1, `FluidRenderer` 1.
  These are real API guards (depth/layer limits, unsupported draw modes,
  unregistered colour resolvers), not recovery stubs.

- **16 catch clauses retained** in `a/La.java`. They are part of the flattened
  decoder call sites and rethrow through `La.c(...)`; changing them would rewrite
  the recovered control flow.

- No GUI file contains an `UnsupportedOperationException` stub.

## 7. Decoder / pseudo-call residue

- Removed from `hooks/a/Li.java`:
  - `LambdaMetafactory.metafactory(...)` around `lambda$renderLoadingOverlay$0`
  - `LambdaMetafactory.metafactory(...)` around `lambda$renderHud$0`
  - `LambdaMetafactory.metafactory(...)` around `lambda$piercingAttack$0`

  They were desugared to ordinary lambdas that call the already-present
  `lambda$...` methods. The now-unused `java.lang.invoke.LambdaMetafactory`
  import was removed. This is a direct desugaring of the existing call targets,
  not new behaviour.

- Retained as legitimate hook logic:
  - `hooks/a/QO.java:302` — reflective `LambdaMetafactory.metafactory(...)` used
    by the event bus.
  - `hooks/net/minecraft/world/entity/Entity.java:1617` — MixinExtras
    `@WrapOperation` bridge expression.
  - `hooks/a/La.java:532` — `new Object[]{var15_12}` is the descriptor-array
    argument for a flattened call, not a `new Object[]{varN}` placeholder.

- The documented opaque decoder calls (`Li.c(...)`, `QO.a(...)`, etc.) remain.
  They cannot be removed without either the removed decoder initializers or
  invented replacement values.

- No `LambdaMetafactory`, `Decompilation failed`, decoder initializer or
  crypto residue was found in the GUI tree.

## 8. Remaining issues

### Hooks (reference-only, not fully compilable)

`javac 22.0.2` still reports **1,294** diagnostics for the 97 hook files. The
remaining categories are:

- Fabric/Mixin handler names containing `-` (for example
  `handler$...$fabric-permission-api-v1$...`), which are not legal Java
  identifiers. They are preserved because they are the real JVM names.
- CFR synthetic switch-map expressions such as
  `switch (1.$SwitchMap$com$mojang$blaze3d$shaders$UniformType[...])`.
- CFR `catch` blocks left inside labeled blocks (`catch` without `try`), 12 sites.
- Missing/partial support classes and imports.

These were not rewritten: doing so would require restructuring flattened control
flow or inventing the missing synthetic switch-map class.

### GUI (reference-only, structurally valid)

`javac 22.0.2` reports **692** diagnostics, all attribution errors caused by the
missing package-`a` support tree and external libraries (for example missing
`org.jspecify.annotations`, `lN`, `IA`, `Pk`, `fL`). There are **0** parser,
duplicate-method or sealed-hierarchy errors.

### Case-only names

`a.LA`/`a.La` and `a.L0`/`a.l0` remain case-only pairs. They are valid Java names
but must stay in their separate directories; merging them into one case-insensitive
directory will overwrite one file.

## 9. File and brace counts

Brace depth was measured with a Java-aware scanner that ignores comments, string
literals and character literals. A raw character scan gives the same result.

| Tree | Java files | Balanced | Global minimum depth | Final depth | UOE throws | UOE catches | `not recovered` markers | `LambdaMetafactory` calls |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| `final_source/gui` | 46 | 46 | 0 | 0 | 0 | 0 | 0 | 0 |
| `final_source/hooks` | 97 | 97 | 0 | 0 | 27 | 16 | 3 | 2 |

The 27 hook `UOE` throws are 24 legitimate vanilla guards plus the 3
`"not recovered"` markers. The 2 remaining `LambdaMetafactory` calls are the
legitimate `QO` event-bus call and the MixinExtras bridge in `Entity`.

## 10. Inventory updates

- `final_source/gui/index.csv`: 46 data rows, 0 duplicate paths, 0 missing files.
  Row 11 is now `gui/LiGui.java,a/LiGui`.
- `final_source/hooks/index.csv`: 97 data rows, 0 duplicate paths, 0 missing files.
  `a/La.java` and `a/Li.java` sizes/notes were updated to reflect the repaired
  files and the stub/pseudo-call cleanup.

## 11. Verification performed

- Java-aware brace/depth scan over all GUI and hook files.
- Raw brace scan over the same files.
- Sealed-hierarchy check: every permitted name resolves to a class carrying
  `final`, `sealed` or `non-sealed`.
- Duplicate FQCN scan across both trees: 0 duplicates.
- `javac -proc:none -Xmaxerrs 100000` over each tree, with diagnostics classified
  into syntax/sealed/duplicate versus missing-symbol/illegal-name/CFR artifacts.
- Inventory checks against both `index.csv` files.

No Minecraft process was started, and no module source was edited.

## 12. Files changed

GUI (`final_source/gui/`):

- Sealed modifiers: `HO.java`, `LE.java`, `LP.java`, `Lu.java`,
  `widgets/L0.java`, `LJ.java`, `L2.java`, `Lt.java`, `Lv.java`, `LA.java`,
  `LM.java`.
- Duplicate signatures: `OB.java`, `LiGui.java` (renamed from `Li.java`),
  `ru.java`, `II.java`.
- References/notes/index: `J0.java`, `hud_scene/l0.java`, `index.csv`
  (`LA.java` also carries a case-only note).

Hooks (`final_source/hooks/`):

- Brace repair: `a/La.java`, `a/Li.java`, `a/QO.java`,
  `com/mojang/blaze3d/opengl/GlCommandEncoder.java`,
  `com/mojang/blaze3d/vulkan/glsl/IntermediaryShaderModule.java`,
  `net/minecraft/client/KeyboardHandler.java`,
  `net/minecraft/client/MouseHandler.java`,
  `net/minecraft/client/gui/screens/ChatScreen.java`,
  `net/minecraft/client/player/LocalPlayer.java`,
  `net/minecraft/client/renderer/GameRenderer.java`,
  `net/minecraft/resources/RegistryLoadTask$PendingRegistration.java`,
  `net/minecraft/world/entity/Entity.java`,
  `net/minecraft/world/entity/LivingEntity.java`,
  `net/minecraft/world/level/block/Block.java`.
- Stub / pseudo-call / duplicate cleanup: `a/La.java`, `a/Li.java`.
- Inventory: `index.csv`.

Root: `GUI_HOOK_FIX.md` (this report).
