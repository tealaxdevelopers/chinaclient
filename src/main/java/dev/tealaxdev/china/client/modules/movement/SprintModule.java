package dev.tealaxdev.china.client.modules.movement;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.InventoryStateManager;
import dev.tealaxdev.china.client.events.CancellableEvent;
import dev.tealaxdev.china.client.events.ClientPacketListenerHandleExplosionEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.RotationRequestEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerAiStepEvent;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;
import dev.tealaxdev.china.client.events.LocalPlayerSendPositionEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeUseItemOnEvent;
import dev.tealaxdev.china.client.events.PlayerAttackEvent;
import dev.tealaxdev.china.client.utils.movement.MovementPhysics;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.movement.WallsVelocityHandler;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.access.LocalPlayerTickAccess;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.utils.combat.RotationRequest;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.integrations.ProtocolCompatibility;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.modules.player.RotationLockModule;
import dev.tealaxdev.china.client.modules.player.ScaffoldModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.AntiCheatRotationsChoice;
import dev.tealaxdev.china.mixin.EntityAccessor;
import dev.tealaxdev.china.mixin.LocalPlayerAccessor;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class SprintModule extends Module {
   public static boolean forceSprintKeyDown;

   private static ElytraFlyModule elytraFlyModule;
   private static LongJumpModule longJumpModule;
   private static FastFallModule fastFallModule;
   private static SpeedModule speedModule;
   private static FastWebModule fastWebModule;
   private static AntiCheatModule antiCheatModule;
   private static NoSlowModule noSlowModule;
   private static FlightModule flightModule;
   private static RotationLockModule rotationLockModule;
   private static ScaffoldModule scaffoldModule;
   final Setting<ModeChoice> modeSetting;
   private final Setting<Boolean> stopInLiquidsSetting;
   private final Setting<Boolean> inBlocksSetting;
   public final Setting<Boolean> directionSpoofSetting;
   public final Setting<Boolean> keepSetting;
   private final Setting<Boolean> grimKeepSetting;
   private final Setting<Boolean> vanillaSlowdownSetting;
   private final Setting<Boolean> adjustSetting;
   private final Setting<Float> factorSetting;
   final Setting<Boolean> boostSetting;
   private final Setting<Float> boostSpeedSetting;
   private final ElapsedTimer explosionBoostTimer;
   private Vec2 previousMoveVector;
   private float explosionBoostSpeed;
   private boolean wasSprintingBeforeAttack;
   private boolean fallFlyingSinceGround;

   @Override
   public String getInfo() {
      return FontRenderer.capitalize(this.modeSetting.getValue().getName());
   }

   private void updateDirectionSpoof(CancellableEvent event) {
      if (!this.directionSpoofSetting.getValue() || ClientContext.baritoneBridge.isPathingOrCalculating()) {
         return;
      }
      if (this.isWorldUnavailable()) {
         return;
      }

      if (this.isSprintSuppressed()) {
         return;
      }
      if (this.shouldDeferToVanillaSprinting()) {
         return;
      }

      if (!MovementPhysics.isLocalPlayerMoving()) {
         return;
      }
      if (PlayerStateUtils.isFallFlying()) {
         return;
      }
      if (ClientAccess.mc().player.input.hasForwardImpulse()) {
         return;
      }
      if (flightModule.isToggled()) {
         return;
      }
      // RotationLock owns the outgoing yaw while it is active; spoofing the
      // movement direction on top of it would fight the locked rotation.
      if (rotationLockModule != null && rotationLockModule.isToggled()) {
         return;
      }

      if (event instanceof LocalPlayerSendPositionEvent positionEvent) {
         float yaw = MovementPhysics.getMovementYaw();
         positionEvent.setYaw(yaw);
      } else {
         RotationManager rotationManager = ClientContext.rotationManager;
         float[] rotations = new float[2];
         rotations[0] = MovementPhysics.getMovementYaw();
         rotations[1] = ClientAccess.mc().player.getXRot();
         rotationManager.requestRotation(rotations, (byte)0, true);

         ClientContext.rotationManager.useRequestedYawForPriority((byte)0);
      }
   }

   @EventHandler(priority = 100)
   private void onLocalPlayerSendPositionEvent(LocalPlayerSendPositionEvent event) {
      if (this.modeSetting.getValue() == SprintModule.ModeChoice.INSTANT) {
         this.updateDirectionSpoof(event);
      }
   }

   @EventHandler
   private void onMultiPlayerGameModeUseItemOnEvent(MultiPlayerGameModeUseItemOnEvent event) {
      if (ClientContext.baritoneBridge.isPathingOrCalculating()) {
         return;
      }
      if (!antiCheatModule.movementSyncSetting.getValue()) {
         return;
      }
      if (antiCheatModule.rotationsSetting.getValue() != AntiCheatRotationsChoice.SILENT) {
         return;
      }

      float rotationDifference = this.getRotationDifference();
      boolean hasLargeRotation = false;
      if (rotationDifference >= 5.0F) {
         if (this.modeSetting.getValue() != SprintModule.ModeChoice.LEGIT) {
            hasLargeRotation = true;
         }
      }

      if (this.shouldDeferToVanillaSprinting() && !hasLargeRotation) {
         return;
      }

      RotationRequest request = ClientContext.rotationManager.getRequest();
      boolean hasForwardMovement = ClientAccess.mc().player.input.hasForwardImpulse() || hasLargeRotation;
      boolean hasHigherPriority = request != null && request.priority() > 0;
      if (!this.directionSpoofSetting.getValue() || hasHigherPriority || !hasForwardMovement) {
         return;
      }

      ClientLevel level = ClientAccess.mc().level;
      BlockPos hitPosition = event.getHitResult().getBlockPos();
      if (level.getBlockEntity(hitPosition) == null) {
         InteractionHand hand = event.getHand();
         if (this.hasFoodComponentInHand(hand)) {
            MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
            LocalPlayer player = ClientAccess.mc().player;
            InteractionHand useHand = event.getHand();
            gameMode.useItem(player, useHand);
            event.cancel();
            return;
         }
      }

      LocalPlayerTickAccess serverRotations = (LocalPlayerTickAccess)ClientAccess.mc().player;
      double x = ClientAccess.mc().player.getX();
      double y = ClientAccess.mc().player.getY();
      double z = ClientAccess.mc().player.getZ();
      float yaw = ClientAccess.mc().player.getYRot();
      float pitch = ClientAccess.mc().player.getXRot();
      boolean onGround = ClientAccess.mc().player.onGround();
      PacketSender.sendPositionRotation(x, y, z, yaw, pitch, onGround);
      float serverYaw = ClientAccess.mc().player.getYRot();
      serverRotations.cnclient$updateServer(serverYaw, ClientAccess.mc().player.getXRot());
   }

   @EventHandler
   private void onClientPacketListenerHandleExplosionEvent(ClientPacketListenerHandleExplosionEvent event) {
      if (ClientContext.baritoneBridge.isPathingOrCalculating()) {
         return;
      }
      Vec3 explosionPosition = new Vec3(event.getCenterX(), event.getCenterY(), event.getCenterZ());
      if (!MovementPhysics.isLocalPlayerMoving()) {
         return;
      }
      if (!ClientContext.serverStateManager.getSetbackTimer().hasElapsed(750L)) {
         return;
      }
      if (!this.boostSetting.getValue()) {
         return;
      }
      double squaredDistance = ClientAccess.mc().player.distanceToSqr(explosionPosition);
      double distance = Math.sqrt(squaredDistance);
      if (distance > 6.0D) {
         return;
      }
      this.explosionBoostTimer.reset();
      double impulseX = event.getVelocityX();
      double impulseZ = event.getVelocityZ();
      float horizontalImpulse = (float)Math.hypot(impulseX, impulseZ);
      Float boostMultiplier = this.boostSpeedSetting.getValue();
      this.explosionBoostSpeed = horizontalImpulse * boostMultiplier;
   }

   @EventHandler(priority = 1000)
   private void onLocalPlayerMoveEvent(LocalPlayerMoveEvent event) {
      if (PlayerStateUtils.isFallFlying()) {
         this.fallFlyingSinceGround = true;
      } else {
         if (ClientAccess.mc().player.onGround()) {
            this.fallFlyingSinceGround = false;
         }
      }
      if (ClientContext.baritoneBridge.isPathingOrCalculating() || this.isWorldUnavailable()) {
         return;
      }
      if (this.isSprintSuppressed()) {
         return;
      }
      if (this.modeSetting.getValue() != SprintModule.ModeChoice.INSTANT) {
         return;
      }
      if (PlayerStateUtils.isHungerLimited()) {
         return;
      }
      if (PlayerStateUtils.isFallFlying()) {
         return;
      }
      if (ClientAccess.mc().player.getAbilities().flying) {
         return;
      }
      if (ClientAccess.mc().player.isInWater()) {
         return;
      }
      if (ClientAccess.mc().player.isInLava()) {
         return;
      }
      if (ClientAccess.mc().player.isShiftKeyDown()) {
         return;
      }
      if (ClientAccess.mc().player.isVisuallySwimming() || fastFallModule.suppressSprint) {
         return;
      }
      if (longJumpModule.isToggled()) {
         return;
      }
      if (speedModule.isToggled()) {
         return;
      }
      if (!ClientAccess.mc().player.onGround() && this.fallFlyingSinceGround) {
         return;
      }

      Boolean slowdownEnabled = this.vanillaSlowdownSetting.getValue();
      double movementSpeed = MovementPhysics.getBaseMoveSpeed(slowdownEnabled);
      if (this.adjustSetting.getValue()) {
         Float multiplier = this.factorSetting.getValue();
         movementSpeed *= multiplier.floatValue();
      }

      if (ClientContext.serverStateManager.getSetbackTimer().hasElapsed(500L)) {
         double currentX = event.getX();
         double currentZ = event.getZ();
         double currentSpeed = Math.hypot(currentX, currentZ);
         movementSpeed = Math.max(movementSpeed, currentSpeed);
      }
      if (this.vanillaSlowdownSetting.getValue()) {
         ClientLevel level = ClientAccess.mc().level;
         BlockPos velocityPosition = ((EntityAccessor)ClientAccess.mc().player).cnclient$getVelocityAffectingPos();
         Block velocityBlock = level.getBlockState(velocityPosition).getBlock();
         if (velocityBlock == Blocks.SLIME_BLOCK) {
            if (!noSlowModule.isSlimeSlowdownDisabled()) {
               movementSpeed *= 0.7D;
            }
         }
         movementSpeed *= velocityBlock.getSpeedFactor();
      }
      if (this.boostSetting.getValue()) {
         if (!this.explosionBoostTimer.hasElapsed(500L)) {
            movementSpeed += this.explosionBoostSpeed;
         }
      }
      MovementPhysics.applyHorizontalMotion(event, movementSpeed);
   }

   @EventHandler
   private void onLocalPlayerAiStepEvent(LocalPlayerAiStepEvent event) {
      if (ClientContext.baritoneBridge.isPathingOrCalculating() || this.isWorldUnavailable()) {
         return;
      }
      if (this.isSprintSuppressed()) {
         return;
      }
      if (this.shouldDeferToVanillaSprinting()) {
         return;
      }
      if (RotationManager.isMovementSyncEnabled()) {
         if (this.directionSpoofSetting.getValue()) {
            if (this.consumeMoveVectorChange() || ClientAccess.mc().player.zza <= 0.0F) {
               this.setPlayerSprinting(false);
               return;
            }
         }
      }
      boolean sprinting = this.canStartSprinting();
      this.setPlayerSprinting(sprinting);
   }

   @EventHandler
   private void onPlayerAttackEvent(PlayerAttackEvent event) {
      if (!ClientContext.baritoneBridge.isPathingOrCalculating()) {
         if (this.keepSetting.getValue()) {
            if (event.getStage() == EventStage.Pre) {
               if (this.grimKeepSetting.getValue()) {
                  this.sendGrimCooldownReset();
               }
               LocalPlayer sprintPlayer = ClientAccess.mc().player;
               this.wasSprintingBeforeAttack = sprintPlayer.isSprinting();
               if (this.wasSprintingBeforeAttack) {
                  LocalPlayer packetPlayer = ClientAccess.mc().player;
                  PacketSender.sendPlayerCommand(packetPlayer, Action.STOP_SPRINTING);
               }
            } else if (this.wasSprintingBeforeAttack) {
               LocalPlayer sprintPlayer = ClientAccess.mc().player;
               sprintPlayer.setSprinting(true);
               LocalPlayer packetPlayer = ClientAccess.mc().player;
               PacketSender.sendPlayerCommand(packetPlayer, Action.START_SPRINTING);
            }
         }
      }
   }

   /**
    * Runs before the attack packet is written. A main-hand swing resets the
    * server's idea of the attack cooldown, so the post-hit slowdown is not
    * part of the movement prediction. The client's own cooldown and the
    * server-side cooldown ticker are untouched; only an extra swing is sent.
    */
   public void onPreAttackPacket() {
      if (!this.keepSetting.getValue() || !this.grimKeepSetting.getValue()) {
         return;
      }
      if (ProtocolCompatibility.getTargetVersion().olderEq_1_21_1()) {
         return;
      }
      PacketSender.sendDirect(new ServerboundSwingPacket(InteractionHand.MAIN_HAND));
   }

   /**
    * Grim (GrimAnticheat/Grim#2849) resets its attack cooldown when the held item changes, while the
    * server only compares the held item once per tick. Switching away and straight back right before
    * the hit therefore clears Grim's cooldown without touching the real one, so the sprint kept after
    * the attack is not punished. The packets go straight to the channel so no other module sees a
    * slot change, and the server ends on the same slot it started on.
    */
   private void sendGrimCooldownReset() {
      // From 1.21.2 the client announces the end of its tick, and Grim only
      // refreshes its held-item cooldown at that packet: a switch away and
      // back inside the tick is invisible to it, so the packets would only
      // add noise on 1.21.2+ servers. Newer servers are handled by
      // onPreAttackPacket() instead, which runs before the attack packet.
      if (!ProtocolCompatibility.getTargetVersion().olderEq_1_21_1()) {
         return;
      }
      InventoryStateManager inventory = ClientContext.inventoryStateManager;
      if (inventory == null) {
         return;
      }
      int slot = inventory.getServerSelectedSlot();
      if (slot < 0 || slot > 8) {
         return;
      }
      int resetSlot = this.findCooldownResetSlot(slot);
      if (resetSlot < 0) {
         return;
      }
      PacketSender.sendDirect(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(resetSlot));
      PacketSender.sendDirect(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(slot));
   }

   /**
    * Grim only treats a held-slot packet as an item change when the item
    * actually differs (same-type damageable stacks are considered unchanged),
    * so blindly using the next slot can leave the cooldown untouched.
    *
    * @param currentSlot server-side selected hotbar slot
    * @return a hotbar slot holding a different item type, or -1 if none does
    */
   private int findCooldownResetSlot(int currentSlot) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return -1;
      }
      Item held = player.getInventory().getItem(currentSlot).getItem();
      for (int offset = 1; offset < 9; offset++) {
         int candidate = (currentSlot + offset) % 9;
         if (player.getInventory().getItem(candidate).getItem() != held) {
            return candidate;
         }
      }
      return -1;
   }

   private boolean hasWaterBelowWhileAirborne() {
      if (ClientAccess.mc().player.onGround()) {
         return false;
      }

      ClientLevel eyeLevel = ClientAccess.mc().level;
      Vec3 eyePosition = ClientAccess.mc().player.getEyePosition();
      BlockPos eyeBlockPosition = BlockPos.containing(eyePosition);
      if (eyeLevel.isWaterAt(eyeBlockPosition)) {
         return false;
      }

      AABB expandedBounds = ClientAccess.mc().player.getBoundingBox().expandTowards(0.0, -0.1D, 0.0);
      Stream<BlockPos> positions = BlockPos.betweenClosedStream(expandedBounds);
      Predicate<BlockPos> isWater = position -> ClientAccess.mc().level.isWaterAt(position);
      return positions.anyMatch(isWater);
   }

   private boolean isSprintSuppressed() {
      if (ClientContext.inputOverrides.isSprintBlocked()) {
         return true;
      }
      if (noSlowModule.isUsingItemInConstantiamMode()) {
         return true;
      }
      if (ClientAccess.mc().player.isShiftKeyDown()) {
         return true;
      }
      if (ClientContext.baritoneBridge.isAvailable()
         && ClientContext.baritoneBridge.isPathingOrCalculating()) {
         return true;
      }
      if (PlayerStateUtils.isInLiquid(ClientAccess.mc().player)) {
         if (this.stopInLiquidsSetting.getValue()) {
            return true;
         }
      }
      if (elytraFlyModule.isToggled()) {
         if (elytraFlyModule.modeSetting.getValue() == ElytraFlyModule.ModeChoice.BOUNCE) {
            if (elytraFlyModule.isElytraEquipped()) {
               return true;
            }
         }
      }
      if (scaffoldModule != null
         && scaffoldModule.isToggled()
         && scaffoldModule.stopSprintingSetting.getValue()) {
         return true;
      }
      return false;
   }

   public boolean shouldDeferToVanillaSprinting() {
      if (ClientContext.inputOverrides.isSprintBlocked()) {
         return false;
      }
      if (antiCheatModule.is2b2tEnabled()
         && ClientAccess.mc().player != null
         && ClientAccess.mc().player.containerMenu != ClientAccess.mc().player.inventoryMenu) {
         return true;
      }
      if (this.isSprintInBlocksRestricted()) {
         if (WallsVelocityHandler.hasUsableGroundCollision()) {
            return true;
         }
      }
      if (this.fallFlyingSinceGround) {
         return true;
      }
      RotationManager rotationManager = ClientContext.rotationManager;
      boolean hasUnreadyRotation = false;
      if (rotationManager.getRequest() != null) {
         if (!ClientContext.rotationManager.isRequestedYawUsedForMovement()) {
            hasUnreadyRotation = true;
         }
      }
      if (this.directionSpoofSetting.getValue()) {
         Setting<ModeChoice> mode = this.modeSetting;
         if (mode.getValue() == SprintModule.ModeChoice.RAGE && hasUnreadyRotation) {
            return true;
         }
      }
      Setting<ModeChoice> mode = this.modeSetting;
      return mode.getValue() == SprintModule.ModeChoice.LEGIT;
   }

   public void setPlayerSprinting(boolean sprinting) {
      try {
         ClientAccess.mc().player.setSprinting(sprinting);
      } catch (Exception ignoredFailure) {
      }
   }

   private boolean consumeMoveVectorChange() {
      Vec2 currentVector = ClientAccess.mc().player.input.moveVector;
      boolean changed;
      if (this.previousMoveVector != null) {
         changed = !currentVector.equals(this.previousMoveVector);
      } else {
         changed = true;
      }
      this.previousMoveVector = currentVector;
      return changed;
   }

   private float getRotationDifference() {
      float[] rotations = ClientContext.playerStateTracker.getPacketRotations();
      float sourceYaw = rotations[0];
      float playerYaw = ClientAccess.mc().player.getYRot();
      float yawDifference = Mth.degreesDifferenceAbs(sourceYaw, playerYaw);
      float sourcePitch = rotations[1];
      float pitchDifference = sourcePitch - ClientAccess.mc().player.getXRot();
      return yawDifference + Math.abs(pitchDifference);
   }

   private boolean hasMovementSpeedFactorChange() {
      Vec2 inputVector = ClientAccess.mc().player.input.moveVector;
      Vec2 adjustedVector = ((LocalPlayerAccessor)ClientAccess.mc().player)
         .cnclient$applyMovementSpeedFactors(inputVector);
      float inputLength = inputVector.length();
      float lengthDifference = inputLength - adjustedVector.length();
      double absoluteDifference = Math.abs(lengthDifference);
      return absoluteDifference > 0.05D;
   }

   public boolean isSprintInBlocksRestricted() {
      if (this.inBlocksSetting.isVisible()) {
         return !this.inBlocksSetting.getValue();
      }
      return false;
   }

   public boolean canStartSprinting() {
      if (this.isSprintSuppressed()) {
         return false;
      }
      if (this.directionSpoofSetting.getValue()) {
         if (PlayerStateUtils.isFallFlying()) {
            return false;
         }
      }
      if (PlayerStateUtils.isHungerLimited()) {
         return false;
      }
      if (this.hasWaterBelowWhileAirborne()) {
         return false;
      }
      if (this.shouldDeferToVanillaSprinting()) {
         return false;
      }
      if (ClientAccess.mc().player.horizontalCollision && !ClientAccess.mc().player.minorHorizontalCollision) {
         return false;
      }
      if (this.hasMovementSpeedFactorChange()) {
         return true;
      }
      if (fastWebModule.isGrimEnabled()) {
         if (PlayerStateUtils.isInCobweb(ClientAccess.mc().player)) {
            int ticks = ClientContext.playerStateTracker.getGroundedTicks();
            if (ticks < 2) {
               return false;
            }
            if (ClientAccess.mc().player.input.keyPresses.jump()) {
               return false;
            }
         }
      }
      return ClientAccess.mc().player.input.getMoveVector().lengthSquared() > 0.0F;
   }

   @EventHandler
   private void onPacketReceive(
      PacketEvent.Receive event
   ) {
      if (event.getPacket() instanceof ClientboundPlayerPositionPacket) {
         // Receive handlers run on the netty thread; the field is read by the
         // movement code on the client thread.
         ClientAccess.mc().execute(() -> this.explosionBoostSpeed = 0.0F);
      }
   }

   @EventHandler(priority = 100)
   private void onDirectionUpdateEvent(RotationRequestEvent event) {
      if (this.modeSetting.getValue() != SprintModule.ModeChoice.INSTANT) {
         this.updateDirectionSpoof(event);
      }
   }

   private boolean hasFoodComponentInHand(InteractionHand hand) {
      return ClientAccess.mc().player.getItemInHand(hand).has(DataComponents.FOOD);
   }
   public static void bindReferencedModules(ModuleRegistry registry) {
      elytraFlyModule = (ElytraFlyModule)registry.getModule(ElytraFlyModule.class);
      longJumpModule = (LongJumpModule)registry.getModule(LongJumpModule.class);
      fastFallModule = (FastFallModule)registry.getModule(FastFallModule.class);
      speedModule = (SpeedModule)registry.getModule(SpeedModule.class);
      fastWebModule = (FastWebModule)registry.getModule(FastWebModule.class);
      antiCheatModule = (AntiCheatModule)registry.getModule(AntiCheatModule.class);
      noSlowModule = (NoSlowModule)registry.getModule(NoSlowModule.class);
      flightModule = (FlightModule)registry.getModule(FlightModule.class);
      rotationLockModule = (RotationLockModule)registry.getModule(RotationLockModule.class);
      scaffoldModule = (ScaffoldModule)registry.getModule(ScaffoldModule.class);
   }

   public SprintModule() {
      super("Sprint", "Sprints automatically.", ModuleCategory.MOVEMENT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", ModeChoice.RAGE));
      this.stopInLiquidsSetting = this.add(new BooleanSetting("StopInLiquids", true));
      Predicate<Object> inBlocksVisibility = ignored -> this.modeSetting.getValue() == ModeChoice.RAGE;
      this.inBlocksSetting = this.add(new BooleanSetting("InBlocks", true, inBlocksVisibility));
      this.directionSpoofSetting = this.add(new BooleanSetting("DirectionSpoof", false));
      Predicate<Object> keepVisibility = ignored -> this.modeSetting.getValue() != ModeChoice.INSTANT;
      this.keepSetting = this.add(new BooleanSetting("Keep", true, keepVisibility));
      this.grimKeepSetting = this.add(new BooleanSetting("GrimKeep", false).dependsOn(this.keepSetting));
      Predicate<Object> slowdownVisibility = ignored -> this.modeSetting.getValue() == ModeChoice.INSTANT;
      this.vanillaSlowdownSetting = this.add(new BooleanSetting("VanillaSlowdown", false, slowdownVisibility));
      Predicate<Object> adjustVisibility = ignored -> this.modeSetting.getValue() == ModeChoice.INSTANT;
      this.adjustSetting = this.add(new BooleanSetting("Adjust", false, adjustVisibility).markVisibilityDependency());
      Predicate<Object> factorVisibility = ignored -> this.modeSetting.getValue() == ModeChoice.INSTANT;
      this.factorSetting = this.add(new NumberSetting<>("Factor", 1.0F, 0.5F, 2.0F, factorVisibility).dependsOn(this.adjustSetting));
      Predicate<Object> boostVisibility = ignored -> this.modeSetting.getValue() == ModeChoice.INSTANT;
      this.boostSetting = this.add(new BooleanSetting("Boost", false, boostVisibility).markVisibilityDependency());
      Predicate<Object> boostSpeedVisibility = ignored -> this.modeSetting.getValue() == ModeChoice.INSTANT && this.boostSetting.isExpanded();
      this.boostSpeedSetting = this.add(new NumberSetting<>("BoostSpeed", 0.5F, 0.1F, 1.0F, boostSpeedVisibility));
      this.explosionBoostTimer = new ElapsedTimer();
      this.previousMoveVector = null;
      this.explosionBoostSpeed = 0.0F;

      Setting<Boolean> stopVisibilitySetting = this.stopInLiquidsSetting;
      Predicate<Boolean> stopVisibility = ignored -> this.modeSetting.getValue() != SprintModule.ModeChoice.LEGIT;
      stopVisibilitySetting.addVisibilityPredicate(stopVisibility);
      Setting<Boolean> directionVisibilitySetting = this.directionSpoofSetting;
      Predicate<Boolean> directionVisibility = ignored -> this.modeSetting.getValue() != SprintModule.ModeChoice.LEGIT;
      directionVisibilitySetting.addVisibilityPredicate(directionVisibility);
      this.adjustSetting.disableNumericBounds();
   }

   public enum ModeChoice implements NamedEntry {
      LEGIT("Vanilla"),
      RAGE("Rage"),
      INSTANT("Instant");

      private final String displayName;
      @Override
      public String getName() {
         return this.displayName;
      }

      ModeChoice(String displayName) {
         this.displayName = displayName;
      }
   }
}
