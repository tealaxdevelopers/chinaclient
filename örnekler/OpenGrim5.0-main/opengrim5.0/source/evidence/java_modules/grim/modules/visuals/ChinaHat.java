 










package grim.modules.visuals;

import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.*;

import java.awt.Color;

public final class ChinaHat extends Module {
    
    private final MultiKeybindSetting showFor = new MultiKeybindSetting("Show For", "Self");
    private final GroupSetting bloom = new GroupSetting("Bloom");
    private final ModeSetting bloomMode = new ModeSetting(this.bloom, "Bloom Mode", "Texture", "Texture", "Shader");
    private final SliderSetting bloomSize = new SliderSetting(this.bloom, "Bloom Size", 0.5, 0.05, 1.0, 0.01);
    private final SliderSetting bloomIntensity = new SliderSetting(this.bloom, "Bloom Intensity", 1.2, 0.1, 6.0, 0.1);
    private final SliderSetting bloomDownsample = new SliderSetting(this.bloom, "Bloom Downsample", 1.0, 1.0, 4.0, 1.0);
    private final SliderSetting bloomBloomSize = new SliderSetting(this.bloom, "Bloom Size", 3.0, 1.0, 4.0, 0.01);
    private final SliderSetting bloomAmount = new SliderSetting(this.bloom, "Bloom Amount", 5.0, 1.0, 5.0, 1.0);
    private final ColorSetting bloomColor = new ColorSetting(this.bloom, "Bloom Color", new Color(151, 71, 255, 255));
    private final ColorSetting color = new ColorSetting("Color", new Color(151, 71, 255, 255));

    public ChinaHat() {
        super("China Hat", "Renders a hat above your player", Category.VISUALS);
        registerSettings(showFor, bloom, bloomMode, bloomSize, bloomIntensity, bloomDownsample, bloomBloomSize,
                bloomAmount, bloomColor, color);
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        for (Entity entity : context.world().getEntities()) {
            if (!(entity instanceof PlayerEntity player) || !shouldRender(player)) {
                continue;
            }
            Vec3d base = player.getPos().add(0.0, player.getBox(tickDelta).sizeY() + 0.12, 0.0);
            context.drawCylinder(base, 0.45f, 0.10f, color.get());
            context.drawCircle(base.add(0.0, 0.11, 0.0), 0.45f, color.get(), 1.5f);
        }
    }

    private boolean shouldRender(PlayerEntity player) {
        if (player == MinecraftClient.getInstance().getPlayer()) {
            return showFor.isEnabled("Self");
        }
        if (FriendManager.isFriend(player)) {
            return showFor.isEnabled("Friends");
        }
        return showFor.isEnabled("Others");
    }
}
