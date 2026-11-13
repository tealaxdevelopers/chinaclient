package me.itsmahir.traceware.api.commands.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.itsmahir.traceware.api.commands.Command;
import net.minecraft.command.CommandSource;
import net.minecraft.util.Util;

import java.io.File;

public class FolderCommand extends Command {

    public FolderCommand() {
        super("folder", new String[]{"openfolder"}, "Opens the client folder");
    }

    @Override
    public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
        argumentBuilder.executes(c -> {
            File folder = new File("TraceWare");
            if (folder.exists()) {
                Util.getOperatingSystem().open(folder);
                send("Opened client folder");
            } else {
                error("Client folder not found");
            }
            return 1;
        });
    }
}