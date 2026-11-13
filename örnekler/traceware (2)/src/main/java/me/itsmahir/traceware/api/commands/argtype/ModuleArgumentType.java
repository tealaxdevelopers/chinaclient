package me.itsmahir.traceware.api.commands.argtype;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.client.modules.Module;
import net.minecraft.command.CommandSource;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public class ModuleArgumentType implements ArgumentType<Module> {

    public static ModuleArgumentType module() {
        return new ModuleArgumentType();
    }

    public static Module getModule(CommandContext<?> context, String name) {
        return context.getArgument(name, Module.class);
    }

    @Override
    public Module parse(StringReader reader) throws CommandSyntaxException {
        String string = reader.readString();
        Module module = TraceWare.MODULE_MANAGER.getModule(string);
        if (module == null) {
            throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherParseException()
                    .createWithContext(reader, null);
        }
        return module;
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return CommandSource.suggestMatching(
                TraceWare.MODULE_MANAGER.getModules().stream().map(Module::getName),
                builder);
    }

    @Override
    public Collection<String> getExamples() {
        return TraceWare.MODULE_MANAGER.getModules().stream().map(Module::getName).limit(10).toList();
    }
}