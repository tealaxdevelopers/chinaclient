package me.itsmahir.traceware.api.events.impl.input;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import me.itsmahir.traceware.api.events.Event;

@AllArgsConstructor @Getter @Setter
public class KeyboardTickEvent extends Event {
    private float movementForward;
    private float movementSideways;
}