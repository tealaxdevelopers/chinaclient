//#if MC_1_21_8
package dev.tealaxdev.china.client.gui.components;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import dev.tealaxdev.china.client.utils.inventory.NoOpVertexConsumer;

// 1.21.8 has no SubmitNodeStorage/SubmitNodeCollection render path. Keep the
// public surface used by ShaderRegistry/ESPModule as an inert MultiBufferSource
// so callers compile and the shader passes simply draw nothing.
public class ColorSubmitNodeStorage implements MultiBufferSource {
   private int colorArgb;

   @Override
   public VertexConsumer getBuffer(RenderType renderType) {
      return NoOpVertexConsumer.INSTANCE;
   }

   public void setColorArgb(int argb) {
      this.colorArgb = argb;
   }

   public void endFrame() {
   }
}
//#else
package dev.tealaxdev.china.client.gui.components;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
//#if MC_1_21_11
import net.minecraft.client.renderer.block.model.BlockStateModel;
//#else
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
//#endif
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState.LeashState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.rendertype.RenderType;
//#if MC_1_21_11
import net.minecraft.client.renderer.state.CameraRenderState;
//#else
import net.minecraft.client.renderer.state.level.CameraRenderState;
//#endif
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public class ColorSubmitNodeStorage extends SubmitNodeStorage {
   private int colorArgb;
   private int[] itemTintColors;

   @Override
   public SubmitNodeCollection order(int order) {
      return this.getSubmitsPerOrder().computeIfAbsent(order, ignoredOrder -> new ColorSubmitNodeStorage.ColoredSubmitNodeCollection(this));
   }

   public void setColorArgb(int argb) {
      this.colorArgb = argb;
   }

   private class ColoredSubmitNodeCollection extends SubmitNodeCollection {
      public ColoredSubmitNodeCollection(SubmitNodeStorage storage) {
         //#if MC_26_2
         super();
         //#else
         super(storage);
         //#endif
      }

      @Override
      public void submitShadow(PoseStack poseStack, float shadowRadius, List shadowPieces) {
      }

//#if MC_26_2
      @Override
      public void submitNameTag(PoseStack poseStack, Vec3 nameTagPosition, int y, Component nameTag, boolean notSneaking, int packedLight, CameraRenderState cameraState) {
      }
//#else
      @Override
      public void submitNameTag(PoseStack poseStack, Vec3 nameTagPosition, int y, Component nameTag, boolean notSneaking, int packedLight, double distanceToCameraSq, CameraRenderState cameraState) {
      }
//#endif

      @Override
      public void submitText(PoseStack poseStack, float x, float y, FormattedCharSequence text, boolean dropShadow, DisplayMode displayMode, int packedLight, int color, int backgroundColor, int outlineColor) {
      }

      @Override
      public void submitFlame(PoseStack poseStack, EntityRenderState renderState, Quaternionf rotation) {
      }

      @Override
      public void submitLeash(PoseStack poseStack, LeashState leashState) {
      }

      @Override
//#if MC_26_2
      public <S> void submitModel(
         Model<? super S> model, S state, PoseStack poseStack, RenderType renderType, int packedLight, int packedOverlay, int tintColor, TextureAtlasSprite sprite, int outlineColor, CrumblingOverlay crumblingOverlay
      ) {
//#else
      public void submitModel(
         Model model, Object state, PoseStack poseStack, RenderType renderType, int packedLight, int packedOverlay, int tintColor, TextureAtlasSprite sprite, int outlineColor, CrumblingOverlay crumblingOverlay
      ) {
//#endif
         super.submitModel(
            model,
            state,
            poseStack,
            renderType,
            packedLight,
            packedOverlay,
            ColorSubmitNodeStorage.this.colorArgb,
            sprite,
            0,
            crumblingOverlay
         );
      }

      @Override
//#if MC_26_2
      public void submitModelPart(
         ModelPart part,
         PoseStack poseStack,
         RenderType renderType,
         int packedLight,
         int packedOverlay,
         TextureAtlasSprite sprite,
         int tintColor,
         CrumblingOverlay crumblingOverlay,
         int outlineColor
      ) {
         super.submitModelPart(
            part,
            poseStack,
            renderType,
            packedLight,
            packedOverlay,
            sprite,
            ColorSubmitNodeStorage.this.colorArgb,
            crumblingOverlay,
            outlineColor
         );
      }
//#else
      public void submitModelPart(
         ModelPart part,
         PoseStack poseStack,
         RenderType renderType,
         int packedLight,
         int packedOverlay,
         TextureAtlasSprite sprite,
         boolean sheeted,
         boolean hasFoil,
         int tintColor,
         CrumblingOverlay crumblingOverlay,
         int outlineColor
      ) {
         super.submitModelPart(
            part,
            poseStack,
            renderType,
            packedLight,
            packedOverlay,
            sprite,
            sheeted,
            hasFoil,
            ColorSubmitNodeStorage.this.colorArgb,
            crumblingOverlay,
            outlineColor
         );
      }
//#endif

      @Override
//#if MC_1_21_11
      public void submitBlock(PoseStack poseStack, BlockState blockState, int packedLight, int packedOverlay, int outlineColor) {
      }

      @Override
//#else
//#endif
//#if MC_26_2
      public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState movingBlockState, int outlineColor) {
      }
//#else
      public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState movingBlockState) {
      }
//#endif

      @Override
//#if MC_1_21_11
      public void submitBlockModel(PoseStack poseStack, RenderType renderType, BlockStateModel model, float red, float green, float blue, int packedLight, int packedOverlay, int outlineColor) {
         red = ARGB.red(ColorSubmitNodeStorage.this.colorArgb) / 255.0F;
         green = ARGB.green(ColorSubmitNodeStorage.this.colorArgb) / 255.0F;
         blue = ARGB.blue(ColorSubmitNodeStorage.this.colorArgb) / 255.0F;
         super.submitBlockModel(poseStack, renderType, model, red, green, blue, packedLight, packedOverlay, outlineColor);
//#else
      public void submitBlockModel(PoseStack poseStack, RenderType renderType, List<BlockStateModelPart> modelParts, int[] tintColors, int packedLight, int packedOverlay, int outlineColor) {
         int colorArgb = ColorSubmitNodeStorage.this.colorArgb;
         int[] coloredTints = new int[]{colorArgb, colorArgb, colorArgb, colorArgb};
         super.submitBlockModel(poseStack, renderType, modelParts, coloredTints, packedLight, packedOverlay, outlineColor);
//#endif
      }

      @Override
//#if MC_1_21_11
      public void submitItem(PoseStack poseStack, ItemDisplayContext displayContext, int packedLight, int packedOverlay, int outlineColor, int[] tintColors, List quads, RenderType renderType, FoilType foilType) {
//#else
      public void submitItem(PoseStack poseStack, ItemDisplayContext displayContext, int packedLight, int packedOverlay, int outlineColor, int[] tintColors, List<BakedQuad> quads, FoilType foilType) {
//#endif
         if (ColorSubmitNodeStorage.this.itemTintColors == null
            || ColorSubmitNodeStorage.this.itemTintColors[0]
               != ColorSubmitNodeStorage.this.colorArgb) {
            ColorSubmitNodeStorage.this.itemTintColors = new int[]{
               ColorSubmitNodeStorage.this.colorArgb, ColorSubmitNodeStorage.this.colorArgb,
               ColorSubmitNodeStorage.this.colorArgb, ColorSubmitNodeStorage.this.colorArgb
            };
         }

         super.submitItem(
            poseStack,
            displayContext,
            packedLight,
            packedOverlay,
            outlineColor,
            ColorSubmitNodeStorage.this.itemTintColors,
            quads,
//#if MC_1_21_11
            renderType,
//#else
//#endif
            foilType
         );
      }

      @Override
      public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, CustomGeometryRenderer renderer) {
      }

//#if MC_26_2
      @Override
      public void submitQuadParticleGroup(net.minecraft.client.renderer.state.level.QuadParticleRenderState state) {
      }
//#else
      @Override
      public void submitParticleGroup(ParticleGroupRenderer renderer) {
      }
//#endif

   }
}
//#endif
