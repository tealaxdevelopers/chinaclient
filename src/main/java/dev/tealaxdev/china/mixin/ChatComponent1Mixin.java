package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.tealaxdev.china.client.modules.misc.BetterChatModule;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.access.ChatLineAccess;
import dev.tealaxdev.china.client.access.ChatGraphicsXOffset;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.multiplayer.chat.GuiMessage.Line;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net/minecraft/client/gui/components/ChatComponent$1")
public class ChatComponent1Mixin {

   @ModifyExpressionValue(method = "accept", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/chat/GuiMessage$Line;tag()Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;"))
   private GuiMessageTag hideMessageIndicator(GuiMessageTag originalTag) {
      return cnclient$ChatComponent1Mixin$getNoRenderModule().isToggled()
            && cnclient$ChatComponent1Mixin$getNoRenderModule().messageIndicatorSetting.getValue()
         ? null
         : originalTag;
   }

   @WrapOperation(method = "accept", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;handleMessage(IFLnet/minecraft/util/FormattedCharSequence;)Z"))
   private boolean suppressMessageIndicatorIcon(
      ChatGraphicsAccess graphics, int messageY, float opacity, FormattedCharSequence text, Operation original, @Local(argsOnly = true) Line line
   ) {
      ChatLineAccess lineAccess = (ChatLineAccess)(Object)line;
      Minecraft minecraft = Minecraft.getInstance();
      int offsetX = 0;
      offsetX -= cnclient$ChatComponent1Mixin$getNoRenderModule().isToggled()
            && cnclient$ChatComponent1Mixin$getNoRenderModule().messageIndicatorSetting.getValue()
         ? 3
         : 0;
      if (cnclient$ChatComponent1Mixin$getBetterChatModule().isAnimationEnabled()) {
         lineAccess.getProgress()
            .setTarget(
               true
            );
         float progress = lineAccess.getProgress().updateAndGet();
         long addedAtMillis = lineAccess.cnclient$getAddTime();
         boolean animateBothAxes = cnclient$ChatComponent1Mixin$getBetterChatModule().typeSetting.getValue()
            == BetterChatModule.TypeChoice.BOTH;
         if (cnclient$ChatComponent1Mixin$getBetterChatModule().typeSetting.getValue()
               == BetterChatModule.TypeChoice.VERTICAL
            || animateBothAxes) {
            messageY = (int)(messageY + 9.0F * (1.0F - progress));
         }

         if (cnclient$ChatComponent1Mixin$getBetterChatModule().typeSetting.getValue()
               == BetterChatModule.TypeChoice.HORIZONTAL
            || animateBothAxes) {
            offsetX = (int)(offsetX - minecraft.font.width(text) * (1.0F - progress));
         }

         if (cnclient$ChatComponent1Mixin$getBetterChatModule().alphaSetting.getValue() != 0) {
            float fadeProgress = Mth.clamp(
               (float)(System.currentTimeMillis() - addedAtMillis)
                  / (cnclient$ChatComponent1Mixin$getBetterChatModule().alphaSetting.getValue())
                     .intValue(),
               0.0F,
               1.0F
            );
            opacity *= fadeProgress;
            if (opacity < 0.05) {
               opacity = 0.0F;
            }
         }
      }

      if (graphics instanceof ChatGraphicsXOffset offsetGraphics) {
         offsetGraphics.cnclient$updateX(offsetX);
      }

      return (Boolean)original.call(graphics, messageY, opacity, text);
   }
   @Unique
   private static NoRenderModule cnclient$ChatComponent1Mixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
   @Unique
   private static BetterChatModule cnclient$ChatComponent1Mixin$getBetterChatModule() {
      return ClientContext.getModule(BetterChatModule.class);
   }
}
