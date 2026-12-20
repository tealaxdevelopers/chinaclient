package dev.tealaxdev.china.client.utils.movement;

import dev.tealaxdev.china.client.access.LocalPlayerTickAccess;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;

import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.events.ClientPacketListenerHandleExplosionEvent;
import dev.tealaxdev.china.client.events.ClientPacketListenerHandleSetEntityMotionEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.LocalPlayerSendPositionEvent;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.modules.movement.FastWebModule;
import dev.tealaxdev.china.client.modules.movement.SprintModule;
import dev.tealaxdev.china.client.modules.movement.VelocityModule;

import dev.tealaxdev.china.mixin.LocalPlayerAccessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WallsVelocityHandler extends VelocityModeHandler {
   private static SprintModule sprintModule;
   private static FastWebModule fastWebModule;
   private final List<Long> recentPositionCorrections = Collections.synchronizedList(new ArrayList<>());
   private final ElapsedTimer correctionCooldown = new ElapsedTimer();
   private boolean groundCollisionPresent;
   private boolean insideBlock;

   private float getAbsolutePositionDeltaSum() {
      LocalPlayer player = ClientAccess.mc().player;
      double deltaX = player.getX() - player.xo;
      double deltaY = player.getY() - player.yo;
      double deltaZ = player.getZ() - player.zo;
      // Sum per-axis magnitudes: signed deltas cancel on a diagonal move
      // (e.g. +x/-z at 45 degrees summed to zero) and the player was then
      // misclassified as stationary, enabling the static wall-velocity path.
      return (float)(Math.abs(deltaX) + Math.abs(deltaY) + Math.abs(deltaZ));
   }

   public static boolean hasRaisedPlayerCollision() {
      return hasPlayerCollisionAtHeight(ClientAccess.mc().player.getY() + 0.1D);
   }

   private static boolean allOccupiedBlocksHaveCollision() {
      Set<BlockPos> positions = PlayerStateUtils.getSurroundPositions(ClientAccess.mc().player);
      if (positions.size() != 4) {
         return false;
      }
      for (BlockPos position : positions) {
         if (ClientAccess.mc().level.getBlockState(position)
            .getCollisionShape(ClientAccess.mc().level, position).isEmpty()) {
            return false;
         }
      }
      return true;
   }

   private boolean canApplyWallVelocity() {
      return this.isStationaryStaticMode() || this.groundCollisionPresent;
   }

   public static boolean hasUsableGroundCollision() {
      return !PlayerStateUtils.isFallFlying() && hasRaisedPlayerCollision();
   }

   private boolean isStationaryStaticMode() {
      return this.velocityModule.staticSetting.getValue() && !PlayerStateUtils.isFallFlying()
         && this.getAbsolutePositionDeltaSum() < 0.01D;
   }

   public WallsVelocityHandler(VelocityModule velocityModule) {
      super(velocityModule);
   }

   private void applyYawAndPitch(LocalPlayerSendPositionEvent event) {
      LocalPlayerAccessor access = (LocalPlayerAccessor)ClientAccess.mc().player;
      float previousYaw = access.lastYaw();
      boolean moving = MovementPhysics.isLocalPlayerMoving();
      boolean yawWithinThreshold = Mth.degreesDifferenceAbs(event.getYaw(), previousYaw) <= 2.0F;
      if (sprintModule != null && sprintModule.isToggled() && sprintModule.shouldDeferToVanillaSprinting()
         && !allOccupiedBlocksHaveCollision() && yawWithinThreshold) {
         moving = false;
      }
      if (!moving) {
         if (this.isStationaryStaticMode()) {
            access.cnclient$setTicksSinceLastPositionPacketSent(Math.min(access.cnclient$getTicksSinceLastPositionPacketSent(), 18));
         }
         event.setYaw(previousYaw);
      }
      // The downward look only has a purpose while the player is actually
      // inside a block. Sending it from open ground rewrites the rotation the
      // server uses for hit validation, so attacks made while wall velocity is
      // active no longer match the sent look and get rejected.
      if (this.insideBlock) {
         event.setPitch(89.0F);
      }
   }

   @Override
   public void onEntityMotion(
      ClientPacketListenerHandleSetEntityMotionEvent event
   ) {
      int entityId = event.getEntityId();
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return;
      }

      if (entityId == player.getId() && this.shouldCancelVelocity()) {
         Vec3 incomingVelocity = event.getVelocity();
         double verticalSpeed = Math.abs(incomingVelocity.y);
         if (verticalSpeed < 0.0788D && incomingVelocity.x == 0.0 && incomingVelocity.z == 0.0) {
            return;
         }

         event.setVelocity(0.0F, 0.0F, 0.0F);
         event.cancel();
      }
   }

   @Override
   public void onExplosion(
      ClientPacketListenerHandleExplosionEvent event
   ) {
      if (this.shouldCancelVelocity()) {
         event.setVelocityX(0.0F);
         event.setVelocityY(0.0F);
         event.setVelocityZ(0.0F);
      }
   }

   private void applyRandomizedPitch(LocalPlayerSendPositionEvent event) {
      LocalPlayerAccessor access = (LocalPlayerAccessor)ClientAccess.mc().player;
      access.cnclient$setTicksSinceLastPositionPacketSent(20);
      LocalPlayerTickAccess tickAccess = (LocalPlayerTickAccess)ClientAccess.mc().player;
      tickAccess.cnclient$updateServer((float)Math.random(), (float)Math.random());
      float jitter = AntiCheatModule.ROTATION_JITTER_STEP * (ClientAccess.mc().player.tickCount % 6 - 3);
      event.setPitch(Mth.clamp(event.getPitch() + jitter, -MathConstants.NINETY_DEGREES, MathConstants.NINETY_DEGREES));
   }

   public boolean shouldCancelVelocity() {
      if (fastWebModule != null && fastWebModule.isToggled() && fastWebModule.isGrimEnabled()
         && PlayerStateUtils.isInCobweb(ClientAccess.mc().player)) {
         return true;
      }
      return this.correctionCooldown.hasElapsed(150L) && this.canApplyWallVelocity();
   }

   public static boolean hasCollisionAtHeight(Player player, double height) {
      AABB bounds = player.getBoundingBox();
      bounds = bounds.deflate(BoundingBoxUtils.blockCornerInset, 0.0, BoundingBoxUtils.blockCornerInset);
      bounds = bounds.setMinY(height);
      AABB collisionBounds = bounds.setMaxY(height + 0.1D);
      return BlockPos.betweenClosedStream(collisionBounds).anyMatch(position -> intersectsCollision(collisionBounds, position));
   }

   private static boolean intersectsCollision(AABB bounds, BlockPos position) {
      BlockStateBase state = ClientAccess.mc().level.getBlockState(position);
      VoxelShape shape = state.getCollisionShape(ClientAccess.mc().level, position);
      return !shape.isEmpty() && bounds.intersects(shape.bounds().move(position));
   }

   @Override
   public void onReceivePacket(PacketEvent.Receive event) {
      if (event.getPacket() instanceof ClientboundPlayerPositionPacket) {
         this.recentPositionCorrections.add(System.currentTimeMillis());
      }
   }

   @Override
   public void onSendPosition(LocalPlayerSendPositionEvent event) {
      if (EventStage.Post == event.getStage()
         || ClientAccess.mc().screen instanceof AbstractContainerScreen
         || !this.canApplyWallVelocity()
         || !this.velocityModule.reduceSetting.getValue()) {
         return;
      }
      if (RotationManager.isSilentRotationMode()) {
         this.applyRandomizedPitch(event);
      } else {
         this.applyYawAndPitch(event);
      }
   }

   public static boolean hasPlayerCollisionAtHeight(double height) {
      return hasCollisionAtHeight(ClientAccess.mc().player, height);
   }

   @Override
   public void onTick() {
      this.groundCollisionPresent = hasUsableGroundCollision();
      this.insideBlock = BlockPos.betweenClosedStream(ClientAccess.mc().player.getBoundingBox())
         .anyMatch(position -> !ClientAccess.mc().level.isEmptyBlock(position));
      // Packet.Receive handlers run on the Netty thread and append to this
      // list; a synchronizedList does not lock around the default removeIf
      // iteration, so prune under the same monitor.
      synchronized (this.recentPositionCorrections) {
         this.recentPositionCorrections.removeIf(receivedAt -> System.currentTimeMillis() > receivedAt + 500L);
      }
      if (this.recentPositionCorrections.size() > 2) {
         this.correctionCooldown.reset();
      }
   }

   public static void bindModules(ModuleRegistry modules) {
      sprintModule = (SprintModule)modules.getModule(SprintModule.class);
      fastWebModule = (FastWebModule)modules.getModule(FastWebModule.class);
   }

}
