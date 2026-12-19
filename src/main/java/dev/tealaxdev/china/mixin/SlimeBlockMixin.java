package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.movement.NoSlowModule;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.noslow;

@Mixin(SlimeBlock.class)
public class SlimeBlockMixin {

   @Inject(method = "stepOn", at = @At("HEAD"), cancellable = true)
   private void suppressSlimeStepEffect(
      Level level, BlockPos blockPos, BlockState blockState, Entity entity, CallbackInfo callback
   ) {
      // NoSlow only manages the local player's movement. Cancelling for every
      // entity also freezes other players, mobs and items on slime blocks
      // client-side, which desyncs them from the server (same rule as
      // WebBlockMixin).
      if (entity == Minecraft.getInstance().player && noslow.isToggled() && noslow.slimeSetting.getValue()) {
         callback.cancel();
      }
   }

//#if MC_26_2
   // 26.2 removed SlimeBlock.bounceUp; the equivalent suppression lives in
   // EntityMixin (Entity.restituteMovementAfterCollisions).
//#else
   @Inject(method = "bounceUp", at = @At("HEAD"), cancellable = true)
   private void suppressSlimeBounce(Entity entity, CallbackInfo callback) {
      if (entity == Minecraft.getInstance().player && noslow.isToggled() && noslow.slimeSetting.getValue() && noslow.noSlimeBounceSetting.getValue()) {
         callback.cancel();
      }
   }
//#endif

}
