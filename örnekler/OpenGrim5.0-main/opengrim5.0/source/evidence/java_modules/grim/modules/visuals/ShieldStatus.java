 










package grim.modules.visuals;

import grim.game.Entity;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.settings.BoolSetting;
import grim.settings.ColorSetting;
import grim.util.ColorUtil;

import java.awt.Color;

public final class ShieldStatus extends Module {
    
    private final BoolSetting onlySelf = new BoolSetting("Only Self", false);
    private final ColorSetting enabledColor = new ColorSetting("Enabled Color", new Color(0, 255, 71, 255));
    private final BoolSetting colorTransition = new BoolSetting("Color Transition", false);
    private final ColorSetting usingColor = new ColorSetting("Using Color", new Color(0, 255, 71, 255));
    private final ColorSetting disabledColor = new ColorSetting("Disabled Color", new Color(255, 0, 0, 255));

    public ShieldStatus() {
        super("Shield Status", "Displays shield status using visual colors", Category.VISUALS);
        registerSettings(onlySelf, enabledColor, colorTransition, usingColor, disabledColor);
    }

     
    public Color getShieldColor(PlayerEntity player) {
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (player == null || (onlySelf.get() && player != self)) {
            return null;
        }
        boolean hasShield = hasShield(player);
        if (hasShield && player.isUsingItem()) {
            return usingColor.get();
        }
        return hasShield ? enabledColor.get() : disabledColor.get();
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        for (Entity entity : context.world().getEntities()) {
            if (!(entity instanceof PlayerEntity player)) {
                continue;
            }
            Color color = getShieldColor(player);
            if (color == null) {
                continue;
            }
            Box box = player.getBox(tickDelta);
            Box status = new Box(box.minX, box.maxY + 0.05, box.minZ, box.maxX, box.maxY + 0.12, box.maxZ);
            context.drawBox(status, color, ColorUtil.withAlpha(color, 80), true, true);
        }
    }

    private boolean hasShield(PlayerEntity player) {
        return isShield(player.getOffHandStack()) || isShield(player.getMainHandStack());
    }

    private boolean isShield(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.isShield();
    }
}
