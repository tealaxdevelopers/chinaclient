package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.ConfigurationManager;
import dev.tealaxdev.china.client.managers.TaskScheduler;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.managers.CommandRegistry;
import dev.tealaxdev.china.client.modules.Keybind;
import dev.tealaxdev.china.client.modules.client.UIModule;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.CommandNode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MutableComponent;

public final class HelpCommand extends Command {

   public HelpCommand() {
      super("help");
   }

   @Override
   public void exec(LiteralArgumentBuilder root) {

      // The data directory lives under the Minecraft game directory, not the
      // process working directory, and it may have been migrated from a legacy
      // name; a relative File("cnclient-fabric") check reported "first launch"
      // forever whenever the launcher's cwd differed. This runs while the
      // command tree is built, before prepareDirectories() creates the folder,
      // so existence here really means a previous session.
      boolean firstLaunch = !java.nio.file.Files.exists(ConfigurationManager.ROOT_DIRECTORY);
      if (firstLaunch) {
         TaskScheduler scheduler = ClientContext.taskScheduler;
         Runnable welcomeAction = () -> {

               MutableComponent message = Component.literal("Welcome to cnclient!");

               MessageSignature welcomeSignature = ChatUtils.createSignature(-1001);
               ChatUtils.printChat(message, welcomeSignature);

               message = Component.literal("The UI bind is ");
               UIModule uiModule = UIModule.INSTANCE;
               Keybind uiKeybind = uiModule.getKeybind();
               String keybindName = uiKeybind.getDisplayName();
               HelpCommand commandForKeybind = this;
               MutableComponent formattedKeybind = commandForKeybind.formatText(keybindName);
               message = message.append(formattedKeybind);

               MessageSignature uiSignature = ChatUtils.createSignature(-1002);
               ChatUtils.printChat(message, uiSignature);

               message = Component.literal("The command prefix is ");

               String commandPrefix = CommandRegistry.getPrefix();
               HelpCommand commandForPrefix = this;
               MutableComponent formattedPrefix = commandForPrefix.formatText(commandPrefix);
               message = message.append(formattedPrefix);

               MessageSignature prefixSignature = ChatUtils.createSignature(-1003);
               ChatUtils.printChat(message, prefixSignature);
            };
         scheduler.scheduleRotationTask(welcomeAction, 0);
      }

      com.mojang.brigadier.Command<Object> helpAction = context -> {
            ArrayList<String> commandNames = new ArrayList<>();
            CommandRegistry registry = ClientContext.commandRegistry;
            List<Command> commands = (List)registry.getRegistry();
            commands.forEach(command -> {
               commandNames.add(command.getName());
            });
            MutableComponent message = Component.empty();

            Object[] countArguments = new Object[1];
            int count = commandNames.size();
            countArguments[0] = count;
            String heading = ("Commands (%d): ").formatted((countArguments));
            message.append(heading);

            String formattedNames = String.join(", ", commandNames) + ".";
            Component namesComponent = Component.nullToEmpty(formattedNames);
            message.append(namesComponent);

            MessageSignature helpSignature = ChatUtils.createSignature(-1);
            ChatUtils.printChat(message, helpSignature);
            return 1;
         };
      root.executes(helpAction);

      // Per-command detail: the reference client prints the command
      // description and every generated usage line for "help <command>".
      RequiredArgumentBuilder commandArgument = Command.argument("command", FancyStringArgument.fancyString());
      SuggestionProvider<Object> commandNameSuggestions = this::suggestCommandNames;
      commandArgument.suggests(commandNameSuggestions);
      com.mojang.brigadier.Command<Object> commandHelpAction = context -> {
         String requestedName = (String)context.getArgument("command", String.class);
         return this.printCommandHelp(requestedName);
      };
      root.then(commandArgument.executes(commandHelpAction));
   }

   private CompletableFuture suggestCommandNames(CommandContext context, SuggestionsBuilder builder) {
      CommandDispatcher dispatcher = CommandRegistry.commandDispatcher;
      Stream<String> nodeNames = ((Collection<CommandNode>)dispatcher.getRoot().getChildren())
         .stream()
         .map(CommandNode::getName);
      return SharedSuggestionProvider.suggest(nodeNames, builder);
   }

   private int printCommandHelp(String requestedName) {
      CommandDispatcher dispatcher = CommandRegistry.commandDispatcher;
      CommandNode node = findNode(dispatcher, requestedName);
      String prefix = CommandRegistry.getPrefix();
      if (node == null) {
         MutableComponent unknown = Component.literal("Unknown command: ");
         unknown = unknown.append(this.formatText(requestedName));
         ChatUtils.printChat(unknown, ChatUtils.createSignature(-1));
         return 0;
      }

      String commandName = node.getName();
      MutableComponent message = Component.empty();
      message.append(Component.literal(prefix + commandName));
      Command registered = (Command)ClientContext.commandRegistry
         .findFirst((Predicate<Command>)candidate -> candidate.getName().equalsIgnoreCase(commandName))
         .orElse(null);
      if (registered != null && registered.isDescriptionPresent()) {
         message.append(Component.literal(" - " + registered.getDescription()));
      }

      String[] usages = dispatcher.getAllUsage(node, CommandRegistry.suggestionSource, false);
      for (String usage : usages) {
         if (usage.isEmpty()) {
            continue;
         }
         // Brigadier's usage lines already start with the node's own name
         // ("help <command>"); prefixing commandName again printed
         // "?help help <command>".
         message.append(Component.literal("\n" + prefix + usage));
      }

      ChatUtils.printChat(message, ChatUtils.createSignature(-1));
      return 1;
   }

   private static CommandNode findNode(CommandDispatcher dispatcher, String requestedName) {
      CommandNode node = dispatcher.getRoot().getChild(requestedName);
      if (node != null) {
         return node;
      }
      // Literals are case-sensitive in Brigadier, but the client's argument
      // types resolve names case-insensitively; help should agree with them.
      for (CommandNode child : (Collection<CommandNode>)dispatcher.getRoot().getChildren()) {
         if (child.getName().equalsIgnoreCase(requestedName)) {
            return child;
         }
      }
      return null;
   }

}
