package me.itsmahir.traceware.api.commands.argtype;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import me.itsmahir.traceware.api.settings.Setting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.client.modules.Module;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public class SettingArgumentType implements ArgumentType<Setting> {

    private final Module module;

    private SettingArgumentType(Module module) {
        this.module = module;
    }

    public static SettingArgumentType setting(Module module) {
        return new SettingArgumentType(module);
    }

    public static Setting getSetting(CommandContext<?> context, String name) {
        return context.getArgument(name, Setting.class);
    }

    @Override
    public Setting parse(StringReader reader) throws CommandSyntaxException {
        String name = reader.readString();
        for (Setting s : module.getSettings()) {
            if (s instanceof CategorySetting) continue;
            if (s.getName().equalsIgnoreCase(name)) {
                return s;
            }
        }
        throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherParseException()
                .createWithContext(reader, "Unknown setting: " + name);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        for (Setting setting : module.getSettings()) {
            if (setting instanceof CategorySetting) continue;
            builder.suggest(setting.getName().toLowerCase());
        }
        return builder.buildFuture();
    }

    @Override
    public Collection<String> getExamples() {
        return module.getSettings().stream()
                .filter(s -> !(s instanceof CategorySetting))
                .map(Setting::getName).limit(5).toList();
    }
}