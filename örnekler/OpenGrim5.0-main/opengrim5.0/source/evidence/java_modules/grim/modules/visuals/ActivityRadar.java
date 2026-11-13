 









package grim.modules.visuals;

import grim.event.BlockUpdateEvent;
import grim.game.BlockPos;
import grim.game.ClientPlayerEntity;
import grim.game.MinecraftClient;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.settings.BoolSetting;
import grim.settings.ColorSetting;
import grim.settings.SliderSetting;

import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ActivityRadar extends Module {
    
    private final ColorSetting areaColor = new ColorSetting("Area Color", new Color(255, 40, 40, 255));
    private final BoolSetting clearOnToggle = new BoolSetting("Clear On Toggle", true);
    private final ColorSetting sourceColor = new ColorSetting("Source Color", new Color(0, 255, 255, 255));
    private final BoolSetting logToChat = new BoolSetting("Log To Chat", false);
    private final BoolSetting highlightSource = new BoolSetting("Highlight Source", true);
    private final SliderSetting height = new SliderSetting("Height", 63.0, -64.0, 320.0, 1.0);
    private final BoolSetting showChanges = new BoolSetting("Show Changes", false);

    private final Map<Long, Area> areas = new LinkedHashMap<>();

    public ActivityRadar() {
        super("Activity Radar", "Shows areas with recent block activity", Category.VISUALS);
        registerSettings(areaColor, clearOnToggle, sourceColor, logToChat, highlightSource, height, showChanges);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (clearOnToggle.get()) {
            areas.clear();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        areas.clear();
    }

    @Override
    public void onBlockUpdate(BlockUpdateEvent event) {
        if (!isEnabled()) {
            return;
        }
        BlockPos pos = event.getPos();
        long key = chunkKey(pos);
        Area area = areas.computeIfAbsent(key, k -> new Area((pos.x() >> 4) << 4, (pos.z() >> 4) << 4));
        area.count++;
        area.lastUpdate = System.currentTimeMillis();
        area.source = pos;
        if (logToChat.get() && MinecraftClient.getInstance().getPlayer() instanceof ClientPlayerEntity self) {
            self.sendChatMessage("Activity at " + pos.x() + ", " + pos.y() + ", " + pos.z());
        }
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        for (Area area : areas.values()) {
            double y = height.get();
            Box box = new Box(area.chunkX, y, area.chunkZ, area.chunkX + 16.0, y + 0.15, area.chunkZ + 16.0);
            context.drawBox(box, areaColor.get(), areaColor.get(), true, false);
            if (showChanges.get() && highlightSource.get() && area.source != null) {
                Box source = new Box(area.source.x(), area.source.y(), area.source.z(),
                        area.source.x() + 1.0, area.source.y() + 1.0, area.source.z() + 1.0);
                context.drawBox(source, sourceColor.get(), sourceColor.get(), true, false);
            }
        }
    }

    public void clear() {
        areas.clear();
    }

    public int getAreaCount() {
        return areas.size();
    }

    private static long chunkKey(BlockPos pos) {
        return ((long) (pos.x() >> 4) << 32) ^ (pos.z() >> 4 & 0xFFFFFFFFL);
    }

    private static final class Area {
        private final int chunkX;
        private final int chunkZ;
        private int count;
        private long lastUpdate;
        private BlockPos source;

        private Area(int chunkX, int chunkZ) {
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
        }
    }
}
