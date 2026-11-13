package grim.game;

import grim.render.Box;

import java.util.ArrayList;
import java.util.List;

public class World {
    private final List<Entity> entities = new ArrayList<>();
    private final List<PlayerEntity> players = new ArrayList<>();
    private long time;
    private String weather = "Clear";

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
        return new BlockState(Blocks.AIR);
    }

    public BlockState getBlockState(int x, int y, int z) {
        return getBlockState(new BlockPos(x, y, z));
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
