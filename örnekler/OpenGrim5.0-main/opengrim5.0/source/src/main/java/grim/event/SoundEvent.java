package grim.event;

import grim.render.Vec3d;

public class SoundEvent {
    private final Vec3d position;
    private final String identifier;
    private final float volume;
    private final float pitch;

    public SoundEvent(Vec3d position, String identifier, float volume, float pitch) {
        this.position = position;
        this.identifier = identifier;
        this.volume = volume;
        this.pitch = pitch;
    }

    public Vec3d getPosition() {
        return position;
    }

    public String getIdentifier() {
        return identifier;
    }

    public float getVolume() {
        return volume;
    }

    public float getPitch() {
        return pitch;
    }
}
