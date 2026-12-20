package dev.tealaxdev.china.client.modules.movement;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerSendPositionEvent;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.combat.BlockRaycastContext;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.utils.combat.RaycastUtils;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.mixin.ServerboundMovePlayerPacketAccessor;
import java.util.HashSet;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public class NoFallModule extends Module {
   final Setting<ModeChoice> modeSetting;
   private final Setting<Float> groundDistanceSetting;
   private double previousFallDistance;
   private boolean predictedTopFaceCollision;

   @Override
   public String getInfo() {
      return (this.modeSetting.getValue()).getName();
   }

   @EventHandler
   private void onConnectionSendPacketEvent(
      PacketEvent.Send event
   ) {
      NoFallModule.ModeChoice mode = this.modeSetting.getValue();
      mode.handleOutgoingPacket(event);
   }

   @EventHandler
   private void onLocalPlayerPreTickEvent(LocalPlayerPreTickEvent event) {
      NoFallModule.ModeChoice mode = this.modeSetting.getValue();
      mode.beforePlayerTick();
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      NoFallModule.ModeChoice mode = this.modeSetting.getValue();
      mode.afterPlayerTick();
   }

   private HashSet<BlockPos> collectBottomCorners(AABB box) {
      return new HashSet<>(List.of(
         BlockPos.containing(box.maxX, box.minY, box.maxZ),
         BlockPos.containing(box.maxX, box.minY, box.minZ),
         BlockPos.containing(box.minX, box.minY, box.maxZ),
         BlockPos.containing(box.minX, box.minY, box.minZ)
      ));
   }

   @EventHandler
   private void onLocalPlayerSendPositionEvent(LocalPlayerSendPositionEvent event) {
      if (event.getStage() == EventStage.Pre) {
         this.updatePredictedTopFaceCollision();
      }

      NoFallModule.ModeChoice mode = this.modeSetting.getValue();
      mode.handleSendPosition(event);
      this.previousFallDistance = ClientContext.playerStateTracker.getFallDistance();
   }

   private void updatePredictedTopFaceCollision() {
      Vec3 currentPosition = ClientAccess.mc().player.position();
      double previousX = ClientAccess.mc().player.xo;
      double previousY = ClientAccess.mc().player.yo;
      double previousZ = ClientAccess.mc().player.zo;
      Vec3 prediction = currentPosition.subtract(previousX, previousY, previousZ).scale(1.100000023841858D);
      BlockRaycastContext.Builder builder = new BlockRaycastContext.Builder(
         ClientAccess.mc().player.position(), ClientAccess.mc().player.position().add(prediction)
      );
      BlockRaycastContext context = builder.build();
      BlockHitResult hit = RaycastUtils.raycast(context);
      if (hit.getType() == Type.MISS) {
         this.predictedTopFaceCollision = false;
      } else {
         this.predictedTopFaceCollision = hit.getDirection() == Direction.UP;
      }
   }

   @Override
   public void onDisable() {
      for (ModeChoice choice : ModeChoice.values()) {
         choice.resetPendingState();
      }
      this.previousFallDistance = 0.0D;
      this.predictedTopFaceCollision = false;
   }

   public NoFallModule() {
      super("NoFall", "Prevents falling damage.", ModuleCategory.MOVEMENT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", ModeChoice.PACKET));
      Predicate<Object> groundDistanceVisible = ignored -> this.modeSetting.getValue() == ModeChoice.MLG;
      this.groundDistanceSetting = this.add(new NumberSetting<>("GroundDistance", 2.0F, 1.0F, 4.0F, groundDistanceVisible).withUnit("m"));

      for (NoFallModule.ModeChoice choice : NoFallModule.ModeChoice.values()) {
         choice.module = this;
      }
   }

   public enum ModeChoice implements NamedEntry {
      PACKET("Packet") {
         @Override
         public void handleOutgoingPacket(
            PacketEvent.Send event
         ) {
            if (event.getPacket() instanceof ServerboundMovePlayerPacket movementPacket
               && PlayerStateUtils.getTrackedFallDistance() > 2.1
               && !PlayerStateUtils.isFallFlying()) {
               ((ServerboundMovePlayerPacketAccessor)movementPacket).setOnGround(true);
            }
         }

         @Override
         public void handleSendPosition(LocalPlayerSendPositionEvent event) {
            if (ClientAccess.mc().player.isFallFlying()) {
               NoFallModule.ModeChoice.GRIM.handleSendPosition(event);
            }
         }
      },
      ANTI("Anti") {
         @Override
         public void handleOutgoingPacket(
            PacketEvent.Send event
         ) {
            if (ClientAccess.mc().player == null || ClientAccess.mc().level == null) {
               return;
            }
            if (!(event.getPacket() instanceof ServerboundMovePlayerPacket)
               || !(PlayerStateUtils.getTrackedFallDistance() > 3.0F)
               || !this.canApplyFallProtection()) {
               return;
            }
            ClientLevel world = ClientAccess.mc().level;
            AABB bounds = ClientAccess.mc().player.getBoundingBox();
            double verticalExpansion = ClientAccess.mc().player.getDeltaMovement().y * 1.1;
            AABB expandedBounds = bounds.expandTowards(0.0, verticalExpansion, 0.0);
            if (world.noCollision(expandedBounds)) {
               return;
            }
            LocalPlayer target = ClientAccess.mc().player;
            double x = ClientAccess.mc().player.getX();
            double y = ClientAccess.mc().player.getY() + 2.0;
            double z = ClientAccess.mc().player.getZ();
            target.setPosRaw(x, y, z);
         }
      },
      LIMIT("Limit") {
         @Override
         public void beforePlayerTick() {
            if (ClientAccess.mc().player == null || ClientAccess.mc().level == null) {
               return;
            }
            if (PlayerStateUtils.getTrackedFallDistance() <= 3.0F || ClientAccess.mc().player.isFallFlying()) {
               return;
            }
            if (!this.canApplyFallProtection()) {
               return;
            }
            // Limit mode reports a fixed position while falling so the server
            // never accumulates fall distance. The nether needs a real Y or the
            // server rejects the 0/64 overworld point.
            if (WorldUtils.getDimension().isNether()) {
               PacketSender.sendPosition(ClientAccess.mc().player.getX(), 0.0D, ClientAccess.mc().player.getZ(), true);
            } else {
               PacketSender.sendPosition(0.0D, 64.0D, 0.0D, true);
            }
            ClientAccess.mc().player.resetFallDistance();
         }
      },
      TELEPORT("Teleport") {
         private boolean teleportPending;

         @Override
         public void afterPlayerTick() {
            if (PlayerStateUtils.getTrackedFallDistance() > 3.0F) {
               this.teleportPending = true;
            }
         }

         @Override
         public void resetPendingState() {
            this.teleportPending = false;
         }

         @Override
         public void handleSendPosition(LocalPlayerSendPositionEvent event) {
            if (!this.teleportPending) {
               return;
            }
            if (!event.isOnGround()) {
               return;
            }
            if (event.getStage() != EventStage.Pre) {
               return;
            }
            if (!this.canApplyFallProtection()) {
               return;
            }
            event.setX(0.0);
            event.setY(0.0);
            event.setZ(0.0);
            event.setOnGround(false);
            if (WorldUtils.getDimension().isEnd()) {
               event.setY(64.0);
            }
            this.teleportPending = false;
         }
      },
      MLG("MLG") {
         private boolean skipNextMlgTick;

         @Override
         public void resetPendingState() {
            this.skipNextMlgTick = false;
         }

         @Override
         public void afterPlayerTick() {
            if (this.skipNextMlgTick) {
               this.skipNextMlgTick = false;
               return;
            }
            if (PlayerStateUtils.getTrackedFallDistance() <= 3.0F) {
               return;
            }
            InventoryUtils.SwapSlot bucket = InventoryUtils.findSwapSlot(Items.WATER_BUCKET, true);
            int selectedSlot = ClientAccess.mc().player.getInventory().getSelectedSlot();
            if (!bucket.isFound()) {
               return;
            }
            if (ClientAccess.mc().player.isFallFlying()) {
               return;
            }
            NoFallModule owner = this.module;
            AABB bounds = ClientAccess.mc().player.getBoundingBox();
            HashSet<BlockPos> positions = owner.collectBottomCorners(bounds);
            Vec3 playerPosition = ClientAccess.mc().player.position();
            positions.add(BlockPos.containing(playerPosition));
            for (int depth = 0; (float)depth <= this.module.groundDistanceSetting.getValue(); depth++) {
               for (BlockPos position : positions) {
                  ClientLevel blockWorld = ClientAccess.mc().level;
                  BlockPos below = position.relative(Direction.DOWN, depth);
                  BlockState state = blockWorld.getBlockState(below);
                  if (!(state.getBlock() instanceof AirBlock)) {
                     ClientLevel fluidWorld = ClientAccess.mc().level;

                     if (fluidWorld.getFluidState(below).is(FluidTags.WATER)) {
                        return;
                     }
                     LocalPlayer pitchPlayer = ClientAccess.mc().player;
                     float previousPitch = pitchPlayer.getXRot();
                     // The downward pitch only feeds the placement raycast;
                     // keeping it afterwards locks the camera to the ground.
                     pitchPlayer.setXRot(MathConstants.NINETY_DEGREES);
                     try {
                        InventoryUtils.swapTo(bucket);
                        MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
                        LocalPlayer usePlayer = ClientAccess.mc().player;
                        InteractionHand hand = bucket.hand();
                        gameMode.useItem(usePlayer, hand);
                        LocalPlayer swingPlayer = ClientAccess.mc().player;
                        InteractionHand swingHand = bucket.hand();
                        swingPlayer.swing(swingHand);
                     } finally {
                        // A failed placement must not leave the hotbar swapped.
                        InventoryUtils.swapBack(selectedSlot, bucket);
                        pitchPlayer.setXRot(previousPitch);
                      }
                     this.skipNextMlgTick = true;
                     return;
                  }
               }
            }
         }
      },
      GRIM("Grim") {
         @Override
         public void handleSendPosition(LocalPlayerSendPositionEvent event) {
            if (event.getStage() == EventStage.Post) {
               return;
            }
            if (!ClientAccess.mc().player.onGround() || this.module.previousFallDistance < 3.0) {
               return;
            }
            Vec3 position = ClientContext.playerStateTracker.getPacketPosition();
            double x = position.x();
            double y = position.y() + 1.0E-9;
            double z = position.z();
            float yaw = ClientAccess.mc().player.getYRot();
            float pitch = ClientAccess.mc().player.getXRot();
            PacketSender.sendPositionRotation(
               x, y, z, yaw, pitch, false
            );
         }
      },
      GRIM_JUMP("GrimJump") {
         private boolean jumpPending;

         @Override
         public void resetPendingState() {
            this.jumpPending = false;
         }

         @Override
         public void handleOutgoingPacket(
            PacketEvent.Send event
         ) {
            if (event.getPacket() instanceof ServerboundMovePlayerPacketAccessor movementPacket
               && (PlayerStateUtils.getTrackedFallDistance() > 3.0F || this.jumpPending)) {
               if (!ClientAccess.mc().player.isFallFlying()) {
                  movementPacket.setOnGround(false);
                  this.jumpPending = true;
               }
            }
         }

         @Override
         public void beforePlayerTick() {
            if (!this.jumpPending) {
               return;
            }
            if (!ClientAccess.mc().player.onGround()) {
               return;
            }
            ClientContext.inputOverrides.requestJump(true);
            this.jumpPending = false;
         }
      };

      private final String displayName;
      protected NoFallModule module;

      public void afterPlayerTick() {
      }

      @Override
      public String getName() {
         return this.displayName;
      }

      ModeChoice(String displayName) {
         this.displayName = displayName;
      }

      public void handleOutgoingPacket(
         PacketEvent.Send event
      ) {
      }

      public void handleSendPosition(LocalPlayerSendPositionEvent event) {
      }

      public void beforePlayerTick() {
      }

      public void resetPendingState() {
      }

      protected boolean canApplyFallProtection() {
         if (!ClientAccess.mc().player.isFallFlying()) {
            return true;
         }

         float pitch = ClientContext.playerStateTracker.getPacketRotations()[1];
         return Math.abs(pitch) <= 45.0F || this.module.predictedTopFaceCollision;
      }
   }
}
