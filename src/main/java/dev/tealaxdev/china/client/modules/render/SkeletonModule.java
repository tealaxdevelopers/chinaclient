//#if MC_1_21_8
package dev.tealaxdev.china.client.modules.render;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.render.ClientRenderPipelines;
import dev.tealaxdev.china.client.render.RenderTargetUtils;
import dev.tealaxdev.china.client.render.LineMeshRenderer;
import dev.tealaxdev.china.client.render.MaskShaderRenderer;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.awt.Color;
import net.minecraft.client.CameraType;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public class SkeletonModule extends Module {
   private static FreecamModule freecamModule;
   private final Setting<Boolean> bloomSetting;
   private final Setting<Boolean> selfSetting;
   private final Setting<Float> lineWidthSetting;
   private final Setting<Color> colorSetting;

   private boolean shouldRender(AbstractClientPlayer player) {
      if (player == null || player.isDeadOrDying()) {
         return false;
      }
      if (player != ClientAccess.mc().player) {
         return true;
      }
      if (!this.selfSetting.getValue()) {
         return false;
      }
      FreecamModule freecam = freecamModule;
      if (freecam == null || !freecam.isToggled()) {
         return ClientAccess.mc().options.getCameraType() != CameraType.FIRST_PERSON;
      }
      return true;
   }

   private void applyModelPartRotation(PoseStack poseStack, ModelPart part) {
      if (part.zRot != 0.0F) {
         poseStack.mulPose(Axis.ZP.rotation(part.zRot));
      }
      if (part.yRot != 0.0F) {
         poseStack.mulPose(Axis.YN.rotation(part.yRot));
      }
      if (part.xRot != 0.0F) {
         poseStack.mulPose(Axis.XN.rotation(part.xRot));
      }
   }

   private void drawBone(
      PoseStack poseStack, ModelPart part,
      float x, float y, float z, float lengthX, float lengthY, float lengthZ,
      Color color
   ) {
      poseStack.pushPose();
      try {
         poseStack.translate(x, y, z);
         this.applyModelPartRotation(poseStack, part);
         LineMeshRenderer.addVertex(0.0, 0.0, 0.0, color);
         LineMeshRenderer.addVertex(lengthX, lengthY, lengthZ, color);
      } finally {
         poseStack.popPose();
      }
   }

   private void drawSkeleton(
      PoseStack poseStack, PlayerModel model, PlayerRenderState renderState, Color color
   ) {
      boolean crouching = renderState.isCrouching;
      float torsoStartY = crouching ? 0.6F : 0.7F;
      float torsoEndY = crouching ? 1.05F : 1.4F;
      float torsoZ = crouching ? 0.23F : 0.0F;
      float shoulderY = crouching ? 1.05F : 1.35F;
      float hipY = crouching ? 0.6F : 0.7F;

      LineMeshRenderer.addVertex(0.0, torsoStartY, torsoZ, color);
      LineMeshRenderer.addVertex(0.0, torsoEndY, 0.0, color);
      LineMeshRenderer.addVertex(-0.37F, shoulderY, 0.0F, color);
      LineMeshRenderer.addVertex(0.37F, shoulderY, 0.0F, color);
      LineMeshRenderer.addVertex(-0.15F, hipY, torsoZ, color);
      LineMeshRenderer.addVertex(0.15F, hipY, torsoZ, color);

      this.drawBone(poseStack, model.head, 0.0F, torsoEndY, 0.0F, 0.0F, 0.15F, 0.0F, color);
      this.drawBone(poseStack, model.rightLeg, 0.15F, hipY, torsoZ, 0.0F, -0.6F, 0.0F, color);
      this.drawBone(poseStack, model.leftLeg, -0.15F, hipY, torsoZ, 0.0F, -0.6F, 0.0F, color);
      this.drawBone(poseStack, model.rightArm, 0.37F, shoulderY, 0.0F, 0.0F, -0.55F, 0.0F, color);
      this.drawBone(poseStack, model.leftArm, -0.37F, shoulderY, 0.0F, 0.0F, -0.55F, 0.0F, color);
   }

   private void drawWithBloom(Color color) {
      RenderTarget mainTarget = ClientAccess.mc().getMainRenderTarget();
      RenderTarget maskTarget = MaskShaderRenderer.MASK_TARGET;
      if (mainTarget == null || maskTarget == null) {
         LineMeshRenderer.draw();
         return;
      }
      RenderUtils.clearColor(maskTarget, color);
      RenderUtils.clearDepth(maskTarget);
      RenderTargetUtils.setMainRenderTarget(maskTarget);
      try {
         LineMeshRenderer.draw();
      } finally {
         RenderTargetUtils.setMainRenderTarget(mainTarget);
      }
      RenderUtils.blitToMain(maskTarget, ClientRenderPipelines.BLIT_LIGHTNING);
      MaskShaderRenderer.setParameters(6.0F + this.lineWidthSetting.getValue(), 1.5F, 1.0F, 2.0F);
      MaskShaderRenderer.renderEffect("bloom_mask");
   }

   @EventHandler
   private void onWorldRender(WorldRenderEvent.Main event) {
      if (this.isWorldUnavailable() || ClientAccess.mc().player == null) {
         return;
      }
      PoseStack poseStack = event.getPoseStack();
      float partialTick = event.getPartialTick();
      ClientLevel level = ClientAccess.mc().level;
      Vec3 cameraPosition = ClientAccess.mc().gameRenderer.getMainCamera().position();
      Color color = this.colorSetting.getValue();

      LineMeshRenderer.begin(poseStack, this.lineWidthSetting.getValue());
      for (AbstractClientPlayer player : level.players()) {
         if (!this.shouldRender(player)) {
            continue;
         }
         PlayerRenderer renderer = (PlayerRenderer)ClientAccess.mc().getEntityRenderDispatcher().getRenderer(player);
         PlayerRenderState renderState = renderer.createRenderState(player, partialTick);
         PlayerModel model = renderer.getModel();
         model.setupAnim(renderState);
         Vec3 relativePosition = player.getPosition(partialTick).subtract(cameraPosition);
         poseStack.pushPose();
         try {
            poseStack.translate(relativePosition.x, relativePosition.y, relativePosition.z);
            poseStack.mulPose(
               new Quaternionf().setAngleAxis(
                  (renderState.bodyRot + 180.0F) * Mth.DEG_TO_RAD, 0.0, -1.0, 0.0
               )
            );
            if (renderState.isFallFlying) {
               if (!renderState.isAutoSpinAttack) {
                  poseStack.mulPose(
                     Axis.XP.rotationDegrees(
                        renderState.fallFlyingScale() * (-90.0F - renderState.xRot)
                     )
                  );
               }
               if (renderState.shouldApplyFlyingYRot) {
                  poseStack.mulPose(Axis.YP.rotation(renderState.flyingYRot));
               }
            } else if (renderState.swimAmount > 0.0F) {
               float targetSwimPitch = renderState.isInWater
                  ? -90.0F - renderState.xRot
                  : -90.0F;
               float swimPitch = Mth.lerp(renderState.swimAmount, 0.0F, targetSwimPitch);
               poseStack.mulPose(Axis.XP.rotationDegrees(swimPitch));
               if (renderState.isVisuallySwimming) {
                  poseStack.translate(0.0F, -1.0F, 0.3F);
               }
            }
            this.drawSkeleton(poseStack, model, renderState, color);
         } finally {
            poseStack.popPose();
         }
      }

      if (this.bloomSetting.getValue()) {
         this.drawWithBloom(color);
      } else {
         LineMeshRenderer.draw();
      }
   }

   public static void bindModuleDependencies(ModuleRegistry registry) {
      freecamModule = (FreecamModule)registry.getModule(
         FreecamModule.class
      );
   }

   public SkeletonModule() {
      super("Skeleton", "Draws skeletons for players.", ModuleCategory.RENDER, new String[0]);
      this.bloomSetting = this.add(new BooleanSetting("Bloom", false));
      this.selfSetting = this.add(new BooleanSetting("Self", true));
      this.lineWidthSetting = this.add(new NumberSetting<>("LineWidth", 1.0F, 0.1F, 3.0F));
      this.colorSetting = this.add(new ColorSetting("Color", new Color(-4351489, true)));

      this.setDrawn(false);
   }
}
//#else
package dev.tealaxdev.china.client.modules.render;

import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import java.awt.Color;

public class SkeletonModule extends Module {
   private static FreecamModule freecamModule;
   private final Setting<Boolean> bloomSetting;
   private final Setting<Boolean> selfSetting;
   private final Setting<Float> lineWidthSetting;
   private final Setting<Color> colorSetting;

   public static void bindModuleDependencies(ModuleRegistry registry) {
      freecamModule = (FreecamModule)registry.getModule(
         FreecamModule.class
      );
   }

   public SkeletonModule() {
      super("Skeleton", "Draws skeletons for players.", ModuleCategory.RENDER, new String[0]);
      this.bloomSetting = this.add(new BooleanSetting("Bloom", false));
      this.selfSetting = this.add(new BooleanSetting("Self", true));
      this.lineWidthSetting = this.add(new NumberSetting<>("LineWidth", 1.0F, 0.1F, 3.0F));
      this.colorSetting = this.add(new ColorSetting("Color", new Color(-4351489, true)));

      this.setDrawn(false);
   }
}
//#endif
