package dev.tealaxdev.china.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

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
   // 26.2 moved clientLevelTeardownInProgress onto Gui and mainRenderTarget
   // onto GameRenderer; keep the accessor API by delegating.
   @Unique
   default boolean cnclient$isDisconnecting() {
      return ((GuiAccessor) ((Minecraft)(Object)this).gui).cnclient$isClientLevelTeardownInProgress();
   }

   @Unique
   default void cnclient$setFramebuffer(RenderTarget mainRenderTarget) {
      ((GameRendererAccessor) ((Minecraft)(Object)this).gameRenderer)
         .cnclient$setMainRenderTarget(mainRenderTarget);
   }

   @Unique
   default RenderTarget cnclient$getFrambuffer() {
      return ((GameRendererAccessor) ((Minecraft)(Object)this).gameRenderer)
         .cnclient$getMainRenderTarget();
   }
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
