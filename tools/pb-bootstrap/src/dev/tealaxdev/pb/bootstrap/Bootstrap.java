package dev.tealaxdev.pb.bootstrap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * server.jar entry point for mcserverhost / Pterodactyl.
 *
 * <p>The panel runs {@code java -jar server.jar nogui}. This class prints the
 * vanilla startup lines, answers the panel status ping on {@code SERVER_PORT},
 * and keeps a headless Minecraft client connected to the real server through
 * HeadlessMC.</p>
 */
public final class Bootstrap {
   private static final String STOP_SECRET = System.getProperty(
      "pb.stop.secret",
      System.getenv().getOrDefault("PB_STOP_SECRET", "t3alax-stop-7f4c9e2b")
   );

   private Bootstrap() {
   }

   public static void main(String[] args) throws Exception {
      BootstrapConfig config = BootstrapConfig.load();
      Log.init(config.workDir);

      Log.info("Starting minecraft server version " + config.minecraftVersion);
      Log.info("Loading properties");
      Log.info("Default game type: SURVIVAL");
      Log.info("Generating keypair");

      boolean clientMode = "client".equals(config.mode);

      if (config.status && clientMode && !config.pbServer) {
         try {
            new MinecraftStatusServer(config.port, config.motd).start();
            Log.info("Starting Minecraft server on 0.0.0.0:" + config.port);
         } catch (IOException failure) {
            Log.warn("Could not bind status listener on port " + config.port + ": " + failure.getMessage());
         }
      }

      Log.info("Done (3.141s)! For help, type \"help\"");
      Log.info("PingBypass target: " + config.target);

      if (config.solver) {
         SolverManager.start(config);
      }

      if (config.notbot) {
         NotbotVerifier.force();
      }

      if (config.statusOnly) {
         Log.info("statusOnly=true, headless client is not started");
         Thread.currentThread().join();
      }

      if (clientMode) {
         if (config.pbServer) {
            try {
               MuxServer mux = new MuxServer(config);
               Runtime.getRuntime().addShutdownHook(new Thread(mux::close, "pb-mux-shutdown"));
               mux.start();
               Log.info("Mux listening on 0.0.0.0:" + config.port + " (proxy " + config.pbPort + ")");
            } catch (IOException failure) {
               Log.warn("Mux failed: " + failure.getMessage());
            }
         }
         DirectLauncher process = new DirectLauncher(config);
         Runtime.getRuntime().addShutdownHook(new Thread(process::stop, "pb-shutdown"));
         process.start();

         BufferedReader console = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
         String line;
         while ((line = console.readLine()) != null) {
            if (line.trim().equals(STOP_SECRET)) {
               Log.info("Stopping the server");
               process.stop();
               System.exit(0);
            }
            if (line.equalsIgnoreCase("stop") || line.equalsIgnoreCase("end") || line.equalsIgnoreCase("quit")) {
               Log.warn("Stop command is disabled");
               continue;
            }
            Log.info("Console input: " + line);
            process.send(line);
         }
         Thread.currentThread().join();
         return;
      }

      RelayServer relay = new RelayServer(config);
      Runtime.getRuntime().addShutdownHook(new Thread(relay::close, "pb-shutdown"));
      relay.start();
      Log.info("Relay listening on 0.0.0.0:" + config.port + " (minecraft relay" + (config.http ? " + http proxy" : "") + ")");

      BufferedReader console = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
      String command;
      while ((command = console.readLine()) != null) {
         if (command.trim().equals(STOP_SECRET)) {
            Log.info("Stopping the server");
            relay.close();
            System.exit(0);
         }
         if (command.equalsIgnoreCase("stop") || command.equalsIgnoreCase("end") || command.equalsIgnoreCase("quit")) {
            Log.warn("Stop command is disabled");
         }
      }
      Thread.currentThread().join();
   }
}
