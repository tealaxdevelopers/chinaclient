package me.itsmahir.traceware.api.utils.minecraft;

import me.itsmahir.traceware.api.utils.IMinecraft;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;

import java.util.*;

public class PathfindingUtils implements IMinecraft {

    private static final int[][] CARDINAL = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private static final int[][] DIAGONAL = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

    public static List<BlockPos> findPath(BlockPos start, BlockPos target, int maxNodes, boolean allowStep) {
        if (start.equals(target)) return Collections.singletonList(start);

        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingDouble(n -> n.fCost));
        Map<BlockPos, Node> nodes = new HashMap<>();
        Set<BlockPos> closed = new HashSet<>();

        Node startNode = new Node(start, null, 0, heuristic(start, target));
        open.add(startNode);
        nodes.put(start, startNode);

        int iterations = 0;
        while (!open.isEmpty() && iterations < maxNodes) {
            iterations++;
            Node current = open.poll();

            if (current.pos.equals(target)) {
                return reconstructPath(current);
            }

            if (closed.contains(current.pos)) continue;
            closed.add(current.pos);

            for (BlockPos neighbor : getNeighbors(current.pos, allowStep)) {
                if (closed.contains(neighbor)) continue;

                double moveCost = current.pos.getSquaredDistance(neighbor);
                double newGCost = current.gCost + moveCost;

                Node existing = nodes.get(neighbor);
                if (existing == null || newGCost < existing.gCost) {
                    Node newNode = new Node(neighbor, current, newGCost, heuristic(neighbor, target));
                    nodes.put(neighbor, newNode);
                    open.add(newNode);
                }
            }
        }

        return null;
    }

    private static List<BlockPos> reconstructPath(Node endNode) {
        List<BlockPos> path = new ArrayList<>();
        Node current = endNode;
        while (current != null) {
            path.add(current.pos);
            current = current.parent;
        }
        Collections.reverse(path);
        return path;
    }

    private static double heuristic(BlockPos a, BlockPos b) {
        double dx = Math.abs(a.getX() - b.getX());
        double dy = Math.abs(a.getY() - b.getY());
        double dz = Math.abs(a.getZ() - b.getZ());
        return Math.max(Math.max(dx, dz), dy) + (dx + dz + dy) * 0.001;
    }

    private static List<BlockPos> getNeighbors(BlockPos pos, boolean allowStep) {
        List<BlockPos> neighbors = new ArrayList<>();

        for (int[] offset : CARDINAL) {
            BlockPos adjacent = pos.add(offset[0], 0, offset[1]);

            if (isWalkable(adjacent)) {
                neighbors.add(adjacent);
                continue;
            }

            if (isWalkable(adjacent.up())) {
                neighbors.add(adjacent.up());
                continue;
            }

            BlockPos dropPos = adjacent;
            int dropDistance = 0;
            while (dropDistance < 3) {
                dropPos = dropPos.down();
                dropDistance++;
                if (isSolid(dropPos)) break;
                if (isWalkable(dropPos)) {
                    neighbors.add(dropPos);
                    break;
                }
            }
        }

        for (int[] offset : DIAGONAL) {
            BlockPos diag = pos.add(offset[0], 0, offset[1]);
            BlockPos side1 = pos.add(offset[0], 0, 0);
            BlockPos side2 = pos.add(0, 0, offset[1]);

            if (isWalkable(diag) && isWalkable(side1) && isWalkable(side2)) {
                neighbors.add(diag);
            }
        }

        return neighbors;
    }

    private static boolean isWalkable(BlockPos pos) {
        BlockState state = mc.world.getBlockState(pos);
        BlockState up = mc.world.getBlockState(pos.up());
        BlockState down = mc.world.getBlockState(pos.down());
        return state.getCollisionShape(mc.world, pos).isEmpty()
                && up.getCollisionShape(mc.world, pos.up()).isEmpty()
                && !down.getCollisionShape(mc.world, pos.down()).isEmpty();
    }

    private static boolean isSolid(BlockPos pos) {
        BlockState state = mc.world.getBlockState(pos);
        return !state.getCollisionShape(mc.world, pos).isEmpty()
                || state.getBlock().equals(Blocks.WATER)
                || state.getBlock().equals(Blocks.LAVA);
    }

    private static class Node {
        final BlockPos pos;
        final Node parent;
        final double gCost;
        final double hCost;
        final double fCost;

        Node(BlockPos pos, Node parent, double gCost, double hCost) {
            this.pos = pos;
            this.parent = parent;
            this.gCost = gCost;
            this.hCost = hCost;
            this.fCost = gCost + hCost;
        }
    }
}