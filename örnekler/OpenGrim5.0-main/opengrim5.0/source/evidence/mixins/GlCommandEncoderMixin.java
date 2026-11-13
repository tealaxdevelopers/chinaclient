 

















package grim.mixins;

import a.ve;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.textures.GpuTexture;
import grim.mixin.Mixin;
import java.nio.ByteBuffer;
import org.lwjgl.opengl.GL33C;

@Mixin(target = "com.mojang.blaze3d.opengl.GlCommandEncoder")
public abstract class GlCommandEncoderMixin {
    
    
    public void writeToTexture(GpuTexture gpuTexture, ByteBuffer byteBuffer, int n, int n2, int n3, int n4, int n5, int n6) {
        int n7;
        if ((gpuTexture.usage() & 0x10) != 0) {
            n7 = GlConst.CUBEMAP_TARGETS[n2 % 6];
            GL33C.glBindTexture((int)34067, (int)((GlTexture)gpuTexture).id);
        } else {
            n7 = 3553;
            GlStateManager._bindTexture((int)((GlTexture)gpuTexture).id);
        }
        GlStateManager._pixelStore((int)3314, (int)n5);
        GlStateManager._pixelStore((int)3316, (int)0);
        GlStateManager._pixelStore((int)3315, (int)0);
        GpuFormat gpuFormat = gpuTexture.getFormat();
        GlStateManager._pixelStore((int)3317, (int)ve.g((GpuFormat)gpuFormat));
        GlStateManager._texSubImage2D((int)n7, (int)n, (int)n3, (int)n4, (int)n5, (int)n6, (int)GlConst.toGlExternalId((GpuFormat)gpuTexture.getFormat()), (int)5121, (ByteBuffer)byteBuffer);
    }

}
