package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
public class SeenCommand extends TwoB2tApiCommand {
   private final DateTimeFormatter lastSeenFormatter;

   public SeenCommand() {
      super("seen");
      Locale englishLocale = Locale.ENGLISH;
      this.lastSeenFormatter = DateTimeFormatter.ofPattern(("dd MMM yyyy HH:mm:ss"), englishLocale);
      this.setAliases("lastseen");
   }

   @Override
   public void exec(LiteralArgumentBuilder commandBuilder) {

      StringArgumentType nameArgumentType = StringArgumentType.greedyString();
      RequiredArgumentBuilder nameBuilder = Command.argument("name", nameArgumentType);
      com.mojang.brigadier.Command<Object> executor = commandContext -> {

         String playerName = (String)commandContext.getArgument("name", String.class);
         Component fetchingMessage = Component.nullToEmpty(("Fetching data..."));
         SeenCommand fetchingCommand = this;
         MessageSignature fetchingSignature = ChatUtils.objectSignature(fetchingCommand);
         ChatUtils.printChat(fetchingMessage, fetchingSignature);
         String endpoint = "seen";
         SeenCommand requestCommand = this;
         CompletableFuture<JsonObject> request = requestCommand.fetchData(endpoint, playerName);
         BiConsumer<JsonObject, Throwable> completion = (seenData, requestFailure) -> {
            Object errorDetail = null;
            if (requestFailure != null) {
               Throwable failedRequest = requestFailure;
               errorDetail = describeFailure(failedRequest);
            } else {
               try {

                  String lastSeenPresenceKey = "lastSeen";
                  JsonObject lastSeenPresenceData = seenData;
                  if (lastSeenPresenceData.has(lastSeenPresenceKey)) {

                     String lastSeenNullKey = "lastSeen";
                     JsonObject lastSeenNullData = seenData;
                     JsonElement lastSeenNullableValue = lastSeenNullData.get(lastSeenNullKey);
                     if (lastSeenNullableValue.isJsonNull()) {

                        throw new RuntimeException("No data for player.");
                     }

                     String lastSeenValueKey = "lastSeen";
                     JsonObject lastSeenValueData = seenData;
                     JsonElement lastSeenValue = lastSeenValueData.get(lastSeenValueKey);
                     String lastSeenText = lastSeenValue.getAsString();
                     OffsetDateTime lastSeenTime = OffsetDateTime.parse(lastSeenText);
                     ZoneOffset utc = ZoneOffset.UTC;
                     OffsetDateTime currentTime = OffsetDateTime.now(utc);
                     Duration timeSinceLastSeen = Duration.between(lastSeenTime, currentTime);
                     StringBuilder seenSummary = new StringBuilder(playerName);
                     // Clock skew can make the difference negative; clamp so
                     // "was seen 0 seconds ago" is shown instead of weird math.
                     int elapsedSeconds = Math.max(0, (int)(timeSinceLastSeen).toSeconds());
                     if (elapsedSeconds == 0) {

                        seenSummary.append((" is online right now."));
                     } else {

                        seenSummary.append((" was seen "));
                        String durationText = TwoB2tApiCommand.formatDuration((elapsedSeconds));
                        seenSummary.append(durationText);
                        seenSummary.append((" ago ("));
                        // The API timestamp carries its own offset; show it in
                        // the player's local time zone instead of the API one.
                        String formattedLastSeen = this.lastSeenFormatter.format(lastSeenTime.atZoneSameInstant(ZoneId.systemDefault()));
                        seenSummary.append(formattedLastSeen);
                        seenSummary.append((")."));
                     }

                     String summaryText = seenSummary.toString();
                     Component summaryMessage = Component.nullToEmpty(summaryText);
                     SeenCommand completedCommand = this;
                     MessageSignature summarySignature = ChatUtils.objectSignature(completedCommand);
                     ChatUtils.printChat(summaryMessage, summarySignature);
                     return;
                  }

                  errorDetail = "Response data doesn't have a required field: lastSeen.";
               } catch (Exception responseFailure) {
                  errorDetail = describeFailure(responseFailure);
               }
            }

            if (errorDetail != null) {
               Component errorMessage = Component.literal(String.valueOf(errorDetail)).withStyle(ChatFormatting.RED);
               SeenCommand failedCommand = this;
               MessageSignature errorSignature = ChatUtils.objectSignature(failedCommand);
               ChatUtils.MessagePriority errorPriority = ChatUtils.MessagePriority.MID;
               ChatUtils.printChat(errorMessage, errorSignature, errorPriority);
            }
         };
         request.whenComplete(completion);
         return 1;
      };
      ArgumentBuilder nameArgument = nameBuilder.executes(executor);
      commandBuilder.then(nameArgument);
   }

}
