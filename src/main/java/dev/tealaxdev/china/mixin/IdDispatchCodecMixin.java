/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.misc.NoPacketKickModule;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.codec.IdDispatchCodec;
import net.minecraft.network.codec.StreamCodec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(IdDispatchCodec.class)
public class IdDispatchCodecMixin {
   @WrapOperation(method = "decode", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/codec/StreamCodec;decode(Ljava/lang/Object;)Ljava/lang/Object;"))
   private Object decodeWithPacketKickHandling(
      StreamCodec codec, Object input, Operation original
   ) {
      NoPacketKickModule noPacketKickModule = ClientContext.getModule(NoPacketKickModule.class);
      if (noPacketKickModule == null || !noPacketKickModule.isToggled()) {
         return original.call(codec, input);
      }

      try {
         return original.call(codec, input);
      } catch (DecoderException decoderFailure) {
         noPacketKickModule.logInterceptedException(decoderFailure);
         if (input instanceof ByteBuf buffer) {
            buffer.skipBytes(buffer.readableBytes());
         }

         throw decoderFailure;
      }
   }
}
