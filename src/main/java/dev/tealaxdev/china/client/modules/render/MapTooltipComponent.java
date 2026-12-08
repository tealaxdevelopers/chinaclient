package dev.tealaxdev.china.client.modules.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.tealaxdev.china.client.ClientAccess;
import net.minecraft.client.gui.Font;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.joml.Matrix3x2fStack;

public record MapTooltipComponent(int mapId, MapItemSavedData mapData)
   implements ClientAccess, ClientTooltipComponent {
   private static final int MAP_SIZE = 96;
   private static final int MAP_TEXTURE_SIZE = 128;
   private static final int BACKGROUND_TEXTURE_SIZE = 64;
   private static final int BORDER = 7;
   private static final int TOOLTIP_SIZE = MAP_SIZE + BORDER * 2;
   private static final Identifier BACKGROUND_TEXTURE =
      Identifier.parse("textures/map/map_background.png");
   private static final MapRenderState MAP_RENDER_STATE = new MapRenderState();

   @Override
   public int getHeight(Font font) {
      return TOOLTIP_SIZE;
   }

   @Override
   public int getWidth(Font font) {
      return TOOLTIP_SIZE;
   }

   @Override
//#if MC_1_21_11
   public void renderImage(Font font, int x, int y, int tooltipWidth, int tooltipHeight, GuiGraphics graphics) {
//#else
   public void extractImage(Font font, int x, int y, int tooltipWidth, int tooltipHeight, GuiGraphicsExtractor graphics) {
//#endif
      Matrix3x2fStack poses = graphics.pose();
      poses.pushMatrix();
      try {
         poses.translate(x, y);
         graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND_TEXTURE, 0, 0, 0.0F, 0.0F,
            TOOLTIP_SIZE, TOOLTIP_SIZE, BACKGROUND_TEXTURE_SIZE, BACKGROUND_TEXTURE_SIZE, 0xFFFFFFFF);
         poses.translate(BORDER, BORDER);
         poses.scale((float)MAP_SIZE / MAP_TEXTURE_SIZE, (float)MAP_SIZE / MAP_TEXTURE_SIZE);
         MapRenderer renderer = ClientAccess.mc().getMapRenderer();
         renderer.extractRenderState(new MapId(this.mapId), this.mapData, MAP_RENDER_STATE);
//#if MC_1_21_5
         renderer.render(MAP_RENDER_STATE, poses, graphics.bufferSource, false, 15728880);
//#else
//#if MC_1_21_11
         graphics.submitMapRenderState(MAP_RENDER_STATE);
//#else
         graphics.map(MAP_RENDER_STATE);
//#endif
//#endif
         (ClientAccess.mc().renderBuffers().bufferSource()).endBatch();
      } finally {
         poses.popMatrix();
      }
   }
}

