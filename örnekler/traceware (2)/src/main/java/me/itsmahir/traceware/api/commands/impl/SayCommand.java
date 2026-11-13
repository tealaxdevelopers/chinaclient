package me.itsmahir.traceware.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.itsmahir.traceware.api.commands.Command;
import net.minecraft.command.CommandSource;

public class SayCommand extends Command {

    public SayCommand() {
        super("say", "Sends a message to chat");
    }

    @Override
    public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
        argumentBuilder.then(argument("message", StringArgumentType.greedyString())
                .executes(c -> {
                    String message = StringArgumentType.getString(c, "message");
                    if (mc.getNetworkHandler() != null) {
                        mc.getNetworkHandler().sendChatMessage(message);
                    }
                    return 1;
                }))
                .executes(c -> {
                    error("Usage: say <message>");
                    return 1;
                });
    }
}