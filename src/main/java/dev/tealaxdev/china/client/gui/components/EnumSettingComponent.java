package dev.tealaxdev.china.client.gui.components;

import java.awt.Color;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;
import dev.tealaxdev.china.client.audio.FullLiquidSounds;

import dev.tealaxdev.china.client.utils.ClampedInterpolatedFloat;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.utils.ExperimentalFeatures;
import dev.tealaxdev.china.client.gui.components.EnumOptionRow;
import dev.tealaxdev.china.client.config.EnumJsonConverter;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.render.FontRenderer;
import java.util.regex.Matcher;
import dev.tealaxdev.china.client.utils.InterpolatedFloat;
import dev.tealaxdev.china.client.gui.CloseState;
import dev.tealaxdev.china.client.gui.components.SettingComponent;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.modules.client.UIModule;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;

public class EnumSettingComponent<E extends Enum<E> & NamedEntry> extends SettingComponent<E> {
   private final ArrayList<EnumOptionRow<E>> optionRows = new ArrayList<>();
   private final InterpolatedFloat selectionOffsetAnimation = new InterpolatedFloat(
      () -> 2.0F
         * this.getUiModule().animSpeedSetting.getValue(),
      true
   );
   private final ClampedInterpolatedFloat fillAnimation = new ClampedInterpolatedFloat(
      () -> 2.0F
         * UIModule.INSTANCE.animSpeedSetting.getValue(),
      true
   );
   private boolean expanded = false;
   private int componentYOffset;
   private int cachedX;
   private int cachedY;
   private int selectedIndex;
   private final int selectableValueCount;

   private E nextValue() {
      E value = this.setting.getValue();
      return value.getDeclaringClass().cast(EnumJsonConverter.nextValue(value));
   }

   public void setSelectedIndex(int index) {
      this.selectedIndex = index;
   }

   @Override
   public void setYOffset(int yOffset) {
      // Keep the inherited offset in sync too: Panel.render culls children by
      // getYOffset(), and leaving it at 0 disabled that culling entirely.
      this.yOffset = yOffset;
      this.componentYOffset = yOffset;
   }

   @Override
   public int getHeight() {
      if (this.isUnavailable()) {
         InterpolatedFloat selectionAnimation = this.selectionOffsetAnimation;
         float selectionOffset = -this.getBaseHeight();
         selectionAnimation.setValue(selectionOffset);
         return 0;
      } else {
         return this.expanded
            ? this.getBaseHeight()
               + this.selectableValueCount
                  * this.getBaseHeight()
               + 1
            : super.getHeight();
      }
   }

   public EnumSettingComponent(Panel panel, CloseState parentCloseState, EnumSetting<E> setting) {
      super(panel, parentCloseState, setting);
      int rowYOffset = this.getBaseHeight();
      int selectableIndex = 0;

      for (E candidate : this.setting
            .getDefaultValue()
         .getDeclaringClass()
         .getEnumConstants()) {
         if (!ExperimentalFeatures.isEnumConstantHidden(candidate)) {
            this.optionRows
               .add(
                  new EnumOptionRow<>(
                     this,
                     EnumJsonConverter.getName(candidate),
                     rowYOffset,
                     selectableIndex
                  )
               );
            rowYOffset += this.getBaseHeight();
            selectableIndex++;
         }
      }

      this.selectableValueCount = selectableIndex;
   }

   @Override
   public void init() {
      int selectableIndex = EnumJsonConverter.findSelectableIndex(this.setting.getValue());
      this.setSelectedIndex(Math.max(selectableIndex, 0));
   }

   @Override
   public void resetViewState() {
      super.resetViewState();
      this.expanded = false;
   }

   public int getY() {
      return this.cachedY;
   }

   public int getX() {
      return this.cachedX;
   }

   @Override
   public void render(PoseStack poseStack, double mouseX, double mouseY) {
      if (this.isUnavailable()) {
         this.fillAnimation.reset();
         return;
      }

      super.render(poseStack, mouseX, mouseY);
      if (GuiStyle.isFullLiquid()) {
         this.renderFullLiquid(poseStack, mouseX, mouseY);
         return;
      }
      this.fillAnimation
         .setTarget(true);
      if (this.expanded) {
         this.selectionOffsetAnimation
            .setTarget(
               this.selectedIndex
                  * this.getBaseHeight()
            );
         float selectionOffset = this.selectionOffsetAnimation
            .updateAndGet();
         float firstRowY = this.panel
                  .getY()
               + this.componentYOffset
               + this.getBaseHeight()
            - 0.5F;
         GuiDrawUtils.fillRect(
            poseStack,
            this.panel
                  .getX()
               + this.getHorizontalPadding()
               + 1,
            Math.max(selectionOffset + firstRowY, firstRowY),
            this.panel
                  .getX()
               + this.panel
                  .getWidth()
               - (2),
            this.panel
                     .getY()
                  + this.componentYOffset
                  + this.getBaseHeight()
                     * (2)
               + selectionOffset
               - 0.5F,
            GuiStyle.accentFill()
         );
      } else {
         this.selectionOffsetAnimation
            .setTarget(
               -this.getBaseHeight()
            );
      }

      int edgeInset = this.expanded ? 1 : 0;
      float fillWidth = Math.max(
         this.panel
                  .getWidth()
               * this.fillAnimation
                  .updateAndGet()
            - 1.0F,
         2.0F
      );
      GuiDrawUtils.fillRect(
         poseStack,
         this.panel
               .getX()
            + this.getHorizontalPadding()
            + edgeInset,
         this.panel
                  .getY()
               + this.componentYOffset
            + 0.5F
            + edgeInset,
         this.panel
               .getX()
            + fillWidth
            - edgeInset,
         this.panel
                  .getY()
               + this.componentYOffset
               + this.getBaseHeight()
            - 0.5F,
         GuiStyle.accentFill()
      );
      if (this.expanded) {
         this.optionRows
            .forEach(row -> row.render(poseStack, mouseX, mouseY));
         if (UIModule.INSTANCE.lineSetting.getValue()) {
            GuiDrawUtils.drawRectOutline(
               poseStack,
               this.panel
                     .getX()
                  + this.getHorizontalPadding(),
               this.panel
                        .getY()
                     + this.componentYOffset
                  + 0.5F,
               this.panel
                     .getX()
                  + this.panel
                     .getWidth()
                  - (2),
               this.panel
                        .getY()
                     + this.componentYOffset
                     + this.getHeight()
                  - 1.5F,
               GuiStyle.accentFill()
            );
         }
      }

      String settingName = this.setting.getName();
      String valueName = EnumJsonConverter.getName(this.setting.getValue());

      String label = (String.valueOf(settingName) + ": \u0001")
         .replaceFirst("\u0001", Matcher.quoteReplacement(String.valueOf(valueName)));
      this.renderWithTextScroll(
         poseStack,
         label,
         () -> FontRenderer.INSTANCE
            .drawWithShadow(
               poseStack,
               label,
               this.panel
                     .getX()
                  + (4),
               this.panel
                     .getY()
                  + this.getTextYOffset()
                  - this.getHoverAnimationValue()
                  + this.componentYOffset,
               this.getUiModule()
                  .textColorSetting
                  .getValue()
            )
      );
      int rowYOffset = this.getBaseHeight();

      for (EnumOptionRow<E> row : this.optionRows) {
         row.setYOffset(rowYOffset);
         rowYOffset += this.getBaseHeight();
      }
   }

   /** water.wtf DropdownGui mode setting: label left, value pill right. */
   private void renderFullLiquid(PoseStack poseStack, double mouseX, double mouseY) {
      this.fillAnimation.setTarget(true);
      float x = this.panel.getX();
      float y = this.panel.getY() + this.componentYOffset;
      float right = x + this.panel.getWidth() - 8.0F;
      String settingName = this.setting.getName();
      String valueName = EnumJsonConverter.getName(this.setting.getValue());
      FontRenderer.INSTANCE.drawWithShadow(
         poseStack, settingName, x + 8.0F,
         y + this.getTextYOffset() - this.getHoverAnimationValue(), FullLiquidStyle.TEXT_SETTING
      );
      float pillWidth = FontRenderer.INSTANCE.getWidth(valueName) + 12.0F;
      GuiDrawUtils.fillRoundedRect(
         poseStack, right - pillWidth, y + 3.0F, right, y + FullLiquidStyle.ROW_HEIGHT - 3.0F, 6.0F,
         FullLiquidStyle.CONTROL_BG.hashCode()
      );
      FontRenderer.INSTANCE.drawWithShadow(
         poseStack, valueName, right - pillWidth + 6.0F,
         y + this.getTextYOffset() - this.getHoverAnimationValue(), Color.WHITE
      );
      int rowYOffset = this.getBaseHeight();
      for (EnumOptionRow<E> row : this.optionRows) {
         row.setYOffset(rowYOffset);
         rowYOffset += this.getBaseHeight();
      }
      if (this.expanded) {
         this.optionRows.forEach(row -> row.render(poseStack, mouseX, mouseY));
      }
   }

   public boolean isExpanded() {
      return this.expanded;
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      // Compute from the live offsets instead of the last rendered position:
      // a row culled by the panel scroll keeps a stale cachedY and could still
      // swallow clicks aimed at whatever is drawn there now.
      int currentX = this.getPanel().getX();
      int currentY = this.getPanel().getY() + this.componentYOffset;
      return mouseX > currentX
         && mouseX < currentX + this.getPanel().getWidth()
         && mouseY > this.clampYToPanel(currentY)
         && mouseY < this.clampYToPanel(currentY + this.getBaseHeight());
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (this.isUnavailable()) {
         return;
      }

      super.mouseClicked(mouseX, mouseY, button);
      this.optionRows
         .forEach(row -> row.mouseClicked(mouseX, mouseY, button));
      if (this.isMouseOver(mouseX, mouseY)) {
         if (button == 0) {
            E next = this.nextValue();
            this.setting.setValue(next);
            // selectedIndex dropdown'daki secilebilir sirayi tutar; gizli
            // enum sabitleri atlandigi icin eski artim metodu gostergeyi
            // gercek degerden ayiriyordu.
            int index = 0;
            for (E candidate : next.getDeclaringClass().getEnumConstants()) {
               if (candidate == next) {
                  this.selectedIndex = index;
                  break;
               }
               if (!ExperimentalFeatures.isEnumConstantHidden(candidate)) {
                  index++;
               }
            }
         }

         if (button == 1) {
            int selectableIndex = 0;

            for (int enumIndex = 0;
               enumIndex
                  < (
                     (Enum[])(this.setting.getValue())
                        .getDeclaringClass()
                        .getEnumConstants()
                  ).length;
               enumIndex++
            ) {
               Enum candidate = ((Enum[])(this.setting
                     .getValue())
                  .getDeclaringClass()
                  .getEnumConstants())[enumIndex];
               if (candidate == this.setting.getValue()) {
                  this.selectedIndex = selectableIndex;
                  break;
               }

               if (!ExperimentalFeatures.isEnumConstantHidden(candidate)) {
                  selectableIndex++;
               }
            }

            this.expanded = !this.expanded;
            this.getPanel()
               .updateLayout();
         }
         if (GuiStyle.isFullLiquid()) {
            FullLiquidSounds.play(FullLiquidSounds.Sound.CLICK);
         }
      }
   }

   @Override
   public void update(double mouseX, double mouseY) {
      if (this.isUnavailable()) {
         return;
      }

      this.cachedY = this.getPanel()
            .getY()
         + this.componentYOffset;
      this.cachedX = this.getPanel()
         .getX();
   }

}
