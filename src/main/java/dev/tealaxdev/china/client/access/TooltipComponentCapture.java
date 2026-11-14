/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.access;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public final class TooltipComponentCapture {
   private TooltipComponentCapture() {
      throw new AssertionError();
   }

   public static List captureComponents(List text, Optional tooltipComponent) {
      List<ClientTooltipComponent> components = new ArrayList<>(text.size() + 1);
      for (Object line : text) {
         components.add(ClientTooltipComponent.create(((Component)line).getVisualOrderText()));
      }
      tooltipComponent.ifPresent(
         component -> components.add(ClientTooltipComponent.create((TooltipComponent)component))
      );
      return components;
   }
}
