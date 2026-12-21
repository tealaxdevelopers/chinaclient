package dev.tealaxdev.china.client.utils.network;

import dev.tealaxdev.china.client.ClientAccess;
import io.netty.buffer.Unpooled;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.entity.Entity;

public final class InteractPacketUtils implements ClientAccess {
   private InteractPacketUtils() {
   }

   public static Entity getEntity(ServerboundInteractPacket packet) {
//#if MC_1_21_11
      FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
      try {
         packet.write(buffer);
         int entityId = buffer.readVarInt();
         return getEntity(entityId);
      } finally {
         buffer.release();
      }
//#else
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         // Packet handlers can still run while the main thread tears the
         // level down on disconnect; callers already treat the result as
         // nullable.
         return null;
      }
      return level.getEntity(packet.entityId());
//#endif
   }

   public static Entity getEntity(int entityId) {
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return null;
      }
      return level.getEntity(entityId);
   }

   public static Action getAction(ServerboundInteractPacket packet) {
//#if MC_1_21_11
      FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
      try {
         packet.write(buffer);
         buffer.readVarInt();
         Class<Action> actionType = Action.class;
         return buffer.readEnum(actionType);
      } finally {
         buffer.release();
      }
//#else
      // 26.1.2 turned the packet into a record without an explicit action byte:
      if (packet.hand() == null) {
         return Action.ATTACK;
      }

      return packet.location() != null ? Action.INTERACT_AT : Action.INTERACT;
//#endif
   }

   public enum Action {
      INTERACT,
      ATTACK,
      INTERACT_AT
   }
}
