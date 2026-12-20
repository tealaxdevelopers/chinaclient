package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.utils.math.MathConstants;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;

public final class PitchCommand extends Command {

   public PitchCommand() {
      super("pitch");
   }

   @Override
   public void exec(LiteralArgumentBuilder builder) {
      String rotationArgumentName = "pitch";
      RelativeFloatArgument argumentType = RelativeFloatArgument.relativeFloatArg();
      RequiredArgumentBuilder argumentBuilder = Command.argument(rotationArgumentName, argumentType);
      com.mojang.brigadier.Command<Object> rotationAction = commandContext -> {
         LocalPlayer player = ClientAccess.mc().player;
         if (player == null) {
            return 0;
         }
         RelativeFloatArgument.RelativeFloat argument = (RelativeFloatArgument.RelativeFloat)commandContext.getArgument("pitch", RelativeFloatArgument.RelativeFloat.class);
         float pitch = argument.value();
         if (argument.relative()) {
            pitch += player.getXRot();
         }
         // Mth.clamp propagates NaN; never write a non-finite rotation.
         if (!Float.isFinite(pitch)) {
            ChatUtils.printChat(Component.literal("Pitch must be a finite number."), -1);
            return 0;
         }
         pitch = Mth.clamp(
            pitch,
            -MathConstants.NINETY_DEGREES,
            MathConstants.NINETY_DEGREES
         );
         player.setXRot(pitch);
         String messageText = "Player's pitch has been set to " + pitch + ".";
         MutableComponent message = Component.literal(messageText);
         MessageSignature signature = ChatUtils.createSignature(-1);
         ChatUtils.printChat(message, signature);
         return 1;
      };
      ArgumentBuilder rotation = argumentBuilder.executes(rotationAction);
      builder.then(rotation);
   }
}
