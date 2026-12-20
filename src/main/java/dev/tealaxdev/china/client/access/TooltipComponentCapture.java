package dev.tealaxdev.china.client.access;

//#if MC_1_21_8
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

/**
 * 1.21.8 / 1.21.5: GuiGraphicsMixin (the setTooltipForNextFrame capture hook) is not part of
 * these mixin sets, so a capture call would never be cancelled: the real tooltip got queued at
 * (0,0) in the screen corner while we drew an empty box. Build the components directly the way
 * vanilla's setTooltipForNextFrame does (text lines first, image inserted at index 1).
 */
public final class TooltipComponentCapture {
   private TooltipComponentCapture() {
      throw new AssertionError();
   }

   public static List captureComponents(GuiGraphics graphics, List text, Optional tooltipComponent) {
      List<ClientTooltipComponent> components = new ArrayList<>(text.size() + 1);
      for (Object line : text) {
         components.add(ClientTooltipComponent.create(((Component)line).getVisualOrderText()));
      }
      tooltipComponent.ifPresent(
         component -> components.add(components.isEmpty() ? 0 : 1, ClientTooltipComponent.create((TooltipComponent)component))
      );
      return components;
   }
}
//#else
//#if MC_1_21_11
import dev.tealaxdev.china.client.ClientAccess;

//#else
//#endif
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
//#if MC_1_21_11
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
//#endif

//#if MC_1_21_11
public final class TooltipComponentCapture implements ClientAccess {
   private static boolean captureEnabled;
   private static List capturedComponents;

//#else
public final class TooltipComponentCapture {
//#endif
   private TooltipComponentCapture() {
      throw new AssertionError();
   }

//#if MC_1_21_11
   public static List captureComponents(
      GuiGraphics graphics, List text, Optional tooltipComponent
   ) {
      // Stale components from an earlier tooltip must not leak into this one,
      // and captureEnabled must be restored even if the call throws - a stuck
      // true flag would make the mixin swallow every later vanilla tooltip.
      capturedComponents = null;
      captureEnabled = true;
      try {
         Font font = ClientAccess.mc().font;
         graphics.setTooltipForNextFrame(font, text, tooltipComponent, 0, 0);
      } finally {
         captureEnabled = false;
      }
      return capturedComponents == null
         ? new ArrayList()
         : new ArrayList(capturedComponents);
//#else
   public static List captureComponents(List text, Optional tooltipComponent) {
      List<ClientTooltipComponent> components = new ArrayList<>(text.size() + 1);
      for (Object line : text) {
         components.add(ClientTooltipComponent.create(((Component)line).getVisualOrderText()));
      }
      // Vanilla inserts the item image right after the first text line
      // (setTooltipForNextFrameInternal: list.add(1, ...)); appending it drew
      // the image below every line instead.
      tooltipComponent.ifPresent(
         component -> components.add(components.isEmpty() ? 0 : 1, ClientTooltipComponent.create((TooltipComponent)component))
      );
      return components;
//#endif
   }
//#if MC_1_21_11

   public static boolean isCaptureEnabled() {
      return captureEnabled;
   }

   public static void setCapturedComponents(List components) {
      capturedComponents = components;
   }

   static {
      captureEnabled = false;
   }
//#else
//#endif
}

//#endif
