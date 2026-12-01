package dev.tealaxdev.china.client.modules.render;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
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
import java.util.Iterator;
import net.minecraft.client.CameraType;
import net.minecraft.client.Options;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

public class SkeletonModule extends Module {
   private static FreecamModule freecamModule;
   private final Setting<Boolean> bloomSetting;
   private final Setting<Boolean> selfSetting;
   private final Setting<Float> lineWidthSetting;
   private final Setting<Color> colorSetting;

   private static FreecamModule getFreecamModule() {
      if (freecamModule == null) {
         freecamModule = (FreecamModule)ClientContext.getModule(FreecamModule.class);
      }
      return freecamModule;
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

   @EventHandler
   private void onWorldRender(WorldRenderEvent.Main event) {
      // AvatarRenderer/AvatarRenderState arrived after 1.21.8; no skeleton pass.
   }

   private Vec3 getCameraRelativePosition(Entity entity, float partialTick) {
      Vec3 entityPosition = entity.getPosition(partialTick);
      GameRenderer gameRenderer = ClientAccess.cnclientMinecraft.gameRenderer;
      if (gameRenderer == null || gameRenderer.getMainCamera() == null) {
         return entityPosition;
      }
      Vec3 cameraPosition = (gameRenderer.getMainCamera()).position();
      return entityPosition.subtract(cameraPosition);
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
