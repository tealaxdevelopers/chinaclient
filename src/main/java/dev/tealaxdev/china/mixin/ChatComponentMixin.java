//#if MC_1_21_8
package dev.tealaxdev.china.mixin;
//#else
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
//#if MC_1_21_11
//#else
import org.spongepowered.asm.mixin.injection.ModifyVariable;
//#endif
import com.llamalad7.mixinextras.sugar.Local;
import dev.tealaxdev.china.client.modules.misc.BetterChatModule;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.modules.player.NameProtectModule;
//#endif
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
//#if MC_1_21_11
import net.minecraft.client.GuiMessage;
import net.minecraft.client.GuiMessage.Line;
import net.minecraft.client.GuiMessageTag;
//#else
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessage.Line;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
//#endif
import net.minecraft.client.gui.Font;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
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
//#if MC_1_21_11
import org.spongepowered.asm.mixin.injection.At.Shift;
//#else
//#endif
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin implements VisibleChatLinesAccess {
//#if MC_1_21_11
   private static final BetterChatModule betterChatModule = ClientContext.getModule(BetterChatModule.class);
   private static final ChatModule chatModule = ClientContext.getModule(ChatModule.class);
   private static final FontsModule fontsModule = ClientContext.getModule(FontsModule.class);
//#else
//#endif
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
//#if MC_1_21_11
   public abstract void addMessage(Component message, @Nullable MessageSignature messageSignature, @Nullable GuiMessageTag tag);
//#else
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
//#endif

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
               ClientAccess.mc().gui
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
//#if MC_1_21_11
   @WrapWithCondition(method = "method_75802(IILnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IFLnet/minecraft/client/GuiMessage$Line;IF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;fill(IIIII)V", ordinal = 0))
//#else
   @WrapWithCondition(method = "lambda$extractRenderState$1(IILnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IFLnet/minecraft/client/multiplayer/chat/GuiMessage$Line;IF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;fill(IIIII)V", ordinal = 0))
//#endif
   private static boolean queueCustomChatBackground(
      ChatGraphicsAccess graphicsAccess, int left, int top, int right, int bottom, int color
   ) {
//#if MC_1_21_11
      if (fontsModule.isToggled()
         && fontsModule.chatSetting.getValue()) {
//#else
      if (cnclient$ChatComponentMixin$getFontsModule().isToggled()
         && cnclient$ChatComponentMixin$getFontsModule().chatSetting.getValue()) {
//#endif
         Matrix3x2fStack poses = switch (graphicsAccess) {
            case DrawingFocusedGraphicsAccess focusedGraphics -> focusedGraphics.graphics.pose();
            case DrawingBackgroundGraphicsAccess backgroundGraphics -> backgroundGraphics.graphics.pose();
            default -> null;
         };
         if (poses == null) {
            return true;
         }

//#if MC_1_21_11
         fontsModule.enqueueRectangle(
//#else
         cnclient$ChatComponentMixin$getFontsModule().enqueueRectangle(
//#endif
            poses, left, top, right, bottom, color
         );
         return false;
      } else {
         return true;
      }
   }

   // Mojang leaves the chat translation lambda unnamed.
//#if MC_1_21_11
   @Inject(method = "method_75801(FLorg/joml/Matrix3x2f;)V", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2f;translate(FF)Lorg/joml/Matrix3x2f;", remap = false, ordinal = 0))
//#else
   @Inject(method = "lambda$extractRenderState$0(FLorg/joml/Matrix3x2f;)V", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2f;translate(FF)Lorg/joml/Matrix3x2f;", remap = false, ordinal = 0))
//#endif
   private static void applyChatTranslation(
      float ignoredRenderFloat, Matrix3x2f matrix, CallbackInfo callback
   ) {
      float offsetX = 0.0F;
      float offsetY = 0.0F;
//#if MC_1_21_11
      if (chatModule.isToggled()) {
         offsetX += chatModule.getChatOffsetX();
         offsetY += chatModule.getChatOffsetY();
//#else
      if (cnclient$ChatComponentMixin$getChatModule().isToggled()) {
         offsetX += cnclient$ChatComponentMixin$getChatModule().getChatOffsetX();
         offsetY += cnclient$ChatComponentMixin$getChatModule().getChatOffsetY();
//#endif
      }

//#if MC_1_21_11
      if (betterChatModule.isAnimationEnabled()
         && betterChatModule.typeSetting.getValue()
//#else
      if (cnclient$ChatComponentMixin$getBetterChatModule().isAnimationEnabled()
         && cnclient$ChatComponentMixin$getBetterChatModule().typeSetting.getValue()
//#endif
            == BetterChatModule.TypeChoice.BOUNCE) {
//#if MC_1_21_11
         offsetY += betterChatModule.bounceAnimation
//#else
         offsetY += cnclient$ChatComponentMixin$getBetterChatModule().bounceAnimation
//#endif
               .getValue()
            * 8.0F;
      }

      if (offsetX != 0.0F || offsetY != 0.0F) {
         matrix.translate(offsetX, offsetY);
      }
   }

   @Inject(
//#if MC_1_21_11
      method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;logChatMessage(Lnet/minecraft/client/GuiMessage;)V", shift = Shift.BEFORE),
//#else
      method = "addPlayerMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
      at = @At("HEAD"),
//#endif
      cancellable = true
   )
   private void interceptChatMessage(
//#if MC_1_21_11
      Component message, MessageSignature messageSignature, GuiMessageTag tag, CallbackInfo callback, @Local GuiMessage queuedMessage
//#else
      Component message, MessageSignature messageSignature, GuiMessageTag tag, CallbackInfo callback
//#endif
   ) {
//#if MC_1_21_11
      if (!skip) {
         Component originalMessage = message;
         ChatMessageEvent event = new ChatMessageEvent(tag, messageSignature, message);
         ClientAccess.eventBus
            .post(event);
         message = event.getMessage();
         messageSignature = event.getSignature();
//#else
      if (skip) {
         return;
      }

      ChatMessageEvent event = new ChatMessageEvent(tag, messageSignature, message);
      ClientAccess.eventBus
         .post(event);
      if (event.isCancelled()) {
//#endif
         callback.cancel();
//#if MC_1_21_11
         if (!event.isCancelled()) {
            if (!originalMessage.equals(message)) {
               skip = true;
               try {
                  this.addMessage(message, messageSignature, tag);
               } finally {
                  skip = false;
               }
               return;
            }
//#else
         return;
      }

      Component replacedMessage = event.getMessage();
      MessageSignature replacedSignature = event.getSignature();
      if (replacedMessage == null
         || replacedMessage.equals(message) && replacedSignature == messageSignature) {
         return;
      }
//#endif

//#if MC_1_21_11
            this.logChatMessage(queuedMessage);
            this.addMessageToDisplayQueue(queuedMessage);
            this.addMessageToQueue(queuedMessage);
         }
//#else
      skip = true;
      try {
         this.addPlayerMessage(replacedMessage, replacedSignature, tag);
      } finally {
         skip = false;
//#endif
      }
//#if MC_1_21_11
//#else
      callback.cancel();
//#endif
   }

   @ModifyExpressionValue(method = "addMessageToDisplayQueue", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 2))
   public int overrideDisplayQueueSize(int originalSize) {
//#if MC_1_21_11
      return betterChatModule.isToggled()
            && betterChatModule.longChatHistorySetting.getValue()
//#else
      return cnclient$ChatComponentMixin$getBetterChatModule().isToggled()
            && cnclient$ChatComponentMixin$getBetterChatModule().longChatHistorySetting.getValue()
//#endif
         ? 1
         : originalSize;
   }

   @ModifyExpressionValue(method = "addMessageToQueue", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 0))
   public int overrideMessageQueueSize(int originalSize) {
//#if MC_1_21_11
      return betterChatModule.isToggled()
            && betterChatModule.longChatHistorySetting.getValue()
//#else
      return cnclient$ChatComponentMixin$getBetterChatModule().isToggled()
            && cnclient$ChatComponentMixin$getBetterChatModule().longChatHistorySetting.getValue()
//#endif
         ? 1
         : originalSize;
   }

   @Inject(method = "clearMessages", at = @At("HEAD"), cancellable = true)
   private void preserveChatHistoryOnClear(boolean clearHistory, CallbackInfo callback) {
//#if MC_1_21_11
      if (betterChatModule.isToggled()
         && betterChatModule.noResetSetting.getValue()
//#else
      if (cnclient$ChatComponentMixin$getBetterChatModule().isToggled()
         && cnclient$ChatComponentMixin$getBetterChatModule().noResetSetting.getValue()
//#endif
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

//#if MC_1_21_11
   @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V", at = @At("HEAD"))
//#else
   @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V", at = @At("HEAD"))
//#endif
   private void enableCustomChatText(
//#if MC_1_21_11
      GuiGraphics graphics, Font font, int ignoredRenderInt1, int ignoredRenderInt2, int ignoredRenderInt3, boolean ignoredRenderFlag1, boolean ignoredRenderFlag2, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, Font font, int ignoredRenderInt1, int ignoredRenderInt2, int ignoredRenderInt3, net.minecraft.client.gui.components.ChatComponent.DisplayMode ignoredDisplayMode, boolean ignoredRenderFlag, CallbackInfo callback
//#endif
   ) {
//#if MC_1_21_11
      FontActiveTextCollector.customChatTextEnabled = fontsModule.isToggled()
         && fontsModule.chatSetting.getValue();
//#else
      FontActiveTextCollector.customChatTextEnabled = cnclient$ChatComponentMixin$getFontsModule().isToggled()
         && cnclient$ChatComponentMixin$getFontsModule().chatSetting.getValue();
//#endif
   }

//#if MC_1_21_11
   @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V", at = @At("RETURN"))
//#else
   @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V", at = @At("RETURN"))
//#endif
   private void disableCustomChatText(
//#if MC_1_21_11
      GuiGraphics graphics, Font font, int ignoredRenderInt1, int ignoredRenderInt2, int ignoredRenderInt3, boolean focused, boolean ignoredRenderFlag2, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, Font font, int ignoredRenderInt1, int ignoredRenderInt2, int ignoredRenderInt3, net.minecraft.client.gui.components.ChatComponent.DisplayMode ignoredDisplayMode, boolean focused, CallbackInfo callback
//#endif
   ) {
      boolean customText = FontActiveTextCollector.customChatTextEnabled;
      FontActiveTextCollector.customChatTextEnabled = false;
//#if MC_1_21_11
      // Focused chat queues text after the HUD has already flushed.
//#else
//#endif
      if (focused && customText) {
//#if MC_1_21_11
         fontsModule.flushFocusedChat();
//#else
         cnclient$ChatComponentMixin$getFontsModule().flushFocusedChat();
//#endif
      }
   }

   @Override
   public List getVisible() {
      return this.trimmedMessages;
   }
//#if MC_1_21_11
//#else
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
//#endif
}
//#endif
