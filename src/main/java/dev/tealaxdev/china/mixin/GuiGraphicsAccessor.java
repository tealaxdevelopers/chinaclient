/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.mixin;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiGraphicsExtractor.class)
public interface GuiGraphicsAccessor {
   /**
    * MC 26.1.2: GuiGraphicsExtractor.renderTooltip(Font, List, int, int,
    * ClientTooltipPositioner, Identifier) se volvio publica con el nombre
    * tooltip(Font, List<ClientTooltipComponent>, ...); el invoker apunta ahi.
    */
   @Invoker("tooltip")
   void drawTooltipsHook(Font font, List components, int mouseX, int mouseY, ClientTooltipPositioner positioner, @Nullable Identifier background);

   @Accessor("hoveredTextStyle")
   void cnclient$hoverStyle(Style hoveredTextStyle);

   @Accessor("clickableTextStyle")
   void cnclient$clickStyle(Style clickableTextStyle);

   @Accessor("mouseX")
   int cnclient$mouseX();

   @Accessor("mouseY")
   int cnclient$mouseY();
}
