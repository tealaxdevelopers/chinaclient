package me.itsmahir.traceware.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.itsmahir.traceware.api.commands.Command;
import me.itsmahir.traceware.api.commands.argtype.SettingArgumentType;
import me.itsmahir.traceware.api.settings.impl.*;
import me.itsmahir.traceware.api.utils.input.KeyboardUtils;
import me.itsmahir.traceware.client.modules.Module;
import net.minecraft.command.CommandSource;

public class ModuleCommand extends Command {

    private final Module module;

    public ModuleCommand(Module module) {
        super(module.getName().toLowerCase(), module.getDescription());
        this.module = module;
    }

    @Override
    public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
        if (module.getSettings().stream().noneMatch(s -> !(s instanceof me.itsmahir.traceware.api.settings.impl.CategorySetting))) {
            return;
        }

        argumentBuilder.then(argument("setting", SettingArgumentType.setting(module))
                .then(argument("value", StringArgumentType.greedyString())
                        .suggests((ctx, builder) -> {
                            var setting = SettingArgumentType.getSetting(ctx, "setting");
                            if (setting instanceof BooleanSetting) {
                                builder.suggest("true");
                                builder.suggest("false");
                                builder.suggest("toggle");
                                builder.suggest("reset");
                            } else if (setting instanceof NumberSetting) {
                                builder.suggest("reset");
                            } else if (setting instanceof ModeSetting ms) {
                                for (String mode : ms.getModes()) {
                                    builder.suggest(mode.toLowerCase());
                                }
                                builder.suggest("reset");
                            } else if (setting instanceof BindSetting) {
                                builder.suggest("reset");
                            } else if (setting instanceof ColorSetting) {
                                builder.suggest("reset");
                            }
                            return builder.buildFuture();
                        })
                        .executes(c -> {
                            var setting = SettingArgumentType.getSetting(c, "setting");
                            String value = StringArgumentType.getString(c, "value");

                            if (value.equalsIgnoreCase("reset")) {
                                if (setting instanceof BooleanSetting bs) bs.resetValue();
                                else if (setting instanceof NumberSetting ns) ns.resetValue();
                                else if (setting instanceof ModeSetting ms) ms.resetValue();
                                else if (setting instanceof StringSetting ss) ss.setValue(ss.getDefaultValue());
                                else if (setting instanceof BindSetting bs) bs.resetValue();
                                else if (setting instanceof ColorSetting cs) cs.resetValue();
                                send(module.getName() + " " + setting.getName() + " reset");
                                return 1;
                            }

                            if (setting instanceof BooleanSetting bs) {
                                bs.setValue(Boolean.parseBoolean(value));
                                send(module.getName() + " " + setting.getName() + " -> " + bs.getValue());
                            } else if (setting instanceof NumberSetting ns) {
                                try {
                                    double num = Double.parseDouble(value);
                                    switch (ns.getType()) {
                                        case LONG -> ns.setValue((long) num);
                                        case DOUBLE -> ns.setValue(num);
                                        case FLOAT -> ns.setValue((float) num);
                                        default -> ns.setValue((int) num);
                                    }
                                    send(module.getName() + " " + setting.getName() + " -> " + ns.getValue());
                                } catch (NumberFormatException e) {
                                    error("Invalid number: " + value);
                                }
                            } else if (setting instanceof ModeSetting ms) {
                                ms.setValue(value);
                                send(module.getName() + " " + setting.getName() + " -> " + ms.getValue());
                            } else if (setting instanceof StringSetting ss) {
                                ss.setValue(value);
                                send(module.getName() + " " + setting.getName() + " -> " + ss.getValue());
                            } else if (setting instanceof BindSetting bs) {
                                int key = KeyboardUtils.getKeyNumber(value);
                                if (key != 0) {
                                    bs.setValue(key);
                                    send(module.getName() + " " + setting.getName() + " -> " + KeyboardUtils.getKeyName(key).toUpperCase());
                                } else {
                                    error("Invalid key: " + value);
                                }
                            } else if (setting instanceof ColorSetting) {
                                error("Use: " + module.getName().toLowerCase() + " <setting> <red|green|blue|alpha|sync|rainbow|code> <value>");
                            }
                            return 1;
                        }))
                .executes(c -> {
                    error("Usage: " + module.getName().toLowerCase() + " <setting> <value>");
                    return 1;
                }))
                .executes(c -> {
                    StringBuilder sb = new StringBuilder(module.getName() + " settings: ");
                    var settings = module.getSettings().stream().filter(s -> !(s instanceof me.itsmahir.traceware.api.settings.impl.CategorySetting)).toList();
                    for (int i = 0; i < settings.size(); i++) {
                        var s = settings.get(i);
                        sb.append(s.getName());
                        if (i < settings.size() - 1) sb.append(", ");
                    }
                    send(sb.toString());
                    return 1;
                });
    }
}