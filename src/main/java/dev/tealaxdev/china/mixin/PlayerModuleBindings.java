package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.managers.ModuleRegistry;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Player.class)
public interface PlayerModuleBindings {
   @Invoker(value = "cnclient$bindPlayerModules", remap = false)
   static void bind(ModuleRegistry registry) {
      throw new AssertionError("Mixin invoker was not applied");
   }
}
