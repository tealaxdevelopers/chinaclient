//#if MC_1_21_5
package dev.tealaxdev.china.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientAccess;
import net.minecraft.client.gui.GuiGraphics;

/**
 * 1.21.5 draws the GUI immediately with the GUI projection already bound, so
 * no projection swap is needed; the begin/restore pair is kept as a no-op.
 */
public final class GuiProjectionUtils implements ClientAccess {
   public static void restoreProjection() {
   }

   public static void forceRestoreAll() {
   }

   public static void beginGuiProjection() {
   }

   public static PoseStack toPoseStack(GuiGraphics graphics) {
      return graphics.pose();
   }

   private GuiProjectionUtils() {
   }
}
//#else
package dev.tealaxdev.china.client.render;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import dev.tealaxdev.china.client.ClientAccess;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.CachedOrthoProjectionMatrixBuffer;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
//#endif
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;

public final class GuiProjectionUtils implements ClientAccess {
//#if MC_1_21_11
   private static CachedOrthoProjectionMatrixBuffer guiProjectionCache;
   private static GpuBufferSlice savedProjectionBuffer;
   private static ProjectionType savedProjectionType;
   private static Matrix4f savedModelView;

   private static CachedOrthoProjectionMatrixBuffer getGuiProjectionCache() {
      if (guiProjectionCache == null) {
         guiProjectionCache = new CachedOrthoProjectionMatrixBuffer("gui_mio", 1000.0F, 11000.0F, true);
      }
      return guiProjectionCache;
   }
//#else
   private static ProjectionMatrixBuffer guiProjectionCache;

   private static ProjectionMatrixBuffer getGuiProjectionCache() {
      if (guiProjectionCache == null) {
         guiProjectionCache = new ProjectionMatrixBuffer("gui_mio");
      }
      return guiProjectionCache;
   }

   private record SavedGuiProjection(GpuBufferSlice buffer, ProjectionType type, Matrix4f modelView) {
   }

   private static final java.util.ArrayDeque<SavedGuiProjection> PROJECTION_STACK =
      new java.util.ArrayDeque<>();
//#endif

   public static void restoreProjection() {
//#if MC_1_21_11
      if (savedModelView == null) {
//#else
      SavedGuiProjection saved = PROJECTION_STACK.pollLast();
      if (saved == null) {
//#endif
         return;
      }
//#if MC_1_21_11
      RenderSystem.setProjectionMatrix(savedProjectionBuffer, savedProjectionType);
      RenderSystem.getModelViewMatrix().set(savedModelView);
      savedProjectionBuffer = null;
      savedProjectionType = null;
      savedModelView = null;
//#else
      RenderSystem.setProjectionMatrix(saved.buffer(), saved.type());
      RenderSystem.getModelViewMatrix().set(saved.modelView());
   }

   /**
    * Drena la pila completa. Se llama al cierre de cada fase de extraccion
    * GUI para que una fuga en un frame no envenene el estado global siguiente
    * (el bake del GuiItemAtlas reusa el modelView vigente).
    */
   public static void forceRestoreAll() {
      while (!PROJECTION_STACK.isEmpty()) {
         restoreProjection();
      }
//#endif
   }

//#if MC_26_2
   /**
    * Runs a vanilla draw with the GUI ortho's near and far planes swapped, the
    * direction 26.2's GREATER_THAN_OR_EQUAL depth test expects. Outside a client
    * GUI projection (world draws) the draw runs unchanged.
    */
   public static void drawWithReversedDepth(Runnable draw) {
      if (PROJECTION_STACK.isEmpty()) {
         draw.run();
         return;
      }
      setGuiOrtho(11000.0F, 1000.0F);
      try {
         draw.run();
      } finally {
         setGuiOrtho(1000.0F, 11000.0F);
      }
   }

   private static void setGuiOrtho(float near, float far) {
      Window window = ClientAccess.mc().getWindow();
      float guiWidth = (float)window.getWidth() / (float)window.getGuiScale();
      float guiHeight = (float)window.getHeight() / (float)window.getGuiScale();
      Matrix4f projection = new Matrix4f().setOrtho(0.0F, guiWidth, guiHeight, 0.0F, near, far);
      RenderSystem.setProjectionMatrix(
         getGuiProjectionCache().getBuffer(projection), ProjectionType.ORTHOGRAPHIC
      );
   }
//#endif

   public static void beginGuiProjection() {
//#if MC_1_21_11
      if (savedModelView != null) {
//#else
      if (!PROJECTION_STACK.isEmpty()) {
//#endif
         return;
      }
      Window window = ClientAccess.mc().getWindow();
      float guiWidth = (float)window.getWidth() / (float)window.getGuiScale();
      float guiHeight = (float)window.getHeight() / (float)window.getGuiScale();
//#if MC_1_21_11
      savedProjectionBuffer = RenderSystem.getProjectionMatrixBuffer();
      savedProjectionType = RenderSystem.getProjectionType();
//#else
//#endif
      Matrix4f modelView = RenderSystem.getModelViewMatrix();
//#if MC_1_21_11
      savedModelView = new Matrix4f(modelView);
//#else
      PROJECTION_STACK.push(new SavedGuiProjection(
         RenderSystem.getProjectionMatrixBuffer(),
         RenderSystem.getProjectionType(),
         new Matrix4f(modelView)
      ));
      Matrix4f projection = new Matrix4f().setOrtho(0.0F, guiWidth, guiHeight, 0.0F, 1000.0F, 11000.0F);
//#endif
      RenderSystem.setProjectionMatrix(
//#if MC_1_21_11
         getGuiProjectionCache().getBuffer(guiWidth, guiHeight), ProjectionType.ORTHOGRAPHIC
//#else
         getGuiProjectionCache().getBuffer(projection), ProjectionType.ORTHOGRAPHIC
//#endif
      );
      modelView.identity().translate(0.0F, 0.0F, -11000.0F);
   }

   public static PoseStack toPoseStack(Matrix3x2fStack guiPose) {
      PoseStack poseStack = new PoseStack();
      Pose pose = poseStack.last();
      Matrix4f matrix = pose.pose();
      matrix.set(
         guiPose.m00(), guiPose.m01(), 0.0F, 0.0F,
         guiPose.m10(), guiPose.m11(), 0.0F, 0.0F,
         0.0F, 0.0F, 1.0F, 0.0F,
         guiPose.m20(), guiPose.m21(), 0.0F, 1.0F
      );
      return poseStack;
   }

//#if MC_1_21_11
   public static PoseStack toPoseStack(GuiGraphics graphics) {
//#else
   public static PoseStack toPoseStack(GuiGraphicsExtractor graphics) {
//#endif
      return toPoseStack(graphics.pose());
   }

   private GuiProjectionUtils() {
   }
}

//#endif
