package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.SoundEnginePlayEvent;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
//#if MC_1_21_5
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#else
import net.minecraft.client.sounds.SoundEngine.PlayResult;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundEngine.class)
public class SoundEngineMixin {

   @Inject(method = "play", at = @At("HEAD"), cancellable = true)
   private void postSoundPlayEvent(
//#if MC_1_21_5
      SoundInstance sound, CallbackInfo callback
//#else
      SoundInstance sound, CallbackInfoReturnable<PlayResult> callback
//#endif
   ) {
      SoundEnginePlayEvent event = new SoundEnginePlayEvent(sound);
      ClientAccess.eventBus
         .post(event);
      if (event.isCancelled()) {
//#if MC_1_21_5
         callback.cancel();
//#else
         callback.setReturnValue(PlayResult.NOT_STARTED);
//#endif
      }
   }
}
