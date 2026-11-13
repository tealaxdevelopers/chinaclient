 
















package net.minecraft.client.renderer.entity.layers;

import a.Dr;
import a.Li;
import b.b;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRenderEvents;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerCapeModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class CapeLayer
extends RenderLayer<AvatarRenderState, PlayerModel> {
    private final HumanoidModel<AvatarRenderState> model;
    private final EquipmentAssetManager equipmentAssets;

    public CapeLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderLayerParent, EntityModelSet entityModelSet, EquipmentAssetManager equipmentAssetManager) {
        super(renderLayerParent);
        this.model = new PlayerCapeModel(entityModelSet.bakeLayer(ModelLayers.PLAYER_CAPE));
        this.equipmentAssets = equipmentAssetManager;
    }

    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, AvatarRenderState avatarRenderState, float f, float f2) {
        b b2 = new b(true);
        Dr.l((PlayerModel)((PlayerModel)this.getParentModel()));
        if (Dr.H((AvatarRenderState)avatarRenderState)) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        CallbackInfo callbackInfo = new CallbackInfo("submit", true);
        this.handler$zop000$fabric-rendering-v1$injectCapeRenderCheck(poseStack, submitNodeCollector, n, avatarRenderState, f, f2, callbackInfo, avatarRenderState);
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
        Li.T(submitNodeCollector2, humanoidModel, avatarRenderState2, poseStack2, renderType, n4, n3, n2, crumblingOverlay, Dr.F());
        poseStack.popPose();
    }

    
    public void handler$zop000$fabric-rendering-v1$injectCapeRenderCheck(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, AvatarRenderState avatarRenderState, float f, float f2, CallbackInfo callbackInfo, AvatarRenderState avatarRenderState2) {
        if (!((LivingEntityFeatureRenderEvents.AllowCapeRender)LivingEntityFeatureRenderEvents.ALLOW_CAPE_RENDER.invoker()).allowCapeRender(avatarRenderState2)) {
            callbackInfo.cancel();
        }
    }

    private boolean hasLayer(ItemStack itemStack, EquipmentClientInfo.LayerType layerType) {
        Equippable equippable = (Equippable)itemStack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.assetId().isEmpty()) {
            return false;
        }
        EquipmentClientInfo equipmentClientInfo = this.equipmentAssets.get((ResourceKey)equippable.assetId().get());
        return !equipmentClientInfo.getLayers(layerType).isEmpty();
    }
}
