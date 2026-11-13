 

















package grim.mixins;

import a.Di;
import a.ER;
import a.FI;
import a.Q0;
import a.YW;
import a.Yo;
import a.dY;
import a.jE;
import a.mZ;
import a.s7;
import a.wJ;
import com.google.common.collect.Queues;
import grim.mixin.Mixin;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.timeout.TimeoutException;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.fabricmc.fabric.impl.networking.PacketCallbackListener;
import net.fabricmc.fabric.impl.networking.PacketListenerExtensions;
import net.fabricmc.fabric.impl.networking.PayloadTypeRegistryImpl;
import net.fabricmc.fabric.impl.networking.VanillaPacketTypes;
import net.fabricmc.fabric.impl.networking.context.PacketContextSetter;
import net.fabricmc.fabric.impl.networking.splitter.FabricPacketMerger;
import net.fabricmc.fabric.impl.networking.splitter.FabricPacketSplitter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.BundlerInfo;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(target = "net.minecraft.network.Connection")
public abstract class ConnectionMixin {
    
    
    
    private void onUnwatchAddon(ProtocolInfo protocolInfo, PacketListener packetListener, CallbackInfo callbackInfo) {
        PacketListener packetListener2 = this.packetListener;
        if (packetListener2 instanceof PacketListenerExtensions) {
            PacketListenerExtensions packetListenerExtensions = (PacketListenerExtensions)packetListener2;
            packetListenerExtensions.getAddon().endSession();
        }
    }

    
    
    private void onDisconnectAddon2(ChannelHandlerContext channelHandlerContext, CallbackInfo callbackInfo) {
        PacketListener packetListener = this.packetListener;
        if (packetListener instanceof PacketListenerExtensions) {
            PacketListenerExtensions packetListenerExtensions = (PacketListenerExtensions)packetListener;
            packetListenerExtensions.getAddon().handleDisconnect();
        }
    }

    
    
    private void onDisconnectAddon2(CallbackInfo callbackInfo) {
        PacketListener packetListener = this.packetListener;
        if (packetListener instanceof PacketListenerExtensions) {
            PacketListenerExtensions packetListenerExtensions = (PacketListenerExtensions)packetListener;
            packetListenerExtensions.getAddon().handleDisconnect();
        }
    }

    
    
    private void onCheckPacket(Packet packet, ChannelFutureListener channelFutureListener, boolean bl, CallbackInfo callbackInfo) {
        if (this.packetListener instanceof PacketCallbackListener) {
            ((PacketCallbackListener)this.packetListener).sent(packet);
        }
    }

    
    
    private void onInitAddedFields(PacketFlow packetFlow, CallbackInfo callbackInfo) {
        this.playChannels = new ConcurrentHashMap();
    }

    
    
    private Object modifyInjectFabricPacketSlitterHandlerOutbound(Object object, ProtocolInfo protocolInfo) {
        object = ((UnconfiguredPipelineHandler.OutboundConfigurationTask)object).andThen(channelHandlerContext -> {
            ChannelHandler channelHandler = channelHandlerContext.pipeline().get("encoder");
            if (channelHandler instanceof PacketContextSetter) {
                PacketContextSetter packetContextSetter = (PacketContextSetter)channelHandler;
                packetContextSetter.fabric_setPacketContext((PacketContext)this.packetContext);
            }
        });
        PayloadTypeRegistryImpl payloadTypeRegistryImpl = PayloadTypeRegistryImpl.get((ProtocolInfo)protocolInfo);
        if (payloadTypeRegistryImpl == null) {
            return object;
        }
        return ((UnconfiguredPipelineHandler.OutboundConfigurationTask)object).andThen(channelHandlerContext -> {
            FabricPacketSplitter fabricPacketSplitter = new FabricPacketSplitter((PacketEncoder)channelHandlerContext.pipeline().get(PacketEncoder.class), payloadTypeRegistryImpl);
            channelHandlerContext.pipeline().addAfter("encoder", "fabric:splitter", (ChannelHandler)fabricPacketSplitter);
        });
    }

    
    
    private Object modifyInjectFabricPacketSlitterHandlerInbound(Object object, ProtocolInfo protocolInfo) {
        object = ((UnconfiguredPipelineHandler.InboundConfigurationTask)object).andThen(channelHandlerContext -> {
            ChannelHandler channelHandler = channelHandlerContext.pipeline().get("decoder");
            if (channelHandler instanceof PacketContextSetter) {
                PacketContextSetter packetContextSetter = (PacketContextSetter)channelHandler;
                packetContextSetter.fabric_setPacketContext((PacketContext)this.packetContext);
            }
        });
        PayloadTypeRegistryImpl payloadTypeRegistryImpl = PayloadTypeRegistryImpl.get((ProtocolInfo)protocolInfo);
        if (payloadTypeRegistryImpl == null) {
            return object;
        }
        return ((UnconfiguredPipelineHandler.InboundConfigurationTask)object).andThen(channelHandlerContext -> {
            FabricPacketMerger fabricPacketMerger = new FabricPacketMerger((PacketDecoder)channelHandlerContext.pipeline().get(PacketDecoder.class), payloadTypeRegistryImpl, VanillaPacketTypes.get((ProtocolInfo)protocolInfo));
            channelHandlerContext.pipeline().addAfter("decoder", "fabric:merger", (ChannelHandler)fabricPacketMerger);
        });
    }

    
    
    private void recovered$init(PacketFlow packetFlow) {
        this.pendingActions = Queues.newConcurrentLinkedQueue();
        this.receiving = packetFlow;
        this.onInitAddedFields(packetFlow, null);
    }

    
    public void send(Packet<?> packet) {
        CancellableEvent event = new CancellableEvent(true);
        dY dY2 = FI.b(packet);
        ClientPacketListener clientPacketListener = Minecraft.getInstance().getConnection();
        YW yW = new YW(dY2, clientPacketListener != null && clientPacketListener.getConnection() == this);
        yW.R();
        ER eR = GrimBridge.n();
        if (!yW.w() && eR != null) {
            eR.V((mZ)dY2);
        }
        Q0 q0 = GrimBridge.D();
        if (!yW.w() && q0 != null) {
            q0.m((mZ)dY2);
        }
        jE jE2 = GrimBridge.P();
        if (!yW.w() && jE2 != null) {
            jE2.W((mZ)dY2);
        }
        wJ wJ2 = GrimBridge.u();
        if (!yW.w() && wJ2 != null) {
            wJ2.E(dY2);
        }
        if (yW.w()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        this.send(packet, null);
    }

    
    private void sendPacket(Packet<?> packet, ChannelFutureListener channelFutureListener, boolean bl) {
        this.onCheckPacket(packet, channelFutureListener, bl, null);
        ++this.sentPackets;
        if (this.channel.eventLoop().inEventLoop()) {
            this.doSendPacket(packet, channelFutureListener, bl);
        } else {
            this.channel.eventLoop().execute(() -> this.doSendPacket(packet, channelFutureListener, bl));
        }
    }

    
    public void setupOutboundProtocol(ProtocolInfo<?> protocolInfo) {
        if (protocolInfo.flow() != this.getSending()) {
            throw new IllegalStateException("Invalid outbound protocol: " + String.valueOf(protocolInfo.id()));
        }
        UnconfiguredPipelineHandler.OutboundConfigurationTask outboundConfigurationTask = UnconfiguredPipelineHandler.setupOutboundProtocol(protocolInfo);
        BundlerInfo bundlerInfo = protocolInfo.bundlerInfo();
        if (bundlerInfo != null) {
            PacketBundleUnpacker packetBundleUnpacker = new PacketBundleUnpacker(bundlerInfo);
            outboundConfigurationTask = outboundConfigurationTask.andThen(channelHandlerContext -> channelHandlerContext.pipeline().addAfter("encoder", "unbundler", (ChannelHandler)packetBundleUnpacker));
        }
        boolean bl = protocolInfo.id() == ConnectionProtocol.LOGIN;
        UnconfiguredPipelineHandler.OutboundConfigurationTask outboundConfigurationTask2 = outboundConfigurationTask.andThen(channelHandlerContext -> {
            this.sendLoginDisconnect = bl;
        });
        Connection.syncAfterConfigurationChange(this.channel.writeAndFlush(this.modifyInjectFabricPacketSlitterHandlerOutbound(outboundConfigurationTask2, protocolInfo)));
    }

    
    public void handleDisconnection() {
        PacketListener packetListener;
        if (this.channel == null || this.channel.isOpen()) {
            return;
        }
        if (this.disconnectionHandled) {
            LOGGER.warn("handleDisconnection() called twice");
            return;
        }
        this.disconnectionHandled = true;
        PacketListener packetListener2 = this.getPacketListener();
        PacketListener packetListener3 = packetListener = packetListener2 != null ? packetListener2 : this.disconnectListener;
        if (packetListener != null) {
            DisconnectionDetails disconnectionDetails = Objects.requireNonNullElseGet(this.getDisconnectionDetails(), () -> new DisconnectionDetails((Component)Component.translatable((String)"multiplayer.disconnect.generic")));
            this.onDisconnectAddon2(null);
            packetListener.onDisconnect(disconnectionDetails);
        }
    }

    
    public <T extends PacketListener> void setupInboundProtocol(ProtocolInfo<T> protocolInfo, T t) {
        this.validateListener(protocolInfo, t);
        if (protocolInfo.flow() != this.getReceiving()) {
            throw new IllegalStateException("Invalid inbound protocol: " + String.valueOf(protocolInfo.id()));
        }
        this.packetListener = t;
        this.disconnectListener = null;
        UnconfiguredPipelineHandler.InboundConfigurationTask inboundConfigurationTask = UnconfiguredPipelineHandler.setupInboundProtocol(protocolInfo);
        BundlerInfo bundlerInfo = protocolInfo.bundlerInfo();
        if (bundlerInfo != null) {
            PacketBundlePacker packetBundlePacker = new PacketBundlePacker(bundlerInfo);
            inboundConfigurationTask = inboundConfigurationTask.andThen(channelHandlerContext -> channelHandlerContext.pipeline().addAfter("decoder", "bundler", (ChannelHandler)packetBundlePacker));
        }
        UnconfiguredPipelineHandler.InboundConfigurationTask inboundConfigurationTask2 = inboundConfigurationTask;
        Connection.syncAfterConfigurationChange(this.channel.writeAndFlush(this.modifyInjectFabricPacketSlitterHandlerInbound(inboundConfigurationTask2, protocolInfo)));
    }

    
    private static <T extends PacketListener> void genericsFtw(Packet<T> packet, PacketListener packetListener) {
        jE jE2;
        Q0 q0;
        CancellableEvent event = new CancellableEvent(true);
        Di di = FI.z(packet, (PacketListener)packetListener);
        Yo yo = new Yo(di);
        yo.R();
        ER eR = GrimBridge.n();
        if (eR != null) {
            eR.b((mZ)di);
        }
        if ((q0 = GrimBridge.D()) != null) {
            q0.o((mZ)di);
        }
        if ((jE2 = GrimBridge.P()) != null) {
            jE2.u((mZ)di);
        }
        if (yo.w()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        packet.handle(packetListener);
    }

    
    public void exceptionCaught(ChannelHandlerContext channelHandlerContext, Throwable throwable) {
        CancellableEvent event = new CancellableEvent(true);
        PacketListener packetListener = this.getPacketListener();
        if (s7.E((PacketListener)packetListener, (Throwable)throwable)) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        if (throwable instanceof SkipPacketException) {
            LOGGER.debug("Skipping packet due to errors", throwable.getCause());
            return;
        }
        boolean bl = !this.handlingFault;
        this.handlingFault = true;
        if (!this.channel.isOpen()) {
            return;
        }
        if (throwable instanceof TimeoutException) {
            LOGGER.debug("Timeout", throwable);
            this.disconnect(Component.translatable((String)"disconnect.timeout"));
        } else {
            MutableComponent mutableComponent = Component.translatable((String)"disconnect.genericReason", (Object[])new Object[]{"Internal Exception: " + String.valueOf(throwable)});
            PacketListener packetListener2 = this.packetListener;
            DisconnectionDetails disconnectionDetails = packetListener2 != null ? packetListener2.createDisconnectionInfo((Component)mutableComponent, throwable) : new DisconnectionDetails((Component)mutableComponent);
            if (bl) {
                LOGGER.debug("Failed to sent packet", throwable);
                if (this.getSending() == PacketFlow.CLIENTBOUND) {
                    ClientboundLoginDisconnectPacket clientboundLoginDisconnectPacket = this.sendLoginDisconnect ? new ClientboundLoginDisconnectPacket((Component)mutableComponent) : new ClientboundDisconnectPacket((Component)mutableComponent);
                    this.send((Packet<?>)clientboundLoginDisconnectPacket, PacketSendListener.thenRun(() -> this.disconnect(disconnectionDetails)));
                } else {
                    this.disconnect(disconnectionDetails);
                }
                this.setReadOnly();
            } else {
                LOGGER.debug("Double fault", throwable);
                this.disconnect(disconnectionDetails);
            }
        }
    }

    
    private void validateListener(ProtocolInfo<?> protocolInfo, PacketListener packetListener) {
        this.onUnwatchAddon(protocolInfo, packetListener, null);
        Objects.requireNonNull(packetListener, "packetListener");
        PacketFlow packetFlow = packetListener.flow();
        if (packetFlow != this.receiving) {
            throw new IllegalStateException("Trying to set listener for wrong side: connection is " + String.valueOf(this.receiving) + ", but listener is " + String.valueOf(packetFlow));
        }
        ConnectionProtocol connectionProtocol = packetListener.protocol();
        if (protocolInfo.id() != connectionProtocol) {
            throw new IllegalStateException("Listener protocol (" + String.valueOf(connectionProtocol) + ") does not match requested one " + String.valueOf(protocolInfo));
        }
    }

    
    public void channelInactive(ChannelHandlerContext channelHandlerContext) {
        this.onDisconnectAddon2(channelHandlerContext, null);
        this.disconnect(Component.translatable((String)"disconnect.endOfStream"));
    }

    
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, Packet<?> packet) {
        if (!this.channel.isOpen()) {
            return;
        }
        PacketListener packetListener = this.packetListener;
        if (packetListener == null) {
            throw new IllegalStateException("Received a packet before the packet listener was initialized");
        }
        if (packetListener.shouldHandleMessage(packet)) {
            try {
                Object local7_4 = null;
                PacketListener packetListener2 = packetListener;
                Packet<?> packet2 = packet;
                try {
                    Object[] objectArray = new Object[]{packet2, packetListener2};
                    Connection.genericsFtw((Packet)objectArray[0], (PacketListener)objectArray[1]);
                }
                catch (ClassCastException classCastException) {
                    if (!s7.t((PacketListener)packetListener2, packet2)) {
                        throw classCastException;
                    }
                }
            }

            catch (RejectedExecutionException rejectedExecutionException) {
                this.disconnect(Component.translatable((String)"multiplayer.disconnect.server_shutdown"));
            }
            catch (ClassCastException classCastException) {
                LOGGER.error("Received {} that couldn't be processed", (Object)packet.getClass(), (Object)classCastException);
                this.disconnect(Component.translatable((String)"multiplayer.disconnect.invalid_packet"));
            }
            ++this.receivedPackets;
        }
    }

}
