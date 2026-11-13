# Logic integration report

Date: 2026-11-09

This report covers the unified clean source tree and the recovered evidence. It
records what is genuinely clean, what is inferred, and what remains native
evidence.

## 1. Trees delivered

| Tree | Files | Meaning |
|---|---:|---|
| `source/src/main/java/` | 384 sources / 414 classes | **Canonical clean source: 165 modules, HUD/GUI/mixin surfaces, API** |
| `source/evidence/pilot/` | 1 Java + report | Base Finder with actual recovered/inferred logic; compiles |
| `source/evidence/java_modules/` | 51 modules + 51 API = 102 Java | Zero-native modules with recovered logic; compiles |
| `source/evidence/hud_gui/` | 21 HUD + 46 GUI = 67 Java | Recovered HUD/GUI logic; parse-clean, dependency blockers |
| `source/evidence/mixins/` | 97 hooks + 1 support = 98 Java | Recovered hook bodies, symbol-normalized |
| `source/evidence/native_modules/` | 114 modules | Native evidence tree: LIFT/TRACE/UNRESOLVED |

## 2. Base Finder pilot

- `BaseFinder.java`: 1,547 lines.
- 17/17 settings match `settings.csv`.
- `javac -Xlint:all`: PASS, 0 errors, 0 warnings.
- Smoke test: scan, ranking, nearest selection, HUD consumer and render payload PASS.
- No Minecraft imports; adapter boundaries `WorldView`, `SeedTerrain`, `RenderSink`.
- Exact: identity, settings, tick pipeline, entity/growth weights, candidate score, height modes, seed parsing, decoder removal.
- Inferred: scan interval, some block predicates, marker icons, render primitives.
- Unresolved: native scanner `a.WJ`, `a.Gn` terrain model, `a.H6` block tracker, `a.JU` conversion, exact renderer `a.BW`.

## 3. Zero-native modules

- 51/51 modules delivered.
- 102 Java files; 121 classes compile with `javac -Xlint:all`, 0 errors, 0 warnings.
- 12 exact, 38 inferred, 1 unresolved (`SwingAnimations`: state machine lives in the hand-render hook).
- Decoder/CFR/native scaffolding: none remaining in the 51 module files.
- Case-collision corruption fixed by re-extracting exact jar entries (notably `BlockESP`).

## 4. HUD and GUI

- 21/21 HUD widgets, 46/46 GUI classes.
- Method bodies copied from `source/evidence/recovered/hud`/`source/evidence/recovered/gui`; no recovered class replaced with a stub.
- Parse validation: PASS (no syntax/package errors).
- 38 exact, 9 inferred, 20 unresolved (9 partial + 11 framework/native-body classes).
- Remaining compile diagnostics are dependency-level: missing Minecraft/Joml/jspecify and 824 native/runtime symbols (B1â€“B10 in `evidence/hud_gui/REPORT.md`).
- Known unrecovered bodies: `TargetCard.rows`, `RadarPanel.baseFinderLayer`, `LockedTargetPill` glyph startup, `TextLabelWidget.M`, `ButtonWidget` hover, native GUI entries.

## 5. Mixins / hooks

- 97 hook/Mixin classes + `CancellableEvent` support.
- 244 named handlers, 235 client-inlined hook methods, 125 support bridge methods, 12 MixinExtras helpers.
- 19 exact, 74 inferred, 4 unresolved (`a.fR`, `a.La`, `a.Li`, `a.QO` runtime bridges).
- Bodies are recovered code, symbol-normalized; obfuscated `a.*` helper types remain in partial classes.
- Report: `evidence/mixins/REPORT.md`.

## 6. Native modules

- 114 module files; every one of the 3,618 native methods represented exactly once.
- 562 `[LIFT]` bodies (15.5%), 2,952 `[TRACE]` operation traces (81.6%), 104 `[UNRESOLVED]` (2.9%).
- Full semantic IR: 2,067/3,618 (57.1%).
- Runtime entered: 3,575/3,618 (98.8%); runtime OK: 2,864/3,618 (79.2%).
- Semantic confidence: 571 high, 106 medium, 2,941 low; binding confidence high for all 3,618.
- 104 unresolved = 101 assembly-only + 3 lifter-exception/no-operand; they throw an explicit `UnsupportedOperationException`.
- 90 JVM return-type-only overload groups (194 methods) preserved, not renamed.
- Manifest: `evidence/native_modules/MANIFEST.csv`; report: `evidence/native_modules/REPORT.md`.

## 7. Clean surface

`src/main/java/` has 165 modules, 21 HUD, 46 GUI, 97 hook surfaces, 1,817 settings
mapped to clean types, and **414 classes compile with 0 errors**. It is the canonical clean source; the evidence trees above carry the raw recovery material.

## 8. What is still not exact

- The 114 native modules are evidence-grade, not original Java. 2,952 methods are
  operation traces and 104 are unresolved.
- 74 mixins are partial because of obfuscated helper types; 4 runtime bridges are
  unresolved.
- 20 HUD/GUI classes have dependency-level or native-body blockers.
- 38 zero-native modules are inferred, not byte-exact; `SwingAnimations` is
  unresolved.
- Exact clean Java for every native body is not present in the artifact. The
  original Java bytecode/control flow was compiled into `native-core.dll`.

## 9. Native module clean rewrite

The 114 native modules were rewritten into `source/src/main/java` as
clean Java behavior. Settings/labels are preserved exactly from the clean module surface;
the native evidence tree remains the audit trail. The rewrite is inferred
behavior, not byte-exact original source.

- 114/114 native modules present; 51 zero-native modules retained.
- 165/165 clean module files.
- Settings parity: every target module matches its clean style declarations.
- Gradle `compileCleanModules` compiles the full tree.
- Auto Market avoids the offline socket-auth crash path.

## 10. Validation status

| Check | Result |
|---|---|
| `src/main/java` compile | PASS, 384 sources / 414 classes |
| Clean module compile | PASS via `gradlew compileCleanModules` |
| Clean module runtime smoke | PASS, 165/165 modules, 0 failures |
| `java_modules` compile | PASS, 121 classes |
| Base Finder pilot compile | PASS |
| HUD/GUI parse | PASS; dependency blockers documented |
| Mixin/native source integrity | PASS; counts match manifests |
| Main Gradle build | PASS (source-surface jar) |


