package me.itsmahir.traceware.api.mixins.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.managers.RenderLayerManager;
import me.itsmahir.traceware.client.modules.impl.visuals.chams.ChamsModule;
import me.itsmahir.traceware.client.modules.impl.visuals.EntityModifierModule;
import me.itsmahir.traceware.client.modules.impl.visuals.NoRenderModule;
import me.itsmahir.traceware.api.utils.IMinecraft;
import me.itsmahir.traceware.api.utils.mixins.ILivingEntity;
import me.itsmahir.traceware.api.utils.mixins.ILivingEntityRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends EntityRenderer<T, S> implements ILivingEntityRenderer, IMinecraft {

    @Shadow protected M model;

    @Shadow public abstract int getMixColor(S state);

    @Shadow public abstract float getAnimationCounter(S state);

    @Shadow @Nullable public abstract RenderLayer getRenderLayer(S state, boolean showBody, boolean translucent, boolean showOutline);

    @Shadow public abstract boolean isVisible(S state);

    @Shadow public abstract void setupTransforms(S state, MatrixStack matrices, float animationProgress, float bodyYaw);

    @Shadow public abstract void scale(S state, MatrixStack matrices);

    @Shadow
    private static float clampBodyYaw(LivingEntity entity, float degrees, float tickDelta) {
        return 0;
    }

    @Shadow
    public static boolean shouldFlipUpsideDown(LivingEntity entity) {
        return false;
    }

    @Unique private Entity zen$renderingEntity;

    public LivingEntityRendererMixin(EntityRendererFactory.Context context) { super(context); }

    @Inject(method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"), cancellable = true)
    private void render(S livingEntityRenderState, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, CallbackInfo info) {
        if (TraceWare.MODULE_MANAGER.getModule(NoRenderModule.class).isToggled() && TraceWare.MODULE_MANAGER.getModule(NoRenderModule.class).corpses.getValue() && livingEntityRenderState.deathTime > 0) {
            info.cancel();
        }
    }

    @ModifyArgs(method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V", ordinal = 1))
    private void render$scale(Args args, S livingEntityRenderState, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i) {
        if (TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).isToggled() && TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).players.getValue()) {
            if (!((Object) this instanceof PlayerEntityRenderer)) return;

            args.set(0, -TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).playerScale.getValue().floatValue());
            args.set(1, -TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).playerScale.getValue().floatValue());
            args.set(2, TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).playerScale.getValue().floatValue());
        }
    }

    @ModifyArgs(method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/model/EntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V"))
    private void render$render(Args args, S livingEntityRenderState, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i) {
        if (TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).isToggled() && TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).players.getValue()) {
            if (!((Object) this instanceof PlayerEntityRenderer)) return;

            args.set(4, TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).playerColor.getColor().getRGB());
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/model/EntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V", shift = At.Shift.BEFORE))
    private void beforeModelRender(S state, MatrixStack matrices, VertexConsumerProvider provider, int light, CallbackInfo ci) {
        ChamsModule chams = TraceWare.MODULE_MANAGER.getModule(ChamsModule.class);
        if (chams != null && chams.isToggled() && chams.entityXqz.getValue() && zen$renderingEntity != null && chams.isValidEntity(zen$renderingEntity)) {
            float alpha = chams.entityXqzOpacity.getValue().floatValue();
            if (alpha < 1.0f) {
                RenderSystem.setShaderColor(1, 1, 1, alpha);
            }
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/model/EntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V", shift = At.Shift.AFTER))
    private void afterModelRender(S state, MatrixStack matrices, VertexConsumerProvider provider, int light, CallbackInfo ci) {
        ChamsModule chams = TraceWare.MODULE_MANAGER.getModule(ChamsModule.class);
        if (chams != null && chams.isToggled() && chams.entityXqz.getValue() && zen$renderingEntity != null && chams.isValidEntity(zen$renderingEntity)) {
            RenderSystem.setShaderColor(1, 1, 1, 1);
        }
    }

    @Inject(method = "getRenderLayer", at = @At("HEAD"), cancellable = true)
    private void hook$getRenderLayer(S state, boolean showBody, boolean translucent, boolean showOutline, CallbackInfoReturnable<RenderLayer> cir) {
        ChamsModule chams = TraceWare.MODULE_MANAGER.getModule(ChamsModule.class);
        if (chams == null || !chams.isToggled() || !chams.entityXqz.getValue()) {
            return;
        }

        if (chams.isValidEntity(zen$renderingEntity)) {
            float alpha = chams.entityXqzOpacity.getValue().floatValue();
            cir.setReturnValue(RenderLayerManager.getRenderLayer(getTexture(state), translucent, alpha));
        }
    }

    @Shadow public abstract Identifier getTexture(S state);

    /**
     * @author p4nda
     * @reason RotationManager, StaticPlayerEntity
     */
    @Overwrite
    public void updateRenderState(T livingEntity, S livingEntityRenderState, float f) {
        zen$renderingEntity = livingEntity;
        if (((ILivingEntity) livingEntity).zen$isStaticPlayerEntity()) f = 1;

        super.updateRenderState(livingEntity, livingEntityRenderState, f);

        float g = MathHelper.lerpAngleDegrees(f, livingEntity.prevHeadYaw, livingEntity.headYaw);

        if (livingEntity == mc.player && TraceWare.ROTATION_MANAGER.inRenderTime()) {
            livingEntityRenderState.bodyYaw = TraceWare.ROTATION_MANAGER.getRenderRotations()[0];
            livingEntityRenderState.yawDegrees = MathHelper.wrapDegrees(TraceWare.ROTATION_MANAGER.getRenderRotations()[0] - livingEntityRenderState.bodyYaw);
            livingEntityRenderState.pitch = TraceWare.ROTATION_MANAGER.getRenderRotations()[1];
        } else {
            livingEntityRenderState.bodyYaw = clampBodyYaw(livingEntity, g, f);
            livingEntityRenderState.yawDegrees = MathHelper.wrapDegrees(g - livingEntityRenderState.bodyYaw);
            livingEntityRenderState.pitch = livingEntity.getLerpedPitch(f);
        }

        livingEntityRenderState.customName = livingEntity.getCustomName();
        livingEntityRenderState.flipUpsideDown = shouldFlipUpsideDown(livingEntity);
        if (livingEntityRenderState.flipUpsideDown) {
            livingEntityRenderState.pitch *= -1.0F;
            livingEntityRenderState.yawDegrees *= -1.0F;
        }

        if (!livingEntity.hasVehicle() && livingEntity.isAlive()) {
            livingEntityRenderState.limbFrequency = livingEntity.limbAnimator.getPos(f);
            livingEntityRenderState.limbAmplitudeMultiplier = livingEntity.limbAnimator.getSpeed(f);
        } else {
            livingEntityRenderState.limbFrequency = 0.0F;
            livingEntityRenderState.limbAmplitudeMultiplier = 0.0F;
        }

        Entity var6 = livingEntity.getVehicle();
        if (var6 instanceof LivingEntity livingEntity2) {
            livingEntityRenderState.headItemAnimationProgress = livingEntity2.limbAnimator.getPos(f);
        } else {
            livingEntityRenderState.headItemAnimationProgress = livingEntityRenderState.limbFrequency;
        }

        livingEntityRenderState.baseScale = livingEntity.getScale();
        livingEntityRenderState.ageScale = livingEntity.getScaleFactor();
        livingEntityRenderState.pose = livingEntity.getPose();
        livingEntityRenderState.sleepingDirection = livingEntity.getSleepingDirection();
        if (livingEntityRenderState.sleepingDirection != null) {
            livingEntityRenderState.standingEyeHeight = livingEntity.getEyeHeight(EntityPose.STANDING);
        }

        livingEntityRenderState.shaking = livingEntity.isFrozen();
        livingEntityRenderState.baby = livingEntity.isBaby();
        livingEntityRenderState.touchingWater = livingEntity.isTouchingWater();
        livingEntityRenderState.usingRiptide = livingEntity.isUsingRiptide();
        livingEntityRenderState.hurt = livingEntity.hurtTime > 0 || livingEntity.deathTime > 0;
        livingEntityRenderState.deathTime = livingEntity.deathTime > 0 ? (float) livingEntity.deathTime + f : 0.0F;
        livingEntityRenderState.invisibleToPlayer = livingEntityRenderState.invisible && livingEntity.isInvisibleTo(mc.player);
        livingEntityRenderState.hasOutline = mc.hasOutline(livingEntity);
    }

    @Override
    public void zen$render(LivingEntityRenderState livingEntityRenderState, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i) {
        if (TraceWare.MODULE_MANAGER.getModule(NoRenderModule.class).isToggled() && TraceWare.MODULE_MANAGER.getModule(NoRenderModule.class).corpses.getValue() && livingEntityRenderState.deathTime > 0) return;

        matrixStack.push();

        if (livingEntityRenderState.isInPose(EntityPose.SLEEPING)) {
            Direction direction = livingEntityRenderState.sleepingDirection;
            if (direction != null) {
                float f = livingEntityRenderState.standingEyeHeight - 0.1F;
                matrixStack.translate((float)(-direction.getOffsetX()) * f, 0.0F, (float)(-direction.getOffsetZ()) * f);
            }
        }

        float g = livingEntityRenderState.baseScale;
        matrixStack.scale(g, g, g);
        this.setupTransforms((S) livingEntityRenderState, matrixStack, livingEntityRenderState.bodyYaw, g);
        matrixStack.scale(-1.0F, -1.0F, 1.0F);
        this.scale((S) livingEntityRenderState, matrixStack);
        matrixStack.translate(0.0F, -1.501F, 0.0F);
        this.model.setAngles((S) livingEntityRenderState);
        boolean bl = this.isVisible((S) livingEntityRenderState);
        boolean bl2 = !bl && !livingEntityRenderState.invisibleToPlayer;

        RenderLayer renderLayer = this.getRenderLayer((S) livingEntityRenderState, bl, bl2, livingEntityRenderState.hasOutline);
        if (renderLayer != null) {
            VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(renderLayer);
            int j = LivingEntityRenderer.getOverlay(livingEntityRenderState, this.getAnimationCounter((S) livingEntityRenderState));
            int k = bl2 ? 654311423 : -1;
            int l = ColorHelper.mix(k, this.getMixColor((S) livingEntityRenderState));
            this.model.render(matrixStack, vertexConsumer, i, j, l);
        }

        matrixStack.pop();
    }
}