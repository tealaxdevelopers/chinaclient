package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.misc.IgnoreModule;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;

public final class IgnoresCommand extends Command {

   public IgnoresCommand() {
      super("ignores");
   }

   @Override
   public void exec(LiteralArgumentBuilder commandBuilder) {
      com.mojang.brigadier.Command<Object> action = context -> {
         IgnoreModule module = (IgnoreModule) ClientContext.getModule(IgnoreModule.class);
         if (module == null) {
            return 1;
         }
         java.util.Set<String> ignored = module.ignoredSetting.getValue();
         if (ignored == null || ignored.isEmpty()) {
            Component msg = Component.nullToEmpty("Ignored list is empty.");
            ChatUtils.printChat(msg, ChatUtils.createSignature(-4003));
            return 1;
         }
         Component msg = Component.nullToEmpty("Ignored (" + ignored.size() + "): " + String.join(", ", ignored));
         ChatUtils.printChat(msg, ChatUtils.createSignature(-4004));
         return 1;
      };
      commandBuilder.executes(action);
   }
}
