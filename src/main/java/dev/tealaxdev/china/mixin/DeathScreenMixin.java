package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.misc.CustomDeathTextModule;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DeathScreen.class)
public class DeathScreenMixin {
   @Mutable
   @Shadow
   @Final
   private Component causeOfDeath;

   @Inject(method = "<init>", at = @At("RETURN"))
   public void applyCustomDeathText(
//#if MC_1_21_8
      Component deathMessage, boolean hardcore, CallbackInfo callback
//#else
      Component deathMessage, boolean hardcore, LocalPlayer localPlayer, CallbackInfo callback
//#endif
   ) {
      if (cnclient$DeathScreenMixin$getCustomDeathTextModule() != null
         && cnclient$DeathScreenMixin$getCustomDeathTextModule().isToggled()) {
         this.causeOfDeath = cnclient$DeathScreenMixin$getCustomDeathTextModule().getDeathText();
      }
   }
   @Unique
   private static CustomDeathTextModule cnclient$DeathScreenMixin$getCustomDeathTextModule() {
      return ClientContext.getModule(CustomDeathTextModule.class);
   }
}
