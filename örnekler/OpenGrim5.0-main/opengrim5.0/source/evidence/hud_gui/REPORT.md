# HUD/GUI logic-included clean tree

Date: 2026-11-09
Scope: `source/kuzi_logic/hud_gui/`

This tree carries the recovered HUD and GUI **logic**, not the reference
stubs from `source/kuzi_style`. Every class below was rebuilt from its original
file in `source/hud/` or `source/gui/`; method bodies were copied from the
recovered source and only packages, class names, shared base types, setting
types and a small number of lifecycle/accessor names were normalized.

## Summary

| Area | Files | Exact | Inferred | Partial | Reference |
|---|---:|---:|---:|---:|---:|
| HUD widgets (`hud/`) | 21 | 9 | 9 | 3 | 0 |
| GUI classes (`gui/`) | 46 | 29 | 0 | 6 | 11 |
| **Total** | **67** | **38** | **9** | **9** | **11** |

Status meanings:

- **exact** - every recovered body is present; only names/types/headers changed.
- **inferred** - body is present but a constant, label or unstructured block was
  reconstructed from the recovered geometry/behaviour.
- **partial** - **unresolved (partial)**: at least one method body was not
  recoverable and is explicitly marked in place; the rest of the class is real
  recovered logic.
- **reference** - **unresolved (reference)**: framework/host class whose shipped
  implementation is largely native. The recovered tree/layout/API bodies are
  preserved; native methods stay `native` and are not replaced with invented
  Java.

The two unresolved outcomes are therefore `partial` (known missing body) and
`reference` (native-body framework class). No class in this tree is a
throw-only skeleton.

## Normalization rules

1. Packages are `grim.hud` and `grim.gui`.
2. Class names follow the role names already used by `source/kuzi_style`.
3. HUD base classes are `HUDWidgetBase`, `HUDPanelBase` and `HUDInfoPillBase`.
   These use the clean `grim.hud.HudWidget` lifecycle (`onLoad`, `keepAlive`,
   `update`) plus `registerSettings(...)`.
4. Recovered setting objects are declared with the clean setting types:

   | Recovered type | Clean declaration | Used for |
   |---|---|---|
   | `a/AQ` | `grim.settings.BoolSetting` | toggles |
   | `a/bN` | `grim.settings.SliderSetting` | numeric sliders |
   | `a/bZ` | `grim.settings.GroupSetting` | option groups |
   | `a/ri` | `grim.settings.ModeSetting` | one-of options |
   | `a/AG` | `grim.settings.ColorSetting` | colour pickers |

   Group/row containers that are not settings (`a/bu`, `a/rR`) are renamed
   `OptionGroup`/`OptionRow` and marked unresolved.
5. Single-letter runtime types were renamed where the role is unambiguous
   (`a/z1` -> `PlayerSnapshot`, `a/oN` -> `HudLayoutNode`,
   `a/Pg` -> `ItemStack`, `a/CJY` -> `ItemRow`, ...). The full alias list is
   under "Unresolved mappings" below.
6. Obfuscated method names inside preserved bodies were left alone unless a
   clean counterpart is known. This is deliberate: renaming a call without
   evidence would invent behaviour.

## Class-name map (GUI)

| Original | Clean | Original | Clean |
|---|---|---|---|
| `a/yN` | `InternalClientGUIScreen` | `a/Q8` | `MinecraftScreenAdapter` |
| `a/yJ` | `ClientMenuMainScreenClickGUI` | `a/ru` | `ClientMenuBodyCategoryModule` |
| `a/yg` | `ScreenConstructionContextRecord` | `a/J0` | `ScreenRenderTask` |
| `a/o` | `ScreenOpenCloseHolder` | `a/Vt` | `GUIScreenServiceLK` |
| `a/Vk` | `GUIDrawContextFactory` | `a/Li` | `ClientGUIHUDRender` |
| `a/yF` | `AutoMarketModuleScreen` | `a/yM` | `SwingAnimationsModuleScreen` |
| `a/CuN` | `ClientUIHUDRuntime` | `a/R5` | `HUDSceneLayoutManager` |
| `a/II` | `UISceneRootRender` | `a/cJ` | `UISceneWrapperAround` |
| `a/OB` | `LowLevelUIRender` | `a/N3` | `HUDGroupContainerNode` |
| `a/CFF` | `HUDUIElementGroup` | `a/l0` | `HUDElementInstance` |
| `a/yT` | `GUIWidgetTreeRoot` | `a/Uj` | `GUIWidgetFactoryBuilder` |
| `a/HQ` | `BaseGUILayoutWidget` | `a/HO` | `GUIWindowLayerContainer` |
| `a/LA` | `TextLabelWidget` | `a/L0` | `FloatSliderWidget` |
| `a/L2` | `GenericValueButtonCycle` | `a/LM` | `ListWidget` |
| `a/Lv` | `DropdownWidget` | `a/LE` | `ToggleCheckboxWidget` |
| `a/LP` | `IntegerSliderWidget` | `a/LJ` | `TextInputFieldWidget` |
| `a/Lt` | `SupplierDrivenLabelWidget` | `a/Lu` | `IconWidget` |
| `a/VR` | `ButtonWidget` | `a/Vw` | `InteractiveWidgetBase` |
| `a/HG` | `SealedBooleanWidgetBase` | `a/LZ` | `SealedGenericValueWidget` |
| `a/LF` | `SealedIntegerWidgetBase` | `a/LN` | `SealedFloatWidgetBase` |
| `a/UI` | `HUDWidgetBase` | `a/UU` | `HUDPanelBase` |
| `a/UV` | `HUDInfoPillBase` | `a/eX` | `LayoutRectangleAnchorModel` |
| `a/Pe` | `GUIDrawRenderEvent` | `a/gF` | `GUIHostRenderContext` |

The case-only pair `a/L0`/`a/l0` is preserved as `FloatSliderWidget` and
`HUDElementInstance` in one flat `gui/` directory.

## HUD widgets (21)

| # | File | Original | Id | Status | Notes / blockers |
|---:|---|---|---:|---|---|
| 1 | `hud/UidInfoPill.java` | `a/UB` | 1001 | exact | Client name, UID and protect-name row preserved. B2-B5 |
| 2 | `hud/PlayerInfoPill.java` | `a/U4` | 1002 | exact | FPS/BPS smoothed through shared animation. B2-B5 |
| 3 | `hud/CoordinatesInfoPill.java` | `a/UC` | 1003 | exact | XYZ + facing rows preserved. B3-B5 |
| 4 | `hud/IslandWidget.java` | `a/UR` | 1004 | inferred | 12 elements + 500 ms sampler preserved; selection/dimming block reconstructed from stable result. B3-B5 |
| 5 | `hud/HotbarPanel.java` | `a/Uw` | 1005 | inferred | 9 slots + offhand + per-slot flash preserved; three option labels inferred; highlight config remains `null` as recovered. B3-B5 |
| 6 | `hud/ScoreboardPanel.java` | `a/U5` | 1006 | inferred | Sidebar row measurement/animation preserved; paddings restored as `PADDING=4`, first row 10 px. B3-B5 |
| 7 | `hud/ServerInfoPill.java` | `a/US` | 1007 | exact | Address + TPS rows preserved. B3-B5 |
| 8 | `hud/TargetCard.java` | `a/Ui` | 1008 | partial | Target/preview logic preserved; `rows(...)` health/armour builder is the known unrecovered body (returns `null`). B3-B5 |
| 9 | `hud/EffectsPanel.java` | `a/Ue` | 1009 | inferred | 200-tick alert threshold and effect/alert rows preserved; expiry colours unrecovered, chat body is a documented no-op. B3-B5 |
| 10 | `hud/MusicPlayer.java` | `a/Ub` | 1010 | exact | Synced/Static bar mode and now-playing state preserved. B3-B5 |
| 11 | `hud/NoticeStack.java` | `a/UL` | 1011 | inferred | Stack order, expiry and row colours preserved; startup gradient notice simplified. B3-B5 |
| 12 | `hud/ArmorPanel.java` | `a/U3` | 1012 | exact | Per-slot row cache and bottom-up armour order preserved. B3-B5 |
| 13 | `hud/KeybindPanel.java` | `a/Uz` | 1013 | inferred | Bind rebuild, sort and press flash preserved; Kv colour animation simplified. B2-B5 |
| 14 | `hud/CooldownsPanel.java` | `a/Un` | 1014 | exact | Potion effect rows + 20 TPS duration preserved. B3-B5 |
| 15 | `hud/StaffPanel.java` | `a/Ux` | 1015 | exact | 300 ms rescan, name de-duplication and sort preserved. B3-B5 |
| 16 | `hud/InventoryPanel.java` | `a/Ua` | 1016 | inferred | 27-slot main inventory at slot 9 inferred from recovered geometry; row cache preserved. B3-B5 |
| 17 | `hud/FeatureList.java` | `a/U9` | 1017 | inferred | Modern/classic arraylist, row identity cache, gradient rebuild and sorting preserved; font helper reconstructed as `Gp.m.M(14)`. B2-B5 |
| 18 | `hud/LockedTargetPill.java` | `a/Um` | 1018 | partial | Combat/crosshair target rows preserved; startup glyph-table hook has no recoverable body. B3-B5 |
| 19 | `hud/BaseFinderPanel.java` | `a/UK` | 1019 | inferred | 100 ms refresh, nearest/chunk flags and waypoint click preserved; message colours unrecovered. B3-B5 |
| 20 | `hud/RadarPanel.java` | `a/UT` | 1020 | partial | Waypoint and player layers preserved; `baseFinderLayer(...)` is the known unrecovered layer. B2-B5 |
| 21 | `hud/KeystrokesPanel.java` | `a/Uh` | 1021 | exact | WASD/mouse state, key labels and attack/use flash preserved. B2-B5 |

## GUI classes (46)

| # | File | Original | Role | Status | Notes / blockers |
|---:|---|---|---|---|---|
| 1 | `gui/InternalClientGUIScreen.java` | `a/yN` | internal screen base | exact | Lifecycle, input and render root preserved; `P()/A()` void overloads are `P1()/A1()`. B6-B7 |
| 2 | `gui/MinecraftScreenAdapter.java` | `a/Q8` | Screen adapter | exact | Every Screen callback forwards to the internal screen. B6-B7 |
| 3 | `gui/ClientMenuMainScreenClickGUI.java` | `a/yJ` | ClientMenu main screen | partial | 978x708 surface, body/title wiring preserved; static open/factory entries were native. B6-B7 |
| 4 | `gui/ClientMenuBodyCategoryModule.java` | `a/ru` | ClientMenu body | partial | Constructor, `P()` reset and `r()` refresh reconstructed; native entry points kept; `NIcon`/`YPage` renames for return-type collisions. B6-B7, B9 |
| 5 | `gui/ScreenConstructionContextRecord.java` | `a/yg` | screen context record | exact | Record + `y()`/`v()` factory preserved. B6-B7 |
| 6 | `gui/ScreenRenderTask.java` | `a/J0` | render task | exact | Captured screen/draw arguments replay preserved. B6-B7 |
| 7 | `gui/ScreenOpenCloseHolder.java` | `a/o` | open/close holder | exact | Lazy supplier + global client-screen flag preserved. B6-B7 |
| 8 | `gui/GUIScreenServiceLK.java` | `a/Vt` | screen service | reference | Identity map and close/routing surface preserved; shipped bodies partly native. B6-B7, B9 |
| 9 | `gui/GUIDrawContextFactory.java` | `a/Vk` | draw-context factory | exact | Extractor/draw-context bridge preserved. B6-B7 |
| 10 | `gui/ClientGUIHUDRender.java` | `a/Li` | GUI/HUD render hook | reference | Screen scheduling, HUD/loading entry points and state helpers preserved. B6-B7 |
| 11 | `gui/AutoMarketModuleScreen.java` | `a/yF` | Auto Market screen | partial | 1132x542 surface and content bind/refresh preserved; open/factory entries native. B6-B7, B9 |
| 12 | `gui/SwingAnimationsModuleScreen.java` | `a/yM` | Swing Animations screen | partial | 1184x516 surface and preview tick preserved; open/factory entries native. B6-B7, B9 |
| 13 | `gui/ClientUIHUDRuntime.java` | `a/CuN` | UI/HUD runtime | reference | Registry, root, renderer and HUD scene ownership preserved; event bodies native. B6-B7 |
| 14 | `gui/HUDSceneLayoutManager.java` | `a/R5` | HUD scene manager | reference | Group list, creation and render passes preserved. B6-B7 |
| 15 | `gui/UISceneRootRender.java` | `a/II` | UI scene root | reference | Node tree/layout/hit-test surface preserved; `z()` -> `layoutEngine()`, `q(Object[])` -> `qStatic`. B6-B7 |
| 16 | `gui/UISceneWrapperAround.java` | `a/cJ` | scene wrapper | reference | Root binding, offsets and hover/focus state preserved. B6-B7 |
| 17 | `gui/LowLevelUIRender.java` | `a/OB` | render-node base | reference | Full field/tree/layout API preserved; most virtual bodies native. B6-B7, B10 |
| 18 | `gui/HUDGroupContainerNode.java` | `a/N3` | HUD group node | reference | Group/model/renderer state preserved. B6-B7 |
| 19 | `gui/HUDUIElementGroup.java` | `a/CFF` | element group | exact | Element list, root binding and enable flag preserved. B6-B7 |
| 20 | `gui/HUDElementInstance.java` | `a/l0` | HUD element instance | reference | Model/renderer/container binding preserved; attach hook renamed `attach()`. B6-B7 |
| 21 | `gui/GUIWidgetTreeRoot.java` | `a/yT` | widget tree root | exact | Factory list, frame update and repaint flag preserved. B6-B7 |
| 22 | `gui/GUIWidgetFactoryBuilder.java` | `a/Uj` | widget factory | exact | All widget constructors preserved; widget and button lists separated. B6-B7 |
| 23 | `gui/BaseGUILayoutWidget.java` | `a/HQ` | layout widget base | exact | Sealed hierarchy, revision/dirty flag and child invalidation preserved. B6 |
| 24 | `gui/GUIWindowLayerContainer.java` | `a/HO` | window/layer | exact | Visibility setter + scene notification preserved. B6 |
| 25 | `gui/TextLabelWidget.java` | `a/LA` | text label | partial | Text/glyph storage preserved; `M(CharSequence)` and measurement remain unrecovered; `L()` -> `length()`, resize helper recovered. B6 |
| 26 | `gui/FloatSliderWidget.java` | `a/L0` | float slider | exact | Value get/set + scene notification preserved. B6 |
| 27 | `gui/GenericValueButtonCycle.java` | `a/L2` | value button | exact | Set-and-notify value holder preserved. B6 |
| 28 | `gui/ListWidget.java` | `a/LM` | list widget | reference | Parallel arrays, add/remove/replace, scroll and binding preserved; layout helpers native. B6 |
| 29 | `gui/DropdownWidget.java` | `a/Lv` | dropdown | exact | Trigger refresh + value selection preserved. B6 |
| 30 | `gui/ToggleCheckboxWidget.java` | `a/LE` | checkbox | exact | Boolean supplier bind + refresh preserved. B6 |
| 31 | `gui/IntegerSliderWidget.java` | `a/LP` | integer slider | exact | Int supplier bind + refresh preserved. B6 |
| 32 | `gui/TextInputFieldWidget.java` | `a/LJ` | text field | exact | Caret/value bind + refresh preserved. B6 |
| 33 | `gui/SupplierDrivenLabelWidget.java` | `a/Lt` | supplier label | exact | Supplier bind + cached value preserved. B6 |
| 34 | `gui/IconWidget.java` | `a/Lu` | icon | exact | Icon index + scene notification preserved. B6 |
| 35 | `gui/ButtonWidget.java` | `a/VR` | button | partial | Click action + factory notify preserved; hover/geometry update unrecovered. B6 |
| 36 | `gui/InteractiveWidgetBase.java` | `a/Vw` | interactive base | reference | Event timestamps, press state and dispatch surface preserved. B6 |
| 37 | `gui/SealedBooleanWidgetBase.java` | `a/HG` | sealed boolean base | exact | Permits window + checkbox. B6 |
| 38 | `gui/SealedGenericValueWidget.java` | `a/LZ` | sealed value base | exact | Permits value button, supplier label, dropdown. B6 |
| 39 | `gui/SealedIntegerWidgetBase.java` | `a/LF` | sealed integer base | exact | Permits integer slider + icon. B6 |
| 40 | `gui/SealedFloatWidgetBase.java` | `a/LN` | sealed float base | exact | Permits float slider + text input. B6 |
| 41 | `gui/HUDWidgetBase.java` | `a/UI` | HUD widget base | exact | Id/component/label/model/scale/lifecycle normalized to `HudWidget` + `registerSettings`. B2, B3, B8 |
| 42 | `gui/HUDPanelBase.java` | `a/UU` | HUD panel base | exact | Background/border toggles and open-factor easing preserved. B2, B8 |
| 43 | `gui/HUDInfoPillBase.java` | `a/UV` | info-pill base | exact | Row factory + per-frame row rendering preserved. B3, B4, B8 |
| 44 | `gui/LayoutRectangleAnchorModel.java` | `a/eX` | layout rectangle | exact | Width/height arithmetic/constants preserved. B6 |
| 45 | `gui/GUIDrawRenderEvent.java` | `a/Pe` | draw event context | exact | Factory/draw-stack begin-end preserved; duplicate `e()` is `e2()`. B6 |
| 46 | `gui/GUIHostRenderContext.java` | `a/gF` | host context | exact | Renderer/text/input, listener list and frame callbacks preserved. B6-B7 |

## Compile validation

`javac` was run over all 67 files with `source/kuzi_style/src/main/java` and
this tree on the source path. The compiler reached symbol resolution; **there
are no Java syntax errors** (no malformed braces, no illegal declarations, no
duplicate erasures after the renames). The tree is not a standalone compile
because it sits on top of the native runtime.

Last validation run (after structural fixes):

| Diagnostic | Count | Meaning |
|---|---:|---|
| `cannot find symbol` | 824 | unresolved native runtime/model types listed below |
| continuation lines (`symbol:`, `location:`) | 410 | details of the above |
| `package org.jspecify.annotations does not exist` | 27 | dependency not on the ad-hoc classpath |
| `method does not override ...` | 24 | supertypes are unresolved (Minecraft Screen, `lf`, `lK`) |
| missing Minecraft/Joml packages | 35 | client jars are not in this reference tree |
| `package Gp/V3 does not exist` | 2 | obfuscated helper types kept as evidence |

Structural problems found during validation and fixed in place:

- clean setting constructors no longer pass the widget as a `Setting` parent;
- `BaseGUILayoutWidget` child list now holds layout widgets (not interactive
  helpers), so revision invalidation type-checks;
- `TextLabelWidget.L()` -> `length()` (return-type clash with the base);
- `UISceneRootRender.z()` -> `layoutEngine()` and `q(Object[])` -> `qStatic`
  (clashes with inherited `z()`/`q(IA)`);
- `HUDElementInstance.i(Object[])` -> `attach()` to match its call site;
- `LowLevelUIRender` gained the child-move and hit-test entry points used by
  the scene root;
- three synthetic lambda declarations in `ClientMenuBodyCategoryModule` were
  marked `native` like the rest of the native surface.

## Compile blockers

**B1 - annotation dependency.** `org.jspecify.annotations.Nullable/NonNull` is
used by the recovered sources. Add the jspecify jar to the compile classpath.

**B2 - clean settings are declaration-only.** `source/kuzi_style` defines the
setting names and constructors but no value API. This tree uses the following
natural accessors, which must be added to the clean settings runtime:

```text
BoolSetting.get() / set(boolean) / visibleWhen(BooleanSupplier)
SliderSetting.get() / set(double) / suffix(String)
ModeSetting.is(String) / selectedIndex() / onChange(Runnable)
ColorSetting.getColor() / onChange(Runnable)
Setting.registerSettings(Setting...)
```

Without them, every HUD constructor and settings-driven body reports a
`cannot find symbol` on the accessor, not on the setting type itself.

**B3 - HUD model types.** The following renamed model types are referenced but
not declared in this tree (they live in native-core): `ArmorModel`,
`HotbarModel`, `ScoreboardModel`, `TargetCardModel`, `TimerModel`,
`MusicPlayerModel`, `NoticeModel`, `KeybindModel`, `StaffModel`,
`InventoryModel`, `FeatureListModel`, `TargetPillModel`, `BaseFinderModel`,
`RadarModel`, `KeystrokesModel`, `InfoPillModel`, `IslandModel`. They must
implement `HUDWidgetBase.Model` and provide the model fields used by the
preserved bodies.

**B4 - HUD shared runtime types.** `PlayerSnapshot`, `HudLayoutNode`,
`HudHitTest`, `ItemStack`, `ItemRow`, `HudInfoRow`, `HudInfoRowRender`,
`OptionGroup`, `OptionRow`, `Text`, `AnimationClock`, `AnimatedFloat`,
`AnimationConfig`, `FrameTimer`, `FlashTimer`, `ModelRefresher`, `TimerRow`,
`NoticeRow`, `KeybindRow`, `HotbarSlotRow`, `FeatureRow`,
`ModuleRowRenderer`, `BaseFinderRow`, `BaseLocation`, `Waypoint`,
`MarkerCache`, `ZoomAnimation`, `SidebarLayout`, `SidebarObjective`,
`SidebarLine`, `ScoreboardRow`, `IslandElement`, `PlayerEntity`.

**B5 - client singletons/helpers.** Preserved bodies still call the recovered
client surfaces `_P`, `ia`, `an`, `zP`, `CFi`, `Gp`, `wK`, `v_`, `Bm`, `QO`,
`sm`, `aD`, `M`, `E`, `Vc`, etc. These are evidence names from the shipped
jar; they are not reconstructed here because their mappings are not exact.

**B6 - GUI runtime/native types.** The GUI framework still depends on
`lK`, `lf`, `IF`, `BV`, `NS`, `ZZ`, `vG`, `nQ`, `UD`, `TK`, `C0B`, `Po`,
`V5`, `V9`, `VK`, `Ve`, `Vn`, `EQ`, `nV`, `C0R`, `lN`, `LH`, `WA`, `I8`, and
the remaining native node/style helpers. These are the real native-core
surface, not placeholders.

**B7 - Minecraft/Mojang jars.** `net.minecraft.client.*`, `DeltaTracker`,
`GuiGraphicsExtractor`, `Screen`, `Component`, `org.joml.*` and
`com.mojang.*` must be on the classpath for the adapter/draw-context classes.

**B8 - HUD base model contract.** `HUDWidgetBase.Model` declares
`configure(boolean,float)`, `openFactor()` and `openFactor(double)`.
The recovered model bodies used obfuscated `d(...)`/`m()` methods; these three
names are the clean mapping and must be implemented by each model.

**B9 - remaining native methods.** Native declarations are intentionally
preserved in `ClientMenuBodyCategoryModule`, `GUIScreenServiceLK`,
`ClientMenuMainScreenClickGUI`, `AutoMarketModuleScreen`,
`SwingAnimationsModuleScreen` and the GUI framework classes. Compiling those
files is legal; executing them requires the recovered native library.

**B10 - reference-only hit-test/move helpers.** `LowLevelUIRender.v(float,float)`
is a stub returning node visibility because the original hit-test body was
native. `LowLevelUIRender.n(LowLevelUIRender,float)` performs an index move
instead of the original native layout move. Both are marked in source and are
not claimed as exact.

## Unresolved mappings kept in source

| Recovered | Clean name used here | Confidence |
|---|---|---|
| `a/z1` | `PlayerSnapshot` | high (player/world snapshot) |
| `a/oN` | `HudLayoutNode` | high |
| `a/qk` | `HudHitTest` | medium |
| `a/Pg` | `ItemStack` | high |
| `a/CJY` | `ItemRow` | high |
| `a/ZE` | `AnimationClock` | high |
| `a/Le` | `AnimatedFloat` | high |
| `a/aZ` | `FrameTimer` | high |
| `a/tx` | `FlashTimer` | high |
| `a/OD` | `ModelRefresher` | high |
| `a/rm` | `HudInfoRow` | high |
| `a/sc` | `HudInfoRowRender` | medium |
| `a/bu` | `OptionGroup` | medium |
| `a/rR` | `OptionRow` | medium |
| `a/FG` | `TimerRow` | high |
| `a/bY` | `NoticeRow` | high |
| `a/nY` | `KeybindRow` | high |
| `a/CEh` | `HotbarSlotRow` | high |
| `a/M6` | `FeatureRow` | high |
| `a/C0d` | `ModuleRowRenderer` | medium |
| `a/M0` | `BaseFinderRow` | high |
| `a/CFj` | `BaseLocation` | medium |
| `a/Dp` | `Waypoint` | high |
| `a/ze` | `MarkerCache` | high |
| `a/sb` | `ZoomAnimation` | medium |
| `a/S4` | `SidebarLayout` | medium |
| `a/Rr` | `SidebarObjective` | high |
| `a/CEs` | `PlayerEntity` | high |
| `a/lN` | `HudElement` (base) | low |
| `a/V5` | `InteractiveHelper` (base) | low |

## Files and non-goals

- Inputs were read only. Nothing under `source/hud`, `source/gui`,
  `source/kuzi_style` or any other tree was modified.
- The tree is a human-readable reference surface, not a replacement for the
  native-core jar. It deliberately does not invent bodies for the methods
  marked unrecovered.
- The 21 HUD files and 46 GUI files requested are all present; `L0` and `l0`
  are separate clean classes so the case-only collision cannot reappear.
