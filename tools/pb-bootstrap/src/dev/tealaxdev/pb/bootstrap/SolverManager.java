package dev.tealaxdev.pb.bootstrap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Runs PythonMagic-Solver on the panel host without root: a proot Ubuntu
 * rootfs hosts CPython, Camoufox and the solver API on port 3000.
 */
final class SolverManager {
   private static final String[] ROOTFS_URLS = {
      "https://cdimage.ubuntu.com/ubuntu-base/releases/24.04/release/ubuntu-base-24.04.2-base-amd64.tar.gz",
      "https://cdimage.ubuntu.com/ubuntu-base/releases/24.04/release/ubuntu-base-24.04.1-base-amd64.tar.gz",
      "https://cdimage.ubuntu.com/ubuntu-base/releases/22.04/release/ubuntu-base-22.04.5-base-amd64.tar.gz"
   };
   private static final String PROOT_URL = "https://proot.gitlab.io/proot/bin/proot";
   private static final String REPO_URL = "https://github.com/kagan-u/PythonMagic-Solver.git";

   private final BootstrapConfig config;
   private final Path base;
   private final Path rootfs;

   private SolverManager(BootstrapConfig config) {
      this.config = config;
      this.base = config.workDir.resolve("solver");
      this.rootfs = this.base.resolve("rootfs");
   }

   static void start(BootstrapConfig config) {
      SolverManager manager = new SolverManager(config);
      Thread thread = new Thread(manager::loop, "pb-solver");
      thread.setDaemon(true);
      thread.start();
   }

   private void loop() {
      try {
         Files.createDirectories(this.base);
         Path proot = this.proot();
         this.healRootfs();
         this.prepareRootfs();
         this.prepareSetup(proot);
         Log.info("Solver setup complete, starting API on port 3000");
      } catch (Throwable failure) {
         Log.warn("Solver setup failed: " + failure);
         return;
      }
      while (true) {
         try {
            this.runApi();
         } catch (Throwable failure) {
            Log.warn("Solver API failed: " + failure);
         }
         try {
            Thread.sleep(5000L);
         } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return;
         }
      }
   }

   private Path proot() throws IOException, InterruptedException {
      Path proot = this.config.workDir.resolve("proot");
      if (!Files.isRegularFile(proot)) {
         this.download(proot, PROOT_URL);
      }
      Process chmod = new ProcessBuilder("chmod", "+x", proot.toString()).start();
      chmod.waitFor(10, TimeUnit.SECONDS);
      return proot;
   }

   private void prepareRootfs() throws IOException, InterruptedException {
      if (Files.isRegularFile(this.rootfs.resolve("bin").resolve("bash"))) {
         return;
      }
      Files.createDirectories(this.rootfs);
      Path archive = this.base.resolve("ubuntu-base.tar.gz");
      if (!Files.isRegularFile(archive) || Files.size(archive) < 10_000_000L) {
         boolean downloaded = false;
         for (String url : ROOTFS_URLS) {
            try {
               Log.info("Solver: downloading " + url);
               this.download(archive, url);
               downloaded = true;
               break;
            } catch (Throwable failure) {
               Log.warn("Solver: rootfs download failed: " + failure);
            }
         }
         if (!downloaded) {
            throw new IOException("no rootfs downloaded");
         }
      }
      Log.info("Solver: extracting rootfs");
      Process tar = new ProcessBuilder("tar", "-xzf", archive.toString(), "-C", this.rootfs.toString())
         .redirectErrorStream(true)
         .start();
      this.pump(tar, "[solver] ");
      if (!tar.waitFor(300, TimeUnit.SECONDS)) {
         tar.destroyForcibly();
         throw new IOException("rootfs extraction timed out");
      }
   }

   /**
    * SkyMC archives servers by copying files without symlinks. A restored
    * rootfs then has no /lib, /bin or soname links, so nothing executes.
    * Detect that state and unpack a clean rootfs again.
    */
   private void healRootfs() throws IOException {
      if (!Files.isDirectory(this.rootfs)) {
         return;
      }
      Path bash = this.rootfs.resolve("bin").resolve("bash");
      Path expat = this.rootfs.resolve("usr").resolve("lib").resolve("x86_64-linux-gnu").resolve("libexpat.so.1");
      Path usrBash = this.rootfs.resolve("usr").resolve("bin").resolve("bash");
      if (!Files.isRegularFile(usrBash)) {
         return;
      }
      Log.info("Solver: runtime check bin/bash=" + Files.exists(bash)
            + " libexpat=" + Files.exists(expat));
      if (Files.isRegularFile(bash) && Files.isRegularFile(expat)) {
         return;
      }
      Log.warn("Solver: rootfs lost its symlinks during archive restore, reinstalling");
      this.deleteTree(this.rootfs);
      Files.deleteIfExists(this.base.resolve("setup.done"));
   }

   private void deleteTree(Path root) throws IOException {
      if (!Files.exists(root)) {
         return;
      }
      Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
         @Override
         public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
            Files.deleteIfExists(file);
            return FileVisitResult.CONTINUE;
         }

         @Override
         public FileVisitResult postVisitDirectory(Path dir, IOException failure) throws IOException {
            Files.deleteIfExists(dir);
            return FileVisitResult.CONTINUE;
         }
      });
   }


   private void prepareSetup(Path proot) throws IOException, InterruptedException {
      Path marker = this.base.resolve("setup.done");
      if (Files.isRegularFile(marker)) {
         return;
      }
      Path script = this.base.resolve("setup.sh");
      String content = String.join("\n",
         "#!/bin/bash",
         "set -e",
         "export DEBIAN_FRONTEND=noninteractive",
         "export XDG_CACHE_HOME=/solver/.cache",
         "mkdir -p /solver/.cache /var/lib/apt/lists/partial /var/cache/apt/archives/partial",
         "apt-get -o APT::Sandbox::User=root update",
         "apt-get -o APT::Sandbox::User=root install -y --no-install-recommends python3 python3-venv python3-pip git ca-certificates "
            + "libgtk-3-0 libasound2 libdbus-glib-1-2 libx11-xcb1 libxcomposite1 libxdamage1 libxrandr2 "
            + "libxtst6 libpango-1.0-0 libcairo2 libatk1.0-0 libatk-bridge2.0-0 libnss3 libnspr4 libxfixes3 "
            + "libxrender1 libxi6 libgbm1 libxkbcommon0 libxshmfence1 libxt6 libxmu6 libglib2.0-0",
         "mkdir -p /solver/src",
         "if [ ! -f /solver/src/api_server.py ]; then if [ -f /solver/solver-src.tar.gz ]; then tar -xzf /solver/solver-src.tar.gz -C /solver/src; else git clone --depth 1 " + REPO_URL + " /solver/src; fi; fi",
         "cd /solver/src",
         "python3 -m venv /solver/venv",
         "/solver/venv/bin/pip install --upgrade pip",
         "/solver/venv/bin/pip install -r requirements.txt",
         "sed -i 's/\"port\": 8000/\"port\": 3000/' config.json",
         "/solver/venv/bin/python -m camoufox fetch",
         "echo done > /solver/setup.done",
         ""
      );
      Files.writeString(script, content);
      Log.info("Solver: installing rootfs packages (this takes a few minutes)");
      List<String> command = new ArrayList<>();
      command.add(proot.toString());
      command.add("-r");
      command.add(this.rootfs.toString());
      command.add("-0");
      command.add("-b");
      command.add("/proc");
      command.add("-b");
      command.add("/dev");
      command.add("-b");
      command.add("/etc/resolv.conf");
      command.add("-b");
      command.add("/etc/hosts");
      command.add("-b");
      command.add(this.base.toString() + ":/solver");
      command.add("-w");
      command.add("/solver");
      command.add("/bin/bash");
      command.add("/solver/setup.sh");
      Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
      this.pump(process, "[solver] ");
      int code = process.waitFor();
      Log.info("Solver: setup exit " + code);
      if (code != 0) {
         throw new IOException("setup exit " + code);
      }
   }

   private void runApi() throws IOException, InterruptedException {
      Path proot = this.config.workDir.resolve("proot");
      List<String> command = new ArrayList<>();
      command.add(proot.toString());
      command.add("-r");
      command.add(this.rootfs.toString());
      command.add("-0");
      command.add("-b");
      command.add("/proc");
      command.add("-b");
      command.add("/dev");
      command.add("-b");
      command.add("/etc/resolv.conf");
      command.add("-b");
      command.add("/etc/hosts");
      command.add("-b");
      command.add(this.base.toString() + ":/solver");
      command.add("-w");
      command.add("/solver/src");
      String sitePackages = null;
      if (Files.isRegularFile(this.base.resolve("venv").resolve("bin").resolve("python"))) {
         command.add("/solver/venv/bin/python");
      } else {
         String interpreter = this.guestPython();
         if (interpreter == null) {
            throw new IOException("no python interpreter inside rootfs");
         }
         sitePackages = this.guestSitePackages();
         Log.warn("Solver: venv python missing, falling back to " + interpreter
               + (sitePackages == null ? "" : " (" + sitePackages + ")"));
         command.add(interpreter);
      }
      command.add("api_server.py");
      ProcessBuilder builder = new ProcessBuilder(command).redirectErrorStream(true);
      builder.environment().put("XDG_CACHE_HOME", "/solver/.cache");
      if (sitePackages != null) {
         builder.environment().put("PYTHONPATH", sitePackages);
         builder.environment().put("VIRTUAL_ENV", "/solver/venv");
      }
      Process process = builder.start();
      this.pump(process, "[solver] ");
      process.waitFor();
   }

   /**
    * The panel drops symlinks when a server is archived and restored, which
    * removes venv/bin/python. Resolve a real interpreter from the rootfs
    * instead of relying on that link.
    */
   private String guestPython() {
      for (String name : new String[]{"python3.10", "python3.11", "python3.12", "python3"}) {
         Path candidate = this.rootfs.resolve("usr").resolve("bin").resolve(name);
         if (Files.isRegularFile(candidate)) {
            return "/usr/bin/" + name;
         }
      }
      return null;
   }

   private String guestSitePackages() {
      Path lib = this.base.resolve("venv").resolve("lib");
      if (!Files.isDirectory(lib)) {
         return null;
      }
      try (DirectoryStream<Path> stream = Files.newDirectoryStream(lib, "python3*")) {
         for (Path dir : stream) {
            Path site = dir.resolve("site-packages");
            if (Files.isDirectory(site)) {
               return "/solver/venv/lib/" + dir.getFileName() + "/site-packages";
            }
         }
      } catch (IOException ignored) {
      }
      return null;
   }

   private void pump(Process process, String prefix) {
      try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
         String line;
         while ((line = reader.readLine()) != null) {
            if (line.contains("━") || line.contains("eta 0:00:00")) {
               continue;
            }
            Log.raw(prefix + line);
         }
      } catch (IOException ignored) {
      }
   }

   private void download(Path destination, String url) throws IOException, InterruptedException {
      Path temporary = destination.resolveSibling(destination.getFileName() + ".tmp");
      Files.createDirectories(destination.getParent());
      HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
      HttpRequest request = HttpRequest.newBuilder(URI.create(url)).header("User-Agent", "cnclient-pb-bootstrap").build();
      HttpResponse<Path> response = client.send(request, HttpResponse.BodyHandlers.ofFile(temporary));
      if (response.statusCode() != 200) {
         Files.deleteIfExists(temporary);
         throw new IOException("HTTP " + response.statusCode() + " for " + url);
      }
      Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
   }
}
