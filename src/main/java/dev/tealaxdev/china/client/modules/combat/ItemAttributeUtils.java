package dev.tealaxdev.china.client.modules.combat;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;

public final class ItemAttributeUtils {
   private ItemAttributeUtils() {
   }

   public static Entry findModifier(Holder attribute, ItemAttributeModifiers modifiers) {
      List entries = modifiers.modifiers();
      return findModifier(attribute, entries);
   }

   public static Entry findModifier(Holder attribute, List modifiers) {
      for (Object value : modifiers) {
         Entry entry = (Entry)value;
         if (entry.attribute() == attribute) {
            return entry;
         }
      }
      return null;
   }

   public static double applyModifiers(Holder attribute, double baseValue, ItemAttributeModifiers modifiers) {
      List entries = modifiers.modifiers();
      return applyModifiers(attribute, baseValue, entries);
   }

   public static double applyModifiers(Holder attribute, double baseValue, List modifiers) {
      // Vanilla (AttributeInstance#calculateValue) groups modifiers by
      // operation: ADD_VALUE sums onto the base, ADD_MULTIPLIED_BASE scales the
      // post-ADD_VALUE base and ADD_MULTIPLIED_TOTAL multiplies the running
      // total. Applying them in list order diverged as soon as one item mixed
      // operations.
      double addedValue = baseValue;
      for (Object candidate : modifiers) {
         AttributeModifier modifier = matchingModifier(candidate, attribute, Operation.ADD_VALUE);
         if (modifier != null) {
            addedValue += modifier.amount();
         }
      }
      double value = addedValue;
      for (Object candidate : modifiers) {
         AttributeModifier modifier = matchingModifier(candidate, attribute, Operation.ADD_MULTIPLIED_BASE);
         if (modifier != null) {
            value += modifier.amount() * addedValue;
         }
      }
      for (Object candidate : modifiers) {
         AttributeModifier modifier = matchingModifier(candidate, attribute, Operation.ADD_MULTIPLIED_TOTAL);
         if (modifier != null) {
            value *= 1.0 + modifier.amount();
         }
      }
      return value;
   }

   private static AttributeModifier matchingModifier(
      Object candidate, Holder attribute, Operation operation
   ) {
      Entry entry = (Entry)candidate;
      if (entry.attribute() != attribute) {
         return null;
      }
      AttributeModifier modifier = entry.modifier();
      return modifier.operation() == operation ? modifier : null;
   }
}
