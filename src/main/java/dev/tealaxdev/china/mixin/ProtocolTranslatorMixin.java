package dev.tealaxdev.china.mixin;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
//#if MC_26_2
//#else
import com.viaversion.viafabricplus.protocoltranslator.ProtocolTranslator;
//#endif
import dev.tealaxdev.china.client.integrations.ProtocolVersionAccess;
import dev.tealaxdev.china.client.integrations.ProtocolCompatibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#if MC_26_2
//#else
import org.spongepowered.asm.mixin.Shadow;
//#endif
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//#if MC_26_2
// ViaFabricPlus 5.x replaced the ProtocolTranslator singleton with the
// ProtocolTranslation API; the implementation is what keeps the target version.
@Pseudo
@Mixin(targets = "com.viaversion.viafabricplus.protocoltranslator.ProtocolTranslationImpl", remap = false)
public class ProtocolTranslatorMixin {
   @Inject(method = "setTargetVersion(Lcom/viaversion/viaversion/api/protocol/version/ProtocolVersion;Z)V", at = @At("HEAD"), remap = false)
   private void syncTargetProtocolVersion(
      ProtocolVersion version, boolean ignoredProtocolFlag, CallbackInfo callback
   ) {
      ProtocolCompatibility.setTargetVersion((ProtocolVersionAccess)version);
   }
}
//#else
@Pseudo
@Mixin(ProtocolTranslator.class)
public class ProtocolTranslatorMixin {
   @Shadow(remap = false)
   private static ProtocolVersion targetVersion;

   @Inject(method = "setTargetVersion(Lcom/viaversion/viaversion/api/protocol/version/ProtocolVersion;Z)V", at = @At("HEAD"), remap = false)
   private static void syncTargetProtocolVersion(
      ProtocolVersion version, boolean ignoredProtocolFlag, CallbackInfo callback
   ) {
      ProtocolCompatibility.setTargetVersion((ProtocolVersionAccess)version);
   }

   @Inject(method = "<clinit>", at = @At("TAIL"))
   private static void initializeTargetProtocolVersion(CallbackInfo callback) {
      ProtocolCompatibility.setTargetVersion((ProtocolVersionAccess)targetVersion);
   }
}
//#endif
