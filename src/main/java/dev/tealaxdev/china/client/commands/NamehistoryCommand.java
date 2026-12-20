package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.TaskScheduler;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.utils.network.HttpRequests;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.net.URI;
import java.net.http.HttpRequest;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.Util;
import net.minecraft.network.chat.MutableComponent;

public final class NamehistoryCommand extends Command {
   private CompletableFuture<List<NameHistoryEntry>> pendingHistory;

   public NamehistoryCommand() {
      super("namehistory");
   }

   @Override
   public void exec(LiteralArgumentBuilder builder) {

      ArgumentBuilder historyArgument = Command.argument("name", new PlayerNameArgumentType())
         .executes((com.mojang.brigadier.Command<Object>)context -> {
            if (this.pendingHistory != null) {
               CompletableFuture<List<NameHistoryEntry>> runningHistory = this.pendingHistory;
               if (!runningHistory.isDone()) {
                  CompletableFuture<List<NameHistoryEntry>> failedHistory = this.pendingHistory;
                  if (!failedHistory.isCompletedExceptionally()) {
                     return 1;
                  }
               }
            }

            String playerName = (String)context.getArgument("name", String.class);

            this.pendingHistory = this.lookupNameHistory(playerName);
            this.pendingHistory.thenAccept(result -> {
               TaskScheduler scheduler = ClientContext.taskScheduler;
               Runnable task = () -> this.showNameHistory(result);

               scheduler.scheduleRotationTask(task, 0);
            });
            this.pendingHistory.exceptionally(
               lookupFailure -> {
                  TaskScheduler scheduler = ClientContext.taskScheduler;
                  Runnable task = () -> {
                     Throwable capturedFailure = lookupFailure;
                     NamehistoryCommand failureCommand = this;
                     failureCommand.showLookupFailure(capturedFailure);
                  };
                  scheduler.scheduleRotationTask(task, 0);
                  return null;
               }
            );

            MutableComponent loadingMessage = Component.literal("Loading name history for ");

            NamehistoryCommand formatCommand = this;
            MutableComponent formattedLoadingMessage = loadingMessage.append(formatCommand.formatText(playerName));

            ChatUtils.printChat(formattedLoadingMessage, ChatUtils.createSignature(-3));
            return 1;
         });
      builder.then(historyArgument);

      LiteralArgumentBuilder openBuilder = Command.literal("open");

      ArgumentBuilder openArgument = Command.argument("name", new PlayerNameArgumentType())
         .executes((com.mojang.brigadier.Command<Object>)openContext -> {
            String profileName = (String)openContext.getArgument("name", String.class);
            try {
               URI profileUri = new URI(
                  "https://namemc.com/profile/" + String.valueOf(profileName)
               );
               Util.getPlatform().openUri(profileUri);
            } catch (Throwable browserFailure) {
               ClientAccess.logger.warn("Could not open the NameMC profile for {}", profileName, browserFailure);
               ChatUtils.printChat(
                  Component.literal("Could not open the browser for " + profileName + "."),
                  ChatUtils.createSignature(-1)
               );
            }

            return 1;
         });
      ArgumentBuilder openBranch = openBuilder.then(openArgument);
      builder.then(openBranch);
   }

   private void showLookupFailure(Throwable failure) {
      // The lookup future often fails with the real error itself (no cause),
      // and its message may be null; dereferencing either used to throw an
      // NPE inside the error handler and hide the failure completely.
      Throwable cause = failure.getCause() != null ? failure.getCause() : failure;
      String message = cause.getMessage() != null ? cause.getMessage() : cause.getClass().getSimpleName();
      MutableComponent errorMessage = Component.literal(message);

      ChatUtils.printChat(errorMessage, ChatUtils.createSignature(-3), ChatUtils.MessagePriority.HIGH);
   }

   private List<NameHistoryEntry> parseNameHistory(String responseBody) {
      JsonElement parsedJson = JsonParser.parseString(responseBody);
      if (!parsedJson.isJsonArray()) {
         return null;
      }

      JsonArray entries = parsedJson.getAsJsonArray();
      Stream<NameHistoryEntry> parsedEntries = entries.asList().stream().map(entryJson -> {
         Class<NamehistoryCommand.NameHistoryEntry> entryType = NamehistoryCommand.NameHistoryEntry.class;
         JsonElement capturedEntry = entryJson;
         Gson gson = dev.tealaxdev.china.client.ClientAccess.gson;
         return gson.fromJson(capturedEntry, entryType);
      });
      return parsedEntries.collect(Collectors.toList());
   }

   private CompletableFuture<List<NameHistoryEntry>> lookupNameHistory(String playerName) {
      return CompletableFuture.supplyAsync(
         () -> {
            String profileUrl = "https://api.minecraftservices.com/minecraft/profile/lookup/name/" + String.valueOf(playerName);

            HttpRequest profileRequest = HttpRequests.get(profileUrl).build();
            String profileBody = (String)HttpRequests.send(profileRequest).body();
            JsonElement parsedProfile = JsonParser.parseString(profileBody);
            if (parsedProfile.isJsonObject()) {
               JsonObject profileObject = parsedProfile.getAsJsonObject();

               if (profileObject.has("id")) {
                  JsonObject profileWithIdObject = parsedProfile.getAsJsonObject();

                  JsonElement idElement = profileWithIdObject.get("id");
                  String profileId = idElement.getAsString();

                  Object[] historyUrlArguments = new Object[]{profileId};
                  String historyUrl = "https://laby.net/api/user/%s/get-names".formatted(historyUrlArguments);

                  HttpRequest historyRequest = HttpRequests.get(historyUrl).build();
                  String historyBody = (String)HttpRequests.send(historyRequest).body();

                  return this.parseNameHistory(historyBody);
               }
            }

            throw new RuntimeException("Player not found");
         },
         dev.tealaxdev.china.client.ClientAccess.executorService
      );
   }

   private void showNameHistory(List<NameHistoryEntry> history) {
      if (history == null) {
         // The API answered with something that is not a name array; without
         // this the command would stay silent after its loading message.
         ChatUtils.printChat(
            Component.literal("Name history lookup returned an unexpected response."),
            ChatUtils.createSignature(-3),
            ChatUtils.MessagePriority.MID
         );
         return;
      }
      if (history.isEmpty()) {
         ChatUtils.printChat(
            Component.literal("No name history found."),
            ChatUtils.createSignature(-3),
            ChatUtils.MessagePriority.MID
         );
         return;
      }
      try {
         MutableComponent message = Component.empty();
         NamehistoryCommand.NameHistoryEntry lastEntry = history.getLast();

         String lastUsername = lastEntry.displayUsername();

         NamehistoryCommand formatCommand = this;
         message.append(formatCommand.formatText(lastUsername));

         message.append(("'s Name History: \n"));
         StringBuilder lines = new StringBuilder();

         for (int index = 0; index < history.size(); index++) {
            NamehistoryCommand.NameHistoryEntry entry = history.get(index);

            Object[] lineArguments = new Object[3];
            int lineNumber = index + 1;
            lineArguments[0] = lineNumber;
            lineArguments[1] = entry.displayUsername();

            lineArguments[(2)] = entry.formatChangeDate();
            String line = "%d. %s (%s)".formatted(lineArguments);
            lines.append(line);
            if (index != history.size() - 1) {

               lines.append('\n');
            }
         }

         String historyText = lines.toString();
         message.append(historyText);

         ChatUtils.printChat(message, ChatUtils.createSignature(-3));
      } catch (Exception formatFailure) {
         ClientAccess.logger.warn("Could not format name history", formatFailure);
      }
   }

   private static final class NameHistoryEntry {
      @SerializedName("username")
      private final String username;
      @SerializedName("changed_at")
      private final String changedAt;
      @SerializedName("hidden")
      private final boolean hidden;

      private NameHistoryEntry(
         String username,
         String changedAt,
         boolean hidden
      ) {
         this.username = username;
         this.changedAt = changedAt;
         this.hidden = hidden;
      }

      // DateTimeFormatter is immutable and thread-safe; SimpleDateFormat was
      // neither, and the timestamp was reinterpreted in the local zone.
      private static final DateTimeFormatter CHANGE_DATE_FORMAT =
         DateTimeFormatter.ofPattern("d MMM yyyy HH:mm:ss", Locale.ENGLISH);

      public String formatChangeDate() {
         if (this.changedAt == null) {
            return "first name";
         }

         try {
            OffsetDateTime parsedTime = OffsetDateTime.parse(this.changedAt);
            return CHANGE_DATE_FORMAT.format(parsedTime.atZoneSameInstant(ZoneId.systemDefault()));
         } catch (DateTimeParseException offsetFailure) {
            // Some entries omit the offset or use a compact "+0000" form;
            // drop a trailing offset and interpret the rest in the local zone.
            String withoutOffset = this.changedAt.replaceFirst("([+-]\\d{2}:?\\d{2}|Z)$", "");
            try {
               return CHANGE_DATE_FORMAT.format(LocalDateTime.parse(withoutOffset));
            } catch (DateTimeParseException parseFailure) {
               return this.changedAt;
            }
         }
      }

      public String displayUsername() {
         if (this.hidden) {
            return "HIDDEN";
         } else {
            return this.username;
         }
      }

      @Override
      public final String toString() {
         return "NameHistoryEntry[username=" + this.username
            + ", changedAt=" + this.changedAt
            + ", hidden=" + this.hidden + "]";
      }

      @Override
      public final int hashCode() {
         return 31 * (31 * Objects.hashCode(this.username) + Objects.hashCode(this.changedAt)) + Boolean.hashCode(this.hidden);
      }

      @Override
      public final boolean equals(Object other) {
         return this == other || other instanceof NameHistoryEntry entry
            && this.hidden == entry.hidden
            && Objects.equals(this.changedAt, entry.changedAt)
            && Objects.equals(this.username, entry.username);
      }

   }
}
