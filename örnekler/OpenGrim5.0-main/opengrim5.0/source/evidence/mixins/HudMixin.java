 

















package grim.mixins;

import a.C0l;
import a.Cq;
import a.M7;
import a.Ms;
import a.Q8;
import a.TV;
import a.U5;
import a.UI;
import a.UR;
import a.Ue;
import a.Uw;
import com.google.common.collect.Ordering;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalRefImpl;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.datafixers.util.Pair;
import grim.mixin.Mixin;
import grim.modules.visuals.AntiBlind;
import java.util.Collection;
import java.util.Optional;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.impl.client.rendering.hud.HudElementRegistryImpl;
import net.fabricmc.fabric.impl.content.registry.fluid.EntityFluidInteractionRegistryImpl;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.TeamColor;

@Mixin(target = "net.minecraft.client.gui.Hud")
public abstract class HudMixin {
    
    
    
    private void wrapArmorBar(GuiGraphicsExtractor guiGraphicsExtractor2, Player player, int n, int n2, int n3, int n4, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.ARMOR_BAR).extractRenderState(guiGraphicsExtractor2, this.minecraft.getDeltaTracker(), (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{guiGraphicsExtractor, player, n, n2, n3, n4}));
    }

    
    
    private void wrapFoodBar(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, Player player, int n, int n2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.FOOD_BAR).extractRenderState(guiGraphicsExtractor2, this.minecraft.getDeltaTracker(), (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, player, n, n2}));
    }

    
    
    private void wrapPlayerList(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.PLAYER_LIST).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    
    private void wrapAirBar(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, Player player, int n, int n2, int n3, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.AIR_BAR).extractRenderState(guiGraphicsExtractor2, this.minecraft.getDeltaTracker(), (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, player, n, n2, n3}));
    }

    
    
    private void wrapHealthBar(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, Player player, int n, int n2, int n3, int n4, float f, int n5, int n6, int n7, boolean bl, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.HEALTH_BAR).extractRenderState(guiGraphicsExtractor2, this.minecraft.getDeltaTracker(), (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, player, n, n2, n3, n4, Float.valueOf(f), n5, n6, n7, bl}));
    }

    
    
    private void wrapChat(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.CHAT).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    
    private void wrapMiscOverlays(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.MISC_OVERLAYS).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    
    private void wrapDemoTimer(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.DEMO_TIMER).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    
    private void wrapSleepOverlay(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.SLEEP).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    
    private void wrapHotbar(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.HOTBAR).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    
    private void wrapCrosshair(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.CROSSHAIR).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    
    private void wrapSpectatorMenu(SpectatorGui spectatorGui, GuiGraphicsExtractor guiGraphicsExtractor2, Operation operation, DeltaTracker deltaTracker2) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.SPECTATOR_MENU).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{spectatorGui, guiGraphicsExtractor}));
    }

    
    
    private void wrapMountHealth(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, Operation operation, DeltaTracker deltaTracker2) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.MOUNT_HEALTH).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor}));
    }

    
    
    private void wrapHeldItemTooltip(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, Operation operation, DeltaTracker deltaTracker2) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.HELD_ITEM_TOOLTIP).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor}));
    }

    
    
    private void wrapOverlayMessage(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.OVERLAY_MESSAGE).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    
    private void wrapMobEffectOverlay(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.MOB_EFFECTS).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    
    private void wrapExperienceLevel(GuiGraphicsExtractor guiGraphicsExtractor2, Font font, int n, Operation operation, DeltaTracker deltaTracker2) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.EXPERIENCE_LEVEL).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{guiGraphicsExtractor, font, n}));
    }

    
    
    private void wrapTitleAndSubtitle(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.TITLE_AND_SUBTITLE).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    
    private void wrapExtractInfoBar(ContextualBar contextualBar, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.INFO_BAR).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{contextualBar, guiGraphicsExtractor, deltaTracker}));
    }

    
    
    private void wrapExtractSpectatorGui(SpectatorGui spectatorGui, GuiGraphicsExtractor guiGraphicsExtractor2, Operation operation, DeltaTracker deltaTracker2) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.SPECTATOR_TOOLTIP).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{spectatorGui, guiGraphicsExtractor}));
    }

    
    
    private void wrapBossHealthOverlay(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.BOSS_BAR).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    
    private void wrapScoreboardSidebar(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor2, DeltaTracker deltaTracker2, Operation operation) {
        HudElementRegistryImpl.getRoot((Identifier)VanillaHudElements.SCOREBOARD).extractRenderState(guiGraphicsExtractor2, deltaTracker2, (guiGraphicsExtractor, deltaTracker) -> operation.call(new Object[]{hud, guiGraphicsExtractor, deltaTracker}));
    }

    
    
    private boolean modifyPopTheBubbleForCustomFluids(boolean bl, Player player) {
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

    
    
    private void bridge127(SpectatorGui spectatorGui, GuiGraphicsExtractor guiGraphicsExtractor, Operation operation, LocalRef localRef) {
        this.wrapSpectatorMenu(spectatorGui, guiGraphicsExtractor, operation, (DeltaTracker)localRef.get());
    }

    
    private void bridge128(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor, Operation operation, LocalRef localRef) {
        this.wrapMountHealth(hud, guiGraphicsExtractor, operation, (DeltaTracker)localRef.get());
    }

    
    private void bridge131(SpectatorGui spectatorGui, GuiGraphicsExtractor guiGraphicsExtractor, Operation operation, LocalRef localRef) {
        this.wrapExtractSpectatorGui(spectatorGui, guiGraphicsExtractor, operation, (DeltaTracker)localRef.get());
    }

    
    private void bridge129(GuiGraphicsExtractor guiGraphicsExtractor, Font font, int n, Operation operation, LocalRef localRef) {
        this.wrapExperienceLevel(guiGraphicsExtractor, font, n, operation, (DeltaTracker)localRef.get());
    }

    
    private void bridge130(Hud hud, GuiGraphicsExtractor guiGraphicsExtractor, Operation operation, LocalRef localRef) {
        this.wrapHeldItemTooltip(hud, guiGraphicsExtractor, operation, (DeltaTracker)localRef.get());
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
            ItemStack itemStack = HookBridge.K(inventory);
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
            this.wrapMiscOverlays(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractCameraOverlays((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapCrosshair(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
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
            this.wrapMobEffectOverlay(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractEffects((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapBossHealthOverlay(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractBossOverlay((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
        }
        deltaTracker2 = deltaTracker;
        guiGraphicsExtractor2 = guiGraphicsExtractor;
        hud = this;
        this.wrapSleepOverlay(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
            Object[] objectArray2 = objectArray;
            ((Hud)objectArray[0]).extractSleepOverlay((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
            return null;
        });
        if (!this.isHidden) {
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapDemoTimer(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractDemoOverlay((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapScoreboardSidebar(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractScoreboardSidebar((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapOverlayMessage(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractOverlayMessage((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapTitleAndSubtitle(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractTitle((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapChat(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.client.DeltaTracker]");
                Object[] objectArray2 = objectArray;
                ((Hud)objectArray[0]).extractChat((GuiGraphicsExtractor)objectArray2[1], (DeltaTracker)objectArray2[2]);
                return null;
            });
            deltaTracker2 = deltaTracker;
            guiGraphicsExtractor2 = guiGraphicsExtractor;
            hud = this;
            this.wrapPlayerList(hud, guiGraphicsExtractor2, deltaTracker2, objectArray -> {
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

    
    public void setOverlayMessage(Component component, boolean bl) {
        CancellableEvent event = new CancellableEvent(true);
        if (TV.B((String)component.getString())) {
            UR uR;
            M7 m7 = GrimBridge.P();
            UR uR2 = uR = m7 == null ? null : (UR)m7.l(UR.class);
            if (uR != null && uR.M()) {
                event.setCancelled(true);
            }
        }
        if (event.isCancelled()) {
            return;
        }
        this.overlayMessageString = component;
        this.overlayMessageTime = 60;
        this.animateOverlayMessageColor = bl;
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
            this.bridge127((SpectatorGui)object, (GuiGraphicsExtractor)object2, operation, (LocalRef)localRefImpl);
            deltaTracker = (DeltaTracker)localRefImpl.dispose();
        } else {
            deltaTracker2 = deltaTracker;
            object2 = guiGraphicsExtractor;
            object = this;
            this.wrapHotbar((Hud)object, (GuiGraphicsExtractor)object2, deltaTracker2, objectArray -> {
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
        this.bridge128((Hud)object, (GuiGraphicsExtractor)object2, operation, (LocalRef)localRefImpl);
        deltaTracker = (DeltaTracker)localRefImpl.dispose();
        ContextualInfo contextualInfo = this.nextContextualInfoState();
        if (contextualInfo != this.contextualInfoBar.getFirst()) {
            this.contextualInfoBar = Pair.of((Object)contextualInfo, (Object)this.contextualInfoBars.get(contextualInfo).get());
        }
        deltaTracker2 = deltaTracker;
        object2 = guiGraphicsExtractor;
        object = (ContextualBar)this.contextualInfoBar.getSecond();
        this.wrapExtractInfoBar((ContextualBar)object, (GuiGraphicsExtractor)object2, deltaTracker2, objectArray -> {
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
            this.bridge129((GuiGraphicsExtractor)object, (Font)object2, n, operation2, (LocalRef)localRefImpl2);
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
            this.bridge130((Hud)object, (GuiGraphicsExtractor)object2, operation3, (LocalRef)localRefImpl3);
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
            this.bridge131((SpectatorGui)object, (GuiGraphicsExtractor)object2, operation4, (LocalRef)localRefImpl4);
            deltaTracker = (DeltaTracker)localRefImpl4.dispose();
        }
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
                    AntiBlind u_2 = (AntiBlind)GrimBridge.H(AntiBlind.class);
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
            AntiBlind u_3 = (AntiBlind)GrimBridge.H(AntiBlind.class);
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

    
    private void extractCrosshair(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        CancellableEvent event = new CancellableEvent(true);
        if (Cq.N() || this.minecraft.gui.screen() instanceof Q8 && !C0l.X()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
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

    
    private void extractEffects(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        Ue ue;
        UI uI;
        CancellableEvent event = new CancellableEvent(true);
        M7 m7 = GrimBridge.P();
        if (m7 != null && (uI = m7.l(Ue.class)) instanceof Ue && (ue = (Ue)uI).a()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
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

    
    private void extractScoreboardSidebar(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        Optional optional;
        U5 u5;
        UI uI;
        CancellableEvent event = new CancellableEvent(true);
        M7 m7 = GrimBridge.P();
        if (m7 != null && (uI = m7.l(U5.class)) instanceof U5 && (u5 = (U5)uI).E()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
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
        this.wrapArmorBar((GuiGraphicsExtractor)object, player2, n14, n13, n12, n11, objectArray -> {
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
        this.wrapHealthBar((Hud)object, (GuiGraphicsExtractor)player2, player3, n13, n12, n11, n18, f2, n17, n16, n15, bl2, objectArray -> {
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
            this.wrapFoodBar((Hud)object, (GuiGraphicsExtractor)player2, player3, n13, n12, objectArray -> {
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
        this.wrapAirBar((Hud)object, (GuiGraphicsExtractor)player2, player3, n13, n12, n11, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)6, (String)"[net.minecraft.client.gui.Hud, net.minecraft.client.gui.GuiGraphicsExtractor, net.minecraft.world.entity.player.Player, int, int, int]");
            Object[] objectArray2 = objectArray;
            ((Hud)objectArray[0]).extractAirBubbles((GuiGraphicsExtractor)objectArray2[1], (Player)((Object)((Object)objectArray2[2])), (Integer)objectArray2[3], (Integer)objectArray2[4], (Integer)objectArray2[5]);
            return null;
        });
        Profiler.get().pop();
    }

    
    private void extractAirBubbles(GuiGraphicsExtractor guiGraphicsExtractor, Player player, int n, int n2, int n3) {
        int n4 = player.getMaxAirSupply();
        int n5 = Math.clamp((long)player.getAirSupply(), 0, n4);
        boolean bl = this.modifyPopTheBubbleForCustomFluids(player.isEyeInFluid(FluidTags.WATER), player);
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

    
    private void extractItemHotbar(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker) {
        float f;
        int n;
        int n2;
        int n3;
        Uw uw;
        UI uI;
        CancellableEvent event = new CancellableEvent(true);
        M7 m7 = GrimBridge.P();
        if (m7 != null && (uI = m7.l(Uw.class)) instanceof Uw && (uw = (Uw)uI).N()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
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
        HookBridge.W(guiGraphicsExtractor2, this.minecraft.player, HOTBAR_SELECTION_SPRITE);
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

}
