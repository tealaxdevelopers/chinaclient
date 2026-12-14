package dev.tealaxdev.china.client.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.tealaxdev.china.client.ClientAccess;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.SharedSuggestionProvider;

public class PlayerNameArgumentType implements ClientAccess, ReifiedArgumentType {
   private static final List<String> EXAMPLES = List.of("cat", "fit", "asphyxia1337");

   @Override
   public Class<?> getReifiedType() {
      return String.class;
   }

   @Override
   public String parse(StringReader reader) throws CommandSyntaxException {
      return CommandStringReader.readString(reader);
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   @Override
   public CompletableFuture listSuggestions(CommandContext context, SuggestionsBuilder builder) {
      // Suggestions can run off the client thread while the world is being
      // left, when player/connection are already null.
      ClientPacketListener connection = ClientAccess.mc().player == null ? null : ClientAccess.mc().player.connection;
      if (connection == null) {
         return builder.buildFuture();
      }
      Stream<String> names = connection.getOnlinePlayers().stream().map(playerInfo -> {
         GameProfile profile = playerInfo.getProfile();
         return profile.name();
      });
      return SharedSuggestionProvider.suggest(names, builder);
   }

}
