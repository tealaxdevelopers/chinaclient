//#if MC_1_21_8
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.client.HUDModule;
import dev.tealaxdev.china.client.commands.PanicCommand;
import dev.tealaxdev.china.client.modules.client.UIModule;
import dev.tealaxdev.china.client.modules.hud.WatermarkModule;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenMixin extends Screen {
   private static WatermarkModule watermarkModule = ClientContext.getModule(WatermarkModule.class);
   private static final HUDModule hudModule = ClientContext.getModule(HUDModule.class);
   private static final UIModule uiModule = ClientContext.getModule(UIModule.class);

   protected TitleScreenMixin(Component title) {
      super(title);
   }

   @Inject(method = "render", at = @At("TAIL"))
   private void renderTitleWatermark(
      GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback, @Local(ordinal = 1) float opacity
   ) {
      if (!PanicCommand.unloaded) {
         Minecraft client = ClientAccess.mc();
         int hudColor = (hudModule.fadeSetting.getValue()).getColor(hudModule, 0.0F).getRGB();
         String versionText = ChatFormatting.WHITE + watermarkModule.getVersionText();
         graphics.drawString(
            client.font,
            watermarkModule.getClientName() + " " + versionText,
            2,
            2,
            ARGB.color(opacity, hudColor)
         );
      }
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (!uiModule.getKeybind().mouse() && uiModule.getKeybind().code() == keyCode) {
         uiModule.enable();
         ClientContext.getClickGui().open();
      }
      return super.keyPressed(keyCode, scanCode, modifiers);
   }
}
//#else
package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
import com.llamalad7.mixinextras.sugar.Local;
//#else
import org.spongepowered.asm.mixin.Unique;
//#endif
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.client.HUDModule;
import dev.tealaxdev.china.client.commands.PanicCommand;
import dev.tealaxdev.china.client.gui.screens.MainMenuScreen;
import dev.tealaxdev.china.client.modules.client.UIModule;
import dev.tealaxdev.china.client.modules.hud.WatermarkModule;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TitleScreen.class)
public class TitleScreenMixin extends Screen {
//#if MC_1_21_11
   private static WatermarkModule watermarkModule = ClientContext.getModule(WatermarkModule.class);
   private static final HUDModule hudModule = ClientContext.getModule(HUDModule.class);
   private static final UIModule uiModule = ClientContext.getModule(UIModule.class);
//#else
//#endif

   protected TitleScreenMixin(Component title) {
      super(title);
   }

//#if MC_1_21_11
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void cnclient$openMainMenu(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback) {
      if (!PanicCommand.unloaded && !MainMenuScreen.isVanillaMenu() && ClientAccess.mc().screen == (Object)this) {
         ClientAccess.mc().setScreen(new MainMenuScreen());
         callback.cancel();
      }
   }

   @Inject(method = "render", at = @At("TAIL"))
//#else
   @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V", at = @At("HEAD"), cancellable = true)
   private void cnclient$openMainMenu(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback) {
      if (!PanicCommand.unloaded && !MainMenuScreen.isVanillaMenu() && ClientAccess.mc().screen == (Object)this) {
         ClientAccess.mc().setScreen(new MainMenuScreen());
         callback.cancel();
      }
   }

   @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V", at = @At("TAIL"))
//#endif
   private void renderTitleWatermark(
//#if MC_1_21_11
      GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback, @Local(ordinal = 1) float opacity
//#else
      GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback
//#endif
   ) {
      if (!PanicCommand.unloaded) {
         Minecraft client = ClientAccess.mc();
//#if MC_1_21_11
         int hudColor = (hudModule.fadeSetting.getValue()).getColor(hudModule, 0.0F).getRGB();
         String versionText = ChatFormatting.WHITE + watermarkModule.getVersionText();
         graphics.drawString(
//#else
         int hudColor = (cnclient$TitleScreenMixin$getHudModule().fadeSetting.getValue()).getColor(cnclient$TitleScreenMixin$getHudModule(), 0.0F).getRGB();
         String versionText = ChatFormatting.WHITE + cnclient$TitleScreenMixin$getWatermarkModule().getVersionText();
         graphics.text(
//#endif
            client.font,
//#if MC_1_21_11
            watermarkModule.getClientName() + " " + versionText,
//#else
            cnclient$TitleScreenMixin$getWatermarkModule().getClientName() + " " + versionText,
//#endif
            2,
            2,
//#if MC_1_21_11
            ARGB.color(opacity, hudColor)
//#else
            ARGB.color(1.0F, hudColor)
//#endif
         );
      }
      if (MainMenuScreen.isVanillaMenu() && !PanicCommand.unloaded) {
         MainMenuScreen.drawSwitchButton(
            new PoseStack(), this.width - MainMenuScreen.SWITCH_WIDTH - 2,
            this.height - MainMenuScreen.SWITCH_HEIGHT - 2, mouseX, mouseY, false
         );
      }
   }

   @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
   private void cnclient$menuSwitchClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> callback) {
      if (!PanicCommand.unloaded && MainMenuScreen.isVanillaMenu() && event.button() == 0) {
         int switchX = this.width - MainMenuScreen.SWITCH_WIDTH - 2;
         int switchY = this.height - MainMenuScreen.SWITCH_HEIGHT - 2;
         if (event.x() >= switchX && event.x() < switchX + MainMenuScreen.SWITCH_WIDTH
            && event.y() >= switchY && event.y() < switchY + MainMenuScreen.SWITCH_HEIGHT) {
            MainMenuScreen.setVanillaMenu(false);
            ClientAccess.mc().setScreen(new MainMenuScreen());
            callback.setReturnValue(true);
         }
      }
   }

   @Override
   public boolean keyPressed(KeyEvent keyEvent) {
//#if MC_1_21_11
      if (!uiModule.getKeybind().mouse() && uiModule.getKeybind().code() == keyEvent.key()) {
         uiModule.enable();
//#else
      if (!cnclient$TitleScreenMixin$getUiModule().getKeybind().mouse() && cnclient$TitleScreenMixin$getUiModule().getKeybind().code() == keyEvent.key()) {
         cnclient$TitleScreenMixin$getUiModule().enable();
//#endif
         ClientContext.getClickGui().open();
      }

      return super.keyPressed(keyEvent);
   }
//#if MC_1_21_11
//#else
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
//#endif
}
//#endif
