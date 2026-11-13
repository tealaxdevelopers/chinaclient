package me.itsmahir.traceware.api.commands.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.commands.Command;
import net.minecraft.command.CommandSource;
import net.minecraft.util.Formatting;

public class ModulesCommand extends Command {

    public ModulesCommand() {
        super("modules", new String[]{"mods"}, "Lists all modules");
    }

    @Override
    public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
        argumentBuilder.executes(c -> {
            var modules = TraceWare.MODULE_MANAGER.getModules();
            if (modules.isEmpty()) {
                error("No modules registered");
                return 0;
            }
            StringBuilder sb = new StringBuilder("Modules (" + modules.size() + "): ");
            for (int i = 0; i < modules.size(); i++) {
                var m = modules.get(i);
                sb.append(m.isToggled() ? Formatting.GREEN : Formatting.RED)
                        .append(m.getName())
                        .append(Formatting.GRAY);
                if (i < modules.size() - 1) sb.append(", ");
            }
            send(sb.toString());
            return 1;
        });
    }
}