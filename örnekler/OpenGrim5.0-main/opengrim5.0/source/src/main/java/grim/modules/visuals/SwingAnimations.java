 











package grim.modules.visuals;

import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.ActionSetting;
import grim.util.MathUtil;
import grim.util.Timer;

public final class SwingAnimations extends Module {
    
    private final ActionSetting editAnimation = new ActionSetting("Edit Animation"); 

    private final Timer swingTimer = new Timer();
    private float swingProgress;
    private float lastSwingProgress;

    public SwingAnimations() {
        super("Swing Animations", "Changes the appearance of swing animations", Category.VISUALS);
        registerSettings(editAnimation);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        swingProgress = 0.0f;
        lastSwingProgress = 0.0f;
        swingTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        swingProgress = 0.0f;
        lastSwingProgress = 0.0f;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        swingProgress = 0.0f;
        lastSwingProgress = 0.0f;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        lastSwingProgress = swingProgress;
        
        
        
        boolean active = player.isUsingItem() || player.getSpeed() > 0.01 || !player.isOnGround();
        if (active) {
            long elapsed = swingTimer.elapsed();
            swingProgress = (elapsed % 400L) / 400.0f;
        } else {
            swingProgress = MathUtil.lerp(swingProgress, 0.0f, 0.2f);
            if (swingProgress < 0.001f) {
                swingProgress = 0.0f;
                swingTimer.reset();
            }
        }
    }

    public float getSwingProgress(float tickDelta) {
        return MathUtil.lerp(lastSwingProgress, swingProgress, MathUtil.clamp(tickDelta, 0.0f, 1.0f));
    }

    public float getSwingRotation(float tickDelta) {
        float progress = getSwingProgress(tickDelta);
        return (float) Math.sin(progress * Math.PI) * 45.0f;
    }
}
