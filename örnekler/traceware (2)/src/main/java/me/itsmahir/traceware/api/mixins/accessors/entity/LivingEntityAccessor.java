package me.itsmahir.traceware.api.mixins.accessors.entity;

import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {

    @Accessor("leaningPitch")
    void setLeaningPitch(float leaningPitch);

    @Accessor("leaningPitch")
    float getLeaningPitch();

    @Accessor("lastLeaningPitch")
    void setLastLeaningPitch(float lastLeaningPitch);

    @Accessor("lastLeaningPitch")
    float getLastLeaningPitch();
}