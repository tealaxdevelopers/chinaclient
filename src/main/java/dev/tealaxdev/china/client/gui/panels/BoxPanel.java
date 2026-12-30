package dev.tealaxdev.china.client.gui.panels;

import dev.tealaxdev.china.client.CNClient;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.NamedFeature;
import dev.tealaxdev.china.client.audio.FullLiquidSounds;
import dev.tealaxdev.china.client.audio.SoundClip;
import dev.tealaxdev.china.client.gui.CursorType;
import dev.tealaxdev.china.client.gui.FullLiquidStyle;
import dev.tealaxdev.china.client.gui.GuiElement;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.gui.ScissorStack;
import dev.tealaxdev.china.client.gui.components.ModuleComponent;
import dev.tealaxdev.china.client.gui.components.SettingComponent;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.gui.screens.ClickGuiScreen;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.PermanentModule;
import dev.tealaxdev.china.client.modules.client.UIModule;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.render.GuiScaleUtils;
import dev.tealaxdev.china.client.render.LiquidGlassRenderer;
import dev.tealaxdev.china.client.render.TextUtils;
import dev.tealaxdev.china.client.utils.ClampedInterpolatedFloat;
import dev.tealaxdev.china.client.utils.FloatAnimation;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.util.Mth;

/**
 * Very experimental "Box" UI shape: one centered window with the categories
 * on the left and the modules of the selected category on the right, two
 * modules per row.
 *
 * It sits in the normal panel list, so the liquid glass pass, the blur pass
 * and the aero pass draw it like any other panel. It works with the normal
 * styles (solid, current colors) and with the Full Liquid style (rounded glass
 * card, water.wtf look). Colors and the other UI settings are shared with the
 * normal panels.
 *
 * Right-click a module to open its settings inside the box.
 */
public class BoxPanel extends Panel {
   private static final int MAX_BOX_WIDTH = 320;
   private static final int MAX_BOX_HEIGHT = 210;
   private static final int PADDING = 5;
   private static final int SIDEBAR_GAP = 4;
   private static final int COLUMN_GAP = 3;
   private static final int ROW_GAP = 1;
   private static final Color EXPERIMENTAL_BADGE_COLOR = new Color(255, 214, 92, 255);

   private final Map<Module, FloatAnimation> hoverAnimations = new HashMap<>();
   private final Map<Module, ClampedInterpolatedFloat> enabledAnimations = new HashMap<>();

   private int boxWidth = MAX_BOX_WIDTH;
   private int boxHeight = MAX_BOX_HEIGHT;
   private int sidebarWidth = 72;
   private int sideLeft;
   private int sideTop;
   private int sideRight;
   private int sideBottom;
   private int rowHeight;
   private int rowStep;
   private int gridX;
   private int gridY;
   private int gridRight;
   private int gridBottom;
   private int gridHeight;
   private int cellWidth;
   private int scrollOffset;
   private ModuleCategory selectedCategory = ModuleCategory.COMBAT;
   private Module lastHoveredModule;
   private ModuleCategory lastHoveredCategory;
   private Module settingsModule;
   private ModuleComponent settingsHolder;
   private SettingsProxyPanel settingsProxy;
   private int settingsScroll;
   private int settingsTop;

   public BoxPanel() {
      super(CNClient.NAME);
   }

   @Override
   public int getWidth() {
      return this.boxWidth;
   }

   @Override
   public int getHeight() {
      return this.boxHeight;
   }

   @Override
   public void init() {
      this.updateLayout();
      super.init();
   }

   @Override
   public void resetViewState() {
      super.resetViewState();
      this.scrollOffset = 0;
      this.lastHoveredModule = null;
      this.lastHoveredCategory = null;
      this.closeSettings();
   }

   private void openSettings(Module module) {
      this.closeSettings();
      this.settingsModule = module;
      this.settingsProxy = new SettingsProxyPanel(this);
      this.settingsHolder = new ModuleComponent(module, this.settingsProxy, 0);
      this.settingsHolder.setOpen(true);
      this.settingsHolder.init();
      this.settingsScroll = 0;
      this.updateLayout();
   }

   private void closeSettings() {
      if (this.settingsHolder != null) {
         for (GuiElement child : this.settingsHolder.children) {
            if (child instanceof SettingComponent<?> settingComponent && settingComponent.editing) {
               settingComponent.editing = false;
            }
         }
         if (ClientContext.clickGui != null && ClientContext.clickGui.getEditingSetting() != null) {
            ClientContext.clickGui.getEditingSetting().editing = false;
            ClientContext.clickGui.setEditingSetting(null);
         }
         this.settingsHolder.resetViewState();
      }
      this.settingsModule = null;
      this.settingsHolder = null;
      this.settingsProxy = null;
      this.settingsScroll = 0;
   }

   private int settingsContentHeight() {
      if (this.settingsHolder == null) {
         return 0;
      }
      int height = 0;
      for (GuiElement child : this.settingsHolder.children) {
         height += child.getHeight();
      }
      return height;
   }

   /** Places the box in the center of the screen. */
   public void centerOnScreen() {
      float screenWidth = GuiScaleUtils.getScaledWidth();
      float screenHeight = GuiScaleUtils.getScaledHeight();
      this.setX(Math.max(0, Math.round((screenWidth - this.boxWidth) / 2.0F)));
      this.setY(Math.max(0, Math.round((screenHeight - this.boxHeight) / 2.0F)));
   }

   private static float cornerRadiusFor(float width, float height) {
      if (!UIModule.INSTANCE.isLiquidGlassActive()) {
         return 0.0F;
      }
      float radius = GuiStyle.isFullLiquid()
         ? FullLiquidStyle.CORNER_RADIUS
         : LiquidGlassRenderer.CORNER_RADIUS;
      return Math.min(radius, Math.min(width, height) * 0.5F);
   }

   private static int drawnRowHeight(int baseHeight) {
      return GuiStyle.isFullLiquid() ? FullLiquidStyle.ROW_HEIGHT : baseHeight;
   }

   private static int rowStepFor(int baseHeight) {
      return GuiStyle.isFullLiquid()
         ? FullLiquidStyle.ROW_HEIGHT + FullLiquidStyle.ROW_GAP
         : baseHeight + ROW_GAP;
   }

   private static float textRowOffset(int rowHeight, int baseHeight) {
      if (!GuiStyle.isFullLiquid()) {
         return (baseHeight - FontRenderer.INSTANCE.getHeight() + 1) / 2.0F;
      }
      return (FullLiquidStyle.ROW_HEIGHT - FontRenderer.INSTANCE.getHeight() + 1) / 2.0F;
   }

   private static EditBox getSearchBox() {
      ClickGuiScreen clickGui = ClientContext.clickGui;
      return clickGui == null ? null : clickGui.getSearchBox();
   }

   private boolean isSearching() {
      EditBox searchBox = getSearchBox();
      return searchBox != null && !searchBox.getValue().isEmpty();
   }

   private List<Module> getVisibleModules() {
      EditBox searchBox = getSearchBox();
      String rawSearch = searchBox == null ? "" : searchBox.getValue();
      String searchValue = TextUtils.normalizeKeyboardLayout(rawSearch);
      boolean searching = !searchValue.isEmpty();
      List<Module> modules = new ArrayList<>();
      List<Module> registry = (List<Module>)ClientContext.moduleRegistry.getRegistry();
      for (Module module : registry) {
         if (module.getCategory() == ModuleCategory.HUD) {
            continue;
         }
         if (searching) {
            if (matchesSearch(module, searchValue)) {
               modules.add(module);
            }
         } else if (module.getCategory() == this.selectedCategory) {
            modules.add(module);
         }
      }
      modules.sort(Comparator.comparing(NamedFeature::getName));
      return modules;
   }

   private static boolean matchesSearch(Module module, String searchValue) {
      if (TextUtils.containsIgnoreCase(module.getName(), searchValue)) {
         return true;
      }
      for (String alias : module.getAliases()) {
         if (TextUtils.containsIgnoreCase(alias, searchValue)) {
            return true;
         }
      }
      return false;
   }

   @Override
   public void updateLayout() {
      float screenWidth = GuiScaleUtils.getScaledWidth();
      float screenHeight = GuiScaleUtils.getScaledHeight();
      int headerHeight = this.getHeaderHeight();
      this.boxWidth = Math.max(180, Math.min(MAX_BOX_WIDTH, (int)screenWidth - 16));
      this.boxHeight = Math.max(110, Math.min(MAX_BOX_HEIGHT, (int)screenHeight - 24));
      this.sidebarWidth = Mth.clamp(this.boxWidth / 4, 52, 78);
      float expansion = this.getExpansionValue();
      float visualHeight = headerHeight + (this.boxHeight - headerHeight) * expansion;
      float cardBottom = this.y + Math.max(visualHeight, headerHeight);
      float cornerRadius = cornerRadiusFor(this.boxWidth, Math.max(headerHeight, visualHeight));
      int contentTop = this.y + headerHeight;
      int contentBottom = (int)(cardBottom - cornerRadius);
      this.sideLeft = this.x + PADDING;
      this.sideTop = contentTop + PADDING;
      this.sideRight = this.sideLeft + this.sidebarWidth;
      this.sideBottom = contentBottom - PADDING;
      int baseHeight = this.getBaseHeight();
      this.rowHeight = drawnRowHeight(baseHeight);
      this.rowStep = rowStepFor(baseHeight);
      this.gridX = this.sideRight + SIDEBAR_GAP;
      this.gridRight = this.x + this.boxWidth - PADDING;
      this.gridY = this.sideTop;
      this.gridBottom = this.sideBottom;
      this.gridHeight = Math.max(0, this.gridBottom - this.gridY);
      this.cellWidth = Math.max(20, (this.gridRight - this.gridX - COLUMN_GAP) / 2);
      int rows = (this.getVisibleModules().size() + 1) / 2;
      int contentHeight = rows * this.rowStep;
      int maxScroll = Math.max(0, contentHeight - this.gridHeight);
      this.scrollOffset = Mth.clamp(this.scrollOffset, 0, maxScroll);
      this.settingsTop = this.gridY + this.rowHeight;
      if (this.settingsHolder != null) {
         int settingsBaseHeight = this.settingsHolder.getBaseHeight();
         int available = Math.max(0, this.gridBottom - this.settingsTop);
         int settingsMaxScroll = Math.max(0, this.settingsContentHeight() - available);
         this.settingsScroll = Mth.clamp(this.settingsScroll, 0, settingsMaxScroll);
         int cursor = settingsBaseHeight;
         for (GuiElement child : this.settingsHolder.children) {
            child.setYOffset(cursor - this.settingsScroll);
            cursor += child.getHeight();
         }
      }
   }

   private void playHoverSound() {
      UIModule ui = this.getUiModule();
      if (!ui.hoverSetting.getValue()) {
         return;
      }
      if (GuiStyle.isFullLiquid()) {
         FullLiquidSounds.play(FullLiquidSounds.Sound.HOVER);
         return;
      }
      SoundClip hoverSound = ClientContext.soundManager.getSound(ui.hoverSoundSetting.getValue());
      if (hoverSound != null) {
         hoverSound.play(ui.hoverVolumeSetting.getValue());
      }
   }

   private void playClickSound() {
      UIModule ui = this.getUiModule();
      if (GuiStyle.isFullLiquid()) {
         FullLiquidSounds.play(FullLiquidSounds.Sound.CLICK);
         return;
      }
      if (!ui.leftClickSetting.getValue()) {
         return;
      }
      SoundClip clickSound = ClientContext.soundManager.getSound(ui.leftClickSoundSetting.getValue());
      if (clickSound != null) {
         clickSound.play(ui.leftClickVolumeSetting.getValue());
      }
   }

   @Override
   public void render(PoseStack poseStack, double mouseX, double mouseY) {
      this.expansionAnimation.setTarget(this.expanded ? 1.0F : 0.0F);
      float expansionValue = this.expansionAnimation.updateAndGet();
      this.updateLayout();
      UIModule ui = this.getUiModule();
      boolean fullLiquid = GuiStyle.isFullLiquid();
      boolean glassCorners = ui.isLiquidGlassActive();
      int headerHeight = this.getHeaderHeight();
      float visualHeight = headerHeight + (this.boxHeight - headerHeight) * expansionValue;
      float cardBottom = this.y + Math.max(visualHeight, headerHeight);
      float cornerRadius = cornerRadiusFor(this.boxWidth, Math.max(headerHeight, visualHeight));
      boolean hasBody = expansionValue > 0.0F;
      float headerVerticalOffset = ui.lineSetting.getValue() && !fullLiquid ? 0.0F : 0.5F;
      Color headerColor = GuiStyle.panelHeader();
      Color backgroundColor = GuiStyle.panelBackground();
      Color accent = GuiStyle.accentSolid();
      Color sidebarColor = fullLiquid ? FullLiquidStyle.SETTING_BOX : ui.buttonSetting.getValue();

      if (fullLiquid) {
         // Full Liquid: the glass shader is the card. Draw the same light dark
         // wash as the normal panels over the whole card.
         GuiDrawUtils.fillRoundedRect(
            poseStack,
            this.x,
            this.y,
            this.x + this.boxWidth,
            cardBottom,
            cornerRadius,
            FullLiquidStyle.ROW_BODY.hashCode()
         );
      } else if (glassCorners) {
         GuiDrawUtils.fillRoundedRect(
            poseStack,
            this.x,
            this.y,
            this.x + this.boxWidth,
            this.y + headerHeight + headerVerticalOffset,
            cornerRadius,
            headerColor.hashCode(),
            true,
            !hasBody
         );
      } else {
         GuiDrawUtils.fillRect(
            poseStack,
            this.x,
            this.y,
            this.x + this.boxWidth,
            this.y + headerHeight + headerVerticalOffset,
            headerColor
         );
      }

      float titleY = this.y + headerHeight / 2.0F - FontRenderer.INSTANCE.getHeight() / 2.0F + headerVerticalOffset;
      FontRenderer.INSTANCE.drawWithShadow(
         poseStack,
         this.getName(),
         this.x + (fullLiquid ? 8.0F : 4.0F),
         titleY,
         fullLiquid ? FullLiquidStyle.TEXT_TITLE : Color.white
      );
      String badge = "VERY EXPERIMENTAL";
      FontRenderer.INSTANCE.drawWithShadow(
         poseStack,
         badge,
         this.x + this.boxWidth - (fullLiquid ? 8.0F : 4.0F) - FontRenderer.INSTANCE.getWidth(badge),
         titleY,
         fullLiquid ? accent : EXPERIMENTAL_BADGE_COLOR
      );

      if (hasBody && !fullLiquid) {
         int contentTop = this.y + headerHeight;
         GuiDrawUtils.flush();
         if (glassCorners) {
            int bodyClipHeight = Math.max(0, (int)Math.ceil(cardBottom) - contentTop);
            if (bodyClipHeight > 0) {
               ScissorStack.push(this.x, contentTop, this.boxWidth, bodyClipHeight);
               GuiDrawUtils.fillRoundedRect(
                  poseStack,
                  this.x,
                  this.y,
                  this.x + this.boxWidth,
                  cardBottom,
                  cornerRadius,
                  backgroundColor.hashCode()
               );
               GuiDrawUtils.flush();
               ScissorStack.pop();
            }
         } else {
            GuiDrawUtils.fillRect(
               poseStack,
               this.x,
               contentTop,
               this.x + this.boxWidth,
               cardBottom,
               backgroundColor
            );
         }
      }

      if (hasBody) {
         if (glassCorners || fullLiquid) {
            GuiDrawUtils.fillRoundedRect(
               poseStack,
               this.sideLeft,
               this.sideTop,
               this.sideRight,
               this.sideBottom,
               Math.min(cornerRadius, fullLiquid ? 6.0F : 4.0F),
               sidebarColor.hashCode()
            );
         } else {
            GuiDrawUtils.fillRect(
               poseStack,
               this.sideLeft,
               this.sideTop,
               this.sideRight,
               this.sideBottom,
               sidebarColor
            );
         }
         // The content stays above the rounded bottom corners, so one clip
         // region is enough and no corner bands are needed.
         GuiDrawUtils.flush();
         ScissorStack.pushBand(this.sideLeft, this.sideTop, this.x + this.boxWidth - PADDING, this.sideBottom);
         try {
            this.renderSidebar(poseStack, mouseX, mouseY, accent, fullLiquid);
            if (this.settingsModule != null) {
               this.renderSettings(poseStack, mouseX, mouseY, fullLiquid);
            } else {
               this.renderModules(poseStack, mouseX, mouseY, fullLiquid);
            }
         } finally {
            GuiDrawUtils.flush();
            ScissorStack.pop();
         }
      }

      if (!fullLiquid) {
         poseStack.pushPose();
         poseStack.translate(0.0F, 0.0F, 500.0F);
         float outlineBottom = this.y + Math.max(visualHeight, headerHeight);
         if (GuiStyle.isExeter()) {
            if (glassCorners) {
               GuiDrawUtils.drawRoundedRectOutline(
                  poseStack,
                  this.x,
                  this.y,
                  this.x + this.boxWidth,
                  outlineBottom,
                  cornerRadius,
                  1.0F,
                  GuiStyle.EXETER_ACCENT.hashCode()
               );
            } else {
               GuiDrawUtils.drawRectOutline(
                  poseStack,
                  this.x - 1,
                  this.y - 1,
                  this.x + this.boxWidth,
                  outlineBottom,
                  GuiStyle.EXETER_ACCENT
               );
            }
         } else if (GuiStyle.isFuturePlus()) {
            int edge = ColorUtils.toArgb(GuiStyle.FUTURE_ACCENT, 110.0F / 255.0F);
            GuiDrawUtils.fillRect(poseStack, this.x - 1, this.y + cornerRadius, this.x, outlineBottom - cornerRadius, edge);
            GuiDrawUtils.fillRect(
               poseStack, this.x + this.boxWidth, this.y + cornerRadius, this.x + this.boxWidth + 1, outlineBottom - cornerRadius, edge
            );
            GuiDrawUtils.fillRect(
               poseStack, this.x - 1 + cornerRadius, outlineBottom, this.x + this.boxWidth + 1 - cornerRadius, outlineBottom + 1, edge
            );
         } else if (ui.lineSetting.getValue()) {
            if (glassCorners) {
               GuiDrawUtils.drawRoundedRectOutline(
                  poseStack,
                  this.x,
                  this.y,
                  this.x + this.boxWidth,
                  outlineBottom,
                  cornerRadius,
                  1.0F,
                  headerColor.hashCode()
               );
            } else {
               GuiDrawUtils.drawRectOutline(
                  poseStack,
                  this.x - 1,
                  this.y - 1,
                  this.x + this.boxWidth,
                  outlineBottom,
                  headerColor
               );
            }
         }
         poseStack.popPose();
      }
      GuiDrawUtils.flush();
   }

   private void renderSidebar(PoseStack poseStack, double mouseX, double mouseY, Color accent, boolean fullLiquid) {
      UIModule ui = this.getUiModule();
      boolean searching = this.isSearching();
      int baseHeight = this.getBaseHeight();
      ModuleCategory hoveredCategory = null;
      int index = 0;
      for (ModuleCategory category : ModuleCategory.values()) {
         if (category == ModuleCategory.HUD) {
            continue;
         }
         int rowY = this.sideTop + 2 + index * this.rowStep;
         index++;
         if (rowY + this.rowHeight > this.sideBottom) {
            break;
         }
         boolean selected = category == this.selectedCategory && !searching;
         boolean hovered = mouseX >= this.sideLeft
            && mouseX <= this.sideRight
            && mouseY >= rowY
            && mouseY <= rowY + this.rowHeight;
         if (hovered) {
            hoveredCategory = category;
         }
         if (fullLiquid) {
            if (selected) {
               GuiDrawUtils.fillRoundedRect(
                  poseStack,
                  this.sideLeft + 2.0F,
                  rowY,
                  this.sideRight - 2.0F,
                  rowY + FullLiquidStyle.ROW_HEIGHT,
                  4.0F,
                  FullLiquidStyle.argb(accent, 1.0F)
               );
            } else if (hovered) {
               GuiDrawUtils.fillRoundedRect(
                  poseStack,
                  this.sideLeft + 2.0F,
                  rowY,
                  this.sideRight - 2.0F,
                  rowY + FullLiquidStyle.ROW_HEIGHT,
                  4.0F,
                  FullLiquidStyle.ROW_HOVER.hashCode()
               );
            }
            FontRenderer.INSTANCE.drawWithShadow(
               poseStack,
               category.getName(),
               this.sideLeft + 8.0F,
               rowY + textRowOffset(this.rowHeight, baseHeight),
               selected ? FullLiquidStyle.TEXT_ON : FullLiquidStyle.TEXT_OFF
            );
         } else {
            if (selected) {
               GuiDrawUtils.fillRect(
                  poseStack,
                  this.sideLeft + 1.0F,
                  rowY + 0.5F,
                  this.sideRight - 1.0F,
                  rowY + this.rowHeight - 0.5F,
                  GuiStyle.accentFill()
               );
               GuiDrawUtils.fillRect(
                  poseStack,
                  this.sideLeft + 1.0F,
                  rowY + 0.5F,
                  this.sideLeft + 3.0F,
                  rowY + this.rowHeight - 0.5F,
                  accent
               );
            } else if (hovered) {
               GuiDrawUtils.fillRect(
                  poseStack,
                  this.sideLeft + 1.0F,
                  rowY + 0.5F,
                  this.sideRight - 1.0F,
                  rowY + this.rowHeight - 0.5F,
                  new Color(255, 255, 255, 28)
               );
            }
            FontRenderer.INSTANCE.drawWithShadow(
               poseStack,
               category.getName(),
               this.sideLeft + 5.0F,
               rowY + textRowOffset(this.rowHeight, baseHeight),
               selected ? ui.enabledColorSetting.getValue() : ui.textColorSetting.getValue()
            );
         }
      }
      if (hoveredCategory != null) {
         ClientScreen.cursor = CursorType.POINTER;
         if (ClientContext.clickGui != null) {
            ClientContext.clickGui.markHovered();
         }
         if (hoveredCategory != this.lastHoveredCategory) {
            this.playHoverSound();
         }
      }
      this.lastHoveredCategory = hoveredCategory;
   }

   private void renderModules(PoseStack poseStack, double mouseX, double mouseY, boolean fullLiquid) {
      List<Module> modules = this.getVisibleModules();
      if (this.gridHeight <= 0 || this.cellWidth <= 0) {
         this.lastHoveredModule = null;
         return;
      }
      int totalRows = (modules.size() + 1) / 2;
      int firstRow = Math.max(0, this.scrollOffset / this.rowStep);
      int lastRow = Math.min(totalRows - 1, (this.scrollOffset + this.gridHeight) / this.rowStep);
      Module hoveredModule = null;
      for (int row = firstRow; row <= lastRow; row++) {
         for (int column = 0; column < 2; column++) {
            int moduleIndex = row * 2 + column;
            if (moduleIndex >= modules.size()) {
               break;
            }
            Module module = modules.get(moduleIndex);
            int cellX = this.gridX + column * (this.cellWidth + COLUMN_GAP);
            int cellY = this.gridY + row * this.rowStep - this.scrollOffset;
            int visibleTop = Math.max(cellY, this.gridY);
            int visibleBottom = Math.min(cellY + this.rowHeight, this.gridBottom);
            if (visibleBottom <= visibleTop) {
               continue;
            }
            boolean hovered = mouseX >= cellX
               && mouseX <= cellX + this.cellWidth
               && mouseY >= visibleTop
               && mouseY <= visibleBottom;
            if (hovered) {
               hoveredModule = module;
            }
            this.renderModuleCell(poseStack, module, cellX, cellY, hovered, fullLiquid);
         }
      }
      if (hoveredModule != null) {
         ClientScreen.cursor = CursorType.POINTER;
         if (ClientContext.clickGui != null) {
            ClientContext.clickGui.markHovered();
            if (this.getUiModule().descriptionsSetting.getValue()) {
               ClientContext.clickGui.setTooltipText(hoveredModule.getDescription());
            }
         }
         if (hoveredModule != this.lastHoveredModule) {
            this.playHoverSound();
         }
      }
      this.lastHoveredModule = hoveredModule;
   }

   private void renderModuleCell(
      PoseStack poseStack, Module module, int cellX, int cellY, boolean hovered, boolean fullLiquid
   ) {
      UIModule ui = this.getUiModule();
      ClampedInterpolatedFloat enabledAnimation = this.enabledAnimations.computeIfAbsent(
         module,
         key -> new ClampedInterpolatedFloat(
            () -> 2.0F * UIModule.INSTANCE.animSpeedSetting.getValue(),
            true
         )
      );
      enabledAnimation.setTarget(module.isToggled());
      if (module instanceof UIModule) {
         enabledAnimation.setValue(true);
      }
      float enabledProgress = enabledAnimation.updateAndGet();
      FloatAnimation hoverAnimation = this.hoverAnimations.computeIfAbsent(module, key -> new FloatAnimation());
      hoverAnimation.setTarget(hovered, 65L);
      float hoverOffset = hoverAnimation.getValue();
      int baseHeight = this.getBaseHeight();
      if (fullLiquid) {
         float on = Mth.clamp(enabledProgress, 0.0F, 1.0F);
         if (on > 0.01F) {
            GuiDrawUtils.fillRoundedRect(
               poseStack,
               cellX + 3.0F,
               cellY,
               cellX + this.cellWidth - 3.0F,
               cellY + FullLiquidStyle.ROW_HEIGHT,
               4.0F,
               FullLiquidStyle.argb(GuiStyle.accentSolid(), on)
            );
         }
         if (hovered) {
            GuiDrawUtils.fillRoundedRect(
               poseStack,
               cellX + 3.0F,
               cellY,
               cellX + this.cellWidth - 3.0F,
               cellY + FullLiquidStyle.ROW_HEIGHT,
               4.0F,
               FullLiquidStyle.ROW_HOVER.hashCode()
            );
         }
         FontRenderer.INSTANCE.drawWithShadow(
            poseStack,
            module.getName(),
            cellX + 8.0F,
            cellY + textRowOffset(this.rowHeight, baseHeight) - hoverOffset,
            FullLiquidStyle.lerp(FullLiquidStyle.TEXT_OFF, FullLiquidStyle.TEXT_ON, on)
         );
         return;
      }
      Color buttonColor = ui.buttonSetting.getValue();
      float top = cellY + 0.5F;
      float bottom = cellY + this.rowHeight - 0.5F;
      if (ui.elementGradientSetting.getValue()) {
         int topArgb = ColorUtils.packArgb(
            buttonColor.getRed(),
            buttonColor.getGreen(),
            buttonColor.getBlue(),
            Math.round(buttonColor.getAlpha() * 0.1F)
         );
         int bottomArgb = ColorUtils.packArgb(buttonColor.getRed(), buttonColor.getGreen(), buttonColor.getBlue(), 0);
         GuiDrawUtils.fillVerticalGradient(
            poseStack,
            cellX + 1.0F,
            top,
            this.cellWidth - 2.0F,
            this.rowHeight - 0.5F,
            topArgb,
            bottomArgb
         );
      } else {
         GuiDrawUtils.fillRect(poseStack, cellX + 1.0F, top, cellX + this.cellWidth - 1.0F, bottom, buttonColor);
      }
      if (module.isToggled() || enabledProgress > 0.01F) {
         float right = cellX + 1.0F + (this.cellWidth - 2.0F) * enabledProgress;
         GuiDrawUtils.fillRect(
            poseStack,
            cellX + 1.0F,
            top,
            Math.min(right, cellX + this.cellWidth - 1.0F),
            bottom,
            ui.enabledSetting.getValue()
         );
      }
      FontRenderer.INSTANCE.drawWithShadow(
         poseStack,
         module.getName(),
         cellX + 3.0F,
         cellY + textRowOffset(this.rowHeight, baseHeight) - hoverOffset,
         module.isToggled() ? ui.enabledColorSetting.getValue() : ui.textColorSetting.getValue()
      );
      if (hovered) {
         GuiDrawUtils.drawRectOutline(
            poseStack,
            cellX + 1.0F,
            cellY + 0.5F,
            cellX + this.cellWidth - 1.0F,
            cellY + this.rowHeight - 0.5F,
            GuiStyle.accentFill()
         );
      }
   }

   private void renderSettings(PoseStack poseStack, double mouseX, double mouseY, boolean fullLiquid) {
      if (this.settingsHolder == null) {
         return;
      }
      UIModule ui = this.getUiModule();
      int baseHeight = this.getBaseHeight();
      boolean titleHovered = mouseX >= this.gridX
         && mouseX <= this.gridRight
         && mouseY >= this.gridY
         && mouseY <= this.gridY + this.rowHeight;
      if (titleHovered) {
         ClientScreen.cursor = CursorType.POINTER;
         if (ClientContext.clickGui != null) {
            ClientContext.clickGui.markHovered();
         }
         if (fullLiquid) {
            GuiDrawUtils.fillRoundedRect(
               poseStack,
               this.gridX + 1.0F,
               this.gridY,
               this.gridRight - 1.0F,
               this.gridY + FullLiquidStyle.ROW_HEIGHT,
               4.0F,
               FullLiquidStyle.ROW_HOVER.hashCode()
            );
         } else {
            GuiDrawUtils.fillRect(
               poseStack,
               this.gridX + 1.0F,
               this.gridY + 0.5F,
               this.gridRight - 1.0F,
               this.gridY + this.rowHeight - 0.5F,
               new Color(255, 255, 255, 28)
            );
         }
      }
      String title = this.settingsModule.getName();
      String back = "< Back";
      FontRenderer.INSTANCE.drawWithShadow(
         poseStack,
         title,
         this.gridX + (fullLiquid ? 5.0F : 3.0F),
         this.gridY + textRowOffset(this.rowHeight, baseHeight),
         fullLiquid ? FullLiquidStyle.TEXT_ON : ui.enabledColorSetting.getValue()
      );
      FontRenderer.INSTANCE.drawWithShadow(
         poseStack,
         back,
         this.gridRight - FontRenderer.INSTANCE.getWidth(back) - (fullLiquid ? 5.0F : 3.0F),
         this.gridY + textRowOffset(this.rowHeight, baseHeight),
         fullLiquid ? FullLiquidStyle.TEXT_CHEVRON : ui.textColorSetting.getValue()
      );
      int settingsBottom = this.gridBottom;
      if (settingsBottom <= this.settingsTop) {
         return;
      }
      this.settingsHolder.update(mouseX, mouseY);
      GuiDrawUtils.flush();
      ScissorStack.pushBand(this.gridX, this.settingsTop, this.gridRight, settingsBottom);
      try {
         for (GuiElement child : this.settingsHolder.children) {
            child.render(poseStack, mouseX, mouseY);
         }
      } finally {
         GuiDrawUtils.flush();
         ScissorStack.pop();
      }
   }

   private final class SettingsProxyPanel extends Panel {
      private final BoxPanel box;

      SettingsProxyPanel(BoxPanel box) {
         super("Settings");
         this.box = box;
      }

      @Override
      public int getX() {
         return this.box.gridX;
      }

      @Override
      public int getY() {
         int baseHeight = this.box.settingsHolder == null ? this.box.rowHeight : this.box.settingsHolder.getBaseHeight();
         return this.box.gridY + this.box.rowHeight - baseHeight;
      }

      @Override
      public int getWidth() {
         return Math.max(20, this.box.gridRight - this.box.gridX);
      }

      @Override
      public int getHeight() {
         int baseHeight = this.box.settingsHolder == null ? this.box.rowHeight : this.box.settingsHolder.getBaseHeight();
         return Math.max(baseHeight, this.box.gridBottom - (this.box.gridY + this.box.rowHeight) + baseHeight);
      }

      @Override
      public int getHeaderHeight() {
         return this.box.settingsHolder == null ? this.box.rowHeight : this.box.settingsHolder.getBaseHeight();
      }
   }

   private ModuleCategory categoryAt(double mouseX, double mouseY) {
      if (mouseX < this.sideLeft || mouseX > this.sideRight) {
         return null;
      }
      int index = 0;
      for (ModuleCategory category : ModuleCategory.values()) {
         if (category == ModuleCategory.HUD) {
            continue;
         }
         int rowY = this.sideTop + 2 + index * this.rowStep;
         index++;
         if (rowY + this.rowHeight > this.sideBottom) {
            break;
         }
         if (mouseY >= rowY && mouseY <= rowY + this.rowHeight) {
            return category;
         }
      }
      return null;
   }

   private Module moduleAt(double mouseX, double mouseY) {
      if (mouseX < this.gridX || mouseX > this.gridRight || mouseY < this.gridY || mouseY > this.gridBottom) {
         return null;
      }
      int column = -1;
      for (int candidate = 0; candidate < 2; candidate++) {
         int x = this.gridX + candidate * (this.cellWidth + COLUMN_GAP);
         if (mouseX >= x && mouseX <= x + this.cellWidth) {
            column = candidate;
            break;
         }
      }
      if (column < 0) {
         return null;
      }
      int row = (int)Math.floor((mouseY - this.gridY + this.scrollOffset) / (double)this.rowStep);
      if (row < 0) {
         return null;
      }
      int cellY = this.gridY + row * this.rowStep - this.scrollOffset;
      if (mouseY < cellY || mouseY > cellY + this.rowHeight) {
         return null;
      }
      List<Module> modules = this.getVisibleModules();
      int index = row * 2 + column;
      return index >= 0 && index < modules.size() ? modules.get(index) : null;
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      return mouseX >= this.x
         && mouseX <= this.x + this.boxWidth
         && mouseY >= this.y
         && mouseY <= this.y + this.boxHeight;
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double scrollAmount) {
      if (!this.expanded || !this.isMouseOver(mouseX, mouseY)) {
         return false;
      }
      this.updateLayout();
      if (mouseX < this.gridX || mouseY < this.gridY || mouseY > this.gridBottom) {
         return false;
      }
      if (this.settingsModule != null) {
         int available = Math.max(0, this.gridBottom - this.settingsTop);
         int settingsMaxScroll = Math.max(0, this.settingsContentHeight() - available);
         if (settingsMaxScroll <= 0) {
            return false;
         }
         this.settingsScroll = Mth.clamp(
            this.settingsScroll - (int)Math.round(scrollAmount * 20.0D),
            0,
            settingsMaxScroll
         );
         return true;
      }
      int rows = (this.getVisibleModules().size() + 1) / 2;
      int contentHeight = rows * this.rowStep;
      int maxScroll = Math.max(0, contentHeight - this.gridHeight);
      if (maxScroll <= 0) {
         return false;
      }
      this.scrollOffset = Mth.clamp(
         this.scrollOffset - (int)Math.round(scrollAmount * 20.0D),
         0,
         maxScroll
      );
      return true;
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (!this.isMouseOver(mouseX, mouseY)) {
         return;
      }
      if (this.isMouseOverHeader(mouseX, mouseY)) {
         if (button == 1) {
            this.setExpanded(!this.expanded);
            if (GuiStyle.isFullLiquid()) {
               FullLiquidSounds.play(FullLiquidSounds.Sound.CLICK);
            }
         }
         return;
      }
      if (!this.expanded) {
         return;
      }
      this.updateLayout();
      if (button != 0 && button != 1) {
         return;
      }
      ModuleCategory category = this.categoryAt(mouseX, mouseY);
      if (category != null) {
         if (button == 0) {
            this.closeSettings();
            this.selectedCategory = category;
            this.scrollOffset = 0;
            this.playClickSound();
         }
         return;
      }
      if (this.settingsModule != null) {
         if (button == 0 && mouseX >= this.gridX && mouseX <= this.gridRight
            && mouseY >= this.gridY && mouseY <= this.gridY + this.rowHeight) {
            this.closeSettings();
            this.playClickSound();
            return;
         }
         if (mouseX >= this.gridX && mouseX <= this.gridRight
            && mouseY >= this.settingsTop && mouseY <= this.gridBottom) {
            this.settingsHolder.mouseClicked(mouseX, mouseY, button);
         }
         return;
      }
      Module module = this.moduleAt(mouseX, mouseY);
      if (module == null) {
         return;
      }
      if (button == 1) {
         this.openSettings(module);
         this.playClickSound();
         return;
      }
      if (button == 0 && !(module instanceof PermanentModule)) {
         module.toggle();
         if (GuiStyle.isFullLiquid()) {
            FullLiquidSounds.play(
               module.isToggled() ? FullLiquidSounds.Sound.TOGGLE_ON : FullLiquidSounds.Sound.TOGGLE_OFF
            );
         } else {
            this.playClickSound();
         }
      }
   }

   @Override
   public void mouseReleased(double mouseX, double mouseY, int button) {
      if (this.settingsHolder != null) {
         this.settingsHolder.mouseReleased(mouseX, mouseY, button);
      }
   }

   @Override
   public void keyPressed(int keyCode) {
      if (this.expanded && this.settingsHolder != null) {
         this.settingsHolder.keyPressed(keyCode);
      }
   }

   @Override
   public void charTyped(char character) {
      if (this.expanded && this.settingsHolder != null) {
         this.settingsHolder.charTyped(character);
      }
   }
}
