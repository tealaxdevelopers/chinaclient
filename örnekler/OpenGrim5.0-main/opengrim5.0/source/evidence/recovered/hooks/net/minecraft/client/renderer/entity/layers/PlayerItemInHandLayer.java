 
















package net.minecraft.client.renderer.entity.layers;

import a.RW;
import a.V3;
import b.b;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class PlayerItemInHandLayer<S extends AvatarRenderState, M extends EntityModel<S> & HeadedModel>
extends ItemInHandLayer<S, M> {
    private static final float X_ROT_MIN = -0.5235988f;
    private static final float X_ROT_MAX = 1.5707964f;

    public PlayerItemInHandLayer(RenderLayerParent<S, M> renderLayerParent) {
        super(renderLayerParent);
    }

    protected void submitArmWithItem(S object, ItemStackRenderState itemStackRenderState, ItemStack itemStack, HumanoidArm humanoidArm, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n) {
        InteractionHand interactionHand;
        if (itemStackRenderState.isEmpty()) {
            return;
        }
        InteractionHand interactionHand2 = interactionHand = humanoidArm == ((AvatarRenderState)object).mainArm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (((AvatarRenderState)object).isUsingItem && ((AvatarRenderState)object).useItemHand == interactionHand && ((AvatarRenderState)object).attackTime < 1.0E-5f && !((AvatarRenderState)object).heldOnHead.isEmpty()) {
            this.renderItemHeldToEye(object, humanoidArm, poseStack, submitNodeCollector, n);
        } else {
            Entity entity;
            S s = object;
            ItemStackRenderState itemStackRenderState2 = itemStackRenderState;
            ItemStack itemStack2 = itemStack;
            HumanoidArm humanoidArm2 = humanoidArm;
            PoseStack poseStack2 = poseStack;
            SubmitNodeCollector submitNodeCollector2 = submitNodeCollector;
            b b2 = new b(false);
            object = (AvatarRenderState)object;
            ClientLevel clientLevel = V3.p.level;
            if (clientLevel != null && (entity = clientLevel.getEntity(((AvatarRenderState)object).id)) instanceof Player) {
                Player player = (Player)((Object)entity);
                RW.v((Player)player);
            }
            super.submitArmWithItem(s, itemStackRenderState2, itemStack2, humanoidArm2, poseStack2, submitNodeCollector2, n);
        }
    }

    private void renderItemHeldToEye(S s, HumanoidArm humanoidArm, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n) {
        poseStack.pushPose();
        this.getParentModel().root().translateAndRotate(poseStack);
        ModelPart modelPart = ((HeadedModel)this.getParentModel()).getHead();
        float f = modelPart.xRot;
        modelPart.xRot = Mth.clamp((float)modelPart.xRot, (float)-0.5235988f, (float)1.5707964f);
        modelPart.translateAndRotate(poseStack);
        modelPart.xRot = f;
        CustomHeadLayer.translateToHead((PoseStack)poseStack, (CustomHeadLayer.Transforms)CustomHeadLayer.Transforms.DEFAULT);
        boolean bl = humanoidArm == HumanoidArm.LEFT;
        poseStack.translate((bl ? -2.5f : 2.5f) / 16.0f, -0.0625f, 0.0f);
        ((AvatarRenderState)s).heldOnHead.submit(poseStack, submitNodeCollector, n, OverlayTexture.NO_OVERLAY, ((AvatarRenderState)s).outlineColor);
        poseStack.popPose();
    }
}
