package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.exploit.FakeVanillaModule;
import dev.tealaxdev.china.client.commands.PanicCommand;
import dev.tealaxdev.china.client.modules.client.UIModule;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.Checkbox.Builder;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
//#if MC_1_21_8
//#else
import net.minecraft.client.input.KeyEvent;
//#endif
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(JoinMultiplayerScreen.class)
public class JoinMultiplayerScreenMixin extends Screen {

   protected JoinMultiplayerScreenMixin(Component title) {
      super(title);
   }

   @Inject(method = "init()V", at = @At("TAIL"))
   private void addVanillaToggle(CallbackInfo callback) {
      if (!PanicCommand.unloaded) {
         Builder checkboxBuilder = Checkbox.builder(Component.nullToEmpty("Vanilla"), this.font)
            .pos(
               2,
               6
            )
            .selected(cnclient$JoinMultiplayerScreenMixin$getFakeVanillaModule().isToggled())
            .onValueChange(
               (checkbox, isSelected) -> cnclient$JoinMultiplayerScreenMixin$getFakeVanillaModule().setToggled(
                  isSelected
               )
            );
         this.addRenderableWidget(checkboxBuilder.build());
      }
   }

   @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
   private void openClickGuiOnKeyPress(
      //#if MC_1_21_8
      int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> callback
      //#else
      KeyEvent keyEvent, CallbackInfoReturnable<Boolean> callback
      //#endif
   ) {
      if (!(this.getFocused() instanceof EditBox)) {
         if (
            //#if MC_1_21_8
            keyCode
            //#else
            keyEvent.key()
            //#endif
            == cnclient$JoinMultiplayerScreenMixin$getUiModule().getKeybind()
               .code()) {
            callback.setReturnValue(false);
            callback.cancel();
            cnclient$JoinMultiplayerScreenMixin$getUiModule().enable();
            ClientContext.getClickGui()
               .open();
         }
      }
   }
   @Unique
   private static FakeVanillaModule cnclient$JoinMultiplayerScreenMixin$getFakeVanillaModule() {
      return ClientContext.getModule(FakeVanillaModule.class);
   }
   @Unique
   private static UIModule cnclient$JoinMultiplayerScreenMixin$getUiModule() {
      return ClientContext.getModule(UIModule.class);
   }
}
