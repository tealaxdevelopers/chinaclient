package dev.tealaxdev.china.client.events;

import dev.tealaxdev.china.client.ClientAccess;

public final class RotationRequestEvent extends CancellableEvent implements ClientAccess {

   public float getPlayerPitch() {
      return ClientAccess.cnclientMinecraft.player.getXRot();
   }

   public float getPlayerYaw() {
      return ClientAccess.cnclientMinecraft.player.getYRot();
   }
}
