 

















package grim.mixins;

import a.C03;
import a.JQ;
import grim.mixin.Mixin;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

@Mixin(target = "net.minecraft.client.renderer.blockentity.BlockEntityRenderer")
public abstract class BlockEntityRendererMixin {
    
    
    default public boolean shouldRender(T object, Vec3 vec3) {
        CancellableEvent event = new CancellableEvent(true);
        object = (BlockEntity)object;
        JQ jQ = new JQ(C03.s(object));
        jQ.R();
        if (jQ.w()) {
            event.setReturnValue((Object)false);
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        return Vec3.atCenterOf((Vec3i)object.getBlockPos()).closerThan((Position)vec3, (double)this.getViewDistance());
    }

}
