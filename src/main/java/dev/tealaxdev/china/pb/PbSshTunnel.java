package dev.tealaxdev.china.pb;

import dev.tealaxdev.china.client.CNClient;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the SSH local forward used by the PC side of the PingBypass.
 *
 * <p>The proxy on the VDS binds loopback only, so the player's client cannot
 * reach it directly. This class keeps an
 * {@code ssh -N -L <local>:127.0.0.1:<remote>} process alive and exposes the
 * last lines of its output so a failed tunnel can be explained instead of
 * silently staying closed.</p>
 */
public final class PbSshTunnel {
   private static final int MAX_OUTPUT_LINES = 20;
   private static final Object LOCK = new Object();
   private static final ArrayDeque<String> OUTPUT = new ArrayDeque<>();
   private static Process process;

   private PbSshTunnel() {
   }

   /**
    * Starts the tunnel if it is not running yet.
    *
    * @param host SSH host of the VDS
    * @param sshPort SSH port of the VDS
    * @param user SSH user of the VDS
    * @param keyPath optional private key path, blank uses the ssh defaults
    * @param localPort local port the game connects to
    * @param remotePort loopback port of the proxy on the VDS
    * @return true when the tunnel process is alive
    */
   public static boolean ensure(
      String host,
      int sshPort,
      String user,
      String keyPath,
      int localPort,
      int remotePort
   ) {
      synchronized (LOCK) {
         if (isAlive()) {
            return true;
         }
         stopLocked();
         if (host == null || host.isBlank() || user == null || user.isBlank()) {
            CNClient.LOGGER.warn("PingBypass SSH: host or user is empty, tunnel not started");
            return false;
         }
         if (sshPort < 1 || sshPort > 65535 || localPort < 1 || localPort > 65535 || remotePort < 1 || remotePort > 65535) {
            CNClient.LOGGER.warn("PingBypass SSH: invalid port, tunnel not started");
            return false;
         }
         List<String> command = new ArrayList<>();
         command.add("ssh");
         command.add("-N");
         command.add("-o");
         command.add("ExitOnForwardFailure=yes");
         // BatchMode: never wait for a password prompt the game cannot show.
         command.add("-o");
         command.add("BatchMode=yes");
         command.add("-o");
         command.add("ConnectTimeout=10");
         command.add("-o");
         command.add("ServerAliveInterval=30");
         command.add("-o");
         command.add("ServerAliveCountMax=3");
         command.add("-o");
         command.add("StrictHostKeyChecking=accept-new");
         command.add("-p");
         command.add(Integer.toString(sshPort));
         if (keyPath != null && !keyPath.isBlank()) {
            command.add("-i");
            command.add(keyPath.trim());
         }
         command.add("-L");
         command.add("127.0.0.1:" + localPort + ":127.0.0.1:" + remotePort);
         command.add(user.trim() + "@" + host.trim());
         OUTPUT.clear();
         try {
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectErrorStream(true);
            process = builder.start();
         } catch (IOException failure) {
            CNClient.LOGGER.warn("PingBypass SSH: could not start ssh", failure);
            process = null;
            return false;
         }
         Thread reader = new Thread(PbSshTunnel::pump, "pb-ssh-output");
         reader.setDaemon(true);
         reader.start();
         try {
            // ssh exits immediately on a bad key or a refused forward; give it
            // a moment so the caller learns the real result.
            Thread.sleep(500L);
         } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
         }
         if (!isAlive()) {
            CNClient.LOGGER.warn("PingBypass SSH: tunnel closed immediately: {}", lastOutputLocked());
            return false;
         }
         CNClient.LOGGER.info(
            "PingBypass SSH: tunnel 127.0.0.1:{} -> VDS 127.0.0.1:{} via {}@{}:{}",
            localPort,
            remotePort,
            user.trim(),
            host.trim(),
            sshPort
         );
         return true;
      }
   }

   private static boolean isAlive() {
      return process != null && process.isAlive();
   }

   private static void pump() {
      Process current;
      synchronized (LOCK) {
         current = process;
      }
      if (current == null) {
         return;
      }
      try (BufferedReader reader = new BufferedReader(
         new InputStreamReader(current.getInputStream(), StandardCharsets.UTF_8)
      )) {
         String line;
         while ((line = reader.readLine()) != null) {
            synchronized (LOCK) {
               if (OUTPUT.size() >= MAX_OUTPUT_LINES) {
                  OUTPUT.removeFirst();
               }
               OUTPUT.addLast(line);
            }
            CNClient.LOGGER.info("PingBypass SSH: {}", line);
         }
      } catch (IOException ignored) {
         // The process died; ensure() reports it through isAlive().
      }
   }

   private static String lastOutputLocked() {
      return OUTPUT.isEmpty() ? "" : String.join(" | ", OUTPUT);
   }

   /** Last lines printed by the ssh process, for error messages. */
   public static String lastOutput() {
      synchronized (LOCK) {
         return lastOutputLocked();
      }
   }

   public static boolean isRunning() {
      synchronized (LOCK) {
         return isAlive();
      }
   }

   public static void stop() {
      synchronized (LOCK) {
         stopLocked();
      }
   }

   private static void stopLocked() {
      if (process == null) {
         return;
      }
      if (process.isAlive()) {
         CNClient.LOGGER.info("PingBypass SSH: closing tunnel");
         process.destroy();
      }
      process = null;
   }
}
