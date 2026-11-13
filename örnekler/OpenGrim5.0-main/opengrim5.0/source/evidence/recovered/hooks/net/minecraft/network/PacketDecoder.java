 
















package net.minecraft.network;

import a.s7;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.mojang.logging.LogUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import java.io.IOException;
import java.util.List;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.fabricmc.fabric.impl.networking.context.PacketContextImpl;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import org.slf4j.Logger;

public class PacketDecoder<T extends PacketListener>
extends ByteToMessageDecoder
implements ProtocolSwapHandler {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final ProtocolInfo<T> protocolInfo;
    private PacketContext packetContext;

    public PacketDecoder(ProtocolInfo<T> protocolInfo) {
        this.protocolInfo = protocolInfo;
    }

    protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {
        this.wrapMethod$zkc000$fabric-networking-api-v1$wrapWithContext(channelHandlerContext, byteBuf, list, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[io.netty.channel.ChannelHandlerContext, io.netty.buffer.ByteBuf, java.util.List]");
            Object[] objectArray2 = objectArray;
            this.decode$mixinextras$wrapped$7((ChannelHandlerContext)objectArray[0], (ByteBuf)objectArray2[1], (List)objectArray2[2]);
            return null;
        });
    }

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

    public void fabric_setPacketContext(PacketContext packetContext) {
        this.packetContext = packetContext;
    }

    private void wrapMethod$zkc000$fabric-networking-api-v1$wrapWithContext(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List list, Operation operation) {
        ScopedValue.where(PacketContextImpl.VALUE, this.packetContext).run(() -> operation.call(new Object[]{channelHandlerContext, byteBuf, list}));
    }

    public void fabric_decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List list) {
        this.decode(channelHandlerContext, byteBuf, list);
    }
}