package dev.tealaxdev.china.mixin;

import com.mojang.serialization.Codec;
import dev.tealaxdev.china.client.access.OptionValueAccess;
import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(OptionInstance.class)
public class OptionInstanceMixin implements OptionValueAccess {
   @Shadow
   Object value;

   @Override
   public void forceSetValue(Object newValue) {
      this.value = newValue;
   }

//#if MC_1_21_11
   /**
    * CNClient fullbright (AmbienceModule GAMMA, Xray) writes a value far outside
    * the vanilla slider range straight into the option field, bypassing
    * validation and the change callback. The vanilla codec is a range-checked
    * codec ([0.0:1.0] for gamma), so every Options.write() failed with
    * "Error saving option ...: Value 1000.0 outside of range [0.0:1.0]" and
    * dropped that option from options.txt.
    *
    * Use an unbounded codec while the stored value is out of range so the
    * serializer accepts it. The shader reads getValue() directly
    * (LightmapTextureManager.update), so fullbright is unchanged. Keeping the
    * option line in options.txt also stops later option loads from silently
    * resetting gamma, which was one of the triggers for the periodic render
    * state flash on the Vulkan instance.
    */
   @Inject(method = "codec", at = @At("HEAD"), cancellable = true, require = 0)
   private void cnclient$serializeOutOfRangeValue(CallbackInfoReturnable<Codec> callback) {
      Object currentValue = this.value;
      if (currentValue instanceof Double doubleValue
         && (doubleValue < 0.0D || doubleValue > 1.0D)) {
         callback.setReturnValue(Codec.DOUBLE);
      }
   }
//#else
   // 26.1.2 keeps the vanilla codec untouched: its gamma handling does not
   // use the out-of-range override path, and the port branch must stay intact.
//#endif
}
