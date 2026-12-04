package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
//#else
import org.spongepowered.asm.mixin.Unique;
//#endif
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.ClientRenderPipelines;
import dev.tealaxdev.china.client.modules.render.TooltipsModule;
import java.awt.Color;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TooltipRenderUtil.class)
public class TooltipRenderUtilMixin {
//#if MC_1_21_11
   private static final TooltipsModule tooltipsModule = ClientContext.getModule(TooltipsModule.class);
//#else
//#endif

   @WrapWithCondition(
//#if MC_1_21_11
      method = "renderTooltipBackground",
//#else
      method = "extractTooltipBackground",
//#endif
      at = @At(
         value = "INVOKE",
//#if MC_1_21_11
//#if MC_1_21_5
         target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Ljava/util/function/Function;Lnet/minecraft/resources/Identifier;IIII)V",
//#else
         target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
//#endif
//#else
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
//#endif
         ordinal = 1
      )
   )
   private static boolean renderColoredTooltipSprite(
//#if MC_1_21_5
      GuiGraphics graphics, java.util.function.Function<Identifier, net.minecraft.client.renderer.RenderType> pipeline, Identifier sprite, int x, int y, int width, int height
//#else
//#if MC_1_21_11
      GuiGraphics graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height
//#else
      GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height
//#endif
//#endif
   ) {
//#if MC_1_21_11
      Color tooltipColor = tooltipsModule.getTooltipColor();
      if (tooltipsModule.isToggled() && tooltipColor != null) {
//#else
      Color tooltipColor = cnclient$TooltipRenderUtilMixin$getTooltipsModule().getTooltipColor();
      if (cnclient$TooltipRenderUtilMixin$getTooltipsModule().isToggled() && tooltipColor != null) {
//#endif
         graphics.blitSprite(
//#if MC_1_21_5
            net.minecraft.client.renderer.RenderType::guiTextured,
//#else
            ClientRenderPipelines.POSITION_TEX_COLOR,
//#endif
            sprite,
            x,
            y,
            width,
            height,
            tooltipColor.hashCode()
         );
         return false;
      } else {
         return true;
      }
   }
//#if MC_1_21_11
//#else
   @Unique
   private static TooltipsModule cnclient$TooltipRenderUtilMixin$getTooltipsModule() {
      return ClientContext.getModule(TooltipsModule.class);
   }
//#endif
}

