package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.ElytraOnPlayerSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ElytraOnPlayerSoundInstance.class)
public abstract class ElytraOnPlayerSoundInstanceMixin extends AbstractTickableSoundInstance {

   protected ElytraOnPlayerSoundInstanceMixin(SoundEvent sound, SoundSource source, RandomSource random) {
      super(sound, source, random);
   }

   @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
   private void muteElytraFlightSound(CallbackInfo callback) {
      if (cnclient$ElytraOnPlayerSoundInstanceMixin$getElytrafly().isToggled() && cnclient$ElytraOnPlayerSoundInstanceMixin$getElytrafly().muteElytraSetting.getValue()) {
         this.volume = 0.0F;
         callback.cancel();
      }
   }
   @Unique
   private static ElytraFlyModule cnclient$ElytraOnPlayerSoundInstanceMixin$getElytrafly() {
      return ClientContext.getModule(ElytraFlyModule.class);
   }
}
