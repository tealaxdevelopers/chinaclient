package me.itsmahir.traceware.api.events.impl.player;

import lombok.*;
import me.itsmahir.traceware.api.events.Event;

@Getter @Setter @AllArgsConstructor
public class ChatInputEvent extends Event {
    private String message;
}