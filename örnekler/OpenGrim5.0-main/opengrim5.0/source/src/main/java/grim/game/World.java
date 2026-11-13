package grim.game;

import grim.render.Box;
import grim.render.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class World {
    private final List<Entity> entities = new ArrayList<>();
    private final List<PlayerEntity> players = new ArrayList<>();
    private final Map<BlockPos, BlockState> blockStates = new HashMap<>();
    private long time;
    private String weather = "Clear";
    private String dimension = "minecraft:overworld";

    public List<Entity> getEntities() {
        return entities;
    }

    public List<PlayerEntity> getPlayers() {
        return players;
    }

    public Entity getEntityById(int id) {
        for (Entity entity : entities) {
            if (entity.getId() == id) {
                return entity;
            }
        }
        return null;
    }

    public List<Entity> getEntities(Box box) {
        List<Entity> result = new ArrayList<>();
        for (Entity entity : entities) {
            if (entity.getBox().intersects(box)) {
                result.add(entity);
            }
        }
        return result;
    }

    public BlockState getBlockState(BlockPos pos) {
        return blockStates.getOrDefault(pos, new BlockState(Blocks.AIR));
    }

    public BlockState getBlock(BlockPos pos) {
        return getBlockState(pos);
    }

    public boolean isChunkLoaded(BlockPos pos) {
        return true;
    }

    public boolean isChunkLoaded(int chunkX, int chunkZ) {
        return true;
    }

    public <T extends Entity> List<T> getEntities(Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Entity entity : entities) {
            if (type.isInstance(entity)) {
                result.add(type.cast(entity));
            }
        }
        return result;
    }

    public BlockState getBlockState(int x, int y, int z) {
        return getBlockState(new BlockPos(x, y, z));
    }

    public void setBlockState(BlockPos pos, BlockState state) {
        if (state == null || state.isAir()) {
            blockStates.remove(pos);
        } else {
            blockStates.put(pos, state);
        }
    }

    public boolean isReplaceable(BlockPos pos) {
        return getBlockState(pos).isReplaceable();
    }

    public boolean isSolid(BlockPos pos) {
        return getBlockState(pos).isSolid();
    }

    public List<PlayerEntity> getPlayersInRange(Vec3d center, double range) {
        List<PlayerEntity> result = new ArrayList<>();
        double rangeSquared = range * range;
        for (PlayerEntity player : players) {
            if (player.getPos().squaredDistanceTo(center) <= rangeSquared) {
                result.add(player);
            }
        }
        return result;
    }

    public List<Entity> getEntitiesInRange(Vec3d center, double range) {
        List<Entity> result = new ArrayList<>();
        double rangeSquared = range * range;
        for (Entity entity : entities) {
            if (entity.getPos().squaredDistanceTo(center) <= rangeSquared) {
                result.add(entity);
            }
        }
        return result;
    }

    public PlayerEntity getClosestPlayer(Vec3d center, double range) {
        PlayerEntity closest = null;
        double best = range * range;
        for (PlayerEntity player : players) {
            double distance = player.getPos().squaredDistanceTo(center);
            if (distance <= best) {
                best = distance;
                closest = player;
            }
        }
        return closest;
    }

    public Entity getClosestEntity(Vec3d center, double range) {
        Entity closest = null;
        double best = range * range;
        for (Entity entity : entities) {
            double distance = entity.getPos().squaredDistanceTo(center);
            if (distance <= best) {
                best = distance;
                closest = entity;
            }
        }
        return closest;
    }

    public BlockHit raycast(Vec3d start, Vec3d end, double step) {
        Vec3d delta = end.subtract(start);
        double length = delta.length();
        if (length < 1.0e-6 || step <= 0.0) {
            return new BlockHit(null, null, end);
        }
        Vec3d direction = delta.multiply(1.0 / length);
        for (double distance = 0.0; distance <= length; distance += step) {
            Vec3d point = start.add(direction.multiply(distance));
            BlockPos pos = new BlockPos((int) Math.floor(point.x), (int) Math.floor(point.y), (int) Math.floor(point.z));
            BlockState state = getBlockState(pos);
            if (state.isSolid()) {
                return new BlockHit(pos, state, point);
            }
        }
        return new BlockHit(null, null, end);
    }

    public int getHighestBlockY(int x, int z, int maxY) {
        for (int y = maxY; y >= -64; y--) {
            if (!getBlockState(x, y, z).isAir()) {
                return y;
            }
        }
        return -64;
    }

    public String getDimension() {
        return dimension;
    }

    public void setDimension(String dimension) {
        this.dimension = dimension;
    }

    public boolean isAir(BlockPos pos) {
        return getBlockState(pos).isAir();
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public String getWeather() {
        return weather;
    }

    public void setWeather(String weather) {
        this.weather = weather;
    }
}
