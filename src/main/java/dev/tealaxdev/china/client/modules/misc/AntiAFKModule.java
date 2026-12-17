package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.utils.math.MathConstants;
import java.util.function.Predicate;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ChatMessageEvent;
import dev.tealaxdev.china.client.events.ConnectScreenConnectEvent;
import dev.tealaxdev.china.client.events.InputPressEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.MouseHandlerTurnPlayerEvent;
import dev.tealaxdev.china.client.managers.InputOverrideManager;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import dev.tealaxdev.china.mixin.MinecraftAccessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.InteractionHand;

public class AntiAFKModule extends Module {
   private final Setting<Float> delaySetting;
   private final Setting<Boolean> autoReplySetting;
   private final Setting<Boolean> jumpSetting;
   private final Setting<Boolean> sneakSetting;
   private final Setting<Boolean> rotateSetting;
   final Setting<Boolean> attackSetting;
   private final Setting<Boolean> onlySwingSetting;
   private final Setting<Boolean> moveSetting;
   private final ElapsedTimer idleTimer;
   private final ElapsedTimer actionTimer;
   private boolean jumpActionPending;
   private boolean sneakActionPending;
   private int moveTicksRemaining;
   private MoveDirection moveDirection = MoveDirection.NONE;

   private List<Runnable> createActions() {
      List<Runnable> actions = new ArrayList<>();
      Setting<Boolean> jumpSnapshot = this.jumpSetting;
      Boolean jumpEnabled = jumpSnapshot.getValue();
      if (jumpEnabled) {
         actions.add(() -> this.jumpActionPending = true);
      }

      Setting<Boolean> sneakSnapshot = this.sneakSetting;
      Boolean sneakEnabled = sneakSnapshot.getValue();
      if (sneakEnabled) {
         actions.add(() -> this.sneakActionPending = true);
      }

      Setting<Boolean> rotateSnapshot = this.rotateSetting;
      Boolean rotateEnabled = rotateSnapshot.getValue();
      if (rotateEnabled) {
         Random rotationRandom = new Random();
         actions.add(
            () -> {
               LocalPlayer rotationPlayerSnapshot = ClientAccess.mc().player;
               float yaw = rotationRandom.nextFloat(
                  MathConstants.FULL_TURN_DEGREES
               );
               rotationPlayerSnapshot.setYRot(yaw);
               rotationPlayerSnapshot = ClientAccess.mc().player;

               float pitch = rotationRandom.nextFloat(1.8e+02F)
                  - MathConstants.NINETY_DEGREES;
               rotationPlayerSnapshot.setXRot(pitch);
            }
         );
      }

      Setting<Boolean> attackSnapshot = this.attackSetting;
      Boolean attackEnabled = attackSnapshot.getValue();
      if (attackEnabled) {
         actions.add(() -> {
            Setting<Boolean> onlySwingSnapshot = this.onlySwingSetting;
            Boolean onlySwing = onlySwingSnapshot.getValue();
            if (onlySwing) {
               LocalPlayer swingPlayer = ClientAccess.mc().player;
               InteractionHand swingHand = InteractionHand.MAIN_HAND;
               swingPlayer.swing(swingHand);
            } else {
               ((MinecraftAccessor)ClientAccess.mc()).attack();
            }
         });
      }

      Setting<Boolean> moveSnapshot = this.moveSetting;
      Boolean moveEnabled = moveSnapshot.getValue();
      if (moveEnabled) {
         actions.add(this::beginRandomMove);
      }

      return actions;
   }

   /**
    * Starts a short burst of movement in a random direction. The keys are held
    * for a few ticks and released in {@link #tickMove()} so the player does not
    * keep walking forever.
    */
   private void beginRandomMove() {
      // A previous burst may still be running when the action timer fires
      // again; release its key first or it stays held forever.
      if (this.moveDirection != MoveDirection.NONE) {
         this.applyMove(this.moveDirection, false);
      }
      MoveDirection[] directions = MoveDirection.values();
      // Index 0 is NONE, skip it.
      this.moveDirection = directions[1 + new Random().nextInt(directions.length - 1)];
      this.moveTicksRemaining = 10 + new Random().nextInt(10);
   }

   private void tickMove() {
      if (this.moveTicksRemaining <= 0) {
         return;
      }
      this.applyMove(this.moveDirection, true);
      this.moveTicksRemaining--;
      if (this.moveTicksRemaining <= 0) {
         this.applyMove(this.moveDirection, false);
         this.moveDirection = MoveDirection.NONE;
      }
   }

   private void applyMove(MoveDirection direction, boolean pressed) {
      InputOverrideManager overrides = ClientContext.inputOverrides;
      switch (direction) {
         case FORWARD -> overrides.requestForward(pressed);
         case BACK -> overrides.requestBack(pressed);
         case LEFT -> overrides.requestLeft(pressed);
         case RIGHT -> overrides.requestRight(pressed);
         case NONE -> {
         }
      }
   }

   private boolean isIdle() {
      ElapsedTimer timerSnapshot = this.idleTimer;
      Setting<Float> delaySnapshot = this.delaySetting;
      float delaySeconds = delaySnapshot.getValue();

      long delayMillis = (long)(delaySeconds * 1e+03F);

      return timerSnapshot.hasElapsed(delayMillis);
   }

   /**
    * Held keys are continuous activity. The reference checks every key binding
    * each tick; relying on press events alone would mark a player who keeps a
    * movement key held as AFK after the delay and fire actions under their feet.
    */
   private boolean hasHeldMovementInput() {
      return ClientAccess.mc().options.keyUp.isDown()
         || ClientAccess.mc().options.keyDown.isDown()
         || ClientAccess.mc().options.keyLeft.isDown()
         || ClientAccess.mc().options.keyRight.isDown()
         || ClientAccess.mc().options.keyJump.isDown()
         || ClientAccess.mc().options.keyShift.isDown()
         || ClientAccess.mc().options.keySprint.isDown()
         || ClientAccess.mc().options.keyAttack.isDown()
         || ClientAccess.mc().options.keyUse.isDown();
   }

   @Override
   public void onEnable() {
      this.idleTimer.reset();
      this.actionTimer.reset();
   }

   @Override
   public void onDisable() {
      // A queued jump/sneak request is consumed on the next local-player tick.
      // If the module is turned off before that tick the flag stays set and
      // fires as soon as the module is enabled again.
      this.jumpActionPending = false;
      this.sneakActionPending = false;
      // Release a held movement key, otherwise the player keeps walking after
      // the module is disabled.
      if (this.moveDirection != MoveDirection.NONE) {
         this.applyMove(this.moveDirection, false);
      }
      this.moveDirection = MoveDirection.NONE;
      this.moveTicksRemaining = 0;
   }

   @EventHandler
   private void onConnectScreenConnectEvent(ConnectScreenConnectEvent event) {
      // The module stays enabled across servers; without this the timers from
      // the previous session can fire an action on the first tick after join.
      this.idleTimer.reset();
      this.actionTimer.reset();
   }

   @EventHandler
   private void onInputActivity(InputPressEvent event) {
      this.idleTimer.reset();
   }

   @EventHandler
   private void onMouseHandlerTurnPlayerEvent(MouseHandlerTurnPlayerEvent event) {
      this.idleTimer.reset();
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      this.tickMove();
      if (this.hasHeldMovementInput()) {
         this.idleTimer.reset();
      }
      if (!this.isIdle()) {
         return;
      }

      ElapsedTimer timerCapture = this.actionTimer;
      Setting<Float> delaySnapshot = this.delaySetting;
      Float delayValue = delaySnapshot.getValue();
      double delaySecondsCapture = delayValue.floatValue();
      TimeUnit delayUnit = TimeUnit.SECONDS;

      if (timerCapture.hasElapsed(delaySecondsCapture, delayUnit)) {
         List<Runnable> actions = this.createActions();
         Collections.shuffle(actions);
         if (!actions.isEmpty()) {
            actions.get(0).run();
         }

         timerCapture = this.actionTimer;

         timerCapture.reset();
      }

      if (this.jumpActionPending) {
         InputOverrideManager jumpOverridesSnapshot = ClientContext.inputOverrides;
         jumpOverridesSnapshot.requestJump((true));
      }

      if (this.sneakActionPending) {
         InputOverrideManager sneakOverridesSnapshot = ClientContext.inputOverrides;
         sneakOverridesSnapshot.requestSneak(true);
      }

      this.jumpActionPending = this.sneakActionPending = false;
   }

   @EventHandler(priority = 100)
   private void onIncomingMessage(ChatMessageEvent event) {
      if (event.isCancelled()) {
         return;
      }
      Setting<Boolean> autoReplySnapshot = this.autoReplySetting;
      Boolean autoReplyEnabled = autoReplySnapshot.getValue();
      if (!autoReplyEnabled) {
         return;
      }
      if (!this.isIdle()) {
         return;
      }
      if (event.getStage() != EventStage.Pre || event.getMessage() == null) {
         return;
      }
      String messageCapture = event.getMessage().getString();
      if (!ChatUtils.isIncomingWhisper(messageCapture)) {
         return;
      }

      BlockableEventLoop<?> replyClient = ClientAccess.mc();
      Runnable replyAction = () -> {
         // executeIfPossible() defers this to the client thread; the player can
         // disconnect between the chat event and the actual reply.
         LocalPlayer replyPlayer = ClientAccess.mc().player;
         if (replyPlayer == null || replyPlayer.connection == null) {
            return;
         }
         ClientPacketListener replyConnectionCapture = replyPlayer.connection;
         String playerName = replyPlayer.getName().getString();
         double randomSample = Math.random();
         double replySuffixValue = randomSample * 10000.0D;
         int replySuffix = (int)Math.floor(replySuffixValue);
         String replyCommand = "r Hello! This is auto reply talking. \u0001 is currently AFK :'). [\u0001]";

         replyCommand = replyCommand.replaceFirst("\u0001", java.util.regex.Matcher.quoteReplacement(String.valueOf(playerName)));
         replyCommand = replyCommand.replaceFirst("\u0001", Integer.toString(replySuffix));
         replyConnectionCapture.sendCommand(replyCommand);
      };
      replyClient.executeIfPossible(replyAction);
   }

   public AntiAFKModule() {
      super("AntiAFK", "Prevents you from being kicked for AFK-ing.", ModuleCategory.MISC, new String[0]);
      this.delaySetting = this.add(new NumberSetting<>("Delay", 15.0F, 1.0F, 60.0F).withUnit("s"));
      Boolean autoReplyDefault = false;
      this.autoReplySetting = this.add(new BooleanSetting("AutoReply", autoReplyDefault));
      Boolean jumpDefault = false;
      this.jumpSetting = this.add(new BooleanSetting("Jump", jumpDefault));
      Boolean sneakDefault = false;
      this.sneakSetting = this.add(new BooleanSetting("Sneak", sneakDefault));
      Boolean moveDefault = false;
      this.moveSetting = this.add(new BooleanSetting("Move", moveDefault));
      Boolean rotateDefault = false;
      this.rotateSetting = this.add(new BooleanSetting("Rotate", rotateDefault));
      Boolean attackDefault = false;
      this.attackSetting = this.add(new BooleanSetting("Attack", attackDefault));
      Predicate<Object> onlySwingVisible = ignored -> this.attackSetting.getValue();
      Boolean onlySwingDefault = false;
      this.onlySwingSetting = this.add(new BooleanSetting("OnlySwing", onlySwingDefault, onlySwingVisible));
      this.idleTimer = new ElapsedTimer();
      this.actionTimer = new ElapsedTimer();
   }

   private enum MoveDirection {
      NONE,
      FORWARD,
      BACK,
      LEFT,
      RIGHT
   }

}
