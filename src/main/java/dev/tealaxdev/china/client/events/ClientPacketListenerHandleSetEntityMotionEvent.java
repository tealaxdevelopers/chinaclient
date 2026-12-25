package dev.tealaxdev.china.client.events;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.phys.Vec3;

public final class ClientPacketListenerHandleSetEntityMotionEvent extends CancellableEvent {
   private final int entityId;
   private float velocityX;
   private float velocityY;
   private float velocityZ;
   private boolean velocityModified;
   private boolean forceVelocity;

   public boolean isForceVelocity() {
      return this.forceVelocity;
   }

   public void setForceVelocity(boolean forceVelocity) {
      this.forceVelocity = forceVelocity;
   }

   public void setVelocityZ(float velocityZ) {
      this.velocityZ = velocityZ;
      this.velocityModified = true;
   }

   public float getVelocityY() {
      return this.velocityY;
   }

   public float getVelocityX() {
      return this.velocityX;
   }

   public void setVelocity(Vec3 velocity) {
      this.setVelocity(
         (float)velocity.x(), (float)velocity.y(), (float)velocity.z()
      );
   }

   public Vec3 getVelocity() {
      return new Vec3(
         this.velocityX,
         this.velocityY,
         this.velocityZ
      );
   }

   public float getVelocityZ() {
      return this.velocityZ;
   }

   public int getEntityId() {
      return this.entityId;
   }

   public ClientPacketListenerHandleSetEntityMotionEvent(int entityId, float velocityX, float velocityY, float velocityZ) {
      this.entityId = entityId;
      this.velocityX = velocityX;
      this.velocityY = velocityY;
      this.velocityZ = velocityZ;
   }

   public ClientPacketListenerHandleSetEntityMotionEvent(ClientboundSetEntityMotionPacket packet) {
//#if MC_1_21_8
      this.entityId = packet.getId();
      this.velocityX = (float)packet.getXa();
      this.velocityY = (float)packet.getYa();
      this.velocityZ = (float)packet.getZa();
//#else
//#if MC_1_21_11
      this.entityId = packet.getId();
      this.velocityX = (float)packet.getMovement().x();
      this.velocityY = (float)packet.getMovement().y();
      this.velocityZ = (float)packet.getMovement().z();
//#else
      this.entityId = packet.id();
      this.velocityX = (float)packet.movement().x();
      this.velocityY = (float)packet.movement().y();
      this.velocityZ = (float)packet.movement().z();
//#endif
//#endif
   }

   public boolean isVelocityModified() {
      return this.velocityModified;
   }

   public void setVelocity(float velocityX, float velocityY, float velocityZ) {
      this.setVelocityX(velocityX);
      this.setVelocityY(velocityY);
      this.setVelocityZ(velocityZ);
   }

   public void setVelocityX(float velocityX) {
      this.velocityX = velocityX;
      this.velocityModified = true;
   }

   public void setVelocityY(float velocityY) {
      this.velocityY = velocityY;
      this.velocityModified = true;
   }
}

