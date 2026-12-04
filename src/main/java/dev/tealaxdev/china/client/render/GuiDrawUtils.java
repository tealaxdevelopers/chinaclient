//#if MC_1_21_8
package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.ClientAccess;

import com.mojang.blaze3d.platform.Lighting.Entry;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.awt.Color;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public final class GuiDrawUtils implements ClientAccess {
   static final MeshBuffer quadBuffer = MeshBuffer.create();
   static final MeshBuffer lineBuffer = MeshBuffer.create();
   // 1.21.11 GUI quads are submitted before the vanilla GuiRenderer pass. The
   // DEBUG_QUADS pipeline used previously keeps LEQUAL depth testing, so any
   // depth value left by the world hides the whole Click GUI/HUD. Vanilla GUI
   // uses RenderPipelines.GUI (NO_DEPTH_TEST + translucent blend); mirror that
   // here instead of depending on the manual RenderUtils.clearDepth call.
   static float lineWidth = 1.0F;

   public static void flush() {
      flush(true);
   }

   public static VertexConsumer getLineVertices() {
      return lineBuffer;
   }

   private GuiDrawUtils() {
   }

   static {
      quadBuffer.setFormat(
         Mode.QUADS, DefaultVertexFormat.POSITION_COLOR
      );
      lineBuffer.setFormat(
         Mode.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH
      );
   }

   private static void fillVerticalStrip(
      PoseStack poseStack, float x, float top, float bottom, float thickness, Color color
   ) {
      fillRect(poseStack, x, top + thickness, x + thickness, bottom, color);
   }

   private static void drawTexturedQuad(
      PoseStack poseStack, Identifier texture, int left, int right, int top, int bottom, float minU, float maxU, float minV, float maxV, int color
   ) {
      RenderType renderType = ClientRenderTypes.image(texture, false);
      Matrix4f matrix = poseStack.last().pose();
      VertexConsumer vertices = ClientAccess.cnclientMinecraft.renderBuffers()
         .bufferSource()
         .getBuffer(renderType);
      vertices.addVertex(matrix, left, top, 0.0F).setUv(minU, minV).setColor(color);
      vertices.addVertex(matrix, left, bottom, 0.0F).setUv(minU, maxV).setColor(color);
      vertices.addVertex(matrix, right, bottom, 0.0F).setUv(maxU, maxV).setColor(color);
      vertices.addVertex(matrix, right, top, 0.0F).setUv(maxU, minV).setColor(color);
   }

   public static void drawItem(
      PoseStack poseStack, ItemStack stack, float x, float y, float z
   ) {
      drawItem(poseStack, stack, x, y, z, true);
   }

   public static void drawTexture(
      PoseStack poseStack, Identifier texture, int x, int y, float u, float v, int width, int height, int regionWidth, int regionHeight, int textureWidth, int textureHeight, int color
   ) {
      drawTexturedQuad(
         poseStack, texture, x, x + width, y, y + height, (u + 0.0F) / textureWidth, (u + regionWidth) / textureWidth, (v + 0.0F) / textureHeight, (v + regionHeight) / textureHeight, color
      );
   }

   public static void drawTexture(
      PoseStack poseStack, Identifier texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight, int color
   ) {
      drawTexture(
         poseStack, texture, x, y, u, v, width, height, width, height, textureWidth, textureHeight, color
      );
   }

   public static void drawItem(
      PoseStack poseStack, ItemStack stack, float x, float y, float z, boolean flushItemBuffers
   ) {
      if (!stack.isEmpty()) {
         ItemStackRenderState renderState = new ItemStackRenderState();
         ClientAccess.cnclientMinecraft.getItemModelResolver().updateForTopItem(
            renderState, stack, ItemDisplayContext.GUI, ClientAccess.cnclientMinecraft.level, null, 0
         );
         int depthScale = renderState.usesBlockLight() ? 16 : 1;
//#if MC_1_21_5
         if (renderState.usesBlockLight()) {
            com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
         } else {
            com.mojang.blaze3d.platform.Lighting.setupForFlatItems();
         }
//#else
         ClientAccess.cnclientMinecraft.gameRenderer.getLighting().setupFor(
            renderState.usesBlockLight() ? Entry.ITEMS_3D : Entry.ITEMS_FLAT
         );
//#endif
         poseStack.pushPose();
         poseStack.translate(x + 8.0F, y + 8.0F, 150.0F + z);
         try {
            poseStack.scale(16.0F, -16.0F, depthScale);
            renderState.render(
               poseStack, ClientAccess.cnclientMinecraft.renderBuffers().bufferSource(),
               15728880, OverlayTexture.NO_OVERLAY
            );
            if (flushItemBuffers) {
               RenderUtils.INSTANCE.flushEntities();
            }
         } catch (Throwable failure) {
            throw new ReportedException(CrashReport.forThrowable(failure, "Rendering item"));
         } finally {
            poseStack.popPose();
         }
      }
   }

   public static void drawDurabilityBar(
      PoseStack poseStack, ItemStack stack, float x, float y
   ) {
      if (stack.isBarVisible()) {
         float barX = x + 2.0F;
         float barY = y + 13.0F;
         poseStack.translate(0.0F, 0.0F, 1.0F);
         fillRect(
            poseStack, barX, barY, barX + 13.0F, barY + 2.0F, Color.black
         );
         fillRect(
            poseStack, barX, barY, barX + stack.getBarWidth(), barY + 1.0F, ARGB.opaque(stack.getBarColor())
         );
         poseStack.translate(0.0F, 0.0F, -1.0F);
      }
   }

   public static void fillGradientRect(
      Matrix4f matrix, float x, float y, float width, float height, int topLeftColor, int topRightColor, int bottomRightColor, int bottomLeftColor
   ) {
      quadBuffer.addVertex(matrix, x, y + height, 0.0F)
         .setColor(bottomLeftColor);
      quadBuffer.addVertex(matrix, x + width, y + height, 0.0F)
         .setColor(bottomRightColor);
      quadBuffer.addVertex(matrix, x + width, y, 0.0F)
         .setColor(topRightColor);
      quadBuffer.addVertex(matrix, x, y, 0.0F)
         .setColor(topLeftColor);
   }

   public static void fillHorizontalGradient(
      Matrix4f matrix, float x, float y, float width, float height, int... colors
   ) {
      if (colors.length >= 2) {
         float segmentWidth = width / (colors.length - 1);

         for (int index = 1; index < colors.length; index++) {
            float segmentEnd = index == colors.length - 1 ? width : segmentWidth * index;
            int rightColor = colors[index];
            int leftColor = colors[index - 1];
            quadBuffer.addVertex(matrix, x + segmentEnd, y, 0.0F)
               .setColor(rightColor);
            quadBuffer.addVertex(
                  matrix, x + segmentWidth * (index - 1), y, 0.0F
               )
               .setColor(leftColor);
            quadBuffer.addVertex(
                  matrix, x + segmentWidth * (index - 1), y + height, 0.0F
               )
               .setColor(leftColor);
            quadBuffer.addVertex(
                  matrix, x + segmentEnd, y + height, 0.0F
               )
               .setColor(rightColor);
         }
      }
   }

   public static void drawText(
      PoseStack poseStack, String text, int x, int y, int color, boolean shadow
   ) {
      if (shadow) {

         FontRenderer initializedFontRenderer = FontRenderer.INSTANCE;
      }
      ClientAccess.cnclientMinecraft.font
         .drawInBatch(
            text,
            x,
            y,
            color,
            shadow,
            poseStack.last().pose(),
            FontRenderer.INSTANCE
               .getRenderer()
               .getBufferSource(),
            DisplayMode.NORMAL,
            0,
            15728880
         );
   }

   public static void drawLineRect(
      PoseStack poseStack, float left, float top, float right, float bottom, Color color
   ) {
      int packedColor = color.hashCode();
      if (color.getAlpha() != 0) {
         VertexGeometry.appendLine(lineBuffer, poseStack.last(), left, bottom, 0.0F, right, bottom, 0.0F, lineWidth, packedColor);
         VertexGeometry.appendLine(lineBuffer, poseStack.last(), right, bottom, 0.0F, right, top, 0.0F, lineWidth, packedColor);
         VertexGeometry.appendLine(lineBuffer, poseStack.last(), right, top, 0.0F, left, top, 0.0F, lineWidth, packedColor);
         VertexGeometry.appendLine(lineBuffer, poseStack.last(), left, top, 0.0F, left, bottom, 0.0F, lineWidth, packedColor);
      }
   }

   public static void drawRectOutline(
      PoseStack poseStack, float left, float top, float right, float bottom, Color color
   ) {
      fillHorizontalStrip(poseStack, left, right, top, 1.0F, color);
      fillVerticalStrip(poseStack, right, top, bottom, 1.0F, color);
      fillHorizontalStrip(poseStack, left, right, bottom, 1.0F, color);
      fillVerticalStrip(poseStack, left, top, bottom, 1.0F, color);
   }

   public static void drawItemCooldown(
      PoseStack poseStack, ItemStack stack, float x, float y
   ) {
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      float partialTick = ClientAccess.cnclientMinecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);
      float cooldown = player == null ? 0.0F : player.getCooldowns().getCooldownPercent(stack, partialTick);
      if (cooldown > 0.0F) {
         float top = y + Mth.floor(16.0F * (1.0F - cooldown));
         float bottom = top + Mth.ceil(16.0F * cooldown);
         fillRect(
            poseStack,
            x,
            top,
            x + 16.0F,
            bottom,
            0x7FFFFFFF
         );
      }
   }

   public static void fillRect(
      PoseStack poseStack, float left, float top, float right, float bottom, int color
   ) {
      if (ARGB.alpha(color) != 0) {
         quadBuffer.addVertex(
               poseStack.last().pose(), left, bottom, 0.0F
            )
            .setColor(color);
         quadBuffer.addVertex(
               poseStack.last().pose(), right, bottom, 0.0F
            )
            .setColor(color);
         quadBuffer.addVertex(
               poseStack.last().pose(), right, top, 0.0F
            )
            .setColor(color);
         quadBuffer.addVertex(
               poseStack.last().pose(), left, top, 0.0F
            )
            .setColor(color);
      }
   }

   public static void fillVerticalGradient(
      PoseStack poseStack, float x, float y, float width, float height, int topColor, int bottomColor
   ) {
      fillGradientRect(
         poseStack.last().pose(), x, y, width, height, topColor, topColor, bottomColor, bottomColor
      );
   }

   public static void fillRect(
      PoseStack poseStack, float left, float top, float right, float bottom, Color color
   ) {
      fillRect(poseStack, left, top, right, bottom, color.hashCode());
   }

   private static void fillHorizontalStrip(
      PoseStack poseStack, float left, float right, float y, float thickness, Color color
   ) {
      fillRect(poseStack, left, y, right + thickness, y + thickness, color);
   }

   public static void fillHorizontalGradient(
      PoseStack poseStack, float x, float y, float width, float height, int leftColor, int rightColor
   ) {
      fillGradientRect(
         poseStack.last().pose(), x, y, width, height, leftColor, rightColor, rightColor, leftColor
      );
   }

   public static void flush(boolean flushText) {
      flush(ClientRenderTypes.gui(), flushText);
   }

   public static void flush(RenderType quadRenderType, boolean flushText) {
      MeshDrawContext.setRenderType(quadRenderType);
      quadBuffer.draw();
      MeshDrawContext.setRenderType(
         ClientRenderTypes.worldLines()
      );
      lineBuffer.draw();
      if (flushText) {
         FontRenderer.INSTANCE
            .flush();
      }
   }

}
//#else
package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.ClientAccess;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.gui.ScissorStack;
import dev.tealaxdev.china.mixin.DynamicAtlasAllocatorAccessor;
import dev.tealaxdev.china.mixin.GameRendererAccessor;
import dev.tealaxdev.china.mixin.GuiItemAtlasAccessor;
import dev.tealaxdev.china.mixin.GuiRenderStateAccessor;
import dev.tealaxdev.china.mixin.GuiRendererAccessor;
//#endif

import com.mojang.blaze3d.platform.Lighting.Entry;
//#if MC_1_21_11
//#else
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.ScissorState;
//#endif
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.awt.Color;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.client.gui.Font.DisplayMode;
//#if MC_1_21_11
//#else
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiItemAtlas;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.DynamicAtlasAllocator;
import net.minecraft.client.gui.render.TextureSetup;
//#endif
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.item.ItemStackRenderState;
//#if MC_1_21_11
//#else
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
//#endif
//#if MC_1_21_11
import net.minecraft.client.renderer.rendertype.RenderSetup;
//#endif
import net.minecraft.client.renderer.rendertype.RenderType;
//#if MC_1_21_11
//#else
import net.minecraft.client.renderer.state.gui.ColoredRectangleRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
//#endif
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
//#if MC_1_21_11
//#else
import org.joml.Matrix3f;
import org.joml.Matrix3x2f;
//#endif
import org.joml.Matrix4f;

public final class GuiDrawUtils implements ClientAccess {
   static final MeshBuffer quadBuffer = MeshBuffer.create();
   static final MeshBuffer lineBuffer = MeshBuffer.create();
//#if MC_1_21_11
   // 1.21.11 GUI quads are submitted before the vanilla GuiRenderer pass. The
   // DEBUG_QUADS pipeline used previously keeps LEQUAL depth testing, so any
   // depth value left by the world hides the whole Click GUI/HUD. Vanilla GUI
   // uses RenderPipelines.GUI (NO_DEPTH_TEST + translucent blend); mirror that
   // here instead of depending on the manual RenderUtils.clearDepth call.
   private static final RenderType GUI_QUADS = RenderType.create(
      "cnclient_gui_quads",
      RenderSetup.builder(RenderPipelines.GUI).createRenderSetup()
   );
//#else
   private static final MeshBuffer itemBlitBuffer = MeshBuffer.create();
//#endif
   static float lineWidth = 1.0F;

//#if MC_1_21_11
//#else
   static {
      itemBlitBuffer.setFormat(
         Mode.QUADS,
         RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA.getVertexFormat()
      );
   }

//#endif
   public static void flush() {
      flush(true);
   }

   public static VertexConsumer getLineVertices() {
      return lineBuffer;
   }

   private GuiDrawUtils() {
   }

   static {
      quadBuffer.setFormat(
         Mode.QUADS, DefaultVertexFormat.POSITION_COLOR
      );
      lineBuffer.setFormat(
         Mode.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH
      );
   }

   private static void fillVerticalStrip(
      PoseStack poseStack, float x, float top, float bottom, float thickness, Color color
   ) {
      fillRect(poseStack, x, top + thickness, x + thickness, bottom, color);
   }

   private static void drawTexturedQuad(
      PoseStack poseStack, Identifier texture, int left, int right, int top, int bottom, float minU, float maxU, float minV, float maxV, int color
   ) {
      RenderType renderType = ClientRenderTypes.image(texture, false);
      Matrix4f matrix = poseStack.last().pose();
      VertexConsumer vertices = ClientAccess.cnclientMinecraft.renderBuffers()
         .bufferSource()
         .getBuffer(renderType);
      vertices.addVertex(matrix, left, top, 0.0F).setUv(minU, minV).setColor(color);
      vertices.addVertex(matrix, left, bottom, 0.0F).setUv(minU, maxV).setColor(color);
      vertices.addVertex(matrix, right, bottom, 0.0F).setUv(maxU, maxV).setColor(color);
      vertices.addVertex(matrix, right, top, 0.0F).setUv(maxU, minV).setColor(color);
   }

   public static void drawItem(
      PoseStack poseStack, ItemStack stack, float x, float y, float z
   ) {
      drawItem(poseStack, stack, x, y, z, true);
   }

   public static void drawTexture(
      PoseStack poseStack, Identifier texture, int x, int y, float u, float v, int width, int height, int regionWidth, int regionHeight, int textureWidth, int textureHeight, int color
   ) {
      drawTexturedQuad(
         poseStack, texture, x, x + width, y, y + height, (u + 0.0F) / textureWidth, (u + regionWidth) / textureWidth, (v + 0.0F) / textureHeight, (v + regionHeight) / textureHeight, color
      );
   }

   public static void drawTexture(
      PoseStack poseStack, Identifier texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight, int color
   ) {
      drawTexture(
         poseStack, texture, x, y, u, v, width, height, width, height, textureWidth, textureHeight, color
      );
   }

   public static void drawItem(
      PoseStack poseStack, ItemStack stack, float x, float y, float z, boolean flushItemBuffers
   ) {
//#if MC_1_21_11
//#else
      // 26.1.2: ruta vanilla exacta (GuiGraphicsExtractor.item). El item se
      // resuelve con ItemDisplayContext.GUI y se registra en GuiRenderState;
      // GuiItemAtlas lo hornea a una textura de slot y el blit final se pinta
      // en (x, y, x+16, y+16) EXACTO en el endFrame del GuiRenderer. La ruta
      // previa (captura de pose translate(x+8,y+8,150)+scale(16,-16) y submit
      // en el dren) pintaba la tinta corrida ~+4px dentro de la celda y con
      // shade oscuro: la geometria/matematica del bake de items cambio en
      // 26.1.2 y la pose 3D del 1.21.x ya no es la del render final.
      // El historial git conserva drawItemDeferred y la variante inmediata
      // (captura de pose+normal, Lighting setup, flush de buffers).
      if (stack.isEmpty()) {
         return;
      }

      Matrix4f matrix = poseStack.last().pose();
      float originX = matrix.m00() * x + matrix.m10() * y + matrix.m30();
      float originY = matrix.m01() * x + matrix.m11() * y + matrix.m31();
      GuiRenderState guiState = ClientAccess.cnclientMinecraft.gameRenderer.getGameRenderState().guiRenderState;
      TrackingItemStackRenderState itemState = new TrackingItemStackRenderState();
      ClientAccess.cnclientMinecraft.getItemModelResolver()
         .updateForTopItem(
            itemState,
            stack,
            ItemDisplayContext.GUI,
            ClientAccess.cnclientMinecraft.level,
            null,
            0
         );
      ScreenRectangle scissorArea = ScissorStack.currentGuiBounds();
      boolean deferred = GuiDeferredDraws.deferEnabled;
      GuiRenderer guiRenderer = null;
      GuiItemAtlas atlas = null;
      GuiItemAtlas.SlotView view = null;
      ScissorState scissor = null;
      boolean scissorEnabled = false;
      int scissorX = 0;
      int scissorY = 0;
      int scissorWidth = 0;
      int scissorHeight = 0;
      if (deferred) {
         scissor = RenderSystem.getScissorStateForRenderTypeDraws();
         scissorEnabled = scissor.enabled();
         scissorX = scissor.x();
         scissorY = scissor.y();
         scissorWidth = scissor.width();
         scissorHeight = scissor.height();
         guiRenderer = ((GameRendererAccessor)ClientAccess.cnclientMinecraft.gameRenderer)
            .getGuiRenderer();
         atlas = guiRenderer == null ? null : ((GuiRendererAccessor)(Object)guiRenderer).getItemAtlas();
         if (atlas != null) {
            view = bakeItemAtlas(atlas, itemState);
            if (view != null) {
               ((GuiRenderStateAccessor)guiState)
                  .getItemModelIdentities()
                  .add(itemState.getModelIdentity());
               submitAtlasBlit(
                  view, matrix, x, y,
                  scissorEnabled, scissorX, scissorY, scissorWidth, scissorHeight, scissor
               );
               return;
            }
         }
      }

      guiState.addItem(
         new GuiItemRenderState(
            new Matrix3x2f(),
            itemState,
            Math.round(originX),
            Math.round(originY),
            scissorArea
         )
      );
   }

   /**
    * The item atlas bakes with the current model-view/projection. During the
    * GUI extract phase those are still the world/HUD matrices, which renders
    * the slot off-screen (a transparent icon). Bake with identity model-view
    * and restore both matrices afterwards.
    */
   private static GuiItemAtlas.SlotView bakeItemAtlas(
      GuiItemAtlas atlas, TrackingItemStackRenderState itemState
   ) {
      Matrix4f savedModelView = new Matrix4f(RenderSystem.getModelViewMatrix());
      GpuBufferSlice savedProjection = RenderSystem.getProjectionMatrixBuffer();
      ProjectionType savedProjectionType = RenderSystem.getProjectionType();
      RenderSystem.getModelViewMatrix().identity();
      try {
         return atlas.getOrUpdate(itemState);
      } finally {
         RenderSystem.getModelViewMatrix().set(savedModelView);
         RenderSystem.setProjectionMatrix(savedProjection, savedProjectionType);
      }
   }

   private static void submitAtlasBlit(
      GuiItemAtlas.SlotView view, Matrix4f matrix, float x, float y,
      boolean scissorEnabled, int scissorX, int scissorY, int scissorWidth, int scissorHeight,
      ScissorState scissor
   ) {
      Matrix4f pose = new Matrix4f(matrix);
      GuiDeferredDraws.submitTask(
         () -> drawAtlasBlit(
            view, pose, x, y,
            scissorEnabled, scissorX, scissorY, scissorWidth, scissorHeight, scissor
         )
      );
   }

   private static void drawAtlasBlit(
      GuiItemAtlas.SlotView view, Matrix4f pose, float x, float y,
      boolean scissorEnabled, int scissorX, int scissorY, int scissorWidth, int scissorHeight,
      ScissorState scissor
   ) {
      // Use the slot view returned by getOrUpdate directly. Re-looking the slot
      // up by model identity loses armour/trim items whose identity is not
      // stable between allocation and the deferred blit.
      float u0 = view.u0();
      float v0 = view.v0();
      float u1 = view.u1();
      float v1 = view.v1();
      GuiItemAtlasTexture.INSTANCE.updateFrom(view.textureView());
      ClientAccess.cnclientMinecraft.getTextureManager()
         .register(GuiItemAtlasTexture.IDENTIFIER, GuiItemAtlasTexture.INSTANCE);
      itemBlitBuffer.addVertex(pose, x, y + 16.0F, 0.0F).setUv(u0, v1).setColor(-1);
      itemBlitBuffer.addVertex(pose, x + 16.0F, y + 16.0F, 0.0F).setUv(u1, v1).setColor(-1);
      itemBlitBuffer.addVertex(pose, x + 16.0F, y, 0.0F).setUv(u1, v0).setColor(-1);
      itemBlitBuffer.addVertex(pose, x, y, 0.0F).setUv(u0, v0).setColor(-1);
      if (scissorEnabled) {
         scissor.enable(scissorX, scissorY, scissorWidth, scissorHeight);
      } else {
         scissor.disable();
      }

      try {
         itemBlitBuffer.draw(ClientRenderTypes.itemAtlasBlit());
      } finally {
         scissor.disable();
      }
   }

   private void legacyDrawItem(
      PoseStack poseStack, ItemStack stack, float x, float y, float z, boolean flushItemBuffers
   ) {
      if (GuiDeferredDraws.deferEnabled) {
         // 26.1.2: dentro de extractGui solo se construye estado; el pintado
         // real al target ocurre en el dren (drawDeferredClientGraphics). Se
         // captura la matriz base del caller y el lighting+submit+flush se
         // rejuguan en el dren para conservar el orden frente a quads/texto
         // (los items se pintaban en fase extract y quedaban bajo el fondo
         // translucido/blur de los paneles: "items sombreados").
         // Fase extract: solo construccion de estado (model resolver).
         drawItemDeferred(poseStack, stack, x, y, z, flushItemBuffers);
         return;
      }

//#endif
      if (!stack.isEmpty()) {
         ItemStackRenderState renderState = new ItemStackRenderState();
         SubmitNodeStorage submitNodes = ClientAccess.cnclientMinecraft.gameRenderer.getSubmitNodeStorage();
         ClientAccess.cnclientMinecraft.getItemModelResolver()
            .updateForTopItem(
               renderState,
               stack,
               ItemDisplayContext.GUI,
               ClientAccess.cnclientMinecraft.level,
               null,
               0
            );
         int depthScale = 1;
         if (renderState.usesBlockLight()) {
            ClientAccess.cnclientMinecraft.gameRenderer
               .getLighting()
               .setupFor(Entry.ITEMS_3D);
            depthScale = 16;
         } else {
            ClientAccess.cnclientMinecraft.gameRenderer
               .getLighting()
               .setupFor(Entry.ITEMS_FLAT);
         }

         poseStack.pushPose();
         poseStack.translate(x + 8.0F, y + 8.0F, 150.0F + z);

         try {
            poseStack.scale(16.0F, -16.0F, depthScale);
            renderState.submit(
               poseStack,
               submitNodes,
               15728880,
               OverlayTexture.NO_OVERLAY,
               0
            );
            if (flushItemBuffers) {
               RenderUtils.INSTANCE
                  .flushEntities();
            }
         } catch (Throwable failure) {
            throw new ReportedException(CrashReport.forThrowable(failure, "Rendering item"));
         } finally {
            // A failed submit rethrows above; popPose must still run or the
            // caller's MatrixStack stays unbalanced for the rest of the frame.
            poseStack.popPose();
         }
//#if MC_1_21_11
//#else
      }
   }
//#endif

//#if MC_1_21_11
         // popPose() runs in the shared finally above (both branches).
//#else
   private static void drawItemDeferred(
      PoseStack poseStack, ItemStack stack, float x, float y, float z, boolean flushItemBuffers
   ) {
      if (stack.isEmpty()) {
         return;
//#endif
      }
//#if MC_1_21_11
//#else

      ItemStackRenderState renderState = new ItemStackRenderState();
      ClientAccess.cnclientMinecraft.getItemModelResolver()
         .updateForTopItem(
            renderState,
            stack,
            ItemDisplayContext.GUI,
            ClientAccess.cnclientMinecraft.level,
            null,
            0
         );
      boolean blockLight = renderState.usesBlockLight();
      Entry entry = blockLight ? Entry.ITEMS_3D : Entry.ITEMS_FLAT;
      int depthScale = blockLight ? 16 : 1;
      // 26.1.2: capturar la matriz FINAL (incluida la NORMAL) aplicando las
      // ops del baseline sobre el caller y restaurando: los items 3D
      // (armadura, totem) sombreados salieron del mulPose puro, que no
      // transforma normales (PoseStack nueva => normales identidad).
      poseStack.pushPose();
      poseStack.translate(x + 8.0F, y + 8.0F, 150.0F + z);
      poseStack.scale(16.0F, -16.0F, depthScale);
      Matrix4f finalPose = new Matrix4f(poseStack.last().pose());
      Matrix3f finalNormal = new Matrix3f(poseStack.last().normal());
      poseStack.popPose();
      GuiDeferredDraws.submitTask(() -> {
         ClientAccess.cnclientMinecraft.gameRenderer.getLighting().setupFor(entry);
         PoseStack drawPose = new PoseStack();
         drawPose.last().pose().set(finalPose);
         drawPose.last().normal().set(finalNormal);
         try {
            renderState.submit(
               drawPose,
               ClientAccess.cnclientMinecraft.gameRenderer.getSubmitNodeStorage(),
               15728880,
               OverlayTexture.NO_OVERLAY,
               0
            );
            if (flushItemBuffers) {
               RenderUtils.INSTANCE.flushEntities();
            }
         } catch (Throwable failure) {
            throw new ReportedException(CrashReport.forThrowable(failure, "Rendering item"));
         }
      });
//#endif
   }

   public static void drawDurabilityBar(
      PoseStack poseStack, ItemStack stack, float x, float y
   ) {
//#if MC_1_21_11
      if (stack.isBarVisible()) {
         float barX = x + 2.0F;
         float barY = y + 13.0F;
         poseStack.translate(0.0F, 0.0F, 1.0F);
         fillRect(
            poseStack, barX, barY, barX + 13.0F, barY + 2.0F, Color.black
         );
         fillRect(
            poseStack, barX, barY, barX + stack.getBarWidth(), barY + 1.0F, ARGB.opaque(stack.getBarColor())
         );
         poseStack.translate(0.0F, 0.0F, -1.0F);
//#else
      // 26.1.2: misma matematica de rects que GuiGraphicsExtractor.itemBar
      // ((x+2, y+13) backdrop 13x2 negro + barra de color alta 1px con
      // getBarWidth()), pero via ColoredRectangleRenderState en GuiRenderState
      // para que el sistema de estratos la pinte DESPUES del icono (los fills
      // del dren corren antes del blit del icono del endFrame y quedaban
      // tapados). El poseStack queda por firma; los rects son absolutos.
      if (!stack.isBarVisible()) {
         return;
//#endif
      }
//#if MC_1_21_11
//#else

      GuiRenderState guiState = ClientAccess.cnclientMinecraft.gameRenderer.getGameRenderState().guiRenderState;
      // The HUD widgets scale/translate their PoseStack (ResizableHudWidgetRenderer).
      // The item blit is transformed by that pose, so the bar has to use the same
      // transform instead of raw local coordinates; otherwise an inventory slot bar
      // lands at the top-left of the screen, on top of the player model widget.
      Matrix4f matrix = poseStack.last().pose();
      float screenX = matrix.m00() * x + matrix.m10() * y + matrix.m30();
      float screenY = matrix.m01() * x + matrix.m11() * y + matrix.m31();
      float scaleX = (float)Math.hypot(matrix.m00(), matrix.m01());
      float scaleY = (float)Math.hypot(matrix.m10(), matrix.m11());
      int barX = Math.round(screenX) + Math.round(2.0F * scaleX);
      int barY = Math.round(screenY) + Math.round(13.0F * scaleY);
      int barWidth = Math.max(1, Math.round(13.0F * scaleX));
      int barHeight = Math.max(1, Math.round(2.0F * scaleY));
      guiState.addGuiElement(
         new ColoredRectangleRenderState(
            RenderPipelines.GUI,
            TextureSetup.noTexture(),
            new Matrix3x2f(),
            barX,
            barY,
            barX + barWidth,
            barY + barHeight,
            0xFF000000,
            0xFF000000,
            null
         )
      );
      int barColor = ARGB.opaque(stack.getBarColor());
      int filledWidth = Math.max(1, Math.round(stack.getBarWidth() * scaleX));
      guiState.addGuiElement(
         new ColoredRectangleRenderState(
            RenderPipelines.GUI,
            TextureSetup.noTexture(),
            new Matrix3x2f(),
            barX,
            barY,
            barX + filledWidth,
            barY + 1,
            barColor,
            barColor,
            null
         )
      );
//#endif
   }

   public static void fillGradientRect(
      Matrix4f matrix, float x, float y, float width, float height, int topLeftColor, int topRightColor, int bottomRightColor, int bottomLeftColor
   ) {
      quadBuffer.addVertex(matrix, x, y + height, 0.0F)
         .setColor(bottomLeftColor);
      quadBuffer.addVertex(matrix, x + width, y + height, 0.0F)
         .setColor(bottomRightColor);
      quadBuffer.addVertex(matrix, x + width, y, 0.0F)
         .setColor(topRightColor);
      quadBuffer.addVertex(matrix, x, y, 0.0F)
         .setColor(topLeftColor);
   }

   public static void fillHorizontalGradient(
      Matrix4f matrix, float x, float y, float width, float height, int... colors
   ) {
      if (colors.length >= 2) {
         float segmentWidth = width / (colors.length - 1);

         for (int index = 1; index < colors.length; index++) {
            float segmentEnd = index == colors.length - 1 ? width : segmentWidth * index;
            int rightColor = colors[index];
            int leftColor = colors[index - 1];
            quadBuffer.addVertex(matrix, x + segmentEnd, y, 0.0F)
               .setColor(rightColor);
            quadBuffer.addVertex(
                  matrix, x + segmentWidth * (index - 1), y, 0.0F
               )
               .setColor(leftColor);
            quadBuffer.addVertex(
                  matrix, x + segmentWidth * (index - 1), y + height, 0.0F
               )
               .setColor(leftColor);
            quadBuffer.addVertex(
                  matrix, x + segmentEnd, y + height, 0.0F
               )
               .setColor(rightColor);
         }
      }
   }

   public static void drawText(
      PoseStack poseStack, String text, int x, int y, int color, boolean shadow
   ) {
//#if MC_1_21_11
      if (shadow) {

         FontRenderer initializedFontRenderer = FontRenderer.INSTANCE;
      }
      ClientAccess.cnclientMinecraft.font
         .drawInBatch(
            text,
            x,
            y,
            color,
            shadow,
            poseStack.last().pose(),
            FontRenderer.INSTANCE
               .getRenderer()
               .getBufferSource(),
            DisplayMode.NORMAL,
            0,
            15728880
         );
//#else
      FontRenderer.drawVanillaText(
         poseStack, text, x, y, color, shadow, DisplayMode.NORMAL
      );
//#endif
   }

   public static void drawLineRect(
      PoseStack poseStack, float left, float top, float right, float bottom, Color color
   ) {
      int packedColor = color.hashCode();
      if (color.getAlpha() != 0) {
         VertexGeometry.appendLine(lineBuffer, poseStack.last(), left, bottom, 0.0F, right, bottom, 0.0F, lineWidth, packedColor);
         VertexGeometry.appendLine(lineBuffer, poseStack.last(), right, bottom, 0.0F, right, top, 0.0F, lineWidth, packedColor);
         VertexGeometry.appendLine(lineBuffer, poseStack.last(), right, top, 0.0F, left, top, 0.0F, lineWidth, packedColor);
         VertexGeometry.appendLine(lineBuffer, poseStack.last(), left, top, 0.0F, left, bottom, 0.0F, lineWidth, packedColor);
      }
   }

   public static void drawRectOutline(
      PoseStack poseStack, float left, float top, float right, float bottom, Color color
   ) {
      fillHorizontalStrip(poseStack, left, right, top, 1.0F, color);
      fillVerticalStrip(poseStack, right, top, bottom, 1.0F, color);
      fillHorizontalStrip(poseStack, left, right, bottom, 1.0F, color);
      fillVerticalStrip(poseStack, left, top, bottom, 1.0F, color);
   }

   public static void drawItemCooldown(
      PoseStack poseStack, ItemStack stack, float x, float y
   ) {
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      float partialTick = ClientAccess.cnclientMinecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);
      float cooldown = player == null ? 0.0F : player.getCooldowns().getCooldownPercent(stack, partialTick);
      if (cooldown > 0.0F) {
         float top = y + Mth.floor(16.0F * (1.0F - cooldown));
         float bottom = top + Mth.ceil(16.0F * cooldown);
         fillRect(
            poseStack,
            x,
            top,
            x + 16.0F,
            bottom,
            0x7FFFFFFF
         );
      }
   }

   public static void fillRect(
      PoseStack poseStack, float left, float top, float right, float bottom, int color
   ) {
      if (ARGB.alpha(color) != 0) {
         quadBuffer.addVertex(
               poseStack.last().pose(), left, bottom, 0.0F
            )
            .setColor(color);
         quadBuffer.addVertex(
               poseStack.last().pose(), right, bottom, 0.0F
            )
            .setColor(color);
         quadBuffer.addVertex(
               poseStack.last().pose(), right, top, 0.0F
            )
            .setColor(color);
         quadBuffer.addVertex(
               poseStack.last().pose(), left, top, 0.0F
            )
            .setColor(color);
      }
   }

   public static void fillVerticalGradient(
      PoseStack poseStack, float x, float y, float width, float height, int topColor, int bottomColor
   ) {
      fillGradientRect(
         poseStack.last().pose(), x, y, width, height, topColor, topColor, bottomColor, bottomColor
      );
   }

   public static void fillRect(
      PoseStack poseStack, float left, float top, float right, float bottom, Color color
   ) {
      fillRect(poseStack, left, top, right, bottom, color.hashCode());
   }

   private static void fillHorizontalStrip(
      PoseStack poseStack, float left, float right, float y, float thickness, Color color
   ) {
      fillRect(poseStack, left, y, right + thickness, y + thickness, color);
   }

   public static void fillHorizontalGradient(
      PoseStack poseStack, float x, float y, float width, float height, int leftColor, int rightColor
   ) {
      fillGradientRect(
         poseStack.last().pose(), x, y, width, height, leftColor, rightColor, rightColor, leftColor
      );
   }

   public static void flush(boolean flushText) {
//#if MC_1_21_11
      flush(GUI_QUADS, flushText);
//#else
      flush(ClientRenderTypes.gui(), flushText);
//#endif
   }

   public static void flush(RenderType quadRenderType, boolean flushText) {
//#if MC_1_21_11
      MeshDrawContext.setRenderType(quadRenderType);
//#else
      MeshDrawContext.setRenderType(
         quadRenderType
      );
//#endif
      quadBuffer.draw();
      MeshDrawContext.setRenderType(
         ClientRenderTypes.worldLines()
      );
      lineBuffer.draw();
      if (flushText) {
         FontRenderer.INSTANCE
            .flush();
      }
   }

}
//#endif
