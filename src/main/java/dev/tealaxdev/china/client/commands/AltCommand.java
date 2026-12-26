package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.AltAccountManager;
import dev.tealaxdev.china.client.managers.AltAccountManager.AltAccount;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.UUID;
import net.minecraft.network.chat.Component;

public final class AltCommand extends Command {
   public AltCommand() {
      super("alt");
      this.setAliases("alts", "accounts");
   }

   private void listAccounts() {
      AltAccountManager manager = ClientContext.altAccountManager;
      if (manager == null) {
         return;
      }
      String current = manager.getCurrentName();
      if (manager.getAccounts().isEmpty()) {
         ChatUtils.printChat(Component.literal("No alt accounts saved. Use " + ClientContext.commandRegistry.getPrefix() + "alt add <name>."), ChatUtils.DEFAULT_SIGNATURE);
         return;
      }
      ChatUtils.printChat(Component.literal("Alt accounts (" + manager.getAccounts().size() + "):"), ChatUtils.DEFAULT_SIGNATURE);
      for (AltAccount account : manager.getAccounts()) {
         String marker = account.getName().equalsIgnoreCase(current) ? " (current)" : "";
         ChatUtils.printChat(Component.literal("- " + account.getName() + marker), ChatUtils.DEFAULT_SIGNATURE);
      }
   }

   private void addAccount(String name, String uuidText) {
      AltAccountManager manager = ClientContext.altAccountManager;
      if (manager == null) {
         return;
      }
      if (name.isEmpty() || name.length() > 16 || name.chars().anyMatch(Character::isWhitespace)) {
         ChatUtils.printChat(Component.literal("Name must be 1 to 16 characters without spaces."), ChatUtils.DEFAULT_SIGNATURE);
         return;
      }
      if (manager.find(name) != null) {
         ChatUtils.printChat(Component.literal("Alt account " + name + " already exists."), ChatUtils.DEFAULT_SIGNATURE);
         return;
      }
      UUID uuid;
      if (uuidText == null) {
         uuid = AltAccountManager.offlineUuid(name);
      } else {
         try {
            uuid = UUID.fromString(uuidText);
         } catch (IllegalArgumentException invalidUuid) {
            ChatUtils.printChat(Component.literal("Invalid UUID."), ChatUtils.DEFAULT_SIGNATURE);
            return;
         }
      }
      manager.add(name, uuid);
      ChatUtils.printChat(Component.literal("Added alt account " + name + "."), ChatUtils.DEFAULT_SIGNATURE);
   }

   private void removeAccount(String name) {
      AltAccountManager manager = ClientContext.altAccountManager;
      if (manager == null) {
         return;
      }
      if (!manager.remove(name)) {
         ChatUtils.printChat(Component.literal("Alt account " + name + " was not found."), ChatUtils.DEFAULT_SIGNATURE);
         return;
      }
      ChatUtils.printChat(Component.literal("Removed alt account " + name + "."), ChatUtils.DEFAULT_SIGNATURE);
   }

   private void useAccount(String name) {
      AltAccountManager manager = ClientContext.altAccountManager;
      if (manager == null) {
         return;
      }
      AltAccount account = manager.find(name);
      if (account == null) {
         ChatUtils.printChat(Component.literal("Alt account " + name + " was not found."), ChatUtils.DEFAULT_SIGNATURE);
         return;
      }
      manager.apply(account);
      ChatUtils.printChat(Component.literal("Now using " + account.getName() + "."), ChatUtils.DEFAULT_SIGNATURE);
   }

   @Override
   public void exec(LiteralArgumentBuilder builder) {
      builder.executes(context -> {
         this.listAccounts();
         return 1;
      });
      builder.then(literal("list").executes(context -> {
         this.listAccounts();
         return 1;
      }));
      builder.then(literal("add")
         .then(argument("name", StringArgumentType.word())
            .executes(context -> {
               this.addAccount((String)context.getArgument("name", String.class), null);
               return 1;
            })
            .then(argument("uuid", StringArgumentType.word()).executes(context -> {
               this.addAccount(
                  (String)context.getArgument("name", String.class),
                  (String)context.getArgument("uuid", String.class)
               );
               return 1;
            }))));
      builder.then(literal("remove")
         .then(argument("name", StringArgumentType.word()).executes(context -> {
            this.removeAccount((String)context.getArgument("name", String.class));
            return 1;
         })));
      builder.then(literal("use")
         .then(argument("name", StringArgumentType.word()).executes(context -> {
            this.useAccount((String)context.getArgument("name", String.class));
            return 1;
         })));
   }
}
