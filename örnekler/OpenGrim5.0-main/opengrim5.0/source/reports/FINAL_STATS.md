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
- 165 modules, 21 HUD widgets, startup 6/6
- ClickGUI screenshot verified
- Jar SHA-256: `3d0073ac5b85a0d788398140f3c5574eff11606222acbba040fe84bf9e0acb4e`

## Practical limit

- Runtime: 100%
- Surface/metadata: ~100%
- GUI/hook cleanliness: 100% by scan
- Module clean files: 93/165
- Module visible logic: ~72%
- Module verified logic: ~45% by broad method metric; native-only high/medium is 18.7%
- 90-100% verified native semantics for all methods: not achievable from this artifact without original bytecode/source or years of manual reconstruction.
