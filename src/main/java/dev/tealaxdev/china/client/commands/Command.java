package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.NamedFeature;
import dev.tealaxdev.china.client.managers.TaskScheduler;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public abstract class Command extends NamedFeature implements ClientAccess {
   private String[] aliases = new String[0];

   public Command(String name) {
      super(name);
   }

   protected static RequiredArgumentBuilder argument(String name, ArgumentType type) {
      return RequiredArgumentBuilder.argument(name, type);
   }

   public abstract void exec(LiteralArgumentBuilder builder);

   protected static LiteralArgumentBuilder literal(String name) {
      return LiteralArgumentBuilder.literal(name);
   }

   public String[] getAliases() {
      return this.aliases;
   }

   protected void scheduleRotationTask(Runnable task) {
      TaskScheduler scheduler = ClientContext.taskScheduler;
      scheduler.scheduleRotationTask(task, 0);
   }

   protected int scheduleScreenChange(Screen screen) {
      TaskScheduler scheduler = ClientContext.taskScheduler;
      scheduler.scheduleScreenChange(screen);
      return 1;
   }

   protected void addSubcommand(
      Command command, LiteralArgumentBuilder parent
   ) {
      String name = command.getName();
      LiteralArgumentBuilder child = literal(name);
      command.exec(child);
      parent.then(child);
   }

   protected static RequiredArgumentBuilder aliasedLiteral(String... names) {
      String name = names[0];
      AliasedLiteralArgument type = new AliasedLiteralArgument(names);
      return argument(name, type);
   }

   protected void setAliases(String... aliases) {
      this.aliases = aliases;
   }

   protected MutableComponent formatText(String text) {
      MutableComponent emptyComponent = Component.empty();
      return emptyComponent.append(ChatUtils.watermarkText(text));
   }

   /**
    * Wraps a value in quotes when it contains whitespace so it can be pasted
    * back as a single Brigadier token. Used for suggestions and click commands
    * built from user-chosen names (macros, waypoints, trades, ...).
    */
   protected static String quoteArgument(String value) {
      if (value == null || value.isEmpty()) {
         return "";
      }
      char quote = value.indexOf('"') >= 0 && value.indexOf('\'') < 0 ? '\'' : '"';
      if (value.chars().noneMatch(Character::isWhitespace)
         && value.indexOf('"') < 0
         && value.indexOf('\'') < 0
         && value.indexOf('\\') < 0) {
         return value;
      }
      // Brigadier's StringReader treats backslashes as escapes (inside and
      // outside quotes) and starts a quoted segment on any quote character, so
      // the backslash and the chosen quote must be escaped to round-trip.
      String escaped = value.replace("\\", "\\\\").replace(String.valueOf(quote), "\\" + quote);
      return quote + escaped + quote;
   }

}
