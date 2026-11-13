 
















package net.minecraft.client;

import a.Ar;
import a.CNx;
import a.Cq;
import a.LD;
import a.Yh;
import a._P;
import a.fS;
import b.b;
import com.google.common.base.MoreObjects;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.ClipboardManager;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.platform.Window;
import com.mojang.logging.LogUtils;
import java.nio.file.Path;
import java.util.Locale;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.debug.DebugOptionsScreen;
import net.minecraft.client.gui.screens.debug.GameModeSwitcherScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundChangeGameModePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.commands.GameModeCommand;
import net.minecraft.server.commands.VersionCommand;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.util.Mth;
import net.minecraft.util.NativeModuleLister;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeatureCountTracker;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class KeyboardHandler {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int DEBUG_CRASH_TIME = 10000;
    private final Minecraft minecraft;
    private final ClipboardManager clipboardManager = new ClipboardManager();
    private long debugCrashKeyTime = -1L;
    private long debugCrashKeyReportedTime = -1L;
    private long debugCrashKeyReportedCount = -1L;
    private boolean usedDebugKeyAsModifier;
    private PreeditEvent lastPreeditEvent;

    public KeyboardHandler(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void setup(Window window) {
        InputConstants.setupKeyboardCallbacks((Window)window, (l, n, n2, n3, n4) -> {
            KeyEvent keyEvent = new KeyEvent(n, n2, n4);
            this.minecraft.execute(() -> this.keyPress(l, n3, keyEvent));
        }, (l, n) -> {
            CharacterEvent characterEvent = new CharacterEvent(n);
            this.minecraft.execute(() -> this.charTyped(l, characterEvent));
        }, (l, n, l2, n2, l3, n3, n4) -> {
            PreeditEvent preeditEvent = PreeditEvent.createFromCallback((int)n, (long)l2, (int)n2, (long)l3, (int)n3, (int)n4);
            this.minecraft.execute(() -> this.preeditCallback(l, preeditEvent));
        }, l -> this.minecraft.textInputManager().notifyIMEChanged());
    }

    public void tick() {
        if (this.debugCrashKeyTime > 0L) {
            long l = Util.getMillis();
            long l2 = 10000L - (l - this.debugCrashKeyTime);
            long l3 = l - this.debugCrashKeyReportedTime;
            if (l2 < 0L) {
                if (this.minecraft.hasControlDown()) {
                    Blaze3D.youJustLostTheGame();
                }
                String string = "Manually triggered debug crash";
                CrashReport crashReport = new CrashReport("Manually triggered debug crash", new Throwable("Manually triggered debug crash"));
                CrashReportCategory crashReportCategory = crashReport.addCategory("Manual crash details");
                NativeModuleLister.addCrashSection((CrashReportCategory)crashReportCategory);
                throw new ReportedException(crashReport);
            }
            if (l3 >= 1000L) {
                if (this.debugCrashKeyReportedCount == 0L) {
                    this.debugFeedbackComponent(Component.translatable((String)"debug.crash.message", (Object[])new Object[]{this.minecraft.options.keyDebugModifier.getTranslatedKeyMessage(), this.minecraft.options.keyDebugCrash.getTranslatedKeyMessage()}));
                } else {
                    this.debugWarningComponent(Component.translatable((String)"debug.crash.warning", (Object[])new Object[]{Mth.ceil((float)((float)l2 / 1000.0f))}));
                }
                this.debugCrashKeyReportedTime = l;
                ++this.debugCrashKeyReportedCount;
            }
        }
    }

    public static void submitPreeditEvent(GuiEventListener guiEventListener, PreeditEvent preeditEvent) {
        try {
            guiEventListener.preeditUpdated(preeditEvent);
        }
        catch (Throwable throwable) {
            Screen screen;
            CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"IME pre-edit event handler");
            if (guiEventListener instanceof Screen) {
                screen = (Screen)guiEventListener;
                screen.fillCrashDetails(crashReport);
            }
            screen = crashReport.addCategory("Event");
            screen.setDetail("Contents", () -> String.valueOf(preeditEvent));
            throw new ReportedException(crashReport);
        }
    }

    public void resubmitLastPreeditEvent(GuiEventListener guiEventListener) {
        KeyboardHandler.submitPreeditEvent(guiEventListener, this.lastPreeditEvent);
    }

    public void setClipboard(String string) {
        if (!string.isEmpty()) {
            this.clipboardManager.setClipboard(this.minecraft.getWindow(), string);
        }
    }

    private void debugFeedback(String string) {
        this.debugFeedbackComponent(Component.literal((String)string));
    }

    private void charTyped(long l, CharacterEvent characterEvent) {
        if (l != this.minecraft.getWindow().handle()) {
            return;
        }
        Screen screen = this.minecraft.gui.screen();
        if (screen == null || this.minecraft.gui.overlay() != null) {
            return;
        }
        try {
            CharacterEvent characterEvent2 = characterEvent;
            Screen screen2 = screen;
            this.wrapOperation$bdb000$fabric-screen-api-v1$invokeCharTypedEvents(screen2, characterEvent2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.gui.screens.Screen, net.minecraft.client.input.CharacterEvent]");
                return ((Screen)objectArray[0]).charTyped((CharacterEvent)objectArray[1]);
            });
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"charTyped event handler");
            screen.fillCrashDetails(crashReport);
            CrashReportCategory crashReportCategory = crashReport.addCategory("Key");
            crashReportCategory.setDetail("Codepoint", (Object)characterEvent.codepoint());
            throw new ReportedException(crashReport);
        }
    }

    private void debugFeedbackEnabledStatus(String string, boolean bl) {
        this.debugFeedback(string + (bl ? "enabled" : "disabled"));
    }

    private boolean handleChunkDebugKeys(KeyEvent keyEvent) {
        return switch (keyEvent.key()) {
            case 69 -> {
                if (this.minecraft.player == null) {
                    yield false;
                }
                boolean local2_2 = this.minecraft.debugEntries.toggleStatus(DebugScreenEntries.CHUNK_SECTION_PATHS);
                this.debugFeedback("SectionPath: " + (local2_2 ? "shown" : "hidden"));
                yield true;
            }
            case 76 -> {
                this.minecraft.smartCull = !this.minecraft.smartCull;
                this.debugFeedbackEnabledStatus("SmartCull: ", this.minecraft.smartCull);
                yield true;
            }
            case 79 -> {
                if (this.minecraft.player == null) {
                    yield false;
                }
                boolean local2_3 = this.minecraft.debugEntries.toggleStatus(DebugScreenEntries.CHUNK_SECTION_OCTREE);
                this.debugFeedbackEnabledStatus("Frustum culling Octree: ", local2_3);
                yield true;
            }
            case 70 -> {
                boolean local2_4 = FogRenderer.toggleFog();
                this.debugFeedbackEnabledStatus("Fog: ", local2_4);
                yield true;
            }
            case 85 -> {
                if (keyEvent.hasShiftDown()) {
                    this.minecraft.gameRenderer.mainCamera().killFrustum();
                    this.debugFeedback("Killed frustum");
                } else {
                    this.minecraft.gameRenderer.mainCamera().captureFrustum();
                    this.debugFeedback("Captured frustum");
                }
                yield true;
            }
            case 86 -> {
                if (this.minecraft.player == null) {
                    yield false;
                }
                boolean local2_5 = this.minecraft.debugEntries.toggleStatus(DebugScreenEntries.CHUNK_SECTION_VISIBILITY);
                this.debugFeedbackEnabledStatus("SectionVisibility: ", local2_5);
                yield true;
            }
            case 87 -> {
                this.minecraft.wireframe = !this.minecraft.wireframe;
                this.debugFeedbackEnabledStatus("WireFrame: ", this.minecraft.wireframe);
                yield true;
            }
            default -> false;
        };
    }

    private static Component decorateDebugComponent(ChatFormatting chatFormatting, Component component) {
        return Component.empty().append(Component.translatable((String)"debug.prefix").withStyle(chatFormatting, ChatFormatting.BOLD)).append(CommonComponents.SPACE).append(component);
    }

    private void copyCreateBlockCommand(BlockState blockState, BlockPos blockPos, CompoundTag compoundTag) {
        StringBuilder stringBuilder = new StringBuilder(BlockStateParser.serialize((BlockState)blockState));
        if (compoundTag != null) {
            stringBuilder.append(compoundTag);
        }
        String string = String.format(Locale.ROOT, "/setblock %d %d %d %s", blockPos.getX(), blockPos.getY(), blockPos.getZ(), stringBuilder);
        this.setClipboard(string);
    }

    private void debugWarningComponent(Component component) {
        this.minecraft.showDebugChat(KeyboardHandler.decorateDebugComponent(ChatFormatting.RED, component));
    }

    private void debugFeedbackComponent(Component component) {
        this.minecraft.showDebugChat(KeyboardHandler.decorateDebugComponent(ChatFormatting.YELLOW, component));
    }

    private void copyCreateEntityCommand(Identifier identifier, Vec3 vec3, CompoundTag compoundTag) {
        String string;
        if (compoundTag != null) {
            compoundTag.remove("UUID");
            compoundTag.remove("Pos");
            String string2 = NbtUtils.toPrettyComponent((Tag)compoundTag).getString();
            string = String.format(Locale.ROOT, "/summon %s %.2f %.2f %.2f %s", identifier, vec3.x, vec3.y, vec3.z, string2);
        } else {
            string = String.format(Locale.ROOT, "/summon %s %.2f %.2f %.2f", identifier, vec3.x, vec3.y, vec3.z);
        }
        this.setClipboard(string);
    }

    private void copyRecreateCommand(boolean bl, boolean bl2) {
        HitResult hitResult = this.minecraft.hitResult;
        if (hitResult == null) {
            return;
        }
        switch (1.$SwitchMap$net$minecraft$world$phys$HitResult$Type[hitResult.getType().ordinal()]) {
            case 1: {
                BlockPos blockPos = ((BlockHitResult)hitResult).getBlockPos();
                Level level = this.minecraft.player.level();
                BlockState blockState = level.getBlockState(blockPos);
                if (!bl) {
                    this.copyCreateBlockCommand(blockState, blockPos, null);
                    this.debugFeedbackTranslated("debug.inspect.client.block");
                    return;
                }
                if (bl2) {
                    this.minecraft.player.connection.getDebugQueryHandler().queryBlockEntityTag(blockPos, compoundTag -> {
                        this.copyCreateBlockCommand(blockState, blockPos, (CompoundTag)compoundTag);
                        this.debugFeedbackTranslated("debug.inspect.server.block");
                    });
                    return;
                }
                BlockEntity blockEntity = level.getBlockEntity(blockPos);
                CompoundTag compoundTag2 = blockEntity != null ? blockEntity.saveWithoutMetadata((HolderLookup.Provider)level.registryAccess()) : null;
                this.copyCreateBlockCommand(blockState, blockPos, compoundTag2);
                this.debugFeedbackTranslated("debug.inspect.client.block");
                return;
            }
            case 2: {
                Entity entity = ((EntityHitResult)hitResult).getEntity();
                Identifier identifier = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
                if (!bl) {
                    this.copyCreateEntityCommand(identifier, entity.position(), null);
                    this.debugFeedbackTranslated("debug.inspect.client.entity");
                    return;
                }
                if (bl2) {
                    this.minecraft.player.connection.getDebugQueryHandler().queryEntityTag(entity.getId(), compoundTag -> {
                        this.copyCreateEntityCommand(identifier, entity.position(), (CompoundTag)compoundTag);
                        this.debugFeedbackTranslated("debug.inspect.server.entity");
                    });
                    return;
                }
                try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(entity.problemPath(), LOGGER);){
                    TagValueOutput tagValueOutput = TagValueOutput.createWithContext((ProblemReporter)scopedCollector, (HolderLookup.Provider)entity.registryAccess());
                    entity.saveWithoutId((ValueOutput)tagValueOutput);
                    this.copyCreateEntityCommand(identifier, entity.position(), tagValueOutput.buildResult());
                }
                this.debugFeedbackTranslated("debug.inspect.client.entity");
                return;
            }
        }
    }

    private void debugFeedbackTranslated(String string) {
        this.debugFeedbackComponent(Component.translatable((String)string));
    }

    private boolean handleDebugKeys(KeyEvent keyEvent) {
        boolean bl;
        if (this.debugCrashKeyTime > 0L && this.debugCrashKeyTime < Util.getMillis() - 100L) {
            return true;
        }
        if (SharedConstants.DEBUG_HOTKEYS && this.handleChunkDebugKeys(keyEvent)) {
            return true;
        }
        if (SharedConstants.DEBUG_FEATURE_COUNT) {
            switch (keyEvent.key()) {
                case 82: {
                    FeatureCountTracker.clearCounts();
                    return true;
                }
                case 76: {
                    FeatureCountTracker.logCounts();
                    return true;
                }
            }
        }
        Options options = this.minecraft.options;
        boolean bl2 = false;
        if (options.keyDebugReloadChunk.matches(keyEvent)) {
            this.minecraft.levelExtractor.allChanged();
            this.debugFeedbackTranslated("debug.reload_chunks.message");
            bl2 = true;
        }
        if (options.keyDebugShowHitboxes.matches(keyEvent) && this.minecraft.player != null && !this.minecraft.player.isReducedDebugInfo()) {
            bl = this.minecraft.debugEntries.toggleStatus(DebugScreenEntries.ENTITY_HITBOXES);
            this.debugFeedbackTranslated(bl ? "debug.show_hitboxes.on" : "debug.show_hitboxes.off");
            bl2 = true;
        }
        if (options.keyDebugClearChat.matches(keyEvent)) {
            this.minecraft.gui.hud.getChat().clearMessages(false);
            bl2 = true;
        }
        if (options.keyDebugShowChunkBorders.matches(keyEvent) && this.minecraft.player != null && !this.minecraft.player.isReducedDebugInfo()) {
            bl = this.minecraft.debugEntries.toggleStatus(DebugScreenEntries.CHUNK_BORDERS);
            this.debugFeedbackTranslated(bl ? "debug.chunk_boundaries.on" : "debug.chunk_boundaries.off");
            bl2 = true;
        }
        if (options.keyDebugShowAdvancedTooltips.matches(keyEvent)) {
            options.advancedItemTooltips = !options.advancedItemTooltips;
            this.debugFeedbackTranslated(options.advancedItemTooltips ? "debug.advanced_tooltips.on" : "debug.advanced_tooltips.off");
            options.save();
            bl2 = true;
        }
        if (options.keyDebugCopyRecreateCommand.matches(keyEvent)) {
            if (this.minecraft.player != null && !this.minecraft.player.isReducedDebugInfo()) {
                this.copyRecreateCommand(this.minecraft.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER), !keyEvent.hasShiftDown());
            }
            bl2 = true;
        }
        if (options.keyDebugSpectate.matches(keyEvent)) {
            if (this.minecraft.player == null || !GameModeCommand.PERMISSION_CHECK.check(this.minecraft.player.permissions())) {
                this.debugFeedbackTranslated("debug.creative_spectator.error");
            } else if (!this.minecraft.player.isSpectator()) {
                this.minecraft.player.connection.send((Packet<?>)new ServerboundChangeGameModePacket(GameType.SPECTATOR));
            } else {
                GameType gameType = (GameType)MoreObjects.firstNonNull((Object)this.minecraft.gameMode.getPreviousPlayerMode(), (Object)GameType.CREATIVE);
                this.minecraft.player.connection.send((Packet<?>)new ServerboundChangeGameModePacket(gameType));
            }
            bl2 = true;
        }
        if (options.keyDebugSwitchGameMode.matches(keyEvent) && this.minecraft.level != null && this.minecraft.gui.screen() == null) {
            if (this.minecraft.canSwitchGameMode() && GameModeCommand.PERMISSION_CHECK.check(this.minecraft.player.permissions())) {
                this.minecraft.gui.setScreen((Screen)new GameModeSwitcherScreen());
            } else {
                this.debugFeedbackTranslated("debug.gamemodes.error");
            }
            bl2 = true;
        }
        if (options.keyDebugDebugOptions.matches(keyEvent)) {
            if (this.minecraft.gui.screen() instanceof DebugOptionsScreen) {
                this.minecraft.gui.screen().onClose();
            } else if (this.minecraft.canInterruptScreen()) {
                if (this.minecraft.gui.screen() != null) {
                    this.minecraft.gui.screen().onClose();
                }
                this.minecraft.gui.setScreen((Screen)new DebugOptionsScreen());
            }
            bl2 = true;
        }
        if (options.keyDebugFocusPause.matches(keyEvent)) {
            options.pauseOnLostFocus = !options.pauseOnLostFocus;
            options.save();
            this.debugFeedbackTranslated(options.pauseOnLostFocus ? "debug.pause_focus.on" : "debug.pause_focus.off");
            bl2 = true;
        }
        if (options.keyDebugDumpDynamicTextures.matches(keyEvent)) {
            Path path = this.minecraft.gameDirectory.toPath().toAbsolutePath();
            Path path2 = TextureUtil.getDebugTexturePath((Path)path);
            this.minecraft.getTextureManager().dumpAllSheets(path2);
            MutableComponent mutableComponent = Component.literal((String)path.relativize(path2).toString()).withStyle(ChatFormatting.UNDERLINE).withStyle(style -> style.withClickEvent((ClickEvent)new ClickEvent.OpenFile(path2)));
            this.debugFeedbackComponent(Component.translatable((String)"debug.dump_dynamic_textures", (Object[])new Object[]{mutableComponent}));
            bl2 = true;
        }
        if (options.keyDebugReloadResourcePacks.matches(keyEvent)) {
            this.debugFeedbackTranslated("debug.reload_resourcepacks.message");
            this.minecraft.reloadResourcePacks();
            bl2 = true;
        }
        if (options.keyDebugProfiling.matches(keyEvent)) {
            if (this.minecraft.debugClientMetricsStart(this::debugFeedbackComponent)) {
                this.debugFeedbackComponent(Component.translatable((String)"debug.profiling.start", (Object[])new Object[]{10, options.keyDebugModifier.getTranslatedKeyMessage(), options.keyDebugProfiling.getTranslatedKeyMessage()}));
            }
            bl2 = true;
        }
        if (options.keyDebugCopyLocation.matches(keyEvent) && this.minecraft.player != null && !this.minecraft.player.isReducedDebugInfo()) {
            this.debugFeedbackTranslated("debug.copy_location.message");
            this.setClipboard(String.format(Locale.ROOT, "/execute in %s run tp @s %.2f %.2f %.2f %.2f %.2f", this.minecraft.player.level().dimension().identifier(), this.minecraft.player.getX(), this.minecraft.player.getY(), this.minecraft.player.getZ(), Float.valueOf(this.minecraft.player.getYRot()), Float.valueOf(this.minecraft.player.getXRot())));
            bl2 = true;
        }
        if (options.keyDebugDumpVersion.matches(keyEvent)) {
            this.debugFeedbackTranslated("debug.version.header");
            VersionCommand.dumpVersion(this.minecraft::showDebugChat);
            bl2 = true;
        }
        if (options.keyDebugPofilingChart.matches(keyEvent)) {
            this.minecraft.getDebugOverlay().toggleProfilerChart();
            bl2 = true;
        }
        if (options.keyDebugFpsCharts.matches(keyEvent)) {
            this.minecraft.getDebugOverlay().toggleFpsCharts();
            bl2 = true;
        }
        if (options.keyDebugNetworkCharts.matches(keyEvent)) {
            this.minecraft.getDebugOverlay().toggleNetworkCharts();
            bl2 = true;
        }
        if (options.keyDebugLightmapTexture.matches(keyEvent)) {
            this.minecraft.getDebugOverlay().toggleLightmapTexture();
            bl2 = true;
        }
        return bl2;
    }

    public String getClipboard() {
        return this.clipboardManager.getClipboard(this.minecraft.getWindow(), (n, l) -> {
            if (n != 65545) {
                this.minecraft.getWindow().defaultErrorCallback(n, l);
            }
        });
    }

    
    private boolean wrapOperation$bdb000$fabric-screen-api-v1$invokeKeyReleasedEvents(Screen screen, KeyEvent keyEvent, Operation operation) {
        if (screen != null) {
            if (!((ScreenKeyboardEvents.AllowKeyRelease)ScreenKeyboardEvents.allowKeyRelease((Screen)screen).invoker()).allowKeyRelease(screen, keyEvent)) {
                return true;
            }
            ((ScreenKeyboardEvents.BeforeKeyRelease)ScreenKeyboardEvents.beforeKeyRelease((Screen)screen).invoker()).beforeKeyRelease(screen, keyEvent);
        }
        boolean bl = (Boolean)operation.call(new Object[]{screen, keyEvent});
        if (screen != null) {
            ((ScreenKeyboardEvents.AfterKeyRelease)ScreenKeyboardEvents.afterKeyRelease((Screen)screen).invoker()).afterKeyRelease(screen, keyEvent);
        }
        return bl;
    }

    
    private boolean wrapOperation$bdb000$fabric-screen-api-v1$invokeCharTypedEvents(Screen screen, CharacterEvent characterEvent, Operation operation) {
        if (screen != null) {
            if (!((ScreenKeyboardEvents.AllowCharType)ScreenKeyboardEvents.allowCharType((Screen)screen).invoker()).allowCharType(screen, characterEvent)) {
                return true;
            }
            ((ScreenKeyboardEvents.BeforeCharType)ScreenKeyboardEvents.beforeCharType((Screen)screen).invoker()).beforeCharType(screen, characterEvent);
        }
        boolean bl = (Boolean)operation.call(new Object[]{screen, characterEvent});
        if (screen != null) {
            ((ScreenKeyboardEvents.AfterCharType)ScreenKeyboardEvents.afterCharType((Screen)screen).invoker()).afterCharType(screen, characterEvent);
        }
        return bl;
    }

    
    private boolean wrapOperation$bdb000$fabric-screen-api-v1$invokeKeyPressedEvents(Screen screen, KeyEvent keyEvent, Operation operation) {
        if (screen != null) {
            if (!((ScreenKeyboardEvents.AllowKeyPress)ScreenKeyboardEvents.allowKeyPress((Screen)screen).invoker()).allowKeyPress(screen, keyEvent)) {
                return true;
            }
            ((ScreenKeyboardEvents.BeforeKeyPress)ScreenKeyboardEvents.beforeKeyPress((Screen)screen).invoker()).beforeKeyPress(screen, keyEvent);
        }
        boolean bl = (Boolean)operation.call(new Object[]{screen, keyEvent});
        if (screen != null) {
            ((ScreenKeyboardEvents.AfterKeyPress)ScreenKeyboardEvents.afterKeyPress((Screen)screen).invoker()).afterKeyPress(screen, keyEvent);
        }
        return bl;
    }

    private void keyPress(long l, int n, KeyEvent keyEvent) {
        int n2;
        DebugOptionsScreen.OptionList optionList;
        PauseScreen pauseScreen;
        Screen screen;
        boolean bl;
        Object object;
        KeyBindsScreen keyBindsScreen;
        Screen screen2;
        boolean bl2;
        boolean bl3;
        Options options;
        block51: {
            block52: {
                boolean bl4;
                b b2 = new b(true);
                if (Cq.W()) {
                    b2.c(true);
                } else {
                    fS fS2 = fS.O((int)keyEvent.key());
                    Yh yh = new Yh(fS2, LD.k((int)n), keyEvent.scancode(), keyEvent.modifiers());
                    CNx cNx = _P.N();
                    if (cNx != null && cNx.m(yh)) {
                        b2.c(true);
                    } else if (!Ar.K((fS)fS2)) {
                        yh.R();
                        if (yh.w()) {
                            b2.c(true);
                        }
                    }
                }
                if (b2.a()) {
                    return;
                }
                Window window = this.minecraft.getWindow();
                if (l != window.handle()) {
                    return;
                }
                this.minecraft.getFramerateLimitTracker().onInputReceived();
                options = this.minecraft.options;
                bl3 = options.keyDebugModifier.key.getValue() == options.keyDebugOverlay.key.getValue();
                bl2 = options.keyDebugModifier.isDown();
                boolean bl5 = bl4 = !options.keyDebugCrash.isUnbound() && InputConstants.isKeyDown((Window)this.minecraft.getWindow(), (int)options.keyDebugCrash.key.getValue());
                if (this.debugCrashKeyTime > 0L) {
                    if (!bl4 || !bl2) {
                        this.debugCrashKeyTime = -1L;
                    }
                } else if (bl4 && bl2) {
                    this.usedDebugKeyAsModifier = bl3;
                    this.debugCrashKeyTime = Util.getMillis();
                    this.debugCrashKeyReportedTime = Util.getMillis();
                    this.debugCrashKeyReportedCount = 0L;
                }
                if ((screen2 = this.minecraft.gui.screen()) != null) {
                    switch (keyEvent.key()) {
                        case 262:
                        case 263:
                        case 264:
                        case 265: {
                            this.minecraft.setLastInputType(InputType.KEYBOARD_ARROW);
                            break;
                        }
                        case 258: {
                            this.minecraft.setLastInputType(InputType.KEYBOARD_TAB);
                        }
                    }
                }
                if (n != 1) break block51;
                if (!(screen2 instanceof KeyBindsScreen)) break block52;
                keyBindsScreen = (KeyBindsScreen)screen2;
                if (keyBindsScreen.lastKeySelection > Util.getMillis() - 20L) break block51;
            }
            if (this.minecraft.handleGlobalKeyPress(InputConstants.getKey((KeyEvent)keyEvent), keyEvent.hasControlDownWithQuirk())) {
                return;
            }
        }
        if (n != 0) {
            boolean bl6;
            boolean bl7 = bl6 = screen2 == null || !(screen2.getFocused() instanceof EditBox) || !((EditBox)screen2.getFocused()).canConsumeInput();
            if (bl6) {
                if (keyEvent.hasControlDownWithQuirk() && keyEvent.key() == 66 && this.minecraft.getNarrator().isActive() && ((Boolean)options.narratorHotkey().get()).booleanValue()) {
                    boolean bl8 = options.narrator().get() == NarratorStatus.OFF;
                    options.narrator().set(NarratorStatus.byId((int)(((NarratorStatus)options.narrator().get()).getId() + 1)));
                    options.save();
                    if (screen2 != null) {
                        screen2.updateNarratorStatus(bl8);
                    }
                }
                object = this.minecraft.player;
            }
        }
        if (screen2 != null) {
            try {
                KeyEvent keyEvent2;
                Screen screen3;
                if (n == 1 || n == 2) {
                    screen2.afterKeyboardAction();
                    KeyEvent keyEvent3 = keyEvent;
                    Screen screen4 = screen2;
                    if (this.wrapOperation$bdb000$fabric-screen-api-v1$invokeKeyPressedEvents(screen4, keyEvent3, objectArray -> {
                        WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.gui.screens.Screen, net.minecraft.client.input.KeyEvent]");
                        return ((Screen)objectArray[0]).keyPressed((KeyEvent)objectArray[1]);
                    })) {
                        if (this.minecraft.gui.screen() == null) {
                            keyBindsScreen = InputConstants.getKey((KeyEvent)keyEvent);
                            KeyMapping.set((InputConstants.Key)keyBindsScreen, false);
                        }
                        return;
                    }
                } else if (n == 0 && this.wrapOperation$bdb000$fabric-screen-api-v1$invokeKeyReleasedEvents(screen3 = screen2, keyEvent2 = keyEvent, objectArray -> {
                    WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.gui.screens.Screen, net.minecraft.client.input.KeyEvent]");
                    return ((Screen)objectArray[0]).keyReleased((KeyEvent)objectArray[1]);
                })) {
                    if (options.keyDebugModifier.matches(keyEvent)) {
                        this.usedDebugKeyAsModifier = false;
                    }
                    return;
                }
            }
            catch (Throwable throwable) {
                object = CrashReport.forThrowable((Throwable)throwable, (String)"keyPressed event handler");
                screen2.fillCrashDetails(object);
                CrashReportCategory crashReportCategory = object.addCategory("Key");
                crashReportCategory.setDetail("Key", (Object)keyEvent.key());
                crashReportCategory.setDetail("Scancode", (Object)keyEvent.scancode());
                crashReportCategory.setDetail("Mods", (Object)keyEvent.modifiers());
                throw new ReportedException(object);
            }
        }
        keyBindsScreen = InputConstants.getKey((KeyEvent)keyEvent);
        boolean bl9 = this.minecraft.gui.screen() == null;
        boolean bl10 = bl = bl9 || (screen = this.minecraft.gui.screen()) instanceof PauseScreen && !(pauseScreen = (PauseScreen)screen).showsPauseMenu() || this.minecraft.gui.screen() instanceof GameModeSwitcherScreen;
        if (bl3 && options.keyDebugModifier.matches(keyEvent) && n == 0) {
            if (this.usedDebugKeyAsModifier) {
                this.usedDebugKeyAsModifier = false;
            } else {
                this.minecraft.debugEntries.toggleDebugOverlay();
            }
        } else if (!bl3 && options.keyDebugOverlay.matches(keyEvent) && n == 1) {
            this.minecraft.debugEntries.toggleDebugOverlay();
        }
        if (n == 0) {
            KeyMapping.set((InputConstants.Key)keyBindsScreen, false);
            return;
        }
        boolean bl11 = false;
        if (bl && keyEvent.isEscape()) {
            this.minecraft.pauseGame(bl2);
            bl11 = bl2;
        } else if (bl2 && (bl11 = this.handleDebugKeys(keyEvent)) && screen2 instanceof DebugOptionsScreen && (optionList = (screen = (DebugOptionsScreen)screen2).getOptionList()) != null) {
            optionList.children().forEach(DebugOptionsScreen.AbstractOptionEntry::refreshEntry);
        }
        if (bl3) {
            this.usedDebugKeyAsModifier |= bl11;
        }
        if (this.minecraft.getDebugOverlay().showProfilerChart() && !bl2 && (n2 = keyEvent.getDigit()) != -1) {
            this.minecraft.getDebugOverlay().getProfilerPieChart().profilerPieChartKeyPress(n2);
        }
        if (bl9) {
            if (bl11) {
                KeyMapping.set((InputConstants.Key)keyBindsScreen, false);
            } else {
                KeyMapping.set((InputConstants.Key)keyBindsScreen, true);
                KeyMapping.click((InputConstants.Key)keyBindsScreen);
            }
        } else if (keyBindsScreen == options.keyDebugModifier.key) {
            options.keyDebugModifier.setDown(!bl11);
        }
    }

    private void preeditCallback(long l, PreeditEvent preeditEvent) {
        if (l != this.minecraft.getWindow().handle()) {
            return;
        }
        this.lastPreeditEvent = preeditEvent;
        Screen screen = this.minecraft.gui.screen();
        if (screen == null || this.minecraft.gui.overlay() != null) {
            return;
        }
        KeyboardHandler.submitPreeditEvent((GuiEventListener)screen, preeditEvent);
    }
}