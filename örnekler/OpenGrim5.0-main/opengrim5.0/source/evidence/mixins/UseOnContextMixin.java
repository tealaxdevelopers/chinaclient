 

















package grim.mixins;

import a.P2;
import grim.mixin.Mixin;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

@Mixin(target = "net.minecraft.world.item.context.UseOnContext")
public abstract class UseOnContextMixin {
    
    
    public float getRotation() {
        float f;
        if (this.player == null) {
            f = 0.0f;
        } else {
            Player player = this.player;
            f = P2.Z((Entity)((Object)player));
        }
        return f;
    }

}
