package dev.tealaxdev.china.client.modules.render;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.HudRenderEvent;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.render.GuiDrawUtils;
//#endif
import dev.tealaxdev.china.client.render.MaskShaderRenderer;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.vertex.PoseStack;

public class AstigmatismModule extends Module {
   // Blur radius in GUI pixels for one amplifier level.
   private static final float BLUR_PER_AMPLIFIER = 2.0F;
   private final Setting<Integer> amplifierSetting;
   private final Setting<DirectionChoice> directionSetting;

   public AstigmatismModule() {
      super("Astigmatism", "Blurs your vision like astigmatism.", ModuleCategory.RENDER, new String[0]);
      this.amplifierSetting = this.add(new NumberSetting<>("Amplifier", 1, 1, 5));
      this.directionSetting = this.add(new EnumSetting<>("Direction", DirectionChoice.BOTH));
   }

   public int getAmplifier() {
      return this.amplifierSetting.getValue();
   }

   public DirectionChoice getDirection() {
      return this.directionSetting.getValue();
   }

   @EventHandler(priority = -150)
   private void onHudRender(HudRenderEvent.Unconditional event) {
      if (dev.tealaxdev.china.pb.PbConfig.get().isServer()) {
         return;
      }
//#if MC_1_21_11
      // Vulkan has a shader backend on 1.21.11; skip the effect when it is missing.
      if (RenderUtils.isVulkan() && !dev.tealaxdev.china.client.render.VulkanShaderProgram.supported()) {
         return;
      }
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
      float blurWidth = this.getAmplifier() * BLUR_PER_AMPLIFIER;
      DirectionChoice direction = this.getDirection();
      float dirX = direction.blursHorizontal() ? 1.0F : 0.0F;
      float dirY = direction.blursVertical() ? 1.0F : 0.0F;
      PoseStack poseStack = event.getPoseStack();
      (RenderUtils.getEntityBuffers()).endBatch();
      Runnable drawFullscreenMask = () -> {
//#if MC_1_21_11
         RenderUtils.INSTANCE.fillRect(
            poseStack, 0.0F, 0.0F, width, height, 9999, -1
         );
//#else
         GuiDrawUtils.fillRect(poseStack, 0.0F, 0.0F, width, height, -1);
         GuiDrawUtils.flush();
//#endif
      };
//#if MC_1_21_11
      MaskShaderRenderer.renderBlur(drawFullscreenMask, blurWidth, dirX, dirY);
//#else
      GuiDrawUtils.flush();
      MaskShaderRenderer.renderBlur(drawFullscreenMask, blurWidth, dirX, dirY);
//#endif
   }

   public enum DirectionChoice implements NamedEntry {
      HORIZONTAL("Horizontal"),
      VERTICAL("Vertical"),
      BOTH("Both");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      DirectionChoice(String displayName) {
         this.displayName = displayName;
      }

      public boolean blursHorizontal() {
         return this == HORIZONTAL || this == BOTH;
      }

      public boolean blursVertical() {
         return this == VERTICAL || this == BOTH;
      }
   }

}
