package dev.tealaxdev.china.client.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.lang.reflect.Array;
import java.util.concurrent.CompletableFuture;

public class ArrayArgumentType implements ArgumentType<Object[]> {
   private final ArgumentType<?> elementArgument;
   private final Class<?> elementType;

   public ArrayArgumentType(ReifiedArgumentType elementArgument) {
      this.elementArgument = elementArgument;
      this.elementType = elementArgument.getReifiedType();
   }

   public ArrayArgumentType(ArgumentType<?> elementArgument, Class<?> elementType) {
      this.elementArgument = elementArgument;
      this.elementType = elementType;
   }

   @Override
   public Object[] parse(StringReader reader) throws CommandSyntaxException {
      java.util.List<Object> parsed = new java.util.ArrayList<>();
      while (reader.canRead()) {
         reader.skipWhitespace();
         if (!reader.canRead()) {
            break;
         }
         int elementStart = reader.getCursor();
         Object element = this.elementArgument.parse(reader);
         if (reader.getCursor() == elementStart) {
            // The element argument consumed nothing: stop instead of looping
            // forever or inventing an empty token.
            break;
         }
         parsed.add(element);
      }
      Class<?> componentType = this.elementType;
      Object[] parsedElements = (Object[])Array.newInstance(componentType, parsed.size());
      return parsed.toArray(parsedElements);
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
      // Keep the trailing empty token: with split(" ") a remaining input of
      // "Steve " yields ["Steve"], so the suggestions would target the name
      // before the space instead of starting a fresh element.
      String[] elements = builder.getRemaining().split(" ", -1);
      int suggestionStart = builder.getStart();
      String remainingInput = builder.getRemaining();
      int remainingEnd = suggestionStart + remainingInput.length();
      String lastElement = elements[elements.length - 1];
      int lastElementStart = remainingEnd - lastElement.length();
      ArgumentType<?> argument = this.elementArgument;
      SuggestionsBuilder lastElementSuggestions = new SuggestionsBuilder(builder.getInput(), lastElementStart);
      return argument.listSuggestions(context, lastElementSuggestions);
   }
}
