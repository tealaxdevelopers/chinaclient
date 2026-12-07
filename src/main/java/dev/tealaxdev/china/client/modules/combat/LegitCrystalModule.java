package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.network.InteractPacketUtils;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeUseItemOnEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.mixin.MinecraftAccessor;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
//#if MC_1_21_11
//#else
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
//#endif
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public class LegitCrystalModule extends Module {
   private final Setting<Integer> delaySetting;
   private final Setting<Boolean> optimizerSetting;
   private final Map<BlockPos, Long> placementTimes;
   private final ElapsedTimer attackTimer;
   private long attackDelayMillis;

   public LegitCrystalModule() {
      super("LegitCrystal", "Legit auto crystal (crystal aura).", ModuleCategory.COMBAT, new String[0]);
      this.delaySetting = this.add(new NumberSetting<>("Delay", 150, 0, 250));
      this.optimizerSetting = this.add(new BooleanSetting("Optimizer", false));
      this.placementTimes = new HashMap<>();
      this.attackTimer = new ElapsedTimer();
      this.attackDelayMillis = 150L;
   }

   @EventHandler
   private void onLocalPlayerTick(LocalPlayerPreTickEvent event) {
      synchronized (this.placementTimes) {
         this.placementTimes.entrySet().removeIf(entry -> {
            Long placedAt = entry.getValue();
            long expiryTime = placedAt;
            expiryTime += 15000L;
            return expiryTime < System.currentTimeMillis();
         });
      }

      if (ClientAccess.cnclientMinecraft.hitResult instanceof EntityHitResult entityHit) {
         Entity entity = entityHit.getEntity();
         long delay = this.attackDelayMillis;

         if (this.attackTimer.hasElapsed(delay) && entity instanceof EndCrystal) {
            boolean placedByUs;
            synchronized (this.placementTimes) {
               placedByUs = this.placementTimes.containsKey(entity.blockPosition().below());
            }
            if (placedByUs) {
               ((MinecraftAccessor)ClientAccess.cnclientMinecraft).attack();
               double randomDelay = Math.random();

               Integer maximumDelay = this.delaySetting.getValue();
               this.attackDelayMillis = (long)(randomDelay * maximumDelay.intValue());

               this.attackTimer.reset();
               return;
            }
         }
      }
   }

   @EventHandler
   private void onUseItemOn(MultiPlayerGameModeUseItemOnEvent event) {
      ClientLevel level = ClientAccess.cnclientMinecraft.level;
      BlockHitResult hit = event.getHitResult();

      BlockPos hitPosition = hit.getBlockPos();
      BlockPos abovePosition = hitPosition.above(2);

      BlockState aboveState = level.getBlockState(abovePosition);
      if (aboveState.isAir()) {
         BlockHitResult placementHit = event.getHitResult();
         BlockPos placementPosition = placementHit.getBlockPos();
         boolean canPlaceCrystal = BlockInteractionUtils.canPlaceCrystal(placementPosition, false, false, true, false, false, false);

         ItemStack mainHand = ClientAccess.cnclientMinecraft.player.getMainHandItem();
         DataComponentType<?> weaponComponent = DataComponents.WEAPON;

         if (mainHand.has(weaponComponent)) {
            Item item = canPlaceCrystal ? Items.END_CRYSTAL : Items.OBSIDIAN;

            int slot = InventoryUtils.findHotbarSlot(item);
            InventoryUtils.selectHotbarSlotForPlacement(slot);
         } else {
            ItemStack heldStack = ClientAccess.cnclientMinecraft.player.getMainHandItem();
            Item obsidian = Items.OBSIDIAN;

            if (heldStack.is(obsidian) && canPlaceCrystal) {
               Item crystal = Items.END_CRYSTAL;
               int slot = InventoryUtils.findHotbarSlot(crystal);
               InventoryUtils.selectHotbarSlot(slot);
            }
         }
      }
   }

   @EventHandler
   private void onPacketSend(PacketEvent.Send event) {
      if (event.isCancelled()) {
         // The packet will not reach the server; do not update client-side
         // placement/removal state as if it had.
         return;
      }
      if (event.getPacket() instanceof ServerboundUseItemOnPacket useItem) {
         LocalPlayer player = ClientAccess.cnclientMinecraft.player;

         InteractionHand hand = useItem.getHand();

         ItemStack heldStack = player.getItemInHand(hand);
         Item crystal = Items.END_CRYSTAL;

         if (heldStack.is(crystal)) {
            Map<BlockPos, Long> placements = this.placementTimes;
            BlockHitResult hit = useItem.getHitResult();

            BlockPos position = hit.getBlockPos();
            synchronized (placements) {
               placements.put(position.immutable(), System.currentTimeMillis());
            }
         }
      }

//#if MC_1_21_11
      if (event.getPacket() instanceof ServerboundInteractPacket interaction) {
//#else
      if (event.getPacket() instanceof ServerboundAttackPacket attackPacket) {
         // 26.1.2: ATTACK en packet dedicado (antes ServerboundInteractPacket
         // con action byte/record aplanado).
//#endif
         if (this.optimizerSetting.getValue()) {
//#if MC_1_21_11
            if (InteractPacketUtils.getAction(interaction) == InteractPacketUtils.Action.ATTACK) {
               if (InteractPacketUtils.getEntity(interaction) instanceof EndCrystal) {
                  Entity crystal = InteractPacketUtils.getEntity(interaction);
                  RemovalReason reason = RemovalReason.KILLED;
                  crystal.setRemoved(reason);
               }
//#else
            Entity crystal = InteractPacketUtils.getEntity(attackPacket.entityId());
            if (crystal instanceof EndCrystal) {
               crystal.setRemoved(RemovalReason.KILLED);
//#endif
            }
         }
      }
   }
}

