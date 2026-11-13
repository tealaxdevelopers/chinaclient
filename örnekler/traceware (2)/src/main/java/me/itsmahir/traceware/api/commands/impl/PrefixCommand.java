package me.itsmahir.traceware.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.commands.Command;
import net.minecraft.command.CommandSource;

public class PrefixCommand extends Command {

    public PrefixCommand() {
        super("prefix", "Changes the command prefix");
    }

    @Override
    public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
        argumentBuilder.then(argument("prefix", StringArgumentType.string())
                .executes(c -> {
                    String prefix = StringArgumentType.getString(c, "prefix");
                    if (prefix.length() > 2) {
                        error("Prefix must be 2 characters or less");
                        return 0;
                    }
                    if (prefix.equals("/")) {
                        error("Prefix cannot be / (interferes with vanilla commands)");
                        return 0;
                    }
                    TraceWare.COMMAND_MANAGER.setPrefix(prefix);
                    send("Prefix changed to " + prefix);
                    return 1;
                }))
                .executes(c -> {
                    error("Current prefix: " + TraceWare.COMMAND_MANAGER.getPrefix());
                    return 1;
                });
    }
}