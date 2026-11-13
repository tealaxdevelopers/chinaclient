 










package grim.modules.visuals;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.settings.*;
import grim.util.Timer;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class TunnelESP extends Module {
    
    private final BoolSetting filled = new BoolSetting("Filled", true);
    private final SliderSetting range = new SliderSetting("Range", 128.0, 16.0, 512.0, 8.0);
    private final SliderSetting minLength = new SliderSetting("Min Length", 6.0, 3.0, 32.0, 1.0);
    private final RangeSetting height = new RangeSetting("Height", -64.0, 320.0, 1.0);
    private final MultiKeybindSetting shapes = new MultiKeybindSetting("Shapes", "Shafts", "Wide Shafts", "Tunnels", "Wide Tunnels");
    private final ColorSetting shaftColor = new ColorSetting("Shaft Color", new Color(255, 72, 72, 255));
    private final ColorSetting tunnelColor = new ColorSetting("Tunnel Color", new Color(255, 170, 40, 255));

    private final Set<Tunnel> tunnels = new LinkedHashSet<>();
    private final Timer scanTimer = new Timer();

    public TunnelESP() {
        super("Tunnel ESP", "Highlights tunnels and shafts", Category.VISUALS);
        registerSettings(filled, range, minLength, height, shapes, shaftColor, tunnelColor);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        tunnels.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        tunnels.clear();
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !scanTimer.hasElapsed(500)) {
            return;
        }
        scanTimer.reset();
        tunnels.clear();
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        int r = Math.min(48, (int) Math.ceil(range.get()));
        int px = (int) Math.floor(player.getPos().x);
        int pz = (int) Math.floor(player.getPos().z);
        int minY = (int) height.getLow();
        int maxY = (int) height.getHigh();
        int min = Math.max(3, minLength.getInt());
        scanHorizontal(px, pz, r, minY, maxY, min);
        scanVertical(px, pz, r, minY, maxY, min);
    }

    private void scanHorizontal(int px, int pz, int r, int minY, int maxY, int min) {
        if (!shapes.isEnabled("Tunnels") && !shapes.isEnabled("Wide Tunnels")) {
            return;
        }
        for (int y = Math.max(-64, minY); y <= Math.min(319, maxY); y += 2) {
            for (int z = pz - r; z <= pz + r; z += 2) {
                int run = 0;
                for (int x = px - r; x <= px + r; x++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (isAir(pos) && solid(pos.down()) && solid(pos.up())) {
                        run++;
                    } else {
                        if (run >= min) {
                            tunnels.add(new Tunnel(new BlockPos(x - run, y, z), new BlockPos(x - 1, y, z), false));
                        }
                        run = 0;
                    }
                }
                if (run >= min) {
                    tunnels.add(new Tunnel(new BlockPos(px + r - run, y, z), new BlockPos(px + r, y, z), false));
                }
            }
        }
    }

    private void scanVertical(int px, int pz, int r, int minY, int maxY, int min) {
        if (!shapes.isEnabled("Shafts") && !shapes.isEnabled("Wide Shafts")) {
            return;
        }
        for (int x = px - r; x <= px + r; x += 3) {
            for (int z = pz - r; z <= pz + r; z += 3) {
                int run = 0;
                for (int y = Math.max(-64, minY); y <= Math.min(319, maxY); y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (isAir(pos) && solid(pos.north()) && solid(pos.south()) && solid(pos.east()) && solid(pos.west())) {
                        run++;
                    } else {
                        if (run >= min) {
                            tunnels.add(new Tunnel(new BlockPos(x, y - run, z), new BlockPos(x, y - 1, z), true));
                        }
                        run = 0;
                    }
                }
                if (run >= min) {
                    tunnels.add(new Tunnel(new BlockPos(x, maxY - run, z), new BlockPos(x, maxY, z), true));
                }
            }
        }
    }

    private boolean isAir(BlockPos pos) {
        return MinecraftClient.getInstance().getWorld().getBlockState(pos).isAir();
    }

    private boolean solid(BlockPos pos) {
        BlockState state = MinecraftClient.getInstance().getWorld().getBlockState(pos);
        return state.isSolid();
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        int count = 0;
        for (Tunnel tunnel : tunnels) {
            if (count++ > 512) {
                break;
            }
            BlockPos min = tunnel.min;
            BlockPos max = tunnel.max;
            Box box = new Box(min.x(), min.y(), min.z(), max.x() + 1.0, max.y() + 1.0, max.z() + 1.0);
            Color color = tunnel.shaft ? shaftColor.get() : tunnelColor.get();
            context.drawBox(box, color, color, true, filled.get());
        }
    }

    private record Tunnel(BlockPos min, BlockPos max, boolean shaft) {
    }
}
