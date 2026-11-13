# Kuzi-style logic-included mixin tree

Generated from `source/hooks/` (97 recovered hook/Mixin classes). Every
file contains the recovered method bodies for that target: named Fabric/Sodium
handlers, client-inlined hook methods, and MixinExtras bridge helpers. No file is
an empty shell. Method bodies are copied from the recovered source and only
symbol-normalized (legal handler names, module class names, `b.b` ->
`CancellableEvent`, and readable bridge facade names).

## Summary

| Metric | Count |
|---|---:|
| Hook/Mixin classes | 97 |
| Named handlers recovered | 232 (index.csv records 231) |
| Client-inlined hook methods recovered | 355 |
| Support bridge methods recovered | 120 |
| MixinExtras bridge helpers recovered | 12 |
| Status: exact | 19 |
| Status: inferred | 74 |
| Status: unresolved | 4 |
| Mapping: exact | 19 |
| Mapping: partial | 74 |
| Mapping: unresolved | 4 |
| Support files (not one of the 97) | 1 (`CancellableEvent.java`) |

`index.csv` records 231 named handlers. This tree detects 232 non-bridge
handlers because it also counts the recovered `modify$`/`modifyReturnValue$`
helpers; the 12 `$mixinextras$bridge$` plumbing methods are reported separately.

## Status definitions

- **exact** - every hook body for the class was recovered, no unresolved
  `a.*` helper type is referenced, and no constructor required rewriting.
  Method bodies are verbatim apart from the documented symbol normalization.
  Opaque `GrimBridge`/`HookBridge`/`EventBus`/`RenderBridge` calls are a
  compile/runtime blocker but do not change this logic-extraction status.
- **inferred** - the hook bodies are complete, but one or more helper/event types
  remain obfuscated (`a.*`), or a constructor body had to be moved into a
  `recovered$init` method. The injection point itself is always documented as
  inferred in the per-method comment.
- **unresolved** - the class is a Grim runtime bridge (`a.fR`, `a.La`, `a.Li`,
  `a.QO`); its call targets are opaque native/decoder/event-bus operations and are
  preserved but not semantically resolved.

## Per-class report

| # | Mixin class | Target | Kind | Handlers | Client | Status | Mapping | Unresolved types | Compile blockers |
|---:|---|---|---|---:|---:|---|---|---|---|
| 1 | `FRMixin` | `a.fR` | support | 0 | 7 | unresolved | unresolved | a.vP | support bridge / opaque runtime; unresolved a.vP; opaque bridge facade |
| 2 | `LaMixin` | `a.La` | support | 0 | 41 | unresolved | unresolved | a.C0X, a.CEq, a.CF, a.CFa, a.CPQ, a.CPq (+45 more) | support bridge / opaque runtime; CFR try/catch scaffolding (not Java-parseable); unresolved a.C0X, a.CEq, a.CF, a.CFa, a.CPQ, a.CPq (+45 more); opaque bridge facade; Minecraft/Fabric classpath |
| 3 | `LiMixin` | `a.Li` | support | 0 | 56 | unresolved | unresolved | a.BJ, a.C02, a.C0B, a.C0l, a.CF, a.CI (+69 more) | support bridge / opaque runtime; CFR try/catch scaffolding (not Java-parseable); unresolved a.BJ, a.C02, a.C0B, a.C0l, a.CF, a.CI (+69 more); opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath |
| 4 | `QOMixin` | `a.QO` | support | 0 | 16 | unresolved | unresolved | a.EventHandler, a.Jn, a.aB, a.v1, a.z4 | support bridge / opaque runtime; CFR try/catch scaffolding (not Java-parseable); unresolved a.EventHandler, a.Jn, a.aB, a.v1, a.z4; opaque bridge facade |
| 5 | `GlCommandEncoderMixin` | `com.mojang.blaze3d.opengl.GlCommandEncoder` | hook | 0 | 1 | inferred | partial | a.ve | unresolved a.ve; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 6 | `GlDeviceMixin` | `com.mojang.blaze3d.opengl.GlDevice` | hook | 1 | 3 | inferred | partial | a.c0, a.mg | unresolved a.c0, a.mg; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 7 | `GlProgramMixin` | `com.mojang.blaze3d.opengl.GlProgram` | hook | 0 | 3 | inferred | partial | a.c0 | unresolved a.c0; CFR synthetic $SwitchMap$ field; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 8 | `FramerateLimitTrackerMixin` | `com.mojang.blaze3d.platform.FramerateLimitTracker` | hook | 0 | 1 | inferred | partial | a.Q8 | unresolved a.Q8; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 9 | `WindowMixin` | `com.mojang.blaze3d.platform.Window` | hook | 2 | 6 | inferred | partial | a.G6, a.Y3 | unresolved a.G6, a.Y3; opaque bridge facade; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 10 | `CommandEncoderMixin` | `com.mojang.blaze3d.systems.CommandEncoder` | hook | 0 | 15 | inferred | partial | a.F0, a.oR | unresolved a.F0, a.oR; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 11 | `RenderPassMixin` | `com.mojang.blaze3d.systems.RenderPass` | hook | 0 | 1 | inferred | partial | a.je | unresolved a.je; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 12 | `IntermediaryShaderModuleMixin` | `com.mojang.blaze3d.vulkan.glsl.IntermediaryShaderModule` | hook | 0 | 2 | inferred | partial | a.c0 | unresolved a.c0; CFR synthetic $SwitchMap$ field; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 13 | `VulkanDeviceMixin` | `com.mojang.blaze3d.vulkan.VulkanDevice` | hook | 0 | 1 | inferred | partial | a.c0 | unresolved a.c0; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 14 | `CameraMixin` | `net.minecraft.client.Camera` | hook | 2 | 5 | inferred | partial | a.mz, a.pi, a.po, a.ro | unresolved a.mz, a.pi, a.po, a.ro; opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 15 | `ClientClockManagerMixin` | `net.minecraft.client.ClientClockManager` | hook | 0 | 1 | exact | exact | - | opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 16 | `DeltaTracker_TimerMixin` | `net.minecraft.client.DeltaTracker$Timer` | hook | 0 | 1 | inferred | partial | a.aD | unresolved a.aD; grim.mixin.Mixin |
| 17 | `BossHealthOverlayMixin` | `net.minecraft.client.gui.components.BossHealthOverlay` | hook | 0 | 1 | inferred | partial | a.TV, a.UR, a.ia | unresolved a.TV, a.UR, a.ia; opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 18 | `ChatComponentMixin` | `net.minecraft.client.gui.components.ChatComponent` | hook | 0 | 2 | inferred | partial | a.Dr | unresolved a.Dr; opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 19 | `CommandSuggestionsMixin` | `net.minecraft.client.gui.components.CommandSuggestions` | hook | 0 | 1 | exact | exact | - | opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 20 | `ContainerEventHandlerMixin` | `net.minecraft.client.gui.components.events.ContainerEventHandler` | hook | 0 | 3 | inferred | partial | a.C0B, a.G6, a.J3, a.Ja, a.Je, a.aW (+1 more) | unresolved a.C0B, a.G6, a.J3, a.Ja, a.Je, a.aW (+1 more); Minecraft/Fabric classpath; grim.mixin.Mixin |
| 21 | `FontMixin` | `net.minecraft.client.gui.Font` | hook | 0 | 1 | exact | exact | - | opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 22 | `GuiMixin` | `net.minecraft.client.gui.Gui` | hook | 5 | 3 | inferred | partial | a.Vt, a.YY | unresolved a.Vt, a.YY; opaque bridge facade; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 23 | `HudMixin` | `net.minecraft.client.gui.Hud` | hook | 23 | 11 | inferred | partial | a.C0l, a.Cq, a.M7, a.Ms, a.Q8, a.TV (+5 more) | unresolved a.C0l, a.Cq, a.M7, a.Ms, a.Q8, a.TV (+5 more); opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 24 | `GuiRendererMixin` | `net.minecraft.client.gui.render.GuiRenderer` | hook | 6 | 7 | inferred | partial | a.C0l | unresolved a.C0l; opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 25 | `GuiEntityRendererMixin` | `net.minecraft.client.gui.render.pip.GuiEntityRenderer` | hook | 0 | 1 | exact | exact | - | opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 26 | `ChatScreenMixin` | `net.minecraft.client.gui.screens.ChatScreen` | hook | 0 | 4 | inferred | partial | a.C0B, a.G6, a.J9, a.JK, a.JR, a.Jz (+2 more) | unresolved a.C0B, a.G6, a.J9, a.JK, a.JR, a.Jz (+2 more); opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 27 | `AbstractContainerScreenMixin` | `net.minecraft.client.gui.screens.inventory.AbstractContainerScreen` | hook | 3 | 5 | inferred | partial | a.km, a.po, a.zL | unresolved a.km, a.po, a.zL; opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 28 | `KeyboardHandlerMixin` | `net.minecraft.client.KeyboardHandler` | hook | 3 | 2 | inferred | partial | a.Ar, a.CNx, a.Cq, a.LD, a.Yh, a.fS | unresolved a.Ar, a.CNx, a.Cq, a.LD, a.Yh, a.fS; opaque bridge facade; CFR synthetic $SwitchMap$ field; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 29 | `KeyMappingMixin` | `net.minecraft.client.KeyMapping` | hook | 0 | 1 | inferred | partial | a.Yb, a.lV | unresolved a.Yb, a.lV; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 30 | `MinecraftMixin` | `net.minecraft.client.Minecraft` | hook | 21 | 19 | inferred | partial | a.C, a.C0l, a.D6, a.Jf, a.L1, a.NW (+15 more) | unresolved a.C, a.C0l, a.D6, a.Jf, a.L1, a.NW (+15 more); opaque bridge facade; CFR synthetic $SwitchMap$ field; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 31 | `PlayerModelMixin` | `net.minecraft.client.model.player.PlayerModel` | hook | 0 | 1 | inferred | partial | a.C0F, a.CN4, a.Dr, a.a_ | unresolved a.C0F, a.CN4, a.Dr, a.a_; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 32 | `MouseHandlerMixin` | `net.minecraft.client.MouseHandler` | hook | 5 | 5 | inferred | partial | a.Ar, a.CNx, a.Cq, a.ER, a.LD, a.YL (+6 more) | unresolved a.Ar, a.CNx, a.Cq, a.ER, a.LD, a.YL (+6 more); opaque bridge facade; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 33 | `ClientCommonPacketListenerImplMixin` | `net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl` | hook | 1 | 2 | inferred | partial | a.s7 | unresolved a.s7; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 34 | `ClientLevelMixin` | `net.minecraft.client.multiplayer.ClientLevel` | hook | 7 | 11 | inferred | partial | a.JC, a.Jm, a.Yr, a.Yv, a.pi, a.su (+1 more) | unresolved a.JC, a.Jm, a.Yr, a.Yv, a.pi, a.su (+1 more); Minecraft/Fabric classpath; grim.mixin.Mixin |
| 35 | `ClientPacketListenerMixin` | `net.minecraft.client.multiplayer.ClientPacketListener` | hook | 19 | 15 | inferred | partial | a.FI, a.Jx, a.Rq, a.Y2, a.YD, a.Yc (+1 more) | unresolved a.FI, a.Jx, a.Rq, a.Y2, a.YD, a.Yc (+1 more); opaque bridge facade; CFR synthetic $SwitchMap$ field; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 36 | `MultiPlayerGameModeMixin` | `net.minecraft.client.multiplayer.MultiPlayerGameMode` | hook | 7 | 9 | inferred | partial | a.ER, a.Ms, a.SI, a.TU, a.Yz, a._M (+4 more) | unresolved a.ER, a.Ms, a.SI, a.TU, a.Yz, a._M (+4 more); opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 37 | `RegistryDataCollectorMixin` | `net.minecraft.client.multiplayer.RegistryDataCollector` | hook | 1 | 2 | inferred | partial | a.s7 | unresolved a.s7; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 38 | `OptionInstanceMixin` | `net.minecraft.client.OptionInstance` | hook | 0 | 1 | exact | exact | - | Minecraft/Fabric classpath; grim.mixin.Mixin |
| 39 | `ParticleEngineMixin` | `net.minecraft.client.particle.ParticleEngine` | hook | 2 | 2 | inferred | partial | a.Dr | unresolved a.Dr; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 40 | `AbstractClientPlayerMixin` | `net.minecraft.client.player.AbstractClientPlayer` | hook | 0 | 1 | inferred | partial | a.Sl, a.cR, a.su | unresolved a.Sl, a.cR, a.su; opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 41 | `ClientInputMixin` | `net.minecraft.client.player.ClientInput` | hook | 0 | 1 | inferred | partial | a.BJ, a.JO | unresolved a.BJ, a.JO; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 42 | `KeyboardInputMixin` | `net.minecraft.client.player.KeyboardInput` | hook | 0 | 1 | inferred | partial | a.F7, a.YC, a.YV, a.tS, a.yt | unresolved a.F7, a.YC, a.YV, a.tS, a.yt; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 43 | `LocalPlayerMixin` | `net.minecraft.client.player.LocalPlayer` | hook | 3 | 15 | inferred | partial | a.BJ, a.Dr, a.ER, a.Ji, a.Jp, a.P2 (+4 more) | unresolved a.BJ, a.Dr, a.ER, a.Ji, a.Jp, a.P2 (+4 more); opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 44 | `FluidRendererMixin` | `net.minecraft.client.renderer.block.FluidRenderer` | hook | 2 | 1 | inferred | partial | a.Ro, a.Yf | unresolved a.Ro, a.Yf; CFR synthetic $SwitchMap$ field; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 45 | `ModelBlockRendererMixin` | `net.minecraft.client.renderer.block.ModelBlockRenderer` | hook | 2 | 3 | exact | exact | - | opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 46 | `BlockEntityRenderDispatcherMixin` | `net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher` | hook | 0 | 1 | inferred | partial | a.CJo, a.FJ, a.YB | unresolved a.CJo, a.FJ, a.YB; opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 47 | `BlockEntityRendererMixin` | `net.minecraft.client.renderer.blockentity.BlockEntityRenderer` | hook | 0 | 1 | inferred | partial | a.C03, a.JQ | unresolved a.C03, a.JQ; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 48 | `DynamicUniformStorageMixin` | `net.minecraft.client.renderer.DynamicUniformStorage` | hook | 0 | 2 | exact | exact | - | opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 49 | `EntityRendererMixin` | `net.minecraft.client.renderer.entity.EntityRenderer` | hook | 1 | 4 | inferred | partial | a.Dr | unresolved a.Dr; opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 50 | `FishingHookRendererMixin` | `net.minecraft.client.renderer.entity.FishingHookRenderer` | hook | 0 | 1 | exact | exact | - | opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 51 | `CapeLayerMixin` | `net.minecraft.client.renderer.entity.layers.CapeLayer` | hook | 1 | 1 | inferred | partial | a.Dr | unresolved a.Dr; opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 52 | `PlayerItemInHandLayerMixin` | `net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer` | hook | 0 | 1 | inferred | partial | a.RW | unresolved a.RW; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 53 | `WingsLayerMixin` | `net.minecraft.client.renderer.entity.layers.WingsLayer` | hook | 0 | 1 | exact | exact | - | opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 54 | `LivingEntityRendererMixin` | `net.minecraft.client.renderer.entity.LivingEntityRenderer` | hook | 1 | 2 | inferred | partial | a.Dr, a.SI, a.TU, a.Yi, a.su | unresolved a.Dr, a.SI, a.TU, a.Yi, a.su; opaque bridge facade; CFR synthetic $SwitchMap$ field; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 55 | `AvatarRendererMixin` | `net.minecraft.client.renderer.entity.player.AvatarRenderer` | hook | 0 | 1 | inferred | partial | a.D6, a.Dr, a.a_, a.su, a.zr | unresolved a.D6, a.Dr, a.a_, a.su, a.zr; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 56 | `FeatureRenderDispatcher_PreparedFrameMixin` | `net.minecraft.client.renderer.feature.FeatureRenderDispatcher$PreparedFrame` | hook | 0 | 5 | inferred | partial | a.F0 | unresolved a.F0; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 57 | `FeatureRenderDispatcherMixin` | `net.minecraft.client.renderer.feature.FeatureRenderDispatcher` | hook | 2 | 2 | inferred | partial | a.WO | unresolved a.WO; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 58 | `FogRendererMixin` | `net.minecraft.client.renderer.fog.FogRenderer` | hook | 1 | 2 | inferred | partial | a.Dr, a.Ex | unresolved a.Dr, a.Ex; opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 59 | `GameRendererMixin` | `net.minecraft.client.renderer.GameRenderer` | hook | 5 | 8 | inferred | partial | a.Dr, a.ER, a.Jn, a.Ki, a.Y_, a.cB | unresolved a.Dr, a.ER, a.Jn, a.Ki, a.Y_, a.cB; opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 60 | `ItemStackRenderState_LayerRenderStateMixin` | `net.minecraft.client.renderer.item.ItemStackRenderState$LayerRenderState` | hook | 3 | 2 | inferred | partial | a.Dr, a.RW | unresolved a.Dr, a.RW; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 61 | `ItemInHandRendererMixin` | `net.minecraft.client.renderer.ItemInHandRenderer` | hook | 1 | 5 | inferred | partial | a.CNB, a.GX, a.Pg, a.Y7, a.YS, a.Yp (+3 more) | unresolved a.CNB, a.GX, a.Pg, a.Y7, a.YS, a.Yp (+3 more); opaque bridge facade; CFR synthetic $SwitchMap$ field; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 62 | `LevelRendererMixin` | `net.minecraft.client.renderer.LevelRenderer` | hook | 21 | 11 | inferred | partial | a.C02, a.GE, a.NW | unresolved a.C02, a.GE, a.NW; opaque bridge facade; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 63 | `LightmapMixin` | `net.minecraft.client.renderer.Lightmap` | hook | 0 | 1 | exact | exact | - | opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 64 | `PreparedRenderTypeMixin` | `net.minecraft.client.renderer.rendertype.PreparedRenderType` | hook | 0 | 1 | inferred | partial | a.F0 | unresolved a.F0; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 65 | `ScreenEffectRendererMixin` | `net.minecraft.client.renderer.ScreenEffectRenderer` | hook | 2 | 5 | exact | exact | - | opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 66 | `ShieldSpecialRendererMixin` | `net.minecraft.client.renderer.special.ShieldSpecialRenderer` | hook | 0 | 1 | inferred | partial | a.RW | unresolved a.RW; opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 67 | `WeatherEffectRendererMixin` | `net.minecraft.client.renderer.WeatherEffectRenderer` | hook | 0 | 1 | exact | exact | - | opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 68 | `SoundEngineMixin` | `net.minecraft.client.sounds.SoundEngine` | hook | 1 | 3 | inferred | partial | a.Db, a.Dr, a.YI | unresolved a.Db, a.Dr, a.YI; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 69 | `DirectionMixin` | `net.minecraft.core.Direction` | hook | 0 | 2 | inferred | partial | a.P2 | unresolved a.P2; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 70 | `MutableComponentMixin` | `net.minecraft.network.chat.MutableComponent` | hook | 0 | 1 | exact | exact | - | opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 71 | `ConnectionMixin` | `net.minecraft.network.Connection` | hook | 7 | 11 | inferred | partial | a.Di, a.ER, a.FI, a.Q0, a.YW, a.Yo (+5 more) | unresolved a.Di, a.ER, a.FI, a.Q0, a.YW, a.Yo (+5 more); opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 72 | `PacketDecoderMixin` | `net.minecraft.network.PacketDecoder` | hook | 0 | 1 | inferred | partial | a.s7 | unresolved a.s7; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 73 | `UnconfiguredPipelineHandler_InboundMixin` | `net.minecraft.network.UnconfiguredPipelineHandler$Inbound` | hook | 0 | 1 | exact | exact | - | opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 74 | `NetworkRegistryLoadTaskMixin` | `net.minecraft.resources.NetworkRegistryLoadTask` | hook | 0 | 1 | inferred | partial | a.s7 | unresolved a.s7; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 75 | `RegistryDataLoaderMixin` | `net.minecraft.resources.RegistryDataLoader` | hook | 4 | 2 | inferred | partial | a.s7 | unresolved a.s7; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 76 | `RegistryLoadTask_PendingRegistrationMixin` | `net.minecraft.resources.RegistryLoadTask$PendingRegistration` | hook | 1 | 2 | inferred | partial | a.s7 | unresolved a.s7; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 77 | `RegistryLoadTaskMixin` | `net.minecraft.resources.RegistryLoadTask` | hook | 0 | 1 | inferred | partial | a.s7 | unresolved a.s7; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 78 | `LightCoordsUtilMixin` | `net.minecraft.util.LightCoordsUtil` | hook | 0 | 1 | exact | exact | - | opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 79 | `StringDecomposerMixin` | `net.minecraft.util.StringDecomposer` | hook | 0 | 1 | exact | exact | - | opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 80 | `EntityMixin` | `net.minecraft.world.entity.Entity` | hook | 15 | 23 | inferred | partial | a.J7, a.JB, a.JG, a.P2, a.su | unresolved a.J7, a.JB, a.JG, a.P2, a.su; opaque bridge facade; grim.modules.*; CFR synthetic $SwitchMap$ field; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 81 | `LivingEntityMixin` | `net.minecraft.world.entity.LivingEntity` | hook | 33 | 31 | inferred | partial | a.Av, a.Dr, a.ER, a.J4, a.JS, a.JV (+7 more) | unresolved a.Av, a.Dr, a.ER, a.J4, a.JS, a.JV (+7 more); opaque bridge facade; grim.modules.*; CFR synthetic $SwitchMap$ field; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 82 | `InventoryMixin` | `net.minecraft.world.entity.player.Inventory` | hook | 0 | 4 | inferred | partial | a.jE | unresolved a.jE; opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 83 | `PlayerMixin` | `net.minecraft.world.entity.player.Player` | hook | 3 | 10 | inferred | partial | a.ER, a.Jd, a.Js, a.P2, a.TU | unresolved a.ER, a.Jd, a.Js, a.P2, a.TU; opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 84 | `FireworkRocketEntityMixin` | `net.minecraft.world.entity.projectile.FireworkRocketEntity` | hook | 0 | 1 | inferred | partial | a.ER, a.TU, a.mz, a.pi | unresolved a.ER, a.TU, a.mz, a.pi; opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 85 | `ProjectileUtilMixin` | `net.minecraft.world.entity.projectile.ProjectileUtil` | hook | 0 | 3 | inferred | partial | a.J_, a.su | unresolved a.J_, a.su; opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 86 | `BowItemMixin` | `net.minecraft.world.item.BowItem` | hook | 0 | 1 | inferred | partial | a.GL, a.Pg, a.Y9, a.su, a.zd | unresolved a.GL, a.Pg, a.Y9, a.su, a.zd; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 87 | `UseOnContextMixin` | `net.minecraft.world.item.context.UseOnContext` | hook | 0 | 1 | inferred | partial | a.P2 | unresolved a.P2; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 88 | `EndCrystalItemMixin` | `net.minecraft.world.item.EndCrystalItem` | hook | 0 | 1 | exact | exact | - | opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 89 | `ItemMixin` | `net.minecraft.world.item.Item` | hook | 1 | 2 | inferred | partial | a.P2 | unresolved a.P2; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 90 | `ItemStackMixin` | `net.minecraft.world.item.ItemStack` | hook | 9 | 6 | inferred | partial | a.YM, a.YZ, a.vv | unresolved a.YM, a.YZ, a.vv; opaque bridge facade; grim.modules.*; CFR synthetic $SwitchMap$ field; Minecraft/Fabric classpath; MixinExtras; grim.mixin.Mixin |
| 91 | `TridentItemMixin` | `net.minecraft.world.item.TridentItem` | hook | 0 | 2 | inferred | partial | a.YK | unresolved a.YK; opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 92 | `BlockMixin` | `net.minecraft.world.level.block.Block` | hook | 0 | 3 | inferred | partial | a.FJ | unresolved a.FJ; opaque bridge facade; grim.modules.*; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 93 | `BlockBehaviourMixin` | `net.minecraft.world.level.block.state.BlockBehaviour` | hook | 0 | 2 | inferred | partial | a.FJ, a.YJ, a.Yx | unresolved a.FJ, a.YJ, a.Yx; CFR synthetic $SwitchMap$ field; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 94 | `WebBlockMixin` | `net.minecraft.world.level.block.WebBlock` | hook | 0 | 1 | exact | exact | - | opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 95 | `BlockCollisionsMixin` | `net.minecraft.world.level.BlockCollisions` | hook | 0 | 1 | exact | exact | - | opaque bridge facade; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 96 | `BlockGetterMixin` | `net.minecraft.world.level.BlockGetter` | hook | 0 | 1 | inferred | partial | a.FJ, a.J6, a.Kr, a.RI, a.pi | unresolved a.FJ, a.J6, a.Kr, a.RI, a.pi; Minecraft/Fabric classpath; grim.mixin.Mixin |
| 97 | `LevelChunkMixin` | `net.minecraft.world.level.chunk.LevelChunk` | hook | 5 | 5 | inferred | partial | a.FJ, a.Yt, a.pi | unresolved a.FJ, a.Yt, a.pi; Minecraft/Fabric classpath; grim.mixin.Mixin |

## Compile blockers

This tree is a reference surface, not a runnable Mixin bundle. The recurring
blockers are:

1. **Minecraft / Blaze3D / Fabric classpath** - the recovered bodies use Mojang
   names (`net.minecraft.*`, `com.mojang.blaze3d.*`) and Fabric/Sodium hook APIs
   (`net.fabricmc.*`, `net.caffeinemc.*`). Those types are not stubbed here.
2. **MixinExtras** - `com.llamalad7.mixinextras.*` (`Operation`,
   `WrapOperationRuntime`, `LocalRef`) is required by the recovered handlers.
3. **`grim.mixin.Mixin`** - the local annotation from the clean Kuzi-style tree
   (`source/kuzi_style/src/main/java/grim/mixin/Mixin.java`) is the annotation used
   by every non-support class.
4. **Grim bridge facades** - `GrimBridge` (`a._P`), `HookBridge` (`a.Li`),
   `EventBus` (`a.QO`), `RenderBridge` (`a.La`) and `NativeModuleState` (`a.fR`)
   preserve the original call names but have no implementation in this tree.
5. **Unresolved `a.*` helper types** - event/callback/utility classes whose exact
   Minecraft-facing meaning was not supported by the recovered source. They are
   kept under their original identifiers and listed per class above.
6. **Support bridges** - `a.fR` still declares `native` methods implemented by
   `native-core.dll`; `a.Li`/`a.La`/`a.QO` retain opaque decoder/event-bus calls.
7. **Three support bridges are not Java-parseable** - `LaMixin`, `LiMixin` and
   `QOMixin` preserve CFR try/catch scaffolding from the recovered source
   (`catch` emitted inside a labeled block). Their bodies are kept verbatim as
   evidence; they are marked `unresolved` and fail `javac` parsing with
   `'catch'`/`'try'` expected. The other 94 files parse cleanly.

Recovered bodies intentionally keep real Mixin-style unqualified target members
(`this.field`, enum constants such as `Direction.UP`, static target helpers).
Those resolve only after the class is merged into its target; a standalone
`javac` run treats them as missing symbols even when the Minecraft classpath
is present.

`CancellableEvent.java` is a small local support type for the recovered
`b.b` callback object. It is not one of the 97 recovered hook classes.

## Validation

- 97 `.java` mixin/support files were emitted, matching the 97 rows in
  `source/hooks/index.csv`.
- Every non-support class contains at least one recovered handler or
  client-inlined hook body; the four support bridges contain their full recovered
  method surfaces.
- Headers preserve the original binary target and source path, and legal handler
  names are paired with the original JVM handler names in per-method comments.
- 719 recovered method bodies were selected (including the target methods that
  invoke the recovered handlers). 713 non-empty bodies were checked byte-for-byte
  after the documented normalization; the 6 empty matches are `native`
  declarations with no body. No hook body or handler call site was dropped.
- `javac` syntax pass: 94 of 97 files parse cleanly. The three failures are the
  `La`/`Li`/`QO` support bridges described in blocker 7; every one of the 93
  actual hook/Mixin targets plus `FRMixin` parses without a Java syntax error.
- Braces and parentheses are balanced in all 97 files (checked with a
  comment/string-aware scanner).

## Artifacts

- `mixins/` contains exactly the 97 recovered classes plus `CancellableEvent.java`
  and this report. No build output, class files, caches or temporary data are
  written under this directory.
