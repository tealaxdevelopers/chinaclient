package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
//#else
import org.spongepowered.asm.mixin.Unique;
//#endif
import dev.tealaxdev.china.client.modules.render.BlurModule;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.CommandRegistry;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.Minecraft;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
//#if MC_1_21_11
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static final BlurModule blurModule = ClientContext.getModule(BlurModule.class);
//#else
//#endif
   @Shadow
   @Nullable
   protected Minecraft minecraft;

   @Shadow
//#if MC_1_21_11
   protected abstract void renderMenuBackground(GuiGraphics graphics);
//#else
   protected abstract void extractMenuBackground(GuiGraphicsExtractor graphics);
//#endif

//#if MC_1_21_5
   @Inject(method = "handleComponentClicked", at = @At("HEAD"), cancellable = true)
   private void dispatchClientCommandAction(
      net.minecraft.network.chat.Style style, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> callback
   ) {
      if (style != null
         && style.getClickEvent() instanceof net.minecraft.network.chat.ClickEvent.RunCommand runCommand
         && runCommand.command().startsWith(CommandRegistry.getPrefix())
         && this.minecraft != null && this.minecraft.player != null) {
         this.minecraft.player.connection.sendChat(runCommand.command());
         callback.setReturnValue(true);
      }
   }
//#else
   @Inject(method = "clickCommandAction", at = @At("HEAD"), cancellable = true)
   private static void dispatchClientCommandAction(
      LocalPlayer localPlayer, String command, Screen screen, CallbackInfo callback
   ) {
      if (command.startsWith(
         CommandRegistry.getPrefix()
      )) {
         localPlayer.connection.sendChat(command);
         callback.cancel();
      }
   }
//#endif

//#if MC_1_21_11
   @Inject(method = "renderTransparentBackground", at = @At("HEAD"), cancellable = true)
   private void suppressScreenTint(GuiGraphics graphics, CallbackInfo callback) {
      if (noRenderModule.shouldHideScreenTint()) {
//#else
   @Inject(method = "extractTransparentBackground", at = @At("HEAD"), cancellable = true)
   private void suppressScreenTint(GuiGraphicsExtractor graphics, CallbackInfo callback) {
      if (cnclient$ScreenMixin$getNoRenderModule().shouldHideScreenTint()) {
//#endif
         callback.cancel();
      }
   }

   @Inject(
//#if MC_1_21_11
      method = "renderBackground",
//#if MC_1_21_5
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;renderBlurredBackground()V", shift = Shift.BEFORE),
//#else
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;renderBlurredBackground(Lnet/minecraft/client/gui/GuiGraphics;)V", shift = Shift.BEFORE),
//#endif
//#else
      method = "extractBackground",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractBlurredBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", shift = Shift.BEFORE),
//#endif
      cancellable = true
   )
   private void replaceBlurredScreenBackground(
//#if MC_1_21_11
      GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback
//#endif
   ) {
//#if MC_1_21_11
      if (blurModule.isToggled()
//#else
      if (cnclient$ScreenMixin$getBlurModule().isToggled()
//#endif
         && this.minecraft.level != null
         && this.minecraft.player != null) {
//#if MC_1_21_11
         this.renderMenuBackground(graphics);
//#else
         this.extractMenuBackground(graphics);
//#endif
         callback.cancel();
      }
   }
//#if MC_1_21_11
//#else
   @Unique
   private static NoRenderModule cnclient$ScreenMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
   @Unique
   private static BlurModule cnclient$ScreenMixin$getBlurModule() {
      return ClientContext.getModule(BlurModule.class);
   }
//#endif
}

