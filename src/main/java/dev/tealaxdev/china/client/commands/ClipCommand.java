package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.utils.math.MathConstants;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.StatusOnly;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.world.entity.Entity;

public final class ClipCommand extends Command {

   public ClipCommand() {
      super("clip");
   }

   @Override
   public void exec(LiteralArgumentBuilder builder) {
      LiteralArgumentBuilder verticalCommand = Command.literal("v");
      ArgumentType verticalType = FloatArgumentType.floatArg();
      RequiredArgumentBuilder verticalValue = Command.argument("value", verticalType);
      com.mojang.brigadier.Command<Object> verticalAction = context -> {
         LocalPlayer player = ClientAccess.cnclientMinecraft.player;
         if (player == null) {
            return 0;
         }
         Float argument = context.getArgument("value", Float.class);
         float requestedDistance = argument;
         float minimumDistance = -1e+04F;
         float maximumDistance = 1e+04F;
         float distance = Math.clamp(requestedDistance, minimumDistance, maximumDistance);
         sendAdditionalMovementPackets(distance, false);
         ChatUtils.printChat(Component.literal("Clipped ").append(this.formatText(String.format(java.util.Locale.ROOT, "%.1f", distance))).append(" blocks vertically."), ChatUtils.DEFAULT_SIGNATURE);
         if (player.isPassenger()) {
            Entity vehicle = player.getVehicle();
            if (vehicle != null) {
               vehicle.setPos(vehicle.getX(), vehicle.getY() + distance, vehicle.getZ());
            }
         } else {
            player.setPos(player.getX(), player.getY() + distance, player.getZ());
            PacketSender.sendPosition(player.getX(), player.getY(), player.getZ(), true);
         }
         return 1;
      };
      ArgumentBuilder verticalArguments = verticalValue.executes(verticalAction);
      ArgumentBuilder verticalSubcommand = verticalCommand.then(verticalArguments);
      LiteralArgumentBuilder parent = (LiteralArgumentBuilder)builder.then(verticalSubcommand);

      LiteralArgumentBuilder horizontalCommand = Command.literal("h");
      ArgumentType horizontalType = FloatArgumentType.floatArg();
      RequiredArgumentBuilder horizontalValue = Command.argument("value", horizontalType);
      com.mojang.brigadier.Command<Object> horizontalAction = context -> {
         LocalPlayer player = ClientAccess.cnclientMinecraft.player;
         if (player == null) {
            return 0;
         }
         Float argument = context.getArgument("value", Float.class);
         float requestedDistance = argument;
         float minimumDistance = -3e+07F;
         float maximumDistance = 3e+07F;
         float distance = Math.clamp(requestedDistance, minimumDistance, maximumDistance);
         double cosineYaw = player.getYRot() + MathConstants.NINETY_DEGREES;
         double cosine = Math.cos(Math.toRadians(cosineYaw));
         double sineYaw = player.getYRot() + MathConstants.NINETY_DEGREES;
         double sine = Math.sin(Math.toRadians(sineYaw));
         sendAdditionalMovementPackets(distance, true);
         ChatUtils.printChat(Component.literal("Clipped ").append(this.formatText(String.format(java.util.Locale.ROOT, "%.1f", distance))).append(" blocks horizontally."), ChatUtils.DEFAULT_SIGNATURE);
         if (player.isPassenger()) {
            Entity vehicle = player.getVehicle();
            if (vehicle != null) {
               vehicle.setPos(vehicle.getX() + distance * cosine, vehicle.getY(), vehicle.getZ() + distance * sine);
            }
         } else {
            player.setPos(player.getX() + distance * cosine, player.getY(), player.getZ() + distance * sine);
            PacketSender.sendPosition(player.getX(), player.getY(), player.getZ(), true);
         }
         return 1;
      };
      ArgumentBuilder horizontalArguments = horizontalValue.executes(horizontalAction);
      ArgumentBuilder horizontalSubcommand = horizontalCommand.then(horizontalArguments);
      parent.then(horizontalSubcommand);
   }

   private void sendAdditionalMovementPackets(float distance, boolean horizontal) {
      float step;
      if (horizontal) {
         step = 9.0F;
      } else {
         step = 1e+01F;
      }
      float steps = distance / step;
      int packetCount = (int)Math.ceil(Math.abs(steps));
      if (packetCount > (20)) {
         packetCount = 1;
      }

      for (int packetIndex = 0; packetIndex < packetCount - 1; packetIndex++) {
         LocalPlayer playerForPassengerCheck = ClientAccess.cnclientMinecraft.player;
         if (playerForPassengerCheck.isPassenger()) {
            LocalPlayer playerForVehicle = ClientAccess.cnclientMinecraft.player;
            Entity vehicle = playerForVehicle.getVehicle();
            Packet packet = ServerboundMoveVehiclePacket.fromEntity(vehicle);
            PacketSender.send(packet);
         } else {
            Packet packet = new StatusOnly(true, ClientAccess.cnclientMinecraft.player.horizontalCollision);
            PacketSender.send(packet);
         }
      }
   }
}
