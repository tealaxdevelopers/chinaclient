package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.FontActiveTextCollector;
import dev.tealaxdev.china.client.utils.inventory.ShulkerBoxItemPreview;
import dev.tealaxdev.china.client.gui.screens.ShulkerPreviewScreen;
import dev.tealaxdev.china.client.modules.render.TooltipsModule;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.ActiveTextCollector.Parameters;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiGraphicsExtractor.HoveredTextEffects;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsMixin {
   @Unique
   private boolean renderingPreviewItemCount;

   // NOTE: 26.1.2 renamed renderItemCount (public) -> itemCount (private);
   // shadow the extractor's private member so preview call sites keep working.
   @Shadow
   private void itemCount(Font font, ItemStack stack, int x, int y, @Nullable String countText) {
   }

   @Shadow
   protected abstract Parameters createDefaultTextParameters(float opacity);

   @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemBar(Lnet/minecraft/world/item/ItemStack;II)V"), method = "itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V")
   private void renderContainerItemPreview(
      Font font, ItemStack stack, int x, int y, @Nullable String countText, CallbackInfo callback
   ) {
      if (!cnclient$GuiGraphicsMixin$getTooltips().isToggled() || !cnclient$GuiGraphicsMixin$getTooltips().majorityItemSetting.getValue()) {
         return;
      }
      for (ShulkerBoxItemPreview preview : cnclient$GuiGraphicsMixin$getTooltips().inventoryContainerSnapshots) {
         if (preview.containerStack() != stack || preview.previewStack() == null) {
            continue;
         }
         cnclient$GuiGraphicsMixin$getTooltips().renderItemPreview((GuiGraphicsExtractor)(Object)this, preview.previewStack(), x, y);
         break;
      }
   }

   @Inject(method = "itemCount", at = @At("HEAD"), cancellable = true)
   private void renderEmptyPreviewItemCount(
      Font font, ItemStack stack, int x, int y, String countText, CallbackInfo callback
   ) {
      if (this.renderingPreviewItemCount || !ShulkerPreviewScreen.isRenderingPreview() || stack.getCount() != 0) {
         return;
      }
      this.renderingPreviewItemCount = true;
      try {
         this.itemCount(font, stack, x, y, ChatFormatting.RED + "0");
      } finally {
         this.renderingPreviewItemCount = false;
      }
      callback.cancel();
   }

   @Inject(method = "textRenderer(Lnet/minecraft/client/gui/GuiGraphicsExtractor$HoveredTextEffects;Ljava/util/function/Consumer;)Lnet/minecraft/client/gui/ActiveTextCollector;", at = @At("HEAD"), cancellable = true)
   private void overrideChatTextCollector(
      HoveredTextEffects hoverEffects, Consumer submission, CallbackInfoReturnable<ActiveTextCollector> callback
   ) {
      if (FontActiveTextCollector.customChatTextEnabled) {
         FontActiveTextCollector collector = new FontActiveTextCollector(this.createDefaultTextParameters(1.0F), (GuiGraphicsExtractor)(Object)this, hoverEffects, submission);
         callback.setReturnValue(collector);
      }
   }
   @Unique
   private static TooltipsModule cnclient$GuiGraphicsMixin$getTooltips() {
      return ClientContext.getModule(TooltipsModule.class);
   }
}
