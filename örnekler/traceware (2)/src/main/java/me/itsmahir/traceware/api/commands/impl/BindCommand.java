package me.itsmahir.traceware.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.commands.Command;
import me.itsmahir.traceware.api.commands.argtype.ModuleArgumentType;
import me.itsmahir.traceware.api.utils.input.KeyboardUtils;
import net.minecraft.command.CommandSource;
import net.minecraft.util.Formatting;

public class BindCommand extends Command {

    public BindCommand() {
        super("bind", new String[]{"key", "keybind"}, "Binds a module to a key");
    }

    @Override
    public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
        argumentBuilder.then(argument("module", ModuleArgumentType.module())
                .then(argument("key", StringArgumentType.string())
                        .executes(c -> {
                            var module = ModuleArgumentType.getModule(c, "module");
                            String key = StringArgumentType.getString(c, "key");
                            if (key.equalsIgnoreCase("reset")) {
                                module.setBind(0);
                                send(Formatting.GRAY + module.getName() + Formatting.RESET + " keybind reset");
                                return 1;
                            }
                            int keycode = KeyboardUtils.getKeyNumber(key);
                            if (keycode == 0) {
                                error("Invalid key!");
                                return 0;
                            }
                            module.setBind(keycode);
                            send(Formatting.GRAY + module.getName() + Formatting.RESET + " bound to " + Formatting.AQUA + key.toUpperCase());
                            return 1;
                        }))
                .executes(c -> {
                    error("Usage: bind <module> <key|reset>");
                    return 1;
                }))
                .executes(c -> {
                    error("Usage: bind <module> <key|reset>");
                    return 1;
                });
    }
}