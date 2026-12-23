package dev.tealaxdev.china.client.modules.render;

import java.util.function.Predicate;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.HudRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.utils.ClampedInterpolatedFloat;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.settings.SettingLabelCondition;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

public class CrosshairModule extends Module {
   private final Setting<CrosshairMode> modeSetting;
   public final Setting<Boolean> thirdPersonSetting;
   public final Setting<Integer> scaleSetting;
   private final Setting<Integer> shadowSetting;
   private final Setting<Float> amplitudeSetting;
   final Setting<Integer> lengthSetting;
   private final Setting<Integer> gapSetting;
   private final Setting<Integer> widthSetting;
   private final Setting<Boolean> elementsSetting;
   private final Setting<Boolean> topSetting;
   private final Setting<Boolean> centerSetting;
   private final Setting<Boolean> decoratorSetting;
   private final Setting<Color> colorSetting;
   private final ClampedInterpolatedFloat movementAnimation;

   @EventHandler(priority = -200)
   private void onRenderHud(HudRenderEvent.Unconditional event) {
      if (this.modeSetting.getValue() != CrosshairMode.CUSTOM) return;
      // Vanilla hides the crosshair in screens; the custom one should follow.
      if (ClientAccess.mc().screen != null) return;
      boolean debugCrosshairEnabled = false;
      if (this.isWorldUnavailable() || ClientAccess.mc().options.hideGui || debugCrosshairEnabled) {
         return;
      }
      GameRenderer gameRenderer = ClientAccess.mc().gameRenderer;
      if (gameRenderer == null || gameRenderer.getMainCamera() == null) {
         return;
      }
      Camera camera = gameRenderer.getMainCamera();
      if (camera.isDetached()) {
         Setting<Boolean> thirdPerson = this.thirdPersonSetting;
         if (!(thirdPerson.getValue())) {
            return;
         }
      }
      Setting<Integer> gapSetting = this.gapSetting;
      float gap = (gapSetting.getValue()).intValue();
      Setting<Float> amplitudeCheck = this.amplitudeSetting;
      if (!amplitudeCheck.isAtMinimum()) {
         ClampedInterpolatedFloat targetAnimation = this.movementAnimation;
         Vec2 movement = ClientAccess.mc().player.input.moveVector;
         boolean moving = movement.lengthSquared() > 0.0F;
         if (!moving) {
            Input keys = ClientAccess.mc().player.input.keyPresses;
            moving = keys.jump();
         }
         targetAnimation.setTarget(moving);
         float movementAmplitude = this.amplitudeSetting.getValue();
         ClampedInterpolatedFloat currentAnimation = this.movementAnimation;
         gap += movementAmplitude * currentAnimation.updateAndGet();
      }
      var window = ClientAccess.mc().getWindow();
      if (window == null) {
         return;
      }
      float guiScale = window.getGuiScale();
      if (guiScale <= 0.0F || window.getScreenWidth() <= 0 || window.getScreenHeight() <= 0) {
         return;
      }
      (event.getPoseStack()).pushPose();
      try {
         PoseStack scalePose = event.getPoseStack();
         float scaleX = 1.0F / guiScale;
         float scaleY = 1.0F / guiScale;
         float scaleZ = 1.0F / guiScale;
         scalePose.scale(scaleX, scaleY, scaleZ);
         Setting<Integer> shadowCheck = this.shadowSetting;
         if (!shadowCheck.isAtMinimum()) {
            PoseStack shadowPose = event.getPoseStack();
            shadowPose.pushPose();
            try {
               float shadowX = (this.shadowSetting.getValue()).intValue();
               float shadowY = (this.shadowSetting.getValue()).intValue();
               shadowPose.translate(shadowX, shadowY, 0.0F);
               PoseStack shadowDrawPose = event.getPoseStack();
               float shadowLength = (this.lengthSetting.getValue()).intValue();
               Setting<Integer> shadowWidthSetting = this.widthSetting;
               Integer shadowWidthValue = shadowWidthSetting.getValue();
               float shadowWidth = shadowWidthValue.intValue();
               float shadowHalfWidth = shadowWidth / 2.0F;
               Setting<Color> shadowColorSetting = this.colorSetting;
               Color shadowBaseColor = shadowColorSetting.getValue();
               Color shadowColor = ColorUtils.darken(shadowBaseColor, 0.25F);
               this.drawCrosshair(shadowDrawPose, shadowLength, shadowHalfWidth, gap, shadowColor);
            } finally {
               shadowPose.popPose();
            }
         }
         PoseStack crosshairPose = event.getPoseStack();
         Setting<Integer> lengthSetting = this.lengthSetting;
         Integer lengthValue = lengthSetting.getValue();
         float length = lengthValue.intValue();
         Setting<Integer> widthSetting = this.widthSetting;
         Integer widthValue = widthSetting.getValue();
         float width = widthValue.intValue();
         float halfWidth = width / 2.0F;
         Setting<Color> colorSetting = this.colorSetting;
         Color color = colorSetting.getValue();
         this.drawCrosshair(crosshairPose, length, halfWidth, gap, color);
      } finally {
         event.getPoseStack().popPose();
      }
   }

   private void drawCrosshair(PoseStack pose, float length, float halfWidth, float gap, Color color) {
      var window = ClientAccess.mc().getWindow();
      if (window == null) {
         return;
      }
      int screenWidth = window.getScreenWidth();
      int centerX = screenWidth / 2;
      int screenHeight = window.getScreenHeight();
      if (screenWidth <= 0 || screenHeight <= 0) {
         return;
      }
      int centerY = screenHeight / 2;
      double fractionalWidth = halfWidth;
      if (Math.ceil(fractionalWidth) - halfWidth != 0.0) {
         gap += 0.5F;
      } else {
         centerX--;
         centerY++;
      }
      Setting<Boolean> center = this.centerSetting;
      if (center.getValue()) {
         GuiDrawUtils.fillRect(pose, centerX - halfWidth, centerY - halfWidth, centerX + halfWidth, centerY + halfWidth, color);
      }
      if (length != 0.0F) {
         Setting<Boolean> top = this.topSetting;
         if (top.getValue()) {
            GuiDrawUtils.fillRect(pose, centerX - halfWidth, centerY - gap - length, centerX + halfWidth, centerY - gap, color);
         }
         GuiDrawUtils.fillRect(pose, centerX + gap, centerY - halfWidth, centerX + gap + length, centerY + halfWidth, color);
         GuiDrawUtils.fillRect(pose, centerX - gap - length, centerY - halfWidth, centerX - gap, centerY + halfWidth, color);
         GuiDrawUtils.fillRect(pose, centerX - halfWidth, centerY + gap, centerX + halfWidth, centerY + gap + length, color);
      }
      if (this.decoratorSetting.getValue()) {
         this.drawDecorator(pose, centerX, centerY, gap + length + 3.0F,
            Math.max(1.0F, Math.round(halfWidth)), color);
      }
   }

   private void drawDecorator(PoseStack pose, int centerX, int centerY, float radius, float thickness, Color color) {
      float arm = 4.0F;
      for (int signX = -1; signX <= 1; signX += 2) {
         for (int signY = -1; signY <= 1; signY += 2) {
            float cornerX = centerX + signX * radius;
            float cornerY = centerY + signY * radius;
            float endX = cornerX - signX * arm;
            float endY = cornerY - signY * arm;
            GuiDrawUtils.fillRect(pose, Math.min(cornerX, endX), cornerY,
               Math.max(cornerX, endX), cornerY + thickness, color);
            GuiDrawUtils.fillRect(pose, cornerX, Math.min(cornerY, endY),
               cornerX + thickness, Math.max(cornerY, endY), color);
         }
      }
   }

   public CrosshairModule() {
      super("Crosshair", "Allows you to customize your crosshair.", ModuleCategory.RENDER, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", CrosshairMode.CUSTOM));
      this.thirdPersonSetting = this.add(new BooleanSetting("ThirdPerson", true));
      this.scaleSetting = this.add(new NumberSetting<>("Scale", 2, 1, 4, ignored -> this.modeSetting.getValue() == CrosshairMode.VANILLA));
      this.shadowSetting = this.add(new NumberSetting<>("Shadow", 1, 0, 3, ignored -> this.modeSetting.getValue() == CrosshairMode.CUSTOM));
      this.amplitudeSetting = this.add(new NumberSetting<>("Amplitude", 2.0F, 0.0F, 8.0F, ignored -> this.modeSetting.getValue() == CrosshairMode.CUSTOM));
      this.lengthSetting = this.add(new NumberSetting<>("Length", 2, 0, 16, ignored -> this.modeSetting.getValue() == CrosshairMode.CUSTOM));
      Predicate<Object> gapVisibility = ignored -> !this.lengthSetting.isAtMinimum();
      this.gapSetting = this.add(new NumberSetting<>("Gap", 2, 0, 16, gapVisibility));
      this.widthSetting = this.add(new NumberSetting<>("Width", 1, 1, 5, ignored -> this.modeSetting.getValue() == CrosshairMode.CUSTOM));
      this.elementsSetting = this.add(new BooleanSetting("Elements", false, ignored -> this.modeSetting.getValue() == CrosshairMode.CUSTOM).markAsGroup().markVisibilityDependency());
      this.topSetting = this.add(new BooleanSetting("Top", true).dependsOn(this.elementsSetting));
      this.centerSetting = this.add(new BooleanSetting("Center", true).dependsOn(this.elementsSetting));
      this.decoratorSetting = this.add(new BooleanSetting("Decorator", false).dependsOn(this.elementsSetting));
      this.colorSetting = this.add(new ColorSetting("Color", new Color(-2828, true)).dependsOn(this.elementsSetting));

      this.movementAnimation = new ClampedInterpolatedFloat(
         2.0F, true
      );
      Setting<Float> amplitudeLabel = this.amplitudeSetting;
      SettingLabelCondition minimumLabel = SettingLabelCondition.MIN;
      amplitudeLabel.setBoundaryLabel("None", minimumLabel);
      this.shadowSetting.setBoundaryLabel("None", SettingLabelCondition.MIN);
      this.lengthSetting.setBoundaryLabel("None", SettingLabelCondition.MIN);
      this.setDrawn(false);
   }

   @Override
   public void fromJson(JsonElement json) {
      JsonObject object = json.getAsJsonObject();
      JsonObject settings = object.getAsJsonObject("settings");
      if (settings != null && !settings.has("Mode") && settings.has("Vanilla")) {
         JsonObject migrated = object.deepCopy();
         migrated.getAsJsonObject("settings").addProperty("Mode", settings.get("Vanilla").getAsBoolean() ? "Vanilla" : "Custom");
         super.fromJson(migrated);
      } else {
         super.fromJson(json);
      }
   }

   public enum CrosshairMode implements NamedEntry {
      VANILLA("Vanilla"), CUSTOM("Custom");
      private final String name;
      CrosshairMode(String name) { this.name = name; }
      @Override public String getName() { return this.name; }
   }

   public boolean shouldHideVanillaCrosshair() {
      return this.isToggled() && this.modeSetting.getValue() == CrosshairMode.CUSTOM;
   }
}
