package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.inventory.EnchantmentUtils;

import java.util.Comparator;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

public class EnchantmentListComponent extends AbstractItemListComponent<EnchantmentListEntry> {
   private static ItemStack enchantedBookIcon;

   public EnchantmentListComponent(Panel panel, Predicate<EnchantmentListEntry> filter) {
      super(
         panel,
         filter,256);
   }

   @Override
   public void update(double mouseX, double mouseY) {
      this.entries.clear();
      if (ClientAccess.mc() == null || ClientAccess.mc().level == null) {
         return;
      }
      Registry<Enchantment> registry = ClientAccess.mc().level
         .registryAccess()
         .lookupOrThrow(Registries.ENCHANTMENT);

      for (ResourceKey<Enchantment> enchantmentKey : registry.registryKeySet()) {
         Identifier enchantmentId = enchantmentKey.identifier();
         Enchantment enchantment = registry.getValue(enchantmentId);
         int maxLevel = enchantment.getMaxLevel();

         for (int level = 1; level <= maxLevel; level++) {
            this.entries
               .add(new EnchantmentListEntry(enchantmentKey, level, enchantment.description().getString()));
         }
      }

      // registryKeySet() has no meaningful order; sort so the 100+ entries
      // stay browsable.
      this.entries
         .sort(
            Comparator.comparing(EnchantmentListEntry::name)
               .thenComparingInt(EnchantmentListEntry::level)
         );
      this.entries
         .removeIf(this.filter.negate());
   }

   @Override
   public String getEntryLabel(EnchantmentListEntry entry) {
      String levelName = Component.translatable(
            "enchantment.level." + entry.level()
         )
         .getString();
      Enchantment enchantment = (Enchantment)EnchantmentUtils.getHolder(entry.enchantmentKey()).value();
      if (enchantment.getMaxLevel() == 1) {
         return entry.name();
      }

      return (entry.name() + " \u0001").replaceFirst("\u0001", Matcher.quoteReplacement(levelName));
   }

   @Override
   public ItemStack getEntryIcon(EnchantmentListEntry unusedEntry) {
      if (enchantedBookIcon == null) {
         ItemStack stack = Items.ENCHANTED_BOOK.getDefaultInstance();
         if (ClientAccess.mc() != null && ClientAccess.mc().level != null) {
            stack.enchant(EnchantmentUtils.getHolder(Enchantments.FORTUNE), 1337);
            enchantedBookIcon = stack;
         } else {
            return stack;
         }
      }
      return enchantedBookIcon;
   }

}
