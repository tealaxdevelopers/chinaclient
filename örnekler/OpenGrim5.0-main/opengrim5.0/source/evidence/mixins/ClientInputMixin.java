 

















package grim.mixins;

import a.BJ;
import a.JO;
import grim.mixin.Mixin;

@Mixin(target = "net.minecraft.client.player.ClientInput")
public abstract class ClientInputMixin {
    
    
    public boolean hasForwardImpulse() {
        boolean bl = this.moveVector.y > 1.0E-5f;
        JO jO = new JO(BJ.r, false);
        jO.R();
        return jO.O() ? Math.abs(this.moveVector.x) > 1.0E-5f || Math.abs(this.moveVector.y) > 1.0E-5f : bl;
    }

}
