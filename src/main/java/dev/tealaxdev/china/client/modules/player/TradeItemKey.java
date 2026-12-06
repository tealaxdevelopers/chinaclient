package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.utils.inventory.TradeOfferSnapshot;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;

public record TradeItemKey(
   Item costItem,
   DataComponentMap costComponents,
   int costCount,
   Item resultItem,
   DataComponentMap resultComponents,
   int resultCount
) {

   public static TradeItemKey fromOffer(MerchantOffer offer) {
      return fromStacks(offer.getCostA(), offer.getResult());
   }

   public static TradeItemKey fromCachedOffer(TradeOfferSnapshot offer) {
      return fromStacks(offer.firstCost(), offer.result());
   }

   private static TradeItemKey fromStacks(ItemStack cost, ItemStack result) {
      return new TradeItemKey(
         cost.getItem(), cost.getComponents(), cost.getCount(),
         result.getItem(), result.getComponents(), result.getCount()
      );
   }

}
