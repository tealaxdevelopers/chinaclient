package dev.tealaxdev.china.client.utils.world;

import dev.tealaxdev.china.client.managers.ConfigurationManager;
import dev.tealaxdev.china.client.managers.TaskScheduler;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.utils.CompressionUtils;
import dev.tealaxdev.china.client.utils.FileUtils;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ConnectScreenConnectEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public final class MapDataCache implements ClientAccess {
   public static final MapId MISSING_MAP_ID = new MapId(-1);
   private static final int MAX_MAP_ENTRIES = 4096;
   private final ElapsedTimer saveTimer = new ElapsedTimer();
   private final Map<String, MapItemSavedData> mapDataByName = Collections.synchronizedMap(new HashMap<>());
   private String serverAddress = null;

   public MapDataCache() {
      ClientAccess.eventBus.subscribe(this);
   }

   public void load(String address) {
      this.mapDataByName.clear();
      Path filePath = ConfigurationManager.MAPS_DIRECTORY.resolve(FontRenderer.sanitizeFileName(address) + ".data");
      if (!filePath.toFile().exists()) {
         return;
      }

      byte[] decodedBytes;
      try {
         byte[] fileBytes = FileUtils.readBytes(filePath);
         decodedBytes = CompressionUtils.inflate(fileBytes);
      } catch (Exception decodeFailure) {
         ClientAccess.logger.warn("Could not decode map cache for {}", address, decodeFailure);
         return;
      }

      ByteArrayInputStream byteInput = new ByteArrayInputStream(decodedBytes);
      try (DataInputStream input = new DataInputStream(byteInput)) {
         int entryCount = input.readInt();
         if (entryCount < 0 || entryCount > MAX_MAP_ENTRIES) {
            throw new IllegalStateException("Invalid map cache entry count: " + entryCount);
         }
         for (int entryIndex = 0; entryIndex < entryCount; entryIndex++) {
            String name = input.readUTF();
            byte scale = input.readByte();
            MapItemSavedData mapData = MapItemSavedData.createForClient(scale, true, null);
            for (int colorIndex = 0;
               colorIndex < 16384;
               colorIndex++
            ) {
               mapData.colors[colorIndex] = input.readByte();
            }
            this.mapDataByName.put(name, mapData);
         }
      } catch (Exception loadFailure) {
         // A truncated/corrupt cache must not leave half-loaded maps behind.
         this.mapDataByName.clear();
         ClientAccess.logger.warn("Could not load map data for {}", address, loadFailure);
      }
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      if (this.saveTimer.hasElapsedAndReset(5L, TimeUnit.MINUTES) && this.serverAddress != null) {
         CompletableFuture.runAsync(() -> {
            String address = this.serverAddress;
            this.save(address);
         }, ClientAccess.executorService);
      }
   }

   @EventHandler
   private void onConnectScreenConnectEvent(ConnectScreenConnectEvent event) {
      this.serverAddress = event.getServerAddress();
      this.load(this.serverAddress);
   }

   @EventHandler
   private void onMinecraftDisconnectEvent(MinecraftDisconnectEvent event) {
      if (this.serverAddress != null) {
         this.save(this.serverAddress);
      }
   }

   public MapItemSavedData getMapData(ItemStack stack, MapId mapId) {
      ClientLevel level = ClientAccess.cnclientMinecraft.level;
      MapItemSavedData worldData = level == null ? null : MapItem.getSavedData(mapId, level);
      if (mapId.id() != -1 && worldData != null) {
         return worldData;
      }

      String name = stack.getHoverName().getString();
      return stack.has(DataComponents.CUSTOM_NAME) ? this.mapDataByName.getOrDefault(name, null) : null;
   }

   public void save(String address) {
      if (this.mapDataByName.isEmpty()) {
         return;
      }

      ByteArrayOutputStream byteOutput = new ByteArrayOutputStream();
      try (DataOutputStream output = new DataOutputStream(byteOutput)) {
         ArrayList<MapSnapshot> entrySnapshot = new ArrayList<>();
         synchronized (this.mapDataByName) {
            for (Entry<String, MapItemSavedData> entry : this.mapDataByName.entrySet()) {
               MapItemSavedData data = entry.getValue();
               if (data != null) {
                  entrySnapshot.add(new MapSnapshot(entry.getKey(), data.scale, data.colors.clone()));
               }
            }
         }
         int entryCount = entrySnapshot.size();
         output.writeInt(entryCount);
         for (MapSnapshot entry : entrySnapshot) {
            output.writeUTF(entry.name());
            output.writeByte(entry.scale());
            for (byte color : entry.colors()) {
               output.writeByte(color);
            }
         }

         Path filePath = ConfigurationManager.MAPS_DIRECTORY.resolve(FontRenderer.sanitizeFileName(address) + ".data");
         byte[] serializedBytes = byteOutput.toByteArray();
         FileUtils.writeBytes(filePath, CompressionUtils.deflate(serializedBytes, 2));
      } catch (Exception saveFailure) {
         saveFailure.printStackTrace();
      }
   }

   public MapItemSavedData getMapData(ItemStack stack, int mapId) {
      MapId lookupId = new MapId(mapId);
      return this.getMapData(stack, lookupId);
   }

   private void cacheNamedMap(ItemStack stack) {
      if (stack.getItem() == Items.FILLED_MAP && stack.has(DataComponents.CUSTOM_NAME)) {
         String name = stack.getHoverName().getString();
         MapId mapId = (MapId)stack.getOrDefault(DataComponents.MAP_ID, MISSING_MAP_ID);
         this.mapDataByName.compute(name, (ignoredName, previousData) -> {
            ClientLevel level = ClientAccess.cnclientMinecraft.level;
            return level == null ? previousData : MapItem.getSavedData(mapId, level);
         });
      }
   }

   @EventHandler
   private void onPacketReceive(PacketEvent.Receive event) {
      if (event.getPacket() instanceof ClientboundMapItemDataPacket) {
         TaskScheduler scheduler = ClientContext.taskScheduler;
         Runnable updateMaps = () -> {
            LocalPlayer player = ClientAccess.cnclientMinecraft.player;
            if (player == null) {
               return;
            }
            Inventory inventory = player.getInventory();
            for (Object item : inventory.getNonEquipmentItems()) {
               ItemStack stack = (ItemStack)item;

               this.cacheNamedMap(stack);
            }
         };
         scheduler.scheduleRotationTask(updateMaps, 1);
      }
   }

   private record MapSnapshot(String name, byte scale, byte[] colors) {
   }
}
