package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.managers.ModuleRegistry;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Block.class)
public interface BlockModuleBindings {
   @Invoker(value = "cnclient$bindBlockModules", remap = false)
   static void bind(ModuleRegistry registry) {
      throw new AssertionError("Mixin invoker was not applied");
   }
}
