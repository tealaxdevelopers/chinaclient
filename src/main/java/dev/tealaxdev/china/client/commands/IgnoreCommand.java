package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.misc.IgnoreModule;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;

import java.util.Locale;

public final class IgnoreCommand extends Command {

   public IgnoreCommand() {
      super("ignore");
   }

   @Override
   public void exec(LiteralArgumentBuilder commandBuilder) {
      com.mojang.brigadier.arguments.StringArgumentType nameType = com.mojang.brigadier.arguments.StringArgumentType.word();
      RequiredArgumentBuilder nameArg = Command.argument("name", nameType);
      com.mojang.brigadier.Command<Object> addAction = context -> {
         String name = com.mojang.brigadier.arguments.StringArgumentType.getString(context, "name");
         IgnoreModule module = (IgnoreModule) ClientContext.getModule(IgnoreModule.class);
         if (module == null) {
            return 1;
         }
         String lower = name.toLowerCase(Locale.ROOT);
         // Ignore only filters while enabled (its event handlers are subscribed
         // on enable), so adding a name turns the module on.
         if (!module.isToggled()) {
            module.enable();
         }
         // addEntry runs the setting's change callback (save + listeners); the
         // raw set is the live backing collection, so mutating it directly
         // would skip them.
         if (module.ignoredSetting.containsEntry(lower)) {
            Component msg = Component.nullToEmpty(name + " is already ignored.");
            ChatUtils.printChat(msg, ChatUtils.createSignature(-4002));
         } else {
            module.ignoredSetting.addEntry(lower);
            Component msg = Component.nullToEmpty("Ignored " + name + ".");
            ChatUtils.printChat(msg, ChatUtils.createSignature(-4001));
         }
         return 1;
      };
      LiteralArgumentBuilder parent = (LiteralArgumentBuilder) commandBuilder.then(nameArg.executes(addAction));
   }
}
