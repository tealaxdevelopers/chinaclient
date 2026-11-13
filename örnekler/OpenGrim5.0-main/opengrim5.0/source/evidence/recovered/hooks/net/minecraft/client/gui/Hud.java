 

















package net.minecraft.client.gui;

import a.C0l;
import a.Cq;
import a.Li;
import a.M7;
import a.Ms;
import a.Q8;
import a.TV;
import a.U5;
import a.UI;
import a.UR;
import a.Ue;
import a.Uw;
import a._P;
import a.u_;
import b.b;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Ordering;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalRefImpl;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.Window;
import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.impl.client.rendering.hud.HudElementRegistryImpl;
import net.fabricmc.fabric.impl.content.registry.fluid.EntityFluidInteractionRegistryImpl;
import net.fabricmc.fabric.mixin.client.rendering.HudAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.Optionull;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.gui.components.SubtitleOverlay;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.client.gui.contextualbar.ExperienceBar;
import net.minecraft.client.gui.contextualbar.JumpableVehicleBar;
import net.minecraft.client.gui.contextualbar.LocatorBar;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.WaypointStyleManager;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.TeamColor;

public class Hud
implements HudAccessor {
    private static final Identifier CROSSHAIR_SPRITE = Identifier.withDefaultNamespace((String)"hud/crosshair");
    private static final Identifier CROSSHAIR_ATTACK_INDICATOR_FULL_SPRITE = Identifier.withDefaultNamespace((String)"hud/crosshair_attack_indicator_full");
    private static final Identifier CROSSHAIR_ATTACK_INDICATOR_BACKGROUND_SPRITE = Identifier.withDefaultNamespace((String)"hud/crosshair_attack_indicator_background");
    private static final Identifier CROSSHAIR_ATTACK_INDICATOR_PROGRESS_SPRITE = Identifier.withDefaultNamespace((String)"hud/crosshair_attack_indicator_progress");
    private static final Identifier EFFECT_BACKGROUND_AMBIENT_SPRITE = Identifier.withDefaultNamespace((String)"hud/effect_background_ambient");
    private static final Identifier EFFECT_BACKGROUND_SPRITE = Identifier.withDefaultNamespace((String)"hud/effect_background");
    private static final Identifier HOTBAR_SPRITE = Identifier.withDefaultNamespace((String)"hud/hotbar");
    private static final Identifier HOTBAR_SELECTION_SPRITE = Identifier.withDefaultNamespace((String)"hud/hotbar_selection");
    private static final Identifier HOTBAR_OFFHAND_LEFT_SPRITE = Identifier.withDefaultNamespace((String)"hud/hotbar_offhand_left");
    private static final Identifier HOTBAR_OFFHAND_RIGHT_SPRITE = Identifier.withDefaultNamespace((String)"hud/hotbar_offhand_right");
    private static final Identifier HOTBAR_ATTACK_INDICATOR_BACKGROUND_SPRITE = Identifier.withDefaultNamespace((String)"hud/hotbar_attack_indicator_background");
    private static final Identifier HOTBAR_ATTACK_INDICATOR_PROGRESS_SPRITE = Identifier.withDefaultNamespace((String)"hud/hotbar_attack_indicator_progress");
    private static final Identifier ARMOR_EMPTY_SPRITE = Identifier.withDefaultNamespace((String)"hud/armor_empty");
    private static final Identifier ARMOR_HALF_SPRITE = Identifier.withDefaultNamespace((String)"hud/armor_half");
    private static final Identifier ARMOR_FULL_SPRITE = Identifier.withDefaultNamespace((String)"hud/armor_full");
    private static final Identifier FOOD_EMPTY_HUNGER_SPRITE = Identifier.withDefaultNamespace((String)"hud/food_empty_hunger");
    private static final Identifier FOOD_HALF_HUNGER_SPRITE = Identifier.withDefaultNamespace((String)"hud/food_half_hunger");
    private static final Identifier FOOD_FULL_HUNGER_SPRITE = Identifier.withDefaultNamespace((String)"hud/food_full_hunger");
    private static final Identifier FOOD_EMPTY_SPRITE = Identifier.withDefaultNamespace((String)"hud/food_empty");
    private static final Identifier FOOD_HALF_SPRITE = Identifier.withDefaultNamespace((String)"hud/food_half");
    private static final Identifier FOOD_FULL_SPRITE = Identifier.withDefaultNamespace((String)"hud/food_full");
    private static final Identifier AIR_SPRITE = Identifier.withDefaultNamespace((String)"hud/air");
    private static final Identifier AIR_POPPING_SPRITE = Identifier.withDefaultNamespace((String)"hud/air_bursting");
    private static final Identifier AIR_EMPTY_SPRITE = Identifier.withDefaultNamespace((String)"hud/air_empty");
    private static final Identifier HEART_VEHICLE_CONTAINER_SPRITE = Identifier.withDefaultNamespace((String)"hud/heart/vehicle_container");
    private static final Identifier HEART_VEHICLE_FULL_SPRITE = Identifier.withDefaultNamespace((String)"hud/heart/vehicle_full");
    private static final Identifier HEART_VEHICLE_HALF_SPRITE = Identifier.withDefaultNamespace((String)"hud/heart/vehicle_half");
    private static final Identifier VIGNETTE_LOCATION = Identifier.withDefaultNamespace((String)"textures/misc/vignette.png");
    public static final Identifier NAUSEA_LOCATION = Identifier.withDefaultNamespace((String)"textures/misc/nausea.png");
    private static final Identifier SPYGLASS_SCOPE_LOCATION = Identifier.withDefaultNamespace((String)"textures/misc/spyglass_scope.png");
    private static final Identifier POWDER_SNOW_OUTLINE_LOCATION = Identifier.withDefaultNamespace((String)"textures/misc/powder_snow_outline.png");
    private static final Comparator<PlayerScoreEntry> SCORE_DISPLAY_ORDER = Comparator.comparing(PlayerScoreEntry::value).reversed().thenComparing(PlayerScoreEntry::owner, String.CASE_INSENSITIVE_ORDER);
    private static final Component DEMO_EXPIRED_TEXT = Component.translatable((String)"demo.demoExpired");
    private static final Component SAVING_TEXT = Component.translatable((String)"menu.savingLevel");
    private static final float MIN_CROSSHAIR_ATTACK_SPEED = 5.0f;
    private static final int EXPERIENCE_BAR_DISPLAY_TICKS = 100;
    private static final int NUM_HEARTS_PER_ROW = 10;
    private static final int LINE_HEIGHT = 10;
    private static final String SPACER = ": ";
    private static final float PORTAL_OVERLAY_ALPHA_MIN = 0.2f;
    private static final int HEART_SIZE = 9;
    private static final int HEART_SEPARATION = 8;
    private static final int NUM_AIR_BUBBLES = 10;
    private static final int AIR_BUBBLE_SIZE = 9;
    private static final int AIR_BUBBLE_SEPERATION = 8;
    private static final int AIR_BUBBLE_POPPING_DURATION = 2;
    private static final int EMPTY_AIR_BUBBLE_DELAY_DURATION = 1;
    private static final float AIR_BUBBLE_POP_SOUND_VOLUME_BASE = 0.5f;
    private static final float AIR_BUBBLE_POP_SOUND_VOLUME_INCREMENT = 0.1f;
    private static final float AIR_BUBBLE_POP_SOUND_PITCH_BASE = 1.0f;
    private static final float AIR_BUBBLE_POP_SOUND_PITCH_INCREMENT = 0.1f;
    private static final int NUM_AIR_BUBBLE_POPPED_BEFORE_SOUND_VOLUME_INCREASE = 3;
    private static final int NUM_AIR_BUBBLE_POPPED_BEFORE_SOUND_PITCH_INCREASE = 5;
    private static final float AUTOSAVE_FADE_SPEED_FACTOR = 0.2f;
    private static final int SAVING_INDICATOR_WIDTH_PADDING_RIGHT = 5;
    private static final int SAVING_INDICATOR_HEIGHT_PADDING_BOTTOM = 5;
    private final RandomSource random = RandomSource.create();
    private final Minecraft minecraft;
    private final ChatComponent chat;
    private final WaypointStyleManager waypointStyles = new WaypointStyleManager();
    private boolean isHidden;
    private int tickCount;
    private Component overlayMessageString;
    private int overlayMessageTime;
    private boolean animateOverlayMessageColor;
    public float vignetteBrightness = 1.0f;
    private int toolHighlightTimer;
    private ItemStack lastToolHighlight = ItemStack.EMPTY;
    private final DebugScreenOverlay debugOverlay;
    private final SubtitleOverlay subtitleOverlay;
    private final SpectatorGui spectatorGui;
    private final PlayerTabOverlay tabList;
    private final BossHealthOverlay bossOverlay;
    private int titleTime;
    private Component title;
    private Component subtitle;
    private int titleFadeInTime;
    private int titleStayTime;
    private int titleFadeOutTime;
    private int lastHealth;
    private int displayHealth;
    private long lastHealthTime;
    private long healthBlinkTime;
    private int lastBubblePopSoundPlayed;
    private Runnable deferredSubtitles;
    private float autosaveIndicatorValue;
    private float lastAutosaveIndicatorValue;
    private Pair<ContextualInfo, ContextualBar> contextualInfoBar = Pair.of((Object)ContextualInfo.EMPTY, (Object)ContextualBar.EMPTY);
    private final Map<ContextualInfo, Supplier<ContextualBar>> contextualInfoBars;
    private float scopeScale;

    public Hud(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.debugOverlay = new DebugScreenOverlay(minecraft);
        this.spectatorGui = new SpectatorGui(minecraft);
        this.chat = new ChatComponent(minecraft);
        this.tabList = new PlayerTabOverlay(minecraft, this);
        this.bossOverlay = new BossHealthOverlay(minecraft);
        this.subtitleOverlay = new SubtitleOverlay(minecraft);
        this.contextualInfoBars = ImmutableMap.of((Object)ContextualInfo.EMPTY, () -> ContextualBar.EMPTY, (Object)ContextualInfo.EXPERIENCE, () -> new ExperienceBar(minecraft), (Object)ContextualInfo.LOCATOR, () -> new LocatorBar(minecraft), (Object)ContextualInfo.JUMPABLE_VEHICLE, () -> new JumpableVehicleBar(minecraft));
        this.resetTitleTimes();
    }

    public boolean isHidden() {
        return this.isHidden;
    }

    public void setTimes(int n, int n2, int n3) {
        if (n >= 0) {
            this.titleFadeInTime = n;
        }
        if (n2 >= 0) {
            this.titleStayTime = n2;
        }
        if (n3 >= 0) {
            this.titleFadeOutTime = n3;
        }
        if (this.titleTime > 0) {
            this.titleTime = this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime;
        }
    }

    public void clearCache() {
        this.debugOverlay.clearChunkCache();
    }

    private void tick() {
        if (this.overlayMessageTime > 0) {
            --this.overlayMessageTime;
        }
        if (this.titleTime > 0) {
            --this.titleTime;
            if (this.titleTime <= 0) {
                this.title = null;
                this.subtitle = null;
            }
        }
        ++this.tickCount;
        Entity entity = this.minecraft.getCameraEntity();
        if (entity != null) {
            this.updateVignetteBrightness(entity);
        }
        if (this.minecraft.player != null) {
            Inventory inventory = this.minecraft.player.getInventory();
            ItemStack itemStack = Li.K(inventory);
            if (itemStack.isEmpty()) {
                this.toolHighlightTimer = 0;
            } else if (this.lastToolHighlight.isEmpty() || !itemStack.is(this.lastToolHighlight.getItem()) || !itemStack.getHoverName().equals((Object)this.lastToolHighlight.getHoverName())) {
                this.toolHighlightTimer = (int)(40.0 * (Double)this.minecraft.options.notificationDisplayTime().get());
            } else if (this.toolHighlightTimer > 0) {
                --this.toolHighlightTimer;
            }
            this.lastToolHighlight = itemStack;
        }
        this.chat.tick();
    }

    public void tick(boolean bl) {
        this.tickAutosaveIndicator();
        if (!bl) {
            this.tick();
        }
    }

    public void setTitle(Component component) {
        this.title = component;
        this.titleTime = this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime;
    }

    public void toggle() {
        this.isHidden = !this.isHidden;
    }

    public int fabric$getRenderHealthValue() {
        return this.displayHealth;
    }

    public Font getFont() {
        return this.minecraft.font;
    }

    public BossHealthOverlay getBossOverlay() {
        return this.bossOverlay;
    }

    public void extractRenderState(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        Hud hud;
        GuiGraphicsExtractor guiGraphicsExtractor2;
        DeltaTracker deltaTracker2;
        this.minecraft.gameRenderer.gameRenderState().guiRenderState.isHudHidden = this.isHidden;
        if (this.minecraft.gui.screen() instanceof LevelLoadingScreen) {
            return;
        }
        if (!this.isHidden) {
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapOperation$zpj000$fabric-rendering-v1$wrapMiscOverlays(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractCameraOverlays((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapOperation$zpj000$fabric-rendering-v1$wrapCrosshair(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractCrosshair((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
            guiGraphicsExtractor.nextStratum();
            this.extractHotbarAndDecorations(guiGraphicsExtractor, deltaTracker);
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapOperation$zpj000$fabric-rendering-v1$wrapMobEffectOverlay(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractEffects((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapOperation$zpj000$fabric-rendering-v1$wrapBossHealthOverlay(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractBossOverlay((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
        }
        deltaTracker2 = deltaTracker;
        guiGraphicsExtractor2 = guiGraphicsExtractor;
        hud = this;
        this.wrapOperation$zpj000$fabric-rendering-v1$wrapSleepOverlay(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
            Object[] objectArray2 = objectArray;
            ((Hud)objectArray[0]).extractSleepOverlay((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
            return null;
        });
        if (!this.isHidden) {
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapOperation$zpj000$fabric-rendering-v1$wrapDemoTimer(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractDemoOverlay((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapOperation$zpj000$fabric-rendering-v1$wrapScoreboardSidebar(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractScoreboardSidebar((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapOperation$zpj000$fabric-rendering-v1$wrapOverlayMessage(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractOverlayMessage((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapOperation$zpj000$fabric-rendering-v1$wrapTitleAndSubtitle(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractTitle((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapOperation$zpj000$fabric-rendering-v1$wrapChat(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractChat((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapOperation$zpj000$fabric-rendering-v1$wrapPlayerList(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractTabList((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
            this.extractSubtitleOverlay(guiGraphicsExtractor, this.minecraft.gui.screen() == null || this.minecraft.gui.screen().isInGameUi());
        } else if (this.minecraft.gui.screen() != null && this.minecraft.gui.screen().isInGameUi()) {
            this.extractSubtitleOverlay(guiGraphicsExtractor, true);
        }
    }

    public void extractDeferredSubtitles() {
        if (this.deferredSubtitles != null) {
            this.deferredSubtitles.run();
            this.deferredSubtitles = null;
        }
    }

    public void registerReloadListeners(ReloadableResourceManager reloadableResourceManager) {
        reloadableResourceManager.registerReloadListener((PreparableReloadListener)this.waypointStyles);
    }

    public DebugScreenOverlay getDebugOverlay() {
        return this.debugOverlay;
    }

    public SpectatorGui getSpectatorGui() {
        return this.spectatorGui;
    }

    public void onDisconnected() {
        this.tabList.reset();
        this.bossOverlay.reset();
        this.minecraft.gui.toastManager().clear();
        this.debugOverlay.reset();
        this.chat.clearMessages(true);
        this.clearTitles();
        this.resetTitleTimes();
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapArmorBar(GuiGraphicsExtractor guiGraphicsExtractor2, Player player, int n, int n2, int n3, int n4, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.ARMOR_BAR).extractRenderState(guiGraphicsExtractor2, this.minecraft.getDeltaTracker(), (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{guiGraphicsExtractor, player, n, n2, n3, n4}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapFoodBar(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, Player player, int n, int n2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.FOOD_BAR).extractRenderState(guiGraphicsExtractor2, this.minecraft.getDeltaTracker(), (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, player, n, n2}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapPlayerList(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.PLAYER_LIST).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapAirBar(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, Player player, int n, int n2, int n3, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.AIR_BAR).extractRenderState(guiGraphicsExtractor2, this.minecraft.getDeltaTracker(), (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, player, n, n2, n3}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapHealthBar(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, Player player, int n, int n2, int n3, int n4, float f, int n5, int n6, int n7, boolean bl, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.HEALTH_BAR).extractRenderState(guiGraphicsExtractor2, this.minecraft.getDeltaTracker(), (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, player, n, n2, n3, n4, Float.valueOf(f), n5, n6, n7, bl}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapChat(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.CHAT).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapMiscOverlays(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.MISC_OVERLAYS).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapDemoTimer(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.DEMO_TIMER).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapSleepOverlay(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.SLEEP).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapHotbar(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.HOTBAR).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapCrosshair(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.CROSSHAIR).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapSpectatorMenu(SpectatorGui spectatorGui, GuiGraphicsExtractor guiGraphicsExtractor2, Operation operation, DeltaTracker deltaTracker2) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.SPECTATOR_MENU).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{spectatorGui, guiGraphicsExtractor}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapMountHealth(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, Operation operation, DeltaTracker deltaTracker2) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.MOUNT_HEALTH).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor}));
    }

    public int getGuiTicks() {
        return this.tickCount;
    }

    public PlayerTabOverlay getTabList() {
        return this.tabList;
    }

    public void setOverlayMessage(Component component, boolean bl) {
        b b2 = new b(true);
        if (TV.B((String)component.getString())) {
            UR uR;
            M7 m7 = _P.P();
            UR uR2 = uR = m7 == null ? null : (UR)m7.l(UR.class);
            if (uR != null && uR.M()) {
                b2.c(true);
            }
        }
        if (b2.a()) {
            return;
        }
        this.overlayMessageString = component;
        this.overlayMessageTime = 60;
        this.animateOverlayMessageColor = bl;
    }

    public void clearTitles() {
        this.title = null;
        this.subtitle = null;
        this.titleTime = 0;
    }

    public void resetTitleTimes() {
        this.titleFadeInTime = 10;
        this.titleStayTime = 70;
        this.titleFadeOutTime = 20;
    }

    public void setSubtitle(Component component) {
        this.subtitle = component;
    }

    public ChatComponent getChat() {
        return this.chat;
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapHeldItemTooltip(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, Operation operation, DeltaTracker deltaTracker2) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.HELD_ITEM_TOOLTIP).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapOverlayMessage(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.OVERLAY_MESSAGE).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapMobEffectOverlay(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.MOB_EFFECTS).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapExperienceLevel(GuiGraphicsExtractor guiGraphicsExtractor2, Font font, int n, Operation operation, DeltaTracker deltaTracker2) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.EXPERIENCE_LEVEL).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{guiGraphicsExtractor, font, n}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapTitleAndSubtitle(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.TITLE_AND_SUBTITLE).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapExtractInfoBar(ContextualBar contextualBar, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.INFO_BAR).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{contextualBar, guiGraphicsExtractor, deltaTracker}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapExtractSpectatorGui(SpectatorGui spectatorGui, GuiGraphicsExtractor guiGraphicsExtractor2, Operation operation, DeltaTracker deltaTracker2) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.SPECTATOR_TOOLTIP).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{spectatorGui, guiGraphicsExtractor}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapBossHealthOverlay(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.BOSS_BAR).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    private void wrapOperation$zpj000$fabric-rendering-v1$wrapScoreboardSidebar(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.SCOREBOARD).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    private boolean willPrioritizeExperienceInfo() {
        return this.minecraft.player.experienceDisplayStartTick + 100 > this.minecraft.player.tickCount;
    }

    private void extractHotbarAndDecorations(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        DeltaTracker deltaTracker2;
        Object object;
        Object object2;
        if (this.minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR) {
            object2 = guiGraphicsExtractor;
            object = this.spectatorGui;
            Operation operation = objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.gui.components.spectator.SpectatorGui, net.minecraft.client.gui.GuiGraphicsExtractor]");
                ((SpectatorGui)objectArray[0]).extractHotbar((GuiGraphicsExtractor)objectArray[1]);
                return null;
            };
            LocalRefImpl localRefImpl = new LocalRefImpl();
            localRefImpl.init((Object)deltaTracker);
            this.wrapOperation$zpj000$fabric-rendering-v1$wrapSpectatorMenu$mixinextras$bridge$127((SpectatorGui)object, (GuiGraphicsExtractor)object2, operation, (LocalRef)localRefImpl);
            deltaTracker = (DeltaTracker)localRefImpl.dispose();
        } else {
            deltaTracker2 = deltaTracker;
            object2 = guiGraphicsExtractor;
            object = this;
            this.wrapOperation$zpj000$fabric-rendering-v1$wrapHotbar((Hud)object, (GuiGraphicsExtractor)object2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractItemHotbar((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
        }
        if (this.minecraft.gameMode.canHurtPlayer()) {
            this.extractPlayerHealth(guiGraphicsExtractor);
        }
        object2 = guiGraphicsExtractor;
        object = this;
        Operation operation = objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor]");
            ((Hud)objectArray[0]).extractVehicleHealth((GuiGraphicsExtractor)objectArray[1]);
            return null;
        };
        LocalRefImpl localRefImpl = new LocalRefImpl();
        localRefImpl.init((Object)deltaTracker);
        this.wrapOperation$zpj000$fabric-rendering-v1$wrapMountHealth$mixinextras$bridge$128((Hud)object, (GuiGraphicsExtractor)object2, operation, (LocalRef)localRefImpl);
        deltaTracker = (DeltaTracker)localRefImpl.dispose();
        ContextualInfo contextualInfo = this.nextContextualInfoState();
        if (contextualInfo != this.contextualInfoBar.getFirst()) {
            this.contextualInfoBar = Pair.of((Object)contextualInfo, (Object)this.contextualInfoBars.get(contextualInfo).get());
        }
        deltaTracker2 = deltaTracker;
        object2 = guiGraphicsExtractor;
        object = (ContextualBar)this.contextualInfoBar.getSecond();
        this.wrapOperation$zpj000$fabric-rendering-v1$wrapExtractInfoBar((ContextualBar)object, (GuiGraphicsExtractor)object2, deltaTracker2, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.contextualbar.ContextualBar, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
            Object[] objectArray2 = objectArray;
            ((ContextualBar)objectArray[0]).extractBackground((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
            return null;
        });
        if (this.minecraft.gameMode.hasExperience() && this.minecraft.player.experienceLevel > 0) {
            int n = this.minecraft.player.experienceLevel;
            object2 = this.minecraft.font;
            object = guiGraphicsExtractor;
            Operation operation2 = objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.gui.Font, int]");
                Object[] objectArray2 = objectArray;
                ContextualBar.extractExperienceLevel((GuiGraphicsExtractor)((GuiGraphicsExtractor)objectArray[0]), (Font)((Font)objectArray2[1]), (int)((Integer)objectArray2[2]));
                return null;
            };
            LocalRefImpl localRefImpl2 = new LocalRefImpl();
            localRefImpl2.init((Object)deltaTracker);
            this.wrapOperation$zpj000$fabric-rendering-v1$wrapExperienceLevel$mixinextras$bridge$129((GuiGraphicsExtractor)object, (Font)object2, n, operation2, (LocalRef)localRefImpl2);
            deltaTracker = (DeltaTracker)localRefImpl2.dispose();
        }
        ((ContextualBar)this.contextualInfoBar.getSecond()).extractRenderState(guiGraphicsExtractor, deltaTracker);
        if (this.minecraft.gameMode.getPlayerMode() != GameType.SPECTATOR) {
            object2 = guiGraphicsExtractor;
            object = this;
            Operation operation3 = objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor]");
                ((Hud)objectArray[0]).extractSelectedItemName((GuiGraphicsExtractor)objectArray[1]);
                return null;
            };
            LocalRefImpl localRefImpl3 = new LocalRefImpl();
            localRefImpl3.init((Object)deltaTracker);
            this.wrapOperation$zpj000$fabric-rendering-v1$wrapHeldItemTooltip$mixinextras$bridge$130((Hud)object, (GuiGraphicsExtractor)object2, operation3, (LocalRef)localRefImpl3);
            deltaTracker = (DeltaTracker)localRefImpl3.dispose();
        } else if (this.minecraft.player.isSpectator()) {
            object2 = guiGraphicsExtractor;
            object = this.spectatorGui;
            Operation operation4 = objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.gui.components.spectator.SpectatorGui, net.minecraft.client.gui.GuiGraphicsExtractor]");
                ((SpectatorGui)objectArray[0]).extractAction((GuiGraphicsExtractor)objectArray[1]);
                return null;
            };
            LocalRefImpl localRefImpl4 = new LocalRefImpl();
            localRefImpl4.init((Object)deltaTracker);
            this.wrapOperation$zpj000$fabric-rendering-v1$wrapExtractSpectatorGui$mixinextras$bridge$131((SpectatorGui)object, (GuiGraphicsExtractor)object2, operation4, (LocalRef)localRefImpl4);
            deltaTracker = (DeltaTracker)localRefImpl4.dispose();
        }
    }

    private static int getEmptyBubbleDelayDuration(int n, boolean bl) {
        return n == 0 || !bl ? 0 : 1;
    }

    private boolean canRenderCrosshairForSpectator(HitResult hitResult) {
        if (hitResult == null) {
            return false;
        }
        if (hitResult.getType() == HitResult.Type.ENTITY) {
            return ((EntityHitResult)hitResult).getEntity() instanceof MenuProvider;
        }
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            ClientLevel clientLevel = this.minecraft.level;
            BlockPos blockPos = ((BlockHitResult)hitResult).getBlockPos();
            return clientLevel.getBlockState(blockPos).getMenuProvider((Level)clientLevel, blockPos) != null;
        }
        return false;
    }

    public LivingEntity fabric$callGetRiddenEntity() {
        return this.getPlayerVehicleWithHealth();
    }

    public int fabric$callGetHeartRows(int n) {
        return this.getVisibleVehicleHeartRows(n);
    }

    public Player fabric$callGetCameraPlayer() {
        return this.getCameraPlayer();
    }

    public int fabric$callGetHeartCount(LivingEntity livingEntity) {
        return this.getVehicleMaxHearts(livingEntity);
    }

    private void wrapOperation$zpj000$fabric-rendering-v1$wrapSpectatorMenu$mixinextras$bridge$127(SpectatorGui spectatorGui, GuiGraphicsExtractor guiGraphicsExtractor, Operation operation, LocalRef localRef) {
        this.wrapOperation$zpj000$fabric-rendering-v1$wrapSpectatorMenu(spectatorGui, guiGraphicsExtractor, operation, (DeltaTracker)localRef.get());
    }

    private void wrapOperation$zpj000$fabric-rendering-v1$wrapMountHealth$mixinextras$bridge$128(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor, Operation operation, LocalRef localRef) {
        this.wrapOperation$zpj000$fabric-rendering-v1$wrapMountHealth(hud, guiGraphicsExtractor, operation, (DeltaTracker)localRef.get());
    }

    private void wrapOperation$zpj000$fabric-rendering-v1$wrapExtractSpectatorGui$mixinextras$bridge$131(SpectatorGui spectatorGui, GuiGraphicsExtractor guiGraphicsExtractor, Operation operation, LocalRef localRef) {
        this.wrapOperation$zpj000$fabric-rendering-v1$wrapExtractSpectatorGui(spectatorGui, guiGraphicsExtractor, operation, (DeltaTracker)localRef.get());
    }

    private void wrapOperation$zpj000$fabric-rendering-v1$wrapExperienceLevel$mixinextras$bridge$129(GuiGraphicsExtractor guiGraphicsExtractor, Font font, int n, Operation operation, LocalRef localRef) {
        this.wrapOperation$zpj000$fabric-rendering-v1$wrapExperienceLevel(guiGraphicsExtractor, font, n, operation, (DeltaTracker)localRef.get());
    }

    private void wrapOperation$zpj000$fabric-rendering-v1$wrapHeldItemTooltip$mixinextras$bridge$130(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor, Operation operation, LocalRef localRef) {
        this.wrapOperation$zpj000$fabric-rendering-v1$wrapHeldItemTooltip(hud, guiGraphicsExtractor, operation, (DeltaTracker)localRef.get());
    }

    
    private boolean modifyExpressionValue$zce000$fabric-content-registries-v0$popTheBubbleForCustomFluids(boolean bl, Player player) {
        if (bl) {
            return true;
        }
        for (TagKey tagKey : EntityFluidInteractionRegistryImpl.getTrackedFluids()) {
            boolean bl2 = player.isEyeInFluid(tagKey);
            if (!bl2 || !EntityFluidInteractionRegistryImpl.getFluidBehavior((TagKey)tagKey).canDrownInFluid(tagKey, (LivingEntity)((Object)player))) continue;
            return true;
        }
        return false;
    }

    public void extractSavingIndicator(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        int n;
        if (((Boolean)this.minecraft.options.showAutosaveIndicator().get()).booleanValue() && (this.autosaveIndicatorValue > 0.0f || this.lastAutosaveIndicatorValue > 0.0f) && (n = Mth.floor((float)(255.0f * Mth.clamp((float)Mth.lerp((float)deltaTracker.getRealtimeDeltaTicks(), (float)this.lastAutosaveIndicatorValue, (float)this.autosaveIndicatorValue), (float)0.0f, (float)1.0f)))) > 0) {
            Font font = this.getFont();
            int n2 = font.width((FormattedText)SAVING_TEXT);
            int n3 = ARGB.color((int)n, (int)-1);
            int n4 = guiGraphicsExtractor.guiWidth() - n2 - 5;
            int n5 = guiGraphicsExtractor.guiHeight();
            Objects.requireNonNull(font);
            int n6 = n5 - 9 - 5;
            guiGraphicsExtractor.nextStratum();
            guiGraphicsExtractor.textWithBackdrop(font, SAVING_TEXT, n4, n6, n2, n3);
        }
    }

    public void extractDebugOverlay(GuiGraphicsExtractor guiGraphicsExtractor) {
        this.debugOverlay.extractRenderState(guiGraphicsExtractor);
    }

    private void extractSleepOverlay(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        if (this.minecraft.player.getSleepTimer() <= 0) {
            return;
        }
        Profiler.get().push("sleep");
        guiGraphicsExtractor.nextStratum();
        float f = this.minecraft.player.getSleepTimer();
        float f2 = f / 100.0f;
        if (f2 > 1.0f) {
            f2 = 1.0f - (f - 100.0f) / 10.0f;
        }
        int n = (int)(220.0f * f2) << 24 | 0x101020;
        guiGraphicsExtractor.fill(0, 0, guiGraphicsExtractor.guiWidth(), guiGraphicsExtractor.guiHeight(), n);
        Profiler.get().pop();
    }

    private void extractOverlayMessage(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        Font font = this.getFont();
        if (this.overlayMessageString == null || this.overlayMessageTime <= 0) {
            return;
        }
        Profiler.get().push("overlayMessage");
        float f = (float)this.overlayMessageTime - deltaTracker.getGameTimeDeltaPartialTick(false);
        int n = (int)(f * 255.0f / 20.0f);
        if (n > 255) {
            n = 255;
        }
        if (n > 0) {
            guiGraphicsExtractor.nextStratum();
            guiGraphicsExtractor.pose().pushMatrix();
            guiGraphicsExtractor.pose().translate((float)(guiGraphicsExtractor.guiWidth() / 2), (float)(guiGraphicsExtractor.guiHeight() - 68));
            int n2 = this.animateOverlayMessageColor ? Mth.hsvToArgb((float)(f / 50.0f), (float)0.7f, (float)0.6f, (int)n) : ARGB.white((int)n);
            int n3 = font.width((FormattedText)this.overlayMessageString);
            guiGraphicsExtractor.textWithBackdrop(font, this.overlayMessageString, -n3 / 2, -4, n3, n2);
            guiGraphicsExtractor.pose().popMatrix();
        }
        Profiler.get().pop();
    }

    private void extractBossOverlay(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        this.bossOverlay.extractRenderState(guiGraphicsExtractor);
    }

    private void extractCameraOverlays(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        float f;
        if (((Boolean)this.minecraft.options.vignette().get()).booleanValue()) {
            this.extractVignette(guiGraphicsExtractor, this.minecraft.getCameraEntity());
        }
        LocalPlayer localPlayer = this.minecraft.player;
        float f2 = deltaTracker.getGameTimeDeltaTicks();
        this.scopeScale = Mth.lerp((float)(0.5f * f2), (float)this.scopeScale, (float)1.125f);
        if (this.minecraft.options.getCameraType().isFirstPerson()) {
            if (localPlayer.isScoping()) {
                this.extractSpyglassOverlay(guiGraphicsExtractor, this.scopeScale);
            } else {
                this.scopeScale = 0.5f;
                for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
                    ItemStack itemStack = localPlayer.getItemBySlot(equipmentSlot);
                    Equippable equippable = (Equippable)itemStack.get(DataComponents.EQUIPPABLE);
                    if (equippable == null || equippable.slot() != equipmentSlot || !equippable.cameraOverlay().isPresent()) continue;
                    float f3 = 1.0f;
                    Identifier identifier = ((Identifier)equippable.cameraOverlay().get()).withPath(string -> "textures/" + string + ".png");
                    GuiGraphicsExtractor guiGraphicsExtractor2 = guiGraphicsExtractor;
                    Object[] objectArray = new Object[]{guiGraphicsExtractor2, identifier, Float.valueOf(f3)};
                    Ms ms = new Ms(objectArray);
                    u_ u_2 = (u_)_P.H(u_.class);
                    if (u_2 != null && u_2.L() && u_2.n().P()) {
                        ms.w(2, (Object)Float.valueOf(0.0f));
                    }
                    this.extractTextureOverlay((GuiGraphicsExtractor)objectArray[0], (Identifier)objectArray[1], ((Float)objectArray[2]).floatValue());
                }
            }
        }
        if (localPlayer.getTicksFrozen() > 0) {
            float f4 = localPlayer.getPercentFrozen();
            Identifier identifier = POWDER_SNOW_OUTLINE_LOCATION;
            GuiGraphicsExtractor guiGraphicsExtractor3 = guiGraphicsExtractor;
            Object[] objectArray = new Object[]{guiGraphicsExtractor3, identifier, Float.valueOf(f4)};
            Ms ms = new Ms(objectArray);
            u_ u_3 = (u_)_P.H(u_.class);
            if (u_3 != null && u_3.L() && u_3.Q().P()) {
                ms.w(2, (Object)Float.valueOf(0.0f));
            }
            this.extractTextureOverlay((GuiGraphicsExtractor)objectArray[0], (Identifier)objectArray[1], ((Float)objectArray[2]).floatValue());
        }
        float f5 = deltaTracker.getGameTimeDeltaPartialTick(false);
        float f6 = Mth.lerp((float)f5, (float)localPlayer.oPortalEffectIntensity, (float)localPlayer.portalEffectIntensity);
        float f7 = localPlayer.getEffectBlendFactor(MobEffects.NAUSEA, f5);
        if (f6 > 0.0f) {
            this.extractPortalOverlay(guiGraphicsExtractor, f6);
        } else if (f7 > 0.0f && (f = ((Double)this.minecraft.options.screenEffectScale().get()).floatValue()) < 1.0f) {
            float f8 = f7 * (1.0f - f);
            this.extractConfusionOverlay(guiGraphicsExtractor, f8);
        }
    }

    private void extractVignette(GuiGraphicsExtractor guiGraphicsExtractor, Entity entity) {
        int n;
        WorldBorder worldBorder = this.minecraft.level.getWorldBorder();
        float f = 0.0f;
        if (entity != null) {
            float f2 = (float)worldBorder.getDistanceToBorder(entity);
            double d = Math.min(worldBorder.getLerpSpeed() * (double)worldBorder.getWarningTime(), Math.abs(worldBorder.getLerpTarget() - worldBorder.getSize()));
            double d2 = Math.max((double)worldBorder.getWarningBlocks(), d);
            if ((double)f2 < d2) {
                f = 1.0f - (float)((double)f2 / d2);
            }
        }
        float f3 = Mth.clamp((float)this.vignetteBrightness, (float)0.0f, (float)1.0f);
        if (f > 0.0f) {
            f = Mth.clamp((float)f, (float)0.0f, (float)1.0f);
            float f4 = f3 * (1.0f - f);
            float f5 = f3 + (1.0f - f3) * f;
            n = ARGB.colorFromFloat((float)1.0f, (float)f4, (float)f5, (float)f5);
        } else {
            n = ARGB.colorFromFloat((float)1.0f, (float)f3, (float)f3, (float)f3);
        }
        guiGraphicsExtractor.blit(RenderPipelines.VIGNETTE, VIGNETTE_LOCATION, 0, 0, 0.0f, 0.0f, guiGraphicsExtractor.guiWidth(), guiGraphicsExtractor.guiHeight(), guiGraphicsExtractor.guiWidth(), guiGraphicsExtractor.guiHeight(), n);
    }

    private void extractTitle(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        if (this.title == null || this.titleTime <= 0) {
            return;
        }
        Font font = this.getFont();
        Profiler.get().push("titleAndSubtitle");
        float f = (float)this.titleTime - deltaTracker.getGameTimeDeltaPartialTick(false);
        int n = 255;
        if (this.titleTime > this.titleFadeOutTime + this.titleStayTime) {
            float f2 = (float)(this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime) - f;
            n = (int)(f2 * 255.0f / (float)this.titleFadeInTime);
        }
        if (this.titleTime <= this.titleFadeOutTime) {
            n = (int)(f * 255.0f / (float)this.titleFadeOutTime);
        }
        if ((n = Mth.clamp((int)n, (int)0, (int)255)) > 0) {
            guiGraphicsExtractor.nextStratum();
            guiGraphicsExtractor.pose().pushMatrix();
            guiGraphicsExtractor.pose().translate((float)(guiGraphicsExtractor.guiWidth() / 2), (float)(guiGraphicsExtractor.guiHeight() / 2));
            guiGraphicsExtractor.pose().pushMatrix();
            guiGraphicsExtractor.pose().scale(4.0f, 4.0f);
            int n2 = font.width((FormattedText)this.title);
            int n3 = ARGB.white((int)n);
            guiGraphicsExtractor.textWithBackdrop(font, this.title, -n2 / 2, -10, n2, n3);
            guiGraphicsExtractor.pose().popMatrix();
            if (this.subtitle != null) {
                guiGraphicsExtractor.pose().pushMatrix();
                guiGraphicsExtractor.pose().scale(2.0f, 2.0f);
                int n4 = font.width((FormattedText)this.subtitle);
                guiGraphicsExtractor.textWithBackdrop(font, this.subtitle, -n4 / 2, 5, n4, n3);
                guiGraphicsExtractor.pose().popMatrix();
            }
            guiGraphicsExtractor.pose().popMatrix();
        }
        Profiler.get().pop();
    }

    private void extractSpyglassOverlay(GuiGraphicsExtractor guiGraphicsExtractor, float f) {
        float f2;
        float f3 = f2 = (float)Math.min(guiGraphicsExtractor.guiWidth(), guiGraphicsExtractor.guiHeight());
        float f4 = Math.min((float)guiGraphicsExtractor.guiWidth() / f2, (float)guiGraphicsExtractor.guiHeight() / f3) * f;
        int n = Mth.floor((float)(f2 * f4));
        int n2 = Mth.floor((float)(f3 * f4));
        int n3 = (guiGraphicsExtractor.guiWidth() - n) / 2;
        int n4 = (guiGraphicsExtractor.guiHeight() - n2) / 2;
        int n5 = n3 + n;
        int n6 = n4 + n2;
        guiGraphicsExtractor.blit(RenderPipelines.GUI_TEXTURED, SPYGLASS_SCOPE_LOCATION, n3, n4, 0.0f, 0.0f, n, n2, n, n2);
        guiGraphicsExtractor.fill(RenderPipelines.GUI, 0, n6, guiGraphicsExtractor.guiWidth(), guiGraphicsExtractor.guiHeight(), -16777216);
        guiGraphicsExtractor.fill(RenderPipelines.GUI, 0, 0, guiGraphicsExtractor.guiWidth(), n4, -16777216);
        guiGraphicsExtractor.fill(RenderPipelines.GUI, 0, n4, n3, n6, -16777216);
        guiGraphicsExtractor.fill(RenderPipelines.GUI, n5, n4, guiGraphicsExtractor.guiWidth(), n6, -16777216);
    }

    private void extractConfusionOverlay(GuiGraphicsExtractor guiGraphicsExtractor, float f) {
        int n = guiGraphicsExtractor.guiWidth();
        int n2 = guiGraphicsExtractor.guiHeight();
        guiGraphicsExtractor.pose().pushMatrix();
        float f2 = Mth.lerp((float)f, (float)2.0f, (float)1.0f);
        guiGraphicsExtractor.pose().translate((float)n / 2.0f, (float)n2 / 2.0f);
        guiGraphicsExtractor.pose().scale(f2, f2);
        guiGraphicsExtractor.pose().translate((float)(-n) / 2.0f, (float)(-n2) / 2.0f);
        float f3 = 0.2f * f;
        float f4 = 0.4f * f;
        float f5 = 0.2f * f;
        guiGraphicsExtractor.blit(RenderPipelines.GUI_NAUSEA_OVERLAY, NAUSEA_LOCATION, 0, 0, 0.0f, 0.0f, n, n2, n, n2, ARGB.colorFromFloat((float)1.0f, (float)f3, (float)f4, (float)f5));
        guiGraphicsExtractor.pose().popMatrix();
    }

    private void extractChat(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        if (this.minecraft.player != null && !this.chat.isChatFocused()) {
            Window window = this.minecraft.getWindow();
            int n = Mth.floor((double)this.minecraft.mouseHandler.getScaledXPos(window));
            int n2 = Mth.floor((double)this.minecraft.mouseHandler.getScaledYPos(window));
            guiGraphicsExtractor.nextStratum();
            this.chat.extractRenderState(guiGraphicsExtractor, this.getFont(), this.tickCount, n, n2, ChatComponent.DisplayMode.BACKGROUND, false);
        }
    }

    private void extractSubtitleOverlay(GuiGraphicsExtractor guiGraphicsExtractor, boolean bl) {
        if (bl) {
            this.deferredSubtitles = () -> this.subtitleOverlay.extractRenderState(guiGraphicsExtractor);
        } else {
            this.deferredSubtitles = null;
            this.subtitleOverlay.extractRenderState(guiGraphicsExtractor);
        }
    }

    private void extractTextureOverlay(GuiGraphicsExtractor guiGraphicsExtractor, Identifier identifier, float f) {
        int n = ARGB.white((float)f);
        guiGraphicsExtractor.blit(RenderPipelines.GUI_TEXTURED, identifier, 0, 0, 0.0f, 0.0f, guiGraphicsExtractor.guiWidth(), guiGraphicsExtractor.guiHeight(), guiGraphicsExtractor.guiWidth(), guiGraphicsExtractor.guiHeight(), n);
    }

    private void extractPortalOverlay(GuiGraphicsExtractor guiGraphicsExtractor, float f) {
        if (f < 1.0f) {
            f *= f;
            f *= f;
            f = f * 0.8f + 0.2f;
        }
        int n = ARGB.white((float)f);
        TextureAtlasSprite textureAtlasSprite = this.minecraft.getModelManager().getBlockStateModelSet().getParticleMaterial(Blocks.NETHER_PORTAL.defaultBlockState()).sprite();
        guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, textureAtlasSprite, 0, 0, guiGraphicsExtractor.guiWidth(), guiGraphicsExtractor.guiHeight(), n);
    }

    private void extractCrosshair(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        b b2 = new b(true);
        if (Cq.N() || this.minecraft.gui.screen() instanceof Q8 && !C0l.X()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        Options options = this.minecraft.options;
        if (!options.getCameraType().isFirstPerson()) {
            return;
        }
        if (this.minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR && !this.canRenderCrosshairForSpectator(this.minecraft.hitResult)) {
            return;
        }
        if (!this.minecraft.debugEntries.isCurrentlyEnabled(DebugScreenEntries.THREE_DIMENSIONAL_CROSSHAIR)) {
            guiGraphicsExtractor.nextStratum();
            int n = 15;
            guiGraphicsExtractor.blitSprite(RenderPipelines.CROSSHAIR, CROSSHAIR_SPRITE, (guiGraphicsExtractor.guiWidth() - 15) / 2, (guiGraphicsExtractor.guiHeight() - 15) / 2, 15, 15);
            if (this.minecraft.options.attackIndicator().get() == AttackIndicatorStatus.CROSSHAIR) {
                float f = this.minecraft.player.getAttackStrengthScale(0.0f);
                boolean bl = false;
                if (this.minecraft.crosshairPickEntity != null && this.minecraft.crosshairPickEntity instanceof LivingEntity && f >= 1.0f) {
                    bl = this.minecraft.player.getCurrentItemAttackStrengthDelay() > 5.0f;
                    bl &= this.minecraft.crosshairPickEntity.isAlive();
                    AttackRange attackRange = (AttackRange)this.minecraft.player.getActiveItem().get(DataComponents.ATTACK_RANGE);
                    bl &= attackRange == null || attackRange.isInRange((LivingEntity)((Object)this.minecraft.player), this.minecraft.hitResult.getLocation());
                }
                int n2 = guiGraphicsExtractor.guiHeight() / 2 - 7 + 16;
                int n3 = guiGraphicsExtractor.guiWidth() / 2 - 8;
                if (bl) {
                    guiGraphicsExtractor.blitSprite(RenderPipelines.CROSSHAIR, CROSSHAIR_ATTACK_INDICATOR_FULL_SPRITE, n3, n2, 16, 16);
                } else if (f < 1.0f) {
                    int n4 = (int)(f * 17.0f);
                    guiGraphicsExtractor.blitSprite(RenderPipelines.CROSSHAIR, CROSSHAIR_ATTACK_INDICATOR_BACKGROUND_SPRITE, n3, n2, 16, 4);
                    guiGraphicsExtractor.blitSprite(RenderPipelines.CROSSHAIR, CROSSHAIR_ATTACK_INDICATOR_PROGRESS_SPRITE, 16, 4, 0, 0, n3, n2, n4, 4);
                }
            }
        }
    }

    private void playAirBubblePoppedSound(int n, Player player, int n2) {
        if (this.lastBubblePopSoundPlayed != n) {
            float f = 0.5f + 0.1f * (float)Math.max(0, n2 - 3 + 1);
            float f2 = 1.0f + 0.1f * (float)Math.max(0, n2 - 5 + 1);
            player.playSound(SoundEvents.BUBBLE_POP, f, f2);
            this.lastBubblePopSoundPlayed = n;
        }
    }

    private void extractSelectedItemName(GuiGraphicsExtractor guiGraphicsExtractor) {
        if (this.toolHighlightTimer > 0 && !this.lastToolHighlight.isEmpty()) {
            int n;
            MutableComponent mutableComponent = Component.empty().append(this.lastToolHighlight.getHoverName()).withStyle(this.lastToolHighlight.getRarity().color());
            if (this.lastToolHighlight.has(DataComponents.CUSTOM_NAME)) {
                mutableComponent.withStyle(ChatFormatting.ITALIC);
            }
            int n2 = this.getFont().width((FormattedText)mutableComponent);
            int n3 = (guiGraphicsExtractor.guiWidth() - n2) / 2;
            int n4 = guiGraphicsExtractor.guiHeight() - 59;
            if (!this.minecraft.gameMode.canHurtPlayer()) {
                n4 += 14;
            }
            if ((n = (int)((float)this.toolHighlightTimer * 256.0f / 10.0f)) > 255) {
                n = 255;
            }
            if (n > 0) {
                guiGraphicsExtractor.textWithBackdrop(this.getFont(), (Component)mutableComponent, n3, n4, n2, ARGB.white((int)n));
            }
        }
    }

    private void extractDemoOverlay(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        if (!this.minecraft.isDemo()) {
            return;
        }
        Profiler.get().push("demo");
        guiGraphicsExtractor.nextStratum();
        Object object = this.minecraft.level.getGameTime() >= 120500L ? DEMO_EXPIRED_TEXT : Component.translatable((String)"demo.remainingTime", (Object[])new Object[]{StringUtil.formatTickDuration((int)((int)(120500L - this.minecraft.level.getGameTime())), (float)this.minecraft.level.tickRateManager().tickrate())});
        int n = this.getFont().width((FormattedText)object);
        int n2 = guiGraphicsExtractor.guiWidth() - n - 10;
        int n3 = 5;
        guiGraphicsExtractor.textWithBackdrop(this.getFont(), object, n2, 5, n, -1);
        Profiler.get().pop();
    }

    private static void extractArmor(GuiGraphicsExtractor guiGraphicsExtractor, Player player, int n, int n2, int n3, int n4) {
        int n5 = player.getArmorValue();
        if (n5 <= 0) {
            return;
        }
        int n6 = n - (n2 - 1) * n3 - 10;
        for (int i = 0; i < 10; ++i) {
            int n7 = n4 + i * 8;
            if (i * 2 + 1 < n5) {
                guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, ARMOR_FULL_SPRITE, n7, n6, 9, 9);
            }
            if (i * 2 + 1 == n5) {
                guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, ARMOR_HALF_SPRITE, n7, n6, 9, 9);
            }
            if (i * 2 + 1 <= n5) continue;
            guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, ARMOR_EMPTY_SPRITE, n7, n6, 9, 9);
        }
    }

    private void extractHeart(GuiGraphicsExtractor guiGraphicsExtractor, HeartType heartType, int n, int n2, boolean bl, boolean bl2, boolean bl3) {
        guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, heartType.getSprite(bl, bl3, bl2), n, n2, 9, 9);
    }

    private int getVehicleMaxHearts(LivingEntity livingEntity) {
        if (livingEntity == null || !livingEntity.showVehicleHealth()) {
            return 0;
        }
        float f = livingEntity.getMaxHealth();
        int n = (int)(f + 0.5f) / 2;
        if (n > 30) {
            n = 30;
        }
        return n;
    }

    private int getAirBubbleYLine(int n, int n2) {
        int n3 = this.getVisibleVehicleHeartRows(n) - 1;
        return n2 -= n3 * 10;
    }

    private void extractEffects(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        Ue ue;
        UI uI;
        b b2 = new b(true);
        M7 m7 = _P.P();
        if (m7 != null && (uI = m7.l(Ue.class)) instanceof Ue && (ue = (Ue)uI).a()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        Collection collection = this.minecraft.player.getActiveEffects();
        if (collection.isEmpty() || this.minecraft.gui.screen() != null && this.minecraft.gui.screen().showsActiveEffects()) {
            return;
        }
        int n = 0;
        int n2 = 0;
        for (MobEffectInstance mobEffectInstance : Ordering.natural().reverse().sortedCopy((Iterable)collection)) {
            Holder holder = mobEffectInstance.getEffect();
            if (!mobEffectInstance.showIcon()) continue;
            int n3 = guiGraphicsExtractor.guiWidth();
            int n4 = 1;
            if (this.minecraft.isDemo()) {
                n4 += 15;
            }
            if (((MobEffect)holder.value()).isBeneficial()) {
                n3 -= 25 * ++n;
            } else {
                n3 -= 25 * ++n2;
                n4 += 26;
            }
            float f = 1.0f;
            if (mobEffectInstance.isAmbient()) {
                guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, EFFECT_BACKGROUND_AMBIENT_SPRITE, n3, n4, 24, 24);
            } else {
                guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, EFFECT_BACKGROUND_SPRITE, n3, n4, 24, 24);
                if (mobEffectInstance.endsWithin(200)) {
                    int n5 = mobEffectInstance.getDuration();
                    int n6 = 10 - n5 / 20;
                    f = Mth.clamp((float)((float)n5 / 10.0f / 5.0f * 0.5f), (float)0.0f, (float)0.5f) + Mth.cos((double)((float)n5 * (float)Math.PI / 5.0f)) * Mth.clamp((float)((float)n6 / 10.0f * 0.25f), (float)0.0f, (float)0.25f);
                    f = Mth.clamp((float)f, (float)0.0f, (float)1.0f);
                }
            }
            guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, Hud.getMobEffectSprite((Holder<MobEffect>)holder), n3 + 3, n4 + 3, 18, 18, ARGB.white((float)f));
        }
    }

    private ContextualInfo nextContextualInfoState() {
        boolean bl = this.minecraft.player.connection.getWaypointManager().hasWaypoints();
        boolean bl2 = this.minecraft.player.jumpableVehicle() != null;
        boolean bl3 = this.minecraft.gameMode.hasExperience();
        if (bl) {
            if (bl2 && this.willPrioritizeJumpInfo()) {
                return ContextualInfo.JUMPABLE_VEHICLE;
            }
            if (bl3 && this.willPrioritizeExperienceInfo()) {
                return ContextualInfo.EXPERIENCE;
            }
            return ContextualInfo.LOCATOR;
        }
        if (bl2) {
            return ContextualInfo.JUMPABLE_VEHICLE;
        }
        if (bl3) {
            return ContextualInfo.EXPERIENCE;
        }
        return ContextualInfo.EMPTY;
    }

    private static int getCurrentAirSupplyBubble(int n, int n2, int n3) {
        return Mth.ceil((float)((float)((n + n3) * 10) / (float)n2));
    }

    private void extractScoreboardSidebar(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        Optional optional;
        U5 u5;
        UI uI;
        b b2 = new b(true);
        M7 m7 = _P.P();
        if (m7 != null && (uI = m7.l(U5.class)) instanceof U5 && (u5 = (U5)uI).E()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        Scoreboard scoreboard = this.minecraft.level.getScoreboard();
        Objective objective = null;
        PlayerTeam playerTeam = scoreboard.getPlayersTeam(this.minecraft.player.getScoreboardName());
        if (playerTeam != null && (optional = playerTeam.getColor()).isPresent()) {
            objective = scoreboard.getDisplayObjective(((TeamColor)optional.get()).displaySlot());
        }
        Object object = optional = objective != null ? objective : scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (optional != null) {
            guiGraphicsExtractor.nextStratum();
            this.displayScoreboardSidebar(guiGraphicsExtractor, (Objective)optional);
        }
    }

    private void extractSlot(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, DeltaTracker deltaTracker, Player player, ItemStack itemStack, int n3) {
        if (itemStack.isEmpty()) {
            return;
        }
        float f = (float)itemStack.getPopTime() - deltaTracker.getGameTimeDeltaPartialTick(false);
        if (f > 0.0f) {
            float f2 = 1.0f + f / 5.0f;
            guiGraphicsExtractor.pose().pushMatrix();
            guiGraphicsExtractor.pose().translate((float)(n + 8), (float)(n2 + 12));
            guiGraphicsExtractor.pose().scale(1.0f / f2, (f2 + 1.0f) / 2.0f);
            guiGraphicsExtractor.pose().translate((float)(-(n + 8)), (float)(-(n2 + 12)));
        }
        guiGraphicsExtractor.item((LivingEntity)((Object)player), itemStack, n, n2, n3);
        if (f > 0.0f) {
            guiGraphicsExtractor.pose().popMatrix();
        }
        guiGraphicsExtractor.itemDecorations(this.minecraft.font, itemStack, n, n2);
    }

    private Player getCameraPlayer() {
        Player player;
        Entity entity = this.minecraft.getCameraEntity();
        return entity instanceof Player ? (player = (Player)((Object)entity)) : null;
    }

    private void displayScoreboardSidebar(GuiGraphicsExtractor guiGraphicsExtractor, Objective objective) {
        int n2;
        Scoreboard scoreboard = objective.getScoreboard();
        NumberFormat numberFormat = objective.numberFormatOrDefault((NumberFormat)StyledFormat.SIDEBAR_DEFAULT);
        DisplayEntry[] displayEntryArray = (DisplayEntry[])scoreboard.listPlayerScores(objective).stream().filter(playerScoreEntry -> !playerScoreEntry.isHidden()).sorted(SCORE_DISPLAY_ORDER).limit(15L).map(playerScoreEntry -> {
            PlayerTeam playerTeam = scoreboard.getPlayersTeam(playerScoreEntry.owner());
            Component component = playerScoreEntry.ownerName();
            MutableComponent mutableComponent = PlayerTeam.formatNameForTeam((Team)playerTeam, (Component)component);
            MutableComponent mutableComponent2 = playerScoreEntry.formatValue(numberFormat);
            int n = this.getFont().width((FormattedText)mutableComponent2);
            return new DisplayEntry((Component)mutableComponent, (Component)mutableComponent2, n);
        }).toArray(n -> new DisplayEntry[n]);
        Component component = objective.getDisplayName();
        int n3 = n2 = this.getFont().width((FormattedText)component);
        int n4 = this.getFont().width(": ");
        for (DisplayEntry displayEntry : displayEntryArray) {
            n3 = Math.max(n3, this.getFont().width((FormattedText)displayEntry.name) + (displayEntry.scoreWidth > 0 ? n4 + displayEntry.scoreWidth : 0));
        }
        int n5 = n3;
        int n6 = displayEntryArray.length;
        Objects.requireNonNull(this.getFont());
        int n7 = n6 * 9;
        int n8 = guiGraphicsExtractor.guiHeight() / 2 + n7 / 3;
        int n9 = 3;
        int n10 = guiGraphicsExtractor.guiWidth() - n5 - 3;
        int n11 = guiGraphicsExtractor.guiWidth() - 3 + 2;
        int n12 = this.minecraft.options.getBackgroundColor(0.3f);
        int n13 = this.minecraft.options.getBackgroundColor(0.4f);
        Objects.requireNonNull(this.getFont());
        int n14 = n8 - n6 * 9;
        Objects.requireNonNull(this.getFont());
        guiGraphicsExtractor.fill(n10 - 2, n14 - 9 - 1, n11, n14 - 1, n13);
        guiGraphicsExtractor.fill(n10 - 2, n14 - 1, n11, n8, n12);
        Font font = this.getFont();
        int n15 = n10 + n5 / 2 - n2 / 2;
        Objects.requireNonNull(this.getFont());
        guiGraphicsExtractor.text(font, component, n15, n14 - 9, -1, false);
        for (int i = 0; i < n6; ++i) {
            DisplayEntry displayEntry = displayEntryArray[i];
            Objects.requireNonNull(this.getFont());
            int n16 = n8 - (n6 - i) * 9;
            guiGraphicsExtractor.text(this.getFont(), displayEntry.name, n10, n16, -1, false);
            guiGraphicsExtractor.text(this.getFont(), displayEntry.score, n11 - displayEntry.scoreWidth, n16, -1, false);
        }
    }

    private void extractTabList(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        Scoreboard scoreboard = this.minecraft.level.getScoreboard();
        Objective objective = scoreboard.getDisplayObjective(DisplaySlot.LIST);
        if (this.minecraft.options.keyPlayerList.isDown() && (!this.minecraft.isLocalServer() || this.minecraft.player.connection.getListedOnlinePlayers().size() > 1 || objective != null)) {
            this.tabList.setVisible(true);
            guiGraphicsExtractor.nextStratum();
            this.tabList.extractRenderState(guiGraphicsExtractor, guiGraphicsExtractor.guiWidth(), scoreboard, objective);
        } else {
            this.tabList.setVisible(false);
        }
    }

    private LivingEntity getPlayerVehicleWithHealth() {
        Player player = this.getCameraPlayer();
        if (player != null) {
            Entity entity = player.getVehicle();
            if (entity == null) {
                return null;
            }
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity)entity;
                return livingEntity;
            }
        }
        return null;
    }

    private void extractPlayerHealth(GuiGraphicsExtractor guiGraphicsExtractor) {
        Player player = this.getCameraPlayer();
        if (player == null) {
            return;
        }
        int n = Mth.ceil((float)player.getHealth());
        boolean bl = this.healthBlinkTime > (long)this.tickCount && (this.healthBlinkTime - (long)this.tickCount) / 3L % 2L == 1L;
        long l = Util.getMillis();
        if (n < this.lastHealth && player.invulnerableTime > 0) {
            this.lastHealthTime = l;
            this.healthBlinkTime = this.tickCount + 20;
        } else if (n > this.lastHealth && player.invulnerableTime > 0) {
            this.lastHealthTime = l;
            this.healthBlinkTime = this.tickCount + 10;
        }
        if (l - this.lastHealthTime > 1000L) {
            this.displayHealth = n;
            this.lastHealthTime = l;
        }
        this.lastHealth = n;
        int n2 = this.displayHealth;
        this.random.setSeed((long)(this.tickCount * 312871));
        int n3 = guiGraphicsExtractor.guiWidth() / 2 - 91;
        int n4 = guiGraphicsExtractor.guiWidth() / 2 + 91;
        int n5 = guiGraphicsExtractor.guiHeight() - 39;
        float f = Math.max((float)player.getAttributeValue(Attributes.MAX_HEALTH), (float)Math.max(n2, n));
        int n6 = Mth.ceil((float)player.getAbsorptionAmount());
        int n7 = Mth.ceil((float)((f + (float)n6) / 2.0f / 10.0f));
        int n8 = Math.max(10 - (n7 - 2), 3);
        int n9 = n5 - 10;
        int n10 = -1;
        if (player.hasEffect(MobEffects.REGENERATION)) {
            n10 = this.tickCount % Mth.ceil((float)(f + 5.0f));
        }
        Profiler.get().push("armor");
        int n11 = n3;
        int n12 = n8;
        int n13 = n7;
        int n14 = n5;
        Player player2 = player;
        Object object = guiGraphicsExtractor;
        this.wrapOperation$zpj000$fabric-rendering-v1$wrapArmorBar((GuiGraphicsExtractor)object, player2, n14, n13, n12, n11, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)6, (String)"[net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.world.entity.player.Player, int, int, int, int]");
            Object[] objectArray2 = objectArray;
            Hud.extractArmor((GuiGraphicsExtractor)objectArray[0], (Player)((Object)((Object)objectArray2[1])), (Integer)objectArray2[2], (Integer)objectArray2[3], (Integer)objectArray2[4], (Integer)objectArray2[5]);
            return null;
        });
        Profiler.get().popPush("health");
        boolean bl2 = bl;
        int n15 = n6;
        int n16 = n2;
        int n17 = n;
        float f2 = f;
        int n18 = n10;
        n11 = n8;
        n12 = n5;
        n13 = n3;
        Player player3 = player;
        player2 = guiGraphicsExtractor;
        object = this;
        this.wrapOperation$zpj000$fabric-rendering-v1$wrapHealthBar((Hud)object, (GuiGraphicsExtractor)player2, player3, n13, n12, n11, n18, f2, n17, n16, n15, bl2, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)12, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.world.entity.player.Player, int, int, int, int, float, int, int, int, boolean]");
            Object[] objectArray2 = objectArray;
            ((Hud)objectArray[0]).extractHearts((GuiGraphicsExtractor)objectArray2[1], (Player)((Object)((Object)objectArray2[2])), (Integer)objectArray2[3], (Integer)objectArray2[4], (Integer)objectArray2[5], (Integer)objectArray2[6], ((Float)objectArray2[7]).floatValue(), (Integer)objectArray2[8], (Integer)objectArray2[9], (Integer)objectArray2[10], (Boolean)objectArray2[11]);
            return null;
        });
        LivingEntity livingEntity = this.getPlayerVehicleWithHealth();
        int n19 = this.getVehicleMaxHearts(livingEntity);
        if (n19 == 0) {
            Profiler.get().popPush("food");
            n12 = n4;
            n13 = n5;
            player3 = player;
            player2 = guiGraphicsExtractor;
            object = this;
            this.wrapOperation$zpj000$fabric-rendering-v1$wrapFoodBar((Hud)object, (GuiGraphicsExtractor)player2, player3, n13, n12, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)5, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.world.entity.player.Player, int, int]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractFood((GuiGraphicsExtractor)objectArray2[1], (Player)((Object)((Object)objectArray2[2])), (Integer)objectArray2[3], (Integer)objectArray2[4]);
                return null;
            });
            n9 -= 10;
        }
        Profiler.get().popPush("air");
        n11 = n4;
        n12 = n9;
        n13 = n19;
        player3 = player;
        player2 = guiGraphicsExtractor;
        object = this;
        this.wrapOperation$zpj000$fabric-rendering-v1$wrapAirBar((Hud)object, (GuiGraphicsExtractor)player2, player3, n13, n12, n11, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)6, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.world.entity.player.Player, int, int, int]");
            Object[] objectArray2 = objectArray;
            ((Hud)objectArray[0]).extractAirBubbles((GuiGraphicsExtractor)objectArray2[1], (Player)((Object)((Object)objectArray2[2])), (Integer)objectArray2[3], (Integer)objectArray2[4], (Integer)objectArray2[5]);
            return null;
        });
        Profiler.get().pop();
    }

    private int getVisibleVehicleHeartRows(int n) {
        return (int)Math.ceil((double)n / 10.0);
    }

    public static Identifier getMobEffectSprite(Holder<MobEffect> holder) {
        return holder.unwrapKey().map(ResourceKey::identifier).map(identifier -> identifier.withPrefix("mob_effect/")).orElseGet(MissingTextureAtlasSprite::getLocation);
    }

    private void extractAirBubbles(GuiGraphicsExtractor guiGraphicsExtractor, Player player, int n, int n2, int n3) {
        int n4 = player.getMaxAirSupply();
        int n5 = Math.clamp((long)player.getAirSupply(), 0, n4);
        boolean bl = this.modifyExpressionValue$zce000$fabric-content-registries-v0$popTheBubbleForCustomFluids(player.isEyeInFluid(FluidTags.WATER), player);
        if (bl || n5 < n4) {
            boolean bl2;
            n2 = this.getAirBubbleYLine(n, n2);
            int n6 = Hud.getCurrentAirSupplyBubble(n5, n4, -2);
            int n7 = Hud.getCurrentAirSupplyBubble(n5, n4, 0);
            int n8 = 10 - Hud.getCurrentAirSupplyBubble(n5, n4, Hud.getEmptyBubbleDelayDuration(n5, bl));
            boolean bl3 = bl2 = n6 != n7;
            if (!bl) {
                this.lastBubblePopSoundPlayed = 0;
            }
            for (int i = 1; i <= 10; ++i) {
                int n9 = n3 - (i - 1) * 8 - 9;
                if (i <= n6) {
                    guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, AIR_SPRITE, n9, n2, 9, 9);
                    continue;
                }
                if (bl2 && i == n7 && bl) {
                    guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, AIR_POPPING_SPRITE, n9, n2, 9, 9);
                    this.playAirBubblePoppedSound(i, player, n8);
                    continue;
                }
                if (i <= 10 - n8) continue;
                int n10 = n8 == 10 && this.tickCount % 2 == 0 ? this.random.nextInt(2) : 0;
                guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, AIR_EMPTY_SPRITE, n9, n2 + n10, 9, 9);
            }
        }
    }

    private void extractHearts(GuiGraphicsExtractor guiGraphicsExtractor, Player player, int n, int n2, int n3, int n4, float f, int n5, int n6, int n7, boolean bl) {
        HeartType heartType = HeartType.forPlayer((Player)player);
        boolean bl2 = player.level().getLevelData().isHardcore();
        int n8 = Mth.ceil((double)((double)f / 2.0));
        int n9 = Mth.ceil((double)((double)n7 / 2.0));
        int n10 = n8 * 2;
        for (int i = n8 + n9 - 1; i >= 0; --i) {
            int n11;
            boolean bl3;
            int n12 = i / 10;
            int n13 = i % 10;
            int n14 = n + n13 * 8;
            int n15 = n2 - n12 * n3;
            if (n5 + n7 <= 4) {
                n15 += this.random.nextInt(2);
            }
            if (i < n8 && i == n4) {
                n15 -= 2;
            }
            this.extractHeart(guiGraphicsExtractor, HeartType.CONTAINER, n14, n15, bl2, bl, false);
            int n16 = i * 2;
            boolean bl4 = bl3 = i >= n8;
            if (bl3 && (n11 = n16 - n10) < n7) {
                boolean bl5 = n11 + 1 == n7;
                this.extractHeart(guiGraphicsExtractor, heartType == HeartType.WITHERED ? heartType : HeartType.ABSORBING, n14, n15, bl2, false, bl5);
            }
            if (bl && n16 < n6) {
                n11 = n16 + 1 == n6 ? 1 : 0;
                this.extractHeart(guiGraphicsExtractor, heartType, n14, n15, bl2, true, n11 != 0);
            }
            if (n16 >= n5) continue;
            n11 = n16 + 1 == n5 ? 1 : 0;
            this.extractHeart(guiGraphicsExtractor, heartType, n14, n15, bl2, false, n11 != 0);
        }
    }

    private void extractItemHotbar(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        float f;
        int n;
        int n2;
        int n3;
        Uw uw;
        UI uI;
        b b2 = new b(true);
        M7 m7 = _P.P();
        if (m7 != null && (uI = m7.l(Uw.class)) instanceof Uw && (uw = (Uw)uI).N()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        Player player = this.getCameraPlayer();
        if (player == null) {
            return;
        }
        ItemStack itemStack = player.getOffhandItem();
        HumanoidArm humanoidArm = player.getMainArm().getOpposite();
        int n4 = guiGraphicsExtractor.guiWidth() / 2;
        int n5 = 182;
        int n6 = 91;
        guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR_SPRITE, n4 - 91, guiGraphicsExtractor.guiHeight() - 22, 182, 22);
        int n7 = 23;
        int n8 = 24;
        int n9 = guiGraphicsExtractor.guiHeight() - 22 - 1;
        int n10 = n4 - 91 - 1 + player.getInventory().getSelectedSlot() * 20;
        Identifier identifier = HOTBAR_SELECTION_SPRITE;
        RenderPipeline renderPipeline = RenderPipelines.GUI_TEXTURED;
        GuiGraphicsExtractor guiGraphicsExtractor2 = guiGraphicsExtractor;
        Li.W(guiGraphicsExtractor2, this.minecraft.player, HOTBAR_SELECTION_SPRITE);
        if (!itemStack.isEmpty()) {
            if (humanoidArm == HumanoidArm.LEFT) {
                guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR_OFFHAND_LEFT_SPRITE, n4 - 91 - 29, guiGraphicsExtractor.guiHeight() - 23, 29, 24);
            } else {
                guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR_OFFHAND_RIGHT_SPRITE, n4 + 91, guiGraphicsExtractor.guiHeight() - 23, 29, 24);
            }
        }
        int n11 = 1;
        for (n3 = 0; n3 < 9; ++n3) {
            n2 = n4 - 90 + n3 * 20 + 2;
            n = guiGraphicsExtractor.guiHeight() - 16 - 3;
            this.extractSlot(guiGraphicsExtractor, n2, n, deltaTracker, player, player.getInventory().getItem(n3), n11++);
        }
        if (!itemStack.isEmpty()) {
            n3 = guiGraphicsExtractor.guiHeight() - 16 - 3;
            if (humanoidArm == HumanoidArm.LEFT) {
                this.extractSlot(guiGraphicsExtractor, n4 - 91 - 26, n3, deltaTracker, player, itemStack, n11++);
            } else {
                this.extractSlot(guiGraphicsExtractor, n4 + 91 + 10, n3, deltaTracker, player, itemStack, n11++);
            }
        }
        if (this.minecraft.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR && (f = this.minecraft.player.getAttackStrengthScale(0.0f)) < 1.0f) {
            n2 = guiGraphicsExtractor.guiHeight() - 20;
            n = n4 + 91 + 6;
            if (humanoidArm == HumanoidArm.RIGHT) {
                n = n4 - 91 - 22;
            }
            int n12 = (int)(f * 19.0f);
            guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR_ATTACK_INDICATOR_BACKGROUND_SPRITE, n, n2, 18, 18);
            guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR_ATTACK_INDICATOR_PROGRESS_SPRITE, 18, 18, 0, 18 - n12, n, n2 + 18 - n12, 18, n12);
        }
    }

    private void tickAutosaveIndicator() {
        IntegratedServer integratedServer = this.minecraft.getSingleplayerServer();
        boolean bl = integratedServer != null && integratedServer.isCurrentlySaving();
        this.lastAutosaveIndicatorValue = this.autosaveIndicatorValue;
        this.autosaveIndicatorValue = Mth.lerp((float)0.2f, (float)this.autosaveIndicatorValue, (float)(bl ? 1.0f : 0.0f));
    }

    private void updateVignetteBrightness(Entity entity) {
        BlockPos blockPos = BlockPos.containing((double)entity.getX(), (double)entity.getEyeY(), (double)entity.getZ());
        float f = Lightmap.getBrightness(entity.level().dimensionType(), entity.level().getMaxLocalRawBrightness(blockPos));
        float f2 = Mth.clamp((float)(1.0f - f), (float)0.0f, (float)1.0f);
        this.vignetteBrightness += (f2 - this.vignetteBrightness) * 0.01f;
    }

    public WaypointStyleManager getWaypointStyles() {
        return this.waypointStyles;
    }

    private void extractVehicleHealth(GuiGraphicsExtractor guiGraphicsExtractor) {
        LivingEntity livingEntity = this.getPlayerVehicleWithHealth();
        if (livingEntity == null) {
            return;
        }
        int n = this.getVehicleMaxHearts(livingEntity);
        if (n == 0) {
            return;
        }
        int n2 = (int)Math.ceil(livingEntity.getHealth());
        Profiler.get().popPush("mountHealth");
        int n3 = guiGraphicsExtractor.guiHeight() - 39;
        int n4 = guiGraphicsExtractor.guiWidth() / 2 + 91;
        int n5 = n3;
        int n6 = 0;
        while (n > 0) {
            int n7 = Math.min(n, 10);
            n -= n7;
            for (int i = 0; i < n7; ++i) {
                int n8 = n4 - i * 8 - 9;
                guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, HEART_VEHICLE_CONTAINER_SPRITE, n8, n5, 9, 9);
                if (i * 2 + 1 + n6 < n2) {
                    guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, HEART_VEHICLE_FULL_SPRITE, n8, n5, 9, 9);
                }
                if (i * 2 + 1 + n6 != n2) continue;
                guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, HEART_VEHICLE_HALF_SPRITE, n8, n5, 9, 9);
            }
            n5 -= 10;
            n6 += 20;
        }
    }

    private void extractFood(GuiGraphicsExtractor guiGraphicsExtractor, Player player, int n, int n2) {
        FoodData foodData = player.getFoodData();
        int n3 = foodData.getFoodLevel();
        for (int i = 0; i < 10; ++i) {
            Identifier identifier;
            Identifier identifier2;
            Identifier identifier3;
            int n4 = n;
            if (player.hasEffect(MobEffects.HUNGER)) {
                identifier3 = FOOD_EMPTY_HUNGER_SPRITE;
                identifier2 = FOOD_HALF_HUNGER_SPRITE;
                identifier = FOOD_FULL_HUNGER_SPRITE;
            } else {
                identifier3 = FOOD_EMPTY_SPRITE;
                identifier2 = FOOD_HALF_SPRITE;
                identifier = FOOD_FULL_SPRITE;
            }
            if (player.getFoodData().getSaturationLevel() <= 0.0f && this.tickCount % (n3 * 3 + 1) == 0) {
                n4 += this.random.nextInt(3) - 1;
            }
            int n5 = n2 - i * 8 - 9;
            guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, identifier3, n5, n4, 9, 9);
            if (i * 2 + 1 < n3) {
                guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, identifier, n5, n4, 9, 9);
            }
            if (i * 2 + 1 != n3) continue;
            guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, identifier2, n5, n4, 9, 9);
        }
    }

    public void setNowPlaying(Component component) {
        MutableComponent mutableComponent = Component.translatable((String)"record.nowPlaying", (Object[])new Object[]{component});
        this.setOverlayMessage(mutableComponent, true);
        this.minecraft.getNarrator().saySystemNow((Component)mutableComponent);
    }

    private boolean willPrioritizeJumpInfo() {
        return this.minecraft.player.getJumpRidingScale() > 0.0f || (Integer)Optionull.mapOrDefault((Object)this.minecraft.player.jumpableVehicle(), PlayerRideableJumping::getJumpCooldown, (Object)0) > 0;
    }
}
