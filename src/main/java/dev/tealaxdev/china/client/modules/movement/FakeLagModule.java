package dev.tealaxdev.china.client.modules.movement;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.utils.entity.SidePlayer;
import dev.tealaxdev.china.client.render.ForcedEntityLayers;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import java.awt.Color;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class FakeLagModule extends Module {
   // PacketEvent.Send is also posted from Netty threads (keepalive/pong
   // replies) while the client thread drains the queue on release, so the
   // queue must be concurrent.
   private final Queue<Packet<?>> bufferedPackets = new ConcurrentLinkedQueue<>();
   final Setting<ModeChoice> modeSetting;
   private final Setting<Boolean> cancelSetting;
   private final Setting<Integer> timeoutSetting;
   private final Setting<Boolean> autoDisableSetting;
   private final Setting<Boolean> onDamageSetting;
   private final Setting<Boolean> onRubberBandSetting;
   private final Setting<Float> onTimeSetting;
   protected final Setting<Boolean> renderSetting;
   protected final Setting<Boolean> chamsSetting;
   protected final Setting<Color> fillSetting;
   protected final Setting<Color> outlineSetting;
   protected final Setting<Float> lineWidthSetting;
   private final Setting<Boolean> packetsSetting;
   private final Setting<Boolean> movementSetting;
   private final Setting<Boolean> interactSetting;
   private final Setting<Boolean> swingSetting;
   private final Setting<Boolean> swapSetting;
   private final Setting<Boolean> interactEntitySetting;
   private final Setting<Boolean> diggingSetting;
   private final Setting<Boolean> pingSetting;
   private final Setting<Boolean> allSetting;
   private final ElapsedTimer lastReleaseTimer;
   private final ElapsedTimer enabledDurationTimer;
   private final ElapsedTimer pulseTimer;
   // Written from the packet-send thread when the first packet is buffered,
   // read by the render thread: volatile keeps the snapshot visible.
   volatile SidePlayer bufferedPlayerSnapshot;
   private AABB bufferedPositionBounds;

   private void releaseBufferedPackets() {
      boolean canSend = !this.isWorldUnavailable() && ClientAccess.mc().getConnection() != null;
      while (!this.bufferedPackets.isEmpty()) {
         Packet<?> packet = this.bufferedPackets.poll();
         if (canSend) {
            PacketSender.sendDirect(packet);
         }
      }

      this.bufferedPositionBounds = this.captureTrackedPositionBounds();
      if (this.modeSetting.getValue() == FakeLagModule.ModeChoice.PULSE) {
         this.lastReleaseTimer.reset();
      }
   }

   @Override
   public String getInfo() {
      float elapsedSeconds = (float)this.lastReleaseTimer.elapsedMillis() / 1000.0F;
      return "%.1f".formatted(Math.max(elapsedSeconds - 0.1F, 0.0F));
   }

   @Override
   public void onEnable() {
      this.lastReleaseTimer.reset();
      this.bufferedPackets.clear();
      this.bufferedPlayerSnapshot = null;
      if (this.isWorldUnavailable()) {
         this.disable();
      } else {
         this.bufferedPositionBounds = this.captureTrackedPositionBounds();
         this.enabledDurationTimer.reset();
         this.pulseTimer.reset();
      }
   }

   @Override
   public void onDisable() {
      this.releaseBufferedPackets();
      this.bufferedPlayerSnapshot = null;
      this.bufferedPositionBounds = null;
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      if (this.modeSetting.getValue() == ModeChoice.PULSE
         && this.pulseTimer.hasElapsed((this.timeoutSetting.getValue()).longValue())) {
         this.releaseBufferedPackets();
         this.pulseTimer.reset();
      }
      if (this.autoDisableSetting.getValue() && !this.onTimeSetting.isAtMinimum()) {
         double durationSeconds = this.onTimeSetting.getValue();
         if (this.enabledDurationTimer.hasElapsed(durationSeconds, TimeUnit.SECONDS)) {
            this.toggle();
         }
      }
   }

   @EventHandler(priority = -200)
   private void onConnectionSendPacketEvent(
      PacketEvent.Send event
   ) {
      // Packets are also sent during login/configuration, when there is no
      // player to snapshot yet.
      if (this.isWorldUnavailable()) {
         return;
      }

      Packet<?> packetToClassify = event.getPacket();
      if (!this.shouldBufferPacket(packetToClassify)) {
         return;
      }
      if (event.isCancelled()) {
         return;
      }
      // Only snapshot when a packet is really going to be buffered; doing it
      // for every unrelated outgoing packet allocated a SidePlayer each time.
      // The snapshot constructs an entity and reads the local player, so it
      // must stay on the client thread: keepalive/pong packets are sent from
      // Netty and simply buffer without a render snapshot. Checking the
      // snapshot (not the queue) keeps a Netty packet from permanently
      // suppressing the render snapshot for the whole buffering session.
      if (this.bufferedPlayerSnapshot == null && ClientAccess.mc().isSameThread()) {
         this.bufferedPlayerSnapshot = new SidePlayer(
            ClientAccess.mc().player
         );
         ((ForcedEntityLayers)this.bufferedPlayerSnapshot).cnclient$setForcedLayers(true);
         SidePlayer snapshot = this.bufferedPlayerSnapshot;

         Vec3 trackedPosition = ClientContext.playerStateTracker.getPacketPosition();
         snapshot.setPos(trackedPosition);
      }
      Queue<Packet<?>> packetQueue = this.bufferedPackets;
      Packet<?> packetToBuffer = event.getPacket();
      packetQueue.add(packetToBuffer);
      event.cancel();
   }

   @EventHandler
   private void onMinecraftDisconnectEvent(MinecraftDisconnectEvent event) {
      this.disable();
   }

   @EventHandler
   private void onPacketReceive(
      PacketEvent.Receive event
   ) {
      if (event.getPacket() instanceof ClientboundPlayerPositionPacket) {
         if (this.modeSetting.getValue() == FakeLagModule.ModeChoice.PULSE) {
            this.pulseTimer.clear();
         }
         this.autoDisableFromPacket(this.onRubberBandSetting);
      }

      if (event.getPacket() instanceof ClientboundDamageEventPacket damagePacket && ClientAccess.mc().player != null) {
         int damagedEntityId = damagePacket.entityId();
         if (damagedEntityId == ClientAccess.mc().player.getId()) {
            this.autoDisableFromPacket(this.onDamageSetting);
         }
      }
   }

   /**
    * Disables the module on the client thread when the triggering setting is on.
    *
    * <p>Packet.Receive handlers run on the Netty thread, but disable() releases
    * the buffered packets and reads the local player, which is client-thread
    * state. The settings are read inside the scheduled task so the decision
    * uses their current values, and disabling is idempotent.
    *
    * @param trigger the setting that requested the auto-disable
    */
   private void autoDisableFromPacket(Setting<Boolean> trigger) {
      ClientAccess.mc().execute(() -> {
         if (!this.isToggled() || !this.autoDisableSetting.getValue() || !trigger.getValue()) {
            return;
         }
         this.disable();
      });
   }

   private AABB captureTrackedPositionBounds() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || ClientContext.playerStateTracker == null) {
         return null;
      }
      AABB bounds = player.getBoundingBox();
      Vec3 bottomCenter = bounds.getBottomCenter();
      double originScale = -1.0D;
      Vec3 originOffset = bottomCenter.scale(originScale);
      bounds = bounds.move(originOffset);

      Vec3 trackedPosition = ClientContext.playerStateTracker.getPacketPosition();
      return bounds.move(trackedPosition);
   }

   private boolean shouldBufferPacket(Packet<?> packet) {
      return packet instanceof ServerboundMovePlayerPacket && this.movementSetting.getValue()
         || packet instanceof ServerboundUseItemOnPacket && this.interactSetting.getValue()
         || packet instanceof ServerboundInteractPacket && this.interactEntitySetting.getValue()
         || packet instanceof ServerboundPlayerActionPacket && this.diggingSetting.getValue()
         || packet instanceof ServerboundSwingPacket && this.swingSetting.getValue()
         || packet instanceof ServerboundSetCarriedItemPacket && this.swapSetting.getValue()
         || (packet instanceof ServerboundPongPacket
            || packet instanceof ServerboundKeepAlivePacket
            || packet instanceof ServerboundResourcePackPacket
            || packet instanceof ServerboundPingRequestPacket) && this.pingSetting.getValue()
         || this.allSetting.getValue();
   }

   public FakeLagModule() {
      super("FakeLag", "Cancels movement packets until toggled off.", ModuleCategory.MOVEMENT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", FakeLagModule.ModeChoice.BLINK));
      this.cancelSetting = this.add(new BooleanSetting("Cancel", false));
      String timeoutName = "Timeout";
      Predicate<Object> timeoutVisibility = ignored -> this.modeSetting.getValue() == ModeChoice.PULSE;
      this.timeoutSetting = this.add(new NumberSetting<>(timeoutName, 200, 50, 1000, timeoutVisibility).withUnit("ms"));
      this.autoDisableSetting = this.add(new BooleanSetting("AutoDisable", false).markVisibilityDependency());
      this.onDamageSetting = this.add(new BooleanSetting("OnDamage", false).dependsOn(this.autoDisableSetting));
      this.onRubberBandSetting = this.add(new BooleanSetting("OnRubberBand", false).dependsOn(this.autoDisableSetting));
      NumberSetting<Float> onTimeSettingValue = new NumberSetting<>("OnTime", 0.0F, 0.0F, 5.0F);
      onTimeSettingValue.withUnit("s");
      this.onTimeSetting = this.add(onTimeSettingValue.dependsOn(this.autoDisableSetting));
      this.renderSetting = this.add(new BooleanSetting("Render", true).markVisibilityDependency());
      this.chamsSetting = this.add(new BooleanSetting("Chams", false).dependsOn(this.renderSetting));
      Predicate<Object> fillVisibility = ignored -> this.renderSetting.isExpanded();
      this.fillSetting = this.add(new ColorSetting("Fill", new Color(1354603007, true), fillVisibility));
      Predicate<Object> outlineVisibility = ignored -> this.renderSetting.isExpanded();
      Color outlineDefault = new Color(1186830847, true);
      this.outlineSetting = this.add(new ColorSetting("Outline", outlineDefault, outlineVisibility));
      Predicate<Object> lineWidthVisibility = ignored -> this.renderSetting.isExpanded();
      this.lineWidthSetting = this.add(new NumberSetting<>("LineWidth", 1.0F, 0.1F, 2.0F, lineWidthVisibility));
      this.packetsSetting = this.add(new BooleanSetting("Packets", false).markAsGroup().markVisibilityDependency());
      this.movementSetting = this.add(new BooleanSetting("Movement", true).dependsOn(this.packetsSetting));
      this.interactSetting = this.add(new BooleanSetting("Interact", true).dependsOn(this.packetsSetting));
      this.swingSetting = this.add(new BooleanSetting("Swing", true).dependsOn(this.packetsSetting));
      this.swapSetting = this.add(new BooleanSetting("Swap", true).dependsOn(this.packetsSetting));
      this.interactEntitySetting = this.add(new BooleanSetting("InteractEntity", false).dependsOn(this.packetsSetting));
      this.diggingSetting = this.add(new BooleanSetting("Digging", false).dependsOn(this.packetsSetting));
      this.pingSetting = this.add(new BooleanSetting("Ping", false).dependsOn(this.packetsSetting));
      this.allSetting = this.add(new BooleanSetting("All", false).dependsOn(this.packetsSetting));
      this.lastReleaseTimer = new ElapsedTimer();
      this.enabledDurationTimer = new ElapsedTimer();
      this.pulseTimer = new ElapsedTimer();
      Setting<?> visibilitySetting = this.timeoutSetting;
      Predicate modeVisibility = ignored -> this.modeSetting.getValue() == FakeLagModule.ModeChoice.PULSE;
      visibilitySetting.addVisibilityPredicate(modeVisibility);
      visibilitySetting = this.cancelSetting;
      modeVisibility = ignored -> this.modeSetting.getValue() == FakeLagModule.ModeChoice.BLINK;
      visibilitySetting.addVisibilityPredicate(modeVisibility);
      Setting<Boolean> cancelCallbackSetting = this.cancelSetting;
      Runnable cancelCallback = () -> {
         Setting<Boolean> callbackSetting = this.cancelSetting;
         if (!callbackSetting.getValue()) {
            return;
         }
         Setting<Boolean> cancelOption = this.cancelSetting;
         cancelOption.setValue(false);
         cancelOption = this.cancelSetting;

         if (!cancelOption.isVisible()) {
            return;
         }
         if (this.isWorldUnavailable()) {
            return;
         }
         if (!this.isToggled()) {
            return;
         }
         AABB rollbackBounds = this.bufferedPositionBounds;
         Vec3 rollbackPosition = BoundingBoxUtils.getBottomCenter(
            rollbackBounds
         );
         ClientAccess.mc().player.xo = rollbackPosition.x;
         ClientAccess.mc().player.yo = rollbackPosition.y;
         ClientAccess.mc().player.zo = rollbackPosition.z;
         ClientAccess.mc().player.setPos(rollbackPosition);
         ClientAccess.mc().player.setDeltaMovement(Vec3.ZERO);
         this.bufferedPackets.clear();
         this.disable();
      };
      cancelCallbackSetting.setChangeCallback(cancelCallback);
      EventBus eventBus = ClientAccess.eventBus;
      FakeLagRenderer renderer = new FakeLagRenderer(this);
      eventBus.subscribe(renderer);
   }

   public enum ModeChoice implements NamedEntry {
      BLINK("Blink"),
      PULSE("Pulse");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      ModeChoice(String displayName) {
         this.displayName = displayName;
      }
   }
}
