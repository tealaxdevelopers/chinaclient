package dev.tealaxdev.china.mixin;


import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.render.EntityChamsRenderer;
//#if MC_1_21_8
import net.minecraft.client.renderer.MultiBufferSource;
//#else
import net.minecraft.client.renderer.SubmitNodeCollector;
//#endif
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandLayer.class)
public class ItemInHandLayerMixin {
   //#if MC_1_21_8
   @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
   private void suppressHeldItemDuringChams(
      ArmedEntityRenderState entityState, ItemStackRenderState itemState, HumanoidArm arm, PoseStack poses, MultiBufferSource collector, int packedLight, CallbackInfo callback
   //#else
   @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
   private void suppressHeldItemDuringChams(
      ArmedEntityRenderState entityState, ItemStackRenderState itemState, ItemStack stack, HumanoidArm arm, PoseStack poses, SubmitNodeCollector collector, int packedLight, CallbackInfo callback
   //#endif
   ) {
      if (EntityChamsRenderer.isRenderingEntity()) {
         callback.cancel();
      }
   }
}
