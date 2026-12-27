package dev.tealaxdev.china.client.utils.network;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;

import io.netty.buffer.Unpooled;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
//#if MC_1_21_11
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
//#else
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
//#endif
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;

public final class PacketSender implements ClientAccess {

   private PacketSender() {
   }

   public static void sendUseItemOn(InteractionHand hand, BlockHitResult hitResult) {
      if (currentPlayer() == null) {
         return;
      }
      send(
         new ServerboundUseItemOnPacket(hand, hitResult, nextPredictionSequence())
      );
   }

   public static void sendUseItem(InteractionHand hand) {
      LocalPlayer player = currentPlayer();
      if (player == null) {
         return;
      }
      float yaw = player.getYRot();
      float pitch = player.getXRot();
      sendUseItem(hand, yaw, pitch);
   }

   public static void sendUseItem(
      InteractionHand hand, float yaw, float pitch
   ) {
      if (currentPlayer() == null) {
         return;
      }
      send(
         new ServerboundUseItemPacket(hand, nextPredictionSequence(), yaw, pitch)
      );
   }

   public static void sendSwing(InteractionHand hand) {
      send(new ServerboundSwingPacket(hand));
   }

   public static void sendRotation(float yaw, float pitch, boolean onGround) {
      LocalPlayer player = currentPlayer();
      if (player == null) {
         return;
      }
      send(
         new Rot(yaw, pitch, onGround, player.horizontalCollision)
      );
   }

   public static void sendRotation(float[] rotation, boolean onGround) {
      if (rotation != null) {
         int angleCount = rotation.length;

         if (angleCount >= 2) {
            float yaw = rotation[0];
            float pitch = rotation[1];
            sendRotation(yaw, pitch, onGround);
         }
      }
   }

   public static void sendPosition(
      double x, double y, double z, boolean onGround
   ) {
      LocalPlayer player = currentPlayer();
      if (player == null) {
         return;
      }
      send(
         new Pos(x, y, z, onGround, player.horizontalCollision)
      );
   }

   public static void sendPositionRotation(
      double x, double y, double z, float yaw, float pitch, boolean onGround
   ) {
      LocalPlayer player = currentPlayer();
      if (player == null) {
         return;
      }
      send(
         new PosRot(
            x, y, z, yaw, pitch, onGround, player.horizontalCollision
         )
      );
   }

   public static void sendAttack(int entityId) {
//#if MC_1_21_11
      LocalPlayer player = currentPlayer();
      if (player == null) {
         return;
      }
      FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
      try {
         buffer.writeVarInt(entityId);
         buffer.writeVarInt(1);
         buffer.writeBoolean(player.isShiftKeyDown());
         send(new ServerboundInteractPacket(buffer));
      } finally {
         // The interact constructor copies the fields; the temporary buffer is ours.
         buffer.release();
      }
//#else
      // 26.1.2: ATTACK es un packet dedicado ServerboundAttackPacket(entityId).
      // El record interact (hand/location) solo cubre interact/interact-at; su
      // codec no acepta nulls, asi que el viejo attack "aplanado" con hand=null
      // lanzaba EncoderException al codificar y el servidor integrado cerraba
      // la conexion (kick "Internal Exception ... serverbound/minecraft:interact").
      send(new ServerboundAttackPacket(entityId));
//#endif
   }

   public static void sendPlayerAction(
      Action action, BlockPos position, Direction direction
   ) {
//#if MC_1_21_11
      int sequenceSnapshot;
      // Only START/STOP_DESTROY_BLOCK are predicted actions. Vanilla sends
      // ABORT, RELEASE_USE_ITEM, SWAP, STAB and drops with sequence 0; taking
      // a slot for them desyncs the global counter shared with use-item and
      // movement predictions.
      if (action == Action.START_DESTROY_BLOCK || action == Action.STOP_DESTROY_BLOCK) {
         sequenceSnapshot = nextPredictionSequence();
//#else
      // 26.1.2: only the destroy-block handshake carries a prediction sequence.
      // Vanilla sends START/STOP_DESTROY_BLOCK with the 4-arg constructor and
      // every other action (ABORT, RELEASE_USE_ITEM, SWAP, STAB, drops) with the
      // 3-arg constructor (seq = 0). Consuming a slot elsewhere desyncs the
      // global counter shared with movement packets.
      if (action == Action.START_DESTROY_BLOCK || action == Action.STOP_DESTROY_BLOCK) {
         send(new ServerboundPlayerActionPacket(action, position, direction, nextPredictionSequence()));
//#endif
      } else {
//#if MC_1_21_11
         sequenceSnapshot = 0;
//#else
         send(new ServerboundPlayerActionPacket(action, position, direction));
//#endif
      }
//#if MC_1_21_11

      send(new ServerboundPlayerActionPacket(action, position, direction, sequenceSnapshot));
//#else
//#endif
   }

   public static void markImportant(Packet packet) {
      if (packet instanceof ImportantPacket importantPacket) {
         importantPacket.cnclient$markImportant();
      }
   }

   public static void sendPlayerCommand(net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action action) {
      LocalPlayer player = currentPlayer();
      if (player == null) {
         return;
      }
      sendPlayerCommand(player, action);
   }

   public static void sendPlayerCommand(
      Entity entity, net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action action
   ) {
      send(new ServerboundPlayerCommandPacket(entity, action, 0));
   }

   public static void sendStartFallFlying() {
      net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action action = net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action.START_FALL_FLYING;
      LocalPlayer player = currentPlayer();
      if (player == null) {
         return;
      }
      sendPlayerCommand(player, action);
   }

   public static void sendSwapOffhand() {
      send(new ServerboundPlayerActionPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN));
   }

   public static void sendSelectedSlot(int slot) {
      send(new ServerboundSetCarriedItemPacket(slot));
   }

   public static void send(Packet packet) {
      if (packet == null || currentPlayer() == null) {
         return;
      }
//#if MC_1_21_11
      LocalPlayer player = currentPlayer();
      if (player == null || player.connection == null) {
         return;
      }
      player.connection.send(packet);
//#else
      LocalPlayer player = ClientAccess.mc().player;
      if (packet == null || player == null || player.connection == null) {
         return;
      }
      player.connection.send(packet);
//#endif
   }

   public static int nextPredictionSequence() {
      return ClientContext.worldStateManager.nextPredictionSequence();
   }

   public static void sendDirect(Packet packet) {
      if (packet != null) {
//#if MC_1_21_11
         LocalPlayer player = currentPlayer();
         if (player == null || player.connection == null) {
            return;
         }
         Connection connection = player.connection.getConnection();
         if (connection != null && connection.channel != null && connection.isConnected()) {
            if (connection.channel.eventLoop().inEventLoop()) {
               connection.sentPackets++;
               PacketRateMonitor.record(packet);
               connection.channel.writeAndFlush(packet);
            } else {
               // Count on the event loop, right before the write: incrementing on
               // the caller thread would race with the Netty thread (and with
               // vanilla's own use of the counter).
               connection.channel.eventLoop().execute(() -> {
                  connection.sentPackets++;
                  PacketRateMonitor.record(packet);
                  connection.channel.writeAndFlush(packet);
               });
            }
//#else
         LocalPlayer player = ClientAccess.mc().player;
         if (player == null || player.connection == null) {
            return;
         }
         Connection connection = player.connection.getConnection();
         if (connection == null || connection.channel == null || !connection.isConnected()) {
            return;
         }
         if (connection.channel.eventLoop().inEventLoop()) {
            connection.sentPackets++;
            PacketRateMonitor.record(packet);
            connection.channel.writeAndFlush(packet);
         } else {
            // Count on the event loop, right before the write: incrementing on
            // the caller thread would race with the Netty thread (and with
            // vanilla's own use of the counter).
            connection.channel.eventLoop().execute(() -> {
               connection.sentPackets++;
               PacketRateMonitor.record(packet);
               connection.channel.writeAndFlush(packet);
            });
//#endif
         }
      }
   }

   /**
    * Writes a packet immediately and marks it so a delay handler in the pipeline
    * lets it through. Returns {@code false} when the connection is not usable.
    */
   public static boolean sendImmediate(Packet packet) {
      if (packet == null) {
         return false;
      }
      LocalPlayer player = currentPlayer();
      if (player == null || player.connection == null) {
         return false;
      }
      Connection connection = player.connection.getConnection();
      if (connection == null || connection.channel == null || !connection.isConnected()) {
         return false;
      }
      Runnable writeTask = () -> {
         connection.sentPackets++;
         PacketRateMonitor.record(packet);
         connection.channel.attr(NetworkAttributes.BYPASS_DELAY).set(Boolean.TRUE);
         try {
            connection.channel.writeAndFlush(packet);
         } finally {
            connection.channel.attr(NetworkAttributes.BYPASS_DELAY).set(Boolean.FALSE);
         }
      };
      if (connection.channel.eventLoop().inEventLoop()) {
         writeTask.run();
      } else {
         connection.channel.eventLoop().execute(writeTask);
      }
      return true;
   }

   private static LocalPlayer currentPlayer() {
      return ClientAccess.mc().player;
   }

}

