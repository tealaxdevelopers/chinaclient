package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientAccess;

import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.biome.Biome;

public class InfoBiomeModule extends InfoMetricModule {
   public InfoBiomeModule() {
      super("InfoBiome");
   }

   private static String formatBiomeName(String path) {
      String[] words = path.split("_");
      StringBuilder builder = new StringBuilder();
      for (String word : words) {
         if (word.isEmpty()) {
            continue;
         }
         if (builder.length() > 0) {
            builder.append(' ');
         }
         builder.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
      }
      return builder.toString();
   }

   @Override
   protected boolean isVisible() {
      return ClientAccess.mc().player != null && ClientAccess.mc().level != null;
   }

   @Override
   protected Component buildText() {
      LocalPlayer player = ClientAccess.mc().player;
      ClientLevel level = ClientAccess.mc().level;
      if (player == null || level == null) {
         return Component.literal("Biome ");
      }
      Holder<Biome> biomeHolder = level.getBiome(BlockPos.containing(player.position()));
      String biomeName = biomeHolder.unwrapKey()
         .map(key -> formatBiomeName(key.identifier().getPath()))
         .orElse("Unknown");
      String text = "Biome %s%s".formatted(ChatFormatting.WHITE, biomeName);
      return Component.literal(text);
   }
}
