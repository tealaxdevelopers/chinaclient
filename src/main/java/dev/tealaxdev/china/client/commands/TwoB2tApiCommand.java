package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.CNClient;

import com.google.gson.JsonObject;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

public class TwoB2tApiCommand extends Command {
   private static final Pattern USERNAME_PATTERN;

   public static String formatDuration(int totalSeconds) {
      StringBuilder duration = new StringBuilder();

      // Clock skew between the API timestamp and the local clock can make the
      // computed difference negative; a negative duration would render as
      // "-5 seconds".
      totalSeconds = Math.max(totalSeconds, 0);
      int days = totalSeconds / 86400;
      int hours = totalSeconds / 3600 % 24;
      int minutes = totalSeconds / 60 % 60;
      int seconds = totalSeconds % 60;
      if (days > 0) {
         duration.append(days).append(" day").append(pluralSuffix(days)).append(", ");
      }

      if (days > 0 || hours > 0) {
         duration.append(hours).append(" hour").append(pluralSuffix(hours)).append(", ");
      }

      if (days > 0 || hours > 0 || minutes > 0) {
         duration.append(minutes).append(" minute").append(pluralSuffix(minutes)).append(" and ");
      }

      duration.append(seconds).append(" second").append(pluralSuffix(seconds));
      return duration.toString();
   }

   public static String pluralSuffix(int count) {
      return count == 1 ? "" : "s";
   }

   /**
    * One-line description of a failed request for chat output.
    *
    * @param failure failure to describe
    * @return the exception message, or the simple class name when it is null or blank
    */
   static String describeFailure(Throwable failure) {
      String message = failure.getMessage();
      return message != null && !message.isBlank() ? message : failure.getClass().getSimpleName();
   }

   public TwoB2tApiCommand(String commandName) {
      super(commandName);
   }

   static {

      String usernamePattern = "[a-zA-Z0-9_]{1,16}";
      USERNAME_PATTERN = Pattern.compile(usernamePattern);
   }

   @Override
   public void exec(LiteralArgumentBuilder rootArgument) {
   }

   public CompletableFuture<JsonObject> fetchData(String endpoint, String playerName) {
      if (playerName != null && !playerName.isEmpty()
         && (playerName.length() < 3 || !USERNAME_PATTERN.matcher(playerName).matches())) {
         return CompletableFuture.failedFuture(new IllegalArgumentException("Invalid username provided."));
      }
      String path = endpoint + (playerName == null || playerName.isEmpty() ? "" : "?playerName=" + playerName);
      return CompletableFuture.supplyAsync(() -> {
         RuntimeException lastFailure = null;
         for (int attempt = 0; attempt < 2; attempt++) {
            HttpResponse<String> response;
            try {
               var request = dev.tealaxdev.china.client.utils.network.HttpRequests.get("https://api.2b2t.vc/" + path)
                  .header("User-Agent", CNClient.USER_AGENT).header("Accept", "application/json")
                  .timeout(Duration.ofSeconds(10)).build();
               response = dev.tealaxdev.china.client.utils.network.HttpRequests.send(request);
            } catch (RuntimeException failure) {
               lastFailure = failure;
               if (Thread.currentThread().isInterrupted()) throw failure;
               if (attempt == 0) {
                  try { Thread.sleep(1000L); }
                  catch (InterruptedException interrupted) {
                     Thread.currentThread().interrupt();
                     throw new java.util.concurrent.CompletionException(interrupted);
                  }
               }
               continue;
            }
            return switch (response.statusCode()) {
               case 200 -> {
                  JsonObject body = dev.tealaxdev.china.client.ClientAccess.gson.fromJson(response.body(), JsonObject.class);
                  if (body == null) {
                     // A 200 with an empty/"null" body would otherwise NPE in
                     // the caller, where the null message hides the failure.
                     throw new IllegalStateException("Empty response from server.");
                  }
                  yield body;
               }
               case 204 -> throw new IllegalStateException("No data" + (playerName == null || playerName.isEmpty() ? "" : " for player " + playerName) + ".");
               case 429 -> throw new IllegalStateException("You are being rate limited, please try again later.");
               default -> throw new IllegalStateException("Invalid server response code: " + response.statusCode() + ".");
            };
         }
         throw new java.util.concurrent.CompletionException("Failed to fetch data.", lastFailure);
      });
   }
}
