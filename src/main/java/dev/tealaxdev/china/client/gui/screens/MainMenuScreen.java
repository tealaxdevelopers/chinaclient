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
import dev.tealaxdev.china.client.gui.components.ActionButtonComponent;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.modules.client.UIModule;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.render.GuiScaleUtils;
import java.awt.Color;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
//#if MC_26_2
import net.minecraft.client.model.Model;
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
import net.minecraft.world.entity.player.PlayerSkin;

public class MainMenuScreen extends ClientScreen {
   private final Panel panel;
   private AccountSkinWidget widget;
   private int widgetW;
   private int widgetH;
   private float avatarX;
   private float avatarY;
   private float avatarW;
   private float avatarH;
   private float yaw;
   private float pitch;
   private long lastFrame;

   private static CompletableFuture<Optional<PlayerSkin>> skinFuture;
   private static PlayerSkin resolvedSkin;
   private static Object account;
   private static long retryAt;

   public MainMenuScreen() {
      UIModule ui = UIModule.INSTANCE;
      String title = ui == null ? CNClient.NAME : CNClient.NAME + " v" + CNClient.VERSION;
      this.panel = new Panel(title, 132);
      this.panel.disableHeightLimit();
      this.panel.addChildren(
         new ActionButtonComponent(this.panel, Component.translatable("menu.singleplayer").getString(), () -> ClientAccess.mc().setScreen(new SelectWorldScreen(this))),
         new ActionButtonComponent(this.panel, Component.translatable("menu.multiplayer").getString(), this::openMultiplayer),
         new ActionButtonComponent(this.panel, Component.translatable("menu.online").getString(), () -> ClientAccess.mc().setScreen(new RealmsMainScreen(this))),
         new ActionButtonComponent(this.panel, Component.translatable("menu.options").getString(), this::openOptions),
         new ActionButtonComponent(this.panel, Component.translatable("menu.quit").getString(), () -> ClientAccess.mc().stop())
      );
      this.getPanels().add(this.panel);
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
   protected void init() {
      super.init();
      Minecraft mc = ClientAccess.mc();
      double mul = GuiScaleUtils.calculateScaleMultiplier(this.guiScale);
      int sw = (int)(mc.getWindow().getGuiScaledWidth() / mul);
      int sh = (int)(mc.getWindow().getGuiScaledHeight() / mul);
      this.panel.updateLayout();
      int panelW = this.panel.getWidth();
      int panelH = this.panel.getHeight();
      int gap = 14;
      int modelH = Math.min(220, Math.max(100, (int)(sh * 0.56F)));
      int avatarW = Math.min(160, Math.max(64, (int)(modelH * 0.62F)));
      int total = panelW + gap + avatarW;
      if (total > sw - 16) {
         avatarW = 0;
         total = panelW;
      }
      int panelX = Math.max(8, (sw - total) / 2);
      int panelY = Math.max(8, (sh - panelH) / 2);
      this.panel.setX(panelX);
      this.panel.setY(panelY);
      this.avatarW = avatarW;
      this.avatarH = modelH;
      this.avatarX = panelX + panelW + gap;
      this.avatarY = Math.max(16, (sh - modelH) / 2);
      this.widget = null;
      this.yaw = 0.0F;
      this.pitch = 0.0F;
      this.lastFrame = 0L;
   }

   @Override
   public void renderBackgroundOverlay(PoseStack poseStack) {
      int top = ColorUtils.toArgb(new Color(26, 20, 38, 255), 1.0F);
      int bottom = 0xFF090710;
      GuiDrawUtils.fillVerticalGradient(poseStack, 0.0F, 0.0F, GuiScaleUtils.getScaledWidth(), GuiScaleUtils.getScaledHeight(), top, bottom);
      super.renderBackgroundOverlay(poseStack);
   }

   @Override
//#if MC_1_21_11
   public void renderContents(GuiGraphics graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
//#else
   public void renderContents(GuiGraphicsExtractor graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
//#endif
      if (this.avatarW <= 0.0F) {
         return;
      }
      Minecraft mc = ClientAccess.mc();
      long now = System.nanoTime();
      PlayerSkin skin = resolveSkin(mc, now);
      float mul = (float)GuiScaleUtils.calculateScaleMultiplier(this.guiScale);
      float centerX = this.avatarX + this.avatarW * 0.5F;
      if (skin != null) {
         float dt = this.lastFrame == 0L ? 0.016F : (now - this.lastFrame) / 1_000_000_000.0F;
         this.lastFrame = now;
         float headY = this.avatarY + this.avatarH * 0.15F;
         float targetYaw = aim(mouseX - centerX, this.avatarW * 0.65F, 0.72F);
         float targetPitch = aim(mouseY - headY, this.avatarH * 0.55F, 0.38F);
         this.yaw = smooth(this.yaw, targetYaw, dt);
         this.pitch = smooth(this.pitch, targetPitch, dt);
         int rawW = Math.max(1, Math.round(this.avatarW * mul));
         int rawH = Math.max(1, Math.round(this.avatarH * mul));
         if (this.widget == null || this.widgetW != rawW || this.widgetH != rawH) {
            this.widget = new AccountSkinWidget(rawW, rawH, mc, () -> resolvedSkin);
            this.widgetW = rawW;
            this.widgetH = rawH;
         }
         this.widget.yaw = -this.yaw;
         this.widget.pitch = this.pitch;
         this.widget.setX(Math.round(this.avatarX * mul));
         this.widget.setY(Math.round(this.avatarY * mul));
//#if MC_1_21_11
         this.widget.render(graphics, Math.round(mouseX * mul), Math.round(mouseY * mul), 0.0F);
//#else
         this.widget.extractRenderState(graphics, Math.round(mouseX * mul), Math.round(mouseY * mul), 0.0F);
//#endif
      } else {
         String loading = "Loading skin...";
         FontRenderer.INSTANCE.drawWithShadow(
            poseStack, loading, centerX - FontRenderer.INSTANCE.getWidth(loading) / 2.0F,
            this.avatarY + this.avatarH / 2.0F, new Color(200, 195, 210)
         );
      }

      String name = mc.getUser().getName();
      float nameWidth = FontRenderer.INSTANCE.getWidth(name);
      float pillW = nameWidth + 8.0F;
      float pillH = FontRenderer.INSTANCE.getHeight() + 5.0F;
      float pillX = centerX - pillW / 2.0F;
      float pillY = Math.max(2.0F, this.avatarY - pillH - 4.0F);
      GuiDrawUtils.fillRoundedRect(poseStack, pillX, pillY, pillX + pillW, pillY + pillH, 4.0F, 0x66000000);
      FontRenderer.INSTANCE.drawWithShadow(
         poseStack, name, centerX - nameWidth / 2.0F, pillY + 2.5F, Color.white
      );
      GuiDrawUtils.flush();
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
         net.minecraft.client.model.geom.ModelPart root = model.root();
         if (root.hasChild("head")) {
            net.minecraft.client.model.geom.ModelPart head = root.getChild("head");
            head.yRot = this.yaw;
            head.xRot = this.pitch;
         }
         if (root.hasChild("hat")) {
            net.minecraft.client.model.geom.ModelPart hat = root.getChild("hat");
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
}
//#endif
