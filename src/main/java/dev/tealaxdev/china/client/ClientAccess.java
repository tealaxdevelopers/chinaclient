package dev.tealaxdev.china.client;

import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.utils.inventory.ItemRegistryJsonAdapter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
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
   ExecutorService executorService = Executors.newCachedThreadPool(r -> {
      Thread thread = new Thread(r, "cnclient-worker");
      thread.setDaemon(true);
      return thread;
   });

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
