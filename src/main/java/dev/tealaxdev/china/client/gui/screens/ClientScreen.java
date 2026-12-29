package dev.tealaxdev.china.client.gui.screens;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.gui.panels.BoxPanel;
import dev.tealaxdev.china.client.gui.panels.ModuleCategoryPanel;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.utils.InterpolatedFloat;
import dev.tealaxdev.china.client.render.MaskShaderRenderer;
import dev.tealaxdev.china.client.render.LiquidGlassRenderer;
import dev.tealaxdev.china.client.gui.CursorType;
import dev.tealaxdev.china.client.utils.world.Season;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.RenderTargetUtils;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.render.GuiProjectionUtils;
import dev.tealaxdev.china.client.gui.ScissorStack;
//#if MC_1_21_11
//#else
import net.minecraft.client.renderer.RenderPipelines;
//#endif
import dev.tealaxdev.china.client.render.GuiScaleUtils;
import dev.tealaxdev.china.client.modules.client.UIModule;
import dev.tealaxdev.china.client.modules.render.BlurModule;
import dev.tealaxdev.china.client.CNClient;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
//#if MC_1_21_8
//#else
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//#endif
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class ClientScreen extends Screen implements ClientAccess {

   private static final Identifier AERO_TEXTURE = Identifier.fromNamespaceAndPath(
      "cnclient", "textures/aero.png"
   );
   private static final BlurModule BLUR = (BlurModule)ClientContext.getModule(BlurModule.class);
   private static final UIModule UI = (UIModule)ClientContext.getModule(UIModule.class);
   private static final long TRANSITION_DURATION_MILLIS = 150L;
   private static final int MAX_SEASONAL_PARTICLES = 25;
   private static final int PANEL_START_X = 10;
   private static final int PANEL_START_Y = 5;
   private static final int PANEL_GAP = 3;
   private static final float TOOLTIP_BACKGROUND_DEPTH = 500.0F;
   private static final float SCREEN_CONTENT_DEPTH = 1000.0F;

   public static CursorType cursor = CursorType.STANDARD;
   protected final ArrayList<Panel> panels = new ArrayList<>();
   protected final List<float[]> glassRegions = new ArrayList<>();
   protected final List<SnowflakeParticle> seasonalParticles = new ArrayList<>();
   protected final InterpolatedFloat hoverMouseX = new InterpolatedFloat(
      2.5F,
      true
   );
   protected final InterpolatedFloat hoverMouseY = new InterpolatedFloat(
      2.5F,
      true
   );
   protected boolean panelDragging = false;
   protected float guiScale;
   protected boolean closing;
   protected String tooltipText = "";
   protected long lastHoverTime = 0L;
   protected long transitionStartedAt;
   private Screen parentScreen;
   protected boolean escapeCloseAllowed;
   private boolean skipOpeningTransition;

   public Screen getParentScreen() {
      return this.parentScreen;
   }

   protected void addGlassRegion(float x, float y, float width, float height) {
      this.glassRegions.add(new float[]{x, y, width, height});
   }

   protected void clearGlassRegions() {
      this.glassRegions.clear();
   }

   public boolean isClosing() {
      return this.closing;
   }

   public void suppressEscapeClose() {
      this.escapeCloseAllowed = false;
   }

   public void markHovered() {
      this.lastHoverTime = System.currentTimeMillis();
   }

   public void resetSeasonalParticles() {
      this.seasonalParticles.clear();

      for (int particleIndex = 0;
         particleIndex
            < MAX_SEASONAL_PARTICLES;
         particleIndex++
      ) {
         this.seasonalParticles.add(new SnowflakeParticle());
      }
   }

   public float getTransitionOpacity() {
      float opacity = (float)(System.currentTimeMillis() - this.transitionStartedAt)
         / TRANSITION_DURATION_MILLIS;
      if (this.closing) {
         opacity = 1.0F
            - opacity;
      }

      return Mth.clamp(
         opacity,
         0.0F,
         1.0F
      );
   }

   public void setPanelDragging(boolean dragging) {
      this.panelDragging = dragging;
   }

   public boolean hasMenuParent() {
      return this.getParentScreen() instanceof TitleScreen
         || this.getParentScreen() instanceof MainMenuScreen
         || this.getParentScreen() instanceof DisconnectedScreen
         || this.getParentScreen() instanceof JoinMultiplayerScreen;
   }

   public boolean isPanelDragging() {
      return this.panelDragging;
   }

   public float getGuiScale() {
      return this.guiScale;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   protected ClientScreen() {
      super(Component.literal(CNClient.NAME));
      this.resetSeasonalParticles();
   }

   protected void reset() {
      this.lastHoverTime = 0L;
   }

   public void onMouseClick(double mouseX, double mouseY, int button) {
   }

   public void setTooltipText(String text) {
      this.tooltipText = text;
   }

   /** Wraps long descriptions so tooltips never extend past the screen edges. */
   private static List<String> wrapTooltipLines(String text, float maxWidth) {
      List<String> wrapped = new ArrayList<>();
      for (String rawLine : text.split("\n")) {
         if (rawLine.isBlank()) {
            wrapped.add("");
            continue;
         }
         String current = "";
         for (String word : rawLine.split(" ")) {
            if (word.isEmpty()) {
               continue;
            }
            String candidate = current.isEmpty() ? word : current + " " + word;
            if (FontRenderer.INSTANCE.getWidth(candidate) <= maxWidth) {
               current = candidate;
               continue;
            }
            if (!current.isEmpty()) {
               wrapped.add(current);
               current = "";
            }
            if (FontRenderer.INSTANCE.getWidth(word) <= maxWidth) {
               current = word;
               continue;
            }
            StringBuilder chunk = new StringBuilder();
            for (int charIndex = 0; charIndex < word.length(); charIndex++) {
               char next = word.charAt(charIndex);
               chunk.append(next);
               if (chunk.length() > 1
                  && FontRenderer.INSTANCE.getWidth(chunk.toString()) > maxWidth) {
                  wrapped.add(chunk.substring(0, chunk.length() - 1));
                  chunk.setLength(0);
                  chunk.append(next);
               }
            }
            current = chunk.toString();
         }
         if (!current.isEmpty()) {
            wrapped.add(current);
         }
      }
      return wrapped.isEmpty() ? List.of("") : wrapped;
   }

   @Override
   public void tick() {
      if (this.closing
         && System.currentTimeMillis() - this.transitionStartedAt >= TRANSITION_DURATION_MILLIS) {
         this.finishClose();
      }
   }

   /**
    * Ends the closing transition: restores the parent screen (or closes the
    * screen when there is none) and drops the reference.
    */
   private void finishClose() {
      for (Panel panel : this.panels) {
         panel.setDragging(false);
      }

      Screen parent = this.parentScreen;
      this.setParentScreen(null);
      if (parent != null) {
         ClientAccess.mc().setScreen(
            parent
         );
      } else {
         this.onClose();
      }
   }

   //#if MC_1_21_8
   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      double scale = GuiScaleUtils.calculateScaleMultiplier(this.guiScale);
      double scaledX = mouseX / scale;
      double scaledY = mouseY / scale;

      for (int panelIndex = this.panels.size() - 1; panelIndex >= 0; panelIndex--) {
         Panel panel = this.panels
            .get(panelIndex);
         panel.setDragging(false);
         panel.mouseReleased(
            scaledX, scaledY, button
         );
      }

      this.onMouseRelease(
         scaledX, scaledY, button
      );
      return super.mouseReleased(scaledX, scaledY, button);
   }

   @Override
   public boolean charTyped(char codePoint, int modifiers) {
      for (int panelIndex = this.panels.size() - 1; panelIndex >= 0; panelIndex--) {
         this.panels.get(panelIndex)
            .charTyped(codePoint);
      }

      return super.charTyped(codePoint, modifiers);
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.closing) {
         return false;
      }

      double scale = GuiScaleUtils.calculateScaleMultiplier(this.guiScale);
      double scaledX = mouseX / scale;
      double scaledY = mouseY / scale;
      boolean handledByScreen = super.mouseClicked(scaledX, scaledY, button);
      Panel clickedPanel = null;

      // Referansta oldugu gibi sadece en ustteki carpisan panel tiklamayi alir;
      // arkadaki panellerin ayni satiri birlikte degistirmesini engeller.
      for (int panelIndex = this.panels.size() - 1; panelIndex >= 0; panelIndex--) {
         Panel panel = this.panels
            .get(panelIndex);
         if (panel.isMouseOverHeader(scaledX, scaledY)
            || panel.isMouseOver(scaledX, scaledY)) {
            clickedPanel = panel;
            break;
         }
      }

      if (clickedPanel != null) {
         if (clickedPanel.isMouseOverHeader(scaledX, scaledY)
            && button == 0) {
            clickedPanel.setDragging(true);
            clickedPanel.dragOffsetX = (int)(
               scaledX
                  - clickedPanel.getX()
            );
            clickedPanel.dragOffsetY = (int)(
               scaledY
                  - clickedPanel.getY()
            );
         }

         clickedPanel.mouseClicked(
            scaledX, scaledY, button
         );
         this.panels.remove(clickedPanel);
         this.panels.add(clickedPanel);
      }

      this.reset();
      this.onMouseClick(
         scaledX, scaledY, button
      );
      return handledByScreen;
   }
   //#else
   @Override
   public boolean mouseReleased(MouseButtonEvent event) {
      event = new MouseButtonEvent(
         event.x()
            / GuiScaleUtils.calculateScaleMultiplier(this.guiScale),
         event.y()
            / GuiScaleUtils.calculateScaleMultiplier(this.guiScale),
         event.buttonInfo()
      );

      for (int panelIndex = this.panels.size() - 1; panelIndex >= 0; panelIndex--) {
         Panel panel = this.panels
            .get(panelIndex);
         panel.setDragging(false);
         panel.mouseReleased(
            event.x(), event.y(), event.button()
         );
      }

      this.onMouseRelease(
         event.x(), event.y(), event.button()
      );
      return super.mouseReleased(event);
   }

   @Override
   public boolean charTyped(CharacterEvent event) {
      // A codepoint above the BMP arrives as a surrogate pair; forwarding only
      // charAt(0) inserted half of it into text fields. Feed every char of the
      // codepoint instead, in order.
      String typedText = event.codepointAsString();
      for (int characterIndex = 0; characterIndex < typedText.length(); characterIndex++) {
         char typedCharacter = typedText.charAt(characterIndex);
         for (int panelIndex = this.panels.size() - 1; panelIndex >= 0; panelIndex--) {
            this.panels.get(panelIndex)
               .charTyped(typedCharacter);
         }
      }

      return super.charTyped(event);
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      if (this.closing) {
         return false;
      }

      event = new MouseButtonEvent(
         event.x()
            / GuiScaleUtils.calculateScaleMultiplier(this.guiScale),
         event.y()
            / GuiScaleUtils.calculateScaleMultiplier(this.guiScale),
         event.buttonInfo()
      );
      boolean handledByScreen = super.mouseClicked(event, doubleClick);
      Panel clickedPanel = null;

      // Referansta oldugu gibi sadece en ustteki carpisan panel tiklamayi alir;
      // arkadaki panellerin ayni satiri birlikte degistirmesini engeller.
      for (int panelIndex = this.panels.size() - 1; panelIndex >= 0; panelIndex--) {
         Panel panel = this.panels
            .get(panelIndex);
         if (panel.isMouseOverHeader(event.x(), event.y())
            || panel.isMouseOver(event.x(), event.y())) {
            clickedPanel = panel;
            break;
         }
      }

      if (clickedPanel != null) {
         if (clickedPanel.isMouseOverHeader(event.x(), event.y())
            && event.button() == 0) {
            clickedPanel.setDragging(true);
            clickedPanel.dragOffsetX = (int)(
               event.x()
                  - clickedPanel.getX()
            );
            clickedPanel.dragOffsetY = (int)(
               event.y()
                  - clickedPanel.getY()
            );
         }

         clickedPanel.mouseClicked(
            event.x(), event.y(), event.button()
         );
         this.panels.remove(clickedPanel);
         this.panels.add(clickedPanel);
      }

      this.reset();
      this.onMouseClick(
         event.x(), event.y(), event.button()
      );
      return handledByScreen;
   }
   //#endif

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      double scale = GuiScaleUtils.calculateScaleMultiplier(this.guiScale);
      mouseX /= scale;
      mouseY /= scale;
      if (verticalAmount != 0.0) {
         // Full Liquid (water.wtf DropdownGui): the wheel moves every category
         // column as a whole (p[1] += v * 18), so the header and rows move
         // together and the rows do not scroll inside the column.
         if (GuiStyle.isFullLiquid() && this instanceof ClickGuiScreen) {
            int columnDelta = (int)Math.round(verticalAmount * 18.0D);
            for (Panel columnPanel : this.panels) {
               if (columnPanel instanceof BoxPanel) {
                  // The experimental box stays centered; its module grid scrolls.
                  columnPanel.mouseScrolled(mouseX, mouseY, verticalAmount);
               } else {
                  columnPanel.setY(columnPanel.getY() + columnDelta);
               }
            }
            return true;
         }
         // Topmost panel first, and stop at the first one that consumes the
         // wheel: overlapping panels must not all scroll together.
         for (int panelIndex = this.panels.size() - 1; panelIndex >= 0; panelIndex--) {
            if (this.panels.get(panelIndex)
               .mouseScrolled(mouseX, mouseY, verticalAmount)) {
               break;
            }
         }
      }

      return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
   }

   public void renderContents(
//#if MC_1_21_11
      GuiGraphics graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick
//#else
      GuiGraphicsExtractor graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick
//#endif
   ) {
   }

   public void onMouseRelease(double mouseX, double mouseY, int button) {
   }

   public ArrayList<Panel> getPanels() {
      return this.panels;
   }

   public void setParentScreen(Screen screen) {
      this.parentScreen = screen;
   }

   @Override
   protected void init() {
      int screenWidth = ClientAccess.mc().getWindow().getGuiScaledWidth();
      int screenHeight = ClientAccess.mc().getWindow().getGuiScaledHeight();
      if (this.getParentScreen()
         != null) {
         //#if MC_1_21_8
         ((dev.tealaxdev.china.mixin.ScreenAccessor)this.getParentScreen())
            .cnclient$init(ClientAccess.mc(), screenWidth, screenHeight);
         //#else
         this.getParentScreen()
            .init(screenWidth, screenHeight);
         //#endif
      }

      if (!this.isWorldUnavailable()) {
         this.hoverMouseX
            .setValue(
               screenWidth
                  / 2.0F
            );
         this.hoverMouseY
            .setValue(
               screenHeight
                  / 2.0F
            );
      }

      this.panelDragging = false;
      this.getPanels()
         .forEach(panel -> panel.setDragging(false));
      this.guiScale = GuiStyle.isFuturePlus()
         ? this.calculateFuturePlusScale()
         : UIModule.INSTANCE.scaleSetting.getValue();
      this.closing = false;

      for (Panel panel : this.panels) {
         panel.init();
      }

      if (this.skipOpeningTransition) {
         this.transitionStartedAt = -TRANSITION_DURATION_MILLIS;
         this.skipOpeningTransition = false;
      } else {
         this.transitionStartedAt = System.currentTimeMillis();
      }
   }

   /**
    * Future+ layout: all category panels fill the screen width. The natural
    * panel layout is the same for every window, so one scale factor fits all
    * panels side by side, like the Future+ reference ClickGUI.
    */
   private float calculateFuturePlusScale() {
      double panelsWidth = 0.0D;
      int panelCount = this.panels.size();
      for (Panel panel : this.panels) {
         panelsWidth += panel.getWidth();
      }
      double naturalWidth = PANEL_START_X
         + panelsWidth
         + Math.max(0, panelCount - 1) * PANEL_GAP
         + 5.0D;
      double availableWidth = ClientAccess.mc().getWindow().getWidth()
         / (double)GuiScaleUtils.calculateGuiScale();
      if (panelCount == 0 || naturalWidth <= 0.0D || availableWidth <= 0.0D) {
         return 1.0F;
      }
      return (float)(availableWidth / naturalWidth);
   }

   protected boolean shouldForwardKeyToPanels() {
      return true;
   }

   //#if MC_1_21_8
   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      this.escapeCloseAllowed = true;

      if (this.shouldForwardKeyToPanels()) {
         for (int panelIndex = this.panels.size() - 1; panelIndex >= 0; panelIndex--) {
            this.panels.get(panelIndex)
               .keyPressed(keyCode);
         }
      }

      if (keyCode == GLFW.GLFW_KEY_ESCAPE && this.escapeCloseAllowed) {
         this.closeWithTransition();
      }

      return false;
   }
   //#else
   @Override
   public boolean keyPressed(KeyEvent event) {
      this.escapeCloseAllowed = true;

      if (this.shouldForwardKeyToPanels()) {
         for (int panelIndex = this.panels.size() - 1; panelIndex >= 0; panelIndex--) {
            this.panels.get(panelIndex)
               .keyPressed(event.key());
         }
      }

      if (event.key() == GLFW.GLFW_KEY_ESCAPE && this.escapeCloseAllowed) {
         this.closeWithTransition();
      }

      return false;
   }
   //#endif

   @Override
   public void onClose() {
      super.onClose();
      CursorType.STANDARD.apply();
   }

   /**
    * Restores the OS cursor when the screen is replaced. The transition close
    * path swaps screens with {@code setScreen}, which calls {@code removed()}
    * but never {@code onClose()}, so the last hover cursor (hand / I-beam)
    * used to stick on the parent screen.
    */
   @Override
   public void removed() {
      super.removed();
      CursorType.STANDARD.apply();
   }

   @Override
//#if MC_1_21_11
   public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
//#else
   public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//#endif
   }

   @Override
//#if MC_1_21_11
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
//#else
   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//#endif
      try {
         this.renderScreen(graphics, mouseX, mouseY, partialTick);
      } finally {
         // A panel that throws mid-render must not leave the swapped GUI scale
         // or projection active for the rest of the frame (and every later one,
         // since begin/restore are guarded by saved state). Both restores are
         // idempotent.
         RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
         GuiScaleUtils.restoreGuiScale();
//#if MC_1_21_11
         GuiProjectionUtils.restoreProjection();
//#endif
      }
   }

//#if MC_1_21_11
   private void renderScreen(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
//#else
   private void renderScreen(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//#endif
      PoseStack poseStack = GuiProjectionUtils.toPoseStack(graphics);
//#if MC_1_21_11
      // 1.21.11 draws this screen straight into the main target with our own
      // ortho projection. GameRendererMixin normally arms it; keeping the
      // begin/restore pair here makes the screen self-contained and keeps the
      // pose/depth state balanced if that hook is skipped.
      GuiProjectionUtils.beginGuiProjection();
//#else
//#endif
      this.hoverMouseX
         .setTarget(mouseX);
      this.hoverMouseY
         .setTarget(mouseY);
      float hoverX = this.hoverMouseX
         .updateAndGet();
      float hoverY = this.hoverMouseY
         .updateAndGet();
      poseStack.translate(
         0.0F,
         0.0F,
         SCREEN_CONTENT_DEPTH
      );
      cursor.apply();
      cursor = CursorType.STANDARD;
      this.seasonalParticles
         .removeIf(SnowflakeParticle::isExpired);
      if (this.seasonalParticles.size() < MAX_SEASONAL_PARTICLES) {
         this.seasonalParticles.add(new SnowflakeParticle());
      }

      RenderUtils.setRenderColor(
         1.0F,
         1.0F,
         1.0F,
         this.getTransitionOpacity()
      );
      float scale = (float)GuiScaleUtils.calculateScaleMultiplier(this.guiScale);
      // The GUI ortho projection spans these pose-space units (measured before
      // applyGuiScale changes the window scale).
      float projectionWidth = (float)ClientAccess.mc().getWindow().getWidth()
         / ClientAccess.mc().getWindow().getGuiScale();
      float projectionHeight = (float)ClientAccess.mc().getWindow().getHeight()
         / ClientAccess.mc().getWindow().getGuiScale();
      // Physical pixels per panel coordinate unit in the liquid glass target.
      float glassPixelScale = scale * (float)RenderTargetUtils.getRenderWidth() / projectionWidth;
      GuiScaleUtils.applyGuiScale(this.guiScale);
      poseStack.scale(
         scale,
         scale,
         1.0F
      );
      mouseX = (int)(mouseX / scale);
      mouseY = (int)(mouseY / scale);
      hoverX /= scale;
      hoverY /= scale;
      this.tooltipText = "";
      this.renderBackgroundOverlay(poseStack);
      if (UI.aeroSetting.getValue() && !GuiStyle.isFullLiquid() && !GuiStyle.isFuturePlus()) {
//#if MC_1_21_11
         this.renderAeroPanels(poseStack);
//#else
         this.renderAeroPanels(poseStack, graphics);
//#endif
      }

      float blurStrength = (GuiStyle.isFullLiquid() ? 2.0F : BLUR.getRadius())
         * this.getTransitionOpacity();
      boolean liquidGlass = UI.isLiquidGlassActive();
      if (!this.isClosing()
         && (BLUR.isToggled() || liquidGlass)) {
         GuiDrawUtils.flush();
         MaskShaderRenderer.renderBlur(
            () -> {
               for (Panel blurPanel : this.getPanels()) {
                  float expansion = blurPanel.getExpansionValue();
                  float expandedContentHeight = (
                        blurPanel.getHeight()
                           - blurPanel.getHeaderHeight()
                     )
                     * expansion;
                  float blurPanelHeight = blurPanel.getHeaderHeight()
                     + expandedContentHeight;
                  if (liquidGlass) {
                     // Match the rounded glass shape so the blur does not
                     // leave square corners behind the rounded panel.
                     GuiDrawUtils.fillRoundedRect(
                        poseStack,
                        blurPanel.getX(),
                        blurPanel.getY(),
                        blurPanel.getX() + blurPanel.getWidth(),
                        blurPanel.getY() + blurPanelHeight,
                        LiquidGlassRenderer.cornerRadius(
                           blurPanel.getWidth(),
                           blurPanelHeight
                        ),
                        -1
                     );
                  } else {
                     GuiDrawUtils.fillRect(
                        poseStack,
                        blurPanel.getX(),
                        blurPanel.getY(),
                        blurPanel.getX()
                           + blurPanel.getWidth(),
                        blurPanel.getY() + blurPanelHeight,
                        -1
                     );
                  }
               }

               for (float[] region : this.glassRegions) {
                  GuiDrawUtils.fillRoundedRect(
                     poseStack,
                     region[0],
                     region[1],
                     region[0] + region[2],
                     region[1] + region[3],
                     LiquidGlassRenderer.cornerRadius(region[2], region[3]),
                     -1
                  );
               }

               if (GuiStyle.isFullLiquid() && this instanceof ClickGuiScreen clickGui) {
                  float[] searchRect = clickGui.getFullLiquidSearchRect();
                  if (searchRect != null) {
                     GuiDrawUtils.fillRoundedRect(
                        poseStack,
                        searchRect[0],
                        searchRect[1],
                        searchRect[0] + searchRect[2],
                        searchRect[1] + searchRect[3],
                        searchRect[3] / 2.0F,
                        -1
                     );
                  }
               }

               GuiDrawUtils.flush();
            },
            blurStrength
         );
         if (liquidGlass) {
            LiquidGlassRenderer.reset();
            LiquidGlassRenderer.setOpacity(this.getTransitionOpacity());
            LiquidGlassRenderer.setFrosted(UI.frostedSetting.getValue());
            LiquidGlassRenderer.setCornerRadiusPx(
               (GuiStyle.isFullLiquid() ? FullLiquidStyle.CORNER_RADIUS : LiquidGlassRenderer.CORNER_RADIUS)
                  * glassPixelScale
            );
            for (Panel glassPanel : this.getPanels()) {
               float expansion = glassPanel.getExpansionValue();
               float expandedContentHeight = (
                     glassPanel.getHeight()
                        - glassPanel.getHeaderHeight()
                  )
                  * expansion;
               float left = glassPanel.getX() * scale;
               float top = glassPanel.getY() * scale;
               float right = (glassPanel.getX() + glassPanel.getWidth()) * scale;
               float bottom = (glassPanel.getY()
                     + glassPanel.getHeaderHeight()
                     + expandedContentHeight) * scale;
               LiquidGlassRenderer.addPanel(
                  left / projectionWidth,
                  1.0F - bottom / projectionHeight,
                  right / projectionWidth,
                  1.0F - top / projectionHeight
               );
            }
            for (float[] region : this.glassRegions) {
               float left = region[0] * scale;
               float top = region[1] * scale;
               float right = (region[0] + region[2]) * scale;
               float bottom = (region[1] + region[3]) * scale;
               LiquidGlassRenderer.addPanel(
                  left / projectionWidth,
                  1.0F - bottom / projectionHeight,
                  right / projectionWidth,
                  1.0F - top / projectionHeight
               );
            }
            if (GuiStyle.isFullLiquid() && this instanceof ClickGuiScreen clickGui) {
               float[] searchRect = clickGui.getFullLiquidSearchRect();
               if (searchRect != null) {
                  float searchLeft = searchRect[0] * scale;
                  float searchTop = searchRect[1] * scale;
                  float searchRight = (searchRect[0] + searchRect[2]) * scale;
                  float searchBottom = (searchRect[1] + searchRect[3]) * scale;
                  LiquidGlassRenderer.addPanel(
                     searchLeft / projectionWidth,
                     1.0F - searchBottom / projectionHeight,
                     searchRight / projectionWidth,
                     1.0F - searchTop / projectionHeight
                  );
               }
            }
            if (LiquidGlassRenderer.hasPanels()) {
               LiquidGlassRenderer.render();
            }
         }
      }

      if (Season.WINTER
         .containsMonth(LocalDate.now().getMonthValue())) {
         for (SnowflakeParticle particle : this.seasonalParticles) {
            particle.render(poseStack);
         }
      }

      for (Panel panel : this.panels) {
         panel.updateDragPosition(mouseX, mouseY);
         panel.render(poseStack, mouseX, mouseY);
      }

      if (!this.tooltipText.isBlank()) {
         GuiDrawUtils.flush();
         float scaledWidth = GuiScaleUtils.getScaledWidth();
         float maxTooltipWidth = Math.max(90.0F, Math.min(180.0F, scaledWidth * 0.45F));
         List<String> tooltipLines = wrapTooltipLines(this.tooltipText, maxTooltipWidth);
         float tooltipWidth = 0.0F;

         for (String tooltipLine : tooltipLines) {
            float lineWidth = FontRenderer.INSTANCE
               .getWidth(tooltipLine);
            if (lineWidth > tooltipWidth) {
               tooltipWidth = lineWidth;
            }
         }

         float tooltipLeft = hoverX + 9.0F;
         if (tooltipLeft + tooltipWidth + 10.0F > scaledWidth) {
            tooltipLeft = hoverX - tooltipWidth - 2.0F;
         }
         if (tooltipLeft < 2.0F) {
            tooltipLeft = 2.0F;
         }
         float tooltipRight = Math.min(scaledWidth - 2.0F, tooltipLeft + tooltipWidth + 10.0F);

         float blurLeft = tooltipLeft;
         float blurRight = tooltipRight;
         float lineHeight = FontRenderer.INSTANCE.getHeight() + 1.0F;
         float tooltipTop = hoverY - 1.0F;
         float tooltipBottom = tooltipTop + lineHeight * tooltipLines.size();
         float maxTooltipY = GuiScaleUtils.getScaledHeight() - 2.0F;
         if (tooltipBottom > maxTooltipY) {
            tooltipTop = Math.max(2.0F, tooltipTop - (tooltipBottom - maxTooltipY));
            tooltipBottom = tooltipTop + lineHeight * tooltipLines.size();
         }
         int blurY = (int)tooltipTop;
         final float blurBottom = tooltipBottom;
         MaskShaderRenderer.renderBlur(
            () -> {
               GuiDrawUtils.fillRect(
                  poseStack,
                  blurLeft,
                  blurY - 1.0F,
                  blurRight,
                  blurBottom,
                  ColorUtils.packArgb(10, 10, 10, 140)
               );
               GuiDrawUtils.flush();
            },
            6.0F
         );
         poseStack.pushPose();
         poseStack.translate(0.0F, 0.0F, TOOLTIP_BACKGROUND_DEPTH);
         GuiDrawUtils.fillRect(
            poseStack,
            tooltipLeft,
            tooltipTop,
            tooltipRight,
            tooltipBottom,
            new Color(10, 10, 10, 80)
         );
         int lineIndex = 0;

         for (String tooltipLine : tooltipLines) {
            FontRenderer.INSTANCE
               .drawWithShadow(
                  poseStack,
                  tooltipLine,
                  tooltipLeft
                     + 1.0F,
                  tooltipTop
                     + (
                           FontRenderer.INSTANCE
                                 .getHeight()
                              + 1.0F
                        )
                        * lineIndex,
                  Color.white
               );
            lineIndex++;
         }

         this.lastHoverTime = System.currentTimeMillis();
         poseStack.popPose();
      } else if (this.lastHoverTime != 0L
         && System.currentTimeMillis() > this.lastHoverTime + 750L) {
         this.lastHoverTime = 0L;
      }

      this.renderContents(graphics, poseStack, mouseX, mouseY, partialTick);
      GuiDrawUtils.flush();
      RenderUtils.setRenderColor(
         1.0F,
         1.0F,
         1.0F,
         1.0F
      );
      GuiScaleUtils.restoreGuiScale();
      poseStack.translate(
         0.0F,
         0.0F,
         -SCREEN_CONTENT_DEPTH
      );
//#if MC_1_21_11
      GuiProjectionUtils.restoreProjection();
//#else
//#endif
   }

   public void open() {
      if (ClientAccess.mc().screen instanceof ClientScreen previousScreen) {
         this.setParentScreen(
            previousScreen.parentScreen
         );
         previousScreen.setParentScreen(null);
         this.skipOpeningTransition = true;
      } else {
         this.setParentScreen(
            ClientAccess.mc().screen
         );
      }

      ClientAccess.mc().setScreen(this);
      if (GuiStyle.isFullLiquid() && this instanceof ClickGuiScreen) {
         dev.tealaxdev.china.client.audio.FullLiquidSounds.play(dev.tealaxdev.china.client.audio.FullLiquidSounds.Sound.OPEN);
      }
   }

   public void closeWithTransition() {
      if (!this.closing) {
         if (GuiStyle.isFullLiquid() && this instanceof ClickGuiScreen) {
            dev.tealaxdev.china.client.audio.FullLiquidSounds.play(dev.tealaxdev.china.client.audio.FullLiquidSounds.Sound.CLOSE);
         }
         this.panelDragging = false;
         this.transitionStartedAt = System.currentTimeMillis();
         if (UIModule.INSTANCE.isToggled()) {
            UIModule.INSTANCE
               .toggle();
         }
      } else {
         // A second close request (double Esc, UI key while the fade runs)
         // used to call onClose() directly, which dropped the parent screen
         // instead of returning to it.
         this.finishClose();
         return;
      }

      this.closing = true;
   }

   public void resetPanelPositions() {
      this.resetSeasonalParticles();
      this.panels
         .sort(
            Comparator.comparing(
               (Object panelEntry) -> panelEntry instanceof ModuleCategoryPanel categoryPanel
                  ? categoryPanel.category.ordinal()
                  : 100
            )
         );
      boolean fullLiquid = GuiStyle.isFullLiquid();
      int startX = fullLiquid ? FullLiquidStyle.START_X : PANEL_START_X;
      int startY = fullLiquid ? FullLiquidStyle.START_Y : PANEL_START_Y;
      int gap = fullLiquid ? FullLiquidStyle.PANEL_GAP : PANEL_GAP;
      int panelX = startX;

      for (Panel panel : this.panels) {
         panel.setX(
            panelX
         );
         panel.setY(startY);
         panelX += panel.getWidth()
            + gap;
      }
   }

   /**
    * Horizontal scissor bands that approximate a rounded rectangle. Used to
    * clip the aero shine and the panel rows so their corners follow the rounded
    * liquid glass card. The corner bands are one GUI unit tall so the curve has
    * no square steps.
    */
   public static List<float[]> roundedClipBands(
      float left, float top, float right, float bottom, float radius
   ) {
      List<float[]> bands = new ArrayList<>();
      float width = right - left;
      float height = bottom - top;
      float cornerRadius = Math.min(Math.max(radius, 0.0F), Math.min(width, height) / 2.0F);
      if (cornerRadius <= 0.0F) {
         bands.add(new float[]{left, top, right, bottom});
         return bands;
      }
      int cornerBands = Math.max(1, Math.min(32, (int)Math.ceil(cornerRadius)));
      float bandHeight = cornerRadius / cornerBands;
      for (int index = 0; index < cornerBands; index++) {
         float bandTop = top + index * bandHeight;
         float bandBottom = bandTop + bandHeight;
         float inset = cornerInset(cornerRadius, cornerRadius - (bandTop - top));
         bands.add(new float[]{left + inset, bandTop, right - inset, bandBottom});
      }
      if (bottom - cornerRadius > top + cornerRadius) {
         bands.add(new float[]{left, top + cornerRadius, right, bottom - cornerRadius});
      }
      for (int index = 0; index < cornerBands; index++) {
         float bandBottom = bottom - index * bandHeight;
         float bandTop = bandBottom - bandHeight;
         float inset = cornerInset(cornerRadius, cornerRadius - (bottom - bandBottom));
         bands.add(new float[]{left + inset, bandTop, right - inset, bandBottom});
      }
      return bands;
   }

   private static float cornerInset(float radius, float verticalDistance) {
      float remaining = radius * radius - verticalDistance * verticalDistance;
      return radius - (float)Math.sqrt(Math.max(remaining, 0.0F));
   }

//#if MC_1_21_11
   public void renderAeroPanels(PoseStack poseStack) {
//#else
   // 26.1.2: la ruta inmediata (ClientRenderTypes.image + bufferSource + endBatch) ya no pinta en el
   // pase gui, asi que el quad del aero nunca llegaba a pantalla. Se reescribe con la ruta vanilla
   // 26.1.2 de GuiGraphicsExtractor: enableScissor + blit(RenderPipelines.GUI_TEXTURED, id, x, y,
   // u, v, w, h, uSpan, vSpan, texW, texH, color). La textura se muestrea COMPLETA (uSpan=vSpan=1920,
   // 1440 = dimensiones nativas de aero.png) sobre un rect de 600x450, igual que el drawTexture viejo.
   // PARIDAD DE COORDENADAS: los fills del clickgui van por poseStack.last() con el multiplicador de
   // GuiScaleUtils aplicado; el blit y el scissor del extractor se transforman con graphics.pose(),
   // asi que se replica el mismo scaleMultiplier ahi. NOTA: enableScissor 26.1.2 es (x0, y0, x1, y1)
   // (bytecode: ScreenRectangle(x, x1-x, y, y1-y)), NO (x, y, w, h).
   public void renderAeroPanels(PoseStack poseStack, GuiGraphicsExtractor graphics) {
//#endif
      int textureAlpha = RenderUtils.getRenderColor()[3]
         / (2);
      int textureColor = ARGB.color(textureAlpha, -1);
//#if MC_1_21_11
//#else
      float scaleMultiplier = (float)GuiScaleUtils.calculateScaleMultiplier(this.guiScale);
//#endif

      for (Panel panel : this.getPanels()) {
         int outlinePadding = UI.lineSetting.getValue() ? 2 : 0;
         int panelX = panel.getX();
         int panelY = panel.getY();
         float expansion = panel.getExpansionValue();
         float contentHeight = panel.getHeight()
            - panel.getHeaderHeight();
         float panelWidth = panel.getWidth();
         if (UI.lineSetting.getValue()) {
            panelX--;
            panelY--;
            panelWidth += 2.0F;
         } else {
            contentHeight -= outlinePadding;
         }

         contentHeight *= expansion;
         // With liquid glass the panel is a rounded card. Clip the aero shine
         // to the same rounded shape, in horizontal bands, so its square
         // corners do not show outside the rounded panel.
         boolean roundedAero = UI.isLiquidGlassActive();
         float visualHeight = panel.getHeaderHeight()
            + (panel.getHeight() - panel.getHeaderHeight()) * expansion;
         List<float[]> clipBands = roundedAero
            ? roundedClipBands(
               panel.getX(),
               panel.getY(),
               panel.getX() + panel.getWidth(),
               panel.getY() + visualHeight,
               LiquidGlassRenderer.cornerRadius(panel.getWidth(), visualHeight)
            )
            : List.of(new float[]{
               panelX,
               panelY,
               panelX + panelWidth,
               panelY + (float)Math.floor(panel.getHeaderHeight() + contentHeight + outlinePadding)
            });
         // The aero texture only covered the top 450 units, so taller panels
         // had a dark bottom band and dark bottom corners. Sample further down
         // the texture so the shine reaches the bottom of the panel.
         int aeroHeight = Math.min(
            1440,
            Math.max(450, (int)Math.ceil(visualHeight) + 16)
         );
//#if MC_1_21_11
         poseStack.pushPose();
         poseStack.translate(panelX, panelY, 0.0F);
         for (float[] band : clipBands) {
            // Shrink the band to an integer rectangle inside the rounded
            // shape so the aero never spills past the corner curve.
            int bandX = (int)Math.ceil(band[0]);
            int bandY = (int)Math.ceil(band[1]);
            int bandWidth = (int)Math.floor(band[2]) - bandX;
            int bandHeight = (int)Math.floor(band[3]) - bandY;
            if (bandWidth <= 0 || bandHeight <= 0) {
               continue;
            }
            ScissorStack.push(bandX, bandY, bandWidth, bandHeight);
            GuiDrawUtils.drawTexture(
               poseStack,
               AERO_TEXTURE,
               (int)(-300.0F + panelX / 3.0F),
               0,
               0.0F,
               0.0F,
               600,
               aeroHeight,
               600,
               aeroHeight,
               1920,
               1440,
               textureColor
            );
            RenderUtils.getEntityBuffers().endBatch();
            ScissorStack.pop();
         }
         poseStack.popPose();
//#else
         graphics.pose().pushMatrix();
         graphics.pose().scale(scaleMultiplier, scaleMultiplier);
         for (float[] band : clipBands) {
            // Shrink the band to an integer rectangle inside the rounded
            // shape so the aero never spills past the corner curve.
            int bandX = (int)Math.ceil(band[0]);
            int bandY = (int)Math.ceil(band[1]);
            int bandRight = (int)Math.floor(band[2]);
            int bandBottom = (int)Math.floor(band[3]);
            if (bandRight <= bandX || bandBottom <= bandY) {
               continue;
            }
            graphics.enableScissor(bandX, bandY, bandRight, bandBottom);
            graphics.blit(
               RenderPipelines.GUI_TEXTURED,
               AERO_TEXTURE,
               panelX + (-300 + (int)((float)panelX / 3.0F)),
               panelY,
               0.0F,
               0.0F,
               600,
               aeroHeight,
               1920,
               1440,
               1920,
               1440,
               textureColor
            );
            graphics.disableScissor();
         }
         graphics.pose().popMatrix();
//#endif
      }
   }

   public void renderBackgroundOverlay(PoseStack poseStack) {
      GuiDrawUtils.fillRect(
         poseStack,
         0.0F,
         0.0F,
         GuiScaleUtils.getScaledWidth(),
         GuiScaleUtils.getScaledHeight(),
         GuiStyle.backdropTint()
      );
      GuiDrawUtils.fillVerticalGradient(
         poseStack,
         0.0F,
         0.0F,
         GuiScaleUtils.getScaledWidth(),
         GuiScaleUtils.getScaledHeight(),
         ColorUtils.toArgb(
            GuiStyle.backdropGradient(), 0
         ),
         GuiStyle.backdropGradient()
            .hashCode()
      );
      GuiDrawUtils.flush(false);
   }

}

