package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.settings.options.DimensionType;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MutableComponent;

public final class CoordsCommand extends Command {
   // Multiplied by a coprime step so every send gets a different suffix (and
   // still looks random): duplicate-message filters never see the same text
   // twice, so neither server anti-spam nor the client AntiSpam module can
   // stack two coordinate messages.
   private static final AtomicInteger MESSAGE_SEQUENCE = new AtomicInteger();
   private static final long SUFFIX_STEP = 7919L;
   private static final long SUFFIX_MODULUS = 100000L;

   private String formatCoordinates() {
      if (ClientAccess.cnclientMinecraft.player == null) {
         return "";
      }

      LocalPlayer playerForX = ClientAccess.cnclientMinecraft.player;
      int x = (int)Math.floor(playerForX.getX());
      LocalPlayer playerForY = ClientAccess.cnclientMinecraft.player;
      int y = (int)Math.floor(playerForY.getY());
      LocalPlayer playerForZ = ClientAccess.cnclientMinecraft.player;
      int z = (int)Math.floor(playerForZ.getZ());

      DimensionType dimension = WorldUtils.getDimension();
      String dimensionName = dimension.getDisplayName();
      int sequence = MESSAGE_SEQUENCE.incrementAndGet();
      long randomSuffix = Math.floorMod(sequence * SUFFIX_STEP, SUFFIX_MODULUS);
      return "X: " + x + ", Y: " + y + ", Z: " + z + " in The " + dimensionName + " [" + randomSuffix + "]";
   }

   public CoordsCommand() {
      super("coords");
   }

   @Override
   public void exec(LiteralArgumentBuilder root) {

      PlayerNameArgumentType playerNameType = new PlayerNameArgumentType();
      RequiredArgumentBuilder nameBuilder = Command.argument("name", playerNameType);
      com.mojang.brigadier.Command<Object> whisperAction = context -> {

         String playerName = (String)context.getArgument("name", String.class);

         String coordinates = this.formatCoordinates();
         this.whisperCoordinates(playerName, coordinates);
         return 1;
      };
      ArgumentBuilder nameArgument = nameBuilder.executes(whisperAction);
      LiteralArgumentBuilder clipboardRoot = (LiteralArgumentBuilder)root.then(nameArgument);
      com.mojang.brigadier.Command<Object> clipboardAction = context -> {
            try {
               KeyboardHandler capturedKeyboard = ClientAccess.cnclientMinecraft.keyboardHandler;

               String coordinates = this.formatCoordinates();
               capturedKeyboard.setClipboard(coordinates);

               MutableComponent confirmation = Component.literal("Your position has been copied to the clipboard.");

               MessageSignature signature = ChatUtils.createSignature(-1);
               ChatUtils.printChat(confirmation, signature);
            } catch (Exception clipboardFailure) {
               ClientAccess.logger.warn("Could not copy coordinates to the clipboard", clipboardFailure);
               MessageSignature signature = ChatUtils.createSignature(-1);
               ChatUtils.printChat(Component.literal("Could not copy coordinates to the clipboard."), signature);
            }

            return 1;
         };
      clipboardRoot.executes(clipboardAction);
   }

   private void whisperCoordinates(String recipient, String coordinates) {

      String whisperCommand = "w " + String.valueOf(recipient) + " " + String.valueOf(coordinates);
      ClientPacketListener connection = ClientAccess.cnclientMinecraft.player.connection;
      connection.sendCommand(whisperCommand);

      // The server echoes a /w back as a plain system message, which AntiSpam
      // stacks with earlier coordinate messages. Mirror the coordinate message
      // locally with the bypass signature (negative id, ignored by AntiSpam
      // just like ChatUtils.printChat output) so the coordinates stay readable.
      MutableComponent localCopy = Component.literal("To " + String.valueOf(recipient) + ": " + String.valueOf(coordinates));
      MessageSignature bypassSignature = ChatUtils.createSignature(-1);
      ChatUtils.printChat(localCopy, bypassSignature);
   }

}
