package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.modules.misc.SwingModule.HandChoice;
import dev.tealaxdev.china.client.modules.misc.SwingModule.TypeChoice;

import dev.tealaxdev.china.client.utils.entity.PlayerState;
import dev.tealaxdev.china.client.utils.entity.SwingAction;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.network.PacketSender;

import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.modules.combat.AutoCrystalModule;
import dev.tealaxdev.china.client.modules.misc.SwingModule;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.AutoCrystalInstantChoice;
import dev.tealaxdev.china.client.settings.options.AutoCrystalWeaknessChoice;

import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class CrystalInteractionManager implements ClientAccess {
   private static final SwingModule swing;
   private static final AutoCrystalModule autoCrystal;
   private final ElapsedTimer attackCooldownTimer = new ElapsedTimer();
   private long additionalCooldownMillis;
   private int lastAttackedEntityId;

   public int getMinimumCrystalAge() {
      if (autoCrystal == null) {
         return 0;
      }
      return autoCrystal.ticksExistedSetting.getValue();
   }

   public void setLastAttackedEntityId(int entityId) {
      this.lastAttackedEntityId = entityId;
   }

   public boolean isRotationEnabled() {
      return autoCrystal != null && autoCrystal.rotateSetting.getValue();
   }

   public boolean isInstantAttackEnabled() {
      return autoCrystal != null && autoCrystal.instantSetting.getValue() != AutoCrystalInstantChoice.NONE;
   }

   private boolean selectWeaknessWeapon() {
      ItemStack heldStack = ClientAccess.cnclientMinecraft.player.getMainHandItem();
      DataComponentType<?> toolComponent = DataComponents.TOOL;

      boolean holdingTool = heldStack.has(toolComponent);

      if (autoCrystal.weaknessSetting.getValue() == AutoCrystalWeaknessChoice.NONE) {
         return false;
      }
      LocalPlayer weaknessPlayer = ClientAccess.cnclientMinecraft.player;
      Holder<MobEffect> weaknessEffect = MobEffects.WEAKNESS;
      if (!weaknessPlayer.hasEffect(weaknessEffect) || holdingTool) {
         return false;
      }
      Predicate<ItemStack> weaponPredicate = candidateStack -> {
         DataComponentType<?> weaponComponent = DataComponents.WEAPON;
         return candidateStack.has(weaponComponent);
      };

      int weaponSlot = InventoryUtils.findHotbarSlot(weaponPredicate);
      if (weaponSlot == -1) {
         return false;
      }

      if (autoCrystal.weaknessSetting.getValue() == AutoCrystalWeaknessChoice.SILENT) {
         autoCrystal.ignoreNextSlotChange();
      }

      InventoryUtils.selectHotbarSlotForPlacement(weaponSlot);
      return true;
   }

   public int getAttackDelayMillis() {
      if (autoCrystal == null) {
         return 0;
      }
      return autoCrystal.breakDelaySetting.getValue();
   }

   private void scheduleClientAttack(int entityId) {
      if (!RotationManager.isMovementSyncEnabled()) {
         return;
      }
      if (RotationManager.is2b2tMode()) {
         return;
      }
      var eventLoop = ClientAccess.cnclientMinecraft;
      Runnable attackTask = () -> {
         if (ClientAccess.cnclientMinecraft == null
            || ClientAccess.cnclientMinecraft.level == null
            || ClientAccess.cnclientMinecraft.player == null) {
            return;
         }
         Entity targetEntity = ClientAccess.cnclientMinecraft.level.getEntity(entityId);
         if (targetEntity != null) {
            ClientAccess.cnclientMinecraft.player.attack(targetEntity);
         }
      };

      eventLoop.execute(attackTask);
   }

   public CrystalInteractionManager() {
      EventBus eventBus = ClientAccess.eventBus;
      eventBus.subscribe(this);
   }

   static {
      swing = ClientContext.getModule(SwingModule.class);
      if (swing == null) {
         ClientAccess.logger.warn("SwingModule not found during CrystalInteractionManager initialization");
      }
      autoCrystal = ClientContext.getModule(AutoCrystalModule.class);
      if (autoCrystal == null) {
         ClientAccess.logger.warn("AutoCrystalModule not found during CrystalInteractionManager initialization");
      }
   }

   private void resetAttackCooldown(InteractionHand hand) {
      ((PlayerState)ClientAccess.cnclientMinecraft.player).cnclient$resetLastAttackedServer();
      if (hand != InteractionHand.MAIN_HAND) {
         return;
      }
      ElapsedTimer cooldownTimerRef = this.attackCooldownTimer;
      long elapsedThreshold = 200L + this.additionalCooldownMillis;
      if (!cooldownTimerRef.hasElapsedAndReset(elapsedThreshold)) {
         return;
      }
      Setting<HandChoice> handSetting = swing.handSetting;
      if (handSetting.getValue() == SwingModule.HandChoice.OFFHAND) {
         return;
      }
      Setting<TypeChoice> typeSetting = swing.typeSetting;
      if (typeSetting.getValue() == SwingModule.TypeChoice.VANILLA) {
         return;
      }

      ClientAccess.cnclientMinecraft.player.resetOnlyAttackStrengthTicker();
      double randomFraction = Math.random();

      this.additionalCooldownMillis = (long)(
         randomFraction * 300.0D
      );
   }

   public boolean attackEntity(int entityId, boolean instantAttack) {
      if (autoCrystal == null || swing == null
         || ClientAccess.cnclientMinecraft == null
         || ClientAccess.cnclientMinecraft.player == null
         || ClientAccess.cnclientMinecraft.level == null) {
         return false;
      }
      if (!this.isInstantAttackEnabled() && instantAttack) {
         return false;
      }

      if (this.lastAttackedEntityId != -1 && RotationManager.isMovementSyncEnabled()) {
         return false;
      }

      int previousSlot = InventoryUtils.getSelectedSlot();

      Entity targetEntity = ClientAccess.cnclientMinecraft.level.getEntity(entityId);
      boolean switchedForWeakness = false;
      if (targetEntity instanceof EndCrystal) {
         switchedForWeakness = this.selectWeaknessWeapon();
      }

      this.lastAttackedEntityId = entityId;

      InteractionHand hand = this.selectAttackHand(targetEntity, instantAttack);

      PacketSender.sendAttack(this.lastAttackedEntityId);
      if (!instantAttack) {
         ClientContext.swingManager.swingClientSide(hand);
      }

      SwingAction swingAction = SwingAction.HIT;
      InteractionHand packetSwingHand = InteractionHand.MAIN_HAND;

      ClientContext.swingManager.swingPacket(packetSwingHand, swingAction);

      this.resetAttackCooldown(hand);
      this.scheduleClientAttack(entityId);
      if (switchedForWeakness) {
         if (autoCrystal.weaknessSetting.getValue() == AutoCrystalWeaknessChoice.SILENT) {
            autoCrystal.ignoreNextSlotChange();

            InventoryUtils.selectHotbarSlotForPlacement(previousSlot);
         }
      }

      return true;
   }

   private InteractionHand selectAttackHand(
      Entity entity, boolean instantAttack
   ) {
      if (entity instanceof EndCrystal && !instantAttack) {
         return ClientAccess.cnclientMinecraft.player.getOffhandItem().getItem() == Items.END_CRYSTAL ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
      } else {
         return InteractionHand.MAIN_HAND;
      }
   }

   public boolean attackEntity(int entityId) {
      return this.attackEntity(entityId, false);
   }

   @EventHandler(priority = -300)
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      this.lastAttackedEntityId = -1;
   }
}
