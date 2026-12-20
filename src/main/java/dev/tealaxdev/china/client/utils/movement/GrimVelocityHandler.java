package dev.tealaxdev.china.client.utils.movement;

import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.world.WorldUtils;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ClientPacketListenerHandleExplosionEvent;
import dev.tealaxdev.china.client.events.ClientPacketListenerHandleSetEntityMotionEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.FishingHookPullEntityEvent;
import dev.tealaxdev.china.client.modules.movement.VelocityModule;

import java.util.Comparator;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.phys.AABB;

public class GrimVelocityHandler extends VelocityModeHandler {
   private boolean intersectsNonEmptyBlock;
   private boolean compensationPending;
   private boolean hasSentRotation;
   private float lastSentYaw;
   private float lastSentPitch;
   // Written from the Netty thread (PacketEvent.Receive), read on the client
   // thread by the motion handler.
   private volatile long lastPositionPacketAt;

   private float getPlayerIntersectionSize(BlockPos blockPos) {
      AABB blockBounds = new AABB(blockPos);
      return (float)ClientAccess.mc().player.getBoundingBox().intersect(blockBounds).getSize();
   }

   public GrimVelocityHandler(VelocityModule velocityModule) {
      super(velocityModule);
   }

   @Override
   public void onDisable() {
      // compensationPending is set by motion/fishing events but is cleared only
      // when sendBlockCompensation() runs. If the module is toggled off while a
      // compensation is queued (or the player is fall-flying, so onTick skips the
      // sender), the flag survives into the next enable and emits a stale
      // STOP_DESTROY_BLOCK for a knockback that no longer exists.
      this.compensationPending = false;
   }

   private void sendBlockCompensation() {
      BlockPos target = this.findCompensationBlock();
      if (target == null || (!this.compensationPending && this.velocityModule.reduceSetting.getValue())) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return;
      }
      this.compensationPending = false;
      // Before the first rotation packet the fields are still 0/0; sending that
      // would snap the server-side view to yaw 0. Fall back to the local
      // rotation until a real sent rotation has been recorded.
      float yaw = this.hasSentRotation ? this.lastSentYaw : player.getYRot();
      float pitch = this.hasSentRotation ? this.lastSentPitch : player.getXRot();
      PacketSender.sendPositionRotation(player.getX(), player.getY(), player.getZ(), yaw, pitch, player.onGround());
      // ABORT (not STOP): only the cancelled digging action with a downward
      // face resets the server's attack cooldown, and it is also the action
      // the breaking checks excuse instead of flagging.
      PacketSender.sendPlayerAction(Action.ABORT_DESTROY_BLOCK, target, Direction.DOWN);
   }

   private BlockPos findCompensationBlock() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return null;
      }
      AABB bounds = player.getBoundingBox();
      return BlockPos.betweenClosedStream(bounds).map(BlockPos::immutable)
         .filter(position -> WorldUtils.isAir(position)
            || (WorldUtils.hasFluid(position) && this.velocityModule.reduceSetting.getValue()))
         .max(Comparator.comparingDouble(this::getPlayerIntersectionSize)).orElse(null);
   }

   private boolean shouldLeaveMotionUnchanged() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return true;
      }
      boolean noCompensationBlock = this.findCompensationBlock() == null && !this.intersectsNonEmptyBlock;
      return player.isFallFlying() || PlayerStateUtils.isInCobweb(player) || noCompensationBlock
         || !ClientContext.serverStateManager.hasElapsedSinceSetback(100L);
   }

   /**
    * True right after a server position packet. The server has already resynced
    * the player, and the movement prediction for that tick is a teleport, so a
    * knockback received now can be dropped without the extra position packet
    * the normal compensation path sends.
    */
   private boolean inPostTeleportWindow() {
      return this.lastPositionPacketAt != 0L
         && System.currentTimeMillis() - this.lastPositionPacketAt < 100L
         && !ClientContext.serverStateManager.hasElapsedSinceSetback(100L);
   }

   @Override
   public void onReceivePacket(PacketEvent.Receive event) {
      if (event.getPacket() instanceof ClientboundPlayerPositionPacket) {
         this.lastPositionPacketAt = System.currentTimeMillis();
      }
   }

   @Override
   public void onEntityMotion(
      ClientPacketListenerHandleSetEntityMotionEvent event
   ) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return;
      }
      int entityId = event.getEntityId();

      if (entityId == player.getId()) {
         if (this.inPostTeleportWindow()) {
            event.cancel();
            this.compensationPending = false;
         } else if (!this.shouldLeaveMotionUnchanged()) {
            event.cancel();
            this.compensationPending = true;
         }
      }
   }

   @Override
   public void onFishingPull(FishingHookPullEntityEvent event) {
      if (this.velocityModule.fishingBobberSetting.getValue() && event.getEntity() == ClientAccess.mc().player) {
         this.compensationPending = true;
      }
   }

   @Override
   public void onSendPacket(
      PacketEvent.Send event
   ) {
      if (event.getPacket() instanceof ServerboundMovePlayerPacket movementPacket && movementPacket.hasRotation()) {
         this.lastSentYaw = movementPacket.getYRot(0.0F);
         this.lastSentPitch = movementPacket.getXRot(0.0F);
         this.hasSentRotation = true;
      }
   }

   @Override
   public void onExplosion(
      ClientPacketListenerHandleExplosionEvent event
   ) {
      boolean hasMotion = event.getVelocityX() != 0.0F
         || event.getVelocityY() != 0.0F
         || event.getVelocityZ() != 0.0F;
      if (hasMotion && this.velocityModule.explosionsSetting.getValue() && !this.shouldLeaveMotionUnchanged()) {
         event.setVelocityX(0.0F);
         event.setVelocityY(0.0F);
         event.setVelocityZ(0.0F);
      }
   }

   @Override
   public void onTick() {
      AABB bounds = ClientAccess.mc().player.getBoundingBox();
      this.intersectsNonEmptyBlock = BlockPos.betweenClosedStream(bounds)
         .anyMatch(position -> !ClientAccess.mc().level.isEmptyBlock(position));
      if (ClientAccess.mc().player.tickCount > 20 && !this.shouldLeaveMotionUnchanged()) {
         this.sendBlockCompensation();
      }
   }

}
