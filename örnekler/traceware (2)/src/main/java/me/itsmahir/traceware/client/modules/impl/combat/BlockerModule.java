package me.itsmahir.traceware.client.modules.impl.combat;

import lombok.AllArgsConstructor;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerMineEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerUpdateEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.client.modules.impl.client.anticheat.components.RangeComponent;
import me.itsmahir.traceware.client.modules.impl.player.SpeedMineModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.minecraft.HoleUtils;
import me.itsmahir.traceware.api.utils.minecraft.InventoryUtils;
import me.itsmahir.traceware.api.utils.minecraft.WorldUtils;
import me.itsmahir.traceware.api.utils.system.Timer;
import me.itsmahir.traceware.client.modules.impl.combat.automine.MineCandidate;
import me.itsmahir.traceware.client.modules.impl.combat.automine.SimulationEngine;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.*;

import java.util.*;

@RegisterModule(name = "Blocker", description = "Places blocks to stop enemies from placing crystals.", category = Module.Category.COMBAT)
public class BlockerModule extends Module {

    public ModeSetting autoSwitch = new ModeSetting("Switch", "The mode that will be used for automatically switching to necessary items.", "Silent", InventoryUtils.SWITCH_MODES);
    public NumberSetting limit = new NumberSetting("Limit", "The number of blocks that can be placed per tick.", 4, 1, 20);
    public NumberSetting delay = new NumberSetting("Delay", "The amount of ticks that have to be waited for between placements.", 0, 0, 20);
    public ModeSetting rotate = new ModeSetting("Rotate", "The rotation mode that will be used when placing.", "Packet", new String[]{"None", "Normal", "Packet"});
    public BooleanSetting strictDirection = new BooleanSetting("StrictDirection", "Only places using directions that face you.", false);
    public BooleanSetting crystalDestruction = new BooleanSetting("CrystalDestruction", "Destroys any crystals that interfere with block placement.", true);
    public BooleanSetting whileEating = new BooleanSetting("WhileEating", "Places blocks normally while eating.", true);

    public BooleanSetting feet = new BooleanSetting("Feet", "Places on feet level blocks.", true);
    public BooleanSetting head = new BooleanSetting("Head", "Places on head level blocks.", true);

    public BooleanSetting render = new BooleanSetting("Render", "Whether or not to render the place position.", true);

    public NumberSetting threshold = new NumberSetting("Threshold", "Fraction of break time before placing blocks.", 0.8, 0.1, 1.0);
    public NumberSetting simulateRange = new NumberSetting("SimulateRange", "Range for simulation detection.", 6.0, 1.0, 12.0);
    public NumberSetting heightLimit = new NumberSetting("HeightLimit", "Maximum height (in blocks above feet) to consider for blocking.", 3, 1, 3);

    private final List<Position> targetPositions = new ArrayList<>();
    private final Map<Integer, MineEntry> pendingMines = new HashMap<>();
    private final Timer predictionTimer = new Timer();
    private int ticks = 0;

    @SubscribeEvent
    public void onPlayerUpdate(PlayerUpdateEvent event) {
        if (!whileEating.getValue() && mc.player.isUsingItem()) return;
        if (mc.player == null || mc.world == null) return;

        SpeedMineModule module = TraceWare.MODULE_MANAGER.getModule(SpeedMineModule.class);

        int blocksPlaced = 0;
        if (ticks < delay.getValue().intValue()) {
            ticks++;
            return;
        }

        if (predictionTimer.hasTimeElapsed(500)) {
            updatePredictions();
            predictionTimer.reset();
        }

        HashSet<BlockPos> feetPositions = HoleUtils.getFeetPositions(mc.player, true, false, false);
        List<BlockPos> insidePositions = HoleUtils.getInsidePositions(mc.player);

        Iterator<Map.Entry<Integer, MineEntry>> it = pendingMines.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, MineEntry> entry = it.next();
            int entityId = entry.getKey();
            MineEntry mineEntry = entry.getValue();

            PlayerEntity enemy = (PlayerEntity) mc.world.getEntityById(entityId);
            if (enemy == null || !enemy.isAlive() || mc.world.getBlockState(mineEntry.position).isAir()
                    || (module.getPrimary() != null && mineEntry.position.equals(module.getPrimary().getPosition()))
                    || (module.getSecondary() != null && mineEntry.position.equals(module.getSecondary().getPosition()))) {
                it.remove();
                continue;
            }

            long elapsed = System.currentTimeMillis() - mineEntry.startTime;
            float progress = elapsed / mineEntry.breakTime;
            if (progress >= threshold.getValue().floatValue()) {
                BlockPos position = mineEntry.position;
                MineType type = mineEntry.type;

                if (type == MineType.FEET && feet.getValue()) {
                    if (feetPositions.contains(position)) {
                        targetPositions.add(new Position(position, position.up()));
                        for (Direction direction : Direction.values()) {
                            if (!direction.getAxis().isHorizontal()) continue;
                            targetPositions.add(new Position(position, position.offset(direction)));
                        }
                    }
                    it.remove();
                } else if ((type == MineType.HEAD || type == MineType.SIDE) && head.getValue()) {
                    if ((type == MineType.HEAD && insidePositions.contains(position.down().down()))
                            || (type == MineType.SIDE && feetPositions.contains(position.down()))) {
                        targetPositions.add(new Position(position, position.up()));
                    }
                    it.remove();
                }
            }
        }

        targetPositions.removeIf(pos -> !WorldUtils.isPlaceable(pos.position()));
        targetPositions.removeIf(pos -> {
            double distSq = mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos.position()));
            if (distSq > MathHelper.square(RangeComponent.getRange())) return true;
            if (!WorldUtils.canSee(pos.position()) && distSq > MathHelper.square(RangeComponent.getWallsRange())) return true;
            return false;
        });
        targetPositions.removeIf(pos -> !feetPositions.contains(pos.original()) && !feetPositions.contains(pos.original().down()) && !insidePositions.contains(pos.original().down().down()));

        if (targetPositions.isEmpty()) return;

        int slot = InventoryUtils.findHardestBlock(0, autoSwitch.getValue().equalsIgnoreCase("AltSwap") || autoSwitch.getValue().equalsIgnoreCase("AltPickup") ? 35 : 8);
        int previousSlot = mc.player.getInventory().selectedSlot;

        if (slot == -1) {
            targetPositions.clear();
            return;
        }

        InventoryUtils.switchSlot(autoSwitch.getValue(), slot, previousSlot);

        for (Position position : new ArrayList<>(targetPositions)) {
            if (blocksPlaced >= limit.getValue().intValue()) break;

            Direction direction = WorldUtils.getDirection(position.position(), null, strictDirection.getValue());
            if (direction == null) continue;

            WorldUtils.placeBlock(position.position(), direction, Hand.MAIN_HAND, this, rotate.getValue(), crystalDestruction.getValue(), render.getValue());
            targetPositions.remove(position);
            blocksPlaced++;
        }

        InventoryUtils.switchBack(autoSwitch.getValue(), slot, previousSlot);

        ticks = 0;
    }

    @SubscribeEvent
    public void onPlayerMine(PlayerMineEvent event) {
        if (mc.player == null || mc.world == null) return;

        SpeedMineModule module = TraceWare.MODULE_MANAGER.getModule(SpeedMineModule.class);
        if ((module.getPrimary() != null && event.getPosition().equals(module.getPrimary().getPosition()))
                || (module.getSecondary() != null && event.getPosition().equals(module.getSecondary().getPosition())))
            return;

        Entity entity = mc.world.getEntityById(event.getActorID());
        if (entity == mc.player) return;
        if (!(entity instanceof PlayerEntity player)) return;
        if (TraceWare.FRIEND_MANAGER.contains(player.getName().getString())) return;

        HashSet<BlockPos> feetPositions = HoleUtils.getFeetPositions(mc.player, true, false, false);
        List<BlockPos> insidePositions = HoleUtils.getInsidePositions(mc.player);

        MineType type = null;
        if (feet.getValue() && feetPositions.contains(event.getPosition())) {
            type = MineType.FEET;
        } else if (head.getValue()) {
            if (feetPositions.contains(event.getPosition().down())) {
                type = MineType.SIDE;
            } else if (insidePositions.contains(event.getPosition().down().down())) {
                type = MineType.HEAD;
            }
        }

        if (type != null) {
            float breakTime = WorldUtils.getBreakTime(player, mc.world.getBlockState(event.getPosition()));
            pendingMines.put(player.getId(), new MineEntry(event.getPosition(), System.currentTimeMillis(), breakTime, type));
        }
    }

    private void updatePredictions() {
        if (mc.world == null || mc.player == null) return;
        SimulationEngine engine = new SimulationEngine();
        double range = simulateRange.getValue().doubleValue();

        List<BlockPos> ourPositions = new ArrayList<>();
        int maxH = heightLimit.getValue().intValue();
        for (BlockPos pos : HoleUtils.getFeetPositions(mc.player, true, false, true)) {
            for (int i = 0; i <= maxH; i++) {
                ourPositions.add(pos.up(i));
            }
        }
        for (int i = 0; i <= maxH; i++) {
            ourPositions.add(mc.player.getBlockPos().up(i));
        }

        pendingMines.entrySet().removeIf(entry -> {
            if (!entry.getValue().simulated) return false;
            PlayerEntity enemy = (PlayerEntity) mc.world.getEntityById(entry.getKey());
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
                HashSet<BlockPos> feetSet = HoleUtils.getFeetPositions(mc.player, true, false, false);
                List<BlockPos> insideList = HoleUtils.getInsidePositions(mc.player);
                MineType type = determineMineType(bestPos, feetSet, insideList);

                MineEntry existing = pendingMines.get(enemy.getId());
                if (existing != null && !existing.simulated) continue;

                if (existing != null && existing.position.equals(bestPos)) {
                    continue;
                } else {
                    float breakTime = WorldUtils.getBreakTime(enemy, mc.world.getBlockState(bestPos));
                    pendingMines.put(enemy.getId(), new MineEntry(bestPos, System.currentTimeMillis(), breakTime, type, true));
                }
            } else {
                MineEntry existing = pendingMines.get(enemy.getId());
                if (existing != null && existing.simulated) pendingMines.remove(enemy.getId());
            }
        }
    }

    private MineType determineMineType(BlockPos pos, Set<BlockPos> feetSet, List<BlockPos> inside) {
        if (feetSet.contains(pos)) return MineType.FEET;
        if (feetSet.contains(pos.down())) return MineType.SIDE;
        if (inside.contains(pos.down().down())) return MineType.HEAD;
        return MineType.FEET;
    }

    @Override
    public void onDisable() {
        targetPositions.clear();
        pendingMines.clear();
    }

    @Override
    public String getMetaData() {
        if (targetPositions == null) return "0";
        return String.valueOf(targetPositions.size());
    }

    @AllArgsConstructor
    private static class MineEntry {
        private final BlockPos position;
        private final long startTime;
        private final float breakTime;
        private final MineType type;
        private final boolean simulated;

        MineEntry(BlockPos position, long startTime, float breakTime, MineType type) {
            this(position, startTime, breakTime, type, false);
        }
    }

    private record Position(BlockPos original, BlockPos position) { }
    private enum MineType {
        FEET, HEAD, SIDE
    }
}