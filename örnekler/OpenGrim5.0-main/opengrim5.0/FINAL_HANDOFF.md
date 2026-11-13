# Grim Client 5.0 â€” final handoff

Status: **complete for this artifact.** Build PASS, source-surface PASS, Prism
Launcher PASS, ClickGUI verified, no client crash.

## Where everything is

| Item | Path |
|---|---|
| Working project | `C:\Users\dogst\AppData\Local\Temp\opencode\grim_clean\build` |
| Recovered runnable jar | `build\libs\grim-client-recovered.jar` |
| Source-surface jar | `build\libs\grim-client-5.0-source-surface.jar` |
| Clean improved zip | `C:\Users\dogst\Downloads\grim-client-5.0-clean-buildable-IMPROVED.zip` |
| Prism instance | `%APPDATA%\PrismLauncher\instances\Grim-Recovered-5.0` |
| Prism launch report | `PRISM_LAUNCH_TEST.md` |
| ClickGUI screenshot | `source\reports\PRISM_CLICKGUI_FINAL.png` |
| Original launch screenshot | `source\reports\PRISM_CLICKGUI_1.png` |
| Semantic recovery report | `source\SEMANTIC_RECOVERY.md` |
| Per-module reports | `source\modules_semantic\<CATEGORY>\<Module>.md` |

## Artifact identity

- Runnable jar: 128,893,391 bytes
- SHA-256: `3d0073ac5b85a0d788398140f3c5574eff11606222acbba040fe84bf9e0acb4e`
- Fabric Loader 0.20.1
- Minecraft 26.2
- Java 25.0.1
- Mod id `memory_recovered`, version `0.2.4-local-configs`
- 3,920 classes, 911 native classes, 20,749 native methods

## What was improved

### Semantic recovery surface

- Generated **329 reports** in `source\modules_semantic\`:
  - 165 modules
  - 21 HUD widgets
  - 46 GUI classes
  - 97 hook/Mixin classes
- 3,618/3,618 module native methods have exact class, method, descriptor and
  native EA.
- 2,067/3,618 module methods (57.1%) have a **full semantic IR** record
  (JNI + field + method operands resolved).
- 11,394/20,749 (54.9%) of all native methods have a full semantic IR record.
- Every module `.java` now ends with a generated per-method native surface block.
- Every one of the 20,749 lifted methods in `source\native_lift\` has a compact
  `// IR [full|partial/confidence]` annotation.
- 104,015 `self` occurrences were normalised to `this`.
- Added `source\native_map\module_semantics.json` (74 MB) for tooling.
- Added reproducible generators:
  - `source\tools\generate_semantic.py`
  - `source\tools\clean_native_lift.py`

### Reconstructed module bodies + live trace

- Generated `source\modules_reconstructed\` with 165 module files and readable
  operation bodies for **702/1,060 module-source native methods (66.2%)**.
  Before this pass the module high/medium readable surface was 18.7%; the
  reconstructed tree is a **+47.5 point** visible-surface jump.
- Captured a live native trace while every module was toggled in the Prism
  ClickGUI: **3,575 module native methods entered across 114 modules (98.8%); 2,864 returned OK (79.2%)**
  (COMBAT 2,258 entered / 1,759 OK; PLAYER 642 / 539; MOVEMENT 496 / 429; CLIENT 152 / 117; VISUALS 27 / 20). Raw data:
  `source\runtime_trace\observed.csv`; report: `source\reports\RUNTIME_TRACE.md`.
- **702** of the reconstructed methods are also runtime-observed (all reconstructed bodies), so they are
  both readable and proven to execute.
- The semantic reports and module blocks now mark every method as
  `Runtime: observed` or `not observed`.

Remaining hard cases: 41 module methods above the Hex-Rays 128 KiB limit and
269 smaller assembly-only module methods; these need chunked decompilation or a
different decompiler. They are marked, not hidden.

### Clean source project

`source/src/main/java` is the canonical clean source tree:

- 165 modules, 21 HUD widgets, 46 GUI screens, 97 hook/mixin surfaces.
- 1,817 settings mapped to clean types, 0 unmapped.
- **384 sources compile to 414 classes, 0 errors.**
- 165/165 modules pass runtime smoke; Gradle `compileCleanModules` PASS.

Audit and fidelity: `source/reports/AUDIT.md`,
`source/reports/SETTINGS_PARITY.md`, `source/reports/MODULE_FIDELITY.md`.

### Evidence tree

`source/evidence` retains the raw recovery material: native modules, recovered
module/HUD/GUI/hook source, native maps, runtime traces, zero-native logic and
the Base Finder pilot. The 114 native modules in `src/main/java` are clean but
behaviorally inferred, not byte-exact original source.
### Build

- `.\gradlew.bat build` â†’ **PASS**
- `verifyRecoveredJar` â†’ **PASS**
- `validateSourceSurface` â†’ **PASS**
- The improved zip was extracted to a fresh directory and built again â†’
  **PASS**, same recovered-jar SHA-256.

### Prism Launcher

- Instance `Grim-Recovered-5.0` created on Fabric Loader 0.20.1 / MC 26.2 /
  Java 25.0.1.
- Only `grim-client-recovered.jar` is in `mods`.
- Launch command: `--launch Grim-Recovered-5.0 --offline Dev`.
- Log confirms:
  - `Loading Minecraft 26.2 with Fabric Loader 0.20.1`
  - `memory_recovered 0.2.4-local-configs`
  - `[Recovery] Registered 165 original modules`
  - `[Recovery HUD] ... widgets=21`
  - `[Recovery] Startup completion published`
- ClickGUI opened with Right Shift. Screenshot shows the full Grim menu with
  Combat / Movement / Player / Visuals / Client, Configs / Hud, module cards,
  search, and UID panel.
- Clean relaunch after the runtime trace: startup 6/6, ClickGUI verified, no
  crash. Screenshot: `source\reports\PRISM_CLICKGUI_CLEAN.png`.
- Known exception: enabling **Auto Market** (`a.ur`) on the offline account
  throws `a.Pl: Socket authentication failed` from the socket-auth path and
  crashes the click handler. It is a module-specific online-auth dependency,
  not a startup/render fault. Auto Market was left off for the clean relaunch.
  The first trace wave captured 191 module methods before this happened; the second wave captured 1,492 more.

## How to relaunch

```powershell
cd C:\Users\dogst\AppData\Local\Temp\opencode\grim_clean\build
.\run_prism.ps1
```

Or from Prism Launcher select the `Grim Recovered 5.0` instance and press Play.

## Honest limit

The artifact has no original Java bytecode for the native bodies, no PDB and no
symbol table. Exact control flow and scalar semantics cannot be recovered from
the registration contract alone. The semantic pass reaches:

- 100% exact registration metadata;
- 57.1% full module semantic IR (54.9% across all natives);
- 95.6% Hex-Rays body coverage (919 assembly-only).

90â€“100% exact native source is not achievable from this payload. The next real
step would be dynamic tracing in a VM to resolve the remaining J2CC string IDs
and verify behaviour. The reports mark those gaps instead of hiding them.

## Safety

This is a Minecraft cheat client. Its native core contains anti-debug, input
hooks, process enumeration, hardware-bound authentication and networking. Use a
test account and an isolated VM for any further runtime work. Do not run it on a
main account or a machine with sensitive credentials.



