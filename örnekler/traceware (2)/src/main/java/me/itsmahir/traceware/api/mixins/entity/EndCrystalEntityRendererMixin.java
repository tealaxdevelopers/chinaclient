package me.itsmahir.traceware.api.mixins.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.managers.RenderLayerManager;
import me.itsmahir.traceware.client.modules.impl.visuals.chams.ChamsModule;
import me.itsmahir.traceware.client.modules.impl.visuals.EntityModifierModule;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(EndCrystalEntityRenderer.class)
public class EndCrystalEntityRendererMixin {

    @Mutable @Shadow @Final private static RenderLayer END_CRYSTAL;

    @Shadow @Final private static Identifier TEXTURE;

    @Unique private EndCrystalEntity zen$current;

    @Inject(method = "render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"))
    private void render$HEAD(EndCrystalEntityRenderState endCrystalEntityRenderState, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, CallbackInfo info) {
        ChamsModule chams = TraceWare.MODULE_MANAGER.getModule(ChamsModule.class);
        if (chams != null && chams.isToggled() && zen$current != null && chams.crystalXqz.getValue() && chams.isValidEntity(zen$current)) {
            float alpha = chams.crystalXqzOpacity.getValue().floatValue();
            if (alpha < 1.0f) {
                RenderSystem.setShaderColor(1, 1, 1, alpha);
            }
        }
        if (TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).isToggled() && TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).crystals.getValue()) {
            END_CRYSTAL = RenderLayer.getEntityTranslucent(TEXTURE);
            return;
        }

        END_CRYSTAL = RenderLayer.getEntityCutoutNoCull(TEXTURE);
    }

    @Inject(method = "render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("RETURN"))
    private void render$RETURN(EndCrystalEntityRenderState state, MatrixStack matrices, VertexConsumerProvider provider, int light, CallbackInfo ci) {
        ChamsModule chams = TraceWare.MODULE_MANAGER.getModule(ChamsModule.class);
        if (chams != null && chams.isToggled() && zen$current != null && chams.crystalXqz.getValue() && chams.isValidEntity(zen$current)) {
            RenderSystem.setShaderColor(1, 1, 1, 1);
        }
    }

    @Inject(method = "updateRenderState(Lnet/minecraft/entity/decoration/EndCrystalEntity;Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;F)V", at = @At("TAIL"))
    private void zen$captureEntity(EndCrystalEntity entity, EndCrystalEntityRenderState state, float tickDelta, CallbackInfo ci) {
        zen$current = entity;
    }

    @Redirect(method = "render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/VertexConsumerProvider;getBuffer(Lnet/minecraft/client/render/RenderLayer;)Lnet/minecraft/client/render/VertexConsumer;"))
    private VertexConsumer zen$useCustomLayer(VertexConsumerProvider provider, RenderLayer vanillaLayer) {
        var chams = TraceWare.MODULE_MANAGER.getModule(ChamsModule.class);
        if (chams != null && chams.isToggled() && zen$current != null && chams.crystalXqz.getValue() && chams.isValidEntity(zen$current)) {
            float alpha = chams.crystalXqzOpacity.getValue().floatValue();
            return provider.getBuffer(RenderLayerManager.getRenderLayer(TEXTURE, false, alpha));
        }
        return provider.getBuffer(vanillaLayer);
    }

    @ModifyArgs(method = "render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V", ordinal = 0))
    private void render$scale(Args args) {
        if (TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).isToggled() && TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).crystals.getValue()) {
            args.set(0, 2.0F * TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).crystalScale.getValue().floatValue());
            args.set(1, 2.0F * TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).crystalScale.getValue().floatValue());
            args.set(2, 2.0F * TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).crystalScale.getValue().floatValue());
        }
    }

    @Inject(method = "getYOffset", at = @At(value = "HEAD"), cancellable = true)
    private static void getYOffset(float f, CallbackInfoReturnable<Float> info) {
        if (TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).isToggled() && TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).crystals.getValue()) {
            float bounce = MathHelper.sin(f * 0.2F) / 2.0F + 0.5F;
            bounce = (bounce * bounce + bounce) * 0.4F * TraceWare.MODULE_MANAGER.getModule(EntityModifierModule.class).crystalBounce.getValue().floatValue();

            info.setReturnValue(bounce - 1.4F);
        }
    }
}