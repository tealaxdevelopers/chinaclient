package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.settings.JsonConfigurable;
import dev.tealaxdev.china.mixin.UserAccessor;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;

/**
 * Stores offline alt accounts (name + UUID) in alts.json and applies the
 * selected account to the current Minecraft session.
 */
public final class AltAccountManager implements ClientAccess, JsonConfigurable {
   private final List<AltAccount> accounts = new ArrayList<>();

   public static final class AltAccount {
      private final String name;
      private final UUID uuid;

      public AltAccount(String name, UUID uuid) {
         this.name = name;
         this.uuid = uuid;
      }

      public String getName() {
         return this.name;
      }

      public UUID getUuid() {
         return this.uuid;
      }
   }

   public List<AltAccount> getAccounts() {
      return Collections.unmodifiableList(this.accounts);
   }

   public AltAccount find(String name) {
      if (name == null) {
         return null;
      }
      for (AltAccount account : this.accounts) {
         if (account.getName().equalsIgnoreCase(name)) {
            return account;
         }
      }
      return null;
   }

   public String getCurrentName() {
      Minecraft minecraft = ClientAccess.mc();
      return minecraft == null || minecraft.getUser() == null ? "" : minecraft.getUser().getName();
   }

   public boolean add(String name, UUID uuid) {
      if (this.find(name) != null) {
         return false;
      }
      this.accounts.add(new AltAccount(name, uuid));
      this.saveConfig();
      return true;
   }

   public boolean remove(String name) {
      AltAccount account = this.find(name);
      if (account == null) {
         return false;
      }
      this.accounts.remove(account);
      this.saveConfig();
      return true;
   }

   /**
    * Makes the given account the active Minecraft user and reconnects to the
    * current server, if there is one.
    */
   public void apply(AltAccount account) {
      Minecraft minecraft = ClientAccess.mc();
      if (minecraft == null || account == null) {
         return;
      }
      ClientPacketListener listener = minecraft.getConnection();
      ServerData server = listener == null ? null : listener.getServerData();
      UserAccessor user = (UserAccessor)minecraft.getUser();
      user.setUsername(account.getName());
      user.setUuid(account.getUuid());
      this.saveConfig();
      if (server != null) {
         listener.getConnection().disconnect(Component.empty());
         ConnectScreen.startConnecting(
            new JoinMultiplayerScreen(new TitleScreen()),
            minecraft,
            ServerAddress.parseString(server.ip),
            server,
            true,
            null
         );
      }
   }

   public static UUID offlineUuid(String name) {
      return UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
   }

   private void saveConfig() {
      if (ClientContext.configurationManager != null) {
         ClientContext.configurationManager.save();
      }
   }

   @Override
   public String getConfigName() {
      return "alts.json";
   }

   @Override
   public void fromJson(JsonElement json) {
      this.accounts.clear();
      if (json == null || !json.isJsonObject()) {
         return;
      }
      JsonElement accountsElement = json.getAsJsonObject().get("accounts");
      if (accountsElement == null || !accountsElement.isJsonArray()) {
         return;
      }
      JsonArray accountsArray = accountsElement.getAsJsonArray();
      for (JsonElement element : accountsArray) {
         if (!element.isJsonObject()) {
            continue;
         }
         JsonObject accountJson = element.getAsJsonObject();
         JsonElement nameElement = accountJson.get("name");
         JsonElement uuidElement = accountJson.get("uuid");
         if (nameElement == null || !nameElement.isJsonPrimitive() || uuidElement == null || !uuidElement.isJsonPrimitive()) {
            continue;
         }
         String name = nameElement.getAsString();
         if (name.isEmpty() || this.find(name) != null) {
            continue;
         }
         UUID uuid;
         try {
            uuid = UUID.fromString(uuidElement.getAsString());
         } catch (IllegalArgumentException invalidUuid) {
            uuid = offlineUuid(name);
         }
         this.accounts.add(new AltAccount(name, uuid));
      }
   }

   @Override
   public JsonElement toJson() {
      JsonObject root = new JsonObject();
      JsonArray accountsArray = new JsonArray();
      for (AltAccount account : this.accounts) {
         JsonObject accountJson = new JsonObject();
         accountJson.addProperty("name", account.getName());
         accountJson.addProperty("uuid", account.getUuid().toString());
         accountsArray.add(accountJson);
      }
      root.add("accounts", accountsArray);
      return root;
   }
}
