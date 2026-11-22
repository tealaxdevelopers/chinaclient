package dev.tealaxdev.china.client.commands;

import com.mojang.brigadier.arguments.ArgumentType;

public interface ReifiedArgumentType extends ArgumentType {
   Class getReifiedType();
}
