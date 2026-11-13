package me.itsmahir.traceware.api.events.impl.player;

import lombok.AllArgsConstructor;
import lombok.Getter;
import me.itsmahir.traceware.api.events.Event;
import net.minecraft.entity.player.PlayerEntity;

@Getter @AllArgsConstructor
public class PlayerPopEvent extends Event {

    private final PlayerEntity player;
    private final int pops;
}