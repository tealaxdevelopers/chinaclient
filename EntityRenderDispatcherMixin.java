//#if MC_1_21_8
package dev.tealaxdev.china.mixin;


import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.modules.render.ChamsModule;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EntityRenderEvent;
import dev.tealaxdev.china.client.render.EntityRenderStateAccess;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static final ChamsModule chamsModule = ClientContext.getModule(ChamsModule.class);

   @ModifyExpressionValue(
      method = "render(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/EntityRenderer;)V",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;shouldRenderShadow:Z")
   )
   private boolean applyEntityGlintAndShadow(
      boolean originalShouldRenderShadow, @Local(argsOnly = true) EntityRenderState renderState
   ) {
      if (chamsModule.shouldRenderGlintForEntity(
         EntityRenderStateAccess.getEntity(renderState)
      )) {
         return false;
      }
      if ((ClientContext.shaderRegistry != null && ClientContext.shaderRegistry.renderingIntoTarget)
         || noRenderModule.shouldHideEntityShadow()) {
         return false;
      }
      return originalShouldRenderShadow;
   }

   @Inject(
      method = "render(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("HEAD"),
      cancellable = true
   )
   public void onEntityRenderPre(
       EntityRenderState renderState, double x, double y, double z, PoseStack poses, MultiBufferSource collector, int packedLight, CallbackInfo callback
   ) {
      Entity entity = EntityRenderStateAccess.getEntity(renderState);
      if (entity == null) {
         return;
      }
      EntityRenderEvent.Pre event = EntityRenderEvent.Pre.create(
         entity, poses, collector
      );
      ClientAccess.eventBus.post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

   @Inject(
      method = "render(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("RETURN")
   )
   public void onEntityRenderPost(
       EntityRenderState renderState, double x, double y, double z, PoseStack poses, MultiBufferSource collector, int packedLight, CallbackInfo callback
   ) {
      Entity entity = EntityRenderStateAccess.getEntity(renderState);
      EntityRenderEvent.Post event = EntityRenderEvent.Post.create(
         entity, poses, collector
      );
      ClientAccess.eventBus
         .post(event);
   }

   @Inject(
      method = "render(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("HEAD")
   )
   public void applyEntityGlintAndFire(
       EntityRenderState renderState, double x, double y, double z, PoseStack poses, MultiBufferSource collector, int packedLight, CallbackInfo callback
   ) {
      Entity entity = EntityRenderStateAccess.getEntity(renderState);
      if (chamsModule.shouldRenderGlintForEntity(
         entity
      )) {
         renderState.displayFireAnimation = false;
      }

      if (noRenderModule.isToggled()
         && noRenderModule.fireSetting.getValue()
         && (
            noRenderModule.othersSetting.getValue()
               || entity instanceof LocalPlayer
               || entity instanceof EndCrystal
         )) {
         renderState.displayFireAnimation = false;
      }
   }
}
//#else
package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
//#else
import org.spongepowered.asm.mixin.Unique;
//#endif
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.modules.render.ChamsModule;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EntityRenderEvent;
import dev.tealaxdev.china.client.render.EntityRenderStateAccess;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//#if MC_1_21_11
import net.minecraft.client.renderer.state.CameraRenderState;
//#else
import net.minecraft.client.renderer.state.level.CameraRenderState;
//#endif
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
//#if MC_1_21_11
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static final ChamsModule chamsModule = ClientContext.getModule(ChamsModule.class);
//#else
//#endif

   @ModifyExpressionValue(method = "submit", at = @At(value = "INVOKE", target = "Ljava/util/List;isEmpty()Z"))
   private static boolean applyEntityGlintAndShadow(
      boolean originalShadowFlag, @Local(argsOnly = true) EntityRenderState renderState
   ) {
//#if MC_1_21_11
      if (chamsModule.shouldRenderGlintForEntity(
//#else
      if (cnclient$EntityRenderDispatcherMixin$getChamsModule().shouldRenderGlintForEntity(
//#endif
         EntityRenderStateAccess.getEntity(renderState)
      )) {
         return true;
      }
      return (ClientContext.shaderRegistry != null && ClientContext.shaderRegistry.renderingIntoTarget)
//#if MC_1_21_11
         || noRenderModule.shouldHideEntityShadow()
//#else
         || cnclient$EntityRenderDispatcherMixin$getNoRenderModule().shouldHideEntityShadow()
//#endif
         || originalShadowFlag;
   }

   @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
   public void onEntityRenderPre(
      EntityRenderState renderState, CameraRenderState cameraState, double x, double y, double z, PoseStack poses, SubmitNodeCollector collector, CallbackInfo callback
   ) {
      Entity entity = EntityRenderStateAccess.getEntity(renderState);
      if (entity == null) {
         return;
      }
      EntityRenderEvent.Pre event = EntityRenderEvent.Pre.create(
         entity, poses, collector
      );
      ClientAccess.eventBus.post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

   @Inject(method = "submit", at = @At("RETURN"))
   public void onEntityRenderPost(
      EntityRenderState renderState, CameraRenderState cameraState, double x, double y, double z, PoseStack poses, SubmitNodeCollector collector, CallbackInfo callback
   ) {
      Entity entity = EntityRenderStateAccess.getEntity(renderState);
      EntityRenderEvent.Post event = EntityRenderEvent.Post.create(
         entity, poses, collector
      );
      ClientAccess.eventBus
         .post(event);
   }

   @Inject(method = "submit", at = @At("HEAD"))
   public void applyEntityGlintAndFire(
      EntityRenderState renderState, CameraRenderState cameraState, double x, double y, double z, PoseStack poses, SubmitNodeCollector collector, CallbackInfo callback
   ) {
      Entity entity = EntityRenderStateAccess.getEntity(renderState);
//#if MC_1_21_11
      if (chamsModule.shouldRenderGlintForEntity(
//#else
      if (cnclient$EntityRenderDispatcherMixin$getChamsModule().shouldRenderGlintForEntity(
//#endif
         entity
      )) {
         renderState.displayFireAnimation = false;
      }

//#if MC_1_21_11
      if (noRenderModule.isToggled()
         && noRenderModule.fireSetting.getValue()
//#else
      if (cnclient$EntityRenderDispatcherMixin$getNoRenderModule().isToggled()
         && cnclient$EntityRenderDispatcherMixin$getNoRenderModule().fireSetting.getValue()
//#endif
         && (
//#if MC_1_21_11
            noRenderModule.othersSetting.getValue()
//#else
            cnclient$EntityRenderDispatcherMixin$getNoRenderModule().othersSetting.getValue()
//#endif
               || entity instanceof LocalPlayer
               || entity instanceof EndCrystal
         )) {
         renderState.displayFireAnimation = false;
      }
   }
//#if MC_1_21_11
//#else
   @Unique
   private static NoRenderModule cnclient$EntityRenderDispatcherMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
   @Unique
   private static ChamsModule cnclient$EntityRenderDispatcherMixin$getChamsModule() {
      return ClientContext.getModule(ChamsModule.class);
   }
//#endif
}
//#endif
