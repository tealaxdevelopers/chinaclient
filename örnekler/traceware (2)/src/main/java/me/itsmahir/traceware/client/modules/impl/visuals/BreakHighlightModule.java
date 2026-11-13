package me.itsmahir.traceware.client.modules.impl.visuals;

import lombok.AllArgsConstructor;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerMineEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderWorldEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.*;
import me.itsmahir.traceware.api.utils.animations.Easing;
import me.itsmahir.traceware.api.utils.color.ColorUtils;
import me.itsmahir.traceware.api.utils.graphics.Renderer3D;
import me.itsmahir.traceware.api.utils.minecraft.WorldUtils;
import me.itsmahir.traceware.api.utils.system.Timer;
import me.itsmahir.traceware.client.modules.impl.combat.automine.MineCandidate;
import me.itsmahir.traceware.client.modules.impl.combat.automine.SimulationEngine;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

import java.util.*;
import java.util.stream.Collectors;

@RegisterModule(name = "BreakHighlight", description = "Renders blocks that are being mined by other players.", category = Module.Category.VISUALS)
public class BreakHighlightModule extends Module {

    public ModeSetting mode = new ModeSetting("Mode", "The rendering that will be applied to the mine esp.", "Outline", new String[]{"Fill", "Outline", "Both"});
    public ColorSetting fillColor = new ColorSetting("FillColor", "The color used for the fill rendering.", new ModeSetting.Visibility(mode, "Fill", "Both"), ColorUtils.getDefaultFillColor());
    public ColorSetting outlineColor = new ColorSetting("OutlineColor", "The color used for the outline rendering.", new ModeSetting.Visibility(mode, "Outline", "Both"), ColorUtils.getDefaultOutlineColor());

    public ModeSetting detectionMode = new ModeSetting("Detection", "How blocks to highlight are determined.", "Reactive", new String[]{"Reactive", "Simulate"});
    public NumberSetting simulateRange = new NumberSetting("SimulateRange", "Range within which enemies are considered for prediction.", 6.0, 1.0, 12.0);

    private final Map<Integer, Mine> mineMap = new HashMap<>();
    private final Map<Integer, SimulatedMine> simulatedMines = new HashMap<>();
    private final Timer predictionTimer = new Timer();

    @SubscribeEvent
    public void onPlayerMine(PlayerMineEvent event) {
        if (getNull() || event.getActorID() == mc.player.getId()) return;

        Mine mine = new Mine(event.getPosition(), WorldUtils.getBreakTime((PlayerEntity) mc.world.getEntityById(event.getActorID()), mc.world.getBlockState(event.getPosition())), System.currentTimeMillis());
        if (!mineMap.containsKey(event.getActorID())) {
            mineMap.put(event.getActorID(), mine);
        } else {
            if (!mineMap.get(event.getActorID()).pos.equals(event.getPosition())) mineMap.replace(event.getActorID(), mine);
        }
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldEvent event) {
        if (getNull()) return;

        if (detectionMode.getValue().equals("Simulate")) {
            if (predictionTimer.hasTimeElapsed(500)) {
                updatePredictions();
                predictionTimer.reset();
            }
            simulatedMines.forEach((id, simMine) -> {
                if (mc.world.getBlockState(simMine.pos).getBlock().equals(Blocks.AIR)) return;
                float scale = Easing.toDelta(simMine.startTime, (int) simMine.breakTime);
                Box box = new Box(simMine.pos).contract(0.5).expand(scale / 2.0);
                if (mode.getValue().equalsIgnoreCase("Fill") || mode.getValue().equalsIgnoreCase("Both"))
                    Renderer3D.renderBox(event.getMatrices(), box, fillColor.getColor());
                if (mode.getValue().equalsIgnoreCase("Outline") || mode.getValue().equalsIgnoreCase("Both"))
                    Renderer3D.renderBoxOutline(event.getMatrices(), box, outlineColor.getColor());
            });
        } else {
            mineMap.entrySet().removeIf(e -> clearMine(e.getKey(), e.getValue().pos));
            mineMap.forEach((id, mine) -> {
                if (mc.world.getBlockState(mine.pos).getBlock().equals(Blocks.AIR)) return;
                float scale = Easing.toDelta(mine.time, (int) mine.breakTime);
                Box box = new Box(mine.pos).contract(0.5).expand(scale / 2.0);
                if (mode.getValue().equalsIgnoreCase("Fill") || mode.getValue().equalsIgnoreCase("Both"))
                    Renderer3D.renderBox(event.getMatrices(), box, fillColor.getColor());
                if (mode.getValue().equalsIgnoreCase("Outline") || mode.getValue().equalsIgnoreCase("Both"))
                    Renderer3D.renderBoxOutline(event.getMatrices(), box, outlineColor.getColor());
            });
        }
    }

    private void updatePredictions() {
        if (mc.world == null || mc.player == null) return;
        SimulationEngine engine = new SimulationEngine();
        double range = simulateRange.getValue().doubleValue();

        List<BlockPos> ourPositions = new ArrayList<>();
        for (BlockPos pos : me.itsmahir.traceware.api.utils.minecraft.HoleUtils.getFeetPositions(mc.player, true, false, true)) {
            ourPositions.add(pos);
            ourPositions.add(pos.up());
            ourPositions.add(pos.up(2));
            ourPositions.add(pos.up(3));
        }
        ourPositions.add(mc.player.getBlockPos().up(2));
        ourPositions.add(mc.player.getBlockPos().up(3));

        simulatedMines.keySet().removeIf(id -> {
            PlayerEntity enemy = (PlayerEntity) mc.world.getEntityById(id);
            return enemy == null || !enemy.isAlive() || mc.player.squaredDistanceTo(enemy) > MathHelper.square(range + 2.0);
        });

        for (PlayerEntity enemy : mc.world.getPlayers()) {
            if (enemy == mc.player || !enemy.isAlive()) continue;
            if (TraceWare.FRIEND_MANAGER.contains(enemy.getName().getString())) continue;
            double dist = mc.player.squaredDistanceTo(enemy);
            if (dist > MathHelper.square(range + 2.0)) continue;

            List<MineCandidate> candidates = engine.simulateFromPerspective(enemy, mc.player, ourPositions, range);
            Optional<MineCandidate> best = engine.findBest(candidates);
            if (best.isPresent()) {
                BlockPos bestPos = best.get().getPosition();
                SimulatedMine existing = simulatedMines.get(enemy.getId());
                if (existing != null && existing.pos.equals(bestPos)) {
                    continue;
                } else {
                    float breakTime = WorldUtils.getBreakTime(enemy, mc.world.getBlockState(bestPos));
                    simulatedMines.put(enemy.getId(), new SimulatedMine(bestPos, System.currentTimeMillis(), breakTime));
                }
            } else {
                simulatedMines.remove(enemy.getId());
            }
        }
    }

    private boolean clearMine(int id, BlockPos pos) {
        if (mc.world.getEntityById(id) == null) return true;
        return Math.sqrt(mc.world.getEntityById(id).squaredDistanceTo(pos.toCenterPos())) > 6;
    }

    @AllArgsConstructor
    private static class Mine {
        private final BlockPos pos;
        private final float breakTime;
        private final long time;
    }

    @AllArgsConstructor
    private static class SimulatedMine {
        private final BlockPos pos;
        private final long startTime;
        private final float breakTime;
    }
}