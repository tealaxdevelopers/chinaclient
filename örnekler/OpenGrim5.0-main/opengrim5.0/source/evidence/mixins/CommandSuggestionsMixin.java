 

















package grim.mixins;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import grim.mixin.Mixin;
import java.util.Collection;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.commands.SharedSuggestionProvider;

@Mixin(target = "net.minecraft.client.gui.components.CommandSuggestions")
public abstract class CommandSuggestionsMixin {
    
    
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
                this.pendingSuggestions = HookBridge.v(((CommandDispatcher)objectArray[0]).getCompletionSuggestions((ParseResults)objectArray[1], ((Integer)objectArray[2]).intValue()));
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
        CancellableEvent event = new CancellableEvent(false);
        HookBridge.Q(this, this.input);
        if (event.isCancelled()) {
            return;
        }
    }

}
