package dev.tealaxdev.china.client.settings;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

public abstract class SetSetting<E> extends Setting<Set<E>> {
   private E lastChangedEntry;

   public Set<String> getFormattedValues() {
      ObjectOpenHashSet<String> formattedValues = new ObjectOpenHashSet<>();
      Set<E> values = this.getValue();
      for (E entry : values) {
         String formattedEntry = this.formatEntry(entry);
         if (formattedEntry != null) {
            formattedValues.add(formattedEntry);
         }
      }
      return formattedValues;
   }

   @SafeVarargs
   public SetSetting(String name, E... defaultEntries) {
      // Concurrent set: packet/sound handlers iterate the live value on the
      // Netty/sound threads while the ClickGUI edits it. A plain hash set threw
      // ConcurrentModificationException even through the "snapshot" copies
      // (their constructor iterates the source). Iteration is weakly
      // consistent, so readers see a stable prefix instead of crashing.
      super(name, ConcurrentHashMap.newKeySet());
      this.initializeEntries(defaultEntries);
   }

   @SafeVarargs
   public SetSetting(String name, Predicate<? super Set<E>> visibility, E... defaultEntries) {
      super(name, ConcurrentHashMap.newKeySet(), visibility);
      this.initializeEntries(defaultEntries);
   }

   private void initializeEntries(E... defaultEntries) {
      Set<E> initialValues = ConcurrentHashMap.newKeySet();
      this.setValue(initialValues);
      for (E defaultEntry : defaultEntries) {
         // A concurrent key set cannot store null; a legacy default array with
         // a null slot must not abort module construction.
         if (defaultEntry == null) {
            continue;
         }
         this.getDefaultValue().add(defaultEntry);
         this.getValue().add(defaultEntry);
      }
   }

   @Override
   public void reset() {
      Set<E> values = this.getValue();
      values.clear();
      Collection<E> defaults = this.getDefaultValue();
      values.addAll(defaults);
      // Setting.reset() notifies listeners through setValue(); this override
      // mutates the live set in place, so it must fire the callback itself or
      // registered change handlers silently miss every reset.
      this.runChangeCallback();
   }

   public abstract E parseEntry(String text);

   public void removeEntry(E entry) {
      if (entry != null) {
         Set<E> values = this.getValue();
         values.remove(entry);
         this.lastChangedEntry = entry;
         this.runChangeCallback();
      }
   }

   public abstract Collection<E> getAvailableEntries();

   @Override
   public JsonElement toJson() {
      JsonArray json = new JsonArray();
      Set<E> values = this.getValue();
      for (E entry : values) {
         String formattedEntry = this.formatEntry(entry);
         if (formattedEntry != null) {
            json.add(formattedEntry);
         }
      }
      return json;
   }

   public boolean containsEntry(Object entry) {
      if (entry == null) {
         return false;
      }
      Set<E> values = this.getValue();
      return values.contains(entry);
   }

   public void removeParsedEntry(String text) {
      if (text != null) {
         E entry = this.parseEntry(text);
         this.removeEntry(entry);
      }
   }

   public boolean containsParsedEntry(String text) {
      if (text == null) {
         return false;
      }
      E entry = this.parseEntry(text);
      return this.containsEntry(entry);
   }

   public abstract String formatEntry(E entry);

   @Override
   public void parseValue(String text) {
      if (text == null) {
         throw new IllegalArgumentException();
      }
      E entry = this.parseEntry(text);
      if (entry == null) {
         throw new IllegalArgumentException();
      }
      if (this.containsEntry(entry)) {
         this.removeEntry(entry);
      } else {
         this.addEntry(entry);
      }
   }

   public void addEntry(E entry) {
      if (entry != null) {
         Set<E> values = this.getValue();
         values.add(entry);
         this.lastChangedEntry = entry;
         this.runChangeCallback();
      }
   }

   public Collection<String> getFormattedAvailableEntries() {
      HashSet<String> formattedEntries = new HashSet<>();
      Collection<E> availableEntries = this.getAvailableEntries();
      for (E entry : availableEntries) {
         String formattedEntry = this.formatEntry(entry);
         if (formattedEntry != null) {
            formattedEntries.add(formattedEntry);
         }
      }
      return formattedEntries;
   }

   public void addParsedEntry(String text) {
      if (text != null) {
         E entry = this.parseEntry(text);
         this.addEntry(entry);
      }
   }

   public E getLastChangedEntry() {
      return this.lastChangedEntry;
   }
}
