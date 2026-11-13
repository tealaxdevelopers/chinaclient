 








package grim.modules.visuals;

import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.SliderSetting;

import java.awt.Color;

public final class FriendIndicator extends Module {
    
    private final SliderSetting height = new SliderSetting("Height", 1.2, 0.4, 1.6, 0.1);

    public FriendIndicator() {
        super("Friend Indicator", "Visually highlights players marked as friends", Category.VISUALS);
        registerSettings(height);
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        for (Entity entity : context.world().getEntities()) {
            if (!(entity instanceof PlayerEntity player) || !FriendManager.isFriend(player)) {
                continue;
            }
            Vec3d pos = entity.getPos().add(0.0, entity.getBox(tickDelta).sizeY() + height.get(), 0.0);
            Box marker = new Box(pos.x - 0.05, pos.y - 0.075, pos.z - 0.05,
                    pos.x + 0.05, pos.y + 0.075, pos.z + 0.05);
            context.drawBox(marker, Color.WHITE, Color.WHITE, true, false);
        }
    }
}
