package dev.tealaxdev.china.client.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import com.mojang.brigadier.StringReader;

public final class CommandStringReader {

   private CommandStringReader() {
   }

   /**
    * Reads one token, merging quoted and unquoted segments like Brigadier's
    * {@link StringReader#readString()} and the reference client's tokenizer:
    * quote characters are stripped, whitespace inside quotes is preserved and
    * a backslash escapes the next character inside quotes.
    */
   public static String readString(StringReader reader) throws CommandSyntaxException {
      StringBuilder result = new StringBuilder();
      boolean quoted = false;
      char quoteCharacter = 0;

      while (reader.canRead()) {
         char currentCharacter = reader.peek();
         if (quoted) {
            if (currentCharacter == '\\') {
               reader.skip();
               if (!reader.canRead()) {
                  throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerInvalidEscape()
                     .createWithContext(reader, String.valueOf(currentCharacter));
               }
               result.append(reader.read());
            } else if (currentCharacter == quoteCharacter) {
               reader.skip();
               quoted = false;
            } else {
               result.append(reader.read());
            }
         } else if (StringReader.isQuotedStringStart(currentCharacter)) {
            reader.skip();
            quoted = true;
            quoteCharacter = currentCharacter;
         } else if (isStringTerminator(currentCharacter)) {
            break;
         } else {
            result.append(reader.read());
         }
      }

      if (quoted) {
         throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerExpectedEndOfQuote().createWithContext(reader);
      }
      return result.toString();
   }

   private static boolean isStringTerminator(char character) {
      return character == ' ' || character == '\t';
   }

}
