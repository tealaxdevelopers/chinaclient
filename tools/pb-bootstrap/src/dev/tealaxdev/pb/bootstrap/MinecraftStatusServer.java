package dev.tealaxdev.pb.bootstrap;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Answers the panel's status ping so the server shows as online while the
 * headless client boots. This is not the game listener; it only speaks the
 * status/login-disconnect part of the protocol.
 */
final class MinecraftStatusServer {
   private static final int PROTOCOL = 774;

   private final int port;
   private final String motd;

   MinecraftStatusServer(int port, String motd) {
      this.port = port;
      this.motd = motd;
   }

   void start() throws IOException {
      ServerSocket serverSocket = new ServerSocket();
      serverSocket.setReuseAddress(true);
      serverSocket.bind(new InetSocketAddress("0.0.0.0", this.port));
      Thread thread = new Thread(() -> this.acceptLoop(serverSocket), "pb-status");
      thread.setDaemon(true);
      thread.start();
   }

   private void acceptLoop(ServerSocket serverSocket) {
      while (!serverSocket.isClosed()) {
         try {
            Socket socket = serverSocket.accept();
            Thread handler = new Thread(() -> this.handle(socket), "pb-status-client");
            handler.setDaemon(true);
            handler.start();
         } catch (IOException failure) {
            if (serverSocket.isClosed()) {
               return;
            }
            Log.warn("Status listener: " + failure.getMessage());
         }
      }
   }

   private void handle(Socket socket) {
      try (socket) {
         socket.setSoTimeout(5000);
         DataInputStream input = new DataInputStream(socket.getInputStream());
         OutputStream output = socket.getOutputStream();
         int first = input.readUnsignedByte();
         if (first == 0xFE) {
            this.writeLegacy(output);
            return;
         }
         int packetLength = readVarInt(input, first);
         if (packetLength <= 0) {
            return;
         }
         int packetId = VarInts.read(input);
         if (packetId != 0) {
            return;
         }
         VarInts.read(input);
         VarInts.readString(input);
         input.readUnsignedShort();
         int nextState = VarInts.read(input);
         if (nextState == 1) {
            this.writeStatus(input, output);
         } else if (nextState == 2) {
            this.writeLoginDisconnect(output);
         }
      } catch (IOException ignored) {
      }
   }

   private static int readVarInt(DataInputStream input, int firstByte) throws IOException {
      int value = firstByte & 0x7F;
      int position = 7;
      int current = firstByte;
      while ((current & 0x80) != 0) {
         current = input.readUnsignedByte();
         value |= (current & 0x7F) << position;
         position += 7;
         if (position >= 32) {
            throw new IOException("VarInt too big");
         }
      }
      return value;
   }

   private void writeStatus(DataInputStream input, OutputStream output) throws IOException {
      int requestLength = VarInts.read(input);
      int requestId = VarInts.read(input);
      if (requestLength <= 0 || requestId != 0) {
         return;
      }

      String json = "{\"version\":{\"name\":\"PingBypass\",\"protocol\":" + PROTOCOL
         + "},\"players\":{\"max\":1,\"online\":1},\"description\":{\"text\":\"" + escape(this.motd) + "\"}}";
      ByteArrayOutputStream packet = new ByteArrayOutputStream();
      DataOutputStream packetOut = new DataOutputStream(packet);
      VarInts.write(packetOut, 0);
      VarInts.writeString(packetOut, json);
      VarInts.write(output, packet.size());
      output.write(packet.toByteArray());
      output.flush();

      int pingLength = VarInts.read(input);
      int pingId = VarInts.read(input);
      if (pingLength <= 0 || pingId != 1) {
         return;
      }
      long payload = input.readLong();
      ByteArrayOutputStream pong = new ByteArrayOutputStream();
      DataOutputStream pongOut = new DataOutputStream(pong);
      VarInts.write(pongOut, 1);
      pongOut.writeLong(payload);
      VarInts.write(output, pong.size());
      output.write(pong.toByteArray());
      output.flush();
   }

   private void writeLoginDisconnect(OutputStream output) throws IOException {
      String json = "{\"text\":\"PingBypass backend only\"}";
      ByteArrayOutputStream packet = new ByteArrayOutputStream();
      DataOutputStream packetOut = new DataOutputStream(packet);
      VarInts.write(packetOut, 0);
      VarInts.writeString(packetOut, json);
      VarInts.write(output, packet.size());
      output.write(packet.toByteArray());
      output.flush();
   }

   private void writeLegacy(OutputStream output) throws IOException {
      String response = "\u00a7" + "1\0" + PROTOCOL + "\0" + this.motd + "\0" + this.motd + "\0" + 1 + "\0" + 1;
      byte[] bytes = response.getBytes(StandardCharsets.UTF_16BE);
      int characters = response.length();
      output.write(0xFF);
      output.write(characters >> 8 & 0xFF);
      output.write(characters & 0xFF);
      output.write(bytes);
      output.flush();
   }

   private static String escape(String value) {
      return value.replace("\\", "\\\\").replace("\"", "\\\"");
   }
}
