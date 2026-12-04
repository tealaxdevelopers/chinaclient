package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
//#else
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.world.clock.WorldClocks;
//#endif
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.tealaxdev.china.client.modules.render.AmbienceModule;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ClientPacketListenerHandleMoveVehicleEvent;
import dev.tealaxdev.china.client.events.ClientPacketListenerSendChatEvent;
import dev.tealaxdev.china.client.managers.CommandRegistry;
import dev.tealaxdev.china.client.modules.exploit.FastLatencyModule;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.modules.misc.BetterChatModule;
//#endif
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerChatTimeMixin {
//#if MC_1_21_11
   private static final AmbienceModule ambienceModule = ClientContext.getModule(AmbienceModule.class);
   private static final FastLatencyModule fastLatencyModule = ClientContext.getModule(FastLatencyModule.class);
//#else
   @Unique
   private static AmbienceModule getAmbience() {
      AmbienceModule instance = AmbienceModule.getInstance();
      return instance != null ? instance : ClientContext.getModule(AmbienceModule.class);
   }

   @Unique
   private static FastLatencyModule getFastLatency() {
      return ClientContext.getModule(FastLatencyModule.class);
   }

//#endif
   @Shadow
   private ClientLevel level;
   @Unique
   private ClientPacketListenerSendChatEvent sendChatEvent;

   @Inject(method = "sendChat", at = @At("HEAD"), cancellable = true)
   private void executeClientCommand(String command, CallbackInfo callback) {
      if (command.startsWith(CommandRegistry.getPrefix())) {
         CommandRegistry.executeCommand(command.substring(CommandRegistry.getPrefix().length()));
         callback.cancel();
      }
   }

//#if MC_1_21_11
//#else
   @ModifyVariable(method = "sendCommand", at = @At("HEAD"), argsOnly = true)
   private String rewriteReplyCommand(String command) {
      BetterChatModule betterChat = BetterChatModule.getInstance();
      if (betterChat == null || !betterChat.isToggled()) {
         return command;
      }
      return betterChat.rewriteOutgoingCommand(command);
   }

//#endif
   @ModifyVariable(
      method = "sendChat",
      at = @At(value = "INVOKE", target = "Ljava/time/Instant;now()Ljava/time/Instant;", shift = Shift.BEFORE),
      argsOnly = true
   )
   private String postSendChatEvent(String message) {
      this.sendChatEvent = new ClientPacketListenerSendChatEvent(message);
      ClientAccess.eventBus.post(this.sendChatEvent);
      return this.sendChatEvent.getMessage();
   }

   @Inject(
      method = "sendChat",
      at = @At(value = "INVOKE", target = "Ljava/time/Instant;now()Ljava/time/Instant;", shift = Shift.AFTER),
      cancellable = true
   )
   private void cancelSendChatFromEvent(CallbackInfo callback) {
      if (this.sendChatEvent != null && this.sendChatEvent.isCancelled()) {
         callback.cancel();
      }
   }

   @Inject(
      method = "handleSetTime",
      at = @At(
         value = "INVOKE",
//#if MC_1_21_8
         target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",
//#else
         target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",
//#endif
         shift = Shift.AFTER
      ),
      cancellable = true
   )
   private void overrideServerTimeForAmbience(ClientboundSetTimePacket packet, CallbackInfo callback) {
//#if MC_1_21_11
      if (ambienceModule.isToggled() && ambienceModule.worldTimeSetting.getValue()) {
         ambienceModule.updateServerTimeSnapshot(packet.gameTime(), packet.dayTime());
         this.level.setTimeFromServer(ambienceModule.getWorldTime(), ambienceModule.getWorldTime(), false);
//#else
      AmbienceModule ambience = getAmbience();
      if (ambience != null && ambience.isToggled() && ambience.worldTimeSetting != null && ambience.worldTimeSetting.getValue()) {
         long overworldDayTime = packet.gameTime();
         for (Map.Entry<Holder<net.minecraft.world.clock.WorldClock>, net.minecraft.world.clock.ClockNetworkState> clockEntry
            : packet.clockUpdates().entrySet()) {
            if (clockEntry.getKey().is(WorldClocks.OVERWORLD)) {
               overworldDayTime = clockEntry.getValue().totalTicks();
               break;
            }
         }

         ambience.updateServerTimeSnapshot(packet.gameTime(), overworldDayTime);
         if (this.level != null) {
            this.level.setTimeFromServer(ambience.getWorldTime());
         }
//#endif
         callback.cancel();
      }
   }

   @Inject(method = "handleMoveVehicle", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;absSnapTo(DDDFF)V"), cancellable = true)
   private void postMoveVehicleEvent(ClientboundMoveVehiclePacket packet, CallbackInfo callback) {
      Vec3 vehiclePosition = packet.position();
      ClientPacketListenerHandleMoveVehicleEvent event = new ClientPacketListenerHandleMoveVehicleEvent(vehiclePosition);
      ClientAccess.eventBus.post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

   @WrapWithCondition(method = "applyPlayerInfoUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerInfo;setLatency(I)V"))
   private boolean allowPlayerInfoLatencyUpdate(PlayerInfo playerInfo, int latencyMillis) {
//#if MC_1_21_11
//#else
      FastLatencyModule fastLatency = getFastLatency();
//#endif
      return ClientAccess.cnclientMinecraft.player == null
//#if MC_1_21_11
         || !fastLatencyModule.isToggled()
//#else
         || fastLatency == null
         || !fastLatency.isToggled()
//#endif
         || !playerInfo.getProfile().id().equals(ClientAccess.cnclientMinecraft.player.getUUID());
   }
}

