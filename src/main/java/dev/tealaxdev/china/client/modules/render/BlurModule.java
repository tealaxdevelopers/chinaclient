package dev.tealaxdev.china.client.modules.render;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.ScreenChangeEvent;
import dev.tealaxdev.china.client.events.HudRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.render.GuiDrawUtils;
//#endif
import dev.tealaxdev.china.client.render.MaskShaderRenderer;
import dev.tealaxdev.china.client.utils.FloatAnimation;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BlurModule extends Module {
   private static final Component CLICK_SCREEN_TITLE;
   private final Setting<Integer> radiusSetting;
   private final FloatAnimation openingAnimation;

   public int getRadius() {
      return (this.radiusSetting.getValue());
   }

   public BlurModule() {
      super("Blur", "Blurs the background in GUI's.", ModuleCategory.RENDER, new String[0]);
      String radiusKey = new String("Radius");
      this.radiusSetting = this.add(new NumberSetting<>(radiusKey, 6, 1, 16));
      this.openingAnimation = new FloatAnimation();
      this.setToggled(true);
   }

   static {

      String clickTitle = "CLICK";
      CLICK_SCREEN_TITLE = Component.literal(clickTitle);
   }


   private static boolean isBlurExcluded(Screen screen) {
      if (screen == null || screen instanceof ClientScreen || screen instanceof ChatScreen) {
         return true;
      }
      return screen.getTitle().equals(CLICK_SCREEN_TITLE);
   }

   @EventHandler
   private void onScreenChange(
      ScreenChangeEvent.Before event
   ) {
      if (event.isCancelled()) {
         return;
      }
      if (event.getNewScreen() == null) {
         FloatAnimation animation = this.openingAnimation;
         resetOpeningAnimation(animation);
         return;
      }
      if (event.getPreviousScreen() != null) {
         return;
      }
      this.openingAnimation.setTarget(1.0F, 75L);
   }

   private static void resetOpeningAnimation(FloatAnimation animation) {
      animation.setValue(0.0F);
   }

   @EventHandler(priority = -200)
   private void onHudRender(HudRenderEvent.Unconditional event) {
      PoseStack poseStack = event.getPoseStack();
      this.renderBackgroundBlur(poseStack);
   }

   public void renderBackgroundBlur(PoseStack poseStack) {
      if (dev.tealaxdev.china.pb.PbConfig.get().isServer()) {
         return;
      }
//#if MC_1_21_11
      // Vulkan has a shader backend on 1.21.5/1.21.11; elsewhere skip the blur.
      if (RenderUtils.isVulkan() && !dev.tealaxdev.china.client.render.VulkanShaderProgram.supported()) {
         return;
      }
//#else
//#endif
      Screen currentScreen = ClientAccess.cnclientMinecraft.screen;
      if (isBlurExcluded(currentScreen)) {
         return;
      }
      (RenderUtils.getEntityBuffers()).endBatch();
      Runnable drawFullscreenMask = () -> {
//#if MC_1_21_11
         RenderUtils renderer = RenderUtils.INSTANCE;
//#else
//#endif
         var window = ClientAccess.cnclientMinecraft.getWindow();
         if (window == null) {
            return;
         }
         float width = window.getGuiScaledWidth();
         float height = window.getGuiScaledHeight();
         if (width <= 0.0F || height <= 0.0F) {
            return;
         }
//#if MC_1_21_11

         renderer.fillRect(
            poseStack, 0.0F, 0.0F, width, height, 9999, -1
         );
//#else
         // Must go through the client quad buffer: the mask capture only sees
         // GuiDeferredDraws submits, and an immediate Tesselator draw during the
         // extract phase is discarded before the mask is read.
         GuiDrawUtils.fillRect(poseStack, 0.0F, 0.0F, width, height, -1);
         GuiDrawUtils.flush();
//#endif
      };

      float radius = this.getRadius();
      FloatAnimation animationCapture = this.openingAnimation;

//#if MC_1_21_11
      MaskShaderRenderer.renderBlur(
//#else
      // Drain anything still buffered so only the mask quad enters the capture.
      GuiDrawUtils.flush();
      MaskShaderRenderer.renderBackgroundBlur(
//#endif
         drawFullscreenMask, radius * animationCapture.getValue()
      );
   }

}

