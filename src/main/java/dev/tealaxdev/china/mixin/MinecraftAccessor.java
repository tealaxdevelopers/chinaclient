package dev.tealaxdev.china.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Pure accessor interface. Mixin only accepts an interface mixin on a class
 * target when every method is an @Accessor/@Invoker, so helper methods must
 * never live here. 26.2 moved the shadowed members away from Minecraft; the
 * call sites delegate instead: clientLevelTeardownInProgress lives on Gui
 * (GuiAccessor) and mainRenderTarget on GameRenderer (GameRendererAccessor).
 */
@Mixin(Minecraft.class)
public interface MinecraftAccessor {
   @Invoker("startAttack")
   boolean attack();

   @Invoker("startUseItem")
   void interact();

   @Accessor("rightClickDelay")
   void setItemUseCooldown(int rightClickDelay);

   @Accessor("rightClickDelay")
   int getItemUseCooldown();

//#if MC_26_2
//#else
   @Accessor("clientLevelTeardownInProgress")
   boolean cnclient$isDisconnecting();

   @Mutable
   @Accessor("mainRenderTarget")
   void cnclient$setFramebuffer(RenderTarget mainRenderTarget);

   @Accessor("mainRenderTarget")
   RenderTarget cnclient$getFrambuffer();
//#endif

   @Accessor("instance")
   static void cnclient$setInstance(Minecraft instance) {
      throw new UnsupportedOperationException();
   }
}
