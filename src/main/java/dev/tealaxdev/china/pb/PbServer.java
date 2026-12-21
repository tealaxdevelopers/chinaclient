package dev.tealaxdev.china.pb;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.util.concurrent.DefaultThreadFactory;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;

public final class PbServer {
   private static volatile PbServer instance;
   private final PbConfig config = PbConfig.get();
   private EventLoopGroup bossGroup;
   private EventLoopGroup workerGroup;
   private volatile Channel channel;
   // start() and stop() share the instance monitor: a stop() racing the startup
   // (stopIfRunning clears the static field from another thread) must never
   // leave non-daemon Netty pools behind. A stop that wins the race makes the
   // later start a no-op instead of creating pools nobody shuts down.
   private boolean stopped;

   private PbServer() {
   }

   public static synchronized void startIfConfigured() {
      PbConfig.get().load();
      if (!PbConfig.get().isServer() || instance != null) {
         return;
      }
      // Keep a local handle: stopIfRunning() may clear the static field from
      // another thread while this method is still starting the server, and
      // dereferencing the shared field in the catch block would then NPE.
      PbServer server = new PbServer();
      instance = server;
      try {
         server.start();
      } catch (Throwable failure) {
         server.stop();
         instance = null;
         dev.tealaxdev.china.client.CNClient.LOGGER.warn("PingBypass server mode failed to start", failure);
      }
   }

   public static boolean isRunning() {
      PbServer current = instance;
      return current != null && current.channel != null && current.channel.isActive();
   }

   public static PbServer get() {
      return instance;
   }

   private synchronized void start() {
      if (this.stopped) {
         return;
      }
      if (!this.config.noPassword() && this.config.password().isBlank()) {
         dev.tealaxdev.china.client.CNClient.LOGGER.warn(
            "PingBypass: pb.password is empty - every client login will be refused (set pb.password or pb.no.password=true)"
         );
      }
      this.bossGroup = new NioEventLoopGroup(1, new DefaultThreadFactory("pb-boss"));
      this.workerGroup = new NioEventLoopGroup(0, new DefaultThreadFactory("pb-worker"));
      ServerBootstrap bootstrap = new ServerBootstrap();
      bootstrap
         .group(this.bossGroup, this.workerGroup)
         .channel(NioServerSocketChannel.class)
         .childOption(ChannelOption.TCP_NODELAY, true)
         .childHandler(new ChannelInitializer<SocketChannel>() {
            @Override
            protected void initChannel(SocketChannel socketChannel) {
               PbSession session = new PbSession(socketChannel);
               PbSessionManager.add(session);
               PbBridge.register(session.connection());

               Connection connection = session.connection();
               Connection.configureSerialization(socketChannel.pipeline(), PacketFlow.SERVERBOUND, false, null);
               connection.configurePacketHandler(socketChannel.pipeline());
               connection.setListenerForServerboundHandshake(new PbHandshakeHandler(session));

               socketChannel.closeFuture().addListener(future -> {
                  session.stopKeepAlive();
                  PbSessionManager.remove(session);
                  PbBridge.unregister(connection);
                  PbBridge.onSessionClosed();
               });
            }
         });

      try {
         this.channel = bootstrap.bind(this.config.ip(), this.config.port()).sync().channel();
      } catch (InterruptedException interrupted) {
         Thread.currentThread().interrupt();
         throw new IllegalStateException("PingBypass server bind interrupted", interrupted);
      }
   }

   public synchronized void stop() {
      this.stopped = true;
      if (this.channel != null) {
         this.channel.close();
      }
      if (this.bossGroup != null) {
         this.bossGroup.shutdownGracefully();
      }
      if (this.workerGroup != null) {
         this.workerGroup.shutdownGracefully();
      }
   }

   /**
    * Closes the server thread pools. Netty threads are non-daemon, so without
    * this the JVM stays alive after the game window closes.
    */
   public static void stopIfRunning() {
      PbServer current = instance;
      if (current != null) {
         instance = null;
         current.stop();
      }
   }
}
