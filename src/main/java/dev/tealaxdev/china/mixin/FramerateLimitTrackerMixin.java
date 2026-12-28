package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.platform.FramerateLimitTracker;
import com.mojang.blaze3d.platform.FramerateLimitTracker.FramerateThrottleReason;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.modules.misc.UnfocusedFPSModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FramerateLimitTracker.class)
public class FramerateLimitTrackerMixin {
   @Shadow
   private int framerateLimit;

//#if MC_26_2
   @ModifyExpressionValue(method = "getThrottleReason", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;screen()Lnet/minecraft/client/gui/screens/Screen;"))
//#else
   @ModifyExpressionValue(method = "getThrottleReason", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;screen:Lnet/minecraft/client/gui/screens/Screen;"))
//#endif
   private Screen cnclient$ignoreClientScreenForThrottle(Screen screen) {
      return screen instanceof ClientScreen ? null : screen;
   }

   @Inject(method = "getFramerateLimit", at = @At("HEAD"), cancellable = true)
   private void cnclient$capFpsWhileUnfocused(CallbackInfoReturnable<Integer> callback) {
      UnfocusedFPSModule module = ClientContext.getModule(UnfocusedFPSModule.class);
      if (module == null || !module.isToggled()) {
         return;
      }
      Minecraft minecraft = ClientAccess.mc();
      if (minecraft.isWindowActive()) {
         return;
      }
      // Keep the vanilla iconified/AFK/menu limits: only the otherwise
      // unlimited case is capped, so a high FPS value can never raise a
      // throttle vanilla already applied.
      if (((FramerateLimitTracker)(Object)this).getThrottleReason() != FramerateThrottleReason.NONE) {
         return;
      }
      callback.setReturnValue(Math.min(module.getFpsLimit(), this.framerateLimit));
   }
}
