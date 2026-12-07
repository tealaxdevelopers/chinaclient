package dev.tealaxdev.china.client.utils;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;

/**
 * Child-process entry point for {@link CrashReporter}: posts one crash payload
 * and exits. Uses only JDK classes so it can run from a bare {@code java -cp
 * <mod jar>} process, independent of the (possibly dying) game JVM.
 */
public final class CrashReporterMain {
   private CrashReporterMain() {
   }

   public static void main(String[] args) {
      if (args.length < 1) {
         return;
      }
      Path payloadFile = Path.of(args[0]);
      Properties payload = new Properties();
      try (InputStream input = Files.newInputStream(payloadFile)) {
         payload.load(input);
      } catch (Exception unreadablePayload) {
         return;
      } finally {
         try {
            Files.deleteIfExists(payloadFile);
         } catch (Exception ignoredCleanupFailure) {
         }
      }

      String url = payload.getProperty("url", "").trim();
      if (url.isEmpty()) {
         return;
      }
      try {
         HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(15))
            .header("User-Agent", "cnclient-crash-reporter")
            .header("Content-Type", "application/json; charset=UTF-8")
            .POST(HttpRequest.BodyPublishers.ofString(payload.getProperty("body", "{}"), StandardCharsets.UTF_8));
         String token = payload.getProperty("token", "").trim();
         if (!token.isEmpty()) {
            request.header("X-Report-Token", token);
         }
         HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build()
            .send(request.build(), HttpResponse.BodyHandlers.discarding());
      } catch (Exception deliveryFailure) {
         // Best effort: the game may already be gone; never surface anything.
      }
   }
}
