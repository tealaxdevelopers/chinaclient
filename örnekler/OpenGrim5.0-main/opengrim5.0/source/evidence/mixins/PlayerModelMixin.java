 

















package grim.mixins;

import a.C0F;
import a.CN4;
import a.Dr;
import a.a_;
import grim.mixin.Mixin;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

@Mixin(target = "net.minecraft.client.model.player.PlayerModel")
public abstract class PlayerModelMixin {
    
    
    public void setupAnim(AvatarRenderState avatarRenderState) {
        boolean bl;
        this.body.visible = bl = !avatarRenderState.isSpectator;
        this.rightArm.visible = bl;
        this.leftArm.visible = bl;
        this.rightLeg.visible = bl;
        this.leftLeg.visible = bl;
        this.hat.visible = avatarRenderState.showHat;
        this.jacket.visible = avatarRenderState.showJacket;
        this.leftPants.visible = avatarRenderState.showLeftPants;
        this.rightPants.visible = avatarRenderState.showRightPants;
        this.leftSleeve.visible = avatarRenderState.showLeftSleeve;
        this.rightSleeve.visible = avatarRenderState.showRightSleeve;
        super.setupAnim((HumanoidRenderState)avatarRenderState);
        CancellableEvent event = new CancellableEvent(false);
        a_ a_2 = Dr.Z((Object)avatarRenderState);
        if (a_2 != null) {
            a_2.T((CN4)C0F.n((PlayerModel)this));
        }
        if (event.isCancelled()) {
            return;
        }
    }

}
