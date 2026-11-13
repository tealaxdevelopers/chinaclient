 

















package grim.mixins;

import a.s7;
import grim.mixin.Mixin;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import java.io.IOException;
import java.util.List;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.util.profiling.jfr.JvmProfiler;

@Mixin(target = "net.minecraft.network.PacketDecoder")
public abstract class PacketDecoderMixin<T extends PacketListener> {
    
    
    private void decode$mixinextras$wrapped$7(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List list) {
        Packet packet;
        int n = byteBuf.readableBytes();
        try {
            Object object;
            Object local9_5 = null;
            ByteBuf byteBuf2 = byteBuf;
            StreamCodec streamCodec = this.protocolInfo.codec();
            ByteBuf byteBuf3 = byteBuf2;
            try {
                Object[] objectArray = new Object[]{streamCodec, byteBuf2};
                Object object2 = ((StreamCodec)objectArray[0]).decode(objectArray[1]);
                s7.L(this.protocolInfo, (ByteBuf)byteBuf3);
                object = object2;
            }
            catch (RuntimeException runtimeException) {
                throw s7.L(this.protocolInfo, (ByteBuf)byteBuf3, (RuntimeException)runtimeException);
            }
            packet = (Packet)object;
        }
        catch (Exception exception) {
            if (exception instanceof SkipPacketException) {
                byteBuf.skipBytes(byteBuf.readableBytes());
            }
            throw exception;
        }
        PacketType packetType = packet.type();
        JvmProfiler.INSTANCE.onPacketReceived(this.protocolInfo.id(), packetType, channelHandlerContext.channel().remoteAddress(), n);
        if (byteBuf.readableBytes() > 0) {
            throw new IOException("Packet " + this.protocolInfo.id().id() + "/" + String.valueOf(packetType) + " (" + packet.getClass().getSimpleName() + ") was larger than I expected, found " + byteBuf.readableBytes() + " bytes extra whilst reading packet " + String.valueOf(packetType));
        }
        list.add(packet);
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug(Connection.PACKET_RECEIVED_MARKER, " IN: [{}:{}] {} -> {} bytes", new Object[]{this.protocolInfo.id().id(), packetType, packet.getClass().getName(), n});
        }
        ProtocolSwapHandler.handleInboundTerminalPacket((ChannelHandlerContext)channelHandlerContext, (Packet)packet);
    }

}
