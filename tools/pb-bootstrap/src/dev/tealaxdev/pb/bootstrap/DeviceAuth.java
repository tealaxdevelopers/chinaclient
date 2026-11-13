package dev.tealaxdev.pb.bootstrap;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Microsoft device-code login for the proxy account.
 * Prints a code to the panel console, polls for approval, then chains
 * Xbox Live -> XSTS -> Minecraft and writes HeadlessMC's .accounts.json.
 */
final class DeviceAuth {
   private static final String CLIENT_ID = "00000000402b5328";
   private static final String SCOPE = "service::user.auth.xboxlive.com::MBI_SSL";
   private static final HttpClient CLIENT = HttpClient.newBuilder()
      .connectTimeout(Duration.ofSeconds(20))
      .build();

   private DeviceAuth() {
   }

   static boolean login(Path target) {
      try {
         String form = "client_id=" + enc(CLIENT_ID) + "&scope=" + enc(SCOPE);
         String device = postForm(
            "https://login.microsoftonline.com/consumers/oauth2/v2.0/devicecode", form);
         String userCode = first(device, "\"user_code\"\\s*:\\s*\"([^\"]+)\"");
         String deviceCode = first(device, "\"device_code\"\\s*:\\s*\"([^\"]+)\"");
         String uri = first(device, "\"verification_uri\"\\s*:\\s*\"([^\"]+)\"");
         String intervalRaw = first(device, "\"interval\"\\s*:\\s*(\\d+)");
         if (userCode == null || deviceCode == null) {
            Log.warn("Device login: cannot start (" + device + ")");
            return false;
         }
         Log.info("Device login: open " + (uri == null ? "https://microsoft.com/link" : uri));
         Log.info("Device login: enter code " + userCode);
         long interval = intervalRaw == null ? 5L : Long.parseLong(intervalRaw);

         String token = null;
         long deadline = System.currentTimeMillis() + 15L * 60L * 1000L;
         while (System.currentTimeMillis() < deadline && token == null) {
            Thread.sleep(interval * 1000L);
            String poll = postForm(
               "https://login.microsoftonline.com/consumers/oauth2/v2.0/token",
               "client_id=" + enc(CLIENT_ID)
                  + "&device_code=" + enc(deviceCode)
                  + "&grant_type=urn:ietf:params:oauth:grant-type:device_code");
            token = first(poll, "\"access_token\"\\s*:\\s*\"([^\"]+)\"");
            if (token == null) {
               String error = first(poll, "\"error\"\\s*:\\s*\"([^\"]+)\"");
               if (error != null && !error.equals("authorization_pending")
                     && !error.equals("slow_down")) {
                  Log.warn("Device login: " + error + " " + first(poll, "\"error_description\"\\s*:\\s*\"([^\"]+)\""));
                  return false;
               }
            }
         }
         if (token == null) {
            Log.warn("Device login: timed out");
            return false;
         }
         Log.info("Device login: Microsoft token acquired");

         String xbl = postJson(
            "https://user.auth.xboxlive.com/user/authenticate",
            "{\"Properties\":{\"AuthMethod\":\"RPS\",\"SiteName\":\"user.auth.xboxlive.com\","
               + "\"RpsTicket\":\"d=" + json(token) + "\"},"
               + "\"RelyingParty\":\"http://auth.xboxlive.com\",\"TokenType\":\"JWT\"}");
         String xblToken = first(xbl, "\"Token\"\\s*:\\s*\"([^\"]+)\"");
         String uhs = first(xbl, "\"uhs\"\\s*:\\s*\"([^\"]+)\"");
         if (xblToken == null || uhs == null) {
            Log.warn("Device login: Xbox auth failed (" + xbl + ")");
            return false;
         }

         String xsts = postJson(
            "https://xsts.auth.xboxlive.com/xsts/authorize",
            "{\"Properties\":{\"SandboxId\":\"RETAIL\",\"UserTokens\":[\"" + json(xblToken) + "\"]},"
               + "\"RelyingParty\":\"rp://api.minecraftservices.com/\",\"TokenType\":\"JWT\"}");
         String xstsToken = first(xsts, "\"Token\"\\s*:\\s*\"([^\"]+)\"");
         if (xstsToken == null) {
            Log.warn("Device login: XSTS failed (" + xsts + ")");
            return false;
         }

         String mc = postJson(
            "https://api.minecraftservices.com/authentication/login_with_xbox",
            "{\"identityToken\":\"XBL3.0 x=" + uhs + ";" + json(xstsToken) + "\"}");
         String mcToken = first(mc, "\"access_token\"\\s*:\\s*\"([^\"]+)\"");
         if (mcToken == null) {
            Log.warn("Device login: Minecraft auth failed (" + mc + ")");
            return false;
         }

         String profile = get("https://api.minecraftservices.com/minecraft/profile", mcToken);
         String name = first(profile, "\"name\"\\s*:\\s*\"([^\"]+)\"");
         String id = first(profile, "\"id\"\\s*:\\s*\"([^\"]+)\"");
         if (name == null || id == null) {
            Log.warn("Device login: profile failed (" + profile + ")");
            return false;
         }

         Files.createDirectories(target.getParent());
         String content = "{\n"
            + "  \"xuid\": \"" + uhs + "\",\n"
            + "  \"clientId\": \"" + CLIENT_ID + "\",\n"
            + "  \"mcProfile\": {\n"
            + "    \"name\": \"" + name + "\",\n"
            + "    \"id\": \"" + id + "\",\n"
            + "    \"accessToken\": \"" + mcToken + "\"\n"
            + "  }\n"
            + "}\n";
         Files.writeString(target, content, StandardCharsets.UTF_8);
         Log.info("Device login: account " + name + " saved");
         return true;
      } catch (Throwable failure) {
         Log.warn("Device login failed: " + failure);
         return false;
      }
   }

   private static String postForm(String url, String form) throws Exception {
      HttpRequest request = HttpRequest.newBuilder(URI.create(url))
         .timeout(Duration.ofSeconds(30))
         .header("Content-Type", "application/x-www-form-urlencoded")
         .header("User-Agent", "Mozilla/5.0")
         .POST(HttpRequest.BodyPublishers.ofString(form))
         .build();
      return CLIENT.send(request, HttpResponse.BodyHandlers.ofString()).body();
   }

   private static String postJson(String url, String body) throws Exception {
      HttpRequest request = HttpRequest.newBuilder(URI.create(url))
         .timeout(Duration.ofSeconds(30))
         .header("Content-Type", "application/json")
         .header("Accept", "application/json")
         .header("x-xbl-contract-version", "1")
         .POST(HttpRequest.BodyPublishers.ofString(body))
         .build();
      return CLIENT.send(request, HttpResponse.BodyHandlers.ofString()).body();
   }

   private static String get(String url, String token) throws Exception {
      HttpRequest request = HttpRequest.newBuilder(URI.create(url))
         .timeout(Duration.ofSeconds(30))
         .header("Authorization", "Bearer " + token)
         .header("Accept", "application/json")
         .GET()
         .build();
      return CLIENT.send(request, HttpResponse.BodyHandlers.ofString()).body();
   }

   private static String json(String value) {
      return value.replace("\\", "\\\\").replace("\"", "\\\"");
   }

   private static String enc(String value) {
      return URLEncoder.encode(value, StandardCharsets.UTF_8);
   }

   private static String first(String text, String regex) {
      Matcher matcher = Pattern.compile(regex).matcher(text == null ? "" : text);
      return matcher.find() ? matcher.group(1) : null;
   }
}
