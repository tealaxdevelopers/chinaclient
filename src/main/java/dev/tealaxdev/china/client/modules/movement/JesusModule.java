package dev.tealaxdev.china.client.modules.movement;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.BlockCollisionShapeEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.mixin.ServerboundMovePlayerPacketAccessor;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class JesusModule extends Module {
   final Setting<ModeChoice> modeSetting;
   private final Setting<Boolean> strictSetting;
   private final Setting<Float> ascendingSetting;
   private final Setting<Boolean> noSetbackSetting;
   private final Setting<Integer> noSetbackHeightSetting;
   private final double[] strictYOffsetSequence;
   private int strictOffsetIndex;

   @Override
   public String getInfo() {
      return (this.modeSetting.getValue()).getName();
   }

   @Override
   public void onToggle() {
      this.strictOffsetIndex = 0;
   }

   private boolean isStableAboveWater() {
      if (Math.abs(ClientAccess.mc().player.yo - ClientAccess.mc().player.getY()) > 0.01D) {
         return false;
      }
      for (BlockPos position : PlayerStateUtils.getOccupiedBlockPositions(ClientAccess.mc().player)) {
         if (WorldUtils.getBlock(position.below()) != Blocks.WATER) {
            return false;
         }
      }
      return true;
   }

   /**
    * True when the player is dropping into liquid so fast that making it solid
    * would stop them above the surface while the server already predicts the
    * dive - the mismatch is then answered with a setback (same guard as
    * openboze Jesus "NoSetback").
    *
    * @return whether jesus handling should be skipped this tick
    */
   private boolean isFallingTooFast() {
      if (!this.noSetbackSetting.getValue()) {
         return false;
      }
      float fallDistance = PlayerStateUtils.getTrackedFallDistance();
      return fallDistance > (float)(int)this.noSetbackHeightSetting.getValue();
   }

   public boolean canWalkOnWater() {
      if (this.isWorldUnavailable() || ClientAccess.mc().player.input == null) {
         return false;
      }
      if (ClientAccess.mc().player.isPassenger()) {
         return false;
      }
      return !ClientAccess.mc().player.input.keyPresses.shift();
   }

   @EventHandler
   private void onPlayerTick(LocalPlayerTickEvent event) {
      if (!this.canWalkOnWater() || !ClientAccess.mc().player.isInWater()) {
         return;
      }
      if (this.isFallingTooFast()) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      double upwardImpulse = this.modeSetting.getValue() == ModeChoice.DOLPHIN
         ? 0.0399D : 0.08D * this.ascendingSetting.getValue();
      player.push(0.0, upwardImpulse, 0.0);
   }

   @EventHandler
   private void onSendPacket(PacketEvent.Send event) {
      if (this.modeSetting.getValue() != JesusModule.ModeChoice.SOLID || !this.canWalkOnWater()) {
         return;
      }
      if (this.isFallingTooFast()) {
         return;
      }
      if (!(event.getPacket() instanceof ServerboundMovePlayerPacket movementPacket)) {
         return;
      }
      if (!this.strictSetting.getValue() || !this.isStableAboveWater()) {
         return;
      }
      ServerboundMovePlayerPacketAccessor packetAccessor = (ServerboundMovePlayerPacketAccessor)movementPacket;
      packetAccessor.setOnGround(false);
      if (!packetAccessor.isChangePosition()) {
         // Rotation/status-only packets do not serialize Y: advancing the
         // ladder here consumed offsets without effect and misaligned the
         // sequence for the real position packets.
         return;
      }
      packetAccessor.setY(movementPacket.getY(0.0) + this.strictYOffsetSequence[this.strictOffsetIndex]);
      this.strictOffsetIndex = (this.strictOffsetIndex + 1) % this.strictYOffsetSequence.length;
   }

   @EventHandler
   private void onCollisionShape(BlockCollisionShapeEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      if (ClientAccess.mc().player.isInWater()) {
         return;
      }
      if (this.modeSetting.getValue() != JesusModule.ModeChoice.SOLID || !this.canWalkOnWater()) {
         return;
      }
      if (this.isFallingTooFast()) {
         return;
      }
      float blockYAsFloat = event.getPos().getY();
      double liquidSurfaceY = blockYAsFloat + 0.2F;
      if (liquidSurfaceY > ClientAccess.mc().player.getY()) {
         return;
      }
      if (event.getState().is(Blocks.WATER)) {
         AABB waterBounds = new AABB(0.0, 0.0, 0.0, 1.0D, 0.98D, 1.0D);
         VoxelShape waterShape = Shapes.create(waterBounds);
         event.setShape(waterShape);
      }
   }

   public JesusModule() {
      super("Jesus", "Allows you to walk on water.", ModuleCategory.MOVEMENT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", JesusModule.ModeChoice.SOLID));
      Predicate<Object> showStrict = ignored -> this.modeSetting.getValue() == ModeChoice.SOLID;
      this.strictSetting = this.add(new BooleanSetting("Strict", false, showStrict));
      Predicate<Object> showAscending = ignored -> this.modeSetting.getValue() == ModeChoice.SOLID;
      this.ascendingSetting = this.add(new NumberSetting<>("Ascending", 1.0F, 0.1F, 1.0F, showAscending));
      this.noSetbackSetting = this.add(new BooleanSetting("NoSetback", true).markVisibilityDependency());
      this.noSetbackHeightSetting = this.add(new NumberSetting<>("NoSetbackHeight", 10, 1, 50).withUnit("m")
         .dependsOn(this.noSetbackSetting));
      this.strictYOffsetSequence = new double[]{
         0.08232659236482401D, 0.13927999979019162D, 0.1654239999427795D,
         0.11427136035293574D, 0.04194693730418576D, 0.01236341326161235D
      };
   }
   public enum ModeChoice implements NamedEntry {
      SOLID("Solid"),
      DOLPHIN("Dolphin");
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
