package dev.tealaxdev.pb.bootstrap;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Single-port relay: Minecraft traffic is piped byte-for-byte to the target,
 * HTTP requests are served as a CONNECT proxy. The panel exposes one port, so
 * both protocols share it and are told apart by their first bytes.
 */
final class RelayServer {
   private static final byte[][] HTTP_PREFIXES = {
      "GET ".getBytes(StandardCharsets.US_ASCII),
      "POST".getBytes(StandardCharsets.US_ASCII),
      "HEAD".getBytes(StandardCharsets.US_ASCII),
      "PUT ".getBytes(StandardCharsets.US_ASCII),
      "DELE".getBytes(StandardCharsets.US_ASCII),
      "OPTI".getBytes(StandardCharsets.US_ASCII),
      "CONN".getBytes(StandardCharsets.US_ASCII),
      "PATC".getBytes(StandardCharsets.US_ASCII)
   };
   private static final int MAX_CONNECTIONS = 128;
   private static final int SNIFF_TIMEOUT_MS = 5000;
   private static final long RESOLVE_TTL_MS = 300_000L;

   private final BootstrapConfig config;
   private final ServerSocket server;
   private final AtomicInteger connections = new AtomicInteger();
   private volatile java.util.List<Endpoint> cachedEndpoints;
   private volatile long cachedAt;

   RelayServer(BootstrapConfig config) throws IOException {
      this.config = config;
      if (config.http && (config.proxyAuth == null || config.proxyAuth.isBlank())) {
         Log.warn("HTTP proxy is enabled without proxyAuth; this port can be used as an open proxy");
      }
      this.server = new ServerSocket();
      this.server.setReuseAddress(true);
      this.server.bind(new InetSocketAddress(config.port), 64);
   }

   void start() {
      Thread thread = new Thread(this::acceptLoop, "pb-relay");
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
               closeQuietly(client);
               continue;
            }
            Thread handler = new Thread(() -> {
               try {
                  this.handle(client);
               } finally {
                  this.connections.decrementAndGet();
               }
            }, "pb-conn");
            handler.setDaemon(true);
            handler.start();
         } catch (IOException ignored) {
         }
      }
   }

   private void handle(Socket client) {
      try {
         client.setTcpNoDelay(true);
         client.setSoTimeout(SNIFF_TIMEOUT_MS);
         BufferedInputStream input = new BufferedInputStream(client.getInputStream());
         if (!this.config.http || !looksLikeHttp(input)) {
            client.setSoTimeout(0);
            this.handleMinecraft(client, input);
            return;
         }
         client.setSoTimeout(15000);
         this.handleHttp(client, input);
      } catch (IOException failure) {
         closeQuietly(client);
      }
   }

   private static boolean looksLikeHttp(BufferedInputStream input) throws IOException {
      input.mark(8);
      byte[] head = new byte[4];
      int read = 0;
      while (read < head.length) {
         int count = input.read(head, read, head.length - read);
         if (count < 0) {
            break;
         }
         read += count;
      }
      input.reset();
      if (read < head.length) {
         return false;
      }
      for (byte[] prefix : HTTP_PREFIXES) {
         if (head[0] == prefix[0] && head[1] == prefix[1] && head[2] == prefix[2] && head[3] == prefix[3]) {
            return true;
         }
      }
      return false;
   }

   private void handleMinecraft(Socket client, InputStream input) throws IOException {
      DataInputStream data = new DataInputStream(input);
      int length = VarInts.read(data);
      if (length <= 0 || length > 4096) {
         closeQuietly(client);
         return;
      }
      byte[] payload = new byte[length];
      data.readFully(payload);
      DataInputStream body = new DataInputStream(new java.io.ByteArrayInputStream(payload));
      int packetId = VarInts.read(body);
      if (packetId != 0) {
         closeQuietly(client);
         return;
      }
      int protocol = VarInts.read(body);
      VarInts.readString(body);
      body.readUnsignedShort();
      int nextState = VarInts.read(body);

      if (nextState == 1) {
         this.answerStatus(client, data, protocol);
         return;
      }

      Socket target = this.connectTarget();
      if (target == null) {
         closeQuietly(client);
         return;
      }
      OutputStream targetOutput = target.getOutputStream();
      java.io.ByteArrayOutputStream handshakeBody = new java.io.ByteArrayOutputStream();
      java.io.DataOutputStream handshakeData = new java.io.DataOutputStream(handshakeBody);
      VarInts.write(handshakeData, 0x00);
      VarInts.write(handshakeData, protocol);
      VarInts.writeString(handshakeData, this.config.host());
      handshakeData.writeShort(Integer.parseInt(this.config.targetPort()));
      VarInts.write(handshakeData, nextState);
      handshakeData.flush();
      java.io.ByteArrayOutputStream handshake = new java.io.ByteArrayOutputStream();
      VarInts.write(handshake, handshakeBody.size());
      handshake.write(handshakeBody.toByteArray());
      targetOutput.write(handshake.toByteArray());
      targetOutput.flush();
      Log.info("Relay " + client.getRemoteSocketAddress() + " -> " + this.config.target);
      pipe(client, input, target, "relay " + client.getRemoteSocketAddress());
   }

   private Socket connectTarget() {
      java.util.List<Endpoint> endpoints = this.resolveTarget();
      IOException last = null;
      for (Endpoint endpoint : endpoints) {
         Socket socket = new Socket();
         try {
            socket.setTcpNoDelay(true);
            socket.connect(new InetSocketAddress(endpoint.address(), endpoint.port()), 5000);
            Log.info("Target " + this.config.host() + " via " + endpoint.address().getHostAddress() + ":" + endpoint.port());
            return socket;
         } catch (IOException failure) {
            last = failure;
            Log.warn("Target " + endpoint.address().getHostAddress() + ":" + endpoint.port() + " failed: " + failure.getMessage());
            closeQuietly(socket);
         }
      }
      if (last != null) {
         Log.warn("Target connect failed: " + last.getMessage());
      }
      return null;
   }

   private record Endpoint(java.net.InetAddress address, int port) {
   }

   private java.util.List<Endpoint> resolveTarget() {
      java.util.List<Endpoint> cached = this.cachedEndpoints;
      if (cached != null && !cached.isEmpty() && System.currentTimeMillis() - this.cachedAt < RESOLVE_TTL_MS) {
         return cached;
      }
      java.util.List<Endpoint> result = new java.util.ArrayList<>();
      int port = Integer.parseInt(this.config.targetPort());

      String[] srv = this.resolveSrv("_minecraft._tcp." + this.config.host());
      if (srv != null) {
         Log.info("SRV " + this.config.host() + " -> " + srv[0] + ":" + srv[1]);
         for (java.net.InetAddress address : this.resolveA(srv[0])) {
            result.add(new Endpoint(address, Integer.parseInt(srv[1])));
         }
         if (!result.isEmpty()) {
            this.storeEndpoints(result);
            return result;
         }
      }

      for (java.net.InetAddress address : this.resolveA(this.config.host())) {
         result.add(new Endpoint(address, port));
      }
      this.storeEndpoints(result);
      return result;
   }

   private void storeEndpoints(java.util.List<Endpoint> result) {
      this.cachedEndpoints = java.util.List.copyOf(result);
      this.cachedAt = System.currentTimeMillis();
   }

   private java.util.List<java.net.InetAddress> resolveA(String host) {
      java.util.List<java.net.InetAddress> result = new java.util.ArrayList<>();
      try {
         String body = this.doh(host, "A");
         java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\"data\"\\s*:\\s*\"([0-9.]+)\"")
            .matcher(body);
         while (matcher.find()) {
            String value = matcher.group(1);
            if (isUsable(value)) {
               result.add(java.net.InetAddress.getByName(value));
            }
         }
      } catch (Exception failure) {
         Log.warn("DoH resolve failed: " + failure.getMessage());
      }
      if (!result.isEmpty()) {
         return result;
      }
      try {
         for (java.net.InetAddress address : java.net.InetAddress.getAllByName(host)) {
            if (address instanceof java.net.Inet4Address && isUsable(address.getHostAddress())) {
               result.add(address);
            }
         }
      } catch (IOException ignored) {
      }
      return result;
   }

   private String[] resolveSrv(String name) {
      try {
         String body = this.doh(name, "SRV");
         java.util.regex.Matcher matcher = java.util.regex.Pattern.compile(
            "\"data\"\\s*:\\s*\"\\d+\\s+\\d+\\s+(\\d+)\\s+([a-zA-Z0-9._-]+)\\.?\"")
            .matcher(body);
         if (matcher.find()) {
            return new String[]{matcher.group(2), matcher.group(1)};
         }
      } catch (Exception failure) {
         Log.warn("SRV resolve failed: " + failure.getMessage());
      }
      return null;
   }

   private String doh(String name, String type) throws IOException, InterruptedException {
      java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
      java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder(
         java.net.URI.create("https://cloudflare-dns.com/dns-query?name=" + name + "&type=" + type))
         .header("accept", "application/dns-json")
         .build();
      return client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString()).body();
   }

   private static boolean isUsable(String address) {
      int lastDot = address.lastIndexOf('.');
      if (lastDot < 0) {
         return false;
      }
      try {
         int last = Integer.parseInt(address.substring(lastDot + 1));
         return last != 0 && last != 255;
      } catch (NumberFormatException invalid) {
         return false;
      }
   }

   private void answerStatus(Socket client, DataInputStream data, int protocol) {
      try {
         client.setSoTimeout(5000);
         try {
            VarInts.read(data);
            VarInts.read(data);
         } catch (IOException ignored) {
         }

         String json = "{\"version\":{\"name\":\"PingBypass\",\"protocol\":" + protocol + "},"
            + "\"players\":{\"max\":0,\"online\":0},"
            + "\"description\":{\"text\":\"" + this.config.motd.replace("\\", "\\\\").replace("\"", "\\\"") + "\"}}";
         java.io.ByteArrayOutputStream packet = new java.io.ByteArrayOutputStream();
         VarInts.write(packet, 0x00);
         VarInts.writeString(packet, json);
         OutputStream output = client.getOutputStream();
         VarInts.write(output, packet.size());
         output.write(packet.toByteArray());
         output.flush();

         client.setSoTimeout(2000);
         int pingLength = VarInts.read(data);
         if (pingLength == 9 && VarInts.read(data) == 1) {
            long stamp = data.readLong();
            java.io.ByteArrayOutputStream pongBytes = new java.io.ByteArrayOutputStream();
            java.io.DataOutputStream pong = new java.io.DataOutputStream(pongBytes);
            VarInts.write(pong, 0x01);
            pong.writeLong(stamp);
            pong.flush();
            VarInts.write(output, pongBytes.size());
            output.write(pongBytes.toByteArray());
            output.flush();
         }
      } catch (IOException ignored) {
      } finally {
         closeQuietly(client);
      }
   }

   private void handleHttp(Socket client, BufferedInputStream input) throws IOException {
      String requestLine = readLine(input, 8192);
      if (requestLine == null || requestLine.isBlank()) {
         closeQuietly(client);
         return;
      }
      String[] parts = requestLine.split(" ");
      if (parts.length < 3) {
         writeAll(client.getOutputStream(), "HTTP/1.1 400 Bad Request\r\n\r\n");
         closeQuietly(client);
         return;
      }
      String method = parts[0].toUpperCase(Locale.ROOT);
      String requestTarget = parts[1];
      String version = parts[2];

      StringBuilder rawHeaders = new StringBuilder();
      String authorization = null;
      String host = null;
      String line;
      int headerBytes = 0;
      while ((line = readLine(input, 8192)) != null && !line.isEmpty()) {
         headerBytes += line.length();
         if (headerBytes > 32768) {
            writeAll(client.getOutputStream(), "HTTP/1.1 431 Request Header Fields Too Large\r\n\r\n");
            closeQuietly(client);
            return;
         }
         rawHeaders.append(line).append("\r\n");
         int colon = line.indexOf(':');
         if (colon > 0) {
            String name = line.substring(0, colon).trim().toLowerCase(Locale.ROOT);
            String value = line.substring(colon + 1).trim();
            if (name.equals("proxy-authorization")) {
               authorization = value;
            } else if (name.equals("host")) {
               host = value;
            }
         }
      }

      if (!this.authorized(authorization)) {
         writeAll(client.getOutputStream(),
            "HTTP/1.1 407 Proxy Authentication Required\r\n"
               + "Proxy-Authenticate: Basic realm=\"pingbypass\"\r\n"
               + "Content-Length: 0\r\n\r\n");
         closeQuietly(client);
         return;
      }

      String destination;
      String rewrittenLine = null;
      if (method.equals("CONNECT")) {
         destination = requestTarget;
      } else {
         int schemeEnd = requestTarget.indexOf("://");
         if (schemeEnd < 0) {
            writeAll(client.getOutputStream(), "HTTP/1.1 400 Bad Request\r\n\r\n");
            closeQuietly(client);
            return;
         }
         String rest = requestTarget.substring(schemeEnd + 3);
         int pathStart = rest.indexOf('/');
         String authority = pathStart < 0 ? rest : rest.substring(0, pathStart);
         String path = pathStart < 0 ? "/" : rest.substring(pathStart);
         destination = authority;
         if (host == null) {
            host = authority;
         }
         rewrittenLine = method + " " + path + " " + version + "\r\n";
      }

      String connectHost;
      int connectPort;
      int colon = destination.lastIndexOf(':');
      if (colon > 0 && colon < destination.length() - 1 && destination.indexOf(']') < colon) {
         connectHost = destination.substring(0, colon);
         connectPort = Integer.parseInt(destination.substring(colon + 1));
      } else {
         connectHost = destination;
         connectPort = method.equals("CONNECT") ? 443 : 80;
      }

      Socket target = new Socket();
      target.setTcpNoDelay(true);
      target.connect(new InetSocketAddress(connectHost, connectPort), 10000);

      OutputStream targetOutput = target.getOutputStream();
      if (method.equals("CONNECT")) {
         writeAll(client.getOutputStream(), "HTTP/1.1 200 Connection Established\r\n\r\n");
      } else {
         StringBuilder request = new StringBuilder();
         request.append(rewrittenLine == null ? requestLine + "\r\n" : rewrittenLine);
         if (host != null && !rawHeaders.toString().toLowerCase(Locale.ROOT).contains("host:")) {
            request.append("Host: ").append(host).append("\r\n");
         }
         request.append(rawHeaders);
         request.append("\r\n");
         writeAll(targetOutput, request.toString());
      }
      Log.info("Proxy " + client.getRemoteSocketAddress() + " -> " + connectHost + ":" + connectPort);
      pipe(client, input, target, "proxy " + client.getRemoteSocketAddress());
   }

   private boolean authorized(String header) {
      String credentials = this.config.proxyAuth;
      if (credentials == null || credentials.isBlank()) {
         return true;
      }
      if (header == null || !header.toLowerCase(Locale.ROOT).startsWith("basic ")) {
         return false;
      }
      try {
         String decoded = new String(Base64.getDecoder().decode(header.substring(6).trim()), StandardCharsets.UTF_8);
         return decoded.equals(credentials);
      } catch (IllegalArgumentException invalid) {
         return false;
      }
   }

   private void pipe(Socket client, InputStream clientInput, Socket target, String label) {
      InputStream targetInput;
      try {
         targetInput = target.getInputStream();
      } catch (IOException failure) {
         closeQuietly(client);
         closeQuietly(target);
         return;
      }
      java.util.concurrent.atomic.AtomicLong upstreamBytes = new java.util.concurrent.atomic.AtomicLong();
      java.util.concurrent.atomic.AtomicLong downstreamBytes = new java.util.concurrent.atomic.AtomicLong();
      Thread upstream = new Thread(() -> upstreamBytes.addAndGet(pump(clientInput, target)), "pb-up");
      Thread downstream = new Thread(() -> downstreamBytes.addAndGet(pump(targetInput, client)), "pb-down");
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
      Log.info("Closed " + label + " up=" + upstreamBytes.get() + " down=" + downstreamBytes.get());
   }

   private static long pump(InputStream source, Socket destination) {
      byte[] buffer = new byte[16384];
      long total = 0L;
      try {
         OutputStream output = destination.getOutputStream();
         int read;
         while ((read = source.read(buffer)) >= 0) {
            output.write(buffer, 0, read);
            output.flush();
            total += read;
         }
         destination.shutdownOutput();
      } catch (IOException ignored) {
      }
      return total;
   }

   private static String readLine(InputStream input, int limit) throws IOException {
      ByteArrayOutputStream line = new ByteArrayOutputStream();
      int current;
      while ((current = input.read()) >= 0) {
         if (current == '\n') {
            break;
         }
         if (current != '\r') {
            line.write(current);
         }
         if (line.size() > limit) {
            throw new IOException("Header line too long");
         }
      }
      if (current < 0 && line.size() == 0) {
         return null;
      }
      return line.toString(StandardCharsets.ISO_8859_1);
   }

   private static void writeAll(OutputStream output, String text) throws IOException {
      output.write(text.getBytes(StandardCharsets.ISO_8859_1));
      output.flush();
   }

   private static void closeQuietly(Socket socket) {
      try {
         socket.close();
      } catch (IOException ignored) {
      }
   }
}
