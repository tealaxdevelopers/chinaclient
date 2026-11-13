 










package grim.modules.visuals;

import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.render.ScreenPos;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.ColorUtil;
import grim.util.VisualFilter;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public final class Nametags extends Module {
    
    private final ColorSetting pingColor = new ColorSetting("Ping Color", new Color(255, 255, 255, 255));
    private final ColorSetting nameColor = new ColorSetting("Name Color", new Color(191, 75, 74, 255));
    private final ColorSetting backgroundColor = new ColorSetting("Background Color", new Color(0, 0, 0, 140));
    private final BoolSetting connected = new BoolSetting("Connected", false);
    private final ModeSetting nameDisplayMode = new ModeSetting("Name Display Mode", "Nickname Only", "Display Name", "Nickname Only");
    private final ColorSetting color = new ColorSetting("Color", new Color(255, 255, 255, 255));
    private final SliderSetting scale = new SliderSetting("Scale", 1.0, 0.2, 2.0, 0.01);
    private final GroupSetting filters = new GroupSetting("Filters");
    private final BoolSetting showForSelf = new BoolSetting(this.filters, "Show For Self", false);
    private final ModeSetting filterMode = new ModeSetting(this.filters, "Filter Mode", "Simple", "Simple", "Complex");
    private final BoolSetting onlyForTarget = new BoolSetting(this.filters, "Only For Target", false);
    private final BoolSetting filterRange = new BoolSetting(this.filters, "Filter Range", false);
    private final SliderSetting range = new SliderSetting(this.filters, "Range", 128.0, 1.0, 512.0, 1.0);
    private final MultiSelectSetting showForEntities = new MultiSelectSetting(this.filters, "Show For Entities", "minecraft:player");
    private final MultiKeybindSetting conditions = new MultiKeybindSetting(this.filters, "Conditions", "Not Bot", "Not Friend", "Not Invisible", "Not Naked");
    private final MultiKeybindSetting showFor = new MultiKeybindSetting(this.filters, "Show For", "Players");
    private final BoolSetting onlyForSelf = new BoolSetting(this.filters, "Only For Self", false);
    private final ColorSetting absorptionColor = new ColorSetting("Absorption Color", new Color(255, 196, 76, 255));
    private final ColorSetting distanceColor = new ColorSetting("Distance Color", new Color(150, 157, 153, 255));
    private final ColorSetting healthColor = new ColorSetting("Health Color", new Color(255, 255, 255, 255));
    private final MultiKeybindSetting infoToRender = new MultiKeybindSetting("Info To Render", "Name", "Health", "Absorption", "Distance");
    private final ColorSetting friendNameColor = new ColorSetting("Friend Name Color", new Color(75, 191, 74, 255));
    private final BoolSetting groupItems = new BoolSetting("Group Items", true);

    public Nametags() {
        super("Nametags", "Custom nametags with health and distance", Category.VISUALS);
        registerSettings(pingColor, nameColor, backgroundColor, connected, nameDisplayMode, color, scale, filters,
                showForSelf, filterMode, onlyForTarget, filterRange, range, showForEntities, conditions, showFor,
                onlyForSelf, absorptionColor, distanceColor, healthColor, infoToRender, friendNameColor, groupItems);
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled() || MinecraftClientHolder.options().isDebugHud()) {
            return;
        }
        for (Entity entity : context.world().getEntities()) {
            if (!(entity instanceof PlayerEntity player)) {
                continue;
            }
            if (!VisualFilter.test(player, showForSelf.get(), onlyForTarget.get(), filterRange.get(),
                    range.get(), onlyForSelf.get())) {
                continue;
            }
            ScreenPos screen = context.worldToScreen(player.getPos().add(0.0, player.getBox(tickDelta).sizeY() + 0.6, 0.0));
            if (!screen.visible()) {
                continue;
            }
            renderTag(context, player, screen);
        }
    }

    private void renderTag(RenderContext context, PlayerEntity player, ScreenPos screen) {
        boolean friend = FriendManager.isFriend(player);
        List<Line> lines = new ArrayList<>();
        if (infoToRender.isEnabled("Name")) {
            String name = nameDisplayMode.is("Display Name") ? player.getName() : player.getName();
            lines.add(new Line(name, friend ? friendNameColor.get() : nameColor.get()));
        }
        if (infoToRender.isEnabled("Health")) {
            lines.add(new Line(String.format("%.1f", player.getHealth()), healthColor.get()));
        }
        if (infoToRender.isEnabled("Absorption") && player.getAbsorption() > 0) {
            lines.add(new Line(String.format("%.1f", player.getAbsorption()), absorptionColor.get()));
        }
        if (infoToRender.isEnabled("Distance")) {
            PlayerEntity self = MinecraftClientHolder.player();
            if (self != null) {
                lines.add(new Line(String.format("%.1fm", player.distanceTo(self)), distanceColor.get()));
            }
        }
        if (lines.isEmpty()) {
            return;
        }
        float s = scale.getFloat();
        float lineHeight = 10.0f * s;
        float width = 0.0f;
        for (Line line : lines) {
            width = Math.max(width, context.textWidth(line.text, s));
        }
        float height = lineHeight * lines.size();
        float x = screen.x() - width / 2.0f;
        float y = screen.y() - height;
        if (backgroundColor.get().getAlpha() > 0) {
            context.draw2DRect(x - 2.0f, y - 2.0f, width + 4.0f, height + 4.0f, backgroundColor.get());
        }
        for (int i = 0; i < lines.size(); i++) {
            Line line = lines.get(i);
            context.draw2DText(line.text, x, y + i * lineHeight, line.color, s, true);
        }
        if (connected.get()) {
            context.draw2DLine(screen.x(), y + height, screen.x(), screen.y() + 10.0f,
                    ColorUtil.withAlpha(backgroundColor.get(), 200), 1.0f);
        }
    }

    private record Line(String text, Color color) {
    }

     
    private static final class MinecraftClientHolder {
        private static grim.game.GameOptions options() {
            return grim.game.MinecraftClient.getInstance().getOptions();
        }

        private static PlayerEntity player() {
            return grim.game.MinecraftClient.getInstance().getPlayer();
        }
    }
}
