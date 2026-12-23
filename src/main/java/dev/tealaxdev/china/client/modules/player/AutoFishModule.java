package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.utils.combat.BlockRaycastClassifier;
import dev.tealaxdev.china.client.utils.combat.BlockRaycastOverride;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.combat.BlockRaycastContext;
import dev.tealaxdev.china.client.utils.combat.RaycastUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import java.util.concurrent.TimeUnit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public class AutoFishModule extends Module {
   private final Setting<Boolean> waterSetting;
   private final Setting<Float> recastDelaySetting;
   private final ElapsedTimer castTimer;
   private volatile boolean nearbySplashDetected;

   @Override
   public void onEnable() {
      this.castTimer.reset();
      // A bite detected in a previous session must not fire a rod use on the
      // first tick after re-enabling.
      this.nearbySplashDetected = false;
   }

   private void castIfNoHook(InteractionHand hand) {
      // Using the rod reels in an existing bobber or casts a new one.
      this.useRod(hand);
      this.nearbySplashDetected = false;
   }

   private void useRod(InteractionHand hand) {
      MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
      LocalPlayer player = ClientAccess.mc().player;
      gameMode.useItem(player, hand);
      ClientAccess.mc().player.swing(hand);
      this.castTimer.reset();
   }

   @EventHandler
   private void updateFishing(LocalPlayerPreTickEvent event) {
      LocalPlayer holdingPlayer = ClientAccess.mc().player;
      if (holdingPlayer == null || ClientAccess.mc().screen != null) {
         return;
      }
      ItemStack capturedOffhand = holdingPlayer.getOffhandItem();
      Item offhandRod = Items.FISHING_ROD;

      InteractionHand rodHand = capturedOffhand.is(offhandRod) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
      Item rod = Items.FISHING_ROD;
      if (!holdingPlayer.isHolding(rod)) {
         // A bite detected with the rod in hand must not fire when the player
         // comes back to the rod later (possibly in another spot).
         this.nearbySplashDetected = false;
         return;
      }
      if (this.nearbySplashDetected) {
         // The fish bit: reel in and wait for the recast delay before casting
         // again instead of casting twice in the same tick.
         this.castIfNoHook(rodHand);
         return;
      }

      if ((this.waterSetting.getValue()) && this.isWaterTargetMissing()) {
         return;
      }

      ElapsedTimer capturedFallbackTimer = this.castTimer;

      TimeUnit fallbackUnit = TimeUnit.MINUTES;

      if (capturedFallbackTimer.hasElapsed(1.0D, fallbackUnit)) {
         // Stuck bobber (or a cast that never landed): reel in and start over.
         this.useRod(rodHand);
         return;
      }
      if (holdingPlayer.fishing != null) {
         return;
      }

      ElapsedTimer capturedRecastTimer = this.castTimer;
      double recastSeconds = (this.recastDelaySetting.getValue()).floatValue();
      TimeUnit recastUnit = TimeUnit.SECONDS;

      if (!capturedRecastTimer.hasElapsed(recastSeconds, recastUnit)) {
         return;
      }

      this.useRod(rodHand);
   }

   @EventHandler
   private void detectNearbySplash(
      PacketEvent.Receive event
   ) {
      if (!(event.getPacket() instanceof ClientboundSoundPacket soundPacket)
         || soundPacket.getSound().value() != SoundEvents.FISHING_BOBBER_SPLASH) {
         return;
      }
      Vec3 soundPosition = new Vec3(soundPacket.getX(), soundPacket.getY(), soundPacket.getZ());
      // PacketEvent.Receive runs on the Netty thread; the bobber entity and the
      // cast timer are client-thread state.
      ClientAccess.mc().execute(() -> this.handleSplashSound(soundPosition));
   }

   private void handleSplashSound(Vec3 soundPosition) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || player.fishing == null) {
         return;
      }
      // Skip the splash of the cast itself landing in the water; a bite needs
      // the bobber to have been out for a moment.
      if (!this.castTimer.hasElapsed(500L)) {
         return;
      }
      Vec3 hookPosition = player.fishing.position();

      if (soundPosition.distanceTo(hookPosition) <= 1.0D) {
         this.nearbySplashDetected = true;
      }
   }

   private boolean isWaterTargetMissing() {
      Vec3 lookDirection = ClientAccess.mc().player.getLookAngle();
      Vec3 eyePosition = ClientAccess.mc().player.getEyePosition();

      BlockRaycastContext.Builder builder = new BlockRaycastContext.Builder(
         eyePosition, eyePosition.add(lookDirection.scale(8.0D))
      );
      BlockRaycastClassifier waterClassifier = (position, blockState) -> {
         Block waterBlock = Blocks.WATER;
         return blockState.is(waterBlock) ? BlockRaycastOverride.SOLID : BlockRaycastOverride.NONE;
      };
      builder.withClassifier(waterClassifier);
      BlockRaycastContext context = builder.build();

      if (!(RaycastUtils.raycast(context) instanceof BlockHitResult hit) || hit.getType() == Type.MISS) {
         return true;
      }

      ClientLevel capturedLevel = ClientAccess.mc().level;
      BlockPos hitPosition = hit.getBlockPos();

      BlockState state = capturedLevel.getBlockState(hitPosition);
      Block water = Blocks.WATER;

      return !state.is(water);
   }

   public AutoFishModule() {
      super("AutoFish", "Fishes.", ModuleCategory.PLAYER, new String[0]);
      Boolean defaultWater = false;
      this.waterSetting = this.add(new BooleanSetting("Water", defaultWater));
      this.recastDelaySetting = this.add(new NumberSetting<>("RecastDelay", 2.0F, 1.0F, 5.0F).withUnit("s"));
      this.castTimer = new ElapsedTimer();
   }

}
