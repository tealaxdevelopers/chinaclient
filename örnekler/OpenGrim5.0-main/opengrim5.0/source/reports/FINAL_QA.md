# Final QA — Grim Client 5.0 recovery

Date: 2026-11-08

## Verdict

| Area | Result |
|---|---|
| Runnable recovered jar | **PASS** |
| Reproducible Gradle packaging | **PASS** |
| Runtime launch | **PASS** |
| Module/HUD/ClickGUI initialization | **PASS** |
| Source inventory and mapping | **PASS** |
| Full Kuzi-level source readability | **PARTIAL / FAIL** |
| Full 3,920-class source compilation | **not possible with this payload** |

The runnable artifact and launch path are complete. The source tree is a
reference surface, not a fully recompilable client: 20,749 methods are
implemented in `native-core.dll`, and a substantial number of native bodies
remain low-confidence lifts or assembly fallbacks.

## Final counts

| Item | Count |
|---|---:|
| Modules | 165 |
| HUD widgets | 21 |
| GUI / ClientMenu classes | 46 |
| Hooks / Mixins | 97 |
| Native classes | 911 |
| Native methods | 20,749 |
| Runtime settings | 1,876 |
| Runtime options | 5,360 |
| Native lift reference classes | 911 |

## Step results

### Step 1 — lost bytecode

- 291/291 non-native module bodies recovered.
- 165/165 module files passed syntax validation.
- 66,648 instructions decoded.
- 3,255 invokedynamic sites processed.

### Step 2 — native core

- 911/911 classes emitted.
- 20,749/20,749 methods emitted.
- 19,621 Hex-Rays bodies.
- 1,128 assembly/Capstone fallbacks.
- 0 dropped or unmatched methods.
- Global confidence: **3,291 high / 1,400 medium / 16,058 low**.
- Module native confidence: **571 high / 106 medium / 2,941 low**, with **310**
  assembly-only methods.
- GUI native confidence: **15 high / 11 medium / 131 low**, with **7**
  assembly-only methods.
- Hook native confidence: **0 high / 0 medium / 19 low**.

### Step 3 — runtime

- 165/165 modules verified at runtime.
- 21/21 HUD widgets verified.
- 1,876/1,876 settings with non-empty labels.
- 5,360 option rows; 0 empty option labels.
- 0 missing slider bounds or text limits.
- ClientMenu opened successfully (`a.yJ.Y() == true`).

### Merge

- Native lift reference packaged under `native_lift/` with `INDEX.csv`.
- Runtime metadata packaged under `runtime/`.
- 911 logical native classes are preserved with case-safe file disambiguation.
- `MERGE_REPORT.md` records exact counts and confidence.

## Readability scan

Restricted to the readable surfaces:

| Surface | Files | Files with findings | Findings |
|---|---:|---:|---:|
| Modules | 165 | 71 | 6,294 |
| GUI | 46 | 10 | 31 |
| Hooks | 97 | 29 | 653 |
| HUD | 21 | 1 | 8 |
| **Total** | **329** | **111** | **6,986** |

Main residual patterns:

- `blockN:` labels and `break blockN` control flow
- `varN_M` decompiler temporaries
- `CallSite` / `MethodHandles` decoder callsites
- encrypted `b("…", key, long)` decoder calls
- `Decompilation failed` markers and unrecovered bodies

These are retained because removing them without resolving the underlying
member IDs would invent behavior. They are not silently replaced with guessed
module logic.

## Runtime verification

- Jar: `grim-client-recovered.jar`
- Size: 128,893,391 bytes
- SHA-256: `3d0073ac5b85a0d788398140f3c5574eff11606222acbba040fe84bf9e0acb4e`
- Classes: 3,920
- Entrypoints: `BundledRecovery` (preLaunch), `RecoveryEntry` (client)
- Native DLLs: `native-core.dll`, `native-agent.dll`, `jni-bridge.dll` — all PE32
- Launch result: **165 original modules registered**, **21 HUD widgets**, startup
  progress **6/6**, HUD/GUI initialization reached.

Known non-client errors during launch:

- Realms authentication fails because the run uses a placeholder/offline account.
- A few Minecraft asset objects are missing from the shared asset store, causing
  resource-pack warnings.

Neither affects the recovered client startup.

## Artifacts

- `build/build/libs/grim-client-recovered.jar`
- `build/build/libs/grim-client-5.0-source-surface.jar`
- `reports/STEP1_REPORT.md`
- `reports/STEP2_REPORT.md`
- `reports/STEP3_REPORT.md`
- `reports/GUI_HOOK_FIX.md`
- `reports/MODULE_RECOVERY.md`
- `reports/LAUNCH_TEST.md`

## Honest conclusion

The recovery is **runtime-complete** and **inventory-complete**. It is
**not** a 100% semantic reconstruction of the original source, and the current
clean tree does not meet every Kuzi readability rule. The remaining defects are
documented rather than hidden.
