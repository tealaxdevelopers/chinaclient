 
















package net.minecraft.client.gui.screens;

import a.C0B;
import a.G6;
import a.J9;
import a.JK;
import a.JR;
import a.Jz;
import a.Li;
import a.aW;
import a.fS;
import b.b;
import java.lang.runtime.SwitchBootstraps;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.multiplayer.RestrictionsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.chat.ChatAbilities;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import org.apache.commons.lang3.StringUtils;

public class ChatScreen
extends Screen {
    public static final double MOUSE_SCROLL_SPEED = 7.0;
    private static final Component USAGE_TEXT = Component.translatable((String)"chat_screen.usage");
    private static final Component RESTRICTED_NARRATION_TEXT = Component.translatable((String)"chat_screen.restricted.narration");
    public static final int USAGE_BACKGROUND_COLOR = -805306368;
    private final boolean closeOnSubmit;
    private String historyBuffer = "";
    private int historyPos = -1;
    protected EditBox input;
    protected String initial;
    protected boolean isDraft;
    private ChatComponent.DisplayMode displayMode = ChatComponent.DisplayMode.FOREGROUND;
    protected ExitReason exitReason = ExitReason.INTERRUPTED;
    private CommandSuggestions commandSuggestions;

    public ChatScreen(String string, boolean bl) {
        this(string, bl, true);
    }

    public ChatScreen(String string, boolean bl, boolean bl2) {
        super((Component)Component.translatable((String)"chat_screen.title"));
        this.closeOnSubmit = bl2;
        this.initial = string;
        this.isDraft = bl;
    }

    protected void init() {
        this.historyPos = this.minecraft.gui.hud.getChat().getRecentChat().size();
        this.input = new  ;
        this.input.setMaxLength(256);
        this.input.setBordered(false);
        this.input.setValue(this.initial);
        this.input.setResponder(this::onEdited);
        this.input.addFormatter(this::formatChat);
        this.input.setCanLoseFocus(false);
        this.addRenderableWidget((GuiEventListener)this.input);
        this.commandSuggestions = new CommandSuggestions(this.minecraft, this, this.input, this.font, false, false, 1, 10, true, -805306368);
        this.commandSuggestions.setAllowHiding(false);
        this.commandSuggestions.setAllowSuggestions(false);
        ChatAbilities chatAbilities = this.minecraft.player.chatAbilities();
        this.displayMode = chatAbilities.hasAnyRestrictions() ? ChatComponent.DisplayMode.FOREGROUND_RESTRICTED : ChatComponent.DisplayMode.FOREGROUND;
        this.commandSuggestions.setRestrictions(chatAbilities.canSendMessages(), chatAbilities.canSendCommands());
        this.commandSuggestions.updateCommandInfo();
    }

    public void removed() {
        b b2 = new b(false);
        J9 j9 = new J9();
        j9.R();
        this.minecraft.gui.hud.getChat().resetChatScroll();
        this.initial = this.input.getValue();
        if (this.shouldDiscardDraft() || StringUtils.isBlank((CharSequence)this.initial)) {
            this.minecraft.gui.hud.getChat().discardDraft();
        } else if (!this.isDraft) {
            this.minecraft.gui.hud.getChat().saveAsDraft(this.initial);
        }
    }

    public void resize(int n, int n2) {
        this.initial = this.input.getValue();
        this.init(n, n2);
    }

    public void onClose() {
        this.exitReason = ExitReason.INTENTIONAL;
        super.onClose();
    }

    private FormattedCharSequence formatChat(String string, int n) {
        if (this.isDraft) {
            return FormattedCharSequence.forward((String)string, (Style)Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(Boolean.valueOf(true)));
        }
        return null;
    }

    private void onEdited(String string) {
        this.commandSuggestions.setAllowSuggestions(true);
        this.commandSuggestions.updateCommandInfo();
        this.isDraft = false;
    }

    protected boolean shouldDiscardDraft() {
        return this.exitReason != ExitReason.INTERRUPTED && (this.exitReason != ExitReason.INTENTIONAL || (Boolean)this.minecraft.options.saveChatDrafts().get() == false);
    }

    public void handleChatInput(String string, boolean bl) {
        if ((string = this.normalizeChatMessage(string)).isEmpty()) {
            return;
        }
        if (bl) {
            this.minecraft.gui.hud.getChat().addRecentChat(string);
        }
        if (string.startsWith("/")) {
            this.minecraft.player.connection.sendCommand(string.substring(1));
        } else {
            this.minecraft.player.connection.sendChat(string);
        }
    }

    public void moveInHistory(int n) {
        int n2 = this.historyPos + n;
        int n3 = this.minecraft.gui.hud.getChat().getRecentChat().size();
        if ((n2 = Mth.clamp((int)n2, (int)0, (int)n3)) == this.historyPos) {
            return;
        }
        if (n2 == n3) {
            this.historyPos = n3;
            this.input.setValue(this.historyBuffer);
            return;
        }
        if (this.historyPos == n3) {
            this.historyBuffer = this.input.getValue();
        }
        this.input.setValue((String)this.minecraft.gui.hud.getChat().getRecentChat().get(n2));
        this.commandSuggestions.setAllowSuggestions(false);
        this.historyPos = n2;
    }

    private boolean insertionClickMode() {
        return this.minecraft.hasShiftDown();
    }

    public String normalizeChatMessage(String string) {
        return StringUtil.trimChatMessage((String)StringUtils.normalizeSpace((String)string.trim()));
    }

    private boolean handleComponentClicked(Style style, boolean bl) {
        ClickEvent clickEvent = style.getClickEvent();
        if (bl) {
            if (style.getInsertion() != null) {
                this.insertText(style.getInsertion(), false);
            }
        } else if (clickEvent != null) {
            ClickEvent clickEvent2 = clickEvent;
            Objects.requireNonNull(clickEvent2);
            ClickEvent clickEvent3 = clickEvent2;
            int n = 0;
            block4: while (true) {
                switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{ClickEvent.Custom.class, ClickEvent.Custom.class}, (ClickEvent)clickEvent3, n)) {
                    case 0: {
                        ClickEvent.Custom custom = (ClickEvent.Custom)clickEvent3;
                        if (!custom.id().equals((Object)ChatComponent.QUEUE_EXPAND_ID)) {
                            n = 1;
                            continue block4;
                        }
                        ClickEvent.Custom custom2 = this.minecraft.gui.chatListener();
                        if (custom2.queueSize() == 0L) break block4;
                        custom2.acceptNextDelayedMessage();
                        break block4;
                    }
                    case 1: {
                        ClickEvent.Custom custom2 = (ClickEvent.Custom)clickEvent3;
                        if (!custom2.id().equals((Object)ChatComponent.GO_TO_RESTRICTIONS_SCREEN)) {
                            n = 2;
                            continue block4;
                        }
                        this.minecraft.gui.setScreen((Screen)new RestrictionsScreen((Screen)this, this.minecraft.player.chatAbilities()));
                        break block4;
                    }
                    default: {
                        ChatScreen.defaultHandleGameClickEvent((ClickEvent)clickEvent, (Minecraft)this.minecraft, (Screen)this);
                        break block4;
                    }
                }
                break;
            }
            return true;
        }
        return false;
    }

    protected void setInitialFocus() {
        this.setInitialFocus((GuiEventListener)this.input);
    }

    public void extractBackground(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f) {
    }

    public void extractRenderState(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f) {
        guiGraphicsExtractor.fill(2, this.height - 14, this.width - 2, this.height - 2, this.minecraft.options.getBackgroundColor(Integer.MIN_VALUE));
        this.minecraft.gui.hud.getChat().extractRenderState(guiGraphicsExtractor, this.font, this.minecraft.gui.hud.getGuiTicks(), n, n2, this.displayMode, this.insertionClickMode());
        super.extractRenderState(guiGraphicsExtractor, n, n2, f);
        this.commandSuggestions.extractRenderState(guiGraphicsExtractor, n, n2);
    }

    public boolean isAllowedInPortal() {
        return true;
    }

    public boolean isPauseScreen() {
        return false;
    }

    protected void updateNarrationState(NarrationElementOutput narrationElementOutput) {
        narrationElementOutput.add(NarratedElementType.TITLE, this.getTitle());
        if (this.displayMode.showRestrictedPrompt) {
            narrationElementOutput.add(NarratedElementType.USAGE, (Component)CommonComponents.joinForNarration((Component[])new Component[]{USAGE_TEXT, RESTRICTED_NARRATION_TEXT}));
        } else {
            narrationElementOutput.add(NarratedElementType.USAGE, USAGE_TEXT);
        }
        String string = this.input.getValue();
        if (!string.isEmpty()) {
            narrationElementOutput.nest().add(NarratedElementType.TITLE, (Component)Component.translatable((String)"chat_screen.message", (Object[])new Object[]{string}));
        }
    }

    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean bl) {
        b b2 = new b(true);
        C0B c0B = G6.f((double)1.0);
        JR jR = new JR((double)c0B.nk(), (double)c0B.nL(), aW.s((int)mouseButtonEvent.button()));
        jR.R();
        if (jR.w()) {
            b2.d((Object)true);
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        if (this.commandSuggestions.mouseClicked(mouseButtonEvent)) {
            return true;
        }
        if (mouseButtonEvent.button() == 0) {
            int n = this.minecraft.getWindow().getGuiScaledHeight();
            ActiveTextCollector.ClickableStyleFinder clickableStyleFinder = new ActiveTextCollector.ClickableStyleFinder(this.getFont(), (int)mouseButtonEvent.x(), (int)mouseButtonEvent.y()).includeInsertions(this.insertionClickMode());
            this.minecraft.gui.hud.getChat().captureClickableText((ActiveTextCollector)clickableStyleFinder, n, this.minecraft.gui.hud.getGuiTicks(), this.displayMode);
            Style style = clickableStyleFinder.result();
            if (style != null && this.handleComponentClicked(style, this.insertionClickMode())) {
                this.initial = this.input.getValue();
                return true;
            }
        }
        return super.mouseClicked(mouseButtonEvent, bl);
    }

    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        b b2 = new b(true);
        C0B c0B = G6.f((double)1.0);
        Jz jz = new Jz((double)c0B.nk(), (double)c0B.nL(), d4);
        jz.R();
        if (jz.w()) {
            b2.d((Object)true);
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        if (this.commandSuggestions.mouseScrolled(d4 = Mth.clamp((double)d4, (double)-1.0, (double)1.0))) {
            return true;
        }
        if (!this.minecraft.hasShiftDown()) {
            d4 *= 7.0;
        }
        this.minecraft.gui.hud.getChat().scrollChat((int)d4);
        return true;
    }

    public void insertText(String string, boolean bl) {
        if (bl) {
            this.input.setValue(string);
        } else {
            this.input.insertText(string);
        }
    }

    public boolean keyPressed(KeyEvent keyEvent) {
        b b2 = new b(true);
        JK jK = new JK(fS.O((int)keyEvent.key()), keyEvent.scancode(), keyEvent.modifiers());
        jK.R();
        if (jK.w()) {
            b2.d((Object)true);
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        if (this.commandSuggestions.keyPressed(keyEvent)) {
            return true;
        }
        if (this.isDraft && keyEvent.key() == 259) {
            this.input.setValue("");
            this.isDraft = false;
            return true;
        }
        if (super.keyPressed(keyEvent)) {
            return true;
        }
        if (keyEvent.isConfirmation()) {
            if (!this.commandSuggestions.hasAllowedInput()) {
                return true;
            }
            this.handleChatInput(this.input.getValue(), true);
            if (this.closeOnSubmit) {
                this.exitReason = ExitReason.DONE;
                Screen screen = null;
                Gui gui = this.minecraft.gui;
                Li.f(gui, screen, this);
            } else {
                this.input.setValue("");
                this.minecraft.gui.hud.getChat().resetChatScroll();
            }
            return true;
        }
        switch (keyEvent.key()) {
            case 265: {
                this.moveInHistory(-1);
                break;
            }
            case 264: {
                this.moveInHistory(1);
                break;
            }
            case 266: {
                this.minecraft.gui.hud.getChat().scrollChat(this.minecraft.gui.hud.getChat().getLinesPerPage() - 1);
                break;
            }
            case 267: {
                this.minecraft.gui.hud.getChat().scrollChat(-this.minecraft.gui.hud.getChat().getLinesPerPage() + 1);
                break;
            }
            default: {
                return false;
            }
        }
        return true;
    }
}