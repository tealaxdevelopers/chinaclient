package dev.tealaxdev.china.client.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.tealaxdev.china.client.render.ColorUtils;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.awt.Color;

public class HexColorArgument implements ArgumentType {
   private static final LiteralMessage INVALID_COLOR_MESSAGE;

   static {
      INVALID_COLOR_MESSAGE = new LiteralMessage("Invalid color provided.");
   }

   @Override
   public Color parse(StringReader reader) throws CommandSyntaxException {
      try {
         if (reader.canRead() && reader.peek() == '#') reader.skip();
         String text = reader.readString();
         if (text.isEmpty()) {
            // A bare "#" used to fall through to WHITE, silently accepting an
            // incomplete color instead of reporting it.
            throw new IllegalArgumentException();
         }
         return ColorUtils.parseHexColor(text);
      } catch (IllegalArgumentException failure) {
         throw new SimpleCommandExceptionType(INVALID_COLOR_MESSAGE).createWithContext(reader);
      }
   }
}
