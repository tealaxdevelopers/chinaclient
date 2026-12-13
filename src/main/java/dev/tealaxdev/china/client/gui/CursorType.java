package dev.tealaxdev.china.client.gui;

import com.mojang.blaze3d.platform.Window;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public enum CursorType {
   STANDARD(() -> GLFW.glfwCreateStandardCursor(GLFW.GLFW_ARROW_CURSOR)),
   POINTER(() -> GLFW.glfwCreateStandardCursor(GLFW.GLFW_HAND_CURSOR)),
   INPUT(() -> GLFW.glfwCreateStandardCursor(GLFW.GLFW_IBEAM_CURSOR));

   private static CursorType currentCursor = STANDARD;
   private final Supplier cursorSupplier;
   private long cursorHandle;

   public long getHandle() {
      long cachedHandle = this.cursorHandle;

      if (cachedHandle == -1L) {
         Long createdHandle = (Long)this.cursorSupplier.get();
         // 0 means glfwCreateStandardCursor failed. Caching it made the failure
         // permanent; leave the sentinel so a later apply() can retry. A null
         // supplier result must not be unboxed: it would throw instead of
         // retrying on a later frame.
         if (createdHandle != null && createdHandle != 0L) {
            this.cursorHandle = createdHandle;
         }
         return createdHandle != null ? createdHandle : 0L;
      }

      return cachedHandle;
   }

   public void apply() {
      if (this != currentCursor) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft == null) {
            return;
         }
         Window window = minecraft.getWindow();
         if (window == null) {
            return;
         }
         long windowHandle = window.handle();
         long newCursorHandle = this.getHandle();
         if (newCursorHandle == 0L) {
            // Creation failed; getHandle() keeps its sentinel and retries on a
            // later frame. Claiming the cursor here would suppress that retry.
            return;
         }
         long targetWindowHandle = windowHandle;
         GLFW.glfwSetCursor(targetWindowHandle, newCursorHandle);
         currentCursor = this;
      }
   }

   CursorType(Supplier cursorSupplier) {

      this.cursorHandle = -1L;
      this.cursorSupplier = cursorSupplier;
   }

}
