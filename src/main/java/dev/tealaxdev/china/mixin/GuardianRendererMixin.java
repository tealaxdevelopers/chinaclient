package dev.tealaxdev.china.mixin;


import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.render.EntityChamsRenderer;
//#if MC_1_21_8
import com.mojang.blaze3d.vertex.VertexConsumer;
//#else
import net.minecraft.client.renderer.SubmitNodeCollector;
//#endif
import net.minecraft.client.renderer.entity.GuardianRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuardianRenderer.class)
public class GuardianRendererMixin {
   @Inject(method = "renderBeam", at = @At("HEAD"), cancellable = true)
   private static void suppressGuardianBeamDuringChams(
      //#if MC_1_21_8
       PoseStack poses, VertexConsumer collector, Vec3 beamVector, float ignoredRenderFloat1, float ignoredRenderFloat2, float ignoredRenderFloat3, CallbackInfo callback
       //#else
       PoseStack poses, SubmitNodeCollector collector, Vec3 beamVector, float ignoredRenderFloat1, float ignoredRenderFloat2, float ignoredRenderFloat3, CallbackInfo callback
       //#endif
   ) {
      if (EntityChamsRenderer.isRenderingEntity()) {
         callback.cancel();
      }
   }
}
