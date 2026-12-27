package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.RotationRequestEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.managers.ServerStateManager;
import dev.tealaxdev.china.client.utils.entity.PlayerStateTracker;
import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.combat.DamageUtils;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.entity.SwingAction;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.render.FeatureBoxRenderer;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.modules.player.SpeedMineModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.DimensionType;
import dev.tealaxdev.china.client.settings.options.BlockSampleMode;

import java.awt.Color;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class AnchorAuraModule extends Module {
   private static AntiCheatModule antiCheat;
   private static OffhandModule offhand;
   private static AutoCrystalModule autoCrystal;
   private static SpeedMineModule speedMine;

   private static AntiCheatModule getAntiCheat() {
      if (antiCheat == null) {
         antiCheat = ClientContext.getModule(AntiCheatModule.class);
      }
      return antiCheat;
   }

   private static OffhandModule getOffhand() {
      if (offhand == null) {
         offhand = ClientContext.getModule(OffhandModule.class);
      }
      return offhand;
   }

   private static AutoCrystalModule getAutoCrystal() {
      if (autoCrystal == null) {
         autoCrystal = ClientContext.getModule(AutoCrystalModule.class);
      }
      return autoCrystal;
   }

   private static SpeedMineModule getSpeedMine() {
      if (speedMine == null) {
         speedMine = ClientContext.getModule(SpeedMineModule.class);
      }
      return speedMine;
   }
   private final Setting<Integer> delaySetting;
   private final Setting<Float> rangeSetting;
   private final Setting<Float> wallRangeSetting;
   final Setting<Float> targetRangeSetting;
   final Setting<Float> minDamageSetting;
   private final Setting<Float> maxSelfDamageSetting;
   private final Setting<Boolean> antiSuicideSetting;
   private final Setting<Boolean> rotateSetting;
   private final Setting<Boolean> airPlaceSetting;
   private final Setting<Boolean> alternativeSetting;
   private final Setting<Boolean> liquidPlaceSetting;
   private final Setting<Boolean> inhibitSetting;
   private final Setting<Boolean> sequentialSetting;
   private final Setting<Boolean> mineIgnoreSetting;
   final Setting<Boolean> renderSetting;
   final Setting<Boolean> renderDamageSetting;
   private final Setting<Color> fillSetting;
   private final Setting<Color> outlineSetting;
   final Setting<Boolean> fadeSetting;
   final Setting<Float> fadeTimeSetting;
   private final AnchorDamageRenderer damageRenderer;
   private final Setting<Boolean> pauseSetting;
   private final Setting<Boolean> miningSetting;
   private final Setting<Boolean> eatingSetting;
   private final Setting<Float> healthSetting;
   private volatile CompletableFuture<AnchorPlacementResult> calculationFuture;
   private final AtomicInteger calculationGeneration = new AtomicInteger();
   private final ElapsedTimer actionTimer;
   public final AtomicReference placementData;
   public AnchorTargetDamage targetDamage;

   /**
    * Client-thread snapshot handed to the async placement scan. The scan runs on
    * a worker thread and must not read live player/entity state.
    */
   private record ScanSnapshot(
      Vec3 eyePosition,
      double playerX,
      double playerEyeY,
      double playerZ,
      AABB selfBounds,
      float selfHealth,
      List<AnchorTargetDamage.PlayerSample> players,
      AutoCrystalScanSnapshot.BlockView blocks,
      double borderMinX,
      double borderMaxX,
      double borderMinZ,
      double borderMaxZ,
      int minY,
      int topY,
      boolean ignoreMiningBlock,
      BlockPos miningPosition,
      float range,
      float wallRange,
      boolean strictDirection,
      boolean airPlace,
      boolean liquidPlace
   ) {
      AnchorTargetDamage.PlayerSample sampleOf(Player player) {
         for (AnchorTargetDamage.PlayerSample sample : this.players) {
            if (sample.player() == player) {
               return sample;
            }
         }
         return null;
      }

      AABB boundsOf(Player player) {
         AnchorTargetDamage.PlayerSample sample = this.sampleOf(player);
         return sample != null ? sample.bounds() : player.getBoundingBox();
      }

      float healthOf(Player player) {
         AnchorTargetDamage.PlayerSample sample = this.sampleOf(player);
         return sample != null ? sample.health() : EntityUtils.getHealthWithAbsorption(player);
      }
   }

   private ScanSnapshot createScanSnapshot() {
      LocalPlayer player = ClientAccess.mc().player;
      ClientLevel level = ClientAccess.mc().level;
      double extent = Math.ceil(this.rangeSetting.getValue().floatValue()) + 1.0D;
      AABB scanRegion = player.getBoundingBox().inflate(extent);
      WorldBorder border = level.getWorldBorder();
      SpeedMineModule speedMine = getSpeedMine();
      boolean ignoreMining = this.shouldIgnoreMiningBlock();
      BlockPos miningPosition = ignoreMining && speedMine != null ? speedMine.getMiningPos() : null;
      return new ScanSnapshot(
         player.getEyePosition(),
         player.getX(),
         player.getEyeY(),
         player.getZ(),
         player.getBoundingBox(),
         EntityUtils.getPlayerHealthWithAbsorption(),
         AnchorTargetDamage.snapshotPlayers(this),
         AutoCrystalScanSnapshot.BlockView.capture(level, List.of(scanRegion)),
         border.getMinX(),
         border.getMaxX(),
         border.getMinZ(),
         border.getMaxZ(),
         level.getMinY(),
         (int)WorldUtils.getTopY(),
         ignoreMining,
         miningPosition,
         this.rangeSetting.getValue(),
         this.wallRangeSetting.getValue(),
         BlockInteractionUtils.isStrictDirectionEnabled(),
         this.airPlaceSetting.getValue(),
         this.liquidPlaceSetting.getValue()
      );
   }

   /**
    * Snapshot copy of {@link BlockInteractionUtils#isOutsidePlacementBounds}:
    * the world border, spawnable bounds and level height are captured on the
    * client thread so the worker never reads the live level.
    */
   private static boolean isOutsidePlacementBounds(ScanSnapshot snapshot, BlockPos position) {
      if (position == null) {
         return true;
      }
      double x = position.getX();
      double z = position.getZ();
      if (!(x + 1.0D > snapshot.borderMinX() && x < snapshot.borderMaxX()
            && z + 1.0D > snapshot.borderMinZ() && z < snapshot.borderMaxZ())) {
         return true;
      }
      if (!Level.isInSpawnableBounds(position)) {
         return true;
      }
      if (position.getY() >= snapshot.topY()) {
         return true;
      }
      return !(position.getY() >= snapshot.minY());
   }

   private boolean hasBlockingPlayer(AABB bounds, List<AnchorTargetDamage.PlayerSample> players) {
      for (AnchorTargetDamage.PlayerSample sample : players) {
         if (sample.bounds().intersects(bounds)) {
            return true;
         }
      }
      return false;
   }

   private InteractionHand selectAnchorHand() {
      boolean offhandFlag = false;

      OffhandModule off = getOffhand();
      if (off != null && off.isToggled()) {
         offhandFlag = (off.itemSetting.getValue()).getItem(false) == Items.RESPAWN_ANCHOR;
      }

      Item anchorItemSnapshot = Items.RESPAWN_ANCHOR;

      InteractionHand heldAnchorHand = InventoryUtils.getHandForItem(anchorItemSnapshot);
      if (offhandFlag && heldAnchorHand == null) {
         return null;
      }
      return offhandFlag ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
   }

   @Override
   public String getInfo() {
      if (this.targetDamage != null) {
         Object[] arguments = new Object[2];
         Player target = this.targetDamage.target();
         Component targetName = target.getName();
         arguments[0] = targetName.getString();
         double damage = this.targetDamage.damage();
         arguments[1] = damage;
         return "%s, %.1f".formatted(arguments);
      } else {
         return null;
      }
   }

   @Override
   public void onEnable() {
      this.targetDamage = null;
      this.cancelCalculation();
   }

   @Override
   public void onDisable() {
      this.cancelCalculation();
   }

   /**
    * Invalidates the running scan. The generation bump makes the worker drop
    * its result even when it cannot be interrupted mid-iteration, and
    * {@code cancel(true)} interrupts it so the scan loop exits at its next
    * checkpoint instead of continuing to read the live world.
    */
   private void cancelCalculation() {
      this.calculationGeneration.incrementAndGet();
      CompletableFuture<AnchorPlacementResult> future = this.calculationFuture;
      this.calculationFuture = null;
      if (future != null) {
         future.cancel(true);
      }
   }

   @Override
   public void onToggle() {
      this.placementData.set(null);
   }

   private boolean shouldPause() {
      if (this.isWorldUnavailable()) {
         return true;
      }

      if (ClientAccess.mc().player.isSleeping()) {
         return true;
      }

      if (ClientAccess.mc().player.isUsingItem()) {
         if (this.eatingSetting.getValue()) {
            return true;
         }
      }

      if (ClientAccess.mc().gameMode.isDestroying()) {
         if (this.miningSetting.getValue()) {
            return true;
         }
      }

      AutoCrystalModule ac = getAutoCrystal();
      if (ac != null && ac.isToggled()) {
         if (ac.placementData.get() != null && this.targetDamage != null) {
            double crystalDamage = ((CrystalPlacementResult)ac.placementData.get()).damage();
            AnchorTargetDamage anchorDamageSnapshot = this.targetDamage;

            if (crystalDamage > anchorDamageSnapshot.damage()) {
               return true;
            }
         }
      }

      float selfHealth = EntityUtils.getPlayerHealthWithAbsorption();

      Float minimumHealth = this.healthSetting.getValue();
      return selfHealth < minimumHealth;
   }

   boolean shouldIgnoreMiningBlock() {
      SpeedMineModule sm = getSpeedMine();
      if (sm == null) {
         return false;
      }

      boolean miningThresholdReached = false;
      double miningDamage = sm.getMiningProgress();
      double projectedDamage = miningDamage + sm.getTickBreakProgress() * 2.0F;
      Setting<Float> thresholdSetting = sm.damageSetting;
      Float threshold = thresholdSetting != null ? thresholdSetting.getValue() : 1.0F;
      if (projectedDamage >= threshold.floatValue()) {
         if (sm.getMiningOrNearlyBrokenPos() != null) {
            BlockPos miningPositionSnapshot = sm.getMiningOrNearlyBrokenPos();

            if (WorldUtils.canMineBlock(miningPositionSnapshot)) {
               miningThresholdReached = true;
            }
         }
      }

      if (this.mineIgnoreSetting.getValue()) {
         if (miningThresholdReached) {
            return true;
         }

         if (!(sm.hasCrystalDelayElapsed(100L))) {
            return true;
         }
      }

      return false;
   }

   private void interactWithAnchor(
      BlockPos position, Direction direction, Vec3 hitPoint, InteractionHand hand
   ) {
      PlayerStateTracker interactionScheduler = ClientContext.playerStateTracker;
      Runnable interactionCallback = () -> {
         BlockHitResult hit = new BlockHitResult(hitPoint, direction, position, false);
         PacketSender.sendUseItemOn(hand, hit);
         SwingAction swingAction = SwingAction.INTERACT;

         ClientContext.swingManager.swingPacket(hand, swingAction);
      };

      interactionScheduler.runWithoutSneaking(interactionCallback);
   }

   /**
    * Finds a hotbar slot whose item the server treats as a use on the anchor
    * (not a block placement or another glowstone charge).
    *
    * @param originalSlot Currently selected hotbar slot
    * @return Hotbar slot index with a non-block item, or -1 if none exists
    */
   private int findDetonationSlot(int originalSlot) {
      for (int slot = 0; slot < 9; slot++) {
         if (slot == originalSlot) {
            continue;
         }
         ItemStack stack = ClientAccess.mc().player.getInventory().getItem(slot);
         if (stack.isEmpty() || stack.getItem() instanceof BlockItem) {
            continue;
         }
         return slot;
      }
      return -1;
   }

   /**
    * Detonates a charged anchor with an item that triggers the explosion.
    * Holding a block item (glowstone included) would charge the anchor again
    * or place the block next to it instead of exploding, so a non-block slot
    * is selected for the interaction and the original slot restored after.
    *
    * @return true if the detonation interaction was sent
    */
   private boolean detonateAnchor(
      BlockPos position, Direction direction, Vec3 hitPoint, int originalSlot
   ) {
      InteractionHand detonationHand = InteractionHand.MAIN_HAND;
      ItemStack mainStack = ClientAccess.mc().player.getMainHandItem();
      int swapSlot = -1;

      if (mainStack.getItem() instanceof BlockItem) {
         swapSlot = this.findDetonationSlot(originalSlot);
         if (swapSlot == -1) {
            ItemStack offhandStack = ClientAccess.mc().player.getOffhandItem();
            if (offhandStack.isEmpty() || offhandStack.getItem() instanceof BlockItem) {
               return false;
            }
            detonationHand = InteractionHand.OFF_HAND;
         } else {
            InventoryUtils.selectHotbarSlotForPlacement(swapSlot);
         }
      }

      this.interactWithAnchor(position, direction, hitPoint, detonationHand);
      if (swapSlot != -1) {
         InventoryUtils.selectHotbarSlotForPlacement(originalSlot);
      }
      return true;
   }

   private void chargeAnchor(BlockPos position, Direction direction, int originalSlot) {
      Vec3 centerSnapshot = position.getCenter();
      double faceOffset = MathConstants.ONE_HALF;
      Vec3 hitPoint = centerSnapshot.relative(direction, faceOffset);
      Item glowstoneSnapshot = Items.GLOWSTONE;

      InteractionHand glowstoneHand = InventoryUtils.getHandForItem(glowstoneSnapshot);

      if (this.rotateSetting.getValue()) {
         ClientContext.rotationManager.requestRotation(RotationManager.getRotationsToPosition(hitPoint), 100);
      }

      if (glowstoneHand != null) {
         this.interactWithAnchor(position, direction, hitPoint, glowstoneHand);
      } else {
         Item slotItemSnapshot = Items.GLOWSTONE;

         int glowstoneSlot = InventoryUtils.findHotbarSlot(slotItemSnapshot);
         if (glowstoneSlot != -1) {
            InventoryUtils.selectHotbarSlotForPlacement(glowstoneSlot);
            InteractionHand swappedHand = InteractionHand.MAIN_HAND;
            this.interactWithAnchor(position, direction, hitPoint, swappedHand);

            InventoryUtils.selectHotbarSlotForPlacement(originalSlot);
         } else if (this.alternativeSetting.getValue()) {
            // Alternative: pull glowstone from the inventory instead of only the hotbar.
            InventoryUtils.SwapSlot alternativeSlot = InventoryUtils.findSwapSlot(slotItemSnapshot, true);
            if (alternativeSlot.isFound() && alternativeSlot.hand() == InteractionHand.MAIN_HAND) {
               InventoryUtils.swapTo(alternativeSlot);
               try {
                  this.interactWithAnchor(position, direction, hitPoint, InteractionHand.MAIN_HAND);
               } finally {
                  InventoryUtils.swapBack(originalSlot, alternativeSlot);
               }
            }
         }
      }

      this.actionTimer.reset();
   }

   private boolean shouldRejectDamage(BlockPos position, AnchorTargetDamage targetDamage) {
      return this.shouldRejectDamage(position, targetDamage, null);
   }

   private boolean shouldRejectDamage(
      BlockPos position, AnchorTargetDamage targetDamage, ScanSnapshot snapshot
   ) {
      if (targetDamage == null) {
         return true;
      }

      BlockPos miningBlockSnapshot;
      if (snapshot != null) {
         miningBlockSnapshot = snapshot.ignoreMiningBlock() ? snapshot.miningPosition() : null;
      } else if (this.shouldIgnoreMiningBlock()) {
         SpeedMineModule sm = getSpeedMine();
         miningBlockSnapshot = sm != null ? sm.getMiningPos() : null;
      } else {
         miningBlockSnapshot = null;
      }

      boolean existingAnchor = snapshot != null
         ? this.isAnchorBlock(snapshot, position)
         : this.isAnchorBlock(position);
      Vec3 selfCenter = Vec3.atCenterOf(position);
      LocalPlayer selfPlayerSnapshot = ClientAccess.mc().player;

      AABB selfBoundsSnapshot = snapshot != null
         ? snapshot.selfBounds()
         : ClientAccess.mc().player.getBoundingBox();

      BlockPos selfIgnoredSnapshot = existingAnchor
         ? position
         : miningBlockSnapshot;
      double selfDamage = DamageUtils.getExplosionDamage(
         selfCenter, selfPlayerSnapshot, selfBoundsSnapshot, 5.0D, true, selfIgnoredSnapshot, (BlockPos)null
      );

      double storedDamage = targetDamage.damage();

      Player lethalTargetPlayer = targetDamage.target();
      float targetHealth = snapshot != null
         ? snapshot.healthOf(lethalTargetPlayer)
         : EntityUtils.getHealthWithAbsorption(lethalTargetPlayer);
      boolean lethalTarget = storedDamage >= targetHealth;
      Vec3 targetCenter = Vec3.atCenterOf(position);

      Player damageTargetSnapshot = targetDamage.target();

      Player boundsTarget = targetDamage.target();
      AABB targetBoundsSnapshot = snapshot != null
         ? snapshot.boundsOf(boundsTarget)
         : boundsTarget.getBoundingBox();

      BlockPos targetIgnoredSnapshot = existingAnchor
         ? position
         : miningBlockSnapshot;
      double recomputedTargetDamage = DamageUtils.getExplosionDamage(
         targetCenter, damageTargetSnapshot, targetBoundsSnapshot, 5.0D, true, targetIgnoredSnapshot, (BlockPos)null
      );
      boolean selfRejectionFlag = false;
      if (!lethalTarget) {
         Float maximumSelfDamage = this.maxSelfDamageSetting.getValue();
         selfRejectionFlag = selfDamage >= maximumSelfDamage.floatValue();
      }

      float selfHealth = snapshot != null
         ? snapshot.selfHealth()
         : EntityUtils.getPlayerHealthWithAbsorption();
      if (!selfRejectionFlag && selfDamage >= selfHealth) {
         selfRejectionFlag = this.antiSuicideSetting.getValue();
      }

      if (existingAnchor && !selfRejectionFlag) {
         return false;
      }

      return (this.minDamageSetting.getValue()).floatValue() > recomputedTargetDamage
         || recomputedTargetDamage < MathConstants.ONE_HALF || selfRejectionFlag;
   }

   public boolean isManagedAnchor(BlockPos position) {
      if (this.isToggled()) {
         if (!this.shouldPause()) {
            DimensionType dimension = ClientContext.worldStateManager.getDimension();
            if (!dimension.isNether()) {
               if (this.placementData.get() == null) {
                  return false;
               }

               return this.isAnchorBlock(position);
            }
         }
      }

      return false;
   }

   boolean isAnchorBlock(BlockPos position) {
      BlockState stateSnapshot = ClientAccess.mc().level.getBlockState(position);
      Block anchorBlock = Blocks.RESPAWN_ANCHOR;
      return stateSnapshot.is(anchorBlock);
   }

   /** Worker-safe variant served from the captured block view. */
   private boolean isAnchorBlock(ScanSnapshot snapshot, BlockPos position) {
      return snapshot.blocks().getBlockState(position).is(Blocks.RESPAWN_ANCHOR);
   }

   private Direction selectSupportDirection(BlockPos position) {
      List<Direction> directions = BlockInteractionUtils.getStrictDirections(position);
      Direction direction = BlockInteractionUtils.isStrictDirectionEnabled() ? null : Direction.DOWN;
      if (!directions.isEmpty()) {
         direction = directions.get(0);
      }
      return direction;
   }

   private Vec3 selectHitPoint(BlockPos position) {
      BlockSampleMode samplingMode = BlockSampleMode.X8;
      List<Vec3> samples = samplingMode.sampleBlock(position);
      Optional<Vec3> selectedSample = samples.stream()
         .filter(sample -> {
            if (!WorldUtils.canSeeFromEyes(sample)) {
               double sampleDistance = ClientAccess.mc().player.getEyePosition().distanceTo(sample);
               Float wallRange = this.wallRangeSetting.getValue();
               return sampleDistance <= wallRange.floatValue();
            }
            return true;
         })
         .min(Comparator.comparing((Vec3 sample) -> {
            return ClientAccess.mc().player.getEyePosition().distanceTo(sample);
         }));
      Vec3 fallbackCenter = position.getCenter();
      return selectedSample.orElse(fallbackCenter);
   }

   private boolean isInvalidPlacement(BlockPos position) {
      BlockSampleMode samplingMode = BlockSampleMode.X8;
      List<Vec3> samples = samplingMode.sampleBlock(position);
      Float rangeSnapshot;
      if (!WorldUtils.canSeeAny(samples)) {
         rangeSnapshot = this.wallRangeSetting.getValue();
      } else {
         rangeSnapshot = this.rangeSetting.getValue();
      }

      double placementRange = rangeSnapshot.floatValue();

      AnchorTargetDamage targetDamage = AnchorTargetDamage.calculateForBase(this, position);
      if (this.shouldRejectDamage(position, targetDamage)) {
         return true;
      }

      Vec3 eyeSnapshot = ClientAccess.mc().player.getEyePosition();
      Vec3 center = position.getCenter();
      if (eyeSnapshot.distanceTo(center) > placementRange) {
         return true;
      }

      BlockState state = ClientAccess.mc().level.getBlockState(position);
      if (state.isAir()) {
         boolean hasSupport = false;
         if (this.selectSupportDirection(position) != null) {
            boolean directionModeSnapshot = BlockInteractionUtils.isStrictDirectionEnabled();

            boolean zeroWallRange = this.wallRangeSetting.getValue() <= 0.0F;
            hasSupport = BlockInteractionUtils.findSupportDirection(position, directionModeSnapshot, zeroWallRange) != null;
         }

         if (!hasSupport) {
            if (!this.airPlaceSetting.getValue()) {
               return true;
            }
         }
      }

      Block anchorBlock = Blocks.RESPAWN_ANCHOR;
      return !BlockInteractionUtils.canPlaceBlock(position, anchorBlock, true, false) && !this.isAnchorBlock(position);
   }

   private void placeAnchor(
      BlockPos position, Direction direction, InteractionHand hand
   ) {
      if (hand == null) {
         return;
      }
      if (!(this.isAnchorBlock(position))) {
         int originalSlot = ClientAccess.mc().player.getInventory().getSelectedSlot();
         Item anchorItemSnapshot = Items.RESPAWN_ANCHOR;
         int anchorSlot = InventoryUtils.findHotbarSlot(anchorItemSnapshot);
         InventoryUtils.SwapSlot alternativeSlot = null;
         if (anchorSlot == -1 && this.alternativeSetting.getValue()) {
            // Alternative: pull the anchor from the inventory instead of only the hotbar.
            InventoryUtils.SwapSlot candidateSlot = InventoryUtils.findSwapSlot(anchorItemSnapshot, true);
            if (candidateSlot.isFound() && candidateSlot.hand() == InteractionHand.MAIN_HAND) {
               alternativeSlot = candidateSlot;
            }
         }
         AntiCheatModule ac = getAntiCheat();
         boolean offhandSwap = BlockInteractionUtils.findSupportDirection(position) == null
            && ac != null && ac.is2b2tEnabled() && this.airPlaceSetting.getValue();

         if (anchorSlot != -1 || alternativeSlot != null || hand != InteractionHand.MAIN_HAND) {
            if (this.rotateSetting.getValue()) {
               RotationManager rotationSnapshot = ClientContext.rotationManager;
               Vec3 center = position.getCenter();

               rotationSnapshot.requestRotation(RotationManager.getRotationsToFace(center, direction), 100);
            }

            ItemStack mainStackSnapshot = ClientAccess.mc().player.getMainHandItem();
            Item anchorBlockItem = Items.RESPAWN_ANCHOR;
            boolean selectedSwap = !mainStackSnapshot.is(anchorBlockItem);
            if (selectedSwap) {
               if (alternativeSlot != null) {
                  InventoryUtils.swapTo(alternativeSlot);
               } else {
                  InventoryUtils.selectHotbarSlotForPlacement(anchorSlot);
               }
            }

            if (offhandSwap) {
               hand = PlayerStateUtils.oppositeHand(hand);

               PacketSender.sendSwapOffhand();
            }

            BlockPos relativeHitPosition = position.relative(direction);

            Vec3 hitPoint = this.selectHitPoint(relativeHitPosition);

            boolean airPlacement = this.airPlaceSetting.getValue();
            if (BlockInteractionUtils.sendPlacement(
               position, hitPoint, direction, airPlacement, hand
            )) {
               if (this.renderSetting.getValue()) {
                  ClientContext.featureBoxRenderer.addBox(this, position);
               }
            }

            if (offhandSwap) {
               PacketSender.sendSwapOffhand();
            }

            if (selectedSwap) {
               if (alternativeSlot != null) {
                  InventoryUtils.swapBack(originalSlot, alternativeSlot);
               } else {
                  InventoryUtils.selectHotbarSlotForPlacement(originalSlot);
               }
            }
         }
      }
   }

   private AnchorPlacementResult calculatePlacement(ScanSnapshot snapshot, int generation) {
      // Method-local scan position: a completed/cancelled future can leave its
      // worker running, so overlapping scans must not share one MutableBlockPos.
      MutableBlockPos scanPosition = new MutableBlockPos();
      AnchorPlacementResult bestPlacement = null;
      // Symmetric inclusive bounds: the positive boundary is reachable when the
      // eye sits near the far edge of its own block, so an exclusive upper bound
      // skipped valid anchor positions on the +X/+Y/+Z side only.
      double scanExtent = Math.ceil(snapshot.range());
      for (double offsetX = -scanExtent; offsetX <= scanExtent; offsetX += 1.0D) {
         for (double offsetY = -scanExtent; offsetY <= scanExtent; offsetY += 1.0D) {
            // Cancellation checkpoint: a superseded or interrupted scan must
            // stop instead of continuing to read the live world.
            if (Thread.currentThread().isInterrupted() || this.calculationGeneration.get() != generation) {
               return null;
            }
            for (double offsetZ = -scanExtent; offsetZ <= scanExtent; offsetZ += 1.0D) {
               // Finer cancellation checkpoint: one row at a time so a
               // superseded scan stops within a row, not a whole layer.
               if (Thread.currentThread().isInterrupted() || this.calculationGeneration.get() != generation) {
                  return null;
               }
               MutableBlockPos scanPositionSnapshot = scanPosition;

               double scanXSnapshot = snapshot.playerX() + offsetX;

               double scanYSnapshot = snapshot.playerEyeY() + offsetY;

               double scanZ = snapshot.playerZ() + offsetZ;
               scanPositionSnapshot.set(scanXSnapshot, scanYSnapshot, scanZ);
               scanPositionSnapshot = scanPosition;

               if (isOutsidePlacementBounds(snapshot, scanPositionSnapshot)) {
                  continue;
               }

               boolean miningBlockIgnored = false;
               if (snapshot.ignoreMiningBlock() && snapshot.miningPosition() != null) {
                  scanPositionSnapshot = scanPosition;
                  if (scanPositionSnapshot.equals(snapshot.miningPosition())) {
                     miningBlockIgnored = true;
                  }
               }

               if (WorldUtils.isPlacementOccupied(scanPosition) && !miningBlockIgnored) {
                  continue;
               }

               AABB boundsSnapshot = new AABB(scanPosition);
               if (this.hasBlockingPlayer(boundsSnapshot, snapshot.players())) {
                  MutableBlockPos entityAnchorSnapshot = scanPosition;
                  if (!this.isAnchorBlock(snapshot, entityAnchorSnapshot)) {
                     continue;
                  }
               }

               MutableBlockPos samplePosition = scanPosition;
               BlockSampleMode samplingMode = BlockSampleMode.X8;
               List samples = samplingMode.sampleBlock(samplePosition);
               boolean visible = WorldUtils.canSeeAny(snapshot.blocks(), snapshot.eyePosition(), samples);

               Vec3 eyeSnapshot = snapshot.eyePosition();
               Vec3 center = scanPosition.getCenter();
               double distance = eyeSnapshot.distanceTo(center);
               if (!visible) {
                  if (distance > snapshot.wallRange()) {
                     continue;
                  }
               }

               if (distance > snapshot.range()) {
                  continue;
               }

               scanPositionSnapshot = scanPosition;

               boolean directionModeSnapshot = snapshot.strictDirection();

               boolean zeroWallRange = snapshot.wallRange() <= 0.0F;
               Direction direction = BlockInteractionUtils.findSupportDirection(
                  scanPositionSnapshot, directionModeSnapshot, zeroWallRange
               );
               MutableBlockPos damagePositionSnapshot = scanPosition;

               AnchorTargetDamage targetDamage = AnchorTargetDamage.calculateForBase(
                  this, damagePositionSnapshot, snapshot.players()
               );
               if (direction == null && snapshot.airPlace()) {
                  direction = Direction.DOWN;
               } else {
                  MutableBlockPos fallbackAnchorSnapshot = scanPosition;
                  if (this.isAnchorBlock(snapshot, fallbackAnchorSnapshot)) {
                     direction = Direction.DOWN;
                  }
               }

               if (direction == null) {
                  MutableBlockPos fluidPosition = scanPosition;

                  FluidState fluid = snapshot.blocks().getFluidState(fluidPosition);
                  if (!fluid.isEmpty()) {
                     if (snapshot.liquidPlace()) {
                        direction = Direction.DOWN;
                     }
                  }
               }

               if (direction == null || targetDamage == null) {
                  continue;
               }
               MutableBlockPos damagePosition = scanPosition;
               if (this.shouldRejectDamage(damagePosition, targetDamage, snapshot)) {
                  continue;
               }

               AnchorPlacementResult candidatePlacement = new AnchorPlacementResult(scanPosition.immutable(), direction, targetDamage);
               MutableBlockPos anchorSnapshot = scanPosition;

               if (this.isAnchorBlock(snapshot, anchorSnapshot)) {
                  return candidatePlacement;
               }

               bestPlacement = candidatePlacement.selectHigherDamage(bestPlacement);
            }
         }
      }
      return bestPlacement;
   }

   private void updateCalculation() {
      boolean invalidated = false;
      if (this.placementData.get() != null) {
         BlockPos positionSnapshot = ((AnchorPlacementResult)this.placementData.get()).base();

         if (this.isInvalidPlacement(positionSnapshot)) {
            this.placementData.set(null);
            // The completed future still holds this rejected result; without
            // the flag it would be published again below for one tick and
            // used even though it was just invalidated.
            invalidated = true;
            // Drop the stale completed result so the next tick cannot
            // resurrect it. A still-running future belongs to the latest
            // scan and is kept.
            if (this.calculationFuture != null && this.calculationFuture.isDone()) {
               this.calculationFuture = null;
            }
         }
      }

      if (!invalidated && this.calculationFuture != null && this.calculationFuture.isDone() && this.placementData.get() == null) {
         try {
            AnchorPlacementResult completedPlacement = this.calculationFuture.get();
            if (completedPlacement == null) {
               this.placementData.set(null);
            } else {
               this.placementData.set(completedPlacement);

               this.targetDamage = completedPlacement.targetDamage();
            }
         } catch (CancellationException cancellation) {
            // A cancelled scan has no result to publish; a fresh one is
            // scheduled below.
            this.placementData.set(null);
         } catch (InterruptedException | ExecutionException failure) {
            if (failure instanceof InterruptedException) {
               Thread.currentThread().interrupt();
            }
            ClientAccess.logger.error("AnchorAura placement calculation failed", failure);
         }
      }

      if (this.calculationFuture != null && !this.calculationFuture.isDone() && !this.calculationFuture.isCancelled()) {
         return;
      }

      if (this.targetDamage != null) {
         Player currentTarget = this.targetDamage.target();

         double validationRange = (this.targetRangeSetting.getValue()).floatValue();
         if (AnchorTargetDamage.isInvalidTarget(currentTarget, validationRange)) {
            this.targetDamage = null;
         }
      }

      ScanSnapshot scanSnapshot = this.createScanSnapshot();
      int generation = this.calculationGeneration.incrementAndGet();
      Supplier<AnchorPlacementResult> calculation = () -> {
         AnchorPlacementResult result = this.calculatePlacement(scanSnapshot, generation);
         // Never publish a result produced for a superseded scan.
         return this.calculationGeneration.get() == generation ? result : null;
      };
      Executor calculationExecutor = ClientAccess.executorService;
      CompletableFuture<AnchorPlacementResult> future = CompletableFuture.supplyAsync(calculation, calculationExecutor);
      Function<Throwable, AnchorPlacementResult> failureHandler = failure -> {
         if (!(failure instanceof CancellationException)) {
            ClientAccess.logger.error("AnchorAura placement calculation failed", failure);
         }
         return null;
      };
      this.calculationFuture = future.exceptionally(failureHandler);
   }

   @EventHandler
   private void onPacketReceived(
      PacketEvent.Receive event
   ) {
      if (!this.sequentialSetting.getValue()) {
         return;
      }
      if (!(event.getPacket() instanceof ClientboundBlockUpdatePacket packet)
         || !packet.getBlockState().isAir()) {
         return;
      }
      // Receive handlers run on the netty thread; inventory clicks and packet
      // sends below must happen on the client thread.
      BlockPos updatedPosition = packet.getPos().immutable();
      ClientAccess.mc().execute(() -> {
         AnchorPlacementResult placementSnapshot = (AnchorPlacementResult)this.placementData.get();
         if (placementSnapshot == null || this.targetDamage == null
            || !updatedPosition.equals(placementSnapshot.base())) {
            return;
         }
         InteractionHand placeHand = this.selectAnchorHand();
         this.placeAnchor(placementSnapshot.base(), placementSnapshot.direction(), placeHand);
      });
   }

   @EventHandler
   private void onPlayerUpdate(RotationRequestEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      DimensionType dimension = WorldUtils.getDimension();
      if (dimension != null && dimension.isNether()) {
         Component warningComponent = Component.nullToEmpty("Doesn't work in the nether!");

         MessageSignature warningSignature = ChatUtils.createSignature(-1);
         ChatUtils.MessagePriority warningPriority = ChatUtils.MessagePriority.HIGH;
         ChatUtils.printChat(warningComponent, warningSignature, warningPriority);
         this.disable();
      } else {
         this.updateCalculation();

         if (!this.shouldPause()) {
            AnchorPlacementResult placement = (AnchorPlacementResult)this.placementData.get();
            if (placement != null) {
               if (this.selectAnchorHand() != null) {
                  BlockPos position = placement.base();
                  this.damageRenderer.showDamage(position, placement.targetDamage().damage());

                  BlockState state = ClientAccess.mc().level.getBlockState(position);

                  int originalSlot = ClientAccess.mc().player.getInventory().getSelectedSlot();
                  Block anchorBlock = Blocks.RESPAWN_ANCHOR;
                  if (state.is(anchorBlock)) {
                     Direction direction = this.selectSupportDirection(position);
                     if (direction == null) {
                        return;
                     }

                     ElapsedTimer timerSnapshot = this.actionTimer;

                     int configuredDelay = this.delaySetting.getValue();
                     ServerStateManager tickManagerSnapshot = ClientContext.serverStateManager;

                     long delayMillis = configuredDelay + tickManagerSnapshot.getLatencyMillis();
                     if (!timerSnapshot.hasElapsed(delayMillis)) {
                        return;
                     }

                     IntegerProperty chargeProperty = RespawnAnchorBlock.CHARGE;
                     Integer charges = state.getValue(chargeProperty);
                     if (charges == 0) {
                        this.chargeAnchor(position, direction, originalSlot);
                     }

                     if (this.rotateSetting.getValue()) {
                        RotationManager rotationSnapshot = ClientContext.rotationManager;
                        Vec3 center = position.getCenter();

                        rotationSnapshot.requestRotation(RotationManager.getRotationsToPosition(
                           center
                        ), 100);
                     }

                     Vec3 detonationCenter = Vec3.atCenterOf(position);
                     if (!this.detonateAnchor(position, direction, detonationCenter, originalSlot)) {
                        return;
                     }
                     // chargeAnchor() resets the timer, but the already-charged path
                     // skips it; reset here so Delay + latency gates every detonation.
                     this.actionTimer.reset();

                     if (this.inhibitSetting.getValue()) {
                        ClientLevel levelSnapshot = ClientAccess.mc().level;
                        Block airBlock = Blocks.AIR;
                        BlockState airState = airBlock.defaultBlockState();
                        levelSnapshot.setBlockAndUpdate(position, airState);
                     }
                  }

                  Direction directionSnapshot = placement.direction();

                  InteractionHand placementHand = this.selectAnchorHand();
                  this.placeAnchor(position, directionSnapshot, placementHand);
               }
            }
         }
      }
   }

   public static void bindReferencedModules(ModuleRegistry registry) {
      antiCheat = (AntiCheatModule)registry.getModule(
         AntiCheatModule.class
      );
      offhand = (OffhandModule)registry.getModule(
         OffhandModule.class
      );
      autoCrystal = (AutoCrystalModule)registry.getModule(
         AutoCrystalModule.class
      );
      speedMine = (SpeedMineModule)registry.getModule(
         SpeedMineModule.class
      );
   }

   private static String createDescription() {
      String warningColor = String.valueOf(ChatFormatting.RED);
      return "Explodes respawn anchors to kill players. \n" + warningColor + "Doesn't work in the nether.";
   }

   public AnchorAuraModule() {
      super("AnchorAura", createDescription(), ModuleCategory.COMBAT, new String[0]);
      this.delaySetting = this.add(new NumberSetting<>("Delay", 50, 0, 1000).withUnit("ms"));
      this.rangeSetting = this.add(new NumberSetting<>("Range", 5.0F, 0.0F, 6.0F).withUnit("m"));
      this.wallRangeSetting = this.add(new NumberSetting<>("WallRange", 5.0F, 0.0F, 6.0F).withUnit("m"));
      this.targetRangeSetting = this.add(new NumberSetting<>("TargetRange", 6.0F, 1.0F, 16.0F).withUnit("m"));
      this.minDamageSetting = this.add(new NumberSetting<>("MinDamage", 6.0F, 0.1F, 20.0F).withUnit("hp"));
      this.maxSelfDamageSetting = this.add(new NumberSetting<>("MaxSelfDamage", 12.0F, 0.0F, 20.0F).withUnit("hp"));
      this.antiSuicideSetting = this.add(new BooleanSetting("AntiSuicide", true));
      this.rotateSetting = this.add(new BooleanSetting("Rotate", false));
      this.airPlaceSetting = this.add(new BooleanSetting("AirPlace", false));
      this.alternativeSetting = this.add(new BooleanSetting("Alternative", false));
      this.liquidPlaceSetting = this.add(new BooleanSetting("LiquidPlace", false));
      this.inhibitSetting = this.add(new BooleanSetting("Inhibit", true));
      this.sequentialSetting = this.add(new BooleanSetting("Sequential", true));
      this.mineIgnoreSetting = this.add(new BooleanSetting("MineIgnore", false));
      this.renderSetting = this.add(new BooleanSetting("Render", true).markVisibilityDependency());
      this.renderDamageSetting = this.add(new BooleanSetting("Damage", false).dependsOn(this.renderSetting));
      this.fillSetting = this.add(new ColorSetting("Fill", new Color(1136499199, true), unused -> this.renderSetting.isExpanded()));
      this.outlineSetting = this.add(new ColorSetting("Outline", new Color(-910321153, true), unused -> this.renderSetting.isExpanded()));
      this.fadeSetting = this.add(new BooleanSetting("Fade", true).markVisibilityDependency().dependsOn(this.renderSetting));
      this.fadeTimeSetting = this.add(new NumberSetting<>("FadeTime", 1.0F, 0.1F, 1.0F).withUnit("s").dependsOn(this.renderSetting, this.fadeSetting));
      this.pauseSetting = this.add(new BooleanSetting("Pause", false).markAsGroup());
      this.miningSetting = this.add(new BooleanSetting("Mining", false).dependsOn(this.pauseSetting));
      this.eatingSetting = this.add(new BooleanSetting("Eating", false).dependsOn(this.pauseSetting));
      this.healthSetting = this.add(new NumberSetting<>("Health", 4.0F, 0.0F, 36.0F).withUnit("hp").dependsOn(this.pauseSetting));
      this.actionTimer = new ElapsedTimer();
      this.placementData = new AtomicReference();
      this.damageRenderer = new AnchorDamageRenderer(this);
      ClientAccess.eventBus.subscribe(this.damageRenderer);
      FeatureBoxRenderer renderer = ClientContext.featureBoxRenderer;
      FeatureBoxRenderer.RenderConfiguration renderConfiguration = new FeatureBoxRenderer.RenderConfiguration(
         this, this.fillSetting, this.outlineSetting,
         () -> {
            return 1.0F;
         },
         this.fadeTimeSetting, () -> false, this.fadeSetting,
         450
      );
      renderer.register(renderConfiguration);
   }
}
