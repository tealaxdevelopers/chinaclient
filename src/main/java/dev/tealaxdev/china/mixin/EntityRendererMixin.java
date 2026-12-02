//#if MC_1_21_8
package dev.tealaxdev.china.mixin;


import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.EntityRenderStateAccess;
import dev.tealaxdev.china.client.events.NameTagRenderEvent;
import dev.tealaxdev.china.client.modules.render.NameTagsModule;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
   private static final NameTagsModule nameTagsModule = ClientContext.getModule(NameTagsModule.class);

   @Inject(method = "renderNameTag", at = @At("HEAD"), cancellable = true)
   private void postNameTagRenderCheck(
      EntityRenderState renderState, Component nameTag, PoseStack poses, MultiBufferSource buffers, int packedLight, CallbackInfo callback
   ) {
      if (ClientContext.shaderRegistry != null && ClientContext.shaderRegistry.renderingIntoTarget) {
         callback.cancel();
         return;
      }

      Entity entity = EntityRenderStateAccess.getEntity(renderState);
      NameTagRenderEvent event = new NameTagRenderEvent(poses, entity);
      ClientAccess.eventBus.post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

   @Inject(method = "shouldShowName", at = @At("HEAD"), cancellable = true)
   private void suppressVanillaPlayerNameTag(
      Entity entity, double distanceSquared, CallbackInfoReturnable<Boolean> callback
   ) {
      if (entity instanceof Player && nameTagsModule.isToggled()) {
         callback.cancel();
         callback.setReturnValue(entity.hasCustomName());
      }
   }

   @Inject(method = "extractRenderState", at = @At("HEAD"))
   private void bindEntityToRenderState(
      Entity entity, EntityRenderState renderState, float partialTick, CallbackInfo callback
   ) {
      EntityRenderStateAccess.setEntity(renderState, entity);
   }
}
//#else
package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
//#else
import org.spongepowered.asm.mixin.Unique;
//#endif
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.EntityRenderStateAccess;
import dev.tealaxdev.china.client.events.NameTagRenderEvent;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.modules.player.NameProtectModule;
//#endif
import dev.tealaxdev.china.client.modules.render.NameTagsModule;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//#if MC_1_21_11
import net.minecraft.client.renderer.state.CameraRenderState;
//#else
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
//#endif
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
//#if MC_1_21_11
   private static final NameTagsModule nameTagsModule = ClientContext.getModule(NameTagsModule.class);
//#else

//#endif

//#if MC_1_21_11
   @Inject(method = "submitNameTag", at = @At("HEAD"), cancellable = true)
   private void postNameTagRenderCheck(
      EntityRenderState renderState, PoseStack poses, SubmitNodeCollector collector, CameraRenderState cameraState, CallbackInfo callback
//#else
   @Inject(method = "extractRenderState", at = @At("TAIL"))
   private void suppressVanillaNameTagInRenderState(
      Entity entity, EntityRenderState renderState, float partialTick, CallbackInfo callback
//#endif
   ) {
//#if MC_1_21_11
      if (ClientContext.shaderRegistry != null && ClientContext.shaderRegistry.renderingIntoTarget) {
         callback.cancel();
         return;
//#else
      boolean hide = ClientContext.shaderRegistry != null && ClientContext.shaderRegistry.renderingIntoTarget;
      if (!hide) {
         // repite el NameTagRenderEvent que antes se disparaba en submitNameTag
         // (consumers: NameTagsModule.onNameTagCheck y NoRenderModule.onNameTagRender;
         // ambos solo leen getEntity, el pose puede ir nulo).
         NameTagRenderEvent event = new NameTagRenderEvent(null, entity);
         ClientAccess.eventBus.post(event);
         hide = event.isCancelled();
         if (!hide && renderState.nameTag != null) {
            NameProtectModule nameProtect = ClientContext.getModule(NameProtectModule.class);
            if (nameProtect != null && nameProtect.isToggled()) {
               String original = renderState.nameTag.getString();
               String protectedName = nameProtect.protectNames(original);
               if (!original.equals(protectedName)) {
                  renderState.nameTag = Component.literal(protectedName);
               }
            }
         }
//#endif
      }

//#if MC_1_21_11
      Entity entity = EntityRenderStateAccess.getEntity(renderState);
      NameTagRenderEvent event = new NameTagRenderEvent(poses, entity);
      ClientAccess.eventBus.post(event);
      if (event.isCancelled()) {
         callback.cancel();
//#else
      if (hide) {
         renderState.nameTag = null;
//#endif
      }
   }

   @Inject(method = "shouldShowName", at = @At("HEAD"), cancellable = true)
   private void suppressVanillaPlayerNameTag(
      Entity entity, double distanceSquared, CallbackInfoReturnable<Boolean> callback
   ) {
//#if MC_1_21_11
      if (entity instanceof Player && nameTagsModule.isToggled()) {
//#else
      if (entity instanceof Player && cnclient$EntityRendererMixin$getNameTagsModule().isToggled()) {
//#endif
         callback.cancel();
         callback.setReturnValue(entity.hasCustomName());
      }
   }

   @Inject(method = "extractRenderState", at = @At("HEAD"))
   private void bindEntityToRenderState(
      Entity entity, EntityRenderState renderState, float partialTick, CallbackInfo callback
   ) {
      EntityRenderStateAccess.setEntity(renderState, entity);
   }
//#if MC_1_21_11
//#else
   @Unique
   private static NameTagsModule cnclient$EntityRendererMixin$getNameTagsModule() {
      return ClientContext.getModule(NameTagsModule.class);
   }
//#endif
}
//#endif
