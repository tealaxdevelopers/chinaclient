/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.gui.screens;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.mixin.MinecraftAccessor;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class ConfirmGameCloseScreen extends ConfirmScreen {
   public ConfirmGameCloseScreen() {
      super(
         new CloseConfirmationHandler(),
         Component.literal("Confirm Game Close"),
         Component.literal("Are you sure that you want to close minecraft?")
      );
   }

   private static final class CloseConfirmationHandler implements BooleanConsumer, ClientAccess {
      @Override
      public void accept(boolean confirmed) {
         if (!((MinecraftAccessor)ClientAccess.cnclientMinecraft).cnclient$isDisconnecting()) {
            Minecraft client = ClientAccess.cnclientMinecraft;
            client.setScreen(null);
         }

         if (confirmed) {
            Minecraft client = ClientAccess.cnclientMinecraft;
            client.destroy();
         } else {
            Minecraft client = ClientAccess.cnclientMinecraft;
            long windowHandle = (client.getWindow()).handle();
            GLFW.glfwSetWindowShouldClose(windowHandle, false);
         }
      }
   }
}
