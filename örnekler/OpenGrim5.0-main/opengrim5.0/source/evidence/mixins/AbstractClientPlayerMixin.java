 

















package grim.mixins;

import a.Sl;
import a.cR;
import a.su;
import grim.mixin.Mixin;
import grim.modules.client.Protect;
import java.util.UUID;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;

@Mixin(target = "net.minecraft.client.player.AbstractClientPlayer")
public abstract class AbstractClientPlayerMixin {
    
    
    public PlayerSkin getSkin() {
        AbstractClientPlayer abstractClientPlayer;
        Sl sl;
        PlayerInfo playerInfo = this.getPlayerInfo();
        PlayerSkin playerSkin = playerInfo == null ? DefaultPlayerSkin.get((UUID)this.getUUID()) : playerInfo.getSkin();
        CancellableEvent event = new CancellableEvent(true, (Object)playerSkin);
        Protect xx2 = (Protect)GrimBridge.H(Protect.class);
        if (xx2 != null && xx2.L() && (sl = xx2.G(su.K((Player)(abstractClientPlayer = this)))) != null) {
            event.setReturnValue((Object)cR.J((Sl)sl, (PlayerSkin)((PlayerSkin)event.getReturnValue()), (UUID)abstractClientPlayer.getUUID()));
        }
        return event.isCancelled() ? (PlayerSkin)event.getReturnValue() : playerSkin;
    }

}
