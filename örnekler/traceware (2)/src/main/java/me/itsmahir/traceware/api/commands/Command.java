package me.itsmahir.traceware.api.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import lombok.Getter;
import net.minecraft.command.CommandSource;
import net.minecraft.util.Formatting;

import java.util.HashSet;
import java.util.Set;

@Getter
public abstract class Command {

    private final String name, description;
    private final Set<LiteralArgumentBuilder<CommandSource>> argumentBuilders = new HashSet<>();

    public Command(String name, String description) {
        this.name = name;
        this.description = description;
        this.argumentBuilders.add(LiteralArgumentBuilder.literal(name));
    }

    public Command(String name, String[] aliases, String description) {
        this.name = name;
        this.description = description;
        this.argumentBuilders.add(LiteralArgumentBuilder.literal(name));
        for (String alias : aliases) {
            argumentBuilders.add(LiteralArgumentBuilder.literal(alias));
        }
    }

    public abstract void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder);

    protected <T> RequiredArgumentBuilder<CommandSource, T> argument(String name, ArgumentType<T> type) {
        return RequiredArgumentBuilder.argument(name, type);
    }

    protected SuggestionProvider<CommandSource> suggest(String... suggestions) {
        return (context, builder) -> CommandSource.suggestMatching(Lists.newArrayList(suggestions), builder);
    }

    protected void send(String message) {
        sendMessage(message);
    }

    protected void send(String message, Object... args) {
        sendMessage(String.format(message, args));
    }

    protected void error(String message) {
        sendMessage(Formatting.RED + message);
    }

    private void sendMessage(String message) {
        if (mc.getNetworkHandler() == null) return;
        mc.inGameHud.getChatHud().addMessage(net.minecraft.text.Text.literal(message));
    }

    protected static final net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();
}