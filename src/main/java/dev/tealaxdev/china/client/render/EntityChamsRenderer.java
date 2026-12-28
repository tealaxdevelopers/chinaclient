//#if MC_1_21_8
package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.utils.entity.SidePlayer;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.ModelFeatureRendererRenderModelEvent;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.awt.Color;
import net.minecraft.client.Camera;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.FrogModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.WitchModel;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class EntityChamsRenderer implements ClientAccess {
   public static final MeshBuffer fillMesh = MeshBuffer.create()
      .setFormat(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
   public static final MeshBuffer outlineMesh = MeshBuffer.create()
      .setFormat(Mode.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH);
   static Color fillColor;
   static Color outlineColor;
   private static float lineWidth;
   static EntityRenderRelation relation;
   private static boolean renderingEntity;

   public static boolean isRenderingEntity() {
      return renderingEntity;
   }

   private EntityChamsRenderer() {
      throw new AssertionError();
   }

   static {
      ClientAccess.eventBus.subscribeStatic(
         EntityChamsRenderer.class
      );
   }

   public static void setLineWidth(double width) {
      lineWidth = (float)width;
   }

   static float getLineWidth() {
      if (lineWidth <= 0.0F) {
         lineWidth = 1.0F;
      }
      return lineWidth;
   }

   private static void setModelPartSkipDraw(
      ModelPart part, String partName, boolean skipDraw
   ) {
      if (!part.children.isEmpty()) {
         part.children.forEach((childName, child) -> {
            if (childName.equals(partName)) {
               child.skipDraw = skipDraw;
            }

            setModelPartSkipDraw(child, partName, skipDraw);
         });
      }
   }

   @EventHandler
   private static void onModelFeatureRendererRenderModelEvent(
      ModelFeatureRendererRenderModelEvent event
   ) {
      if (isRenderingEntity()) {
         boolean skipDraw = event.getStage() == EventStage.Pre;
         EntityModel model = event.getModel();
         if (model instanceof VillagerModel) {
            setModelPartSkipDraw(model, "hat_rim", skipDraw);
         }

         if (model instanceof WitchModel) {
            setModelPartSkipDraw(model, "hat", skipDraw);
            setModelPartSkipDraw(model, "hat2", skipDraw);
            setModelPartSkipDraw(model, "hat3", skipDraw);
            setModelPartSkipDraw(model, "hat4", skipDraw);
            setModelPartSkipDraw(model, "hat_rim", skipDraw);
         }

         if (model instanceof FrogModel) {
            setModelPartSkipDraw(model, "left_foot", skipDraw);
            setModelPartSkipDraw(model, "right_foot", skipDraw);
            setModelPartSkipDraw(model, "left_hand", skipDraw);
            setModelPartSkipDraw(model, "right_hand", skipDraw);
         }
      }
   }

   private static void setModelPartSkipDraw(
      EntityModel model, String partName, boolean skipDraw
   ) {
      setModelPartSkipDraw(model.root(), partName, skipDraw);
   }

   public static void renderEntity(PoseStack poses, Entity entity) {
      // 1.21.8/1.21.5 still render entities immediately (no SubmitNodeStorage /
      // FeatureRenderDispatcher), so replay the dispatcher's transform and hand
      // the renderer a capture-only MultiBufferSource. Every vertex the model
      // and its layers emit lands in ChamsVertexConsumer, which fills the chams
      // meshes that flush() draws later in the world pass.
      if (entity == null) {
         return;
      }
      renderingEntity = true;
      try {
         Camera camera = ClientAccess.mc().gameRenderer.getMainCamera();
         if (camera == null) {
            return;
         }
         Vec3 cameraPosition = camera.getPosition();
         float partialTick = RenderUtils.getPartialTick();
         if (entity instanceof SidePlayer) {
            partialTick = 1.0F;
         }
         double x = Mth.lerp(partialTick, entity.xOld, entity.getX()) - cameraPosition.x;
         double y = Mth.lerp(partialTick, entity.yOld, entity.getY()) - cameraPosition.y;
         double z = Mth.lerp(partialTick, entity.zOld, entity.getZ()) - cameraPosition.z;
         EntityRenderer renderer = ClientAccess.mc().getEntityRenderDispatcher().getRenderer(entity);
         EntityRenderState renderState = renderer.createRenderState(entity, partialTick);
         prepareRenderState(renderState);
         Vec3 renderOffset = renderer.getRenderOffset(renderState);
         int packedLight = entity.level() == null
            ? 15728880
            : ClientAccess.mc().getEntityRenderDispatcher().getPackedLightCoords(entity, partialTick);
         poses.pushPose();
         try {
            poses.translate(
               (float)(x + renderOffset.x()),
               (float)(y + renderOffset.y()),
               (float)(z + renderOffset.z())
            );
            renderer.render(renderState, poses, ChamsBufferSource.INSTANCE, packedLight);
         } finally {
            poses.popPose();
         }
      } finally {
         // A renderer failure must not keep hiding model parts for every later
         // entity in the session.
         renderingEntity = false;
      }
   }

   public static void drawMeshes(RenderType fillType, RenderType outlineType) {
      fillMesh.draw(
         fillType
      );
      outlineMesh.draw(
         outlineType
      );
   }

   public static void setColors(Color outlineColor, Color fillColor) {
      EntityChamsRenderer.fillColor = fillColor;
      EntityChamsRenderer.outlineColor = outlineColor;
   }

   static boolean hasVisibleOutline() {
      return outlineColor != null && outlineColor.getAlpha() > 0;
   }

   static boolean hasVisibleFill() {
      return fillColor != null && fillColor.getAlpha() > 0;
   }

   @EventHandler(priority = -9999)
   public static void onWorldRender(WorldRenderEvent.Main event) {
      flush();
   }

   private static void prepareRenderState(EntityRenderState renderState) {
      renderState.displayFireAnimation = false;
      renderState.nameTag = null;
      renderState.leashStates = null;
      if (renderState instanceof HumanoidRenderState humanoidState) {
         humanoidState.headEquipment = ItemStack.EMPTY;
         humanoidState.chestEquipment = ItemStack.EMPTY;
         humanoidState.legsEquipment = ItemStack.EMPTY;
         humanoidState.feetEquipment = ItemStack.EMPTY;
      }

   }

   public static void setRelation(EntityRenderRelation relation) {
      EntityChamsRenderer.relation = relation;
   }

   public static void flush() {
      drawMeshes(
         ClientRenderTypes.worldFill(),
         ClientRenderTypes.worldLines()
      );
      // The immediate path reuses one capture consumer per render type; drop
      // them after the meshes are drawn so a frame that ended mid-quad cannot
      // shift the vertex alignment of the next frame.
      ChamsBufferSource.INSTANCE.clear();
   }

}
//#else
package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.utils.entity.SidePlayer;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.ModelFeatureRendererRenderModelEvent;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.awt.Color;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.frog.FrogModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.witch.WitchModel;
import net.minecraft.client.model.npc.VillagerModel;
import net.minecraft.client.renderer.SubmitNodeStorage;
//#if MC_26_2
import dev.tealaxdev.china.client.gui.components.ColorSubmitNodeStorage;
//#endif
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.rendertype.RenderType;
//#if MC_1_21_11
import net.minecraft.client.renderer.state.CameraRenderState;
//#else
import net.minecraft.client.renderer.state.level.CameraRenderState;
//#endif
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
//#if MC_1_21_11
//#else
import net.minecraft.world.item.Items;
//#endif
import net.minecraft.world.phys.Vec3;

public final class EntityChamsRenderer implements ClientAccess {
   public static final MeshBuffer fillMesh = MeshBuffer.create()
      .setFormat(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
   public static final MeshBuffer outlineMesh = MeshBuffer.create()
      .setFormat(Mode.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH);
//#if MC_26_2
   // 26.2 has no buffer-source capture point inside the model feature renderer,
   // so the chams tint is applied to the submitted model instead.
   private static final ColorSubmitNodeStorage submitNodes = new ColorSubmitNodeStorage();
//#else
   private static final SubmitNodeStorage submitNodes = new SubmitNodeStorage();
//#endif
//#if MC_26_2
   private static final FeatureRenderDispatcher featureDispatcher = new FeatureRenderDispatcher(
      ClientAccess.mc().gameRenderer.renderBuffers(),
      ClientAccess.mc().getModelManager(),
      ClientAccess.mc().getAtlasManager(),
      ClientAccess.mc().font,
      ClientAccess.mc().gameRenderer.gameRenderState()
   );
//#else
   private static final FeatureRenderDispatcher featureDispatcher = new FeatureRenderDispatcher(
      submitNodes,
//#if MC_1_21_11
      ClientAccess.mc().getBlockRenderer(),
//#else
      ClientAccess.mc().getModelManager(),
//#endif
      ChamsBufferSource.INSTANCE,
      ClientAccess.mc().getAtlasManager(),
      NoOpOutlineBufferSource.INSTANCE,
      DiscardingBufferSource.INSTANCE,
//#if MC_1_21_11
      ClientAccess.mc().font
//#else
      ClientAccess.mc().font,
      ClientAccess.mc().gameRenderer.getGameRenderState()
//#endif
   );
//#endif
   static Color fillColor;
   static Color outlineColor;
   private static float lineWidth;
   static EntityRenderRelation relation;
   private static boolean renderingEntity;

   public static boolean isRenderingEntity() {
      return renderingEntity;
   }

   private EntityChamsRenderer() {
      throw new AssertionError();
   }

   static {
      ClientAccess.eventBus.subscribeStatic(
         EntityChamsRenderer.class
      );
   }

   public static void setLineWidth(double width) {
      lineWidth = (float)width;
   }

   static float getLineWidth() {
      if (lineWidth <= 0.0F) {
         lineWidth = 1.0F;
      }
      return lineWidth;
   }

   private static void setModelPartSkipDraw(
      ModelPart part, String partName, boolean skipDraw
   ) {
      if (!part.children.isEmpty()) {
         part.children.forEach((childName, child) -> {
            if (childName.equals(partName)) {
               child.skipDraw = skipDraw;
            }

            setModelPartSkipDraw(child, partName, skipDraw);
         });
      }
   }

   @EventHandler
   private static void onModelFeatureRendererRenderModelEvent(
      ModelFeatureRendererRenderModelEvent event
   ) {
      if (isRenderingEntity()) {
         boolean skipDraw = event.getStage() == EventStage.Pre;
         EntityModel model = event.getModel();
         if (model instanceof VillagerModel) {
            setModelPartSkipDraw(model, "hat_rim", skipDraw);
         }

         if (model instanceof WitchModel) {
            setModelPartSkipDraw(model, "hat", skipDraw);
            setModelPartSkipDraw(model, "hat2", skipDraw);
            setModelPartSkipDraw(model, "hat3", skipDraw);
            setModelPartSkipDraw(model, "hat4", skipDraw);
            setModelPartSkipDraw(model, "hat_rim", skipDraw);
         }

         if (model instanceof FrogModel) {
            setModelPartSkipDraw(model, "left_foot", skipDraw);
            setModelPartSkipDraw(model, "right_foot", skipDraw);
            setModelPartSkipDraw(model, "left_hand", skipDraw);
            setModelPartSkipDraw(model, "right_hand", skipDraw);
         }
      }
   }

   private static void setModelPartSkipDraw(
      EntityModel model, String partName, boolean skipDraw
   ) {
      setModelPartSkipDraw(model.root(), partName, skipDraw);
   }

   public static void renderEntity(PoseStack poses, Entity entity) {
      // Same guard as the 1.21.8 branch: a module handing over a null entity
      // must not NPE halfway through the renderer.
      if (entity == null) {
         return;
      }
//#if MC_1_21_11
      CameraRenderState cameraState = ClientAccess.mc().gameRenderer.getLevelRenderState().cameraRenderState;
//#else
      CameraRenderState cameraState = ClientAccess.mc().gameRenderer.getGameRenderState().levelRenderState.cameraRenderState;
//#endif
      Vec3 cameraPosition = ClientAccess.mc().gameRenderer
         .getMainCamera()
         .position();
      float partialTick = RenderUtils.getPartialTick();
      if (entity instanceof SidePlayer) {
         partialTick = 1.0F;
      }

      double x = Mth.lerp(partialTick, entity.xOld, entity.getX()) - cameraPosition.x;
      double y = Mth.lerp(partialTick, entity.yOld, entity.getY()) - cameraPosition.y;
      double z = Mth.lerp(partialTick, entity.zOld, entity.getZ()) - cameraPosition.z;
      EntityRenderer renderer = ClientAccess.mc().getEntityRenderDispatcher().getRenderer(entity);
      EntityRenderState renderState = renderer.createRenderState(entity, partialTick);
//#if MC_1_21_11
//#else
      if (entity instanceof SidePlayer) {
         renderState.isInvisible = false;
      }
//#endif
      prepareRenderState(renderState);
      Vec3 renderOffset = renderer.getRenderOffset(renderState);
      double renderX = x + renderOffset.x();
      double renderY = y + renderOffset.y();
      double renderZ = z + renderOffset.z();
      // Set the flag only around the actual model render: createRenderState and
      // the offset lookup above can throw, and a flag stuck at true would keep
      // hiding model parts (hats, layers) for every later entity in the session.
      renderingEntity = true;
      try {
         poses.pushPose();
         try {
            poses.translate(renderX, renderY, renderZ);
            renderer.submit(renderState, poses, submitNodes, cameraState);
         } finally {
            poses.popPose();
         }
         //#if MC_26_2
         Color tint = fillColor != null && fillColor.getAlpha() > 0 ? fillColor : outlineColor;
         submitNodes.setColorArgb(tint == null ? 0xFFFFFFFF : tint.hashCode());
         RenderUtils.drawWithVanillaDepth(() -> featureDispatcher.renderAllFeatures(submitNodes));
         submitNodes.getSubmitsPerOrder().clear();
         //#else
         featureDispatcher.renderAllFeatures();
         submitNodes.endFrame();
         //#endif
      } finally {
         // A renderer/feature failure must not keep hiding model parts for
         // every later entity in the session.
         renderingEntity = false;
      }
   }

   public static void drawMeshes(RenderType fillType, RenderType outlineType) {
      fillMesh.draw(
         fillType
      );
      outlineMesh.draw(
         outlineType
      );
   }

   public static void setColors(Color outlineColor, Color fillColor) {
      EntityChamsRenderer.fillColor = fillColor;
      EntityChamsRenderer.outlineColor = outlineColor;
   }

   static boolean hasVisibleOutline() {
      return outlineColor != null && outlineColor.getAlpha() > 0;
   }

   static boolean hasVisibleFill() {
      return fillColor != null && fillColor.getAlpha() > 0;
   }

   @EventHandler(priority = -9999)
   public static void onWorldRender(WorldRenderEvent.Main event) {
      flush();
   }

   private static void prepareRenderState(EntityRenderState renderState) {
      renderState.displayFireAnimation = false;
      renderState.nameTag = null;
      renderState.leashStates = null;
//#if MC_1_21_11
//#else
      boolean elytraEquipped = false;
//#endif
      if (renderState instanceof HumanoidRenderState humanoidState) {
//#if MC_1_21_11
//#else
         // WingsLayer uses the chest equipment item in 26.1.2; clearing it here
         // silently removed the elytra from chams models.
         elytraEquipped = humanoidState.chestEquipment.is(Items.ELYTRA);
         if (!elytraEquipped) {
            humanoidState.chestEquipment = ItemStack.EMPTY;
         }
//#endif
         humanoidState.headEquipment = ItemStack.EMPTY;
//#if MC_1_21_11
         humanoidState.chestEquipment = ItemStack.EMPTY;
//#else
//#endif
         humanoidState.legsEquipment = ItemStack.EMPTY;
         humanoidState.feetEquipment = ItemStack.EMPTY;
      }

      if (renderState instanceof AvatarRenderState avatarState) {
         boolean showOuterLayers = !(
            EntityRenderStateAccess.getEntity(avatarState) instanceof ForcedEntityLayers forcedLayers
               && forcedLayers.cnclient$areLayersForced()
         );
//#if MC_1_21_11
         avatarState.showCape = false;
//#else
         avatarState.showCape = elytraEquipped && avatarState.showCape;
//#endif
         avatarState.showHat = showOuterLayers;
         avatarState.showJacket = showOuterLayers;
         avatarState.showLeftPants = showOuterLayers;
         avatarState.showRightPants = showOuterLayers;
         avatarState.showLeftSleeve = showOuterLayers;
         avatarState.showRightSleeve = showOuterLayers;
         avatarState.arrowCount = 0;
      }
   }

   public static void setRelation(EntityRenderRelation relation) {
      EntityChamsRenderer.relation = relation;
   }

   public static void flush() {
      drawMeshes(
         ClientRenderTypes.worldFill(),
         ClientRenderTypes.worldLines()
      );
//#if MC_1_21_11
//#else
      ChamsBufferSource.INSTANCE.clear();
//#endif
   }

}
//#endif
