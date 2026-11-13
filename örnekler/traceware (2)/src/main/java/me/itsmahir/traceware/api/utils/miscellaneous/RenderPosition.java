package me.itsmahir.traceware.api.utils.miscellaneous;

import lombok.Getter;
import lombok.Setter;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.client.modules.impl.client.RendersModule;
import me.itsmahir.traceware.api.utils.animations.Easing;
import net.minecraft.util.math.BlockPos;

@Setter
@Getter
public class RenderPosition {

    private BlockPos pos;
    private long startTime;

    public RenderPosition(BlockPos pos) {
        this.pos = pos;
        startTime = System.currentTimeMillis();
    }

    @Override
    public boolean equals(Object o) {
        if(o instanceof RenderPosition) return ((RenderPosition) o).pos.equals(this.pos);
        return false;
    }

    public float get() {
        float delta = Easing.toDelta(startTime, TraceWare.MODULE_MANAGER.getModule(RendersModule.class).duration.getValue().intValue());

        if (delta < 0.5f) {
            return Easing.ease(delta * 2.0f, Easing.Method.EASE_OUT_CUBIC);
        } else {
            return Easing.ease((1.0f - delta) * 2.0f, Easing.Method.EASE_IN_CUBIC);
        }
    }
}