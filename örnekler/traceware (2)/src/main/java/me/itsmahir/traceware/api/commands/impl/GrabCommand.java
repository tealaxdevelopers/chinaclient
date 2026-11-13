package me.itsmahir.traceware.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.commands.Command;
import net.minecraft.command.CommandSource;

public class GrabCommand extends Command {

    public GrabCommand() {
        super("grab", "Copies info to clipboard");
    }

    @Override
    public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
        argumentBuilder.then(argument("type", StringArgumentType.string())
                .suggests(suggest("ip", "coords", "name"))
                .executes(c -> {
                    String type = StringArgumentType.getString(c, "type");
                    String text = switch (type.toLowerCase()) {
                        case "ip" -> TraceWare.SERVER_MANAGER.getServer() != null ? TraceWare.SERVER_MANAGER.getServer() : "localhost";
                        case "coords" -> {
                            if (mc.player != null) {
                                yield "[" + (int) mc.player.getX() + ", " + (int) mc.player.getY() + ", " + (int) mc.player.getZ() + "]";
                            }
                            yield "[0, 0, 0]";
                        }
                        case "name" -> mc.player != null ? mc.player.getName().getString() : "unknown";
                        default -> null;
                    };
                    if (text == null) {
                        error("Usage: grab <ip|coords|name>");
                        return 0;
                    }
                    mc.keyboard.setClipboard(text);
                    send("Copied " + type + ": " + text);
                    return 1;
                }))
                .executes(c -> {
                    error("Usage: grab <ip|coords|name>");
                    return 1;
                });
    }
}