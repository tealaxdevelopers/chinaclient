 

















package grim.mixins;

import grim.mixin.Mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@Mixin(target = "net.minecraft.world.level.block.WebBlock")
public abstract class WebBlockMixin {
    
    
    protected void entityInside(BlockState blockState, Level level, BlockPos blockPos, Entity entity, InsideBlockEffectApplier insideBlockEffectApplier, boolean bl) {
        LivingEntity livingEntity;
        CancellableEvent event = new CancellableEvent(true);
        if (HookBridge.F(entity, blockPos)) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        Vec3 vec3 = new Vec3(0.25, (double)0.05f, 0.25);
        if (entity instanceof LivingEntity && (livingEntity = (LivingEntity)entity).hasEffect((Holder<MobEffect>)MobEffects.WEAVING)) {
            vec3 = new Vec3(0.5, 0.25, 0.5);
        }
        entity.makeStuckInBlock(blockState, vec3);
    }

}
