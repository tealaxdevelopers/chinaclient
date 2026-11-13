package me.itsmahir.traceware.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.commands.Command;
import me.itsmahir.traceware.api.utils.system.FileUtils;
import net.minecraft.command.CommandSource;

import java.io.File;
import java.io.IOException;

public class ConfigCommand extends Command {

    public ConfigCommand() {
        super("config", "Manages config profiles");
    }

    @Override
    public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
        argumentBuilder.then(argument("action", StringArgumentType.string())
                .suggests(suggest("load", "save", "reload", "current"))
                .then(argument("name", StringArgumentType.string())
                        .suggests(configNames())
                        .executes(c -> {
                            String action = StringArgumentType.getString(c, "action");
                            String name = StringArgumentType.getString(c, "name");
                            if (action.equalsIgnoreCase("load")) {
                                if (!FileUtils.fileExists(TraceWare.MOD_NAME + "/Configs/" + name + ".json")) {
                                    error("Config not found: " + name);
                                    return 0;
                                }
                                try {
                                    TraceWare.CONFIG_MANAGER.loadModules(name);
                                    send("Loaded config: " + name);
                                } catch (IOException e) {
                                    error("Failed to load config: " + name);
                                }
                            } else if (action.equalsIgnoreCase("save")) {
                                try {
                                    TraceWare.CONFIG_MANAGER.saveModules(name);
                                    send("Saved config: " + name);
                                } catch (IOException e) {
                                    error("Failed to save config: " + name);
                                }
                            } else {
                                error("Usage: config <load|save> <name>");
                            }
                            return 1;
                        }))
                .executes(c -> {
                    String action = StringArgumentType.getString(c, "action");
                    switch (action.toLowerCase()) {
                        case "reload" -> {
                            TraceWare.CONFIG_MANAGER.loadConfig();
                            send("Config reloaded");
                        }
                        case "save" -> {
                            TraceWare.CONFIG_MANAGER.saveConfig();
                            send("Config saved");
                        }
                        case "current" -> send("Current config: " + TraceWare.CONFIG_MANAGER.getCurrentConfig());
                        default -> error("Usage: config <load|save|reload|current> [name]");
                    }
                    return 1;
                }))
                .executes(c -> {
                    error("Usage: config <load|save|reload|current> [name]");
                    return 1;
                });
    }

    private SuggestionProvider<CommandSource> configNames() {
        return (context, builder) -> {
            File dir = new File(TraceWare.MOD_NAME + "/Configs/");
            File[] files = dir.listFiles((d, name) -> name.endsWith(".json"));
            if (files != null) {
                for (File file : files) {
                    String name = file.getName();
                    builder.suggest(name.substring(0, name.length() - 5));
                }
            }
            return builder.buildFuture();
        };
    }
}