//#if MC_1_21_8
package dev.tealaxdev.china.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.ESPModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityRenderDispatcherMixin {
   private static final ESPModule espModule = ClientContext.getModule(ESPModule.class);
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);

   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void suppressBlockEntitySubmission(
      BlockEntity blockEntity, float partialTick, PoseStack poses, MultiBufferSource buffers, CallbackInfo callback
   ) {
      if (!espModule.isRenderingBlockEntities()) {
         if (noRenderModule.shouldHideBlockEntityType(blockEntity.getType())) {
            callback.cancel();
         } else if (noRenderModule.isToggled()
            && noRenderModule.tileEntitiesSetting.getValue()
            && blockEntity.getBlockPos().distSqr(Minecraft.getInstance().gameRenderer.getMainCamera().blockPosition())
               > noRenderModule.tileDistanceSetting.getValue() * noRenderModule.tileDistanceSetting.getValue()) {
            callback.cancel();
         }
      }
   }
}
//#else
package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
//#else
import org.spongepowered.asm.mixin.Unique;
//#endif
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.ESPModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
//#if MC_1_21_11
import net.minecraft.client.renderer.state.CameraRenderState;
//#else
import net.minecraft.client.renderer.state.level.CameraRenderState;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityRenderDispatcherMixin {
//#if MC_1_21_11
   private static final ESPModule espModule = ClientContext.getModule(ESPModule.class);
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
//#else
//#endif

   @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
   private void suppressBlockEntitySubmission(
      BlockEntityRenderState renderState, PoseStack poses, SubmitNodeCollector collector, CameraRenderState cameraState, CallbackInfo callback
   ) {
//#if MC_1_21_11
      if (!espModule.isRenderingBlockEntities()) {
         if (noRenderModule.shouldHideBlockEntityType(
//#else
      if (!cnclient$BlockEntityRenderDispatcherMixin$getEspModule().isRenderingBlockEntities()) {
         if (cnclient$BlockEntityRenderDispatcherMixin$getNoRenderModule().shouldHideBlockEntityType(
//#endif
            renderState.blockEntityType
         )) {
            callback.cancel();
         } else {
//#if MC_1_21_11
            if (noRenderModule.isToggled()
               && noRenderModule.tileEntitiesSetting.getValue()
//#else
            if (cnclient$BlockEntityRenderDispatcherMixin$getNoRenderModule().isToggled()
               && cnclient$BlockEntityRenderDispatcherMixin$getNoRenderModule().tileEntitiesSetting.getValue()
//#endif
               && renderState.blockPos.distSqr(Minecraft.getInstance().gameRenderer.getMainCamera().blockPosition())
//#if MC_1_21_11
                  > noRenderModule.tileDistanceSetting
//#else
                  > cnclient$BlockEntityRenderDispatcherMixin$getNoRenderModule().tileDistanceSetting
//#endif
                        .getValue()
//#if MC_1_21_11
                     * noRenderModule.tileDistanceSetting
//#else
                     * cnclient$BlockEntityRenderDispatcherMixin$getNoRenderModule().tileDistanceSetting
//#endif
                        .getValue()) {
               callback.cancel();
            }
         }
      }
   }

//#if MC_1_21_11
//#else
   @Unique
   private static ESPModule cnclient$BlockEntityRenderDispatcherMixin$getEspModule() {
      return ClientContext.getModule(ESPModule.class);
   }
   @Unique
   private static NoRenderModule cnclient$BlockEntityRenderDispatcherMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
//#endif
}
//#endif
