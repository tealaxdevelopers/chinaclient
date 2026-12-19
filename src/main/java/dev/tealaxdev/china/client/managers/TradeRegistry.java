package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.utils.inventory.TradeDefinition;
import dev.tealaxdev.china.client.utils.inventory.TradeOfferSnapshot;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.managers.Registry;
import dev.tealaxdev.china.client.settings.JsonConfigurable;
import dev.tealaxdev.china.client.settings.NamedEntry;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.world.item.Items;

public final class TradeRegistry extends Registry<TradeDefinition> implements ClientAccess, JsonConfigurable {
   public TradeDefinition createDefault(String name) {
      return new TradeDefinition(name, Items.EMERALD, Items.DIAMOND_SWORD, 64, new ArrayList<>());
   }

   @Override
   public boolean register(Object entry) {
      return this.registerTrade((TradeDefinition)entry);
   }

   @Override
   public void fromJson(JsonElement json) {
      // Validate before clearing: a missing/wrong-typed "trades" key must not
      // wipe the in-memory list and then NPE, or the next save writes it empty.
      if (!(json.getAsJsonObject().get("trades") instanceof JsonArray trades)) {
         return;
      }
      // Reload is authoritative: a trade removed from trades.json must not survive.
      this.entries.clear();
      Iterator<JsonElement> iterator = trades.iterator();
      while (iterator.hasNext()) {
         JsonElement element = iterator.next();
         try {
            Gson gson = ClientAccess.gson;
            Class<TradeDefinition> tradeType = TradeDefinition.class;
            TradeDefinition trade = gson.fromJson(element, tradeType);
            this.registerTrade(trade);
         } catch (Throwable failure) {
            // One malformed entry must not drop every remaining trade.
            ClientAccess.logger.warn("Skipping malformed trade entry", failure);
         }
      }
   }

   @Override
   public JsonElement toJson() {
      JsonObject root = new JsonObject();
      JsonArray trades = new JsonArray();
      Iterator<TradeDefinition> iterator = this.getRegistry().iterator();
      while (iterator.hasNext()) {
         TradeDefinition trade = iterator.next();
         Gson gson = ClientAccess.gson;
         JsonElement tradeJson = gson.toJsonTree(trade);
         trades.add(tradeJson);
      }
      root.add("trades", trades);
      return root;
   }

   /**
    * Removes the trade with this name, if present.
    *
    * <p>This is the removal half of an update: the editor re-adds the saved
    * trade right after, and the delete action relies on the entry being gone.
    * {@link #registerTrade(TradeDefinition)} rejects a duplicate name, so
    * re-registering here would be a silent no-op.
    */
   public void unregisterByName(String name) {
      Predicate<TradeDefinition> predicate = trade -> trade.getName().equalsIgnoreCase(name);
      Optional<TradeDefinition> match = this.findFirst(predicate);
      Consumer<TradeDefinition> consumer = this::unregisterEntry;
      match.ifPresent(consumer);
   }

   @Override
   public String getConfigName() {
      return "trades.json";
   }

   @Override
   public boolean registerEntry(NamedEntry entry) {
      return this.registerTrade((TradeDefinition)entry);
   }

   public boolean matches(TradeOfferSnapshot offer) {
      Predicate<TradeDefinition> predicate = trade -> trade.matches(offer);
      return this.findFirst(predicate).isPresent();
   }

   public boolean registerTrade(TradeDefinition trade) {
      if (trade.from() != Items.EMERALD && trade.to() != Items.EMERALD) {
         return false;
      }

      return super.registerEntry(trade);
   }

}
