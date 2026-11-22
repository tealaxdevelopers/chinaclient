package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.managers.ModuleRegistry;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
public interface MinecraftModuleBindings {
   @Invoker(value = "cnclient$bindMinecraftModules", remap = false)
   static void bind(ModuleRegistry registry) {
      throw new AssertionError("Mixin invoker was not applied");
   }
}
