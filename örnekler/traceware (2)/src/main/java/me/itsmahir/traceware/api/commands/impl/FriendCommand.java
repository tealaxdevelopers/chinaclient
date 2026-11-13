package me.itsmahir.traceware.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.commands.Command;
import me.itsmahir.traceware.api.commands.argtype.PlayerArgumentType;
import net.minecraft.command.CommandSource;
import net.minecraft.util.Formatting;

public class FriendCommand extends Command {

    public FriendCommand() {
        super("friend", "Manages friends list");
    }

    @Override
    public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
        argumentBuilder.then(argument("action", StringArgumentType.string())
                .suggests(suggest("add", "del", "delete", "remove", "clear", "list"))
                .then(argument("player", PlayerArgumentType.player())
                        .executes(c -> {
                            String action = StringArgumentType.getString(c, "action");
                            String player = PlayerArgumentType.getPlayer(c, "player");
                            switch (action.toLowerCase()) {
                                case "add" -> {
                                    if (TraceWare.FRIEND_MANAGER.contains(player)) {
                                        error("Player is already a friend!");
                                    } else {
                                        TraceWare.FRIEND_MANAGER.add(player);
                                        send(Formatting.GRAY + player + Formatting.RESET + " added as friend");
                                    }
                                }
                                case "del", "delete", "remove" -> {
                                    if (!TraceWare.FRIEND_MANAGER.contains(player)) {
                                        error("Player is not a friend!");
                                    } else {
                                        TraceWare.FRIEND_MANAGER.remove(player);
                                        send(Formatting.GRAY + player + Formatting.RESET + " removed from friends");
                                    }
                                }
                                default -> error("Usage: friend <add|del> <player>");
                            }
                            return 1;
                        }))
                .executes(c -> {
                    String action = StringArgumentType.getString(c, "action");
                    if (action.equalsIgnoreCase("clear")) {
                        TraceWare.FRIEND_MANAGER.clear();
                        send("Cleared friends list");
                    } else if (action.equalsIgnoreCase("list")) {
                        var friends = TraceWare.FRIEND_MANAGER.getFriends();
                        if (friends.isEmpty()) {
                            error("No friends added");
                        } else {
                            send("Friends: " + String.join(", ", friends));
                        }
                    } else {
                        error("Usage: friend <add|del|clear|list> [player]");
                    }
                    return 1;
                }))
                .executes(c -> {
                    error("Usage: friend <add|del|clear|list> [player]");
                    return 1;
                });
    }
}