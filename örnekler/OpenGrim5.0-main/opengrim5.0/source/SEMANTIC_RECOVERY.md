# Semantic recovery — what is actually recoverable

This document records the state of the Grim Client 5.0 native recovery after the
semantic pass. It separates **exact** facts from **partial** reconstruction and
states the practical information limit of the shipped artifact.

## 1. Exact registration contract (100%)

`native-core.dll` registers its native methods through the JNI
`RegisterNatives` API. The 911 registrar functions contain 20,749
`JNINativeMethod` entries. For every entry we have:

- owning class (`a/*`, 911 classes);
- method name and JVM descriptor;
- function pointer / preferred-image EA / RVA;
- registration order and method index;
- static vs instance flag;
- exact match against the unique native methods in `grim-client-5.0.jar`.

This is not inferred. It is read from the registrar tables and cross-checked
against the jar. The 741 entries that IDA did not create as function objects are
still exact; 646 of those are two-instruction identity wrappers.

## 2. Semantic IR (54.9% full, 92.6% JNI-resolved)

The step-2 lifter decompiled 19,830 of 20,749 methods with Hex-Rays (95.6%) and
converted the C into a semantic record containing:

- JNI calls, in order;
- field accesses (owner, name, descriptor, static flag);
- Java method calls (owner, name, descriptor);
- referenced classes and string constants.

For **11,394 / 20,749** methods (54.9%) the record is **full**: JNI, field and
method operands are all resolved. For module methods specifically:

| Metric | Count | Percent |
|---|---:|---:|
| Module native methods | 3,618 | 100% |
| JNI surface resolved | 3,405 | 94.1% |
| Field surface resolved | 2,495 | 69.0% |
| Method surface resolved | 2,921 | 80.7% |
| Full semantic IR | 2,067 | 57.1% |
| High confidence | 571 | 15.8% |
| Medium confidence | 106 | 2.9% |
| Low confidence | 2,941 | 81.3% |
| Assembly-only | 101 | 2.8% |

The confidence tiers describe the **lifted Java-like output**, not the
availability of the registration contract. This pass adds the full semantic
record to every module source and every lifted method, so the 81.3% "low" label
no longer hides the resolved JNI/field/method surface.

## 3. What was added in this pass

- `source/modules_semantic/` — 329 generated reports (165 modules, 21 HUD,
  46 GUI, plus the readable class surface), one per class, with settings,
  per-method JNI/field/method/class/string surface, status, confidence, and a
  link to the Hex-Rays C.
- `source/modules/<CATEGORY>/<Module>.java` — a generated comment block at the
  end of each module source with the same per-method surface, so the clean
  module source and the native evidence stay together.
- `source/native_map/module_semantics.json` — compact machine-readable IR for
  the 3,618 module methods.
- `source/native_lift/a/*.java` — every one of the 20,749 methods now carries a
  compact `// IR [full|partial/confidence]` line; `self` was normalised to
  `this` (104,015 occurrences).
- `source/modules_reconstructed/` — 165 module files with readable operation
  bodies: 702/1,060 module-source native methods (66.2%) reconstructed from the
  semantic IR, 101 of them runtime-observed.
- `source/runtime_trace/observed.csv` and `observed.json` — 3,575 module
  native methods entered at runtime across 114 modules: 2,864 returned OK,
  711 threw on synthetic arguments, 43 Auto Market methods were left
  unentered.
- `source/reports/RUNTIME_TRACE.md` — the runtime hit list.
- `source/reports/NATIVE_LIFT_CLEANUP.md` — cleanup statistics.
- `source/tools/generate_semantic.py`, `source/tools/clean_native_lift.py`,
  `source/tools/generate_reconstructed.py` — reproducible generators.

## 4. What is still not exact, and why

The artifact does not contain:

- the original Java bytecode for the native bodies (they exist only as compiled
  machine code in `native-core.dll`);
- a PDB or symbol table (`j2cc_natives.pdb` is referenced but not shipped);
- source line tables or local-variable metadata for the native functions;
- a complete type system for the J2CC runtime objects.

This means the following cannot be derived **exactly** from the artifact alone:

1. **Control flow** of the 20,749 native bodies. Hex-Rays gives 19,830 usable
   bodies; 919 are assembly-only. The lifted Java-like bodies are a mechanical
   translation, not the original source.
2. **Scalar semantics** and side effects. The JNI call sequence is known; the
   values flowing through it generally are not, except where constants are
   visible.
3. **J2CC string IDs**. The native strings are stored in a plaintext pool, but
   the `x.d ^ 0x...` expressions are class-keyed obfuscated IDs. The J2CC
   `StringDecoder.idx` algorithm is known (XOR with a 64-bit seed), but the
   per-class key and the encoded string table need either a static decode of the
   class initializer or a runtime hook of the decoder.
4. **The 3 giant functions** (`a/ol.v`, `a/MO.x`, `a/oA.q`, etc.) above the
   Hex-Rays size limit remain assembly summaries unless split or decompiled with
   a different engine.

## 5. The mathematical limit

Let the artifact information be:

- exact registration: 20,749 tuples → **100% recoverable**;
- semantic operand graph: 11,394 full records → **54.9% of all methods**,
  **57.1% of module methods**;
- decompiled control flow: 19,830 bodies → **95.6%** available, but not
  type-perfect;
- Java-like readable output: 3,291 high + 1,400 medium → **22.6%** of all
  methods, **18.7%** of module methods.

The limiting factor is not the registration map. It is the absence of the
original intermediate representation and symbols. The highest-value remaining
step is **dynamic tracing**: run the client in an isolated VM, hook the
per-class string decoders and native methods, and record arguments/returns.
That can:

- decode the `x.d ^ const` string IDs into literals;
- confirm the argument/return types and JNI operands;
- turn the 81.3% "low" module output into behaviour-verified logic.

It cannot produce the original Java source, because that source was compiled
away. Any claim of 90–100% exact source recovery from this artifact would be
false.

## 6. How to use the tree

1. Read `modules/<CATEGORY>/<Module>.java` for the clean field/setting surface.
2. Read the generated block at the bottom of that file for the exact native
   surface of each module method.
3. Open `modules_semantic/<CATEGORY>/<Module>.md` for the full per-method
   report, including JNI call order and the Hex-Rays C link.
4. Read `native_map/` for the raw C evidence or `native_lift/` for the
   mechanical Java-like translation.
5. Treat `native` declarations as the authoritative binding, and treat the
   lifted bodies as evidence, not as compilable source.

## 7. Runtime observation (2026-11-09)

The live Prism instance was traced with native hooks while every module was
toggled in the ClickGUI. Normal toggle waves plus the synthetic sweep produced **3,575 entered
module native methods** across **114 modules**; 2,864 returned OK, 711 threw
on synthetic arguments, 43 Auto Market methods were left unentered:

| Category | Observed module methods |
|---|---:|
| COMBAT | 2,258 entered / 1,759 OK |
| PLAYER | 642 entered / 539 OK |
| MOVEMENT | 496 entered / 429 OK |
| CLIENT | 152 entered / 117 OK |
| VISUALS | 27 entered / 20 OK |

The raw evidence is source/runtime_trace/observed.csv; the human-readable
list is source/reports/RUNTIME_TRACE.md.

Of the 1,060 native methods declared in the readable module sources, **702
(66.2%)** now have a reconstructed readable operation body in
source/modules_reconstructed/. **702** of those reconstructed methods are also
runtime-observed (all reconstructed bodies). The 3,575 entered methods are marked [runtime] in the module
semantic blocks and Runtime: observed in the per-module reports.

This is a stronger evidence class than static inference: those methods are
proven to execute in the real client. It is still not a proof of complete
semantics for every branch; it proves reachability and the observed JNI/field/
method surface for the toggle session. Methods that did not fire are left
marked as not observed rather than being silently upgraded.
