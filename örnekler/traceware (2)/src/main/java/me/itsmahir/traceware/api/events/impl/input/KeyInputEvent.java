package me.itsmahir.traceware.api.events.impl.input;

import lombok.*;
import me.itsmahir.traceware.api.events.Event;

@EqualsAndHashCode(callSuper = true) @Data
public class KeyInputEvent extends Event {
    private final int key, modifiers;
}