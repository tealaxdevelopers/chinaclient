package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.ESPModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityRenderDispatcherMixin {

   @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
   private void suppressBlockEntitySubmission(
      BlockEntityRenderState renderState, PoseStack poses, SubmitNodeCollector collector, CameraRenderState cameraState, CallbackInfo callback
   ) {
      if (!cnclient$BlockEntityRenderDispatcherMixin$getEspModule().isRenderingBlockEntities()) {
         if (cnclient$BlockEntityRenderDispatcherMixin$getNoRenderModule().shouldHideBlockEntityType(
            renderState.blockEntityType
         )) {
            callback.cancel();
         } else {
            if (cnclient$BlockEntityRenderDispatcherMixin$getNoRenderModule().isToggled()
               && cnclient$BlockEntityRenderDispatcherMixin$getNoRenderModule().tileEntitiesSetting.getValue()
               && renderState.blockPos.distSqr(Minecraft.getInstance().gameRenderer.getMainCamera().blockPosition())
                  > cnclient$BlockEntityRenderDispatcherMixin$getNoRenderModule().tileDistanceSetting
                        .getValue()
                     * cnclient$BlockEntityRenderDispatcherMixin$getNoRenderModule().tileDistanceSetting
                        .getValue()) {
               callback.cancel();
            }
         }
      }
   }

   @Unique
   private static ESPModule cnclient$BlockEntityRenderDispatcherMixin$getEspModule() {
      return ClientContext.getModule(ESPModule.class);
   }
   @Unique
   private static NoRenderModule cnclient$BlockEntityRenderDispatcherMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
}
