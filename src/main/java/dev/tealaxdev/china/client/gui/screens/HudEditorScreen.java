package dev.tealaxdev.china.client.gui.screens;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.components.HudModulePanel;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.render.GuiDeferredDraws;
//#endif
import dev.tealaxdev.china.client.render.MaskShaderRenderer;
import dev.tealaxdev.china.client.render.ClientRenderPipelines;
import dev.tealaxdev.china.client.render.RenderTargetUtils;
import dev.tealaxdev.china.client.utils.collections.IntPair;
import dev.tealaxdev.china.client.render.HudAnchorGroup;
import dev.tealaxdev.china.client.render.HudHoverLabel;
import dev.tealaxdev.china.client.utils.ClampedInterpolatedFloat;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.render.GuiProjectionUtils;
import dev.tealaxdev.china.client.render.GuiScaleUtils;
import dev.tealaxdev.china.client.gui.components.ModuleComponent;
import dev.tealaxdev.china.client.render.HudWidgetRenderer;
import dev.tealaxdev.china.client.render.ResizableHudWidgetRenderer;
import dev.tealaxdev.china.client.gui.components.SettingComponent;
import dev.tealaxdev.china.client.gui.components.StringSettingComponent;
import dev.tealaxdev.china.client.modules.client.HUDModule;
import dev.tealaxdev.china.client.settings.options.HudAnchor;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
//#if MC_1_21_8
//#else
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//#endif

public class HudEditorScreen extends ClientScreen implements ClientAccess {

   private static HUDModule hud = (HUDModule)ClientContext.getModule(HUDModule.class);
   private static final List<HudAnchorGroup> anchorGroups = Collections.synchronizedList(
      new ArrayList<>()
   );
   public static final HudHoverLabel hoverLabel = new HudHoverLabel();
   private final HudMarginController marginController = new HudMarginController();
   private final ClampedInterpolatedFloat hoverLabelOpacity = new ClampedInterpolatedFloat(
      2.0F, true
   );
   private final HudModulePanel modulePanel = new HudModulePanel();
   private boolean draggingWidget;
   private boolean centerPanelPending;
   private boolean directionsRefreshPending;
   private float dragOffsetX;
   private float dragOffsetY;
   private float mouseX;
   private float mouseY;

   private IntPair getArrowKeyOffset(int keyCode) {
      return switch (keyCode) {
         case 262 -> new IntPair(1, 0);
         case 263 -> new IntPair(-1, 0);
         case 264 -> new IntPair(0, 1);
         case 265 -> new IntPair(0, -1);
         default -> null;
      };
   }

   public HudEditorScreen() {
      this.panels
         .add(this.modulePanel);

      // anchorGroups is static: a second screen instance (or a re-creation
      // after the singleton is dropped) used to append duplicate groups,
      // which rendered and hit-tested every widget twice.
      if (anchorGroups.isEmpty()) {
         for (HudAnchor anchor : HudAnchor.values()) {
            anchorGroups.add(new HudAnchorGroup(anchor));
         }
      }
   }

   @Override
   //#if MC_1_21_8
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      this.marginController
         .mouseReleased(button);
      boolean released = super.mouseReleased(mouseX, mouseY, button);
   //#else
   public boolean mouseReleased(MouseButtonEvent event) {
      this.marginController
         .mouseReleased(event.button());
      boolean released = super.mouseReleased(event);
   //#endif
      if (this.draggingWidget) {
         this.draggingWidget = false;
         HudAnchorGroup freeGroup = this.getAnchorGroup(HudAnchor.NONE);
         if (freeGroup.getWidgets().isEmpty()) {
            return released;
         }
         HudWidgetRenderer widget = (HudWidgetRenderer)freeGroup.getWidgets()
            .getLast();
         widget.setSelected(false);
         freeGroup.getWidgets()
            .remove(widget);
         int screenWidth = ClientAccess.mc().getWindow().getGuiScaledWidth();
         int screenHeight = ClientAccess.mc().getWindow().getGuiScaledHeight();
         widget.updateSnapping(
            screenWidth,
            screenHeight,
            5.0F
         );

         for (HudAnchorGroup group : anchorGroups) {
            if (group == freeGroup) {
               continue;
            }
            for (Object widgetElement : group.getWidgets()) {
               HudWidgetRenderer otherWidget = (HudWidgetRenderer)widgetElement;
               if (otherWidget == widget) {
                  continue;
               }
               if (otherWidget.getBounds()
                  .intersects(
                     widget.getBounds()
                  )) {
                  this.getAnchorGroup(
                        group.getAnchor()
                     )
                     .getWidgets()
                     .addLast(widget);
                  widget.setAnchor(
                     group.getAnchor()
                  );
                  return true;
               }
            }
         }

         for (HudAnchor anchor : HudAnchor.values()) {
            if (anchor.getBounds()
               .intersects(
                  widget.getBounds()
                     .expand(
                        5.0F
                     )
               )) {
               this.getAnchorGroup(anchor)
                  .getWidgets()
                  .addLast(widget);
               widget.setAnchor(anchor);
               return true;
            }
         }
      }

      return released;
   }

   @Override
   //#if MC_1_21_8
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      HudAnchor dragAnchor = null;
      HudWidgetRenderer dragCandidate = null;
      // Overlapping widgets would otherwise all react to one right click.
      boolean widgetHandled = false;

      for (HudAnchorGroup group : anchorGroups) {
         for (int widgetIndex = group.getWidgets()
                  .size()
               - 1;
            widgetIndex >= 0;
            widgetIndex--
         ) {
            HudWidgetRenderer widget = (HudWidgetRenderer)group.getWidgets()
               .get(widgetIndex);
            if (widget.isEnabled()
               && dragCandidate == null
               && !widgetHandled
               && widget.isMouseOver(mouseX, mouseY)
               && !(
                  widget instanceof ResizableHudWidgetRenderer resizableWidget
                     && resizableWidget.isResizeHandleHovered(
                        mouseX, mouseY
                     )
               )) {
               widgetHandled = true;
               if (button == 0) {
                  dragAnchor = group.getAnchor();
                  dragCandidate = widget;
                  this.dragOffsetX = (int)(
                     mouseX - widget.getX()
                  );
                  this.dragOffsetY = (int)(
                     mouseY - widget.getY()
                  );
                  this.draggingWidget = true;
                  widget.setSelected(true);
                  widget.resetSnapping();
               } else if (button == 1) {
                  ModuleComponent moduleRow = (ModuleComponent)(this.modulePanel
                     .getChildren()
                     .stream()
                     .map(ModuleComponent.class::cast)
                     .filter(
                        (java.util.function.Predicate<dev.tealaxdev.china.client.gui.components.ModuleComponent>)(row -> row.getModule()
                           == widget.getWidgetModule()
                     ))
                     .findFirst()
                     .orElse(null));
                  if (moduleRow != null) {
                     moduleRow.toggleOpen();
                  }
               }
            }
         }
      }

      if (dragCandidate != null) {
         this.getAnchorGroup(
               dragAnchor
            )
            .getWidgets()
            .remove(
               dragCandidate
            );
         this.getAnchorGroup(HudAnchor.NONE)
            .getWidgets()
            .addLast(
               dragCandidate
            );
         dragCandidate
            .setAnchor(HudAnchor.NONE);
      } else {
         this.marginController
            .mouseClicked(
               mouseX, mouseY, button
            );
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }
   //#else
   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      HudAnchor dragAnchor = null;
      HudWidgetRenderer dragCandidate = null;
      // Overlapping widgets would otherwise all react to one right click.
      boolean widgetHandled = false;

      for (HudAnchorGroup group : anchorGroups) {
         for (int widgetIndex = group.getWidgets()
                  .size()
               - 1;
            widgetIndex >= 0;
            widgetIndex--
         ) {
            HudWidgetRenderer widget = (HudWidgetRenderer)group.getWidgets()
               .get(widgetIndex);
            if (widget.isEnabled()
               && dragCandidate == null
               && !widgetHandled
               && widget.isMouseOver(event.x(), event.y())
               && !(
                  widget instanceof ResizableHudWidgetRenderer resizableWidget
                     && resizableWidget.isResizeHandleHovered(
                        event.x(), event.y()
                     )
               )) {
               widgetHandled = true;
               if (event.button() == 0) {
                  dragAnchor = group.getAnchor();
                  dragCandidate = widget;
                  this.dragOffsetX = (int)(
                     event.x() - widget.getX()
                  );
                  this.dragOffsetY = (int)(
                     event.y() - widget.getY()
                  );
                  this.draggingWidget = true;
                  widget.setSelected(true);
                  widget.resetSnapping();
               } else if (event.button() == 1) {
                  ModuleComponent moduleRow = (ModuleComponent)(this.modulePanel
                     .getChildren()
                     .stream()
                     .map(ModuleComponent.class::cast)
                     .filter(
                        (java.util.function.Predicate<dev.tealaxdev.china.client.gui.components.ModuleComponent>)(row -> row.getModule()
                           == widget.getWidgetModule()
                     ))
                     .findFirst()
                     .orElse(null));
                  if (moduleRow != null) {
                     moduleRow.toggleOpen();
                  }
               }
            }
         }
      }

      if (dragCandidate != null) {
         this.getAnchorGroup(
               dragAnchor
            )
            .getWidgets()
            .remove(
               dragCandidate
            );
         this.getAnchorGroup(HudAnchor.NONE)
            .getWidgets()
            .addLast(
               dragCandidate
            );
         dragCandidate
            .setAnchor(HudAnchor.NONE);
      } else {
         this.marginController
            .mouseClicked(
               event.x(), event.y(), event.button()
            );
      }

      return super.mouseClicked(event, doubleClick);
   }
   //#endif

   private void snapWidgetAxis(
      PoseStack poseStack, HudWidgetRenderer widget, float widgetSize, float screenSize, float margin, boolean horizontal
   ) {
      float position = horizontal
         ? widget.getX()
         : widget.getY();
      float screenCenter = screenSize
         / 2.0F;
      float snappedPosition;
      if (Math.abs(
            position
               + widgetSize
                  / 2.0F
               - screenCenter
         )
         <= 5.0F) {
         snappedPosition = screenCenter
            - widgetSize
               / 2.0F;
         this.renderSnapGuide(
            poseStack,
            snappedPosition
               - 0.5F,
            horizontal
         );
         this.renderSnapGuide(poseStack, snappedPosition + widgetSize, horizontal);
      } else if (Math.abs(position - margin)
         <= 5.0F) {
         snappedPosition = margin;
         this.renderSnapGuide(
            poseStack,
            snappedPosition - 0.5F,
            horizontal
         );
      } else {
         if (!(
            Math.abs(position + widgetSize - (screenSize - margin))
               <= 5.0F
         )) {
            return;
         }

         snappedPosition = screenSize - margin - widgetSize;
         this.renderSnapGuide(poseStack, snappedPosition + widgetSize, horizontal);
      }

      if (horizontal) {
         widget.setX(snappedPosition, true);
      } else {
         widget.setY(snappedPosition, true);
      }
   }

   private void snapWidget(
//#if MC_1_21_11
      GuiGraphics graphics, PoseStack poseStack, HudWidgetRenderer widget, float[] size
//#else
      GuiGraphicsExtractor graphics, PoseStack poseStack, HudWidgetRenderer widget, float[] size
//#endif
   ) {
      float screenWidth = graphics.guiWidth();
      float screenHeight = graphics.guiHeight();
      this.snapWidgetAxis(
         poseStack,
         widget,
         size[0],
         screenWidth,
         hud.getSafeX(),
         true
      );
      this.snapWidgetAxis(
         poseStack,
         widget,
         size[1],
         screenHeight,
         hud.getSafeY(),
         false
      );
   }

   private void renderSnapGuide(PoseStack poseStack, double position, boolean vertical) {
      int screenWidth = ClientAccess.mc().getWindow().getGuiScaledWidth();
      int screenHeight = ClientAccess.mc().getWindow().getGuiScaledHeight();
      float coordinate = (float)position;
      if (vertical) {
         GuiDrawUtils.fillRect(
            poseStack,
            coordinate,
            0.0F,
            coordinate
               + 0.5F,
            screenHeight,
            Color.yellow
         );
      } else {
         GuiDrawUtils.fillRect(
            poseStack,
            0.0F,
            coordinate,
            screenWidth,
            coordinate
               + 0.5F,
            Color.yellow
         );
      }
   }

   private void swapAnchorContents(HudAnchor firstAnchor, HudAnchor secondAnchor) {
      HudAnchorGroup firstGroup = this.getAnchorGroup(firstAnchor);
      HudAnchorGroup secondGroup = this.getAnchorGroup(secondAnchor);
      ArrayList firstWidgets = new ArrayList(
         firstGroup.getWidgets()
      );
      firstGroup.getWidgets()
         .clear();

      for (Object secondWidgetElement : secondGroup.getWidgets()) {
         HudWidgetRenderer secondWidget = (HudWidgetRenderer)secondWidgetElement;
         // The group anchor drives layout; the widget's own anchor must
         // follow it or alignment/direction queries keep the old side.
         secondWidget.setAnchor(firstAnchor);
         firstGroup.getWidgets()
            .add(secondWidget);
      }

      secondGroup.getWidgets()
         .clear();

      for (Object firstWidgetElement : firstWidgets) {
         HudWidgetRenderer firstWidget = (HudWidgetRenderer)firstWidgetElement;
         firstWidget.setAnchor(secondAnchor);
         secondGroup.getWidgets()
            .add(firstWidget);
      }
   }

   public void addWidget(HudAnchor anchor, HudWidgetRenderer widget) {
      this.getAnchorGroup(anchor)
         .getWidgets()
         .add(widget);
   }

   public void addWidget(HudWidgetRenderer widget) {
      this.addWidget(HudAnchor.NONE, widget);
   }

   public HudAnchorGroup getAnchorGroup(HudAnchor anchor) {
      for (HudAnchorGroup group : this.getAnchorGroups()) {
         if (group.getAnchor()
            == anchor) {
            return group;
         }
      }

      return null;
   }

   public void renderWidgets(
      PoseStack poseStack, double mouseX, double mouseY
   ) {
      if (!hud.bloomSetting.getValue()) {
         this.renderWidgetContents(poseStack, mouseX, mouseY);
         return;
      }

      GuiDrawUtils.flush();
      MaskShaderRenderer.setParameters(
         hud.bloomRadiusSetting.getValue(), hud.bloomStrengthSetting.getValue(), 1.0F, 1.0F
      );
      RenderTarget mainTarget = ClientAccess.mc().getMainRenderTarget();
      try {
         MaskShaderRenderer.captureMask(() -> {
            this.renderWidgetContents(poseStack, mouseX, mouseY);
            GuiDrawUtils.flush();
         }, Color.black);
         MaskShaderRenderer.renderEffect("glowy");
//#if MC_1_21_11
         RenderUtils.blitToMain(MaskShaderRenderer.MASK_TARGET, ClientRenderPipelines.BLIT_PREMULTIPLIED_ALPHA);
//#else
         // MC 26.1.2: el blit difiere con la cola del drenaje (TaskAction)
         // para conservar el orden mascara -> glowy -> blit cuando la fase
         // extract no pinta; con drenaje inactivo corre inmediato.
         GuiDeferredDraws.submitTask(
            () -> RenderUtils.blitToMain(
               MaskShaderRenderer.MASK_TARGET,
               ClientRenderPipelines.BLIT_PREMULTIPLIED_ALPHA
            )
         );
//#endif
      } finally {
         RenderTargetUtils.setMainRenderTarget(mainTarget);
      }
   }

   private void renderWidgetContents(
      PoseStack poseStack, double mouseX, double mouseY
   ) {
      for (HudAnchorGroup group : this.getAnchorGroups()) {
         group.render(poseStack, mouseX, mouseY);
      }

      if (this.directionsRefreshPending) {
         for (HudAnchorGroup groupToRefresh : anchorGroups) {
            for (Object widgetElement : groupToRefresh.getWidgets()) {
               HudWidgetRenderer widget = (HudWidgetRenderer)widgetElement;
               widget.updateDirections();
            }
         }

         this.directionsRefreshPending = false;
      }
   }

   public void removeWidget(HudWidgetRenderer widget) {
      for (HudAnchorGroup group : this.getAnchorGroups()) {
         if (group.getWidgets()
            .remove(widget)) {
            return;
         }
      }
   }

   @Override
   protected void init() {
      super.init();
      this.centerPanelPending = true;
   }

   @Override
   //#if MC_1_21_8
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      int pressedKey = keyCode;
   //#else
   public boolean keyPressed(KeyEvent event) {
      int pressedKey = event.key();
   //#endif
      boolean overPanel = false;
      // Panel bounds live in the gui-scaled space that mouse handlers divide
      // into; this.mouseX/mouseY are raw screen coordinates.
      double panelScale = GuiScaleUtils.calculateScaleMultiplier(this.guiScale);
      double panelMouseX = this.mouseX / panelScale;
      double panelMouseY = this.mouseY / panelScale;

      for (Object panelElement : this.panels) {
         Panel panel = (Panel)panelElement;
         if (panel.isMouseOver(
            panelMouseX,
            panelMouseY
         )) {
            overPanel = true;
            break;
         }
      }

      // While a setting field is capturing keys those keys belong to the
      // field: Backspace used to edit the text AND disable the HUD widget
      // under the cursor, and arrows moved the widget mid-edit.
      SettingComponent<?> editingComponent = ClientContext.getClickGui()
         .getEditingSetting();
      boolean typingInSetting = editingComponent != null && editingComponent.editing;
      if (!overPanel && !typingInSetting) {
         HudWidgetRenderer widget = this.findHoveredWidget();
         IntPair offset = this.getArrowKeyOffset(pressedKey);
         if (offset != null && widget != null && widget.isEnabled()) {
            widget.setX(
               widget.getX()
                  + offset.first(),
               true
            );
            widget.setY(
               widget.getY()
                  + offset.second(),
               true
            );
            widget.updateDirections();
         } else {
            switch (pressedKey) {
               case 73:
                  if (!(
                     ClientContext.getClickGui()
                        .getEditingSetting() instanceof StringSettingComponent
                  )) {
                     this.swapAnchorContents(
                        HudAnchor.BOTTOM_LEFT, HudAnchor.BOTTOM_RIGHT
                     );
                     this.swapAnchorContents(
                        HudAnchor.TOP_LEFT, HudAnchor.TOP_RIGHT
                     );
                     this.requestDirectionRefresh();
                  }
                  break;
               case 259:
               case 261:
                  if (widget != null && widget.isEnabled()) {
                     widget.getWidgetModule()
                        .setToggled(false);
                  }
            }
         }
      }

      //#if MC_1_21_8
      return super.keyPressed(keyCode, scanCode, modifiers);
      //#else
      return super.keyPressed(event);
      //#endif
   }

   @Override
   public void onClose() {
      super.onClose();
      ResizableHudWidgetRenderer.clearActiveResize();
      if (this.draggingWidget) {
         HudAnchorGroup freeGroup = this.getAnchorGroup(HudAnchor.NONE);
         if (freeGroup != null && !freeGroup.getWidgets().isEmpty()) {
            ((HudWidgetRenderer)freeGroup.getWidgets().getLast()).setSelected(false);
         }
         this.draggingWidget = false;
      }
   }

   @Override
//#if MC_1_21_11
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
//#else
   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//#endif
      PoseStack poseStack = GuiProjectionUtils.toPoseStack(graphics);
      RenderUtils.setRenderColor(
         1.0F,
         1.0F,
         1.0F,
         this.getTransitionOpacity()
      );
      hoverLabel.setVisible(false);
      this.mouseX = mouseX;
      this.mouseY = mouseY;
      float screenCenterX = graphics.guiWidth()
         / 2.0F;
      float screenCenterY = graphics.guiHeight()
         / 2.0F;
      Color guideColor = ColorUtils.withAlpha(
         Color.white,
         (int)(
            RenderUtils.getRenderColor()[3]
               * 0.4F
         )
      );
      GuiDrawUtils.fillRect(
         poseStack,
         screenCenterX
            - 0.5F,
         0.0F,
         screenCenterX
            + 0.5F,
         screenCenterY
            * 2.0F,
         guideColor
      );
      GuiDrawUtils.fillRect(
         poseStack,
         0.0F,
         screenCenterY
            - 0.5F,
         screenCenterX
            - 0.5F,
         screenCenterY
            + 0.5F,
         guideColor
      );
      GuiDrawUtils.fillRect(
         poseStack,
         screenCenterX
            + 0.5F,
         screenCenterY - 0.5F,
         screenCenterX
            * 2.0F,
         screenCenterY
            + 0.5F,
         guideColor
      );
      this.marginController
         .render(poseStack, mouseX, mouseY);
      this.renderWidgets(
         poseStack,
         mouseX,
         mouseY
      );
      if (this.draggingWidget && this.getAnchorGroup(HudAnchor.NONE).getWidgets().isEmpty()) {
         // The dragged widget was removed mid-drag (Delete toggles its module
         // off); getLast() on the empty group threw every frame.
         this.draggingWidget = false;
      }
      if (this.draggingWidget) {
         HudAnchorGroup freeGroup = this.getAnchorGroup(HudAnchor.NONE);
         HudWidgetRenderer widget = (HudWidgetRenderer)freeGroup.getWidgets()
            .getLast();
         float[] size = widget.getDimensions();
         widget.setX(
            Math.max(
               0.0F,
               Math.min(
                  graphics.guiWidth() - size[0],
                  mouseX - this.dragOffsetX
               )
            ),
            true
         );
         widget.setY(
            Math.max(
               0.0F,
               Math.min(
                  graphics.guiHeight() - size[1],
                  mouseY - this.dragOffsetY
               )
            ),
            true
         );
         widget.updateDirections();
         this.snapWidget(graphics, poseStack, widget, size);
      }

      // Target first, then sample: updating before the target makes the label
      // appear one frame late with alpha 0 and fade out with a stale opacity.
      this.hoverLabelOpacity
         .setTarget(hoverLabel.isVisible());
      float labelOpacity = this.hoverLabelOpacity
         .updateAndGet();
      if (hoverLabel.isVisible()
         || labelOpacity > 0.1D) {
         FontRenderer.INSTANCE
            .drawWithShadow(
               poseStack,
               hoverLabel.getText(),
               hoverLabel.getX()
                  + 1e+01F
                     * (
                        1.0F
                           - labelOpacity
                     )
                     * hoverLabel.getHorizontalDirection(),
               hoverLabel.getY(),
               ColorUtils.withAlpha(
                  Color.white,
                  (int)(
                     labelOpacity
                        * 255.0F
                  )
               )
            );
      }

//#if MC_1_21_11
      super.render(graphics, mouseX, mouseY, partialTick);
//#else
      super.extractRenderState(graphics, mouseX, mouseY, partialTick);
//#endif
      if (this.centerPanelPending) {
         this.centerModulePanel();
         this.centerPanelPending = false;
      }
   }

   @Override
   public void renderBackgroundOverlay(PoseStack poseStack) {
   }

   public void requestDirectionRefresh() {
      this.directionsRefreshPending = true;
   }

   private HudWidgetRenderer findHoveredWidget() {
      for (HudAnchorGroup group : anchorGroups) {
         for (Object widgetElement : group.getWidgets()) {
            HudWidgetRenderer widget = (HudWidgetRenderer)widgetElement;
            if (widget.isMouseOver(
               this.mouseX,
               this.mouseY
            )) {
               return widget;
            }
         }
      }

      return null;
   }

   private void centerModulePanel() {
      Panel panel = (Panel)this.panels
         .getFirst();
      int panelWidth = panel.getWidth();
      int panelHeight = panel.getHeight();
      // The panel renders inside the gui-scale multiplier applied by
      // ClientScreen; raw window dimensions would misplace it at any scale
      // other than 1.
      double panelScale = GuiScaleUtils.calculateScaleMultiplier(this.guiScale);
      int screenWidth = (int)(ClientAccess.mc().getWindow().getGuiScaledWidth() / panelScale);
      int screenHeight = (int)(ClientAccess.mc().getWindow().getGuiScaledHeight() / panelScale);
      int panelX = (int)(
         screenWidth
               / 2.0F
            - panelWidth
               * 1.5F
      );
      int panelY = (int)(
         (screenHeight - panelHeight)
            / 2.0F
      );
      panel.setX(
         panelX
      );
      panel.setY(
         panelY
      );
   }

   public List<HudAnchorGroup> getAnchorGroups() {
      return anchorGroups;
   }

}

