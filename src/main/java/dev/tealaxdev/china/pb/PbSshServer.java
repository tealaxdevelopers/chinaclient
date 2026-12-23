package dev.tealaxdev.china.pb;

import dev.tealaxdev.china.client.CNClient;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import org.apache.sshd.common.config.keys.AuthorizedKeyEntry;
import org.apache.sshd.common.config.keys.KeyUtils;
import org.apache.sshd.common.config.keys.PublicKeyEntryResolver;
import org.apache.sshd.common.io.nio2.Nio2ServiceFactoryFactory;
import org.apache.sshd.common.session.Session;
import org.apache.sshd.common.util.net.SshdSocketAddress;
import org.apache.sshd.core.CoreModuleProperties;
import org.apache.sshd.server.SshServer;
import org.apache.sshd.server.auth.password.PasswordAuthenticator;
import org.apache.sshd.server.auth.pubkey.PublickeyAuthenticator;
import org.apache.sshd.server.forward.ForwardingFilter;
import org.apache.sshd.server.forward.TcpForwardingFilter;
import org.apache.sshd.server.keyprovider.SimpleGeneratorHostKeyProvider;
import org.apache.sshd.server.session.ServerSession;

/**
 * Embedded SSH gate for the PingBypass server side ("exploiter-ssh-server").
 *
 * <p>Instead of relying on the host's sshd, the proxy can open its own SSH
 * listener: the player forwards a local port over SSH ({@code ssh -N -L}) and
 * the forwarded channel lands on the local Minecraft listener. That makes the
 * proxy usable on hosts where only {@code server.jar} plus a properties file
 * are deployed.</p>
 *
 * <p>The gate is deliberately narrow: no shell, no exec, no SFTP and no
 * agent/X11/remote forwarding. The only thing it accepts is a local
 * (direct-tcpip) forward to the configured proxy listener, so the external
 * door is no wider than the plain loopback bind.</p>
 */
public final class PbSshServer {
   private static volatile PbSshServer instance;
   private final PbConfig config = PbConfig.get();
   private SshServer server;
   private String password = "";
   private List<AuthorizedKeyEntry> authorizedKeys = List.of();

   private PbSshServer() {
   }

   public static synchronized void startIfConfigured() {
      PbConfig.get().load();
      if (!PbConfig.get().sshServer() || instance != null) {
         return;
      }
      PbSshServer gate = new PbSshServer();
      instance = gate;
      try {
         gate.start();
      } catch (Throwable failure) {
         gate.stop();
         instance = null;
         CNClient.LOGGER.warn("PingBypass SSH gate failed to start", failure);
      }
   }

   public static boolean isRunning() {
      PbSshServer current = instance;
      return current != null && current.server != null && current.server.isStarted();
   }

   private synchronized void start() throws IOException, GeneralSecurityException {
      Path hostKey = Path.of(this.config.sshServerHostKey());
      if (hostKey.getParent() != null) {
         Files.createDirectories(hostKey.getParent());
      }
      SimpleGeneratorHostKeyProvider keyProvider = new SimpleGeneratorHostKeyProvider(hostKey);
      keyProvider.setAlgorithm("RSA");
      keyProvider.setKeySize(3072);
      // A silently regenerated host key would break every known_hosts entry.
      keyProvider.setOverwriteAllowed(false);

      this.password = this.config.sshServerPassword();
      Path authorizedKeysPath = Path.of(this.config.sshServerAuthorizedKeys());
      this.authorizedKeys = Files.isRegularFile(authorizedKeysPath)
         ? AuthorizedKeyEntry.readAuthorizedKeys(authorizedKeysPath)
         : List.of();
      if (this.password.isBlank() && this.authorizedKeys.isEmpty()) {
         throw new IllegalStateException(
            "PingBypass SSH gate needs a password (pb.ssh.server.password or pb.password) or authorized keys in "
               + authorizedKeysPath
         );
      }

      SshServer sshd = SshServer.setUpDefaultServer();
      // Explicit NIO2 factory: the ServiceLoader lookup can miss the service
      // file when the library is loaded from a nested jar.
      sshd.setIoServiceFactoryFactory(new Nio2ServiceFactoryFactory());
      sshd.setHost(this.config.sshServerIp());
      sshd.setPort(this.config.sshServerPort());
      sshd.setKeyPairProvider(keyProvider);
      sshd.setSubsystemFactories(Collections.emptyList());
      sshd.setPasswordAuthenticator(this::authenticatePassword);
      sshd.setPublickeyAuthenticator(this::authenticatePublicKey);
      sshd.setForwardingFilter(new GateForwardingFilter());
      // No interactive channel at all: this is a jump host, not a shell.
      sshd.setShellFactory(channel -> {
         throw new IOException("PingBypass SSH gate does not provide a shell");
      });
      sshd.setCommandFactory((channel, command) -> {
         throw new IOException("PingBypass SSH gate does not execute commands");
      });
      CoreModuleProperties.AUTH_TIMEOUT.set(sshd, Duration.ofSeconds(30));
      CoreModuleProperties.IDLE_TIMEOUT.set(sshd, Duration.ofHours(1));
      CoreModuleProperties.MAX_AUTH_REQUESTS.set(sshd, 3);

      sshd.start();
      this.server = sshd;
      if (!PbServer.isRunning()) {
         CNClient.LOGGER.warn(
            "PingBypass SSH gate is enabled but the proxy listener is not running; forwards will fail to connect"
         );
      }
      CNClient.LOGGER.info(
         "PingBypass SSH gate listening on {}:{} (forward-only to {}:{})",
         this.config.sshServerIp(),
         this.config.sshServerPort(),
         this.config.ip(),
         this.config.port()
      );
   }

   private boolean authenticatePassword(String username, String given, ServerSession session) {
      String expected = this.password;
      boolean accepted = !expected.isBlank()
         && given != null
         // Constant time: equals() leaks the matching prefix length.
         && MessageDigest.isEqual(
            expected.getBytes(StandardCharsets.UTF_8),
            given.getBytes(StandardCharsets.UTF_8)
         );
      this.logAuth(accepted, "password", username, session);
      return accepted;
   }

   private boolean authenticatePublicKey(String username, PublicKey key, ServerSession session) {
      for (AuthorizedKeyEntry entry : this.authorizedKeys) {
         try {
            PublicKey authorized = entry.resolvePublicKey(session, PublicKeyEntryResolver.IGNORING);
            if (authorized != null && KeyUtils.compareKeys(authorized, key)) {
               this.logAuth(true, "public key", username, session);
               return true;
            }
         } catch (IOException | GeneralSecurityException failure) {
            CNClient.LOGGER.warn("PingBypass SSH gate: could not parse an authorized key", failure);
         }
      }
      this.logAuth(false, "public key", username, session);
      return false;
   }

   private void logAuth(boolean accepted, String method, String username, ServerSession session) {
      if (accepted) {
         CNClient.LOGGER.info(
            "PingBypass SSH gate: {} login accepted for {} from {}", method, username, session.getRemoteAddress()
         );
      } else {
         CNClient.LOGGER.warn(
            "PingBypass SSH gate: {} login rejected for {} from {}", method, username, session.getRemoteAddress()
         );
      }
   }

   private static boolean isLoopback(String host) {
      String address = host.trim();
      return address.equals("127.0.0.1")
         || address.equals("localhost")
         || address.equals("::1")
         || address.equals("0:0:0:0:0:0:0:1");
   }

   /** True when the forward target is the local proxy listener. */
   private static boolean isListenerTarget(String host, int port) {
      if (port != PbConfig.get().port()) {
         return false;
      }
      String listener = PbConfig.get().ip().trim();
      if (host == null) {
         return false;
      }
      if (host.equalsIgnoreCase(listener)) {
         return true;
      }
      boolean wildcard = listener.equals("0.0.0.0")
         || listener.equals("::")
         || listener.equals("0:0:0:0:0:0:0:0");
      return wildcard && isLoopback(host);
   }

   private final class GateForwardingFilter implements ForwardingFilter {
      @Override
      public boolean canForwardAgent(Session session, String requestType) {
         return false;
      }

      @Override
      public boolean canForwardX11(Session session, String requestType) {
         return false;
      }

      @Override
      public boolean canListen(SshdSocketAddress address, Session session) {
         CNClient.LOGGER.warn(
            "PingBypass SSH gate: refused remote forwarding to {} from {}", address, session
         );
         return false;
      }

      @Override
      public boolean canConnect(TcpForwardingFilter.Type type, SshdSocketAddress address, Session session) {
         if (type != TcpForwardingFilter.Type.Direct || address == null) {
            return false;
         }
         boolean allowed = isListenerTarget(address.getHostName(), address.getPort());
         if (!allowed) {
            CNClient.LOGGER.warn(
               "PingBypass SSH gate: refused forward to {} from {}", address, session
            );
         }
         return allowed;
      }
   }

   public synchronized void stop() {
      SshServer current = this.server;
      this.server = null;
      if (current != null) {
         try {
            current.stop(true);
         } catch (IOException failure) {
            CNClient.LOGGER.warn("PingBypass SSH gate did not stop cleanly", failure);
         }
      }
   }

   /** Closes the gate and its NIO2 threads at client shutdown. */
   public static void stopIfRunning() {
      PbSshServer current = instance;
      if (current != null) {
         instance = null;
         current.stop();
      }
   }
}
