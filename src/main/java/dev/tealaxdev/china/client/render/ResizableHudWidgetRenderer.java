package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.utils.FloatAnimation;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.modules.client.HUDModule;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.math.MathUtils;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.lwjgl.glfw.GLFW;

public class ResizableHudWidgetRenderer extends HudWidgetRenderer {

   private static final HUDModule hudSettings = (HUDModule)ClientContext.getModule(HUDModule.class);
   private static ResizableHudWidgetRenderer activeResizeRenderer;
   private final Setting<Float> sizeSetting = new NumberSetting<>(
      "Size",
      1.0F,
      0.5F,
      2.0F
   );
   private final FloatAnimation handleAnimation = new FloatAnimation();
   private boolean applyHudScale;
   private boolean resizingEnabled;

   public float getScale() {
      float scaleMultiplier = this.applyHudScale
         ? hudSettings.getTextScale()
         : 1.0F;
      return this.sizeSetting.getValue() * scaleMultiplier;
   }

   private boolean isMouseButtonPressed(int button) {
      return GLFW.glfwGetMouseButton(
            ClientAccess.mc().getWindow().handle(), button
         )
         == 1;
   }

   public ResizableHudWidgetRenderer(HudWidgetModule widget) {
      super(widget);
   }

   @Override
   public float[] calculateDimensions() {
      float[] dimensions = this.widget
         .calculateDimensions();
      dimensions[0] *= this.getScale();
      dimensions[1] *= this.getScale();
      return dimensions;
   }

   @Override
   public void render(PoseStack poses, double mouseX, double mouseY) {
      super.render(poses, mouseX, mouseY);
      float[] sourceDimensions = this.widget
         .calculateDimensions();
      poses.pushPose();
      try {
         poses.scale(
            this.getScale(),
            this.getScale(),
            1.0F
         );
         poses.translate(
            this.getX()
               / this.getScale(),
            this.getY()
               / this.getScale(),
            0.0F
         );
         this.widget
            .renderContent(poses);
         if (!renderingHud
            && this.resizingEnabled) {
            boolean handleHovered = this.isResizeHandleHovered(mouseX, mouseY);
            if (activeResizeRenderer == this) {
               double contentWidth = sourceDimensions[0];
               double contentHeight = sourceDimensions[1];
               // An empty widget reports zero dimensions; dividing by it would
               // store Infinity/NaN into the size setting and break the layout.
               if (contentWidth > 0.0D && contentHeight > 0.0D) {
                  double resizeScale = Math.min(
                     (mouseX - this.getX()) / contentWidth,
                     (mouseY - this.getY()) / contentHeight
                  );
                  this.sizeSetting
                     .setValue(
                        (float)MathUtils.floorToDecimals(
                           resizeScale,2)
                     );
               }
            }

            if (handleHovered && this.isMouseButtonPressed(1)) {
               this.sizeSetting
                  .setValue(
                     1.0F
                  );
            }

            if (handleHovered && this.isMouseButtonPressed(0)) {
               activeResizeRenderer = this;
            } else if (!this.isMouseButtonPressed(0)) {
               activeResizeRenderer = null;
            }

            if (activeResizeRenderer == this) {
               this.handleAnimation
                  .setTarget(
                     0.6F,
                     250L
                  );
            } else if (handleHovered) {
               this.handleAnimation
                  .setTarget(
                     0.4F,
                     250L
                  );
            } else {
               this.handleAnimation
                  .setTarget(
                     0.2F,
                     250L
                  );
            }

            int handleColor = ColorUtils.toArgb(
               ColorUtils.getThemeColor(),
               this.handleAnimation
                     .getValue()
                  * ClientContext.getHudEditor()
                     .getTransitionOpacity()
            );
            VertexConsumer handleVertices = RenderUtils.getEntityBuffers()
               .getBuffer(ClientRenderTypes.guiTriangles());
            handleVertices.addVertex(
                  poses.last(),
                  sourceDimensions[0]
                     - 5.0F,
                  sourceDimensions[1] + 0.0F,
                  0.0F
               )
               .setColor(handleColor);
            handleVertices.addVertex(poses.last(), sourceDimensions[0] + 0.0F, sourceDimensions[1] + 0.0F, 0.0F).setColor(handleColor);
            handleVertices.addVertex(
                  poses.last(),
                  sourceDimensions[0] + 0.0F,
                  sourceDimensions[1]
                     - 5.0F,
                  0.0F
               )
               .setColor(handleColor);
         }
      } finally {
         poses.popPose();
      }
   }

   public boolean isResizeHandleHovered(double mouseX, double mouseY) {
      if (!this.resizingEnabled) {
         return false;
      }

      float[] dimensions = this.getDimensions();
      float handleSize = 5.0F * this.getScale();
      float right = this.getX()
         + Math.max(
            dimensions[0],
            handleSize
         );
      float bottom = this.getY()
         + Math.max(
            dimensions[1],
            handleSize
         );
      return mouseX
            >= right
               - handleSize
         && mouseX <= right
         && mouseY
            >= bottom
               - handleSize
         && mouseY <= bottom;
   }

   public static void clearActiveResize() {
      activeResizeRenderer = null;
   }

   public void enableResizing(HudWidgetModule widget) {
      this.resizingEnabled = true;
      widget.register(this.sizeSetting);
   }

   public void enableHudScale() {
      this.applyHudScale = true;
   }

}
