package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.render.ColorUtils;

import java.awt.Color;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

public class InfoDurabilityModule extends InfoMetricModule {
   private Component cachedDurabilityText;

   public InfoDurabilityModule() {
      super("InfoDurability");
   }

   private static Component formatStackDurability(ItemStack stack) {
      int maximumDamage = stack.getMaxDamage();
      if (maximumDamage <= 0) {
         // Not damageable: the division below would produce NaN.
         return Component.empty();
      }
      int remainingDurability = maximumDamage - stack.getDamageValue();
      float remainingFraction = (float)remainingDurability / maximumDamage;
      Color durabilityColor = ColorUtils.redToGreen(remainingFraction);
      int textColor = durabilityColor.hashCode();
      String text = String.valueOf(remainingDurability);
      MutableComponent component = Component.literal(text);
      return component.withColor(textColor);
   }

   @Override
   protected boolean isVisible() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return false;
      }
      ItemStack heldStack = player.getMainHandItem();
      return heldStack.isDamageableItem();
   }

   @Override
   protected Component buildText() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return Component.empty();
      }
      ItemStack heldStack = player.getMainHandItem();
      Component durabilityText = formatStackDurability(heldStack);
      if (heldStack.getMaxDamage() == 0) {
         return this.cachedDurabilityText != null ? this.cachedDurabilityText : Component.empty();
      }
      this.cachedDurabilityText = durabilityText;
      return Component.literal("Durability ").append(durabilityText);
   }
}
