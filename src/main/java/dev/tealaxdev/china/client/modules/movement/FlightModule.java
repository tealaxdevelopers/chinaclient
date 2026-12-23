package dev.tealaxdev.china.client.modules.movement;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;
import dev.tealaxdev.china.client.events.LocalPlayerSendPositionEvent;
import dev.tealaxdev.china.client.utils.movement.MovementPhysics;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.entity.player.Abilities;
//#if MC_1_21_5
import net.minecraft.nbt.CompoundTag;
//#else
import net.minecraft.world.entity.player.Abilities.Packed;
//#endif
import net.minecraft.world.entity.player.Input;

public class FlightModule extends Module {
   private final Setting<ModeChoice> modeSetting;
   private final Setting<Float> speedSetting;
   private final Setting<Float> verticalSetting;
   private final Setting<Float> glideSetting;
   private final Setting<Boolean> antiKickSetting;
   public final Setting<Boolean> accelerateSetting;
   public final Setting<Float> startSpeedSetting;
   public final Setting<Float> timeSetting;
//#if MC_1_21_5
   private CompoundTag savedAbilities;
//#else
   private Packed savedAbilities;
//#endif
   private LocalPlayer savedAbilitiesOwner;
   private long accelerationStartTimeMillis;

   protected double computeFlightSpeed() {
      if (this.accelerateSetting.getValue() && this.modeSetting.getValue() != ModeChoice.JETPACK) {
         return MovementPhysics.accelerateTo(
            this.speedSetting.getValue(), this.startSpeedSetting.getValue(),
            this.timeSetting.getValue(), this.accelerationStartTimeMillis
         );
      }
      return this.speedSetting.getValue();
   }

   private void saveAbilities() {
      this.savedAbilitiesOwner = ClientAccess.mc().player;
      //#if MC_1_21_5
      this.savedAbilities = new CompoundTag();
      ClientAccess.mc().player.getAbilities().addSaveData(this.savedAbilities);
      //#else
      this.savedAbilities = ClientAccess.mc().player.getAbilities().pack();
      //#endif
   }

   private void restoreAbilities() {
      LocalPlayer player = ClientAccess.mc().player;
      if (this.savedAbilities != null && this.savedAbilitiesOwner == player) {
         //#if MC_1_21_5
         player.getAbilities().loadSaveData(this.savedAbilities);
         //#else
         player.getAbilities().apply(this.savedAbilities);
         //#endif
      } else if (player != null) {
         // No snapshot, or one taken from a player instance of an earlier
         // connection: applying it would overwrite the new player's abilities
         // with the old world's values. VANILLA flight still forced flying and
         // its speed on the current player every tick, so undo those with
         // defaults instead of leaving the player hovering.
         Abilities abilities = player.getAbilities();
         if (!player.isCreative() && !player.isSpectator()) {
            abilities.flying = false;
         }
         abilities.setFlyingSpeed(0.05F);
      }
      this.savedAbilities = null;
      this.savedAbilitiesOwner = null;
   }

   @Override
   public String getInfo() {
      try {
         return FontRenderer.capitalize(this.modeSetting.getValue());
      } catch (Exception failure) {
         return null;
      }
   }

   @Override
   public void onEnable() {
      if (!this.isWorldUnavailable() && this.modeSetting.getValue() == FlightModule.ModeChoice.VANILLA) {
         this.saveAbilities();
      }

      this.accelerationStartTimeMillis = System.currentTimeMillis();
      this.modeSetting.getValue().resetState();
   }

   @Override
   public void onDisable() {
      if (this.modeSetting.getValue() == FlightModule.ModeChoice.VANILLA) {
         this.restoreAbilities();
      }
   }

   @EventHandler
   private void onLocalPlayerSendPositionEvent(LocalPlayerSendPositionEvent event) {
      FlightModule.ModeChoice mode = this.modeSetting.getValue();
      mode.handleSendPosition(this, event);
   }

   @EventHandler
   private void onLocalPlayerMoveEvent(LocalPlayerMoveEvent event) {
      if (!MovementPhysics.isLocalPlayerMoving()) {
         this.accelerationStartTimeMillis = System.currentTimeMillis();
      }

      FlightModule.ModeChoice mode = this.modeSetting.getValue();
      mode.handleMovement(this, event);
      // AntiKick is only exposed for STATIC; a value left over from another
      // mode must not jitter VANILLA/SOURCE flight.
      if (mode == ModeChoice.STATIC && this.antiKickSetting.getValue()) {
         if (ClientAccess.mc().player.onGround()) {
            return;
         }
         double verticalOffset = 0.04D;
         int playerTicks = ClientAccess.mc().player.tickCount;

         if (playerTicks % 2 == 0) {
            verticalOffset = -verticalOffset;
         }

         // setY mutates the movement vector in place, which for MoverType.SELF
         // is the player's own delta movement. Adding the offset a second time
         // on top of that doubled the anti-kick jitter, so assign the final
         // value instead (same shape as the jump/shift branches above).
         double eventY = event.getY() + verticalOffset;
         event.setY(eventY);
         ClientAccess.mc().player.setDeltaMovement(
            ClientAccess.mc().player.getDeltaMovement().with(Axis.Y, eventY)
         );
      }
   }

   @EventHandler
   public void onPacketReceive(
      PacketEvent.Receive event
   ) {
      if (event.getPacket() instanceof ClientboundPlayerPositionPacket) {
         this.accelerationStartTimeMillis = System.currentTimeMillis();
      }
   }

   public FlightModule() {
      super("Flight", "Allows you to fly using magic.", ModuleCategory.MOVEMENT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", ModeChoice.VANILLA));
      this.speedSetting = this.add(new NumberSetting<>("Speed", 1.0F, 0.1F, 10.0F));
      this.verticalSetting = this.add(new NumberSetting<>("Vertical", 1.0F, 0.0F, 5.0F));
      this.glideSetting = this.add(new NumberSetting<>("Glide", 0.0F, 0.0F, 5.0F));
      this.antiKickSetting = this.add(new BooleanSetting("AntiKick", false));
      this.accelerateSetting = this.add(new BooleanSetting("Accelerate", false).markVisibilityDependency());
      this.startSpeedSetting = this.add(new NumberSetting<>("StartSpeed", 1.0F, 0.0F, 5.0F).dependsOn(this.accelerateSetting));
      this.timeSetting = this.add(new NumberSetting<>("Time", 1.0F, 0.1F, 10.0F).withUnit("s").dependsOn(this.accelerateSetting));
      this.verticalSetting.addVisibilityPredicate(ignored -> this.modeSetting.getValue() == ModeChoice.STATIC);
      this.glideSetting.addVisibilityPredicate(ignored -> this.modeSetting.getValue() == ModeChoice.STATIC);
      this.antiKickSetting.addVisibilityPredicate(ignored -> this.modeSetting.getValue() == ModeChoice.STATIC);
      this.accelerateSetting.addVisibilityPredicate(ignored -> this.modeSetting.getValue() != ModeChoice.JETPACK);
      this.startSpeedSetting.addVisibilityPredicate(ignored -> this.modeSetting.getValue() != ModeChoice.JETPACK);
      this.timeSetting.addVisibilityPredicate(ignored -> this.modeSetting.getValue() != ModeChoice.JETPACK);
      this.antiKickSetting.addVisibilityPredicate(ignored -> this.modeSetting.getValue() != ModeChoice.JETPACK);
      this.speedSetting.disableNumericBounds();
      this.verticalSetting.disableNumericBounds();
      this.modeSetting.setChangeCallback(() -> {
         if (this.isToggled()) {
            if (this.modeSetting.getValue() == ModeChoice.VANILLA) {
               if (!this.isWorldUnavailable()) {
                  this.saveAbilities();
               }
            } else {
               this.restoreAbilities();
            }
         }
      });
   }

   public enum ModeChoice implements NamedEntry {
      VANILLA("Vanilla") {
         @Override
         public void handleMovement(
            FlightModule module, LocalPlayerMoveEvent event
         ) {
            ClientAccess.mc().player.getAbilities().flying = true;
            Abilities abilities = ClientAccess.mc().player.getAbilities();
            float flyingSpeed = (float)(module.computeFlightSpeed() * 0.05F);
            abilities.setFlyingSpeed(flyingSpeed);
         }
      },
      STATIC("Static") {
         private int jumpTicks;

         @Override
         public void resetState() {
            this.jumpTicks = 0;
         }

         @Override
         public void handleMovement(FlightModule module, LocalPlayerMoveEvent event) {
            double verticalSpeed = module.verticalSetting.getValue();
            LocalPlayer player = ClientAccess.mc().player;
            if (player.input.keyPresses.jump()) {
               this.jumpTicks++;
               if (module.antiKickSetting.getValue()) {
                  if (this.jumpTicks >= 17) {
                     verticalSpeed = -0.15;
                  }
                  if (this.jumpTicks >= 21) {
                     this.jumpTicks = 0;
                  }
               }
               event.setY(verticalSpeed);
               player.setDeltaMovement(player.getDeltaMovement().with(Axis.Y, verticalSpeed));
            } else if (player.input.keyPresses.shift()) {
               // jumpTicks is only reset at 21 while jump stays held. Releasing
               // jump mid-cycle must clear it or the next press inherits the
               // old count and antiKick fires immediately.
               this.jumpTicks = 0;
               event.setY(-verticalSpeed);
               player.setDeltaMovement(player.getDeltaMovement().with(Axis.Y, -verticalSpeed));
            } else {
               this.jumpTicks = 0;
               float idleY = (float)(player.onGround() ? player.getDeltaMovement().y : 0.0);
               event.setY(idleY);
               player.setDeltaMovement(player.getDeltaMovement().with(Axis.Y, idleY));
               if (!player.verticalCollision && module.glideSetting.getValue() != 0.0F) {
                  player.setDeltaMovement(player.getDeltaMovement().add(0.0, -module.glideSetting.getValue(), 0.0));
                  event.setY(player.getDeltaMovement().y);
               }
            }
            double[] horizontal = MovementPhysics.applyHorizontalMotion(event, module.computeFlightSpeed());
            player.setDeltaMovement(horizontal[0], player.getDeltaMovement().y, horizontal[1]);
         }
      },
      JETPACK("JetPack") {
         @Override
         public void handleSendPosition(
            FlightModule module, LocalPlayerSendPositionEvent event
         ) {
            if (event.getStage() != EventStage.Pre) {
               // SendPosition is posted twice per tick; the impulse must not double.
               return;
            }
            Input jumpInput = ClientAccess.mc().player.input.keyPresses;
            if (jumpInput.jump()) {
               ClientAccess.mc().player.setDeltaMovement(ClientAccess.mc().player.getDeltaMovement().add(0.0, module.computeFlightSpeed() * 0.1, 0.0));
            }
         }
      },
      SOURCE("Source") {
         @Override
         public void handleMovement(
            FlightModule module, LocalPlayerMoveEvent event
         ) {
            double speed = module.computeFlightSpeed();
            MovementPhysics.applyHorizontalMotion(event, speed);

            if (MovementPhysics.isLocalPlayerMoving()) {
               float forwardAmount = ClientAccess.mc().player.input.moveVector.y;
               double forwardDirection = -Math.signum(forwardAmount);
               double pitchDegrees = ClientAccess.mc().player.getXRot();
               double pitchRadians = Math.toRadians(pitchDegrees);
               double verticalVelocity = forwardDirection * Math.sin(pitchRadians) * speed;
               event.setY(verticalVelocity);
            } else {
               event.setY(0.0);
            }
         }
      };

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      ModeChoice(String displayName) {
         this.displayName = displayName;
      }

      public void resetState() {
      }

      public void handleSendPosition(
         FlightModule module, LocalPlayerSendPositionEvent event
      ) {
      }

      public void handleMovement(
         FlightModule module, LocalPlayerMoveEvent event
      ) {
      }
   }
}
