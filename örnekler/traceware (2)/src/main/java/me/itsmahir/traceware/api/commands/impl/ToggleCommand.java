package me.itsmahir.traceware.api.commands.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.itsmahir.traceware.api.commands.Command;
import me.itsmahir.traceware.api.commands.argtype.ModuleArgumentType;
import net.minecraft.command.CommandSource;
import net.minecraft.util.Formatting;

public class ToggleCommand extends Command {

    public ToggleCommand() {
        super("toggle", new String[]{"t"}, "Toggles a module");
    }

    @Override
    public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
        argumentBuilder.then(argument("module", ModuleArgumentType.module())
                .executes(c -> {
                    var module = ModuleArgumentType.getModule(c, "module");
                    module.setToggled(!module.isToggled());
                    send(Formatting.GRAY + module.getName() + Formatting.RESET + " is now " +
                            (module.isToggled() ? Formatting.GREEN + "enabled" : Formatting.RED + "disabled"));
                    return 1;
                }))
                .executes(c -> {
                    error("Usage: toggle <module>");
                    return 1;
                });
    }
}