package dev.tealaxdev.china.mixin;

//#if MC_1_21_8
//#else
//#if MC_1_21_11
import com.llamalad7.mixinextras.sugar.Local;
//#else
//#endif
import dev.tealaxdev.china.client.ClientContext;
//#if MC_1_21_11
import dev.tealaxdev.china.client.access.TooltipComponentCapture;
//#else
//#endif
import dev.tealaxdev.china.client.render.FontActiveTextCollector;
import dev.tealaxdev.china.client.utils.inventory.ShulkerBoxItemPreview;
import dev.tealaxdev.china.client.gui.screens.ShulkerPreviewScreen;
import dev.tealaxdev.china.client.modules.render.TooltipsModule;
//#if MC_1_21_11
import java.util.List;
import java.util.Optional;
//#else
//#endif
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.ActiveTextCollector.Parameters;
import net.minecraft.client.gui.Font;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.GuiGraphics.HoveredTextEffects;
import net.minecraft.resources.Identifier;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiGraphicsExtractor.HoveredTextEffects;
//#endif
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//#if MC_1_21_11
@Mixin(GuiGraphics.class)
//#else
@Mixin(GuiGraphicsExtractor.class)
//#endif
public abstract class GuiGraphicsMixin {
   @Unique
   private boolean renderingPreviewItemCount;
//#if MC_1_21_11
   private static TooltipsModule tooltips = ClientContext.getModule(TooltipsModule.class);
//#else
//#endif

//#if MC_1_21_11
//#else
   // NOTE: 26.1.2 renamed renderItemCount (public) -> itemCount (private);
   // shadow the extractor's private member so preview call sites keep working.
//#endif
   @Shadow
//#if MC_1_21_11
   public abstract void renderItemCount(Font font, ItemStack stack, int x, int y, @Nullable String countText);
//#else
   private void itemCount(Font font, ItemStack stack, int x, int y, @Nullable String countText) {
   }
//#endif

   @Shadow
   protected abstract Parameters createDefaultTextParameters(float opacity);

//#if MC_1_21_11
   @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderItemBar(Lnet/minecraft/world/item/ItemStack;II)V"), method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V")
//#else
   @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemBar(Lnet/minecraft/world/item/ItemStack;II)V"), method = "itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V")
//#endif
   private void renderContainerItemPreview(
      Font font, ItemStack stack, int x, int y, @Nullable String countText, CallbackInfo callback
   ) {
//#if MC_1_21_11
      if (!tooltips.isToggled() || !tooltips.majorityItemSetting.getValue()) {
//#else
      if (!cnclient$GuiGraphicsMixin$getTooltips().isToggled() || !cnclient$GuiGraphicsMixin$getTooltips().majorityItemSetting.getValue()) {
//#endif
         return;
      }
//#if MC_1_21_11
      for (ShulkerBoxItemPreview preview : tooltips.inventoryContainerSnapshots) {
//#else
      for (ShulkerBoxItemPreview preview : cnclient$GuiGraphicsMixin$getTooltips().inventoryContainerSnapshots) {
//#endif
         if (preview.containerStack() != stack || preview.previewStack() == null) {
            continue;
         }
//#if MC_1_21_11
         tooltips.renderItemPreview((GuiGraphics)(Object)this, preview.previewStack(), x, y);
//#else
         cnclient$GuiGraphicsMixin$getTooltips().renderItemPreview((GuiGraphicsExtractor)(Object)this, preview.previewStack(), x, y);
//#endif
         break;
      }
   }

//#if MC_1_21_11
   @Inject(method = "renderItemCount", at = @At("HEAD"), cancellable = true)
//#else
   @Inject(method = "itemCount", at = @At("HEAD"), cancellable = true)
//#endif
   private void renderEmptyPreviewItemCount(
      Font font, ItemStack stack, int x, int y, String countText, CallbackInfo callback
   ) {
      if (this.renderingPreviewItemCount || !ShulkerPreviewScreen.isRenderingPreview() || stack.getCount() != 0) {
         return;
      }
      this.renderingPreviewItemCount = true;
      try {
//#if MC_1_21_11
         this.renderItemCount(font, stack, x, y, ChatFormatting.RED + "0");
//#else
         this.itemCount(font, stack, x, y, ChatFormatting.RED + "0");
//#endif
      } finally {
         // Same guard in both branches: an exception in the recursive count
         // render must not leave the instance permanently flagged and disable
         // every later 0-count preview.
         this.renderingPreviewItemCount = false;
      }
      callback.cancel();
   }

//#if MC_1_21_11
   @Inject(
      method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IILnet/minecraft/resources/Identifier;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphics;setTooltipForNextFrameInternal(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;Z)V",
         shift = Shift.BEFORE
      ),
      cancellable = true
   )
   private void captureTooltipComponents(
      Font font, List text, Optional image, int tooltipX, int tooltipY, Identifier background, CallbackInfo callback, @Local(ordinal = 1) List components
   ) {
      if (TooltipComponentCapture.isCaptureEnabled()) {
         TooltipComponentCapture.setCapturedComponents(components);
         callback.cancel();
      }
   }

   @Inject(method = "textRenderer(Lnet/minecraft/client/gui/GuiGraphics$HoveredTextEffects;Ljava/util/function/Consumer;)Lnet/minecraft/client/gui/ActiveTextCollector;", at = @At("HEAD"), cancellable = true)
//#else
   @Inject(method = "textRenderer(Lnet/minecraft/client/gui/GuiGraphicsExtractor$HoveredTextEffects;Ljava/util/function/Consumer;)Lnet/minecraft/client/gui/ActiveTextCollector;", at = @At("HEAD"), cancellable = true)
//#endif
   private void overrideChatTextCollector(
      HoveredTextEffects hoverEffects, Consumer submission, CallbackInfoReturnable<ActiveTextCollector> callback
   ) {
      if (FontActiveTextCollector.customChatTextEnabled) {
//#if MC_1_21_11
         FontActiveTextCollector collector = new FontActiveTextCollector(this.createDefaultTextParameters(1.0F), (GuiGraphics)(Object)this, hoverEffects, submission);
//#else
         FontActiveTextCollector collector = new FontActiveTextCollector(this.createDefaultTextParameters(1.0F), (GuiGraphicsExtractor)(Object)this, hoverEffects, submission);
//#endif
         callback.setReturnValue(collector);
      }
   }
//#if MC_1_21_11
//#else
   @Unique
   private static TooltipsModule cnclient$GuiGraphicsMixin$getTooltips() {
      return ClientContext.getModule(TooltipsModule.class);
   }
//#endif
}

//#endif
