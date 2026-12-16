package dev.tealaxdev.china.pb;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Configuration for the PingBypass server mode.
 *
 * <p>System properties win over the file so the bootstrap can pass values
 * through the JVM command line without touching the config file.</p>
 */
public final class PbConfig {
   private static final PbConfig INSTANCE = new PbConfig();
   private final Properties properties = new Properties();
   private boolean loaded;

   private PbConfig() {
   }

   public static PbConfig get() {
      return INSTANCE;
   }

   public synchronized void load() {
      if (this.loaded) {
         return;
      }
      Path path = Path.of("config", "pingbypass.properties");
      if (Files.isRegularFile(path)) {
         try (InputStream input = Files.newInputStream(path)) {
            // Parse into a fresh instance so a failed read cannot leave the
            // shared properties half-populated.
            Properties readProperties = new Properties();
            readProperties.load(input);
            this.properties.putAll(readProperties);
         } catch (IOException failure) {
            dev.tealaxdev.china.client.CNClient.LOGGER.warn("Could not read pingbypass.properties", failure);
            // Keep loaded=false so a later call retries instead of silently
            // running with defaults for the rest of the session.
            return;
         }
      }
      this.loaded = true;
   }

   private String value(String key, String fallback) {
      String system = System.getProperty(key);
      if (system != null && !system.isBlank()) {
         return system;
      }
      return this.properties.getProperty(key, fallback);
   }

   public boolean isServer() {
      return Boolean.parseBoolean(this.value("pb.server", "false"));
   }

   public String ip() {
      return this.value("pb.ip", "0.0.0.0");
   }

   public int port() {
      try {
         int port = Integer.parseInt(this.value("pb.port", "25565"));
         return port >= 1 && port <= 65535 ? port : 25565;
      } catch (NumberFormatException invalid) {
         return 25565;
      }
   }

   public String password() {
      return this.value("pb.password", "");
   }

   public String target() {
      return this.value("pb.target", "");
   }

   public boolean noPassword() {
      return Boolean.parseBoolean(this.value("pb.no.password", "false"));
   }

   public int compressionThreshold() {
      try {
         int threshold = Integer.parseInt(this.value("pb.compression.threshold", "256"));
         return threshold >= -1 ? threshold : 256;
      } catch (NumberFormatException invalid) {
         return 256;
      }
   }

   public boolean replyToStatus() {
      return Boolean.parseBoolean(this.value("pb.reply.status", "true"));
   }
}
