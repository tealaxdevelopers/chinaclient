package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ClientPacketListenerHandleExplosionEvent;
import dev.tealaxdev.china.client.events.ClientPacketListenerHandleOpenSignEditorEvent;
import dev.tealaxdev.china.client.events.ClientPacketListenerHandleSetEntityMotionEvent;
import dev.tealaxdev.china.client.events.BlockUpdateAppliedEvent;
import dev.tealaxdev.china.client.events.SelectedSlotChangeEvent;
import dev.tealaxdev.china.client.modules.exploit.FastLatencyModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import java.util.Optional;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
//#if MC_1_21_11
   private static final FastLatencyModule vanillaPingModule = ClientContext.getModule(FastLatencyModule.class);
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
//#if MC_1_21_8
   @Unique
   private static boolean cnclient$rewritingMotion;
//#endif
//#else
   @Unique
   private static boolean cnclient$rewritingMotion;
//#endif

   @Inject(
      method = "handleExplosion",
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
   private void handleExplosionMotion(ClientboundExplodePacket packet, CallbackInfo callback) {
      ClientPacketListenerHandleExplosionEvent event = new ClientPacketListenerHandleExplosionEvent(packet);
      ClientAccess.eventBus
         .post(event);
      if (event.isCancelled()) {
         callback.cancel();
      } else {
         ClientboundExplodePacketAccessor packetAccess = (ClientboundExplodePacketAccessor)(Object)packet;
         Vec3 eventVelocity = new Vec3(
            event.getVelocityX(),
            event.getVelocityY(),
            event.getVelocityZ()
         );
         packetAccess.setVelocity(Optional.of(eventVelocity));
      }
   }

   @Inject(
      method = "handleSetEntityMotion",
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
   private void handleEntityMotion(ClientboundSetEntityMotionPacket packet, CallbackInfo callback) {
//#if MC_1_21_8
      if (cnclient$rewritingMotion) {
         return;
      }
//#else
//#if MC_1_21_11
//#else
      if (cnclient$rewritingMotion) {
         return;
      }

//#endif
//#endif
      ClientPacketListenerHandleSetEntityMotionEvent event = new ClientPacketListenerHandleSetEntityMotionEvent(packet);
      ClientAccess.eventBus
         .post(event);
      if (event.isCancelled()) {
         callback.cancel();
      } else if (event.isVelocityModified()) {
//#if MC_1_21_8
         callback.cancel();
         ClientboundSetEntityMotionPacket rewritten = new ClientboundSetEntityMotionPacket(
            packet.getId(),
            new Vec3(
               event.getVelocityX(),
               event.getVelocityY(),
               event.getVelocityZ()
            )
         );
         cnclient$rewritingMotion = true;
         try {
            rewritten.handle((ClientGamePacketListener)this);
         } finally {
            cnclient$rewritingMotion = false;
         }
//#else
//#if MC_1_21_11
         ClientboundSetEntityMotionPacketAccessor packetAccess = (ClientboundSetEntityMotionPacketAccessor)packet;
         packetAccess.setVelocity(
//#else
         // 26.1.2 made the packet an immutable record; replay the handler with the
         // rewritten velocity instead of mutating the original packet instance.
         callback.cancel();
         ClientboundSetEntityMotionPacket rewritten = new ClientboundSetEntityMotionPacket(
            packet.id(),
//#endif
            new Vec3(
               event.getVelocityX(),
               event.getVelocityY(),
               event.getVelocityZ()
            )
         );
//#if MC_1_21_11
//#else
         cnclient$rewritingMotion = true;
         try {
            rewritten.handle((ClientGamePacketListener)this);
         } finally {
            cnclient$rewritingMotion = false;
         }
//#endif
//#endif
      }
   }

   @Inject(method = "handleAddEntity", at = @At("HEAD"), cancellable = true)
   private void suppressRemovedEntitySpawn(ClientboundAddEntityPacket packet, CallbackInfo callback) {
//#if MC_1_21_11
      if (noRenderModule.isToggled()) {
//#else
      if (cnclient$ClientPacketListenerMixin$getNoRenderModule().isToggled()) {
//#endif
         if (packet != null
            && packet.getType() != null
//#if MC_1_21_11
            && noRenderModule.shouldHideEntityType(
//#else
            && cnclient$ClientPacketListenerMixin$getNoRenderModule().shouldHideEntityType(
//#endif
               packet.getType()
            )
//#if MC_1_21_11
            && noRenderModule.removalSetting.getValue()
//#else
            && cnclient$ClientPacketListenerMixin$getNoRenderModule().removalSetting.getValue()
//#endif
               == NoRenderModule.RemovalChoice.FULL) {
            callback.cancel();
         }
      }
   }

   @Inject(
      method = "handleSetHeldSlot",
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
   private void onHandleSetHeldSlot(ClientboundSetHeldSlotPacket packet, CallbackInfo callback) {
      SelectedSlotChangeEvent.ClientPacketListenerHandleSetHeldSlotEvent slotEvent = new SelectedSlotChangeEvent.ClientPacketListenerHandleSetHeldSlotEvent(packet.slot());
      ClientAccess.eventBus
         .post(slotEvent);
      if (slotEvent.isCancelled()) {
         callback.cancel();
      }
   }

   @Inject(method = {"handleBlockUpdate", "handleChunkBlocksUpdate"}, at = @At("TAIL"))
   private void onBlockUpdatesApplied(CallbackInfo callback) {
      ClientAccess.eventBus
         .post(new BlockUpdateAppliedEvent());
   }

   @Inject(
      method = "handleOpenSignEditor",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;openTextEdit(Lnet/minecraft/world/level/block/entity/SignBlockEntity;Z)V", shift = Shift.BEFORE),
      cancellable = true
   )
   private void onOpenSignEditor(
      ClientboundOpenSignEditorPacket packet, CallbackInfo callback, @Local SignBlockEntity sign
   ) {
      ClientPacketListenerHandleOpenSignEditorEvent event = new ClientPacketListenerHandleOpenSignEditorEvent(packet.getPos(), sign, packet.isFrontText());
      ClientAccess.eventBus
         .post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

   @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/DebugScreenOverlay;showNetworkCharts()Z"))
   private boolean shouldShowNetworkCharts(boolean originalVisible) {
//#if MC_1_21_11
      return vanillaPingModule.isVanillaPingEnabled()
//#else
      return cnclient$ClientPacketListenerMixin$getVanillaPingModule().isVanillaPingEnabled()
//#endif
         ? false
         : originalVisible;
   }
//#if MC_1_21_11
//#else
   @Unique
   private static FastLatencyModule cnclient$ClientPacketListenerMixin$getVanillaPingModule() {
      return ClientContext.getModule(FastLatencyModule.class);
   }
   @Unique
   private static NoRenderModule cnclient$ClientPacketListenerMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
//#endif
}

