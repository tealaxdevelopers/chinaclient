package dev.tealaxdev.china.client.render;

import java.awt.Color;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class LoadingOverlayRenderer {

   public static final int BACKGROUND_RGB = 1644825;
   private static final Identifier LOGO_TEXTURE = Identifier.fromNamespaceAndPath(
      "cnclient", "textures/cnclient.png"
   );

   private LoadingOverlayRenderer() {
   }

   public static void render(
//#if MC_1_21_11
      GuiGraphics graphics, float opacity, float backgroundOpacity
//#else
      GuiGraphicsExtractor graphics, float opacity, float backgroundOpacity
//#endif
   ) {
      render(
         graphics,
         opacity,
         backgroundOpacity,
         0.5F
      );
   }

   public static void render(
//#if MC_1_21_11
      GuiGraphics graphics, float opacity, float backgroundOpacity, float logoScale
//#else
      GuiGraphicsExtractor graphics, float opacity, float backgroundOpacity, float logoScale
//#endif
   ) {
      opacity = Mth.clamp(
         opacity,
         0.0F,
         1.0F
      );
      int logoX = (int)(
         (
               GuiScaleUtils.getScaledWidth()
                  - 256.0F
                     * logoScale
            )
            / 2.0F
      );
      int logoY = (int)(
         (
               GuiScaleUtils.getScaledHeight()
                  - 256.0F
                     * logoScale
            )
            / 2.0F
      );
      int backgroundArgb = ColorUtils.toArgb(
         new Color(BACKGROUND_RGB,
            false
         ),
         backgroundOpacity * opacity
      );
      int logoArgb = ColorUtils.toArgb(Color.white, opacity);
      graphics.fill(
         0,
         0,
         GuiScaleUtils.getScaledWidth(),
         GuiScaleUtils.getScaledHeight(),
         backgroundArgb
      );
      graphics.pose().pushMatrix();
      try {
         graphics.pose().translate(logoX, logoY);
         graphics.pose().scale(logoScale, logoScale);
         graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            LOGO_TEXTURE,
            0,
            0,
            0.0F,
            0.0F,256,256,256,256,
            logoArgb
         );
      } finally {
         // The matrix stack is shared with every later GUI draw this frame;
         // a failing blit must not leave the logo transform applied to them.
         graphics.pose().popMatrix();
      }
   }
}

