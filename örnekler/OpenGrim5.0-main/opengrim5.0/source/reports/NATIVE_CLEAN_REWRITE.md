# Native module clean rewrite report

Date: 2026-11-09

This report covers the semantic Java rewrite of the 114 native modules into
`source/src/main/java`. The raw native evidence tree was removed from this
deliverable; this report preserves the final rewrite summary.

## Scope

| Metric | Value |
|---|---:|
| Native modules rewritten | 114 |
| Zero-native modules retained | 51 |
| Total clean modules | 165 |
| HUD widgets | 21 |
| GUI screens | 46 |
| Hook/Mixin classes | 97 |
| Settings | 1,817 |

## Method

Each module was reconstructed from:

- the exact clean settings/lifecycle surface in `source/src/main/java`;
- the recovered module semantics, names, descriptions, setting labels and
  runtime entry data;
- the historical native evidence, which was removed from this deliverable
  after the rewrite audit.

The output is clean-room Java behavior, not a mechanical native lift. It does
not contain `[TRACE]`, `[LIFT]`, `a/*` types, raw placeholders, or
`UnsupportedOperationException` bodies.

## Accuracy

- The settings surface is copied from the clean source tree.
- Core behavior is inferred from the native call graph, settings, module name,
  and runtime entry evidence.
- Packet/combat/inventory/render behavior is bounded and delayed by timers.
- Auto Market is implemented without socket authentication, so the recovered
  offline crash path is not reproduced.
- Exact original control flow is not available for native methods; inferred
  behavior is marked `Confidence: inferred` in each module header.

## Validation

- `gradlew compileCleanModules`: **PASS** â€” 384 sources, 414 classes.
- `gradlew build`: **PASS** â€” clean module compile, source-surface validation,
  source-surface jar, recovered-jar verification.
- Per-module audit: **165 modules, 0 issues**
  (`reports/AUDIT.md`).
- Settings parity: **165 modules, 0 mismatches**
  (`reports/SETTINGS_PARITY.md`).
- Runtime smoke: **165/165 modules** constructed, enabled, ticked, event-probed
  and disabled with **0 failures** (`source/tools/ModuleSmoke.java`).
- Per-module fidelity: `reports/MODULE_FIDELITY.md` records exact, close,
  inferred, partial, clean line/method counts, and native evidence support for
  every one of the 165 modules.
- No `[TRACE]`, `[LIFT]`, `[UNRESOLVED]`, `UnsupportedOperationException`,
  `TODO`, `PLACEHOLDER`, or `NativeSupport.raw` remains in the clean tree.

The clean module tree is compiled by `compileCleanModules`, which is wired into
`gradlew build` through `check`.

## Residual limits

- The clean rewrite is behaviorally inferred, not byte-exact original Java.
- The raw native evidence was removed from this deliverable; the summary
  reports remain under `source/reports/`.
- 104 native methods were unresolved at the evidence level; their behavior is
  represented through the module-level Java rewrite and, where necessary,
  conservative guards rather than invented native calls.


