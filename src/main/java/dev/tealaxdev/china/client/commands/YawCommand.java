package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class YawCommand extends Command {

   public YawCommand() {
      super("yaw");
   }

   @Override
   public void exec(LiteralArgumentBuilder builder) {
      String rotationArgumentName = "yaw";
      RelativeFloatArgument argumentType = RelativeFloatArgument.relativeFloatArg();
      RequiredArgumentBuilder argumentBuilder = Command.argument(rotationArgumentName, argumentType);
      com.mojang.brigadier.Command<Object> rotationAction = commandContext -> {
         LocalPlayer player = ClientAccess.cnclientMinecraft.player;
         if (player == null) {
            return 0;
         }
         RelativeFloatArgument.RelativeFloat argument = (RelativeFloatArgument.RelativeFloat)commandContext.getArgument("yaw", RelativeFloatArgument.RelativeFloat.class);
         float yaw = argument.value();
         if (argument.relative()) {
            yaw += player.getYRot();
         }
         if (Float.isNaN(yaw)) {
            yaw = player.getYRot();
         }
         float yawMagnitude = Math.abs(yaw);
         if (yawMagnitude > 7.2e+03F) {
            yaw %= 3.6e+02F;
         }
         player.setYRot(yaw);
         String suffix = yaw > 180.0F || yaw < -180.0F ? " (%s)".formatted(yaw) : "";
         float wrappedYaw = Mth.wrapDegrees(yaw);
         String formattedMessage = String.format(java.util.Locale.ROOT, "Player's yaw has been set to %.2f%s.", wrappedYaw, suffix);
         Component message = Component.literal(formattedMessage);
         ChatUtils.printChat(message, -1);
         return 1;
      };
      ArgumentBuilder rotation = argumentBuilder.executes(rotationAction);
      builder.then(rotation);
   }
}
