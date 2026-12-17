package dev.tealaxdev.china.client.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.BuiltInExceptionProvider;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.SharedSuggestionProvider;

public class AliasedLiteralArgument implements ArgumentType<String> {
   private final String[] aliases;

   public AliasedLiteralArgument(String... aliases) {
      // listSuggestions() and Command.aliasedLiteral() both index the first
      // alias, so an empty set would fail later with a confusing
      // ArrayIndexOutOfBoundsException instead of at the call site.
      if (aliases == null || aliases.length == 0) {
         throw new IllegalArgumentException("An aliased literal needs at least one alias");
      }
      this.aliases = aliases;
   }

   @Override
   public String parse(StringReader reader) throws CommandSyntaxException {
      String input = reader.readString();
      for (String alias : this.aliases) {
         if (alias.equalsIgnoreCase(input)) {
            return alias;
         }
      }

      BuiltInExceptionProvider exceptionProvider = CommandSyntaxException.BUILT_IN_EXCEPTIONS;
      DynamicCommandExceptionType incorrectLiteral = exceptionProvider.literalIncorrect();
      String[] aliasSnapshot = this.aliases;
      String expectedAliases = Arrays.toString(aliasSnapshot);
      throw incorrectLiteral.createWithContext(reader, expectedAliases);
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
      // Suggest every alias that matches the typed prefix, not just the
      // primary one: with ("restore", "backup") typing "ba" offered nothing.
      String uppercaseRemaining = builder.getRemaining().toUpperCase(Locale.ROOT);
      for (String alias : this.aliases) {
         if (SharedSuggestionProvider.matchesSubStr(uppercaseRemaining, alias.toUpperCase(Locale.ROOT))) {
            builder.suggest(alias);
         }
      }
      return builder.buildFuture();
   }
}
