package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.AuraAttackEvent;
import dev.tealaxdev.china.client.events.RotationRequestEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.inventory.ItemUtils;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.combat.TargetSelector;
import dev.tealaxdev.china.client.utils.inventory.EnchantmentUtils;
import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
import dev.tealaxdev.china.client.settings.SettingLabelCondition;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.LockUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateTracker;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.utils.combat.RaycastUtils;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.modules.exploit.MultiTaskModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.AntiCheatRotationsChoice;
import dev.tealaxdev.china.client.settings.options.AuraMaceChoice;
import dev.tealaxdev.china.client.settings.options.AuraSwapChoice;
import dev.tealaxdev.china.client.settings.options.AuraTypeChoice;
import dev.tealaxdev.china.client.settings.options.AuraWeaponChoice;
import dev.tealaxdev.china.client.settings.options.MultiTaskModeChoice;
import dev.tealaxdev.china.client.settings.options.EntitySortChoice;
import dev.tealaxdev.china.mixin.ServerboundMovePlayerPacketAccessor;

import java.awt.Color;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public final class AuraModule extends Module {
   private static final InventoryUtils.SwapSlot NO_MACE = new InventoryUtils.SwapSlot(-1, false, InteractionHand.MAIN_HAND);
   // One-shot position compensation applied to the movement packet that is
   // sent right before a mace smash lands (mirrors the server-side rebound).
   private static final double LAGBACK_PACKET_LIFT = 0.5D;
   private static final double LAGBACK_PLAYER_LIFT = 0.25D;
   // How long attacks/rotations are held after a server position correction.
   private static final long LAGBACK_HOLD_MILLIS = 100L;
   private static AntiCheatModule antiCheat;
   private static MultiTaskModule multiTask;
   private static AutoMaceModule autoMace;

   private static AntiCheatModule getAntiCheat() {
      if (antiCheat == null) {
         antiCheat = ClientContext.getModule(AntiCheatModule.class);
      }
      return antiCheat;
   }

   private static MultiTaskModule getMultiTask() {
      if (multiTask == null) {
         multiTask = ClientContext.getModule(MultiTaskModule.class);
      }
      return multiTask;
   }

   private static AutoMaceModule getAutoMace() {
      if (autoMace == null) {
         autoMace = ClientContext.getModule(AutoMaceModule.class);
      }
      return autoMace;
   }
   private final Setting<EntitySortChoice> sortingSetting;
   private final Setting<Boolean> lockSetting;
   private final Setting<Float> fovSetting;
   final Setting<Float> delaySetting;
   public final Setting<Float> rangeSetting;
   public final Setting<Float> wallRangeSetting;
   final Setting<Boolean> extraRangeSetting;
   final Setting<Boolean> tPSSyncSetting;
   private final Setting<Boolean> pauseBaritoneSetting;
   private final Setting<Boolean> rotateSetting;
   private final Setting<Boolean> magnetSetting;
   private final Setting<Integer> offsetSetting;
   private final Setting<Float> limitSetting;
   final Setting<Boolean> renderSetting;
   final Setting<AuraTypeChoice> typeSetting;
   final Setting<Color> fillSetting;
   final Setting<Color> outlineSetting;
   final Setting<Float> lineWidthSetting;
   private final Setting<Boolean> weaponsSetting;
   final Setting<AuraWeaponChoice> weaponSetting;
   private final Setting<AuraSwapChoice> swapSetting;
   private final Setting<AuraMaceChoice> maceSetting;
   private final Setting<Boolean> alternativeMaceSetting;
   private final Setting<Boolean> lagBackSetting;
   private final Setting<Boolean> pauseEatingSetting;
   final Setting<Boolean> targetsSetting;
   private final Setting<Boolean> playersSetting;
   private final Setting<Boolean> invisibleSetting;
   private final Setting<Boolean> ignoreNakedsSetting;
   private final Setting<Boolean> animalsSetting;
   private final Setting<Boolean> villagersSetting;
   private final Setting<Boolean> hostilesSetting;
   private final Setting<Boolean> neutralsSetting;
   private final Setting<Boolean> crystalsSetting;
   private final Setting<Boolean> projectilesSetting;
   private final Setting<Boolean> vehiclesSetting;
   private final Setting<Boolean> ignoreNamedSetting;
   private final AuraAttackCooldown attackCooldown;
   private final AuraAttackReadiness attackReadiness;
   private final AuraTargetRenderer targetRenderer;
   private int restoreSlot;
   // Written from the attack path and the packet handlers (Send on the game
   // thread, Receive on the Netty thread); volatile keeps both sides coherent.
   private volatile boolean lagBackPending;
   private volatile long lagBackSetbackAt;
   // Written on the game thread, read by the target renderer on the render
   // thread; volatile keeps the box in sync with the actual target.
   private volatile Entity target;
   private Entity crosshairTarget;

   private boolean isWithinFov(Entity candidate) {
      if (this.fovSetting.isAtMinimum()) {
         return candidate == this.crosshairTarget;
      }
      float[] angles = RotationManager.getRotationsToEntity(candidate);
      float targetYaw = angles[0];

      float playerYaw = ClientAccess.mc().player.getYRot();
      float yawDifference = Mth.degreesDifferenceAbs(targetYaw, playerYaw);

      float pitchDifference = Mth.abs(ClientAccess.mc().player.getXRot() - angles[1]);
      float fovLimit = this.fovSetting.getValue();
      return yawDifference <= fovLimit && pitchDifference <= fovLimit;
   }

   private boolean isSwapWeaponMode() {
      return this.weaponSetting.getValue() == AuraWeaponChoice.SWAP;
   }

   float getAttackDelay() {
      if (this.target == null) {
         return this.delaySetting.getValue();
      }

      Entity capturedMaceTarget = this.target;
      InventoryUtils.SwapSlot maceSlot = this.findMaceSlot(capturedMaceTarget);
      if (maceSlot.isFound()) {
         float fallDistance = PlayerStateUtils.getTrackedFallDistance();
         if (fallDistance > 1.0F) {
            Inventory inventory = ClientAccess.mc().player.getInventory();
            return maceSlot.slot() == inventory.getSelectedSlot() ? 0.1F : 0.25F;
         }
      }

      return this.delaySetting.getValue();
   }

   private void restoreWeaponSlot() {
      if (this.isSwapWeaponMode() && this.swapSetting.getValue() == AuraSwapChoice.SWAPBACK && this.restoreSlot != -1) {
         InventoryUtils.selectHotbarSlotForPlacement(this.restoreSlot);
         this.restoreSlot = -1;
      }
   }

   public boolean isTargetWithinAttackRange() {
      if (this.target == null) {
         return false;
      }

      Entity distanceTarget = this.target;
      boolean useExtraRange = this.extraRangeSetting.getValue();
      double distance = WorldUtils.getEntityDistance(distanceTarget, useExtraRange);

      boolean visible = RaycastUtils.hasVisibleEntitySample(this.target);
      float attackRange = this.getEffectiveRange(visible ? this.rangeSetting : this.wallRangeSetting);
      return distance <= attackRange;
   }

   public Entity getTarget() {
      return this.target;
   }

   private void updateCrosshairTarget() {
      if (!this.fovSetting.isAtMinimum()) {
         this.crosshairTarget = null;
      } else if (ClientAccess.mc().hitResult instanceof EntityHitResult hit) {
         this.crosshairTarget = hit.getEntity();
      } else {
         this.crosshairTarget = null;
      }
   }

   private InventoryUtils.SwapSlot findWeaponSlot() {
      if (!this.isSwapWeaponMode()) {
         return new InventoryUtils.SwapSlot(InventoryUtils.getSelectedSlot(), true, InteractionHand.MAIN_HAND);
      }
      Predicate<ItemStack> weaponPredicate = stack ->
         ItemUtils.isAxe(stack) || ItemUtils.isSword(stack) || ItemUtils.isSpear(stack);
      return InventoryUtils.findSwapSlot(weaponPredicate, false);
   }

   @Override
   public String getInfo() {
      Entity currentTarget = this.target;
      if (currentTarget instanceof Player targetPlayer) {
         return targetPlayer.getName().getString();
      }
      return null;
   }

   @Override
   public void onToggle() {
      this.target = null;
      this.lagBackPending = false;
      ClientContext.baritoneBridge.releasePause(this);
   }

   @Override
   public void onDisable() {
      if (!this.isWorldUnavailable()) {
         this.restoreWeaponSlot();
      }
      // A swap recorded in a previous session or under another swap mode must
      // not be restored later behind the user's back.
      this.restoreSlot = -1;
   }

   private void attackCurrentTarget() {
      Entity targetSnapshot = this.target;
      if (targetSnapshot == null) {
         return;
      }
      if (!targetSnapshot.isAlive()
         || ClientAccess.mc().level.getEntity(targetSnapshot.getId()) != targetSnapshot) {
         this.target = null;
         return;
      }
      boolean visible = RaycastUtils.hasVisibleEntitySample(targetSnapshot);
      float attackRange = this.getEffectiveRange(visible ? this.rangeSetting : this.wallRangeSetting);
      boolean useExtraRange = this.extraRangeSetting.getValue();
      if (WorldUtils.getEntityDistance(targetSnapshot, useExtraRange) > attackRange) {
         return;
      }
      int originalSlot = InventoryUtils.getSelectedSlot();
      InventoryUtils.SwapSlot weaponSlot = this.findWeaponSlot();
      boolean swapRequired = this.isSwapWeaponMode();
      if (targetSnapshot instanceof EndCrystal) {
         LocalPlayer weaknessPlayer = ClientAccess.mc().player;
         Holder weaknessEffect = MobEffects.WEAKNESS;
         swapRequired = weaknessPlayer.hasEffect(weaknessEffect);
         if (swapRequired) {
            LocalPlayer strengthPlayer = ClientAccess.mc().player;
            Holder strengthEffect = MobEffects.STRENGTH;
            swapRequired = !strengthPlayer.hasEffect(strengthEffect);
         }
      }

      boolean silentSwap = this.swapSetting.getValue() == AuraSwapChoice.SILENT && swapRequired;
      InventoryUtils.SwapSlot maceSlot = this.findMaceSlot(targetSnapshot);
      if (maceSlot.isFound()) {
         weaponSlot = maceSlot;
         swapRequired = true;
         silentSwap = true;
      }

      AuraAttackReadiness capturedReadiness = this.attackReadiness;

      float attackStrength = this.attackCooldown.getAttackStrength(weaponSlot.isFound()
         ? weaponSlot.getStack() : ClientAccess.mc().player.getMainHandItem());
      if (!capturedReadiness.canAttack(targetSnapshot, attackStrength)) {
         return;
      }
      boolean inventorySwap = weaponSlot.isFound() && !weaponSlot.hotbar() && !weaponSlot.isInHand();
      if (swapRequired && inventorySwap && ClientAccess.mc().player.containerMenu != ClientAccess.mc().player.inventoryMenu) {
         return;
      }
      if (swapRequired && this.pauseEatingSetting.getValue()
         && weaponSlot.isFound() && weaponSlot.slot() != originalSlot
         && ClientAccess.mc().player.isUsingItem()
         && ClientAccess.mc().player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
         // A weapon swap replaces the held stack and silently cancels eating or
         // drinking; hold the attack until the use action finishes.
         return;
      }
      if (swapRequired) {
         MultiTaskModule mt = getMultiTask();
         if (mt != null && mt.shouldPauseModule(this)) {
            if (ClientAccess.mc().player.getUsedItemHand() == InteractionHand.MAIN_HAND && weaponSlot.slot() != originalSlot && weaponSlot.isFound()) {
               return;
            }
         }

         InventoryUtils.swapTo(weaponSlot);
         if (originalSlot != weaponSlot.slot()
            && !silentSwap
            && this.swapSetting.getValue() == AuraSwapChoice.SWAPBACK) {
            // Only SwapBack keeps the weapon selected long enough to need a
            // restore; Silent already swapped back in the finally block.
            this.restoreSlot = originalSlot;
         }
      }

      try {
         EventBus capturedPreBus = ClientAccess.eventBus;
         AuraAttackEvent preEvent = new AuraAttackEvent(EventStage.Pre, targetSnapshot.getId());
         capturedPreBus.post(preEvent);
         if (preEvent.isCancelled()) {
            return;
         }
         // The pre handler may toggle the module (which clears target); the
         // snapshot validated at entry is the entity this attack was prepared for.
         this.sendAttack(targetSnapshot);

         if (this.lagBackSetting.getValue()
            && maceSlot.isFound()
            && PlayerStateUtils.getTrackedFallDistance() > 1.0F) {
            // A density smash is the hit the server's fall prediction handles
            // worst: arm the one-shot packet compensation for the landing.
            ResourceKey densityEnchantment = Enchantments.DENSITY;
            if (EnchantmentUtils.hasEnchantment(densityEnchantment, maceSlot.getStack())) {
               this.lagBackPending = true;
            }
         }

         boolean useMagnet = this.magnetSetting.getValue()
         && targetSnapshot.getType() != EntityType.CREEPER
         && targetSnapshot.getType() != EntityType.END_CRYSTAL;

         if (this.rotateSetting.getValue() && useMagnet) {
            float[] rotations = RotationManager.getRotationsToEntity(targetSnapshot);
            float targetYaw = rotations[0];

            Integer offsetValue = this.offsetSetting.getValue();
            float offsetYaw = targetYaw + offsetValue.intValue();
            rotations[0] = Mth.wrapDegrees(offsetYaw);

            ClientContext.rotationManager.requestRotation(rotations, 4);
         }
      } finally {
         if (silentSwap && weaponSlot.isFound()) {
            InventoryUtils.swapBack(originalSlot, weaponSlot);
         }
      }
      EventBus capturedPostBus = ClientAccess.eventBus;
      AuraAttackEvent postEvent = new AuraAttackEvent(EventStage.Post, targetSnapshot.getId());
      capturedPostBus.post(postEvent);
   }

   public float getEffectiveRange(Setting<Float> rangeSetting) {
      return rangeSetting.getValue();
   }

   private boolean shouldAttackDuringRotationCollection() {
      AutoMaceModule am = getAutoMace();
      AntiCheatModule ac = getAntiCheat();
      return am != null && am.isToggled() && am.isStrikingTarget()
         && RotationManager.isMovementSyncEnabled()
         && ac != null && ac.rotationsSetting != null && ac.rotationsSetting.getValue() == AntiCheatRotationsChoice.MOTION;
   }

   @EventHandler
   private void onPlayerUpdate(RotationRequestEvent event) {
      if (this.isWorldUnavailable() || ClientAccess.mc().player == null) {
         return;
      }
      this.updateCrosshairTarget();
      if (this.lagBackSetting.getValue()
         && System.currentTimeMillis() - this.lagBackSetbackAt < LAGBACK_HOLD_MILLIS) {
         // The server just corrected our position; attacking or rotating from
         // the stale pre-correction position is what produces bad hits.
         this.target = null;
         return;
      }
      boolean targetDead = this.target != null && !this.target.isAlive();
      MultiTaskModule mt = getMultiTask();
      boolean multiTaskBlocked = mt != null && mt.shouldPauseModule(this) && mt.getMode() == MultiTaskModeChoice.NONE;

      Item heldItem = ClientAccess.mc().player.getMainHandItem().getItem();
      boolean missingWeapon = !this.isAllowedWeapon(heldItem) && this.weaponSetting.getValue() == AuraWeaponChoice.REQUIRE;
      AutoMaceModule am = getAutoMace();
      if (am != null && am.isToggled() && am.isStrikingTarget()) {
         missingWeapon = false;
      }

      if (missingWeapon || targetDead || multiTaskBlocked) {
         this.target = null;
         // The target this swap was made for is gone; restore before a new
         // swap overwrites the stored slot.
         this.restoreWeaponSlot();
         return;
      }
      AntiCheatModule ac = getAntiCheat();
      if (ClientAccess.mc().player.containerMenu != ClientAccess.mc().player.inventoryMenu
         && ac != null && ac.is2b2tEnabled()) {
         return;
      }

      float searchPadding = 0.0F;

      if (this.limitSetting.isAtMaximum()
         && RotationManager.isMovementSyncEnabled()
         && (!PlayerStateUtils.isFallFlying() || RotationManager.isSilentRotationMode())) {
         searchPadding = 0.1F;
      }

      TargetSelector targetFilter = this.buildTargetFilter(searchPadding);
      Entity lockedTarget = this.target;
      if (this.lockSetting.getValue() && lockedTarget != null && targetFilter.isEligible(lockedTarget)) {
         // Hold the current target while it stays valid (single-target mode);
         // reselecting every tick made Aura flip between two enemies.
         this.target = lockedTarget;
      } else {
         this.target = targetFilter.select();
      }
      ClientContext.baritoneBridge.releasePause(this);

      if (this.pauseBaritoneSetting.getValue() && this.target != null) {
         ClientContext.baritoneBridge.requestPause(this);
      }

      if (this.target == null) {
         this.restoreWeaponSlot();
         return;
      }

      float attackStrength = this.attackCooldown.getSlotAttackStrength(this.findWeaponSlot());

      if (RotationManager.isMovementSyncEnabled()) {
         Entity readinessTarget = this.target;

         if (!this.attackReadiness.canAttack(readinessTarget, attackStrength)) {
            return;
         }
      }

      if (this.shouldAttackDuringRotationCollection()) {
         ClientContext.rotationManager.executeAction(this::attackCurrentTarget);
      } else {
         LockUtils.runWithSharedLock(this::attackCurrentTarget);
      }

      if (!this.rotateSetting.getValue()) {
         return;
      }

      if (!RotationManager.isMovementSyncEnabled()) {
         if (this.limitSetting.getValue() - 0.0F != 0.0F) {
            float limit = this.limitSetting.getValue();

            if (limit * this.getAttackDelay() > attackStrength) {
               return;
            }
         }
      }

      Entity capturedTarget = this.target;
      if (capturedTarget == null) {
         // attackCurrentTarget() may clear the target (dead/removed entity or a
         // handler that disabled the module); there is nothing left to aim at.
         return;
      }

      boolean capturedExtraRangeFlag = this.extraRangeSetting.getValue();
      WorldUtils.EntityRange rangeResult = WorldUtils.getEntityRange(capturedTarget, capturedExtraRangeFlag);
      Vec3 rawAimOrigin = rangeResult.origin();
      Vec3 aimOrigin = this.adjustAimOrigin(rawAimOrigin);

      AABB targetBounds = capturedTarget.getBoundingBox();
      if (capturedTarget instanceof Player flyingTarget && flyingTarget.isFallFlying()) {
         targetBounds = ClientContext.movementPredictionManager.getPredictedBoundingBox(flyingTarget, 1);
      }
      Vec3 aimPoint = BoundingBoxUtils.clampToBounds(
         aimOrigin, targetBounds
      );
      float[] rotations = RotationManager.calculateRotations(aimOrigin, aimPoint);

      ClientContext.rotationManager.requestRotation(rotations, 5);
   }

   @EventHandler
   private void onLagBackSend(PacketEvent.Send event) {
      if (!this.lagBackPending || !this.lagBackSetting.getValue()) {
         return;
      }
      if (!(event.getPacket() instanceof ServerboundMovePlayerPacket movementPacket)
         || !movementPacket.hasPosition()) {
         return;
      }
      if (this.isWorldUnavailable()) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player.onGround()
         || player.isFallFlying()
         || PlayerStateUtils.getTrackedFallDistance() <= 1.0F) {
         this.lagBackPending = false;
         return;
      }
      PlayerStateTracker tracker = ClientContext.playerStateTracker;
      double verticalMotion = tracker.getCurrentTickY() - tracker.getPreviousTickY();
      if (verticalMotion >= 0.0D) {
         return;
      }
      AABB fallPath = player.getBoundingBox().expandTowards(0.0D, verticalMotion * 1.5D, 0.0D);
      if (ClientAccess.mc().level.noBlockCollision(player, fallPath)) {
         return;
      }
      // About to land after the smash: lift the outgoing position together
      // with the local player so the server's post-hit prediction does not
      // rubber-band us back.
      AABB liftedBounds = player.getBoundingBox().move(0.0D, LAGBACK_PACKET_LIFT, 0.0D);
      if (!ClientAccess.mc().level.noBlockCollision(player, liftedBounds)) {
         this.lagBackPending = false;
         return;
      }
      ServerboundMovePlayerPacketAccessor accessor = (ServerboundMovePlayerPacketAccessor)movementPacket;
      accessor.setY(movementPacket.getY(0.0D) + LAGBACK_PACKET_LIFT);
      if (ClientAccess.mc().isSameThread()) {
         player.setPos(player.getX(), player.getY() + LAGBACK_PLAYER_LIFT, player.getZ());
      }
      this.lagBackPending = false;
   }

   @EventHandler
   private void onLagBackReceive(PacketEvent.Receive event) {
      if (!this.lagBackSetting.getValue()) {
         return;
      }
      if (!(event.getPacket() instanceof ClientboundPlayerPositionPacket)) {
         return;
      }
      this.lagBackPending = false;
      this.lagBackSetbackAt = System.currentTimeMillis();
   }

   private TargetSelector buildTargetFilter(float searchPadding) {
      TargetSelector filter = new TargetSelector()
         .withPlayers(this.playersSetting.getValue())
         .withNeutrals(this.neutralsSetting.getValue())
         .withAnimals(this.animalsSetting.getValue())
         .withVillagers(this.villagersSetting.getValue())
         .withHostiles(this.hostilesSetting.getValue())
         .withCrystals(this.crystalsSetting.getValue())
         .withProjectiles(this.projectilesSetting.getValue())
         .withVehicles(this.vehiclesSetting.getValue());
      float wallSearchRange = this.getEffectiveRange(this.wallRangeSetting) + searchPadding;
      filter.wallRange(wallSearchRange);
      float visibleSearchRange = this.getEffectiveRange(this.rangeSetting) + searchPadding;
      filter.visibleRange(visibleSearchRange)
         .ignoreNamed(this.ignoreNamedSetting.getValue())
         .ignoreNakeds(this.ignoreNakedsSetting.getValue())
         .ignoreInvisibles(!this.invisibleSetting.getValue());

      filter.sortBy((this.sortingSetting.getValue()).getComparator()).filter(entity ->
         this.isWithinFov(entity) && this.isAttackablePlayer(entity)
      );
      return filter.useExtraRange(this.extraRangeSetting.getValue());
   }

   private boolean isAttackablePlayer(Entity entity) {
      if (entity instanceof Player player) {
         return !player.isSpectator() && !player.isCreative();
      }
      return true;
   }

   private InventoryUtils.SwapSlot findMaceSlot(Entity candidate) {
      AutoMaceModule am = getAutoMace();
      if (candidate instanceof Player) {
         if (!PlayerStateUtils.hasArmor((LivingEntity)((Player)candidate))) {
            if (am != null && !am.nakedsSetting.getValue()) {
               return NO_MACE;
            }
         }
      }

      if (am != null && am.isToggled()) {
         if (am.isStrikingTarget()) {
            Predicate strikingMacePredicate = (java.util.function.Predicate<net.minecraft.world.item.ItemStack>)ItemUtils::isMace;
            return InventoryUtils.findSwapSlot(strikingMacePredicate, this.alternativeMaceSetting.getValue());
         }
      }

      boolean densityAllowed = !ClientAccess.mc().player.isFallFlying() && PlayerStateUtils.getTrackedFallDistance() > 2.0F;
      Predicate<ItemStack> configuredMacePredicate = candidateStack ->
         ItemUtils.isMace(candidateStack) && (this.maceSetting.getValue()).matches(candidateStack);
      InventoryUtils.SwapSlot maceSlot = InventoryUtils.findSwapSlot(configuredMacePredicate, this.alternativeMaceSetting.getValue());
      if (maceSlot.isFound()) {
         ItemStack maceStack = maceSlot.getStack();
         ResourceKey densityEnchantment = Enchantments.DENSITY;
         if (EnchantmentUtils.hasEnchantment(densityEnchantment, maceStack) && !densityAllowed) {
            return NO_MACE;
         }
      }

      if (this.maceSetting.getValue() == AuraMaceChoice.SMART) {
         float smartFallDistance = PlayerStateUtils.getTrackedFallDistance();
         if (smartFallDistance > 3.0F && !maceSlot.isFound()) {
            Predicate fallbackMacePredicate = (java.util.function.Predicate<net.minecraft.world.item.ItemStack>)ItemUtils::isMace;

            return InventoryUtils.findSwapSlot(fallbackMacePredicate, this.alternativeMaceSetting.getValue());
         }
      }

      return maceSlot;
   }

   private Vec3 adjustAimOrigin(Vec3 origin) {
      if (RotationManager.isMovementSyncEnabled() && !RotationManager.isSilentRotationMode()) {
         Vec3 motionOffset = ClientContext.movementPredictionManager.getAdjustedLocalMotion();
         return origin.add(motionOffset);
      }

      return origin;
   }

   private boolean isAllowedWeapon(Item item) {
      ItemStack stack = item.getDefaultInstance();
      if (ItemUtils.isSword(stack) || item instanceof TridentItem || item instanceof AxeItem
         || ItemUtils.isMace(stack) || ItemUtils.isSpear(stack)) {
         return true;
      }
      if (!stack.is(ItemTags.PICKAXES)) {
         return false;
      }
      Predicate<ItemStack> alternativeWeaponPredicate = candidateStack ->
         ItemUtils.isSword(candidateStack) || candidateStack.getItem() instanceof AxeItem;
      return InventoryUtils.findHotbarSlot(alternativeWeaponPredicate) == -1;
   }

   private void sendAttack(Entity target) {
      if (target == null) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      boolean wasSprinting = player.isSprinting();
      boolean desiredSprint = !(this.magnetSetting.getValue() && this.rotateSetting.getValue());
      boolean changeSprint = desiredSprint != wasSprinting;
      if (RotationManager.is2b2tMode() && RotationManager.isMovementSyncEnabled() && wasSprinting && changeSprint) {
         changeSprint = false;
      }
      if (target.getType() == EntityType.END_CRYSTAL) {
         changeSprint = false;
      }
      if (changeSprint) {
         Action action = wasSprinting ? Action.STOP_SPRINTING : Action.START_SPRINTING;
         PacketSender.sendPlayerCommand(action);
      }
      BlockInteractionUtils.attackEntity(target);
      if (changeSprint) {
         Action action = wasSprinting ? Action.START_SPRINTING : Action.STOP_SPRINTING;
         PacketSender.sendPlayerCommand(action);
      }
      // In movement-sync mode CrystalInteractionManager replays the client-side
      // attack after the rotation packet; predicting it here as well applied the
      // hit twice (double sound, particles, knockback and health prediction).
      boolean deferredClientAttack = RotationManager.isMovementSyncEnabled() && !RotationManager.is2b2tMode();
      if (!PlayerStateUtils.isFallFlying() && !deferredClientAttack) {
         player.attack(target);
      }

      player.resetAttackStrengthTicker();
   }

   public static void bindModuleRegistry(ModuleRegistry modules) {
      antiCheat = (AntiCheatModule)modules.getModule(
         AntiCheatModule.class
      );
      multiTask = (MultiTaskModule)modules.getModule(
         MultiTaskModule.class
      );
      autoMace = (AutoMaceModule)modules.getModule(
         AutoMaceModule.class
      );
      AuraAttackReadiness.bindModuleRegistry(modules);
   }

   public AuraModule() {
      super("Aura", "Attacks entities nearby.", ModuleCategory.COMBAT, new String[]{"killaura", "forcefield", "ka"});
      this.sortingSetting = this.add(new EnumSetting<>("Sorting", EntitySortChoice.DISTANCE));
      this.lockSetting = this.add(new BooleanSetting("Lock", false));
      this.fovSetting = this.add(new NumberSetting<>("Fov", 180.0F, 0.0F, 180.0F).withUnit("°"));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 1.0F, 0.0F, 1.0F));
      this.rangeSetting = this.add(new NumberSetting<>("Range", 10.0F, 1.0F, 10.0F).withUnit("m"));
      this.wallRangeSetting = this.add(new NumberSetting<>("WallRange", 10.0F, 0.0F, 10.0F).withUnit("m"));
      this.extraRangeSetting = this.add(new BooleanSetting("ExtraRange", false));
      this.tPSSyncSetting = this.add(new BooleanSetting("TPSSync", false));
      Predicate<Object> pauseBaritoneVisibility = unused -> ClientContext.baritoneBridge != null && ClientContext.baritoneBridge.isAvailable();
      this.pauseBaritoneSetting = this.add(new BooleanSetting("PauseBaritone", false, pauseBaritoneVisibility));
      this.rotateSetting = this.add(new BooleanSetting("Rotate", false).markVisibilityDependency());
      this.magnetSetting = this.add(new BooleanSetting("Magnet", false).dependsOn(this.rotateSetting));
      this.offsetSetting = this.add(new NumberSetting<>("Offset", 180, -90, 180).withUnit("°").dependsOn(this.magnetSetting, this.rotateSetting));
      this.limitSetting = this.add(new NumberSetting<>("Limit", 1.0F, 0.0F, 1.0F).dependsOn(this.rotateSetting));
      this.renderSetting = this.add(new BooleanSetting("Render", false).markVisibilityDependency());
      this.typeSetting = this.add(new EnumSetting<>("Type", AuraTypeChoice.BOX).dependsOn(this.renderSetting));
      Predicate<Object> fillVisibility = unused -> this.renderSetting.isExpanded();
      this.fillSetting = this.add(new ColorSetting("Fill", new Color(1270716927, true), fillVisibility));
      Predicate<Object> outlineVisibility = unused -> this.renderSetting.isExpanded();
      this.outlineSetting = this.add(new ColorSetting("Outline", new Color(-759326209, true), outlineVisibility));
      Predicate<Object> lineWidthVisibility = unused -> this.renderSetting.isExpanded();
      this.lineWidthSetting = this.add(new NumberSetting<>("LineWidth", 1.0F, 0.1F, 2.0F, lineWidthVisibility));
      this.weaponsSetting = this.add(new BooleanSetting("Weapons", false).markAsGroup().markVisibilityDependency());
      this.weaponSetting = this.add(new EnumSetting<>("Weapon", AuraWeaponChoice.REQUIRE).dependsOn(this.weaponsSetting));
      Predicate<Object> swapVisibility = unused -> this.weaponSetting.getValue() == AuraWeaponChoice.SWAP;
      this.swapSetting = this.add(new EnumSetting<>("Swap", AuraSwapChoice.NORMAL, swapVisibility).dependsOn(this.weaponsSetting));
      this.maceSetting = this.add(new EnumSetting<>("Mace", AuraMaceChoice.NONE).dependsOn(this.weaponsSetting));
      this.alternativeMaceSetting = this.add(new BooleanSetting("AlternativeMace", false).dependsOn(this.weaponsSetting));
      this.lagBackSetting = this.add(new BooleanSetting("LagBack", false));
      this.pauseEatingSetting = this.add(new BooleanSetting("PauseEating", false));
      this.targetsSetting = this.add(new BooleanSetting("Targets", true).markAsGroup().markVisibilityDependency());
      this.playersSetting = this.add(new BooleanSetting("Players", true).markVisibilityDependency().dependsOn(this.targetsSetting));
      this.invisibleSetting = this.add(new BooleanSetting("Invisible", true).dependsOn(this.targetsSetting, this.playersSetting));
      this.ignoreNakedsSetting = this.add(new BooleanSetting("IgnoreNakeds", false).dependsOn(this.targetsSetting, this.playersSetting));
      Predicate<Object> animalsVisibility = unused -> this.targetsSetting.isExpanded();
      this.animalsSetting = this.add(new BooleanSetting("Animals", false, animalsVisibility));
      this.villagersSetting = this.add(new BooleanSetting("Villagers", false).dependsOn(this.targetsSetting));
      this.hostilesSetting = this.add(new BooleanSetting("Hostiles", true).dependsOn(this.targetsSetting));
      this.neutralsSetting = this.add(new BooleanSetting("Neutrals", false).dependsOn(this.targetsSetting));
      this.crystalsSetting = this.add(new BooleanSetting("Crystals", false).dependsOn(this.targetsSetting));
      this.projectilesSetting = this.add(new BooleanSetting("Projectiles", false).dependsOn(this.targetsSetting));
      this.vehiclesSetting = this.add(new BooleanSetting("Vehicles", false).dependsOn(this.targetsSetting));
      this.ignoreNamedSetting = this.add(new BooleanSetting("IgnoreNamed", false).dependsOn(this.targetsSetting));
      this.attackCooldown = new AuraAttackCooldown(this);
      this.attackReadiness = new AuraAttackReadiness(this);
      this.targetRenderer = new AuraTargetRenderer(this);
      this.restoreSlot = -1;
      this.fovSetting.setBoundaryLabel("OnSight", SettingLabelCondition.MIN);
      this.limitSetting.setBoundaryLabel("None", SettingLabelCondition.MIN);
      this.pauseBaritoneSetting.hideWithoutBaritone();
      AuraTargetRenderer renderer = this.targetRenderer;
      EventBus eventBus = ClientAccess.eventBus;
      eventBus.subscribe(renderer);
   }
}
