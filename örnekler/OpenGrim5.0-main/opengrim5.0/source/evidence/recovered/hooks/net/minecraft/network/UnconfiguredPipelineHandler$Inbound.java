 
















package net.minecraft.network;

import a._P;
import a.xB;
import b.b;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.handler.codec.DecoderException;
import io.netty.util.ReferenceCountUtil;
import net.minecraft.network.protocol.Packet;

public class UnconfiguredPipelineHandler$Inbound
extends ChannelDuplexHandler {
    public void write(ChannelHandlerContext channelHandlerContext, Object object, ChannelPromise channelPromise) throws Exception {
        if (object instanceof UnconfiguredPipelineHandler$InboundConfigurationTask) {
            UnconfiguredPipelineHandler$InboundConfigurationTask inboundConfigurationTask = (UnconfiguredPipelineHandler$InboundConfigurationTask)object;
            try {
                inboundConfigurationTask.run(channelHandlerContext);
            }
            finally {
                ReferenceCountUtil.release((Object)object);
            }
            channelPromise.setSuccess();
        } else {
            channelHandlerContext.write(object, channelPromise);
        }
    }

    public void channelRead(ChannelHandlerContext channelHandlerContext, Object object) {
        b b2 = new b(true);
        if (_P.e(xB.class) && (object instanceof ByteBuf || object instanceof Packet)) {
            ReferenceCountUtil.release((Object)object);
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        if (object instanceof ByteBuf || object instanceof Packet) {
            ReferenceCountUtil.release((Object)object);
            throw new DecoderException("Pipeline has no inbound protocol configured, can't process packet " + String.valueOf(object));
        }
        channelHandlerContext.fireChannelRead(object);
    }
}
