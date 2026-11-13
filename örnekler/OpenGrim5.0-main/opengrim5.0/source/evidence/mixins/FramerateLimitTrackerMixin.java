 

















package grim.mixins;

import a.Q8;
import grim.mixin.Mixin;

@Mixin(target = "com.mojang.blaze3d.platform.FramerateLimitTracker")
public abstract class FramerateLimitTrackerMixin {
    
    
    public int getFramerateLimit() {
        int n;
        int n2;
        switch (this.getThrottleReason().ordinal()) {
            default: {
                throw new MatchException(null, null);
            }
            case 0: {
                int n3 = this.framerateLimit;
                break;
            }
            case 1: {
                int n3 = 10;
                break;
            }
            case 2: {
                int n3 = 10;
                break;
            }
            case 3: {
                int n3 = Math.min(this.framerateLimit, 30);
                break;
            }
            case 4: {
                int n3 = n2 = 60;
            }
        }
        return this.getThrottleReason() != FramerateThrottleReason.OUT_OF_LEVEL_MENU || this.minecraft.gui.overlay() != null || !(this.minecraft.gui.screen() instanceof Q8) ? n2 : ((n = this.minecraft.getWindow().getRefreshRate()) <= 0 ? n2 : Math.min(this.framerateLimit, Math.min(n, 259)));
    }

}
