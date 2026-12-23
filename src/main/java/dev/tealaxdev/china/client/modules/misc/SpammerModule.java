package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.managers.ConfigurationManager;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.StringSetting;

import java.io.File;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import org.apache.commons.io.FileUtils;

public class SpammerModule extends Module {
   private final Setting<String> pathSetting;
   private final Setting<Float> delaySetting;
   private final Setting<Boolean> refreshSetting;
   private final Setting<Boolean> smartDelaySetting;
   private final Setting<Boolean> randomSetting;
   private final Setting<Boolean> autoDisableSetting;
   private final Setting<Boolean> whisperSetting;
   private final Setting<String> whisperCommandSetting;
   private final Random messageRandom;
   private final List<String> messages;
   private final ElapsedTimer sendTimer;
   private int nextMessageIndex;

   private void loadMessages() {
      try {
         Path resolvedPath = ConfigurationManager.SPAMMER_DIRECTORY;
         Setting<String> pathSnapshot = this.pathSetting;
         String selectedPath = pathSnapshot.getValue();
         resolvedPath = resolvedPath.resolve(selectedPath);
         String[] extensions = new String[1];

         extensions[0] = ".txt";
         Path filePath = dev.tealaxdev.china.client.utils.FileUtils.findExistingWithSuffixes(resolvedPath, extensions);
         File existenceCheckFile = filePath.toFile();
         if (!existenceCheckFile.exists()) {

            throw new RuntimeException("Invalid spammer file path");
         }

         this.nextMessageIndex = 0;
         File readFile = filePath.toFile();
         Charset charset = StandardCharsets.UTF_8;
         // Read first: a failing read (file locked/removed) must not leave the
         // already-cleared list empty and silence the spammer until reload.
         List<String> loadedLines = FileUtils.readLines(readFile, charset);
         this.messages.clear();
         for (int index = 0; index < loadedLines.size(); index++) {
            String line = loadedLines.get(index);
            // UTF-8 BOM ilk satıra yapışır ve mesajın başında görünmez
            // karakter olarak sunucuya gider.
            if (index == 0 && !line.isEmpty() && line.charAt(0) == '\uFEFF') {
               line = line.substring(1);
            }
            // Boş satır boş chat mesajı olarak gönderilirse sunucu bağlantıyı
            // kapatabilir; dosya yüklenirken ele.
            if (line.isBlank()) {
               continue;
            }
            this.messages.add(line);
         }
      } catch (Exception exception) {
         if (!this.isWorldUnavailable()) {
            Setting<String> failedPathSnapshot = this.pathSetting;

            String errorMessage = "Failed to open spammer file " + failedPathSnapshot.getValue();
            MutableComponent literalComponent = Component.literal(errorMessage);
            java.util.function.UnaryOperator<Style> errorStyle = style -> {
               ChatFormatting errorColor = ChatFormatting.RED;
               return style.withColor(errorColor);
            };
            MutableComponent errorComponent = literalComponent.withStyle(errorStyle);
            String exceptionText = exception.toString();
            int exceptionHash = exceptionText.hashCode();

            MessageSignature errorSignature = ChatUtils.createSignature(exceptionHash);
            ChatUtils.MessagePriority errorPriority = ChatUtils.MessagePriority.LOW;
            ChatUtils.printChat(errorComponent, errorSignature, errorPriority);
         }
      }
   }

   @Override
   public void onEnable() {
      this.loadMessages();
   }

   @EventHandler
   private void onConnectionSendPacketEvent(
      PacketEvent.Send event
   ) {
      // ChatUtils.sendChatOrCommand routes any line starting with "/" through
      // sendCommand(), which emits ServerboundChatCommandPacket instead of
      // ServerboundChatPacket. Without this branch SmartDelay never resets for
      // command lines (or for a manually typed command).
      if (event.getPacket() instanceof ServerboundChatPacket
         || event.getPacket() instanceof ServerboundChatCommandPacket) {
         Setting<Boolean> smartDelaySnapshot = this.smartDelaySetting;
         Boolean smartDelayEnabled = smartDelaySnapshot.getValue();
         if (smartDelayEnabled) {
            this.sendTimer.reset();
         }
      }
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      ElapsedTimer timerCapture = this.sendTimer;
      Setting<Float> delaySnapshot = this.delaySetting;
      Float delayValue = delaySnapshot.getValue();
      double delaySeconds = delayValue.floatValue();
      TimeUnit delayUnit = TimeUnit.SECONDS;
      if (timerCapture.hasElapsed(delaySeconds, delayUnit)
         && !this.messages.isEmpty()) {
         List<String> messagesSnapshot = this.messages;
         Setting<Boolean> randomSnapshot = this.randomSetting;
         Boolean randomEnabled = randomSnapshot.getValue();
         int selectedIndex;
         if (randomEnabled && this.messages.size() > 1) {
            Random random = this.messageRandom;
            selectedIndex = random.nextInt(this.messages.size());
         } else {
            selectedIndex = this.nextMessageIndex;
         }

         String message = messagesSnapshot.get(selectedIndex);
         Setting<Boolean> whisperSnapshot = this.whisperSetting;
         Boolean whisperEnabled = whisperSnapshot.getValue();
         if (whisperEnabled) {
            String target = this.pickWhisperTarget();
            if (target == null) {
               // Nobody to whisper to right now: keep the timer in sync so the
               // next tick does not fire a burst once someone joins.
               timerCapture = this.sendTimer;
               timerCapture.reset();
               return;
            }

            Setting<String> whisperCommandSnapshot = this.whisperCommandSetting;
            String whisperCommand = whisperCommandSnapshot.getValue();
            message = "/" + whisperCommand + " " + target + " " + message;
         }

         ChatUtils.sendChatOrCommand(message);

         this.nextMessageIndex = (
               this.nextMessageIndex + 1
            )
            % this.messages.size();
         timerCapture = this.sendTimer;

         timerCapture.reset();
         Setting<Boolean> autoDisableSnapshot = this.autoDisableSetting;
         Boolean autoDisableEnabled = autoDisableSnapshot.getValue();
         if (autoDisableEnabled) {
            this.toggle();
         }
      }
   }

   /**
    * Picks a random listed online player for whisper mode, skipping the local
    * player and friends.
    *
    * @return the player name, or null when nobody is eligible
    */
   private String pickWhisperTarget() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return null;
      }
      ClientPacketListener connection = player.connection;
      if (connection == null) {
         return null;
      }
      SocialRegistry socialRegistry = ClientContext.socialRegistry;
      String ownName = player.getGameProfile().name();
      List<String> candidates = new ArrayList<>();
      for (PlayerInfo info : connection.getListedOnlinePlayers()) {
         String name = info.getProfile().name();
         if (name == null || name.equals(ownName)) {
            continue;
         }
         if (socialRegistry != null && socialRegistry.isFriendName(name)) {
            continue;
         }
         candidates.add(name);
      }
      if (candidates.isEmpty()) {
         return null;
      }
      return candidates.get(this.messageRandom.nextInt(candidates.size()));
   }

   public SpammerModule() {
      super("Spammer", "Spams messages from a selected text file.", ModuleCategory.MISC, new String[0]);
      this.pathSetting = this.add(new StringSetting("Path", "spammer.txt"));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 5.0F, 0.0F, 300.0F).withUnit("s"));
      this.refreshSetting = this.add(new BooleanSetting("Refresh", false));
      this.smartDelaySetting = this.add(new BooleanSetting("SmartDelay", true));
      this.randomSetting = this.add(new BooleanSetting("Random", false));
      this.autoDisableSetting = this.add(new BooleanSetting("AutoDisable", false));
      BooleanSetting whisperOption = new BooleanSetting("Whisper", false);
      whisperOption.markVisibilityDependency();
      this.whisperSetting = this.add(whisperOption);
      this.whisperCommandSetting = this.add(
         new StringSetting("Command", "msg").dependsOn(this.whisperSetting)
      );
      this.messageRandom = new Random();
      this.messages = new ArrayList<>();
      this.sendTimer = new ElapsedTimer();
      this.nextMessageIndex = 0;
      this.pathSetting.setChangeCallback(this::loadMessages);
      this.refreshSetting.setChangeCallback(() -> {
         Boolean refreshRequested = this.refreshSetting.getValue();
         if (refreshRequested) {
            this.refreshSetting.setValue(false);
            this.loadMessages();
         }
      });
   }

}
