package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import com.llamalad7.mixinextras.sugar.Local;
import dev.tealaxdev.china.client.modules.misc.BetterChatModule;
import dev.tealaxdev.china.client.modules.player.NameProtectModule;
import dev.tealaxdev.china.client.modules.hud.ChatModule;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ChatMessageEvent;
import dev.tealaxdev.china.client.access.ChatLineAccess;
import dev.tealaxdev.china.client.access.VisibleChatLinesAccess;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.render.FontActiveTextCollector;
import dev.tealaxdev.china.client.managers.CommandRegistry;
import dev.tealaxdev.china.client.modules.client.FontsModule;
import dev.tealaxdev.china.client.commands.PanicCommand;
import java.util.ConcurrentModificationException;
import java.util.List;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessage.Line;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess;
import net.minecraft.client.gui.components.ChatComponent.DrawingBackgroundGraphicsAccess;
import net.minecraft.client.gui.components.ChatComponent.DrawingFocusedGraphicsAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin implements ClientAccess, VisibleChatLinesAccess {
   @Shadow
   @Final
   public List trimmedMessages;
   @Unique
   private MessageSignature pendingMessageSignature;
   @Unique
   private static boolean skip;

   @Shadow
   protected abstract void logChatMessage(GuiMessage message);

   @Shadow
   protected abstract void addMessageToDisplayQueue(GuiMessage message);

   @Shadow
   protected abstract void addMessageToQueue(GuiMessage message);

   @Shadow
   public abstract void addPlayerMessage(Component message, @Nullable MessageSignature messageSignature, @Nullable GuiMessageTag tag);

   @ModifyVariable(
      method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
      at = @At("HEAD"),
      argsOnly = true,
      index = 1
   )
   private static Component protectChatName(Component original) {
      NameProtectModule nameProtect = ClientContext.getModule(NameProtectModule.class);
      if (nameProtect == null || !nameProtect.isToggled() || original == null) {
         return original;
      }
      String originalText = original.getString();
      String protectedText = nameProtect.protectNames(originalText);
      if (originalText.equals(protectedText)) {
         return original;
      }
      return Component.literal(protectedText).setStyle(original.getStyle());
   }

   @Inject(method = "logChatMessage", at = @At("HEAD"), cancellable = true)
   private void cancelTaggedMessageLogging(GuiMessage message, CallbackInfo callback) {
      if (message.tag() == ChatUtils.MESSAGE_TAG) {
         callback.cancel();
      }
   }

   @Inject(method = "addMessageToDisplayQueue", at = @At("HEAD"), cancellable = true)
   private void beforeAddMessageToDisplayQueue(GuiMessage message, CallbackInfo callback) {
      if (message.tag() == ChatUtils.MESSAGE_TAG
         && PanicCommand.unloaded) {
         callback.cancel();
      } else {
         BetterChatModule.addingMessageToDisplayQueue = true;
         MessageSignature messageSignature = message.signature();
         this.pendingMessageSignature = messageSignature;
         if (messageSignature != null && messageSignature.asByteBuffer().getInt() < 0) {
            try {
               ClientAccess.cnclientMinecraft.gui
                  .getChat()
                  .trimmedMessages
                  .removeIf(candidateLine -> candidateLine != null && ((ChatLineAccess)(Object)candidateLine).getSignature() != null && ((ChatLineAccess)(Object)candidateLine).getSignature().equals(messageSignature));
            } catch (ConcurrentModificationException ignoredConcurrentModification) {
            }
         }
      }
   }

   @Inject(method = "addMessageToDisplayQueue", at = @At("RETURN"))
   private void afterAddMessageToDisplayQueue(GuiMessage message, CallbackInfo callback) {
      BetterChatModule.addingMessageToDisplayQueue = false;
   }

   @WrapWithCondition(method = "addMessageToDisplayQueue", at = @At(value = "INVOKE", target = "Ljava/util/List;addFirst(Ljava/lang/Object;)V", ordinal = 0))
   private boolean attachSignatureAndPostChatLineEvent(List lines, Object entry) {
      ((ChatLineAccess)entry).setSignature(this.pendingMessageSignature);
      Line line = (Line)entry;
      ChatMessageEvent event = new ChatMessageEvent(line);
      ClientAccess.eventBus
         .post(event);
      return true;
   }

   // Mojang leaves the chat background render lambda unnamed.
   @WrapWithCondition(method = "lambda$extractRenderState$1(IILnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IFLnet/minecraft/client/multiplayer/chat/GuiMessage$Line;IF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;fill(IIIII)V", ordinal = 0))
   private static boolean queueCustomChatBackground(
      ChatGraphicsAccess graphicsAccess, int left, int top, int right, int bottom, int color
   ) {
      if (cnclient$ChatComponentMixin$getFontsModule().isToggled()
         && cnclient$ChatComponentMixin$getFontsModule().chatSetting.getValue()) {
         Matrix3x2fStack poses = switch (graphicsAccess) {
            case DrawingFocusedGraphicsAccess focusedGraphics -> focusedGraphics.graphics.pose();
            case DrawingBackgroundGraphicsAccess backgroundGraphics -> backgroundGraphics.graphics.pose();
            default -> null;
         };
         if (poses == null) {
            return true;
         }

         cnclient$ChatComponentMixin$getFontsModule().enqueueRectangle(
            poses, left, top, right, bottom, color
         );
         return false;
      } else {
         return true;
      }
   }

   // Mojang leaves the chat translation lambda unnamed.
   @Inject(method = "lambda$extractRenderState$0(FLorg/joml/Matrix3x2f;)V", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2f;translate(FF)Lorg/joml/Matrix3x2f;", remap = false, ordinal = 0))
   private static void applyChatTranslation(
      float ignoredRenderFloat, Matrix3x2f matrix, CallbackInfo callback
   ) {
      float offsetX = 0.0F;
      float offsetY = 0.0F;
      if (cnclient$ChatComponentMixin$getChatModule().isToggled()) {
         offsetX += cnclient$ChatComponentMixin$getChatModule().getChatOffsetX();
         offsetY += cnclient$ChatComponentMixin$getChatModule().getChatOffsetY();
      }

      if (cnclient$ChatComponentMixin$getBetterChatModule().isAnimationEnabled()
         && cnclient$ChatComponentMixin$getBetterChatModule().typeSetting.getValue()
            == BetterChatModule.TypeChoice.BOUNCE) {
         offsetY += cnclient$ChatComponentMixin$getBetterChatModule().bounceAnimation
               .getValue()
            * 8.0F;
      }

      if (offsetX != 0.0F || offsetY != 0.0F) {
         matrix.translate(offsetX, offsetY);
      }
   }

   @Inject(
      method = "addPlayerMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void interceptChatMessage(
      Component message, MessageSignature messageSignature, GuiMessageTag tag, CallbackInfo callback
   ) {
      if (skip) {
         return;
      }

      ChatMessageEvent event = new ChatMessageEvent(tag, messageSignature, message);
      ClientAccess.eventBus
         .post(event);
      if (event.isCancelled()) {
         callback.cancel();
         return;
      }

      Component replacedMessage = event.getMessage();
      MessageSignature replacedSignature = event.getSignature();
      if (replacedMessage == null
         || replacedMessage.equals(message) && replacedSignature == messageSignature) {
         return;
      }

      skip = true;
      try {
         this.addPlayerMessage(replacedMessage, replacedSignature, tag);
      } finally {
         skip = false;
      }
      callback.cancel();
   }

   @ModifyExpressionValue(method = "addMessageToDisplayQueue", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 2))
   public int overrideDisplayQueueSize(int originalSize) {
      return cnclient$ChatComponentMixin$getBetterChatModule().isToggled()
            && cnclient$ChatComponentMixin$getBetterChatModule().longChatHistorySetting.getValue()
         ? 1
         : originalSize;
   }

   @ModifyExpressionValue(method = "addMessageToQueue", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 0))
   public int overrideMessageQueueSize(int originalSize) {
      return cnclient$ChatComponentMixin$getBetterChatModule().isToggled()
            && cnclient$ChatComponentMixin$getBetterChatModule().longChatHistorySetting.getValue()
         ? 1
         : originalSize;
   }

   @Inject(method = "clearMessages", at = @At("HEAD"), cancellable = true)
   private void preserveChatHistoryOnClear(boolean clearHistory, CallbackInfo callback) {
      if (cnclient$ChatComponentMixin$getBetterChatModule().isToggled()
         && cnclient$ChatComponentMixin$getBetterChatModule().noResetSetting.getValue()
         && !BetterChatModule.clearingChatFromDebugKey) {
         callback.cancel();
      }
   }

   @ModifyExpressionValue(method = "addRecentChat", at = @At(value = "INVOKE", target = "Ljava/lang/String;startsWith(Ljava/lang/String;)Z"))
   private boolean recognizeClientCommandPrefix(
      boolean originalCommandMatch, @Local(argsOnly = true) String message
   ) {
      if (originalCommandMatch) {
         return true;
      }
      return message.startsWith(
            CommandRegistry.getPrefix()
         );
   }

   @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V", at = @At("HEAD"))
   private void enableCustomChatText(
      GuiGraphicsExtractor graphics, Font font, int ignoredRenderInt1, int ignoredRenderInt2, int ignoredRenderInt3, net.minecraft.client.gui.components.ChatComponent.DisplayMode ignoredDisplayMode, boolean ignoredRenderFlag, CallbackInfo callback
   ) {
      FontActiveTextCollector.customChatTextEnabled = cnclient$ChatComponentMixin$getFontsModule().isToggled()
         && cnclient$ChatComponentMixin$getFontsModule().chatSetting.getValue();
   }

   @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V", at = @At("RETURN"))
   private void disableCustomChatText(
      GuiGraphicsExtractor graphics, Font font, int ignoredRenderInt1, int ignoredRenderInt2, int ignoredRenderInt3, net.minecraft.client.gui.components.ChatComponent.DisplayMode ignoredDisplayMode, boolean focused, CallbackInfo callback
   ) {
      boolean customText = FontActiveTextCollector.customChatTextEnabled;
      FontActiveTextCollector.customChatTextEnabled = false;
      if (focused && customText) {
         cnclient$ChatComponentMixin$getFontsModule().flushFocusedChat();
      }
   }

   @Override
   public List getVisible() {
      return this.trimmedMessages;
   }
   @Unique
   private static BetterChatModule cnclient$ChatComponentMixin$getBetterChatModule() {
      return ClientContext.getModule(BetterChatModule.class);
   }
   @Unique
   private static ChatModule cnclient$ChatComponentMixin$getChatModule() {
      return ClientContext.getModule(ChatModule.class);
   }
   @Unique
   private static FontsModule cnclient$ChatComponentMixin$getFontsModule() {
      return ClientContext.getModule(FontsModule.class);
   }
}
