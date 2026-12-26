//#if MC_1_21_8
package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.NamedFeature;
import dev.tealaxdev.china.client.commands.BaritoneCommand;
import dev.tealaxdev.china.client.commands.ModuleCommand;
import dev.tealaxdev.china.client.commands.Command;
import dev.tealaxdev.china.client.commands.EnemyFriendCommand;
import dev.tealaxdev.china.client.events.CommandExecuteEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.KeyboardHandlerCharTypedEvent;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.client.SettingsModule;
import dev.tealaxdev.china.client.settings.JsonConfigurable;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.SocialRole;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public final class CommandRegistry extends Registry<Command> implements ClientAccess, JsonConfigurable {

   private static final SettingsModule settingsModule;
   static {
      settingsModule = ClientContext.getModule(SettingsModule.class);
      if (settingsModule == null) {
         ClientAccess.logger.warn("SettingsModule not found during CommandRegistry initialization");
      }
   }
//#if MC_1_21_5
   public static final SharedSuggestionProvider suggestionSource = new ClientSuggestionProvider(
      null, ClientAccess.mc()
   );
//#else
   public static final SharedSuggestionProvider suggestionSource = new ClientSuggestionProvider(
      null, ClientAccess.mc(),
       true
   );
//#endif
   public static final CommandDispatcher commandDispatcher = new CommandDispatcher();
   private static String commandPrefix = ";";

   public static char getPrefixCharacter() {
      return commandPrefix.charAt(0);
   }

   private void registerRelationshipCommands() {
      this.registerCommand(new EnemyFriendCommand(SocialRole.FRIEND));
      this.registerCommand(new EnemyFriendCommand(SocialRole.ENEMY));
   }

   private void registerPathfindingCommand() {
      this.registerCommand(new BaritoneCommand());
   }

   public CommandRegistry() {
      EventBus eventBus = ClientAccess.eventBus;
      eventBus.subscribe(this);
      this.registerCommand(new dev.tealaxdev.china.client.commands.ActionCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.AliasCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.AltCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.AlloffCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.AngleCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.AutopotCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.AutopresetCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.BindCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.ChatfilterCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.CheststealerCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.ClipCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.ColorCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.CoordsCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.DefaultsCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.DisconnectCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.DrawnCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.FakeplayerCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.FireworksCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.FolderCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.GlintCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.GlobalCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.HelpCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.HighlightCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.KitCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.MacroCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.NamehistoryCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.NbtCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.PanicCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.PitchCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.PlaytimeCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.PluginsCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.PrefixCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.PresetCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.PrintCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.QueueCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.ReloadCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.SayCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.SeenCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.SessionCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.ToggleCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.TradeCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.WaitCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.WaypointsCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.WebhookCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.YawCommand());

      this.registerCommand(new dev.tealaxdev.china.client.commands.IgnoreCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.IgnoresCommand());
      this.registerPathfindingCommand();
      this.registerRelationshipCommands();
      this.registerModuleAliasCommands();
      ((List<Command>)this.getRegistry()).sort(Comparator.comparing((Function<Command, String>)NamedFeature::getName));
   }

   @Override
   public boolean register(Object entry) {
      Command command = (Command)entry;
      return this.registerCommand(command);
   }

   public static void executeCommand(String input) {
      CommandExecuteEvent event = new CommandExecuteEvent(input);
      EventBus eventBus = ClientAccess.eventBus;
      eventBus.post(event);
      if (event.isCancelled()) {
         return;
      }
      try {
         CommandDispatcher executionDispatcher = commandDispatcher;
         SharedSuggestionProvider source = suggestionSource;
         ParseResults parsed = commandDispatcher.parse(input, source);
         executionDispatcher.execute(parsed);
      } catch (CommandSyntaxException syntaxFailure) {
         // Brigadier's dispatcher reports nothing by itself: swallowing the
         // exception left typo'd or unknown commands with no feedback at all.
         com.mojang.brigadier.Message rawMessage = syntaxFailure.getRawMessage();
         Component errorMessage = rawMessage instanceof Component component
            ? component
            : Component.nullToEmpty(rawMessage.getString());
         ChatUtils.printChat(
            Component.empty().append(errorMessage).withStyle(ChatFormatting.RED),
            ChatUtils.createSignature(-1)
         );
      } catch (RuntimeException commandFailure) {
         // Brigadier only reports syntax errors; an executor failure must not
         // escape into the chat-screen/macro caller and take the game down.
         ClientAccess.logger.error("Command failed: {}", input, commandFailure);
      }
   }

   @Override
   public void fromJson(JsonElement config) {
      // commands.json is user-editable: a null/non-object root or a null
      // "prefix" value must not abort the whole config load.
      if (config == null || !config.isJsonObject()) {
         return;
      }
      JsonObject object = config.getAsJsonObject();
      JsonElement prefixElement = object.get("prefix");
      if (prefixElement != null && prefixElement.isJsonPrimitive()) {
         setPrefix(prefixElement.getAsString());
      }
   }

   @Override
   public JsonElement toJson() {
      JsonObject config = new JsonObject();
      String prefix = commandPrefix;
      config.addProperty("prefix", prefix);
      return config;
   }

   @Override
   public String getConfigName() {
      return "commands.json";
   }

   @Override
   public boolean registerEntry(NamedEntry entry) {
      Command command = (Command)entry;
      return this.registerCommand(command);
   }

   @EventHandler
   public void onKeyboardHandlerCharTypedEvent(KeyboardHandlerCharTypedEvent inputEvent) {
      if (KeyUtils.isShiftDown()) {
         return;
      }
      String prefixForLength = getPrefix();
      if (prefixForLength.length() != 1) {
         return;
      }
      String prefixForCharacter = getPrefix();
      char prefixCharacter = prefixForCharacter.charAt(0);
      if (prefixCharacter != inputEvent.getCharacter()) {
         return;
      }
      Minecraft minecraft = ClientAccess.mc();
      ChatScreen chatScreen = new ChatScreen("");
      minecraft.setScreen(chatScreen);
   }

   private Optional<LiteralArgumentBuilder> createMatchingModuleCommand(Command command) {
      return ClientContext.moduleRegistry.findFirst((Predicate<Module>)module -> {
         String moduleName = module.getName();
         String commandName = command.getName();
         return moduleName.equalsIgnoreCase(commandName);
      }).map((Function<Module, LiteralArgumentBuilder>)module -> {
         LiteralArgumentBuilder moduleBuilder = LiteralArgumentBuilder.literal("module");
         ModuleCommand moduleCommand = new ModuleCommand(module);
         moduleCommand.exec(moduleBuilder);
         return moduleBuilder;
      });
   }

   public static void setPrefix(String prefix) {
      if (prefix.isBlank()) {
         return;
      }
      String updatedPrefix = prefix.substring(0, 1);
      commandPrefix = updatedPrefix;
      if (settingsModule != null) {
         Setting<String> prefixSetting = settingsModule.prefixSetting;
         prefixSetting.setValue(updatedPrefix);
      }
   }

   public boolean registerCommand(Command command) {
      String commandName = command.getName();
      LiteralArgumentBuilder builder = LiteralArgumentBuilder.literal(commandName);
      command.exec(builder);
      Optional<LiteralArgumentBuilder> moduleCommand = this.createMatchingModuleCommand(command);
      moduleCommand.ifPresent(builder::then);
      LiteralCommandNode canonicalNode = commandDispatcher.register(builder);

      for (String alias : command.getAliases()) {
         CommandAliasBuilder aliasBuilder = new CommandAliasBuilder(alias);
         Iterator children = canonicalNode.getChildren().iterator();
         while (children.hasNext()) {
            CommandNode child = (CommandNode)children.next();
            aliasBuilder.then(child);
         }
         aliasBuilder.executes(canonicalNode.getCommand());
         commandDispatcher.register(aliasBuilder);
      }
      return this.entries.add(command);
   }

   public static String getPrefix() {
      return commandPrefix;
   }

   private void registerModuleAliasCommands() {
      Iterator<Module> moduleIterator = ClientContext.moduleRegistry.getRegistry().iterator();
      while (moduleIterator.hasNext()) {
         Module module = moduleIterator.next();
         Optional<Command> matchingCommand = this.findFirst((Predicate<Command>)command -> {
            String commandName = command.getName();
            String moduleName = module.getName();
            return commandName.equalsIgnoreCase(moduleName);
         });
         if (matchingCommand.isPresent()) {
            continue;
         }
         for (String alias : module.getAliases()) {
            ModuleAliasBuilder aliasBuilder = new ModuleAliasBuilder(alias.toLowerCase(java.util.Locale.ROOT));
            ModuleCommand moduleCommand = new ModuleCommand(module);
            moduleCommand.exec(aliasBuilder);
            commandDispatcher.register(aliasBuilder);
         }
      }
   }

}
//#else
package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.NamedFeature;
import dev.tealaxdev.china.client.commands.BaritoneCommand;
import dev.tealaxdev.china.client.commands.ModuleCommand;
import dev.tealaxdev.china.client.commands.Command;
import dev.tealaxdev.china.client.commands.EnemyFriendCommand;
import dev.tealaxdev.china.client.events.CommandExecuteEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.KeyboardHandlerCharTypedEvent;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.client.SettingsModule;
import dev.tealaxdev.china.client.settings.JsonConfigurable;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.SocialRole;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public final class CommandRegistry extends Registry<Command> implements ClientAccess, JsonConfigurable {

   private static final SettingsModule settingsModule = ClientContext.getModule(SettingsModule.class);

   static {
      if (settingsModule == null) {
         ClientAccess.logger.warn("SettingsModule not found during CommandRegistry initialization");
      }
   }
   public static final SharedSuggestionProvider suggestionSource = new ClientSuggestionProvider(
      null, ClientAccess.mc(), ignored -> true
   );
   public static final CommandDispatcher commandDispatcher = new CommandDispatcher();
   private static String commandPrefix = ";";

   public static char getPrefixCharacter() {
      return commandPrefix.charAt(0);
   }

   private void registerRelationshipCommands() {
      this.registerCommand(new EnemyFriendCommand(SocialRole.FRIEND));
      this.registerCommand(new EnemyFriendCommand(SocialRole.ENEMY));
   }

   private void registerPathfindingCommand() {
      this.registerCommand(new BaritoneCommand());
   }

   public CommandRegistry() {
      EventBus eventBus = ClientAccess.eventBus;
      eventBus.subscribe(this);
      this.registerCommand(new dev.tealaxdev.china.client.commands.ActionCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.AliasCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.AltCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.AlloffCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.AngleCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.AutopotCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.AutopresetCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.BindCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.ChatfilterCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.CheststealerCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.ClipCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.ColorCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.CoordsCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.DefaultsCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.DisconnectCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.DrawnCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.FakeplayerCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.FireworksCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.FolderCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.GlintCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.GlobalCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.HelpCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.HighlightCommand());
//#if MC_1_21_11
//#else
this.registerCommand(new dev.tealaxdev.china.client.commands.IgnoreCommand());
this.registerCommand(new dev.tealaxdev.china.client.commands.IgnoresCommand());
//#endif
      this.registerCommand(new dev.tealaxdev.china.client.commands.KitCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.MacroCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.NamehistoryCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.NbtCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.PanicCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.PitchCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.PlaytimeCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.PluginsCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.PrefixCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.PresetCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.PrintCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.QueueCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.ReloadCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.SayCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.SeenCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.SessionCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.ToggleCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.TradeCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.WaitCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.WaypointsCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.WebhookCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.YawCommand());

//#if MC_1_21_11
      this.registerCommand(new dev.tealaxdev.china.client.commands.IgnoreCommand());
      this.registerCommand(new dev.tealaxdev.china.client.commands.IgnoresCommand());
//#else
//#endif
      this.registerPathfindingCommand();
      this.registerRelationshipCommands();
      this.registerModuleAliasCommands();
      ((List<Command>)this.getRegistry()).sort(Comparator.comparing((Function<Command, String>)NamedFeature::getName));
   }

   @Override
   public boolean register(Object entry) {
      Command command = (Command)entry;
      return this.registerCommand(command);
   }

   public static void executeCommand(String input) {
      CommandExecuteEvent event = new CommandExecuteEvent(input);
      EventBus eventBus = ClientAccess.eventBus;
      eventBus.post(event);
      if (event.isCancelled()) {
         return;
      }
      try {
         CommandDispatcher executionDispatcher = commandDispatcher;
         SharedSuggestionProvider source = suggestionSource;
         ParseResults parsed = commandDispatcher.parse(input, source);
         executionDispatcher.execute(parsed);
      } catch (CommandSyntaxException syntaxFailure) {
         // Brigadier's dispatcher reports nothing by itself: swallowing the
         // exception left typo'd or unknown commands with no feedback at all.
         com.mojang.brigadier.Message rawMessage = syntaxFailure.getRawMessage();
         Component errorMessage = rawMessage instanceof Component component
            ? component
            : Component.nullToEmpty(rawMessage.getString());
         ChatUtils.printChat(
            Component.empty().append(errorMessage).withStyle(ChatFormatting.RED),
            ChatUtils.createSignature(-1)
         );
      } catch (RuntimeException commandFailure) {
         // Brigadier only reports syntax errors; an executor failure must not
         // escape into the chat-screen/macro caller and take the game down.
         ClientAccess.logger.error("Command failed: {}", input, commandFailure);
      }
   }

   @Override
   public void fromJson(JsonElement config) {
      // commands.json is user-editable: a null/non-object root or a null
      // "prefix" value must not abort the whole config load.
      if (config == null || !config.isJsonObject()) {
         return;
      }
      JsonObject object = config.getAsJsonObject();
      JsonElement prefixElement = object.get("prefix");
      if (prefixElement != null && prefixElement.isJsonPrimitive()) {
         setPrefix(prefixElement.getAsString());
      }
   }

   @Override
   public JsonElement toJson() {
      JsonObject config = new JsonObject();
      String prefix = commandPrefix;
      config.addProperty("prefix", prefix);
      return config;
   }

   @Override
   public String getConfigName() {
      return "commands.json";
   }

   @Override
   public boolean registerEntry(NamedEntry entry) {
      Command command = (Command)entry;
      return this.registerCommand(command);
   }

   @EventHandler
   public void onKeyboardHandlerCharTypedEvent(KeyboardHandlerCharTypedEvent inputEvent) {
      if (KeyUtils.isShiftDown()) {
         return;
      }
      String prefixForLength = getPrefix();
      if (prefixForLength.length() != 1) {
         return;
      }
      String prefixForCharacter = getPrefix();
      char prefixCharacter = prefixForCharacter.charAt(0);
      if (prefixCharacter != inputEvent.getCharacter()) {
         return;
      }
      Minecraft minecraft = ClientAccess.mc();
      ChatScreen chatScreen = new ChatScreen("", false);
      minecraft.setScreen(chatScreen);
   }

   private Optional<LiteralArgumentBuilder> createMatchingModuleCommand(Command command) {
      return ClientContext.moduleRegistry.findFirst((Predicate<Module>)module -> {
         String moduleName = module.getName();
         String commandName = command.getName();
         return moduleName.equalsIgnoreCase(commandName);
      }).map((Function<Module, LiteralArgumentBuilder>)module -> {
         LiteralArgumentBuilder moduleBuilder = LiteralArgumentBuilder.literal("module");
         ModuleCommand moduleCommand = new ModuleCommand(module);
         moduleCommand.exec(moduleBuilder);
         return moduleBuilder;
      });
   }

   public static void setPrefix(String prefix) {
      if (prefix.isBlank()) {
         return;
      }
      String updatedPrefix = prefix.substring(0, 1);
      commandPrefix = updatedPrefix;
      if (settingsModule != null) {
         Setting<String> prefixSetting = settingsModule.prefixSetting;
         prefixSetting.setValue(updatedPrefix);
      }
   }

   public boolean registerCommand(Command command) {
      String commandName = command.getName();
      LiteralArgumentBuilder builder = LiteralArgumentBuilder.literal(commandName);
      command.exec(builder);
      Optional<LiteralArgumentBuilder> moduleCommand = this.createMatchingModuleCommand(command);
      moduleCommand.ifPresent(builder::then);
      LiteralCommandNode canonicalNode = commandDispatcher.register(builder);

      for (String alias : command.getAliases()) {
         CommandAliasBuilder aliasBuilder = new CommandAliasBuilder(alias);
         Iterator children = canonicalNode.getChildren().iterator();
         while (children.hasNext()) {
            CommandNode child = (CommandNode)children.next();
            aliasBuilder.then(child);
         }
         aliasBuilder.executes(canonicalNode.getCommand());
         commandDispatcher.register(aliasBuilder);
      }
      return this.entries.add(command);
   }

   public static String getPrefix() {
      return commandPrefix;
   }

   private void registerModuleAliasCommands() {
      Iterator<Module> moduleIterator = ClientContext.moduleRegistry.getRegistry().iterator();
      while (moduleIterator.hasNext()) {
         Module module = moduleIterator.next();
         Optional<Command> matchingCommand = this.findFirst((Predicate<Command>)command -> {
            String commandName = command.getName();
            String moduleName = module.getName();
            return commandName.equalsIgnoreCase(moduleName);
         });
         if (matchingCommand.isPresent()) {
            continue;
         }
         for (String alias : module.getAliases()) {
            ModuleAliasBuilder aliasBuilder = new ModuleAliasBuilder(alias.toLowerCase(java.util.Locale.ROOT));
            ModuleCommand moduleCommand = new ModuleCommand(module);
            moduleCommand.exec(aliasBuilder);
            commandDispatcher.register(aliasBuilder);
         }
      }
   }

}
//#endif
