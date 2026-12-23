package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ItemUseEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeDestroyBlockEvent;
import dev.tealaxdev.china.client.utils.movement.MovementSpeedTracker;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.settings.SettingLabelCondition;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.SocialRole;
import dev.tealaxdev.china.client.utils.math.MathUtils;

import com.mojang.authlib.GameProfile;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.Iterator;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Entry;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class AnnouncerModule extends Module {
   private final Setting<Boolean> clientSideSetting;
   private final Setting<Boolean> compactSetting;
   private final Setting<Boolean> joinsSetting;
   private final Setting<Boolean> friendsSetting;
   private final Setting<Boolean> enemiesSetting;
   private final Setting<Boolean> othersSetting;
   private final Setting<Boolean> moveSetting;
   private final Setting<Boolean> breakSetting;
   private final Setting<Boolean> eatSetting;
   private final Setting<Double> delaySetting;
   private final ElapsedTimer announcementTimer;
   private double distanceTravelled;
   private int foodConsumed;
   private int blocksBroken;

   private String chooseMovementMessage() {
      String[] messages = {
         "I just flew over {blocks} blocks thanks to https://github.com/tealaxdevelopers/chinaclient!",
         "Я только что пролетел над {blocks} блоками с помощью https://github.com/tealaxdevelopers/chinaclient!",
         "https://github.com/tealaxdevelopers/chinaclient sayesinde {blocks} blok uçtum!",
         "我刚刚用 https://github.com/tealaxdevelopers/chinaclient 走了 {blocks} 米!",
         "Dank https://github.com/tealaxdevelopers/chinaclient bin ich gerade über {blocks} Blöcke geflogen!",
         "Jag hoppade precis över {blocks} blocks tack vare https://github.com/tealaxdevelopers/chinaclient!",
         "Właśnie przeleciałem ponad {blocks} bloki dzięki https://github.com/tealaxdevelopers/chinaclient!",
         "Es tikko nolidoju {blocks} blokus, paldies https://github.com/tealaxdevelopers/chinaclient!",
         "Я щойно пролетів понад {blocks} блоками завдяки https://github.com/tealaxdevelopers/chinaclient!",
         "I just fwew ovew {blocks} bwoccs thanks to https://github.com/tealaxdevelopers/chinaclient! :3",
         "Ho appena camminato per {blocks} blocchi grazie a https://github.com/tealaxdevelopers/chinaclient!",
         "עכשיו עפתי {blocks} הודות ל https://github.com/tealaxdevelopers/chinaclient!",
         "Právě jsem proletěl {blocks} bloků díky https://github.com/tealaxdevelopers/chinaclient!",
         "Lensin juuri yli {blocks} blokkia https://github.com/tealaxdevelopers/chinaclient:n ansiosta!",
         "Ravnokar sem preletel {blocks} blokov v zahvali https://github.com/tealaxdevelopers/chinaclient!",
         "أنا هلق طاير فوق {blocks} بلوكس بفضل https://github.com/tealaxdevelopers/chinaclient!"
      };
      return messages[ThreadLocalRandom.current().nextInt(messages.length)];
   }

   @Override
   public void onEnable() {
      this.foodConsumed = 0;
      this.blocksBroken = 0;
      this.distanceTravelled = 0.0;
      this.announcementTimer.reset();
   }

   @EventHandler
   private void onDisconnect(MinecraftDisconnectEvent event) {
      // The module stays enabled across servers: a leftover distance/food/break
      // count would be announced on the next server as if it happened there.
      this.foodConsumed = 0;
      this.blocksBroken = 0;
      this.distanceTravelled = 0.0;
      this.announcementTimer.reset();
   }

   private void announce(String message) {
      MessageSignature signature = ChatUtils.moduleSignature(this);
      this.scheduleAnnouncement(message, signature);
   }

   private String chooseEatingMessage() {
      String[] messages = {
         "I just ate {amount} {name} thanks to https://github.com/tealaxdevelopers/chinaclient!",
         "Я только что съел {amount} {name} с помощью https://github.com/tealaxdevelopers/chinaclient!",
         "Tam olarak {amount} tane {name} yedim. TeŞekkürler https://github.com/tealaxdevelopers/chinaclient",
         "我刚用 https://github.com/tealaxdevelopers/chinaclient 吃了 {amount} 个 {name}!",
         "Ich habe gerade {amount} {name} dank https://github.com/tealaxdevelopers/chinaclient gegessen!",
         "Jag åt precis {amount} {name} tack vare https://github.com/tealaxdevelopers/chinaclient",
         "Właśnie zjadłem {amount} {name} dzięki https://github.com/tealaxdevelopers/chinaclient",
         "Es tikko apēdu {amount} {name} ar https://github.com/tealaxdevelopers/chinaclient spēku!",
         "Я щойно з’їв {amount} {name} завдяки https://github.com/tealaxdevelopers/chinaclient!",
         "I just ate {amount} {name} thanks to https://github.com/tealaxdevelopers/chinaclient! ^-^",
         "Ho appena mangiato {amount} {name} grazie a https://github.com/tealaxdevelopers/chinaclient!",
         "כרגע אכלתי {amount} {name} הודות לhttps://github.com/tealaxdevelopers/chinaclient!",
         "Právě jsem snědl {amount} {name} díky https://github.com/tealaxdevelopers/chinaclient",
         "Söin juuri {amount} {name}a https://github.com/tealaxdevelopers/chinaclient:n ansiosta!",
         "Ravnokar sem pojedel {amount} {name} v zahvali https://github.com/tealaxdevelopers/chinaclient",
         "أنا هلق أكلت {amount} {name} بفضل https://github.com/tealaxdevelopers/chinaclient!"
      };
      return messages[ThreadLocalRandom.current().nextInt(messages.length)];
   }

   private String chooseBreakingMessage() {
      String[] messages = {
         "I just destroyed {amount} {name} with the power of https://github.com/tealaxdevelopers/chinaclient!",
         "Я только что разрушил {amount} {name} с помощью https://github.com/tealaxdevelopers/chinaclient!",
         "Az önce {amount} tane {name} kırdım. TeŞekkürler https://github.com/tealaxdevelopers/chinaclient!",
         "我刚刚用 https://github.com/tealaxdevelopers/chinaclient 破坏了 {amount} {name}!",
         "Ich habe gerade {amount} {name} mit der Kraft von https://github.com/tealaxdevelopers/chinaclient zerstört!",
         "Jag förstörde precis {amount} {name} tack vare https://github.com/tealaxdevelopers/chinaclient!",
         "Właśnie zniszczyłem {amount} {name} za pomocą https://github.com/tealaxdevelopers/chinaclient",
         "Es tikko salauzu {amount} {name} ar spēku https://github.com/tealaxdevelopers/chinaclient!",
         "Я щойно знищив {amount} {name} за допомогою https://github.com/tealaxdevelopers/chinaclient!",
         "I just destwoyed {amount} {name} with the powew of https://github.com/tealaxdevelopers/chinaclient! :3",
         "Ho appena distrutto {amount} {name} grazie al potere di https://github.com/tealaxdevelopers/chinaclient!",
         "בדיוק חצבתי {amount} {name} בעזרת הכוח של https://github.com/tealaxdevelopers/chinaclient!",
         "Právě jsem zničil {amount} {name} díky https://github.com/tealaxdevelopers/chinaclient!",
         "Rikoin juuri {amount} {name}ia https://github.com/tealaxdevelopers/chinaclient:n ansiosta!",
         "Ravnokar sem uničil {amount} {name} z močjo https://github.com/tealaxdevelopers/chinaclient",
         "أنا هلق دمّرت {amount} {name} بقوة https://github.com/tealaxdevelopers/chinaclient!"
      };
      return messages[ThreadLocalRandom.current().nextInt(messages.length)];
   }

   @EventHandler
   private void announceMovement(LocalPlayerTickEvent event) {
      if (!this.isWorldUnavailable()) {
         double previousDistance = this.distanceTravelled;
         MovementSpeedTracker movementTracker = ClientContext.movementSpeedTracker;
         double speed = movementTracker.getCurrentSpeed();

         double distancePerSecond = speed / 3.6D;

         this.distanceTravelled = previousDistance
            + distancePerSecond / 20.0D;
         double distanceSnapshot = this.distanceTravelled;

         if (distanceSnapshot >= 1000.0D) {
            this.distanceTravelled = 0.0;
         }

         Setting<Boolean> moveSettingSnapshot = this.moveSetting;
         Boolean moveValue = moveSettingSnapshot.getValue();
         if (moveValue) {
            distanceSnapshot = this.distanceTravelled;

            if (distanceSnapshot >= 1.0D) {
               ElapsedTimer delayTimer = this.announcementTimer;

               double millisPerSecond = 1000.0D;
               Setting<Double> delaySettingSnapshot = this.delaySetting;
               Double delayValue = delaySettingSnapshot.getValue();
               long delayMillis = (long)(millisPerSecond * delayValue);
               if (delayTimer.hasElapsed(delayMillis)) {
                  String template = this.chooseMovementMessage();

                  DecimalFormat distanceFormat = new DecimalFormat("0.00");
                  double announcedDistance = this.distanceTravelled;
                  String message = template.replace("{blocks}", distanceFormat.format(announcedDistance));

                  this.announce(message);
                  this.distanceTravelled = 0.0;
                  this.announcementTimer.reset();
               }
            }
         }
      }
   }

   private void scheduleAnnouncement(String message, MessageSignature signature) {
      ClientAccess.mc().executeIfPossible(() -> {
         Setting<Boolean> clientSideSettingSnapshot = this.clientSideSetting;
         Boolean clientSideValue = clientSideSettingSnapshot.getValue();
         if (clientSideValue) {
            ChatUtils.printChat(Component.literal(message).withStyle(style -> {
               Color color = new Color(
                  161,
                  161,
                  161
               );
               int colorValue = color.hashCode();
               return style.withColor(colorValue);
            }), signature);
         } else {
            if (ClientAccess.mc().player != null && ClientAccess.mc().player.connection != null) {
               ClientPacketListener connection = ClientAccess.mc().player.connection;
               connection.sendChat(message);
            }
         }
      });
   }

   @EventHandler
   private void announceEating(
      ItemUseEvent.BeforeFinish event
   ) {
      if (!this.isWorldUnavailable()) {
         int announceCount = MathUtils.randomInt(1, (6));
         Setting<Boolean> eatSettingSnapshot = this.eatSetting;
         Boolean eatValue = eatSettingSnapshot.getValue();
         if (eatValue) {
            if (event.getStack().has(DataComponents.FOOD)) {
               this.foodConsumed++;
               if (this.foodConsumed >= announceCount) {
                  ElapsedTimer timer = this.announcementTimer;

                  double millisPerSecond = 1000.0D;
                  Setting<Double> delaySettingSnapshot = this.delaySetting;
                  Double delayValue = delaySettingSnapshot.getValue();
                  long delayMillis = (long)(millisPerSecond * delayValue);
                  if (timer.hasElapsed(delayMillis)) {
                     String template = this.chooseEatingMessage();

                     int announcedCount = this.foodConsumed;
                     String countedMessage = template.replace("{amount}", String.valueOf(announcedCount));
                     ItemStack finishedStack = event.getStack();
                     Item food = finishedStack.getItem();
                     String message = countedMessage.replace("{name}", food.getName(finishedStack).getString());

                     this.announce(message);
                     this.foodConsumed = 0;
                     timer = this.announcementTimer;

                     timer.reset();
                  }
               }
            }
         }
      }
   }

   @EventHandler
   private void announceBlockBreak(MultiPlayerGameModeDestroyBlockEvent event) {
      if (!this.isWorldUnavailable()) {
         int announceCount = MathUtils.randomInt(1, (6));
         this.blocksBroken++;
         Setting<Boolean> breakSettingSnapshot = this.breakSetting;
         Boolean breakValue = breakSettingSnapshot.getValue();
         if (breakValue && this.blocksBroken >= announceCount) {
            ElapsedTimer timer = this.announcementTimer;

            double millisPerSecond = 1000.0D;
            Setting<Double> delaySettingSnapshot = this.delaySetting;
            Double delayValue = delaySettingSnapshot.getValue();
            long delayMillis = (long)(millisPerSecond * delayValue);
            if (timer.hasElapsed(delayMillis)) {
               String[] blockNames = new String[4];
               BlockPos position = event.getPos();

               Block block = BlockInteractionUtils.getBlock(
                  position
               );
               blockNames[0] = block.getName().getString();

               blockNames[1] = "Air";

               blockNames[(2)] = "Bedrock";

               blockNames[3] = "Barrier";

               String template = this.chooseBreakingMessage();

               int announcedCount = this.blocksBroken;
               String countedMessage = template.replace(
                  "{amount}",
                  String.valueOf(announcedCount)
               );

               Random random = new Random();
               int blockNameCount = blockNames.length;
               String message = countedMessage.replace("{name}", blockNames[random.nextInt(blockNameCount)]);

               this.announce(message);
               this.blocksBroken = 0;
               timer = this.announcementTimer;

               timer.reset();
            }
         }
      }
   }

   @EventHandler
   private void resetDelayAfterChat(
      PacketEvent.Send event
   ) {
      // Manual chat AND manual commands both count as recent player activity;
      // commands travel as ServerboundChatCommandPacket (see
      // ChatUtils.sendChatOrCommand), so checking only ServerboundChatPacket
      // let the announcement timer fire immediately after a typed command.
      if (event.getPacket() instanceof ServerboundChatPacket
         || event.getPacket() instanceof ServerboundChatCommandPacket) {
         this.announcementTimer.reset();
      }
   }

   private boolean shouldAnnounceRelationship(SocialRole relationship) {
      Setting<Boolean> friendsSettingSnapshot = this.friendsSetting;
      Boolean friendsValue = friendsSettingSnapshot.getValue();
      if (!friendsValue && relationship == SocialRole.FRIEND) {
         return false;
      }

      Setting<Boolean> enemiesSettingSnapshot = this.enemiesSetting;
      Boolean enemiesValue = enemiesSettingSnapshot.getValue();
      if (!enemiesValue && relationship == SocialRole.ENEMY) {
         return false;
      }

      Setting<Boolean> othersSettingSnapshot = this.othersSetting;
      Boolean othersValue = othersSettingSnapshot.getValue();
      return othersValue || relationship != null;
   }

   @EventHandler
   private void announcePlayerListChanges(
      PacketEvent.Receive event
   ) {
      // Receive is posted from the network thread, but the player list and
      // the social registry below are client-thread state. Hop over first:
      // the vanilla packet handler is queued after this event, so the player
      // is still listed when the deferred task runs.
      if (!ClientAccess.mc().isSameThread()) {
         ClientAccess.mc().execute(() -> this.announcePlayerListChanges(event));
         return;
      }
      if (ClientAccess.mc().player == null || ClientAccess.mc().player.connection == null) {
         return;
      }
      Setting<Boolean> joinsSettingSnapshot = this.joinsSetting;
      Boolean joinsValue = joinsSettingSnapshot.getValue();
      if (joinsValue) {
         ElapsedTimer timer = this.announcementTimer;
         Setting<Double> delaySettingSnapshot = this.delaySetting;
         double delaySeconds = delaySettingSnapshot.getValue();
         TimeUnit seconds = TimeUnit.SECONDS;
         if (timer.hasElapsed(delaySeconds, seconds)) {
            if (event.getPacket() instanceof ClientboundPlayerInfoUpdatePacket joinPacket) {
               Iterator<Entry> joinEntries = joinPacket.newEntries().iterator();

               while (joinEntries.hasNext()) {
                  Entry entry = joinEntries.next();
                  if (entry.listed()) {
                     GameProfile joiningProfile = entry.profile();
                     String joiningName = joiningProfile.name();
                     if (joiningName == null) {
                        continue;
                     }
                     LocalPlayer localPlayer = ClientAccess.mc().player;
                     if (!joiningName.equals(localPlayer.getName().getString())) {
                        SocialRegistry joinRelationships = ClientContext.socialRegistry;

                        SocialRole joiningRelationship = joinRelationships.getRole(
                           joiningName
                        );
                        if (this.shouldAnnounceRelationship(joiningRelationship)) {
                           joinAnnouncement: {
                              Setting<Boolean> clientSideSettingSnapshot = this.clientSideSetting;
                              Boolean clientSideValue = clientSideSettingSnapshot.getValue();
                              if (clientSideValue) {
                                 Setting<Boolean> compactSettingSnapshot = this.compactSetting;
                                 Boolean compactValue = compactSettingSnapshot.getValue();
                                 if (compactValue) {
                                    joiningName = (joiningName) + " joined";
                                    if (joiningRelationship == SocialRole.FRIEND) {
                                       joiningName = (joiningName) + " [friend]";
                                    } else if (joiningRelationship == SocialRole.ENEMY) {
                                       joiningName = (joiningName) + " [enemy]";
                                    }

                                    String compactJoinMessage = joiningName;

                                    MessageSignature compactJoinSignature = ChatUtils.createSignature(-254721);
                                    this.scheduleAnnouncement(compactJoinMessage, compactJoinSignature);
                                    break joinAnnouncement;
                                 }
                              }

                              if (joiningRelationship == SocialRole.FRIEND) {
                                 joiningName = "My friend " + (joiningName);
                              }

                              String joinMessage = joiningName + " has joined the game!";

                              MessageSignature joinSignature = ChatUtils.createSignature(-254721);
                              this.scheduleAnnouncement(joinMessage, joinSignature);
                           }

                           timer = this.announcementTimer;

                           timer.reset();
                        }
                     }
                  }
               }
            }
            if (event.getPacket() instanceof ClientboundPlayerInfoRemovePacket leavePacket) {
               Iterator<UUID> departingIds = leavePacket.profileIds().iterator();

               while (departingIds.hasNext()) {
                  UUID departingId = departingIds.next();
                  ClientPacketListener connection = ClientAccess.mc().player.connection;
                  Iterator<PlayerInfo> onlinePlayers = connection.getListedOnlinePlayers().iterator();

                  while (onlinePlayers.hasNext()) {
                     PlayerInfo onlinePlayer = onlinePlayers.next();
                     GameProfile onlineProfile = onlinePlayer.getProfile();
                     if (onlineProfile.id().equals(departingId)) {
                        GameProfile departingProfile = onlinePlayer.getProfile();
                        String departingName = departingProfile.name();
                        if (departingName == null) {
                           continue;
                        }
                        SocialRegistry leaveRelationships = ClientContext.socialRegistry;

                        SocialRole departingRelationship = leaveRelationships.getRole(
                           departingName
                        );
                        if (this.shouldAnnounceRelationship(departingRelationship)) {
                           leaveAnnouncement: {
                              Setting<Boolean> leaveClientSideSetting = this.clientSideSetting;
                              Boolean leaveClientSideEnabled = leaveClientSideSetting.getValue();
                              if (leaveClientSideEnabled) {
                                 Setting<Boolean> leaveCompactSetting = this.compactSetting;
                                 Boolean leaveCompactEnabled = leaveCompactSetting.getValue();
                                 if (leaveCompactEnabled) {
                                    departingName = (departingName) + " left";
                                    if (departingRelationship == SocialRole.FRIEND) {
                                       departingName = (departingName) + " [friend]";
                                    } else if (departingRelationship == SocialRole.ENEMY) {
                                       departingName = (departingName) + " [enemy]";
                                    }

                                    String compactLeaveMessage = departingName;

                                    MessageSignature compactLeaveSignature = ChatUtils.createSignature(-254722);
                                    this.scheduleAnnouncement(compactLeaveMessage, compactLeaveSignature);
                                    break leaveAnnouncement;
                                 }
                              }

                              if (departingRelationship == SocialRole.FRIEND) {
                                 departingName = "My friend " + (departingName);
                              }

                              String leaveMessage = departingName + " has left the game!";

                              MessageSignature leaveSignature = ChatUtils.createSignature(-254722);
                              this.scheduleAnnouncement(leaveMessage, leaveSignature);
                           }

                           timer = this.announcementTimer;

                           timer.reset();
                        }
                     }
                  }
               }
            }

            return;
         }
      }
   }

   public AnnouncerModule() {
      super("Announcer", "Lets the others know what you're doing.", ModuleCategory.MISC, new String[0]);
      BooleanSetting clientSideOption = new BooleanSetting("ClientSide", false);
      clientSideOption.markVisibilityDependency();
      this.clientSideSetting = this.add(clientSideOption);
      this.compactSetting = this.add(new BooleanSetting("Compact", false).dependsOn(this.clientSideSetting));
      BooleanSetting joinsOption = new BooleanSetting("Joins", false);
      joinsOption.markVisibilityDependency();
      this.joinsSetting = this.add(joinsOption);
      this.friendsSetting = this.add(new BooleanSetting("Friends", true).dependsOn(this.joinsSetting));
      this.enemiesSetting = this.add(new BooleanSetting("Enemies", true).dependsOn(this.joinsSetting));
      this.othersSetting = this.add(new BooleanSetting("Others", true).dependsOn(this.joinsSetting));
      this.moveSetting = this.add(new BooleanSetting("Move", true));
      this.breakSetting = this.add(new BooleanSetting("Break", true));
      this.eatSetting = this.add(new BooleanSetting("Eat", true));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 10.0, 0.0, 30.0).withUnit("s"));
      this.announcementTimer = new ElapsedTimer();
      Setting<Double> delaySettingSnapshot = this.delaySetting;

      SettingLabelCondition minimumChoice = SettingLabelCondition.MIN;
      delaySettingSnapshot.setBoundaryLabel("None", minimumChoice);

      this.setDrawn(false);
   }

}
