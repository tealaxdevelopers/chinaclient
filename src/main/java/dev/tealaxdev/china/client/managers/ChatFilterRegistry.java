package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.utils.chat.ChatFilterEntry;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.misc.ChatFilterModule;
import dev.tealaxdev.china.client.settings.JsonConfigurable;
import dev.tealaxdev.china.client.settings.Setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;

public class ChatFilterRegistry implements ClientAccess, JsonConfigurable {
   private static ChatFilterModule chatFilterModule;
   private final List<ChatFilterEntry> filters = Collections.synchronizedList(new ArrayList<>());

   public int size() {
      synchronized (this.filters) {
         return this.filters.size();
      }
   }

   public Stream<String> streamIds() {
      synchronized (this.filters) {
         return this.filters.stream().map(ChatFilterEntry::id).toList().stream();
      }
   }

   public List<String> describeFilters() {
      synchronized (this.filters) {
         return this.filters.stream().map(entry -> "%s%s%s: \"%s\"".formatted(
            ChatFormatting.GRAY, entry.id(), ChatFormatting.RESET, entry.filter())).toList();
      }
   }

   static {

      chatFilterModule = ClientContext.getModule(ChatFilterModule.class);
      if (chatFilterModule == null) {
         ClientAccess.logger.warn("ChatFilterModule not found during ChatFilterRegistry initialization");
      }
   }

   public boolean isEmpty() {
      synchronized (this.filters) {
         return this.filters.isEmpty();
      }
   }

   public void add(String id, String filter) {
      synchronized (this.filters) {
         ChatFilterEntry entry = new ChatFilterEntry(id, filter);
         this.filters.add(entry);
      }
   }

   @Override
   public void fromJson(JsonElement json) {
      if (json instanceof JsonObject root && root.has("filters") && root.get("filters") instanceof JsonArray serializedFilters) {
         // Reload is authoritative: a filter removed from chatfilter.json must not survive.
         synchronized (this.filters) {
            this.filters.clear();
         }
         for (int filterIndex = 0; filterIndex < serializedFilters.size(); filterIndex++) {
            // getAsJsonObject()/getAsString() used to throw out of the whole
            // load for one malformed entry, losing every remaining filter.
            JsonElement filterElement = serializedFilters.get(filterIndex);
            if (!(filterElement instanceof JsonObject filterObject)) {
               continue;
            }
            JsonElement idElement = filterObject.get("id");
            JsonElement textElement = filterObject.get("filter");
            if (idElement == null || !idElement.isJsonPrimitive()
               || textElement == null || !textElement.isJsonPrimitive()) {
               continue;
            }
            String id = idElement.getAsString();
            String filter = textElement.getAsString();
            if (!this.containsId(id)) {
               this.add(id, filter);
            }
         }
      }
   }

   @Override
   public JsonElement toJson() {
      JsonObject root = new JsonObject();
      JsonArray serializedFilters = new JsonArray();
      synchronized (this.filters) {
         for (ChatFilterEntry entry : this.filters) {
            JsonObject filterObject = new JsonObject();
            filterObject.addProperty("id", entry.id());
            filterObject.addProperty("filter", entry.filter());
            serializedFilters.add(filterObject);
         }
      }
      root.add("filters", serializedFilters);
      return root;
   }

   @Override
   public String getConfigName() {

      return "chatfilter.json";
   }

   public void remove(ChatFilterEntry entry) {
      synchronized (this.filters) {
         this.filters.remove(entry);
      }
   }

   public boolean matchesMessage(String message) {
      Setting<Boolean> messageCaseSetting = chatFilterModule.caseSensitiveSetting;
      Boolean messageCaseSensitive = messageCaseSetting.getValue();
      if (!messageCaseSensitive) {
         message = message.toLowerCase(java.util.Locale.ROOT);
      }

      synchronized (this.filters) {
         for (ChatFilterEntry entry : this.filters) {
            String filter = entry.filter();
            Boolean filterCaseSensitive = chatFilterModule.caseSensitiveSetting.getValue();
            if (!filterCaseSensitive) {
               filter = filter.toLowerCase(java.util.Locale.ROOT);
            }
            if (message.contains(filter)) {
               return true;
            }
         }
         return false;
      }
   }

   public boolean containsId(String id) {
      synchronized (this.filters) {
         String lowercaseId = id.toLowerCase(java.util.Locale.ROOT);
         for (ChatFilterEntry entry : this.filters) {
            if (entry.id().toLowerCase(java.util.Locale.ROOT).equals(lowercaseId)) {
               return true;
            }
         }
         return false;
      }
   }

   public Optional<ChatFilterEntry> findById(String id) {
      synchronized (this.filters) {
         Stream<ChatFilterEntry> matchingFilters = this.filters.stream().filter(entry -> entry.id().equalsIgnoreCase(id));
         return matchingFilters.findAny();
      }
   }

}
