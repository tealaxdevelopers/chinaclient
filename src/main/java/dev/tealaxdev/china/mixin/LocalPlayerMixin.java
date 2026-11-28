package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ItemUseEvent;
import dev.tealaxdev.china.client.modules.movement.SprintModule;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
   @Unique
   private boolean aiStepInputActive;
   @Unique
   private boolean itemUseSlowdownCancelled;

   // 0-based ordinal 3 = the 4th GETFIELD of LocalPlayer.input in aiStep ("this.input.tick()").
   // The sprint key override must be live before KeyboardInput.tick() samples keySprint;
   // ordinal 4 lands on Tutorial.onInput(this.input), after the sample and before the
   // mayfly anchor clears the flag in the same tick.
   @Inject(
      method = "aiStep",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/player/LocalPlayer;input:Lnet/minecraft/client/player/ClientInput;", ordinal = 3)
   )
   private void onAiStepBeforeInput(CallbackInfo callback) {
      ItemUseEvent.Slowdown event = new ItemUseEvent.Slowdown();
      ClientAccess.eventBus
         .post(event);
      this.itemUseSlowdownCancelled = event.isCancelled();
      this.aiStepInputActive = true;
      if (cnclient$LocalPlayerMixin$getSprintModule().isToggled()
         && cnclient$LocalPlayerMixin$getSprintModule().shouldDeferToVanillaSprinting()) {
         SprintModule.forceSprintKeyDown = true;
      }
   }

   @Inject(method = "aiStep", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Abilities;mayfly:Z"))
   private void clearSprintKeyOverride(CallbackInfo callback) {
      SprintModule.forceSprintKeyDown = false;
   }

   @Inject(method = "aiStep", at = @At("TAIL"))
   private void finishAiStepInput(CallbackInfo callback) {
      this.aiStepInputActive = false;
   }

   @Inject(method = "isUsingItem", at = @At("HEAD"), cancellable = true)
   private void suppressItemUseDuringAiStep(CallbackInfoReturnable<Boolean> callback) {
      if (this.itemUseSlowdownCancelled
         && this.aiStepInputActive) {
         callback.setReturnValue(false);
      }
   }
   @Unique
   private static SprintModule cnclient$LocalPlayerMixin$getSprintModule() {
      return ClientContext.getModule(SprintModule.class);
   }
}
