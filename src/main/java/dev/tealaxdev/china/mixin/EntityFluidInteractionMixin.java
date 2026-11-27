//#if MC_26_1_2
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.movement.VelocityModule;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityFluidInteraction.class)
public class EntityFluidInteractionMixin {
   @ModifyExpressionValue(
      method = "update",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/material/FluidState;getFlow(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/Vec3;"
      )
   )
   private Vec3 modifyFluidPush(Vec3 originalPush) {
      VelocityModule velocity = ClientContext.getModule(VelocityModule.class);
      return velocity != null && velocity.isToggled() && velocity.liquidsSetting.getValue()
         ? Vec3.ZERO
         : originalPush;
   }
}
//#endif
