package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.events.SoundEnginePlayEvent;
import dev.tealaxdev.china.client.managers.ConfigurationManager;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.DimensionType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.resources.Identifier;

public class CoordLoggerModule extends Module {
   private static final DateTimeFormatter timestampFormatter;
   private static final String END_PORTAL_SOUND = "block.end_portal.spawn";
   private static final String DRAGON_DEATH_SOUND = "entity.ender_dragon.death";
   private static final String WITHER_SPAWN_SOUND = "entity.wither.spawn";
   private static final Set<String> PLAYER_TELEPORT_SOUNDS = Set.of("item.chorus_fruit.teleport");
   private static final Set<String> ENTITY_TELEPORT_SOUNDS = Set.of(
      "entity.enderman.teleport", "entity.shulker.teleport"
   );
   private static final int SOUND_LOG_DEDUPE_MILLIS = 500;
   private final Setting<Boolean> disconnectSetting;
   private final Setting<Boolean> deathSetting;
   private final Setting<Boolean> fileSetting;
   private final Setting<Boolean> teleportSetting;
   private final Setting<Boolean> entityTeleportSetting;
   private final Setting<Boolean> endPortalSetting;
   private final Setting<Boolean> dragonSetting;
   private final Setting<Boolean> witherSetting;
   private volatile String coordinateText;
   private String lastSoundLog;
   private long lastSoundLogMillis;

   private void appendRetainedEntry(String entry) {
      Path directory = ConfigurationManager.ROOT_DIRECTORY;

      Path logFile = directory.resolve("coordlogger.txt");

      try {
         Stream<String> existingLines;
         LinkOption[] existenceOptions = new LinkOption[0];
         if (Files.exists(logFile, existenceOptions)) {
            existingLines = Files.lines(logFile);
         } else {
            existingLines = Stream.empty();
         }

         try (existingLines) {
            Stream<String> filteredLines = Stream.concat(existingLines, Stream.of(entry)).filter(this::isRetainedEntry);
            List<String> retainedLines = filteredLines.collect(Collectors.toList());
            OpenOption[] writeOptions = new OpenOption[0];
            Files.write(logFile, retainedLines, writeOptions);
         }
      } catch (IOException writeFailure) {
         // The coordinate log is a user-facing feature: a silent failure here
         // loses entries without any trace in the console.
         ClientAccess.logger.warn("Could not append coordinate log entry", writeFailure);
      }
   }

   private boolean isRetainedEntry(String entry) {
      if (entry == null || entry.isBlank()) {
         return false;
      }
      String[] fields = entry.split(("\\|"));
      int fieldCount = fields.length;

      if (fieldCount != (3)) {
         return false;
      }

      try {
         LocalDateTime now = LocalDateTime.now();

         String timestampText = fields[2];
         String timestampSnapshot = timestampText.trim();
         DateTimeFormatter parserFormatter = timestampFormatter;
         LocalDateTime entryTime = LocalDateTime.parse(timestampSnapshot, parserFormatter);
         ChronoUnit ageUnit = ChronoUnit.DAYS;
         long ageDays = ageUnit.between(entryTime, now);

         return ageDays < 7L;
      } catch (DateTimeParseException invalidTimestamp) {
         return false;
      }
   }

   private void saveCoordinates(String reason) {
      if (!ClientAccess.mc().isSameThread()) {
         String deferredReason = reason;
         ClientAccess.mc().execute(() -> this.saveCoordinates(deferredReason));
         return;
      }
      if (this.coordinateText != null) {
         StringBuilder entry = new StringBuilder().append(this.coordinateText).append(" | ").append(reason);
         KeyboardHandler keyboard = ClientAccess.mc().keyboardHandler;
         String clipboardText = entry.toString();
         keyboard.setClipboard(clipboardText);
         Boolean writeFile = this.fileSetting.getValue();
         if (writeFile) {
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = timestampFormatter;
            String timestamp = now.format(formatter);
            entry.append(" | ").append(timestamp);
            this.appendRetainedEntry(entry.toString());
         }
      }
   }

   static {

      timestampFormatter = DateTimeFormatter.ofPattern(("HH:mm dd-MM-yyyy"));
   }

   @EventHandler
   private void onDisconnect(MinecraftDisconnectEvent event) {
      if (ClientAccess.mc().player != null) {
         Setting<Boolean> disconnectSettingSnapshot = this.disconnectSetting;
         Boolean saveOnDisconnect = disconnectSettingSnapshot.getValue();
         if (saveOnDisconnect) {

            this.saveCoordinates("Disconnect");
            return;
         }
      }
   }

   @EventHandler
   private void onPlayerTick(LocalPlayerTickEvent event) {

      Object[] formatArguments = new Object[4];
      LocalPlayer xPlayer = ClientAccess.mc().player;
      int blockX = xPlayer.getBlockX();
      formatArguments[0] = blockX;
      LocalPlayer yPlayer = ClientAccess.mc().player;
      int blockY = yPlayer.getBlockY();
      formatArguments[1] = blockY;

      LocalPlayer zPlayer = ClientAccess.mc().player;
      int blockZ = zPlayer.getBlockZ();
      formatArguments[(2)] = blockZ;

      DimensionType dimension = WorldUtils.getDimension();
      formatArguments[(3)] = dimension.getDisplayName();
      this.coordinateText = ("X: %d, Y: %d, Z: %d in The %s").formatted(formatArguments);
   }

   @EventHandler
   private void onPacketReceive(
      PacketEvent.Receive event
   ) {
      if (event.getPacket() instanceof ClientboundPlayerCombatKillPacket) {
         Setting<Boolean> deathSettingSnapshot = this.deathSetting;
         Boolean saveOnDeath = deathSettingSnapshot.getValue();
         if (saveOnDeath) {

            this.saveCoordinates("Death");
         }
      }
   }

   /**
    * Logs the origin of structure-revealing sounds (end portal activation,
    * dragon death, wither spawn) and teleports, mirroring the reference
    * client's sound based coordinate logger. Runs on the sound engine thread,
    * so the chat output is handed to {@link ChatUtils#printChat} which hops to
    * the client thread itself.
    */
   @EventHandler
   private void onSoundEnginePlay(SoundEnginePlayEvent event) {
      if (event.getSoundInstance() == null) {
         return;
      }
      Identifier identifier = event.getSoundInstance().getIdentifier();
      if (identifier == null || !"minecraft".equals(identifier.getNamespace())) {
         return;
      }
      String path = identifier.getPath();
      int blockX = (int)Math.floor(event.getSoundInstance().getX());
      int blockY = (int)Math.floor(event.getSoundInstance().getY());
      int blockZ = (int)Math.floor(event.getSoundInstance().getZ());
      String location = "X: " + blockX + ", Y: " + blockY + ", Z: " + blockZ;
      String logMessage = null;
      if (END_PORTAL_SOUND.equals(path) && this.endPortalSetting.getValue()) {
         logMessage = "End portal was activated at " + location;
      } else if (DRAGON_DEATH_SOUND.equals(path) && this.dragonSetting.getValue()) {
         logMessage = "Ender dragon was killed at " + location;
      } else if (WITHER_SPAWN_SOUND.equals(path) && this.witherSetting.getValue()) {
         logMessage = "Wither has been spawned at " + location;
      } else if (PLAYER_TELEPORT_SOUNDS.contains(path) && this.teleportSetting.getValue()) {
         logMessage = "Teleportation at " + location;
      } else if (ENTITY_TELEPORT_SOUNDS.contains(path) && this.entityTeleportSetting.getValue()) {
         logMessage = "Entity teleportation at " + location;
      }
      if (logMessage == null) {
         return;
      }
      // The same teleport sound can be replayed several times per tick by the
      // sound engine; keep the chat readable.
      long now = System.currentTimeMillis();
      if (logMessage.equals(this.lastSoundLog) && now - this.lastSoundLogMillis < SOUND_LOG_DEDUPE_MILLIS) {
         return;
      }
      this.lastSoundLog = logMessage;
      this.lastSoundLogMillis = now;
      ChatUtils.printChat(
         Component.literal(logMessage), ChatUtils.createSignature(logMessage.hashCode())
      );
   }

   public CoordLoggerModule() {
      super("CoordLogger", "Saves your coordinates whenever you log/die.", ModuleCategory.MISC, new String[0]);
      this.disconnectSetting = this.add(new BooleanSetting("Log", true));
      this.deathSetting = this.add(new BooleanSetting("Death", true));
      this.fileSetting = this.add(new BooleanSetting("File", false));
      this.teleportSetting = this.add(new BooleanSetting("Teleport", false));
      this.entityTeleportSetting = this.add(new BooleanSetting("EntityTeleport", false));
      this.endPortalSetting = this.add(new BooleanSetting("EndPortal", false));
      this.dragonSetting = this.add(new BooleanSetting("Dragon", false));
      this.witherSetting = this.add(new BooleanSetting("Wither", false));
   }

}
