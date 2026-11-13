package me.itsmahir.traceware.api.events.impl.player;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import me.itsmahir.traceware.api.events.Event;
import net.minecraft.util.math.Vec3d;

@Getter @Setter @RequiredArgsConstructor
public class UpdateVelocityEvent extends Event {

    private final Vec3d movementInput;
    private final float speed;

    private Vec3d velocity;
}