package dev.tealaxdev.china.client.modules.misc;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import dev.tealaxdev.china.client.CNClient;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ChatMessageEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.events.MinecraftTickEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.ScreenChangeEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.StringSetting;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/**
 * Keeps a small local HTTP server open while enabled. An AI agent can poll the
 * game state, read recent packets and chat, send chat lines and reconnect.
 */
public class AiBridgeModule extends Module {
   private static final int MAX_BODY_CHARS = 1000;

   private final Setting<Integer> portSetting;
   private final Setting<String> tokenSetting;
   private final Setting<Boolean> packetLogSetting;
   private final Setting<Integer> packetLimitSetting;
   private final Setting<Boolean> chatLogSetting;
   private final Setting<Boolean> autoReconnectSetting;
   private final Setting<Integer> reconnectDelaySetting;
   private final Setting<Boolean> allowChatSetting;

   private volatile HttpServer server;
   private volatile ExecutorService httpExecutor;
   private final Deque<Map<String, Object>> packets = new ArrayDeque<>();
   private final Deque<Map<String, Object>> chatMessages = new ArrayDeque<>();
   private final AtomicInteger requestCount = new AtomicInteger();

   private volatile boolean connected;
   private volatile Screen currentScreen;
   private volatile String screen = "";
   private volatile double x;
   private volatile double y;
   private volatile double z;
   private volatile double motionX;
   private volatile double motionY;
   private volatile double motionZ;
   private volatile boolean onGround;
   private volatile boolean sprinting;
   private volatile boolean sneaking;
   private volatile float health;
   private volatile int food;
   private volatile int heldSlot;
   private volatile String serverAddress = "";
   private volatile long disconnectedAt;
   private volatile boolean reconnecting;

   public AiBridgeModule() {
      super("AiBridge", "Local HTTP API for AI control of the client.", ModuleCategory.MISC, new String[0]);
      this.portSetting = this.add(new NumberSetting<>("Port", 25580, 1024, 65535));
      this.portSetting.setChangeCallback(this::onPortChanged);
      StringSetting token = new StringSetting("Token", "");
      token.setExcludedFromConfig(true);
      this.tokenSetting = this.add(token);
      this.packetLogSetting = this.add(new BooleanSetting("PacketLog", true));
      this.packetLimitSetting = this.add(
         new NumberSetting<>("PacketLimit", 200, 20, 2000, ignored -> this.packetLogSetting.getValue())
      );
      this.chatLogSetting = this.add(new BooleanSetting("ChatLog", true));
      this.autoReconnectSetting = this.add(new BooleanSetting("AutoReconnect", true));
      this.reconnectDelaySetting = this.add(
         new NumberSetting<>(
            "ReconnectDelay",
            3,
            1,
            60,
            ignored -> this.autoReconnectSetting.getValue()
         ).withUnit("s")
      );
      this.allowChatSetting = this.add(new BooleanSetting("AllowChat", true));
   }

   @Override
   public String getInfo() {
      return ":" + this.portSetting.getValue();
   }

   @Override
   public void onEnable() {
      this.startServer();
   }

   @Override
   public void onDisable() {
      this.stopServer();
      this.reconnecting = false;
      this.disconnectedAt = 0L;
   }

   /** Rebinds the HTTP server when the port changes while the module is on. */
   private void onPortChanged() {
      if (this.server != null) {
         this.startServer();
      }
   }

   private void startServer() {
      this.stopServer();
      int port = this.portSetting.getValue();
      try {
         HttpServer http = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
         http.createContext("/", this::handleRequest);
         ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "cnclient-aibridge");
            thread.setDaemon(true);
            return thread;
         });
         http.setExecutor(executor);
         http.start();
         this.httpExecutor = executor;
         this.server = http;
         CNClient.LOGGER.info("AiBridge listening on http://127.0.0.1:{}", port);
      } catch (Throwable failure) {
         this.server = null;
         CNClient.LOGGER.warn("AiBridge failed to start on port {}", port, failure);
         ChatUtils.printChat(Component.literal("AiBridge failed to bind port " + port), 0x4149);
      }
   }

   private void stopServer() {
      HttpServer http = this.server;
      this.server = null;
      if (http != null) {
         http.stop(0);
      }
      ExecutorService executor = this.httpExecutor;
      this.httpExecutor = null;
      if (executor != null) {
         executor.shutdownNow();
      }
   }

   // ---------------------------------------------------------------------
   // Events (all on the game thread or the netty thread, never on HTTP)
   // ---------------------------------------------------------------------

   @EventHandler
   private void onPacketSend(PacketEvent.Send event) {
      if (this.packetLogSetting.getValue()) {
         this.recordPacket("out", event.getPacket());
      }
   }

   @EventHandler
   private void onPacketReceive(PacketEvent.Receive event) {
      if (this.packetLogSetting.getValue()) {
         this.recordPacket("in", event.getPacket());
      }
   }

   private void recordPacket(String direction, Object packet) {
      if (packet == null) {
         return;
      }
      Map<String, Object> entry = new LinkedHashMap<>();
      entry.put("time", System.currentTimeMillis());
      entry.put("dir", direction);
      entry.put("name", packet.getClass().getSimpleName());
      int limit = this.packetLimitSetting.getValue();
      synchronized (this.packets) {
         this.packets.addLast(entry);
         while (this.packets.size() > limit) {
            this.packets.removeFirst();
         }
      }
   }

   @EventHandler
   private void onChat(ChatMessageEvent event) {
      if (!this.chatLogSetting.getValue() || event.getStage() != EventStage.Pre || event.getMessage() == null) {
         return;
      }
      String text = event.getMessage().getString();
      if (text == null || text.isEmpty()) {
         return;
      }
      Map<String, Object> entry = new LinkedHashMap<>();
      entry.put("time", System.currentTimeMillis());
      entry.put("text", text);
      synchronized (this.chatMessages) {
         this.chatMessages.addLast(entry);
         while (this.chatMessages.size() > 200) {
            this.chatMessages.removeFirst();
         }
      }
   }

   @EventHandler
   private void onDisconnect(MinecraftDisconnectEvent event) {
      this.disconnectedAt = System.currentTimeMillis();
      this.reconnecting = false;
   }

   @EventHandler
   private void onScreenChange(ScreenChangeEvent.Before event) {
      this.currentScreen = event.getNewScreen();
   }

   @EventHandler
   private void onTick(MinecraftTickEvent event) {
      Minecraft mc = ClientAccess.mc();
      if (mc == null) {
         return;
      }
      this.connected = mc.getConnection() != null;
      Screen activeScreen = this.currentScreen;
      this.screen = activeScreen == null ? "" : activeScreen.getClass().getSimpleName();
      ServerData serverData = ClientContext.serverStateManager == null
         ? null
         : ClientContext.serverStateManager.getServerData();
      this.serverAddress = serverData == null || serverData.ip == null ? "" : serverData.ip;
      LocalPlayer player = mc.player;
      if (player != null) {
         this.x = player.getX();
         this.y = player.getY();
         this.z = player.getZ();
         this.motionX = player.getDeltaMovement().x;
         this.motionY = player.getDeltaMovement().y;
         this.motionZ = player.getDeltaMovement().z;
         this.onGround = player.onGround();
         this.sprinting = player.isSprinting();
         this.sneaking = player.isShiftKeyDown();
         this.health = player.getHealth();
         this.food = player.getFoodData().getFoodLevel();
         this.heldSlot = player.getInventory().getSelectedSlot();
      }
      if (this.connected) {
         this.disconnectedAt = 0L;
         this.reconnecting = false;
         return;
      }
      if (!this.autoReconnectSetting.getValue() || this.reconnecting) {
         return;
      }
      if (!(this.currentScreen instanceof DisconnectedScreen)) {
         return;
      }
      if (ClientContext.serverStateManager != null && ClientContext.serverStateManager.autoLogged) {
         return;
      }
      long now = System.currentTimeMillis();
      if (this.disconnectedAt == 0L) {
         this.disconnectedAt = now;
         return;
      }
      if (now - this.disconnectedAt < this.reconnectDelaySetting.getValue() * 1000L) {
         return;
      }
      this.tryReconnect();
   }

   /** Must run on the game thread. */
   private boolean tryReconnect() {
      Minecraft mc = ClientAccess.mc();
      if (mc == null || mc.getConnection() != null || this.reconnecting) {
         return false;
      }
      ServerData data = ClientContext.serverStateManager == null
         ? null
         : ClientContext.serverStateManager.getServerData();
      if (data == null || data.ip == null || data.ip.isBlank()) {
         return false;
      }
      this.reconnecting = true;
      try {
         ServerAddress address = ServerAddress.parseString(data.ip);
         ConnectScreen.startConnecting(new JoinMultiplayerScreen(new TitleScreen()), mc, address, data, true, null);
         return true;
      } catch (Throwable failure) {
         this.reconnecting = false;
         CNClient.LOGGER.warn("AiBridge reconnect failed", failure);
         return false;
      }
   }

   // ---------------------------------------------------------------------
   // HTTP API
   // ---------------------------------------------------------------------

   private void handleRequest(HttpExchange exchange) {
      try {
         this.requestCount.incrementAndGet();
         String token = this.tokenSetting.getValue();
         if (token != null && !token.isBlank()) {
            String supplied = exchange.getRequestHeaders().getFirst("X-Token");
            if (!token.equals(supplied)) {
               this.respond(exchange, 401, Map.of("error", "bad token"));
               return;
            }
         }
         String path = exchange.getRequestURI().getPath();
         String method = exchange.getRequestMethod();
         if ("GET".equalsIgnoreCase(method) && "/state".equals(path)) {
            this.respond(exchange, 200, this.stateMap());
            return;
         }
         if ("GET".equalsIgnoreCase(method) && "/packets".equals(path)) {
            int limit = this.queryInt(exchange, "limit", 50);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("packets", this.snapshot(this.packets, limit));
            this.respond(exchange, 200, body);
            return;
         }
         if ("GET".equalsIgnoreCase(method) && "/chat".equals(path)) {
            int limit = this.queryInt(exchange, "limit", 50);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("chat", this.snapshot(this.chatMessages, limit));
            this.respond(exchange, 200, body);
            return;
         }
         if ("POST".equalsIgnoreCase(method) && "/reconnect".equals(path)) {
            if (this.connected) {
               this.respond(exchange, 409, Map.of("ok", false, "error", "already connected"));
               return;
            }
            Minecraft mc = ClientAccess.mc();
            if (mc != null) {
               mc.execute(this::tryReconnect);
            }
            this.respond(exchange, 200, Map.of("ok", true, "queued", true));
            return;
         }
         if ("POST".equalsIgnoreCase(method) && "/chat".equals(path)) {
            this.handleChatPost(exchange);
            return;
         }
         if ("GET".equalsIgnoreCase(method) && "/".equals(path)) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("name", "AiBridge");
            body.put("endpoints", List.of(
               "GET /state",
               "GET /packets?limit=50",
               "GET /chat?limit=50",
               "POST /reconnect",
               "POST /chat"
            ));
            this.respond(exchange, 200, body);
            return;
         }
         this.respond(exchange, 404, Map.of("error", "unknown endpoint"));
      } catch (Throwable failure) {
         CNClient.LOGGER.warn("AiBridge request failed", failure);
         try {
            this.respond(exchange, 500, Map.of("error", "internal error"));
         } catch (Throwable ignored) {
         }
      } finally {
         exchange.close();
      }
   }

   private void handleChatPost(HttpExchange exchange) throws IOException {
      if (!this.allowChatSetting.getValue()) {
         this.respond(exchange, 403, Map.of("ok", false, "error", "AllowChat is off"));
         return;
      }
      String text = this.readBody(exchange).trim();
      if (text.isEmpty() || text.length() > 256) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "empty or too long message"));
         return;
      }
      if (text.indexOf('\n') >= 0 || text.indexOf('\r') >= 0) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "single line only"));
         return;
      }
      Minecraft mc = ClientAccess.mc();
      if (mc == null) {
         this.respond(exchange, 503, Map.of("ok", false, "error", "client not ready"));
         return;
      }
      mc.execute(() -> {
         LocalPlayer player = ClientAccess.mc().player;
         if (player == null || player.connection == null) {
            return;
         }
         if (text.startsWith("/")) {
            player.connection.sendCommand(text.substring(1));
         } else {
            player.connection.sendChat(text);
         }
      });
      this.respond(exchange, 200, Map.of("ok", true, "queued", true));
   }

   private Map<String, Object> stateMap() {
      Map<String, Object> body = new LinkedHashMap<>();
      body.put("connected", this.connected);
      body.put("screen", this.screen);
      body.put("server", this.serverAddress);
      body.put("x", this.x);
      body.put("y", this.y);
      body.put("z", this.z);
      body.put("motionX", this.motionX);
      body.put("motionY", this.motionY);
      body.put("motionZ", this.motionZ);
      body.put("onGround", this.onGround);
      body.put("sprinting", this.sprinting);
      body.put("sneaking", this.sneaking);
      body.put("health", this.health);
      body.put("food", this.food);
      body.put("heldSlot", this.heldSlot);
      body.put("reconnecting", this.reconnecting);
      body.put("requests", this.requestCount.get());
      body.put("packetsLogged", this.packets.size());
      body.put("chatLogged", this.chatMessages.size());
      return body;
   }

   private List<Map<String, Object>> snapshot(Deque<Map<String, Object>> source, int limit) {
      int capped = Math.max(1, Math.min(limit, 500));
      synchronized (source) {
         int skip = Math.max(0, source.size() - capped);
         List<Map<String, Object>> result = new ArrayList<>(Math.min(capped, source.size()));
         Iterator<Map<String, Object>> iterator = source.iterator();
         for (int index = 0; index < skip && iterator.hasNext(); index++) {
            iterator.next();
         }
         while (iterator.hasNext()) {
            result.add(iterator.next());
         }
         return result;
      }
   }

   private int queryInt(HttpExchange exchange, String name, int fallback) {
      String query = exchange.getRequestURI().getQuery();
      if (query == null) {
         return fallback;
      }
      for (String pair : query.split("&")) {
         String[] parts = pair.split("=", 2);
         if (parts.length == 2 && name.equals(parts[0])) {
            try {
               return Integer.parseInt(parts[1]);
            } catch (NumberFormatException ignored) {
               return fallback;
            }
         }
      }
      return fallback;
   }

   private String readBody(HttpExchange exchange) throws IOException {
      try (InputStream input = exchange.getRequestBody()) {
         byte[] bytes = input.readAllBytes();
         int length = Math.min(bytes.length, MAX_BODY_CHARS * 4);
         String text = new String(bytes, 0, length, StandardCharsets.UTF_8);
         return text.length() > MAX_BODY_CHARS ? text.substring(0, MAX_BODY_CHARS) : text;
      }
   }

   private void respond(HttpExchange exchange, int status, Object payload) throws IOException {
      byte[] bytes = ClientAccess.gson.toJson(payload).getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
      exchange.sendResponseHeaders(status, bytes.length);
      try (OutputStream output = exchange.getResponseBody()) {
         output.write(bytes);
      }
   }
}
