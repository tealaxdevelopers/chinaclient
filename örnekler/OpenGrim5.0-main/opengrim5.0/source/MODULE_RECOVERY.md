# MODULE_RECOVERY - native-pseudocode pass

Date: 2026-11-08
Scope: `final_source/modules` only (read-only use of `native_map`, `mapping`, and `native_pseudo`).
No Minecraft process was launched.

## Headline

| Item | Count |
|---|---:|
| Stub methods at start of pass | **314** |
| Stubs recovered from **IDA native pseudocode** | **0** |
| Stubs recovered from **surviving Java bytecode / recovered Java bodies** | **19** |
| Stubs remaining untouched | **295** |
| Module classes in the native map | 114 |
| Native declarations left unchanged | 1,318 |

**The requested native-pseudocode path does not apply to these stubs.** Every
`// Body not recovered` / `UnsupportedOperationException("not recovered")`
stub is a **non-native** method whose body was compiled to ordinary JVM
bytecode. The native map contains only methods registered through
`RegisterNatives`; none of the 314 stubs has a `(class, method, descriptor)`
row in `native_map/module_methods.csv`.

Verification after the 19 edits: `module_methods.csv` has 3,618 native
methods in 114 classes. Of the remaining 295 stubs, **54** are in classes that
also contain native methods, but **0** match any native method by name +
descriptor; the other **241** are in classes with no native methods at all.

The six "priority" modules named in the task are all non-native classes:
Scaffold (`a.uv`), Base Finder (`a.U2`), Full Bright (`a.uK`), Predictions
(`a.Uo`), Speed (`a.uA`) and Nuker (`a.u4`) have **0 rows** in
`native_map/module_methods.csv` and therefore no native methods. Base
Finder's file header also states `Native core: 0 native declaration(s); no
native methods.` No pseudocode can exist for them.

## Why the generated pseudocode did not help

`native_pseudo/` contains 3,500 `.c` files (the generator reported
`ok=3500 fail=118` for 3,618 mapped native methods). **All 3,500 files are
exactly 61 bytes** and contain the same shape:

```c
void sub_46EF39791AE0()
{
  JUMPOUT(0x46EF39791AE2LL);
}
```

The input `.i64` had stale function analysis: IDA knew the `.pdata` extents,
but the function bytes had not been re-decoded, so Hex-Rays stopped after the
first opcode pair. The fix was validated on a copy of the database:

```python
start, end = func.start_ea, func.end_ea
ida_funcs.del_func(start)
ida_bytes.del_items(start, ida_bytes.DELIT_SIMPLE, end - start)
a = start
while a < end:
    ln = idc.create_insn(a)
    if ln <= 0:
        break
    a += ln
ida_funcs.add_func(start, end)
cf = ida_hexrays.decompile(start)
```

After this repair, real pseudocode appears (e.g. `a.h6.W` = 5,449 chars,
`a.h2.O` = 403,862 chars), but it is raw JNI-level C++: `JNIEnv` vtable slots,
`FindClass`/`GetFieldID`/`GetObjectField`, and encrypted-pool offsets. The
repaired examples and the field-name resolution are in
`native_pseudo/_sample/`. This is usable for native declarations, not for the
295 bytecode stubs.

## Recovered stubs (19)

All bodies below were taken from the surviving bytecode listings / recovered
Java in `grim_re/modules_src_all` and cross-checked against the final class
fields. No decoder calls, `c<...>`/`b<...>` pseudo-calls, `CallSite`, or
`invokedynamic` residue was introduced.

| # | File | Method | Basis |
|---:|---|---|---|
| 1 | `VISUALS/XRay.java` | `p(i9)` | bytecode; `u.m() || slider.f() > 0` |
| 2 | `VISUALS/XRay.java` | `p(i9, boolean)` | bytecode; `u.m() || (slider.f() > 0 && flag)` |
| 3 | `VISUALS/XRay.java` | `V(i9)` | bytecode; `u.m() ? 1.0F : slider.O()/100` |
| 4 | `COMBAT/KillAura.java` | `f(cC)` | bytecode enum constants `cC.A` / `oD.Q` |
| 5 | `PLAYER/Nuker.java` | `l(Object[])` (`boolean`) | full Java body in `modules_src_all` |
| 6 | `PLAYER/Nuker.java` | `l()` (`AQ`) | full Java body: `return this.G` -> `toggle2` |
| 7 | `PLAYER/Freecam.java` | `j(Jf)` | full Java body: `this.m(false)` |
| 8 | `PLAYER/Freecam.java` | `g()` (`AQ`) | full Java body: `return this.a` -> `toggle1` |
| 9 | `VISUALS/Ambience.java` | `b()` | bytecode + field order map (`d`->`modeEntry16`) |
| 10 | `VISUALS/Ambience.java` | `w()` | bytecode + field order map (`o`->`modeEntry18`) |
| 11 | `VISUALS/Ambience.java` | `Y(long)` | bytecode: `J.P() || o.P()` |
| 12 | `VISUALS/Ambience.java` | `W()` | bytecode: super, `I.F(...)`, `I.v()`, `S.clear()` |
| 13 | `VISUALS/Ambience.java` | `f()` | bytecode via the recovered `Y(long)` logic |
| 14 | `VISUALS/Glow.java` | `P(SI)` | bytecode: entity lookup + `boolSetting.f()` |
| 15 | `VISUALS/TargetESP.java` | `C(Object[])` | bytecode: `an.L.B().s()` + `instanceof zr` |
| 16 | `VISUALS/HandChams.java` | `D()` (`boolean`) | bytecode: `k() && ia.N().L().e().e()` |
| 17 | `VISUALS/ShieldStatus.java` | `f(cC)` | bytecode: `cC.A`/`cC.o` -> `oD.o` |
| 18 | `VISUALS/BaseFinder.java` | `H(Object[])` (`OptionalLong`) | bytecode: trim/parse/empty/hashCode fallback |
| 19 | `VISUALS/BaseFinder.java` | `H(Object[])` (`void`) | bytecode: add option when the group option is set |

## Untouched stubs

295 method-level stubs remain. Machine-readable list:
`native_pseudo/_stubs_final.tsv` (module, class, method, descriptor, line,
stub kind, source file). Per module:

| Module | Category | Remaining |
|---|---|---:|
| Scaffold | MOVEMENT | 36 |
| Nuker | PLAYER | 17 |
| Full Bright | PLAYER | 15 |
| Predictions | VISUALS | 15 |
| Auto Drain | COMBAT | 13 |
| Base Finder | VISUALS | 13 |
| Clutch | MOVEMENT | 11 |
| Leak ESP | VISUALS | 11 |
| Sprint | MOVEMENT | 11 |
| Anti Trap | PLAYER | 8 |
| Ambience | VISUALS | 6 |
| Auto Armor | COMBAT | 6 |
| Hole ESP | VISUALS | 6 |
| Logout Spots | VISUALS | 6 |
| Speed | MOVEMENT | 6 |
| Trails | VISUALS | 6 |
| Trajectories | VISUALS | 6 |
| Activity Radar | VISUALS | 5 |
| 2D ESP | VISUALS | 4 |
| Chams | VISUALS | 4 |
| Freecam | PLAYER | 4 |
| Pearl Chaser | COMBAT | 4 |
| Swing Animations | VISUALS | 4 |
| Trap ESP | VISUALS | 4 |
| Arrows | VISUALS | 3 |
| Auto Trap | COMBAT | 3 |
| Circle ESP | VISUALS | 3 |
| Hand Chams | VISUALS | 3 |
| Jump Circle | VISUALS | 3 |
| Pop Chams | VISUALS | 3 |
| Refill | COMBAT | 3 |
| Teams | CLIENT | 3 |
| Tunnel ESP | VISUALS | 3 |
| Aim Assist | COMBAT | 2 |
| Anti Invisible | PLAYER | 2 |
| Auto Web | COMBAT | 2 |
| Backtrack | COMBAT | 2 |
| Fake Lag | COMBAT | 2 |
| Fast Accel | MOVEMENT | 2 |
| Firework Spots | VISUALS | 2 |
| Kill Aura | COMBAT | 2 |
| No Clip | PLAYER | 2 |
| Projectile Aim Bot | COMBAT | 2 |
| Sound ESP | VISUALS | 2 |
| Target ESP | VISUALS | 2 |
| View Model | VISUALS | 2 |
| Wind Charge Deflect | COMBAT | 2 |
| Anti Blind | VISUALS | 1 |
| Anti Bot | COMBAT | 1 |
| Anti Web | MOVEMENT | 1 |
| Aspect Ratio | VISUALS | 1 |
| Auto Mace | COMBAT | 1 |
| Blink | MOVEMENT | 1 |
| Cart Pearl Catch | COMBAT | 1 |
| China Hat | VISUALS | 1 |
| Entity ESP | VISUALS | 1 |
| Friend Indicator | VISUALS | 1 |
| Health Indicators | VISUALS | 1 |
| Hitbox | COMBAT | 1 |
| Resource Pack Bypass | CLIENT | 1 |
| Shield Status | VISUALS | 1 |
| Skeleton ESP | VISUALS | 1 |
| Target Margin | COMBAT | 1 |
| Tracers | VISUALS | 1 |
| Transactions | CLIENT | 1 |
| XRay | VISUALS | 1 |

Remaining by category: VISUALS 126, MOVEMENT 68, COMBAT 48, PLAYER 48,
CLIENT 5.

## Uncertain / deliberately skipped translations

These are the nearby cases where a body could be guessed but was **not**
changed:

- `Ambience.E()` - bytecode calls `L()Z`, but `Ambience` already declares
  `public bZ L()`. Java cannot overload by return type, so the boolean method
  has no legal Java name in the cleaned class. Left as a stub.
- `Teams.d(CEs)` - bytecode is `this.L() && this.r.contains(param1)`, but
  `L()Z` is absent from the recovered `Teams` class (only `L(Y5)` exists).
  Adding the call would leave an unresolved method; left as a stub.
- `Trails.y(Yw)` - same collision: bytecode calls `k()Z`, while the cleaned
  class has `public HI k()`.
- `BaseFinder.l(Object[])` - body needs a decoded setting label
  (`new n5(<string>, ...)`); only the encrypted pool holds that text.
- `Predictions.I(Object[])` and `2DESP.q(Yo)` - gated by decoded boolean
  sentinels whose value is not recoverable from the bytecode alone.
- `Auto Trap R(Object[])` - full Java body exists but needs the class static
  key `cb` (omitted from the cleaned class) to unpack the dispatch long.
- `Scaffold.u/h`, `Nuker.T/Y/u/...` - the same missing static-key problem;
  the recovered Java bodies still contain `ab ^ key` expressions.
- All constructor stubs (`KillAura()`, `Ambience()`, `Predictions()`, ...)
  remain: their bodies are dominated by encrypted option tables and setting
  defaults, and inventing defaults would change behavior.

## Notes on native declarations

1,318 `native` declarations remain as-is. They are not counted as stubs and
were not converted: the repaired JNI pseudocode is available for them, but
each conversion would need per-method field/method resolution. Five getter
samples are preserved in `native_pseudo/_sample/` to show the pattern
(`GetFieldID` + `GetObjectField`); they were not applied to the module files
because they are not `// Body not recovered` stubs.

## Validation performed

- Stub count before/after: 314 -> 295 (19 method-level bodies replaced).
- Brace balance checked on all 10 touched files (24/24, 77/77, 60/60,
  103/103, 27/27, 9/9, 3/3, 39/39, 44/44, 7/7).
- No `Body not recovered` / `UnsupportedOperationException` remains in the
  19 replaced methods.
- No new imports or settings were introduced; no IDs/defaults/labels changed.
- No Minecraft launch.

---

## Continuation pass (2026-11-08, later)

A follow-up pass reduced the remaining method-level stubs from **295 to 291**
(4 recovered) and repaired all ten parser-error files.

Newly recovered:

| File | Method | Basis |
|---|---|---|
| `modules/CLIENT/Teams.java` | `L(Y5)` | bytecode `a/um.L`; scoreboard/team membership loop |
| `modules/CLIENT/Teams.java` | `f(Object[])` | bytecode `a/um.f`; name or team-colour match |
| `modules/CLIENT/Teams.java` | `d(CEs)` | bytecode `a/um.d`; `L() && r.contains(entity)` |
| `modules/COMBAT/AutoArmor.java` | `U(Object[])` | `CFi.A(entity) > minimumDurability.f()` |

Parser repair: `Protect`, `BlockESP`, `Nametags`, `Outlines`, `Particles`,
`SoulEffects`, `AutoHitCrystal`, `AutoTrap`, `KillAura`, `WindChargeDeflect`
now have **0 syntax errors** under `javac -proc:none`. The CFR `** GOTO` /
`lblN:` residue was converted to comments and `LambdaMetafactory` pseudo-calls
were converted to real lambdas or clearly marked placeholders.

Native pseudocode: the 3,500 `.c` files were all 61-byte `JUMPOUT(start+2)`
stubs caused by stale function analysis. Refreshing function flags
(`set_func_flags`) before `decompile` produces real Hex-Rays output, but that
output is JNI dispatch / J2CC VM glue. **0 of the remaining 291 stubs match a
native method** in `module_methods.csv`, so the pseudocode still cannot supply
their Java bodies.

See `grim_clean/MODULE_RECOVERY.md` for the full continuation report, including
the 1,170 case-only jar class-name collisions.
