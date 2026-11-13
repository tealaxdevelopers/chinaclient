package me.itsmahir.traceware.api.utils.mixins;

import net.minecraft.client.render.RenderLayer;

public interface IMultiPhase {

    RenderLayer.MultiPhaseParameters zen$getParameters();
}