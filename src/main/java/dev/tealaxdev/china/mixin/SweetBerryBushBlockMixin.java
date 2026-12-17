package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.movement.NoSlowModule;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.noSlowModule;

@Mixin(SweetBerryBushBlock.class)
public class SweetBerryBushBlockMixin {

   @WrapWithCondition(
      method = "entityInside",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;makeStuckInBlock(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/phys/Vec3;)V")
   )
   private boolean allowBerryBushSlowdown(
      Entity entity, BlockState blockState, Vec3 slowdown
   ) {
      // Only skip the stuck effect for the local player: other entities must
      // keep their client-side movement in sync with the server (same rule as
      // WebBlockMixin).
      return entity != Minecraft.getInstance().player
         || !noSlowModule.isToggled()
         || !noSlowModule.berryBushSetting.getValue();
   }

}
