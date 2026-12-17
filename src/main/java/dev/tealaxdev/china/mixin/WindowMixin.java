package dev.tealaxdev.china.mixin;

import com.mojang.blaze3d.platform.DisplayData;
//#if MC_1_21_11
import com.mojang.blaze3d.platform.ScreenManager;
//#else
import com.mojang.blaze3d.systems.GpuBackend;
//#endif
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.WindowEventHandler;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Window.class)
public class WindowMixin {
//#if MC_1_21_11
   @Inject(
      method = "<init>",
      at = @At(value = "INVOKE_ASSIGN", target = "Lorg/lwjgl/glfw/GLFW;glfwCreateWindow(IILjava/lang/CharSequence;JJ)J", shift = Shift.BEFORE, remap = false)
   )
   private void configureWindowHints(
      WindowEventHandler eventHandler, ScreenManager screenManager, DisplayData displayData, String preferredFullscreenMode, String title, CallbackInfo callback
   ) {
      // macOS requires a forward-compatible GL context; only force it off
      // elsewhere (openboze WindowMixin keeps the original hint on Mac).
      if (GLFW.glfwGetPlatform() != GLFW.GLFW_PLATFORM_COCOA) {
         GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_FORWARD_COMPAT, GLFW.GLFW_FALSE);
      }
   }
//#else
   @Inject(
      method = "createGlfwWindow(IILjava/lang/String;JLcom/mojang/blaze3d/systems/GpuBackend;)J",
      at = @At(value = "INVOKE_ASSIGN", target = "Lorg/lwjgl/glfw/GLFW;glfwCreateWindow(IILjava/lang/CharSequence;JJ)J", shift = Shift.BEFORE, remap = false)
   )
   private static void configureWindowHints(
      int width, int height, String title, long monitor, GpuBackend backend, CallbackInfoReturnable<Long> callback
   ) {
      // macOS requires a forward-compatible GL context; only force it off
      // elsewhere (openboze WindowMixin keeps the original hint on Mac).
      if (GLFW.glfwGetPlatform() != GLFW.GLFW_PLATFORM_COCOA) {
         GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_FORWARD_COMPAT, GLFW.GLFW_FALSE);
      }
   }
//#endif
}

