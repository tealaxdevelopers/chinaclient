/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.managers.Registry;
import dev.tealaxdev.china.client.modules.misc.StashEntry;
import dev.tealaxdev.china.client.settings.JsonConfigurable;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Iterator;
import java.util.Collection;

public final class StashRegistry extends Registry<StashEntry> implements ClientAccess, JsonConfigurable {
   public StashRegistry() {
      EventBus eventBus = ClientAccess.eventBus;
      eventBus.subscribe(this);
   }

   @Override
   public void fromJson(JsonElement element) {
      if (!element.isJsonObject()) {
         return;
      }
      JsonObject object = element.getAsJsonObject();
      if (!object.has("stashes")) {
         return;
      }
      object = element.getAsJsonObject();
      JsonArray stashes = object.getAsJsonArray("stashes");
      this.entries.clear();
      Iterator<JsonElement> iterator = stashes.iterator();
      while (iterator.hasNext()) {
         JsonElement stashElement = iterator.next();
         try {
            Collection<StashEntry> stashEntries = this.entries;
            Gson gson = ClientAccess.gson;
            StashEntry stash = (StashEntry)gson.fromJson(stashElement, StashEntry.class);
            if (stash != null) {
               stashEntries.add(stash);
            }
         } catch (Exception ignored) {
         }
      }
   }

   @Override
   public JsonElement toJson() {
      JsonArray stashes = new JsonArray();
      JsonObject object = new JsonObject();
      Iterator<StashEntry> iterator = ClientContext.stashRegistry.getRegistry().iterator();

      while (iterator.hasNext()) {
         StashEntry stash = iterator.next();
         Gson gson = ClientAccess.gson;
         stashes.add(gson.toJsonTree(stash));
      }

      object.add("stashes", stashes);
      return object;
   }

   @Override
   public String getConfigName() {
      return "stashfinder.json";
   }

}
