//#if MC_1_21_8
package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.render.RenderTargetUtils;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.PostProcessShaderPass;
import dev.tealaxdev.china.client.render.ResizableHudWidgetRenderer;
import dev.tealaxdev.china.client.modules.HudWidgetModule;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.Lighting.Entry;
import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class PlayerModelModule extends HudWidgetModule {

   public PlayerModelModule() {
      super("PlayerModel");
      ResizableHudWidgetRenderer widgetController = new ResizableHudWidgetRenderer(this);
      widgetController.enableResizing(this);
      this.setRenderer(widgetController);
   }

   @Override
   public float[] calculateDimensions() {
      float[] dimensions = new float[2];
      dimensions[0] = 50.0F;
      dimensions[1] = 80.0F;
      return dimensions;
   }

   @Override
   public void renderContent(PoseStack poses) {
      if (ClientAccess.cnclientMinecraft.gameRenderer == null) {
         return;
      }
      Camera camera = ClientAccess.cnclientMinecraft.gameRenderer.getMainCamera();
      if (camera != null && camera.position() != null && ClientAccess.cnclientMinecraft.player != null) {
         LocalPlayer player = ClientAccess.cnclientMinecraft.player;
         Quaternionf quaternion = new Quaternionf();

         float rotationZ = 3.1415927F;
         Quaternionf rotation = quaternion.rotateZ(rotationZ);
         Vector3f modelTranslation = new Vector3f(
            0.0F, player.getBbHeight() / 2.0F, 0.0F
         );
         float x = 25.0F;
         float y = 40.0F;
         float scaleArgument = 35.0F;
         renderEntityPreview(poses, x, y, scaleArgument, modelTranslation, rotation, player);
      }
   }

   public static void renderEntityPreview(
      PoseStack poses, float x, float y, float scale, Vector3f modelTranslation, Quaternionf rotation, LivingEntity entity
   ) {
      // Preview uses EntityRenderer.submit(..., SubmitNodeStorage, CameraRenderState),
      // which does not exist in 1.21.8.
   }

}
//#else
package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientAccess;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.render.GuiDeferredDraws;
//#endif
import dev.tealaxdev.china.client.render.RenderTargetUtils;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.PostProcessShaderPass;
import dev.tealaxdev.china.client.render.ResizableHudWidgetRenderer;
import dev.tealaxdev.china.client.modules.HudWidgetModule;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.Lighting.Entry;
import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//#if MC_1_21_11
import net.minecraft.client.renderer.state.CameraRenderState;
//#else
import net.minecraft.client.renderer.state.level.CameraRenderState;
//#endif
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class PlayerModelModule extends HudWidgetModule {

   public PlayerModelModule() {
      super("PlayerModel");
      ResizableHudWidgetRenderer widgetController = new ResizableHudWidgetRenderer(this);
      widgetController.enableResizing(this);
      this.setRenderer(widgetController);
   }

   @Override
   public float[] calculateDimensions() {
      float[] dimensions = new float[2];
      dimensions[0] = 50.0F;
      dimensions[1] = 80.0F;
      return dimensions;
   }

   @Override
   public void renderContent(PoseStack poses) {
      if (ClientAccess.cnclientMinecraft.gameRenderer == null) {
         return;
      }
      Camera camera = ClientAccess.cnclientMinecraft.gameRenderer.getMainCamera();
      if (camera != null && camera.position() != null && ClientAccess.cnclientMinecraft.player != null) {
         LocalPlayer player = ClientAccess.cnclientMinecraft.player;
         Quaternionf quaternion = new Quaternionf();

         float rotationZ = 3.1415927F;
         Quaternionf rotation = quaternion.rotateZ(rotationZ);
         Vector3f modelTranslation = new Vector3f(
            0.0F, player.getBbHeight() / 2.0F, 0.0F
         );
         float x = 25.0F;
         float y = 40.0F;
         float scaleArgument = 35.0F;
//#if MC_1_21_11
         renderEntityPreview(poses, x, y, scaleArgument, modelTranslation, rotation, player);
//#else
         // The player preview renders into POST_TARGET and is blitted later;
         // in the GUI extract phase the submit/blit order is reversed, so
         // queue the whole sequence for the deferred drain.
         PoseStack deferredPose = new PoseStack();
         deferredPose.last().pose().set(poses.last().pose());
         deferredPose.last().normal().set(poses.last().normal());
         GuiDeferredDraws.submitTask(
            () -> renderEntityPreview(
               deferredPose, x, y, scaleArgument, modelTranslation, rotation, player
            )
         );
//#endif
      }
   }

   public static void renderEntityPreview(
      PoseStack poses, float x, float y, float scale, Vector3f modelTranslation, Quaternionf rotation, LivingEntity entity
   ) {
      if (entity == null || scale <= 0.0F) {
         return;
      }
      GameRenderer gameRenderer = ClientAccess.cnclientMinecraft.gameRenderer;
      if (gameRenderer == null || gameRenderer.getMainCamera() == null) {
         return;
      }
      var postTarget = PostProcessShaderPass.POST_TARGET;
      if (postTarget == null || postTarget.width <= 0 || postTarget.height <= 0) {
         return;
      }
      RenderUtils.clearColor(
         PostProcessShaderPass.POST_TARGET, Color.black
      );
      RenderUtils.clearDepth(
         PostProcessShaderPass.POST_TARGET
      );
      try {
         RenderTargetUtils.overrideRenderTargets(
            PostProcessShaderPass.POST_TARGET
         );
         Lighting lighting = ClientAccess.cnclientMinecraft.gameRenderer.getLighting();
         poses.pushPose();
         try {
            poses.translate(x, y, 50.0D);
            float scaleZ = -scale;
            poses.scale(scale, scale, scaleZ);

            float modelZ = modelTranslation.z;
            float modelY = modelTranslation.y;
            float modelX = modelTranslation.x;
            poses.translate(modelX, modelY, modelZ);
            poses.mulPose(rotation);
            Entry entityLightingEntry = Entry.ENTITY_IN_UI;
            lighting.setupFor(entityLightingEntry);
            SubmitNodeStorage submitNodes = ClientAccess.cnclientMinecraft.gameRenderer.getSubmitNodeStorage();
//#if MC_1_21_11
            CameraRenderState cameraState = ClientAccess.cnclientMinecraft.gameRenderer.getLevelRenderState().cameraRenderState;
//#else
            CameraRenderState cameraState = ClientAccess.cnclientMinecraft.gameRenderer.getGameRenderState().levelRenderState.cameraRenderState;
//#endif
            Minecraft clientForEntityRenderer = Minecraft.getInstance();
            EntityRenderDispatcher entityRenderer = clientForEntityRenderer.getEntityRenderDispatcher();
            float partialTick = RenderUtils.getPartialTick();
            EntityRenderState entityState = entityRenderer.extractEntity(entity, partialTick);
            if (entityState == null) {
               return;
            }
            entityState.shadowPieces.clear();
//#if MC_1_21_11
//#else
            // The preview must not draw the name tag or the scoreboard line ("----")
            // that servers put under the player's name; they end up above the model.
            entityState.nameTag = null;
            entityState.scoreText = null;
//#endif
            entityRenderer.submit(entityState, cameraState, 0.0, 0.0, 0.0, poses, submitNodes);
            RenderUtils.INSTANCE
               .flushEntities();
         } finally {
            poses.popPose();
         }
         GameRenderer rendererForItemLighting = ClientAccess.cnclientMinecraft.gameRenderer;
         lighting = rendererForItemLighting.getLighting();
         Entry itemLightingEntry = Entry.ITEMS_FLAT;
         lighting.setupFor(itemLightingEntry);
      } finally {
         RenderTargetUtils.restoreRenderTargets();
      }
      RenderUtils.clearDepth(
         PostProcessShaderPass.POST_TARGET
      );
      RenderUtils.blitToMain(
         PostProcessShaderPass.POST_TARGET
      );
   }

}
//#endif
