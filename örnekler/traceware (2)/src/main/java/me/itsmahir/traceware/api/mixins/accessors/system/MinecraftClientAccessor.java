package me.itsmahir.traceware.api.mixins.accessors.system;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MinecraftClient.class)
public interface MinecraftClientAccessor {

    @Invoker("doItemUse")
    void invokeDoItemUse();
}