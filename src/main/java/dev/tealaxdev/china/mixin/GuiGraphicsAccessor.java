package dev.tealaxdev.china.mixin;

import java.util.List;
import net.minecraft.client.gui.Font;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

//#if MC_1_21_11
@Mixin(GuiGraphics.class)
//#else
@Mixin(GuiGraphicsExtractor.class)
//#endif
public interface GuiGraphicsAccessor {
//#if MC_1_21_11
//#if MC_1_21_5
   @Invoker("renderTooltipInternal")
//#else
   @Invoker("renderTooltip")
//#endif
//#else
   /**
    * MC 26.1.2: GuiGraphicsExtractor.renderTooltip(Font, List, int, int,
    * ClientTooltipPositioner, Identifier) se volvio publica con el nombre
    * tooltip(Font, List<ClientTooltipComponent>, ...); el invoker apunta ahi.
    */
   @Invoker("tooltip")
//#endif
   void drawTooltipsHook(Font font, List components, int mouseX, int mouseY, ClientTooltipPositioner positioner, @Nullable Identifier background);

//#if MC_1_21_8
//#else
   @Accessor("hoveredTextStyle")
   void cnclient$hoverStyle(Style hoveredTextStyle);

   @Accessor("clickableTextStyle")
   void cnclient$clickStyle(Style clickableTextStyle);

   @Accessor("mouseX")
   int cnclient$mouseX();

   @Accessor("mouseY")
   int cnclient$mouseY();
//#endif
}

