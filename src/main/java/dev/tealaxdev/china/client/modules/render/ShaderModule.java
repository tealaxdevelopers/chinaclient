//#if MC_1_21_8
package dev.tealaxdev.china.client.modules.render;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.managers.ShaderRegistry;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.settings.SettingLabelCondition;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.ProjectionType;
//#if MC_1_21_5
//#else
import com.mojang.blaze3d.buffers.GpuBufferSlice;
//#endif
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.awt.Color;
import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
//#if MC_1_21_5
//#else
import net.minecraft.client.renderer.CachedPerspectiveProjectionMatrixBuffer;
//#endif
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.ThrownExperienceBottle;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class ShaderModule extends Module {

   private static NameTagsModule nameTagsModule;
   private static FreecamModule freecamModule;
   private static NoRenderModule noRenderModule;
   public final Setting<ShaderChoice> shaderSetting;
   private final Setting<Integer> rangeSetting;
   public final Setting<Float> fadeSetting;
   public final Setting<Integer> lineWidthSetting;
   public final Setting<Boolean> fastLinesSetting;
   public final Setting<Float> stepSetting;
   public final Setting<Float> speedSetting;
   public final Setting<Float> rainbowSpeedSetting;
   public final Setting<Float> lineStrengthSetting;
   public final Setting<Float> fillStrengthSetting;
   public final Setting<Boolean> imageSetting;
   public final Setting<Float> overlayAlphaSetting;
   public final Setting<Boolean> glowSetting;
   public final Setting<Integer> qualitySetting;
   public final Setting<Float> weightSetting;
   public final Setting<Boolean> innerSetting;
   public final Setting<Boolean> decoratorSetting;
   public final Setting<TypeChoice> typeSetting;
   public final Setting<Integer> radiusSetting;
   public final Setting<Float> alphaSetting;
   public final Setting<Boolean> smoothSetting;
   public final Setting<Color> fillSetting;
   public final Setting<Color> fillSecondSetting;
   public final Setting<Color> outlineColorSetting;
   public final Setting<Color> outlineSecondSetting;
   public final Setting<Boolean> handsSetting;
   public final Setting<Boolean> handFillSetting;
   public final Setting<Boolean> outlineSetting;
   public final Setting<Boolean> optimizedSetting;
   private final Setting<Boolean> crystalsSetting;
   private final Setting<Integer> crystalRangeSetting;
   private final Setting<Boolean> itemsSetting;
   private final Setting<Integer> itemRangeSetting;
   private final Setting<Boolean> animalsSetting;
   private final Setting<Boolean> hostilesSetting;
   private final Setting<Boolean> playersSetting;
   private final Setting<Boolean> selfSetting;
   private final Setting<Boolean> expSetting;
   private final Setting<Boolean> pearlsSetting;
   private final Setting<Boolean> minecartsSetting;
   private final Setting<Boolean> deadSetting;
   private final Setting<Boolean> nameTagsSetting;
   private final ObjectArrayList<RenderTargetEntry> renderTargets;
   private float minimumClusterAlpha;

   public Color applyClusterAlpha(Color color) {
      float alphaMultiplier = this.minimumClusterAlpha;
      if (ClientContext.shaderRegistry.renderingHands) {
         alphaMultiplier = 1.0F;
      }

      return ColorUtils.withAlpha(
         color, (int)(alphaMultiplier * color.getAlpha())
      );
   }

   public float getOverlayAlpha() {
      if (ClientContext.shaderRegistry.renderingHands) {
         return this.overlayAlphaSetting.getValue();
      }
      return this.overlayAlphaSetting.getValue() * this.minimumClusterAlpha;
   }

   public boolean shouldSkipHandFill() {
      return ClientContext.shaderRegistry.renderingHands && !this.handFillSetting.getValue();
   }

   public boolean includesNameTags() {
      return this.isToggled() && this.nameTagsSetting.getValue();
   }

   public boolean shouldSkipHandOutline() {
      return ClientContext.shaderRegistry.renderingHands && !this.outlineSetting.getValue();
   }

//#if MC_1_21_5
//#else
   private GpuBufferSlice getHandProjectionBuffer() {
      DeltaTracker deltaTracker = ClientAccess.mc().getDeltaTracker();
      float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
      Camera camera = ClientAccess.mc().gameRenderer.getMainCamera();
      CachedPerspectiveProjectionMatrixBuffer projectionBuffer = ClientAccess.mc().gameRenderer.hud3dProjectionMatrixBuffer;
      var window = ClientAccess.mc().getWindow();
      int width = Math.max(1, window != null ? window.getWidth() : 1);
      int height = Math.max(1, window != null ? window.getHeight() : 1);
      float fov = ClientAccess.mc().gameRenderer
         .getFov(camera, partialTick, false);
      return projectionBuffer.getBuffer(width, height, fov);
   }
//#endif

   @Override
   public String getInfo() {
      Setting<ShaderChoice> shaderOption = this.shaderSetting;
      return FontRenderer.capitalize(shaderOption.getValue());
   }

   private void renderEntity(WorldRenderEvent event, Entity entity) {
      // 1.21.8/1.21.5 render entities immediately (no SubmitNodeStorage /
      // FeatureRenderDispatcher): replay the dispatcher transform and hand the
      // renderer the shader's capture buffer source, which PostProcessShaderPass
      // draws into the post target.
      if (entity == null) {
         return;
      }
      PoseStack poseStack = event.getPoseStack();
      Vec3 cameraPosition = (ClientAccess.mc().gameRenderer.getMainCamera()).position();
      float partialTick = event.getPartialTick();
      double relativeX = Mth.lerp(partialTick, entity.xo, entity.getX()) - cameraPosition.x;
      double relativeY = Mth.lerp(partialTick, entity.yo, entity.getY()) - cameraPosition.y;
      double relativeZ = Mth.lerp(partialTick, entity.zo, entity.getZ()) - cameraPosition.z;
      float fadeStart = this.fadeSetting.getValue() / 1e+02F;
      Vec3 interpolatedPosition = entity.getPosition(partialTick);
      double distanceToCamera = cameraPosition.distanceTo(interpolatedPosition);
      float distanceAlpha = (float)(distanceToCamera / this.getEntityRange(entity));
      if (distanceAlpha >= fadeStart) {
         float distanceBeyondFade = distanceAlpha - fadeStart;
         float fadeSpan = 1.0F - fadeStart;
         float fadeProgressValue = fadeSpan <= 0.0F
            ? (distanceBeyondFade > 0.0F ? 1.0F : 0.0F)
            : distanceBeyondFade / fadeSpan;
         distanceAlpha = 1.0F - Mth.clamp(fadeProgressValue, 0.0F, 1.0F);
      } else {
         distanceAlpha = 1.0F;
      }
      if (distanceAlpha <= 0.01F) {
         return;
      }
      ShaderRegistry.setRenderColor(-1);
      RenderUtils.setColorAlpha(distanceAlpha);
      EntityRenderDispatcher dispatcher = ClientAccess.mc().getEntityRenderDispatcher();
      EntityRenderer entityRenderer = dispatcher.getRenderer(entity);
      EntityRenderState renderState = entityRenderer.createRenderState(entity, partialTick);
      Vec3 renderOffset = entityRenderer.getRenderOffset(renderState);
      int packedLight = entity.level() == null
         ? 15728880
         : dispatcher.getPackedLightCoords(entity, partialTick);
      poseStack.pushPose();
      try {
         poseStack.translate(
            relativeX + renderOffset.x,
            relativeY + renderOffset.y,
            relativeZ + renderOffset.z
         );
         entityRenderer.render(renderState, poseStack, ShaderRegistry.getBufferSource(), packedLight);
      } finally {
         poseStack.popPose();
         // The alpha override is global; a failed render must not leak the
         // faded alpha into every later render call.
         RenderUtils.setColorAlpha(1.0F);
      }
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      Optional<Float> minimumAlphaCandidate = this.renderTargets.stream()
         .map(this::getTargetClusterAlpha)
         .min(Comparator.naturalOrder());

      this.minimumClusterAlpha = minimumAlphaCandidate.orElse(1.0F);
   }

   @EventHandler(priority = -1000)
   private void onWorldRender(WorldRenderEvent.Overlay event) {
      if (this.isWorldUnavailable() || ClientAccess.mc().level == null) {
         return;
      }

      EntityCullingOverrides.disableCulling();
      (event.getPoseStack()).pushPose();
      try {
      Supplier nameTagTargetSupplier = NameTagsModule.NAME_TAG_RENDER_TARGET;
      RenderTarget nameTagTarget = (RenderTarget)nameTagTargetSupplier.get();
      ShaderModule.ShaderChoice shader = this.shaderSetting.getValue();
      String shaderId = shader.getId();
      ObjectArrayList<RenderTargetEntry> targetsToClear = this.renderTargets;
      targetsToClear.clear();
      ClientLevel level = ClientAccess.mc().level;
      var gameRenderer = ClientAccess.mc().gameRenderer;
      if (gameRenderer == null || gameRenderer.getMainCamera() == null) {
         return;
      }
      for (Entity entity : level.entitiesForRendering()) {
         if (this.isShaderTarget(entity)) {
            Vec3 cameraPosition = (ClientAccess.mc().gameRenderer.getMainCamera()).position();
            Vec3 entityPosition = entity.position();
            double negativeDistanceSquared = -cameraPosition.distanceToSqr(entityPosition);
            ObjectArrayList<RenderTargetEntry> targetsForAdd = this.renderTargets;
            ShaderModule.RenderTargetEntry target = new ShaderModule.RenderTargetEntry(entity, negativeDistanceSquared);
            targetsForAdd.add(target);
         }
      }

      this.renderTargets.sort(Comparator.comparingDouble(RenderTargetEntry::negativeDistanceSquared));
      Boolean handsEnabled = this.handsSetting.getValue();
      if (handsEnabled) {
         Boolean optimizedHands = this.optimizedSetting.getValue();
         if (optimizedHands) {
            this.renderHands(event);
         }
      }

      Boolean nameTagsEnabled = this.nameTagsSetting.getValue();
      if (nameTagsEnabled && nameTagTarget != null) {
         NameTagsModule nameTagsForBlit = nameTagsModule;
         if (nameTagsForBlit != null && nameTagsForBlit.isToggled()) {
            RenderTarget mainRenderTarget = ClientAccess.mc().getMainRenderTarget();
            GpuTextureView mainColorTexture = mainRenderTarget != null ? mainRenderTarget.getColorTextureView() : null;
            if (mainColorTexture != null) {
               //#if MC_26_2
      nameTagTarget.blitAndBlendToTexture(mainColorTexture, ClientAccess.mc().gameRenderer.mainRenderTarget().getDepthTextureView());
      //#else
      nameTagTarget.blitAndBlendToTexture(mainColorTexture);
      //#endif
            }
         }
      }

      ShaderRegistry registryForMainPass = ClientContext.shaderRegistry;
      Runnable mainPass = () -> {
         Boolean callbackNameTagsEnabled = this.nameTagsSetting.getValue();
         if (callbackNameTagsEnabled && nameTagTarget != null) {
            NameTagsModule callbackNameTagsModule = nameTagsModule;
            if (callbackNameTagsModule != null && callbackNameTagsModule.isToggled()) {
               ShaderRegistry.getBufferSource()
                  .setColorArgb(-1);
               RenderUtils.blitToMain(nameTagTarget);
            }
         }

         ObjectArrayList<RenderTargetEntry> targetsForRender = this.renderTargets;
         Consumer<ShaderModule.RenderTargetEntry> renderTarget = targetToRender -> {
            Entity entityToRender = targetToRender.entity();
            this.renderEntity(event, entityToRender);
         };
         targetsForRender.forEach(renderTarget);
         ShaderRegistry.getBufferSource()
            .setColorArgb(-1);
         Boolean callbackOptimizedEnabled = this.optimizedSetting.getValue();
         if (callbackOptimizedEnabled) {
            Boolean callbackHandsEnabled = this.handsSetting.getValue();
            if (callbackHandsEnabled) {
               ClientContext.shaderRegistry.renderingHands = true;
               try {
                  this.renderHands(event);
               } finally {
                  // A leaked flag makes every later hand fill/outline be
                  // skipped and disables cluster alpha for world entities.
                  ClientContext.shaderRegistry.renderingHands = false;
               }
            }
         }
      };
      registryForMainPass.render(shaderId, mainPass);
      Setting<Boolean> separatePassOption = this.optimizedSetting;
      Boolean optimizedPassEnabled = separatePassOption.getValue();
      if (!optimizedPassEnabled) {
         Setting<Boolean> separateHandsOption = this.handsSetting;
         Boolean separateHandsEnabled = separateHandsOption.getValue();
         if (separateHandsEnabled) {
            this.renderHands(event);
            ClientContext.shaderRegistry.renderingHands = true;
            ShaderRegistry registryForHandsPass = ClientContext.shaderRegistry;
            Runnable handsPass = () -> {
               ShaderRegistry.getBufferSource()
                  .setColorArgb(-1);
               this.renderHands(event);
            };
            try {
               registryForHandsPass.render(shaderId, handsPass);
            } finally {
               ClientContext.shaderRegistry.renderingHands = false;
            }
         }
      }

      } finally {
         // Any failure in entity submit / hand rendering must release the
         // pose entry and the EntityCulling mod override before the frame ends.
         PoseStack poseForPop = event.getPoseStack();
         poseForPop.popPose();

         EntityCullingOverrides.restoreCulling();
      }
   }

   public Color blendSettingColors(Setting<Color> firstSetting, Setting<Color> secondSetting) {
      Color firstColorValue = firstSetting.getValue();
      Color secondColor = secondSetting.getValue();
      return this.blendColorsHsb(firstColorValue, secondColor);
   }

   private float getTargetClusterAlpha(ShaderModule.RenderTargetEntry target) {
      Entity entity = target.entity();
      if (entity != null) {
         NoRenderModule noRenderForToggle = noRenderModule;
         if (noRenderForToggle != null && noRenderForToggle.isToggled()) {
            Boolean noClusterEnabled = noRenderForToggle.noClusterSetting.getValue();
            if (noClusterEnabled) {
               Vec3 playerPositionValue = ClientAccess.mc().player.position();
               Vec3 entityPosition = entity.position();
               double distance = playerPositionValue.distanceTo(entityPosition);
               float entityWidth = entity.getBbWidth();
               if (distance <= entityWidth && entity != ClientAccess.mc().player) {
                  float distanceFraction = (float)(distance / entityWidth);
                  float rawClusterAlphaPercent = (noRenderForToggle.clusterAlphaSetting.getValue()).intValue();

                  float clusterAlpha = rawClusterAlphaPercent / 255.0F;

                  return clusterAlpha + distanceFraction * (1.0F - clusterAlpha);
               }
            }
         }
      }

      return 1.0F;
   }

   public Color blendColorsHsb(Color firstColor, Color secondColor) {
      int firstRed = firstColor.getRed();
      int firstGreen = firstColor.getGreen();
      int firstBlue = firstColor.getBlue();
      float[] firstHsb = Color.RGBtoHSB(firstRed, firstGreen, firstBlue, null);
      int secondRed = secondColor.getRed();
      int secondGreen = secondColor.getGreen();
      int secondBlue = secondColor.getBlue();
      float[] secondHsb = Color.RGBtoHSB(secondRed, secondGreen, secondBlue, null);
      float hueDifference = secondHsb[0] - firstHsb[0];
      if (hueDifference > 0.5F) {
         float firstHueToWrap = firstHsb[0];
         firstHsb[0] = firstHueToWrap + 1.0F;
      } else {
         if (hueDifference < -0.5F) {
            float secondHueToWrap = secondHsb[0];
            secondHsb[0] = secondHueToWrap + 1.0F;
         }
      }

      float[] hsbComponents = new float[3];
      float firstHue = firstHsb[0];
      float weightedFirstHue = firstHue * 0.5F;
      float secondHue = secondHsb[0];
      hsbComponents[0] = weightedFirstHue + secondHue * 0.5F;
      float firstSaturation = firstHsb[1];
      float weightedFirstSaturation = firstSaturation * 0.5F;
      float secondSaturation = secondHsb[1];
      hsbComponents[1] = weightedFirstSaturation + secondSaturation * 0.5F;

      float firstBrightness = firstHsb[2];
      float weightedFirstBrightness = firstBrightness * 0.5F;
      float secondBrightness = secondHsb[2];
      hsbComponents[2] = weightedFirstBrightness + secondBrightness * 0.5F;
      float[] blendedHsb = hsbComponents;
      float hueBeforeWrap = blendedHsb[0];
      float offsetHue = hueBeforeWrap + 1.0F;
      blendedHsb[0] = offsetHue % 1.0F;
      float hueForColor = blendedHsb[0];
      float saturationForColor = blendedHsb[1];
      float blendedBrightness = blendedHsb[2];
      float blendedSaturation = saturationForColor;
      float blendedHue = hueForColor;
      Color blendedColor = Color.getHSBColor(blendedHue, blendedSaturation, blendedBrightness);
      float firstAlpha = firstColor.getAlpha();
      float normalizedFirstAlpha = firstAlpha / 255.0F;
      float weightedFirstAlpha = normalizedFirstAlpha * 0.5F;
      float secondAlpha = secondColor.getAlpha();
      float normalizedSecondAlpha = secondAlpha / 255.0F;
      return ColorUtils.withAlpha(
         blendedColor, weightedFirstAlpha + normalizedSecondAlpha * 0.5F
      );
   }

   private void renderHands(WorldRenderEvent event) {
      boolean cameraSleeping;
      Minecraft clientForCameraEntity = ClientAccess.mc();
      if (clientForCameraEntity.getCameraEntity() instanceof LivingEntity cameraEntity) {
         cameraSleeping = cameraEntity.isSleeping();
      } else {
         cameraSleeping = false;
      }
      RenderSystem.backupProjectionMatrix();
      try {
//#if MC_1_21_5
//#else
         GpuBufferSlice projectionBuffer = this.getHandProjectionBuffer();
         ProjectionType projectionType = ProjectionType.PERSPECTIVE;
         RenderSystem.setProjectionMatrix(projectionBuffer, projectionType);
//#endif
         Quaternionf cameraRotation = (ClientAccess.mc().gameRenderer.getMainCamera()).rotation();
         Quaternionf inverseRotationDestination = new Quaternionf();
         Quaternionf inverseCameraRotation = cameraRotation.conjugate(inverseRotationDestination);
         Matrix4f viewMatrix = new Matrix4f();
         viewMatrix.rotation(inverseCameraRotation);
//#if MC_1_21_5
         // renderItemInHand installs its own perspective projection on 1.21.5.
         ClientAccess.mc().gameRenderer.renderItemInHand(ClientAccess.mc().gameRenderer.getMainCamera(), event.getPartialTick(), viewMatrix);
//#else
         ClientAccess.mc().gameRenderer.renderItemInHand(event.getPartialTick(), cameraSleeping, viewMatrix);
//#endif
      } finally {
         // A throw from item submission must not leave the 3D-HUD perspective
         // matrix installed for the rest of the frame.
         RenderSystem.restoreProjectionMatrix();
      }
   }

   public boolean isShaderTarget(Entity entity) {
      float range = this.getEntityRange(entity);
      AABB entityBoundsValue = entity.getBoundingBox();
      boolean outsideViewOrRange;
      if (RotationManager.isVisible(entityBoundsValue)) {
         outsideViewOrRange = ClientAccess.mc().player.distanceTo(entity) > range;
      } else {
         outsideViewOrRange = true;
      }

      if (entity instanceof Player player) {
         if (player.isDeadOrDying()) {
            return false;
         }
      }

      if (outsideViewOrRange) {
         return false;
      }

      if (EntityUtils.isFirstPersonCameraEntity(entity)) {
         return false;
      }

      boolean detachedView = (ClientAccess.mc().gameRenderer.getMainCamera()).isDetached();
      if (!detachedView) {
         FreecamModule freecamForToggle = freecamModule;
         detachedView = freecamForToggle != null && freecamForToggle.isToggled();
      }

      if (entity instanceof Player) {
         if (detachedView && this.selfSetting.getValue() && entity == ClientAccess.mc().player) {
            return this.playersSetting.getValue();
         }
         return this.playersSetting.getValue() && entity != ClientAccess.mc().player;
      }

      return (entity instanceof ItemEntity && this.itemsSetting.getValue())
         || (entity instanceof ThrownExperienceBottle && this.expSetting.getValue())
         || ((entity instanceof AgeableMob || entity instanceof AbstractFish || entity instanceof Squid)
            && this.animalsSetting.getValue())
         || (entity instanceof Enemy && this.hostilesSetting.getValue())
         || (entity instanceof ThrownEnderpearl && this.pearlsSetting.getValue())
         || (entity instanceof EndCrystal && this.crystalsSetting.getValue())
         || (entity instanceof AbstractMinecart && this.minecartsSetting.getValue());
   }

   private float getEntityRange(Entity entity) {
      if (entity instanceof EndCrystal) {
         return (this.crystalRangeSetting.getValue()).intValue();
      }
      if (entity instanceof ItemEntity) {
         return (this.itemRangeSetting.getValue()).intValue();
      }
      return (this.rangeSetting.getValue()).intValue();
   }

   public static void bindModules(ModuleRegistry registry) {
      nameTagsModule = (NameTagsModule)registry.getModule(
         NameTagsModule.class
      );
      freecamModule = (FreecamModule)registry.getModule(
         FreecamModule.class
      );
      noRenderModule = (NoRenderModule)registry.getModule(
         NoRenderModule.class
      );
   }

   public ShaderModule() {
      super("Shader", "Advanced ESP using shaders.", ModuleCategory.RENDER, new String[0]);
      this.shaderSetting = this.add(new EnumSetting<>(new String("Shader"), ShaderModule.ShaderChoice.SOLID));
      String rangeKey = new String("Range");
      this.rangeSetting = this.add(new NumberSetting<>(rangeKey, 60, 1, 300).withUnit(new String("m")));
      this.fadeSetting = this.add(new NumberSetting<>(new String("Fade"), 100.0F, 25.0F, 100.0F).withUnit(new String("%")));
      this.lineWidthSetting = this.add(new NumberSetting<>(new String("LineWidth"), 1, 0, 10));
      Predicate<Object> fastLinesVisibility = ignored -> this.lineWidthSetting.getValue() > 2;
      this.fastLinesSetting = this.add(new BooleanSetting(new String("FastLines"), false, fastLinesVisibility));
      Predicate<Object> stepVisibility = ignored -> this.shaderSetting.getValue() == ShaderModule.ShaderChoice.GRADIENT;
      this.stepSetting = this.add(new NumberSetting<>(new String("Step"), 0.5F, 0.1F, 2.0F, stepVisibility));
      Predicate<Object> speedVisibility = ignored -> this.shaderSetting.getValue() == ShaderModule.ShaderChoice.GRADIENT;
      this.speedSetting = this.add(new NumberSetting<>(new String("Speed"), 1.0F, 0.1F, 5.0F, speedVisibility));
      Predicate<Object> rainbowSpeedVisibility = ignored -> this.shaderSetting.getValue() == ShaderModule.ShaderChoice.RAINBOW;
      this.rainbowSpeedSetting = this.add(new NumberSetting<>(new String("Speed"), 1.0F, 0.0F, 5.0F, rainbowSpeedVisibility));
      Predicate<Object> lineStrengthVisibility = ignored -> this.shaderSetting.getValue() == ShaderModule.ShaderChoice.RAINBOW;
      this.lineStrengthSetting = this.add(new NumberSetting<>(new String("LineStrength"), 1.0F, 0.0F, 5.0F, lineStrengthVisibility));
      Predicate<Object> fillStrengthVisibility = ignored -> this.shaderSetting.getValue() == ShaderModule.ShaderChoice.RAINBOW;
      this.fillStrengthSetting = this.add(new NumberSetting<>(new String("FillStrength"), 1.0F, 0.0F, 5.0F, fillStrengthVisibility));
      Setting<Boolean> imageRegistered = this.add(new BooleanSetting(new String("Image"), false).markVisibilityDependency());
      this.imageSetting = imageRegistered;
      this.overlayAlphaSetting = this.add(new NumberSetting<>(new String("OverlayAlpha"), 1.0F, 0.0F, 1.0F).dependsOn(imageRegistered));
      Predicate<Object> glowVisibility = ignored -> this.lineWidthSetting.getValue() > 0;
      Setting<Boolean> glowRegistered = this.add(new BooleanSetting(new String("Glow"), false, glowVisibility).markAsGroup().markVisibilityDependency());
      this.glowSetting = glowRegistered;
      this.qualitySetting = this.add(new NumberSetting<>(new String("Quality"), 1, 1, 6).dependsOn(glowRegistered));
      this.weightSetting = this.add(new NumberSetting<>(new String("Weight"), 1.0F, 0.0F, 10.0F).dependsOn(glowRegistered));
      this.innerSetting = this.add(new BooleanSetting(new String("Inner"), true).dependsOn(glowRegistered));
      Setting<Boolean> decoratorRegistered = this.add(new BooleanSetting(new String("Decorator"), false).markAsGroup().markVisibilityDependency());
      this.decoratorSetting = decoratorRegistered;
      this.typeSetting = this.add(new EnumSetting<>(new String("Type"), ShaderModule.TypeChoice.NONE).dependsOn(decoratorRegistered));
      this.radiusSetting = this.add(new NumberSetting<>(new String("Radius"), 5, 1, 20).dependsOn(decoratorRegistered));
      this.alphaSetting = this.add(new NumberSetting<>(new String("Alpha"), 1.0F, 0.0F, 1.0F).dependsOn(decoratorRegistered));
      Setting<Boolean> colorsRegistered = this.add(new BooleanSetting(new String("Colors"), false).markAsGroup().markVisibilityDependency());
      this.smoothSetting = this.add(new BooleanSetting(new String("Smooth"), true).dependsOn(colorsRegistered));
      this.fillSetting = this.add(new ColorSetting(new String("Fill"), new Color(2025691647, true)).dependsOn(colorsRegistered));
      Predicate<Object> fillSecondVisibility = ignored -> this.shaderSetting.getValue() == ShaderModule.ShaderChoice.GRADIENT;
      this.fillSecondSetting = this.add(new ColorSetting(new String("FillSecond"), new Color(1936677274, true), fillSecondVisibility)
         .dependsOn(colorsRegistered));
      this.outlineColorSetting = this.add(new ColorSetting(new String("Outline"), new Color(-4351489, true)).dependsOn(colorsRegistered));
      Predicate<Object> outlineSecondVisibility = ignored -> this.shaderSetting.getValue() == ShaderModule.ShaderChoice.GRADIENT;
      this.outlineSecondSetting = this.add(new ColorSetting(new String("OutlineSecond"), new Color(-8625746, true), outlineSecondVisibility)
         .dependsOn(colorsRegistered));
      Setting<Boolean> targetsRegistered = this.add(new BooleanSetting(new String("Targets"), true).markAsGroup().markVisibilityDependency());
      Setting<Boolean> handsRegistered = this.add(new BooleanSetting(new String("Hands"), true).markVisibilityDependency().dependsOn(targetsRegistered));
      this.handsSetting = handsRegistered;
      this.handFillSetting = this.add(new BooleanSetting(new String("Fill"), true).dependsOn(targetsRegistered, handsRegistered));
      this.outlineSetting = this.add(new BooleanSetting(new String("Outline"), true).dependsOn(targetsRegistered, handsRegistered));
      this.optimizedSetting = this.add(new BooleanSetting(new String("Optimized"), true).dependsOn(targetsRegistered, handsRegistered));
      Setting<Boolean> crystalsRegistered = this.add(new BooleanSetting(new String("Crystals"), false).markVisibilityDependency().dependsOn(targetsRegistered));
      this.crystalsSetting = crystalsRegistered;
      this.crystalRangeSetting = this.add(new NumberSetting<>(new String("Range"), 60, 1, 300).withUnit(new String("m"))
         .dependsOn(targetsRegistered, crystalsRegistered));
      Setting<Boolean> itemsRegistered = this.add(new BooleanSetting(new String("Items"), false).markVisibilityDependency().dependsOn(targetsRegistered));
      this.itemsSetting = itemsRegistered;
      this.itemRangeSetting = this.add(new NumberSetting<>(new String("Range"), 60, 1, 300).withUnit(new String("m"))
         .dependsOn(targetsRegistered, itemsRegistered));
      this.animalsSetting = this.add(new BooleanSetting(new String("Animals"), false).dependsOn(targetsRegistered));
      this.hostilesSetting = this.add(new BooleanSetting(new String("Hostiles"), false).dependsOn(targetsRegistered));
      Setting<Boolean> playersRegistered = this.add(new BooleanSetting(new String("Players"), false).dependsOn(targetsRegistered));
      this.playersSetting = playersRegistered;
      this.selfSetting = this.add(new BooleanSetting(new String("Self"), false).dependsOn(targetsRegistered, playersRegistered));
      this.expSetting = this.add(new BooleanSetting(new String("Exp"), false).dependsOn(targetsRegistered));
      this.pearlsSetting = this.add(new BooleanSetting(new String("Pearls"), false).dependsOn(targetsRegistered));
      this.minecartsSetting = this.add(new BooleanSetting(new String("Minecarts"), false).dependsOn(targetsRegistered));
      this.deadSetting = this.add(new BooleanSetting(new String("Dead"), false).dependsOn(targetsRegistered));
      this.nameTagsSetting = this.add(new BooleanSetting(new String("NameTags"), false).dependsOn(targetsRegistered));

      this.renderTargets = new ObjectArrayList<>(128);

      this.minimumClusterAlpha = 1.0F;
      this.radiusSetting.setConfigName("DecoratorRadius");
      this.alphaSetting.setConfigName("DecoratorAlpha");
      this.handFillSetting.setConfigName("HandsFill");
      this.outlineSetting.setConfigName("HandsOutline");
      this.speedSetting.setConfigName("GradientSpeed");
      this.itemRangeSetting.setConfigName("ItemRange");
      this.crystalRangeSetting.setConfigName("CrystalRange");
      this.fadeSetting.setBoundaryLabel("None", SettingLabelCondition.MAX);
      this.fadeSetting.addVisibilityPredicate(ignored -> this.shaderSetting.getValue() != ShaderModule.ShaderChoice.SOLID);
      this.handFillSetting.addVisibilityPredicate(ignored -> !this.optimizedSetting.getValue());
      this.outlineSetting.addVisibilityPredicate(ignored -> !this.optimizedSetting.getValue());
   }

   private record RenderTargetEntry(Entity entity, double negativeDistanceSquared) {
   }

   public enum ShaderChoice implements NamedEntry {
      SOLID("Solid"),
      RAINBOW("Rainbow"),
      GRADIENT("Gradient"),
      BLOOM("Bloom"),
      CUSTOM("Custom");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      ShaderChoice(String displayName) {
         this.displayName = displayName;
      }

      public String getId() {
         Locale locale = Locale.ROOT;
         return this.displayName.toLowerCase(locale);
      }

   }

   public enum TypeChoice implements NamedEntry {
      NONE("None"),
      DOTS("Dots"),
      GRID("Grid");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      TypeChoice(String displayName) {
         this.displayName = displayName;
      }

   }
}
//#else
package dev.tealaxdev.china.client.modules.render;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.managers.ShaderRegistry;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.settings.SettingLabelCondition;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.awt.Color;
import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
//#if MC_1_21_11
//#else
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
//#endif
import net.minecraft.client.multiplayer.ClientLevel;
//#if MC_1_21_11
import net.minecraft.client.renderer.CachedPerspectiveProjectionMatrixBuffer;
//#else
import net.minecraft.client.renderer.Projection;
//#endif
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//#if MC_1_21_11
import net.minecraft.client.renderer.state.CameraRenderState;
//#else
import net.minecraft.client.renderer.state.level.CameraRenderState;
//#endif
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class ShaderModule extends Module {

//#if MC_1_21_11
   private static NameTagsModule nameTagsModule = (NameTagsModule)ClientContext.getModule(NameTagsModule.class);
   private static FreecamModule freecamModule = (FreecamModule)ClientContext.getModule(FreecamModule.class);
   private static NoRenderModule noRenderModule = (NoRenderModule)ClientContext.getModule(NoRenderModule.class);
//#else
   private static NameTagsModule nameTagsModule;
   private static FreecamModule freecamModule;
   private static NoRenderModule noRenderModule;
//#endif
   private static final Comparator<RenderTargetEntry> DISTANCE_COMPARATOR =
      Comparator.comparingDouble(RenderTargetEntry::negativeDistanceSquared);
   public final Setting<ShaderChoice> shaderSetting;
   private final Setting<Integer> rangeSetting;
   public final Setting<Float> fadeSetting;
   public final Setting<Integer> lineWidthSetting;
   public final Setting<Boolean> fastLinesSetting;
   public final Setting<Float> stepSetting;
   public final Setting<Float> speedSetting;
   public final Setting<Float> rainbowSpeedSetting;
   public final Setting<Float> lineStrengthSetting;
   public final Setting<Float> fillStrengthSetting;
   public final Setting<Boolean> imageSetting;
   public final Setting<Float> overlayAlphaSetting;
   public final Setting<Boolean> glowSetting;
   public final Setting<Integer> qualitySetting;
   public final Setting<Float> weightSetting;
   public final Setting<Boolean> innerSetting;
   public final Setting<Boolean> decoratorSetting;
   public final Setting<TypeChoice> typeSetting;
   public final Setting<Integer> radiusSetting;
   public final Setting<Float> alphaSetting;
   public final Setting<Boolean> smoothSetting;
   public final Setting<Color> fillSetting;
   public final Setting<Color> fillSecondSetting;
   public final Setting<Color> outlineColorSetting;
   public final Setting<Color> outlineSecondSetting;
   public final Setting<Boolean> handsSetting;
   public final Setting<Boolean> handFillSetting;
   public final Setting<Boolean> outlineSetting;
   public final Setting<Boolean> optimizedSetting;
   private final Setting<Boolean> crystalsSetting;
   private final Setting<Integer> crystalRangeSetting;
   private final Setting<Boolean> itemsSetting;
   private final Setting<Integer> itemRangeSetting;
   private final Setting<Boolean> animalsSetting;
   private final Setting<Boolean> hostilesSetting;
   private final Setting<Boolean> playersSetting;
   private final Setting<Boolean> selfSetting;
   private final Setting<Boolean> expSetting;
   private final Setting<Boolean> pearlsSetting;
   private final Setting<Boolean> minecartsSetting;
   private final Setting<Boolean> deadSetting;
   private final Setting<Boolean> nameTagsSetting;
   private final ObjectArrayList<RenderTargetEntry> renderTargets;
   private float minimumClusterAlpha;

   public Color applyClusterAlpha(Color color) {
      float alphaMultiplier = this.minimumClusterAlpha;
      if (ClientContext.shaderRegistry.renderingHands) {
         alphaMultiplier = 1.0F;
      }

      return ColorUtils.withAlpha(
         color, (int)(alphaMultiplier * color.getAlpha())
      );
   }

   public float getOverlayAlpha() {
      if (ClientContext.shaderRegistry.renderingHands) {
         return this.overlayAlphaSetting.getValue();
      }
      return this.overlayAlphaSetting.getValue() * this.minimumClusterAlpha;
   }

   public boolean shouldSkipHandFill() {
      return ClientContext.shaderRegistry.renderingHands && !this.handFillSetting.getValue();
   }

   public boolean includesNameTags() {
      return this.isToggled() && this.nameTagsSetting.getValue();
   }

   public boolean shouldSkipHandOutline() {
      return ClientContext.shaderRegistry.renderingHands && !this.outlineSetting.getValue();
   }

   private GpuBufferSlice getHandProjectionBuffer() {
      DeltaTracker deltaTracker = ClientAccess.mc().getDeltaTracker();
      float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
      Camera camera = ClientAccess.mc().gameRenderer.getMainCamera();
//#if MC_1_21_11
      CachedPerspectiveProjectionMatrixBuffer projectionBuffer = ClientAccess.mc().gameRenderer.hud3dProjectionMatrixBuffer;
//#else
      ProjectionMatrixBuffer projectionBuffer = ClientAccess.mc().gameRenderer.hud3dProjectionMatrixBuffer;
//#endif
      var window = ClientAccess.mc().getWindow();
      int width = Math.max(1, window != null ? window.getWidth() : 1);
      int height = Math.max(1, window != null ? window.getHeight() : 1);
//#if MC_1_21_11
      float fov = ClientAccess.mc().gameRenderer
         .getFov(camera, partialTick, false);
      return projectionBuffer.getBuffer(width, height, fov);
//#else
      CameraRenderState cameraState =
         ClientAccess.mc().gameRenderer.getGameRenderState().levelRenderState.cameraRenderState;
      Projection projection = new Projection();
      // 26.1.2: same values the vanilla 3D-HUD path feeds into Projection.setupPerspective
      projection.setupPerspective(0.05F, 100.0F, cameraState.hudFov, width, height);
      return projectionBuffer.getBuffer(projection);
//#endif
   }

   @Override
   public String getInfo() {
      Setting<ShaderChoice> shaderOption = this.shaderSetting;
      return FontRenderer.capitalize(shaderOption.getValue());
   }

   private void renderEntity(WorldRenderEvent event, Entity entity) {
      if (!entity.isAlive()) {
         Boolean renderDead = this.deadSetting.getValue();
         if (!renderDead && entity instanceof LivingEntity) {
            return;
         }
      }

      PoseStack poseStack = event.getPoseStack();
//#if MC_1_21_11
      CameraRenderState cameraState = ClientAccess.mc().gameRenderer.getLevelRenderState().cameraRenderState;
//#else
      CameraRenderState cameraState = ClientAccess.mc().gameRenderer.getGameRenderState().levelRenderState.cameraRenderState;
//#endif
      Vec3 cameraPosition = (ClientAccess.mc().gameRenderer.getMainCamera()).position();
      float partialTick = event.getPartialTick();
      double xPartialTick = partialTick;
      double previousX = entity.xOld;
      double currentX = entity.getX();
      double relativeX = Mth.lerp(xPartialTick, previousX, currentX) - cameraPosition.x;
      double yPartialTick = partialTick;
      double previousY = entity.yOld;
      double currentY = entity.getY();
      double relativeY = Mth.lerp(yPartialTick, previousY, currentY) - cameraPosition.y;
      double zPartialTick = partialTick;
      double previousZ = entity.zOld;
      double currentZ = entity.getZ();
      double relativeZ = Mth.lerp(zPartialTick, previousZ, currentZ) - cameraPosition.z;
      float rawFadePercent = (this.fadeSetting.getValue());

      float fadeStart = rawFadePercent / 1e+02F;
      float positionPartialTick = partialTick;
      Vec3 interpolatedPosition = entity.getPosition(positionPartialTick);
      double distanceToCamera = cameraPosition.distanceTo(interpolatedPosition);
      float distanceAlpha = (float)(distanceToCamera / this.getEntityRange(entity));
      if (distanceAlpha >= fadeStart) {

         float distanceBeyondFade = distanceAlpha - fadeStart;

//#if MC_1_21_11
         float fadeSpan = 1.0F - fadeStart;
         float fadeProgressValue = fadeSpan <= 0.0F
            ? (distanceBeyondFade > 0.0F ? 1.0F : 0.0F)
            : distanceBeyondFade / fadeSpan;
//#else
         float fadeSpan = 1.0F - fadeStart;
         float fadeProgressValue = fadeSpan <= 0.0F
            ? (distanceBeyondFade > 0.0F ? 1.0F : 0.0F)
            : distanceBeyondFade / fadeSpan;
//#endif

         float fadeProgress = fadeProgressValue;
         distanceAlpha = 1.0F - Mth.clamp(fadeProgress, 0.0F, 1.0F);
      } else {

         distanceAlpha = 1.0F;
      }

      double alphaForVisibility = distanceAlpha;
      if (alphaForVisibility <= 0.01D) {
         return;
      }

      byte renderColorArgb = -1;
      ShaderRegistry.setRenderColor(renderColorArgb);
      RenderUtils.setColorAlpha(distanceAlpha);
      EntityRenderDispatcher dispatcherForExtraction = ClientAccess.mc().getEntityRenderDispatcher();
      float extractPartialTick = partialTick;
      EntityRenderState renderState = dispatcherForExtraction.extractEntity(entity, extractPartialTick);
      EntityRenderDispatcher dispatcherForRenderer = ClientAccess.mc().getEntityRenderDispatcher();
      EntityRenderer entityRenderer = dispatcherForRenderer.getRenderer(renderState);
      Vec3 renderOffset = entityRenderer.getRenderOffset(renderState);
      poseStack.pushPose();
      try {
         double translatedX = relativeX + renderOffset.x;
         double translatedY = relativeY + renderOffset.y;
         double translatedZ = relativeZ + renderOffset.z;
         poseStack.translate(translatedX, translatedY, translatedZ);

         SubmitNodeCollector submitNodes = ShaderRegistry.getSubmitNodes();
         entityRenderer.submit(renderState, poseStack, submitNodes, cameraState);

         ShaderRegistry.finishFeatureRendering();
      } finally {
         poseStack.popPose();
         // The alpha override is global; a failed submit must not leak the
         // faded alpha into every later render call.
         RenderUtils.setColorAlpha(1.0F);
      }
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
//#if MC_1_21_11
//#else
      if (this.isWorldUnavailable()) {
         return;
      }
//#endif
      Optional<Float> minimumAlphaCandidate = this.renderTargets.stream()
         .map(this::getTargetClusterAlpha)
         .min(Comparator.naturalOrder());

      this.minimumClusterAlpha = minimumAlphaCandidate.orElse(1.0F);
   }

   @EventHandler(priority = -1000)
   private void onWorldRender(WorldRenderEvent.Overlay event) {
//#if MC_1_21_11
      if (this.isWorldUnavailable() || ClientAccess.mc().level == null) {
         return;
      }
//#else
      if (this.isWorldUnavailable() || ClientAccess.mc().level == null) {
         return;
      }
//#endif

      EntityCullingOverrides.disableCulling();
      (event.getPoseStack()).pushPose();
      try {
      Supplier nameTagTargetSupplier = NameTagsModule.NAME_TAG_RENDER_TARGET;
      RenderTarget nameTagTarget = (RenderTarget)nameTagTargetSupplier.get();
      ShaderModule.ShaderChoice shader = this.shaderSetting.getValue();
      String shaderId = shader.getId();
      ObjectArrayList<RenderTargetEntry> targetsToClear = this.renderTargets;
      targetsToClear.clear();
      ClientLevel level = ClientAccess.mc().level;
//#if MC_1_21_11
      var gameRenderer = ClientAccess.mc().gameRenderer;
      if (gameRenderer == null || gameRenderer.getMainCamera() == null) {
         return;
      }
//#else
      GameRenderer gameRenderer = ClientAccess.mc().gameRenderer;
      if (gameRenderer == null || gameRenderer.getMainCamera() == null) {
         return;
      }
//#endif
      for (Entity entity : level.entitiesForRendering()) {
         if (this.isShaderTarget(entity)) {
            Vec3 cameraPosition = (ClientAccess.mc().gameRenderer.getMainCamera()).position();
            Vec3 entityPosition = entity.position();
            double negativeDistanceSquared = -cameraPosition.distanceToSqr(entityPosition);
            ObjectArrayList<RenderTargetEntry> targetsForAdd = this.renderTargets;
            ShaderModule.RenderTargetEntry target = new ShaderModule.RenderTargetEntry(entity, negativeDistanceSquared);
            targetsForAdd.add(target);
         }
      }

//#if MC_1_21_11
      this.renderTargets.sort(Comparator.comparingDouble(RenderTargetEntry::negativeDistanceSquared));
//#else
      this.renderTargets.sort(DISTANCE_COMPARATOR);
//#endif
      Boolean handsEnabled = this.handsSetting.getValue();
      if (handsEnabled) {
         Boolean optimizedHands = this.optimizedSetting.getValue();
         if (optimizedHands) {
            this.renderHands(event);
         }
      }

      Boolean nameTagsEnabled = this.nameTagsSetting.getValue();
      if (nameTagsEnabled && nameTagTarget != null) {
         NameTagsModule nameTagsForBlit = nameTagsModule;
         if (nameTagsForBlit != null && nameTagsForBlit.isToggled()) {
            RenderTarget mainRenderTarget = ClientAccess.mc().getMainRenderTarget();
            GpuTextureView mainColorTexture = mainRenderTarget != null ? mainRenderTarget.getColorTextureView() : null;
            if (mainColorTexture != null) {
               //#if MC_26_2
      nameTagTarget.blitAndBlendToTexture(mainColorTexture, ClientAccess.mc().gameRenderer.mainRenderTarget().getDepthTextureView());
      //#else
      nameTagTarget.blitAndBlendToTexture(mainColorTexture);
      //#endif
            }
         }
      }

      ShaderRegistry registryForMainPass = ClientContext.shaderRegistry;
      Runnable mainPass = () -> {
         Boolean callbackNameTagsEnabled = this.nameTagsSetting.getValue();
         if (callbackNameTagsEnabled && nameTagTarget != null) {
            NameTagsModule callbackNameTagsModule = nameTagsModule;
            if (callbackNameTagsModule != null && callbackNameTagsModule.isToggled()) {
               ShaderRegistry.getBufferSource()
                  .setColorArgb(-1);
               RenderUtils.blitToMain(nameTagTarget);
            }
         }

         ObjectArrayList<RenderTargetEntry> targetsForRender = this.renderTargets;
         Consumer<ShaderModule.RenderTargetEntry> renderTarget = targetToRender -> {
            Entity entityToRender = targetToRender.entity();
            this.renderEntity(event, entityToRender);
         };
         targetsForRender.forEach(renderTarget);
         ShaderRegistry.getBufferSource()
            .setColorArgb(-1);
         Boolean callbackOptimizedEnabled = this.optimizedSetting.getValue();
         if (callbackOptimizedEnabled) {
            Boolean callbackHandsEnabled = this.handsSetting.getValue();
            if (callbackHandsEnabled) {
               ClientContext.shaderRegistry.renderingHands = true;
               try {
                  this.renderHands(event);
               } finally {
                  // A leaked flag makes every later hand fill/outline be
                  // skipped and disables cluster alpha for world entities.
                  ClientContext.shaderRegistry.renderingHands = false;
               }
            }
         }
      };
      registryForMainPass.render(shaderId, mainPass);
      Setting<Boolean> separatePassOption = this.optimizedSetting;
      Boolean optimizedPassEnabled = separatePassOption.getValue();
      if (!optimizedPassEnabled) {
         Setting<Boolean> separateHandsOption = this.handsSetting;
         Boolean separateHandsEnabled = separateHandsOption.getValue();
         if (separateHandsEnabled) {
            this.renderHands(event);
            ClientContext.shaderRegistry.renderingHands = true;
            ShaderRegistry registryForHandsPass = ClientContext.shaderRegistry;
            Runnable handsPass = () -> {
               ShaderRegistry.getBufferSource()
                  .setColorArgb(-1);
               this.renderHands(event);
            };
            try {
               registryForHandsPass.render(shaderId, handsPass);
            } finally {
               ClientContext.shaderRegistry.renderingHands = false;
            }
         }
      }

      } finally {
         // Any failure in entity submit / hand rendering must release the
         // pose entry and the EntityCulling mod override before the frame ends.
         PoseStack poseForPop = event.getPoseStack();
         poseForPop.popPose();

         EntityCullingOverrides.restoreCulling();
      }
   }

   public Color blendSettingColors(Setting<Color> firstSetting, Setting<Color> secondSetting) {
      Color firstColorValue = firstSetting.getValue();
      Color secondColor = secondSetting.getValue();
      return this.blendColorsHsb(firstColorValue, secondColor);
   }

   private float getTargetClusterAlpha(ShaderModule.RenderTargetEntry target) {
      Entity entity = target.entity();
      if (entity != null) {
         NoRenderModule noRenderForToggle = noRenderModule;
         if (noRenderForToggle != null && noRenderForToggle.isToggled()) {
            Boolean noClusterEnabled = noRenderForToggle.noClusterSetting.getValue();
            if (noClusterEnabled) {
               Vec3 playerPositionValue = ClientAccess.mc().player.position();
               Vec3 entityPosition = entity.position();
               double distance = playerPositionValue.distanceTo(entityPosition);
               float entityWidth = entity.getBbWidth();
               if (distance <= entityWidth && entity != ClientAccess.mc().player) {
                  float distanceFraction = (float)(distance / entityWidth);
                  float rawClusterAlphaPercent = (noRenderForToggle.clusterAlphaSetting.getValue()).intValue();

                  float clusterAlpha = rawClusterAlphaPercent / 255.0F;

                  return clusterAlpha + distanceFraction * (1.0F - clusterAlpha);
               }
            }
         }
      }

      return 1.0F;
   }

   public Color blendColorsHsb(Color firstColor, Color secondColor) {
      int firstRed = firstColor.getRed();
      int firstGreen = firstColor.getGreen();
      int firstBlue = firstColor.getBlue();
      float[] firstHsb = Color.RGBtoHSB(firstRed, firstGreen, firstBlue, null);
      int secondRed = secondColor.getRed();
      int secondGreen = secondColor.getGreen();
      int secondBlue = secondColor.getBlue();
      float[] secondHsb = Color.RGBtoHSB(secondRed, secondGreen, secondBlue, null);
      float hueDifference = secondHsb[0] - firstHsb[0];
      if (hueDifference > 0.5F) {
         float firstHueToWrap = firstHsb[0];
         firstHsb[0] = firstHueToWrap + 1.0F;
      } else {
         if (hueDifference < -0.5F) {
            float secondHueToWrap = secondHsb[0];
            secondHsb[0] = secondHueToWrap + 1.0F;
         }
      }

      float[] hsbComponents = new float[3];
      float firstHue = firstHsb[0];
      float weightedFirstHue = firstHue * 0.5F;
      float secondHue = secondHsb[0];
      hsbComponents[0] = weightedFirstHue + secondHue * 0.5F;
      float firstSaturation = firstHsb[1];
      float weightedFirstSaturation = firstSaturation * 0.5F;
      float secondSaturation = secondHsb[1];
      hsbComponents[1] = weightedFirstSaturation + secondSaturation * 0.5F;

      float firstBrightness = firstHsb[2];
      float weightedFirstBrightness = firstBrightness * 0.5F;
      float secondBrightness = secondHsb[2];
      hsbComponents[2] = weightedFirstBrightness + secondBrightness * 0.5F;
      float[] blendedHsb = hsbComponents;
      float hueBeforeWrap = blendedHsb[0];
      float offsetHue = hueBeforeWrap + 1.0F;
      blendedHsb[0] = offsetHue % 1.0F;
      float hueForColor = blendedHsb[0];
      float saturationForColor = blendedHsb[1];
      float blendedBrightness = blendedHsb[2];
      float blendedSaturation = saturationForColor;
      float blendedHue = hueForColor;
      Color blendedColor = Color.getHSBColor(blendedHue, blendedSaturation, blendedBrightness);
      float firstAlpha = firstColor.getAlpha();
      float normalizedFirstAlpha = firstAlpha / 255.0F;
      float weightedFirstAlpha = normalizedFirstAlpha * 0.5F;
      float secondAlpha = secondColor.getAlpha();
      float normalizedSecondAlpha = secondAlpha / 255.0F;
      return ColorUtils.withAlpha(
         blendedColor, weightedFirstAlpha + normalizedSecondAlpha * 0.5F
      );
   }

   private void renderHands(WorldRenderEvent event) {
      boolean cameraSleeping;
      Minecraft clientForCameraEntity = ClientAccess.mc();
      if (clientForCameraEntity.getCameraEntity() instanceof LivingEntity cameraEntity) {
         cameraSleeping = cameraEntity.isSleeping();
      } else {
         cameraSleeping = false;
      }
      RenderSystem.backupProjectionMatrix();
      try {
         GpuBufferSlice projectionBuffer = this.getHandProjectionBuffer();
         ProjectionType projectionType = ProjectionType.PERSPECTIVE;
         RenderSystem.setProjectionMatrix(projectionBuffer, projectionType);
         Quaternionf cameraRotation = (ClientAccess.mc().gameRenderer.getMainCamera()).rotation();
         Quaternionf inverseRotationDestination = new Quaternionf();
         Quaternionf inverseCameraRotation = cameraRotation.conjugate(inverseRotationDestination);
         Matrix4f viewMatrix = new Matrix4f();
         viewMatrix.rotation(inverseCameraRotation);
//#if MC_1_21_11
         ClientAccess.mc().gameRenderer.renderItemInHand(event.getPartialTick(), cameraSleeping, viewMatrix);
//#else
         CameraRenderState cameraRenderState =
            ClientAccess.mc().gameRenderer.getGameRenderState().levelRenderState.cameraRenderState;
         // 26.1.2: no sleeping flag in renderItemInHand anymore; the camera render state
         ClientAccess.mc().gameRenderer.renderItemInHand(cameraRenderState, event.getPartialTick(), viewMatrix);
//#endif
      } finally {
         // A throw from item submission must not leave the 3D-HUD perspective
         // matrix installed for the rest of the frame.
         RenderSystem.restoreProjectionMatrix();
      }
   }

   public boolean isShaderTarget(Entity entity) {
      float range = this.getEntityRange(entity);
      AABB entityBoundsValue = entity.getBoundingBox();
      boolean outsideViewOrRange;
      if (RotationManager.isVisible(entityBoundsValue)) {
         outsideViewOrRange = ClientAccess.mc().player.distanceTo(entity) > range;
      } else {
         outsideViewOrRange = true;
      }

      if (entity instanceof Player player) {
         if (player.isDeadOrDying()) {
            return false;
         }
      }

      if (outsideViewOrRange) {
         return false;
      }

      if (EntityUtils.isFirstPersonCameraEntity(entity)) {
         return false;
      }

      boolean detachedView = (ClientAccess.mc().gameRenderer.getMainCamera()).isDetached();
      if (!detachedView) {
         FreecamModule freecamForToggle = freecamModule;
         detachedView = freecamForToggle != null && freecamForToggle.isToggled();
      }

      if (entity instanceof Player) {
         if (detachedView && this.selfSetting.getValue() && entity == ClientAccess.mc().player) {
            return this.playersSetting.getValue();
         }
         return this.playersSetting.getValue() && entity != ClientAccess.mc().player;
      }

      return (entity instanceof ItemEntity && this.itemsSetting.getValue())
         || (entity instanceof ThrownExperienceBottle && this.expSetting.getValue())
         || ((entity instanceof AgeableMob || entity instanceof AbstractFish || entity instanceof Squid)
            && this.animalsSetting.getValue())
         || (entity instanceof Enemy && this.hostilesSetting.getValue())
         || (entity instanceof ThrownEnderpearl && this.pearlsSetting.getValue())
         || (entity instanceof EndCrystal && this.crystalsSetting.getValue())
         || (entity instanceof AbstractMinecart && this.minecartsSetting.getValue());
   }

   private float getEntityRange(Entity entity) {
      if (entity instanceof EndCrystal) {
         return (this.crystalRangeSetting.getValue()).intValue();
      }
      if (entity instanceof ItemEntity) {
         return (this.itemRangeSetting.getValue()).intValue();
      }
      return (this.rangeSetting.getValue()).intValue();
   }

   public static void bindModules(ModuleRegistry registry) {
      nameTagsModule = (NameTagsModule)registry.getModule(
         NameTagsModule.class
      );
      freecamModule = (FreecamModule)registry.getModule(
         FreecamModule.class
      );
      noRenderModule = (NoRenderModule)registry.getModule(
         NoRenderModule.class
      );
   }

   public ShaderModule() {
      super("Shader", "Advanced ESP using shaders.", ModuleCategory.RENDER, new String[0]);
      this.shaderSetting = this.add(new EnumSetting<>(new String("Shader"), ShaderModule.ShaderChoice.SOLID));
      String rangeKey = new String("Range");
      this.rangeSetting = this.add(new NumberSetting<>(rangeKey, 60, 1, 300).withUnit(new String("m")));
      this.fadeSetting = this.add(new NumberSetting<>(new String("Fade"), 100.0F, 25.0F, 100.0F).withUnit(new String("%")));
      this.lineWidthSetting = this.add(new NumberSetting<>(new String("LineWidth"), 1, 0, 10));
      Predicate<Object> fastLinesVisibility = ignored -> this.lineWidthSetting.getValue() > 2;
      this.fastLinesSetting = this.add(new BooleanSetting(new String("FastLines"), false, fastLinesVisibility));
      Predicate<Object> stepVisibility = ignored -> this.shaderSetting.getValue() == ShaderModule.ShaderChoice.GRADIENT;
      this.stepSetting = this.add(new NumberSetting<>(new String("Step"), 0.5F, 0.1F, 2.0F, stepVisibility));
      Predicate<Object> speedVisibility = ignored -> this.shaderSetting.getValue() == ShaderModule.ShaderChoice.GRADIENT;
      this.speedSetting = this.add(new NumberSetting<>(new String("Speed"), 1.0F, 0.1F, 5.0F, speedVisibility));
      Predicate<Object> rainbowSpeedVisibility = ignored -> this.shaderSetting.getValue() == ShaderModule.ShaderChoice.RAINBOW;
      this.rainbowSpeedSetting = this.add(new NumberSetting<>(new String("Speed"), 1.0F, 0.0F, 5.0F, rainbowSpeedVisibility));
      Predicate<Object> lineStrengthVisibility = ignored -> this.shaderSetting.getValue() == ShaderModule.ShaderChoice.RAINBOW;
      this.lineStrengthSetting = this.add(new NumberSetting<>(new String("LineStrength"), 1.0F, 0.0F, 5.0F, lineStrengthVisibility));
      Predicate<Object> fillStrengthVisibility = ignored -> this.shaderSetting.getValue() == ShaderModule.ShaderChoice.RAINBOW;
      this.fillStrengthSetting = this.add(new NumberSetting<>(new String("FillStrength"), 1.0F, 0.0F, 5.0F, fillStrengthVisibility));
      Setting<Boolean> imageRegistered = this.add(new BooleanSetting(new String("Image"), false).markVisibilityDependency());
      this.imageSetting = imageRegistered;
      this.overlayAlphaSetting = this.add(new NumberSetting<>(new String("OverlayAlpha"), 1.0F, 0.0F, 1.0F).dependsOn(imageRegistered));
      Predicate<Object> glowVisibility = ignored -> this.lineWidthSetting.getValue() > 0;
      Setting<Boolean> glowRegistered = this.add(new BooleanSetting(new String("Glow"), false, glowVisibility).markAsGroup().markVisibilityDependency());
      this.glowSetting = glowRegistered;
      this.qualitySetting = this.add(new NumberSetting<>(new String("Quality"), 1, 1, 6).dependsOn(glowRegistered));
      this.weightSetting = this.add(new NumberSetting<>(new String("Weight"), 1.0F, 0.0F, 10.0F).dependsOn(glowRegistered));
      this.innerSetting = this.add(new BooleanSetting(new String("Inner"), true).dependsOn(glowRegistered));
      Setting<Boolean> decoratorRegistered = this.add(new BooleanSetting(new String("Decorator"), false).markAsGroup().markVisibilityDependency());
      this.decoratorSetting = decoratorRegistered;
      this.typeSetting = this.add(new EnumSetting<>(new String("Type"), ShaderModule.TypeChoice.NONE).dependsOn(decoratorRegistered));
      this.radiusSetting = this.add(new NumberSetting<>(new String("Radius"), 5, 1, 20).dependsOn(decoratorRegistered));
      this.alphaSetting = this.add(new NumberSetting<>(new String("Alpha"), 1.0F, 0.0F, 1.0F).dependsOn(decoratorRegistered));
      Setting<Boolean> colorsRegistered = this.add(new BooleanSetting(new String("Colors"), false).markAsGroup().markVisibilityDependency());
      this.smoothSetting = this.add(new BooleanSetting(new String("Smooth"), true).dependsOn(colorsRegistered));
      this.fillSetting = this.add(new ColorSetting(new String("Fill"), new Color(2025691647, true)).dependsOn(colorsRegistered));
      Predicate<Object> fillSecondVisibility = ignored -> this.shaderSetting.getValue() == ShaderModule.ShaderChoice.GRADIENT;
      this.fillSecondSetting = this.add(new ColorSetting(new String("FillSecond"), new Color(1936677274, true), fillSecondVisibility)
         .dependsOn(colorsRegistered));
      this.outlineColorSetting = this.add(new ColorSetting(new String("Outline"), new Color(-4351489, true)).dependsOn(colorsRegistered));
      Predicate<Object> outlineSecondVisibility = ignored -> this.shaderSetting.getValue() == ShaderModule.ShaderChoice.GRADIENT;
      this.outlineSecondSetting = this.add(new ColorSetting(new String("OutlineSecond"), new Color(-8625746, true), outlineSecondVisibility)
         .dependsOn(colorsRegistered));
      Setting<Boolean> targetsRegistered = this.add(new BooleanSetting(new String("Targets"), true).markAsGroup().markVisibilityDependency());
      Setting<Boolean> handsRegistered = this.add(new BooleanSetting(new String("Hands"), true).markVisibilityDependency().dependsOn(targetsRegistered));
      this.handsSetting = handsRegistered;
      this.handFillSetting = this.add(new BooleanSetting(new String("Fill"), true).dependsOn(targetsRegistered, handsRegistered));
      this.outlineSetting = this.add(new BooleanSetting(new String("Outline"), true).dependsOn(targetsRegistered, handsRegistered));
      this.optimizedSetting = this.add(new BooleanSetting(new String("Optimized"), true).dependsOn(targetsRegistered, handsRegistered));
      Setting<Boolean> crystalsRegistered = this.add(new BooleanSetting(new String("Crystals"), false).markVisibilityDependency().dependsOn(targetsRegistered));
      this.crystalsSetting = crystalsRegistered;
      this.crystalRangeSetting = this.add(new NumberSetting<>(new String("Range"), 60, 1, 300).withUnit(new String("m"))
         .dependsOn(targetsRegistered, crystalsRegistered));
      Setting<Boolean> itemsRegistered = this.add(new BooleanSetting(new String("Items"), false).markVisibilityDependency().dependsOn(targetsRegistered));
      this.itemsSetting = itemsRegistered;
      this.itemRangeSetting = this.add(new NumberSetting<>(new String("Range"), 60, 1, 300).withUnit(new String("m"))
         .dependsOn(targetsRegistered, itemsRegistered));
      this.animalsSetting = this.add(new BooleanSetting(new String("Animals"), false).dependsOn(targetsRegistered));
      this.hostilesSetting = this.add(new BooleanSetting(new String("Hostiles"), false).dependsOn(targetsRegistered));
      Setting<Boolean> playersRegistered = this.add(new BooleanSetting(new String("Players"), false).dependsOn(targetsRegistered));
      this.playersSetting = playersRegistered;
      this.selfSetting = this.add(new BooleanSetting(new String("Self"), false).dependsOn(targetsRegistered, playersRegistered));
      this.expSetting = this.add(new BooleanSetting(new String("Exp"), false).dependsOn(targetsRegistered));
      this.pearlsSetting = this.add(new BooleanSetting(new String("Pearls"), false).dependsOn(targetsRegistered));
      this.minecartsSetting = this.add(new BooleanSetting(new String("Minecarts"), false).dependsOn(targetsRegistered));
      this.deadSetting = this.add(new BooleanSetting(new String("Dead"), false).dependsOn(targetsRegistered));
      this.nameTagsSetting = this.add(new BooleanSetting(new String("NameTags"), false).dependsOn(targetsRegistered));

      this.renderTargets = new ObjectArrayList<>(128);

      this.minimumClusterAlpha = 1.0F;
      this.radiusSetting.setConfigName("DecoratorRadius");
      this.alphaSetting.setConfigName("DecoratorAlpha");
      this.handFillSetting.setConfigName("HandsFill");
      this.outlineSetting.setConfigName("HandsOutline");
      this.speedSetting.setConfigName("GradientSpeed");
      this.itemRangeSetting.setConfigName("ItemRange");
      this.crystalRangeSetting.setConfigName("CrystalRange");
      this.fadeSetting.setBoundaryLabel("None", SettingLabelCondition.MAX);
      this.fadeSetting.addVisibilityPredicate(ignored -> this.shaderSetting.getValue() != ShaderModule.ShaderChoice.SOLID);
      this.handFillSetting.addVisibilityPredicate(ignored -> !this.optimizedSetting.getValue());
      this.outlineSetting.addVisibilityPredicate(ignored -> !this.optimizedSetting.getValue());
   }

   private record RenderTargetEntry(Entity entity, double negativeDistanceSquared) {
   }

   public enum ShaderChoice implements NamedEntry {
      SOLID("Solid"),
      RAINBOW("Rainbow"),
      GRADIENT("Gradient"),
      BLOOM("Bloom"),
      CUSTOM("Custom");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      ShaderChoice(String displayName) {
         this.displayName = displayName;
      }

      public String getId() {
         Locale locale = Locale.ROOT;
         return this.displayName.toLowerCase(locale);
      }

   }

   public enum TypeChoice implements NamedEntry {
      NONE("None"),
      DOTS("Dots"),
      GRID("Grid");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      TypeChoice(String displayName) {
         this.displayName = displayName;
      }

   }
}
//#endif
