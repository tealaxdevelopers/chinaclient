package me.itsmahir.traceware.api.events.impl.render;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import me.itsmahir.traceware.api.events.Event;
import net.minecraft.client.render.VertexConsumerProvider;

@Getter @Setter @AllArgsConstructor
public class RenderHandEvent extends Event {

    private VertexConsumerProvider vertexConsumers;

    public static class Post extends Event {}
}