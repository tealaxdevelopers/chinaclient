package dev.tealaxdev.china.client.settings;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

public final class RegistrySetSetting<E> extends SetSetting<E> {
   private final Registry<E> registry;
   // Identifiers that could not be resolved yet (a custom registry may still be
   // empty while its content binds). They are written back by toJson() so a
   // configuration save between load and the deferred post-bind reload cannot
   // erase the user's saved entries from disk.
   // Copy-on-write: toJson() runs on the save thread while fromJson()/clearEntries()
   // mutate this from the client thread, and a plain set would throw CME mid-save.
   private final Set<Identifier> unresolvedEntries = new java.util.concurrent.CopyOnWriteArraySet<>();

   @SafeVarargs
   public RegistrySetSetting(String name, Registry<E> entryRegistry, E... defaultEntries) {
      super(name, defaultEntries);
      this.registry = entryRegistry;
   }

   @SafeVarargs
   public RegistrySetSetting(String name, Registry<E> entryRegistry, Predicate<? super Set<E>> visibility, E... defaultEntries) {
      super(name, visibility, defaultEntries);
      this.registry = entryRegistry;
   }

   @Override
   public E parseEntry(String text) {
      if (text == null || text.isBlank() || this.registry == null) {
         return null;
      }
      Registry<E> lookupRegistry = this.registry;
      Identifier identifier = Identifier.tryParse(text);
      if (identifier == null) {
         return null;
      }
      Optional<Reference<E>> holder = lookupRegistry.get(identifier);
      return holder.map(Reference::value).orElse(null);
   }

   @Override
   public Collection<E> getAvailableEntries() {
      Registry<E> entryRegistry = this.registry;
      // A null registry is tolerated everywhere else (parseEntry, fromJson);
      // the entry picker must not crash on it either.
      return entryRegistry == null ? List.of() : entryRegistry.stream().toList();
   }

   @Override
   public void fromJson(JsonElement json) {
      if (json != null && json.isJsonArray() && this.registry != null) {
         this.getValue().clear();
         this.unresolvedEntries.clear();
         JsonArray array = json.getAsJsonArray();
         for (JsonElement element : array) {
            if (element == null || !element.isJsonPrimitive()) {
               continue;
            }
            Registry<E> lookupRegistry = this.registry;
            String identifierText = element.getAsString();
            Identifier identifier = Identifier.tryParse(identifierText);
            if (identifier == null) {
               continue;
            }
            E entry = lookupRegistry.getValue(identifier);
            // MC 26.1.2: si el filtro requiere data components sin bind (se reintenta
            // al entrar al primer mundo), la registry queda vacia y getValue resuelve
            // al default ("air"). Descartar el fallback evita destruir los valores
            // guardados en ese estado temporal; CustomItemRegistries completea el
            // contenido y Configuration reload los aplica post-bind.
            if (entry == null || !identifier.equals(lookupRegistry.getKey(entry))) {
               this.unresolvedEntries.add(identifier);
               continue;
            }

            this.getValue().add(entry);
         }
         // In-place mutation skips Setting.setValue(), so notify listeners here
         // or callbacks (renderer reload, search rescan, ...) never see a loaded
         // config or preset. SetSetting.reset() does the same for resets.
         this.runChangeCallback();
      }
   }

   @Override
   public JsonElement toJson() {
      JsonArray json = super.toJson().getAsJsonArray();
      for (Identifier identifier : this.unresolvedEntries) {
         String text = "minecraft".equals(identifier.getNamespace())
            ? identifier.toShortLanguageKey()
            : identifier.toString();
         // An entry that resolved after a reload can still linger here; never
         // write the same identifier twice.
         if (!json.contains(new com.google.gson.JsonPrimitive(text))) {
            json.add(text);
         }
      }
      return json;
   }

   public void modifyEntries(Consumer<Set<E>> editor) {
      editor.accept(this.getValue());
      this.runChangeCallback();
   }

   /**
    * Explicit clear: drops the unresolved identifiers as well, otherwise the next
    * save would write them back and undo the clear.
    */
   public void clearEntries() {
      this.getValue().clear();
      this.unresolvedEntries.clear();
      this.runChangeCallback();
   }

   @Override
   public void reset() {
      // Clear first: super.reset() fires the change callback, and a listener
      // that serialises the setting must not see the stale unresolved ids.
      this.unresolvedEntries.clear();
      super.reset();
   }

   @Override
   public String formatEntry(E entry) {
      Registry<E> entryRegistry = this.registry;
      // parseEntry/fromJson/getAvailableEntries all tolerate a missing
      // registry; serialisation must not be the one path that NPEs on it.
      if (entryRegistry == null || entry == null) {
         return null;
      }
      Identifier identifier = entryRegistry.getKey(entry);
      if (identifier == null) {
         return null;
      }

      // Non-vanilla namespaces must stay "namespace:path" so parseEntry() can read them back.
      return "minecraft".equals(identifier.getNamespace()) ? identifier.toShortLanguageKey() : identifier.toString();
   }

   public Registry<E> getRegistry() {
      return this.registry;
   }
}
