package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.tealaxdev.china.client.modules.misc.NoPeekModule;
import dev.tealaxdev.china.client.utils.inventory.ChestSearchController;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EditBox.class)
public class EditBoxMixin {
//#if MC_1_21_11
   @ModifyExpressionValue(method = "renderWidget", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;isBordered()Z", ordinal = 0))
//#else
   @ModifyExpressionValue(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;isBordered()Z", ordinal = 0))
//#endif
   public boolean cnclient$hideSearchBoxBorder(boolean original) {
      EditBox editBox = (EditBox)(Object)this;
      return editBox == ChestSearchController.searchBox ? false : original;
   }

   @ModifyExpressionValue(
//#if MC_1_21_11
      method = "renderWidget",
//#else
      method = "extractWidgetRenderState",
//#endif
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/components/EditBox;value:Ljava/lang/String;")
   )
   public String cnclient$obfuscateChatPassword(String original) {
      return NoPeekModule.maskForChat((EditBox)(Object)this, original);
   }

   @ModifyExpressionValue(
//#if MC_1_21_11
      method = "renderWidget",
//#else
      method = "extractWidgetRenderState",
//#endif
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;getValue()Ljava/lang/String;")
   )
   public String cnclient$obfuscateChatPasswordGetValue(String original) {
      return NoPeekModule.maskForChat((EditBox)(Object)this, original);
   }
}

