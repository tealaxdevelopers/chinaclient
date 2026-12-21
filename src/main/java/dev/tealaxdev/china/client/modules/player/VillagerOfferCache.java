package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.utils.inventory.TradeOfferSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.trading.MerchantOffer;

public final class VillagerOfferCache {
   // Villager entity ids are never reused while the session lives, so without a
   // bound every villager ever traded with would keep its offer snapshots.
   private static final int MAX_TRACKED_VILLAGERS = 64;
   private final Map<Integer, Entry> entries = new HashMap<>();

   public synchronized long getLastUpdatedMillis(int entityId) {
      Entry entry = this.entries.get(entityId);
      return entry == null ? 0L : entry.lastUpdatedMillis;
   }

   /**
    * Stores the current offers of a villager, evicting the least recently
    * updated villager once {@link #MAX_TRACKED_VILLAGERS} entries are tracked.
    *
    * <p>Eviction is by last update, not last read: entries only become stale
    * through this method, and reads never refresh the offers they return, so
    * counting a read as a use would only keep stale snapshots alive longer.
    */
   public synchronized void updateOffers(AbstractVillager villager, Iterable<MerchantOffer> offers) {
      if (villager != null) {
         Map<Integer, Entry> capturedEntries = this.entries;
         int entityId = villager.getId();
         if (!capturedEntries.containsKey(entityId)
            && capturedEntries.size() >= MAX_TRACKED_VILLAGERS) {
            // Evict the least recently updated villager, never the one being
            // updated: its timestamp is refreshed below.
            capturedEntries.entrySet().stream()
               .min(Map.Entry.comparingByValue(
                  java.util.Comparator.comparingLong(entryValue -> entryValue.lastUpdatedMillis)))
               .map(Map.Entry::getKey)
               .ifPresent(capturedEntries::remove);
         }
         Entry entry = capturedEntries.computeIfAbsent(
            entityId, ignoredEntityId -> new Entry()
         );
         entry.lastUpdatedMillis = System.currentTimeMillis();
         entry.offers.clear();
         Iterator<MerchantOffer> offerIterator = offers.iterator();

         while (offerIterator.hasNext()) {
            MerchantOffer offer = offerIterator.next();
            if (offer.isOutOfStock()) {
               entry.offers.add(TradeOfferSnapshot.OUT_OF_STOCK);
            } else {
               TradeOfferSnapshot snapshot = TradeOfferSnapshot.fromOffer(offer);
               entry.offers.add(snapshot);
            }
         }
      }
   }

   public synchronized List<TradeOfferSnapshot> getOffers(int entityId) {
      Entry entry = this.entries.get(entityId);
      // Hand out a snapshot: updateOffers() clears and refills the stored list
      // under this lock, and callers iterate the result after the lock is
      // released (a packet-thread update would otherwise mutate it mid-loop).
      return entry == null ? null : List.copyOf(entry.offers);
   }

   /**
    * Drops every cached villager. Entity ids are only unique within one world,
    * so offers cached before a world change would be matched against unrelated
    * villagers with the same id.
    */
   public synchronized void clear() {
      this.entries.clear();
   }

   private static class Entry {
      private final List<TradeOfferSnapshot> offers;
      private long lastUpdatedMillis;

      private Entry() {
         this.offers = new ArrayList<>(10);
      }

   }
}
