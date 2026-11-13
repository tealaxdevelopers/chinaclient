package me.itsmahir.traceware.api.mixins.system;

import me.itsmahir.traceware.TraceWare;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.Window;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.ByteBuffer;
import java.util.Objects;

@Mixin(Window.class)
public class WindowMixin {

    @Inject(method = "setIcon", at = @At("RETURN"))
    private void onSetIcon(CallbackInfo ci) {
        try {
            NativeImage image = NativeImage.read(Objects.requireNonNull(TraceWare.class.getResourceAsStream("/assets/zen/icon.png")));
            int w = image.getWidth();
            int h = image.getHeight();
            ByteBuffer buffer = MemoryUtil.memAlloc(w * h * 4);
            buffer.asIntBuffer().put(image.copyPixelsAbgr());
            buffer.rewind();
            try (MemoryStack stack = MemoryStack.stackPush()) {
                GLFWImage.Buffer iconBuffer = GLFWImage.malloc(1, stack);
                iconBuffer.position(0).width(w).height(h).pixels(buffer);
                GLFW.glfwSetWindowIcon(((Window)(Object)this).getHandle(), iconBuffer);
            }
            MemoryUtil.memFree(buffer);
            image.close();
        } catch (Exception e) {
            TraceWare.LOGGER.error("Failed to set window icon", e);
        }
    }
}