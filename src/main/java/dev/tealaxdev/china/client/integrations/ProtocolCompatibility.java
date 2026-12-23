package dev.tealaxdev.china.client.integrations;

import dev.tealaxdev.china.client.utils.network.PacketSender;

import dev.tealaxdev.china.client.ClientAccess;

//#if MC_26_2
import com.viaversion.viafabricplus.ViaFabricPlus;
//#else
import com.viaversion.viafabricplus.protocoltranslator.ProtocolTranslator;
//#endif
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.packet.PacketType;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.VarIntType;
import com.viaversion.viaversion.protocols.v1_21_4to1_21_5.packet.ServerboundPackets1_21_5;
import com.viaversion.viaversion.protocols.v1_21_5to1_21_6.Protocol1_21_5To1_21_6;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.world.entity.player.Input;

public final class ProtocolCompatibility {
   private static final ProtocolVersionAccess NATIVE_VERSION = new ProtocolVersionAccess() {
      @Override
      public boolean olderEq_1_20_6() {
         return false;
      }

      @Override
      public boolean olderEq_1_21_1() {
         return false;
      }

      @Override
      public boolean olderEq_1_21_4() {
         return false;
      }

      @Override
      public boolean olderEq_1_21_5() {
         return false;
      }
   };
   private static volatile ProtocolVersionAccess targetVersion = NATIVE_VERSION;

   public static ProtocolVersionAccess getTargetVersion() {
      return targetVersion;
   }

   public static void setSneaking(boolean sneaking) {
      if (ProtocolCompatibility.getTargetVersion().olderEq_1_21_5()) {
         LegacyPackets.setSneaking(sneaking);
      } else {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player == null || player.input == null || player.input.keyPresses == null) {
            return;
         }
         Input input = player.input.keyPresses;
         input = new Input(input.forward(), input.backward(), input.left(), input.right(), input.jump(), sneaking, input.sprint());
         ServerboundPlayerInputPacket packet = new ServerboundPlayerInputPacket(input);
         PacketSender.send(packet);
      }
   }

   public static void setTargetVersion(ProtocolVersionAccess version) {
      targetVersion = version == null ? NATIVE_VERSION : version;
   }

   private static final class LegacyPackets {
      private static void setSneaking(boolean sneaking) {
//#if MC_26_2
         UserConnection connection = ViaFabricPlus.getImpl().getPlayNetworkUserConnection();
//#else
         UserConnection connection = ProtocolTranslator.getPlayNetworkUserConnection();
//#endif
         LocalPlayer player = ClientAccess.mc().player;
         if (connection == null || player == null) {
            return;
         }
         PacketType packetType = ServerboundPackets1_21_5.PLAYER_COMMAND;
         PacketWrapper packet = PacketWrapper.create(packetType, connection);
         VarIntType entityIdType = Types.VAR_INT;
         int entityId = player.getId();
         Integer boxedEntityId = Integer.valueOf(entityId);
         packet.write(entityIdType, boxedEntityId);
         VarIntType actionType = Types.VAR_INT;
         int action = sneaking ? 0 : 1;
         packet.write(actionType, action);
         VarIntType dataType = Types.VAR_INT;
         byte data = 0;
         packet.write(dataType, Integer.valueOf(data));
         packet.scheduleSendToServer(Protocol1_21_5To1_21_6.class);
      }
   }
}
