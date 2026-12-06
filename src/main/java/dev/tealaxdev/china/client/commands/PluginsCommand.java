package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.tree.CommandNode;
import java.util.HashSet;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import net.minecraft.network.protocol.game.ServerboundCommandSuggestionPacket;

public final class PluginsCommand extends Command {
   private final ElapsedTimer stopwatch = new ElapsedTimer();
   // Written from the command thread and read from Netty packet handlers.
   private volatile boolean queryPending;

   public PluginsCommand() {
      super("plugins");
      PluginsCommand command = this;
      EventBus eventBus = ClientAccess.eventBus;
      eventBus.subscribe(command);
   }

   @Override
   public void exec(LiteralArgumentBuilder root) {
      com.mojang.brigadier.Command<Object> fetchAction = context -> {
         PacketSender.send(new ServerboundCommandSuggestionPacket(0, "/"));

         MutableComponent fetchingMessage = Component.literal("Fetching plugins...");

         ChatUtils.printChat(
            fetchingMessage, ChatUtils.createSignature(-3)
         );
         this.stopwatch.reset();
         this.queryPending = true;
         return 1;
      };
      root.executes(fetchAction);
   }

   private Component formatPlugins(Iterable<String> commandNames) {
      HashSet<String> namespaces = new HashSet<>();
      for (String commandName : commandNames) {
         String[] parts = commandName.split(":");
         if (parts.length > 1 && !parts[0].isEmpty()) {
            namespaces.add(parts[0]);
         }
      }

      Component pluginList = ComponentUtils.formatList(namespaces, pluginName ->
         Component.literal(pluginName).withStyle(style ->
            ChatUtils.withDynamicColor(style, () -> ColorUtils.getThemeColor().hashCode())
         )
      );
      MutableComponent message = Component.empty().append("Found plugins [");
      Component count = Component.literal(String.valueOf(namespaces.size())).withStyle(ChatFormatting.GRAY);
      message = message.append(count);
      return message.append("]: ").append(pluginList);
   }

   @EventHandler
   private void onPacketReceive(
      PacketEvent.Receive event
   ) {
      if (!this.queryPending) {
         return;
      }
      // This runs on the Netty thread. Decide here (the timer is volatile) and
      // do everything that touches client state on the client thread.
      ClientboundCommandSuggestionsPacket suggestionsPacket =
         event.getPacket() instanceof ClientboundCommandSuggestionsPacket packet ? packet : null;
      if (suggestionsPacket == null && !this.stopwatch.hasElapsed(3000L)) {
         return;
      }
      this.queryPending = false;
      ClientAccess.cnclientMinecraft.execute(() -> this.handleQueryResponse(suggestionsPacket));
   }

   private void handleQueryResponse(ClientboundCommandSuggestionsPacket suggestionsPacket) {
      if (suggestionsPacket != null) {
         Suggestions suggestions = suggestionsPacket.toSuggestions();
         List<String> suggestionTexts = suggestions.getList().stream().map(Suggestion::getText).toList();
         ChatUtils.printChat(this.formatPlugins(suggestionTexts), ChatUtils.createSignature(-3));
         return;
      }
      ClientPacketListener connection = ClientAccess.cnclientMinecraft.player == null
         ? null
         : ClientAccess.cnclientMinecraft.player.connection;
      List<String> commandNames = connection == null
         ? List.of()
         : connection.getCommands().getRoot().getChildren().stream()
            .map(CommandNode::getName)
            .filter(commandName -> !commandName.contains("fabric-command-api-v2"))
            .toList();
      if (commandNames.isEmpty()) {
         MutableComponent failureMessage = Component.literal("Couldn't get plugins");
         ChatUtils.printChat(failureMessage, ChatUtils.createSignature(-3));
      } else {
         Component fallbackMessage = this.formatPlugins(commandNames);
         ChatUtils.printChat(fallbackMessage, ChatUtils.createSignature(-3));
      }
   }

}
