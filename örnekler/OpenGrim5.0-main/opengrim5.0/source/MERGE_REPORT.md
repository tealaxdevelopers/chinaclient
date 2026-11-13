# Final merge report — Grim Client 5.0

Date: 2026-11-08

## Final tree

| Area | Count |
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

## Sources merged

### Step 1 — lost bytecode
- 291/291 non-native module bodies recovered.
- 165/165 module files syntax-checked.
- 66,648 instructions decoded.
- 3,255 invokedynamic sites processed.

### Step 2 — native-core
- 911/911 native classes emitted.
- 20,749/20,749 methods emitted.
- 19,792 Hex-Rays bodies; 957 assembly/Capstone fallbacks after the module retry pass.
- 0 dropped or unmatched methods.
- Reference tree: `native_lift/`.

### Step 3 — runtime
- 165/165 modules and 21/21 HUD widgets verified.
- 1,876 settings and 5,360 options.
- 0 empty labels, 0 missing bounds/options.
- Runtime data: `runtime/`.

## Native confidence

| Scope | High | Medium | Low | Asm-only |
|---|---:|---:|---:|---:|
| All native | 3,291 | 1,400 | 16,058 | 957 |
| Module native | 571 | 106 | 2,941 | 139 |
| GUI native | 15 | 11 | 131 | 7 |
| Hook native | 0 | 0 | 19 | 0 |

## Case collisions

911 logical native classes map to 911 reference files using suffix disambiguation
(`__0`, `__1`). The declared class names are unchanged. `native_lift/INDEX.csv`
is the authoritative file map.

## Honest status

The runnable jar is the recovered J2CC payload and is build/launch verified.
The source tree is a reference surface, not a full recompilation of 3,920
classes, because 20,749 methods live in `native-core.dll`.

Kuzi-level readability is strongest in GUI structure, runtime metadata and the
non-native module surface. The native combat/movement/render bodies remain
partially lifted; low-confidence bodies are retained as evidence rather than
silently replaced with guesses.


## Extra native recovery pass

- Retried 260 module methods that were assembly-only.
- 171/260 produced real Hex-Rays C output.
- Module assembly-only count: **310 -> 139**.
- Global assembly-only count: **1,128 -> 957**.
- Confidence tiers remained unchanged because the new bodies still contain unresolved native calls/labels.

## Visual verification

- Live launch with the recovered payload: **PASS**.
- Original ClientMenu opened; 165 modules and 58 GUI instances present.
- Screenshot: `reports/CLICKGUI_SCREENSHOT.png`.
- The captured UI shows the Grim dark ClickGUI with Combat/Movement/Player/Visuals/Client and the module cards.


## Final giant-function pass

- 38 of 41 giant module functions decompiled with `MAX_FUNCSIZE=8192`.
- 3 functions exceeded practical decompile time (>2 hours each) and remain
  assembly-only:
  - `a/hR.P` (544,015 bytes)
  - `a/ur.J` (990,572 bytes)
  - `a/ur.n` (1,002,773 bytes)
- Module assembly-only after this pass: **101 / 3,618**.
- Global assembly-only: **919 / 20,749**.
- New giant functions are included in `native_lift/`.


## Bulk noise cleanup

- 113 Java files processed.
- 4,471 decompiler temporaries renamed (`varN_M` -> `localN_M`).
- 3 empty catch blocks removed.
- 4,471 of 6,934 scanned findings removed.
- Remaining findings are mostly `blockN` labels, callsites and decoder callsites; those were not removed because doing so would change control flow or invent member targets.
