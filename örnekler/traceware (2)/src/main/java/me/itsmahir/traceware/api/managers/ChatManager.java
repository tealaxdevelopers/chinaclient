package me.itsmahir.traceware.api.managers;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.mixins.accessors.gui.ChatHudAccessor;
import me.itsmahir.traceware.client.modules.impl.client.manager.ManagerModule;
import me.itsmahir.traceware.client.modules.impl.client.manager.components.CommandsComponent;
import me.itsmahir.traceware.client.modules.impl.miscellaneous.BetterChatModule;
import me.itsmahir.traceware.api.utils.IMinecraft;
import me.itsmahir.traceware.api.utils.chat.ChatUtils;
import me.itsmahir.traceware.api.utils.mixins.IChatHudLine;
import me.itsmahir.traceware.api.utils.mixins.IChatHudLineVisible;
import me.itsmahir.traceware.api.utils.text.FormattingUtils;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.client.util.ChatMessages;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

public class ChatManager implements IMinecraft {

    private final List<String> awaitMessages = new ArrayList<>();

    public ChatManager() {
        TraceWare.EVENT_HANDLER.subscribe(this);
    }

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.inGameHud == null) return;
        if (awaitMessages.isEmpty()) return;

        for (String message : new ArrayList<>(awaitMessages)) {
            addMessage(message);
            awaitMessages.remove(message);
        }
    }

    public void message(String message) {
        if (mc.player == null || mc.inGameHud == null) return;
        addMessage(getWatermark() + " " + ChatUtils.getSecondary() + message);
    }

    public void message(String message, String identifier) {
        if (mc.player == null || mc.inGameHud == null) return;
        deleteMessage(identifier);
        addMessage(getWatermark() + " " + ChatUtils.getSecondary() + message, identifier);
    }

    public void tagged(String message, String tag) {
        if (mc.player == null || mc.inGameHud == null) return;
        CommandsComponent commands = TraceWare.MODULE_MANAGER.getModule(ManagerModule.class).getCommandsComponent();
        String secondary = FormattingUtils.getFormatting(commands.secondaryWatermarkColor.getValue()).toString();
        String primary = FormattingUtils.getFormatting(commands.primaryWatermarkColor.getValue()).toString();
        addMessage(getWatermark() + " " + secondary + "[" + primary + tag + secondary + "] " + ChatUtils.getSecondary() + message);
    }

    public void tagged(String message, String tag, String identifier) {
        if (mc.player == null || mc.inGameHud == null) return;
        CommandsComponent commands = TraceWare.MODULE_MANAGER.getModule(ManagerModule.class).getCommandsComponent();
        String secondary = FormattingUtils.getFormatting(commands.secondaryWatermarkColor.getValue()).toString();
        String primary = FormattingUtils.getFormatting(commands.primaryWatermarkColor.getValue()).toString();
        deleteMessage(identifier);
        addMessage(getWatermark() + " " + secondary + "[" + primary + tag + secondary + "] " + ChatUtils.getSecondary() + message, identifier);
    }

    public void info$await(String message) {
        awaitMessages.add(getWatermark() + Formatting.DARK_BLUE + " [" + Formatting.BLUE + "?" + Formatting.DARK_BLUE + "] " + ChatUtils.getSecondary() + message);
    }

    public void info(String message) {
        if (mc.player == null || mc.inGameHud == null) return;
        addMessage(getWatermark() + Formatting.DARK_BLUE + " [" + Formatting.BLUE + "?" + Formatting.DARK_BLUE + "] " + ChatUtils.getSecondary() + message);
    }

    public void warn$await(String message) {
        awaitMessages.add(getWatermark() + Formatting.GOLD + " [" + Formatting.YELLOW + "!" + Formatting.GOLD + "] " + ChatUtils.getSecondary() + message);
    }

    public void warn(String message) {
        if (mc.player == null || mc.inGameHud == null) return;
        addMessage(getWatermark() + Formatting.GOLD + " [" + Formatting.YELLOW + "!" + Formatting.GOLD + "] " + ChatUtils.getSecondary() + message);
    }

    public void error$await(String message) {
        awaitMessages.add(getWatermark() + Formatting.DARK_RED + " [" + Formatting.RED + "!!" + Formatting.DARK_RED + "] " + ChatUtils.getSecondary() + message);
    }

    public void error(String message) {
        if (mc.player == null || mc.inGameHud == null) return;
        addMessage(getWatermark() + Formatting.DARK_RED + " [" + Formatting.RED + "!!" + Formatting.DARK_RED + "] " + ChatUtils.getSecondary() + message);
    }

    public void await(String message) {
        awaitMessages.add(getWatermark() + " " + ChatUtils.getSecondary() + message);
    }

    public void await(String message, String tag) {
        CommandsComponent commands = TraceWare.MODULE_MANAGER.getModule(ManagerModule.class).getCommandsComponent();
        String secondary = FormattingUtils.getFormatting(commands.secondaryWatermarkColor.getValue()).toString();
        String primary = FormattingUtils.getFormatting(commands.primaryWatermarkColor.getValue()).toString();
        awaitMessages.add(getWatermark() + " " + secondary + "[" + primary + tag + secondary + "] " + ChatUtils.getSecondary() + message);
    }

    public void addMessage(String message) {
        addTextMessage(Text.literal(message), "");
    }

    public void addMessage(String message, String identifier) {
        addTextMessage(Text.literal(message), identifier);
    }

    private void addTextMessage(Text message, String identifier) {
        if (!mc.isOnThread()) {
            mc.execute(() -> addTextMessage(message, identifier));
            return;
        }

        ChatHudLine line = new ChatHudLine(mc.inGameHud.getTicks(), message, null, MessageIndicator.system());

        ((IChatHudLine) (Object) line).zen$setClientMessage(true);
        ((IChatHudLine) (Object) line).zen$setClientIdentifier(identifier);

        ((ChatHudAccessor) mc.inGameHud.getChatHud()).invokeLogChatMessage(line);
        ((ChatHudAccessor) mc.inGameHud.getChatHud()).invokeAddMessage(line);

        List<OrderedText> list = ChatMessages.breakRenderedChatMessageLines(line.content(), MathHelper.floor((double) mc.inGameHud.getChatHud().getWidth() / mc.inGameHud.getChatHud().getChatScale()), mc.textRenderer);
        for (int j = 0; j < list.size(); ++j) {
            OrderedText orderedText = list.get(j);

            if (mc.inGameHud.getChatHud().isChatFocused() && ((ChatHudAccessor) mc.inGameHud.getChatHud()).getScrolledLines() > 0) {
                ((ChatHudAccessor) mc.inGameHud.getChatHud()).setHasUnreadNewMessages(true);
                mc.inGameHud.getChatHud().scroll(1);
            }

            boolean bl2 = j == list.size() - 1;

            ChatHudLine.Visible visible = new ChatHudLine.Visible(line.creationTick(), orderedText, line.indicator(), bl2);

            ((IChatHudLineVisible) (Object) visible).zen$setClientMessage(true);
            ((IChatHudLineVisible) (Object) visible).zen$setClientIdentifier(identifier);

            ((ChatHudAccessor) mc.inGameHud.getChatHud()).getVisibleMessages().addFirst(visible);
            if (TraceWare.MODULE_MANAGER.getModule(BetterChatModule.class).isToggled() && TraceWare.MODULE_MANAGER.getModule(BetterChatModule.class).animation.getValue()) TraceWare.MODULE_MANAGER.getModule(BetterChatModule.class).getAnimationMap().put(visible, System.currentTimeMillis());
        }

        while (((ChatHudAccessor) mc.inGameHud.getChatHud()).getVisibleMessages().size() > 100) {
            ((ChatHudAccessor) mc.inGameHud.getChatHud()).getVisibleMessages().removeLast();
        }
    }

    public static void deleteMessage(String identifier) {
        if (!mc.isOnThread()) {
            mc.execute(() -> deleteMessage(identifier));
            return;
        }

        try {
            ArrayList<ChatHudLine> removedLines = new ArrayList<>();
            for (ChatHudLine message : ((ChatHudAccessor) mc.inGameHud.getChatHud()).getMessages()) {
                if (!((IChatHudLine) (Object) message).zen$isClientMessage() || ((IChatHudLine) (Object) message).zen$getClientIdentifier().isEmpty()) continue;
                if (((IChatHudLine) (Object) message).zen$getClientIdentifier().equals(identifier)) {
                    removedLines.add(message);
                }
            }

            ArrayList<ChatHudLine.Visible> removedVisibleLines = new ArrayList<>();
            for (ChatHudLine.Visible message : ((ChatHudAccessor) mc.inGameHud.getChatHud()).getVisibleMessages()) {
                if (!((IChatHudLineVisible) (Object) message).zen$isClientMessage() || ((IChatHudLineVisible) (Object) message).zen$getClientIdentifier().isEmpty()) continue;
                if (((IChatHudLineVisible) (Object) message).zen$getClientIdentifier().equals(identifier)) {
                    removedVisibleLines.add(message);
                }
            }

            ((ChatHudAccessor) mc.inGameHud.getChatHud()).getMessages().removeAll(removedLines);
            ((ChatHudAccessor) mc.inGameHud.getChatHud()).getVisibleMessages().removeAll(removedVisibleLines);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private String getWatermark() {
        return getWatermark(null);
    }

    private String getWatermark(String text) {
        CommandsComponent commands = TraceWare.MODULE_MANAGER.getModule(ManagerModule.class).getCommandsComponent();
        if (!commands.watermark.getValue()) return "";
        return FormattingUtils.getFormatting(commands.secondaryWatermarkColor.getValue()) + commands.opening.getValue() + FormattingUtils.getFormatting(commands.primaryWatermarkColor.getValue()) + (text == null ? commands.watermarkText.getValue() : text) + FormattingUtils.getFormatting(commands.secondaryWatermarkColor.getValue()) + commands.closing.getValue();
    }
}