package dev.tealaxdev.china.client.utils;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.CNClient;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Locale;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;

/**
 * Crash hook that hands the report to a separate short-lived Java process
 * ({@link CrashReporterMain}), which posts it to the collector. The child owns
 * the network work, so a crash during shutdown still has a chance to deliver,
 * and a normal process kill (which never reaches a CrashReport) sends nothing.
 *
 * <p>Configuration lives in {@code cnclient-fabric/crash-reporter.properties}:
 * <pre>
 * server=https://your-collector.example/report  # empty disables reporting
 * token=shared-secret                          # optional, must match the collector
 * includeMods=true                             # attach the mod list
 * </pre>
 * Without a file the client reports to the China Client collector.
 */
public final class CrashReporter implements ClientAccess {
   private static final AtomicBoolean STARTED = new AtomicBoolean();
   private static final int MAX_DETAILS_LENGTH = 50_000;
   private static final String CONFIG_FILE = "crash-reporter.properties";
   /** Every player's crash reaches the China Client collector unless overridden. */
   private static final String DEFAULT_COLLECTOR_URL = "https://china-client-report.onrender.com/report";

   private CrashReporter() {
   }

   public static void capture(String details) {
      if (details == null || details.isEmpty()) {
         return;
      }
      // Only triage-relevant lines: no chat, player list, world or session
      // data ever leaves the client.
      String filteredDetails = CrashDetailsFilter.filter(details);
      if (filteredDetails.isEmpty()) {
         return;
      }
      // CrashReport.preload() builds a template report before the game exists;
      // skip it without burning STARTED. A real pre-bootstrap failure (e.g. a
      // Fabric loader uncaught exception shown in its error dialog) carries
      // an exception headline and is still reported.
      if (Minecraft.getInstance() == null && !CrashDetailsFilter.hasExceptionHeadline(filteredDetails)) {
         return;
      }
      if (!STARTED.compareAndSet(false, true)) {
         return;
      }
      Properties config = loadConfig();
      // Default: report to the China Client collector. `server=` (empty value)
      // in crash-reporter.properties disables reporting.
      String server = config.getProperty("server", DEFAULT_COLLECTOR_URL).trim();
      if (server.isEmpty()) {
         return;
      }
      URI destination;
      try {
         destination = URI.create(server);
      } catch (IllegalArgumentException invalidUrl) {
         logger.warn("Crash reporter has an invalid collector URL; skipping.");
         return;
      }
      String scheme = destination.getScheme();
      if (destination.getHost() == null
         || !("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme))) {
         logger.warn("Crash reporter needs an http(s) collector URL; skipping.");
         return;
      }

      Properties payload = new Properties();
      payload.setProperty("url", destination.toString());
      String token = config.getProperty("token", "").trim();
      if (!token.isEmpty()) {
         payload.setProperty("token", token);
      }
      boolean includeMods = Boolean.parseBoolean(config.getProperty("includeMods", "true"));
      String body;
      try {
         body = buildBody(filteredDetails, includeMods).toString();
      } catch (RuntimeException buildFailure) {
         logger.warn("Could not build the crash report body ({})", buildFailure.getClass().getSimpleName());
         return;
      }
      payload.setProperty("body", body);

      try {
         Path payloadFile = Files.createTempFile("cnclient-crash-", ".properties");
         try {
            try (OutputStream output = Files.newOutputStream(payloadFile)) {
               payload.store(output, null);
            }
            spawnReporter(payloadFile);
            // The child process deletes the payload after reading it; only a
            // failed spawn must clean it up here or the temp file leaks.
            payloadFile = null;
         } finally {
            if (payloadFile != null) {
               try {
                  Files.deleteIfExists(payloadFile);
               } catch (IOException ignoredCleanupFailure) {
               }
            }
         }
      } catch (IOException | RuntimeException failure) {
         logger.warn("Could not start the crash reporter process ({})", failure.getClass().getSimpleName());
      }
   }

   /**
    * Captures uncaught exceptions on any thread (including Fabric loader
    * launch failures surfaced in its error dialog) and forwards them through
    * the normal crash pipeline. The previously registered handler still runs
    * afterwards, so default behaviour (dialog, log output) is unchanged.
    */
   public static void installUncaughtHandler() {
      Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
      Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
         try {
            capture(formatThrowable(throwable));
         } catch (Throwable ignoredReportingFailure) {
            // Reporting must never mask the original crash.
         }
         if (previous != null) {
            previous.uncaughtException(thread, throwable);
         }
      });
   }

   private static String formatThrowable(Throwable throwable) {
      StringWriter writer = new StringWriter();
      throwable.printStackTrace(new PrintWriter(writer));
      return writer.toString();
   }

   private static Properties loadConfig() {
      Properties properties = new Properties();
      Path configFile = FabricLoader.getInstance()
         .getGameDir()
         .resolve("cnclient-fabric")
         .resolve(CONFIG_FILE);
      if (Files.isRegularFile(configFile)) {
         try (InputStream input = Files.newInputStream(configFile)) {
            properties.load(input);
         } catch (IOException failure) {
            logger.warn("Could not read {}", CONFIG_FILE, failure);
         }
      }
      return properties;
   }

   private static void spawnReporter(Path payloadFile) throws IOException {
      String javaHome = System.getProperty("java.home", "");
      boolean windows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
      Path javaBinary = javaHome.isEmpty()
         ? Path.of(windows ? "java.exe" : "java")
         : Path.of(javaHome, "bin", windows ? "java.exe" : "java");
      String executable = Files.isExecutable(javaBinary) ? javaBinary.toString() : (windows ? "java.exe" : "java");
      // The child only needs this mod jar (or classes dir) plus the JDK, so the
      // huge game classpath is not inherited.
      ProcessBuilder builder = new ProcessBuilder(
         executable,
         "-cp", ownClassPath(),
         CrashReporterMain.class.getName(),
         payloadFile.toString()
      );
      builder.redirectErrorStream(true);
      builder.redirectOutput(ProcessBuilder.Redirect.DISCARD);
      builder.start();
   }

   private static String ownClassPath() {
      try {
         var source = CrashReporterMain.class.getProtectionDomain().getCodeSource();
         if (source != null && source.getLocation() != null) {
            return Path.of(source.getLocation().toURI()).toString();
         }
      } catch (Exception ignoredLocationFailure) {
      }
      return System.getProperty("java.class.path", "");
   }

   private static JsonObject buildBody(String details, boolean includeMods) {
      JsonObject body = new JsonObject();
      body.addProperty("timestamp", Instant.now().toString());
      body.addProperty("clientVersion", CNClient.VERSION);
      body.addProperty(
         "minecraftVersion",
         FabricLoader.getInstance()
            .getModContainer("minecraft")
            .map(container -> container.getMetadata().getVersion().getFriendlyString())
            .orElse("unknown")
      );
      Minecraft minecraft = Minecraft.getInstance();
      // Pre-bootstrap reports are built before the game instance exists.
      User user = minecraft == null ? null : minecraft.getUser();
      body.addProperty("username", user == null ? "" : user.getName());
      body.addProperty("os", System.getProperty("os.name", "") + " " + System.getProperty("os.version", ""));
      body.addProperty("java", System.getProperty("java.version", ""));
      body.addProperty(
         "details",
         details.length() > MAX_DETAILS_LENGTH ? details.substring(0, MAX_DETAILS_LENGTH) : details
      );
      if (includeMods) {
         JsonArray mods = new JsonArray();
         for (ModContainer mod : FabricLoader.getInstance().getAllMods()) {
            mods.add(mod.getMetadata().getId() + " " + mod.getMetadata().getVersion().getFriendlyString());
         }
         body.add("mods", mods);
      }
      return body;
   }
}
