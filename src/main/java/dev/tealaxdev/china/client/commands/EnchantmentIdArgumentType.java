package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.ClientAccess;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class EnchantmentIdArgumentType implements ArgumentType, ClientAccess {
   private static final String UNKNOWN_ENCHANTMENT_PREFIX;
   private static final com.mojang.brigadier.exceptions.SimpleCommandExceptionType REQUIRES_WORLD;

   static {
      UNKNOWN_ENCHANTMENT_PREFIX = "Element not found ";
      REQUIRES_WORLD = new com.mojang.brigadier.exceptions.SimpleCommandExceptionType(
         new com.mojang.brigadier.LiteralMessage("This command requires a world.")
      );
   }

   @Override
   public String parse(StringReader reader) throws CommandSyntaxException {

         String enchantmentId = reader.readString();
         ClientLevel level = ClientAccess.mc().level;
         if (level == null) {
            throw REQUIRES_WORLD.createWithContext(reader);
         }
         RegistryAccess registryAccess = level.registryAccess();
         ResourceKey enchantmentKey = Registries.ENCHANTMENT;
         Registry enchantments = registryAccess.lookupOrThrow(enchantmentKey);
         Identifier identifier;
         try {
            identifier = Identifier.parse(enchantmentId);
         } catch (RuntimeException invalidIdentifier) {
            // Identifier.parse throws an unchecked exception; Brigadier needs a
            // CommandSyntaxException to show it as a command error.
            DynamicCommandExceptionType invalidIdType = new DynamicCommandExceptionType(
               argument -> {
                  String argumentText = String.valueOf(argument);
                  return Component.nullToEmpty("Invalid identifier ".concat(argumentText));
               }
            );
            throw invalidIdType.create(enchantmentId);
         }
         Optional<?> enchantment = enchantments.get(identifier);
         Supplier<CommandSyntaxException> exceptionSupplier = () -> {
            DynamicCommandExceptionType unknownEnchantmentType = new DynamicCommandExceptionType(
               argument -> {
                  String argumentText = String.valueOf(argument);
                  String errorMessage = UNKNOWN_ENCHANTMENT_PREFIX.concat(argumentText);
                  return Component.nullToEmpty(errorMessage);
               }
            );
            return unknownEnchantmentType.create(enchantmentId);
         };
         enchantment.orElseThrow(exceptionSupplier);
         return enchantmentId;

   }

   @Override
   public CompletableFuture listSuggestions(CommandContext context, SuggestionsBuilder builder) {
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return builder.buildFuture();
      }
      RegistryAccess registryAccess = level.registryAccess();
      ResourceKey enchantmentKey = Registries.ENCHANTMENT;
      Registry enchantments = registryAccess.lookupOrThrow(enchantmentKey);
      Set<Identifier> keys = enchantments.keySet();
      // toShortLanguageKey() joins a non-minecraft namespace with a dot
      // ("mymod.foo"), which Identifier.parse() would read as a path inside
      // minecraft; keeping "mymod:foo" makes every suggestion round-trip.
      Stream<String> names = keys.stream().map(identifier -> {
         String namespace = identifier.getNamespace();
         return Identifier.DEFAULT_NAMESPACE.equals(namespace)
            ? identifier.getPath()
            : identifier.toString();
      });
      return SharedSuggestionProvider.suggest(names, builder);
   }

}
