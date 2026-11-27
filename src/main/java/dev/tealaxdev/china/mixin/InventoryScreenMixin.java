package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.managers.RotationManager;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public class InventoryScreenMixin {

//#if MC_1_21_11
   @Inject(method = "renderEntityInInventoryFollowsMouse", at = @At("HEAD"))
//#else
   @Inject(method = "extractEntityInInventoryFollowsMouse", at = @At("HEAD"))
//#endif
   private static void beginInventoryEntityRender(
//#if MC_1_21_11
      GuiGraphics graphics, int left, int top, int right, int bottom, int size, float verticalOffset, float mouseX, float mouseY, LivingEntity entity, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, int left, int top, int right, int bottom, int size, float verticalOffset, float mouseX, float mouseY, LivingEntity entity, CallbackInfo callback
//#endif
   ) {
      RotationManager.renderingInventory = true;
   }

//#if MC_1_21_11
   @Inject(method = "renderEntityInInventoryFollowsMouse", at = @At("RETURN"))
//#else
   @Inject(method = "extractEntityInInventoryFollowsMouse", at = @At("RETURN"))
//#endif
   private static void endInventoryEntityRender(
//#if MC_1_21_11
      GuiGraphics graphics, int left, int top, int right, int bottom, int size, float verticalOffset, float mouseX, float mouseY, LivingEntity entity, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, int left, int top, int right, int bottom, int size, float verticalOffset, float mouseX, float mouseY, LivingEntity entity, CallbackInfo callback
//#endif
   ) {
      RotationManager.renderingInventory = false;
   }
}

