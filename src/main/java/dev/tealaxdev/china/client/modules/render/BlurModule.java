package dev.tealaxdev.china.client.modules.render;

import dev.tealaxdev.china.client.ClientAccess;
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

public class BlurModule extends Module {
   private final Setting<Integer> radiusSetting;
   private final FloatAnimation openingAnimation;

   public int getRadius() {
      return (this.radiusSetting.getValue());
   }

   public BlurModule() {
      super("Blur", "Blurs the background in GUI's.", ModuleCategory.RENDER, new String[0]);
      this.radiusSetting = this.add(new NumberSetting<>("Radius", 6, 1, 16));
      this.openingAnimation = new FloatAnimation();
      this.setToggled(true);
   }

   private static boolean isBlurExcluded(Screen screen) {
      return screen == null || screen instanceof ClientScreen || screen instanceof ChatScreen;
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
      Screen currentScreen = ClientAccess.mc().screen;
      if (isBlurExcluded(currentScreen)) {
         // Drop the fade so the next screen starts from zero even when it is
         // reached after the module was disabled (no screen-change events are
         // delivered while the module is off).
         this.openingAnimation.setValue(0.0F);
         return;
      }
      // Idempotent: starts the 75 ms fade only when it is not already at full
      // strength, so a screen opened while the module was disabled still
      // animates instead of rendering at a stale value.
      this.openingAnimation.setTarget(1.0F, 75L);
      (RenderUtils.getEntityBuffers()).endBatch();
      Runnable drawFullscreenMask = () -> {
//#if MC_1_21_11
         RenderUtils renderer = RenderUtils.INSTANCE;
//#else
//#endif
         var window = ClientAccess.mc().getWindow();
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

      float radius = this.getRadius() * this.openingAnimation.getValue();

//#if MC_1_21_11
      MaskShaderRenderer.renderBlur(
//#else
      // Drain anything still buffered so only the mask quad enters the capture.
      GuiDrawUtils.flush();
      MaskShaderRenderer.renderBackgroundBlur(
//#endif
         drawFullscreenMask, radius
      );
   }

}
