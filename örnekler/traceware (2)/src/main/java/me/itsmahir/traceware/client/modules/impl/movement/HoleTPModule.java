package me.itsmahir.traceware.client.modules.impl.movement;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerMoveEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.minecraft.HoleUtils;
import me.itsmahir.traceware.api.utils.minecraft.MovementUtils;
import me.itsmahir.traceware.api.utils.minecraft.PathfindingUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@RegisterModule(name = "HoleTP", description = "Pulls you toward your nearest hole with pathfinding.", category = Module.Category.MOVEMENT)
public class HoleTPModule extends Module {

    public NumberSetting range = new NumberSetting("Range", "Range for the holes.", 5, 1, 8);
    public NumberSetting heightRange = new NumberSetting("HeightRange", "Vertical range for searching holes.", 3, 0, 10);
    public BooleanSetting doubleHoles = new BooleanSetting("DoubleHoles", "Whether or not to snap you to double holes.", true);
    public BooleanSetting quadHoles = new BooleanSetting("QuadHoles", "Whether or not to snap you to quad holes.", true);
    public BooleanSetting switchHoles = new BooleanSetting("Switch", "Switches to a new hole if already in one.", true);
    public BooleanSetting step = new BooleanSetting("Step", "Automatically steps when trying to holesnap.", true);
    public BooleanSetting tickShift = new BooleanSetting("Surge", "Uses TickShift to get into holes faster.", false);
    public BooleanSetting autoDisable = new BooleanSetting("AutoDisable", "Automatically disables module when target reached or no holes.", false);
    public BooleanSetting stepDisable = new BooleanSetting("StepDisable", "Pauses HoleTP when Step is enabled.", true);
    public BooleanSetting speedDisable = new BooleanSetting("SpeedDisable", "Pauses HoleTP when Speed is enabled.", true);
    public BooleanSetting autoCenter = new BooleanSetting("AutoCenter", "Pull you to the center of the hole. If off, you can move freely inside the hole.", false);
    public BooleanSetting alternative = new BooleanSetting("Alternative", "Ignore holes that are not reachable via pathfinding.", false);

    public Box hole = null;

    private List<BlockPos> path = null;
    private int pathIndex = 0;
    private int rebuildCounter = 0;
    private BlockPos ignoredHolePos = null;

    @Override
    public void onEnable() {
        hole = null;
        path = null;
        pathIndex = 0;
        rebuildCounter = 0;

        if (switchHoles.getValue()) {
            ignoredHolePos = getHolePlayerIsIn();
        } else {
            ignoredHolePos = null;
        }

        if (step.getValue()) {
            StepModule stepModule = TraceWare.MODULE_MANAGER.getModule(StepModule.class);
            if (stepModule != null && !stepModule.isToggled()) {
                stepModule.setToggled(true);
            }
        }
    }

    @Override
    public void onDisable() {
        if (step.getValue()) {
            StepModule stepModule = TraceWare.MODULE_MANAGER.getModule(StepModule.class);
            if (stepModule != null && stepModule.isToggled()) {
                stepModule.setToggled(false);
            }
        }

        if (tickShift.getValue()) {
            TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
        }

        ignoredHolePos = null;
    }

    @SubscribeEvent
    public void onPlayerMove(PlayerMoveEvent event) {
        if (getNull() || mc.player.fallDistance >= 5.0f) {
            if (tickShift.getValue()) TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
            return;
        }

        // Check if we should pause due to Step or Speed being enabled
        if (stepDisable.getValue() && TraceWare.MODULE_MANAGER.getModule(StepModule.class).isToggled()) {
            if (tickShift.getValue()) TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
            return; // Pause but don't disable
        }
        if (speedDisable.getValue() && TraceWare.MODULE_MANAGER.getModule(SpeedModule.class).isToggled()) {
            if (tickShift.getValue()) TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
            return; // Pause but don't disable
        }

        List<HoleUtils.Hole> holes = getHoles();

        if (holes.isEmpty()) {
            if (autoDisable.getValue()) {
                setToggled(false);
            }
            return;
        }

        HoleUtils.Hole targetHole = null;
        List<BlockPos> newPath = null;

        if (alternative.getValue()) {
            BlockPos start = mc.player.getBlockPos();
            for (HoleUtils.Hole h : holes) {
                BlockPos holePos = getHolePos(h.box());
                if (holePos.equals(ignoredHolePos)) continue;
                List<BlockPos> p = PathfindingUtils.findPath(start, holePos, 250, step.getValue());
                if (p != null && !p.isEmpty()) {
                    targetHole = h;
                    newPath = p;
                    break;
                }
            }
            if (targetHole == null) {
                if (autoDisable.getValue()) {
                    setToggled(false);
                }
                return;
            }
            hole = targetHole.box();
            path = newPath;
            pathIndex = (path != null && path.size() > 1) ? 1 : 0;
            rebuildCounter = 0;
        } else {
            targetHole = holes.get(0);
            hole = targetHole.box();
        }

        Vec3d holeCenter = hole.getCenter();

        boolean insideHole = isPlayerInHole(hole);

        if (insideHole && !autoCenter.getValue()) {
            return;
        }

        double dx = mc.player.getX() - holeCenter.x;
        double dz = mc.player.getZ() - holeCenter.z;
        if (dx * dx + dz * dz < 0.02 && Math.abs(mc.player.getY() - hole.minY) < 0.5) {
            SpeedModule speedModule = TraceWare.MODULE_MANAGER.getModule(SpeedModule.class);
            if (speedModule != null && speedModule.isToggled()) speedModule.setToggled(false);
            if (autoDisable.getValue()) {
                setToggled(false);
            }
            return;
        }

        if (!alternative.getValue()) {
            BlockPos holePos = getHolePos(hole);
            rebuildCounter++;
            boolean needsRebuild = path == null || path.isEmpty()
                    || pathIndex >= path.size()
                    || !path.get(path.size() - 1).equals(holePos)
                    || rebuildCounter > 10;

            if (needsRebuild) {
                BlockPos start = mc.player.getBlockPos();
                if (mc.player.squaredDistanceTo(holeCenter) < 4.0 && Math.abs(mc.player.getY() - hole.minY) < 0.5) {
                    path = null;
                } else {
                    path = PathfindingUtils.findPath(start, holePos, 250, step.getValue());
                }
                pathIndex = (path != null && path.size() > 1) ? 1 : 0;
                rebuildCounter = 0;
            }
        }

        Vec3d target = holeCenter;

        if (path != null && !path.isEmpty()) {
            BlockPos currentPos = mc.player.getBlockPos();

            while (pathIndex < path.size() - 1) {
                BlockPos node = path.get(pathIndex);
                Vec3d nodeCenter = node.toCenterPos();

                boolean closeToNode = currentPos.equals(node) || currentPos.isWithinDistance(nodeCenter, 0.75);
                boolean closerToHoleThanNode = mc.player.squaredDistanceTo(holeCenter) < nodeCenter.squaredDistanceTo(holeCenter);

                if (closeToNode || closerToHoleThanNode) {
                    pathIndex++;
                } else {
                    break;
                }
            }

            if (pathIndex < path.size() - 1) {
                target = path.get(pathIndex).toCenterPos();
            }
        }

        if (tickShift.getValue()) {
            SurgeModule tickShiftModule = TraceWare.MODULE_MANAGER.getModule(SurgeModule.class);
            if (tickShiftModule != null) {
                TraceWare.WORLD_MANAGER.setTimerMultiplier(tickShiftModule.speed.getValue().floatValue());
            }
        }

        MovementUtils.moveTowards(event, target, MovementUtils.getPotionSpeed(MovementUtils.DEFAULT_SPEED));
    }

    private List<HoleUtils.Hole> getHoles() {
        List<HoleUtils.Hole> holes = new ArrayList<>();
        BlockPos playerPos = mc.player.getBlockPos();

        for (int i = 0; i < TraceWare.WORLD_MANAGER.getRadius(range.getValue().doubleValue()); i++) {
            BlockPos position = playerPos.add(TraceWare.WORLD_MANAGER.getOffset(i));

            if (Math.abs(position.getY() - playerPos.getY()) > heightRange.getValue().doubleValue()) continue;

            HoleUtils.Hole singleHole = HoleUtils.getSingleHole(position, 1);
            if (singleHole != null) {
                holes.add(singleHole);
                continue;
            }

            if (doubleHoles.getValue()) {
                HoleUtils.Hole doubleHole = HoleUtils.getDoubleHole(position, 1);
                if (doubleHole != null) {
                    holes.add(doubleHole);
                    continue;
                }
            }

            if (quadHoles.getValue()) {
                HoleUtils.Hole quadHole = HoleUtils.getQuadHole(position, 1);
                if (quadHole != null) {
                    holes.add(quadHole);
                }
            }
        }

        List<HoleUtils.Hole> sortedHoles = holes.stream()
                .sorted(Comparator.comparing(h -> mc.player.squaredDistanceTo(h.box().getCenter().x, h.box().getCenter().y, h.box().getCenter().z)))
                .collect(Collectors.toList());

        if (switchHoles.getValue() && ignoredHolePos != null) {
            BlockPos finalIgnoredHolePos = ignoredHolePos;
            sortedHoles.removeIf(h -> getHolePos(h.box()).equals(finalIgnoredHolePos));
        }

        return sortedHoles;
    }

    private BlockPos getHolePlayerIsIn() {
        BlockPos playerPos = mc.player.getBlockPos();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int y = -1; y <= 1; y++) {
                    BlockPos pos = playerPos.add(x, y, z);

                    if (doubleHoles.getValue()) {
                        HoleUtils.Hole doubleHole = HoleUtils.getDoubleHole(pos, 1);
                        if (doubleHole != null && isPlayerInHole(doubleHole.box())) {
                            return getHolePos(doubleHole.box());
                        }
                    }
                    if (quadHoles.getValue()) {
                        HoleUtils.Hole quadHole = HoleUtils.getQuadHole(pos, 1);
                        if (quadHole != null && isPlayerInHole(quadHole.box())) {
                            return getHolePos(quadHole.box());
                        }
                    }
                    HoleUtils.Hole singleHole = HoleUtils.getSingleHole(pos, 1);
                    if (singleHole != null && isPlayerInHole(singleHole.box())) {
                        return getHolePos(singleHole.box());
                    }
                }
            }
        }
        return null;
    }

    private boolean isPlayerInHole(Box box) {
        int minX = (int) Math.floor(box.minX);
        int maxX = (int) Math.ceil(box.maxX) - 1;
        int minZ = (int) Math.floor(box.minZ);
        int maxZ = (int) Math.ceil(box.maxZ) - 1;
        int minY = (int) Math.floor(box.minY);

        BlockPos playerPos = mc.player.getBlockPos();
        return playerPos.getX() >= minX && playerPos.getX() <= maxX &&
                playerPos.getY() == minY &&
                playerPos.getZ() >= minZ && playerPos.getZ() <= maxZ;
    }

    private BlockPos getHolePos(Box box) {
        Vec3d center = box.getCenter();
        return BlockPos.ofFloored(center.x, box.minY, center.z);
    }
}