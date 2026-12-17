//#if MC_1_21_8
package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.modules.misc.AutoReconnectModule;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.client.UIModule;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.Builder;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public class DisconnectedScreenMixin extends Screen {
   private static final AutoReconnectModule autoReconnectModule = ClientContext.getModule(AutoReconnectModule.class);
   private static final UIModule uiModule = ClientContext.getModule(UIModule.class);
   @Unique
   private long reconnectTimerStartMillis;
   @Shadow
   @Final
   private DisconnectionDetails details;
   @Shadow
   @Final
   private LinearLayout layout;
   @Unique
   private Button reconnectButton;
   @Unique
   private Button autoReconnectButton;

   protected DisconnectedScreenMixin(Component title) {
      super(title);
   }

   @Inject(method = "init()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/DisconnectedScreen;repositionElements()V", shift = Shift.BEFORE))
   private void addReconnectButtons(CallbackInfo callback) {
      this.reconnectTimerStartMillis = System.currentTimeMillis();
      Builder reconnectBuilder = Button.builder(
            Component.literal("Reconnect"),
            button -> {
               ServerData serverData = ClientContext.serverStateManager != null ? ClientContext.serverStateManager.getServerData() : null;
               if (serverData != null) {
                  ConnectScreen.startConnecting(new JoinMultiplayerScreen(new TitleScreen()), this.minecraft, ServerAddress.parseString(serverData.ip), serverData, true, null);
               }
            }
         )
         .width(200);
      Builder autoReconnectBuilder = Button.builder(
            Component.literal("AutoReconnect"),
            button -> {
               if (!autoReconnectModule.isToggled()) {
                  if (ClientContext.serverStateManager != null) {
                     ClientContext.serverStateManager.autoLogged = false;
                  }
               }

               autoReconnectModule.toggle();
               this.reconnectTimerStartMillis = System.currentTimeMillis();
               button.setFocused(false);
            }
         )
         .width(200);
      this.reconnectButton = reconnectBuilder.build();
      this.autoReconnectButton = autoReconnectBuilder.build();
      if (ClientContext.serverStateManager != null
         && ClientContext.serverStateManager.getServerData() != null) {
         this.addRenderableWidget(this.reconnectButton);
         this.addRenderableWidget(this.autoReconnectButton);
      }
   }

   @Inject(method = "repositionElements", at = @At("TAIL"))
   private void repositionReconnectButtons(CallbackInfo callback) {
      if (this.reconnectButton != null) {
         int buttonX = this.width
               / (
                  2
               )
            - 100;
         this.reconnectButton
            .setPosition(
               buttonX,
               Math.min(
                     this.height
                           / 2
                        + this.layout.getHeight()
                           / 2,
                     this.height
                        - 30
                  )
                  - 1
            );
         this.autoReconnectButton
            .setPosition(
               buttonX,
               Math.min(
                     this.height
                           / 2
                        + this.layout.getHeight()
                           / 2,
                     this.height
                        - 30
                  )
                  + 20
            );
      }
   }

   @Override
   public boolean keyPressed(
      int keyCode, int scanCode, int modifiers
   ) {
      if (
         keyCode
            == uiModule.getKeybind()
               .code()
         && !(this.getFocused() instanceof EditBox)) {
         uiModule.enable();
         ClientContext.getClickGui()
            .open();
         return false;
      } else {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      // The reconnect buttons are only added when server data is known; a
      // disconnect without it still shows this screen, and touching a null
      // button crashed the render.
      if (this.autoReconnectButton == null) {
         super.render(graphics, mouseX, mouseY, partialTick);
         return;
      }

      String reasonText = this.details.reason().getString();
      if (reasonText.contains("cnclient") && reasonText.contains("[AutoLog]")) {
         // AutoLog disconnect: only the AutoReconnect button is meaningless
         // here. Skipping super.render left the whole screen blank (no reason
         // text, no Reconnect button) and nothing replaces it on its own.
         this.autoReconnectButton
            .setX(-1000);
         this.autoReconnectButton
            .setY(-1000);
      } else {
         this.tryAutoReconnect();
         this.autoReconnectButton
            .setMessage(this.getAutoReconnectButtonMessage());
         this.autoReconnectButton.setFocused(false);
      }
      super.render(graphics, mouseX, mouseY, partialTick);
   }

   private void tryAutoReconnect() {
      if (autoReconnectModule.isToggled()) {
         float remainingSeconds = this.getReconnectSecondsRemaining(
            autoReconnectModule
         );
         if (!(remainingSeconds > 0.0F)) {
            ServerData serverData = ClientContext.serverStateManager != null ? ClientContext.serverStateManager.getServerData() : null;
            if (serverData != null) {
               ConnectScreen.startConnecting(new JoinMultiplayerScreen(new TitleScreen()), this.minecraft, ServerAddress.parseString(serverData.ip), serverData, true, null);
            }
         }
      }
   }

   private Component getAutoReconnectButtonMessage() {
      MutableComponent message = Component.literal("AutoReconnect ");
      String reasonText = this.details.reason().getString();
      boolean showCountdown = autoReconnectModule.isToggled()
         && (!reasonText.contains("cnclient") || !reasonText.contains("[AutoLog]"));
      float remainingSeconds = this.getReconnectSecondsRemaining(
         autoReconnectModule
      );
      if (ClientContext.serverStateManager != null
         && ClientContext.serverStateManager.autoLogged) {
         return message.append(ChatFormatting.RED + "AutoLogged");
      } else {
         return showCountdown ? message.append(ChatFormatting.GREEN + String.format(java.util.Locale.ROOT, "%.1fs", remainingSeconds)) : message.append(ChatFormatting.RED + "OFF");
      }
   }

   private float getReconnectSecondsRemaining(AutoReconnectModule module) {
      if (module == null) {
         return 0.1F;
      }

      float delaySeconds = module.secondsSetting.getValue()
         + module.minutesSetting.getValue()
            * 60;
      return Math.max(
         delaySeconds
            - (float)(System.currentTimeMillis() - this.reconnectTimerStartMillis)
               / 1000.0F,
         0.0F
      );
   }
}
//#else
package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.modules.misc.AutoReconnectModule;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.client.UIModule;
import net.minecraft.ChatFormatting;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.Builder;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public class DisconnectedScreenMixin extends Screen {
//#if MC_1_21_11
   private static final AutoReconnectModule autoReconnectModule = ClientContext.getModule(AutoReconnectModule.class);
   private static final UIModule uiModule = ClientContext.getModule(UIModule.class);
//#else
//#endif
   @Unique
   private long reconnectTimerStartMillis;
   @Shadow
   @Final
   private DisconnectionDetails details;
   @Shadow
   @Final
   private LinearLayout layout;
   @Unique
   private Button reconnectButton;
   @Unique
   private Button autoReconnectButton;

   protected DisconnectedScreenMixin(Component title) {
      super(title);
   }

   @Inject(method = "init()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/DisconnectedScreen;repositionElements()V", shift = Shift.BEFORE))
   private void addReconnectButtons(CallbackInfo callback) {
      this.reconnectTimerStartMillis = System.currentTimeMillis();
      Builder reconnectBuilder = Button.builder(
            Component.literal("Reconnect"),
            button -> {
               ServerData serverData = ClientContext.serverStateManager != null ? ClientContext.serverStateManager.getServerData() : null;
               if (serverData != null) {
                  ConnectScreen.startConnecting(new JoinMultiplayerScreen(new TitleScreen()), this.minecraft, ServerAddress.parseString(serverData.ip), serverData, true, null);
               }
            }
         )
         .width(200);
      Builder autoReconnectBuilder = Button.builder(
            Component.literal("AutoReconnect"),
            button -> {
//#if MC_1_21_11
               if (!autoReconnectModule.isToggled()) {
//#else
               if (!cnclient$DisconnectedScreenMixin$getAutoReconnectModule().isToggled()) {
//#endif
                  if (ClientContext.serverStateManager != null) {
                     ClientContext.serverStateManager.autoLogged = false;
                  }
               }

//#if MC_1_21_11
               autoReconnectModule.toggle();
//#else
               cnclient$DisconnectedScreenMixin$getAutoReconnectModule().toggle();
//#endif
               this.reconnectTimerStartMillis = System.currentTimeMillis();
               button.setFocused(false);
            }
         )
         .width(200);
      this.reconnectButton = reconnectBuilder.build();
      this.autoReconnectButton = autoReconnectBuilder.build();
      if (ClientContext.serverStateManager != null
         && ClientContext.serverStateManager.getServerData() != null) {
         this.addRenderableWidget(this.reconnectButton);
         this.addRenderableWidget(this.autoReconnectButton);
      }
   }

   @Inject(method = "repositionElements", at = @At("TAIL"))
   private void repositionReconnectButtons(CallbackInfo callback) {
      if (this.reconnectButton != null) {
         int buttonX = this.width
               / (
                  2
               )
            - 100;
         this.reconnectButton
            .setPosition(
               buttonX,
               Math.min(
                     this.height
                           / 2
                        + this.layout.getHeight()
                           / 2,
                     this.height
                        - 30
                  )
                  - 1
            );
         this.autoReconnectButton
            .setPosition(
               buttonX,
               Math.min(
                     this.height
                           / 2
                        + this.layout.getHeight()
                           / 2,
                     this.height
                        - 30
                  )
                  + 20
            );
      }
   }

   @Override
   public boolean keyPressed(KeyEvent keyEvent) {
      if (keyEvent.key()
//#if MC_1_21_11
            == uiModule.getKeybind()
//#else
            == cnclient$DisconnectedScreenMixin$getUiModule().getKeybind()
//#endif
               .code()
         && !(this.getFocused() instanceof EditBox)) {
//#if MC_1_21_11
         uiModule.enable();
//#else
         cnclient$DisconnectedScreenMixin$getUiModule().enable();
//#endif
         ClientContext.getClickGui()
            .open();
         return false;
      } else {
         return super.keyPressed(keyEvent);
      }
   }

   @Override
//#if MC_1_21_11
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
//#else
   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//#endif
      // The reconnect buttons are only added when server data is known; a
      // disconnect without it still shows this screen, and touching a null
      // button crashed the render.
      if (this.autoReconnectButton == null) {
//#if MC_1_21_11
         super.render(graphics, mouseX, mouseY, partialTick);
//#else
         super.extractRenderState(graphics, mouseX, mouseY, partialTick);
//#endif
         return;
      }

      String reasonText = this.details.reason().getString();
      if (reasonText.contains("cnclient") && reasonText.contains("[AutoLog]")) {
         // AutoLog disconnect: only the AutoReconnect button is meaningless
         // here. Skipping the render left the whole screen blank (no reason
         // text, no Reconnect button) and nothing replaces it on its own.
         this.autoReconnectButton
            .setX(-1000);
         this.autoReconnectButton
            .setY(-1000);
      } else {
         this.tryAutoReconnect();
         this.autoReconnectButton
            .setMessage(this.getAutoReconnectButtonMessage());
         this.autoReconnectButton.setFocused(false);
      }
//#if MC_1_21_11
      super.render(graphics, mouseX, mouseY, partialTick);
//#else
      super.extractRenderState(graphics, mouseX, mouseY, partialTick);
//#endif
   }

   private void tryAutoReconnect() {
//#if MC_1_21_11
      if (autoReconnectModule.isToggled()) {
//#else
      if (cnclient$DisconnectedScreenMixin$getAutoReconnectModule().isToggled()) {
//#endif
         float remainingSeconds = this.getReconnectSecondsRemaining(
//#if MC_1_21_11
            autoReconnectModule
//#else
            cnclient$DisconnectedScreenMixin$getAutoReconnectModule()
//#endif
         );
         if (!(remainingSeconds > 0.0F)) {
            ServerData serverData = ClientContext.serverStateManager != null ? ClientContext.serverStateManager.getServerData() : null;
            if (serverData != null) {
               ConnectScreen.startConnecting(new JoinMultiplayerScreen(new TitleScreen()), this.minecraft, ServerAddress.parseString(serverData.ip), serverData, true, null);
            }
         }
      }
   }

   private Component getAutoReconnectButtonMessage() {
      MutableComponent message = Component.literal("AutoReconnect ");
      String reasonText = this.details.reason().getString();
//#if MC_1_21_11
      boolean showCountdown = autoReconnectModule.isToggled()
//#else
      boolean showCountdown = cnclient$DisconnectedScreenMixin$getAutoReconnectModule().isToggled()
//#endif
         && (!reasonText.contains("cnclient") || !reasonText.contains("[AutoLog]"));
      float remainingSeconds = this.getReconnectSecondsRemaining(
//#if MC_1_21_11
         autoReconnectModule
//#else
         cnclient$DisconnectedScreenMixin$getAutoReconnectModule()
//#endif
      );
      if (ClientContext.serverStateManager != null
         && ClientContext.serverStateManager.autoLogged) {
         return message.append(ChatFormatting.RED + "AutoLogged");
      } else {
         return showCountdown ? message.append(ChatFormatting.GREEN + String.format(java.util.Locale.ROOT, "%.1fs", remainingSeconds)) : message.append(ChatFormatting.RED + "OFF");
      }
   }

   private float getReconnectSecondsRemaining(AutoReconnectModule module) {
      if (module == null) {
         return 0.1F;
      }

      float delaySeconds = module.secondsSetting.getValue()
         + module.minutesSetting.getValue()
            * 60;
      return Math.max(
         delaySeconds
            - (float)(System.currentTimeMillis() - this.reconnectTimerStartMillis)
               / 1000.0F,
         0.0F
      );
   }
//#if MC_1_21_11
//#else
   @Unique
   private static AutoReconnectModule cnclient$DisconnectedScreenMixin$getAutoReconnectModule() {
      return ClientContext.getModule(AutoReconnectModule.class);
   }
   @Unique
   private static UIModule cnclient$DisconnectedScreenMixin$getUiModule() {
      return ClientContext.getModule(UIModule.class);
   }
//#endif
}
//#endif
