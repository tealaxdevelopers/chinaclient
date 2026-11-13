package me.itsmahir.traceware.api.mixins.accessors.render;

import net.minecraft.client.model.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ModelPart.Cuboid.class)
public interface ModelPartCuboidAccessor {

    @Accessor("sides")
    ModelPart.Quad[] getSides();
}