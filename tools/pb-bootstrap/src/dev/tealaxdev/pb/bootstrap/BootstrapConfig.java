package dev.tealaxdev.pb.bootstrap;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

final class BootstrapConfig {
   final String target;
   final int port;
   final boolean status;
   final boolean statusOnly;
   final boolean offline;
   final boolean http;
   final String mode;
   final String proxyAuth;
   final String motd;
   final String memory;
   final String minecraftVersion;
   final String viaVersion;
   final String pingHost;
   final boolean probe;
   final boolean solver;
   final boolean notbot;
   final String fabricLoaderVersion;
   final String hmcJar;
   final String cnclientJar;
   final String cnclientUrl;
   final String libsUrl;
   final boolean pbServer;
   final String pbIp;
   final int pbPort;
   final String pbPassword;
   final Path workDir;
   final Path gameDir;

   private BootstrapConfig(
      String target,
      int port,
      boolean status,
      boolean statusOnly,
      boolean offline,
      boolean http,
      String mode,
      String proxyAuth,
      String motd,
      String memory,
      String minecraftVersion,
      String viaVersion,
      String pingHost,
      boolean probe,
      boolean solver,
      boolean notbot,
      String fabricLoaderVersion,
      String hmcJar,
      String cnclientJar,
      String cnclientUrl,
      String libsUrl,
      boolean pbServer,
      String pbIp,
      int pbPort,
      String pbPassword,
      Path workDir,
      Path gameDir
   ) {
      this.target = target;
      this.port = port;
      this.status = status;
      this.statusOnly = statusOnly;
      this.offline = offline;
      this.http = http;
      this.mode = mode;
      this.proxyAuth = proxyAuth;
      this.motd = motd;
      this.memory = memory;
      this.minecraftVersion = minecraftVersion;
      this.viaVersion = viaVersion;
      this.pingHost = pingHost;
      this.probe = probe;
      this.solver = solver;
      this.notbot = notbot;
      this.fabricLoaderVersion = fabricLoaderVersion;
      this.hmcJar = hmcJar;
      this.cnclientJar = cnclientJar;
      this.cnclientUrl = cnclientUrl;
      this.libsUrl = libsUrl;
      this.pbServer = pbServer;
      this.pbIp = pbIp;
      this.pbPort = pbPort;
      this.pbPassword = pbPassword;
      this.workDir = workDir;
      this.gameDir = gameDir;
   }

   static BootstrapConfig load() throws IOException {
      Properties properties = new Properties();
      Path file = Path.of("pb.properties");
      if (Files.exists(file)) {
         try (Reader reader = Files.newBufferedReader(file)) {
            properties.load(reader);
         }
      }

      String target = value(properties, "PB_TARGET", "target", "");
      target = sanitizeTarget(target);
      if (target.isBlank()) {
         throw new IllegalStateException("pb.properties icinde target=host:port eksik");
      }

      int port = Integer.parseInt(value(properties, "SERVER_PORT", "port", "25565"));
      boolean status = Boolean.parseBoolean(value(properties, "PB_STATUS", "status", "true"));
      boolean statusOnly = Boolean.parseBoolean(value(properties, "PB_STATUS_ONLY", "statusOnly", "false"));
      boolean offline = Boolean.parseBoolean(value(properties, "PB_OFFLINE", "offline", "false"));
      boolean http = Boolean.parseBoolean(value(properties, "PB_HTTP", "http", "false"));
      String mode = value(properties, "PB_MODE", "mode", "proxy").trim().toLowerCase();
      String proxyAuth = value(properties, "PB_PROXY_AUTH", "proxyAuth", "");
      String motd = value(properties, "PB_MOTD", "motd", "PingBypass backend");
      String memory = value(properties, "PB_MEMORY", "memory", "2G");
      String minecraftVersion = value(properties, "PB_MC", "minecraft", "1.21.11");
      String viaVersion = value(properties, "PB_VIA_VERSION", "viaVersion", "1.21.4");
      String pingHost = value(properties, "PB_PING_HOST", "pingHost", "");
      boolean probe = Boolean.parseBoolean(value(properties, "PB_PROBE", "probe", "false"));
      boolean solver = Boolean.parseBoolean(value(properties, "PB_SOLVER", "solver", "false"));
      boolean notbot = Boolean.parseBoolean(value(properties, "PB_NOTBOT", "notbot", "false"));
      String fabricLoaderVersion = value(properties, "PB_FABRIC_LOADER", "fabricLoader", "0.20.1");
      String hmcJar = value(properties, "PB_HMC_JAR", "hmcJar", "headlessmc.jar");
      String cnclientJar = value(properties, "PB_CNCLIENT_JAR", "cnclientJar", "cnclient-fabric-2.4.5.jar");
      String cnclientUrl = value(properties, "PB_CNCLIENT_URL", "cnclientUrl", "");
      String libsUrl = value(properties, "PB_LIBS_URL", "libsUrl", "");
      boolean pbServer = Boolean.parseBoolean(value(properties, "PB_SERVER", "pbServer", "false"));
      String pbIp = value(properties, "PB_IP", "pbIp", "0.0.0.0");
      int pbPort = Integer.parseInt(value(properties, "PB_PROXY_PORT", "pbPort", String.valueOf(port)));
      String pbPassword = value(properties, "PB_PASSWORD", "pbPassword", "");
      Path workDir = Path.of(System.getProperty("user.dir")).toAbsolutePath();
      Path gameDir = resolveGameDir(workDir, properties);

      return new BootstrapConfig(
         target,
         port,
         status,
         statusOnly,
         offline,
         http,
         mode,
         proxyAuth,
         motd,
         memory,
         minecraftVersion,
         viaVersion,
         pingHost,
         probe,
         solver,
         notbot,
         fabricLoaderVersion,
         hmcJar,
         cnclientJar,
         cnclientUrl,
         libsUrl,
         pbServer,
         pbIp,
         pbPort,
         pbPassword,
         workDir,
         gameDir
      );
   }

   private static String sanitizeTarget(String value) {
      String result = value.trim();
      while (result.startsWith("target=")) {
         result = result.substring("target=".length()).trim();
      }
      if (result.length() >= 2 && result.startsWith("\"") && result.endsWith("\"")) {
         result = result.substring(1, result.length() - 1).trim();
      }
      return result;
   }

   private static Path resolveGameDir(Path workDir, Properties properties) {      String configured = properties.getProperty("gameDir");
      if (configured != null && !configured.isBlank()) {
         return workDir.resolve(configured.trim()).normalize();
      }
      String os = System.getProperty("os.name", "").toLowerCase();
      if (os.contains("win")) {
         String appData = System.getenv("APPDATA");
         if (appData != null && !appData.isBlank()) {
            return Path.of(appData, ".minecraft");
         }
      }
      String userHome = System.getProperty("user.home", "");
      if (!userHome.isBlank()) {
         Path home = Path.of(userHome);
         if (!home.equals(Path.of("/")) && Files.isWritable(home)) {
            return home.resolve(".minecraft");
         }
      }
      return workDir.resolve(".minecraft");
   }

   String launchId() {
      return "fabric-loader-" + this.fabricLoaderVersion + "-" + this.minecraftVersion;
   }

   Path gameDir() {
      return this.gameDir;
   }

   Path modsDir() {
      return this.gameDir().resolve("mods");
   }

   String host() {
      int separator = this.target.lastIndexOf(':');
      if (separator > 0 && separator < this.target.length() - 1) {
         return this.target.substring(0, separator);
      }
      return this.target;
   }

   String targetPort() {
      int separator = this.target.lastIndexOf(':');
      if (separator > 0 && separator < this.target.length() - 1) {
         return this.target.substring(separator + 1);
      }
      return "25565";
   }

   private static String value(Properties properties, String environment, String key, String fallback) {
      String envValue = System.getenv(environment);
      if (envValue != null && !envValue.isBlank()) {
         return envValue.trim();
      }
      String propertyValue = properties.getProperty(key);
      if (propertyValue != null && !propertyValue.isBlank()) {
         return propertyValue.trim();
      }
      return fallback;
   }
}
