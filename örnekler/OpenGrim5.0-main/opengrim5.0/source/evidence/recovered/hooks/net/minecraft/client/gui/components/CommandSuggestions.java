 
















package net.minecraft.client.gui.components;

import a.Li;
import b.b;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.context.SuggestionContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.commands.ArgumentVisitor;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

public class CommandSuggestions {
    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("(\\s+)");
    private static final Style UNPARSED_STYLE = Style.EMPTY.withColor(ChatFormatting.RED);
    private static final Style LITERAL_STYLE = Style.EMPTY.withColor(ChatFormatting.GRAY);
    public static final Style USAGE_FORMAT = Style.EMPTY.withColor(ChatFormatting.GRAY);
    private static final List<Style> ARGUMENT_STYLES = (List)Stream.of(ChatFormatting.AQUA, ChatFormatting.YELLOW, ChatFormatting.GREEN, ChatFormatting.LIGHT_PURPLE, ChatFormatting.GOLD).map(arg_0 -> ((Style)Style.EMPTY).withColor(arg_0)).collect(ImmutableList.toImmutableList());
    public static final int LINE_HEIGHT = 12;
    public static final int USAGE_OFFSET_FROM_BOTTOM = 27;
    private static final Component COMMANDS_NOT_ALLOWED_TEXT = Component.translatable((String)"chat_screen.commands_not_allowed").withStyle(ChatFormatting.RED);
    private static final Component MESSAGES_NOT_ALLOWED_TEXT = Component.translatable((String)"chat_screen.messages_not_allowed").withStyle(ChatFormatting.RED);
    private final Minecraft minecraft;
    private final Screen screen;
    private final EditBox input;
    private final Font font;
    private final boolean commandsOnly;
    private final boolean onlyShowIfCursorPastError;
    private final int lineStartOffset;
    private final int suggestionLineLimit;
    private final boolean anchorToBottom;
    private final int fillColor;
    private final List<FormattedCharSequence> commandUsage = Lists.newArrayList();
    private int commandUsagePosition;
    private int commandUsageWidth;
    private ParseResults<ClientSuggestionProvider> currentParse;
    public CompletableFuture<Suggestions> pendingSuggestions;
    public SuggestionsList suggestions;
    private boolean currentParseIsCommand;
    private boolean currentParseIsMessage;
    private boolean allowSuggestions;
    private boolean keepSuggestions;
    private boolean allowHiding = true;
    private boolean messagesAllowed = true;
    private boolean commandsAllowed = true;

    public CommandSuggestions(Minecraft minecraft, Screen screen, EditBox editBox, Font font, boolean bl, boolean bl2, int n, int n2, boolean bl3, int n3) {
        this.minecraft = minecraft;
        this.screen = screen;
        this.input = editBox;
        this.font = font;
        this.commandsOnly = bl;
        this.onlyShowIfCursorPastError = bl2;
        this.lineStartOffset = n;
        this.suggestionLineLimit = n2;
        this.anchorToBottom = bl3;
        this.fillColor = n3;
        editBox.addFormatter(this::formatChat);
    }

    private FormattedCharSequence formatChat(String string, int n) {
        if (this.currentParse != null) {
            return CommandSuggestions.formatText(this.currentParse, string, n);
        }
        return null;
    }

    public void updateCommandInfo() {
        boolean bl;
        String string = this.input.getValue();
        if (this.currentParse != null && !this.currentParse.getReader().getString().equals(string)) {
            this.currentParse = null;
            this.currentParseIsCommand = false;
            this.currentParseIsMessage = false;
        }
        if (!this.keepSuggestions) {
            this.input.setSuggestion(null);
            this.suggestions = null;
        }
        this.commandUsage.clear();
        StringReader stringReader = new StringReader(string);
        boolean bl2 = bl = stringReader.canRead() && stringReader.peek() == '/';
        if (bl) {
            stringReader.skip();
        }
        boolean bl3 = this.commandsOnly || bl;
        int n = this.input.getCursorPosition();
        if (bl3) {
            int n2;
            CommandDispatcher<ClientSuggestionProvider> commandDispatcher = this.minecraft.player.connection.getCommands();
            if (this.currentParse == null) {
                this.currentParse = commandDispatcher.parse(stringReader, (Object)this.minecraft.player.connection.getSuggestionsProvider());
                this.currentParseIsCommand = true;
                this.currentParseIsMessage = CommandSuggestions.hasMessageArguments(this.currentParse);
            }
            int n3 = n2 = this.onlyShowIfCursorPastError ? stringReader.getCursor() : 1;
            if (!(n < n2 || this.suggestions != null && this.keepSuggestions)) {
                Object local13_10 = null;
                int n4 = n;
                ParseResults<ClientSuggestionProvider> parseResults = this.currentParse;
                CommandDispatcher<ClientSuggestionProvider> commandDispatcher2 = commandDispatcher;
                Object[] objectArray = new Object[]{commandDispatcher2, parseResults, n4};
                this.pendingSuggestions = Li.v(((CommandDispatcher)objectArray[0]).getCompletionSuggestions((ParseResults)objectArray[1], ((Integer)objectArray[2]).intValue()));
                this.pendingSuggestions.thenAccept(suggestions -> {
                    if (!this.pendingSuggestions.isDone()) {
                        return;
                    }
                    this.updateUsageInfo(this.currentParse, (Suggestions)suggestions);
                });
            }
        } else if (!string.isBlank()) {
            this.currentParseIsMessage = true;
            String string2 = string.substring(0, n);
            int n5 = CommandSuggestions.getLastWordIndex(string2);
            Collection collection = this.minecraft.player.connection.getSuggestionsProvider().getCustomTabSuggestions();
            this.pendingSuggestions = SharedSuggestionProvider.suggest((Iterable)collection, (SuggestionsBuilder)new SuggestionsBuilder(string2, n5));
            if (this.currentParseIsMessage && !this.messagesAllowed) {
                this.commandUsage.add(MESSAGES_NOT_ALLOWED_TEXT.getVisualOrderText());
            }
            this.recomputeUsageBoxWidth();
            this.commandUsagePosition = 0;
        } else {
            this.pendingSuggestions = null;
        }
        b b2 = new b(false);
        Li.Q(this, this.input);
        if (b2.a()) {
            return;
        }
    }

    public boolean hasAllowedInput() {
        if (this.currentParseIsMessage && !this.messagesAllowed) {
            return false;
        }
        return !this.currentParseIsCommand || this.commandsAllowed;
    }

    private static FormattedCharSequence getExceptionMessage(CommandSyntaxException commandSyntaxException) {
        Component component = ComponentUtils.fromMessage((Message)commandSyntaxException.getRawMessage());
        String string = commandSyntaxException.getContext();
        if (string == null) {
            return component.getVisualOrderText();
        }
        return Component.translatable((String)"command.context.parse_error", (Object[])new Object[]{component, commandSyntaxException.getCursor(), string}).getVisualOrderText();
    }

    public boolean isVisible() {
        return this.suggestions != null;
    }

    public Component getNarrationMessage() {
        if (this.suggestions != null) {
            return CommonComponents.NEW_LINE.copy().append(this.suggestions.getNarrationMessage());
        }
        return CommonComponents.EMPTY;
    }

    public void extractRenderState(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2) {
        if (!this.extractSuggestions(guiGraphicsExtractor, n, n2)) {
            this.extractUsage(guiGraphicsExtractor);
        }
    }

    public Component getUsageNarration() {
        if (this.suggestions != null && this.suggestions.tabCycles) {
            if (this.allowHiding) {
                return Component.translatable((String)"narration.suggestion.usage.cycle.hidable");
            }
            return Component.translatable((String)"narration.suggestion.usage.cycle.fixed");
        }
        if (this.allowHiding) {
            return Component.translatable((String)"narration.suggestion.usage.fill.hidable");
        }
        return Component.translatable((String)"narration.suggestion.usage.fill.fixed");
    }

    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent) {
        return this.suggestions != null && this.suggestions.mouseClicked((int)mouseButtonEvent.x(), (int)mouseButtonEvent.y());
    }

    public boolean mouseScrolled(double d) {
        return this.suggestions != null && this.suggestions.mouseScrolled(Mth.clamp((double)d, (double)-1.0, (double)1.0));
    }

    public boolean keyPressed(KeyEvent keyEvent) {
        boolean bl;
        boolean bl2 = bl = this.suggestions != null;
        if (bl && this.suggestions.keyPressed(keyEvent)) {
            return true;
        }
        if (this.screen.getFocused() == this.input && keyEvent.isCycleFocus() && (!this.allowHiding || bl)) {
            this.showSuggestions(true);
            return true;
        }
        return false;
    }

    public void hide() {
        this.suggestions = null;
    }

    private static FormattedCharSequence formatText(ParseResults<ClientSuggestionProvider> parseResults, String string, int n) {
        int n2;
        ArrayList arrayList = Lists.newArrayList();
        int n3 = 0;
        int n4 = -1;
        CommandContextBuilder commandContextBuilder = parseResults.getContext().getLastChild();
        for (ParsedArgument parsedArgument : commandContextBuilder.getArguments().values()) {
            int n5;
            if (++n4 >= ARGUMENT_STYLES.size()) {
                n4 = 0;
            }
            if ((n5 = Math.max(parsedArgument.getRange().getStart() - n, 0)) >= string.length()) break;
            int n6 = Math.min(parsedArgument.getRange().getEnd() - n, string.length());
            if (n6 <= 0) continue;
            arrayList.add(FormattedCharSequence.forward((String)string.substring(n3, n5), (Style)LITERAL_STYLE));
            arrayList.add(FormattedCharSequence.forward((String)string.substring(n5, n6), (Style)ARGUMENT_STYLES.get(n4)));
            n3 = n6;
        }
        if (parseResults.getReader().canRead() && (n2 = Math.max(parseResults.getReader().getCursor() - n, 0)) < string.length()) {
            int n7 = Math.min(n2 + parseResults.getReader().getRemainingLength(), string.length());
            arrayList.add(FormattedCharSequence.forward((String)string.substring(n3, n2), (Style)LITERAL_STYLE));
            arrayList.add(FormattedCharSequence.forward((String)string.substring(n2, n7), (Style)UNPARSED_STYLE));
            n3 = n7;
        }
        arrayList.add(FormattedCharSequence.forward((String)string.substring(n3), (Style)LITERAL_STYLE));
        return FormattedCharSequence.composite((List)arrayList);
    }

    public void setAllowSuggestions(boolean bl) {
        this.allowSuggestions = bl;
        if (!bl) {
            this.suggestions = null;
        }
    }

    public void setRestrictions(boolean bl, boolean bl2) {
        this.messagesAllowed = bl;
        this.commandsAllowed = bl2;
    }

    public void setAllowHiding(boolean bl) {
        this.allowHiding = bl;
    }

    private static boolean hasMessageArguments(ParseResults<ClientSuggestionProvider> parseResults) {
        Visitor visitor = new Visitor();
        ArgumentVisitor.visitArguments(parseResults, (ArgumentVisitor.Output)visitor, (boolean)false);
        return visitor.foundMessageArgument;
    }

    private List<FormattedCharSequence> fillNodeUsage(SuggestionContext<ClientSuggestionProvider> suggestionContext, Style style) {
        Map map = this.minecraft.player.connection.getCommands().getSmartUsage(suggestionContext.parent, (Object)this.minecraft.player.connection.getSuggestionsProvider());
        ArrayList<FormattedCharSequence> arrayList = new ArrayList<FormattedCharSequence>();
        for (Map.Entry entry : map.entrySet()) {
            if (entry.getKey() instanceof LiteralCommandNode) continue;
            arrayList.add(FormattedCharSequence.forward((String)((String)entry.getValue()), (Style)style));
        }
        return arrayList;
    }

    private List<Suggestion> sortSuggestions(Suggestions suggestions) {
        String string = this.input.getValue().substring(0, this.input.getCursorPosition());
        int n = CommandSuggestions.getLastWordIndex(string);
        String string2 = string.substring(n).toLowerCase(Locale.ROOT);
        ArrayList arrayList = Lists.newArrayList();
        ArrayList arrayList2 = Lists.newArrayList();
        for (Suggestion suggestion : suggestions.getList()) {
            if (suggestion.getText().startsWith(string2) || suggestion.getText().startsWith("minecraft:" + string2)) {
                arrayList.add(suggestion);
                continue;
            }
            arrayList2.add(suggestion);
        }
        arrayList.addAll(arrayList2);
        return arrayList;
    }

    private static int getLastWordIndex(String string) {
        if (Strings.isNullOrEmpty((String)string)) {
            return 0;
        }
        int n = 0;
        Matcher matcher = WHITESPACE_PATTERN.matcher(string);
        while (matcher.find()) {
            n = matcher.end();
        }
        return n;
    }

    private void recomputeUsageBoxWidth() {
        int n = 0;
        for (FormattedCharSequence formattedCharSequence : this.commandUsage) {
            n = Math.max(n, this.font.width(formattedCharSequence));
        }
        this.commandUsageWidth = n;
    }

    public boolean extractSuggestions(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2) {
        if (this.suggestions != null) {
            this.suggestions.extractRenderState(guiGraphicsExtractor, n, n2);
            return true;
        }
        return false;
    }

    private void updateUsageInfo(ParseResults<ClientSuggestionProvider> parseResults, Suggestions suggestions) {
        boolean bl = false;
        if (this.input.getCursorPosition() == this.input.getValue().length()) {
            if (suggestions.isEmpty() && !parseResults.getExceptions().isEmpty()) {
                int n = 0;
                for (Map.Entry entry : parseResults.getExceptions().entrySet()) {
                    CommandSyntaxException commandSyntaxException = (CommandSyntaxException)entry.getValue();
                    if (commandSyntaxException.getType() == CommandSyntaxException.BUILT_IN_EXCEPTIONS.literalIncorrect()) {
                        ++n;
                        continue;
                    }
                    this.commandUsage.add(CommandSuggestions.getExceptionMessage(commandSyntaxException));
                }
                if (n > 0) {
                    this.commandUsage.add(CommandSuggestions.getExceptionMessage(CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().createWithContext(parseResults.getReader())));
                }
            } else if (parseResults.getReader().canRead()) {
                bl = true;
            }
        }
        SuggestionContext suggestionContext = parseResults.getContext().findSuggestionContext(this.input.getCursorPosition());
        if (this.commandUsage.isEmpty()) {
            List<FormattedCharSequence> list = this.fillNodeUsage((SuggestionContext<ClientSuggestionProvider>)suggestionContext, USAGE_FORMAT);
            if (list.isEmpty() && bl) {
                this.commandUsage.add(CommandSuggestions.getExceptionMessage(Commands.getParseException(parseResults)));
            }
            this.commandUsage.addAll((Collection<FormattedCharSequence>)list);
        }
        if (this.currentParseIsCommand && !this.commandsAllowed) {
            this.commandUsage.add(COMMANDS_NOT_ALLOWED_TEXT.getVisualOrderText());
        }
        if (this.currentParseIsMessage && !this.messagesAllowed) {
            this.commandUsage.add(MESSAGES_NOT_ALLOWED_TEXT.getVisualOrderText());
        }
        this.recomputeUsageBoxWidth();
        this.commandUsagePosition = !this.commandUsage.isEmpty() ? Mth.clamp((int)this.input.getScreenX(suggestionContext.startPos), (int)0, (int)(this.input.getScreenX(0) + this.input.getInnerWidth() - this.commandUsageWidth)) : 0;
        this.suggestions = null;
        if (this.allowSuggestions && ((Boolean)this.minecraft.options.autoSuggestions().get()).booleanValue()) {
            this.showSuggestions(false);
        }
    }

    public void extractUsage(GuiGraphicsExtractor guiGraphicsExtractor) {
        int n = 0;
        for (FormattedCharSequence formattedCharSequence : this.commandUsage) {
            int n2 = this.anchorToBottom ? this.screen.height - 27 - 12 * n : 72 + 12 * n;
            guiGraphicsExtractor.fill(this.commandUsagePosition - 1, n2, this.commandUsagePosition + this.commandUsageWidth + 1, n2 + 12, this.fillColor);
            guiGraphicsExtractor.text(this.font, formattedCharSequence, this.commandUsagePosition, n2 + 2, -1);
            ++n;
        }
    }

    public void showSuggestions(boolean bl) {
        Suggestions suggestions;
        if (this.pendingSuggestions != null && this.pendingSuggestions.isDone() && !(suggestions = this.pendingSuggestions.join()).isEmpty()) {
            int n = 0;
            for (Suggestion suggestion : suggestions.getList()) {
                n = Math.max(n, this.font.width(suggestion.getText()));
            }
            int n2 = Mth.clamp((int)this.input.getScreenX(suggestions.getRange().getStart()), (int)0, (int)(this.input.getScreenX(0) + this.input.getInnerWidth() - n));
            int n3 = this.anchorToBottom ? this.screen.height - 12 : 72;
            this.suggestions = new SuggestionsList(this, n2, n3, n, this.sortSuggestions(suggestions), bl);
        }
    }

    private static String calculateSuggestionSuffix(String string, String string2) {
        if (string2.startsWith(string)) {
            return string2.substring(string.length());
        }
        return null;
    }
}