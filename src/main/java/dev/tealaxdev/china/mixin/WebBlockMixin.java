package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.movement.FastWebModule;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.fastWebModule;

@Mixin(WebBlock.class)
public class WebBlockMixin {

   @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
   private void cancelGrimWebEffects(
      BlockState state, Level level, BlockPos position, Entity entity, InsideBlockEffectApplier effects, boolean bl, CallbackInfo callback
   ) {
      if (fastWebModule.isGrimEnabled()) {
         callback.cancel();
      }
   }

}
