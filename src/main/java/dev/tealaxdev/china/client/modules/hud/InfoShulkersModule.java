package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.managers.WorldStateManager;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

public class InfoShulkersModule extends InfoMetricModule {
   private int shulkerCount;

   public InfoShulkersModule() {
      super("InfoShulkers");
   }

   @Override
   protected Component buildText() {
      String text = "Shulkers %s%d".formatted(ChatFormatting.WHITE, this.shulkerCount);
      return Component.literal(text);
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent ignoredEvent) {
      int count = 0;
      WorldStateManager worldTracker = ClientContext.worldStateManager;
      for (BlockEntity blockEntity : worldTracker.getBlockEntities()) {
         if (blockEntity instanceof ShulkerBoxBlockEntity) {
            count++;
         }
      }
      this.shulkerCount = count;
   }
}
