package me.itsmahir.traceware.api.commands.argtype;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public class PlayerArgumentType implements ArgumentType<String> {

    public static PlayerArgumentType player() {
        return new PlayerArgumentType();
    }

    public static String getPlayer(CommandContext<?> context, String name) {
        return context.getArgument(name, String.class);
    }

    @Override
    public String parse(StringReader reader) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return reader.readString();
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        String[] literal = context.getInput().split(" ");
        var networkHandler = MinecraftClient.getInstance().getNetworkHandler();
        if (networkHandler != null) {
            for (PlayerListEntry entry : networkHandler.getPlayerList()) {
                String playerName = entry.getProfile().getName();
                for (String s : literal) {
                    if (s.isBlank() || playerName.toLowerCase().startsWith(s.toLowerCase())) {
                        builder.suggest(playerName);
                        break;
                    }
                }
            }
        }
        return builder.buildFuture();
    }

    @Override
    public Collection<String> getExamples() {
        return java.util.List.of("player");
    }
}