 
















package net.minecraft.client.renderer;

import a.Li;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import org.slf4j.Logger;

public class DynamicUniformStorage<T extends DynamicUniform>
implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final List<MappableRingBuffer> oldBuffers = new ArrayList<MappableRingBuffer>();
    private final int blockSize;
    private MappableRingBuffer ringBuffer;
    private int nextBlock;
    private int capacity;
    private T lastUniform;
    private final String label;

    public DynamicUniformStorage(String string, int n, int n2) {
        GpuDevice gpuDevice = RenderSystem.getDevice();
        this.blockSize = Mth.roundToward((int)n, (int)gpuDevice.getDeviceInfo().limits().minUniformOffsetAlignment());
        this.capacity = Mth.smallestEncompassingPowerOfTwo((int)n2);
        this.nextBlock = 0;
        this.ringBuffer = new MappableRingBuffer(() -> string + " x" + this.blockSize, 130, this.blockSize * this.capacity);
        this.label = string;
    }

    @Override
    public void close() {
        for (MappableRingBuffer mappableRingBuffer : this.oldBuffers) {
            mappableRingBuffer.close();
        }
        this.ringBuffer.close();
    }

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
            Li.h(logger, string, objectArray, this.label);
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
            Li.h(logger, string, objectArray, this.label);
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

    private void resizeBuffers(int n) {
        this.capacity = n;
        this.nextBlock = 0;
        this.lastUniform = null;
        this.oldBuffers.add(this.ringBuffer);
        this.ringBuffer = new MappableRingBuffer(() -> this.label + " x" + this.blockSize, 130, this.blockSize * this.capacity);
    }

    public void endFrame() {
        this.nextBlock = 0;
        this.lastUniform = null;
        this.ringBuffer.rotate();
        if (!this.oldBuffers.isEmpty()) {
            for (MappableRingBuffer mappableRingBuffer : this.oldBuffers) {
                mappableRingBuffer.close();
            }
            this.oldBuffers.clear();
        }
    }
}
