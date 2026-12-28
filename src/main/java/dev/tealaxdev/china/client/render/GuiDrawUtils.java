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
   static final MeshBuffer textureBuffer = MeshBuffer.create();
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
      VertexConsumer vertices = ClientAccess.mc().renderBuffers()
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

   /**
    * Draws a full texture quad right away through the mod's own mesh buffer,
    * the same path the font glyphs use. Pending color fills are flushed first
    * so the texture stays on top of them.
    */
   public static void drawTextureNow(
      PoseStack poseStack, Identifier texture, int x, int y, int width, int height, int color
   ) {
      flush(false);
      textureBuffer.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      Matrix4f matrix = poseStack.last().pose();
      textureBuffer.addVertex(matrix, x, y, 0.0F).setUv(0.0F, 0.0F).setColor(color);
      textureBuffer.addVertex(matrix, x, y + height, 0.0F).setUv(0.0F, 1.0F).setColor(color);
      textureBuffer.addVertex(matrix, x + width, y + height, 0.0F).setUv(1.0F, 1.0F).setColor(color);
      textureBuffer.addVertex(matrix, x + width, y, 0.0F).setUv(1.0F, 0.0F).setColor(color);
      MeshDrawContext.setRenderType(ClientRenderTypes.image(texture, false));
      MeshBuffer.draw(textureBuffer);
   }

   public static void drawItem(
      PoseStack poseStack, ItemStack stack, float x, float y, float z, boolean flushItemBuffers
   ) {
      if (!stack.isEmpty()) {
         ItemStackRenderState renderState = new ItemStackRenderState();
         ClientAccess.mc().getItemModelResolver().updateForTopItem(
            renderState, stack, ItemDisplayContext.GUI, ClientAccess.mc().level, null, 0
         );
         int depthScale = renderState.usesBlockLight() ? 16 : 1;
//#if MC_1_21_5
         if (renderState.usesBlockLight()) {
            com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
         } else {
            com.mojang.blaze3d.platform.Lighting.setupForFlatItems();
         }
//#else
         ClientAccess.mc().gameRenderer.getLighting().setupFor(
            renderState.usesBlockLight() ? Entry.ITEMS_3D : Entry.ITEMS_FLAT
         );
//#endif
         poseStack.pushPose();
         poseStack.translate(x + 8.0F, y + 8.0F, 150.0F + z);
         try {
            poseStack.scale(16.0F, -16.0F, depthScale);
            renderState.render(
               poseStack, ClientAccess.mc().renderBuffers().bufferSource(),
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
      if (ClientAccess.mc().font == null) {
         return;
      }
      ClientAccess.mc().font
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
      LocalPlayer player = ClientAccess.mc().player;
      float partialTick = ClientAccess.mc().getDeltaTracker().getGameTimeDeltaPartialTick(true);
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

   /**
    * Segment count that keeps a circle approximation within a pixel of the
    * true curve without overloading the shared quad buffer for big shapes.
    */
   private static int circleSegments(float radius) {
      return Mth.clamp((int)Math.ceil(radius * 2.0F), 16, 64);
   }

   private static int lerpColor(int firstColor, int secondColor, float progress) {
      float clamped = Mth.clamp(progress, 0.0F, 1.0F);
      return ColorUtils.argb(
         Math.round(Mth.lerp(clamped, ARGB.alpha(firstColor), ARGB.alpha(secondColor))),
         Math.round(Mth.lerp(clamped, ARGB.red(firstColor), ARGB.red(secondColor))),
         Math.round(Mth.lerp(clamped, ARGB.green(firstColor), ARGB.green(secondColor))),
         Math.round(Mth.lerp(clamped, ARGB.blue(firstColor), ARGB.blue(secondColor)))
      );
   }

   private static int colorAt(
      int topColor, int bottomColor, float top, float bottom, float y
   ) {
      return bottom - top <= 0.0F
         ? topColor
         : lerpColor(topColor, bottomColor, (y - top) / (bottom - top));
   }

   public static void drawLine(
      PoseStack poseStack, float fromX, float fromY, float toX, float toY, float width, int color
   ) {
      VertexGeometry.appendLine(
         lineBuffer, poseStack.last(), fromX, fromY, 0.0F, toX, toY, 0.0F, width, color
      );
   }

   public static void fillCircle(
      PoseStack poseStack, float centerX, float centerY, float radius, int color
   ) {
      fillEllipse(poseStack, centerX, centerY, radius, radius, color);
   }

   public static void fillCircle(
      PoseStack poseStack, float centerX, float centerY, float radius, int segments, int color
   ) {
      fillEllipse(poseStack, centerX, centerY, radius, radius, segments, color);
   }

   public static void fillEllipse(
      PoseStack poseStack, float centerX, float centerY, float radiusX, float radiusY, int color
   ) {
      fillEllipse(
         poseStack, centerX, centerY, radiusX, radiusY,
         circleSegments(Math.max(radiusX, radiusY)), color
      );
   }

   public static void fillEllipse(
      PoseStack poseStack, float centerX, float centerY, float radiusX, float radiusY, int segments, int color
   ) {
      if (radiusX <= 0.0F || radiusY <= 0.0F) {
         return;
      }
      int clampedSegments = Math.max(3, segments);
      Matrix4f matrix = poseStack.last().pose();
      double angleStep = Math.PI * 2.0D / clampedSegments;
      float previousX = centerX + radiusX;
      float previousY = centerY;
      for (int segment = 1; segment <= clampedSegments; segment++) {
         double angle = angleStep * segment;
         float x = centerX + (float)(radiusX * Math.cos(angle));
         float y = centerY + (float)(radiusY * Math.sin(angle));
         // The shared mesh is QUADS-only; duplicating the last vertex collapses
         // the quad into the triangle of the fan segment.
         quadBuffer.addVertex(matrix, centerX, centerY, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, previousX, previousY, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, x, y, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, x, y, 0.0F).setColor(color);
         previousX = x;
         previousY = y;
      }
   }

   public static void drawCircleOutline(
      PoseStack poseStack, float centerX, float centerY, float radius, float thickness, int color
   ) {
      drawEllipseOutline(
         poseStack, centerX, centerY, radius, radius, thickness, circleSegments(radius), color
      );
   }

   public static void drawEllipseOutline(
      PoseStack poseStack, float centerX, float centerY, float radiusX, float radiusY, float thickness, int segments, int color
   ) {
      if (radiusX <= 0.0F || radiusY <= 0.0F || thickness <= 0.0F) {
         return;
      }
      int clampedSegments = Math.max(3, segments);
      float innerRadiusX = Math.max(radiusX - thickness, 0.0F);
      float innerRadiusY = Math.max(radiusY - thickness, 0.0F);
      Matrix4f matrix = poseStack.last().pose();
      double angleStep = Math.PI * 2.0D / clampedSegments;
      float previousOuterX = centerX + radiusX;
      float previousOuterY = centerY;
      float previousInnerX = centerX + innerRadiusX;
      float previousInnerY = centerY;
      for (int segment = 1; segment <= clampedSegments; segment++) {
         double angle = angleStep * segment;
         float cosine = (float)Math.cos(angle);
         float sine = (float)Math.sin(angle);
         float outerX = centerX + radiusX * cosine;
         float outerY = centerY + radiusY * sine;
         float innerX = centerX + innerRadiusX * cosine;
         float innerY = centerY + innerRadiusY * sine;
         // GUI pipelines cull back faces. Keep the same winding as fillRect
         // (front face) so the corner stroke is not dropped.
         quadBuffer.addVertex(matrix, previousInnerX, previousInnerY, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, innerX, innerY, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, outerX, outerY, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, previousOuterX, previousOuterY, 0.0F).setColor(color);
         previousOuterX = outerX;
         previousOuterY = outerY;
         previousInnerX = innerX;
         previousInnerY = innerY;
      }
   }

   public static void fillTriangle(
      PoseStack poseStack, float x1, float y1, float x2, float y2, float x3, float y3, int color
   ) {
      fillTriangle(poseStack, x1, y1, x2, y2, x3, y3, color, color, color);
   }

   public static void fillTriangle(
      PoseStack poseStack, float x1, float y1, float x2, float y2, float x3, float y3, int firstColor, int secondColor, int thirdColor
   ) {
      Matrix4f matrix = poseStack.last().pose();
      quadBuffer.addVertex(matrix, x1, y1, 0.0F).setColor(firstColor);
      quadBuffer.addVertex(matrix, x2, y2, 0.0F).setColor(secondColor);
      quadBuffer.addVertex(matrix, x3, y3, 0.0F).setColor(thirdColor);
      quadBuffer.addVertex(matrix, x3, y3, 0.0F).setColor(thirdColor);
   }

   public static void drawTriangleOutline(
      PoseStack poseStack, float x1, float y1, float x2, float y2, float x3, float y3, float width, int color
   ) {
      drawLine(poseStack, x1, y1, x2, y2, width, color);
      drawLine(poseStack, x2, y2, x3, y3, width, color);
      drawLine(poseStack, x3, y3, x1, y1, width, color);
   }

   public static void fillRoundedRect(
      PoseStack poseStack, float left, float top, float right, float bottom, float radius, int color
   ) {
      fillRoundedRect(poseStack, left, top, right, bottom, radius, color, color);
   }

   public static void fillRoundedRect(
      PoseStack poseStack, float left, float top, float right, float bottom, float radius, int topColor, int bottomColor
   ) {
      if (right < left) {
         float previousLeft = left;
         left = right;
         right = previousLeft;
      }
      if (bottom < top) {
         float previousTop = top;
         top = bottom;
         bottom = previousTop;
      }
      if (right - left <= 0.0F || bottom - top <= 0.0F) {
         return;
      }
      Matrix4f matrix = poseStack.last().pose();
      float cornerRadius = Mth.clamp(radius, 0.0F, Math.min(right - left, bottom - top) / 2.0F);
      if (cornerRadius <= 0.0F) {
         fillGradientRect(
            matrix, left, top, right - left, bottom - top, topColor, topColor, bottomColor, bottomColor
         );
         return;
      }
      int middleTopColor = colorAt(topColor, bottomColor, top, bottom, top + cornerRadius);
      int middleBottomColor = colorAt(topColor, bottomColor, top, bottom, bottom - cornerRadius);
      // Middle column spans the full height; the side columns cover the
      // straight edges between the corner arcs.
      fillGradientRect(
         matrix, left + cornerRadius, top, right - left - 2.0F * cornerRadius, bottom - top,
         topColor, topColor, bottomColor, bottomColor
      );
      fillGradientRect(
         matrix, left, top + cornerRadius, cornerRadius, bottom - top - 2.0F * cornerRadius,
         middleTopColor, middleTopColor, middleBottomColor, middleBottomColor
      );
      fillGradientRect(
         matrix, right - cornerRadius, top + cornerRadius, cornerRadius, bottom - top - 2.0F * cornerRadius,
         middleTopColor, middleTopColor, middleBottomColor, middleBottomColor
      );
      int cornerSegments = Math.max(4, circleSegments(cornerRadius) / 2);
      fillCorner(matrix, left + cornerRadius, top + cornerRadius, cornerRadius, 180.0D, 270.0D, cornerSegments, topColor, bottomColor, top, bottom);
      fillCorner(matrix, right - cornerRadius, top + cornerRadius, cornerRadius, 270.0D, 360.0D, cornerSegments, topColor, bottomColor, top, bottom);
      fillCorner(matrix, right - cornerRadius, bottom - cornerRadius, cornerRadius, 0.0D, 90.0D, cornerSegments, topColor, bottomColor, top, bottom);
      fillCorner(matrix, left + cornerRadius, bottom - cornerRadius, cornerRadius, 90.0D, 180.0D, cornerSegments, topColor, bottomColor, top, bottom);
   }

   /**
    * Rounded rectangle with only the top or the bottom corners rounded. Used
    * by the ClickGUI panels so the header and the body form one rounded card.
    */
   public static void fillRoundedRect(
      PoseStack poseStack, float left, float top, float right, float bottom, float radius, int color, boolean roundTop, boolean roundBottom
   ) {
      if (roundTop && roundBottom) {
         fillRoundedRect(poseStack, left, top, right, bottom, radius, color);
         return;
      }
      if (right < left) {
         float previousLeft = left;
         left = right;
         right = previousLeft;
      }
      if (bottom < top) {
         float previousTop = top;
         top = bottom;
         bottom = previousTop;
      }
      if (right - left <= 0.0F || bottom - top <= 0.0F) {
         return;
      }
      // A one-sided rounded fill only needs the radius to fit the rounded end.
      // Clamping it to half the height made a short header corner smaller than
      // the panel's glass corner.
      float maxRadius = roundTop && roundBottom
         ? Math.min(right - left, bottom - top) / 2.0F
         : Math.min((right - left) / 2.0F, bottom - top);
      float cornerRadius = Mth.clamp(radius, 0.0F, maxRadius);
      if (cornerRadius <= 0.0F || (!roundTop && !roundBottom)) {
         fillRect(poseStack, left, top, right, bottom, color);
         return;
      }
      Matrix4f matrix = poseStack.last().pose();
      int cornerSegments = Math.max(4, circleSegments(cornerRadius) / 2);
      // Middle column spans the full height; the side columns cover the
      // straight edges between the rounded end and the square end.
      fillRect(poseStack, left + cornerRadius, top, right - cornerRadius, bottom, color);
      if (roundTop) {
         fillRect(poseStack, left, top + cornerRadius, left + cornerRadius, bottom, color);
         fillRect(poseStack, right - cornerRadius, top + cornerRadius, right, bottom, color);
         fillCorner(matrix, left + cornerRadius, top + cornerRadius, cornerRadius, 180.0D, 270.0D, cornerSegments, color, color, top, bottom);
         fillCorner(matrix, right - cornerRadius, top + cornerRadius, cornerRadius, 270.0D, 360.0D, cornerSegments, color, color, top, bottom);
      } else {
         fillRect(poseStack, left, top, left + cornerRadius, bottom - cornerRadius, color);
         fillRect(poseStack, right - cornerRadius, top, right, bottom - cornerRadius, color);
         fillCorner(matrix, right - cornerRadius, bottom - cornerRadius, cornerRadius, 0.0D, 90.0D, cornerSegments, color, color, top, bottom);
         fillCorner(matrix, left + cornerRadius, bottom - cornerRadius, cornerRadius, 90.0D, 180.0D, cornerSegments, color, color, top, bottom);
      }
   }

   /**
    * Outline drawn just outside a rounded rectangle. The inner bounds are the
    * rounded shape; the stroke grows outward by the given thickness.
    */
   public static void drawRoundedRectOutline(
      PoseStack poseStack, float left, float top, float right, float bottom, float radius, float thickness, int color
   ) {
      if (right < left) {
         float previousLeft = left;
         left = right;
         right = previousLeft;
      }
      if (bottom < top) {
         float previousTop = top;
         top = bottom;
         bottom = previousTop;
      }
      if (right - left <= 0.0F || bottom - top <= 0.0F || thickness <= 0.0F) {
         return;
      }
      float innerRadius = Mth.clamp(radius, 0.0F, Math.min(right - left, bottom - top) / 2.0F);
      if (innerRadius <= 0.0F) {
         fillRect(poseStack, left - thickness, top - thickness, right + thickness, top, color);
         fillRect(poseStack, left - thickness, bottom, right + thickness, bottom + thickness, color);
         fillRect(poseStack, left - thickness, top, left, bottom, color);
         fillRect(poseStack, right, top, right + thickness, bottom, color);
         return;
      }
      float outerRadius = innerRadius + thickness;
      fillRect(poseStack, left - thickness + outerRadius, top - thickness, right + thickness - outerRadius, top, color);
      fillRect(poseStack, left - thickness + outerRadius, bottom, right + thickness - outerRadius, bottom + thickness, color);
      fillRect(poseStack, left - thickness, top - thickness + outerRadius, left, bottom + thickness - outerRadius, color);
      fillRect(poseStack, right, top - thickness + outerRadius, right + thickness, bottom + thickness - outerRadius, color);
      int cornerSegments = Math.max(4, circleSegments(innerRadius) / 2);
      Matrix4f matrix = poseStack.last().pose();
      drawRoundedCornerOutline(matrix, left + innerRadius, top + innerRadius, innerRadius, thickness, 180.0D, 270.0D, cornerSegments, color);
      drawRoundedCornerOutline(matrix, right - innerRadius, top + innerRadius, innerRadius, thickness, 270.0D, 360.0D, cornerSegments, color);
      drawRoundedCornerOutline(matrix, right - innerRadius, bottom - innerRadius, innerRadius, thickness, 0.0D, 90.0D, cornerSegments, color);
      drawRoundedCornerOutline(matrix, left + innerRadius, bottom - innerRadius, innerRadius, thickness, 90.0D, 180.0D, cornerSegments, color);
   }

   private static void drawRoundedCornerOutline(
      Matrix4f matrix, float centerX, float centerY, float innerRadius, float thickness, double startDegrees, double endDegrees, int segments, int color
   ) {
      double start = Math.toRadians(startDegrees);
      double angleStep = (Math.toRadians(endDegrees) - start) / segments;
      float outerRadius = innerRadius + thickness;
      float previousOuterX = centerX + outerRadius * (float)Math.cos(start);
      float previousOuterY = centerY + outerRadius * (float)Math.sin(start);
      float previousInnerX = centerX + innerRadius * (float)Math.cos(start);
      float previousInnerY = centerY + innerRadius * (float)Math.sin(start);
      for (int segment = 1; segment <= segments; segment++) {
         double angle = start + angleStep * segment;
         float cosine = (float)Math.cos(angle);
         float sine = (float)Math.sin(angle);
         float outerX = centerX + outerRadius * cosine;
         float outerY = centerY + outerRadius * sine;
         float innerX = centerX + innerRadius * cosine;
         float innerY = centerY + innerRadius * sine;
         // GUI pipelines cull back faces. Keep the same winding as fillRect
         // (front face) so the corner stroke is not dropped.
         quadBuffer.addVertex(matrix, previousInnerX, previousInnerY, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, innerX, innerY, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, outerX, outerY, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, previousOuterX, previousOuterY, 0.0F).setColor(color);
         previousOuterX = outerX;
         previousOuterY = outerY;
         previousInnerX = innerX;
         previousInnerY = innerY;
      }
   }

   private static void fillCorner(
      Matrix4f matrix, float centerX, float centerY, float radius, double startDegrees, double endDegrees, int segments,
      int topColor, int bottomColor, float top, float bottom
   ) {
      double start = Math.toRadians(startDegrees);
      double angleStep = (Math.toRadians(endDegrees) - start) / segments;
      float previousX = centerX + radius * (float)Math.cos(start);
      float previousY = centerY + radius * (float)Math.sin(start);
      int centerColor = colorAt(topColor, bottomColor, top, bottom, centerY);
      for (int segment = 1; segment <= segments; segment++) {
         double angle = start + angleStep * segment;
         float x = centerX + radius * (float)Math.cos(angle);
         float y = centerY + radius * (float)Math.sin(angle);
         int currentColor = colorAt(topColor, bottomColor, top, bottom, y);
         int previousColor = colorAt(topColor, bottomColor, top, bottom, previousY);
         // GUI pipelines cull back faces. Keep the same winding as fillRect
         // (front face) so the corner fan is not dropped and the rounded
         // corner does not turn into a square cutout.
         quadBuffer.addVertex(matrix, centerX, centerY, 0.0F).setColor(centerColor);
         quadBuffer.addVertex(matrix, x, y, 0.0F).setColor(currentColor);
         quadBuffer.addVertex(matrix, previousX, previousY, 0.0F).setColor(previousColor);
         quadBuffer.addVertex(matrix, previousX, previousY, 0.0F).setColor(previousColor);
         previousX = x;
         previousY = y;
      }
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
import dev.tealaxdev.china.mixin.GameRendererAccessor;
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
   static final MeshBuffer textureBuffer = MeshBuffer.create();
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
      VertexConsumer vertices = ClientAccess.mc().renderBuffers()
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

   /**
    * Draws a full texture quad right away through the mod's own mesh buffer,
    * the same path the font glyphs use. Pending color fills are flushed first
    * so the texture stays on top of them.
    */
   public static void drawTextureNow(
      PoseStack poseStack, Identifier texture, int x, int y, int width, int height, int color
   ) {
      flush(false);
      textureBuffer.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      Matrix4f matrix = poseStack.last().pose();
      textureBuffer.addVertex(matrix, x, y, 0.0F).setUv(0.0F, 0.0F).setColor(color);
      textureBuffer.addVertex(matrix, x, y + height, 0.0F).setUv(0.0F, 1.0F).setColor(color);
      textureBuffer.addVertex(matrix, x + width, y + height, 0.0F).setUv(1.0F, 1.0F).setColor(color);
      textureBuffer.addVertex(matrix, x + width, y, 0.0F).setUv(1.0F, 0.0F).setColor(color);
      MeshDrawContext.setRenderType(ClientRenderTypes.image(texture, false));
      MeshBuffer.draw(textureBuffer);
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
      GuiRenderState guiState = ClientAccess.mc().gameRenderer.getGameRenderState().guiRenderState;
      TrackingItemStackRenderState itemState = new TrackingItemStackRenderState();
      ClientAccess.mc().getItemModelResolver()
         .updateForTopItem(
            itemState,
            stack,
            ItemDisplayContext.GUI,
            ClientAccess.mc().level,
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
         guiRenderer = ((GameRendererAccessor)ClientAccess.mc().gameRenderer)
            .getGuiRenderer();
         atlas = guiRenderer == null ? null : ((GuiRendererAccessor)(Object)guiRenderer).getItemAtlas();
         if (atlas != null) {
            view = bakeItemAtlas(atlas, itemState);
            // GuiItemAtlas#drawToSlot ends with disableScissorForRenderTypeDraws,
            // so the GUI's scissor is gone after a bake that had to render a new
            // slot. Put the state captured above back or every later draw of
            // this extract frame loses its clipping.
            if (scissorEnabled) {
               scissor.enable(scissorX, scissorY, scissorWidth, scissorHeight);
            } else {
               scissor.disable();
            }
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

      // Fold the widget transform into the 2D pose instead of pre-transforming
      // only the origin: a scaled or rotated HUD widget pose used to be dropped
      // (identity pose + rounded origin), so items rendered at the wrong size
      // and place. This mirrors vanilla's GuiGraphicsExtractor.item, which
      // hands the current pose plus integer coordinates to GuiItemRenderState.
      // The coordinates must ride in the pose too: GuiItemRenderState resolves
      // the final position as pose * (x, y), and this fallback path used to
      // pass 0, 0 and lose the item offset (items piled at the widget origin).
      Matrix3x2f itemPose = new Matrix3x2f(
         matrix.m00(), matrix.m01(), matrix.m10(), matrix.m11(), matrix.m30(), matrix.m31()
      );
      itemPose.translate(x, y);
      guiState.addItem(
         new GuiItemRenderState(
            itemPose,
            itemState,
            0,
            0,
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
      ClientAccess.mc().getTextureManager()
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
         SubmitNodeStorage submitNodes = ClientAccess.mc().gameRenderer.getSubmitNodeStorage();
         ClientAccess.mc().getItemModelResolver()
            .updateForTopItem(
               renderState,
               stack,
               ItemDisplayContext.GUI,
               ClientAccess.mc().level,
               null,
               0
            );
         int depthScale = 1;
         if (renderState.usesBlockLight()) {
            ClientAccess.mc().gameRenderer
               .getLighting()
               .setupFor(Entry.ITEMS_3D);
            depthScale = 16;
         } else {
            ClientAccess.mc().gameRenderer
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
      ClientAccess.mc().getItemModelResolver()
         .updateForTopItem(
            renderState,
            stack,
            ItemDisplayContext.GUI,
            ClientAccess.mc().level,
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
         ClientAccess.mc().gameRenderer.getLighting().setupFor(entry);
         PoseStack drawPose = new PoseStack();
         drawPose.last().pose().set(finalPose);
         drawPose.last().normal().set(finalNormal);
         try {
            renderState.submit(
               drawPose,
               ClientAccess.mc().gameRenderer.getSubmitNodeStorage(),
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

      GuiRenderState guiState = ClientAccess.mc().gameRenderer.getGameRenderState().guiRenderState;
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
      // The backdrop height is scaled with the widget pose, so the coloured
      // bar must be too - a fixed 1px line left a 4px-tall backdrop with a
      // 1px fill when the HUD was scaled up.
      int filledHeight = Math.max(1, Math.round(scaleY));
      guiState.addGuiElement(
         new ColoredRectangleRenderState(
            RenderPipelines.GUI,
            TextureSetup.noTexture(),
            new Matrix3x2f(),
            barX,
            barY,
            barX + filledWidth,
            barY + filledHeight,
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
      if (ClientAccess.mc().font == null) {
         return;
      }
      ClientAccess.mc().font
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
      LocalPlayer player = ClientAccess.mc().player;
      float partialTick = ClientAccess.mc().getDeltaTracker().getGameTimeDeltaPartialTick(true);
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

   /**
    * Segment count that keeps a circle approximation within a pixel of the
    * true curve without overloading the shared quad buffer for big shapes.
    */
   private static int circleSegments(float radius) {
      return Mth.clamp((int)Math.ceil(radius * 2.0F), 16, 64);
   }

   private static int lerpColor(int firstColor, int secondColor, float progress) {
      float clamped = Mth.clamp(progress, 0.0F, 1.0F);
      return ColorUtils.argb(
         Math.round(Mth.lerp(clamped, ARGB.alpha(firstColor), ARGB.alpha(secondColor))),
         Math.round(Mth.lerp(clamped, ARGB.red(firstColor), ARGB.red(secondColor))),
         Math.round(Mth.lerp(clamped, ARGB.green(firstColor), ARGB.green(secondColor))),
         Math.round(Mth.lerp(clamped, ARGB.blue(firstColor), ARGB.blue(secondColor)))
      );
   }

   private static int colorAt(
      int topColor, int bottomColor, float top, float bottom, float y
   ) {
      return bottom - top <= 0.0F
         ? topColor
         : lerpColor(topColor, bottomColor, (y - top) / (bottom - top));
   }

   public static void drawLine(
      PoseStack poseStack, float fromX, float fromY, float toX, float toY, float width, int color
   ) {
      VertexGeometry.appendLine(
         lineBuffer, poseStack.last(), fromX, fromY, 0.0F, toX, toY, 0.0F, width, color
      );
   }

   public static void fillCircle(
      PoseStack poseStack, float centerX, float centerY, float radius, int color
   ) {
      fillEllipse(poseStack, centerX, centerY, radius, radius, color);
   }

   public static void fillCircle(
      PoseStack poseStack, float centerX, float centerY, float radius, int segments, int color
   ) {
      fillEllipse(poseStack, centerX, centerY, radius, radius, segments, color);
   }

   public static void fillEllipse(
      PoseStack poseStack, float centerX, float centerY, float radiusX, float radiusY, int color
   ) {
      fillEllipse(
         poseStack, centerX, centerY, radiusX, radiusY,
         circleSegments(Math.max(radiusX, radiusY)), color
      );
   }

   public static void fillEllipse(
      PoseStack poseStack, float centerX, float centerY, float radiusX, float radiusY, int segments, int color
   ) {
      if (radiusX <= 0.0F || radiusY <= 0.0F) {
         return;
      }
      int clampedSegments = Math.max(3, segments);
      Matrix4f matrix = poseStack.last().pose();
      double angleStep = Math.PI * 2.0D / clampedSegments;
      float previousX = centerX + radiusX;
      float previousY = centerY;
      for (int segment = 1; segment <= clampedSegments; segment++) {
         double angle = angleStep * segment;
         float x = centerX + (float)(radiusX * Math.cos(angle));
         float y = centerY + (float)(radiusY * Math.sin(angle));
         // The shared mesh is QUADS-only; duplicating the last vertex collapses
         // the quad into the triangle of the fan segment.
         quadBuffer.addVertex(matrix, centerX, centerY, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, previousX, previousY, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, x, y, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, x, y, 0.0F).setColor(color);
         previousX = x;
         previousY = y;
      }
   }

   public static void drawCircleOutline(
      PoseStack poseStack, float centerX, float centerY, float radius, float thickness, int color
   ) {
      drawEllipseOutline(
         poseStack, centerX, centerY, radius, radius, thickness, circleSegments(radius), color
      );
   }

   public static void drawEllipseOutline(
      PoseStack poseStack, float centerX, float centerY, float radiusX, float radiusY, float thickness, int segments, int color
   ) {
      if (radiusX <= 0.0F || radiusY <= 0.0F || thickness <= 0.0F) {
         return;
      }
      int clampedSegments = Math.max(3, segments);
      float innerRadiusX = Math.max(radiusX - thickness, 0.0F);
      float innerRadiusY = Math.max(radiusY - thickness, 0.0F);
      Matrix4f matrix = poseStack.last().pose();
      double angleStep = Math.PI * 2.0D / clampedSegments;
      float previousOuterX = centerX + radiusX;
      float previousOuterY = centerY;
      float previousInnerX = centerX + innerRadiusX;
      float previousInnerY = centerY;
      for (int segment = 1; segment <= clampedSegments; segment++) {
         double angle = angleStep * segment;
         float cosine = (float)Math.cos(angle);
         float sine = (float)Math.sin(angle);
         float outerX = centerX + radiusX * cosine;
         float outerY = centerY + radiusY * sine;
         float innerX = centerX + innerRadiusX * cosine;
         float innerY = centerY + innerRadiusY * sine;
         // GUI pipelines cull back faces. Keep the same winding as fillRect
         // (front face) so the corner stroke is not dropped.
         quadBuffer.addVertex(matrix, previousInnerX, previousInnerY, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, innerX, innerY, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, outerX, outerY, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, previousOuterX, previousOuterY, 0.0F).setColor(color);
         previousOuterX = outerX;
         previousOuterY = outerY;
         previousInnerX = innerX;
         previousInnerY = innerY;
      }
   }

   public static void fillTriangle(
      PoseStack poseStack, float x1, float y1, float x2, float y2, float x3, float y3, int color
   ) {
      fillTriangle(poseStack, x1, y1, x2, y2, x3, y3, color, color, color);
   }

   public static void fillTriangle(
      PoseStack poseStack, float x1, float y1, float x2, float y2, float x3, float y3, int firstColor, int secondColor, int thirdColor
   ) {
      Matrix4f matrix = poseStack.last().pose();
      quadBuffer.addVertex(matrix, x1, y1, 0.0F).setColor(firstColor);
      quadBuffer.addVertex(matrix, x2, y2, 0.0F).setColor(secondColor);
      quadBuffer.addVertex(matrix, x3, y3, 0.0F).setColor(thirdColor);
      quadBuffer.addVertex(matrix, x3, y3, 0.0F).setColor(thirdColor);
   }

   public static void drawTriangleOutline(
      PoseStack poseStack, float x1, float y1, float x2, float y2, float x3, float y3, float width, int color
   ) {
      drawLine(poseStack, x1, y1, x2, y2, width, color);
      drawLine(poseStack, x2, y2, x3, y3, width, color);
      drawLine(poseStack, x3, y3, x1, y1, width, color);
   }

   public static void fillRoundedRect(
      PoseStack poseStack, float left, float top, float right, float bottom, float radius, int color
   ) {
      fillRoundedRect(poseStack, left, top, right, bottom, radius, color, color);
   }

   public static void fillRoundedRect(
      PoseStack poseStack, float left, float top, float right, float bottom, float radius, int topColor, int bottomColor
   ) {
      if (right < left) {
         float previousLeft = left;
         left = right;
         right = previousLeft;
      }
      if (bottom < top) {
         float previousTop = top;
         top = bottom;
         bottom = previousTop;
      }
      if (right - left <= 0.0F || bottom - top <= 0.0F) {
         return;
      }
      Matrix4f matrix = poseStack.last().pose();
      float cornerRadius = Mth.clamp(radius, 0.0F, Math.min(right - left, bottom - top) / 2.0F);
      if (cornerRadius <= 0.0F) {
         fillGradientRect(
            matrix, left, top, right - left, bottom - top, topColor, topColor, bottomColor, bottomColor
         );
         return;
      }
      int middleTopColor = colorAt(topColor, bottomColor, top, bottom, top + cornerRadius);
      int middleBottomColor = colorAt(topColor, bottomColor, top, bottom, bottom - cornerRadius);
      // Middle column spans the full height; the side columns cover the
      // straight edges between the corner arcs.
      fillGradientRect(
         matrix, left + cornerRadius, top, right - left - 2.0F * cornerRadius, bottom - top,
         topColor, topColor, bottomColor, bottomColor
      );
      fillGradientRect(
         matrix, left, top + cornerRadius, cornerRadius, bottom - top - 2.0F * cornerRadius,
         middleTopColor, middleTopColor, middleBottomColor, middleBottomColor
      );
      fillGradientRect(
         matrix, right - cornerRadius, top + cornerRadius, cornerRadius, bottom - top - 2.0F * cornerRadius,
         middleTopColor, middleTopColor, middleBottomColor, middleBottomColor
      );
      int cornerSegments = Math.max(4, circleSegments(cornerRadius) / 2);
      fillCorner(matrix, left + cornerRadius, top + cornerRadius, cornerRadius, 180.0D, 270.0D, cornerSegments, topColor, bottomColor, top, bottom);
      fillCorner(matrix, right - cornerRadius, top + cornerRadius, cornerRadius, 270.0D, 360.0D, cornerSegments, topColor, bottomColor, top, bottom);
      fillCorner(matrix, right - cornerRadius, bottom - cornerRadius, cornerRadius, 0.0D, 90.0D, cornerSegments, topColor, bottomColor, top, bottom);
      fillCorner(matrix, left + cornerRadius, bottom - cornerRadius, cornerRadius, 90.0D, 180.0D, cornerSegments, topColor, bottomColor, top, bottom);
   }

   /**
    * Rounded rectangle with only the top or the bottom corners rounded. Used
    * by the ClickGUI panels so the header and the body form one rounded card.
    */
   public static void fillRoundedRect(
      PoseStack poseStack, float left, float top, float right, float bottom, float radius, int color, boolean roundTop, boolean roundBottom
   ) {
      if (roundTop && roundBottom) {
         fillRoundedRect(poseStack, left, top, right, bottom, radius, color);
         return;
      }
      if (right < left) {
         float previousLeft = left;
         left = right;
         right = previousLeft;
      }
      if (bottom < top) {
         float previousTop = top;
         top = bottom;
         bottom = previousTop;
      }
      if (right - left <= 0.0F || bottom - top <= 0.0F) {
         return;
      }
      // A one-sided rounded fill only needs the radius to fit the rounded end.
      // Clamping it to half the height made a short header corner smaller than
      // the panel's glass corner.
      float maxRadius = roundTop && roundBottom
         ? Math.min(right - left, bottom - top) / 2.0F
         : Math.min((right - left) / 2.0F, bottom - top);
      float cornerRadius = Mth.clamp(radius, 0.0F, maxRadius);
      if (cornerRadius <= 0.0F || (!roundTop && !roundBottom)) {
         fillRect(poseStack, left, top, right, bottom, color);
         return;
      }
      Matrix4f matrix = poseStack.last().pose();
      int cornerSegments = Math.max(4, circleSegments(cornerRadius) / 2);
      // Middle column spans the full height; the side columns cover the
      // straight edges between the rounded end and the square end.
      fillRect(poseStack, left + cornerRadius, top, right - cornerRadius, bottom, color);
      if (roundTop) {
         fillRect(poseStack, left, top + cornerRadius, left + cornerRadius, bottom, color);
         fillRect(poseStack, right - cornerRadius, top + cornerRadius, right, bottom, color);
         fillCorner(matrix, left + cornerRadius, top + cornerRadius, cornerRadius, 180.0D, 270.0D, cornerSegments, color, color, top, bottom);
         fillCorner(matrix, right - cornerRadius, top + cornerRadius, cornerRadius, 270.0D, 360.0D, cornerSegments, color, color, top, bottom);
      } else {
         fillRect(poseStack, left, top, left + cornerRadius, bottom - cornerRadius, color);
         fillRect(poseStack, right - cornerRadius, top, right, bottom - cornerRadius, color);
         fillCorner(matrix, right - cornerRadius, bottom - cornerRadius, cornerRadius, 0.0D, 90.0D, cornerSegments, color, color, top, bottom);
         fillCorner(matrix, left + cornerRadius, bottom - cornerRadius, cornerRadius, 90.0D, 180.0D, cornerSegments, color, color, top, bottom);
      }
   }

   /**
    * Outline drawn just outside a rounded rectangle. The inner bounds are the
    * rounded shape; the stroke grows outward by the given thickness.
    */
   public static void drawRoundedRectOutline(
      PoseStack poseStack, float left, float top, float right, float bottom, float radius, float thickness, int color
   ) {
      if (right < left) {
         float previousLeft = left;
         left = right;
         right = previousLeft;
      }
      if (bottom < top) {
         float previousTop = top;
         top = bottom;
         bottom = previousTop;
      }
      if (right - left <= 0.0F || bottom - top <= 0.0F || thickness <= 0.0F) {
         return;
      }
      float innerRadius = Mth.clamp(radius, 0.0F, Math.min(right - left, bottom - top) / 2.0F);
      if (innerRadius <= 0.0F) {
         fillRect(poseStack, left - thickness, top - thickness, right + thickness, top, color);
         fillRect(poseStack, left - thickness, bottom, right + thickness, bottom + thickness, color);
         fillRect(poseStack, left - thickness, top, left, bottom, color);
         fillRect(poseStack, right, top, right + thickness, bottom, color);
         return;
      }
      float outerRadius = innerRadius + thickness;
      fillRect(poseStack, left - thickness + outerRadius, top - thickness, right + thickness - outerRadius, top, color);
      fillRect(poseStack, left - thickness + outerRadius, bottom, right + thickness - outerRadius, bottom + thickness, color);
      fillRect(poseStack, left - thickness, top - thickness + outerRadius, left, bottom + thickness - outerRadius, color);
      fillRect(poseStack, right, top - thickness + outerRadius, right + thickness, bottom + thickness - outerRadius, color);
      int cornerSegments = Math.max(4, circleSegments(innerRadius) / 2);
      Matrix4f matrix = poseStack.last().pose();
      drawRoundedCornerOutline(matrix, left + innerRadius, top + innerRadius, innerRadius, thickness, 180.0D, 270.0D, cornerSegments, color);
      drawRoundedCornerOutline(matrix, right - innerRadius, top + innerRadius, innerRadius, thickness, 270.0D, 360.0D, cornerSegments, color);
      drawRoundedCornerOutline(matrix, right - innerRadius, bottom - innerRadius, innerRadius, thickness, 0.0D, 90.0D, cornerSegments, color);
      drawRoundedCornerOutline(matrix, left + innerRadius, bottom - innerRadius, innerRadius, thickness, 90.0D, 180.0D, cornerSegments, color);
   }

   private static void drawRoundedCornerOutline(
      Matrix4f matrix, float centerX, float centerY, float innerRadius, float thickness, double startDegrees, double endDegrees, int segments, int color
   ) {
      double start = Math.toRadians(startDegrees);
      double angleStep = (Math.toRadians(endDegrees) - start) / segments;
      float outerRadius = innerRadius + thickness;
      float previousOuterX = centerX + outerRadius * (float)Math.cos(start);
      float previousOuterY = centerY + outerRadius * (float)Math.sin(start);
      float previousInnerX = centerX + innerRadius * (float)Math.cos(start);
      float previousInnerY = centerY + innerRadius * (float)Math.sin(start);
      for (int segment = 1; segment <= segments; segment++) {
         double angle = start + angleStep * segment;
         float cosine = (float)Math.cos(angle);
         float sine = (float)Math.sin(angle);
         float outerX = centerX + outerRadius * cosine;
         float outerY = centerY + outerRadius * sine;
         float innerX = centerX + innerRadius * cosine;
         float innerY = centerY + innerRadius * sine;
         // GUI pipelines cull back faces. Keep the same winding as fillRect
         // (front face) so the corner stroke is not dropped.
         quadBuffer.addVertex(matrix, previousInnerX, previousInnerY, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, innerX, innerY, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, outerX, outerY, 0.0F).setColor(color);
         quadBuffer.addVertex(matrix, previousOuterX, previousOuterY, 0.0F).setColor(color);
         previousOuterX = outerX;
         previousOuterY = outerY;
         previousInnerX = innerX;
         previousInnerY = innerY;
      }
   }

   private static void fillCorner(
      Matrix4f matrix, float centerX, float centerY, float radius, double startDegrees, double endDegrees, int segments,
      int topColor, int bottomColor, float top, float bottom
   ) {
      double start = Math.toRadians(startDegrees);
      double angleStep = (Math.toRadians(endDegrees) - start) / segments;
      float previousX = centerX + radius * (float)Math.cos(start);
      float previousY = centerY + radius * (float)Math.sin(start);
      int centerColor = colorAt(topColor, bottomColor, top, bottom, centerY);
      for (int segment = 1; segment <= segments; segment++) {
         double angle = start + angleStep * segment;
         float x = centerX + radius * (float)Math.cos(angle);
         float y = centerY + radius * (float)Math.sin(angle);
         int currentColor = colorAt(topColor, bottomColor, top, bottom, y);
         int previousColor = colorAt(topColor, bottomColor, top, bottom, previousY);
         // GUI pipelines cull back faces. Keep the same winding as fillRect
         // (front face) so the corner fan is not dropped and the rounded
         // corner does not turn into a square cutout.
         quadBuffer.addVertex(matrix, centerX, centerY, 0.0F).setColor(centerColor);
         quadBuffer.addVertex(matrix, x, y, 0.0F).setColor(currentColor);
         quadBuffer.addVertex(matrix, previousX, previousY, 0.0F).setColor(previousColor);
         quadBuffer.addVertex(matrix, previousX, previousY, 0.0F).setColor(previousColor);
         previousX = x;
         previousY = y;
      }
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
