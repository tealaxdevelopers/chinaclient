package dev.tealaxdev.pb.bootstrap;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Watches the Minecraft chat for the BotSentry message and completes the
 * "verify your IP" flow through the local PythonMagic-Solver API.
 */
final class NotbotVerifier {
   private static final String SOLVER = "http://127.0.0.1:3000";
   private static final String PAGE = "https://cyberdevelopment.es/BotSentry/verify/";
   private static final String REVERIFY = PAGE + "reverify.php";
   private static final String SITEKEY = "6Lflj6cZAAAAACI8uLiYrRgH6OlZRNuIkGzkPzSp";
   private static final AtomicBoolean RUNNING = new AtomicBoolean();
   private static final java.util.concurrent.atomic.AtomicInteger ATTEMPTS =
      new java.util.concurrent.atomic.AtomicInteger();
   private static volatile boolean verified;
   private static final HttpClient CLIENT = HttpClient.newBuilder()
      .connectTimeout(Duration.ofSeconds(15))
      .followRedirects(HttpClient.Redirect.NORMAL)
      .cookieHandler(new java.net.CookieManager())
      .build();
   private static volatile long lastRun;
   private static volatile long verifiedAt;
   private static final java.util.concurrent.atomic.AtomicLong LAST_REVERIFY =
      new java.util.concurrent.atomic.AtomicLong();

   private NotbotVerifier() {
   }

   static void force() {
      lastRun = 0L;
      accept("notbot.es");
   }

   static boolean busy() {
      return RUNNING.get();
   }

   static void accept(String line) {
      if (line == null || !line.contains("notbot.es")) {
         return;
      }
      long now = System.currentTimeMillis();
      if (verified && now - verifiedAt < 180_000L) {
         return;
      }
      if (!RUNNING.compareAndSet(false, true)) {
         return;
      }
      ATTEMPTS.set(0);
      lastRun = System.currentTimeMillis();
      Thread thread = new Thread(NotbotVerifier::verify, "pb-notbot");
      thread.setDaemon(true);
      thread.start();
   }

   private static void verify() {
      try {
         String html = get(PAGE);
         String ip = match(html, "ip:\\s*'([^']+)'");
         boolean already = html != null
            && (html.contains("already verified") || html.contains("Already verified"));
         if (already) {
            verified = true;
            verifiedAt = System.currentTimeMillis();
            Log.info("Notbot: BotSentry already verified IP " + ip);
            long now = System.currentTimeMillis();
            if (ip == null || now - LAST_REVERIFY.get() < 600_000L) {
               return;
            }
            LAST_REVERIFY.set(now);
            String response = post(REVERIFY, "ip=" + enc(ip));
            String code = response == null ? "" : response.trim();
            Log.info("Notbot: reverify -> " + summary(response));
            if (!"2".equals(code) && !"4".equals(code)) {
               return;
            }
            if ("4".equals(code)) {
               verifiedAt = System.currentTimeMillis();
               return;
            }
            html = get(PAGE);
            ip = match(html, "ip:\\s*'([^']+)'");
         }
         if (ip == null) {
            Log.warn("Notbot: IP not found in page");
            return;
         }
         Log.info("Notbot: page IP " + ip);
         String create = null;
         for (int attempt = 0; attempt < 30; attempt++) {
            try {
               create = get(SOLVER + "/recaptchaV2?url=" + enc(PAGE) + "&sitekey=" + enc(SITEKEY) + "&method=auto&lang=en&real=true");
               if (create != null && create.contains("task_id")) {
                  break;
               }
            } catch (Throwable ignored) {
            }
            sleep(2000L);
         }
         String task = create == null ? null : match(create, "\"task_id\"\\s*:\\s*\"([^\"]+)\"");
         if (task == null) {
            Log.warn("Notbot: solver did not accept task: " + create);
            return;
         }
         Log.info("Notbot: solver task " + task);
         String token = null;
         boolean pageVerified = false;
         for (int attempt = 0; attempt < 80 && token == null && !pageVerified; attempt++) {
            sleep(3000L);
            String result = get(SOLVER + "/result?id=" + enc(task));
            if (result.contains("task_id tidak valid")) {
               Log.warn("Notbot: solver task expired " + task);
               return;
            }
            if (result.contains("\"status\"") && result.contains("success")) {
               pageVerified = result.contains("\"page_verified\":true")
                  || result.contains("\"page_verified\": true");
               token = match(result, "\"value\"\\s*:\\s*\"([^\"]+)\"");
               if (token == null || "verified".equals(token)) {
                  token = match(result, "\"token\"\\s*:\\s*\"([^\"]+)\"");
               }
            } else if (result.contains("captcha_fail") || result.contains("\"status\": \"error\"")) {
               Log.warn("Notbot: solver failed: " + result);
               return;
            }
         }
         if (pageVerified) {
            verified = true;
            verifiedAt = System.currentTimeMillis();
            Log.info("Notbot: page verified the IP itself, join should work");
            return;
         }
         if (token == null) {
            Log.warn("Notbot: no token after timeout");
            return;
         }
         String body = "ip=" + enc(ip) + "&token=" + enc(token);
         String response = post("https://notbot.es/verified.php", body);
         Log.info("Notbot: verified response " + summary(response));
         String code = response == null ? "" : response.trim();
         if ("4".equals(code) || code.contains("success") || code.contains("\"ok\"")
               || code.contains("verified")) {
            verified = true;
            verifiedAt = System.currentTimeMillis();
            Log.info("Notbot: IP verified, joining");
         } else if ("3".equals(code)) {
            Log.warn("Notbot: token rejected (already used) — page flow decided");
         }
      } catch (Throwable failure) {
         Log.warn("Notbot verification failed: " + failure);
      } finally {
         RUNNING.set(false);
         if (!verified && ATTEMPTS.incrementAndGet() < 12) {
            Thread retry = new Thread(() -> {
               sleep(45000L);
               accept("notbot.es");
            }, "pb-notbot-retry");
            retry.setDaemon(true);
            retry.start();
         }
      }
   }

   private static String get(String url) throws Exception {
      HttpRequest request = HttpRequest.newBuilder(URI.create(url))
         .timeout(Duration.ofSeconds(30))
         .header("User-Agent", "Mozilla/5.0")
         .GET()
         .build();
      return CLIENT.send(request, HttpResponse.BodyHandlers.ofString()).body();
   }

   private static String post(String url, String body) throws Exception {
      HttpRequest request = HttpRequest.newBuilder(URI.create(url))
         .timeout(Duration.ofSeconds(30))
         .header("User-Agent", "Mozilla/5.0")
         .header("Content-Type", "application/x-www-form-urlencoded")
         .header("X-Requested-With", "XMLHttpRequest")
         .header("Referer", PAGE)
         .header("Origin", "https://cyberdevelopment.es")
         .POST(HttpRequest.BodyPublishers.ofString(body))
         .build();
      return CLIENT.send(request, HttpResponse.BodyHandlers.ofString()).body();
   }

   private static String enc(String value) {
      return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
   }

   private static String match(String text, String regex) {
      Matcher matcher = Pattern.compile(regex).matcher(text);
      return matcher.find() ? matcher.group(1) : null;
   }

   private static String summary(String body) {
      if (body == null) {
         return "null";
      }
      String trimmed = body.trim();
      if (trimmed.startsWith("<")) {
         return "HTML page (" + trimmed.length() + " bytes)";
      }
      return trimmed.length() > 160 ? trimmed.substring(0, 160) + "..." : trimmed;
   }

   private static void sleep(long millis) {
      try {
         Thread.sleep(millis);
      } catch (InterruptedException interrupted) {
         Thread.currentThread().interrupt();
      }
   }
}
