/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.modules.render;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.ScreenChangeEvent;
import dev.tealaxdev.china.client.events.HudRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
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
      Screen currentScreen = ClientAccess.cnclientMinecraft.screen;
      if (isBlurExcluded(currentScreen)) {
         return;
      }
      (RenderUtils.getEntityBuffers()).endBatch();
      Runnable drawFullscreenMask = () -> {
         float width = (ClientAccess.cnclientMinecraft.getWindow()).getGuiScaledWidth();
         float height = (ClientAccess.cnclientMinecraft.getWindow()).getGuiScaledHeight();
         // Must go through the client quad buffer: the mask capture only sees
         // GuiDeferredDraws submits, and an immediate Tesselator draw during the
         // extract phase is discarded before the mask is read.
         GuiDrawUtils.fillRect(poseStack, 0.0F, 0.0F, width, height, -1);
         GuiDrawUtils.flush();
      };

      float radius = this.getRadius();
      FloatAnimation animationCapture = this.openingAnimation;

      // Drain anything still buffered so only the mask quad enters the capture.
      GuiDrawUtils.flush();
      MaskShaderRenderer.renderBackgroundBlur(
         drawFullscreenMask, radius * animationCapture.getValue()
      );
   }

}
