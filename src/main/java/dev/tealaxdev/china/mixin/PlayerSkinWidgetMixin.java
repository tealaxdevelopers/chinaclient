//#if MC_1_21_8
// MainMenuScreen is a stub here, so there is no skin widget to pose.
package dev.tealaxdev.china.mixin;
//#else
package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.gui.screens.MainMenuScreen.AccountSkinWidget;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.model.player.PlayerModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(PlayerSkinWidget.class)
public abstract class PlayerSkinWidgetMixin {
//#if MC_26_2
   @ModifyArg(
      method = "extractWidgetRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;skin(Lnet/minecraft/client/model/Model$Simple;Lnet/minecraft/resources/Identifier;FFFFIIII)V"
      ),
      index = 0
   )
   private net.minecraft.client.model.Model.Simple cnclient$headTracking(net.minecraft.client.model.Model.Simple model) {
      if ((Object)this instanceof AccountSkinWidget widget) {
         widget.applyHeadPose(model);
      }
      return model;
   }
//#else
   @ModifyArg(
//#if MC_1_21_11
      method = "renderWidget",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphics;submitSkinRenderState(Lnet/minecraft/client/model/player/PlayerModel;Lnet/minecraft/resources/Identifier;FFFFIIII)V"
      ),
//#else
      method = "extractWidgetRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;skin(Lnet/minecraft/client/model/player/PlayerModel;Lnet/minecraft/resources/Identifier;FFFFIIII)V"
      ),
//#endif
      index = 0
   )
   private PlayerModel cnclient$headTracking(PlayerModel model) {
      if ((Object)this instanceof AccountSkinWidget widget) {
         widget.applyHeadPose(model);
      }
      return model;
   }
//#endif
}
//#endif
