 

















package grim.mixins;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import grim.mixin.Mixin;
import java.nio.ByteBuffer;
import net.minecraft.util.Mth;
import org.slf4j.Logger;

@Mixin(target = "net.minecraft.client.renderer.DynamicUniformStorage")
public abstract class DynamicUniformStorageMixin<T extends DynamicUniform> {
    
    
    public GpuBufferSlice writeUniform(T t) {
        int n;
        if (this.lastUniform != null && this.lastUniform.equals(t)) {
            return this.ringBuffer.currentBuffer().slice((long)((this.nextBlock - 1) * this.blockSize), (long)this.blockSize);
        }
        if (this.nextBlock >= this.capacity) {
            n = this.capacity * 2;
            Object[] objectArray = new Object[]{this.label, this.capacity, n};
            String string = "Resizing {}, capacity limit of {} reached during a single frame. New capacity will be {}.";
            Logger logger = LOGGER;
            HookBridge.h(logger, string, objectArray, this.label);
            this.resizeBuffers(n);
        }
        n = this.nextBlock * this.blockSize;
        try (GpuBufferSlice.MappedView mappedView = this.ringBuffer.currentBuffer().slice((long)n, (long)this.blockSize).map(false, true);){
            t.write(mappedView.data());
        }
        ++this.nextBlock;
        this.lastUniform = t;
        return this.ringBuffer.currentBuffer().slice((long)n, (long)this.blockSize);
    }

    
    public GpuBufferSlice[] writeUniforms(T[] TArray) {
        int n;
        if (TArray.length == 0) {
            return new GpuBufferSlice[0];
        }
        if (this.nextBlock + TArray.length > this.capacity) {
            n = Mth.smallestEncompassingPowerOfTwo((int)Math.max(this.capacity + 1, TArray.length));
            Object[] objectArray = new Object[]{this.label, this.capacity, n};
            String string = "Resizing {}, capacity limit of {} reached during a single frame. New capacity will be {}.";
            Logger logger = LOGGER;
            HookBridge.h(logger, string, objectArray, this.label);
            this.resizeBuffers(n);
        }
        n = this.nextBlock * this.blockSize;
        GpuBufferSlice[] gpuBufferSliceArray = new GpuBufferSlice[TArray.length];
        try (GpuBufferSlice.MappedView mappedView = this.ringBuffer.currentBuffer().slice((long)n, (long)(TArray.length * this.blockSize)).map(false, true);){
            ByteBuffer byteBuffer = mappedView.data();
            for (int i = 0; i < TArray.length; ++i) {
                T t = TArray[i];
                gpuBufferSliceArray[i] = this.ringBuffer.currentBuffer().slice((long)(n + i * this.blockSize), (long)this.blockSize);
                byteBuffer.position(i * this.blockSize);
                t.write(byteBuffer);
            }
        }
        this.nextBlock += TArray.length;
        this.lastUniform = TArray[TArray.length - 1];
        return gpuBufferSliceArray;
    }

}
