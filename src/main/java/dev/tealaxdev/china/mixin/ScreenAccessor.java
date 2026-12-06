package dev.tealaxdev.china.mixin;

import java.util.List;
//#if MC_1_21_8
import net.minecraft.client.Minecraft;
//#endif
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Screen.class)
public interface ScreenAccessor {
   @Accessor("renderables")
   List getDrawables();

   @Mutable
   @Accessor("renderables")
   void setDrawables(List renderables);

   //#if MC_1_21_8
   @Invoker("init")
   void cnclient$init(Minecraft minecraft, int width, int height);
   //#endif
   @Invoker("addRenderableWidget")
   GuiEventListener addDrawableChildHook(GuiEventListener child);
}
