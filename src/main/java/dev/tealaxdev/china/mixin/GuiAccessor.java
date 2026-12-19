//#if MC_26_2
package dev.tealaxdev.china.mixin;

import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * MC 26.2: Minecraft.clientLevelTeardownInProgress moved onto Gui.
 * MinecraftAccessor's cnclient$isDisconnecting() delegates here on 26.2.
 */
@Mixin(Gui.class)
public interface GuiAccessor {
   @Accessor("clientLevelTeardownInProgress")
   boolean cnclient$isClientLevelTeardownInProgress();
}
//#endif
