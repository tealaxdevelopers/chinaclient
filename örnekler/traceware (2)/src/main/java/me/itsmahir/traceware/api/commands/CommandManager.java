package me.itsmahir.traceware.api.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import lombok.Getter;
import lombok.Setter;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.commands.impl.*;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.player.ChatInputEvent;
import net.minecraft.client.network.ClientCommandSource;
import net.minecraft.command.CommandSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter @Setter
public class CommandManager {

    private String prefix = ".";

    private final List<Command> commands = new ArrayList<>();
    private final CommandDispatcher<CommandSource> dispatcher;
    private final CommandSource source;

    public CommandManager() {
        this.dispatcher = new CommandDispatcher<>();
        this.source = new ClientCommandSource(mc.getNetworkHandler(), mc);

        TraceWare.EVENT_HANDLER.subscribe(this);

        registerCommands(
                new BindCommand(),
                new ConfigCommand(),
                new DrawnCommand(),
                new FolderCommand(),
                new FriendCommand(),
                new GrabCommand(),
                new HelpCommand(),
                new InvCommand(),
                new MacroCommand(),
                new ModulesCommand(),
                new PrefixCommand(),
                new SayCommand(),
                new ToggleCommand()
        );


        for (Command command : commands) {
            for (LiteralArgumentBuilder<CommandSource> argumentBuilder : command.getArgumentBuilders()) {
                command.buildCommand(argumentBuilder);
                dispatcher.register(argumentBuilder);
            }
        }
    }

    @SubscribeEvent
    public void onChatInput(ChatInputEvent event) {
        String text = event.getMessage().trim();
        if (!text.startsWith(prefix)) return;

        event.setCancelled(true);
        mc.inGameHud.getChatHud().addToMessageHistory(text);

        try {
            String literal = text.substring(prefix.length());
            dispatcher.execute(literal, source);
        } catch (Exception ignored) {
        }
    }

    public void execute(String input) {
        try {
            dispatcher.execute(input, source);
        } catch (Exception ignored) {
        }
    }

    private void registerCommand(Command command) {
        commands.add(command);
    }

    private void registerCommands(Command... commands) {
        Arrays.stream(commands).forEach(this::registerCommand);
    }

    public Command getCommand(String name) {
        return commands.stream()
                .filter(c -> c.getArgumentBuilders().stream()
                        .anyMatch(b -> b.getLiteral().equalsIgnoreCase(name)))
                .findFirst().orElse(null);
    }

    private static final net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();
}