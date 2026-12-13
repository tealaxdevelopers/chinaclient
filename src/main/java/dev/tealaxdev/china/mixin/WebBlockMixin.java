package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.movement.FastWebModule;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import net.minecraft.client.Minecraft;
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
//#if MC_1_21_8
      BlockState state, Level level, BlockPos position, Entity entity, InsideBlockEffectApplier effects, CallbackInfo callback
//#else
      BlockState state, Level level, BlockPos position, Entity entity, InsideBlockEffectApplier effects, boolean bl, CallbackInfo callback
//#endif
   ) {
      // FastWeb only manages the local player's movement. Cancelling for every
      // entity in the web would also freeze other players, mobs and items
      // client-side.
      if (entity == Minecraft.getInstance().player && fastWebModule != null && fastWebModule.isGrimEnabled()) {
         callback.cancel();
      }
   }

}
