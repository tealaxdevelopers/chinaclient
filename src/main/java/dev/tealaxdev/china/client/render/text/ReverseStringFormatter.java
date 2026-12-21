package dev.tealaxdev.china.client.render.text;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ReverseStringFormatter {
   private static final char ARGUMENT_PLACEHOLDER = '\u0001';
   private final List<String> arguments = new ArrayList<>();

   private void prependString(String value) {
      this.arguments.add(0, value);
   }

   public ReverseStringFormatter prepend(boolean value) {
      this.prependString(String.valueOf(value));
      return this;
   }

   public ReverseStringFormatter prepend(float value) {
      this.prependString(String.valueOf(value));
      return this;
   }

   public ReverseStringFormatter prepend(char value) {
      this.prependString(String.valueOf(value));
      return this;
   }

   public ReverseStringFormatter prepend(short value) {
      this.prependString(String.valueOf(value));
      return this;
   }

   public ReverseStringFormatter prepend(int value) {
      this.prependString(String.valueOf(value));
      return this;
   }

   public ReverseStringFormatter prepend(long value) {
      this.prependString(String.valueOf(value));
      return this;
   }

   public ReverseStringFormatter prepend(Object value) {
      this.prependString(String.valueOf(value));
      return this;
   }

   public String format(String template) {
      // Single pass over the original template. Replacing into the
      // intermediate string re-substituted a placeholder that an argument
      // itself contained with a later argument (e.g. a preset name with \u0001).
      StringBuilder result = new StringBuilder(template.length() + 16);
      int argumentIndex = 0;
      for (int index = 0; index < template.length(); index++) {
         char character = template.charAt(index);
         if (character == ARGUMENT_PLACEHOLDER && argumentIndex < this.arguments.size()) {
            result.append(Objects.requireNonNull(this.arguments.get(argumentIndex)));
            argumentIndex++;
         } else {
            result.append(character);
         }
      }
      return result.toString();
   }
}
