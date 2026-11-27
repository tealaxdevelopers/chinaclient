package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.movement.NoSlowModule;
import net.minecraft.world.level.block.HoneyBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.noSlowModule;

@Mixin(HoneyBlock.class)
public class HoneyBlockMixin {

   @ModifyExpressionValue(
      method = "entityInside",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/HoneyBlock;isSlidingDown(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)Z")
   )
   private boolean suppressHoneySliding(boolean originalSliding) {
      return noSlowModule.isToggled()
            && noSlowModule.honeySetting.getValue()
         ? false
         : originalSliding;
   }

}
