package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HumanoidMobRenderer.class)
public class HumanoidMobRendererMixin {

   @ModifyReturnValue(method = "getEquipmentIfRenderable", at = @At("RETURN"))
   private static ItemStack suppressElytraEquipment(ItemStack originalStack) {
      return cnclient$HumanoidMobRendererMixin$getNoRenderModule().isToggled()
            && cnclient$HumanoidMobRendererMixin$getNoRenderModule().elytraSetting.getValue()
            && originalStack.is(Items.ELYTRA)
         ? ItemStack.EMPTY
         : originalStack;
   }
   @Unique
   private static NoRenderModule cnclient$HumanoidMobRendererMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
}
