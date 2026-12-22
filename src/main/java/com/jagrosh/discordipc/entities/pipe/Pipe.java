package com.jagrosh.discordipc.entities.pipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.jagrosh.discordipc.IPCClient;
import com.jagrosh.discordipc.IPCListener;
import com.jagrosh.discordipc.entities.Callback;
import com.jagrosh.discordipc.entities.DiscordBuild;
import com.jagrosh.discordipc.entities.Packet;
import com.jagrosh.discordipc.entities.User;
import com.jagrosh.discordipc.exceptions.NoDiscordClientException;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class Pipe {
   private static final Logger LOGGER = LoggerFactory.getLogger(Pipe.class);
   private static final int VERSION = 1;
   private static final String[] unixPaths = new String[]{"XDG_RUNTIME_DIR", "TMPDIR", "TMP", "TEMP"};
   private static final String[] unixFolderPaths = new String[]{"/snap.discord", "/app/com.discordapp.Discord"};
   final IPCClient ipcClient;
   private final HashMap callbacks;
   volatile PipeStatus status = PipeStatus.CONNECTING;
   IPCListener listener;
   private DiscordBuild build;
   private User currentUser;

   Pipe(IPCClient client, HashMap callbacks) {
      this.ipcClient = client;
      this.callbacks = callbacks;
   }

   public static Pipe openPipe(IPCClient client, long clientId, HashMap callbacks, DiscordBuild... preferredBuilds) throws NoDiscordClientException {
      if (preferredBuilds == null || preferredBuilds.length == 0) {
         preferredBuilds = new DiscordBuild[]{DiscordBuild.ANY};
      }

      Pipe pipe = null;
      Pipe[] candidates = new Pipe[DiscordBuild.values().length];

      for (int index = 0; index < 10; index++) {
         String location = getPipeLocation(index);
         if (client.isDebugMode()) {
            client.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Searching for IPC Pipe: \"%s\"", location));
         }

         try {
            // No backslash escaping here: the pipe location is already a valid
            // Win32 path ("\\?\pipe\discord-ipc-N"). Doubling its separators
            // produced a path File.exists() never resolves, so the Discord
            // connection could never be found on Windows.
            File file = new File(location);
            if (file.exists()) {
               if (client.isDebugMode()) {
                  client.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Found valid file, attempting connection to IPC: \"%s\"", location));
               }

               pipe = createPipe(client, callbacks, file);
               JsonObject handshake = new JsonObject();
               handshake.addProperty("v", 1);
               handshake.addProperty("client_id", Long.toString(clientId));
               pipe.send(Packet.OpCode.HANDSHAKE, handshake);
               Packet response = pipe.read();
               JsonObject json = response.getJson();
               JsonObject data = json.getAsJsonObject("data");
               JsonObject userData = data.getAsJsonObject("user");
               pipe.build = DiscordBuild.from(data.getAsJsonObject("config").get("api_endpoint").getAsString());
               pipe.currentUser = new User(
                  userData.getAsJsonPrimitive("username").getAsString(),
                  userData.has("global_name") && userData.get("global_name").isJsonPrimitive() ? userData.getAsJsonPrimitive("global_name").getAsString() : null,
                  userData.has("discriminator") && userData.get("discriminator").isJsonPrimitive() ? userData.getAsJsonPrimitive("discriminator").getAsString() : "0",
                  Long.parseLong(userData.getAsJsonPrimitive("id").getAsString()),
                  userData.has("avatar") && userData.get("avatar").isJsonPrimitive() ? userData.getAsJsonPrimitive("avatar").getAsString() : null
               );
               if (client.isDebugMode()) {
                  client.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Found a valid client (%s) with packet: %s", pipe.build.name(), response));
                  client.getCurrentLogger(LOGGER)
                     .info(String.format("[DEBUG] Found a valid user (%s) with id: %s", pipe.currentUser.getName(), pipe.currentUser.getId()));
               }

               if (pipe.build == preferredBuilds[0] || DiscordBuild.ANY == preferredBuilds[0]) {
                  if (client.isDebugMode()) {
                     client.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Found preferred client: %s", pipe.build.name()));
                  }
                  break;
               }

               Pipe previousCandidate = candidates[pipe.build.ordinal()];
               candidates[pipe.build.ordinal()] = pipe;
               candidates[DiscordBuild.ANY.ordinal()] = pipe;
               // Overwriting a candidate of the same build loses the only
               // reference to the old pipe; close it now or its handle leaks.
               if (previousCandidate != null && previousCandidate != pipe) {
                  try {
                     previousCandidate.close();
                  } catch (IOException closeFailure) {
                     if (client.isDebugMode()) {
                        client.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Failed to close an open IPC pipe: %s", closeFailure));
                     }
                  }
               }
               pipe.build = null;
               pipe = null;
            } else if (client.isDebugMode()) {
               client.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Unable to locate IPC Pipe: \"%s\"", location));
            }
         } catch (IOException | RuntimeException failure) {
            // A failed handshake must not leak the open pipe: without this
            // the search loop would leave up to ten file handles behind.
            if (pipe != null) {
               try {
                  pipe.close();
               } catch (IOException closeFailure) {
                  failure.addSuppressed(closeFailure);
               }
               pipe = null;
            }
         }
      }

      if (pipe == null) {
         for (int preferenceIndex = 1; preferenceIndex < preferredBuilds.length; preferenceIndex++) {
            DiscordBuild preferredBuild = preferredBuilds[preferenceIndex];
            if (client.isDebugMode()) {
               client.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Looking for client build: %s", preferredBuild.name()));
            }

            if (candidates[preferredBuild.ordinal()] != null) {
               pipe = candidates[preferredBuild.ordinal()];
               candidates[preferredBuild.ordinal()] = null;
               if (preferredBuild == DiscordBuild.ANY) {
                  for (int buildIndex = 0; buildIndex < candidates.length; buildIndex++) {
                     if (candidates[buildIndex] == pipe) {
                        pipe.build = DiscordBuild.values()[buildIndex];
                        candidates[buildIndex] = null;
                     }
                  }
               } else {
                  pipe.build = preferredBuild;
               }

               if (client.isDebugMode()) {
                  client.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Found preferred client: %s", pipe.build.name()));
               }
               break;
            }
         }

         if (pipe == null) {
            // No preferred build matched: close the discovered candidates
            // before abandoning the search or their pipe handles leak.
            candidates[DiscordBuild.ANY.ordinal()] = null;
            for (Pipe candidate : candidates) {
               if (candidate != null) {
                  try {
                     candidate.close();
                  } catch (IOException closeFailure) {
                     if (client.isDebugMode()) {
                        client.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Failed to close an open IPC pipe: %s", closeFailure));
                     }
                  }
               }
            }
            throw new NoDiscordClientException();
         }
      }

      for (int candidateIndex = 0; candidateIndex < candidates.length; candidateIndex++) {
         if (candidateIndex != DiscordBuild.ANY.ordinal() && candidates[candidateIndex] != null) {
            try {
               candidates[candidateIndex].close();
            } catch (IOException failure) {
               if (client.isDebugMode()) {
                  client.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Failed to close an open IPC pipe: %s", failure));
               }
            }
         }
      }

      pipe.status = PipeStatus.CONNECTED;
      return pipe;
   }

   private static Pipe createPipe(IPCClient client, HashMap callbacks, File endpoint) {
      String os = System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT);
      if (os.startsWith("windows")) {
         return new WindowsPipe(client, callbacks, endpoint);
      }

      if (!os.contains("linux") && !os.contains("mac") && !os.contains("darwin")) {
         throw new RuntimeException("Unsupported OS: " + os);
      }

      try {
         return (os.contains("mac") || os.contains("darwin")) ? new MacPipe(client, callbacks, endpoint) : new UnixPipe(client, callbacks, endpoint);
      } catch (IOException failure) {
         throw new RuntimeException("Unable to create MacOS/Unix Pipe", failure);
      }
   }

   private static String generateNonce() {
      return UUID.randomUUID().toString();
   }

   private static String getPipeLocation(int index) {
      String directory = null;
      String pipeName = "discord-ipc-" + index;
      if (System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT).startsWith("windows")) {
         return "\\\\?\\pipe\\" + pipeName;
      }

      for (String environmentVariable : unixPaths) {
         directory = System.getenv(environmentVariable);
         if (directory != null) {
            break;
         }
      }

      if (directory == null) {
         directory = "/tmp";
      }

      for (String folder : unixFolderPaths) {
         String candidate = directory + folder;
         File candidateDirectory = new File(candidate);
         if (candidateDirectory.exists() && candidateDirectory.isDirectory() && candidateDirectory.list().length > 0) {
            directory = candidate;
            break;
         }
      }

      return directory + "/" + pipeName;
   }

   public void send(Packet.OpCode opcode, JsonObject json, Callback callback) {
      String nonce = null;
      try {
         nonce = generateNonce();
         json.addProperty("nonce", nonce);
         Packet packet = new Packet(opcode, json, this.ipcClient.getEncoding());
         if (callback != null && !callback.isEmpty()) {
            // The reader thread removes callbacks while this thread adds them;
            // HashMap is not safe for that without external locking.
            synchronized (this.callbacks) {
               this.callbacks.put(nonce, callback);
            }
         }

         this.write(packet.toBytes());
         if (this.ipcClient.isDebugMode()) {
            this.ipcClient.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Sent packet: %s", packet.toDecodedString()));
         }

         if (this.listener != null) {
            this.listener.onPacketSent(this.ipcClient, packet);
         }
      } catch (IOException failure) {
         this.ipcClient.getCurrentLogger(LOGGER).error("Encountered an IOException while sending a packet and disconnected!");
         this.status = PipeStatus.DISCONNECTED;
         // No reply can arrive on a dead pipe: complete the registered
         // callback instead of leaving it pending until the next reconnect.
         if (nonce != null && callback != null && !callback.isEmpty()) {
            Callback pendingCallback;
            synchronized (this.callbacks) {
               pendingCallback = (Callback)this.callbacks.remove(nonce);
            }
            if (pendingCallback != null) {
               pendingCallback.fail("IOException while sending packet: " + failure.getMessage());
            }
         }
      }
   }

   public void send(Packet.OpCode opcode, JsonObject json) {
      this.send(opcode, json, null);
   }

   public Packet receive(Packet.OpCode opcode, byte[] payload) {
      String text;
      try {
         text = new String(payload, this.ipcClient.getEncoding());
      } catch (java.io.UnsupportedEncodingException unsupported) {
         text = new String(payload);
      }
      // PING/PONG frames carry an opaque (often empty) payload; only
      // HANDSHAKE/FRAME carry JSON. Parsing blindly killed the reader thread
      // on the first empty ping.
      JsonObject json = null;
      if (!text.isBlank()) {
         try {
            com.google.gson.JsonElement element = JsonParser.parseString(text);
            if (element.isJsonObject()) {
               json = element.getAsJsonObject();
            }
         } catch (RuntimeException malformed) {
            if (opcode != Packet.OpCode.PING && opcode != Packet.OpCode.PONG) {
               throw malformed;
            }
         }
      }
      Packet packet = new Packet(opcode, json, this.ipcClient.getEncoding());
      if (this.ipcClient.isDebugMode()) {
         this.ipcClient.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Received packet: %s", packet));
      }

      if (this.listener != null) {
         this.listener.onPacketReceived(this.ipcClient, packet);
      }

      return packet;
   }

   public abstract Packet read() throws IOException;

   public abstract void write(byte[] packet) throws IOException;

   public abstract void registerApp(String applicationId, String command);

   public abstract void registerSteamGame(String applicationId, String steamId);

   public PipeStatus getStatus() {
      return this.status;
   }

   public void setStatus(PipeStatus status) {
      this.status = status;
   }

   public void setListener(IPCListener listener) {
      this.listener = listener;
   }

   public abstract void close() throws IOException;

   public DiscordBuild getDiscordBuild() {
      return this.build;
   }

   public User getCurrentUser() {
      return this.currentUser;
   }
}
