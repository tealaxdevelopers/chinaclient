package dev.tealaxdev.china.client.modules.movement;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerAiStepEvent;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;
import dev.tealaxdev.china.client.events.LocalPlayerSendPositionEvent;
import dev.tealaxdev.china.client.utils.movement.MovementPhysics;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class FastWebModule extends Module {
   private static AntiCheatModule antiCheatModule;
   final Setting<ModeChoice> modeSetting;
   private final Setting<Boolean> horizontalSetting;
   private final Setting<Float> speedSetting;
   private final Setting<Boolean> verticalSetting;
   private final Setting<Float> vSpeedSetting;
   private final Setting<Boolean> upwardsSetting;
   private boolean usingStrictTimer;

   public FastWebModule() {
      super("FastWeb", "Makes you faster in cobwebs.", ModuleCategory.MOVEMENT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", FastWebModule.ModeChoice.PLAIN));
      Predicate<Object> showMovement = ignored -> this.modeSetting.getValue() != FastWebModule.ModeChoice.GRIM;
      this.horizontalSetting = this.add(new BooleanSetting("Horizontal", false, showMovement).markVisibilityDependency());
      this.speedSetting = this.add(new NumberSetting<>("Speed", 1.0F, 1.0F, 2.0F, showMovement).dependsOn(this.horizontalSetting));
      this.verticalSetting = this.add(new BooleanSetting("Vertical", false, showMovement).markVisibilityDependency());
      this.vSpeedSetting = this.add(new NumberSetting<>("VSpeed", 1.0F, 1.0F, 2.0F, showMovement).dependsOn(this.verticalSetting));
      Predicate<Object> showUpwards = ignored -> this.modeSetting.getValue() == FastWebModule.ModeChoice.PLAIN;
      this.upwardsSetting = this.add(new BooleanSetting("Upwards", false, showUpwards).dependsOn(this.verticalSetting));
      this.usingStrictTimer = false;
      this.setDrawn(false);
   }

   @Override
   public void onDisable() {
      // TimerModule reads usingStrictTimer. reset() only runs from FastWeb's
      // move handler, which is unsubscribed while disabled, so a stale true
      // flag would block TimerModule permanently after a toggle.
      this.reset();
   }

   public void reset() {
      ClientContext.playerTickController.releaseMultiplier(this);
      this.usingStrictTimer = false;
   }

   public boolean isUsingStrictTimer() {
      return this.usingStrictTimer;
   }

   private boolean isStrictMode() {
      return this.modeSetting.getValue() == FastWebModule.ModeChoice.STRICT;
   }

   public boolean isGrimEnabled() {
      if (!this.isToggled()) {
         return false;
      }
      return this.modeSetting.getValue() == FastWebModule.ModeChoice.GRIM;
   }

   @EventHandler(priority = -100)
   private void onAiStep(LocalPlayerAiStepEvent event) {
      if (!this.isGrimEnabled()) {
         return;
      }
      if (!ClientAccess.cnclientMinecraft.player.input.keyPresses.jump()) {
         return;
      }
      if (PlayerStateUtils.isInCobweb(ClientAccess.cnclientMinecraft.player)) {
         ClientAccess.cnclientMinecraft.player.setSprinting(false);
      }
   }

   @EventHandler
   private void onMove(LocalPlayerMoveEvent event) {
      if (!ClientContext.serverStateManager.getSetbackTimer().hasElapsed(500L)) {
         this.reset();
         return;
      }
      if (!PlayerStateUtils.isInCobweb(ClientAccess.cnclientMinecraft.player)) {
         this.reset();
         return;
      }
      if (this.modeSetting.getValue() == FastWebModule.ModeChoice.GRIM) {
         this.reset();
         return;
      }
      float horizontalMultiplier = this.speedSetting.getValue();
      if (this.verticalSetting.getValue()) {
         horizontalMultiplier = this.applyVerticalDescent(event, horizontalMultiplier);
         if (this.upwardsSetting.getValue()) {
            Input jumpKeys = ClientAccess.cnclientMinecraft.player
               .input
               .keyPresses;
            if (jumpKeys.jump()) {
               if (!this.isStrictMode()) {
                  LocalPlayer ascentPlayer = ClientAccess.cnclientMinecraft.player;
                  Vec3 ascentVelocity = ascentPlayer.getDeltaMovement();
                  Axis ascentAxis = Axis.Y;
                  double upwardVelocity = this.vSpeedSetting.getValue();
                  Vec3 updatedAscentVelocity = ascentVelocity.with(ascentAxis, upwardVelocity);
                  ascentPlayer.setDeltaMovement(updatedAscentVelocity);
                  double upwardEventY = this.vSpeedSetting.getValue();
                  event.setY(upwardEventY);
               }
            }
         }
      } else {
         // The STRICT multiplier is requested only from applyVerticalDescent().
         // Turning Vertical off while it is active would otherwise leave the
         // playerTickController request in place for the whole cobweb stay.
         this.reset();
      }
      if (MovementPhysics.isLocalPlayerMoving()) {
         if (this.horizontalSetting.getValue()) {
            boolean includeEffects = true;
            double horizontalSpeed = MovementPhysics.getBaseMoveSpeed(
                  includeEffects
               )
               * horizontalMultiplier;
            LocalPlayerMoveEvent horizontalEvent = event;
            double[] horizontalMotion = MovementPhysics.applyHorizontalMotion(
               horizontalEvent, horizontalSpeed
            );
            LocalPlayer horizontalReceiverSnapshot = ClientAccess.cnclientMinecraft.player;
            double horizontalXSnapshot = horizontalMotion[0];
            LocalPlayer yVelocityPlayer = ClientAccess.cnclientMinecraft.player;
            double horizontalZ = horizontalMotion[1];
            double preservedY = yVelocityPlayer.getDeltaMovement().y;
            horizontalReceiverSnapshot.setDeltaMovement(horizontalXSnapshot, preservedY, horizontalZ);
         }
      }
   }

   private float applyVerticalDescent(LocalPlayerMoveEvent event, float horizontalMultiplier) {
      if (!ClientAccess.cnclientMinecraft.player.input.keyPresses.shift() || ClientAccess.cnclientMinecraft.player.onGround()) {
         this.reset();
         return horizontalMultiplier;
      }
      if (this.isStrictMode()) {
         this.usingStrictTimer = true;
         ClientContext.playerTickController.requestMultiplier(this, this.vSpeedSetting.getValue() * 6.0F);
         return horizontalMultiplier;
      }
      this.reset();
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      player.setDeltaMovement(player.getDeltaMovement().with(Axis.Y, -this.vSpeedSetting.getValue()));
      event.setY(-this.vSpeedSetting.getValue());
      return Math.min(horizontalMultiplier, 1.2F);
   }

   @EventHandler
   private void onSendPosition(LocalPlayerSendPositionEvent event) {
      if (EventStage.Pre == event.getStage()) {
         Vec3 displacement = new Vec3(
            currentXDisplacement(),
            ClientAccess.cnclientMinecraft.player.getY() - ClientAccess.cnclientMinecraft.player.yo,
            ClientAccess.cnclientMinecraft.player.getZ() - ClientAccess.cnclientMinecraft.player.zo
         );
         if (this.isGrimEnabled()) {
            if (displacement.lengthSqr() > 0.0) {
               AABB bounds = ClientAccess.cnclientMinecraft.player.getBoundingBox();
               BlockPos.betweenClosedStream(bounds)
                  .map(BlockPos::immutable)
                  .filter(webPos -> ClientAccess.cnclientMinecraft.level.getBlockState(webPos).is(Blocks.COBWEB))
                  .forEach(webPos -> {
                     if (!antiCheatModule.is2b2tEnabled()) {
                        PacketSender.sendPlayerAction(Action.ABORT_DESTROY_BLOCK, webPos, Direction.UP);
                     }
                     PacketSender.sendPlayerAction(Action.STOP_DESTROY_BLOCK, webPos, Direction.UP);
                  });
            }
         }
         if (this.modeSetting.getValue() == FastWebModule.ModeChoice.GRIM) {
            if (ClientAccess.cnclientMinecraft.player.input.keyPresses.shift()) {
               if (!ClientAccess.cnclientMinecraft.player.onGround()) {
                  if (PlayerStateUtils.isInCobweb(ClientAccess.cnclientMinecraft.player)) {
                     double playerY = ClientAccess.cnclientMinecraft.player.getY();
                     double randomizedY = playerY + Math.random();
                     double spoofedY = randomizedY + 1.0D;
                     event.setY(spoofedY);
                  }
               }
            }
         }
      }
   }
   private static double currentXDisplacement() {
      return ClientAccess.cnclientMinecraft.player.getX() - ClientAccess.cnclientMinecraft.player.xo;
   }

   public static void bindModules(ModuleRegistry registry) {
      antiCheatModule = (AntiCheatModule)registry.getModule(AntiCheatModule.class);
   }

   public enum ModeChoice implements NamedEntry {
      PLAIN("Plain"),
      STRICT("Strict"),
      LAGBACK("LagBack"),
      GRIM("Grim");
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
