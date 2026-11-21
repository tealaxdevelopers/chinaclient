/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.config.PresetData;
import dev.tealaxdev.china.client.managers.PresetRegistry;
import dev.tealaxdev.china.client.managers.ConfigurationManager;
import dev.tealaxdev.china.client.settings.options.PresetCategory;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

public class PresetArgumentType implements ArgumentType {

   @Override
   public String parse(StringReader reader) throws CommandSyntaxException {

      return CommandStringReader.readString(reader);
   }

   @Override
   public CompletableFuture listSuggestions(CommandContext context, SuggestionsBuilder builder) {
      Supplier<Suggestions> suggestionsSupplier = () -> {
         ConfigurationManager configurationManager = ClientContext.configurationManager;

         PresetCategory category = (PresetCategory)context.getArgument("category", PresetCategory.class);
         PresetRegistry presetRegistry = configurationManager.getPresetRegistry(category);

         // Suggestions must not reload the registry off-thread: loadPresets()
         // clears and repopulates the live list while save/rename/delete can
         // mutate it on the client thread. Snapshot the current names instead.
         List<String> presetNameSnapshot;
         synchronized (presetRegistry.getRegistry()) {
            presetNameSnapshot = ((List<PresetData>)presetRegistry.getRegistry()).stream()
               .map(PresetData::getName)
               .toList();
         }
         Stream<String> presetNames = presetNameSnapshot.stream();

         try {
            CompletableFuture suggestionsFuture = SharedSuggestionProvider.suggest(presetNames, builder);
            return (Suggestions)suggestionsFuture.get();
         } catch (Exception ignoredSuggestionFailure) {
            return null;
         }
      };
      return CompletableFuture.supplyAsync(suggestionsSupplier);
   }

   public static PresetData getPreset(CommandContext context, String categoryArgumentName, String presetArgumentName) throws CommandSyntaxException {
      PresetCategory category = (PresetCategory)context.getArgument(categoryArgumentName, PresetCategory.class);
      String presetName = (String)context.getArgument(presetArgumentName, String.class);
      ConfigurationManager configurationManager = ClientContext.configurationManager;
      PresetRegistry registryForLookup = configurationManager.getPresetRegistry(category);
      Predicate<PresetData> presetFilter = candidate -> {
         return candidate.getName().equalsIgnoreCase(presetName);
      };
      Optional presetResult = registryForLookup.findFirst(presetFilter);
      if (presetResult.isEmpty()) {
         DynamicCommandExceptionType notFoundException = new DynamicCommandExceptionType(
            missingName -> {
               String missingNameText = String.valueOf(missingName);
               String errorMessage = "Preset not found " + String.valueOf(missingNameText);
               return Component.nullToEmpty(errorMessage);
            }
         );
         throw notFoundException.create(presetName);
      } else {
         return (PresetData)presetResult.get();
      }
   }

}
