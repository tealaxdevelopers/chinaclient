package dev.tealaxdev.china.client.gui.screens;

import dev.tealaxdev.china.client.ClientAccess;
//#if MC_26_2
import dev.tealaxdev.china.mixin.GuiAccessor;
//#else
import dev.tealaxdev.china.mixin.MinecraftAccessor;
//#endif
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
         // 26.2 moved clientLevelTeardownInProgress from Minecraft onto Gui.
//#if MC_26_2
         if (!((GuiAccessor)ClientAccess.mc().gui).cnclient$isClientLevelTeardownInProgress()) {
//#else
         if (!((MinecraftAccessor)ClientAccess.mc()).cnclient$isDisconnecting()) {
//#endif
            Minecraft client = ClientAccess.mc();
            client.setScreen(null);
         }

         if (confirmed) {
            Minecraft client = ClientAccess.mc();
            //#if MC_26_2
            client.close();
            //#else
            client.destroy();
            //#endif
         } else {
            Minecraft client = ClientAccess.mc();
            long windowHandle = (client.getWindow()).handle();
            GLFW.glfwSetWindowShouldClose(windowHandle, false);
         }
      }
   }
}
