package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.ExperimentalFeatures;
import dev.tealaxdev.china.client.managers.SoundManager;
import dev.tealaxdev.china.client.utils.collections.RegistryGroupMatcher;
import dev.tealaxdev.china.client.utils.collections.NamedIdentifier;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.IdentifierSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.RegistrySetSetting;
import dev.tealaxdev.china.client.settings.SetSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.Registry;

public class SettingValueArgument implements ArgumentType, ClientAccess {
   private final String settingArgumentName;
   private final Module module;

   private static String getEnumSuggestionName(Enum value) {
      if (value instanceof NamedEntry namedValue) {
         String displayName = namedValue.getName();
         return displayName.toLowerCase(Locale.ROOT);
      } else {
         String enumName = value.name();
         return enumName.toLowerCase(Locale.ROOT);
      }
   }

   public SettingValueArgument(Module module, String settingArgumentName) {
      this.settingArgumentName = settingArgumentName;
      this.module = module;
   }

   public static SettingValueArgument value(Module module, String settingArgumentName) {
      return new SettingValueArgument(module, settingArgumentName);
   }

   @Override
   public String parse(StringReader reader) {
      String remaining = reader.getRemaining();
      int inputLength = reader.getTotalLength();
      reader.setCursor(inputLength);
      return remaining;
   }

   @Override
   public CompletableFuture listSuggestions(CommandContext context, SuggestionsBuilder builder) {
      Setting<?> setting;
      try {
         Module capturedModule = this.module;
         String capturedSettingArgumentName = this.settingArgumentName;
         setting = ModuleSettingArgumentType.getSetting(context, capturedModule, capturedSettingArgumentName);
      } catch (Exception optionFailure) {
         return Suggestions.empty();
      }
      if (setting instanceof BooleanSetting booleanSetting) {
         BooleanSettingArgument booleanArgument = BooleanSettingArgument.bool(booleanSetting);
         return booleanArgument.listSuggestions(context, builder);
      } else if (setting instanceof EnumSetting<?> enumSetting) {
         Enum defaultEnumValue = enumSetting.getDefaultValue();
         Class enumClass = defaultEnumValue.getDeclaringClass();
         Enum[] enumConstants = (Enum[])enumClass.getEnumConstants();
         Stream<Enum> enumValues = Arrays.stream(enumConstants);
         Predicate<Enum> enumFilter = enumCandidate -> !ExperimentalFeatures.isEnumConstantHidden(enumCandidate);
         Stream<Enum> visibleEnumValues = enumValues.filter(enumFilter);
         Function<Enum, String> enumNames = SettingValueArgument::getEnumSuggestionName;
         Stream<String> suggestedEnumNames = visibleEnumValues.map(enumNames);
         return SharedSuggestionProvider.suggest(suggestedEnumNames, builder);
      } else if (setting instanceof NumberSetting<?> numberSetting) {
         // The declared type (from the bounds) decides how the value is
         // rendered and parsed; the current value may be temporarily polluted
         // by an old config and would then cast the bounds to the wrong class.
         Class<?> numberType = numberSetting.getDeclaredNumberType();
         String remainingInput = builder.getRemaining();
         if (remainingInput.isBlank()) {
            Object defaultNumber = numberSetting.getDefaultValue();
            String defaultSuggestion = String.valueOf(defaultNumber);
            SuggestionsBuilder suggestedDefaultBuilder = builder.suggest(defaultSuggestion);
            return suggestedDefaultBuilder.buildFuture();
         } else if (numberType == Float.class) {
            float floatMinimum = (Float)(numberSetting.getMinimumValue());
            Float boxedFloatMaximum = (Float)(numberSetting.getMaximumValue());
            FloatArgumentType numberArgument = FloatArgumentType.floatArg(floatMinimum, boxedFloatMaximum);
            return numberArgument.listSuggestions(context, builder);
         } else if (numberType == Double.class) {
            double doubleMinimum = (Double)(numberSetting.getMinimumValue());
            Double boxedDoubleMaximum = (Double)(numberSetting.getMaximumValue());
            DoubleArgumentType numberArgument = DoubleArgumentType.doubleArg(doubleMinimum, boxedDoubleMaximum);
            return numberArgument.listSuggestions(context, builder);
         } else if (numberType == Long.class) {
            long longMinimum = ((Number)numberSetting.getMinimumValue()).longValue();
            Long boxedLongMaximum = ((Number)numberSetting.getMaximumValue()).longValue();
            LongArgumentType numberArgument = LongArgumentType.longArg(longMinimum, boxedLongMaximum);
            return numberArgument.listSuggestions(context, builder);
         } else {
            int integerMinimum = ((Number)numberSetting.getMinimumValue()).intValue();
            Integer boxedIntegerMaximum = ((Number)numberSetting.getMaximumValue()).intValue();
            IntegerArgumentType numberArgument = IntegerArgumentType.integer(integerMinimum, boxedIntegerMaximum);
            return numberArgument.listSuggestions(context, builder);
         }
      } else if (setting instanceof SetSetting<?> setSetting) {
         Collection suggestedValues = setSetting.getFormattedAvailableEntries();
         if (setting instanceof RegistrySetSetting<?> registrySetting) {
            Registry registry = registrySetting.getRegistry();
            RegistryGroupMatcher registrySuggestions = RegistryGroupMatcher.forRegistry(registry);
            if (registrySuggestions != RegistryGroupMatcher.EMPTY) {
               Collection groupNames = registrySuggestions.getGroupNames();
               suggestedValues.addAll(groupNames);
            }
         }
         return SharedSuggestionProvider.suggest(suggestedValues, builder);
      } else if (setting instanceof IdentifierSetting identifierSetting) {
         SoundManager capturedIdentifierRegistry = ClientContext.soundManager;
         Collection soundIds = capturedIdentifierRegistry.getSoundIds();
         Stream<NamedIdentifier> identifiers = soundIds.stream();
         Function<NamedIdentifier, String> identifierName = identifier -> {
            String identifierId = identifier.getCategory();
            return String.valueOf(identifierId) + ":" + String.valueOf(identifier.getName());
         };
         Stream<String> suggestedIdentifiers = identifiers.map(identifierName);
         return SharedSuggestionProvider.suggest(suggestedIdentifiers, builder);
      } else {
         return ArgumentType.super.listSuggestions(context, builder);
      }
   }

}
