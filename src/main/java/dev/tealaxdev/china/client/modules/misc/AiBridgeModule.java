package dev.tealaxdev.china.client.modules.misc;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.InputConstants;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import dev.tealaxdev.china.client.CNClient;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ChatMessageEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.events.MinecraftTickEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.ScreenChangeEvent;
import dev.tealaxdev.china.client.integrations.baritone.BaritoneBridge;
import dev.tealaxdev.china.client.managers.InputOverrideManager;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.StringSetting;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.world.HoleInfo;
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
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

/**
 * Keeps a small local HTTP server open while enabled. An AI agent can read the
 * game state, control rotation/movement/mouse input, toggle modules, send
 * packets, read/block/modify packets, send chat lines and reconnect.
 */
public class AiBridgeModule extends Module {
   private static final int MAX_BODY_CHARS = 4000;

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
   private final List<Map<String, Object>> packetRules = new ArrayList<>();
   private final AtomicInteger requestCount = new AtomicInteger();
   private final AtomicInteger ruleCounter = new AtomicInteger();

   private volatile boolean connected;
   private volatile Screen currentScreen;
   private volatile String screen = "";
   private volatile double x;
   private volatile double y;
   private volatile double z;
   private volatile double motionX;
   private volatile double motionY;
   private volatile double motionZ;
   private volatile float yaw;
   private volatile float pitch;
   private volatile boolean onGround;
   private volatile boolean sprinting;
   private volatile boolean sneaking;
   private volatile float health;
   private volatile float absorption;
   private volatile boolean horizontalCollision;
   private volatile int food;
   private volatile int heldSlot;
   private volatile String serverAddress = "";
   private volatile long disconnectedAt;
   private volatile boolean reconnecting;

   private volatile Map<String, Object> world = Map.of();
   private int worldSnapshotTick;
   private volatile boolean baritoneAvailable;
   private volatile boolean baritonePathing;
   private volatile boolean baritonePaused;
   private volatile boolean baritoneHasGoal;
   private volatile double baritoneGoalX;
   private volatile double baritoneGoalY;
   private volatile double baritoneGoalZ;

   private volatile boolean moveActive;
   private volatile float moveForward;
   private volatile float moveStrafe;
   private volatile boolean moveJump;
   private volatile boolean moveSneak;
   private volatile boolean moveSprint;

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
      this.moveActive = false;
      this.moveForward = 0.0F;
      this.moveStrafe = 0.0F;
      this.moveJump = false;
      this.moveSneak = false;
      this.moveSprint = false;
      if (ClientContext.inputOverrides != null) {
         ClientContext.inputOverrides.requestReset();
      }
      synchronized (this.packetRules) {
         this.packetRules.clear();
      }
      this.world = Map.of();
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
      this.handlePacket("out", event);
   }

   @EventHandler
   private void onPacketReceive(PacketEvent.Receive event) {
      this.handlePacket("in", event);
   }

   private void handlePacket(String direction, PacketEvent event) {
      Packet<?> packet = event.getPacket();
      if (packet == null) {
         return;
      }
      String name = packetTypeName(packet);
      boolean blocked = false;
      Map<String, Object> modifyRule = null;
      synchronized (this.packetRules) {
         for (Map<String, Object> rule : this.packetRules) {
            String ruleDirection = String.valueOf(rule.get("dir"));
            if (!"both".equals(ruleDirection) && !direction.equals(ruleDirection)) {
               continue;
            }
            if (!ruleNameMatches(String.valueOf(rule.get("name")), name)) {
               continue;
            }
            String action = String.valueOf(rule.get("action"));
            if ("block".equals(action)) {
               blocked = true;
               break;
            }
            if ("modify".equals(action)
               && "out".equals(direction)
               && packet instanceof ServerboundMovePlayerPacket) {
               modifyRule = new LinkedHashMap<>(rule);
            }
         }
      }
      if (this.packetLogSetting.getValue()) {
         this.recordPacket(direction, name, blocked);
      }
      if (blocked) {
         event.cancel();
         return;
      }
      if (modifyRule != null) {
         this.applyMoveModify(event, modifyRule);
      }
   }

   private static String packetTypeName(Packet<?> packet) {
      try {
         PacketType<?> type = packet.type();
         if (type != null) {
            Object id = type.id();
            if (id != null) {
               String text = id.toString();
               if (!text.isBlank()) {
                  return text;
               }
            }
         }
      } catch (Throwable ignored) {
         // Fall back to the class name below.
      }
      return packet.getClass().getSimpleName();
   }

   private static boolean ruleNameMatches(String ruleName, String packetType) {
      if (ruleName == null || ruleName.isBlank() || "*".equals(ruleName)) {
         return true;
      }
      String wanted = ruleName.trim().toLowerCase(Locale.ROOT);
      String actual = packetType.toLowerCase(Locale.ROOT);
      if (wanted.equals(actual)) {
         return true;
      }
      // Short alias for the outgoing movement packet.
      return "move".equals(wanted) && "minecraft:move_player".equals(actual);
   }

   /** Replaces the outgoing movement packet with the rule values. Must be safe on netty. */
   private void applyMoveModify(PacketEvent event, Map<String, Object> rule) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return;
      }
      double targetX = rule.get("x") instanceof Number number ? number.doubleValue() : player.getX();
      double targetY = rule.get("y") instanceof Number number ? number.doubleValue() : player.getY();
      double targetZ = rule.get("z") instanceof Number number ? number.doubleValue() : player.getZ();
      float targetYaw = rule.get("yaw") instanceof Number number ? number.floatValue() : player.getYRot();
      float targetPitch = rule.get("pitch") instanceof Number number ? number.floatValue() : player.getXRot();
      boolean targetOnGround = rule.get("onGround") instanceof Boolean flag ? flag : player.onGround();
      event.cancel();
      PacketSender.sendDirect(
         new ServerboundMovePlayerPacket.PosRot(
            targetX, targetY, targetZ, targetYaw, targetPitch, targetOnGround, player.horizontalCollision
         )
      );
   }

   private void recordPacket(String direction, String name, boolean blocked) {
      Map<String, Object> entry = new LinkedHashMap<>();
      entry.put("time", System.currentTimeMillis());
      entry.put("dir", direction);
      entry.put("name", name);
      if (blocked) {
         entry.put("blocked", true);
      }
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
   private void onLocalPlayerTick(LocalPlayerTickEvent event) {
      if (!this.moveActive) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      InputOverrideManager overrides = ClientContext.inputOverrides;
      if (player == null || overrides == null) {
         return;
      }
      overrides.requestForward(true);
      overrides.requestForwardMovement(this.moveForward);
      // API strafe is positive right; vanilla input vector x is positive left.
      overrides.requestSidewaysMovement(-this.moveStrafe);
      overrides.requestSprint(this.moveSprint);
      overrides.requestSneak(this.moveSneak);
      if (this.moveJump) {
         overrides.requestJump(true);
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
      this.updateBaritoneState();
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
         this.yaw = player.getYRot();
         this.pitch = player.getXRot();
         this.onGround = player.onGround();
         this.sprinting = player.isSprinting();
         this.sneaking = player.isShiftKeyDown();
         this.health = player.getHealth();
         this.absorption = player.getAbsorptionAmount();
         this.horizontalCollision = player.horizontalCollision;
         this.food = player.getFoodData().getFoodLevel();
         this.heldSlot = player.getInventory().getSelectedSlot();
      }
      if (player != null && mc.level != null) {
         this.updateWorldSnapshot(mc, player);
      } else {
         this.world = Map.of();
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

   /** Reads the baritone bridge state on the game thread so HTTP reads stay lock-free. */
   private void updateBaritoneState() {
      BaritoneBridge bridge = ClientContext.baritoneBridge;
      if (bridge == null) {
         this.baritoneAvailable = false;
         this.baritonePathing = false;
         this.baritonePaused = false;
         this.baritoneHasGoal = false;
         return;
      }
      try {
         this.baritoneAvailable = bridge.isAvailable();
         this.baritonePathing = this.baritoneAvailable && bridge.isPathingOrCalculating();
         this.baritonePaused = this.baritoneAvailable && bridge.isPauseRequested();
         BlockPos goal = this.baritoneAvailable ? bridge.getGoalPosition() : null;
         if (goal != null) {
            this.baritoneGoalX = goal.getX() + 0.5D;
            this.baritoneGoalY = goal.getY();
            this.baritoneGoalZ = goal.getZ() + 0.5D;
            this.baritoneHasGoal = true;
         } else {
            this.baritoneHasGoal = false;
         }
      } catch (Throwable failure) {
         this.baritoneAvailable = false;
         this.baritonePathing = false;
         this.baritonePaused = false;
         this.baritoneHasGoal = false;
      }
   }

   /**
    * Builds an immutable world snapshot on the game thread. The bot polls it from
    * HTTP; every other tick (10 Hz) is plenty and keeps allocation low.
    */
   private void updateWorldSnapshot(Minecraft mc, LocalPlayer player) {
      this.worldSnapshotTick++;
      if ((this.worldSnapshotTick & 1) != 0) {
         return;
      }
      Map<String, Object> snapshot = new LinkedHashMap<>();
      snapshot.put("time", System.currentTimeMillis());

      List<Map<String, Object>> players = new ArrayList<>();
      for (Player other : mc.level.players()) {
         if (other == player) {
            continue;
         }
         Map<String, Object> entry = new LinkedHashMap<>();
         entry.put("id", other.getId());
         entry.put("name", other.getScoreboardName());
         entry.put("x", other.getX());
         entry.put("y", other.getY());
         entry.put("z", other.getZ());
         entry.put("eyeY", other.getEyeY());
         entry.put("yaw", other.getYRot());
         entry.put("pitch", other.getXRot());
         entry.put("health", other.getHealth());
         entry.put("absorption", other.getAbsorptionAmount());
         entry.put("distanceSq", player.distanceToSqr(other));
         entry.put("onGround", other.onGround());
         entry.put("sneaking", other.isShiftKeyDown());
         entry.put("invisible", other.isInvisible());
         entry.put("spectator", other.isSpectator());
         entry.put("dead", other.isDeadOrDying());
         players.add(entry);
      }
      snapshot.put("players", players);

      List<Map<String, Object>> holes = new ArrayList<>();
      boolean inHole = false;
      if (ClientContext.holeManager != null) {
         inHole = ClientContext.holeManager.isInHole();
         for (HoleInfo hole : ClientContext.holeManager.getHoles()) {
            AABB box = hole.bounds();
            double centerX = (box.minX + box.maxX) * 0.5D;
            double centerZ = (box.minZ + box.maxZ) * 0.5D;
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("x", hole.pos().getX());
            entry.put("y", hole.pos().getY());
            entry.put("z", hole.pos().getZ());
            entry.put("minX", box.minX);
            entry.put("minY", box.minY);
            entry.put("minZ", box.minZ);
            entry.put("maxX", box.maxX);
            entry.put("maxY", box.maxY);
            entry.put("maxZ", box.maxZ);
            entry.put("centerX", centerX);
            entry.put("centerY", box.minY);
            entry.put("centerZ", centerZ);
            entry.put("safe", hole.safety() == HoleInfo.Safety.SAFE);
            entry.put("trapped", hole.trapped());
            entry.put("distanceSq", player.distanceToSqr(centerX, box.minY, centerZ));
            holes.add(entry);
         }
      }
      snapshot.put("holes", holes);
      snapshot.put("inHole", inHole);

      Map<String, Object> counts = new LinkedHashMap<>();
      counts.put("obsidian", InventoryUtils.countItems(stack -> stack.is(Items.OBSIDIAN)));
      counts.put("ender_chest", InventoryUtils.countItems(stack -> stack.is(Items.ENDER_CHEST)));
      counts.put("end_crystal", InventoryUtils.countItems(stack -> stack.is(Items.END_CRYSTAL)));
      counts.put("totem", InventoryUtils.countItems(stack -> stack.is(Items.TOTEM_OF_UNDYING)));
      counts.put("golden_apple", InventoryUtils.countItems(stack -> stack.is(Items.GOLDEN_APPLE)));
      counts.put("enchanted_golden_apple", InventoryUtils.countItems(stack -> stack.is(Items.ENCHANTED_GOLDEN_APPLE)));
      counts.put("chorus_fruit", InventoryUtils.countItems(stack -> stack.is(Items.CHORUS_FRUIT)));
      counts.put("experience_bottle", InventoryUtils.countItems(stack -> stack.is(Items.EXPERIENCE_BOTTLE)));
      snapshot.put("counts", counts);
      snapshot.put("baritone", this.baritoneStatusMap());
      this.world = snapshot;
   }

   private Map<String, Object> baritoneStatusMap() {
      Map<String, Object> status = new LinkedHashMap<>();
      status.put("available", this.baritoneAvailable);
      status.put("pathing", this.baritonePathing);
      status.put("paused", this.baritonePaused);
      if (this.baritoneHasGoal) {
         status.put("goalX", this.baritoneGoalX);
         status.put("goalY", this.baritoneGoalY);
         status.put("goalZ", this.baritoneGoalZ);
      }
      return status;
   }

   private void handlePathPost(HttpExchange exchange) throws IOException {
      JsonObject body = this.readJson(exchange);
      if (body == null) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "body must be a JSON object"));
         return;
      }
      Boolean cancel = fieldBoolean(body, "cancel");
      if (cancel == null) {
         cancel = fieldBoolean(body, "stop");
      }
      if (Boolean.TRUE.equals(cancel)) {
         mcExecute(() -> {
            BaritoneBridge bridge = ClientContext.baritoneBridge;
            if (bridge != null && bridge.isAvailable()) {
               bridge.cancelPathing();
            }
         });
         this.respond(exchange, 200, Map.of("ok", true, "queued", true, "cancel", true));
         return;
      }
      Double x = fieldDouble(body, "x");
      Double y = fieldDouble(body, "y");
      Double z = fieldDouble(body, "z");
      if (x == null || y == null || z == null) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "need x, y, z or cancel"));
         return;
      }
      if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)
         || Math.abs(x) > 3.0E7D || Math.abs(z) > 3.0E7D || Math.abs(y) > 2.0E7D) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "coordinates out of range"));
         return;
      }
      int blockX = (int)Math.floor(x);
      int blockY = (int)Math.floor(y);
      int blockZ = (int)Math.floor(z);
      mcExecute(() -> {
         BaritoneBridge bridge = ClientContext.baritoneBridge;
         if (bridge != null && bridge.isAvailable()) {
            bridge.pathTo(new BlockPos(blockX, blockY, blockZ));
         }
      });
      Map<String, Object> result = new LinkedHashMap<>();
      result.put("ok", true);
      result.put("queued", true);
      result.put("available", this.baritoneAvailable);
      result.put("x", blockX);
      result.put("y", blockY);
      result.put("z", blockZ);
      this.respond(exchange, 200, result);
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
         if ("GET".equalsIgnoreCase(method) && "/world".equals(path)) {
            this.respond(exchange, 200, this.world);
            return;
         }
         if ("GET".equalsIgnoreCase(method) && "/path".equals(path)) {
            this.respond(exchange, 200, this.baritoneStatusMap());
            return;
         }
         if ("POST".equalsIgnoreCase(method) && "/path".equals(path)) {
            this.handlePathPost(exchange);
            return;
         }
         if ("GET".equalsIgnoreCase(method) && "/packets".equals(path)) {
            int limit = this.queryInt(exchange, "limit", 50);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("packets", this.snapshot(this.packets, limit));
            this.respond(exchange, 200, body);
            return;
         }
         if ("GET".equalsIgnoreCase(method) && "/packets/rules".equals(path)) {
            List<Map<String, Object>> copy;
            synchronized (this.packetRules) {
               copy = new ArrayList<>();
               for (Map<String, Object> rule : this.packetRules) {
                  copy.add(new LinkedHashMap<>(rule));
               }
            }
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("rules", copy);
            this.respond(exchange, 200, body);
            return;
         }
         if ("POST".equalsIgnoreCase(method) && "/packets/rules".equals(path)) {
            this.handleRuleAdd(exchange);
            return;
         }
         if ("POST".equalsIgnoreCase(method) && "/packets/rules/clear".equals(path)) {
            int cleared;
            synchronized (this.packetRules) {
               cleared = this.packetRules.size();
               this.packetRules.clear();
            }
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("ok", true);
            body.put("cleared", cleared);
            this.respond(exchange, 200, body);
            return;
         }
         if ("POST".equalsIgnoreCase(method) && "/packets/rules/remove".equals(path)) {
            this.handleRuleRemove(exchange);
            return;
         }
         if ("GET".equalsIgnoreCase(method) && "/chat".equals(path)) {
            int limit = this.queryInt(exchange, "limit", 50);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("chat", this.snapshot(this.chatMessages, limit));
            this.respond(exchange, 200, body);
            return;
         }
         if ("GET".equalsIgnoreCase(method) && "/modules".equals(path)) {
            this.handleModulesGet(exchange);
            return;
         }
         if ("POST".equalsIgnoreCase(method) && "/module".equals(path)) {
            this.handleModulePost(exchange);
            return;
         }
         if ("POST".equalsIgnoreCase(method) && "/rotate".equals(path)) {
            this.handleRotatePost(exchange);
            return;
         }
         if ("POST".equalsIgnoreCase(method) && "/move".equals(path)) {
            this.handleMovePost(exchange);
            return;
         }
         if ("POST".equalsIgnoreCase(method) && "/click".equals(path)) {
            this.handleClickPost(exchange);
            return;
         }
         if ("POST".equalsIgnoreCase(method) && "/packet".equals(path)) {
            this.handlePacketPost(exchange);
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
               "GET /world",
               "GET /path",
               "POST /path",
               "GET /packets?limit=50",
               "GET /packets/rules",
               "POST /packets/rules",
               "POST /packets/rules/remove",
               "POST /packets/rules/clear",
               "GET /chat?limit=50",
               "POST /chat",
               "POST /reconnect",
               "GET /modules",
               "GET /modules?name=Aura",
               "POST /module",
               "POST /rotate",
               "POST /move",
               "POST /click",
               "POST /packet"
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

   // ---------------------------------------------------------------------
   // Modules
   // ---------------------------------------------------------------------

   private void handleModulesGet(HttpExchange exchange) {
      ModuleRegistry registry = ClientContext.moduleRegistry;
      if (registry == null) {
         this.respondQuietly(exchange, 503, Map.of("error", "module registry not ready"));
         return;
      }
      String moduleName = this.queryString(exchange, "name", null);
      if (moduleName != null && !moduleName.isBlank()) {
         Module module = this.findModule(moduleName);
         if (module == null) {
            this.respondQuietly(exchange, 404, Map.of("error", "unknown module", "name", moduleName));
            return;
         }
         Map<String, Object> body = new LinkedHashMap<>();
         body.put("module", this.moduleDetail(module));
         this.respondQuietly(exchange, 200, body);
         return;
      }
      boolean enabledOnly = "true".equalsIgnoreCase(this.queryString(exchange, "enabled", ""));
      String filter = this.queryString(exchange, "filter", null);
      String lowerFilter = filter == null ? null : filter.toLowerCase(Locale.ROOT);
      List<Map<String, Object>> list = new ArrayList<>();
      for (Object entry : registry.getRegistry()) {
         if (!(entry instanceof Module module)) {
            continue;
         }
         if (enabledOnly && !module.isToggled()) {
            continue;
         }
         if (lowerFilter != null && !module.getName().toLowerCase(Locale.ROOT).contains(lowerFilter)) {
            continue;
         }
         Map<String, Object> item = new LinkedHashMap<>();
         item.put("name", module.getName());
         item.put("category", module.getCategory() == null ? "" : module.getCategory().name());
         item.put("enabled", module.isToggled());
         list.add(item);
      }
      Map<String, Object> body = new LinkedHashMap<>();
      body.put("count", list.size());
      body.put("modules", list);
      this.respondQuietly(exchange, 200, body);
   }

   private void handleModulePost(HttpExchange exchange) throws IOException {
      JsonObject body = this.readJson(exchange);
      if (body == null) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "body must be a JSON object"));
         return;
      }
      String moduleName = fieldString(body, "name", "");
      Module module = this.findModule(moduleName);
      if (module == null) {
         this.respond(exchange, 404, Map.of("ok", false, "error", "unknown module", "name", moduleName));
         return;
      }
      Minecraft mc = ClientAccess.mc();
      if (mc == null) {
         this.respond(exchange, 503, Map.of("ok", false, "error", "client not ready"));
         return;
      }
      if (hasField(body, "setting")) {
         String settingName = fieldString(body, "setting", "");
         Setting<?> setting = this.findSetting(module, settingName);
         if (setting == null) {
            this.respond(exchange, 404, Map.of("ok", false, "error", "unknown setting", "setting", settingName));
            return;
         }
         if (!hasField(body, "value")) {
            this.respond(exchange, 400, Map.of("ok", false, "error", "missing value"));
            return;
         }
         String valueText = jsonValueText(body.get("value"));
         mc.execute(() -> setting.parseValue(valueText));
         Map<String, Object> result = new LinkedHashMap<>();
         result.put("ok", true);
         result.put("queued", true);
         result.put("module", module.getName());
         result.put("setting", setting.getName());
         result.put("value", valueText);
         this.respond(exchange, 200, result);
         return;
      }
      if (hasField(body, "enabled")) {
         Boolean target = fieldBoolean(body, "enabled");
         if (target == null) {
            this.respond(exchange, 400, Map.of("ok", false, "error", "enabled must be true or false"));
            return;
         }
         boolean wanted = target;
         mc.execute(() -> {
            if (wanted && !module.isToggled()) {
               module.enable();
            } else if (!wanted && module.isToggled()) {
               module.disable();
            }
         });
         Map<String, Object> result = new LinkedHashMap<>();
         result.put("ok", true);
         result.put("queued", true);
         result.put("module", module.getName());
         result.put("enabled", wanted);
         this.respond(exchange, 200, result);
         return;
      }
      if (hasField(body, "toggle")) {
         mc.execute(() -> {
            if (module.isToggled()) {
               module.disable();
            } else {
               module.enable();
            }
         });
         Map<String, Object> result = new LinkedHashMap<>();
         result.put("ok", true);
         result.put("queued", true);
         result.put("module", module.getName());
         this.respond(exchange, 200, result);
         return;
      }
      this.respond(exchange, 400, Map.of("ok", false, "error", "need enabled, toggle, or setting with value"));
   }

   private Module findModule(String name) {
      if (name == null || name.isBlank()) {
         return null;
      }
      ModuleRegistry registry = ClientContext.moduleRegistry;
      if (registry == null) {
         return null;
      }
      String wanted = name.trim();
      for (Object entry : registry.getRegistry()) {
         if (!(entry instanceof Module module)) {
            continue;
         }
         if (module.getName().equalsIgnoreCase(wanted)) {
            return module;
         }
         for (String alias : module.getAliases()) {
            if (alias != null && alias.equalsIgnoreCase(wanted)) {
               return module;
            }
         }
      }
      return null;
   }

   private Setting<?> findSetting(Module module, String name) {
      if (name == null || name.isBlank()) {
         return null;
      }
      String wanted = name.trim();
      for (Setting<?> setting : module.getSettings()) {
         if (setting.getName().equalsIgnoreCase(wanted) || setting.getConfigName().equalsIgnoreCase(wanted)) {
            return setting;
         }
      }
      return null;
   }

   private Map<String, Object> moduleDetail(Module module) {
      Map<String, Object> result = new LinkedHashMap<>();
      result.put("name", module.getName());
      result.put("category", module.getCategory() == null ? "" : module.getCategory().name());
      result.put("enabled", module.isToggled());
      if (module.getInfo() != null) {
         result.put("info", module.getInfo());
      }
      Map<String, Object> settings = new LinkedHashMap<>();
      for (Setting<?> setting : module.getSettings()) {
         Map<String, Object> item = new LinkedHashMap<>();
         Object value = setting.getValue();
         item.put("value", describeSettingValue(value));
         if (setting instanceof BooleanSetting) {
            item.put("type", "boolean");
         } else if (setting instanceof NumberSetting<?> numberSetting) {
            item.put("type", "number");
            item.put("min", numberSetting.getMinimumValue());
            item.put("max", numberSetting.getMaximumValue());
         } else if (setting instanceof EnumSetting<?>) {
            item.put("type", "enum");
            if (value instanceof Enum<?> enumValue) {
               List<String> options = new ArrayList<>();
               for (Enum<?> constant : enumValue.getDeclaringClass().getEnumConstants()) {
                  options.add(constant instanceof NamedEntry named ? named.getName() : constant.name());
               }
               item.put("options", options);
            }
         } else if (setting instanceof StringSetting) {
            item.put("type", "string");
         } else {
            item.put("type", "other");
         }
         item.put("visible", setting.isVisible());
         settings.put(setting.getName(), item);
      }
      result.put("settings", settings);
      return result;
   }

   private static Object describeSettingValue(Object value) {
      if (value == null) {
         return null;
      }
      if (value instanceof NamedEntry named) {
         return named.getName();
      }
      if (value instanceof Boolean || value instanceof Number || value instanceof String) {
         return value;
      }
      if (value instanceof Enum<?> enumValue) {
         return enumValue.name();
      }
      return String.valueOf(value);
   }

   // ---------------------------------------------------------------------
   // Rotation / movement / mouse
   // ---------------------------------------------------------------------

   private void handleRotatePost(HttpExchange exchange) throws IOException {
      JsonObject body = this.readJson(exchange);
      if (body == null) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "body must be a JSON object"));
         return;
      }
      Double yaw = fieldDouble(body, "yaw");
      Double pitch = fieldDouble(body, "pitch");
      Double deltaYaw = fieldDouble(body, "deltaYaw");
      Double deltaPitch = fieldDouble(body, "deltaPitch");
      if (yaw == null && pitch == null && deltaYaw == null && deltaPitch == null) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "need yaw, pitch, deltaYaw or deltaPitch"));
         return;
      }
      if ((yaw != null && !Double.isFinite(yaw))
         || (pitch != null && !Double.isFinite(pitch))
         || (deltaYaw != null && !Double.isFinite(deltaYaw))
         || (deltaPitch != null && !Double.isFinite(deltaPitch))) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "angles must be finite numbers"));
         return;
      }
      float absoluteYaw = yaw == null ? Float.NaN : yaw.floatValue();
      float absolutePitch = pitch == null ? Float.NaN : pitch.floatValue();
      float relativeYaw = deltaYaw == null ? 0.0F : deltaYaw.floatValue();
      float relativePitch = deltaPitch == null ? 0.0F : deltaPitch.floatValue();
      if (deltaYaw != null || deltaPitch != null) {
         // Relative rotation is resolved on the game thread against the live player.
         mcExecute(() -> {
            LocalPlayer player = ClientAccess.mc().player;
            if (player == null) {
               return;
            }
            float newYaw = Float.isNaN(absoluteYaw) ? player.getYRot() + relativeYaw : absoluteYaw;
            float newPitch = (Float.isNaN(absolutePitch) ? player.getXRot() : absolutePitch) + relativePitch;
            this.applyRotation(player, newYaw, newPitch);
         });
      } else {
         mcExecute(() -> {
            LocalPlayer player = ClientAccess.mc().player;
            if (player == null) {
               return;
            }
            float newYaw = Float.isNaN(absoluteYaw) ? player.getYRot() : absoluteYaw;
            float newPitch = Float.isNaN(absolutePitch) ? player.getXRot() : absolutePitch;
            this.applyRotation(player, newYaw, newPitch);
         });
      }
      Map<String, Object> result = new LinkedHashMap<>();
      result.put("ok", true);
      result.put("queued", true);
      this.respond(exchange, 200, result);
   }

   private void applyRotation(LocalPlayer player, float yaw, float pitch) {
      float clampedPitch = Mth.clamp(pitch, -90.0F, 90.0F);
      player.setYRot(yaw);
      player.setXRot(clampedPitch);
      // Keep head and body aligned so the camera turns right away.
      player.yHeadRot = yaw;
      player.yBodyRot = yaw;
   }

   private static void mcExecute(Runnable task) {
      Minecraft mc = ClientAccess.mc();
      if (mc != null) {
         mc.execute(task);
      }
   }

   private void handleMovePost(HttpExchange exchange) throws IOException {
      JsonObject body = this.readJson(exchange);
      if (body == null) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "body must be a JSON object"));
         return;
      }
      Boolean stop = fieldBoolean(body, "stop");
      if (stop == null) {
         stop = fieldBoolean(body, "reset");
      }
      if (Boolean.TRUE.equals(stop)) {
         this.moveActive = false;
         this.moveForward = 0.0F;
         this.moveStrafe = 0.0F;
         this.moveJump = false;
         this.moveSneak = false;
         this.moveSprint = false;
         mcExecute(() -> {
            if (ClientContext.inputOverrides != null) {
               ClientContext.inputOverrides.requestReset();
            }
         });
         this.respond(exchange, 200, Map.of("ok", true, "active", false));
         return;
      }
      Double forward = movementNumber(fieldValue(body, "forward"));
      Double strafe = movementNumber(fieldValue(body, "strafe"));
      Boolean jump = fieldBoolean(body, "jump");
      Boolean sneak = fieldBoolean(body, "sneak");
      Boolean sprint = fieldBoolean(body, "sprint");
      if (forward == null && strafe == null && jump == null && sneak == null && sprint == null) {
         this.respond(exchange, 400, Map.of(
            "ok", false, "error", "need forward, strafe, jump, sneak, sprint or stop"
         ));
         return;
      }
      if ((forward != null && !Double.isFinite(forward)) || (strafe != null && !Double.isFinite(strafe))) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "movement values must be finite numbers"));
         return;
      }
      if (forward != null) {
         this.moveForward = (float)Math.min(1.0D, Math.max(-1.0D, forward));
      }
      if (strafe != null) {
         this.moveStrafe = (float)Math.min(1.0D, Math.max(-1.0D, strafe));
      }
      if (jump != null) {
         this.moveJump = jump;
      }
      if (sneak != null) {
         this.moveSneak = sneak;
      }
      if (sprint != null) {
         this.moveSprint = sprint;
      }
      this.moveActive = true;
      Map<String, Object> result = new LinkedHashMap<>();
      result.put("ok", true);
      result.put("active", true);
      result.put("forward", this.moveForward);
      result.put("strafe", this.moveStrafe);
      result.put("jump", this.moveJump);
      result.put("sneak", this.moveSneak);
      result.put("sprint", this.moveSprint);
      this.respond(exchange, 200, result);
   }

   private void handleClickPost(HttpExchange exchange) throws IOException {
      JsonObject body = this.readJson(exchange);
      if (body == null) {
         body = new JsonObject();
      }
      String button = fieldString(body, "button", "left").toLowerCase(Locale.ROOT);
      if (!"left".equals(button) && !"right".equals(button)) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "button must be left or right"));
         return;
      }
      String action = fieldString(body, "action", "click").toLowerCase(Locale.ROOT);
      if (!"click".equals(action) && !"press".equals(action) && !"release".equals(action)) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "action must be click, press or release"));
         return;
      }
      String finalButton = button;
      String finalAction = action;
      mcExecute(() -> {
         Minecraft mc = ClientAccess.mc();
         if (mc == null || mc.player == null) {
            return;
         }
         KeyMapping key = "right".equals(finalButton) ? mc.options.keyUse : mc.options.keyAttack;
         InputConstants.Key inputKey = key.key;
         if ("press".equals(finalAction)) {
            key.setDown(true);
            KeyMapping.click(inputKey);
         } else if ("release".equals(finalAction)) {
            key.setDown(false);
         } else {
            KeyMapping.click(inputKey);
         }
      });
      Map<String, Object> result = new LinkedHashMap<>();
      result.put("ok", true);
      result.put("queued", true);
      result.put("button", button);
      result.put("action", action);
      this.respond(exchange, 200, result);
   }

   // ---------------------------------------------------------------------
   // Packets
   // ---------------------------------------------------------------------

   private void handlePacketPost(HttpExchange exchange) throws IOException {
      JsonObject body = this.readJson(exchange);
      if (body == null) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "body must be a JSON object"));
         return;
      }
      String type = fieldString(body, "type", "").toLowerCase(Locale.ROOT);
      if (type.isEmpty()) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "missing type"));
         return;
      }
      if (("chat".equals(type) || "command".equals(type)) && !this.allowChatSetting.getValue()) {
         this.respond(exchange, 403, Map.of("ok", false, "error", "AllowChat is off"));
         return;
      }
      switch (type) {
         case "chat": {
            String text = fieldString(body, "text", "");
            if (text.isEmpty() || text.indexOf('\n') >= 0 || text.indexOf('\r') >= 0 || text.length() > 256) {
               this.respond(exchange, 400, Map.of("ok", false, "error", "bad chat text"));
               return;
            }
            break;
         }
         case "command": {
            String command = fieldString(body, "command", "");
            if (command.isBlank()) {
               this.respond(exchange, 400, Map.of("ok", false, "error", "missing command"));
               return;
            }
            break;
         }
         case "slot": {
            Double slot = fieldDouble(body, "slot");
            if (slot == null || slot < 0.0D || slot > 8.0D || slot != Math.floor(slot)) {
               this.respond(exchange, 400, Map.of("ok", false, "error", "slot must be 0..8"));
               return;
            }
            break;
         }
         case "move": {
            if (fieldDouble(body, "x") == null
               && fieldDouble(body, "y") == null
               && fieldDouble(body, "z") == null
               && fieldDouble(body, "yaw") == null
               && fieldDouble(body, "pitch") == null) {
               this.respond(exchange, 400, Map.of("ok", false, "error", "need x, y, z, yaw or pitch"));
               return;
            }
            break;
         }
         case "swing":
         case "use":
         case "drop":
         case "swap":
            break;
         default:
            this.respond(exchange, 400, Map.of("ok", false, "error", "unknown type", "type", type));
            return;
      }
      JsonObject bodyCopy = body;
      mcExecute(() -> this.sendPacketAction(bodyCopy, type));
      Map<String, Object> result = new LinkedHashMap<>();
      result.put("ok", true);
      result.put("queued", true);
      result.put("type", type);
      this.respond(exchange, 200, result);
   }

   private void sendPacketAction(JsonObject body, String type) {
      Minecraft mc = ClientAccess.mc();
      if (mc == null) {
         return;
      }
      LocalPlayer player = mc.player;
      if (player == null || player.connection == null) {
         return;
      }
      switch (type) {
         case "chat": {
            String text = fieldString(body, "text", "");
            if (!text.isEmpty()) {
               player.connection.sendChat(text);
            }
            break;
         }
         case "command": {
            String command = fieldString(body, "command", "").trim();
            if (command.startsWith("/")) {
               command = command.substring(1);
            }
            if (!command.isEmpty()) {
               player.connection.sendCommand(command);
            }
            break;
         }
         case "swing":
            PacketSender.sendSwing(handFromBody(body));
            break;
         case "use":
            PacketSender.sendUseItem(handFromBody(body));
            break;
         case "slot": {
            Double slot = fieldDouble(body, "slot");
            if (slot != null) {
               InventoryUtils.selectHotbarSlot((int)Math.round(slot));
            }
            break;
         }
         case "drop": {
            Boolean all = fieldBoolean(body, "all");
            boolean dropAll = Boolean.TRUE.equals(all);
            PacketSender.sendPlayerAction(
               dropAll
                  ? ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS
                  : ServerboundPlayerActionPacket.Action.DROP_ITEM,
               BlockPos.ZERO,
               Direction.DOWN
            );
            break;
         }
         case "swap":
            PacketSender.sendSwapOffhand();
            break;
         case "move": {
            Double x = fieldDouble(body, "x");
            Double y = fieldDouble(body, "y");
            Double z = fieldDouble(body, "z");
            Double yaw = fieldDouble(body, "yaw");
            Double pitch = fieldDouble(body, "pitch");
            Boolean onGround = fieldBoolean(body, "onGround");
            double targetX = x == null ? player.getX() : x;
            double targetY = y == null ? player.getY() : y;
            double targetZ = z == null ? player.getZ() : z;
            float targetYaw = yaw == null ? player.getYRot() : yaw.floatValue();
            float targetPitch = pitch == null ? player.getXRot() : pitch.floatValue();
            boolean targetOnGround = onGround == null ? player.onGround() : onGround;
            PacketSender.sendPositionRotation(
               targetX, targetY, targetZ, targetYaw, targetPitch, targetOnGround
            );
            break;
         }
         default:
            break;
      }
   }

   private static InteractionHand handFromBody(JsonObject body) {
      String hand = fieldString(body, "hand", "main");
      return "off".equalsIgnoreCase(hand) || "offhand".equalsIgnoreCase(hand)
         ? InteractionHand.OFF_HAND
         : InteractionHand.MAIN_HAND;
   }

   private void handleRuleAdd(HttpExchange exchange) throws IOException {
      JsonObject body = this.readJson(exchange);
      if (body == null) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "body must be a JSON object"));
         return;
      }
      String action = fieldString(body, "action", "block").toLowerCase(Locale.ROOT);
      if (!"block".equals(action) && !"modify".equals(action)) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "action must be block or modify"));
         return;
      }
      String dir = fieldString(body, "dir", "out").toLowerCase(Locale.ROOT);
      if (!"out".equals(dir) && !"in".equals(dir) && !"both".equals(dir)) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "dir must be out, in or both"));
         return;
      }
      if ("modify".equals(action) && !"out".equals(dir)) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "modify supports out packets only"));
         return;
      }
      String name = fieldString(body, "name", "").trim();
      if (name.isEmpty()) {
         if ("modify".equals(action)) {
            name = "move";
         } else {
            this.respond(exchange, 400, Map.of("ok", false, "error", "missing packet name"));
            return;
         }
      }
      Map<String, Object> rule = new LinkedHashMap<>();
      rule.put("id", this.ruleCounter.incrementAndGet());
      rule.put("action", action);
      rule.put("dir", dir);
      rule.put("name", name);
      if ("modify".equals(action)) {
         for (String key : List.of("x", "y", "z", "yaw", "pitch")) {
            Double value = fieldDouble(body, key);
            if (value != null) {
               if (!Double.isFinite(value)) {
                  this.respond(exchange, 400, Map.of("ok", false, "error", key + " must be finite"));
                  return;
               }
               rule.put(key, value);
            }
         }
         Boolean onGround = fieldBoolean(body, "onGround");
         if (onGround != null) {
            rule.put("onGround", onGround);
         }
         if (rule.size() <= 4) {
            this.respond(exchange, 400, Map.of(
               "ok", false, "error", "modify needs at least one of x, y, z, yaw, pitch, onGround"
            ));
            return;
         }
      }
      synchronized (this.packetRules) {
         this.packetRules.add(rule);
      }
      Map<String, Object> result = new LinkedHashMap<>();
      result.put("ok", true);
      result.put("rule", rule);
      this.respond(exchange, 200, result);
   }

   private void handleRuleRemove(HttpExchange exchange) throws IOException {
      JsonObject body = this.readJson(exchange);
      Integer id = null;
      if (body != null) {
         Double value = fieldDouble(body, "id");
         if (value != null) {
            id = (int)Math.round(value);
         }
      }
      if (id == null) {
         String raw = this.queryString(exchange, "id", null);
         if (raw != null) {
            try {
               id = Integer.parseInt(raw);
            } catch (NumberFormatException ignored) {
            }
         }
      }
      if (id == null) {
         this.respond(exchange, 400, Map.of("ok", false, "error", "missing rule id"));
         return;
      }
      final int targetId = id;
      boolean removed;
      synchronized (this.packetRules) {
         removed = this.packetRules.removeIf(rule -> {
            Object ruleId = rule.get("id");
            return ruleId instanceof Number number && number.intValue() == targetId;
         });
      }
      if (!removed) {
         this.respond(exchange, 404, Map.of("ok", false, "error", "unknown rule id"));
         return;
      }
      this.respond(exchange, 200, Map.of("ok", true, "removed", targetId));
   }

   // ---------------------------------------------------------------------
   // Shared helpers
   // ---------------------------------------------------------------------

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
      body.put("yaw", this.yaw);
      body.put("pitch", this.pitch);
      body.put("onGround", this.onGround);
      body.put("sprinting", this.sprinting);
      body.put("sneaking", this.sneaking);
      body.put("health", this.health);
      body.put("absorption", this.absorption);
      body.put("horizontalCollision", this.horizontalCollision);
      body.put("food", this.food);
      body.put("heldSlot", this.heldSlot);
      body.put("moving", this.moveActive);
      body.put("moveForward", this.moveForward);
      body.put("moveStrafe", this.moveStrafe);
      body.put("moveJump", this.moveJump);
      body.put("moveSneak", this.moveSneak);
      body.put("moveSprint", this.moveSprint);
      body.put("reconnecting", this.reconnecting);
      body.put("requests", this.requestCount.get());
      body.put("packetsLogged", this.packets.size());
      body.put("rules", this.packetRules.size());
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
      String raw = this.queryString(exchange, name, null);
      if (raw == null) {
         return fallback;
      }
      try {
         return Integer.parseInt(raw);
      } catch (NumberFormatException ignored) {
         return fallback;
      }
   }

   private String queryString(HttpExchange exchange, String name, String fallback) {
      String query = exchange.getRequestURI().getQuery();
      if (query == null) {
         return fallback;
      }
      for (String pair : query.split("&")) {
         String[] parts = pair.split("=", 2);
         if (parts.length == 2 && name.equals(parts[0])) {
            try {
               return java.net.URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
            } catch (RuntimeException ignored) {
               return parts[1];
            }
         }
      }
      return fallback;
   }

   private JsonObject readJson(HttpExchange exchange) throws IOException {
      String text = this.readBody(exchange).trim();
      if (text.isEmpty()) {
         return null;
      }
      try {
         JsonElement element = JsonParser.parseString(text);
         return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
      } catch (RuntimeException invalid) {
         return null;
      }
   }

   private static boolean hasField(JsonObject body, String name) {
      return body != null && body.has(name) && !body.get(name).isJsonNull();
   }

   private static JsonElement fieldValue(JsonObject body, String name) {
      return hasField(body, name) ? body.get(name) : null;
   }

   private static String fieldString(JsonObject body, String name, String fallback) {
      if (!hasField(body, name)) {
         return fallback;
      }
      try {
         JsonElement element = body.get(name);
         if (element.isJsonPrimitive()) {
            return element.getAsString();
         }
      } catch (RuntimeException ignored) {
      }
      return fallback;
   }

   private static Double fieldDouble(JsonObject body, String name) {
      if (!hasField(body, name)) {
         return null;
      }
      try {
         JsonElement element = body.get(name);
         if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            return element.getAsDouble();
         }
      } catch (RuntimeException ignored) {
      }
      return null;
   }

   private static Boolean fieldBoolean(JsonObject body, String name) {
      if (!hasField(body, name)) {
         return null;
      }
      try {
         JsonElement element = body.get(name);
         if (element.isJsonPrimitive()) {
            if (element.getAsJsonPrimitive().isBoolean()) {
               return element.getAsBoolean();
            }
            if (element.getAsJsonPrimitive().isNumber()) {
               return element.getAsDouble() != 0.0D;
            }
         }
      } catch (RuntimeException ignored) {
      }
      return null;
   }

   /** Accepts a number or true/false (true = 1, false = 0). */
   private static Double movementNumber(JsonElement element) {
      if (element == null || element.isJsonNull() || !element.isJsonPrimitive()) {
         return null;
      }
      try {
         if (element.getAsJsonPrimitive().isBoolean()) {
            return element.getAsBoolean() ? 1.0D : 0.0D;
         }
         if (element.getAsJsonPrimitive().isNumber()) {
            return element.getAsDouble();
         }
      } catch (RuntimeException ignored) {
      }
      return null;
   }

   private static String jsonValueText(JsonElement element) {
      if (element == null || element.isJsonNull()) {
         return "";
      }
      try {
         if (element.isJsonPrimitive()) {
            return element.getAsString();
         }
      } catch (RuntimeException ignored) {
      }
      return element.toString();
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

   private void respondQuietly(HttpExchange exchange, int status, Object payload) {
      try {
         this.respond(exchange, status, payload);
      } catch (IOException ignored) {
      }
   }
}
