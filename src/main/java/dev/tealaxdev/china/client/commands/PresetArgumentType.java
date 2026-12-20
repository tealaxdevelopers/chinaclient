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
import java.nio.file.Files;
import java.nio.file.Path;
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

         PresetCategory category;
         try {
            category = (PresetCategory)context.getArgument("category", PresetCategory.class);
         } catch (IllegalArgumentException missingCategory) {
            // The type is reused by command trees that do not name the
            // category argument "category"; suggest nothing instead of failing.
            return builder.build();
         }
         PresetRegistry presetRegistry = configurationManager.getPresetRegistry(category);
         if (presetRegistry == null) {
            return builder.build();
         }

          List<String> presetNameSnapshot = new java.util.ArrayList<>();
          synchronized (presetRegistry.getRegistry()) {
             presetNameSnapshot.addAll(((List<PresetData>)presetRegistry.getRegistry()).stream()
                .map(PresetData::getName)
                .toList());
          }

          // Suggestions run asynchronously. Read filenames only, strip .json,
          // and avoid mutating the shared registry from this worker thread.
          Path presetDirectory = category.getDirectory();
          if (Files.isDirectory(presetDirectory)) {
             try (var files = Files.list(presetDirectory)) {
                files.filter(Files::isRegularFile)
                   .map(Path::getFileName)
                   .map(Path::toString)
                   .filter(fileName -> fileName.endsWith(".json"))
                   .map(fileName -> fileName.substring(0, fileName.length() - ".json".length()))
                   .filter(name -> !name.isBlank())
                   .filter(name -> presetNameSnapshot.stream().noneMatch(name::equalsIgnoreCase))
                   .forEach(presetNameSnapshot::add);
             } catch (java.io.IOException ignoredDirectoryFailure) {
                // Keep the in-memory names when the directory cannot be scanned.
             }
          }
          Stream<String> presetNames = presetNameSnapshot.stream();

         try {
            CompletableFuture suggestionsFuture = SharedSuggestionProvider.suggest(presetNames, builder);
            return (Suggestions)suggestionsFuture.get();
         } catch (Exception ignoredSuggestionFailure) {
            // Never complete with null; Brigadier expects a Suggestions value.
            return builder.build();
         }
      };
      return CompletableFuture.supplyAsync(suggestionsSupplier);
   }

   public static PresetData getPreset(CommandContext context, String categoryArgumentName, String presetArgumentName) throws CommandSyntaxException {
      PresetCategory category = (PresetCategory)context.getArgument(categoryArgumentName, PresetCategory.class);
      String presetName = (String)context.getArgument(presetArgumentName, String.class);
      ConfigurationManager configurationManager = ClientContext.configurationManager;
      PresetRegistry registryForLookup = configurationManager.getPresetRegistry(category);
      if (registryForLookup == null) {
         // Defensive: a category without a registry must produce a command
         // error, not an NPE in the synchronized block below.
         DynamicCommandExceptionType unknownCategory = new DynamicCommandExceptionType(
            missingCategory -> Component.nullToEmpty("Preset category not available " + String.valueOf(missingCategory))
         );
         throw unknownCategory.create(category.getName());
      }
      Predicate<PresetData> presetFilter = candidate -> {
         return candidate.getName().equalsIgnoreCase(presetName);
      };
      Optional presetResult;
      synchronized (registryForLookup.getRegistry()) {
         presetResult = registryForLookup.findFirst(presetFilter);
         if (presetResult.isEmpty()) {
            // The suggestion list also offers presets that only exist on disk;
            // load them before declaring the name unknown.
            registryForLookup.loadPresets();
            presetResult = registryForLookup.findFirst(presetFilter);
         }
      }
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
