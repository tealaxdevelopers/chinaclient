package me.itsmahir.traceware.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.commands.Command;
import net.minecraft.command.CommandSource;
import net.minecraft.util.Formatting;

public class HelpCommand extends Command {

    public HelpCommand() {
        super("help", new String[]{"cmds"}, "Shows command list");
    }

    @Override
    public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
        argumentBuilder.then(argument("command", StringArgumentType.string())
                .executes(c -> {
                    String name = StringArgumentType.getString(c, "command");
                    Command cmd = TraceWare.COMMAND_MANAGER.getCommand(name);
                    if (cmd == null) {
                        error("Unknown command: " + name);
                        return 0;
                    }
                    send(Formatting.AQUA + cmd.getName() + Formatting.RESET + " - " + cmd.getDescription());
                    return 1;
                }))
                .executes(c -> {
                    var commands = TraceWare.COMMAND_MANAGER.getCommands();
                    if (commands.isEmpty()) {
                        error("No commands registered");
                        return 0;
                    }
                    StringBuilder sb = new StringBuilder("Commands: ");
                    for (int i = 0; i < commands.size(); i++) {
                        sb.append(Formatting.AQUA).append(commands.get(i).getName());
                        if (i < commands.size() - 1) sb.append(Formatting.GRAY).append(", ");
                    }
                    send(sb.toString());
                    return 1;
                });
    }
}