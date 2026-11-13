 

















package grim.mixins;

import a.FJ;
import grim.mixin.Mixin;
import grim.modules.movement.NoSlow;
import grim.modules.visuals.XRay;
import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

@Mixin(target = "net.minecraft.world.level.block.Block")
public abstract class BlockMixin {
    
    
    public float getFriction() {
        CancellableEvent event = new CancellableEvent(true);
        NoSlow uM2 = (NoSlow)GrimBridge.H(NoSlow.class);
        if (uM2 != null && uM2.L()) {
            Block block = this;
            if (uM2.r().P() && block == Blocks.SLIME_BLOCK) {
                event.setReturnValue((Object)Float.valueOf(Blocks.OBSIDIAN.getFriction()));
            }
            if (uM2.G().P() && (block == Blocks.ICE || block == Blocks.PACKED_ICE || block == Blocks.BLUE_ICE || block == Blocks.FROSTED_ICE) && !Minecraft.getInstance().options.keyJump.isDown()) {
                event.setReturnValue((Object)Float.valueOf(Blocks.OBSIDIAN.getFriction()));
            }
        }
        if (event.isCancelled()) {
            return ((Float)event.getReturnValue()).floatValue();
        }
        return this.friction;
    }

    
    public static boolean shouldRenderFace(BlockState blockState, BlockState blockState2, Direction direction) {
        VoxelShape voxelShape = blockState2.getFaceOcclusionShape(direction.getOpposite());
        if (voxelShape == Shapes.block()) {
            boolean bl = false;
            CancellableEvent event = new CancellableEvent(true, (Object)bl);
            XRay uZ = (XRay)GrimBridge.H(XRay.class);
            if (uZ != null && uZ.L()) {
                event.setReturnValue((Object)uZ.p(FJ.I((BlockState)blockState), ((Boolean)event.getReturnValue()).booleanValue()));
            }
            return event.isCancelled() ? (Boolean)event.getReturnValue() : bl;
        }
        if (blockState.skipRendering(blockState2, direction)) {
            boolean bl = false;
            CancellableEvent event2 = new CancellableEvent(true, (Object)bl);
            XRay uZ = (XRay)GrimBridge.H(XRay.class);
            if (uZ != null && uZ.L()) {
                event2.setReturnValue((Object)uZ.p(FJ.I((BlockState)blockState), ((Boolean)event2.getReturnValue()).booleanValue()));
            }
            return event2.isCancelled() ? (Boolean)event2.getReturnValue() : bl;
        }
        if (voxelShape == Shapes.empty()) {
            boolean bl = true;
            CancellableEvent event3 = new CancellableEvent(true, (Object)bl);
            XRay uZ = (XRay)GrimBridge.H(XRay.class);
            if (uZ != null && uZ.L()) {
                event3.setReturnValue((Object)uZ.p(FJ.I((BlockState)blockState), ((Boolean)event3.getReturnValue()).booleanValue()));
            }
            return event3.isCancelled() ? (Boolean)event3.getReturnValue() : bl;
        }
        VoxelShape voxelShape2 = blockState.getFaceOcclusionShape(direction);
        if (voxelShape2 == Shapes.empty()) {
            boolean bl = true;
            CancellableEvent event4 = new CancellableEvent(true, (Object)bl);
            XRay uZ = (XRay)GrimBridge.H(XRay.class);
            if (uZ != null && uZ.L()) {
                event4.setReturnValue((Object)uZ.p(FJ.I((BlockState)blockState), ((Boolean)event4.getReturnValue()).booleanValue()));
            }
            return event4.isCancelled() ? (Boolean)event4.getReturnValue() : bl;
        }
        ShapePairKey shapePairKey = new ShapePairKey(voxelShape2, voxelShape);
        Object2ByteLinkedOpenHashMap<ShapePairKey> object2ByteLinkedOpenHashMap = OCCLUSION_CACHE.get();
        byte by = object2ByteLinkedOpenHashMap.getAndMoveToFirst((Object)shapePairKey);
        if (by != 127) {
            boolean bl = by != 0;
            CancellableEvent event5 = new CancellableEvent(true, (Object)bl);
            XRay uZ = (XRay)GrimBridge.H(XRay.class);
            if (uZ != null && uZ.L()) {
                event5.setReturnValue((Object)uZ.p(FJ.I((BlockState)blockState), ((Boolean)event5.getReturnValue()).booleanValue()));
            }
            return event5.isCancelled() ? (Boolean)event5.getReturnValue() : bl;
        }
        boolean bl = Shapes.joinIsNotEmpty((VoxelShape)voxelShape2, (VoxelShape)voxelShape, (BooleanOp)BooleanOp.ONLY_FIRST);
        if (object2ByteLinkedOpenHashMap.size() == 256) {
            object2ByteLinkedOpenHashMap.removeLastByte();
        }
        object2ByteLinkedOpenHashMap.putAndMoveToFirst((Object)shapePairKey, (byte)(bl ? 1 : 0));
        boolean bl2 = bl;
        CancellableEvent event6 = new CancellableEvent(true, (Object)bl2);
        XRay uZ = (XRay)GrimBridge.H(XRay.class);
        if (uZ != null && uZ.L()) {
            event6.setReturnValue((Object)uZ.p(FJ.I((BlockState)blockState), ((Boolean)event6.getReturnValue()).booleanValue()));
        }
        return event6.isCancelled() ? (Boolean)event6.getReturnValue() : bl2;
    }

    
    public float getSpeedFactor() {
        CancellableEvent event = new CancellableEvent(true);
        NoSlow uM2 = (NoSlow)GrimBridge.H(NoSlow.class);
        if (uM2 != null && uM2.L()) {
            Block block = this;
            if (uM2.w().P() && block == Blocks.SOUL_SAND) {
                event.setReturnValue((Object)Float.valueOf(Blocks.OBSIDIAN.getSpeedFactor()));
            }
            if (uM2.R().P() && block == Blocks.HONEY_BLOCK) {
                event.setReturnValue((Object)Float.valueOf(Blocks.OBSIDIAN.getSpeedFactor()));
            }
        }
        if (event.isCancelled()) {
            return ((Float)event.getReturnValue()).floatValue();
        }
        return this.speedFactor;
    }

}
