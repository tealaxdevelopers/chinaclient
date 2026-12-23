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
      // The embedded SSH gate only forwards to this listener, so enabling the
      // gate implies the listener even when pb.server is left false.
      if ((!PbConfig.get().isServer() && !PbConfig.get().sshServer()) || instance != null) {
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
      } else if (!this.config.noPassword() && this.config.password().length() < 16) {
         dev.tealaxdev.china.client.CNClient.LOGGER.warn(
            "PingBypass: pb.password is shorter than 16 characters - use a long random secret"
         );
      }
      if (!this.config.bindsLoopback()) {
         // SSH architecture: the proxy port is meant to be reached through an
         // SSH local forward. A wildcard bind exposes it to the whole network.
         dev.tealaxdev.china.client.CNClient.LOGGER.warn(
            "PingBypass: pb.ip={} is not loopback - bind 127.0.0.1 and use an SSH tunnel instead",
            this.config.ip()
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
               // Registered before the pipeline setup: if a setup call throws,
               // Netty closes the channel and this listener still releases the
               // session/connection registrations.
               socketChannel.closeFuture().addListener(future -> {
                  session.stopKeepAlive();
                  PbSessionManager.remove(session);
                  PbBridge.unregister(connection);
                  PbBridge.onSessionClosed();
               });

               Connection.configureSerialization(socketChannel.pipeline(), PacketFlow.SERVERBOUND, false, null);
               connection.configurePacketHandler(socketChannel.pipeline());
               connection.setListenerForServerboundHandshake(new PbHandshakeHandler(session));
            }
         });

      try {
         this.channel = bootstrap.bind(this.config.ip(), this.config.port()).sync().channel();
      } catch (InterruptedException interrupted) {
         Thread.currentThread().interrupt();
         throw new IllegalStateException("PingBypass server bind interrupted", interrupted);
      }
      dev.tealaxdev.china.client.CNClient.LOGGER.info(
         "PingBypass server listening on {}:{}", this.config.ip(), this.config.port()
      );
      this.logTunnelHint();
   }

   /**
    * Prints the SSH local forward that reaches this loopback-only port.
    *
    * <p>The proxy never needs a public port: the player forwards a local port
    * over SSH and connects the game client to 127.0.0.1.</p>
    */
   private void logTunnelHint() {
      String host = this.config.sshHost();
      String user = this.config.sshUser();
      // With the embedded gate the SSH port is the gate's own port, not the
      // host sshd's.
      int sshPort = this.config.sshServer() ? this.config.sshServerPort() : this.config.sshPort();
      if (host.isBlank() || user.isBlank()) {
         dev.tealaxdev.china.client.CNClient.LOGGER.info(
            "PingBypass SSH: forward the port yourself, e.g. ssh -N -L 25565:127.0.0.1:{} -p {} <user>@<vds>",
            this.config.port(),
            sshPort
         );
         return;
      }
      dev.tealaxdev.china.client.CNClient.LOGGER.info(
         "PingBypass SSH: ssh -N -L 25565:127.0.0.1:{} -p {} {}@{}",
         this.config.port(),
         sshPort,
         user,
         host
      );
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
