 

















package grim.mixins;

import a.FJ;
import a.YJ;
import a.Yx;
import grim.mixin.Mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RenderShape;

@Mixin(target = "net.minecraft.world.level.block.state.BlockBehaviour")
public abstract class BlockBehaviourMixin {
    
    
    protected RenderShape getRenderShape(BlockState blockState) {
        RenderShape renderShape = RenderShape.MODEL;
        CancellableEvent event = new CancellableEvent(true, (Object)renderShape);
        Yx yx = new Yx(FJ.I((BlockState)blockState));
        yx.R();
        if (yx.w()) {
            event.setReturnValue((Object)RenderShape.INVISIBLE);
        }
        return event.isCancelled() ? (RenderShape)event.getReturnValue() : renderShape;
    }

    
    protected float getShadeBrightness(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        CancellableEvent event = new CancellableEvent(true);
        YJ yJ = new YJ();
        yJ.R();
        if (yJ.w()) {
            event.setReturnValue((Object)Float.valueOf(yJ.L()));
        }
        if (event.isCancelled()) {
            return ((Float)event.getReturnValue()).floatValue();
        }
        return blockState.isCollisionShapeFullBlock(blockGetter, blockPos) ? 0.2f : 1.0f;
    }

}
