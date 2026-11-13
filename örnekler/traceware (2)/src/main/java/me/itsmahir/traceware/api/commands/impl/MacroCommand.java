package me.itsmahir.traceware.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.commands.Command;
import me.itsmahir.traceware.api.utils.input.KeyboardUtils;
import net.minecraft.command.CommandSource;

public class MacroCommand extends Command {

    public MacroCommand() {
        super("macro", "Manages macros");
    }

    @Override
    public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
        argumentBuilder.then(argument("action", StringArgumentType.string())
                .suggests(suggest("add", "del", "delete", "remove", "clear", "list"))
                .then(argument("key", StringArgumentType.string())
                        .then(argument("message", StringArgumentType.greedyString())
                                .executes(c -> {
                                    String action = StringArgumentType.getString(c, "action");
                                    String key = StringArgumentType.getString(c, "key");
                                    String message = StringArgumentType.getString(c, "message");

                                    if (!action.equalsIgnoreCase("add")) {
                                        error("Usage: macro add <key> <message>");
                                        return 0;
                                    }

                                    int keycode = KeyboardUtils.getKeyNumber(key);
                                    if (keycode == 0) {
                                        error("Invalid key: " + key);
                                        return 0;
                                    }

                                    TraceWare.MACRO_MANAGER.add(message, keycode);
                                    send("Added macro: " + message + " [" + KeyboardUtils.getKeyName(keycode) + "]");
                                    return 1;
                                }))
                        .executes(c -> {
                            String action = StringArgumentType.getString(c, "action");
                            String key = StringArgumentType.getString(c, "key");

                            if (action.equalsIgnoreCase("del") || action.equalsIgnoreCase("delete") || action.equalsIgnoreCase("remove")) {
                                int keycode = KeyboardUtils.getKeyNumber(key);
                                if (keycode == 0) {
                                    error("Invalid key: " + key);
                                    return 0;
                                }
                                String msg = TraceWare.MACRO_MANAGER.getKey(keycode);
                                if (msg == null) {
                                    error("No macro bound to " + KeyboardUtils.getKeyName(keycode));
                                    return 0;
                                }
                                TraceWare.MACRO_MANAGER.remove(msg);
                                send("Removed macro: " + msg);
                            } else {
                                error("Usage: macro <add|del> <key> [message]");
                            }
                            return 1;
                        }))
                .executes(c -> {
                    String action = StringArgumentType.getString(c, "action");
                    switch (action.toLowerCase()) {
                        case "clear" -> {
                            TraceWare.MACRO_MANAGER.clear();
                            send("Cleared all macros");
                        }
                        case "list" -> {
                            var macros = TraceWare.MACRO_MANAGER.getMacros();
                            if (macros.isEmpty()) {
                                error("No macros");
                            } else {
                                StringBuilder sb = new StringBuilder("Macros: ");
                                int i = 0;
                                for (var entry : macros.entrySet()) {
                                    sb.append(entry.getKey()).append(" [").append(KeyboardUtils.getKeyName(entry.getValue())).append("]");
                                    if (++i < macros.size()) sb.append(", ");
                                }
                                send(sb.toString());
                            }
                        }
                        default -> error("Usage: macro <add|del|clear|list> [key] [message]");
                    }
                    return 1;
                }))
                .executes(c -> {
                    error("Usage: macro <add|del|clear|list> [key] [message]");
                    return 1;
                });
    }
}