package dev.tealaxdev.china.client.modules.render;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.mixin.MultiPlayerGameModeAccessor;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.utils.world.BlockBreakTracker;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.render.WorldBoxRenderer;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.utils.world.BlockBreakEntry;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.math.MathUtils;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BreakHighlightModule extends Module {
   private static final Color DEFAULT_FILL = new Color(140, 100, 255, 70);
   private static final Color DEFAULT_OUTLINE = new Color(180, 150, 255, 220);
   private final Setting<Double> rangeSetting;
   private final Setting<Boolean> friendsSetting;
   private final Setting<Boolean> enemyColorSetting;
   private final Setting<ColorMode> colorModeSetting;
   private final Setting<Color> fillSetting;
   private final Setting<Color> outlineSetting;

   @Override
   public void onEnable() {
      // The old defaults were effectively invisible (fill alpha 16, outline
      // alpha 0); migrate that exact legacy pair once the module is enabled.
      if (this.fillSetting.getValue().getAlpha() <= 16
         && this.outlineSetting.getValue().getAlpha() == 0) {
         this.fillSetting.setValue(DEFAULT_FILL);
         this.outlineSetting.setValue(DEFAULT_OUTLINE);
      }
   }

   private AABB scaleBoxFromCenter(AABB box, float progress) {
      float scale = Mth.clamp(progress, 0.0F, 1.0F);
      double signedWidth = box.getXsize();
      double width = Math.abs(signedWidth);
      double height = Math.abs(box.getYsize());
      double depth = Math.abs(box.getZsize());
      Vec3 center = box.getCenter();
      return new AABB(
         center.subtract(scale * width / 2.0D, scale * height / 2.0D, scale * depth / 2.0D),
         center.add(scale * width / 2.0D, scale * height / 2.0D, scale * depth / 2.0D)
      );
   }

   private Color applyColorMode(Color base, Color partner, BlockPos position, boolean outline) {
      ColorMode mode = this.colorModeSetting.getValue();
      return switch (mode) {
         case STATIC -> base;
         case RAINBOW -> {
            // Offset the hue by block position so neighbouring blocks are
            // distinguishable instead of one flat rainbow.
            int offset = position.hashCode() * 20 + (outline ? 180 : 0);
            yield ColorUtils.rainbow(offset, 0.65F, 1.0F, base.getAlpha());
         }
         case GRADIENT -> {
            // The two configured colors are the gradient endpoints; the phase
            // slowly scrolls so the gradient is visible on a static block too.
            float phase = Mth.frac(
               (position.getX() + position.getY() * 0.5F + position.getZ() * 0.25F) * 0.08F
                  + (float)(System.currentTimeMillis() % 4000L) / 4000.0F
            );
            yield ColorUtils.blend(base, partner, phase);
         }
      };
   }

   @EventHandler
   private void onWorldRender(WorldRenderEvent.Main event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      BlockBreakTracker trackerSnapshot = ClientContext.blockBreakTracker;
      if (trackerSnapshot == null) {
         return;
      }
      for (BlockBreakEntry entry : trackerSnapshot.getEntries()) {
         BlockPos positionForDistance = entry.getPosition();
         double distance = MathUtils.distanceToBlockCenter(positionForDistance);
         Setting<Double> rangeSetting = this.rangeSetting;
         Double range = rangeSetting.getValue();
         if (distance > range) {
            continue;
         }
         AABB boxForVisibility = new AABB(entry.getPosition());
         if (!RotationManager.isVisible(boxForVisibility)) {
            continue;
         }
         BlockPos positionForMining = entry.getPosition();
         if (!WorldUtils.canMineBlock(positionForMining)) {
            continue;
         }
         Color fillColor = this.fillSetting.getValue();
         Color outlineColor = this.outlineSetting.getValue();
         ClientLevel stateLevel = ClientAccess.mc().level;
         BlockPos shapeStatePosition = entry.getPosition();
         BlockState blockState = stateLevel.getBlockState(shapeStatePosition);
         ClientLevel shapeLevel = ClientAccess.mc().level;
         BlockPos shapePosition = entry.getPosition();
         VoxelShape shape = blockState.getShape(shapeLevel, shapePosition);
         float partialTickSnapshot = event.getPartialTick();
         float progress = entry.getInterpolatedProgress(partialTickSnapshot);
         Entity breaker = entry.getEntity();
         AABB localBounds;
         if (shape.isEmpty()) {
            localBounds = new AABB(0.0, 0.0, 0.0, 1.0D, 1.0D, 1.0D);
         } else {
            localBounds = shape.bounds();
         }
         AABB box = this.scaleBoxFromCenter(localBounds, progress);
         BlockPos offsetPosition = entry.getPosition();
         box = box.move(offsetPosition);
         if (breaker instanceof Player player) {
            SocialRegistry registrySnapshot = ClientContext.socialRegistry;
            GameProfile profile = player.getGameProfile();
            String playerNameSnapshot = profile.name();
            Color socialColor = registrySnapshot != null
               ? registrySnapshot.getColor(playerNameSnapshot, null)
               : null;
            Setting<Boolean> friendsSetting = this.friendsSetting;
            Boolean renderFriends = friendsSetting.getValue();
            if (!renderFriends) {
               SocialRegistry friendRegistry = ClientContext.socialRegistry;
               if (friendRegistry != null && friendRegistry.isFriendPlayer(player)) {
                  continue;
               }
            }
            if (socialColor != null) {
               SocialRegistry enemyRegistrySnapshot = ClientContext.socialRegistry;
               GameProfile enemyProfile = player.getGameProfile();
               String enemyNameSnapshot = enemyProfile.name();
               if (enemyRegistrySnapshot != null
                  && (!enemyRegistrySnapshot.isEnemyName(enemyNameSnapshot)
                     || this.enemyColorSetting.getValue())) {
                  Color configuredFill = this.fillSetting.getValue();
                  fillColor = ColorUtils.withAlpha(
                     socialColor, configuredFill.getAlpha()
                  );
                  Color configuredOutline = this.outlineSetting.getValue();
                  outlineColor = ColorUtils.withAlpha(
                     socialColor, configuredOutline.getAlpha()
                  );
               }
            }
         }
         PoseStack fillPoseStack = event.getPoseStack();
         Color modeFillColor = this.applyColorMode(fillColor, outlineColor, entry.getPosition(), false);
         Color modeOutlineColor = this.applyColorMode(outlineColor, fillColor, entry.getPosition(), true);
         WorldBoxRenderer.fillBox(fillPoseStack, box, modeFillColor);
         PoseStack outlinePoseStack = event.getPoseStack();
         // Keep the full block visible from the first packet; the fill above
         // still grows with the mining progress.
         AABB fullBox = localBounds.move(offsetPosition);
         WorldBoxRenderer.outlineBox(outlinePoseStack, fullBox, modeOutlineColor, 1.0F);
         WorldBoxRenderer.outlineBox(outlinePoseStack, box, modeOutlineColor, 1.0F);

          String breakerName = null;
          Entity breakerEntity = entry.getEntity();
          if (breakerEntity instanceof Player breakerPlayer) {
             breakerName = breakerPlayer.getGameProfile().name();
          } else if (breakerEntity != null) {
             breakerName = breakerEntity.getName().getString();
          }
          if (breakerName != null && !breakerName.isEmpty()) {
             Camera camera = ClientAccess.mc().getEntityRenderDispatcher().camera;
             Vec3 cameraPosition = camera.position();
             Vec3 blockCenter = entry.getPosition().getCenter();
             PoseStack namePose = event.getPoseStack();
             namePose.pushPose();
             try {
                namePose.translate(blockCenter.x - cameraPosition.x, blockCenter.y - cameraPosition.y + 0.5D, blockCenter.z - cameraPosition.z);
                namePose.mulPose(camera.rotation());
                namePose.scale(0.025F, -0.025F, 0.025F);
                float nameWidth = FontRenderer.INSTANCE.getWidth(breakerName);
                FontRenderer.INSTANCE.drawWithShadow(namePose, net.minecraft.network.chat.Component.literal(breakerName), -nameWidth / 2.0F, 0.0F, Color.WHITE.getRGB());
             } finally {
                namePose.popPose();
             }
          }
      }

       MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
       if (gameMode != null) {
          MultiPlayerGameModeAccessor accessor = (MultiPlayerGameModeAccessor) gameMode;
           BlockPos miningPos = accessor.cnclient$getDestroyBlockPos();
           float miningProgress = accessor.cnclient$getDestroyProgress();
          if (miningPos != null && miningProgress > 0.0F) {
             Color fillColor = this.fillSetting.getValue();
             Color outlineColor = this.outlineSetting.getValue();
             AABB miningBox = new AABB(miningPos);
             WorldBoxRenderer.fillBox(event.getPoseStack(), miningBox, fillColor);
             WorldBoxRenderer.outlineBox(event.getPoseStack(), miningBox, outlineColor, 1.0F);
             String localName = ClientAccess.mc().player.getName().getString();
             Camera localCamera = ClientAccess.mc().getEntityRenderDispatcher().camera;
             Vec3 localCamPos = localCamera.position();
             Vec3 localBlockCenter = miningPos.getCenter();
             PoseStack localPose = event.getPoseStack();
             localPose.pushPose();
             try {
                localPose.translate(localBlockCenter.x - localCamPos.x, localBlockCenter.y - localCamPos.y + 0.5D, localBlockCenter.z - localCamPos.z);
                localPose.mulPose(localCamera.rotation());
                localPose.scale(0.025F, -0.025F, 0.025F);
                float localNameWidth = FontRenderer.INSTANCE.getWidth(localName);
                FontRenderer.INSTANCE.drawWithShadow(localPose, net.minecraft.network.chat.Component.literal(localName), -localNameWidth / 2.0F, 0.0F, Color.WHITE.getRGB());
             } finally {
                localPose.popPose();
             }
          }
       }
   }

   public BreakHighlightModule() {
      super("BreakHighlight", "Highlights the blocks that are being broken.", ModuleCategory.RENDER, new String[0]);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 10.0D, 1.0D, 25.0D).withUnit("m"));
      this.friendsSetting = this.add(new BooleanSetting("Friends", true));
      this.enemyColorSetting = this.add(new BooleanSetting("EnemyColor", true));
      this.colorModeSetting = this.add(new EnumSetting<>("ColorMode", ColorMode.STATIC));
      this.fillSetting = this.add(new ColorSetting("Fill", DEFAULT_FILL));
      this.outlineSetting = this.add(new ColorSetting("Outline", DEFAULT_OUTLINE));
   }

   public enum ColorMode implements NamedEntry {
      STATIC("Static"), RAINBOW("Rainbow"), GRADIENT("Gradient");

      private final String name;

      ColorMode(String name) {
         this.name = name;
      }

      @Override
      public String getName() {
         return this.name;
      }
   }
}
