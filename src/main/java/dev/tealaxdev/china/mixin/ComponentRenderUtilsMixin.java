package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.tealaxdev.china.client.modules.misc.BetterChatModule;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.render.AtlasTextRenderer;
import dev.tealaxdev.china.client.modules.client.FontsModule;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.network.chat.FormattedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ComponentRenderUtils.class)
public class ComponentRenderUtilsMixin {

   @ModifyExpressionValue(method = "wrapComponents", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;getSplitter()Lnet/minecraft/client/StringSplitter;"))
   private static StringSplitter useChatFontSplitter(StringSplitter originalSplitter) {
      AtlasTextRenderer textRenderer = FontRenderer.INSTANCE
         .getRenderer();
      return textRenderer != null
            && cnclient$ComponentRenderUtilsMixin$getFontsModule().isToggled()
            && cnclient$ComponentRenderUtilsMixin$getFontsModule().chatSetting.getValue()
         ? textRenderer.getSplitter()
         : originalSplitter;
   }

   @ModifyVariable(method = "wrapComponents", at = @At("HEAD"), ordinal = 0, argsOnly = true)
   private static FormattedText highlightOwnName(FormattedText originalText) {
      return cnclient$ComponentRenderUtilsMixin$getBetterChatModule().highlightNames(originalText);
   }

   @Unique
   private static BetterChatModule cnclient$ComponentRenderUtilsMixin$getBetterChatModule() {
      return ClientContext.getModule(BetterChatModule.class);
   }
   @Unique
   private static FontsModule cnclient$ComponentRenderUtilsMixin$getFontsModule() {
      return ClientContext.getModule(FontsModule.class);
   }
}
