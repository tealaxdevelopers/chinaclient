package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.managers.WorldStateManager;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

public class InfoChestModule extends InfoMetricModule {
   private final Setting<Boolean> doubleSetting;
   private int chestAndBarrelCount;

   public InfoChestModule() {
      super("InfoChest");
      this.doubleSetting = this.add(new BooleanSetting("Double", false));
   }

   @Override
   protected Component buildText() {
      String text = "Chests %s%d".formatted(ChatFormatting.WHITE, this.chestAndBarrelCount);
      return Component.literal(text);
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent ignoredEvent) {
      Setting<Boolean> doubleChestOption = this.doubleSetting;
      boolean combineChestPairs = doubleChestOption.getValue();
      int count = 0;
      WorldStateManager worldTracker = ClientContext.worldStateManager;
      for (BlockEntity blockEntity : worldTracker.getBlockEntities()) {
         if (blockEntity instanceof ChestBlockEntity) {
            // A double chest is two block entities. Count its RIGHT half as
            // part of the LEFT one instead of halving every chest and barrel
            // afterwards, which also undercounted single chests and barrels.
            ChestType chestType = blockEntity.getBlockState().hasProperty(ChestBlock.TYPE)
               ? blockEntity.getBlockState().getValue(ChestBlock.TYPE)
               : ChestType.SINGLE;
            if (!combineChestPairs || chestType != ChestType.RIGHT) {
               count++;
            }
         } else if (blockEntity instanceof BarrelBlockEntity) {
            count++;
         }
      }
      this.chestAndBarrelCount = count;
   }
}
