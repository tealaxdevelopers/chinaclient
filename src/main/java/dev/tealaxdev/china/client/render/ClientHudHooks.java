//#if MC_26_2
package dev.tealaxdev.china.client.render;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * 26.2 extracts the GUI in Gui, while the client HUD code lives in the
 * GameRenderer mixin; GuiMixin reaches it through this interface.
 */
public interface ClientHudHooks {
   void cnclient$afterVanillaHud(GuiGraphicsExtractor graphics);

   void cnclient$beforeScreen(DeltaTracker deltaTracker, GuiGraphicsExtractor graphics);

   void cnclient$afterScreen(DeltaTracker deltaTracker);

   void cnclient$endGuiExtraction(DeltaTracker deltaTracker);
}
//#else
package dev.tealaxdev.china.client.render;
//#endif
