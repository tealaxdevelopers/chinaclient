package me.itsmahir.traceware.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.commands.Command;
import me.itsmahir.traceware.api.commands.argtype.ModuleArgumentType;
import net.minecraft.command.CommandSource;
import net.minecraft.util.Formatting;

public class DrawnCommand extends Command {

    public DrawnCommand() {
        super("drawn", "Toggles drawn state in module list");
    }

    @Override
    public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
        argumentBuilder.then(argument("module", ModuleArgumentType.module())
                .then(argument("state", StringArgumentType.string())
                        .suggests(suggest("true", "false", "reset"))
                        .executes(c -> {
                            var module = ModuleArgumentType.getModule(c, "module");
                            String state = StringArgumentType.getString(c, "state");
                            switch (state.toLowerCase()) {
                                case "true" -> {
                                    module.drawn.setValue(true);
                                    send(Formatting.GRAY + module.getName() + Formatting.RESET + " is now visible");
                                }
                                case "false" -> {
                                    module.drawn.setValue(false);
                                    send(Formatting.GRAY + module.getName() + Formatting.RESET + " is now hidden");
                                }
                                case "reset" -> {
                                    module.drawn.setValue(module.drawn.getDefaultValue());
                                    send(Formatting.GRAY + module.getName() + Formatting.RESET + " drawn reset");
                                }
                                default -> error("Usage: drawn <module> <true|false|reset>");
                            }
                            return 1;
                        }))
                .executes(c -> {
                    error("Usage: drawn <module> <true|false|reset>");
                    return 1;
                }))
                .executes(c -> {
                    error("Usage: drawn <module> <true|false|reset>");
                    return 1;
                });
    }
}