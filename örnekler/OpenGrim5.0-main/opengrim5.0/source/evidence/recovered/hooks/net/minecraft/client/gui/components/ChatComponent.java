 
















package net.minecraft.client.gui.components;

import a.Dr;
import a._P;
import a.xi;
import b.b;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.Optionull;
import net.minecraft.client.CommandHistory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.ArrayListDeque;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

public class ChatComponent {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_CHAT_HISTORY = 100;
    private static final int MESSAGE_INDENT = 4;
    private static final int BOTTOM_MARGIN = 40;
    private static final int TOOLTIP_MAX_WIDTH = 210;
    private static final int TIME_BEFORE_MESSAGE_DELETION = 60;
    private static final Component DELETED_CHAT_MESSAGE = Component.translatable((String)"chat.deleted_marker").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC);
    public static final int MESSAGE_BOTTOM_TO_MESSAGE_TOP = 8;
    public static final Identifier QUEUE_EXPAND_ID = Identifier.withDefaultNamespace((String)"internal/expand_chat_queue");
    private static final Style QUEUE_EXPAND_TEXT_STYLE = Style.EMPTY.withClickEvent((ClickEvent)new ClickEvent.Custom(QUEUE_EXPAND_ID, Optional.empty())).withHoverEvent((HoverEvent)new HoverEvent.ShowText((Component)Component.translatable((String)"chat.queue.tooltip")));
    public static final Identifier GO_TO_RESTRICTIONS_SCREEN = Identifier.withDefaultNamespace((String)"internal/go_to_restrictions_screen");
    private static final Component RESTRICTED_CHAT_MESSAGE = Component.translatable((String)"chat_screen.restricted").withStyle(Style.EMPTY.withColor(ChatFormatting.RED).withUnderlined(Boolean.valueOf(true)).withClickEvent((ClickEvent)new ClickEvent.Custom(GO_TO_RESTRICTIONS_SCREEN, Optional.empty())));
    private static final Component RESTRICTED_CHAT_MESSAGE_WITH_HOVER = ComponentUtils.mergeStyles((Component)RESTRICTED_CHAT_MESSAGE, (Style)Style.EMPTY.withHoverEvent((HoverEvent)new HoverEvent.ShowText((Component)Component.translatable((String)"chat_screen.restricted"))));
    private final Minecraft minecraft;
    private final CommandHistory commandHistory;
    private final ArrayListDeque<String> recentChat = new ArrayListDeque(100);
    private final List<GuiMessage> allMessages = Lists.newArrayList();
    private final List<GuiMessage.Line> trimmedMessages = Lists.newArrayList();
    private int chatScrollbarPos;
    private boolean newMessageSinceScroll;
    private Draft latestDraft;
    private ChatScreen preservedScreen;
    private final List<DelayedMessageDeletion> messageDeletionQueue = new ArrayList<DelayedMessageDeletion>();
    private Predicate<GuiMessage> visibleMessageFilter = guiMessage -> true;

    public ChatComponent(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.commandHistory = new CommandHistory(minecraft.gameDirectory.toPath());
        this.recentChat.addAll(this.commandHistory.history());
    }

    public void tick() {
        if (!this.messageDeletionQueue.isEmpty()) {
            this.processMessageDeletionQueue();
        }
    }

    private void addMessage(Component component, MessageSignature messageSignature, GuiMessageSource guiMessageSource, GuiMessageTag guiMessageTag) {
        GuiMessage guiMessage = new GuiMessage(this.minecraft.gui.hud.getGuiTicks(), component, messageSignature, guiMessageSource, guiMessageTag);
        if (this.visibleMessageFilter.test(guiMessage)) {
            this.logChatMessage(guiMessage);
            this.addMessageToDisplayQueue(guiMessage);
            this.addMessageToQueue(guiMessage);
        }
    }

    public void scrollChat(int n) {
        this.chatScrollbarPos += n;
        int n2 = this.trimmedMessages.size();
        if (this.chatScrollbarPos > n2 - this.getLinesPerPage()) {
            this.chatScrollbarPos = n2 - this.getLinesPerPage();
        }
        if (this.chatScrollbarPos <= 0) {
            this.chatScrollbarPos = 0;
            this.newMessageSinceScroll = false;
        }
    }

    private void processMessageDeletionQueue() {
        int n = this.minecraft.gui.hud.getGuiTicks();
        this.messageDeletionQueue.removeIf(delayedMessageDeletion -> {
            if (n >= delayedMessageDeletion.deletableAfter()) {
                return this.deleteMessageOrDelay(delayedMessageDeletion.signature()) == null;
            }
            return false;
        });
    }

    private double getScale() {
        return (Double)this.minecraft.options.chatScale().get();
    }

    public static double defaultUnfocusedPct() {
        int n = 180;
        int n2 = 20;
        return 70.0 / (double)(ChatComponent.getHeight(1.0) - 20);
    }

    public void rescaleChat() {
        this.resetChatScroll();
        this.refreshTrimmedMessages();
    }

    public void addClientSystemMessage(Component component) {
        this.addMessage(component, null, GuiMessageSource.SYSTEM_CLIENT, GuiMessageTag.systemSinglePlayer());
    }

    public void extractRenderState(GuiGraphicsExtractor guiGraphicsExtractor, Font font, int n, int n2, int n3, DisplayMode displayMode, boolean bl) {
        guiGraphicsExtractor.pose().pushMatrix();
        this.extractRenderState((ChatGraphicsAccess)(displayMode.foreground ? new DrawingFocusedGraphicsAccess(guiGraphicsExtractor, font, n2, n3, bl) : new DrawingBackgroundGraphicsAccess(guiGraphicsExtractor)), guiGraphicsExtractor.guiHeight(), n, displayMode);
        guiGraphicsExtractor.pose().popMatrix();
    }

    private void extractRenderState(ChatGraphicsAccess chatGraphicsAccess, int n, int n2, DisplayMode displayMode) {
        Object object;
        int n3;
        boolean bl = displayMode.foreground;
        boolean bl2 = displayMode.showRestrictedPrompt;
        int n5 = this.trimmedMessages.size();
        if (n5 <= 0 && !bl2) {
            return;
        }
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("chat");
        float f = (float)this.getScale();
        int n6 = Mth.ceil((float)((float)this.getWidth() / f));
        int n7 = Mth.floor((float)((float)(n - 40) / f));
        float f3 = ((Double)this.minecraft.options.chatOpacity().get()).floatValue() * 0.9f + 0.1f;
        float f4 = ((Double)this.minecraft.options.textBackgroundOpacity().get()).floatValue();
        Objects.requireNonNull(this.minecraft.font);
        int n8 = 9;
        int n9 = 8;
        double d = (Double)this.minecraft.options.chatLineSpacing().get();
        int n10 = (int)((double)n8 * (d + 1.0));
        int n11 = (int)Math.round(8.0 * (d + 1.0) - 4.0 * d);
        long l = this.minecraft.gui.chatListener().queueSize();
        AlphaCalculator alphaCalculator = bl ? AlphaCalculator.FULLY_VISIBLE : AlphaCalculator.timeBased((int)n2);
        chatGraphicsAccess.updatePose(matrix3x2f -> {
            matrix3x2f.scale(f, f);
            matrix3x2f.translate(4.0f, 0.0f);
        });
        int n12 = this.forEachLine(alphaCalculator, (line, n4, f2) -> {
            int n5 = n7 - n4 * n10;
            int n6 = n5 - n10;
            chatGraphicsAccess.fill(-4, n6, n6 + 4 + 4, n5, ARGB.black((float)(f2 * f4)));
        });
        int n13 = n7 - (n12 + 1) * n10;
        if (l > 0L) {
            chatGraphicsAccess.fill(-2, n7, n6 + 4, n7 + n8, ARGB.black((float)f4));
        }
        if (bl2) {
            chatGraphicsAccess.fill(-2, n13, n6 + 4 + 4, n13 + n10, ARGB.black((float)f4));
        }
        this.forEachLine(alphaCalculator, (LineConsumer)new  );
        if (l > 0L) {
            n3 = n7 + n8;
            object = Component.translatable((String)"chat.queue", (Object[])new Object[]{l}).setStyle(QUEUE_EXPAND_TEXT_STYLE);
            chatGraphicsAccess.handleMessage(n3 - 8, 0.5f * f3, object.getVisualOrderText());
        }
        if (bl2) {
            n3 = this.minecraft.font.width((FormattedText)RESTRICTED_CHAT_MESSAGE);
            object = n3 > n6 ? ComponentRenderUtils.clipText((Component)RESTRICTED_CHAT_MESSAGE_WITH_HOVER, (Font)this.minecraft.font, (int)n6) : RESTRICTED_CHAT_MESSAGE.getVisualOrderText();
            chatGraphicsAccess.handleMessage(n13 + n10 - n11 - 1, f3, object);
        }
        if (n5 > 0 && bl) {
            n3 = n12 * n10;
            int n14 = n5 * n10;
            int n15 = this.chatScrollbarPos * n3 / n5 - n7;
            int n16 = n3 * n3 / n14;
            if (n14 != n3) {
                int n17 = n15 > 0 ? 170 : 96;
                int n18 = this.newMessageSinceScroll ? 0xCC3333 : 0x3333AA;
                int n19 = n6 + 4;
                chatGraphicsAccess.fill(n19, -n15, n19 + 2, -n15 - n16, ARGB.color((int)n17, (int)n18));
                chatGraphicsAccess.fill(n19 + 2, -n15, n19 + 1, -n15 - n16, ARGB.color((int)n17, (int)0xCCCCCC));
            }
        }
        profilerFiller.pop();
    }

    public static int getWidth(double d) {
        int n = 320;
        int n2 = 40;
        return Mth.floor((double)(d * 280.0 + 40.0));
    }

    private int getWidth() {
        return ChatComponent.getWidth((Double)this.minecraft.options.chatWidth().get());
    }

    public static int getHeight(double d) {
        int n = 180;
        int n2 = 20;
        return Mth.floor((double)(d * 160.0 + 20.0));
    }

    private int getHeight() {
        return ChatComponent.getHeight(this.isChatFocused() ? (Double)this.minecraft.options.chatHeightFocused().get() : (Double)this.minecraft.options.chatHeightUnfocused().get());
    }

    private void logChatMessage(GuiMessage guiMessage) {
        b b2 = new b(true);
        xi xi2 = (xi)_P.H(xi.class);
        if (xi2 != null && xi2.L()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        String string = guiMessage.content().getString().replaceAll("\r", "\\\\r").replaceAll("\n", "\\\\n");
        String string2 = (String)Optionull.map((Object)guiMessage.tag(), GuiMessageTag::logTag);
        if (string2 != null) {
            LOGGER.info("[{}] [CHAT] {}", (Object)string2, (Object)string);
        } else {
            LOGGER.info("[CHAT] {}", (Object)string);
        }
    }

    private int forEachLine(AlphaCalculator alphaCalculator, LineConsumer lineConsumer) {
        int n = this.getLinesPerPage();
        int n2 = 0;
        for (int i = Math.min(this.trimmedMessages.size() - this.chatScrollbarPos, n) - 1; i >= 0; --i) {
            int n3 = i + this.chatScrollbarPos;
            GuiMessage.Line line = this.trimmedMessages.get(n3);
            float f = alphaCalculator.calculate(line);
            if (!(f > 1.0E-5f)) continue;
            ++n2;
            lineConsumer.accept(line, i, f);
        }
        return n2;
    }

    private void addMessageToDisplayQueue(GuiMessage guiMessage) {
        int n = Mth.floor((double)((double)this.getWidth() / this.getScale()));
        List list = guiMessage.splitLines(this.minecraft.font, n);
        boolean bl = this.isChatFocused();
        for (int i = 0; i < list.size(); ++i) {
            FormattedCharSequence formattedCharSequence = (FormattedCharSequence)list.get(i);
            if (bl && this.chatScrollbarPos > 0) {
                this.newMessageSinceScroll = true;
                this.scrollChat(1);
            }
            boolean bl2 = i == list.size() - 1;
            this.trimmedMessages.addFirst(new GuiMessage.Line(guiMessage, formattedCharSequence, bl2));
        }
        while (this.trimmedMessages.size() > 100) {
            this.trimmedMessages.removeLast();
        }
    }

    private static GuiMessage createDeletedMarker(GuiMessage guiMessage) {
        return new GuiMessage(guiMessage.addedTime(), DELETED_CHAT_MESSAGE, null, GuiMessageSource.SYSTEM_SERVER, GuiMessageTag.system());
    }

    public void resetChatScroll() {
        this.chatScrollbarPos = 0;
        this.newMessageSinceScroll = false;
    }

    public int getLinesPerPage() {
        return this.getHeight() / this.getLineHeight();
    }

    private void refreshTrimmedMessages() {
        this.trimmedMessages.clear();
        for (GuiMessage guiMessage : Lists.reverse(this.allMessages)) {
            if (!this.visibleMessageFilter.test(guiMessage)) continue;
            this.addMessageToDisplayQueue(guiMessage);
        }
    }

    private void addMessageToQueue(GuiMessage guiMessage) {
        this.allMessages.addFirst(guiMessage);
        while (this.allMessages.size() > 100) {
            this.allMessages.removeLast();
        }
    }

    public boolean isChatFocused() {
        return this.minecraft.gui.screen() instanceof ChatScreen;
    }

    private DelayedMessageDeletion deleteMessageOrDelay(MessageSignature messageSignature) {
        int n = this.minecraft.gui.hud.getGuiTicks();
        ListIterator<GuiMessage> listIterator = this.allMessages.listIterator();
        while (listIterator.hasNext()) {
            GuiMessage guiMessage = listIterator.next();
            if (!messageSignature.equals((Object)guiMessage.signature())) continue;
            int n2 = guiMessage.addedTime() + 60;
            if (n >= n2) {
                listIterator.set(ChatComponent.createDeletedMarker(guiMessage));
                this.refreshTrimmedMessages();
                return null;
            }
            return new DelayedMessageDeletion(messageSignature, n2);
        }
        return null;
    }

    private int getLineHeight() {
        Objects.requireNonNull(this.minecraft.font);
        return (int)(9.0 * ((Double)this.minecraft.options.chatLineSpacing().get() + 1.0));
    }

    public <T extends ChatScreen> T createScreen(ChatMethod chatMethod, ChatScreen.ChatConstructor<T> chatConstructor) {
        if (this.latestDraft != null && chatMethod.isDraftRestorable(this.latestDraft)) {
            return (T)((Object)chatConstructor.create(this.latestDraft.text(), true));
        }
        return (T)((Object)chatConstructor.create(chatMethod.prefix(), false));
    }

    public void clearMessages(boolean bl) {
        this.minecraft.gui.chatListener().flushQueue();
        this.messageDeletionQueue.clear();
        this.trimmedMessages.clear();
        this.allMessages.clear();
        if (bl) {
            this.recentChat.clear();
            this.recentChat.addAll(this.commandHistory.history());
        }
    }

    public void addPlayerMessage(Component component, MessageSignature messageSignature, GuiMessageTag guiMessageTag) {
        b b2 = new b(true);
        Dr.J((Component)component);
        if (b2.a()) {
            return;
        }
        this.addMessage(component, messageSignature, GuiMessageSource.PLAYER, guiMessageTag);
    }

    public void addRecentChat(String string) {
        if (!string.equals(this.recentChat.peekLast())) {
            if (this.recentChat.size() >= 100) {
                this.recentChat.removeFirst();
            }
            this.recentChat.addLast((Object)string);
        }
        if (string.startsWith("/")) {
            this.commandHistory.addCommand(string);
        }
    }

    public ChatScreen restoreChatScreen() {
        ChatScreen chatScreen = this.preservedScreen;
        this.preservedScreen = null;
        return chatScreen;
    }

    public ArrayListDeque<String> getRecentChat() {
        return this.recentChat;
    }

    public void discardDraft() {
        this.latestDraft = null;
    }

    public void addServerSystemMessage(Component component) {
        this.addMessage(component, null, GuiMessageSource.SYSTEM_SERVER, GuiMessageTag.systemSinglePlayer());
    }

    public void captureClickableText(ActiveTextCollector activeTextCollector, int n, int n2, DisplayMode displayMode) {
        this.extractRenderState((ChatGraphicsAccess)new ClickableTextOnlyGraphicsAccess(activeTextCollector), n, n2, displayMode);
    }

    public void setVisibleMessageFilter(Predicate<GuiMessage> predicate) {
        this.visibleMessageFilter = predicate;
        this.refreshTrimmedMessages();
    }

    public void saveAsDraft(String string) {
        boolean bl = string.startsWith("/");
        this.latestDraft = new Draft(string, bl ? ChatMethod.COMMAND : ChatMethod.MESSAGE);
    }

    public State storeState() {
        return new State(List.copyOf(this.allMessages), List.copyOf(this.recentChat), List.copyOf(this.messageDeletionQueue));
    }

    public void openScreen(ChatMethod chatMethod, ChatScreen.ChatConstructor<?> chatConstructor) {
        this.minecraft.gui.setScreen((Screen)this.createScreen(chatMethod, chatConstructor));
    }

    public void restoreState(State state) {
        this.recentChat.clear();
        this.recentChat.addAll((Collection)state.history);
        this.messageDeletionQueue.clear();
        this.messageDeletionQueue.addAll(state.delayedMessageDeletions);
        this.allMessages.clear();
        this.allMessages.addAll(state.messages);
        this.refreshTrimmedMessages();
    }

    public void deleteMessage(MessageSignature messageSignature) {
        DelayedMessageDeletion delayedMessageDeletion = this.deleteMessageOrDelay(messageSignature);
        if (delayedMessageDeletion != null) {
            this.messageDeletionQueue.add(delayedMessageDeletion);
        }
    }

    public void preserveCurrentChatScreen() {
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof ChatScreen) {
            ChatScreen chatScreen;
            this.preservedScreen = chatScreen = (ChatScreen)screen;
        }
    }
}
