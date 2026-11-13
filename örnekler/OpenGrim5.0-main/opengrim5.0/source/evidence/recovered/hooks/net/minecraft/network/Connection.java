 
















package net.minecraft.network;

import a.Di;
import a.ER;
import a.FI;
import a.Q0;
import a.V3;
import a.YW;
import a.Yo;
import a._P;
import a.dY;
import a.jE;
import a.mZ;
import a.s7;
import a.wJ;
import b.b;
import com.google.common.collect.Queues;
import com.mojang.logging.LogUtils;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandler;
import io.netty.channel.ChannelOutboundHandler;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.local.LocalChannel;
import io.netty.channel.local.LocalServerChannel;
import io.netty.handler.flow.FlowControlHandler;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.TimeoutException;
import io.netty.util.concurrent.GenericFutureListener;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.channels.ClosedChannelException;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Consumer;
import javax.crypto.Cipher;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.fabricmc.fabric.impl.networking.PacketCallbackListener;
import net.fabricmc.fabric.impl.networking.PacketListenerExtensions;
import net.fabricmc.fabric.impl.networking.PayloadTypeRegistryImpl;
import net.fabricmc.fabric.impl.networking.VanillaPacketTypes;
import net.fabricmc.fabric.impl.networking.context.PacketContextImpl;
import net.fabricmc.fabric.impl.networking.context.PacketContextSetter;
import net.fabricmc.fabric.impl.networking.splitter.FabricPacketMerger;
import net.fabricmc.fabric.impl.networking.splitter.FabricPacketSplitter;
import net.minecraft.SharedConstants;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.BundlerInfo;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.handshake.ClientIntent;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.network.protocol.handshake.HandshakeProtocols;
import net.minecraft.network.protocol.handshake.ServerHandshakePacketListener;
import net.minecraft.network.protocol.login.ClientLoginPacketListener;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import net.minecraft.network.protocol.login.LoginProtocols;
import net.minecraft.network.protocol.status.ClientStatusPacketListener;
import net.minecraft.network.protocol.status.StatusProtocols;
import net.minecraft.server.RunningOnDifferentThreadException;
import net.minecraft.server.network.EventLoopGroupHolder;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.util.debugchart.LocalSampleLogger;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class Connection
extends SimpleChannelInboundHandler<Packet<?>> {
    private static final float AVERAGE_PACKETS_SMOOTHING = 0.75f;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Marker ROOT_MARKER = MarkerFactory.getMarker((String)"NETWORK");
    public static final Marker PACKET_MARKER = (Marker)Util.make((Object)MarkerFactory.getMarker((String)"NETWORK_PACKETS"), marker -> marker.add(ROOT_MARKER));
    public static final Marker PACKET_RECEIVED_MARKER = (Marker)Util.make((Object)MarkerFactory.getMarker((String)"PACKET_RECEIVED"), marker -> marker.add(PACKET_MARKER));
    public static final Marker PACKET_SENT_MARKER = (Marker)Util.make((Object)MarkerFactory.getMarker((String)"PACKET_SENT"), marker -> marker.add(PACKET_MARKER));
    private static final ProtocolInfo<ServerHandshakePacketListener> INITIAL_PROTOCOL = HandshakeProtocols.SERVERBOUND;
    private final PacketFlow receiving;
    private volatile boolean sendLoginDisconnect = true;
    private final Queue<Consumer<Connection>> pendingActions;
    public Channel channel;
    private SocketAddress address;
    private volatile PacketListener disconnectListener;
    private volatile PacketListener packetListener;
    private DisconnectionDetails disconnectionDetails;
    private boolean disconnectionHandled;
    private int receivedPackets;
    private int sentPackets;
    private float averageReceivedPackets;
    private float averageSentPackets;
    private int tickCount;
    private boolean handlingFault;
    private volatile DisconnectionDetails delayedDisconnect;
    private BandwidthDebugMonitor bandwidthDebugMonitor;
    private UUID intendedProfileId;
    private Map playChannels;
    private final PacketContextImpl packetContext = new PacketContextImpl(this);
    private Set syncedRecipeSerializers = Set.of();

    public Connection(PacketFlow packetFlow) {
        this.pendingActions = Queues.newConcurrentLinkedQueue();
        this.receiving = packetFlow;
        this.handler$zjn000$fabric-networking-api-v1$initAddedFields(packetFlow, null);
    }

    private void flush() {
        if (this.channel.eventLoop().inEventLoop()) {
            this.channel.flush();
        } else {
            this.channel.eventLoop().execute(() -> this.channel.flush());
        }
    }

    public void setReadOnly() {
        if (this.channel != null) {
            this.channel.config().setAutoRead(false);
        }
    }

    public static ChannelFuture connect(InetSocketAddress inetSocketAddress, EventLoopGroupHolder eventLoopGroupHolder, Connection connection) {
        return ((Bootstrap)((Bootstrap)((Bootstrap)new Bootstrap().group(eventLoopGroupHolder.eventLoopGroup())).handler((ChannelHandler)new  )).channel(eventLoopGroupHolder.channelCls())).connect(inetSocketAddress.getAddress(), inetSocketAddress.getPort());
    }

    public boolean isConnected() {
        return this.channel != null && this.channel.isOpen();
    }

    public SocketAddress getRemoteAddress() {
        return this.address;
    }

    public void tick() {
        this.flushQueue();
        PacketListener packetListener = this.packetListener;
        if (packetListener instanceof TickablePacketListener) {
            TickablePacketListener tickablePacketListener = (TickablePacketListener)packetListener;
            tickablePacketListener.tick();
        }
        if (!this.isConnected() && !this.disconnectionHandled) {
            this.handleDisconnection();
        }
        if (this.channel != null) {
            this.channel.flush();
        }
        if (this.tickCount++ % 20 == 0) {
            this.tickSecond();
        }
        if (this.bandwidthDebugMonitor != null) {
            this.bandwidthDebugMonitor.tick();
        }
    }

    public void send(Packet<?> packet, ChannelFutureListener channelFutureListener) {
        this.send(packet, channelFutureListener, true);
    }

    public void send(Packet<?> packet) {
        b b2 = new b(true);
        dY dY2 = FI.b(packet);
        ClientPacketListener clientPacketListener = V3.p.getConnection();
        YW yW = new YW(dY2, clientPacketListener != null && clientPacketListener.getConnection() == this);
        yW.R();
        ER eR = _P.n();
        if (!yW.w() && eR != null) {
            eR.V((mZ)dY2);
        }
        Q0 q0 = _P.D();
        if (!yW.w() && q0 != null) {
            q0.m((mZ)dY2);
        }
        jE jE2 = _P.P();
        if (!yW.w() && jE2 != null) {
            jE2.W((mZ)dY2);
        }
        wJ wJ2 = _P.u();
        if (!yW.w() && wJ2 != null) {
            wJ2.E(dY2);
        }
        if (yW.w()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        this.send(packet, null);
    }

    public void send(Packet<?> packet, ChannelFutureListener channelFutureListener, boolean bl) {
        if (this.isConnected()) {
            this.flushQueue();
            this.sendPacket(packet, channelFutureListener, bl);
        } else {
            this.pendingActions.add(connection -> connection.sendPacket(packet, channelFutureListener, bl));
        }
    }

    
    private void handler$zjn000$fabric-networking-api-v1$unwatchAddon(ProtocolInfo protocolInfo, PacketListener packetListener, CallbackInfo callbackInfo) {
        PacketListener packetListener2 = this.packetListener;
        if (packetListener2 instanceof PacketListenerExtensions) {
            PacketListenerExtensions packetListenerExtensions = (PacketListenerExtensions)packetListener2;
            packetListenerExtensions.getAddon().endSession();
        }
    }

    
    private void handler$zjn000$fabric-networking-api-v1$disconnectAddon(ChannelHandlerContext channelHandlerContext, CallbackInfo callbackInfo) {
        PacketListener packetListener = this.packetListener;
        if (packetListener instanceof PacketListenerExtensions) {
            PacketListenerExtensions packetListenerExtensions = (PacketListenerExtensions)packetListener;
            packetListenerExtensions.getAddon().handleDisconnect();
        }
    }

    
    private void handler$zjn000$fabric-networking-api-v1$disconnectAddon(CallbackInfo callbackInfo) {
        PacketListener packetListener = this.packetListener;
        if (packetListener instanceof PacketListenerExtensions) {
            PacketListenerExtensions packetListenerExtensions = (PacketListenerExtensions)packetListener;
            packetListenerExtensions.getAddon().handleDisconnect();
        }
    }

    
    private void handler$zjn000$fabric-networking-api-v1$checkPacket(Packet packet, ChannelFutureListener channelFutureListener, boolean bl, CallbackInfo callbackInfo) {
        if (this.packetListener instanceof PacketCallbackListener) {
            ((PacketCallbackListener)this.packetListener).sent(packet);
        }
    }

    
    private void handler$zjn000$fabric-networking-api-v1$initAddedFields(PacketFlow packetFlow, CallbackInfo callbackInfo) {
        this.playChannels = new ConcurrentHashMap();
    }

    public void setListenerForServerboundHandshake(PacketListener packetListener) {
        if (this.packetListener != null) {
            throw new IllegalStateException("Listener already set");
        }
        if (this.receiving != PacketFlow.SERVERBOUND || packetListener.flow() != PacketFlow.SERVERBOUND || packetListener.protocol() != INITIAL_PROTOCOL.id()) {
            throw new IllegalStateException("Invalid initial listener");
        }
        this.packetListener = packetListener;
    }

    public void initiateServerboundStatusConnection(String string, int n, ClientStatusPacketListener clientStatusPacketListener) {
        this.initiateServerboundConnection(string, n, StatusProtocols.SERVERBOUND, StatusProtocols.CLIENTBOUND, clientStatusPacketListener, ClientIntent.STATUS);
    }

    private <S extends ServerboundPacketListener, C extends ClientboundPacketListener> void initiateServerboundConnection(String string, int n, ProtocolInfo<S> protocolInfo, ProtocolInfo<C> protocolInfo2, C c, ClientIntent clientIntent) {
        if (protocolInfo.id() != protocolInfo2.id()) {
            throw new IllegalStateException("Mismatched initial protocols");
        }
        this.disconnectListener = c;
        this.runOnceConnected(connection -> {
            this.setupInboundProtocol((ProtocolInfo)protocolInfo2, (PacketListener)c);
            connection.sendPacket((Packet<?>)new ClientIntentionPacket(SharedConstants.getCurrentVersion().protocolVersion(), string, n, clientIntent), null, true);
            this.setupOutboundProtocol(protocolInfo);
        });
    }

    private static void syncAfterConfigurationChange(ChannelFuture channelFuture) {
        try {
            channelFuture.syncUninterruptibly();
        }
        catch (Exception exception) {
            if (exception instanceof ClosedChannelException) {
                LOGGER.info("Connection closed during protocol change");
                return;
            }
            throw exception;
        }
    }

    public Set fabric_getSyncedRecipeSerializers() {
        return this.syncedRecipeSerializers;
    }

    public Collection fabric_getPendingChannelsNames(ConnectionProtocol connectionProtocol2) {
        return this.playChannels.computeIfAbsent(connectionProtocol2, connectionProtocol -> Collections.newSetFromMap(new ConcurrentHashMap()));
    }

    public void fabric_setSyncedRecipeSerializers(Set set) {
        this.syncedRecipeSerializers = set;
    }

    public void disconnect(Component component) {
        this.disconnect(new DisconnectionDetails(component));
    }

    public void disconnect(DisconnectionDetails disconnectionDetails) {
        if (this.channel == null) {
            this.delayedDisconnect = disconnectionDetails;
        }
        if (this.isConnected()) {
            this.channel.close().awaitUninterruptibly();
            this.disconnectionDetails = disconnectionDetails;
        }
    }

    private void sendPacket(Packet<?> packet, ChannelFutureListener channelFutureListener, boolean bl) {
        this.handler$zjn000$fabric-networking-api-v1$checkPacket(packet, channelFutureListener, bl, null);
        ++this.sentPackets;
        if (this.channel.eventLoop().inEventLoop()) {
            this.doSendPacket(packet, channelFutureListener, bl);
        } else {
            this.channel.eventLoop().execute(() -> this.doSendPacket(packet, channelFutureListener, bl));
        }
    }

    public static Connection connectToLocalServer(SocketAddress socketAddress) {
        Connection connection = new Connection(PacketFlow.CLIENTBOUND);
        ((Bootstrap)((Bootstrap)((Bootstrap)new Bootstrap().group(EventLoopGroupHolder.local().eventLoopGroup())).handler((ChannelHandler)new  )).channel(EventLoopGroupHolder.local().channelCls())).connect(socketAddress).syncUninterruptibly();
        return connection;
    }

    public <S extends ServerboundPacketListener, C extends ClientboundPacketListener> void initiateServerboundPlayConnection(String string, int n, ProtocolInfo<S> protocolInfo, ProtocolInfo<C> protocolInfo2, C c, boolean bl) {
        this.initiateServerboundConnection(string, n, protocolInfo, protocolInfo2, c, bl ? ClientIntent.TRANSFER : ClientIntent.LOGIN);
    }

    public void initiateServerboundPlayConnection(String string, int n, ClientLoginPacketListener clientLoginPacketListener) {
        this.initiateServerboundConnection(string, n, LoginProtocols.SERVERBOUND, LoginProtocols.CLIENTBOUND, clientLoginPacketListener, ClientIntent.LOGIN);
    }

    public PacketContext getPacketContext() {
        return this.packetContext;
    }

    public PacketFlow getSending() {
        return this.receiving.getOpposite();
    }

    protected void tickSecond() {
        this.averageSentPackets = Mth.lerp((float)0.75f, (float)this.sentPackets, (float)this.averageSentPackets);
        this.averageReceivedPackets = Mth.lerp((float)0.75f, (float)this.receivedPackets, (float)this.averageReceivedPackets);
        this.sentPackets = 0;
        this.receivedPackets = 0;
    }

    private void flushQueue() {
        if (this.channel == null || !this.channel.isOpen()) {
            return;
        }
        Queue<Consumer<Connection>> queue = this.pendingActions;
        synchronized (queue) {
            Consumer<Connection> consumer;
            while ((consumer = this.pendingActions.poll()) != null) {
                consumer.accept(this);
            }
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
        Connection.syncAfterConfigurationChange(this.channel.writeAndFlush(this.modify$zjn000$fabric-networking-api-v1$injectFabricPacketSlitterHandlerOutbound(outboundConfigurationTask2, protocolInfo)));
    }

    public void flushChannel() {
        if (this.isConnected()) {
            this.flush();
        } else {
            this.pendingActions.add(Connection::flush);
        }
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
            this.handler$zjn000$fabric-networking-api-v1$disconnectAddon(null);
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
        Connection.syncAfterConfigurationChange(this.channel.writeAndFlush(this.modify$zjn000$fabric-networking-api-v1$injectFabricPacketSlitterHandlerInbound(inboundConfigurationTask2, protocolInfo)));
    }

    public boolean isMemoryConnection() {
        return this.channel instanceof LocalChannel || this.channel instanceof LocalServerChannel;
    }

    private Object modify$zjn000$fabric-networking-api-v1$injectFabricPacketSlitterHandlerOutbound(Object object, ProtocolInfo protocolInfo) {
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

    private Object modify$zjn000$fabric-networking-api-v1$injectFabricPacketSlitterHandlerInbound(Object object, ProtocolInfo protocolInfo) {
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

    public void setEncryptionKey(Cipher cipher, Cipher cipher2) {
        this.channel.pipeline().addBefore("splitter", "decrypt", (ChannelHandler)new CipherDecoder(cipher));
        this.channel.pipeline().addBefore("prepender", "encrypt", (ChannelHandler)new CipherEncoder(cipher2));
    }

    public static Connection connectToServer(InetSocketAddress inetSocketAddress, EventLoopGroupHolder eventLoopGroupHolder, LocalSampleLogger localSampleLogger) {
        Connection connection = new Connection(PacketFlow.CLIENTBOUND);
        if (localSampleLogger != null) {
            connection.setBandwidthLogger(localSampleLogger);
        }
        ChannelFuture channelFuture = Connection.connect(inetSocketAddress, eventLoopGroupHolder, connection);
        channelFuture.syncUninterruptibly();
        return connection;
    }

    private static String inboundHandlerName(boolean bl) {
        return bl ? "decoder" : "inbound_config";
    }

    public void configurePacketHandler(ChannelPipeline channelPipeline) {
        channelPipeline.addLast("hackfix", (ChannelHandler)new  ).addLast("packet_handler", (ChannelHandler)this);
    }

    public static void configureSerialization(ChannelPipeline channelPipeline, PacketFlow packetFlow, boolean bl, BandwidthDebugMonitor bandwidthDebugMonitor) {
        PacketFlow packetFlow2 = packetFlow.getOpposite();
        boolean bl2 = packetFlow == PacketFlow.SERVERBOUND;
        boolean bl3 = packetFlow2 == PacketFlow.SERVERBOUND;
        channelPipeline.addLast("splitter", (ChannelHandler)Connection.createFrameDecoder(bandwidthDebugMonitor, bl)).addLast(new ChannelHandler[]{new FlowControlHandler()}).addLast(Connection.inboundHandlerName(bl2), bl2 ? new PacketDecoder<ServerHandshakePacketListener>(INITIAL_PROTOCOL) : new UnconfiguredPipelineHandler.Inbound()).addLast("prepender", (ChannelHandler)Connection.createFrameEncoder(bl)).addLast(Connection.outboundHandlerName(bl3), (ChannelHandler)(bl3 ? new PacketEncoder(INITIAL_PROTOCOL) : new UnconfiguredPipelineHandler.Outbound()));
    }

    public void setBandwidthLogger(LocalSampleLogger localSampleLogger) {
        this.bandwidthDebugMonitor = new BandwidthDebugMonitor(localSampleLogger);
    }

    private static <T extends PacketListener> void genericsFtw(Packet<T> packet, PacketListener packetListener) {
        jE jE2;
        Q0 q0;
        b b2 = new b(true);
        Di di = FI.z(packet, (PacketListener)packetListener);
        Yo yo = new Yo(di);
        yo.R();
        ER eR = _P.n();
        if (eR != null) {
            eR.b((mZ)di);
        }
        if ((q0 = _P.D()) != null) {
            q0.o((mZ)di);
        }
        if ((jE2 = _P.P()) != null) {
            jE2.u((mZ)di);
        }
        if (yo.w()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        packet.handle(packetListener);
    }

    public void runOnceConnected(Consumer<Connection> consumer) {
        if (this.isConnected()) {
            this.flushQueue();
            consumer.accept(this);
        } else {
            this.pendingActions.add(consumer);
        }
    }

    private static ChannelInboundHandler createFrameDecoder(BandwidthDebugMonitor bandwidthDebugMonitor, boolean bl) {
        if (!bl) {
            return new Varint21FrameDecoder(bandwidthDebugMonitor);
        }
        if (bandwidthDebugMonitor != null) {
            return new MonitoredLocalFrameDecoder(bandwidthDebugMonitor);
        }
        return new LocalFrameDecoder();
    }

    private static ChannelOutboundHandler createFrameEncoder(boolean bl) {
        return bl ? new LocalFrameEncoder() : new Varint21LengthFieldPrepender();
    }

    public static void configureInMemoryPipeline(ChannelPipeline channelPipeline, PacketFlow packetFlow) {
        Connection.configureSerialization(channelPipeline, packetFlow, true, null);
    }

    public static Connection fromChannel(Channel channel, PacketFlow packetFlow, LocalSampleLogger localSampleLogger) {
        Connection connection = new Connection(packetFlow);
        if (localSampleLogger != null) {
            connection.setBandwidthLogger(localSampleLogger);
        }
        ChannelPipeline channelPipeline = channel.pipeline().addLast("timeout", (ChannelHandler)new ReadTimeoutHandler(30));
        Connection.configureSerialization(channelPipeline, packetFlow, false, connection.bandwidthDebugMonitor);
        connection.configurePacketHandler(channelPipeline);
        EventLoopGroupHolder.local().eventLoopGroup().register(channel).syncUninterruptibly();
        return connection;
    }

    public boolean isConnecting() {
        return this.channel == null;
    }

    public PacketListener getPacketListener() {
        return this.packetListener;
    }

    public DisconnectionDetails getDisconnectionDetails() {
        return this.disconnectionDetails;
    }

    public void exceptionCaught(ChannelHandlerContext channelHandlerContext, Throwable throwable) {
        b b2 = new b(true);
        PacketListener packetListener = this.getPacketListener();
        if (s7.E((PacketListener)packetListener, (Throwable)throwable)) {
            b2.c(true);
        }
        if (b2.a()) {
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
        this.handler$zjn000$fabric-networking-api-v1$unwatchAddon(protocolInfo, packetListener, null);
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

    private void doSendPacket(Packet<?> packet, ChannelFutureListener channelFutureListener, boolean bl) {
        if (channelFutureListener != null) {
            ChannelFuture channelFuture = bl ? this.channel.writeAndFlush(packet) : this.channel.write(packet);
            channelFuture.addListener((GenericFutureListener)channelFutureListener);
        } else if (bl) {
            this.channel.writeAndFlush(packet, this.channel.voidPromise());
        } else {
            this.channel.write(packet, this.channel.voidPromise());
        }
    }

    private static String outboundHandlerName(boolean bl) {
        return bl ? "encoder" : "outbound_config";
    }

    public void channelInactive(ChannelHandlerContext channelHandlerContext) {
        this.handler$zjn000$fabric-networking-api-v1$disconnectAddon(channelHandlerContext, null);
        this.disconnect(Component.translatable((String)"disconnect.endOfStream"));
    }

    public float getAverageReceivedPackets() {
        return this.averageReceivedPackets;
    }

    public PacketFlow getReceiving() {
        return this.receiving;
    }

    public String getLoggableAddress(boolean bl) {
        if (this.address == null) {
            return "local";
        }
        if (bl) {
            return this.address.toString();
        }
        return "IP hidden";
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

    public void channelActive(ChannelHandlerContext channelHandlerContext) throws Exception {
        super.channelActive(channelHandlerContext);
        this.channel = channelHandlerContext.channel();
        this.address = this.channel.remoteAddress();
        if (this.delayedDisconnect != null) {
            this.disconnect(this.delayedDisconnect);
        }
    }

    public UUID getIntendedProfileId() {
        return this.intendedProfileId;
    }

    public void setIntendedProfileId(UUID uUID) {
        this.intendedProfileId = uUID;
    }

    public float getAverageSentPackets() {
        return this.averageSentPackets;
    }

    public void setupCompression(int n, boolean bl) {
        if (n >= 0) {
            CompressionDecoder compressionDecoder;
            ChannelHandler channelHandler = this.channel.pipeline().get("decompress");
            if (channelHandler instanceof CompressionDecoder) {
                compressionDecoder = (CompressionDecoder)channelHandler;
                compressionDecoder.setThreshold(n, bl);
            } else {
                this.channel.pipeline().addAfter("splitter", "decompress", (ChannelHandler)new CompressionDecoder(n, bl));
            }
            channelHandler = this.channel.pipeline().get("compress");
            if (channelHandler instanceof CompressionEncoder) {
                compressionDecoder = (CompressionEncoder)channelHandler;
                compressionDecoder.setThreshold(n);
            } else {
                this.channel.pipeline().addAfter("prepender", "compress", (ChannelHandler)new CompressionEncoder(n));
            }
        } else {
            if (this.channel.pipeline().get("decompress") instanceof CompressionDecoder) {
                this.channel.pipeline().remove("decompress");
            }
            if (this.channel.pipeline().get("compress") instanceof CompressionEncoder) {
                this.channel.pipeline().remove("compress");
            }
        }
    }
}