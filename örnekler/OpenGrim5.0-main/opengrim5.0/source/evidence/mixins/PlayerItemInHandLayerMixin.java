 

















package grim.mixins;

import a.RW;
import com.mojang.blaze3d.vertex.PoseStack;
import grim.mixin.Mixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Mixin(target = "net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer")
public abstract class PlayerItemInHandLayerMixin<S extends AvatarRenderState, M extends EntityModel<S> & HeadedModel>
extends ItemInHandLayer<S, M> {
    
    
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
            CancellableEvent event = new CancellableEvent(false);
            object = (AvatarRenderState)object;
            ClientLevel clientLevel = Minecraft.getInstance().level;
            if (clientLevel != null && (entity = clientLevel.getEntity(((AvatarRenderState)object).id)) instanceof Player) {
                Player player = (Player)((Object)entity);
                RW.v((Player)player);
            }
            super.submitArmWithItem(s, itemStackRenderState2, itemStack2, humanoidArm2, poseStack2, submitNodeCollector2, n);
        }
    }

}
