package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.screens.TradeManagerScreen;
import dev.tealaxdev.china.client.gui.screens.TradeEditorScreen;
import dev.tealaxdev.china.client.utils.inventory.TradeDefinition;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.utils.inventory.TradeEnchantmentEntry;
import dev.tealaxdev.china.client.managers.TradeRegistry;
import dev.tealaxdev.china.client.managers.CommandRegistry;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Item;

public final class TradeCommand extends Command {

   private int openNewTradeEditor(CommandContext context) {

      String name = (String)context.getArgument("name", String.class);
      TradeEditorScreen editor = new TradeEditorScreen(name);
      TradeCommand command = this;
      return command.scheduleScreenChange(editor);
   }

   private int deleteTrade(CommandContext context) {

      TradeDefinition trade = (TradeDefinition)context.getArgument("trade", TradeDefinition.class);
      dev.tealaxdev.china.client.managers.Registry registry = ClientContext.tradeRegistry;
      boolean deleted = registry.unregisterEntry(trade);

      String message = deleted
         ? "Trade %s has been deleted".formatted(trade.getName())
         : "Trade %s could not be deleted".formatted(trade.getName());
      MutableComponent component = Component.literal(message);

      MessageSignature signature = ChatUtils.createSignature(-1);
      ChatUtils.printChat(component, signature);
      return deleted ? 1 : 0;
   }

   private int clearEnchantments(CommandContext context) {

      TradeDefinition trade = (TradeDefinition)context.getArgument("trade", TradeDefinition.class);
      List<TradeEnchantmentEntry> enchantments = trade.enchants();
      try {
         enchantments.clear();
      } catch (UnsupportedOperationException immutableEnchants) {
         // Legacy entries loaded without an "enchants" key expose an immutable
         // empty list; clear() on it throws. Re-register a mutable copy so a
         // later "enchant add" works instead of failing the command.
         TradeRegistry registry = ClientContext.tradeRegistry;
         registry.unregisterByName(trade.getName());
         registry.registerTrade(new TradeDefinition(
            trade.name(), trade.from(), trade.to(), trade.maxPrice(), new ArrayList<>()
         ));
      }

      String message = "Trade %s enchants has been cleared".formatted(trade.getName());
      MutableComponent component = Component.literal(message);

      MessageSignature signature = ChatUtils.createSignature(-1);
      ChatUtils.printChat(component, signature);
      return 1;
   }

   public TradeCommand() {
      super("trade");
   }

   @Override
   public void exec(LiteralArgumentBuilder root) {

      LiteralArgumentBuilder literalBranch = Command.literal("new");

      FancyStringArgument nameArgumentType = FancyStringArgument.fancyString();
      RequiredArgumentBuilder argumentBranch = Command.argument("name", nameArgumentType);

      DefaultedRegistry fromRegistry = BuiltInRegistries.ITEM;

      ArgumentType fromItemType = RegistryEntryArgument.registry(fromRegistry);
      RequiredArgumentBuilder fromArgument = Command.argument("from", fromItemType);

      DefaultedRegistry toRegistry = BuiltInRegistries.ITEM;

      ArgumentType toItemType = RegistryEntryArgument.registry(toRegistry);
      RequiredArgumentBuilder toArgument = Command.argument("to", toItemType);

      IntegerArgumentType priceType = IntegerArgumentType.integer(1, 64);
      RequiredArgumentBuilder priceArgument = Command.argument("max_price", priceType);
      com.mojang.brigadier.Command<Object> priceCallback = this::createTrade;
      ArgumentBuilder priceBranch = priceArgument.executes(priceCallback);
      RequiredArgumentBuilder createTradeBranchBuilder = (RequiredArgumentBuilder)toArgument.then(priceBranch);
      com.mojang.brigadier.Command<Object> createTradeBranchCallback = this::createTrade;
      ArgumentBuilder createTradeBranch = createTradeBranchBuilder.executes(createTradeBranchCallback);
      ArgumentBuilder itemsBranch = fromArgument.then(createTradeBranch);
      RequiredArgumentBuilder newEditorBranchBuilder = (RequiredArgumentBuilder)argumentBranch.then(itemsBranch);
      com.mojang.brigadier.Command<Object> newEditorBranchCallback = this::openNewTradeEditor;
      ArgumentBuilder newEditorBranch = newEditorBranchBuilder.executes(newEditorBranchCallback);
      ArgumentBuilder newBranch = literalBranch.then(newEditorBranch);
      root.then(newBranch);

      literalBranch = Command.literal("edit");

      TradeRegistry capturedEditRegistry = ClientContext.tradeRegistry;

      RegistryArgumentType editArgumentType = RegistryArgumentType.create(capturedEditRegistry);
      RequiredArgumentBuilder editArgument = Command.argument("trade", editArgumentType);
      com.mojang.brigadier.Command<Object> editCallback = this::editTrade;
      ArgumentBuilder editTradeBranch = editArgument.executes(editCallback);
      ArgumentBuilder editBranch = literalBranch.then(editTradeBranch);
      root.then(editBranch);

      literalBranch = Command.literal("delete");

      TradeRegistry capturedDeleteRegistry = ClientContext.tradeRegistry;

      RegistryArgumentType deleteArgumentType = RegistryArgumentType.create(capturedDeleteRegistry);
      RequiredArgumentBuilder deleteArgument = Command.argument("trade", deleteArgumentType);
      com.mojang.brigadier.Command<Object> deleteCallback = this::deleteTrade;
      ArgumentBuilder deleteTradeBranch = deleteArgument.executes(deleteCallback);
      ArgumentBuilder deleteBranch = literalBranch.then(deleteTradeBranch);
      root.then(deleteBranch);

      literalBranch = Command.literal("enchant");

      TradeRegistry capturedEnchantRegistry = ClientContext.tradeRegistry;

      RegistryArgumentType enchantArgumentType = RegistryArgumentType.create(capturedEnchantRegistry);
      argumentBranch = Command.argument("trade", enchantArgumentType);

      LiteralArgumentBuilder clearBuilder = Command.literal("clear");
      com.mojang.brigadier.Command<Object> clearCallback = this::clearEnchantments;
      ArgumentBuilder clearBranch = clearBuilder.executes(clearCallback);
      argumentBranch = (RequiredArgumentBuilder)argumentBranch.then(clearBranch);

      EnchantmentIdArgumentType enchantmentType = new EnchantmentIdArgumentType();
      RequiredArgumentBuilder enchantmentArgument = Command.argument("enchantment", enchantmentType);

      IntegerArgumentType levelType = IntegerArgumentType.integer();
      RequiredArgumentBuilder levelArgument = Command.argument("lvl", levelType);
      com.mojang.brigadier.Command<Object> enchantmentCallback = this::addEnchantment;
      ArgumentBuilder levelBranch = levelArgument.executes(enchantmentCallback);
      ArgumentBuilder addEnchantmentBranch = enchantmentArgument.then(levelBranch);
      ArgumentBuilder enchantsBranch = argumentBranch.then(addEnchantmentBranch);
      ArgumentBuilder enchantBranch = literalBranch.then(enchantsBranch);
      root.then(enchantBranch);

      LiteralArgumentBuilder listBuilder = Command.literal("list");
      com.mojang.brigadier.Command<Object> listCallback = this::listTrades;
      ArgumentBuilder listBranch = listBuilder.executes(listCallback);
      root.then(listBranch);
      com.mojang.brigadier.Command<Object> screenCallback = context -> {
         TradeManagerScreen tradeScreen = new TradeManagerScreen();
         TradeCommand command = this;
         return command.scheduleScreenChange(tradeScreen);
      };
      root.executes(screenCallback);
   }

   private int createTrade(CommandContext context) {

      String name = (String)context.getArgument("name", String.class);

      Item fromItem = (Item)context.getArgument("from", Item.class);

      Item toItem = (Item)context.getArgument("to", Item.class);

      int maxPrice;
      try {

         Integer priceValue = (Integer)context.getArgument("max_price", Integer.class);
         maxPrice = priceValue;
      } catch (IllegalArgumentException missingPrice) {

         maxPrice = 64;
      }

      TradeDefinition createdTrade = new TradeDefinition(name, fromItem, toItem, maxPrice, new ArrayList<>());
      TradeRegistry registry = ClientContext.tradeRegistry;
      // registerTrade rejects duplicate names and pairs without an emerald
      // side; reporting success unconditionally would lie to the user.
      boolean registered = registry.registerTrade(createdTrade);

      String message = registered
         ? "Trade %s has been created".formatted(name)
         : "Trade %s could not be created (duplicate name or no emerald side)".formatted(name);
      MutableComponent component = Component.literal(message);

      MessageSignature signature = ChatUtils.createSignature(-1);
      ChatUtils.printChat(component, signature);
      return registered ? 1 : 0;
   }

   private int editTrade(CommandContext context) {

      TradeDefinition trade = (TradeDefinition)context.getArgument("trade", TradeDefinition.class);
      TradeEditorScreen editor = new TradeEditorScreen(trade);
      TradeCommand command = this;
      return command.scheduleScreenChange(editor);
   }

   private static Component createTradeListEntry(TradeDefinition trade) {
      String prefix = CommandRegistry.getPrefix();
      String tradeName = trade.getName();

      // Trade names may contain spaces; the trade argument is a single token.
      String editCommand = String.valueOf(prefix) + "trade edit " + quoteArgument(tradeName);
      String name = trade.getName();
      MutableComponent component = Component.literal(name);

      ShowText hoverEvent = new ShowText(Component.literal("Click to edit"));
      RunCommand clickEvent = new RunCommand(editCommand);
      UnaryOperator<Style> entryStyle = style -> {
         Style hoverStyle = style.withHoverEvent(hoverEvent);
         return hoverStyle.withClickEvent(clickEvent);
      };
      return component.withStyle(entryStyle);
   }

   private int addEnchantment(CommandContext context) {

      TradeDefinition trade = (TradeDefinition)context.getArgument("trade", TradeDefinition.class);

      String enchantment = (String)context.getArgument("enchantment", String.class);

      int level = (Integer)context.getArgument("lvl", Integer.class);
      TradeEnchantmentEntry enchantmentEntry = new TradeEnchantmentEntry(enchantment, level);
      try {
         trade.enchants().add(enchantmentEntry);
      } catch (UnsupportedOperationException immutableEnchants) {
         // Legacy entries loaded without an "enchants" key expose an immutable
         // empty list; re-register a mutable copy instead of crashing the command.
         List<TradeEnchantmentEntry> updatedEnchants = new ArrayList<>(trade.enchants());
         updatedEnchants.add(enchantmentEntry);
         TradeRegistry registry = ClientContext.tradeRegistry;
         registry.unregisterByName(trade.getName());
         registry.registerTrade(new TradeDefinition(
            trade.name(), trade.from(), trade.to(), trade.maxPrice(), updatedEnchants
         ));
      }

      String message = "Added enchantment %s with level %d to %s trade".formatted(enchantment, level, trade.getName());
      MutableComponent component = Component.literal(message);

      MessageSignature signature = ChatUtils.createSignature(-1);
      ChatUtils.printChat(component, signature);
      return 1;
   }

   private int listTrades(CommandContext context) {
      TradeRegistry registry = ClientContext.tradeRegistry;
      List<TradeDefinition> trades = (List<TradeDefinition>)registry.getRegistry();
      Stream<TradeDefinition> tradeStream = trades.stream();
      Function<TradeDefinition, Component> entryMapper = TradeCommand::createTradeListEntry;
      Stream<Component> entryStream = tradeStream.map(entryMapper);
      List<Component> entries = entryStream.toList();
      if (entries.isEmpty()) {

         MutableComponent emptyComponent = Component.literal("You don't have any trades yet.");
         ChatUtils.printChat(emptyComponent, -1);
         return 1;
      } else {
         MutableComponent component = Component.empty();

         component.append(("Trades list: "));

         MutableComponent separatorComponent = Component.literal(", ");
         Component formattedEntries = ComponentUtils.formatList(entries, separatorComponent);
         component.append(formattedEntries);
         ChatUtils.printChat(component, -1);
         return 1;
      }
   }

}
