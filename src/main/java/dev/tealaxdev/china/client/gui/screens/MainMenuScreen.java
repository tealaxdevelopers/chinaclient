//#if MC_1_21_8
package dev.tealaxdev.china.client.gui.screens;

public class MainMenuScreen extends ClientScreen {
}
//#else
package dev.tealaxdev.china.client.gui.screens;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.realmsclient.RealmsMainScreen;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.CNClient;
import dev.tealaxdev.china.client.commands.PanicCommand;
import dev.tealaxdev.china.client.gui.FullLiquidStyle;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.modules.client.HUDModule;
import dev.tealaxdev.china.client.modules.client.UIModule;
import dev.tealaxdev.china.client.modules.hud.WatermarkModule;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.render.GuiScaleUtils;
import dev.tealaxdev.china.client.render.LiquidGlassRenderer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.model.geom.ModelLayers;
//#if MC_26_2
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Unit;
//#else
import net.minecraft.client.model.player.PlayerModel;
//#endif
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

public class MainMenuScreen extends ClientScreen {
   private static final int PANEL_HEIGHT = 156;
   private static final int BUTTON_START = 40;
   private static final int ROW_STEP = 22;
   private static final int BUTTON_HEIGHT = 18;
   private static final int INSET = 10;
   private static final int GAP = 4;
   public static final int SWITCH_WIDTH = 14;
   public static final int SWITCH_HEIGHT = 14;
   private static boolean vanillaMenu;
   private int switchY;

   private final List<MenuButton> buttons = new ArrayList<>();
   private int panelX;
   private int panelY;
   private int panelW;
   private int avatarX;
   private int avatarY;
   private int avatarW;
   private int avatarH;
   private AccountSkinWidget widget;
   private int widgetW;
   private int widgetH;
//#if MC_26_2
   private AnimatedSkinModel skinModel;
   private boolean skinModelSlim;
//#else
   private PlayerModel wideModel;
   private PlayerModel slimModel;
//#endif
   private float yaw;
   private float pitch;
   private long lastFrame;

   private static CompletableFuture<Optional<PlayerSkin>> skinFuture;
   private static PlayerSkin resolvedSkin;
   private static Object account;
   private static long retryAt;

   private record MenuButton(int x, int y, int w, int h, Runnable action) {
      boolean contains(double mx, double my) {
         return mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + this.h;
      }
   }

   public MainMenuScreen() {
   }

   public static boolean isVanillaMenu() {
      return vanillaMenu;
   }

   public static void setVanillaMenu(boolean value) {
      vanillaMenu = value;
   }

   private void addButton(int row, int col, int columns, String label, Runnable action) {
      int inner = this.panelW - 2 * INSET;
      int content = inner - (columns - 1) * GAP;
      int bx = this.panelX + INSET + col * GAP + content * col / columns;
      int bw = content * (col + 1) / columns - content * col / columns;
      int by = this.panelY + BUTTON_START + row * ROW_STEP;
      this.buttons.add(new MenuButton(bx, by, bw, BUTTON_HEIGHT, action));
   }

   @Override
   protected void init() {
      super.init();
      Minecraft mc = ClientAccess.mc();
      double mul = GuiScaleUtils.calculateScaleMultiplier(this.guiScale);
      int sw = (int)(mc.getWindow().getGuiScaledWidth() / mul);
      int sh = (int)(mc.getWindow().getGuiScaledHeight() / mul);
      int gap = 12;
      int available = sw - 24 - gap;
      int pw = Math.min(264, Math.max(180, available * 2 / 3));
      int aw = Math.min(180, available - pw);
      if (sw < 300 || sh < 180 || aw < 40) {
         pw = Math.max(1, Math.min(264, sw - 24));
         aw = 0;
      }
      int left = Math.max(0, (sw - pw - gap - aw) / 2);
      this.panelW = pw;
      this.panelX = left;
      this.panelY = Math.max(0, (sh - PANEL_HEIGHT - 22) / 2);
      this.avatarX = left + pw + gap;
      this.avatarH = Math.min(246, Math.max(PANEL_HEIGHT, sh - 36));
      this.avatarY = Math.max(0, (sh - this.avatarH - 22) / 2);
      this.avatarW = aw;
      this.clearGlassRegions();
      this.buttons.clear();
      this.addButton(0, 0, 1, Component.translatable("menu.singleplayer").getString(), () -> ClientAccess.mc().setScreen(new SelectWorldScreen(this)));
      this.addButton(1, 0, 1, Component.translatable("menu.multiplayer").getString(), this::openMultiplayer);
      this.addButton(2, 0, 2, Component.translatable("menu.online").getString(), () -> ClientAccess.mc().setScreen(new RealmsMainScreen(this)));
      this.addButton(2, 1, 2, Component.translatable("menu.options").getString(), this::openOptions);
      this.addButton(3, 0, 1, Component.translatable("menu.quit").getString(), () -> ClientAccess.mc().stop());
      this.switchY = Math.max(2, sh - SWITCH_HEIGHT - 2);
      if (UIModule.INSTANCE != null && UIModule.INSTANCE.isLiquidGlassActive()) {
         this.addGlassRegion(this.panelX, this.panelY, this.panelW, PANEL_HEIGHT);
         for (MenuButton entry : this.buttons) {
            this.addGlassRegion(entry.x(), entry.y(), entry.w(), entry.h());
         }
         this.addGlassRegion(2, this.switchY, SWITCH_WIDTH, SWITCH_HEIGHT);
      }
      this.widget = null;
//#if MC_26_2
      this.skinModel = null;
//#else
      this.wideModel = null;
      this.slimModel = null;
//#endif
      this.yaw = 0.0F;
      this.pitch = 0.0F;
      this.lastFrame = 0L;
   }

   private void openMultiplayer() {
      Minecraft mc = ClientAccess.mc();
      Screen next = mc.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(this) : new SafetyScreen(this);
      mc.setScreen(next);
   }

   private void openOptions() {
      Minecraft mc = ClientAccess.mc();
      //#if MC_1_21_11
      mc.setScreen(new OptionsScreen(this, mc.options));
      //#else
      mc.setScreen(new OptionsScreen(this, mc.options, false));
      //#endif
   }

   @Override
   public void onMouseClick(double mouseX, double mouseY, int button) {
      if (button != 0) {
         return;
      }
      if (isInSwitch(mouseX, mouseY)) {
         vanillaMenu = true;
         ClientAccess.mc().setScreen(new TitleScreen());
         return;
      }
      for (MenuButton entry : this.buttons) {
         if (entry.contains(mouseX, mouseY)) {
            entry.action().run();
            return;
         }
      }
   }

   @Override
   public void renderBackgroundOverlay(PoseStack poseStack) {
      Color accent = GuiStyle.accentSolid();
      Color top = mixColor(new Color(0x0B, 0x09, 0x12), accent, 0.26F);
      GuiDrawUtils.fillVerticalGradient(
         poseStack, 0.0F, 0.0F, GuiScaleUtils.getScaledWidth(), GuiScaleUtils.getScaledHeight(),
         top.hashCode(), 0xFF07060C
      );
      GuiDrawUtils.fillVerticalGradient(
         poseStack, 0.0F, 0.0F, GuiScaleUtils.getScaledWidth(), GuiScaleUtils.getScaledHeight(),
         0x1A07060C, 0x3007060C
      );
      super.renderBackgroundOverlay(poseStack);
   }

   private static Color mixColor(Color from, Color to, float amount) {
      return new Color(
         Math.round(from.getRed() + (to.getRed() - from.getRed()) * amount),
         Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * amount),
         Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * amount),
         255
      );
   }

   @Override
//#if MC_1_21_11
   public void renderContents(GuiGraphics graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
//#else
   public void renderContents(GuiGraphicsExtractor graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
//#endif
      Color accent = GuiStyle.accentSolid();
      boolean liquid = UIModule.INSTANCE != null && UIModule.INSTANCE.isLiquidGlassActive();
      // Glass panel with title and version.
      float panelRadius = liquid ? LiquidGlassRenderer.cornerRadius(this.panelW, PANEL_HEIGHT) : 6.0F;
      int panelFill = liquid ? FullLiquidStyle.ROW_BODY.hashCode() : 0xA80E0C16;
      GuiDrawUtils.fillRoundedRect(poseStack, this.panelX, this.panelY, this.panelX + this.panelW, this.panelY + PANEL_HEIGHT, panelRadius, panelFill);
      GuiDrawUtils.drawRoundedRectOutline(poseStack, this.panelX, this.panelY, this.panelX + this.panelW, this.panelY + PANEL_HEIGHT, panelRadius, 1.0F, liquid ? 0x55FFFFFF : 0x40FFFFFF);
      String title = CNClient.NAME;
      String version = "v" + CNClient.VERSION;
      float titleW = FontRenderer.INSTANCE.getWidth(title);
      FontRenderer.INSTANCE.drawWithShadow(
         poseStack, title, this.panelX + (this.panelW - titleW) / 2.0F, this.panelY + 8.0F, Color.white
      );
      float versionW = FontRenderer.INSTANCE.getWidth(version);
      FontRenderer.INSTANCE.drawWithShadow(
         poseStack, version, this.panelX + (this.panelW - versionW) / 2.0F, this.panelY + 23.0F, new Color(174, 168, 190)
      );

      // Native-style glass buttons.
      for (int index = 0; index < this.buttons.size(); index++) {
         MenuButton entry = this.buttons.get(index);
         boolean hovered = entry.contains(mouseX, mouseY);
         float buttonRadius = liquid ? LiquidGlassRenderer.cornerRadius(entry.w(), entry.h()) : 4.0F;
         int hoverFill = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), liquid ? 90 : 120).hashCode();
         int fill;
         if (liquid) {
            fill = hovered ? hoverFill : 0x50101216;
         } else {
            fill = hovered ? hoverFill : 0x481B1828;
         }
         GuiDrawUtils.fillRoundedRect(poseStack, entry.x(), entry.y(), entry.x() + entry.w(), entry.y() + entry.h(), buttonRadius, fill);
         GuiDrawUtils.drawRoundedRectOutline(poseStack, entry.x(), entry.y(), entry.x() + entry.w(), entry.y() + entry.h(), buttonRadius, 1.0F, hovered ? 0x99FFFFFF : (liquid ? 0x40FFFFFF : 0x30FFFFFF));
         String label = this.buttonLabel(index);
         float labelW = FontRenderer.INSTANCE.getWidth(label);
         FontRenderer.INSTANCE.drawWithShadow(
            poseStack, label, entry.x() + (entry.w() - labelW) / 2.0F,
            entry.y() + (entry.h() - FontRenderer.INSTANCE.getHeight()) / 2.0F, Color.white
         );
      }

      if (this.avatarW > 0) {
         this.renderAvatar(graphics, poseStack, mouseX, mouseY);
      }
      drawSwitchButton(poseStack, 2, this.switchY, mouseX, mouseY, liquid);
      renderWatermarks(poseStack);
      GuiDrawUtils.flush();
   }

   private boolean isInSwitch(double mouseX, double mouseY) {
      return mouseX >= 2.0 && mouseX < 2.0 + SWITCH_WIDTH && mouseY >= this.switchY && mouseY < this.switchY + SWITCH_HEIGHT;
   }

   private static void renderWatermarks(PoseStack poseStack) {
      if (PanicCommand.unloaded) {
         return;
      }
      Minecraft mc = ClientAccess.mc();
      // Client watermark in the top-left corner, like the in-game HUD.
      WatermarkModule watermark = ClientContext.getModule(WatermarkModule.class);
      HUDModule hud = ClientContext.getModule(HUDModule.class);
      if (watermark != null && hud != null) {
         int hudColor = hud.fadeSetting.getValue().getColor(hud, 0.0F).getRGB();
         String clientName = watermark.getClientName();
         GuiDrawUtils.drawText(poseStack, clientName, 2, 2, hudColor, true);
         GuiDrawUtils.drawText(poseStack, " " + watermark.getVersionText(), 2 + mc.font.width(clientName), 2, 0xFFFFFFFF, true);
      }
      // White Minecraft watermark in the bottom-left corner, like the normal menu.
      String minecraft = "Minecraft " + SharedConstants.getCurrentVersion().name();
      GuiDrawUtils.drawText(
         poseStack, minecraft, 2 + SWITCH_WIDTH + 4, GuiScaleUtils.getScaledHeight() - 10, 0xFFFFFFFF, true
      );
   }

   public static void drawSwitchButton(PoseStack poseStack, int x, int y, int mouseX, int mouseY, boolean liquid) {
      boolean hovered = mouseX >= x && mouseX < x + SWITCH_WIDTH && mouseY >= y && mouseY < y + SWITCH_HEIGHT;
      float radius = liquid ? LiquidGlassRenderer.cornerRadius(SWITCH_WIDTH, SWITCH_HEIGHT) : 4.0F;
      int fill = hovered ? 0x66FFFFFF : (liquid ? 0x50101216 : 0x481B1828);
      GuiDrawUtils.fillRoundedRect(poseStack, x, y, x + SWITCH_WIDTH, y + SWITCH_HEIGHT, radius, fill);
      GuiDrawUtils.drawRoundedRectOutline(
         poseStack, x, y, x + SWITCH_WIDTH, y + SWITCH_HEIGHT, radius, 1.0F, hovered ? 0x99FFFFFF : 0x40FFFFFF
      );
      drawRefreshIcon(poseStack, x + SWITCH_WIDTH * 0.5F, y + SWITCH_HEIGHT * 0.5F, 3.4F, 0xFFFFFFFF);
      GuiDrawUtils.flush();
   }

   private static void drawRefreshIcon(PoseStack poseStack, float centerX, float centerY, float radius, int color) {
      drawArcArrow(poseStack, centerX, centerY, radius, -55.0, 115.0, color);
      drawArcArrow(poseStack, centerX, centerY, radius, 125.0, 295.0, color);
   }

   private static void drawArcArrow(PoseStack poseStack, float cx, float cy, float radius, double startDeg, double endDeg, int color) {
      int segments = 9;
      float previousX = cx + radius * (float)Math.cos(Math.toRadians(startDeg));
      float previousY = cy + radius * (float)Math.sin(Math.toRadians(startDeg));
      for (int index = 1; index <= segments; index++) {
         double angle = Math.toRadians(startDeg + (endDeg - startDeg) * index / segments);
         float x = cx + radius * (float)Math.cos(angle);
         float y = cy + radius * (float)Math.sin(angle);
         GuiDrawUtils.drawLine(poseStack, previousX, previousY, x, y, 1.1F, color);
         previousX = x;
         previousY = y;
      }
      double tangent = Math.toRadians(endDeg + 90.0);
      float tx = (float)Math.cos(tangent);
      float ty = (float)Math.sin(tangent);
      float nx = -ty;
      float ny = tx;
      float wing = 1.8F;
      GuiDrawUtils.drawLine(poseStack, previousX, previousY, previousX - tx * wing + nx * wing * 0.8F, previousY - ty * wing + ny * wing * 0.8F, 1.1F, color);
      GuiDrawUtils.drawLine(poseStack, previousX, previousY, previousX - tx * wing - nx * wing * 0.8F, previousY - ty * wing - ny * wing * 0.8F, 1.1F, color);
   }

   private String buttonLabel(int index) {
      return switch (index) {
         case 0 -> Component.translatable("menu.singleplayer").getString();
         case 1 -> Component.translatable("menu.multiplayer").getString();
         case 2 -> Component.translatable("menu.online").getString();
         case 3 -> Component.translatable("menu.options").getString();
         default -> Component.translatable("menu.quit").getString();
      };
   }

//#if MC_1_21_11
   private void renderAvatar(GuiGraphics graphics, PoseStack poseStack, int mouseX, int mouseY) {
//#else
   private void renderAvatar(GuiGraphicsExtractor graphics, PoseStack poseStack, int mouseX, int mouseY) {
//#endif
      Minecraft mc = ClientAccess.mc();
      long now = System.nanoTime();
      PlayerSkin skin = resolveSkin(mc, now);
      float mul = (float)GuiScaleUtils.calculateScaleMultiplier(this.guiScale);
      int modelH = Math.min(this.avatarH - 10, Math.round(this.avatarW * 2.4F));
      if (modelH < 60) {
         return;
      }
      int top = Math.round(this.avatarY + (this.avatarH - modelH - 10) / 2.0F);
      int widgetTop = top + 10;
      float centerX = this.avatarX + this.avatarW * 0.5F;
      if (skin != null) {
         float dt = this.lastFrame == 0L ? 0.016F : (now - this.lastFrame) / 1_000_000_000.0F;
         this.lastFrame = now;
         float headY = widgetTop + modelH * 0.15F;
         float targetYaw = aim(mouseX - centerX, this.avatarW * 0.65F, 0.72F);
         float targetPitch = aim(mouseY - headY, modelH * 0.55F, 0.38F);
         this.yaw = smooth(this.yaw, targetYaw, dt);
         this.pitch = smooth(this.pitch, targetPitch, dt);
         int rawX = Math.round(this.avatarX * mul);
         int rawY = Math.round(widgetTop * mul);
         int rawW = Math.max(1, Math.round(this.avatarW * mul));
         int rawH = Math.max(1, Math.round(modelH * mul));
         float scale = 0.97F * rawH / 2.08F;
//#if MC_26_2
         boolean slim = skin.model() == PlayerModelType.SLIM;
         if (this.skinModel == null || this.skinModelSlim != slim) {
            this.skinModel = new AnimatedSkinModel(mc.getEntityModels(), slim);
            this.skinModelSlim = slim;
         }
         this.skinModel.yaw = -this.yaw;
         this.skinModel.pitch = this.pitch;
         graphics.skin(
            this.skinModel, skin.body().texturePath(), scale, -5.0F, 30.0F, -1.0625F,
            rawX, rawY, rawX + rawW, rawY + rawH
         );
//#else
         boolean slim = skin.model() == PlayerModelType.SLIM;
         if (this.wideModel == null) {
            this.wideModel = new PlayerModel(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
            this.slimModel = new PlayerModel(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER_SLIM), true);
         }
         PlayerModel model = slim ? this.slimModel : this.wideModel;
         model.head.yRot = -this.yaw;
         model.head.xRot = this.pitch;
         if (!model.head.hasChild("hat")) {
            model.hat.yRot = -this.yaw;
            model.hat.xRot = this.pitch;
         }
//#if MC_1_21_11
         graphics.submitSkinRenderState(
            model, skin.body().texturePath(), scale, -5.0F, 30.0F, -1.0625F,
            rawX, rawY, rawX + rawW, rawY + rawH
         );
//#else
         graphics.skin(
            model, skin.body().texturePath(), scale, -5.0F, 30.0F, -1.0625F,
            rawX, rawY, rawX + rawW, rawY + rawH
         );
//#endif
//#endif
      } else {
         String loading = "Loading skin...";
         FontRenderer.INSTANCE.drawWithShadow(
            poseStack, loading, centerX - FontRenderer.INSTANCE.getWidth(loading) / 2.0F,
            widgetTop + modelH / 2.0F, new Color(200, 195, 210)
         );
      }

      // Username above the model, in a name tag pill.
      String name = mc.getUser().getName();
      float nameWidth = FontRenderer.INSTANCE.getWidth(name);
      float scale = Math.min(1.0F, (this.avatarW - 10.0F) / Math.max(1.0F, nameWidth));
      int visibleWidth = (int)Math.ceil(nameWidth * scale);
      int bob = Math.round(1.3F * (float)Math.sin((now % 4_000_000_000L) * Math.PI / 2_000_000_000.0));
      int labelY = top + 2 + bob;
      int labelX = Math.round(centerX - visibleWidth * 0.5F);
      int pillH = FontRenderer.INSTANCE.getHeight() + 6;
      GuiDrawUtils.fillRoundedRect(poseStack, labelX - 4, labelY - 3, labelX + visibleWidth + 4, labelY - 3 + pillH, 5.0F, 0x350B0814);
      poseStack.pushPose();
      poseStack.translate(labelX, labelY, 0.0F);
      poseStack.scale(scale, scale, 1.0F);
      FontRenderer.INSTANCE.drawWithShadow(poseStack, name, 0.0F, 0.0F, new Color(255, 170, 0));
      poseStack.popPose();
   }

   @Override
//#if MC_1_21_11
   public boolean keyPressed(KeyEvent event) {
//#else
   public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
//#endif
      UIModule ui = UIModule.INSTANCE;
      if (ui != null && !ui.getKeybind().mouse() && ui.getKeybind().code() == event.key()) {
         ui.enable();
         ClientContext.getClickGui().open();
         return true;
      }
      return false;
   }

   private static float aim(float delta, float divisor, float limit) {
      return (float)Math.max(-limit, Math.min(limit, Math.atan(delta / Math.max(divisor, 1.0F))));
   }

   private static float smooth(float current, float target, float dt) {
      return current + (target - current) * (float)(1.0 - Math.exp(-12.0 * Math.max(0.0, Math.min(0.1F, dt))));
   }

   private static PlayerSkin resolveSkin(Minecraft client, long now) {
      User user = client.getUser();
      if (account != user) {
         account = user;
         resolvedSkin = null;
         skinFuture = null;
         retryAt = 0L;
      }
      if (resolvedSkin != null) {
         return resolvedSkin;
      }
      if (skinFuture == null && now >= retryAt) {
         skinFuture = CompletableFuture.supplyAsync(client::getGameProfile)
            .thenCompose(profile -> client.getSkinManager().get(profile));
      }
      if (skinFuture != null && skinFuture.isDone()) {
         try {
            Optional<PlayerSkin> loaded = skinFuture.getNow(Optional.empty());
            if (loaded.isPresent()) {
               resolvedSkin = loaded.get();
            }
         } catch (RuntimeException ignored) {
         }
         skinFuture = null;
         if (resolvedSkin == null) {
            retryAt = now + 5_000_000_000L;
         }
      }
      return resolvedSkin;
   }

   public static final class AccountSkinWidget extends PlayerSkinWidget {
      public float yaw;
      public float pitch;

      AccountSkinWidget(int width, int height, Minecraft mc, Supplier<PlayerSkin> skin) {
         super(width, height, mc.getEntityModels(), skin);
      }

//#if MC_26_2
      public void applyHeadPose(Model.Simple model) {
         ModelPart root = model.root();
         if (root.hasChild("head")) {
            ModelPart head = root.getChild("head");
            head.yRot = this.yaw;
            head.xRot = this.pitch;
         }
         if (root.hasChild("hat")) {
            ModelPart hat = root.getChild("hat");
            hat.yRot = this.yaw;
            hat.xRot = this.pitch;
         }
      }
//#else
      public void applyHeadPose(PlayerModel model) {
         model.head.yRot = this.yaw;
         model.head.xRot = this.pitch;
         if (!model.head.hasChild("hat")) {
            model.hat.yRot = this.yaw;
            model.hat.xRot = this.pitch;
         }
      }
//#endif
   }

//#if MC_26_2
   public static final class AnimatedSkinModel extends Model.Simple {
      public float yaw;
      public float pitch;

      AnimatedSkinModel(EntityModelSet models, boolean slim) {
         super(models.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), RenderTypes::entityTranslucent);
      }

      @Override
      public void setupAnim(Unit unit) {
         super.setupAnim(unit);
         ModelPart root = this.root();
         if (root.hasChild("head")) {
            ModelPart head = root.getChild("head");
            head.yRot = this.yaw;
            head.xRot = this.pitch;
         }
         if (root.hasChild("hat")) {
            ModelPart hat = root.getChild("hat");
            hat.yRot = this.yaw;
            hat.xRot = this.pitch;
         }
      }
   }
//#endif
}
//#endif
