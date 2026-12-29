package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;
import dev.tealaxdev.china.client.audio.FullLiquidSounds;

import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.utils.InterpolatedFloat;
import dev.tealaxdev.china.client.gui.CloseState;
import dev.tealaxdev.china.client.gui.components.RegistrySetSettingComponent;
import dev.tealaxdev.china.client.gui.components.ComponentFlag;
import dev.tealaxdev.china.client.gui.components.SettingComponent;
import dev.tealaxdev.china.client.config.ModulePresetCodec;
import dev.tealaxdev.china.client.gui.components.EnumSettingComponent;
import dev.tealaxdev.china.client.utils.FloatAnimation;
import dev.tealaxdev.china.client.utils.ClampedInterpolatedFloat;
import dev.tealaxdev.china.client.gui.components.ColorSettingComponent;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.gui.GuiElement;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.gui.components.AbstractComponent;
import dev.tealaxdev.china.client.gui.ScissorStack;
import dev.tealaxdev.china.client.gui.components.NumericSettingComponent;
import dev.tealaxdev.china.client.gui.components.StringSettingComponent;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.PermanentModule;
import dev.tealaxdev.china.client.modules.client.FontsModule;
import dev.tealaxdev.china.client.modules.client.UIModule;
import dev.tealaxdev.china.client.settings.RegistrySetSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.resources.Identifier;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.Nullable;

public class ModuleComponent extends AbstractComponent implements CloseState {
   public final ArrayList<GuiElement> children = new ArrayList<>();
   public final InterpolatedFloat heightAnimation = new InterpolatedFloat(
      () -> this.getUiModule().animSpeedSetting.getValue()
         * 2.0F,
      true
   );
   private final ClampedInterpolatedFloat enabledAnimation = new ClampedInterpolatedFloat(
      () -> 2.0F
         * UIModule.INSTANCE.animSpeedSetting.getValue(),
      true
   );
   private final FloatAnimation searchHighlightAnimation = new FloatAnimation();
   protected final Module module;
   private int searchHighlightCycle = 0;
   private boolean copyShortcutHovered;
   private boolean requestedOpen;
   public float animatedHeight;
   private float fullLiquidEnabled;
   private boolean fullLiquidEnabledInit;
   private float fullLiquidHeight;
   private boolean fullLiquidHeightInit;
   private static final Identifier FUTURE_GEAR_TEXTURE = Identifier.fromNamespaceAndPath("cnclient", "textures/gui_gear.png");
   private final ClampedInterpolatedFloat gearRotationAnimation = new ClampedInterpolatedFloat(
      () -> 2.0F * UIModule.INSTANCE.animSpeedSetting.getValue(),
      true
   );

   @Override
   public void setYOffset(int yOffset) {
      this.yOffset = yOffset;
      int childY = this.yOffset
         + this.getBaseHeight();
      if (this.requestedOpen) {
         for (GuiElement child : this.children) {
            child.setYOffset(childY);
            childY += child.getHeight();
         }
      }
   }

   @Override
   public int getHeight() {
      return (int)this.animatedHeight;
   }

   @Override
   public int getBaseHeight() {
      return GuiStyle.isFullLiquid() ? FullLiquidStyle.ROW_HEIGHT + FullLiquidStyle.ROW_GAP : super.getBaseHeight();
   }

   @Override
   public float getTextYOffset() {
      return GuiStyle.isFullLiquid()
         ? (FullLiquidStyle.ROW_HEIGHT - FontRenderer.INSTANCE.getHeight() + 1) / 2.0F
         : super.getTextYOffset();
   }

   public void setOpen(boolean open) {
      this.requestedOpen = open;
   }

   public void startSearchHighlight() {
      this.searchHighlightAnimation
         .setValue(
            0.0F
         );
      this.searchHighlightAnimation
         .setTarget(
            1.0F,
            150L
         );
      this.searchHighlightCycle = 1;
   }

   public Module getModule() {
      return this.module;
   }

   private String getDisplayName() {
      String name = this.module.getName();
      if (this.module.getCategory() == ModuleCategory.HUD && name.startsWith("Info") && name.length() > 4
         && Character.isUpperCase(name.charAt(4))) {
         return name.substring(4);
      }
      return name;
   }

   @Override
   public void keyPressed(int keyCode) {
      this.handleCopyShortcut(keyCode);
      this.children
         .forEach(child -> child.keyPressed(keyCode));
   }

   public void toggleOpen() {
      this.setOpen(
         !this.requestedOpen
      );
      if (this.requestedOpen
         && !ClientContext.getClickGui()
            .openModuleComponents
            .contains(this)) {
         ClientContext.getClickGui()
            .openModuleComponents
            .add(this);
      }

      this.panel
         .updateLayout();
   }

   private int calculateTargetHeight() {
      int height = this.getBaseHeight();
      if (this.requestedOpen) {
         for (GuiElement child : this.children) {
            height += child.getHeight();
         }
      }

      return height;
   }

   private void handleCopyShortcut(int keyCode) {
      // copyShortcutHovered is only refreshed while the row renders; a row
      // hidden by the search filter keeps its stale value, so check the
      // filter again before copying its preset.
      if (this.copyShortcutHovered
         && this.panel.isChildVisible(this)
         && KeyUtils.isControlDown()
         && keyCode
            == 67) {
         ModulePresetCodec codec = ClientContext.configurationManager
            .getModulePresetCodec();
         String encodedModule = codec.encode(this.module);
         ClientAccess.mc().keyboardHandler.setClipboard(encodedModule);
      }
   }

   public ModuleComponent(Module module, Panel panel, int yOffset) {
      super(panel, yOffset);
      this.module = module;
      int childY = this.yOffset
         + this.getBaseHeight();

      for (Object entry : module.getSettings()) {
         Setting<?> setting = (Setting<?>)entry;
         SettingComponent<?> component = this.createSettingComponent(panel, setting);
         if (component != null) {
            component.setYOffset(childY);
            component.addFlags(new ComponentFlag[]{ComponentFlag.PADDING_SHIFT});
            this.children.add(component);
            // Same spacing rule as setYOffset(): invisible settings have
            // height 0, and the fixed 11px step left every row below them
            // misaligned until the first layout pass.
            childY += component.getHeight();
         }
      }

      if (!(module instanceof HudWidgetModule) && !(module instanceof PermanentModule)) {
         this.children.add(new KeybindComponent(childY, this));
      }

      this.heightAnimation
         .setValue(
            this.calculateTargetHeight()
         );
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      }
      if (other == null || this.getClass() != other.getClass()) {
         return false;
      }
      ModuleComponent component = (ModuleComponent)other;
      return Objects.equals(this.module, component.module);
   }

   @Override
   public int hashCode() {
      return Objects.hashCode(this.module);
   }

   @Override
   public void init() {
      for (GuiElement child : this.children) {
         child.init();
      }
   }

   @Override
   public void resetViewState() {
      this.requestedOpen = false;
      this.searchHighlightCycle = 0;
      this.heightAnimation.setValue(this.getBaseHeight());
      this.gearRotationAnimation.setValue(0.0F);
      for (GuiElement child : this.children) {
         child.resetViewState();
      }
   }

   @Override
   public boolean isClosed() {
      return !(this.animatedHeight > this.getBaseHeight() + 1) && !this.requestedOpen;
   }

   private float getModuleNameX() {
      if (GuiStyle.isExeter()) {
         return this.panel.getX()
            + (this.panel.getWidth() - FontRenderer.INSTANCE.getWidth(this.getDisplayName())) / 2.0F;
      }
      return this.panel.getX() + 3.0F;
   }

   private void renderExeterRow(PoseStack poseStack, float enabledProgress) {
      float rowX = this.panel.getX();
      float rowY = this.panel.getY() + this.yOffset;
      float rowRight = rowX + this.panel.getWidth();
      float top = rowY + 0.5F;
      float bottom = rowY + this.getBaseHeight() - 0.5F;
      float hover = this.getHoverAnimationValue();
      if (hover > 0.01F) {
         GuiDrawUtils.fillRect(
            poseStack,
            rowX + 1.0F,
            top,
            rowRight - 1.0F,
            bottom,
            ColorUtils.toArgb(GuiStyle.EXETER_HOVER, hover)
         );
      }
      if (enabledProgress > 0.01F) {
         float fillWidth = (this.panel.getWidth() - 2.0F) * enabledProgress;
         GuiDrawUtils.fillRect(
            poseStack,
            rowX + 1.0F,
            top,
            rowX + 1.0F + fillWidth,
            bottom,
            ColorUtils.toArgb(GuiStyle.EXETER_ACTIVE, Math.min(1.0F, enabledProgress))
         );
         GuiDrawUtils.fillRect(
            poseStack,
            rowX + 1.0F,
            top,
            rowX + 1.0F + 2.0F * enabledProgress,
            bottom,
            GuiStyle.EXETER_ACCENT
         );
      }
   }

   private void renderFutureRow(PoseStack poseStack, float enabledProgress) {
      float rowX = this.panel.getX();
      float rowY = this.panel.getY() + this.yOffset;
      float rowRight = rowX + this.panel.getWidth();
      float hover = this.getHoverAnimationValue();
      if (this.panel.getChildren().indexOf(this) > 0) {
         GuiDrawUtils.fillRect(
            poseStack,
            rowX + 2.0F,
            rowY,
            rowRight - 2.0F,
            rowY + 1.0F,
            ColorUtils.toArgb(GuiStyle.FUTURE_ACCENT, 110.0F / 255.0F)
         );
      }
      float inset = 2.0F;
      if (enabledProgress > 0.01F) {
         float cardRight = rowX + inset + (this.panel.getWidth() - inset * 2.0F) * enabledProgress;
         GuiDrawUtils.fillRect(
            poseStack,
            rowX + inset,
            rowY + 1.0F,
            cardRight,
            rowY + this.getBaseHeight() - 1.0F,
            ColorUtils.toArgb(GuiStyle.FUTURE_ACTIVE, Math.min(1.0F, enabledProgress) * 0.9F)
         );
         GuiDrawUtils.fillRect(
            poseStack,
            rowX + inset,
            rowY + 2.0F,
            cardRight,
            rowY + 3.0F,
            ColorUtils.toArgb(GuiStyle.FUTURE_ACCENT, Math.min(1.0F, enabledProgress) * 0.75F)
         );
         GuiDrawUtils.fillRect(
            poseStack,
            rowX + inset,
            rowY + this.getBaseHeight() - 2.0F,
            cardRight,
            rowY + this.getBaseHeight() - 1.0F,
            ColorUtils.toArgb(GuiStyle.FUTURE_ACCENT, Math.min(1.0F, enabledProgress) * 0.75F)
         );
      }
      if (hover > 0.01F) {
         GuiDrawUtils.fillRect(
            poseStack,
            rowX + inset,
            rowY + 1.0F,
            rowRight - inset,
            rowY + this.getBaseHeight() - 1.0F,
            ColorUtils.toArgb(Color.WHITE, hover * (30.0F / 255.0F))
         );
         for (int layer = 0; layer < 2; layer++) {
            float alpha = hover * ((45.0F - layer * 14.0F) / 255.0F);
            GuiDrawUtils.fillRect(
               poseStack,
               rowX + inset + layer,
               rowY + 1.0F + layer,
               rowRight - inset - layer,
               rowY + 2.0F + layer,
               ColorUtils.toArgb(GuiStyle.FUTURE_ACCENT, alpha)
            );
            GuiDrawUtils.fillRect(
               poseStack,
               rowX + inset + layer,
               rowY + this.getBaseHeight() - 2.0F - layer,
               rowRight - inset - layer,
               rowY + this.getBaseHeight() - 1.0F - layer,
               ColorUtils.toArgb(GuiStyle.FUTURE_ACCENT, alpha)
            );
         }
      }
   }

   private void renderButtonBackground(PoseStack poseStack, float enabledProgress) {
      if (this.getUiModule().elementGradientSetting.getValue()
         )
       {
         Color buttonColor = this.getUiModule()
            .buttonSetting
            .getValue();
         buttonColor = ColorUtils.withAlpha(
            buttonColor,
            buttonColor.getAlpha()
               / 255.0F
               * 0.1F
         );
         GuiDrawUtils.fillVerticalGradient(
            poseStack,
            this.panel
                  .getX()
               + 1,
            this.panel
                     .getY()
                  + this.yOffset
               + 0.5F,
            (
                  this.panel
                        .getWidth()
                     - (2)
               )
               * enabledProgress,
            this.getBaseHeight()
               - 0.5F,
            ColorUtils.toArgb(buttonColor, buttonColor.getAlpha()),
            ColorUtils.toArgb(buttonColor, 0)
         );
      } else {
         float right = this.panel
                  .getX()
               + this.panel
                  .getWidth()
            - 1.0F;
         GuiDrawUtils.fillRect(
            poseStack,
            Math.min(
               this.panel
                        .getX()
                     + 1
                  + this.panel
                        .getWidth()
                     * enabledProgress,
               right
            ),
            this.panel
                     .getY()
                  + this.yOffset
               + 0.5F,
            right,
            this.panel
                     .getY()
                  + this.yOffset
                  + this.getBaseHeight()
               - 0.5F,
            this.getUiModule().buttonSetting.getValue()
         );
      }
   }

   @Nullable
   private SettingComponent<?> createSettingComponent(
      Panel panel, Setting<?> setting
   ) {
      return switch (setting) {
         case RegistrySetSetting<?> value -> new RegistrySetSettingComponent<>(panel, this, value);
         case dev.tealaxdev.china.client.settings.BooleanSetting value -> new BooleanSettingComponent(panel, this, value);
         case dev.tealaxdev.china.client.settings.NumberSetting<?> value -> new NumericSettingComponent<>(panel, this, value);
         case dev.tealaxdev.china.client.settings.ColorSetting value -> new ColorSettingComponent(panel, this, value);
         case dev.tealaxdev.china.client.settings.StringSetting value -> new StringSettingComponent(panel, this, value);
         case dev.tealaxdev.china.client.settings.EnumSetting<?> value -> new EnumSettingComponent<>(panel, this, value);
         case dev.tealaxdev.china.client.settings.IdentifierSetting value -> new SoundSettingComponent(panel, this, value);
         case dev.tealaxdev.china.client.settings.KeybindSetting value -> new KeybindSettingComponent(panel, this, value);
         default -> null;
      };
   }

   @Override
   public void render(PoseStack poseStack, double mouseX, double mouseY) {
      super.render(poseStack, mouseX, mouseY);
      boolean gradientEnabled = this.getUiModule()
         .elementGradientSetting
         .getValue();
      float enabledProgress;
      if (GuiStyle.isFullLiquid()) {
         float target = this.module.isToggled() || this.module instanceof UIModule ? 1.0F : 0.0F;
         if (!this.fullLiquidEnabledInit) {
            this.fullLiquidEnabled = target;
            this.fullLiquidEnabledInit = true;
         } else {
            this.fullLiquidEnabled = FullLiquidStyle.approach(this.fullLiquidEnabled, target);
         }
         enabledProgress = this.fullLiquidEnabled;
      } else {
         this.enabledAnimation
            .setTarget(this.module.isToggled());
         if (this.module instanceof UIModule) {
            this.enabledAnimation
               .setValue(true);
         }
         enabledProgress = this.enabledAnimation
            .updateAndGet();
      }
      float hoverOffset = this.getHoverAnimationValue();
      int baseHeight = this.getBaseHeight();
      if (GuiStyle.isFullLiquid()) {
         this.renderFullLiquidRow(poseStack, enabledProgress);
      } else if (GuiStyle.isExeter()) {
         this.renderExeterRow(poseStack, enabledProgress);
      } else if (GuiStyle.isFuturePlus()) {
         this.renderFutureRow(poseStack, enabledProgress);
      } else {
         if (this.module.isToggled()
            || enabledProgress > 0.01D) {
            GuiDrawUtils.fillRect(
               poseStack,
               this.panel
                     .getX()
                  + 1.0F,
               this.panel
                        .getY()
                     + this.yOffset
                  + 0.5F,
               this.panel
                     .getX()
                  + (
                        this.panel
                              .getWidth()
                           - 1.0F
                     )
                     * enabledProgress,
               this.panel
                        .getY()
                     + this.yOffset
                     + baseHeight
                  - 0.5F,
               this.getUiModule().enabledSetting.getValue()
            );
         }

         if (gradientEnabled) {
            this.renderButtonBackground(poseStack, 1.0F);
         } else if (enabledProgress
            < 1.0F) {
            this.renderButtonBackground(poseStack, enabledProgress);
         }
      }

      if (this.searchHighlightCycle > 0) {
         float highlightProgress = this.searchHighlightAnimation
            .getValue();
         GuiDrawUtils.fillRect(
            poseStack,
            this.panel
                  .getX()
               + 1.0F,
            this.panel
                     .getY()
                  + this.yOffset
               + 0.5F,
            this.panel
                     .getX()
                  + this.panel
                     .getWidth()
               - 1.0F,
            this.panel
                     .getY()
                  + this.yOffset
                  + baseHeight
               - 0.5F,
            ColorUtils.packArgb(
               1.0F,
               0.0F,
               0.0F,
               highlightProgress
            )
         );
         if (highlightProgress
               == 1.0F
            || highlightProgress == 0.0F) {
            this.searchHighlightAnimation
               .setTarget(
                  (
                        highlightProgress
                           + 1.0F
                     )
                     % 2.0F,
                  150L
               );
         }

         if (highlightProgress == 0.0F) {
            this.searchHighlightCycle = (
                  this.searchHighlightCycle + 1
               )
               % 4;
         }
      }

      if (GuiStyle.isFullLiquid()) {
         FontRenderer.INSTANCE.drawWithShadow(
            poseStack,
            this.getDisplayName(),
            this.panel.getX() + 9.0F + hoverOffset * 1.5F,
            this.panel.getY() + this.getTextYOffset() + this.yOffset,
            FullLiquidStyle.lerp(FullLiquidStyle.TEXT_OFF, FullLiquidStyle.TEXT_ON, Math.min(1.0F, enabledProgress))
         );
      } else {
         FontRenderer.INSTANCE
            .drawWithShadow(
               poseStack,
               this.getDisplayName(),
               this.getModuleNameX(),
               this.panel
                     .getY()
                  + this.getTextYOffset()
                  - hoverOffset
                  + this.yOffset,
               this.module.isToggled()
                  ? this.getUiModule()
                     .enabledColorSetting
                     .getValue()
                  : this.getUiModule().textColorSetting.getValue()
            );
      }
      if (!this.children.isEmpty()
         && (GuiStyle.isFullLiquid() || GuiStyle.isFuturePlus() || this.getUiModule().gearSetting.getValue())) {
         if (GuiStyle.isFuturePlus()) {
            this.renderFutureGear(poseStack, baseHeight);
         }
         String expandIndicator = this.requestedOpen
            ? (GuiStyle.isFullLiquid() ? "v" : GuiStyle.isFuturePlus() ? "" : "-")
            : (GuiStyle.isFullLiquid() ? ">" : GuiStyle.isFuturePlus() ? "" : "+");
         FontRenderer.INSTANCE
            .drawWithShadow(
               poseStack,
               expandIndicator,
               this.panel
                        .getX()
                     + this.panel
                        .getWidth()
                     - (GuiStyle.isFullLiquid() ? 14 : 4)
                  - FontRenderer.INSTANCE
                     .getWidth(expandIndicator),
               this.panel
                     .getY()
                  + this.getTextYOffset()
                  + this.yOffset,
               GuiStyle.isFullLiquid()
                  ? FullLiquidStyle.TEXT_CHEVRON
                  : this.getUiModule().textColorSetting.getValue()
            );
      }

      MutableComponent statusText = Component.empty();
      if (this.module.isWip()) {
         statusText.append("beta ");
      }

      if (this.getUiModule().bindsSetting.getValue()
         && this.module
               .getKeybind()
               .code()
            != -1) {
         String bindingName = this.module
            .getKeybind()
            .getDisplayName();
         statusText.append("[").append(bindingName.toUpperCase(Locale.ROOT)).append("]");
      }

      if (!GuiStyle.isFullLiquid() && !statusText.getSiblings().isEmpty()) {
         float statusScale = FontsModule.INSTANCE.isToggled()
            ? 0.65F
            : 0.5F;
         float statusYOffset = FontsModule.INSTANCE.isToggled()
            ? 0.0F
            : 1.0F;
         FontRenderer.INSTANCE
            .drawWithShadow(
               poseStack,
               statusText,
               this.getModuleNameX()
                  + FontRenderer.INSTANCE
                     .getWidth(
                        this.getDisplayName()
                     )
                  + 3.0F,
               this.panel
                     .getY()
                  + this.getTextYOffset()
                  - hoverOffset
                  + this.yOffset
                  + statusYOffset,
               statusScale,
               this.getUiModule().textColorSetting.getValue()
            );
      }

      if (GuiStyle.isFullLiquid()
         && this.getUiModule().bindsSetting.getValue()
         && this.module.getKeybind().code() != -1) {
         String bindLabel = this.module.getKeybind().getDisplayName().toUpperCase(Locale.ROOT);
         float bindWidth = FontRenderer.INSTANCE.getWidth(bindLabel) * 0.65F + 6.0F;
         float bindX = this.panel.getX() + this.panel.getWidth() - 24.0F - bindWidth;
         float bindY = this.panel.getY() + this.yOffset + 5.0F;
         GuiDrawUtils.fillRoundedRect(
            poseStack, bindX, bindY, bindX + bindWidth, bindY + 10.0F, 3.0F,
            FullLiquidStyle.BIND_BG.hashCode()
         );
         FontRenderer.INSTANCE.drawWithShadow(
            poseStack, bindLabel, bindX + 3.0F,
            bindY + (10.0F - FontRenderer.INSTANCE.getHeight() * 0.65F) / 2.0F,
            0.65F, FullLiquidStyle.BIND_TEXT
         );
      }

      poseStack.pushPose();
      if (this.animatedHeight > baseHeight
         || this.requestedOpen) {
         GuiDrawUtils.flush();
         ScissorStack.pushIntersection(
            this.panel
               .getX(),
            this.panel
                  .getY()
               + this.yOffset
               + baseHeight,
            this.panel
                  .getWidth()
               - 1,
            (int)this.animatedHeight - baseHeight
         );

         try {
            for (GuiElement child : this.children) {
               child.render(poseStack, mouseX, mouseY);
            }
         } finally {
            GuiDrawUtils.flush();
            ScissorStack.pop();
         }
      }

      poseStack.popPose();
      if (this.getUiModule().descriptionsSetting.getValue()
         && this.isMouseOver(mouseX, mouseY)) {
         ClientContext.getClickGui()
            .setTooltipText(
               this.module.getDescription()
            );
      }
   }

   /** Future+ gear row icon: always shown, rotates 90 degrees right when open. */
   private void renderFutureGear(PoseStack poseStack, int baseHeight) {
      float size = Math.min(8.0F, baseHeight - 3.0F);
      if (size < 4.0F) {
         return;
      }
      int pixels = Math.max(4, Math.round(size));
      float centerX = this.panel.getX() + this.panel.getWidth() - 5.0F - pixels / 2.0F;
      float centerY = this.panel.getY() + this.yOffset + baseHeight / 2.0F;
      float rotation = this.gearRotationAnimation.getValue() * 90.0F;
      Color tint = this.module.isToggled()
         ? this.getUiModule().enabledColorSetting.getValue()
         : this.getUiModule().textColorSetting.getValue();
      poseStack.pushPose();
      poseStack.translate(centerX, centerY, 0.0F);
      poseStack.mulPose(Axis.ZP.rotationDegrees(rotation));
      // The vanilla buffer source path (drawTexture + endBatch) does not paint
      // during the GUI pass, so draw through the mod's own textured mesh path.
      GuiDrawUtils.drawTextureNow(
         poseStack, FUTURE_GEAR_TEXTURE,
         -(pixels / 2), -(pixels / 2), pixels, pixels, tint.getRGB()
      );
      poseStack.popPose();
   }

   /** water.wtf DropdownGui module row: accent pill, hover veil, text 8px. */
   private void renderFullLiquidRow(PoseStack poseStack, float enabledProgress) {
      float rowX = this.panel.getX();
      float rowY = this.panel.getY() + this.yOffset;
      float rowWidth = this.panel.getWidth();
      float on = Math.max(0.0F, Math.min(1.0F, enabledProgress));
      if (on > 0.01F) {
         GuiDrawUtils.fillRoundedRect(
            poseStack, rowX + 3.0F, rowY, rowX + rowWidth - 3.0F, rowY + FullLiquidStyle.ROW_HEIGHT,
            4.0F, FullLiquidStyle.argb(GuiStyle.accentSolid(), on)
         );
      }
      float hover = this.getHoverAnimationValue();
      if (hover > 0.01F) {
         GuiDrawUtils.fillRoundedRect(
            poseStack, rowX + 3.0F, rowY, rowX + rowWidth - 3.0F, rowY + FullLiquidStyle.ROW_HEIGHT,
            4.0F, FullLiquidStyle.argb(FullLiquidStyle.ROW_HOVER, hover)
         );
      }
   }

   @Override
   public boolean isOpen() {
      return this.requestedOpen;
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      super.mouseClicked(mouseX, mouseY, button);
      net.minecraft.client.gui.components.EditBox searchBox = ClientContext.getClickGui().getSearchBox();
      if (this.isMouseOver(mouseX, mouseY)
         && searchBox != null
         && !searchBox.getValue().isEmpty()) {
         this.startSearchHighlight();
      }

      if (this.isMouseOver(mouseX, mouseY)
         && button == 0
         && this.isLeftClickEligible()) {
         this.module
            .toggle();
         if (GuiStyle.isFullLiquid()) {
            FullLiquidSounds.play(this.module.isToggled() ? FullLiquidSounds.Sound.TOGGLE_ON : FullLiquidSounds.Sound.TOGGLE_OFF);
         }
      }

      if (this.isMouseOver(mouseX, mouseY) && button == 1) {
         this.toggleOpen();
         if (GuiStyle.isFullLiquid()) {
            FullLiquidSounds.play(FullLiquidSounds.Sound.CLICK);
         }
      }

      // During the closing height animation the rows are still drawn, but
      // once requestedOpen is false they must not keep receiving clicks at
      // their stale offsets (they could overlap rows of the next module).
      if (this.requestedOpen) {
         this.children
            .forEach(child -> child.mouseClicked(mouseX, mouseY, button));
      }
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      return mouseX
            > this.panel
               .getX()
         && mouseX
            < this.panel
                  .getX()
               + this.panel
                  .getWidth()
         && mouseY
            > this.clampYToPanel(
               this.panel
                     .getY()
                  + this.yOffset
            )
         && mouseY
            < this.clampYToPanel(
               this.panel
                     .getY()
                  + this.getBaseHeight()
                  + this.yOffset
            );
   }

   @Override
   public void update(double mouseX, double mouseY) {
      if (FontRenderer.INSTANCE
         .isFontLoading()) {
         this.heightAnimation
            .setValue(
               this.calculateTargetHeight()
            );
      } else {
         this.heightAnimation
            .setTarget(
               this.calculateTargetHeight()
            );
      }

      int targetHeight = this.calculateTargetHeight();
      if (GuiStyle.isFullLiquid()) {
         if (!this.fullLiquidHeightInit) {
            this.fullLiquidHeight = this.getBaseHeight();
            this.fullLiquidHeightInit = true;
         }
         this.fullLiquidHeight = FullLiquidStyle.approach(this.fullLiquidHeight, targetHeight);
         this.animatedHeight = this.fullLiquidHeight;
      } else {
         this.animatedHeight = this.heightAnimation
            .updateAndGet();
      }
      this.gearRotationAnimation.setTarget(this.requestedOpen);
      this.gearRotationAnimation.updateAndGet();
      this.copyShortcutHovered = super.isMouseOver(
         mouseX, mouseY
      );
      if (this.requestedOpen) {
         this.children
            .forEach(child -> child.update(mouseX, mouseY));
      }
   }

   @Override
   public void charTyped(char character) {
      this.children
         .forEach(child -> child.charTyped(character));
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
      if (!this.requestedOpen) {
         return false;
      }

      for (GuiElement child : this.children) {
         if (child.mouseScrolled(mouseX, mouseY, amount)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void mouseReleased(double mouseX, double mouseY, int button) {
      this.children
         .forEach(child -> child.mouseReleased(mouseX, mouseY, button));
   }

}
