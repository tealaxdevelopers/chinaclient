 
















package com.mojang.blaze3d.platform;

import a.Q8;
import net.minecraft.client.InactivityFpsLimit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.util.Util;

public class FramerateLimitTracker {
    private static final int OUT_OF_LEVEL_MENU_LIMIT = 60;
    private static final int ICONIFIED_WINDOW_LIMIT = 10;
    private static final int AFK_LIMIT = 30;
    private static final int LONG_AFK_LIMIT = 10;
    private static final long AFK_THRESHOLD_MS = 60000L;
    private static final long LONG_AFK_THRESHOLD_MS = 600000L;
    private final Options options;
    private final Minecraft minecraft;
    private int framerateLimit;
    private long latestInputTime;

    public FramerateLimitTracker(Options options, Minecraft minecraft) {
        this.options = options;
        this.minecraft = minecraft;
        this.framerateLimit = (Integer)options.framerateLimit().get();
    }

    public void setFramerateLimit(int n) {
        this.framerateLimit = n;
    }

    public boolean isHeavilyThrottled() {
        FramerateThrottleReason framerateThrottleReason = this.getThrottleReason();
        return framerateThrottleReason == FramerateThrottleReason.WINDOW_ICONIFIED || framerateThrottleReason == FramerateThrottleReason.LONG_AFK;
    }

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

    public void onInputReceived() {
        this.latestInputTime = Util.getMillis();
    }

    public FramerateThrottleReason getThrottleReason() {
        InactivityFpsLimit inactivityFpsLimit = (InactivityFpsLimit)this.options.inactivityFpsLimit().get();
        if (this.minecraft.getWindow().isIconified()) {
            return FramerateThrottleReason.WINDOW_ICONIFIED;
        }
        if (inactivityFpsLimit == InactivityFpsLimit.AFK) {
            long l = Util.getMillis() - this.latestInputTime;
            if (l > 600000L) {
                return FramerateThrottleReason.LONG_AFK;
            }
            if (l > 60000L) {
                return FramerateThrottleReason.SHORT_AFK;
            }
        }
        if (this.minecraft.level == null && (this.minecraft.gui.screen() != null || this.minecraft.gui.overlay() != null)) {
            return FramerateThrottleReason.OUT_OF_LEVEL_MENU;
        }
        return FramerateThrottleReason.NONE;
    }
}
