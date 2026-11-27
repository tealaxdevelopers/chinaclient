package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.movement.EntityControlModule;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.entityControlModule;

@Mixin(Mob.class)
public class MobMixin {

   @Inject(method = "isSaddled", at = @At("HEAD"), cancellable = true)
   private void forceSaddledForEntityControl(CallbackInfoReturnable<Boolean> callback) {
      if (entityControlModule.isToggled()) {
         callback.setReturnValue(true);
      }
   }

}
