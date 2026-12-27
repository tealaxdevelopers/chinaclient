package dev.tealaxdev.china.client.utils.network;

import dev.tealaxdev.china.client.ClientAccess;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.network.protocol.Packet;

/**
 * Counts outgoing packets by type in one second buckets, so a server side
 * "too many packets" kick can be traced back to what the client actually sent.
 * Diagnostic only: it never delays or cancels anything.
 */
public final class PacketRateMonitor {
   /** Regular play stays well below this many packets in one second. */
   private static final int WARN_PER_SECOND = 300;
   private static final int HISTORY_SECONDS = 8;
   private static final Deque<Bucket> history = new ArrayDeque<>();

   private PacketRateMonitor() {
   }

   public static synchronized void record(Packet<?> packet) {
      long second = System.currentTimeMillis() / 1000L;
      Bucket bucket = history.peekLast();
      if (bucket == null || bucket.second != second) {
         bucket = new Bucket(second);
         history.addLast(bucket);
         if (history.size() > HISTORY_SECONDS) {
            history.removeFirst();
         }
      }
      bucket.counts.merge(String.valueOf(packet.type().id()), 1, Integer::sum);
      if (++bucket.total == WARN_PER_SECOND) {
         ClientAccess.logger.warn("High outgoing packet rate ({}+ in one second): {}", WARN_PER_SECOND, bucket.describe());
      }
   }

   /** Logs what was sent in the seconds before the connection closed, then starts over. */
   public static synchronized void dumpOnDisconnect(String reason) {
      if (history.isEmpty()) {
         return;
      }
      long now = System.currentTimeMillis() / 1000L;
      ClientAccess.logger.info("Outgoing packets before disconnect ({}):", reason);
      for (Bucket bucket : history) {
         ClientAccess.logger.info("  {}s ago, {} packets: {}", now - bucket.second, bucket.total, bucket.describe());
      }
      history.clear();
   }

   private static final class Bucket {
      private final long second;
      private final Map<String, Integer> counts = new HashMap<>();
      private int total;

      private Bucket(long second) {
         this.second = second;
      }

      private String describe() {
         return this.counts.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(6)
            .map(entry -> entry.getKey() + " x" + entry.getValue())
            .collect(Collectors.joining(", "));
      }
   }
}
