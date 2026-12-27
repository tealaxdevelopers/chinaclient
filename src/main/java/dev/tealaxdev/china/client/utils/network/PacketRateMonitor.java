package dev.tealaxdev.china.client.utils.network;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.modules.misc.PacketMonitorModule;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;

/**
 * Counts outgoing packets by type in one second buckets while the
 * PacketMonitor module is on, so a server side "too many packets" kick can be
 * traced back to what the client actually sent. Only packet names and counts
 * are written; packets are never delayed or cancelled.
 */
public final class PacketRateMonitor {
   private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
   private static final Deque<Bucket> history = new ArrayDeque<>();
   /** File writes stay off the network thread. */
   private static final ExecutorService writer = Executors.newSingleThreadExecutor(task -> {
      Thread thread = new Thread(task, "cnclient-packet-monitor");
      thread.setDaemon(true);
      return thread;
   });
   private static volatile PacketMonitorModule module;

   private PacketRateMonitor() {
   }

   public static void bind(PacketMonitorModule owner) {
      module = owner;
   }

   public static synchronized void reset() {
      history.clear();
   }

   public static synchronized void record(Packet<?> packet) {
      PacketMonitorModule owner = module;
      if (owner == null || !owner.isToggled()) {
         return;
      }
      long second = System.currentTimeMillis() / 1000L;
      Bucket bucket = history.peekLast();
      if (bucket == null || bucket.second != second) {
         // The previous second is complete now.
         if (bucket != null && bucket.total >= owner.levelSetting.getValue()) {
            append(owner, List.of(bucket.describe()));
         }
         bucket = new Bucket(second);
         history.addLast(bucket);
         while (history.size() > owner.historySetting.getValue()) {
            history.removeFirst();
         }
      }
      String name = String.valueOf(packet.type().id());
      // Break, offhand swap and drop share one packet type; the action tells them apart.
      if (packet instanceof ServerboundPlayerActionPacket action) {
         name += "[" + action.getAction() + "]";
      }
      bucket.counts.merge(name, 1, Integer::sum);
      bucket.total++;
   }

   /** Writes what was sent before the connection closed, then starts over. */
   public static synchronized void dumpOnDisconnect(String reason) {
      PacketMonitorModule owner = module;
      if (owner == null || !owner.isToggled() || history.isEmpty()) {
         history.clear();
         return;
      }
      List<String> lines = new ArrayList<>();
      lines.add("=== DISCONNECT " + LocalDateTime.now().format(TIME) + " reason: " + reason);
      for (Bucket bucket : history) {
         lines.add(bucket.describe());
      }
      lines.add("=== END");
      append(owner, lines);
      history.clear();
   }

   private static void append(PacketMonitorModule owner, List<String> lines) {
      String configured = owner.fileSetting.getValue().trim();
      String file = configured.isEmpty() ? PacketMonitorModule.DEFAULT_FILE : configured;
      writer.execute(() -> {
         try {
            // Relative paths are under the game directory; absolute ones are kept.
            Path path = FabricLoader.getInstance().getGameDir().resolve(file);
            if (path.getParent() != null) {
               Files.createDirectories(path.getParent());
            }
            Files.write(path, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
         } catch (IOException | RuntimeException failure) {
            ClientAccess.logger.warn("PacketMonitor could not write '{}'", file, failure);
         }
      });
   }

   private static final class Bucket {
      private final long second;
      private final Map<String, Integer> counts = new HashMap<>();
      private int total;

      private Bucket(long second) {
         this.second = second;
      }

      private String describe() {
         String time = LocalDateTime.ofInstant(Instant.ofEpochSecond(this.second), ZoneId.systemDefault()).format(TIME);
         return time + " total=" + this.total + ": " + this.counts.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .map(entry -> entry.getKey() + " x" + entry.getValue())
            .collect(Collectors.joining(", "));
      }
   }
}
