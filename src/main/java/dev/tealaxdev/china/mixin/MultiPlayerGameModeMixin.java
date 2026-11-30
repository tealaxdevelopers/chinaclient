package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeHandleInventoryMouseClickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {
   @Shadow
   @Final
   private Minecraft minecraft;

//#if MC_1_21_11
   @Inject(method = "handleInventoryMouseClick", at = @At("HEAD"), cancellable = true)
//#else
   @Inject(method = "handleContainerInput", at = @At("HEAD"), cancellable = true)
//#endif
   private void onInventoryMouseClickHead(
//#if MC_1_21_11
      int containerId, int slotId, int mouseButton, ClickType clickType, Player actingPlayer, CallbackInfo callback
//#else
      int containerId, int slotId, int mouseButton, ContainerInput clickType, Player actingPlayer, CallbackInfo callback
//#endif
   ) {
      if (this.minecraft.player == actingPlayer) {
         MultiPlayerGameModeHandleInventoryMouseClickEvent event = new MultiPlayerGameModeHandleInventoryMouseClickEvent(containerId, slotId, mouseButton, clickType);
         ClientAccess.eventBus
            .post(event);
         if (event.isCancelled()) {
            callback.cancel();
         }
      }
   }

//#if MC_1_21_11
   @Inject(method = "handleInventoryMouseClick", at = @At("TAIL"), cancellable = true)
//#else
   @Inject(method = "handleContainerInput", at = @At("TAIL"), cancellable = true)
//#endif
   private void onInventoryMouseClickTail(
//#if MC_1_21_11
      int containerId, int slotId, int mouseButton, ClickType clickType, Player actingPlayer, CallbackInfo callback
//#else
      int containerId, int slotId, int mouseButton, ContainerInput clickType, Player actingPlayer, CallbackInfo callback
//#endif
   ) {
      if (this.minecraft.player == actingPlayer) {
         MultiPlayerGameModeHandleInventoryMouseClickEvent.After event = new MultiPlayerGameModeHandleInventoryMouseClickEvent.After(
            containerId, slotId, mouseButton, clickType
         );
         ClientAccess.eventBus
            .post(event);
         if (event.isCancelled()) {
            callback.cancel();
         }
      }
   }

   @Inject(
//#if MC_1_21_11
      method = "handleInventoryMouseClick",
//#else
      method = "handleContainerInput",
//#endif
      at = @At(
         value = "INVOKE",
         // handleContainerInput/handleInventoryMouseClick has TWO HashedStack.create
         // calls in both 26.1.2 and 1.21.11: the first is inside the per-slot
         // hash loop, the second hashes the carried stack right before the
         // ServerboundContainerClickPacket is built. Without an ordinal Mixin
         // injects at both, so AfterStackHash fired twice per click and NoSlow's
         // strict inventory mode queued/replayed the click a second time.
         target = "Lnet/minecraft/network/HashedStack;create(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/network/HashedPatchMap$HashGenerator;)Lnet/minecraft/network/HashedStack;",
         ordinal = 1,
         shift = Shift.AFTER
      ),
      cancellable = true
   )
   private void onInventoryMouseClickAfterStackHash(
//#if MC_1_21_11
      int containerId, int slotId, int mouseButton, ClickType clickType, Player actingPlayer, CallbackInfo callback
//#else
      int containerId, int slotId, int mouseButton, ContainerInput clickType, Player actingPlayer, CallbackInfo callback
//#endif
   ) {
      if (this.minecraft.player == actingPlayer) {
         MultiPlayerGameModeHandleInventoryMouseClickEvent.AfterStackHash event = new MultiPlayerGameModeHandleInventoryMouseClickEvent.AfterStackHash(
            containerId, slotId, mouseButton, clickType
         );
         ClientAccess.eventBus
            .post(event);
         if (event.isCancelled()) {
            callback.cancel();
         }
      }
   }

   @WrapWithCondition(
//#if MC_1_21_11
      method = "handleInventoryMouseClick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;clicked(IILnet/minecraft/world/inventory/ClickType;Lnet/minecraft/world/entity/player/Player;)V")
//#else
      method = "handleContainerInput",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;clicked(IILnet/minecraft/world/inventory/ContainerInput;Lnet/minecraft/world/entity/player/Player;)V")
//#endif
   )
   private boolean shouldApplyContainerClick(
//#if MC_1_21_11
      AbstractContainerMenu menu, int slotId, int mouseButton, ClickType clickType, Player actingPlayer
//#else
      AbstractContainerMenu menu, int slotId, int mouseButton, ContainerInput clickType, Player actingPlayer
//#endif
   ) {
      if (this.minecraft.player == actingPlayer) {
         MultiPlayerGameModeHandleInventoryMouseClickEvent.BeforeContainerClick event = new MultiPlayerGameModeHandleInventoryMouseClickEvent.BeforeContainerClick();
         ClientAccess.eventBus
            .post(event);
         return !event.isCancelled();
      } else {
         return true;
      }
   }
}

