//#if MC_1_21_5
package dev.tealaxdev.china.mixin;

import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRenderer.class)
public interface GameRendererAccessor {
   @Accessor("resourcePool")
   CrossFrameResourcePool getPool();

   @Invoker("bobView")
   void cnclient$bobView(PoseStack poses, float partialTick);

   @Invoker("bobHurt")
   void cnclient$bobViewHurt(PoseStack poses, float partialTick);
}
//#else
package dev.tealaxdev.china.mixin;

import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.GlobalSettingsUniform;
//#if MC_1_21_11
//#else
import net.minecraft.client.renderer.state.level.CameraRenderState;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

//#if MC_1_21_11
//#else
/**
 * MC 26.1.2: bobView/bobHurt reciben CameraRenderState primero (el partial
 * tick llego empaquetado en el estado extraido); los invokers se ajustan a
 * (CameraRenderState, PoseStack).
 */
//#endif
@Mixin(GameRenderer.class)
public interface GameRendererAccessor {
   @Accessor("resourcePool")
   CrossFrameResourcePool getPool();

   @Accessor("globalSettingsUniform")
   GlobalSettingsUniform getGlobalSettings();

//#if MC_1_21_11
//#else
   /**
    * MC 26.1.2: GameRenderer.fogRenderer es private final; exponerlo para
    * poder pedir el slice de fog por FogMode (p. ej. NONE = emptyBuffer
    * vanilla, fog sin efecto — asi renderiza la GUI vanilla sus items).
    */
   @Accessor("fogRenderer")
   net.minecraft.client.renderer.fog.FogRenderer getFogRenderer();

   @Accessor("guiRenderer")
   net.minecraft.client.gui.render.GuiRenderer getGuiRenderer();

//#if MC_26_2
   // 26.2 moved Minecraft.mainRenderTarget onto GameRenderer.
   @org.spongepowered.asm.mixin.Mutable
   @Accessor("mainRenderTarget")
   void cnclient$setMainRenderTarget(com.mojang.blaze3d.pipeline.RenderTarget mainRenderTarget);

   @Accessor("mainRenderTarget")
   com.mojang.blaze3d.pipeline.RenderTarget cnclient$getMainRenderTarget();
//#endif
//#endif
   @Invoker("bobView")
//#if MC_1_21_11
   void cnclient$bobView(PoseStack poses, float partialTick);
//#else
   void cnclient$bobView(CameraRenderState cameraState, PoseStack poses);
//#endif

   @Invoker("bobHurt")
//#if MC_1_21_11
   void cnclient$bobViewHurt(PoseStack poses, float partialTick);
//#else
   void cnclient$bobViewHurt(CameraRenderState cameraState, PoseStack poses);
//#endif
}

//#endif
