package dev.tealaxdev.china.client.modules;

import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.managers.CrystalInteractionManager;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.managers.TaskScheduler;
import dev.tealaxdev.china.client.render.FeatureBoxRenderer;
import dev.tealaxdev.china.client.utils.LockUtils;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.utils.combat.BlockRaycastClassifier;
import dev.tealaxdev.china.client.utils.combat.BlockRaycastContext;
import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.utils.combat.EndCrystalState;
//#endif
import dev.tealaxdev.china.client.utils.combat.RaycastUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;


import dev.tealaxdev.china.client.events.StepHeightEvent;
import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.AbstractClientPlayerTickEvent;
import dev.tealaxdev.china.client.events.ItemUseEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.RotationRequestEvent;
import dev.tealaxdev.china.client.events.EventHandler;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.events.InputPressEvent;
//#endif
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.modules.combat.OffhandModule;
import dev.tealaxdev.china.client.modules.exploit.ChorusControlModule;
import dev.tealaxdev.china.client.modules.exploit.MultiTaskModule;
import dev.tealaxdev.china.client.modules.player.SpeedMineModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.AntiCheatRotationsChoice;
import dev.tealaxdev.china.client.settings.options.BlockSampleMode;

//#if MC_1_21_11
//#else
import dev.tealaxdev.china.mixin.KeyMappingAccessor;

//#endif
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
//#if MC_1_21_11
//#else
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
//#endif
import net.minecraft.client.player.LocalPlayer;
//#if MC_1_21_11
//#else
import net.minecraft.world.entity.player.Player;
//#endif
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
//#if MC_1_21_11
//#else
import net.minecraft.world.phys.shapes.VoxelShape;
//#endif

public abstract class PlacementModule extends Module {
   private static AntiCheatModule antiCheatModule;
   private static ChorusControlModule chorusControlModule;
   protected static MultiTaskModule multiTaskModule;
   protected final Setting<Integer> placementDelaySetting;
   protected final Setting<Integer> placementBptSetting;
   protected final Setting<Boolean> placementAirPlaceSetting;
   protected final Setting<Boolean> placementRaytraceSetting;
   protected final Setting<Boolean> placementRotateSetting;
   protected final Setting<Boolean> placementAttackSetting;
   protected final Setting<Boolean> placementAutoDisableSetting;
   protected final Setting<Boolean> placementJumpSetting;
   public final Setting<Boolean> placementChorusSetting;
   public final Setting<Boolean> placementPearlSetting;
   public final Setting<Boolean> placementRubberBandSetting;
   public final Setting<Boolean> placementHeightSetting;
//#if MC_1_21_11
//#else
   public final Setting<Boolean> placementPhaseSetting;
//#endif
   protected final Setting<Boolean> placementRenderSetting;
   protected final Setting<Color> placementFillSetting;
   protected final Setting<Color> placementOutlineSetting;
   protected final Setting<Float> placementLineWidthSetting;
   protected final Setting<Boolean> placementFadeSetting;
   protected final Setting<Float> placementFadeTimeSetting;
   private final ElapsedTimer placementTimer;
   private final ElapsedTimer attackTimer;
//#if MC_1_21_11
//#else
   private final ElapsedTimer crystalAttackRetryTimer;
   private int lastCrystalAttackEntityId;
//#endif
   private Vec3 lastPlacementHitPosition;
   private Direction placementDirection;
   private Entity pendingAttackEntity;
   private int placementsThisCycle;
   private int missingBlockAttempts;
   public double placementBaselineY;
   private boolean disableOnRespawn;
   private boolean ignoreMissingBlocks;
//#if MC_1_21_11
//#else
   private boolean phasedInBedrockOnEnable;
//#endif
   private boolean inventoryPrepared;
   private boolean batchCooldownActive;
   private boolean placedThisCycle;
   private boolean skipNextCycle;
   private volatile boolean tickPlacementActive;

   protected boolean disableForHeightChange() {
//#if MC_1_21_11
      if (!this.placementAutoDisableSetting.getValue() || !this.placementHeightSetting.getValue()) {
         return false;
      }
      if (ClientAccess.mc().player == null) {
//#else
      if (!this.placementAutoDisableSetting.getValue() || !this.placementHeightSetting.getValue()) {
         return false;
      }

      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
//#endif
         return false;
      }

//#if MC_1_21_11
      if (ClientAccess.mc().player.onGround()) {
//#else
      if (player.onGround()) {
//#endif
         return false;
      }

      double trackedHeight = ClientContext.playerStateTracker.getLastGroundedY();
//#if MC_1_21_11
      LocalPlayer playerForHeight = ClientAccess.mc().player;
      double heightDifference = trackedHeight - playerForHeight.getY();
//#else
      double heightDifference = trackedHeight - player.getY();
//#endif
      double absoluteHeightDifference = Math.abs(heightDifference);
      if (absoluteHeightDifference >= 2.0D) {
         this.setToggled(false);
         return true;
      }
      return false;
   }

   protected BlockPos getPlacementOrigin() {
      return PlayerStateUtils.getLocalRoundedBlockPosition();
   }

   protected boolean disableForJumpOrSleep() {
//#if MC_1_21_11
      if (ClientAccess.mc().player == null) {
         return false;
      }
      double heightSinceBaseline = ClientAccess.mc().player.getY() - this.placementBaselineY;
//#else
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return false;
      }

      double heightSinceBaseline = player.getY() - this.placementBaselineY;
//#endif

//#if MC_1_21_11
      if (ClientAccess.mc().player.onGround()) {
         LocalPlayer playerForBaseline = ClientAccess.mc().player;
         this.placementBaselineY = playerForBaseline.getY();
//#else
      if (player.onGround()) {
         this.placementBaselineY = player.getY();
//#endif
      }

//#if MC_1_21_11
      double currentY = ClientAccess.mc().player.getY();
//#else
      double currentY = player.getY();
//#endif
      double baselineY = this.placementBaselineY;
//#if MC_1_21_11
      boolean jumpOrSleepingResult = currentY > baselineY + 0.1D && heightSinceBaseline >= 0.4D;
//#else
      boolean movingUp = !player.onGround() && player.getDeltaMovement().y > 0.05D;
      boolean jumpPressed = player.input != null && player.input.keyPresses.jump();
      boolean jumpOrSleepingResult = currentY > baselineY + 0.1D && heightSinceBaseline >= 0.4D
         || (jumpPressed && !player.onGround())
         || movingUp;
//#endif
      if (!jumpOrSleepingResult) {
//#if MC_1_21_11
         jumpOrSleepingResult = ClientAccess.mc().player.isSleeping();
//#else
         jumpOrSleepingResult = player.isSleeping();
//#endif
      }

      if (this.placementAutoDisableSetting.getValue()
         && this.placementJumpSetting.getValue()
         && jumpOrSleepingResult) {
         this.setToggled(false);
         return true;
      }
      return false;
   }

//#if MC_1_21_11
//#else
   protected boolean isPhasedInBedrock(Player player) {
      if (player == null) {
         return false;
      }
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return false;
      }

      AABB bounds = player.getBoundingBox().deflate(0.05D);
      return BlockPos.betweenClosedStream(bounds).anyMatch(pos -> {
         BlockState state = level.getBlockState(pos);
         if (!state.is(Blocks.BEDROCK)) {
            return false;
         }
         VoxelShape shape = state.getCollisionShape(level, pos);
         return !shape.isEmpty() && bounds.intersects(shape.bounds().move(pos));
      });
   }

   protected boolean disableForBedrockPhase() {
      if (!this.placementAutoDisableSetting.getValue() || !this.placementPhaseSetting.getValue()) {
         return false;
      }

      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return false;
      }

      boolean currentlyPhased = this.isPhasedInBedrock(player);
      if (currentlyPhased) {
         if (this.phasedInBedrockOnEnable) {
            return false;
         }
         this.disable();
         return true;
      } else {
         this.phasedInBedrockOnEnable = false;
         return false;
      }
   }

//#endif
   protected boolean shouldDiscardAttackedCrystal() {
      return false;
   }

   protected boolean usesBatchRotations() {
      Setting<Boolean> movementSyncSettingRef = antiCheatModule.movementSyncSetting;

      if (movementSyncSettingRef.getValue()) {
         Setting<AntiCheatRotationsChoice> rotationModeSettingRef = antiCheatModule.rotationsSetting;
         if (rotationModeSettingRef.getValue() == AntiCheatRotationsChoice.SILENT) {
            return false;
         }
      }

      if (!this.placementRotateSetting.getValue()) {
         return false;
      }

      return this.placementBptSetting.getValue() > 1;
   }

   protected int getPlacementRotationPriority() {
      return 20;
   }

   protected InventoryUtils.SwapSlot findPlacementSwapSlot() {
      Item obsidianSnapshot = Items.OBSIDIAN;

      InventoryUtils.SwapSlot obsidianSlot = InventoryUtils.findSwapSlot(obsidianSnapshot, false);
      if (obsidianSlot.isFound()) {
         return obsidianSlot;
      }

      Predicate<ItemStack> blockPredicate = stack -> {
         if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return false;
         }

         if (blockItem.getBlock() == Blocks.ANVIL) {
            return false;
         }
         Block block = blockItem.getBlock();
         float explosionResistance = block.getExplosionResistance();

         return explosionResistance >= 600.0F;
      };

      return InventoryUtils.findSwapSlot(blockPredicate, false);
   }

   public PlacementModule(String name, String description, ModuleCategory category, String... aliases) {
      super(name, description, category, aliases);
      NumberSetting<Integer> delay = new NumberSetting<>("Delay", 50, 0, 250);
      NumberSetting<Integer> delayWithUnit = delay.withUnit("ms");
      this.placementDelaySetting = this.add(delayWithUnit);
      this.placementBptSetting = this.add(new NumberSetting<>(
         "BPT", 8, 1, 9
      ));
      this.placementAirPlaceSetting = this.add(new BooleanSetting("AirPlace", false));
      this.placementRaytraceSetting = this.add(new BooleanSetting("Raytrace", false));
      this.placementRotateSetting = this.add(new BooleanSetting("Rotate", false));
      this.placementAttackSetting = this.add(new BooleanSetting("Attack", true));
      this.placementAutoDisableSetting = this.add(new BooleanSetting("AutoDisable", false).markVisibilityDependency());
      BooleanSetting jump = new BooleanSetting("Jump", true);
      Setting<?>[] autoDisableDependency = new Setting<?>[]{this.placementAutoDisableSetting};
      this.placementJumpSetting = this.add(jump.dependsOn(autoDisableDependency));
      this.placementChorusSetting = this.add(new BooleanSetting("Chorus", false).dependsOn(this.placementAutoDisableSetting));
      this.placementPearlSetting = this.add(new BooleanSetting("Pearl", false).dependsOn(this.placementAutoDisableSetting));
      this.placementRubberBandSetting = this.add(new BooleanSetting("RubberBand", false).dependsOn(this.placementAutoDisableSetting));
      this.placementHeightSetting = this.add(new BooleanSetting("Height", false).dependsOn(this.placementAutoDisableSetting));
//#if MC_1_21_11
//#else
      this.placementPhaseSetting = this.add(new BooleanSetting("Phase", false).dependsOn(this.placementAutoDisableSetting));
//#endif
      this.placementRenderSetting = this.add(new BooleanSetting("Render", false).markVisibilityDependency());
      this.placementFillSetting = this.add(new ColorSetting("Fill", new Color(
         189, 153, 255, 8
      ), unused -> {
         Setting<Boolean> render = this.placementRenderSetting;

         return render.isExpanded();
      }));
      this.placementOutlineSetting = this.add(new ColorSetting("Outline", new Color(
         189, 153, 255, 91
      ), unused -> {
         Setting<Boolean> render = this.placementRenderSetting;

         return render.isExpanded();
      }));
      this.placementLineWidthSetting = this.add(new NumberSetting<>(
         "LineWidth", 1.0F, 0.1F, 3.0F
      ).dependsOn(this.placementRenderSetting));
      this.placementFadeSetting = this.add(new BooleanSetting("Fade", true).dependsOn(this.placementRenderSetting));
      NumberSetting<Float> fadeTime = new NumberSetting<>("FadeTime", 1.0F, 0.1F, 1.0F);
      fadeTime = fadeTime.withUnit("s");
      Setting<?>[] fadeDependencies = new Setting<?>[2];
      fadeDependencies[0] = this.placementRenderSetting;
      fadeDependencies[1] = this.placementFadeSetting;
      this.placementFadeTimeSetting = this.add(fadeTime.dependsOn(fadeDependencies));
      this.placementTimer = new ElapsedTimer();
      this.attackTimer = new ElapsedTimer();
//#if MC_1_21_11
//#else
      this.crystalAttackRetryTimer = new ElapsedTimer();
      this.lastCrystalAttackEntityId = -1;
//#endif
      FeatureBoxRenderer renderer = ClientContext.featureBoxRenderer;
      FeatureBoxRenderer.RenderConfiguration renderConfiguration = new FeatureBoxRenderer.RenderConfiguration(
         this, this.placementFillSetting, this.placementOutlineSetting, this.placementLineWidthSetting, this.placementFadeTimeSetting,
         () -> true, this.placementFadeSetting, 450
      );

      renderer.register(renderConfiguration);
   }

   public PlacementModule(String name, ModuleCategory category, String... aliases) {
      this(name, "", category, aliases);
   }

//#if MC_1_21_11
   static {
      antiCheatModule = (AntiCheatModule)ClientContext.getModule(AntiCheatModule.class);
      chorusControlModule = (ChorusControlModule)ClientContext.getModule(ChorusControlModule.class);
      multiTaskModule = (MultiTaskModule)ClientContext.getModule(MultiTaskModule.class);
   }

//#else
//#endif
   @Override
   public <S extends Setting<?>> S add(S setting) {
      if (!this.getSettings().contains(this.placementFadeTimeSetting)) {
         return super.add(setting);
      }
      List<Setting<?>> settingsRegistry = this.getSettings();
      settingsRegistry.add(this.getSettings().indexOf(this.placementAutoDisableSetting), setting);
      return setting;
   }

   @Override
   public void onEnable() {
      if (!this.isWorldUnavailable()) {
         LocalPlayer playerForHeight = ClientAccess.mc().player;

         this.placementBaselineY = playerForHeight.getY();
//#if MC_1_21_11
//#else
         this.phasedInBedrockOnEnable = this.isPhasedInBedrock(playerForHeight);
      } else {
         this.phasedInBedrockOnEnable = false;
//#endif
      }

      this.placementsThisCycle = 0;
      this.missingBlockAttempts = 0;
      this.skipNextCycle = false;
      // The scheduled clear can be dropped on disconnect; never start a
      // session with a stuck cooldown that caps the batch limit at 1.
      this.batchCooldownActive = false;
   }

//#if MC_1_21_11
//#else
   @Override
   public void onDisable() {
      this.phasedInBedrockOnEnable = false;
      this.batchCooldownActive = false;
   }

//#endif
   private int getPlacementBatchLimit() {
      if (!this.tickPlacementActive) {
         return 1;
      }

      if (this.usesBatchRotations()
         && this.batchCooldownActive) {
         return 1;
      }

      return this.placementBptSetting.getValue();
   }

   protected void setDisableOnRespawn(boolean enabled) {
      this.disableOnRespawn = enabled;
   }

   protected void deduplicatePlacementPositions(List positions) {
      if (positions != null && positions.size() > 1) {
         HashSet uniquePositions = new HashSet(positions);
         positions.clear();
         positions.addAll(uniquePositions);
      }
   }

   protected void runPlacementCycle() {
//#if MC_1_21_11
//#else
      if (this.disableForBedrockPhase()) {
         return;
      }
//#endif
      if (this.isWorldUnavailable()) {
         return;
      }
      this.placedThisCycle = false;
      if (this.skipNextCycle) {
         this.skipNextCycle = false;
         return;
      }
      if (OffhandModule.isRecentSwapWindowActive() || SpeedMineModule.isSwapPending()) {
         return;
      }

      if (ClientAccess.mc().player.isSpectator()) {
         return;
      }

      if (!ClientAccess.mc().player.isAlive()) {
         return;
      }

      if (ClientAccess.mc().player.isHandsBusy()) {
         return;
      }

      if (ClientAccess.mc().player.isSleeping()) {
         return;
      }

      if (multiTaskModule.shouldPauseModule(this)) {
         return;
      }
      ElapsedTimer placementTimerSnapshot = this.placementTimer;

      long delayMillis = (this.placementDelaySetting.getValue()).intValue();
      if (!placementTimerSnapshot.hasElapsed(delayMillis)) {
         return;
      }
      List candidates = this.getPlacementPositions();
      InventoryUtils.SwapSlot blockSlot = this.findPlacementSwapSlot();
      this.filterPlacementPositions(blockSlot, candidates);
      this.sortPlacementPositions(candidates);
      Runnable placementTask = () -> this.placePositions(candidates);
      try {
         LockUtils.runWithSharedLock(placementTask);
      } finally {
         // A throwing placement must not leave the counter at the batch limit:
         // every later cycle would then break before placing anything.
         this.placementsThisCycle = 0;
      }
   }

   protected boolean shouldSendBatchRotation() {
      if (!this.tickPlacementActive || !this.usesBatchRotations()) {
         return false;
      }

      if (!ClientAccess.mc().player.onGround()) {
         return false;
      }

      return ClientContext.playerStateTracker.getGroundedTicks() > 1 && !this.batchCooldownActive;
   }

   @EventHandler
   private void onItemStackFinishUsingItemEvent(
      ItemUseEvent.BeforeFinish event
   ) {
      ItemStack finishedStack = event.getStack();

      if (finishedStack.getItem() != Items.CHORUS_FRUIT) {
         return;
      }

      if (ClientAccess.mc().player.isShiftKeyDown()) {
         return;
      }

      if (chorusControlModule.isToggled()) {
         return;
      }

//#if MC_1_21_11
      if (this.placementChorusSetting.getValue()) {
//#else
      if (this.placementAutoDisableSetting.getValue() && this.placementChorusSetting.getValue()) {
//#endif
         this.disable();
      } else {
         this.skipNextCycle = true;
      }
   }

//#if MC_1_21_11
   @EventHandler
   private void onInboundPacket(
      PacketEvent.Receive event
   ) {
      // Receive is dispatched off the client thread. During login/logout the
      // packet can arrive before the player/level exist; every placement
      // helper below dereferences both, so bail out before touching them.
      if (this.isWorldUnavailable()) {
         return;
      }
      if (this.placementAttackSetting.getValue() && event.getPacket() instanceof ClientboundAddEntityPacket spawnPacket) {
         if (spawnPacket.getType() == EntityType.END_CRYSTAL && this.shouldHandleCrystalSpawn()) {
            // PacketEvent.Receive is posted from the Netty channel thread
            // (ConnectionMixin.channelRead0). Everything below reads chunks,
            // entities, inventory and render state, so it must run on the
            // client thread - same as the 26.1.2 handler further down.
            if (!ClientAccess.mc().isSameThread()) {
               ClientAccess.mc().execute(() -> this.onInboundPacket(event));
               return;
            }
            if (OffhandModule.isRecentSwapWindowActive()) {
               return;
            }
//#else
   private void handleCrystalSpawn(ClientboundAddEntityPacket spawnPacket) {
      if (this.isWorldUnavailable() || !this.isToggled() || !this.placementAttackSetting.getValue() || !this.shouldHandleCrystalSpawn()) {
         return;
      }
      if (OffhandModule.isRecentSwapWindowActive()) {
         return;
      }
//#endif

//#if MC_1_21_11
            if (multiTaskModule.shouldPauseModule(this)) {
               return;
            }
//#else
      if (multiTaskModule.shouldPauseModule(this)) {
         return;
      }
//#endif

//#if MC_1_21_11
            if (RotationManager.isMovementSyncEnabled()) {
               return;
            }
//#else
      if (RotationManager.isMovementSyncEnabled()) {
         return;
      }
//#endif

//#if MC_1_21_11
            Vec3 spawnPositionSnapshot = new Vec3(spawnPacket.getX(), spawnPacket.getY(), spawnPacket.getZ());
//#else
      Vec3 spawnPositionSnapshot = new Vec3(spawnPacket.getX(), spawnPacket.getY(), spawnPacket.getZ());
//#endif

//#if MC_1_21_11
            AABB spawnBounds = AABB.ofSize(spawnPositionSnapshot, 2.0D, 2.0D, 2.0D);
            AABB crystalBounds = spawnBounds.move(0.0D, 1.0D, 0.0D);
            List candidates = this.getPlacementPositions();
            this.filterPlacementPositions(this.findPlacementSwapSlot(), candidates);
            Iterator candidateIterator = candidates.iterator();
//#else
      AABB spawnBounds = AABB.ofSize(spawnPositionSnapshot, 2.0D, 2.0D, 2.0D);
      AABB crystalBounds = spawnBounds.move(0.0D, 1.0D, 0.0D);
      List candidates = this.getPlacementPositions();
      this.filterPlacementPositions(this.findPlacementSwapSlot(), candidates);
      Iterator candidateIterator = candidates.iterator();
//#endif

//#if MC_1_21_11
            while (candidateIterator.hasNext()) {
               BlockPos candidatePos = (BlockPos)candidateIterator.next();
//#else
      while (candidateIterator.hasNext()) {
         BlockPos candidatePos = (BlockPos)candidateIterator.next();
//#endif

//#if MC_1_21_11
               if (BoundingBoxUtils.intersectsBlock(crystalBounds, candidatePos)) {
                  CrystalInteractionManager attackManagerSnapshot = ClientContext.crystalInteractionManager;
                  int packetEntityId = spawnPacket.getId();
//#else
         if (BoundingBoxUtils.intersectsBlock(crystalBounds, candidatePos)) {
            CrystalInteractionManager attackManagerSnapshot = ClientContext.crystalInteractionManager;
            int packetEntityId = spawnPacket.getId();
//#endif

//#if MC_1_21_11
                  if (!attackManagerSnapshot.attackEntity(packetEntityId, true)) {
                     return;
                  }
                  break;
               }
//#else
            if (!attackManagerSnapshot.attackEntity(packetEntityId, true)) {
               return;
//#endif
            }
//#if MC_1_21_11
//#else
            this.lastCrystalAttackEntityId = packetEntityId;
            this.crystalAttackRetryTimer.reset();
            break;
         }
      }
//#endif

//#if MC_1_21_11
            Runnable placementTask = this.createInstantPlacementTask(candidates);
//#else
      Runnable placementTask = this.createInstantPlacementTask(candidates);

      LockUtils.runWithSharedLock(placementTask);
   }

   @EventHandler
   private void onInboundPacket(
      PacketEvent.Receive event
   ) {
      // Same lifecycle window as the 1.21.11 handler: no player/level means
      // there is no placement to compute and every helper below would NPE.
      if (this.isWorldUnavailable()) {
         return;
      }
      if (this.placementAttackSetting.getValue() && event.getPacket() instanceof ClientboundAddEntityPacket spawnPacket) {
         if (spawnPacket.getType() == EntityType.END_CRYSTAL && this.shouldHandleCrystalSpawn()) {
            // PacketEvent.Receive is dispatched from the Netty channel thread.
            // Placement reads chunks, entities, inventory and render state, so
            // it has to run on the client thread or it can corrupt those
            // structures while the main thread is using them.
            Minecraft minecraft = ClientAccess.mc();
            if (!minecraft.isSameThread()) {
               minecraft.execute(() -> this.handleCrystalSpawn(spawnPacket));
               return;
            }
//#endif

//#if MC_1_21_11
            LockUtils.runWithSharedLock(placementTask);
//#else
            this.handleCrystalSpawn(spawnPacket);
//#endif
         }
      }

      if (event.getPacket() instanceof ClientboundPlayerPositionPacket correctionPacket) {
//#if MC_1_21_11
         if (ClientAccess.mc().player == null) {
            return;
         }
//#else
         LocalPlayer player = ClientAccess.mc().player;
         if (player == null) {
            return;
         }
//#endif
         PositionMoveRotation positionChange = correctionPacket.change();
         Vec3 serverPosition = positionChange.position();
         this.placementBaselineY = serverPosition.y();

//#if MC_1_21_11
         Vec3 playerPositionSnapshot = ClientAccess.mc().player.position();
//#else
         Vec3 playerPositionSnapshot = player.position();
//#endif
         PositionMoveRotation distanceChange = correctionPacket.change();
         Vec3 correctedPosition = distanceChange.position();
         double correctionDistanceSquared = playerPositionSnapshot.distanceToSqr(correctedPosition);

         if (correctionDistanceSquared >= 1.0D) {
//#if MC_1_21_11
            if (this.placementRubberBandSetting.getValue()) {
//#else
            if (this.placementAutoDisableSetting.getValue()
               && this.placementRubberBandSetting.getValue()) {
//#endif
               this.disable();
               return;
            }
         }
      }

      if (event.getPacket() instanceof ClientboundRespawnPacket
         && this.disableOnRespawn) {
         this.disable();
      }

      if (event.getPacket() instanceof ClientboundOpenScreenPacket openScreenPacket) {
         if (!this.placementTimer.hasElapsed(100L)) {
            PacketSender.send(new ServerboundContainerClosePacket(openScreenPacket.getContainerId()));
            event.cancel();
         }
      }
   }

   protected boolean sendBatchRotation(
      BlockPos currentPos, BlockPos nextPos, PlacementModule.PlacementAngles currentAngles, PlacementModule.PlacementAngles previousAngles
   ) {
      if (previousAngles != null) {
         if (previousAngles.intersectsBlock(currentPos)) {
            return false;
         }
      }

      if (currentPos.equals(nextPos)) {
         PlacementModule.PlacementAngles playerAngles = new PlacementModule.PlacementAngles(
            ClientAccess.mc().player.getYRot(), ClientAccess.mc().player.getXRot()
         );
         if (playerAngles.intersectsBlock(currentPos)) {
            return false;
         }
      }

      double playerX = ClientAccess.mc().player.getX();

      double playerY = ClientAccess.mc().player.getY();

      double playerZ = ClientAccess.mc().player.getZ();
      float angleYaw = currentAngles.yaw();
      float anglePitch = currentAngles.pitch();

      boolean onGround = ClientAccess.mc().player.onGround();
      PacketSender.sendPositionRotation(
         playerX, playerY, playerZ, angleYaw, anglePitch, onGround
      );
      return true;
   }


   private boolean tryPlaceAtHit(BlockPos blockPos, Vec3 hitPosition, ItemStack stack, InteractionHand hand) {
      Direction directionSnapshot = this.placementDirection;

      boolean airPlaceFlag = this.placementAirPlaceSetting.getValue();

      return BlockInteractionUtils.placeBlockIgnoringCrystals(blockPos, hitPosition, directionSnapshot, airPlaceFlag, hand, stack);
   }

   protected void onPlacementAttempt(BlockPos blockPos, boolean placementFailed) {
   }

   protected void sortPlacementPositions(List positions) {
      if (this.getPlacementBatchLimit() > 1) {
         positions.sort(Comparator.comparing((Function<BlockPos, Integer>)sortPos -> {
                  boolean strictDirection = BlockInteractionUtils.isStrictDirectionEnabled();

                  int sortKey = BlockInteractionUtils.findSupportDirection(sortPos, strictDirection)
                        != null
                     ? -1
                     : 1;
                  return sortKey;
               }));
      }

      if (!this.tickPlacementActive) {
         positions.sort(Comparator.comparing((Function<BlockPos, Float>)sortPos -> {
                  float targetYaw = RotationManager.getRotationsToBlock(
                     sortPos
                  )[0];

                  float packetYaw = ClientContext.playerStateTracker.getPacketRotations()[0];
                  float yawDifference = Mth.degreesDifferenceAbs(targetYaw, packetYaw);
                  return yawDifference;
               }));
      }
   }

   @EventHandler(priority = 100)
   private void onPlacementTick(RotationRequestEvent event) {
      this.lastPlacementHitPosition = null;
      this.pendingAttackEntity = null;
      this.tickPlacementActive = true;
      this.runPlacementCycle();
      this.tickPlacementActive = false;
   }

   @EventHandler
   private void onAbstractClientPlayerTickEvent(AbstractClientPlayerTickEvent event) {
      this.disableForJumpOrSleep();

      this.disableForHeightChange();
//#if MC_1_21_11
//#else

      this.disableForBedrockPhase();
//#endif
   }

   @EventHandler
//#if MC_1_21_11
//#else
   private void onJumpKeyPress(InputPressEvent event) {
      if (!this.placementAutoDisableSetting.getValue()
         || !this.placementJumpSetting.getValue()
         || event.isMouse()
         || ClientAccess.mc().screen != null) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || !player.onGround()) {
         return;
      }
      var jumpKey = ((KeyMappingAccessor)ClientAccess.mc().options.keyJump).getKey();
      if (jumpKey.getValue() != event.getCode()) {
         return;
      }
      this.setToggled(false);
   }

   @EventHandler
//#endif
   private void onStepHeight(StepHeightEvent event) {
//#if MC_1_21_11
      if (event.getStage() == EventStage.Post && event.getHeight() > MathConstants.ONE_HALF) {
         if (this.placementAutoDisableSetting.getValue() && this.placementJumpSetting.getValue()) {
            this.disable();
         }
//#else
      if (event.getStage() == EventStage.Post
         && event.getHeight() > MathConstants.ONE_HALF
         && this.placementAutoDisableSetting.getValue()
         && this.placementJumpSetting.getValue()) {
         this.disable();
//#endif
      }
   }

   protected void filterPlacementPositions(InventoryUtils.SwapSlot blockSlot, List candidates) {
      if (this.isWorldUnavailable()) {
         // Never keep candidates that cannot be validated or placed.
         candidates.clear();
         return;
      }
      this.deduplicatePlacementPositions(candidates);
      ArrayList rejectedPositions = new ArrayList();
      Block placementBlock = null;
      if (blockSlot.isFound()) {
         ItemStack placementStack = blockSlot.getStack();

         if (placementStack.getItem() instanceof BlockItem blockItem) {
            placementBlock = blockItem.getBlock();
         }
      }

      Iterator candidateIterator = candidates.iterator();

      while (candidateIterator.hasNext()) {
         BlockPos candidatePos = (BlockPos)candidateIterator.next();

         Vec3 eyeSnapshot = ClientAccess.mc().player.getEyePosition();

         Vec3 blockCenter = candidatePos.getCenter();
         double squaredDistance = eyeSnapshot.distanceToSqr(blockCenter);

         boolean allowAttack = this.placementAttackSetting.getValue();

         if (BlockInteractionUtils.canPlaceBlock(candidatePos, placementBlock, true, allowAttack) && squaredDistance <= 36.0D) {
            continue;
         }

         rejectedPositions.add(candidatePos);
      }

      candidateIterator = rejectedPositions.iterator();

      while (candidateIterator.hasNext()) {
         candidates.remove(((BlockPos)candidateIterator.next()));
      }
   }

   protected void placePositions(List positions) {
      if (this.isWorldUnavailable()) {
         return;
      }
//#if MC_1_21_11
//#else
      // Crystals blocking a target position must be destroyed first; the
      // attack pass also removes those positions so no block is placed into
      // the crystal.
      this.attackCrystalsAtPositions(positions);
//#endif
      if (positions.isEmpty()) {
         return;
      }

//#if MC_1_21_11
      this.attackCrystalsAtPositions(positions);
//#else
//#endif
      int previousSlot = ClientAccess.mc().player.getInventory().getSelectedSlot();
      InventoryUtils.SwapSlot blockSlot = this.findPlacementSwapSlot();
      PlacementModule.PlacementAngles previousAngles = null;
      boolean retryPlacement = true;
      HashSet placedPositions = new HashSet();

//#if MC_1_21_11
      try {
      while (retryPlacement) {
         retryPlacement = false;
         Iterator positionIterator = positions.iterator();
//#else
      try {
         while (retryPlacement) {
            retryPlacement = false;
            Iterator positionIterator = positions.iterator();
//#endif

//#if MC_1_21_11
         while (positionIterator.hasNext()) {
            BlockPos blockPos = (BlockPos)positionIterator.next();
//#else
            while (positionIterator.hasNext()) {
               BlockPos blockPos = (BlockPos)positionIterator.next();
//#endif

//#if MC_1_21_11
            if (ClientContext.swingManager.isCrystalPlacementLimited()) {
               break;
            }
//#else
               if (ClientContext.swingManager.isCrystalPlacementLimited()) {
                  break;
               }
//#endif

//#if MC_1_21_11
            if (!this.checkPlacementSwapSlot(blockSlot)) {
               break;
            }
//#else
               if (!this.checkPlacementSwapSlot(blockSlot)) {
                  break;
               }
//#endif

//#if MC_1_21_11
            if (this.placementsThisCycle >= this.getPlacementBatchLimit()) {
               break;
            }
//#else
               if (this.placementsThisCycle >= this.getPlacementBatchLimit()) {
                  break;
               }
//#endif

//#if MC_1_21_11
            if (placedPositions.contains(blockPos)) {
               continue;
            }
//#else
               if (placedPositions.contains(blockPos)) {
                  continue;
               }
//#endif

//#if MC_1_21_11
            PlacementModule.PlacementResult placementResult = this.placeBlock(
               blockSlot, blockPos
            );
            if (!placementResult.success()) {
               continue;
            }
            ClientContext.swingManager.tryTrackCrystalPlacement(blockPos);
            placedPositions.add(blockPos);
            this.missingBlockAttempts = 0;
//#else
               PlacementModule.PlacementResult placementResult = this.placeBlock(
                  blockSlot, blockPos
               );
               if (!placementResult.success()) {
                  continue;
               }
               ClientContext.swingManager.tryTrackCrystalPlacement(blockPos);
               placedPositions.add(blockPos);
               this.missingBlockAttempts = 0;
//#endif

//#if MC_1_21_11
            retryPlacement = antiCheatModule.isPaperPlacement();
            int currentIndex = positions.indexOf(blockPos);
            boolean hasNextPosition = currentIndex >= 0 && currentIndex + 1 < positions.size();
            if (hasNextPosition && this.shouldSendBatchRotation()) {
               BlockPos nextBlockPos = (BlockPos)positions.get(currentIndex + 1);
               PlacementModule.PlacementAngles currentAnglesSnapshot = placementResult.angles();
//#else
               retryPlacement = antiCheatModule.isPaperPlacement();
               int currentIndex = positions.indexOf(blockPos);
               boolean hasNextPosition = currentIndex >= 0 && currentIndex + 1 < positions.size();
               if (hasNextPosition && this.shouldSendBatchRotation()) {
                  BlockPos nextBlockPos = (BlockPos)positions.get(currentIndex + 1);
                  PlacementModule.PlacementAngles currentAnglesSnapshot = placementResult.angles();
//#endif

//#if MC_1_21_11
               if (this.sendBatchRotation(
                  blockPos, nextBlockPos, currentAnglesSnapshot, previousAngles
               )) {
                  previousAngles = placementResult.angles();
//#else
                  if (this.sendBatchRotation(
                     blockPos, nextBlockPos, currentAnglesSnapshot, previousAngles
                  )) {
                     previousAngles = placementResult.angles();
                  }
//#endif
               }
            }
         }
//#if MC_1_21_11
      }
      } finally {
         if (this.inventoryPrepared) {
            InventoryUtils.swapBack(previousSlot, blockSlot);
            this.inventoryPrepared = false;
         }
//#else
      } finally {
         // Never leave the obsidian selected if a placement throws. A stale
         // inventoryPrepared flag would make every later cycle place with
         // whatever item the player happens to hold.
         if (this.inventoryPrepared) {
            InventoryUtils.swapBack(previousSlot, blockSlot);
            this.inventoryPrepared = false;
         }
//#endif
      }

      if (!this.batchCooldownActive) {
         this.batchCooldownActive = true;
         TaskScheduler cooldownScheduler = ClientContext.taskScheduler;
         Runnable clearBatchCooldown = () -> this.batchCooldownActive = false;

         cooldownScheduler.scheduleRotationTask(clearBatchCooldown, 1);
      }
//#if MC_1_21_11

      if (this.inventoryPrepared) {
         InventoryUtils.swapBack(previousSlot, blockSlot);
         this.inventoryPrepared = false;
      }
//#else
//#endif
   }

   private PlacementModule.PlacementResult placeBlock(InventoryUtils.SwapSlot blockSlot, BlockPos blockPos) {
      if (OffhandModule.isRecentSwapWindowActive()) {
         return PlacementModule.PlacementResult.FAILED;
      }

      boolean strictDirection = BlockInteractionUtils.isStrictDirectionEnabled();

      Boolean raytraceEnabled = this.placementRaytraceSetting.getValue();

      this.placementDirection = BlockInteractionUtils.findSupportDirection(
         blockPos, strictDirection, raytraceEnabled
      );
      if (this.placementDirection == null) {
         if (!this.placementAirPlaceSetting.getValue()) {
            return PlacementModule.PlacementResult.FAILED;
         }
      }

      Vec3 blockCenterSnapshot = blockPos.getCenter();
      Direction rotationDirection = this.placementDirection;
      float[] rotations = RotationManager.getRotationsToFace(blockCenterSnapshot, rotationDirection);

      boolean raytraceRequired = this.placementRaytraceSetting.getValue();
      Vec3 hitPosition = null;
      if (this.placementDirection != null) {
         BlockSampleMode hitPointSamplerSnapshot = BlockSampleMode.X8;

         BlockPos neighborPositionSnapshot = blockPos.relative(this.placementDirection);

         Direction oppositeFace = this.placementDirection.getOpposite();
         Stream<Vec3> visibleHitPoints = hitPointSamplerSnapshot.sampleFace(neighborPositionSnapshot, oppositeFace).stream()
            .map((Function<Vec3, Vec3>)samplePoint -> new Vec3(
               Math.round(samplePoint.x), Math.round(samplePoint.y), Math.round(samplePoint.z)
            ))
            .filter((Predicate<Vec3>)samplePoint -> {
               Vec3 eyePosition = ClientAccess.mc().player.getEyePosition();

               BlockPos neighborForVisibility = blockPos.relative(this.placementDirection);

               Direction oppositeForVisibility = this.placementDirection.getOpposite();
               return WorldUtils.canSee(eyePosition, samplePoint, neighborForVisibility, oppositeForVisibility);
            });
         Comparator<Vec3> hitDistanceOrder = Comparator.comparing((Function<Vec3, Double>)samplePoint -> {
            Vec3 eyePosition = ClientAccess.mc().player.getEyePosition();
            double squaredDistance = eyePosition.distanceToSqr(samplePoint);
            return squaredDistance;
         });
         Optional<Vec3> hitPointOptional = visibleHitPoints.min(hitDistanceOrder);
         hitPosition = hitPointOptional.orElse(null);
         if (hitPosition != null) {
            raytraceRequired = false;
         }
      } else {
         raytraceRequired &= !WorldUtils.canSeeBlock(blockPos);
      }

      boolean placementFailed = true;
      if (!this.inventoryPrepared) {
         InventoryUtils.swapTo(blockSlot);

         this.inventoryPrepared = true;
      }

      // Ask for the rotation before the interaction packet goes out. Silent
      // rotations are written to the wire immediately, so the server validates
      // the placement against a rotation it has already received instead of the
      // previous tick's one (which made the first attempt at every position miss).
      if (!raytraceRequired) {
         this.requestPlacementRotation(rotations);
      }

      if (!raytraceRequired && this.tryPlaceAtHit(blockPos, hitPosition, blockSlot.getStack(), blockSlot.hand())) {
         if (RotationManager.isMovementSyncEnabled()) {
            if (antiCheatModule.is2b2tEnabled()) {
               double yawBeforeJitter = rotations[0];
               double yawRandom = Math.random();

               rotations[0] = (float)(yawBeforeJitter + yawRandom * 0.009999999776482582D);
               double pitchBeforeJitter = rotations[1];
               double pitchRandom = Math.random();

               rotations[1] = (float)(pitchBeforeJitter + pitchRandom * 0.009999999776482582D);
            }
         }

         this.placementTimer.reset();

         if (this.placementRenderSetting.getValue()) {
            ClientContext.featureBoxRenderer.addBox(this, blockPos);
         }

         this.lastPlacementHitPosition = blockPos.getCenter();
         if (this.placementDirection != null) {
            double aimPointOffset = MathConstants.ONE_HALF;
            Direction aimPointDirection = this.placementDirection;
            Vec3 aimPointSnapshot = this.lastPlacementHitPosition;
            this.lastPlacementHitPosition = aimPointSnapshot.relative(aimPointDirection, aimPointOffset);
         }

         this.placementsThisCycle = this.placementsThisCycle
            + 1;
         this.placedThisCycle = true;
         placementFailed = false;
      }

      this.onPlacementAttempt(blockPos, placementFailed);
      return new PlacementModule.PlacementResult(
         !placementFailed, new PlacementModule.PlacementAngles(rotations[0], rotations[1])
      );
   }

   private void requestPlacementRotation(float[] rotations) {
      if (!this.placementRotateSetting.getValue() || !this.tickPlacementActive) {
         return;
      }
      RotationManager rotationManagerSnapshot = ClientContext.rotationManager;
      if (rotationManagerSnapshot == null) {
         return;
      }
      int rotationPriority = this.getPlacementRotationPriority();
      rotationManagerSnapshot.requestRotation(rotations, rotationPriority);
   }

   /**
    * Crystal-spawn placements run outside the rotation tick. Give them the
    * batch limit and rotation handling of a normal cycle instead of the
    * single-block cap, and do not steal the block budget from the main cycle.
    *
    * @param candidates Filtered placement positions
    * @return Task that performs the instant placement
    */
   private Runnable createInstantPlacementTask(List candidates) {
      return () -> {
         int previousPlacements = this.placementsThisCycle;
         boolean previousTickPlacement = this.tickPlacementActive;
         this.placementsThisCycle = 0;
         this.tickPlacementActive = true;
         try {
            this.placePositions(candidates);
         } finally {
            this.placementsThisCycle = previousPlacements;
            this.tickPlacementActive = previousTickPlacement;
         }
      };
   }

   public abstract List getPlacementPositions();

   protected void breakInstantlyMineableBlock(BlockPos blockPos) {
      BlockState blockState = ClientAccess.mc().level.getBlockState(blockPos);
      if (blockState.canBeReplaced()) {
         return;
      }

      if (ClientAccess.mc().level.getBlockState(blockPos).getDestroySpeed(ClientAccess.mc().level, blockPos)
         == 0.0F) {
         PacketSender.send(new ServerboundPlayerActionPacket(Action.START_DESTROY_BLOCK, blockPos, Direction.DOWN));
         PacketSender.send(new ServerboundPlayerActionPacket(Action.STOP_DESTROY_BLOCK, blockPos, Direction.DOWN));
      }
   }

   protected boolean checkPlacementSwapSlot(InventoryUtils.SwapSlot blockSlot) {
      boolean slotUsable = false;
      if (blockSlot.isFound()) {
         ItemStack stack = blockSlot.getStack();
         slotUsable = !stack.isEmpty();
      }
      if (!slotUsable) {
         this.missingBlockAttempts++;
      }

      if (this.missingBlockAttempts >= 30
         && !this.ignoreMissingBlocks) {
         this.missingBlockAttempts = 0;
         String moduleName = this.getName();
         MutableComponent nameComponentSnapshot = Component.literal(moduleName);

         MutableComponent warningText = nameComponentSnapshot.append(" is out of blocks!");

         ChatUtils.printChat(warningText, ChatUtils.createSignature(-2), ChatUtils.MessagePriority.HIGH);

         this.placementsThisCycle = 1337;
         this.disable();
         slotUsable = false;
      }

      return slotUsable;
   }

   protected boolean shouldAttackCrystalAt(BlockPos position) {
      return true;
   }

   /**
    * Finds the end crystal whose bounding box intersects the given block
    * position. Shared by both attack paths so a module can veto a position
    * before any crystal there is attacked.
    *
    * @param position Block position to test
    * @return The intersecting crystal, or null
    */
   protected EndCrystal findCrystalAtPosition(BlockPos position) {
      var level = ClientAccess.mc().level;
      if (level == null) {
         return null;
      }
      AABB blockBounds = new AABB(position);
      for (Entity entity : level.entitiesForRendering()) {
         if (entity instanceof EndCrystal crystal && crystal.getBoundingBox().intersects(blockBounds)) {
            return crystal;
         }
      }
      return null;
   }

   protected void attackCrystalsAtPositions(List positions) {
//#if MC_1_21_11
      if (ClientAccess.mc().player == null) {
         return;
      }
      Iterator positionIterator = positions.iterator();
//#else
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return;
      }
//#endif

//#if MC_1_21_11
      while (positionIterator.hasNext()) {
         BlockPos blockPos = (BlockPos)positionIterator.next();
//#else
      // Find every target position that currently contains an end crystal.
      // Those positions are removed from the placement list even while the
      // attack timer is cooling down: a block can never be placed inside a
      // crystal, and the crystal has to be destroyed instead.
      ArrayList<BlockPos> crystalPositions = new ArrayList<>();
      EndCrystal nearestCrystal = null;
      double nearestDistance = Double.MAX_VALUE;
      Vec3 eyePosition = player.getEyePosition();
//#endif

//#if MC_1_21_11
         if (!this.placementAttackSetting.getValue()) {
//#else
      for (Object rawPosition : positions) {
         BlockPos blockPos = (BlockPos)rawPosition;
         EndCrystal crystal = BlockInteractionUtils.findCrystalAt(blockPos);
         if (crystal == null) {
//#endif
            continue;
         }
//#if MC_1_21_11
         ElapsedTimer attackTimerSnapshot = this.attackTimer;
//#else
//#endif

//#if MC_1_21_11
         long attackDelayMillis = ClientContext.crystalInteractionManager.getAttackDelayMillis();
         if (!attackTimerSnapshot.hasElapsed(attackDelayMillis)) {
//#else
         crystalPositions.add(blockPos);
         if (!this.shouldAttackCrystalAt(blockPos)) {
//#endif
            continue;
         }

//#if MC_1_21_11
         int attackRange = ClientContext.crystalInteractionManager.getMinimumCrystalAge();
         // Same veto the 26.x path applies after findCrystalAt: a crystal may
         // only be attacked when the module allows that position. A vetoed
         // position holding a crystal is dropped as well, so no block is
         // placed into the crystal either. The crystal lookup is short
         // circuited behind the veto so modules that allow everything keep
         // the exact previous path.
         if (!this.shouldAttackCrystalAt(blockPos) && this.findCrystalAtPosition(blockPos) != null) {
            positionIterator.remove();
            continue;
         }
//#else
         double distance = eyePosition.distanceToSqr(crystal.position());
         if (distance < nearestDistance) {
            nearestDistance = distance;
            nearestCrystal = crystal;
         }
      }

      if (!crystalPositions.isEmpty()) {
         positions.removeAll(crystalPositions);
      }

      if (nearestCrystal == null || !this.placementAttackSetting.getValue()) {
         return;
      }

      // Do not re-attack the same crystal before the previous attack packet
      // has had a chance to remove it server-side.
      if (nearestCrystal.getId() == this.lastCrystalAttackEntityId
         && !this.crystalAttackRetryTimer.hasElapsed(150L)) {
         return;
      }

      long attackDelayMillis = ClientContext.crystalInteractionManager.getAttackDelayMillis();
      if (!this.attackTimer.hasElapsed(attackDelayMillis)) {
         return;
      }
//#endif

//#if MC_1_21_11
         this.pendingAttackEntity = BlockInteractionUtils.attackCrystalAt(
            blockPos, attackRange
         );
         if (this.pendingAttackEntity == null) {
            // Attack missed (ghost/already dead crystal): reset timer to throttle packet spam
            this.attackTimer.reset();
            continue;
         }
//#else
      int minimumAge = ClientContext.crystalInteractionManager.getMinimumCrystalAge();
      if (nearestCrystal.tickCount < minimumAge) {
         return;
      }
//#endif

//#if MC_1_21_11
         if (RotationManager.isMovementSyncEnabled()) {
            float[] targetAngles = RotationManager.getRotationsToEntity(
               this.pendingAttackEntity
            );
            RotationManager rotationManagerSnapshot = ClientContext.rotationManager;
            if (rotationManagerSnapshot == null) {
               continue;
            }
            int rotationPriority = this.getPlacementRotationPriority() + 1;
            rotationManagerSnapshot.requestRotation(targetAngles, rotationPriority);
         }
//#else
      if (!ClientContext.crystalInteractionManager.attackEntity(nearestCrystal.getId())) {
         return;
      }
//#endif

//#if MC_1_21_11
         if (this.shouldDiscardAttackedCrystal() && this.pendingAttackEntity != null && this.pendingAttackEntity.isAlive()) {
            ClientAccess.mc().execute((Runnable)() -> {
                  Entity toDiscard = this.pendingAttackEntity;
                  if (toDiscard != null) {
                     toDiscard.discard();
                  }
               });
         } else if (this.pendingAttackEntity == null || !this.pendingAttackEntity.isAlive()) {
            this.pendingAttackEntity = null;
         }
//#else
      this.pendingAttackEntity = nearestCrystal;
      this.lastCrystalAttackEntityId = nearestCrystal.getId();
      this.crystalAttackRetryTimer.reset();
      ((EndCrystalState)nearestCrystal).setClientAttacked(true);
      player.resetOnlyAttackStrengthTicker();
//#endif

//#if MC_1_21_11
         attackTimerSnapshot = this.attackTimer;
//#else
      if (RotationManager.isMovementSyncEnabled()) {
         float[] targetAngles = RotationManager.getRotationsToEntity(nearestCrystal);
         ClientContext.rotationManager.requestRotation(
            targetAngles, this.getPlacementRotationPriority() + 1
         );
      }
//#endif

//#if MC_1_21_11
         attackTimerSnapshot.reset();
         break;
//#else
      EndCrystal attackedCrystal = nearestCrystal;
      if (this.shouldDiscardAttackedCrystal() && attackedCrystal.isAlive()) {
         ClientAccess.mc().execute((Runnable)() -> {
            if (attackedCrystal.isAlive()) {
               attackedCrystal.discard();
            }
         });
//#endif
      }
//#if MC_1_21_11
//#else

      this.attackTimer.reset();
//#endif
   }

   protected void ignoreMissingPlacementBlocks() {
      this.ignoreMissingBlocks = true;
   }

   protected void resetPlacementCycleCounter() {
      this.placementsThisCycle = 0;
   }

   protected boolean hasPlacedThisCycle() {
      return this.placedThisCycle;
   }

   protected boolean shouldHandleCrystalSpawn() {
      return true;
   }

   public static void bindModules(ModuleRegistry modules) {
      antiCheatModule = (AntiCheatModule)modules.getModule(
         AntiCheatModule.class
      );
      chorusControlModule = (ChorusControlModule)modules.getModule(
         ChorusControlModule.class
      );
      multiTaskModule = (MultiTaskModule)modules.getModule(
         MultiTaskModule.class
      );
   }

   public record PlacementAngles(
      float yaw,
      float pitch
   ) {
      private HitResult raycast() {
         float pitchRadians = this.pitch
            * MathConstants.RADIANS_PER_DEGREE;
         float negativeYawRadians = -this.yaw
            * MathConstants.RADIANS_PER_DEGREE;
         float yawCos = Mth.cos((double)negativeYawRadians);
         float yawSin = Mth.sin((double)negativeYawRadians);
         float pitchCos = Mth.cos((double)pitchRadians);
         float pitchSin = Mth.sin((double)pitchRadians);
         Vec3 lookDirection = new Vec3(yawSin * pitchCos, -pitchSin, yawCos * pitchCos);

         Vec3 rayStart = ClientAccess.mc().player.getEyePosition();
         double scaledX = lookDirection.x * 5.0D;
         double scaledY = lookDirection.y * 5.0D;
         double scaledZ = lookDirection.z * 5.0D;
         Vec3 rayEnd = rayStart.add(scaledX, scaledY, scaledZ);
         BlockRaycastContext.Builder builder = new BlockRaycastContext.Builder(ClientAccess.mc().player.getEyePosition(), rayEnd);

         return RaycastUtils.raycast(builder.withClassifier(BlockRaycastClassifier.solidPositions(ClientContext.worldStateManager.getPendingPlacements().keySet())).build());
      }

      public boolean intersectsBlock(BlockPos blockPos) {
         HitResult hit = this.raycast();

         if (hit.getType() != Type.BLOCK) {
            return false;
         }
         AABB hitBounds = new AABB(hit.getLocation().add(-0.01D, -0.01D, -0.01D), hit.getLocation().add(0.01D, 0.01D, 0.01D));
         AABB blockBounds = new AABB(blockPos);
         return hitBounds.intersects(blockBounds);
      }
   }

   public record PlacementResult(
      boolean success,
      PlacementModule.PlacementAngles angles
   ) {
      public static final PlacementModule.PlacementResult FAILED = new PlacementModule.PlacementResult(false, null);
   }
}

