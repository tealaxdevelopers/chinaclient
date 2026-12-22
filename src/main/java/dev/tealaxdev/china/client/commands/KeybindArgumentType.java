package dev.tealaxdev.china.client.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.modules.Keybind;

import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.tealaxdev.china.mixin.InputConstantsTypeAccessor;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import java.util.Iterator;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class KeybindArgumentType implements ArgumentType {

   private static final DynamicCommandExceptionType UNKNOWN_KEY = new DynamicCommandExceptionType(
      argument -> {
         String argumentText = String.valueOf(argument);
         String errorMessage = "Key not found: " + argumentText;
         return Component.literal(errorMessage);
      }
   );
   @Override
   public Keybind parse(StringReader reader) throws CommandSyntaxException {
      String name = reader.readString().trim();
      Keybind keybind;
      try {
         keybind = KeyUtils.parseKeybind(name);
      } catch (IllegalArgumentException failure) {
         throw UNKNOWN_KEY.create(name);
      }
      // InputConstants.getKey() silently returns UNKNOWN (-1) for an unknown
      // key name, which would unbind the module instead of reporting a typo.
      // "none" stays available as an explicit way to clear a binding.
      if (keybind.code() < 0 && !name.equalsIgnoreCase("none") && !name.equalsIgnoreCase("unknown")) {
         throw UNKNOWN_KEY.create(name);
      }
      return keybind;
   }

   @Override
   public CompletableFuture listSuggestions(CommandContext context, SuggestionsBuilder builder) {
      String remaining = builder.getRemaining();
      boolean uppercaseSuggestions = false;
      for (int characterIndex = remaining.length(); characterIndex > 0; characterIndex--) {
         char character = remaining.charAt(characterIndex - 1);
         if (Character.isLetter(character)) {
            uppercaseSuggestions = Character.isUpperCase(character);
            break;
         }
      }

      InputConstantsTypeAccessor keyboardType = (InputConstantsTypeAccessor)(Object)Type.KEYSYM;
      Int2ObjectMap<Key> keyMap = keyboardType.getKeyMap();
      ObjectCollection<Key> keyValues = keyMap.values();
      Iterator<Key> keyboardSuggestions = keyValues.iterator();
      while (keyboardSuggestions.hasNext()) {
         Key key = keyboardSuggestions.next();
         String suggestionText = key.getName();
         String normalizedKeyName = suggestionText.replace("key.keyboard.", "").replace(".", "_");
         String uppercaseKeyName = normalizedKeyName.toUpperCase(Locale.ROOT);
         String uppercaseQuery = remaining.toUpperCase(Locale.ROOT);
         if (SharedSuggestionProvider.matchesSubStr(uppercaseQuery, uppercaseKeyName)) {
            builder.suggest(uppercaseSuggestions ? uppercaseKeyName : uppercaseKeyName.toLowerCase(Locale.ROOT));
         }
      }

      Iterator<String> aliases = KeyUtils.getKeyAliases().keySet().iterator();
      while (aliases.hasNext()) {
         String alias = aliases.next();
         String uppercaseQuery = remaining.toUpperCase(Locale.ROOT);
         String uppercaseAlias = alias.toUpperCase(Locale.ROOT);
         if (SharedSuggestionProvider.matchesSubStr(uppercaseQuery, uppercaseAlias)) {
            builder.suggest(uppercaseSuggestions ? alias.toUpperCase(Locale.ROOT) : alias.toLowerCase(Locale.ROOT));
         }
      }

      int mouseIndex = 0;
      // GLFW defines mouse buttons 0..GLFW_MOUSE_BUTTON_LAST (7); the old
      // fixed bound of 5 hid the extra buttons from the suggestions.
      while (mouseIndex <= GLFW.GLFW_MOUSE_BUTTON_LAST) {
         String mouseName = "MOUSE" + String.valueOf(mouseIndex);
         if (SharedSuggestionProvider.matchesSubStr(remaining.toUpperCase(Locale.ROOT), mouseName)) {
            builder.suggest(uppercaseSuggestions ? mouseName : mouseName.toLowerCase(Locale.ROOT));
         }
         mouseIndex++;
      }
      return builder.buildFuture();
   }

}
