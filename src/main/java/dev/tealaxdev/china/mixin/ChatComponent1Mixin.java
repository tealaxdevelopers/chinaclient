//#if MC_1_21_8
package dev.tealaxdev.china.mixin;
//#else
package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
//#else
import org.spongepowered.asm.mixin.Unique;
//#endif
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.tealaxdev.china.client.modules.misc.BetterChatModule;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.access.ChatLineAccess;
import dev.tealaxdev.china.client.access.ChatGraphicsXOffset;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
//#if MC_1_21_11
import net.minecraft.client.GuiMessage.Line;
import net.minecraft.client.GuiMessageTag;
//#else
import net.minecraft.client.multiplayer.chat.GuiMessage.Line;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
//#endif
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net/minecraft/client/gui/components/ChatComponent$1")
public class ChatComponent1Mixin {
//#if MC_1_21_11
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static final BetterChatModule betterChatModule = ClientContext.getModule(BetterChatModule.class);
//#else
//#endif

//#if MC_1_21_11
   @ModifyExpressionValue(method = "accept", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/GuiMessage$Line;tag()Lnet/minecraft/client/GuiMessageTag;"))
//#else
   @ModifyExpressionValue(method = "accept", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/chat/GuiMessage$Line;tag()Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;"))
//#endif
   private GuiMessageTag hideMessageIndicator(GuiMessageTag originalTag) {
//#if MC_1_21_11
      return noRenderModule.isToggled()
            && noRenderModule.messageIndicatorSetting.getValue()
//#else
      return cnclient$ChatComponent1Mixin$getNoRenderModule().isToggled()
            && cnclient$ChatComponent1Mixin$getNoRenderModule().messageIndicatorSetting.getValue()
//#endif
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
//#if MC_1_21_11
      offsetX -= noRenderModule.isToggled()
            && noRenderModule.messageIndicatorSetting.getValue()
//#else
      offsetX -= cnclient$ChatComponent1Mixin$getNoRenderModule().isToggled()
            && cnclient$ChatComponent1Mixin$getNoRenderModule().messageIndicatorSetting.getValue()
//#endif
         ? 3
         : 0;
//#if MC_1_21_11
      if (betterChatModule.isAnimationEnabled()) {
//#else
      if (cnclient$ChatComponent1Mixin$getBetterChatModule().isAnimationEnabled()) {
//#endif
         lineAccess.getProgress()
            .setTarget(
               true
            );
         float progress = lineAccess.getProgress().updateAndGet();
         long addedAtMillis = lineAccess.cnclient$getAddTime();
//#if MC_1_21_11
         boolean animateBothAxes = betterChatModule.typeSetting.getValue()
//#else
         boolean animateBothAxes = cnclient$ChatComponent1Mixin$getBetterChatModule().typeSetting.getValue()
//#endif
            == BetterChatModule.TypeChoice.BOTH;
//#if MC_1_21_11
         if (betterChatModule.typeSetting.getValue()
//#else
         if (cnclient$ChatComponent1Mixin$getBetterChatModule().typeSetting.getValue()
//#endif
               == BetterChatModule.TypeChoice.VERTICAL
            || animateBothAxes) {
            messageY = (int)(messageY + 9.0F * (1.0F - progress));
         }

//#if MC_1_21_11
         if (betterChatModule.typeSetting.getValue()
//#else
         if (cnclient$ChatComponent1Mixin$getBetterChatModule().typeSetting.getValue()
//#endif
               == BetterChatModule.TypeChoice.HORIZONTAL
            || animateBothAxes) {
            offsetX = (int)(offsetX - minecraft.font.width(text) * (1.0F - progress));
         }

//#if MC_1_21_11
         if (betterChatModule.alphaSetting.getValue() != 0) {
//#else
         if (cnclient$ChatComponent1Mixin$getBetterChatModule().alphaSetting.getValue() != 0) {
//#endif
            float fadeProgress = Mth.clamp(
               (float)(System.currentTimeMillis() - addedAtMillis)
//#if MC_1_21_11
                  / (betterChatModule.alphaSetting.getValue())
//#else
                  / (cnclient$ChatComponent1Mixin$getBetterChatModule().alphaSetting.getValue())
//#endif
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
//#if MC_1_21_11
//#else
   @Unique
   private static NoRenderModule cnclient$ChatComponent1Mixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
   @Unique
   private static BetterChatModule cnclient$ChatComponent1Mixin$getBetterChatModule() {
      return ClientContext.getModule(BetterChatModule.class);
   }
//#endif
}
//#endif
