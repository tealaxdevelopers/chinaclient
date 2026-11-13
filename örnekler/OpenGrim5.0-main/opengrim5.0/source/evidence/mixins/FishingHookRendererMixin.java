 

















package grim.mixins;

import grim.mixin.Mixin;
import grim.modules.visuals.AntiBlind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.projectile.FishingHook;

@Mixin(target = "net.minecraft.client.renderer.entity.FishingHookRenderer")
public abstract class FishingHookRendererMixin {
    
    
    public boolean shouldRender(FishingHook fishingHook, Frustum frustum, double d, double d2, double d3) {
        AntiBlind u_2;
        CancellableEvent event = new CancellableEvent(true);
        if (Minecraft.getInstance().player != null && fishingHook.getHookedIn() == Minecraft.getInstance().player && (u_2 = (AntiBlind)GrimBridge.H(AntiBlind.class)) != null && u_2.L() && u_2.P().P()) {
            event.setReturnValue((Object)false);
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        return super.shouldRender(fishingHook, frustum, d, d2, d3) && fishingHook.getPlayerOwner() != null;
    }

}
