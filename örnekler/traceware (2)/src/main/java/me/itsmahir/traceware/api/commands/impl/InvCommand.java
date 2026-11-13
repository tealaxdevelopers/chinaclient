package me.itsmahir.traceware.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.commands.Command;
import me.itsmahir.traceware.client.modules.impl.miscellaneous.InvManagerModule;
import net.minecraft.command.CommandSource;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class InvCommand extends Command {

    private static final File PRESETS_DIR = new File("Zen/Presets");

    public InvCommand() {
        super("inv", new String[]{"inventory"}, "Manage inventory presets");
    }

    @Override
    public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
        argumentBuilder.then(argument("action", StringArgumentType.string())
                .suggests(suggest("save", "load", "del"))
                .then(argument("name", StringArgumentType.string())
                        .executes(c -> {
                            String action = StringArgumentType.getString(c, "action");
                            String name = StringArgumentType.getString(c, "name");

                            if (!PRESETS_DIR.exists()) PRESETS_DIR.mkdirs();

                            switch (action.toLowerCase()) {
                                case "save" -> savePreset(name);
                                case "load" -> loadPreset(name);
                                case "del" -> deletePreset(name);
                                default -> error("Usage: inv <save|load|del> <name>");
                            }
                            return 1;
                        }))
                .executes(c -> {
                    error("Usage: inv <save|load|del> <name>");
                    return 1;
                }))
                .executes(c -> {
                    error("Usage: inv <save|load|del> <name>");
                    return 1;
                });
    }

    private void savePreset(String name) {
        File file = new File(PRESETS_DIR, name + ".txt");
        String[] slots = new String[36];
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            slots[i] = stack.isEmpty() ? "minecraft:air" : Registries.ITEM.getId(stack.getItem()).toString();
        }
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(String.join(",", slots));
            send("Saved preset: " + name);
            InvManagerModule.activePreset = slots;
            send("Loaded preset: " + name);
        } catch (IOException e) {
            error("Failed to save preset: " + name);
        }
    }

    private void loadPreset(String name) {
        File file = new File(PRESETS_DIR, name + ".txt");
        if (!file.exists()) {
            error("Preset not found: " + name);
            return;
        }
        try (Scanner scanner = new Scanner(file)) {
            if (scanner.hasNextLine()) {
                String[] slots = scanner.nextLine().split(",");
                if (slots.length == 36) {
                    InvManagerModule.activePreset = slots;
                    send("Loaded preset: " + name);
                } else {
                    error("Invalid preset format: " + name);
                }
            }
        } catch (Exception e) {
            error("Failed to load preset: " + name);
        }
    }

    private void deletePreset(String name) {
        File file = new File(PRESETS_DIR, name + ".txt");
        if (file.exists() && file.delete()) {
            send("Deleted preset: " + name);
        } else {
            error("Preset not found: " + name);
        }
    }
}