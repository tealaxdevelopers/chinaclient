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
      packet.write(buffer);
//#else
      ClientLevel level = ClientAccess.cnclientMinecraft.level;
      return level.getEntity(packet.entityId());
   }

   public static Entity getEntity(int entityId) {
      // compat 26.1.2: los ATTACK viajan en ServerboundAttackPacket dedicado
      // (solo entityId), no en el record interact.
//#endif
      ClientLevel level = ClientAccess.cnclientMinecraft.level;
//#if MC_1_21_11
      int entityId = buffer.readVarInt();
//#else
//#endif
      return level.getEntity(entityId);
   }

   public static Action getAction(ServerboundInteractPacket packet) {
//#if MC_1_21_11
      FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
      packet.write(buffer);
      buffer.readVarInt();
      Class<Action> actionType = Action.class;
      return buffer.readEnum(actionType);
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

