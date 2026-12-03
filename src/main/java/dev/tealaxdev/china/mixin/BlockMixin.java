package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.movement.NoSlowModule;
import dev.tealaxdev.china.client.modules.render.XrayModule;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.noslow;

@Mixin(Block.class)
public class BlockMixin {

   @Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
   private static void overrideXrayFaceVisibility(
      BlockState blockState, BlockState adjacentState, Direction face, CallbackInfoReturnable<Boolean> callback
   ) {
      if (XrayModule.getInstance()
            .isToggled()
         && XrayModule.getInstance()
            .shouldHideUnselectedBlocks()) {
         callback.cancel();
         var xray = XrayModule.getInstance();
         // shouldRenderFace has no block position; skip the position-dependent
         // bypass neighbor check (hasNonOccludingNeighbor) and decide purely
         // from the whitelist filter so blocks are not wrongly culled.
         boolean shouldRender = xray.shouldRenderBlockByFilter(blockState.getBlock());
         callback.setReturnValue(shouldRender);
      }
   }

   @Inject(method = "getFriction", at = @At("HEAD"), cancellable = true)
   private void overrideNoSlowFriction(CallbackInfoReturnable<Float> callback) {
      if (noslow.isToggled()) {
         Block block = (Block)(Object)this;
         if (noslow.iceSetting.getValue() && (block == Blocks.ICE || block == Blocks.PACKED_ICE || block == Blocks.BLUE_ICE)) {
            callback.setReturnValue(0.6F);
         }

         if (noslow.slimeSetting.getValue() && block == Blocks.SLIME_BLOCK) {
            callback.setReturnValue(0.6F);
         }

         if (noslow.honeySetting.getValue() && block == Blocks.HONEY_BLOCK) {
            callback.setReturnValue(0.6F);
         }
      }
   }

}
