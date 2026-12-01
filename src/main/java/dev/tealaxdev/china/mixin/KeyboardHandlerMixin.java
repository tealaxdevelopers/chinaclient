package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.modules.misc.BetterChatModule;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.InputPressEvent;
import dev.tealaxdev.china.client.events.KeyboardHandlerCharTypedEvent;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
   @Shadow
   @Final
   private Minecraft minecraft;

   //#if MC_1_21_8
   @Inject(method = "keyPress", at = @At("HEAD"))
   private void postKeyPressEvent1218(long windowHandle, int key, int scanCode, int action, int modifiers, CallbackInfo callback) {
      if (windowHandle == this.minecraft.getWindow().handle() && key >= 0 && this.minecraft.screen == null && action == 1) {
         InputPressEvent event = new InputPressEvent(key, false);
         ClientAccess.eventBus.post(event);
         if (event.isCancelled()) callback.cancel();
      }
   }
   //#else
   // Pin the last KeyMapping.set call: it is the real key-down path.
   @Inject(method = "keyPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;set(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)V", ordinal = 3, shift = Shift.BEFORE), cancellable = true)
   private void postKeyPressEvent(
      long windowHandle, int action, net.minecraft.client.input.KeyEvent keyEvent, CallbackInfo callback
   ) {
      if (keyEvent.key() >= 0 && this.minecraft.screen == null && action == 1) {
         InputPressEvent event = new InputPressEvent(keyEvent.key(), false);
         ClientAccess.eventBus
            .post(event);
         if (event.isCancelled()) {
            callback.cancel();
         }
      }
   }
   //#endif

   //#if MC_1_21_8
   @Inject(method = "charTyped", at = @At("HEAD"))
   public void postCharTypedEvent1218(long windowHandle, int codePoint, int modifiers, CallbackInfo callback) {
      if (this.minecraft.screen == null && windowHandle == this.minecraft.getWindow().handle()) {
         KeyboardHandlerCharTypedEvent event = new KeyboardHandlerCharTypedEvent(codePoint);
         ClientAccess.eventBus.post(event);
      }
   }
   //#else
   @Inject(method = "charTyped", at = @At("HEAD"))
   public void postCharTypedEvent(
      long windowHandle, net.minecraft.client.input.CharacterEvent characterEvent, CallbackInfo callback
   ) {
      if (this.minecraft.screen == null && windowHandle == this.minecraft.getWindow().handle()) {
         KeyboardHandlerCharTypedEvent event = new KeyboardHandlerCharTypedEvent(characterEvent.codepoint());
         ClientAccess.eventBus
            .post(event);
      }
   }
   //#endif

   //#if MC_1_21_8
   @Inject(method = "handleDebugKeys", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;clearMessages(Z)V", shift = Shift.BEFORE))
   private void beginDebugChatClear1218(int key, CallbackInfoReturnable<Boolean> callback) {
      if (key == 0x57) BetterChatModule.clearingChatFromDebugKey = true;
   }

   @Inject(method = "handleDebugKeys", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;clearMessages(Z)V", shift = Shift.AFTER))
   private void endDebugChatClear1218(int key, CallbackInfoReturnable<Boolean> callback) {
      BetterChatModule.clearingChatFromDebugKey = false;
   }
   //#else
   @Inject(method = "handleDebugKeys", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;clearMessages(Z)V", shift = Shift.BEFORE))
   private void beginDebugChatClear(
      net.minecraft.client.input.KeyEvent keyEvent, CallbackInfoReturnable<Boolean> callback
   ) {
      BetterChatModule.clearingChatFromDebugKey = true;
   }

   @Inject(method = "handleDebugKeys", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;clearMessages(Z)V", shift = Shift.AFTER))
   private void endDebugChatClear(
      net.minecraft.client.input.KeyEvent keyEvent, CallbackInfoReturnable<Boolean> callback
   ) {
      BetterChatModule.clearingChatFromDebugKey = false;
   }
   //#endif
}
