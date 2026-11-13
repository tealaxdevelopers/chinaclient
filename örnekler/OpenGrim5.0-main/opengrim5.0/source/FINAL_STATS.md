# Final Grim recovery stats

## Artifact

- 3,920 classes
- 165 modules
- 21 HUD widgets
- 46 GUI/ClickGUI classes
- 97 hooks/Mixins
- 911 native classes
- 20,749 native methods
- 1,876 settings / 5,360 options

## All-module clean rewrite

| Metric | Value |
|---|---:|
| Clean modules | **165 / 165** |
| Zero-native modules | 51 |
| Native modules semantically rewritten | **114 / 114** |
| Settings declarations | **1,817** |
| Settings parity mismatches | **0** |
| Clean Java sources | **384** |
| Clean classes compiled | **414** |
| Audit issues | **0** |
| Runtime smoke | **PASS** â€” 165/165 modules, 0 failures |
| Compile gate | **PASS** via `gradlew compileCleanModules` |

## Native coverage

| Metric | Value |
|---|---:|
| Native methods with a body | 19,830 / 20,749 = 95.6% |
| Assembly-only | 919 / 20,749 = 4.4% |
| High confidence | 3,291 (15.9%) |
| Medium confidence | 1,400 (6.7%) |
| Low confidence | 16,058 (77.4%) |
| Giant module functions completed | 38 / 41 |
| Remaining giants | 3 |
| Module assembly-only | 101 / 3,618 = 2.8% |
| Module high/medium | 677 / 3,618 = 18.7% |
| Module low confidence | 2,941 / 3,618 = 81.3% |

## Semantic recovery pass (2026-11-09)

| Metric | Value |
|---|---:|
| Module methods with exact registration | 3,618 / 3,618 = 100% |
| Module methods with full semantic IR | 2,067 / 3,618 = 57.1% |
| All native methods with full semantic IR | 11,394 / 20,749 = 54.9% |
| Module methods with JNI surface resolved | 3,405 / 3,618 = 94.1% |
| Module-source native methods | 1,060 |
| Reconstructed readable module bodies | 702 / 1,060 = 66.2% |
| Module methods runtime-entered | 3,575 / 3,618 = 98.8% across 114 modules |
| Module methods returned OK | 2,864 / 3,618 = 79.2% |
| Module methods synthetic exceptions | 711 |
| Auto Market unentered | 43 |
| Reconstructed bodies runtime-observed | 702 / 1,060 = 66.2% (all reconstructed bodies) |
| Semantic reports generated | 329 (165 modules, 21 HUD, 46 GUI, 97 hooks) |
| Native lift methods annotated with IR | 20,749 / 20,749 |
| `self` -> `this` normalisations | 104,015 |

The 18.7% module high/medium figure above describes the **Java-like lifted
output**. It is not the semantic coverage: 57.1% of module methods have a full
JNI + field + method IR record, and all 3,618 have exact registration metadata.
See `source/SEMANTIC_RECOVERY.md` and `source/modules_semantic/`.

## Kuzi-style clean project

| Metric | Value |
|---|---:|
| Modules / HUD / GUI / hooks | 165 / 21 / 46 / 97 |
| Settings mapped to clean types | 1,817 (0 unmapped) |
| Java classes generated | 350 |
| `javac` compile | **PASS**, 0 errors |
| Audit | `docs/HISTORICAL_STYLE_AUDIT.md` |
| All-module clean logic tree | **165 modules**, 51 zero-native + 114 native rewrites |
| Native module rewrites | **114/114**, settings parity, compile via Gradle |
| Logic-included pilot | Base Finder 1,547 lines, compile PASS |
| Zero-native module logic tree | 51/51 modules, 102 files, 121 classes compile PASS |
| HUD/GUI logic tree | 67 classes, parse PASS |
| Mixin logic tree | 97 hooks, 19 exact / 74 inferred / 4 unresolved |
| Native module evidence tree | 114 modules, 562 LIFT / 2,952 TRACE / 104 unresolved |

The clean tree is a human-readable reference surface; native bodies remain in
the semantic/native evidence trees.

## Source cleanliness

| Area | Files | Clean | Minor | Noisy |
|---|---:|---:|---:|---:|
| Modules | 165 | 93 | 16 | 56 |
| GUI | 46 | 46 | 0 | 0 |
| Hooks | 97 | 97 | 0 | 0 |
| HUD | 21 | 21 | 0 | 0 |

- Bulk cleanup removed **4,471** decompiler-variable findings.
- Scan findings: **6,934 -> 2,596**.
- GUI and hooks now pass the noise scan.
- Modules still contain real `blockN`/callsite/decoder noise; not hidden or faked.

## Per-class ?80%

- Modules: **51 / 165**
- GUI: **40 / 46**
- Hooks: **3 / 97** by method-count metric (mixin metric not representative; all 97 are clean by scan)

## Build / runtime

- Build **PASS**
- Source-surface validation **PASS**
- Jar verification **PASS**
- Actual launch **PASS**
- Prism Launcher **PASS** (`Grim-Recovered-5.0`, Fabric Loader 0.20.1,
  Java 25.0.1, offline `Dev`)
- 165 modules, 21 HUD widgets, startup 6/6
- ClickGUI screenshot verified (`source/reports/PRISM_CLICKGUI_FINAL.png`)
- Jar SHA-256: `3d0073ac5b85a0d788398140f3c5574eff11606222acbba040fe84bf9e0acb4e`

## Practical limit

- Runtime: 100%
- Surface/metadata: ~100%
- GUI/hook cleanliness: 100% by scan
- Module clean files: 93/165
- Module visible logic: ~72%
- Module verified logic: ~45% by broad method metric; native-only high/medium is 18.7%
- 90-100% verified native semantics for all methods: not achievable from this artifact without original bytecode/source or years of manual reconstruction.



