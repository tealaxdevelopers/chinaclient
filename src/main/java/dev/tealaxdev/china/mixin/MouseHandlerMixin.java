package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.InputPressEvent;
import dev.tealaxdev.china.client.events.MouseHandlerOnScrollEvent;
import dev.tealaxdev.china.client.events.MouseHandlerTurnPlayerEvent;
import net.minecraft.client.MouseHandler;
//#if MC_1_21_8
//#else
import net.minecraft.client.input.MouseButtonInfo;
//#endif
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {

//#if MC_1_21_8
   @Inject(method = "onPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;set(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)V", shift = Shift.BEFORE), cancellable = true)
//#else
   @Inject(method = "onButton", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;set(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)V", shift = Shift.BEFORE), cancellable = true)
//#endif
   private void postMouseButtonPressEvent(
      //#if MC_1_21_8
      long windowHandle, int button, int action, int modifiers, CallbackInfo callback
      //#else
      long windowHandle, MouseButtonInfo buttonInfo, int action, CallbackInfo callback
      //#endif
   ) {
      if (action != 1) {
         return;
      }
      //#if MC_1_21_8
      InputPressEvent event = new InputPressEvent(button, true);
      //#else
      InputPressEvent event = new InputPressEvent(buttonInfo.button(), true);
      //#endif
      ClientAccess.eventBus.post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

   @WrapWithCondition(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
   private boolean allowPlayerTurn(
      LocalPlayer player, double yawDelta, double pitchDelta
   ) {
      MouseHandlerTurnPlayerEvent event = new MouseHandlerTurnPlayerEvent(yawDelta, pitchDelta);
      ClientAccess.eventBus.post(event);
      return !event.isCancelled();
   }

   @Inject(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z", shift = Shift.BEFORE), cancellable = true)
   private void postMouseScrollEvent(
      long windowHandle, double horizontalScroll, double verticalScroll, CallbackInfo callback
   ) {
      MouseHandlerOnScrollEvent event = new MouseHandlerOnScrollEvent(horizontalScroll, verticalScroll);
      ClientAccess.eventBus.post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }
}
