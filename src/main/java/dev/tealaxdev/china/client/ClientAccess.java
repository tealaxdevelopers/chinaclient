package dev.tealaxdev.china.client;

import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.utils.inventory.ItemRegistryJsonAdapter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface ClientAccess {
   Logger logger = LoggerFactory.getLogger(CNClient.NAME);
   Gson gson = new GsonBuilder()
      .registerTypeAdapter(Item.class, new ItemRegistryJsonAdapter.ItemAdapter())
      .registerTypeAdapter(BlockItem.class, new ItemRegistryJsonAdapter.BlockItemAdapter())
      .setPrettyPrinting()
      .create();
   EventBus eventBus = new EventBus();
   // Bounded instead of an unbounded cached pool: background scans (chunk
   // scanners, placement calculations, media lookups) queue behind a small
   // fixed set of daemon workers instead of spawning a thread per burst.
   int workerThreadCount = Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors() / 2));
   ExecutorService executorService = new ThreadPoolExecutor(
      workerThreadCount,
      workerThreadCount,
      0L,
      TimeUnit.MILLISECONDS,
      new LinkedBlockingQueue<>(1024),
      runnable -> {
         Thread thread = new Thread(runnable, "cnclient-worker");
         thread.setDaemon(true);
         return thread;
      },
      // Never drop work silently: if the bounded queue fills, the submitting
      // thread runs the task itself (backpressure) instead of a discard policy
      // that would lose a scan or a chunk job.
      new ThreadPoolExecutor.CallerRunsPolicy()
   );

   static Minecraft mc() {
      return Minecraft.getInstance();
   }

   default boolean isWorldUnavailable() {
      Minecraft minecraft = Minecraft.getInstance();
      return minecraft == null
         || minecraft.player == null
         || minecraft.level == null;
   }


   static String getVersion() {
      return CNClient.VERSION;
   }

   static boolean isLocalPlayer(Object candidate) {
      Minecraft minecraft = Minecraft.getInstance();
      return minecraft != null && minecraft.player != null && minecraft.player == candidate;
   }

}
