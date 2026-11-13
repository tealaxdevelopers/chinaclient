package me.itsmahir.traceware.api.managers;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.TriState;
import org.joml.Matrix4fStack;

import static net.minecraft.client.render.RenderPhase.*;
import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL11C.GL_POLYGON_OFFSET_FILL;
import static org.lwjgl.opengl.GL11C.glDisable;
import static org.lwjgl.opengl.GL11C.glEnable;
import static org.lwjgl.opengl.GL11C.glPolygonOffset;

public final class RenderLayerManager {

    public static final RenderPhase.Layering TO_FRONT = new RenderPhase.Layering("view_offset_z_layering_forward", () -> {
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        RenderSystem.getProjectionType().apply(matrix4fStack, -1.0F);
        glEnable(GL_POLYGON_OFFSET_FILL);
        glPolygonOffset(1.0f, -Float.MAX_VALUE);
    }, () -> {
        glPolygonOffset(1.0f, Float.MAX_VALUE);
        glDisable(GL_POLYGON_OFFSET_FILL);
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.popMatrix();
    });

    public static RenderLayer getRenderLayer(Identifier tex, boolean affectsOutline, float alpha) {
        boolean translucent = alpha < 1.0f;
        var params = RenderLayer.MultiPhaseParameters.builder()
                .program(translucent ? RenderPhase.ENTITY_TRANSLUCENT_PROGRAM : RenderPhase.ENTITY_CUTOUT_PROGRAM)
                .texture(new RenderPhase.Texture(tex, TriState.DEFAULT, false))
                .lightmap(RenderLayer.ENABLE_LIGHTMAP)
                .transparency(translucent ? TRANSLUCENT_TRANSPARENCY : NO_TRANSPARENCY)
                .layering(TO_FRONT)
                .overlay(RenderLayer.ENABLE_OVERLAY_COLOR)
                .build(true);

        return RenderLayer.of("zen_entity",
                VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL,
                VertexFormat.DrawMode.QUADS, 1536, true, true, params);
    }
}