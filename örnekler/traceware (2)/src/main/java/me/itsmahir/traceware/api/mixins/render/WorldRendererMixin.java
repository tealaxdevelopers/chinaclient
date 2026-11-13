package me.itsmahir.traceware.api.mixins.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.impl.render.RenderEntityEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderShaderEvent;
import me.itsmahir.traceware.client.modules.impl.visuals.BlockHighlightModule;
import me.itsmahir.traceware.client.modules.impl.visuals.FreecamModule;
import me.itsmahir.traceware.client.modules.impl.visuals.NoRenderModule;
import me.itsmahir.traceware.client.modules.impl.visuals.atmosphere.AtmosphereModule;
import me.itsmahir.traceware.client.modules.impl.visuals.atmosphere.SkyShader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.ObjectAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {

    @Shadow @Final private EntityRenderDispatcher entityRenderDispatcher;

    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
    private void renderSky(FrameGraphBuilder frameGraphBuilder, Camera camera, float tickDelta, Fog fog, CallbackInfo ci) {
        AtmosphereModule atmosphere = TraceWare.MODULE_MANAGER.getModule(AtmosphereModule.class);
        if (atmosphere.isToggled() && atmosphere.modifySky.getValue() && atmosphere.skyMode.getValue().equals("Custom")) {
            SkyShader.renderFullSky(frameGraphBuilder, camera, tickDelta, fog);
            ci.cancel();
        }
    }

    @Inject(method = "render", at = @At(value = "HEAD"))
    private void render(ObjectAllocator allocator, RenderTickCounter tickCounter, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, Matrix4f positionMatrix, Matrix4f projectionMatrix, CallbackInfo info, @Local(argsOnly = true) LocalBooleanRef blockOutline) {
        if (TraceWare.MODULE_MANAGER != null && TraceWare.MODULE_MANAGER.getModule(BlockHighlightModule.class).isToggled()) {
            blockOutline.set(false);
        }
    }

    @ModifyArg(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/WorldRenderer;setupTerrain(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/Frustum;ZZ)V"), index = 3)
    private boolean render$setupTerrain(boolean spectator) {
        return TraceWare.MODULE_MANAGER.getModule(FreecamModule.class).isToggled() || spectator;
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V", ordinal = 0, shift = At.Shift.BEFORE))
    private void render$swap(ObjectAllocator allocator, RenderTickCounter tickCounter, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, Matrix4f positionMatrix, Matrix4f projectionMatrix, CallbackInfo info) {
        TraceWare.EVENT_HANDLER.post(new RenderShaderEvent());
    }

    @Inject(method = "hasBlindnessOrDarkness(Lnet/minecraft/client/render/Camera;)Z", at = @At("HEAD"), cancellable = true)
    private void hasBlindnessOrDarkness(Camera camera, CallbackInfoReturnable<Boolean> info) {
        if (TraceWare.MODULE_MANAGER.getModule(NoRenderModule.class).isToggled() && TraceWare.MODULE_MANAGER.getModule(NoRenderModule.class).blindness.getValue()) {
            info.setReturnValue(false);
        }
    }

    @Inject(method = "renderEntity", at = @At("HEAD"), cancellable = true)
    private void renderEntity$HEAD(Entity entity, double cameraX, double cameraY, double cameraZ, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, CallbackInfo info) {
        if (false) {
            RenderEntityEvent event = new RenderEntityEvent(entity, vertexConsumers);
            TraceWare.EVENT_HANDLER.post(event);

            entityRenderDispatcher.render(entity, entity.getX() - cameraX, entity.getY() - cameraY, entity.getZ() - cameraZ, tickDelta, matrices, event.getVertexConsumers(), this.entityRenderDispatcher.getLight(entity, tickDelta));
            info.cancel();
        }
    }

    @WrapOperation(method = "renderEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/EntityRenderDispatcher;render(Lnet/minecraft/entity/Entity;DDDFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"))
    private <E extends Entity> void renderEntity$render(EntityRenderDispatcher instance, E entity, double x, double y, double z, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, Operation<Void> original) {
        RenderEntityEvent event = new RenderEntityEvent(entity, vertexConsumers);
        TraceWare.EVENT_HANDLER.post(event);

        original.call(instance, entity, x, y, z, tickDelta, matrices, event.getVertexConsumers(), light);
    }

    @Inject(method = "renderWeather", at = @At("HEAD"), cancellable = true)
    private void renderWeather(FrameGraphBuilder frameGraphBuilder, Vec3d pos, float tickDelta, Fog fog, CallbackInfo info) {
        if (TraceWare.MODULE_MANAGER.getModule(NoRenderModule.class).isToggled() && TraceWare.MODULE_MANAGER.getModule(NoRenderModule.class).weather.getValue()) {
            info.cancel();
        }
    }

    @Inject(method = "onResized", at = @At("TAIL"))
    private void onResized(int width, int height, CallbackInfo info) {
        if (TraceWare.SHADER_MANAGER != null) {
            TraceWare.SHADER_MANAGER.resize(width, height);
        }
    }
}