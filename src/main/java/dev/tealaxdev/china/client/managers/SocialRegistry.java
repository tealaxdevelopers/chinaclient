package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.config.EnumJsonConverter;
import dev.tealaxdev.china.client.modules.misc.SocialEntry;
import dev.tealaxdev.china.client.utils.entity.PlayerState;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.Registry;
import dev.tealaxdev.china.client.modules.client.ColorsModule;
import dev.tealaxdev.china.client.settings.JsonConfigurable;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.SocialRole;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class SocialRegistry extends Registry<SocialEntry> implements ClientAccess, JsonConfigurable {
   private static volatile ColorsModule colorsModule;
   private static final EnumJsonConverter<SocialRole> roleConverter = new EnumJsonConverter<>(SocialRole.class);

   // Resolved lazily: the class can initialize before the module registry is published.
   private static ColorsModule colors() {
      ColorsModule module = colorsModule;
      if (module == null) {
         module = ClientContext.getModule(ColorsModule.class);
         colorsModule = module;
      }
      return module;
   }

   public boolean isFriendName(String name) {
      return this.getRole(name) == SocialRole.FRIEND;
   }

   public void addFriend(String name) {
      this.removeSocial(name);
      this.registerSocial(new SocialEntry(name, SocialRole.FRIEND));
   }

   public Color getEnemyColor() {
      Setting<Color> colorSetting = colors().enemyColorSetting;
      return colorSetting.getValue();
   }

   public Color getFriendColor() {
      Setting<Color> colorSetting = colors().friendColorSetting;
      return colorSetting.getValue();
   }

   public boolean isFriendEntity(Entity entity) {
      if (entity instanceof Player player) {
         return this.isFriendPlayer(player);
      } else {
         return false;
      }
   }

   @Override
   public boolean register(Object entry) {
      return this.registerSocial((SocialEntry)entry);
   }

   public boolean registerSocial(SocialEntry entry) {
      String capturedName = entry.getName();
      SocialRole role = entry.role();
      this.updatePlayerRole(capturedName, role);
      return super.registerEntry(entry);
   }

   @Override
   public void fromJson(JsonElement json) {
      JsonObject root = json.getAsJsonObject();

      if (root.has("socials")) {
         root = json.getAsJsonObject();

         JsonElement socialsElement = root.get("socials");
         if (socialsElement == null || !socialsElement.isJsonArray()) {
            return;
         }
         JsonArray socials = socialsElement.getAsJsonArray();
         // Roles already stamped on the players in the world must be re-applied
         // after the rebuild: registerSocial() below only updates the entries
         // that still exist, so a social removed from socials.json would keep
         // its old FRIEND/ENEMY role on the entity until the player rejoins.
         List<String> previousNames = new ArrayList<>();
         for (SocialEntry previousEntry : this.entries) {
            String previousName = previousEntry.getName();
            if (previousName != null) {
               previousNames.add(previousName);
            }
         }
         // Reload is authoritative: match KitRegistry/WaypointRegistry so a
         // social removed from socials.json does not survive a config reload.
         this.entries.clear();
         Iterator socialsIterator = socials.iterator();

         while (socialsIterator.hasNext()) {
            JsonElement entryElement = (JsonElement)socialsIterator.next();
            if (entryElement == null || !entryElement.isJsonObject()) {
               continue;
            }
            JsonObject entryObject = entryElement.getAsJsonObject();

            JsonElement nameElement = entryObject.get("name");
            JsonElement roleElement = entryObject.get("role");
            if (nameElement == null || nameElement.isJsonNull()
               || roleElement == null || roleElement.isJsonNull()) {
               continue;
            }
            try {
               String name = nameElement.getAsString();
               EnumJsonConverter<SocialRole> capturedConverter = roleConverter;
               SocialRole role = (SocialRole)capturedConverter.fromJson(
                  roleElement
               );
               SocialEntry allocatedSocial = new SocialEntry(name, role);

               this.registerSocial(allocatedSocial);
            } catch (RuntimeException malformedEntry) {
               // One malformed entry must not drop every remaining friend/enemy.
               ClientAccess.logger.warn("Skipping malformed social entry", malformedEntry);
            }
         }
         // Re-apply the loaded roles: a removed social resolves to null here and
         // its role is cleared from the entity, a changed one is overwritten.
         for (String previousName : previousNames) {
            this.updatePlayerRole(previousName, this.getRole(previousName));
         }
      }
   }

   @Override
   public JsonElement toJson() {
      JsonObject root = new JsonObject();
      JsonArray socials = new JsonArray();
      Iterator<SocialEntry> socialsIterator = this.entries.iterator();

      while (socialsIterator.hasNext()) {
         SocialEntry social = socialsIterator.next();
         JsonObject entryObject = new JsonObject();

         String name = social.getName();
         if (name == null || social.role() == null) {
            continue;
         }
         entryObject.addProperty("name", name);

         EnumJsonConverter<SocialRole> capturedConverter = roleConverter;
         SocialRole capturedRole = social.role();

         JsonElement roleElement = capturedConverter.toJson(capturedRole);
         entryObject.add("role", roleElement);
         socials.add(entryObject);
      }

      root.add("socials", socials);
      return root;
   }

   public void addEnemy(String name) {
      this.removeSocial(name);
      this.registerSocial(new SocialEntry(name, SocialRole.ENEMY));
   }

   public boolean isEnemyName(String name) {
      return this.getRole(name) == SocialRole.ENEMY;
   }

   @Override
   public String getConfigName() {
      return "socials.json";
   }

   public SocialRole getRole(String name) {
      Optional<SocialRole> mappedRole = this.findFirst((Predicate<SocialEntry>)entry -> {
         String capturedName = entry.getName();
         return capturedName.equalsIgnoreCase(name);
      }).map((java.util.function.Function<SocialEntry, SocialRole>)SocialEntry::role);
      return mappedRole.orElse(null);
   }

   public boolean isEnemyEntity(Entity entity) {
      if (entity instanceof Player player) {
         return this.isEnemyPlayer(player);
      } else {
         return false;
      }
   }

   public Color getColor(String name, Color defaultColor) {
      if (this.isFriendName(name)) {
         return this.getFriendColor();
      } else if (this.isEnemyName(name)) {
         return this.getEnemyColor();
      } else {
         return defaultColor;
      }
   }

   private void updatePlayerRole(String name, SocialRole role) {
      if (!this.isWorldUnavailable()) {
         ClientLevel level = ClientAccess.mc().level;
         Iterator playersIterator = level.players().iterator();

         while (playersIterator.hasNext()) {
            AbstractClientPlayer player = (AbstractClientPlayer)playersIterator.next();
            GameProfile profile = player.getGameProfile();
            String capturedPlayerName = profile.name();
            if (capturedPlayerName.equalsIgnoreCase(name) && player instanceof PlayerState roleHolder) {
               roleHolder.cnclient$setRole(role);
               return;
            }
         }
      }
   }

   @Override
   public boolean registerEntry(NamedEntry entry) {
      return this.registerSocial((SocialEntry)entry);
   }

   public boolean removeSocial(String name) {
      this.updatePlayerRole(name, null);
      return this.entries.removeIf((Predicate<SocialEntry>)entry -> {
            String capturedName = entry.getName();
            return capturedName.equalsIgnoreCase(name);
         }
      );
   }

   public boolean isEnemyPlayer(Player player) {
      PlayerState roleHolder = (PlayerState)player;
      return roleHolder.cnclient$getRole() == SocialRole.ENEMY;
   }

   public boolean isFriendPlayer(Player player) {
      PlayerState roleHolder = (PlayerState)player;
      return roleHolder.cnclient$getRole() == SocialRole.FRIEND;
   }

}
