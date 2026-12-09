package dev.tealaxdev.china.client.events;

import dev.tealaxdev.china.client.ClientAccess;

public final class RotationRequestEvent extends CancellableEvent implements ClientAccess {

   public float getPlayerPitch() {
      return ClientAccess.mc().player == null ? 0.0F : ClientAccess.mc().player.getXRot();
   }

   public float getPlayerYaw() {
      return ClientAccess.mc().player == null ? 0.0F : ClientAccess.mc().player.getYRot();
   }
}
