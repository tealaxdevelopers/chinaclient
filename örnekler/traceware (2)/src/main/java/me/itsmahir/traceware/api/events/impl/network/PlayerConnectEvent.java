package me.itsmahir.traceware.api.events.impl.network;

import lombok.AllArgsConstructor;
import lombok.Getter;
import me.itsmahir.traceware.api.events.Event;

import java.util.UUID;

@AllArgsConstructor @Getter
public class PlayerConnectEvent extends Event {
    private final UUID id;
}