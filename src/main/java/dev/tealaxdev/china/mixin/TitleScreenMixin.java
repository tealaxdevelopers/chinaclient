package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.client.HudColorMode;
import dev.tealaxdev.china.client.modules.client.HUDModule;
import dev.tealaxdev.china.client.commands.PanicCommand;
import dev.tealaxdev.china.client.modules.client.UIModule;
import dev.tealaxdev.china.client.modules.hud.WatermarkModule;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenMixin extends Screen {

   protected TitleScreenMixin(Component title) {
      super(title);
   }

   @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V", at = @At("TAIL"))
   private void renderTitleWatermark(
      GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback
   ) {
      if (!PanicCommand.unloaded) {
         Minecraft client = ClientAccess.cnclientMinecraft;
         int hudColor = (cnclient$TitleScreenMixin$getHudModule().fadeSetting.getValue()).getColor(cnclient$TitleScreenMixin$getHudModule(), 0.0F).getRGB();
         String versionText = ChatFormatting.WHITE + cnclient$TitleScreenMixin$getWatermarkModule().getVersionText();
         graphics.text(
            client.font,
            cnclient$TitleScreenMixin$getWatermarkModule().getClientName() + " " + versionText,
            2,
            2,
            ARGB.color(1.0F, hudColor)
         );
      }
   }

   @Override
   public boolean keyPressed(KeyEvent keyEvent) {
      if (!cnclient$TitleScreenMixin$getUiModule().getKeybind().mouse() && cnclient$TitleScreenMixin$getUiModule().getKeybind().code() == keyEvent.key()) {
         cnclient$TitleScreenMixin$getUiModule().enable();
         ClientContext.getClickGui().open();
      }

      return super.keyPressed(keyEvent);
   }
   @Unique
   private static WatermarkModule cnclient$TitleScreenMixin$getWatermarkModule() {
      return ClientContext.getModule(WatermarkModule.class);
   }
   @Unique
   private static HUDModule cnclient$TitleScreenMixin$getHudModule() {
      return ClientContext.getModule(HUDModule.class);
   }
   @Unique
   private static UIModule cnclient$TitleScreenMixin$getUiModule() {
      return ClientContext.getModule(UIModule.class);
   }
}
