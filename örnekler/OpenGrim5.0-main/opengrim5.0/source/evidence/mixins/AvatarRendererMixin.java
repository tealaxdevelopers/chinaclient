 

















package grim.mixins;

import a.D6;
import a.Dr;
import a.a_;
import a.su;
import a.zr;
import grim.mixin.Mixin;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@Mixin(target = "net.minecraft.client.renderer.entity.player.AvatarRenderer")
public abstract class AvatarRendererMixin<AvatarlikeEntity extends Avatar>
extends LivingEntityRenderer<AvatarlikeEntity, AvatarRenderState, PlayerModel> {
    
    
    public void extractRenderState(AvatarlikeEntity object, AvatarRenderState avatarRenderState, float f) {
        ItemStack itemStack;
        super.extractRenderState(object, avatarRenderState, f);
        HumanoidMobRenderer.extractHumanoidRenderState(object, (HumanoidRenderState)avatarRenderState, (float)f, (ItemModelResolver)this.itemModelResolver);
        avatarRenderState.leftArmPose = AvatarRenderer.getArmPose(object, HumanoidArm.LEFT);
        avatarRenderState.rightArmPose = AvatarRenderer.getArmPose(object, HumanoidArm.RIGHT);
        avatarRenderState.skin = ((ClientAvatarEntity)object).getSkin();
        avatarRenderState.arrowCount = object.getArrowCount();
        avatarRenderState.stingerCount = object.getStingerCount();
        avatarRenderState.isSpectator = object.isSpectator();
        avatarRenderState.showHat = object.isModelPartShown(PlayerModelPart.HAT);
        avatarRenderState.showJacket = object.isModelPartShown(PlayerModelPart.JACKET);
        avatarRenderState.showLeftPants = object.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG);
        avatarRenderState.showRightPants = object.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
        avatarRenderState.showLeftSleeve = object.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
        avatarRenderState.showRightSleeve = object.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);
        avatarRenderState.showCape = object.isModelPartShown(PlayerModelPart.CAPE);
        this.extractFlightData(object, avatarRenderState, f);
        this.extractCapeState(object, avatarRenderState, f);
        avatarRenderState.parrotOnLeftShoulder = ((ClientAvatarEntity)object).getParrotVariantOnShoulder(true);
        avatarRenderState.parrotOnRightShoulder = ((ClientAvatarEntity)object).getParrotVariantOnShoulder(false);
        avatarRenderState.id = object.getId();
        avatarRenderState.showExtraEars = ((ClientAvatarEntity)object).showExtraEars();
        avatarRenderState.heldOnHead.clear();
        if (avatarRenderState.isUsingItem && (itemStack = object.getItemInHand(avatarRenderState.useItemHand)).is(Items.SPYGLASS)) {
            this.itemModelResolver.updateForLiving(avatarRenderState.heldOnHead, itemStack, ItemDisplayContext.HEAD, object);
        }
        CancellableEvent event = new CancellableEvent(false);
        object = (Avatar)object;
        a_ a_2 = D6.M((zr)su.P(object));
        Dr.J((Object)avatarRenderState, (a_)a_2);
        if (event.isCancelled()) {
            return;
        }
    }

}
