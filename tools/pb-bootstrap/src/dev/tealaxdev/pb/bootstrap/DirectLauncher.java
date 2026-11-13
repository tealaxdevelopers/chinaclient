package dev.tealaxdev.pb.bootstrap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Launches the Fabric client straight from its version files. The session comes
 * from the proxy account in HeadlessMC/auth/.accounts.json, so every player who
 * enables PingBypass joins the target as that same account, cracked or not.
 */
final class DirectLauncher {
   private static final String AGENT_URL =
      "https://github.com/headlesshq/headlessmc/releases/download/2.10.0/headlessmc-lwjgl-2.10.0-no-asm.jar";
   private static final String AGENT_JAR = "headlessmc-lwjgl.jar";
   private static final String SPECIFICS_URL =
      "https://github.com/headlesshq/hmc-specifics/releases/download/1.21.11-2.5.0/hmc-specifics-1.21.11-fabric-2.5.0.jar";
   private static final String OPTIMIZATIONS_URL =
      "https://github.com/headlesshq/hmc-optimizations/releases/download/1.21.11-0.4.0/hmc-optimizations-1.21.11-fabric-0.4.0.jar";
   private static final String FABRIC_API_URL =
      "https://cdn.modrinth.com/data/P7dR8mSH/versions/6qAuTtLR/fabric-api-0.141.6%2B1.21.11.jar";

   private final BootstrapConfig config;
   private volatile Process process;
   private volatile boolean running;
   private volatile long lastOutput = System.currentTimeMillis();
   private BufferedWriter stdin;

   DirectLauncher(BootstrapConfig config) {
      this.config = config;
   }

   void start() {
      this.running = true;
      Thread thread = new Thread(this::loop, "pb-direct");
      thread.setDaemon(false);
      thread.start();
   }

   void stop() {
      this.running = false;
      Process current = this.process;
      if (current == null) {
         return;
      }
      current.descendants().forEach(ProcessHandle::destroy);
      current.destroy();
      try {
         if (!current.waitFor(10, TimeUnit.SECONDS)) {
            current.destroyForcibly();
         }
      } catch (InterruptedException interrupted) {
         Thread.currentThread().interrupt();
         current.destroyForcibly();
      }
   }

   void send(String command) {
      synchronized (this) {
         if (this.stdin == null) {
            return;
         }
         try {
            this.stdin.write(command);
            this.stdin.newLine();
            this.stdin.flush();
         } catch (IOException ignored) {
         }
      }
   }

   private void loop() {
      while (this.running) {
         try {
            this.runOnce();
         } catch (Throwable failure) {
            Log.warn("Direct client failed: " + failure);
         }
         if (!this.running) {
            return;
         }
         Log.info("Headless client exited, restarting in 5 seconds");
         try {
            Thread.sleep(5000L);
         } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return;
         }
      }
   }

   private void runOnce() throws Exception {
      this.prepare();
      this.ensureClientJar();
      this.ensureOptions();
      this.ensureViaVersion();
      this.measureTarget();
      if (this.config.probe) {
         this.probe();
      }
      Path agent = this.agent();
      List<String> jars = this.classpath();
      if (!jars.contains(agent.toString())) {
         jars.add(agent.toString());
      }
      Account account = this.account();
      List<String> command = new ArrayList<>();
      command.add(this.javaBinary());
      command.add("-Xmx" + this.config.memory);
      command.add("-Xss1M");
      command.add("-Djava.awt.headless=true");
      command.add("-Dcnclient.headless=true");
      command.add("-Dhmc.lwjgl.no.awt=true");
      command.add("-Dhmc.lwjgl.screenwidth=854");
      command.add("-Dhmc.lwjgl.screenheight=480");
      command.add("-Dhmc.lwjgl.fullscreen=false");
      command.add("-Dhmc.lwjgl.refreshrate=60");
      command.add("-Dhmc.lwjgl.update_sleep=16");
      if (this.config.pbServer) {
         command.add("-Dpb.server=true");
         command.add("-Dpb.ip=" + this.config.pbIp);
         command.add("-Dpb.port=" + this.config.pbPort);
         command.add("-Dpb.target=" + this.config.target);
         if (this.config.pbPassword == null || this.config.pbPassword.isBlank()) {
            command.add("-Dpb.no.password=true");
         } else {
            command.add("-Dpb.password=" + this.config.pbPassword);
         }
      }
      command.add("-javaagent:" + agent);
      command.add("-cp");
      command.add(String.join(File.pathSeparator, jars));
      command.add("net.fabricmc.loader.impl.launch.knot.KnotClient");
      command.addAll(this.gameArguments(account));

      ProcessBuilder builder = new ProcessBuilder(command);
      builder.directory(this.config.gameDir().toFile());
      builder.redirectErrorStream(true);
      builder.environment().remove("JAVA_TOOL_OPTIONS");
      builder.environment().remove("DISPLAY");
      Log.info("Direct client: " + jars.size() + " jars, account " + account.name + ", target " + this.config.target);
      Process current = builder.start();
      this.process = current;
      synchronized (this) {
         this.stdin = new BufferedWriter(new OutputStreamWriter(current.getOutputStream(), StandardCharsets.UTF_8));
      }
      this.lastOutput = System.currentTimeMillis();
      Thread reader = new Thread(() -> this.pump(current), "pb-direct-output");
      reader.setDaemon(true);
      reader.start();
      Thread watchdog = new Thread(() -> this.watch(current), "pb-direct-watchdog");
      watchdog.setDaemon(true);
      watchdog.start();
      int code = current.waitFor();
      synchronized (this) {
         this.stdin = null;
      }
      Log.info("Minecraft exited with code " + code);
      this.reportCrash();
   }

   private void pump(Process current) {
      try (BufferedReader reader = new BufferedReader(new InputStreamReader(current.getInputStream(), StandardCharsets.UTF_8))) {
         String line;
         while ((line = reader.readLine()) != null) {
            this.lastOutput = System.currentTimeMillis();
            Log.raw(line);
            ChatLog.accept(line);
            NotbotVerifier.accept(line);
         }
      } catch (IOException ignored) {
      }
   }

   private void reportCrash() {
      try {
         Path directory = this.config.gameDir().resolve("crash-reports");
         if (!Files.isDirectory(directory)) {
            return;
         }
         Path newest = null;
         long newestTime = 0L;
         try (var stream = Files.list(directory)) {
            for (Path path : stream.filter(path -> path.toString().endsWith(".txt")).toList()) {
               long time = Files.getLastModifiedTime(path).toMillis();
               if (time > newestTime) {
                  newestTime = time;
                  newest = path;
               }
            }
         }
         if (newest == null || System.currentTimeMillis() - newestTime > 300000L) {
            return;
         }
         Log.warn("Crash report: " + newest.getFileName());
         try (var lines = Files.lines(newest)) {
            lines.limit(80L).forEach(line -> Log.raw("[crash] " + line));
         }
      } catch (Throwable failure) {
         Log.warn("Crash report read failed: " + failure);
      }
   }

   private void watch(Process current) {
      while (current.isAlive() && this.running) {
         try {
            Thread.sleep(30000L);
         } catch (InterruptedException interrupted) {
            return;
         }
         if (!current.isAlive()) {
            return;
         }
         if (System.currentTimeMillis() - this.lastOutput < 90000L) {
            continue;
         }
         Log.warn("No client output for " + (System.currentTimeMillis() - this.lastOutput) / 1000L + "s, dumping threads");
         this.dumpThreads(current);
         try {
            Thread.sleep(120000L);
         } catch (InterruptedException interrupted) {
            return;
         }
      }
   }

   private void dumpThreads(Process current) {
      try {
         String executable = System.getProperty("os.name", "").toLowerCase().contains("win") ? "jcmd.exe" : "jcmd";
         Path jcmd = Path.of(System.getProperty("java.home"), "bin", executable);
         ProcessBuilder builder = new ProcessBuilder(jcmd.toString(), String.valueOf(current.pid()), "Thread.print");
         builder.redirectErrorStream(true);
         Process dump = builder.start();
         try (BufferedReader reader = new BufferedReader(new InputStreamReader(dump.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
               Log.raw("[dump] " + line);
            }
         }
         dump.waitFor(20, TimeUnit.SECONDS);
      } catch (Throwable failure) {
         Log.warn("Thread dump failed: " + failure);
      }
   }

   private List<String> gameArguments(Account account) throws IOException {
      List<String> args = new ArrayList<>();
      args.add("--username");
      args.add(account.name);
      args.add("--uuid");
      args.add(account.uuid);
      args.add("--accessToken");
      args.add(account.token);
      args.add("--clientId");
      args.add(account.clientId);
      args.add("--xuid");
      args.add(account.xuid);
      args.add("--userType");
      args.add("msa");
      args.add("--version");
      args.add(this.config.launchId());
      args.add("--versionType");
      args.add("release");
      args.add("--gameDir");
      args.add(this.config.gameDir().toString());
      args.add("--assetsDir");
      args.add(this.config.gameDir().resolve("assets").toString());
      args.add("--assetIndex");
      args.add(this.assetIndex());
      args.add("--width");
      args.add("854");
      args.add("--height");
      args.add("480");
      return args;
   }

   private String assetIndex() throws IOException {
      Path vanilla = this.config.gameDir().resolve("versions")
         .resolve(this.config.minecraftVersion)
         .resolve(this.config.minecraftVersion + ".json");
      if (!Files.isRegularFile(vanilla)) {
         return "29";
      }
      String text = Files.readString(vanilla);
      String id = first(text, "\"assetIndex\"\\s*:\\s*\\{[^}]*?\"id\"\\s*:\\s*\"([^\"]+)\"");
      if (id == null) {
         id = first(text, "\"assets\"\\s*:\\s*\"([^\"]+)\"");
      }
      return id == null ? "29" : id;
   }

   private List<String> classpath() throws IOException {
      Path versions = this.config.gameDir().resolve("versions");
      Path profile = versions.resolve(this.config.launchId()).resolve(this.config.launchId() + ".json");
      if (!Files.isRegularFile(profile)) {
         throw new IOException("Fabric profile missing: " + profile);
      }
      Set<String> jars = new LinkedHashSet<>();
      this.collectLibraries(profile, jars);
      String parent = first(Files.readString(profile), "\"inheritsFrom\"\\s*:\\s*\"([^\"]+)\"");
      if (parent != null) {
         Path parentJson = versions.resolve(parent).resolve(parent + ".json");
         if (Files.isRegularFile(parentJson)) {
            this.collectLibraries(parentJson, jars);
         }
      }
      Path client = this.clientJar();
      if (Files.isRegularFile(client)) {
         jars.add(client.toString());
      }
      Path asm = this.config.gameDir().resolve("libraries").resolve("org").resolve("ow2").resolve("asm");
      if (Files.isDirectory(asm)) {
         try (var walk = Files.walk(asm)) {
            walk.filter(path -> path.toString().endsWith(".jar")).sorted().forEach(path -> jars.add(path.toString()));
         }
      }
      return new ArrayList<>(jars);
   }

   private void collectLibraries(Path json, Set<String> jars) throws IOException {
      String text = Files.readString(json);
      Path root = this.config.gameDir().resolve("libraries");
      Matcher names = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]+)\"").matcher(text);
      while (names.find()) {
         String path = mavenPath(names.group(1));
         if (path != null) {
            Path jar = root.resolve(path);
            if (Files.isRegularFile(jar)) {
               jars.add(jar.toString());
            }
         }
      }
      Matcher paths = Pattern.compile("\"path\"\\s*:\\s*\"([^\"]+\\.jar)\"").matcher(text);
      while (paths.find()) {
         Path jar = root.resolve(paths.group(1).replace('/', File.separatorChar));
         if (Files.isRegularFile(jar)) {
            jars.add(jar.toString());
         }
      }
   }

   private static String mavenPath(String coordinate) {
      String[] parts = coordinate.split(":");
      if (parts.length < 3) {
         return null;
      }
      String group = parts[0].replace('.', '/');
      String artifact = parts[1];
      String version = parts[2];
      String classifier = null;
      String extension = "jar";
      if (parts.length == 4) {
         if (parts[3].equals("jar") || parts[3].equals("zip")) {
            extension = parts[3];
         } else {
            classifier = parts[3];
         }
      } else if (parts.length >= 5) {
         extension = parts[3];
         classifier = parts[4];
      }
      String file = artifact + "-" + version + (classifier == null ? "" : "-" + classifier) + "." + extension;
      return group + "/" + artifact + "/" + version + "/" + file;
   }

   private Account account() {
      String name = null;
      String uuid = null;
      String token = null;
      String xuid = "";
      String clientId = "";
      Path file = this.config.workDir.resolve("HeadlessMC").resolve("auth").resolve(".accounts.json");
      boolean missing;
      try {
         missing = !Files.isRegularFile(file) || Files.size(file) < 20L;
      } catch (IOException failure) {
         missing = true;
      }
      if (missing) {
         Log.info("Proxy account missing, starting device login");
         DeviceAuth.login(file);
      }
      if (Files.isRegularFile(file)) {
         try {
            String text = Files.readString(file);
            int profile = text.indexOf("\"mcProfile\"");
            String region = profile < 0 ? text : text.substring(profile);
            name = first(region, "\"name\"\\s*:\\s*\"([^\"]+)\"");
            uuid = first(region, "\"id\"\\s*:\\s*\"([^\"]+)\"");
            token = first(region, "\"accessToken\"\\s*:\\s*\"([^\"]+)\"");
            xuid = first(text, "\"xuid\"\\s*:\\s*\"([^\"]+)\"");
            clientId = first(text, "\"clientId\"\\s*:\\s*\"([^\"]+)\"");
         } catch (IOException failure) {
            Log.warn("Cannot read proxy account: " + failure.getMessage());
         }
      }
      if (name == null || name.isBlank()) {
         name = "PingBypass";
      }
      if (uuid == null || uuid.isBlank()) {
         uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8)).toString();
      }
      if (token == null) {
         token = "0";
      }
      return new Account(name, uuid, token, xuid == null ? "" : xuid, clientId == null ? "" : clientId);
   }

   private void ensureClientJar() throws IOException {
      Path jar = this.clientJar();
      if (Files.isRegularFile(jar) && Files.size(jar) > 1_000_000L) {
         return;
      }
      Path vanilla = this.config.gameDir().resolve("versions")
         .resolve(this.config.minecraftVersion)
         .resolve(this.config.minecraftVersion + ".json");
      if (!Files.isRegularFile(vanilla)) {
         throw new IOException("Vanilla version json missing: " + vanilla);
      }
      String url = first(Files.readString(vanilla), "\"client\"\\s*:\\s*\\{[^}]*?\"url\"\\s*:\\s*\"([^\"]+)\"");
      if (url == null) {
         throw new IOException("No client download url in " + vanilla);
      }
      this.download(jar, url);
      if (!Files.isRegularFile(jar) || Files.size(jar) <= 1_000_000L) {
         throw new IOException("Client jar download failed: " + jar);
      }
   }

   private Path clientJar() {
      return this.config.gameDir().resolve("versions")
         .resolve(this.config.minecraftVersion)
         .resolve(this.config.minecraftVersion + ".jar");
   }

   private void probe() {
      String[] commands = {
         "uname -a",
         "cat /etc/os-release",
         "python3 --version; which python3; pip3 --version",
         "which Xvfb; which apt-get; which curl",
         "id; df -h / | tail -1",
         "ls /usr/lib/x86_64-linux-gnu 2>/dev/null | grep -E 'libgtk-3|libasound|libdbus' | head -5",
         "which tar; which dpkg-deb; which gzip; which xz",
         "ls -ld /server/solver/rootfs /server/solver/rootfs/var /server/solver/rootfs/var/lib /server/solver/rootfs/var/lib/apt /server/solver/rootfs/var/lib/dpkg",
         "touch /server/solver/rootfs/var/lib/apt/probe_write && echo HOST_WRITE_OK || echo HOST_WRITE_FAIL",
         "/server/proot -R /server/solver/rootfs -0 /bin/sh -c 'id; touch /var/lib/apt/proot_write && echo PROOT_WRITE_OK || echo PROOT_WRITE_FAIL; ls -ld /var/lib/apt'",
         "curl -L --max-time 60 -o /server/proot https://proot.gitlab.io/proot/bin/proot && chmod +x /server/proot && /server/proot -0 /bin/echo PROOT_OK; /server/proot --version 2>&1 | head -3"
      };
      for (String command : commands) {
         Log.info("PROBE: " + command);
         try {
            ProcessBuilder builder = new ProcessBuilder("/bin/sh", "-c", command);
            builder.redirectErrorStream(true);
            Process process = builder.start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
               String line;
               while ((line = reader.readLine()) != null) {
                  Log.raw("[probe] " + line);
               }
            }
            process.waitFor(15, TimeUnit.SECONDS);
         } catch (Throwable failure) {
            Log.warn("PROBE failed: " + failure);
         }
      }
   }

   private void measureTarget() {
      String spec = this.config.pingHost == null ? "" : this.config.pingHost.trim();
      if (spec.isBlank()) {
         return;
      }
      int colon = spec.lastIndexOf(':');
      String host = colon > 0 ? spec.substring(0, colon) : spec;
      int port = 25565;
      if (colon > 0) {
         try {
            port = Integer.parseInt(spec.substring(colon + 1));
         } catch (NumberFormatException ignored) {
         }
      }
      try (java.net.Socket socket = new java.net.Socket()) {
         long start = System.nanoTime();
         socket.connect(new java.net.InetSocketAddress(host, port), 5000);
         long elapsed = (System.nanoTime() - start) / 1_000_000L;
         Log.info("Target " + host + ":" + port + " TCP RTT " + elapsed + " ms");
      } catch (Throwable failure) {
         Log.warn("Target ping failed: " + failure);
      }
   }

   private void ensureOptions() throws IOException {
      Path file = this.config.gameDir().resolve("options.txt");
      java.util.Map<String, String> wanted = new java.util.LinkedHashMap<>();
      wanted.put("onboardAccessibility", "false");
      wanted.put("skipMultiplayerWarning", "true");
      wanted.put("pauseOnLostFocus", "false");
      wanted.put("maxFps", "60");
      List<String> lines = Files.isRegularFile(file) ? new ArrayList<>(Files.readAllLines(file)) : new ArrayList<>();
      Set<String> written = new java.util.HashSet<>();
      for (int index = 0; index < lines.size(); index++) {
         String line = lines.get(index);
         int colon = line.indexOf(':');
         if (colon <= 0) {
            continue;
         }
         String key = line.substring(0, colon);
         String value = wanted.get(key);
         if (value != null) {
            lines.set(index, key + ":" + value);
            written.add(key);
         }
      }
      for (java.util.Map.Entry<String, String> entry : wanted.entrySet()) {
         if (!written.contains(entry.getKey())) {
            lines.add(entry.getKey() + ":" + entry.getValue());
         }
      }
      Files.write(file, lines);
   }

   private void ensureViaVersion() throws IOException {
      String version = this.config.viaVersion == null ? "" : this.config.viaVersion.trim();
      if (version.isBlank()) {
         return;
      }
      Path file = this.config.gameDir().resolve("config").resolve("viafabricplus").resolve("settings.json");
      Files.createDirectories(file.getParent());
      if (Files.isRegularFile(file)) {
         String text = Files.readString(file);
         String updated = text.replaceAll("(\"selected-protocol-version\"\\s*:\\s*\")[^\"]*(\")", "$1" + version + "$2");
         if (!updated.equals(text)) {
            Files.writeString(file, updated);
         }
         return;
      }
      Files.writeString(file, "{\n  \"selected-protocol-version\": \"" + version + "\"\n}\n");
   }

   private Path agent() {
      Path jar = this.config.workDir.resolve(AGENT_JAR);
      if (!Files.isRegularFile(jar)) {
         this.download(jar, AGENT_URL);
      }
      return jar;
   }

   private String javaBinary() {
      String executable = System.getProperty("os.name", "").toLowerCase().contains("win") ? "java.exe" : "java";
      return Path.of(System.getProperty("java.home"), "bin", executable).toString();
   }

   private void prepare() throws IOException {
      this.mergeParts();
      this.patchCnclient();
      Path mods = Files.createDirectories(this.config.modsDir());
      Path cnclient = this.config.workDir.resolve(this.config.cnclientJar);
      if (Files.isRegularFile(cnclient)) {
         Files.copy(cnclient, mods.resolve(cnclient.getFileName().toString()), StandardCopyOption.REPLACE_EXISTING);
      } else {
         Log.warn("Missing " + this.config.cnclientJar + " in " + this.config.workDir);
      }
      this.download(mods.resolve("hmc-specifics-1.21.11-fabric-2.5.0.jar"), SPECIFICS_URL);
      this.download(mods.resolve("hmc-optimizations-1.21.11-fabric-0.4.0.jar"), OPTIMIZATIONS_URL);
      this.download(mods.resolve("fabric-api-0.141.6+1.21.11.jar"), FABRIC_API_URL);
   }

   private void mergeParts() throws IOException {
      Path target = this.config.workDir.resolve(this.config.cnclientJar);
      List<Path> parts;
      try (var stream = Files.list(this.config.workDir)) {
         parts = stream.filter(path -> path.getFileName().toString().startsWith("cnclient.part")).sorted().toList();
      }
      if (parts.isEmpty()) {
         return;
      }
      try (java.io.OutputStream output = Files.newOutputStream(target)) {
         for (Path part : parts) {
            Files.copy(part, output);
         }
      }
      Log.info("Merged " + parts.size() + " cnclient parts into " + target.getFileName());
   }

   private void patchCnclient() throws IOException {
      Path target = this.config.workDir.resolve(this.config.cnclientJar);
      Path bundle = this.config.workDir.resolve("patch.zip");
      if (!Files.isRegularFile(target) || !Files.isRegularFile(bundle)) {
         return;
      }
      java.util.Map<String, Path> patches = new java.util.LinkedHashMap<>();
      Path unpacked = this.config.workDir.resolve("patch-tmp");
      deleteTree(unpacked);
      try (ZipInputStream input = new ZipInputStream(Files.newInputStream(bundle))) {
         ZipEntry entry;
         while ((entry = input.getNextEntry()) != null) {
            String name = entry.getName().replace('\\', '/');
            if (entry.isDirectory() || name.contains("..") || name.startsWith("/")) {
               continue;
            }
            Path destination = unpacked.resolve(name);
            Files.createDirectories(destination.getParent());
            Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
         }
      }
      try (var stream = Files.walk(unpacked)) {
         stream.filter(Files::isRegularFile).forEach(path ->
            patches.put(unpacked.relativize(path).toString().replace('\\', '/'), path));
      }
      if (patches.isEmpty()) {
         return;
      }
      Path temporary = this.config.workDir.resolve("cnclient-patched.jar");
      try (
         ZipInputStream input = new ZipInputStream(Files.newInputStream(target));
         ZipOutputStream output = new ZipOutputStream(Files.newOutputStream(temporary))
      ) {
         java.util.Set<String> written = new java.util.HashSet<>();
         ZipEntry entry;
         while ((entry = input.getNextEntry()) != null) {
            output.putNextEntry(new ZipEntry(entry.getName()));
            written.add(entry.getName());
            Path replacement = patches.get(entry.getName());
            if (replacement != null) {
               Files.copy(replacement, output);
            } else {
               input.transferTo(output);
            }
            output.closeEntry();
         }
         for (java.util.Map.Entry<String, Path> patch : patches.entrySet()) {
            if (written.contains(patch.getKey())) {
               continue;
            }
            output.putNextEntry(new ZipEntry(patch.getKey()));
            Files.copy(patch.getValue(), output);
            output.closeEntry();
         }
      }
      Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
      Log.info("Patched " + patches.size() + " class(es) in " + target.getFileName());
   }

   private static void deleteTree(Path root) throws IOException {
      if (!Files.exists(root)) {
         return;
      }
      try (var stream = Files.walk(root)) {
         stream.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
            try {
               Files.deleteIfExists(path);
            } catch (IOException ignored) {
            }
         });
      }
   }

   private void download(Path destination, String url) {
      if (Files.exists(destination)) {
         return;
      }
      Path temporary = destination.resolveSibling(destination.getFileName() + ".tmp");
      try {
         Files.createDirectories(destination.getParent());
         Log.info("Downloading " + destination.getFileName());
         HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
         HttpRequest request = HttpRequest.newBuilder(URI.create(url)).header("User-Agent", "cnclient-pb-bootstrap").build();
         HttpResponse<Path> response = client.send(request, HttpResponse.BodyHandlers.ofFile(temporary));
         if (response.statusCode() != 200) {
            throw new IOException("HTTP " + response.statusCode());
         }
         Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
      } catch (Throwable failure) {
         try {
            Files.deleteIfExists(temporary);
         } catch (IOException ignored) {
         }
         Log.warn("Download failed for " + destination.getFileName() + ": " + failure.getMessage());
      }
   }

   private static String first(String text, String regex) {
      Matcher matcher = Pattern.compile(regex).matcher(text);
      return matcher.find() ? matcher.group(1) : null;
   }

   private record Account(String name, String uuid, String token, String xuid, String clientId) {
   }
}
