package dev.tealaxdev.china.pb;

import com.mojang.datafixers.util.Pair;
import com.mojang.authlib.GameProfile;
import dev.tealaxdev.china.client.CNClient;
import dev.tealaxdev.china.mixin.ClientboundPlayerInfoUpdatePacketAccessor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.RemoteChatSession;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheCenterPacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheRadiusPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.CommonPlayerSpawnInfo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

/**
 * Builds the synthetic join sequence for one proxy client from the bot's
 * current client state. A player is already in play on the real server, so a
 * new client cannot receive a vanilla join from there; it has to be replayed.
 */
public final class PbJoinWorld {
   private static final int MAX_CHUNK_RADIUS = 8;
   private static final int FALLBACK_CHUNK_RADIUS = 6;
   private static final Random RANDOM = new Random();

   private PbJoinWorld() {
   }

   public static void join(PbSession session) {
      if (!session.isOpen()) {
         // The proxy client disconnected while the join was queued: do not
         // build hundreds of chunk packets for a dead connection.
         session.rejectJoin();
         return;
      }
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      ClientLevel level = minecraft.level;
      ClientPacketListener connection = minecraft.getConnection();
      MultiPlayerGameMode gameMode = minecraft.gameMode;
      if (player == null || level == null || connection == null || gameMode == null) {
         session.rejectJoin();
         session.disconnect(net.minecraft.network.chat.Component.literal("PingBypass: no server session"));
         return;
      }

      int chunkRadius = chunkRadius(level);
      LevelData levelData = level.getLevelData();
      CommonPlayerSpawnInfo spawnInfo = new CommonPlayerSpawnInfo(
         level.dimensionTypeRegistration(),
         level.dimension(),
         0L,
         gameMode.getPlayerMode(),
         gameMode.getPreviousPlayerMode(),
         level.isDebug(),
         false,
         player.getLastDeathLocation(),
         player.getPortalCooldown(),
         level.getSeaLevel()
      );

      session.send(new ClientboundLoginPacket(
         player.getId(),
         levelData.isHardcore(),
         connection.levels(),
         100,
         chunkRadius,
         level.getServerSimulationDistance(),
         player.isReducedDebugInfo(),
         true,
         player.getDoLimitedCrafting(),
         spawnInfo,
         false
         //#if MC_26_2
         , false
         //#endif
      ));
      session.send(new ClientboundRespawnPacket(spawnInfo, (byte) 0));
      session.send(new ClientboundChangeDifficultyPacket(levelData.getDifficulty(), levelData.isDifficultyLocked()));
      session.send(new ClientboundPlayerAbilitiesPacket(player.getAbilities()));
      session.send(new ClientboundSetHeldSlotPacket(player.getInventory().getSelectedSlot()));
//#if MC_1_21_11
      session.send(new ClientboundSetTimePacket(level.getGameTime(), level.getDayTime(), true));
//#else
      session.send(new ClientboundSetTimePacket(level.getGameTime(), java.util.Map.of()));
//#endif
      session.send(new ClientboundSetHealthPacket(
         player.getHealth(),
         player.getFoodData().getFoodLevel(),
         player.getFoodData().getSaturationLevel()
      ));
      session.send(new ClientboundSetExperiencePacket(
         player.experienceProgress,
         player.totalExperience,
         player.experienceLevel
      ));
      session.send(new ClientboundContainerSetContentPacket(
         0,
         player.inventoryMenu.getStateId(),
         player.inventoryMenu.getItems(),
         player.inventoryMenu.getCarried()
      ));
      sendLocalPlayerAttributes(session, player);

      int playerInfoEntries = sendPlayerInfo(session, connection, gameMode, level);
      sendScoreboard(session, level);
      Vec3 joinPosition = PbBridge.lastServerPosition();
      if (joinPosition == null) {
         joinPosition = player.position();
      }
      CNClient.LOGGER.info(
         "PingBypass join position {} (client position {})",
         joinPosition,
         player.position()
      );
      int chunkCount = sendChunks(session, level, chunkRadius, joinPosition);
      session.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.LEVEL_CHUNKS_LOAD_START, 0.0F));
      int teleportId = -Math.abs(RANDOM.nextInt());
      if (teleportId == 0 || teleportId == Integer.MIN_VALUE) {
         teleportId = -1;
      }
      session.setJoinTeleportId(teleportId);
      session.send(new ClientboundPlayerPositionPacket(
         teleportId,
         new PositionMoveRotation(joinPosition, Vec3.ZERO, player.getYRot(), player.getXRot()),
         Set.of()
      ));
      int entityCount = sendEntities(session, level, player);
      session.finishJoin();
      CNClient.LOGGER.info(
         "PingBypass join built for {}: {} chunks, {} entities, {} player entries, mode={} prev={} flying={} mayfly={}",
         session.profile().name(),
         chunkCount,
         entityCount,
         playerInfoEntries,
         gameMode.getPlayerMode(),
         gameMode.getPreviousPlayerMode(),
         player.getAbilities().flying,
         player.getAbilities().mayfly
      );
   }

   private static int sendPlayerInfo(PbSession session, ClientPacketListener connection, MultiPlayerGameMode gameMode, ClientLevel level) {
      java.util.Map<java.util.UUID, ClientboundPlayerInfoUpdatePacket.Entry> entries = new java.util.LinkedHashMap<>();
      for (PlayerInfo info : connection.getOnlinePlayers()) {
         boolean listed = connection.getListedOnlinePlayers().contains(info);
         entries.put(info.getProfile().id(), entry(info, listed));
      }
      for (var player : level.players()) {
         java.util.UUID id = player.getUUID();
         if (entries.containsKey(id)) {
            continue;
         }
         PlayerInfo info = connection.getPlayerInfo(id);
         if (info != null) {
            entries.put(id, entry(info, connection.getListedOnlinePlayers().contains(info)));
         } else {
            entries.put(id, new ClientboundPlayerInfoUpdatePacket.Entry(
               id, player.getGameProfile(), true, 0, gameMode.getPlayerMode(), null, true, 0, null
            ));
         }
      }

      GameProfile self = connection.getLocalGameProfile();
      if (self != null && !entries.containsKey(self.id())) {
         GameType mode = gameMode.getPlayerMode();
         entries.put(self.id(), new ClientboundPlayerInfoUpdatePacket.Entry(
            self.id(), self, true, 0, mode, null, true, 0, null
         ));
      }

      List<ClientboundPlayerInfoUpdatePacket.Entry> list = new ArrayList<>(entries.values());
      ClientboundPlayerInfoUpdatePacket packet = ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(Collections.emptyList());
      ((ClientboundPlayerInfoUpdatePacketAccessor) (Object) packet).cnclient$setEntries(list);
      session.send(packet);
      return list.size();
   }

   private static ClientboundPlayerInfoUpdatePacket.Entry entry(PlayerInfo info, boolean listed) {
      RemoteChatSession chat = info.getChatSession();
      return new ClientboundPlayerInfoUpdatePacket.Entry(
         info.getProfile().id(),
         info.getProfile(),
         listed,
         info.getLatency(),
         info.getGameMode(),
         info.getTabListDisplayName(),
         info.showHat(),
         info.getTabListOrder(),
         chat == null ? null : chat.asData()
      );
   }

   private static int sendChunks(PbSession session, ClientLevel level, int radius, Vec3 joinPosition) {
      ClientChunkCache cache = level.getChunkSource();
      int centerX = (int) Math.floor(joinPosition.x) >> 4;
      int centerZ = (int) Math.floor(joinPosition.z) >> 4;
      int actualRadius = radius;
      try {
         Object storage = storage(cache);
         if (storage != null) {
            actualRadius = intField(storage, "chunkRadius", radius);
         }
      } catch (Throwable ignored) {
      }
      actualRadius = Math.max(2, Math.min(MAX_CHUNK_RADIUS, actualRadius));
      session.send(new ClientboundSetChunkCacheRadiusPacket(actualRadius));
      session.send(new ClientboundSetChunkCacheCenterPacket(centerX, centerZ));

      int sent = 0;
      int firstX = centerX;
      int firstZ = centerZ;
      LevelChunk first = chunk(cache, firstX, firstZ);
      if (first != null) {
         session.send(new ClientboundLevelChunkWithLightPacket(first, level.getLightEngine(), null, null));
         sent++;
      }
      for (int z = centerZ - actualRadius; z <= centerZ + actualRadius; z++) {
         for (int x = centerX - actualRadius; x <= centerX + actualRadius; x++) {
            if (x == firstX && z == firstZ) {
               continue;
            }
            LevelChunk chunk = chunk(cache, x, z);
            if (chunk != null) {
               session.send(new ClientboundLevelChunkWithLightPacket(chunk, level.getLightEngine(), null, null));
               sent++;
            }
         }
      }
      return sent;
   }

   private static LevelChunk chunk(ClientChunkCache cache, int x, int z) {
      try {
         var chunk = cache.getChunk(x, z, ChunkStatus.FULL, false);
         return chunk instanceof LevelChunk levelChunk ? levelChunk : null;
      } catch (Throwable ignored) {
         return null;
      }
   }

   private static int sendEntities(PbSession session, ClientLevel level, LocalPlayer player) {
      LevelEntityGetter<Entity> getter;
      try {
         Method method = null;
         for (Method candidate : net.minecraft.world.level.Level.class.getDeclaredMethods()) {
            if (candidate.getParameterCount() == 0
               && LevelEntityGetter.class.isAssignableFrom(candidate.getReturnType())) {
               method = candidate;
               break;
            }
         }
         if (method == null) {
            throw new NoSuchMethodException("getEntities");
         }
         method.setAccessible(true);
         @SuppressWarnings("unchecked")
         LevelEntityGetter<Entity> value = (LevelEntityGetter<Entity>) method.invoke(level);
         getter = value;
      } catch (Throwable failure) {
         CNClient.LOGGER.warn("PingBypass could not read client entities", failure);
         return 0;
      }
      if (getter == null) {
         return 0;
      }

      int sent = 0;
      List<Entity> vehicles = new ArrayList<>();
      for (Entity entity : getter.getAll()) {
         if (entity == player || entity.isRemoved()) {
            continue;
         }
         if (!entity.getPassengers().isEmpty()) {
            // Sent after every entity exists on the client; a passenger packet
            // for an unknown entity id is dropped with a warning.
            vehicles.add(entity);
         }
         session.send(new ClientboundAddEntityPacket(
            entity.getId(),
            entity.getUUID(),
            entity.getX(),
            entity.getY(),
            entity.getZ(),
            entity.getXRot(),
            entity.getYRot(),
            entity.getType(),
            0,
            entity.getDeltaMovement(),
            entity.getYHeadRot()
         ));
         List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> data = entity.getEntityData().getNonDefaultValues();
         if (data != null && !data.isEmpty()) {
            session.send(new ClientboundSetEntityDataPacket(entity.getId(), data));
         }
         session.send(new ClientboundSetEntityMotionPacket(entity));
         if (entity instanceof LivingEntity living) {
            var attributes = living.getAttributes().getSyncableAttributes();
            if (attributes != null && !attributes.isEmpty()) {
               session.send(new ClientboundUpdateAttributesPacket(entity.getId(), attributes));
            }
            List<Pair<EquipmentSlot, ItemStack>> equipment = new ArrayList<>();
            for (EquipmentSlot slot : EquipmentSlot.values()) {
               ItemStack stack = living.getItemBySlot(slot);
               if (!stack.isEmpty()) {
                  equipment.add(Pair.of(slot, stack.copy()));
               }
            }
            if (!equipment.isEmpty()) {
               session.send(new ClientboundSetEquipmentPacket(entity.getId(), equipment));
            }
         }
         sent++;
      }
      for (Entity vehicle : vehicles) {
         session.send(new ClientboundSetPassengersPacket(vehicle));
      }
      return sent;
   }

   /**
    * Sends the local player's synced attributes (movement speed, reach, max
    * health, ...). The client predicts movement and interactions with them, so
    * a join without this packet runs on defaults until the server resends them.
    */
   private static void sendLocalPlayerAttributes(PbSession session, LocalPlayer player) {
      var attributes = player.getAttributes().getSyncableAttributes();
      if (attributes != null && !attributes.isEmpty()) {
         session.send(new ClientboundUpdateAttributesPacket(player.getId(), attributes));
      }
   }

   private static void sendScoreboard(PbSession session, ClientLevel level) {
      Scoreboard scoreboard = level.getScoreboard();
      for (PlayerTeam team : scoreboard.getPlayerTeams()) {
         session.send(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(team, true));
      }
      // One objective can be shown in several DisplaySlots. The client's
      // METHOD_ADD handler calls Scoreboard.addObjective, which throws when
      // the objective already exists, so announce and score each once.
      Set<String> sentObjectives = new java.util.HashSet<>();
      for (DisplaySlot slot : DisplaySlot.values()) {
         Objective objective = scoreboard.getDisplayObjective(slot);
         if (objective == null) {
            continue;
         }
         boolean firstSlot = sentObjectives.add(objective.getName());
         if (firstSlot) {
            session.send(new ClientboundSetObjectivePacket(objective, ClientboundSetObjectivePacket.METHOD_ADD));
         }
         session.send(new ClientboundSetDisplayObjectivePacket(slot, objective));
         if (firstSlot) {
            for (PlayerScoreEntry entry : scoreboard.listPlayerScores(objective)) {
               session.send(new ClientboundSetScorePacket(
                  entry.owner(),
                  objective.getName(),
                  entry.value(),
                  Optional.ofNullable(entry.display()),
                  Optional.ofNullable(entry.numberFormatOverride())
               ));
            }
         }
      }
   }

   private static int chunkRadius(ClientLevel level) {
      try {
         Object storage = storage(level.getChunkSource());
         if (storage != null) {
            return Math.max(2, Math.min(MAX_CHUNK_RADIUS, intField(storage, "chunkRadius", FALLBACK_CHUNK_RADIUS)));
         }
      } catch (Throwable ignored) {
      }
      return FALLBACK_CHUNK_RADIUS;
   }

   private static Object storage(ClientChunkCache cache) {
      try {
         Field field = ClientChunkCache.class.getDeclaredField("storage");
         field.setAccessible(true);
         return field.get(cache);
      } catch (Throwable ignored) {
         return null;
      }
   }

   private static int intField(Object target, String name, int fallback) {
      try {
         Field field = target.getClass().getDeclaredField(name);
         field.setAccessible(true);
         return field.getInt(target);
      } catch (Throwable ignored) {
         return fallback;
      }
   }
}

