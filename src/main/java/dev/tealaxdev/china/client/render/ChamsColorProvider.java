package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.managers.SocialRegistry;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.client.ColorsModule;
import dev.tealaxdev.china.client.modules.render.ChamsModule;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public interface ChamsColorProvider extends ClientAccess {
   Color TRANSPARENT_COLOR = ColorsBinding.createTransparentColor();

   default void applyColorOverride(Color[] colors, Color overrideColor) {
      Color outlineColor = colors[0];
      Color overrideOutline = ColorUtils.withAlpha(
         overrideColor, outlineColor.getAlpha()
      );
      Color fillColor = colors[1];
      EntityChamsRenderer.setColors(
         overrideOutline, ColorUtils.withAlpha(overrideColor, fillColor.getAlpha())
      );
   }

   default void renderEntity(
      ChamsModule module, Entity entity, PoseStack matrices
   ) {
      Color[] colors = this.getColors(module);
      Setting<Boolean> fadeSetting = module.fadeSetting;
      Boolean fadeEnabled = fadeSetting.getValue();
      if (fadeEnabled) {
         float distanceFade = module.getDistanceFade(entity);
         Color[] fadedColors = new Color[2];
         Color outlineColor = colors[0];
         Color outlineAlphaSource = colors[0];
         fadedColors[0] = ColorUtils.withAlpha(
            outlineColor, (int)(distanceFade * outlineAlphaSource.getAlpha())
         );
         Color fillColor = colors[1];
         Color fillAlphaSource = colors[1];
         fadedColors[1] = ColorUtils.withAlpha(
            fillColor, (int)(distanceFade * fillAlphaSource.getAlpha())
         );
         colors = fadedColors;
      }

      EntityChamsRenderer.setColors(colors[0], colors[1]);
      Setting<Boolean> friendsSetting = module.friendsSetting;
      Boolean friendsEnabled = friendsSetting.getValue();
      if (friendsEnabled && entity instanceof Player socialPlayer) {
         Player friendPlayer = socialPlayer;
         SocialRegistry friendRegistry = ClientContext.socialRegistry;
         // The registry lookup can still be null before module binding runs;
         // rendering the chams without the friend/enemy tint is the safe path.
         ColorsModule colorsModule = ColorsBinding.getModule();
         if (colorsModule != null && friendRegistry.isFriendPlayer(friendPlayer)) {
            Setting<Color> friendColorSetting = colorsModule.friendColorSetting;
            Color friendColor = friendColorSetting.getValue();
            this.applyColorOverride(colors, friendColor);
         }

         SocialRegistry enemyRegistrySnapshot = ClientContext.socialRegistry;
         Player enemyPlayer = socialPlayer;
         if (colorsModule != null && enemyRegistrySnapshot.isEnemyPlayer(enemyPlayer)) {
            Setting<Color> enemyColorSetting = colorsModule.enemyColorSetting;
            Color enemyColor = enemyColorSetting.getValue();
            this.applyColorOverride(colors, enemyColor);
         }
      }

      Player animatedPlayer = entity instanceof Player player ? player : null;
      boolean staticAnimation = animatedPlayer != null && module.usesStaticPlayerAnimation();
      float savedSpeedOld = 0.0F;
      float savedSpeed = 0.0F;
      float savedPosition = 0.0F;
      if (staticAnimation) {
         savedSpeedOld = animatedPlayer.walkAnimation.speedOld;
         savedSpeed = animatedPlayer.walkAnimation.speed;
         savedPosition = animatedPlayer.walkAnimation.position;
         animatedPlayer.walkAnimation.speedOld = 0.0F;
         animatedPlayer.walkAnimation.speed = 0.0F;
         animatedPlayer.walkAnimation.position = 0.0F;
      }

      try {
         EntityChamsRenderer.renderEntity(matrices, entity);
      } finally {
         // The walk animation belongs to the real player entity: leaving it
         // zeroed freezes the entity's normal animation for the rest of the
         // frame (or longer when nothing re-updates it).
         if (staticAnimation) {
            animatedPlayer.walkAnimation.speedOld = savedSpeedOld;
            animatedPlayer.walkAnimation.speed = savedSpeed;
            animatedPlayer.walkAnimation.position = savedPosition;
         }
      }
   }

   default Color[] getColors(ChamsModule module) {
      Color[] colors = new Color[2];
      Setting<Color> outlineSetting = module.outlineSetting;
      colors[0] = outlineSetting.getValue();
      Setting<Color> fillSetting = module.fillSetting;
      colors[1] = fillSetting.getValue();
      return colors;
   }

   default boolean isEnabled() {
      return false;
   }

   static void bindModuleRegistry(ModuleRegistry registry) {
      ColorsBinding.module = (ColorsModule)registry.getModule(ColorsModule.class);
   }

   final class ColorsBinding {
      private static ColorsModule module = (ColorsModule)ClientContext.getModule(ColorsModule.class);

      private static ColorsModule getModule() {
         ColorsModule resolved = module;
         if (resolved == null) {
            resolved = (ColorsModule)ClientContext.getModule(ColorsModule.class);
            module = resolved;
         }
         return resolved;
      }

      private ColorsBinding() {
      }

      private static Color createTransparentColor() {
         return new Color(0, 0, 0, 0);
      }
   }

}
