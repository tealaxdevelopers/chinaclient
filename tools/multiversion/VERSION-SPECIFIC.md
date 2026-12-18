# Version-specific surface

Generated from the authoritative `src/` tree. Every file below contains
line-level guards (`//#if`, optional `//#else`, `//#endif`). Only the guarded
lines differ; all other bytes of these files, and every unlisted file, are
shared. Files marked "only" are active for a single target.

Six targets are built from the same source: **26.1.2**, **26.1**, **26.2**,
**1.21.11**, **1.21.8** and **1.21.5**. `MC_1_21_11` guards are active for
1.21.11, 1.21.8 and 1.21.5; `MC_1_21_8` guards for 1.21.8 and 1.21.5;
`MC_1_21_5` guards narrow a block down to 1.21.5 only (immediate-mode GUI,
`FogParameters`, no `GpuBufferSlice` render stack). `MC_26_1_2` guards are the
modern 26.x family and are active for 26.1, 26.1.2 and 26.2; `MC_26_1` narrows
to 26.1 only and `MC_26_2` to 26.2 only. The preprocessor also
rewrites fully-qualified Minecraft class names that were repackaged between
1.21.8 and 1.21.11 (see `MultiversionTool.java`).

Total guarded source files: **189**
Only-26.x files: **10**
Only-legacy (1.21.11 + 1.21.8) files: **5**

| Area | Files | Purpose |
|---|---:|---|
| `client/access` | 1 | Access helper signature differences |
| `client/bootstrap` | 3 | Bootstrap/registry wiring for version-specific classes |
| `client/commands` | 6 | Command and registry API signatures |
| `client/events` | 5 | Event payload types and packet signatures |
| `client/gui` | 10 | GuiGraphics/GuiRenderState API and widget signatures |
| `client/integrations` | 3 | Baritone/protocol integration API differences |
| `client/managers` | 7 | Registry and state-manager API surface |
| `client/modules` | 64 | MC API calls inside module logic (packets, inventory, entities, render states) |
| `client/render` | 19 | Render pipeline / atlas / shader API replacement |
| `client/settings` | 1 | Settings option API differences |
| `client/utils` | 11 | Inventory/chat/world utility API signatures |
| `mixin` | 56 | Mixin targets/injection points and descriptors changed between versions |
| `pb/PbBootstrap.java` | 1 | Version-specific API adaptation |
| `pb/PbJoinWorld.java` | 1 | Version-specific API adaptation |
| `resources` | 1 | Source files under resources with guarded content |

## File list

- `src/main/java/dev/tealaxdev/china/client/access/TooltipComponentCapture.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/bootstrap/ClientInitializer.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/bootstrap/ItemComponentsBootstrapper.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/bootstrap/ModuleDependencies.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/commands/ActionCommand.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/commands/FakeplayerCommand.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/commands/InventoryCommand.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/commands/OffhandSwapStrategy.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/commands/PanicCommand.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/commands/PrintCommand.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/events/AbstractContainerScreenEvent.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/events/ChatMessageEvent.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/events/ClientPacketListenerHandleSetEntityMotionEvent.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/events/HudRenderEvent.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/events/MultiPlayerGameModeHandleInventoryMouseClickEvent.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/gui/components/ColorSubmitNodeStorage.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/gui/registry/RegistryEntryComponent.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/gui/screens/ClickGuiScreen.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/gui/screens/ClientScreen.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/gui/screens/HudEditorScreen.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/gui/screens/PresetScreen.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/gui/screens/ShulkerPreviewScreen.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/gui/screens/TradeEditorScreen.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/gui/screens/TradeManagerScreen.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/gui/screens/ViewModelEditorScreen.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/integrations/baritone/BaritoneAdapter.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/integrations/baritone/BaritoneBridge.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/integrations/baritone/DisabledBaritoneBridge.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/managers/CommandRegistry.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/managers/ModuleRegistry.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/managers/RenderStateManager.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/managers/RotationManager.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/managers/ServerStateManager.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/managers/ShaderRegistry.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/managers/WorldStateManager.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/client/AntiCheatModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/client/PacketRateLimiter.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/combat/AntiWeaknessModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/combat/ArmorSwapAction.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/combat/AutoArmorModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/combat/AutoCrystalModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/combat/AutoExpModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/combat/BlockerModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/combat/CriticalsModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/combat/CrystalPlacementValidator.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/combat/LegacyCrystalModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/combat/MoreKBModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/combat/OffhandModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/combat/WebAuraModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/exploit/AntiVanishModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/exploit/GhostBlockModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/exploit/GrimDisablerModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/exploit/ItemFrameDupeModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/exploit/NewChunksAirMismatchDetector.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/exploit/NewChunksPersistence.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/exploit/NewChunksRegion.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/hud/ArmorModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/hud/MapModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/hud/PlayerModelModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/misc/AntiSpamModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/misc/BetterChatModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/misc/ChatFilterModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/misc/ChestSearchBarModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/movement/AvoidModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/movement/ElytraFlyModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/movement/ElytraTargetModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/movement/EntityControlPathContext.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/movement/FireworksModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/movement/FollowerModule.java` -> legacy-only file (1.21.11 + 1.21.8)
- `src/main/java/dev/tealaxdev/china/client/modules/movement/LongJumpModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/movement/NoSlowInventoryGrimStrictMode.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/movement/NoSlowModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/movement/ObstaclePasserModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/PlacementModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/player/AutoCraftModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/player/AutoEatModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/player/AutoTemplateModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/player/AutoTradeModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/player/ChestStealerModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/player/ChestStealerScreenInitializer.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/player/InventoryCleanerModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/player/InventoryTransferAnimation.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/player/InventoryTweaksModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/player/ReplenishModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/player/ShulkerRefillController.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/player/ShulkerReturnController.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/render/AmbienceModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/render/BlurModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/render/BundleTooltipComponent.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/render/ChamsModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/render/ESPModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/render/FreeLookModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/render/HitmarkerModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/render/MapTooltipComponent.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/render/MarkerTracerRenderer.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/render/NameTagsModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/render/ShaderModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/modules/render/TooltipsModule.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/AtlasTextRenderer.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/ClientRenderPipelines.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/ClientRenderTypes.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/DepthOfFieldPipeline.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/EntityChamsRenderer.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/FontActiveTextCollector.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/FontRenderer.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/GuiDeferredDraws.java` -> 26.x-only file
- `src/main/java/dev/tealaxdev/china/client/render/GuiDrawUtils.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/GuiItemAtlasTexture.java` -> 26.x-only file
- `src/main/java/dev/tealaxdev/china/client/render/GuiProjectionUtils.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/HudAnchorGroup.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/LoadingOverlayRenderer.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/MaskShaderRenderer.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/MeshDrawContext.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/NameTagItemRenderer.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/PostProcessShaderPass.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/RenderUtils.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/render/ShaderPassRenderState.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/settings/options/PresetCategory.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/utils/chat/ChatUtils.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/utils/entity/EntityUtils.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/utils/inventory/ChestSearchController.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/utils/inventory/ContainerTooltipComponent.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/utils/inventory/InventoryUtils.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/utils/inventory/ShulkerBoxItemPreview.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/utils/movement/NewGrimElytraFlyHandler.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/utils/network/InteractPacketUtils.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/utils/network/PacketSender.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/utils/world/BlockInteractionUtils.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/client/utils/world/ChunkScanner.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/AbstractContainerScreenMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/AvatarRendererMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/BaritoneComeCommandMixin.java` -> legacy-only file (1.21.11 + 1.21.8)
- `src/main/java/dev/tealaxdev/china/mixin/BlockEntityRenderDispatcherMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/BossHealthOverlayMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/CameraMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/ChatComponent1Mixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/ChatComponentMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/ChatScreenMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/ClientPacketListenerChatTimeMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/ClientPacketListenerMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/DisconnectedScreenMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/DynamicAtlasAllocatorAccessor.java` -> 26.x-only file
- `src/main/java/dev/tealaxdev/china/mixin/EditBoxMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/EndCrystalRendererMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/EntityFluidInteractionMixin.java` -> 26.x-only file
- `src/main/java/dev/tealaxdev/china/mixin/EntityRenderDispatcherMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/EntityRendererMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/FogRendererMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/GameRendererAccessor.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/GameRendererMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/GuiGraphicsAccessor.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/GuiGraphicsMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/GuiItemAtlasAccessor.java` -> 26.x-only file
- `src/main/java/dev/tealaxdev/china/mixin/GuiMessageLineMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/GuiMessageTagMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/GuiMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/GuiRendererAccessor.java` -> 26.x-only file
- `src/main/java/dev/tealaxdev/china/mixin/GuiRenderStateAccessor.java` -> 26.x-only file
- `src/main/java/dev/tealaxdev/china/mixin/InventoryScreenMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/ItemBlockRenderTypesMixin.java` -> legacy-only file (1.21.11 + 1.21.8)
- `src/main/java/dev/tealaxdev/china/mixin/LevelMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/LevelRendererMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/LightTextureMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/LivingEntityRendererMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/LoadingOverlayMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/MaterialInfoMixin.java` -> 26.x-only file
- `src/main/java/dev/tealaxdev/china/mixin/MaterialMixin.java` -> legacy-only file (1.21.11 + 1.21.8)
- `src/main/java/dev/tealaxdev/china/mixin/MinecraftMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/ModelBlockRendererMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/MultiPlayerGameModeInteractionMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/MultiPlayerGameModeMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/Options2Mixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/PauseScreenMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/PlayerTabOverlayMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/RegistryDataCollectorMixin.java` -> 26.x-only file
- `src/main/java/dev/tealaxdev/china/mixin/RegistryDataLoaderMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/ScreenMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/ScreenshotMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/SkyRendererMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/TitleScreenMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/ToastManagerToastInstanceMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/TooltipRenderUtilMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/WeatherEffectRendererMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/WindowMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/mixin/WorldBorderRendererMixin.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/pb/PbBootstrap.java` -> guarded lines
- `src/main/java/dev/tealaxdev/china/pb/PbJoinWorld.java` -> guarded lines
- `src/main/resources/assets/cnclient/shaders/core/item_nolight.vsh` -> 26.x-only file
