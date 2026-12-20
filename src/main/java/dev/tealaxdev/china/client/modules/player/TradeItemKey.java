package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.utils.inventory.TradeOfferSnapshot;

import java.util.Optional;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

public record TradeItemKey(
   Item costItem,
   DataComponentMap costComponents,
   int costCount,
   Item secondCostItem,
   DataComponentMap secondCostComponents,
   int secondCostCount,
   Item resultItem,
   DataComponentMap resultComponents,
   int resultCount
) {

   public static TradeItemKey fromOffer(MerchantOffer offer) {
      return fromStacks(offer.getCostA(), offer.getCostB(), offer.getResult());
   }

   public static TradeItemKey fromCachedOffer(TradeOfferSnapshot offer) {
      ItemStack secondCost = ItemStack.EMPTY;
      Optional<?> optionalSecondCost = offer.secondCost();
      if (optionalSecondCost.isPresent()) {
         secondCost = ((ItemCost) optionalSecondCost.get()).itemStack();
      }
      return fromStacks(offer.firstCost(), secondCost, offer.result());
   }

   private static TradeItemKey fromStacks(ItemStack cost, ItemStack secondCost, ItemStack result) {
      return new TradeItemKey(
         cost.getItem(), cost.getComponents(), cost.getCount(),
         secondCost.getItem(), secondCost.getComponents(), secondCost.getCount(),
         result.getItem(), result.getComponents(), result.getCount()
      );
   }

}
