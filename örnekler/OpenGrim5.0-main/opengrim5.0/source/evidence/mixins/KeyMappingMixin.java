 

















package grim.mixins;

import a.Yb;
import a.lV;
import com.mojang.blaze3d.platform.InputConstants;
import grim.mixin.Mixin;
import java.util.List;

@Mixin(target = "net.minecraft.client.KeyMapping")
public abstract class KeyMappingMixin {
    
    
    public static void click(InputConstants.Key key) {
        CancellableEvent event = new CancellableEvent(true);
        Yb yb = new Yb(lV.P(MAP.getOrDefault(key, List.of())));
        yb.R();
        if (yb.w()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        KeyMapping.forAllKeyMappings(key, keyMapping -> ++keyMapping.clickCount);
    }

}
