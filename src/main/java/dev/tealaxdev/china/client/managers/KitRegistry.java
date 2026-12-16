package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.utils.inventory.Kit;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.settings.JsonConfigurable;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;

public final class KitRegistry extends dev.tealaxdev.china.client.managers.Registry<Kit> implements ClientAccess, JsonConfigurable {
   private String currentKitName;

   public void setCurrentKitName(String name) {
      this.currentKitName = name;
   }

   public static String getPotionSignature(ItemStack stack) {
      DataComponentType<PotionContents> potionContentsType = DataComponents.POTION_CONTENTS;
      PotionContents potionContents = stack.get(potionContentsType);
      if (potionContents != null) {
         ArrayList effectSignatures = new ArrayList();
         Consumer effectConsumer = (java.util.function.Consumer<net.minecraft.world.effect.MobEffectInstance>)(effect -> {
            String descriptionId = effect.getDescriptionId();
            int displayedAmplifier = effect.getAmplifier() + 1;
            effectSignatures.add(descriptionId + " " + displayedAmplifier);
         });

         potionContents.forEachEffect(effectConsumer, 1.0F);
         effectSignatures.sort(Comparator.comparing((Function<String, String>)effectSignature -> effectSignature));
         return String.join("", effectSignatures);
      } else {
         return null;
      }
   }

   public static Kit getCurrentKit(KitRegistry registry) {
      if (registry.currentKitName == null) {
         return null;
      }

      Predicate<Kit> currentKitFilter = kit -> kit.getName().equalsIgnoreCase(registry.currentKitName);
      Optional<Kit> matchingKit = registry.findFirst(currentKitFilter);
      return matchingKit.orElse(null);
   }

   @Override
   public void fromJson(JsonElement json) {
      if (!json.isJsonObject()) {
         return;
      }
      // Config is loaded again after custom item registries bind; replace the
      // entries resolved from the earlier load instead of keeping stale item ids.
      this.entries.clear();
      JsonObject root = json.getAsJsonObject();
      JsonElement currentElement = root.get("current");
      // A kit may itself be named "current": toJson() then stores an array under
      // that key and getAsString() would throw, aborting the whole kits load.
      if (currentElement != null && currentElement.isJsonPrimitive()) {
         this.setCurrentKitName(currentElement.getAsString());
      }

      Iterator kitEntries = root.entrySet().iterator();
      while (kitEntries.hasNext()) {
         Entry kitEntry = (Entry)kitEntries.next();
         JsonElement kitJsonForCheck = (JsonElement)kitEntry.getValue();
         if (!kitJsonForCheck.isJsonArray()) {
            continue;
         }
         Kit kit = new Kit((String)kitEntry.getKey());
         JsonElement kitJson = (JsonElement)kitEntry.getValue();
         JsonArray itemArray = kitJson.getAsJsonArray();
         Iterator items = itemArray.iterator();
         while (items.hasNext()) {
            JsonElement itemJson = (JsonElement)items.next();
            if (!itemJson.isJsonObject()) {
               continue;
            }
            JsonObject slotObject = itemJson.getAsJsonObject();
            if (!slotObject.has("slot") || !slotObject.has("item")) {
               continue;
            }
            Kit.ItemDescriptor descriptor = null;
            if (slotObject.get("item") instanceof JsonObject itemObject) {
               JsonElement itemIdElement = itemObject.get("id");
               if (itemIdElement != null && itemIdElement.isJsonPrimitive()) {
                  int loadedItemId;
                  try {
                     loadedItemId = itemIdElement.getAsInt();
                  } catch (NumberFormatException nonNumericItemId) {
                     String itemIdentifier = itemIdElement.getAsString();
                     DefaultedRegistry itemRegistry = BuiltInRegistries.ITEM;
                     // tryParse: a malformed id used to throw and abort the
                     // whole kits file instead of just skipping this item.
                     Identifier parsedIdentifier = Identifier.tryParse(itemIdentifier);
                     if (parsedIdentifier == null) {
                        continue;
                     }
                     Item resolvedItem = (Item)itemRegistry.getValue(parsedIdentifier);
                     if (resolvedItem == null) {
                        continue;
                     }
                     Optional resolvedKey = itemRegistry.getResourceKey(resolvedItem);
                     if (resolvedKey.isEmpty()
                        || !((ResourceKey)resolvedKey.get()).identifier().equals(parsedIdentifier)) {
                        // Unknown ids resolve to the registry default (air);
                        // storing that would overwrite the slot with air.
                        continue;
                     }
                     loadedItemId = Item.getId(resolvedItem);
                  }
                  String potionSignature = null;
                  JsonElement dataElement = itemObject.get("data");
                  if (dataElement != null && dataElement.isJsonPrimitive()) {
                     potionSignature = dataElement.getAsString();
                  }
                  descriptor = new Kit.ItemDescriptor(loadedItemId, potionSignature);
               }
            }
            if (slotObject.get("item") instanceof JsonPrimitive primitiveItem) {
               if (primitiveItem.isNumber()) {
                  descriptor = new Kit.ItemDescriptor(primitiveItem.getAsInt(), null);
               }
            }
            JsonElement slotElement = slotObject.get("slot");
            if (descriptor != null && slotElement.isJsonPrimitive() && slotElement.getAsJsonPrimitive().isNumber()) {
               Map itemsBySlot = kit.getItemsBySlot();
               int slot = slotElement.getAsInt();
               itemsBySlot.put(slot, descriptor);
            }
         }
         this.registerEntry(kit);
      }
   }

   @Override
   public JsonElement toJson() {
      JsonObject root = new JsonObject();
      if (this.currentKitName != null) {
         String currentName = this.currentKitName;
         root.addProperty("current", currentName);
      }

      Iterator<Kit> kits = this.getRegistry().iterator();
      while (kits.hasNext()) {
         Kit kit = kits.next();
         JsonArray items = new JsonArray();
         kit.getItemsBySlot().forEach((BiConsumer<Integer, Kit.ItemDescriptor>)(slot, descriptor) -> {
            JsonObject itemObject = new JsonObject();
            int itemId = descriptor.itemId();
            Item item = Item.byId(itemId);
            Optional itemResourceKey = BuiltInRegistries.ITEM.getResourceKey(item);
            itemResourceKey.ifPresent((Consumer<ResourceKey>)resourceKey -> {
               Identifier identifier = resourceKey.identifier();
               String identifierText = identifier.toString();
               itemObject.addProperty("id", identifierText);
            });
            if (descriptor.potionSignature() != null) {
               String potionSignature = descriptor.potionSignature();
               itemObject.addProperty("data", potionSignature);
            }

            JsonObject slotObject = new JsonObject();
            slotObject.addProperty("slot", slot);
            slotObject.add("item", itemObject);
            items.add(slotObject);
         });
         String kitName = kit.getName();
         root.add(kitName, items);
      }
      return root;
   }

   @Override
   public String getConfigName() {
      return "kits.json";
   }

   private static int capturedItemId(ItemStack stack) {
      Item item = stack.getItem();
      return Item.getId(item);
   }

   public void captureInventory(String name) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return;
      }
      this.getRegistry().removeIf((Predicate<Kit>)existingKit -> existingKit.getName().equalsIgnoreCase(name));
      Kit kit = new Kit(name);
      int slot = 0;
      Inventory inventory = player.getInventory();
      NonNullList inventoryItems = inventory.getNonEquipmentItems();

      for (Iterator stacks = inventoryItems.iterator(); stacks.hasNext(); slot++) {
         ItemStack stack = (ItemStack)stacks.next();

         Map itemsBySlot = kit.getItemsBySlot();
         Integer boxedSlot = slot;
         itemsBySlot.put(
            boxedSlot,
            new Kit.ItemDescriptor(capturedItemId(stack), getPotionSignature(stack))
         );
      }

      this.getRegistry().add(kit);
      this.setCurrentKitName(name);
   }

}
