package dev.tealaxdev.pb.bootstrap;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One public port for both jobs: modern clients go to the local PingBypass
 * proxy (the headless client's bridge), older clients are relayed straight
 * to the target server. Protocol is read from the first Minecraft handshake.
 */
final class MuxServer {
   private static final int MAX_CONNECTIONS = 128;
   private static final int MODERN_PROTOCOL = 766; // 1.20.5+

   private final BootstrapConfig config;
   private final ServerSocket server;
   private final AtomicInteger connections = new AtomicInteger();
   private volatile Endpoint cachedRelay;
   private volatile long cachedRelayAt;

   private record Endpoint(String host, int port) {
   }

   MuxServer(BootstrapConfig config) throws IOException {
      this.config = config;
      this.server = new ServerSocket();
      this.server.setReuseAddress(true);
      this.server.bind(new InetSocketAddress(config.port), 64);
   }

   void start() {
      Thread thread = new Thread(this::acceptLoop, "pb-mux");
      thread.setDaemon(false);
      thread.start();
   }

   void close() {
      try {
         this.server.close();
      } catch (IOException ignored) {
      }
   }

   private void acceptLoop() {
      while (!this.server.isClosed()) {
         try {
            Socket client = this.server.accept();
            if (this.connections.incrementAndGet() > MAX_CONNECTIONS) {
               this.connections.decrementAndGet();
               client.close();
               continue;
            }
            Thread handler = new Thread(() -> {
               try {
                  this.handle(client);
               } finally {
                  this.connections.decrementAndGet();
               }
            }, "pb-mux-conn");
            handler.setDaemon(true);
            handler.start();
         } catch (IOException ignored) {
         }
      }
   }

   private void handle(Socket client) {
      Socket target = null;
      try {
         client.setTcpNoDelay(true);
         client.setSoTimeout(5000);
         BufferedInputStream input = new BufferedInputStream(client.getInputStream());
         DataInputStream data = new DataInputStream(input);
         int length = VarInts.read(data);
         if (length <= 0 || length > 4096) {
            client.close();
            return;
         }
         byte[] payload = new byte[length];
         data.readFully(payload);
         DataInputStream body = new DataInputStream(new ByteArrayInputStream(payload));
         if (VarInts.read(body) != 0) {
            client.close();
            return;
         }
         int protocol = VarInts.read(body);
         VarInts.readString(body);
         body.readUnsignedShort();
         int nextState = VarInts.read(body);

         boolean proxied = nextState == 2 && protocol >= MODERN_PROTOCOL;
         Endpoint relay = proxied ? null : this.relayEndpoint();
         target = proxied
            ? new Socket("127.0.0.1", this.config.pbPort)
            : new Socket(relay.host(), relay.port());
         target.setTcpNoDelay(true);
         OutputStream output = target.getOutputStream();
         if (proxied) {
            VarInts.write(output, length);
            output.write(payload);
         } else {
            ByteArrayOutputStream handshakeBody = new ByteArrayOutputStream();
            DataOutputStream handshake = new DataOutputStream(handshakeBody);
            VarInts.write(handshake, 0);
            VarInts.write(handshake, protocol);
            VarInts.writeString(handshake, this.config.host());
            handshake.writeShort(relay.port());
            VarInts.write(handshake, nextState);
            handshake.flush();
            VarInts.write(output, handshakeBody.size());
            output.write(handshakeBody.toByteArray());
         }
         output.flush();
         client.setSoTimeout(0);
         Log.info("Mux " + (proxied ? "proxy" : "relay") + " "
            + client.getRemoteSocketAddress() + " protocol=" + protocol);
         this.pipeBoth(client, input, target);
      } catch (Throwable failure) {
         closeQuietly(client);
         closeQuietly(target);
      }
   }

   private Endpoint relayEndpoint() {
      long now = System.currentTimeMillis();
      Endpoint cached = this.cachedRelay;
      if (cached != null && now - this.cachedRelayAt < 300_000L) {
         return cached;
      }
      String host = this.config.host();
      int port = Integer.parseInt(this.config.targetPort());
      String[] srv = this.resolveSrv("_minecraft._tcp." + host);
      if (srv != null) {
         host = srv[0];
         port = Integer.parseInt(srv[1]);
         Log.info("Mux SRV " + this.config.host() + " -> " + host + ":" + port);
      }
      Endpoint endpoint = new Endpoint(host, port);
      this.cachedRelay = endpoint;
      this.cachedRelayAt = now;
      return endpoint;
   }

   private String[] resolveSrv(String name) {
      try {
         String body = this.doh(name, "SRV");
         Matcher matcher = Pattern.compile("\"data\"\\s*:\\s*\"\\d+\\s+\\d+\\s+(\\d+)\\s+([a-zA-Z0-9._-]+)\\.?\"")
            .matcher(body);
         if (matcher.find()) {
            return new String[]{matcher.group(2), matcher.group(1)};
         }
      } catch (Exception failure) {
         Log.warn("Mux SRV failed: " + failure.getMessage());
      }
      return null;
   }

   private String doh(String name, String type) throws Exception {
      HttpClient client = HttpClient.newHttpClient();
      HttpRequest request = HttpRequest.newBuilder(
         URI.create("https://cloudflare-dns.com/dns-query?name=" + name + "&type=" + type))
         .header("accept", "application/dns-json")
         .build();
      return client.send(request, HttpResponse.BodyHandlers.ofString()).body();
   }

   private void pipeBoth(Socket client, InputStream clientInput, Socket target) {
      InputStream targetInput;
      try {
         targetInput = target.getInputStream();
      } catch (IOException failure) {
         closeQuietly(client);
         closeQuietly(target);
         return;
      }
      Thread upstream = new Thread(() -> pump(clientInput, target), "pb-mux-up");
      Thread downstream = new Thread(() -> pump(targetInput, client), "pb-mux-down");
      upstream.setDaemon(true);
      downstream.setDaemon(true);
      upstream.start();
      downstream.start();
      try {
         upstream.join();
         downstream.join();
      } catch (InterruptedException interrupted) {
         Thread.currentThread().interrupt();
      }
      closeQuietly(client);
      closeQuietly(target);
   }

   private static void pump(InputStream source, Socket destination) {
      byte[] buffer = new byte[16384];
      try {
         OutputStream output = destination.getOutputStream();
         int read;
         while ((read = source.read(buffer)) >= 0) {
            output.write(buffer, 0, read);
            output.flush();
         }
         destination.shutdownOutput();
      } catch (IOException ignored) {
      }
   }

   private static void closeQuietly(Socket socket) {
      if (socket == null) {
         return;
      }
      try {
         socket.close();
      } catch (IOException ignored) {
      }
   }
}
