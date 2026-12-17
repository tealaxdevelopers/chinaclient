package dev.tealaxdev.china.client.modules.combat;


import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.utils.movement.MovementPhysics;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.network.InteractPacketUtils;
import dev.tealaxdev.china.client.utils.movement.WallsVelocityHandler;
import dev.tealaxdev.china.client.utils.inventory.ItemUtils;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.Setting;

import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
//#if MC_1_21_11
//#else
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
//#endif
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.tags.ItemTags;
//#if MC_1_21_11
import net.minecraft.util.thread.BlockableEventLoop;
//#else
//#endif
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class CriticalsModule extends Module {
   private static AuraModule auraModule;
   private final Setting<ModeChoice> modeSetting;
   private final Setting<Boolean> pauseOnMoveSetting;
   private final Setting<Boolean> onlyFullSetting;
   private final Setting<Boolean> onlyWeaponSetting;
   private final Setting<Boolean> stopSprintSetting;
   private boolean pendingPositionCorrection;
   private boolean sprintStoppedForCritical;

   private boolean isCriticalWeapon(ItemStack stack) {
      Item mace = Items.MACE;

      if (stack.is(mace)) {
         return true;
      }
      return ItemUtils.isSword(stack) || ItemUtils.isAxe(stack) || stack.is(ItemTags.PICKAXES);
   }

   private float clampPitch(float pitch) {
      float lowerBound = -MathConstants.NINETY_DEGREES;
      float upperBound = MathConstants.NINETY_DEGREES;
      return Math.clamp(pitch, lowerBound, upperBound);
   }

   @Override
   public String getInfo() {
      return (this.modeSetting.getValue()).getName();
   }

   protected boolean canPerformCritical() {
      if (this.onlyWeaponSetting.getValue()) {
         ItemStack heldStack = ClientAccess.mc().player.getMainHandItem();
         if (!this.isCriticalWeapon(heldStack)) {
            return false;
         }
      }

      movementGate: {
         if (!this.pauseOnMoveSetting.getValue()) {
            if (this.modeSetting.getValue() != CriticalsModule.ModeChoice.GRIMV3) {
               break movementGate;
            }
         }
         if (MovementPhysics.isLocalPlayerMoving()) {
            return false;
         }
      }

      if (this.modeSetting.getValue() == CriticalsModule.ModeChoice.GRIMV3) {
         if (this.onlyFullSetting.getValue()) {
            double eyeY = ClientAccess.mc().player.getEyeY();
            if (!WallsVelocityHandler.hasPlayerCollisionAtHeight(eyeY)) {
               return false;
            }
         }

         if (ClientAccess.mc().player.onGround()) {
            if (WallsVelocityHandler.hasUsableGroundCollision()) {
               return true;
            }
         }
         return false;
      } else {
         if (this.modeSetting.getValue() == CriticalsModule.ModeChoice.GRIM) {
            // Grim mode only works airborne: on the ground the downward
            // packet is clipped by the ground collision, so the server adds
            // no fall distance and the hit can never be critical.
            return !ClientAccess.mc().player.onGround();
         }

         if (ClientAccess.mc().player.onGround() && ClientAccess.mc().player.verticalCollision) {
            if (!ClientAccess.mc().player.isInLava()) {
               if (!ClientAccess.mc().player.isInWater()) {
                  return true;
               }
            }
         }
         return false;
      }
   }

   @Override
   public void onDisable() {
      // A queued Grim v3 correction would otherwise fire on the next enable.
      this.pendingPositionCorrection = false;
   }

   public CriticalsModule.ModeChoice getMode() {
      return this.modeSetting.getValue();
   }

   @EventHandler
   private void onLocalPlayerPreTick(LocalPlayerPreTickEvent ignoredEvent) {
      float[] rotations = new float[2];
      LocalPlayer yawSource = ClientAccess.mc().player;

      rotations[0] = yawSource.getYRot();
      LocalPlayer pitchSource = ClientAccess.mc().player;
      rotations[1] = pitchSource.getXRot();

      if (auraModule != null && auraModule.isToggled() && auraModule.getTarget() != null) {
         rotations = RotationManager.getRotationsToEntity(auraModule.getTarget());
      }

      if (this.pendingPositionCorrection) {
         double playerX = ClientAccess.mc().player.getX();
         double x = playerX + 9.999999747378752e-05D;

         double y = ClientAccess.mc().player.getY();

         double z = ClientAccess.mc().player.getZ();
         float yaw = rotations[0];
         float pitch = rotations[1];
         float pitchAdjustment = AntiCheatModule.ROTATION_JITTER_STEP;
         pitch -= pitchAdjustment * 2.0F;

         float clampedPitch = this.clampPitch(pitch);

         PacketSender.sendPositionRotation(x, y, z, yaw, clampedPitch, true);
         this.pendingPositionCorrection = false;
      }
   }

   @EventHandler
   private void onConnectionSendPacketEvent(PacketEvent.Send event) {
//#if MC_1_21_11
      if (event.getPacket() instanceof ServerboundInteractPacket packet) {
         if (this.shouldApplyCritical(packet)) {
            Entity target = InteractPacketUtils.getEntity(packet);
            if (target == null) {
               return;
            }
            if (!event.isCancelled()) {
               this.stopSprintForCritical();
               this.performCritical();
            }
            BlockableEventLoop executor = ClientAccess.mc();
            Runnable criticalEffect = () -> {
               if (ClientAccess.mc().player != null) {
                  ClientAccess.mc().player.crit(target);
               }
            };
//#else
      if (event.getPacket() instanceof ServerboundAttackPacket attackPacket) {
         this.handleAttackForCritical(InteractPacketUtils.getEntity(attackPacket.entityId()), event);
      } else if (event.getPacket() instanceof ServerboundInteractPacket packet
         && InteractPacketUtils.getAction(packet) == InteractPacketUtils.Action.ATTACK) {
         this.handleAttackForCritical(InteractPacketUtils.getEntity(packet), event);
      }
   }
//#endif

//#if MC_1_21_11
            executor.execute(criticalEffect);
         }
//#else
   private void handleAttackForCritical(Entity target, PacketEvent.Send event) {
      if (target == null) {
         return;
      }
      if (!this.shouldApplyCritical(target)) {
         return;
      }
      if (!event.isCancelled()) {
         this.stopSprintForCritical();
         this.performCritical();
//#endif
      }
//#if MC_1_21_11
//#else
      ClientAccess.mc().execute(() -> {
         if (ClientAccess.mc().player != null) {
            ClientAccess.mc().player.crit(target);
         }
      });
//#endif
   }

   protected void performCritical() {
      float[] rotations = new float[2];
      LocalPlayer yawSource = ClientAccess.mc().player;

      rotations[0] = yawSource.getYRot();
      LocalPlayer pitchSource = ClientAccess.mc().player;
      rotations[1] = pitchSource.getXRot();

      if (auraModule != null && auraModule.isToggled() && auraModule.getTarget() != null) {
         rotations = RotationManager.getRotationsToEntity(auraModule.getTarget());
      }

      switch ((this.modeSetting.getValue())) {
         case VANILLA:
            // Classic NCP crit: lift off the ground and descend in two steps so
            // the server accumulates fall distance while onGround stays false.
            if (ClientAccess.mc().player.onGround() && !ClientAccess.mc().options.keyJump.isDown()) {
               double jitter = 1.0E-7D + 1.0E-7D * (1.0D + Math.random() * (Math.random() < 0.5D ? 34.0D : 43.0D));
               double[] vanillaOffsets = new double[3];
               vanillaOffsets[0] = 0.1016D + jitter * 3.0D;
               vanillaOffsets[1] = 0.0202D + jitter * 2.0D;
               vanillaOffsets[2] = 3.239E-4D + jitter;
               this.sendPositionOffsets(vanillaOffsets);
            }
            break;
         case NCP:
            LocalPlayer ncpPlayer = ClientAccess.mc().player;

            if (PlayerStateUtils.isInCobweb(ncpPlayer)) {
               double[] offsets = new double[3];
               offsets[0] = 1.1e-7F;
               offsets[1] = 1.1e-8F;
               offsets[2] = 0.0D;
               this.sendPositionOffsets(offsets);
            } else {
               double[] offsets = new double[2];
               offsets[0] = 1.1e-7F;
               offsets[1] = 1.1e-8F;
               this.sendPositionOffsets(offsets);
            }
            break;
         case GRIM:
            LocalPlayer grimXSource = ClientAccess.mc().player;
            double grimX = grimXSource.getX();
            LocalPlayer grimYSource = ClientAccess.mc().player;
            double grimPlayerY = grimYSource.getY();
            double grimY = grimPlayerY - 1e-06D;
            LocalPlayer grimZSource = ClientAccess.mc().player;
            double grimZ = grimZSource.getZ();
            float grimYaw = rotations[0];
            float grimPitch = rotations[1];
            boolean grimOnGround = false;
            PacketSender.sendPositionRotation(grimX, grimY, grimZ, grimYaw, grimPitch, grimOnGround);
            break;
         case GRIMV3:
            LocalPlayer firstXSource = ClientAccess.mc().player;
            double firstX = firstXSource.getX();
            LocalPlayer firstYSource = ClientAccess.mc().player;
            double firstPlayerY = firstYSource.getY();
            double firstY = firstPlayerY + 0.0626D;
            LocalPlayer firstZSource = ClientAccess.mc().player;
            double firstZ = firstZSource.getZ();
            float firstYaw = rotations[0];
            float firstPitch = rotations[1] + AntiCheatModule.ROTATION_JITTER_STEP;
            float firstClampedPitch = this.clampPitch(firstPitch);
            boolean firstOnGround = false;
            PacketSender.sendPositionRotation(firstX, firstY, firstZ, firstYaw, firstClampedPitch, firstOnGround);

            LocalPlayer secondXSource = ClientAccess.mc().player;
            double secondX = secondXSource.getX();
            LocalPlayer secondYSource = ClientAccess.mc().player;
            double secondPlayerY = secondYSource.getY();
            double secondY = secondPlayerY + 0.0455D;
            LocalPlayer secondZSource = ClientAccess.mc().player;
            double secondZ = secondZSource.getZ();
            float secondYaw = rotations[0];
            float secondPitch = rotations[1] - AntiCheatModule.ROTATION_JITTER_STEP;
            float secondClampedPitch = this.clampPitch(secondPitch);
            boolean secondOnGround = false;
            PacketSender.sendPositionRotation(secondX, secondY, secondZ, secondYaw, secondClampedPitch, secondOnGround);
            this.pendingPositionCorrection = true;
            break;
         case PACKET:
            // The server only accumulates fallDistance when the client moves
            // DOWN with onGround=false. The first packet lifts the server-side
            // player off the ground (that upward move resets fall distance),
            // the second moves it back to the real Y, which adds 0.0625 to
            // fallDistance while leaving onGround false. The attack packet
            // sent right after then satisfies the server-side crit check.
            double[] offsets = new double[2];
            offsets[0] = 0.0625101D;
            offsets[1] = 0.0D;
            this.sendPositionOffsets(offsets);
      }
   }

   private void sendPositionOffsets(double... offsets) {
      for (double offset : offsets) {
         double x = ClientAccess.mc().player.getX();

         double y = ClientAccess.mc().player.getY() + offset;

         double z = ClientAccess.mc().player.getZ();

         PacketSender.sendPosition(x, y, z, false);
      }
   }

   /**
    * Clears the server-side sprint flag around the critical attack.
    * Player.attack only grants a critical hit when the server player is not
    * sprinting, so a sprinting attack can never crit no matter what position
    * packets were sent. The restart is queued on the client executor so it is
    * written after the attack packet, and it is skipped when the player really
    * stopped sprinting in the meantime (the client sends its own packet then).
    */
   private void stopSprintForCritical() {
      if (!this.stopSprintSetting.getValue()) {
         return;
      }
      // The setting is only shown for the packet-crit modes; keep the
      // behaviour in sync so a value left over from another mode cannot alter
      // the Grim / 2b2t sequences, which tune their own packet flows.
      ModeChoice mode = this.modeSetting.getValue();
      if (mode != ModeChoice.PACKET && mode != ModeChoice.NCP) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || !player.isSprinting()) {
         return;
      }
      if (!this.sprintStoppedForCritical) {
         PacketSender.sendPlayerCommand(ServerboundPlayerCommandPacket.Action.STOP_SPRINTING);
         this.sprintStoppedForCritical = true;
      }
      ClientAccess.mc().execute(() -> {
         if (!this.sprintStoppedForCritical) {
            return;
         }
         this.sprintStoppedForCritical = false;
         LocalPlayer current = ClientAccess.mc().player;
         if (current != null && current.isSprinting()) {
            PacketSender.sendPlayerCommand(ServerboundPlayerCommandPacket.Action.START_SPRINTING);
         }
      });
   }

//#if MC_1_21_11
   private boolean shouldApplyCritical(ServerboundInteractPacket packet) {
      if (InteractPacketUtils.getAction(packet)
         == InteractPacketUtils.Action.ATTACK) {
         if (this.canPerformCritical()) {
            Entity target = InteractPacketUtils.getEntity(packet);

            if (auraModule != null
               && auraModule.isToggled()
               && this.modeSetting.getValue() != CriticalsModule.ModeChoice.GRIM) {
               return false;
            }
            if (target != null) {
               if (target.isAlive() && !(target instanceof EndCrystal)) {
                  return true;
               }
            }
            return false;
         }
//#else
   private boolean shouldApplyCritical(Entity target) {
      if (!this.canPerformCritical()) {
         return false;
//#endif
      }
//#if MC_1_21_11
      return false;
//#else
      // Match the 1.21.11 path: Aura already schedules its own critical
      // timing (AuraAttackReadiness), so do not inject extra position
      // packets for Aura's attack packets.
      if (auraModule != null
         && auraModule.isToggled()
         && this.modeSetting.getValue() != CriticalsModule.ModeChoice.GRIM) {
         return false;
      }
      return target != null && target.isAlive() && !(target instanceof EndCrystal);
//#endif
   }

   public static void bindModules(ModuleRegistry registry) {
      auraModule = (AuraModule)registry.getModule(
         AuraModule.class
      );
   }

   public CriticalsModule() {
      super("Criticals", "Turns your hits into critical ones.", ModuleCategory.COMBAT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", ModeChoice.PACKET));
      this.pauseOnMoveSetting = this.add(new BooleanSetting("PauseOnMove", false));
      this.onlyFullSetting = this.add(new BooleanSetting("OnlyFull", false));
      this.onlyWeaponSetting = this.add(new BooleanSetting("OnlyWeapon", true));
      this.stopSprintSetting = this.add(new BooleanSetting("StopSprint", true));
      this.pauseOnMoveSetting.addVisibilityPredicate((Predicate<Boolean>) unused -> {
         Setting<ModeChoice> modeSource = this.modeSetting;
         return modeSource.getValue() != ModeChoice.GRIMV3;
      });
      this.stopSprintSetting.addVisibilityPredicate((Predicate<Boolean>) unused -> {
         Setting<ModeChoice> modeSource = this.modeSetting;
         return modeSource.getValue() == ModeChoice.PACKET || modeSource.getValue() == ModeChoice.NCP;
      });
      this.onlyFullSetting.addVisibilityPredicate((Predicate<Boolean>) unused -> {
         Setting<ModeChoice> modeSource = this.modeSetting;
         return modeSource.getValue() == ModeChoice.GRIMV3;
      });
   }

   public enum ModeChoice implements NamedEntry {
      PACKET("Packet"),
      NCP("NCP"),
      VANILLA("Vanilla"),
      GRIM("Grim"),
      GRIMV3("2b2t");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      ModeChoice(String displayName) {
         this.displayName = displayName;
      }
   }
}

//#if MC_1_21_11

//#else
//#endif
