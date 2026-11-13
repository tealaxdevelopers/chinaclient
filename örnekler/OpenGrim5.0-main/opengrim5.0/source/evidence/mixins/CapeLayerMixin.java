 

















package grim.mixins;

import a.Dr;
import com.mojang.blaze3d.vertex.PoseStack;
import grim.mixin.Mixin;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRenderEvents;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(target = "net.minecraft.client.renderer.entity.layers.CapeLayer")
public abstract class CapeLayerMixin {
    
    
    
    public void onInjectCapeRenderCheck(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, AvatarRenderState avatarRenderState, float f, float f2, CallbackInfo callbackInfo, AvatarRenderState avatarRenderState2) {
        if (!((LivingEntityFeatureRenderEvents.AllowCapeRender)LivingEntityFeatureRenderEvents.ALLOW_CAPE_RENDER.invoker()).allowCapeRender(avatarRenderState2)) {
            callbackInfo.cancel();
        }
    }

    
    
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, AvatarRenderState avatarRenderState, float f, float f2) {
        CancellableEvent event = new CancellableEvent(true);
        Dr.l((PlayerModel)((PlayerModel)this.getParentModel()));
        if (Dr.H((AvatarRenderState)avatarRenderState)) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        CallbackInfo callbackInfo = new CallbackInfo("submit", true);
        this.onInjectCapeRenderCheck(poseStack, submitNodeCollector, n, avatarRenderState, f, f2, callbackInfo, avatarRenderState);
        if (callbackInfo.isCancelled()) {
            return;
        }
        if (avatarRenderState.isInvisible || !avatarRenderState.showCape) {
            return;
        }
        PlayerSkin playerSkin = avatarRenderState.skin;
        if (playerSkin.cape() == null) {
            return;
        }
        if (this.hasLayer(avatarRenderState.chestEquipment, EquipmentClientInfo.LayerType.WINGS)) {
            return;
        }
        poseStack.pushPose();
        if (this.hasLayer(avatarRenderState.chestEquipment, EquipmentClientInfo.LayerType.HUMANOID)) {
            poseStack.translate(0.0f, -0.053125f, 0.06875f);
        }
        ModelFeatureRenderer.CrumblingOverlay crumblingOverlay = null;
        int n2 = avatarRenderState.outlineColor;
        int n3 = OverlayTexture.NO_OVERLAY;
        int n4 = n;
        RenderType renderType = RenderTypes.entitySolid((Identifier)playerSkin.cape().texturePath());
        PoseStack poseStack2 = poseStack;
        AvatarRenderState avatarRenderState2 = avatarRenderState;
        HumanoidModel<AvatarRenderState> humanoidModel = this.model;
        SubmitNodeCollector submitNodeCollector2 = submitNodeCollector;
        HookBridge.T(submitNodeCollector2, humanoidModel, avatarRenderState2, poseStack2, renderType, n4, n3, n2, crumblingOverlay, Dr.F());
        poseStack.popPose();
    }

}
