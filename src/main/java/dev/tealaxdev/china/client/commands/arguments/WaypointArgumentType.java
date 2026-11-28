package dev.tealaxdev.china.client.commands.arguments;

import dev.tealaxdev.china.client.managers.WaypointRegistry;
import dev.tealaxdev.china.client.utils.world.Waypoint;

import dev.tealaxdev.china.client.ClientContext;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

public class WaypointArgumentType implements ArgumentType<Waypoint> {
   private static final String unknownWaypointFormat;

   static {
      unknownWaypointFormat = "Waypoint %s doesn't exists";
   }

   @Override
   public Waypoint parse(StringReader reader) throws CommandSyntaxException {
      String requestedName = reader.readString();
      WaypointRegistry registryForParsing = ClientContext.waypointRegistry;
      Iterator<Waypoint> waypointIterator = ((List<Waypoint>)registryForParsing.getRegistry()).iterator();
      while (waypointIterator.hasNext()) {
         Waypoint waypoint = waypointIterator.next();
         if (waypoint != null && waypoint.getName() != null) {
            String waypointName = waypoint.getName();
            if (waypointName.equalsIgnoreCase(requestedName)) {
               return waypoint;
            }
         }
      }

      DynamicCommandExceptionType unknownWaypointError = new DynamicCommandExceptionType(argument -> {
         String errorFormat = unknownWaypointFormat;
         Object[] formatArguments = new Object[]{argument};
         String message = String.format(errorFormat, formatArguments);
         return Component.literal(message);
      });
      throw unknownWaypointError.create(requestedName);
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(
      CommandContext<S> context, SuggestionsBuilder builder
   ) {
      // Suggestions can run off the client thread: never mutate the registry
      // here. Snapshot it and suggest only well-formed waypoint names instead.
      WaypointRegistry suggestionRegistry = ClientContext.waypointRegistry;
      List<Waypoint> validWaypoints;
      synchronized (suggestionRegistry.getRegistry()) {
         validWaypoints = ((List<Waypoint>)suggestionRegistry.getRegistry()).stream()
            .filter(waypoint -> waypoint != null
               && waypoint.getServer() != null
               && waypoint.getDimension() != null
               && waypoint.getName() != null)
            .toList();
      }
      Stream<String> waypointNames = validWaypoints.stream().map(Waypoint::getName);
      return SharedSuggestionProvider.suggest(waypointNames, builder);
   }
}
