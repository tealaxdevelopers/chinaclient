package dev.tealaxdev.china.client.modules.hud;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.gui.ScissorStack;
import dev.tealaxdev.china.client.render.ResizableHudWidgetRenderer;
import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.modules.exploit.DetectedChunk;
import dev.tealaxdev.china.client.modules.exploit.ChunkKind;
import dev.tealaxdev.china.client.modules.exploit.NewChunksModule;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.awt.Color;
import java.util.Iterator;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
//#if MC_26_2
//#else
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
//#endif
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

public class MapModule extends HudWidgetModule {
//#if MC_1_21_11
   private static final NewChunksModule newChunks;
//#else
   private static NewChunksModule newChunks;
   private static NewChunksModule getNewChunks() {
      if (newChunks == null) newChunks = ClientContext.getModule(NewChunksModule.class);
      return newChunks;
   }
//#endif
   private static final Identifier NAVIGATION_TEXTURE;
   private final Setting<PointerMode> pointerModeSetting;
   private final Setting<Float> widthSetting;
   private final Setting<Float> heightSetting;
   private final Setting<Color> pointerColorSetting;
   private final Setting<Color> backgroundSetting;
   private final Setting<Color> outlineSetting;

   static {
//#if MC_1_21_11
      newChunks = ClientContext.getModule(NewChunksModule.class);

//#else
//#endif
      String texturePath = "textures/nav.png";
      String textureNamespace = "cnclient";
      NAVIGATION_TEXTURE = Identifier.fromNamespaceAndPath(textureNamespace, texturePath);
   }

   @Override
   public float[] calculateDimensions() {

      float[] dimensions = new float[2];
      Setting<Float> widthOption = this.widthSetting;
      Float width = widthOption.getValue();
      dimensions[0] = width;
      Setting<Float> heightOption = this.heightSetting;
      Float height = heightOption.getValue();
      dimensions[1] = height;
      return dimensions;
   }

   private boolean isChunkWithinRange(ChunkPos chunk) {
      Setting<Float> widthOption = this.widthSetting;
      Float width = widthOption.getValue();
      double radiusOperand = width.floatValue();
      Setting<Float> heightOption = this.heightSetting;
      Float height = heightOption.getValue();
      double mapHeight = height.floatValue();
      double mapWidth = radiusOperand;
      radiusOperand = Math.hypot(mapWidth, mapHeight);

      double radius = radiusOperand / 16.0D;
      int chunkRadius = (int)Math.ceil(radius);
      // renderChunk() places chunks relative to the camera; filtering around
      // the player instead dropped every marker in freecam.
      Camera camera = ClientAccess.mc().gameRenderer.getMainCamera();
      if (camera == null) {
         return false;
      }
      // ChunkPos.containing(BlockPos) only exists on 26.x; the int constructor is
      // available on every target, so derive the chunk coordinates directly.
      BlockPos cameraBlock = BlockPos.containing(camera.position());
      ChunkPos referenceChunk = new ChunkPos(cameraBlock.getX() >> 4, cameraBlock.getZ() >> 4);
      return chunk.distanceSquared(referenceChunk) <= chunkRadius * chunkRadius;
   }

   @Override
   public void renderContent(PoseStack poses) {
      float[] widgetSize = this.renderer
         .getDimensions();
      if (widgetSize != null && widgetSize.length >= 2 && widgetSize[0] > 0.0F && widgetSize[1] > 0.0F) {
         Setting<Float> backgroundWidthOption = this.widthSetting;
         float rectangleWidth = backgroundWidthOption.getValue();
         Setting<Float> backgroundHeightOption = this.heightSetting;
         float rectangleHeight = backgroundHeightOption.getValue();
         if (rectangleWidth <= 0.0F || rectangleHeight <= 0.0F) {
            return;
         }
         int[] renderColorValues = RenderUtils.getRenderColor();

         int previousRenderState = renderColorValues[3];

         RenderUtils.setColorAlpha(255);
         GuiDrawUtils.flush();
         RenderUtils.setColorAlpha(previousRenderState);
         RenderUtils backgroundRenderer = RenderUtils.INSTANCE;
         Setting<Color> backgroundColorOption = this.backgroundSetting;
//#if MC_1_21_11
         backgroundRenderer.fillRect(
//#else
         GuiDrawUtils.fillRect(
//#endif
            poses, 0.0F, 0.0F, rectangleWidth, rectangleHeight, backgroundColorOption.getValue()
         );
         RenderUtils outlineRenderer = RenderUtils.INSTANCE;

         float outlineX = -1.0F;

         float outlineY = -1.0F;
         Setting<Float> outlineWidthOption = this.widthSetting;
         Float outlineWidth = outlineWidthOption.getValue();
         rectangleWidth = outlineWidth;
         Setting<Float> outlineHeightOption = this.heightSetting;
         Float outlineHeight = outlineHeightOption.getValue();
         rectangleHeight = outlineHeight;
         Setting<Color> outlineColorOption = this.outlineSetting;
//#if MC_1_21_11
         outlineRenderer.drawRectOutline(
//#else
         GuiDrawUtils.drawRectOutline(
//#endif
            poses, outlineX, outlineY, rectangleWidth, rectangleHeight, outlineColorOption.getValue()
         );
         Setting<Float> centerWidthOption = this.widthSetting;
         Float centerWidth = centerWidthOption.getValue();
         float mapWidth = centerWidth;

         float centerX = mapWidth / 2.0F;
         Setting<Float> centerHeightOption = this.heightSetting;
         Float centerHeight = centerHeightOption.getValue();
         float mapHeight = centerHeight;

         float centerY = mapHeight / 2.0F;
         poses.pushPose();
//#if MC_1_21_11
         try {
            float mapDepth = 0.0F;
            poses.translate(centerX, centerY, mapDepth);
            NewChunksModule dungeonSource = newChunks;
            if (dungeonSource == null) {
               return;
            }
//#else
         try {
            float mapDepth = 0.0F;
            poses.translate(centerX, centerY, mapDepth);
            NewChunksModule dungeonSource = getNewChunks();
            if (dungeonSource == null) {
               return;
            }
//#endif

//#if MC_1_21_11
         Iterator chunks = dungeonSource.getDetectedDungeons().iterator();
//#else
            Iterator chunks = dungeonSource.getDetectedDungeons().iterator();
//#endif

//#if MC_1_21_11
         while (chunks.hasNext()) {
            BlockPos dungeonPosition = (BlockPos)chunks.next();
            ChunkPos dungeonChunk = new ChunkPos(dungeonPosition);
            if (this.isChunkWithinRange(dungeonChunk)) {
               Setting<Color> dungeonColorOption = newChunks.dungeonFillSetting;
               Color dungeonFill = dungeonColorOption.getValue();
//#else
            while (chunks.hasNext()) {
               BlockPos dungeonPosition = (BlockPos)chunks.next();
               ChunkPos dungeonChunk = ChunkPos.containing(dungeonPosition);
               if (this.isChunkWithinRange(dungeonChunk)) {
                  Setting<Color> dungeonColorOption = dungeonSource.dungeonFillSetting;
                  Color dungeonFill = dungeonColorOption.getValue();
//#endif

//#if MC_1_21_11
               Color dungeonColor = ColorUtils.withAlpha(
                  dungeonFill, 0.4F
               );
               this.renderChunk(poses, dungeonChunk, dungeonColor);
//#else
                  Color dungeonColor = ColorUtils.withAlpha(
                     dungeonFill, 0.4F
                  );
                  this.renderChunk(poses, dungeonChunk, dungeonColor);
               }
//#endif
            }
//#if MC_1_21_11
         }
//#else
//#endif

//#if MC_1_21_11
         NewChunksModule visibleChunkSource = newChunks;
//#else
            NewChunksModule visibleChunkSource = dungeonSource;
//#endif

//#if MC_1_21_11
         chunks = visibleChunkSource.getVisibleChunks().iterator();
//#else
            chunks = visibleChunkSource.getVisibleChunks().iterator();
//#endif

//#if MC_1_21_11
         while (chunks.hasNext()) {
            DetectedChunk visibleChunk = (DetectedChunk)chunks.next();
//#else
            while (chunks.hasNext()) {
               DetectedChunk visibleChunk = (DetectedChunk)chunks.next();
//#endif

//#if MC_1_21_11
            ChunkPos chunkPosition = visibleChunk.chunkPosition();
            if (this.isChunkWithinRange(chunkPosition)) {
//#else
               ChunkPos chunkPosition = visibleChunk.chunkPosition();
               if (this.isChunkWithinRange(chunkPosition)) {
//#endif

//#if MC_1_21_11
               ChunkKind visibleKind = visibleChunk.kind();
               NewChunksModule moduleForKindColors = newChunks;
               if (visibleKind.getColors(moduleForKindColors) != null) {
//#else
                  ChunkKind visibleKind = visibleChunk.kind();
                  NewChunksModule moduleForKindColors = dungeonSource;
                  if (visibleKind.getColors(moduleForKindColors) != null) {
//#endif

//#if MC_1_21_11
                  ChunkKind visibleColoredKind = visibleChunk.kind();
                  NewChunksModule moduleForFillColor = newChunks;
                  Color chunkColor = visibleColoredKind.getColors(moduleForFillColor)[0];
//#else
                     ChunkKind visibleColoredKind = visibleChunk.kind();
                     NewChunksModule moduleForFillColor = dungeonSource;
                     Color chunkColor = visibleColoredKind.getColors(moduleForFillColor)[0];
//#endif

//#if MC_1_21_11
                  chunkColor = ColorUtils.withAlpha(
                     chunkColor, 0.25F
                  );
//#else
                     chunkColor = ColorUtils.withAlpha(
                        chunkColor, 0.25F
                     );
//#endif

//#if MC_1_21_11
                  ChunkPos drawnChunkPosition = visibleChunk.chunkPosition();
                  Color drawnChunkColor = chunkColor;
                  this.renderChunk(poses, drawnChunkPosition, drawnChunkColor);
//#else
                     ChunkPos drawnChunkPosition = visibleChunk.chunkPosition();
                     Color drawnChunkColor = chunkColor;
                     this.renderChunk(poses, drawnChunkPosition, drawnChunkColor);
                  }
//#endif
               }
            }
//#if MC_1_21_11
         }
         } finally {
            poses.popPose();
         }
//#else
         } finally {
            poses.popPose();
         }
//#endif
         ScissorStack.push(
            (int)this.renderer
               .getX(),
            (int)this.renderer
               .getY(),
            (int)widgetSize[0],
            (int)widgetSize[1]
         );
         try {
            GuiDrawUtils.flush();
         } finally {
            ScissorStack.pop();
         }
         this.renderPointer(poses, centerX, centerY);
      }
   }

   private void renderChunk(
      PoseStack poses, ChunkPos chunk, Color color
   ) {
      GameRenderer gameRenderer = ClientAccess.mc().gameRenderer;
      Camera camera = gameRenderer.getMainCamera();
      Vec3 cameraPosition = camera.position();
      double cameraCoordinate = cameraPosition.x;
      float cameraOffsetX = (float)(cameraCoordinate - chunk.getMinBlockX());

      float scaledOffsetX = cameraOffsetX / 2.0F;

      float offsetX = scaledOffsetX - 8.0F;
      cameraCoordinate = cameraPosition.z;
      float cameraOffsetZ = (float)(cameraCoordinate - chunk.getMinBlockZ());

      float scaledOffsetZ = cameraOffsetZ / 2.0F;

      float offsetZ = scaledOffsetZ - 8.0F;
      poses.pushPose();
//#if MC_1_21_11
      try {
         float markerDepth = 0.0F;
         poses.translate(offsetX, offsetZ, markerDepth);
//#else
      try {
         float markerDepth = 0.0F;
         poses.translate(offsetX, offsetZ, markerDepth);
//#endif

//#if MC_1_21_11
      float markerWidth = 8.0F;
//#else
         float markerWidth = 8.0F;
//#endif

//#if MC_1_21_11
         GuiDrawUtils.fillRect(
            poses, 0.0F, 0.0F, markerWidth, 8.0F, color
         );
      } finally {
         poses.popPose();
      }
//#else
         GuiDrawUtils.fillRect(
            poses, 0.0F, 0.0F, markerWidth, 8.0F, color
         );
      } finally {
         poses.popPose();
      }
//#endif
   }

   private void renderPointer(PoseStack poses, float centerX, float centerY) {
      poses.pushPose();
//#if MC_1_21_11
      try {
         float pointerDepth = 0.0F;
         poses.translate(centerX, centerY, pointerDepth);
         Setting<PointerMode> dotModeOption = this.pointerModeSetting;
         if (dotModeOption.getValue() == MapModule.PointerMode.DOT) {
            RenderUtils dotRenderer = RenderUtils.INSTANCE;
//#else
      try {
         float pointerDepth = 0.0F;
         poses.translate(centerX, centerY, pointerDepth);
         Setting<PointerMode> dotModeOption = this.pointerModeSetting;
         if (dotModeOption.getValue() == MapModule.PointerMode.DOT) {
            RenderUtils dotRenderer = RenderUtils.INSTANCE;
//#endif

//#if MC_1_21_11
         float dotX = -1.0F;
//#else
            float dotX = -1.0F;
//#endif

//#if MC_1_21_11
         float dotY = -1.0F;
//#else
            float dotY = -1.0F;
//#endif

//#if MC_1_21_11
         float dotWidth = 1.0F;
//#else
            float dotWidth = 1.0F;
//#endif

//#if MC_1_21_11
         float dotHeight = 1.0F;
         Setting<Color> dotColorOption = this.pointerColorSetting;
         dotRenderer.fillRect(
            poses, dotX, dotY, dotWidth, dotHeight, dotColorOption.getValue()
         );
      } else {
         Setting<PointerMode> arrowModeOption = this.pointerModeSetting;
         if (arrowModeOption.getValue() == MapModule.PointerMode.ARROW) {
//#else
            float dotHeight = 1.0F;
            Setting<Color> dotColorOption = this.pointerColorSetting;
            GuiDrawUtils.fillRect(
               poses, dotX, dotY, dotWidth, dotHeight, dotColorOption.getValue()
            );
         } else {
            Setting<PointerMode> arrowModeOption = this.pointerModeSetting;
            if (arrowModeOption.getValue() == MapModule.PointerMode.ARROW) {
//#endif

//#if MC_1_21_11
            float arrowScaleX = 0.05F;
//#else
               float arrowScaleX = 0.05F;
//#endif

//#if MC_1_21_11
            float arrowScaleY = 0.05F;
//#else
               float arrowScaleY = 0.05F;
//#endif

//#if MC_1_21_11
            float arrowScaleZ = 1.0F;
            poses.scale(arrowScaleX, arrowScaleY, arrowScaleZ);
            Axis rotationAxis = Axis.ZP;
//#else
               float arrowScaleZ = 1.0F;
               poses.scale(arrowScaleX, arrowScaleY, arrowScaleZ);
               Axis rotationAxis = Axis.ZP;
//#endif

//#if MC_1_21_11
            float rotationOffset = 45.0F;
            GameRenderer gameRenderer = ClientAccess.mc().gameRenderer;
            Camera camera = gameRenderer.getMainCamera();
            float rotationDegrees = rotationOffset + camera.yRot();
            Quaternionf arrowRotation = rotationAxis.rotationDegrees(rotationDegrees);
            poses.mulPose((Quaternionfc)arrowRotation);
            int[] renderStateValues = RenderUtils.getRenderColor();
//#else
               float rotationOffset = 45.0F;
               GameRenderer gameRenderer = ClientAccess.mc().gameRenderer;
               Camera camera = gameRenderer.getMainCamera();
               float rotationDegrees = rotationOffset + camera.yRot();
               Quaternionf arrowRotation = rotationAxis.rotationDegrees(rotationDegrees);
               poses.mulPose((Quaternionfc)arrowRotation);
               int[] renderStateValues = RenderUtils.getRenderColor();
//#endif

//#if MC_1_21_11
            float renderAlpha = renderStateValues[3];
            Setting<Color> arrowColorOption = this.pointerColorSetting;
            int pointerArgb = ColorUtils.toArgb(
               arrowColorOption.getValue(), renderAlpha
            );
            Identifier texture = NAVIGATION_TEXTURE;
//#else
               float renderAlpha = renderStateValues[3];
               Setting<Color> arrowColorOption = this.pointerColorSetting;
               int pointerArgb = ColorUtils.toArgb(
                  arrowColorOption.getValue(), renderAlpha
               );
               Identifier texture = NAVIGATION_TEXTURE;
//#endif

//#if MC_1_21_11
            GuiDrawUtils.drawTexture(
               poses,
               texture,
               -128,
               -128,
               0.0F,
               0.0F,
               256,
               256,
               256,
               256,
               pointerArgb
            );
            RenderBuffers renderBuffers = ClientAccess.mc().renderBuffers();
            BufferSource bufferSource = renderBuffers.bufferSource();
            bufferSource.endBatch();
//#else
               GuiDrawUtils.drawTexture(
                  poses,
                  texture,
                  -128,
                  -128,
                  0.0F,
                  0.0F,
                  256,
                  256,
                  256,
                  256,
                  pointerArgb
               );
               RenderUtils.INSTANCE.flushEntities();
            }
//#endif
         }
//#if MC_1_21_11
         }
      } finally {
         poses.popPose();
      }
//#else
      } finally {
         poses.popPose();
      }
//#endif
   }

   public MapModule() {
      super("Map", new String[]{"minimap"});

      this.pointerModeSetting = this.add(new EnumSetting<>("Pointer", MapModule.PointerMode.ARROW));

      this.widthSetting = this.add(new NumberSetting<>(
         "Width",
         76.0F,
         50.0F,
         500.0F
      ));
      this.heightSetting = this.add(new NumberSetting<>(
         "Height",
         76.0F,
         50.0F,
         250.0F
      ));
      this.pointerColorSetting = this.add(new ColorSetting("Pointer", Color.white));
      this.backgroundSetting = this.add(new ColorSetting(
         "Background",
         new Color(
            10,
            10,
            10,
            50
         )
      ));
      this.outlineSetting = this.add(new ColorSetting(
         "Outline",
         new Color(
            10,
            10,
            10,
            100
         )
      ));
      this.pointerColorSetting.setConfigName("PointerColor");
      this.pointerColorSetting.forceOpaqueColor();
      ChatFormatting descriptionColor = ChatFormatting.YELLOW;
      String descriptionPrefix = String.valueOf(descriptionColor);
      String descriptionText = descriptionPrefix + "Primarily used for NewChunks";

      this.setDescription(descriptionText);
      ResizableHudWidgetRenderer widget = new ResizableHudWidgetRenderer(this);
      widget.enableResizing(this);
      this.setRenderer(widget);
   }

   private enum PointerMode implements NamedEntry {
      NONE("None"),
      ARROW("Arrow"),
      DOT("Dot");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      PointerMode(String displayName) {
         this.displayName = displayName;
      }
   }
}

