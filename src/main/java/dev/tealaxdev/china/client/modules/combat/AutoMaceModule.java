package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule.InfDurabilityChoice;
import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule.ModeChoice;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.AuraAttackEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.InputPressEvent;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.utils.inventory.ArmorSlot;
import dev.tealaxdev.china.client.utils.math.Vec3Utils;
import dev.tealaxdev.china.client.managers.SwingInteractionManager;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.inventory.ItemUtils;
import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
import dev.tealaxdev.china.client.utils.combat.DamageUtils;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.entity.SwingAction;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.combat.TargetSelector;
import dev.tealaxdev.china.client.settings.SettingLabelCondition;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.utils.combat.RaycastUtils;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.Keybind;
import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule;
import dev.tealaxdev.china.client.modules.movement.FireworksModule;
import dev.tealaxdev.china.client.utils.movement.ControlElytraFlyHandler;
import dev.tealaxdev.china.client.utils.movement.MovementPhysics;
import dev.tealaxdev.china.client.modules.movement.NoSlowModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.KeybindSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.EntitySortChoice;
import dev.tealaxdev.china.mixin.FireworkRocketEntityAccessor;

import java.awt.Color;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class AutoMaceModule extends Module {
   private static final int FAKE_FIREWORK_ENTITY_ID = -84800;
   private static AuraModule aura;
   private static ElytraFlyModule elytraFly;
   private static AutoArmorModule autoArmor;
   private static NoSlowModule noSlow;
   private static FireworksModule fireworks;
   private final Setting<EntitySortChoice> sortingSetting;
   private final Setting<Float> rangeSetting;
   private final Setting<Float> heightSetting;
   private final Setting<Boolean> smartSetting;
   private final Setting<Float> angleSetting;
   public final Setting<Boolean> nakedsSetting;
   private final Setting<Boolean> autoBoostSetting;
   private final Setting<Boolean> fakeFireworkSetting;
   private final Setting<Keybind> fakeFireworkBindSetting;
   private final Setting<Boolean> renderSetting;
   final Setting<Color> colorSetting;
   private final Setting<Boolean> targetsSetting;
   private final Setting<Boolean> playersSetting;
   private final Setting<Boolean> animalsSetting;
   private final Setting<Boolean> hostilesSetting;
   private final Setting<Boolean> neutralsSetting;
   private final AutoMaceTargetRenderer targetRenderer;
   private final AutoMaceStrikePlanner strikePlanner;
   private final ElapsedTimer boostTimer;
   private final ElapsedTimer strikeTimer;
   private final ElapsedTimer recentFlightTimer;
   private final ElapsedTimer standaloneAttackTimer;
   private final ElapsedTimer elytraSwapTimer;
   private float verticalDisplacement;
   private int savedChestplateSlot;
   private int pendingChestSwapSlot = -1;
   private boolean striking;
   private boolean maceAvailable;
   private boolean elytraSwapPending;
   private FireworkRocketEntity fakeFirework;
   private Entity target;

   private void restoreChestSwap() {
      if (this.pendingChestSwapSlot == -1) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || player.containerMenu != player.inventoryMenu) {
         return;
      }
      int swapSlot = this.pendingChestSwapSlot;
      int chestContainerSlot = ArmorSlot.CHESTPLATE.getContainerSlot();
      AbstractContainerMenu menu = player.containerMenu;
      if (swapSlot < 0 || swapSlot >= menu.slots.size() || chestContainerSlot >= menu.slots.size()) {
         this.pendingChestSwapSlot = -1;
         return;
      }
      // A deferred restore may find the saved slot repurposed; never swap a
      // non-chest item into the armor slot.
      if (!this.isChestArmor(menu.getSlot(swapSlot).getItem())) {
         this.pendingChestSwapSlot = -1;
         return;
      }
      InventoryUtils.swapMenuSlots(swapSlot, chestContainerSlot);
      this.pendingChestSwapSlot = -1;
   }

   private void retryChestSwapWhenPossible() {
      if (this.pendingChestSwapSlot == -1) {
         return;
      }
      this.restoreChestSwap();
      if (this.pendingChestSwapSlot == -1) {
         return;
      }
      if (this.isWorldUnavailable() || !this.isToggled()) {
         this.pendingChestSwapSlot = -1;
         return;
      }
      ClientAccess.mc().execute(this::retryChestSwapWhenPossible);
   }

   private boolean hasApproachPath(Entity candidate) {
      Vec3 eyePosition = ClientAccess.mc().player.getEyePosition();

      Vec3 targetPosition = candidate.position();

      Float rangeValue = this.rangeSetting.getValue();
      if (!eyePosition.closerThan(targetPosition, rangeValue.floatValue())) {
         return false;
      }

      AABB targetBounds = candidate.getBoundingBox().inflate(0.5D);
      int[] solidBlockCount = new int[]{0};
      Boolean blocked = BlockGetter.traverseBlocks(
         eyePosition,
         targetPosition,
         null,
         (ignoredEntity, position) -> {
            BlockPos statePosition = position;

            BlockState state = ClientAccess.mc().level.getBlockState(statePosition);
            BlockPos intersectionPosition = position;
//#if MC_1_21_5
            if (targetBounds.intersects(new net.minecraft.world.phys.AABB(intersectionPosition))) {
//#else
            if (targetBounds.intersects(intersectionPosition)) {
//#endif
               return null;
            }

            VoxelShape collisionShape = state.getCollisionShape(ClientAccess.mc().level, position);
            if (!collisionShape.isEmpty()) {
               if (++solidBlockCount[0] > 1) {
                  return true;
               }

               BlockPos airSpacePosition = position;
               if (this.hasNearbyAirSpace(airSpacePosition)) {
                  return null;
               }

               return true;
            } else {
               return null;
            }
         }, unused -> false
      );
      return !blocked;
   }

   private boolean isTargetInvalid(Entity candidate) {
      if (!candidate.isAlive()) {
         return true;
      }

      Vec3 eyePosition = ClientAccess.mc().player.getEyePosition();
      Vec3 targetPosition = candidate.position();

      Float rangeValue = this.rangeSetting.getValue();
      if (!eyePosition.closerThan(targetPosition, rangeValue.floatValue())) {
         return true;
      }

      ClientLevel level = ClientAccess.mc().level;
      int entityId = candidate.getId();

      if (level.getEntity(entityId) == null) {
         return true;
      }

      return ClientContext.socialRegistry.isFriendEntity(candidate);
   }

   public float[] getFlightRotation() {
      if (this.target == null) {
         var player = ClientAccess.mc().player;
         return new float[]{player.getYRot(), player.getXRot()};
      }

      Vec3 targetPosition = this.target.position();
      LocalPlayer player = ClientAccess.mc().player;

      Vec3 eyePosition = player.getEyePosition();
      float horizontalDistance = Vec3Utils.horizontalDistance(targetPosition, eyePosition);

      boolean reverseYaw = horizontalDistance < 12.0F;
      Vec3 offsetPosition = this.target.position();

      double targetHeight = this.target.getBbHeight();
      Vec3 targetTop = offsetPosition.add(0.0, targetHeight, 0.0);

      float[] targetRotation = RotationManager.getRotationsToPosition(targetTop);
      if (this.striking) {
         float[] strikeRotation = this.strikePlanner.rotation();
         return strikeRotation != null ? strikeRotation : targetRotation;
      }

      float[] flightRotation = new float[2];
      float targetYaw = targetRotation[0];
      int yawOffset;
      if (reverseYaw) {
         yawOffset = 180;
      } else {
         yawOffset = 0;
      }

      flightRotation[0] = Mth.wrapDegrees(targetYaw + yawOffset);

      Float angleValue = this.angleSetting.getValue();
      flightRotation[1] = -angleValue;
      return flightRotation;
   }

   private void refreshMaceAvailability() {
      this.maceAvailable = InventoryUtils.findHotbarSlot(ItemUtils::isMace) != -1
         || InventoryUtils.findInventorySlot(ItemUtils::isMace, true) != -1;
   }

   private void updateFlightRotation() {
      if (!this.isFlightControlActive()) {
         this.strikePlanner.reset();
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      double heightAboveTarget = player.getY() - this.target.getBoundingBox().maxY;
      double horizontalDistance = Vec3Utils.horizontalDistance(player.position(), this.target.position());
      if (heightAboveTarget > this.heightSetting.getValue() || this.hasOverheadCollision()) {
         this.striking = true;
      }

      boolean controlMode = elytraFly.isToggled()
         && elytraFly.modeSetting.getValue() == ElytraFlyModule.ModeChoice.CONTROL;
      if (this.striking && this.smartSetting.getValue()
         && (PlayerStateUtils.isLocalWearingElytra() || PlayerStateUtils.isFallFlying())) {
         double range = aura.getEffectiveRange(aura.rangeSetting);
         if (controlMode) {
            this.strikePlanner.updateControl(this.target, range,
               elytraFly.flightSpeedSetting.getValue() + fireworks.getAdditionalBoost(false),
               elytraFly.vSpeedSetting.getValue(), elytraFly.glideSetting.getValue());
         } else {
            double boostBudget = Double.POSITIVE_INFINITY;
            if (fireworks.isRocketBoostActive()) {
               Entity movingTarget = this.target.isPassenger() ? this.target.getVehicle() : this.target;
               boostBudget = MovementPhysics.getHorizontalSpeedKmh(movingTarget) <= 60.0D ? 10.0D : 0.0D;
            }
            this.strikePlanner.updateNormal(this.target, range, true, boostBudget);
         }
      } else {
         this.strikePlanner.reset();
      }

      if (controlMode && elytraFly.getActiveMode() instanceof ControlElytraFlyHandler control) {
         int verticalInput;
         if (this.strikePlanner.isActive()) {
            verticalInput = this.strikePlanner.shouldDescend() ? -1 : 0;
         } else if (this.striking) {
            verticalInput = horizontalDistance < elytraFly.flightSpeedSetting.getValue() * 3.0F ? -1 : 0;
         } else {
            verticalInput = 1;
         }
         control.setVerticalInputOverride(verticalInput);
      }

      RotationManager rotationManager = ClientContext.rotationManager;
      rotationManager.forceRotationOverride();
      rotationManager.requestRotation(this.getFlightRotation(), 2000, true);
   }

   private void performStandaloneAttack() {
      if (this.target == null || !this.striking || !this.standaloneAttackTimer.hasElapsed(500L)) {
         return;
      }
      if (ClientAccess.mc().player.distanceTo(this.target) > 4.5F) {
         return;
      }
      ItemStack held = ClientAccess.mc().player.getMainHandItem();
      if (ItemUtils.isMace(held)) {
         ClientAccess.mc().gameMode.attack(ClientAccess.mc().player, this.target);
         ClientAccess.mc().player.swing(InteractionHand.MAIN_HAND);
         this.standaloneAttackTimer.reset();
         this.striking = false;
         this.strikeTimer.reset();
         return;
      }

      InventoryUtils.SwapSlot maceSlot = InventoryUtils.findSwapSlot(ItemUtils::isMace, true);
      if (!maceSlot.isFound() || maceSlot.hand() == InteractionHand.OFF_HAND) {
         return;
      }
      int previous = InventoryUtils.getSelectedSlot();
      InventoryUtils.runWithSwap(previous, maceSlot, () -> {
         ClientAccess.mc().gameMode.attack(ClientAccess.mc().player, this.target);
         ClientAccess.mc().player.swing(InteractionHand.MAIN_HAND);
      });
      this.standaloneAttackTimer.reset();
      this.striking = false;
      this.strikeTimer.reset();
   }

   private void boostWithRocket() {
      if (this.target == null || !PlayerStateUtils.isFallFlying()) {
         return;
      }

      if (ClientAccess.mc().player.onGround()) {
         return;
      }

      if (EntityUtils.hasFirework(ClientAccess.mc().player)) {
         return;
      }

      if (!this.boostTimer.hasElapsed(400L)) {
         return;
      }

      if (this.fakeFireworkSetting.getValue()) {
         this.spawnFakeFirework();
         return;
      }

      int previousSlot = InventoryUtils.getSelectedSlot();
      Item rocketItem = Items.FIREWORK_ROCKET;

      InventoryUtils.SwapSlot rocketSlot = InventoryUtils.findSwapSlot(rocketItem, true);
      if (!rocketSlot.isFound()) {
         return;
      }
      InventoryUtils.swapTo(rocketSlot);
      MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
      LocalPlayer usePlayer = ClientAccess.mc().player;
      InteractionHand useHand = rocketSlot.hand();

      gameMode.useItem(usePlayer, useHand);
      SwingInteractionManager swingManager = ClientContext.swingManager;
      InteractionHand swingHand = rocketSlot.hand();
      SwingAction swingAction = SwingAction.INTERACT;

      swingManager.swing(swingHand, swingAction);
      InventoryUtils.swapBack(previousSlot, rocketSlot);
      this.boostTimer.reset();
   }

   private void spawnFakeFirework() {
      LocalPlayer player = ClientAccess.mc().player;
      ClientLevel level = ClientAccess.mc().level;
      if (player == null || level == null) {
         return;
      }
      this.removeFakeFirework();
      // The rocket exists only on this client and never comes from your
      // inventory, so the server gets no use-item packet and no item is used.
      ItemStack rocketStack = Items.FIREWORK_ROCKET.getDefaultInstance();
      rocketStack.set(DataComponents.FIREWORKS, new Fireworks(0, List.of()));
      FireworkRocketEntity rocket = new FireworkRocketEntity(level, rocketStack, player);
      // addEntity() drops any entity with the same id; a fresh entity has id 0.
      rocket.setId(FAKE_FIREWORK_ENTITY_ID);
      this.fakeFirework = rocket;
      level.addEntity(rocket);
      level.playLocalSound(
         player.getX(), player.getY(), player.getZ(),
         SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.AMBIENT, 3.0F, 1.0F, false
      );
      this.boostTimer.reset();
   }

   private void tickFakeFirework() {
      if (this.fakeFirework == null) {
         return;
      }
      FireworkRocketEntityAccessor rocket = (FireworkRocketEntityAccessor)this.fakeFirework;
      // A client-only rocket is never removed by the server, so drop it when
      // its vanilla lifetime runs out instead of letting it boost forever.
      if (this.fakeFirework.isRemoved() || rocket.getLife() > rocket.getLifeTime()) {
         this.removeFakeFirework();
      }
   }

   private void removeFakeFirework() {
      if (this.fakeFirework == null) {
         return;
      }
      if (!this.fakeFirework.isRemoved()) {
         this.fakeFirework.discard();
      }
      this.fakeFirework = null;
   }

   private void selectTarget() {
      Function<Entity, Integer> priority = this::getTargetPriority;
      Comparator<Entity> priorityComparator = Comparator.comparing(priority);

      Comparator<Entity> sortingComparator = (this.sortingSetting.getValue()).getComparator();
      Comparator<Entity> comparator = priorityComparator.thenComparing(sortingComparator);
      TargetSelector selector = new TargetSelector();
      Setting<Float> rangeSettingSnapshot = this.rangeSetting;

      float range;
      if (rangeSettingSnapshot.isAtMaximum()) {
         range = 2048.0F;
      } else {
         range = this.rangeSetting.getValue();
      }

      selector = selector.range(range);
      selector = selector.withPlayers(this.playersSetting.getValue());

      boolean ignoreNakeds = !this.nakedsSetting.getValue();
      selector = selector.ignoreNakeds(ignoreNakeds).filter((java.util.function.Predicate<net.minecraft.world.entity.Entity>)this::hasApproachPath);

      selector = selector.withAnimals(this.animalsSetting.getValue());

      selector = selector.withNeutrals(this.neutralsSetting.getValue());

      selector = selector.withHostiles(this.hostilesSetting.getValue());
      selector = selector.sortBy(comparator);

      this.target = selector.select();
   }

   private int getTargetPriority(Entity candidate) {
      if (candidate instanceof Player player) {
         return ClientContext.socialRegistry.isEnemyPlayer(player) ? 0 : 1;
      }
      return 1;
   }

   private boolean hasOverheadCollision() {
      int solidBlocks = 0;

      AABB bounds = ClientAccess.mc().player.getBoundingBox();
      bounds = bounds.setMinY(bounds.maxY);
      bounds = bounds.inflate(1.0D, 0.0, 1.0D);
      Iterator<BlockPos> positions = BlockPos.betweenClosed(bounds).iterator();

      while (positions.hasNext()) {
         BlockPos position = positions.next();
         position = position.above();

         VoxelShape collisionShape = ClientAccess.mc().level.getBlockState(position).getCollisionShape(ClientAccess.mc().level, position);
         if (!collisionShape.isEmpty()) {
            solidBlocks++;
         }
      }

      return solidBlocks > 3;
   }

   @Override
   public String getInfo() {
      if (this.target != null
         && this.target instanceof Player) {
         Object[] infoArguments = new Object[2];
         Entity nameTarget = this.target;

         infoArguments[0] = nameTarget.getName().getString();

         double distance = WorldUtils.getEntityDistance(this.target, false);
         infoArguments[1] = distance;

         return "%s, %.1f".formatted(infoArguments);
      } else {
         return null;
      }
   }

   @Override
   public void onEnable() {
      if (!this.isWorldUnavailable()) {
         // Finish a chestplate restore deferred while the module was disabled.
         this.restoreChestSwap();

         this.selectTarget();

         this.targetRenderer.reset();
         this.strikePlanner.reset();

         this.strikeTimer.clear();
         this.savedChestplateSlot = -1;
         if (ClientAccess.mc().player.containerMenu == ClientAccess.mc().player.inventoryMenu) {
            this.pendingChestSwapSlot = -1;
         }
         this.striking = false;
         this.elytraSwapPending = false;
         this.elytraSwapTimer.clear();
         this.standaloneAttackTimer.reset();
      }
   }

   @Override
   public void onDisable() {
      this.removeFakeFirework();
      if (!this.isWorldUnavailable()) {
         boolean savedSlotInvalid = false;
         if (this.savedChestplateSlot != -1) {
            int inventorySlot = this.savedChestplateSlot >= 36
               ? this.savedChestplateSlot - 36
               : this.savedChestplateSlot;
            ItemStack savedStack = ClientAccess.mc().player.getInventory().getItem(inventorySlot);
            savedSlotInvalid = !this.isChestArmor(savedStack);
         }

         if (!autoArmor.isToggled() && !savedSlotInvalid) {
            if (this.savedChestplateSlot != -1) {
               this.pendingChestSwapSlot = this.savedChestplateSlot;
            }
            this.restoreChestSwap();
            // restoreChestSwap() clears the pending slot on success. If a container
            // screen blocked it, retry on the client thread instead of losing the swap.
            this.retryChestSwapWhenPossible();
         } else {
            this.pendingChestSwapSlot = -1;
         }
      } else {
         this.pendingChestSwapSlot = -1;
      }

      this.target = null;
      this.striking = false;
      this.maceAvailable = false;
      this.savedChestplateSlot = -1;
      this.elytraSwapPending = false;
      this.elytraSwapTimer.clear();
      this.strikePlanner.reset();
      this.targetRenderer.reset();
      this.strikeTimer.clear();
      this.standaloneAttackTimer.reset();
   }

   private void refreshTarget() {
      if (this.target != null) {
         Entity targetSnapshot = this.target;

         if (this.isTargetInvalid(targetSnapshot)) {
            this.target = null;
         }
      }

      if (this.target == null) {
         this.selectTarget();
      }

      if (PlayerStateUtils.isInWater(ClientAccess.mc().player)) {
         this.target = null;
         this.striking = false;
      }
   }

   @EventHandler(priority = 150)
   public void steerFlightOnTick(LocalPlayerPreTickEvent event) {
      this.updateFlightRotation();
   }

   private void startGliding() {
      ClientAccess.mc().player.startFallFlying();
      PacketSender.sendStartFallFlying();
   }

   private boolean isChestArmor(ItemStack stack) {
      TagKey chestArmorTag = ItemTags.CHEST_ARMOR;

      return stack.is(chestArmorTag);
   }

   @EventHandler(priority = -100)
   public void finishStrikeStage(AuraAttackEvent event) {
      if (event.getStage() != EventStage.Pre) {
         if (this.striking
            && this.maceAvailable
            && this.target != null) {
            this.striking = false;

            this.strikeTimer.reset();
         }
      }
   }

   @EventHandler
   public void onMinecraftDisconnectEvent(MinecraftDisconnectEvent event) {
      this.removeFakeFirework();
      this.striking = false;
      this.target = null;

      this.strikeTimer.clear();
      this.strikePlanner.reset();
      this.elytraSwapPending = false;
      this.elytraSwapTimer.clear();
      // The chest swap bookkeeping refers to the old world's inventory menu;
      // restoring it after reconnecting would click a repurposed slot.
      this.savedChestplateSlot = -1;
      this.pendingChestSwapSlot = -1;

      this.targetRenderer.reset();
   }

   @EventHandler
   public void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      double previousY = ClientAccess.mc().player.yo;
      LocalPlayer player = ClientAccess.mc().player;

      double verticalDelta = previousY - player.getY();
      this.verticalDisplacement = (float)Math.max(0.0, verticalDelta);

      if (PlayerStateUtils.isFallFlying()) {
         this.recentFlightTimer.reset();
      }
   }

   @EventHandler
   public void onFakeFireworkBind(InputPressEvent event) {
      if (this.isWorldUnavailable() || ClientAccess.mc().screen != null) {
         return;
      }
      if (!this.fakeFireworkSetting.getValue()) {
         return;
      }
      Keybind binding = this.fakeFireworkBindSetting.getValue();
      if (binding == null || binding.isUnbound()) {
         return;
      }
      if (binding.mouse() != event.isMouse() || binding.code() != event.getCode()) {
         return;
      }
      this.spawnFakeFirework();
   }

   @EventHandler(priority = 100)
   public void prepareMaceTick(LocalPlayerPreTickEvent event) {
      this.tickFakeFirework();
      this.refreshMaceAvailability();
      this.refreshTarget();
      this.refreshElytraSwapState();
      boolean infiniteDurabilityMode = false;

      if (elytraFly.isToggled()) {
         Setting<InfDurabilityChoice> durabilitySettingSnapshot = elytraFly.infDurabilitySetting;

         infiniteDurabilityMode = !(durabilitySettingSnapshot.getValue()).isDisabled();
      }

      if (!infiniteDurabilityMode && (this.target == null || !this.maceAvailable)) {
         this.restoreChestSwap();
         return;
      }
      if (this.target == null) {
         return;
      }

      if (this.renderSetting.getValue()) {
         this.targetRenderer.addTargetMarker(this.target);
      }

      if (this.autoBoostSetting.getValue()) {
         this.boostWithRocket();
      }

      autoArmor.skipNextArmorUpdate();

      if (!this.striking) {
         this.restoreChestSwap();
         this.updateLaunchState();
         return;
      }

      LocalPlayer player = ClientAccess.mc().player;
      if (player.onGround()) {
         this.striking = false;
         return;
      }
      if (player.getY() < this.target.getY() - this.target.getBbHeight()) {
         this.striking = false;
         return;
      }

      float effectiveRange = this.getStrikeRange() + this.verticalDisplacement * 2.0F;
      if (noSlow.isGrimStrictInventoryEnabled()) {
         effectiveRange += this.verticalDisplacement;
      }
      if (elytraFly.modeSetting.getValue() == ElytraFlyModule.ModeChoice.CONTROL) {
         effectiveRange += elytraFly.vSpeedSetting.getValue();
      }

      Vec3 nearestPoint = BoundingBoxUtils.clampToBounds(player.getEyePosition(), this.target.getBoundingBox());
      boolean withinAttackRange = player.getEyePosition().distanceToSqr(nearestPoint) <= (double)effectiveRange * effectiveRange
         || this.strikePlanner.isActive()
            && this.strikePlanner.hitTicks() <= (noSlow.isGrimStrictInventoryEnabled() ? 1 : 0);
      if (!withinAttackRange) {
         return;
      }

      if (!aura.isToggled() || aura.getTarget() != this.target) {
         this.performStandaloneAttack();
      }
   }

   private void updateLaunchState() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player.onGround()) {
         if (this.strikeTimer.hasElapsed(500L)) {
            ClientContext.inputOverrides.requestJump(true);
         }
         return;
      }
      if (PlayerStateUtils.isFallFlying()) {
         return;
      }
      if (!PlayerStateUtils.isLocalWearingElytra()) {
         if (this.savedChestplateSlot != -1 && !this.elytraSwapPending) {
            this.pendingChestSwapSlot = this.savedChestplateSlot;
            this.savedChestplateSlot = -1;
            this.restoreChestSwap();
            return;
         }
         this.equipElytra();
         return;
      }
      if (!EntityUtils.hasCollisionBelow(player)) {
         this.startGliding();
      }
   }

   private float getStrikeRange() {
      Object auraRangeValue = aura.rangeSetting.getValue();
      // Pick the wall range whenever the target is not actually visible. The
      // two ranges being equal makes the choice irrelevant, so skip the
      // raycast in that case instead of forcing the visible range.
      boolean visibleTarget = Objects.equals(auraRangeValue, aura.wallRangeSetting.getValue())
         || RaycastUtils.hasVisibleEntitySample(this.target);
      return aura.getEffectiveRange(visibleTarget ? aura.rangeSetting : aura.wallRangeSetting);
   }

   private void refreshElytraSwapState() {
      if (!this.elytraSwapPending) {
         return;
      }
      if (PlayerStateUtils.isLocalWearingElytra() || this.elytraSwapTimer.hasElapsed(1000L)) {
         this.elytraSwapPending = false;
      }
   }

   private boolean hasNearbyAirSpace(BlockPos position) {
      int airBlocks = 0;
      AABB bounds = new AABB(position);

      bounds = bounds.inflate(0.5D, -0.5D, 0.5D);
      Iterator<BlockPos> positions = BlockPos.betweenClosed(bounds).iterator();

      while (positions.hasNext()) {
         BlockPos neighbor = positions.next();

         VoxelShape collisionShape = ClientAccess.mc().level.getBlockState(neighbor).getCollisionShape(ClientAccess.mc().level, neighbor);
         if (collisionShape.isEmpty()) {
            airBlocks++;
         }
      }

      return airBlocks > 2;
   }

   public boolean isStrikingTarget() {
      return this.target != null
         && this.striking;
   }

   public boolean shouldSuppressGrimBoost() {
      if (!this.isToggled() || !this.maceAvailable || this.target == null
         || !(this.target.distanceTo(ClientAccess.mc().player) <= 10.0F)) {
         return false;
      }
      Entity movingTarget = this.target.isPassenger() ? this.target.getVehicle() : this.target;
      return MovementPhysics.getHorizontalSpeedKmh(movingTarget) <= 60.0D;
   }

   public boolean isFlightControlActive() {
      if (this.target != null) {
         if (!this.recentFlightTimer.hasElapsed(100L)
            && this.maceAvailable) {
            return true;
         }
      }

      return false;
   }

   private void equipElytra() {
      if (this.savedChestplateSlot != -1 || this.elytraSwapPending) {
         return;
      }
      int elytraInventorySlot = InventoryUtils.findInventorySlot(
         stack -> stack.is(Items.ELYTRA) && DamageUtils.getDurabilityPercent(stack) > 1, false
      );
      int elytraContainerSlot = InventoryUtils.toMenuSlot(elytraInventorySlot);
      if (elytraContainerSlot == -1) {
         return;
      }
      Inventory inventory = ClientAccess.mc().player.getInventory();
      int chestInventorySlot = ArmorSlot.CHESTPLATE.getInventoryIndex();
      ItemStack previousChestStack = inventory.getItem(chestInventorySlot);
      this.elytraSwapPending = true;
      this.elytraSwapTimer.reset();
      InventoryUtils.swapMenuSlots(elytraContainerSlot, ArmorSlot.CHESTPLATE.getContainerSlot());
      if (this.isChestArmor(previousChestStack)) {
         this.savedChestplateSlot = elytraContainerSlot;
      }
   }

   public static void bindReferencedModules(ModuleRegistry modules) {
      aura = (AuraModule)modules.getModule(
         AuraModule.class
      );
      elytraFly = (ElytraFlyModule)modules.getModule(
         ElytraFlyModule.class
      );
      autoArmor = (AutoArmorModule)modules.getModule(
         AutoArmorModule.class
      );
      noSlow = (NoSlowModule)modules.getModule(
         NoSlowModule.class
      );
      fireworks = (FireworksModule)modules.getModule(FireworksModule.class);
   }

   private static String createDescription() {
      String warningColor = String.valueOf(ChatFormatting.RED);
      return "Automatically flies towards an enemy to smash them.\n" + warningColor + "Aura integration is optional.";
   }

   public AutoMaceModule() {
      super("AutoMace", createDescription(), ModuleCategory.COMBAT, new String[0]);
      this.sortingSetting = this.add(new EnumSetting<>("Sorting", EntitySortChoice.CROSSHAIR));
      this.rangeSetting = this.add(new NumberSetting<>("Range", 64.0F, 16.0F, 256.0F).withUnit("m"));
      this.smartSetting = this.add(new BooleanSetting("Smart", true));
      this.heightSetting = this.add(new NumberSetting<>("Height", 15.0F, 5.0F, 30.0F).withUnit("m"));
      this.angleSetting = this.add(new NumberSetting<>("Angle", 75.0F, 45.0F, 90.0F).withUnit("°"));
      this.autoBoostSetting = this.add(new BooleanSetting("AutoBoost", true).markVisibilityDependency());
      this.fakeFireworkSetting = this.add(new BooleanSetting("FakeFirework", false).dependsOn(this.autoBoostSetting));
      this.fakeFireworkBindSetting = this.add(new KeybindSetting("FakeFirework Bind", Keybind.UNBOUND).dependsOn(this.fakeFireworkSetting));
      this.renderSetting = this.add(new BooleanSetting("Render", false).markVisibilityDependency());
      this.colorSetting = this.add(new ColorSetting("Color", new Color(-4351489, true)).dependsOn(this.renderSetting));
      this.targetsSetting = this.add(new BooleanSetting("Targets", false).markAsGroup().markVisibilityDependency());
      this.playersSetting = this.add(new BooleanSetting("Players", true).dependsOn(this.targetsSetting));
      this.nakedsSetting = this.add(new BooleanSetting("Nakeds", false).dependsOn(this.targetsSetting, this.playersSetting));
      this.animalsSetting = this.add(new BooleanSetting("Animals", false).dependsOn(this.targetsSetting));
      this.hostilesSetting = this.add(new BooleanSetting("Hostiles", false).dependsOn(this.targetsSetting));
      this.neutralsSetting = this.add(new BooleanSetting("Neutrals", false).dependsOn(this.targetsSetting));
      this.targetRenderer = new AutoMaceTargetRenderer(this);
      this.strikePlanner = new AutoMaceStrikePlanner();
      this.boostTimer = new ElapsedTimer();
      this.strikeTimer = new ElapsedTimer();
      this.recentFlightTimer = new ElapsedTimer();
      this.standaloneAttackTimer = new ElapsedTimer();
      this.elytraSwapTimer = new ElapsedTimer();
      this.rangeSetting.setBoundaryLabel("Unlimited", SettingLabelCondition.MAX);
      AutoMaceTargetRenderer renderer = this.targetRenderer;
      EventBus eventBus = ClientAccess.eventBus;
      eventBus.subscribe(renderer);
   }
}
