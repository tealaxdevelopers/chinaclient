package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.HoneyBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.noSlowModule;

@Mixin(HoneyBlock.class)
public class HoneyBlockMixin {

   // entityInside gained a trailing boolean in 1.21.11/26.1.2, so the Entity is
   // captured from the arguments by type instead of hardcoding the signature:
   // it is argument 3 (BlockState, Level, BlockPos, Entity, ...) in all targets.
   @ModifyExpressionValue(
      method = "entityInside",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/HoneyBlock;isSlidingDown(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)Z")
   )
   private boolean suppressHoneySliding(boolean originalSliding, @Local(argsOnly = true) Entity entity) {
      // NoSlow only manages the local player's movement. Suppressing the slide
      // for every entity also freezes other players, mobs and items on honey
      // client-side, which desyncs them from the server (same rule as
      // SlimeBlockMixin/SweetBerryBushBlockMixin/WebBlockMixin).
      return entity == Minecraft.getInstance().player
            && noSlowModule.isToggled()
            && noSlowModule.honeySetting.getValue()
         ? false
         : originalSliding;
   }

}
