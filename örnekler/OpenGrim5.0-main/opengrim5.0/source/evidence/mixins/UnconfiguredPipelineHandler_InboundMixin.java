 

















package grim.mixins;

import grim.mixin.Mixin;
import grim.modules.client.AntiPacketKick;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.DecoderException;
import io.netty.util.ReferenceCountUtil;
import net.minecraft.network.protocol.Packet;

@Mixin(target = "net.minecraft.network.UnconfiguredPipelineHandler$Inbound")
public abstract class UnconfiguredPipelineHandler_InboundMixin {
    
    
    public void channelRead(ChannelHandlerContext channelHandlerContext, Object object) {
        CancellableEvent event = new CancellableEvent(true);
        if (GrimBridge.e(AntiPacketKick.class) && (object instanceof ByteBuf || object instanceof Packet)) {
            ReferenceCountUtil.release((Object)object);
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        if (object instanceof ByteBuf || object instanceof Packet) {
            ReferenceCountUtil.release((Object)object);
            throw new DecoderException("Pipeline has no inbound protocol configured, can't process packet " + String.valueOf(object));
        }
        channelHandlerContext.fireChannelRead(object);
    }

}
