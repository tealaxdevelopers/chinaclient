//#if MC_1_21_8
package dev.tealaxdev.china.client.modules.movement;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.KeyboardInputTickEvent;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;
import dev.tealaxdev.china.client.events.LocalPlayerSendPositionEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.utils.movement.MovementPhysics;
import dev.tealaxdev.china.client.utils.math.Vec3Utils;
import dev.tealaxdev.china.client.utils.inventory.ItemUtils;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.utils.inventory.EnchantmentUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

public class LongJumpModule extends Module {
   public final Setting<ModeChoice> modeSetting;
   public final Setting<Float> jumpSpeedSetting;
   public final Setting<Boolean> inLiquidSetting;
   public final Setting<Integer> amountSetting;
   public final Setting<Boolean> autoJumpSetting;
   public final Setting<Boolean> useTimerSetting;
   public final Setting<Boolean> autoDisableSetting;
   protected double moveSpeed;
   protected double previousHorizontalDistance;
   protected int movementStage;
   private boolean alternateBoost;
   private boolean jumpRequested;
   private int spearUses;

   private InventoryUtils.SwapSlot findLungeWeapon() {
      // 1.21.8 has neither the spear item tag nor the Lunge enchantment.
      return new InventoryUtils.SwapSlot(-1, true, InteractionHand.MAIN_HAND);
   }

   private void handleSpearLanding() {
      boolean completedJump = this.autoDisableSetting.getValue()
         ? this.jumpRequested
         : this.spearUses > 0;
      if (this.autoDisableSetting.getValue() && completedJump) {
         this.disable();
      } else {
         if (this.autoJumpSetting.getValue()) {
            ClientContext.inputOverrides.requestJump(true);
            this.jumpRequested = true;
         } else {
            this.jumpRequested = false;
         }

         this.spearUses = 0;
      }
   }

   @Override
   public void onEnable() {
      this.jumpRequested = false;
      this.spearUses = 0;
      // A fresh enable must start a fresh plain-jump sequence; stage/motion
      // left over from an interrupted jump corrupted the first tick.
      this.movementStage = 4;
      this.moveSpeed = 0.0D;
      this.previousHorizontalDistance = 0.0D;
      this.alternateBoost = false;
   }

   @EventHandler
   private void onSpearTick(LocalPlayerPreTickEvent event) {
      if (this.modeSetting.getValue() != LongJumpModule.ModeChoice.SPEAR) {
         return;
      }

      int selectedSlot = InventoryUtils.getSelectedSlot();

      InventoryUtils.SwapSlot weapon = this.findLungeWeapon();
      if (!weapon.isFound()) {
         return;
      }
      if (ClientAccess.cnclientMinecraft.player.onGround()) {
         this.handleSpearLanding();
         return;
      }
      if (!this.jumpRequested) {
         return;
      }
      if (ClientAccess.cnclientMinecraft.player.isFallFlying()) {
         return;
      }

      if (PlayerStateUtils.isHungerLimited()) {
         return;
      }
      int usesBeforeLunge = this.spearUses;
      Integer useLimit = this.amountSetting.getValue();
      if (usesBeforeLunge >= useLimit) {
         return;
      }
      if (PlayerStateUtils.isInLiquid(ClientAccess.cnclientMinecraft.player)) {
         return;
      }

      float attackStrength = ClientAccess.cnclientMinecraft.player.getAttackStrengthScale(1.0F);

      if (attackStrength < 1.0F) {
         return;
      }
      this.performSpearLunge(weapon, selectedSlot);
      this.spearUses++;
      if (this.autoDisableSetting.getValue()) {
         int usesAfterLunge = this.spearUses;
         Integer completedUseLimit = this.amountSetting.getValue();
         if (usesAfterLunge >= completedUseLimit) {
            this.disable();
         }
      }
   }

   private void performSpearLunge(InventoryUtils.SwapSlot weapon, int selectedSlot) {
      // No piercing weapon component or piercingAttack() exists in 1.21.8.
      // findLungeWeapon() reports no slot, so this path is never reached.
   }

   @EventHandler(priority = 100)
   public void onJumpInput(KeyboardInputTickEvent event) {
      if (event.getInput().keyPresses.jump()) {
         this.jumpRequested = true;
      }
   }

   @EventHandler(priority = 100)
   private void measureHorizontalDistance(LocalPlayerSendPositionEvent event) {
      if (event.getStage() != EventStage.Post) {
         if (this.modeSetting.getValue() == LongJumpModule.ModeChoice.PLAIN) {
            if (!MovementPhysics.isLocalPlayerMoving()) {
               this.movementStage = 4;
            }

            double deltaX = ClientAccess.cnclientMinecraft.player.getX()
               - ClientAccess.cnclientMinecraft.player.xo;
            double deltaZ = ClientAccess.cnclientMinecraft.player.getZ()
               - ClientAccess.cnclientMinecraft.player.zo;
            double distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
            this.previousHorizontalDistance = Math.sqrt(distanceSquared);
         }
      }
   }

   @EventHandler
   private void applyPlainMovement(LocalPlayerMoveEvent event) {
      if (this.modeSetting.getValue() != ModeChoice.PLAIN || this.collidesWithSuffocatingColumn()
         || this.isLiquidBlocked() || ClientAccess.cnclientMinecraft.player.isFallFlying()
         || ClientAccess.cnclientMinecraft.player.isSpectator()) {
         // The timer is requested below only in this handler; when the mode or
         // the movement state changes, no later branch releases it.
         ClientContext.tickRateController.releaseMultiplier(this);
         return;
      }
      double motionY = event.getY();
      if (this.useTimerSetting.getValue()) {
         if (ClientContext.serverStateManager.getSetbackTimer().hasElapsed(250L)) {
            ClientContext.tickRateController.requestMultiplier(this, 1.0888F);
         } else {
            ClientContext.tickRateController.releaseMultiplier(this);
         }
      }
      if (!ClientContext.serverStateManager.getSetbackTimer().hasElapsed(250L) && this.autoDisableSetting.getValue()) {
         this.toggle();
      }
      double jumpSpeedScale = 2.0F * this.jumpSpeedSetting.getValue();
      double baseSpeed = 0.2873D * jumpSpeedScale;
      if (this.movementStage == 1 && MovementPhysics.isLocalPlayerMoving()) {
         this.moveSpeed = 1.35D * MovementPhysics.applySpeedEffects(false, baseSpeed) - 0.01D;
      } else if (this.movementStage == 2 && MovementPhysics.isLocalPlayerMoving()) {
         motionY = 0.42D + MovementPhysics.getJumpBoost();
         this.moveSpeed *= this.alternateBoost ? 1.6835D : 1.395D;
      } else if (this.movementStage == 3) {
         this.moveSpeed = this.previousHorizontalDistance
            - 0.6600000262260437D * (this.previousHorizontalDistance - MovementPhysics.applySpeedEffects(true, baseSpeed));
         this.alternateBoost = !this.alternateBoost;
      } else {
         LocalPlayer player = ClientAccess.cnclientMinecraft.player;
         if (player.verticalCollision
            || !ClientAccess.cnclientMinecraft.level.noCollision(player.getBoundingBox().move(0.0, player.getDeltaMovement().y, 0.0))) {
            if (this.movementStage > 0) {
               this.movementStage = MovementPhysics.isLocalPlayerMoving() ? 1 : 0;
            }
         }
         this.moveSpeed = this.previousHorizontalDistance - this.previousHorizontalDistance / 159.0D;
      }
      this.moveSpeed = Math.max(this.moveSpeed, MovementPhysics.applySpeedEffects(false, baseSpeed));
      double motionX = 0.0;
      double motionZ = 0.0;
      if (MovementPhysics.isLocalPlayerMoving()) {
         LocalPlayer player = ClientAccess.cnclientMinecraft.player;
         float yaw = player.getViewYRot(RenderUtils.getPartialTick());
         double[] horizontal = MovementPhysics.getHorizontalMotion(yaw, player.input, this.moveSpeed);
         motionX = horizontal[0];
         motionZ = horizontal[1];
      }
      Vec3Utils.setComponents(event.getVelocity(), motionX, motionY, motionZ);
      if (MovementPhysics.isLocalPlayerMoving()) {
         this.movementStage++;
      }
   }

   public boolean collidesWithSuffocatingColumn() {
      AABB playerBounds = ClientAccess.cnclientMinecraft.player.getBoundingBox();
      AABB columnBox = new AABB(
         ClientAccess.cnclientMinecraft.player.blockPosition().getX(),
         playerBounds.minY,
         ClientAccess.cnclientMinecraft.player.blockPosition().getZ(),
         ClientAccess.cnclientMinecraft.player.blockPosition().getX() + 1.0D,
         playerBounds.maxY,
         ClientAccess.cnclientMinecraft.player.blockPosition().getZ() + 1.0D
      );

      double inset = 1e-07D;
      AABB collisionBox = columnBox.deflate(inset);
      return ClientAccess.cnclientMinecraft.level.collidesWithSuffocatingBlock(ClientAccess.cnclientMinecraft.player, collisionBox);
   }


   public boolean isLiquidBlocked() {
      if (PlayerStateUtils.isInLiquid(ClientAccess.cnclientMinecraft.player)) {
         if (!this.inLiquidSetting.getValue()) {
            return true;
         }
      }

      return false;
   }

   public LongJumpModule() {
      super("LongJump", "Makes you jump fast 'n far.", ModuleCategory.MOVEMENT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", ModeChoice.PLAIN));
      Predicate<Object> jumpSpeedVisible = ignored -> this.modeSetting.getValue() == ModeChoice.PLAIN;
      this.jumpSpeedSetting = this.add(new NumberSetting<>("JumpSpeed", 1.0F, 0.0F, 5.0F, jumpSpeedVisible));
      Predicate<Object> inLiquidVisible = ignored -> this.modeSetting.getValue() == ModeChoice.PLAIN;
      this.inLiquidSetting = this.add(new BooleanSetting("InLiquid", false, inLiquidVisible));
      Predicate<Object> amountVisible = ignored -> this.modeSetting.getValue() == ModeChoice.SPEAR;
      this.amountSetting = this.add(new NumberSetting<>("Amount", 2, 1, 4, amountVisible));
      Predicate<Object> autoJumpVisible = ignored -> this.modeSetting.getValue() == ModeChoice.SPEAR;
      this.autoJumpSetting = this.add(new BooleanSetting("AutoJump", true, autoJumpVisible));
      this.useTimerSetting = this.add(new BooleanSetting("UseTimer", true));
      this.useTimerSetting.setChangeCallback(() -> {
         if (!this.useTimerSetting.getValue()) {
            ClientContext.tickRateController.releaseMultiplier(this);
         }
      });
      this.autoDisableSetting = this.add(new BooleanSetting("AutoDisable", true));

      this.movementStage = 4;
   }

   public enum ModeChoice implements NamedEntry {
      PLAIN("Plain"),
      SPEAR("Spear");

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
//#else
package dev.tealaxdev.china.client.modules.movement;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.KeyboardInputTickEvent;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;
import dev.tealaxdev.china.client.events.LocalPlayerSendPositionEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.utils.movement.MovementPhysics;
import dev.tealaxdev.china.client.utils.math.Vec3Utils;
import dev.tealaxdev.china.client.utils.inventory.ItemUtils;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.utils.inventory.EnchantmentUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;

public class LongJumpModule extends Module {
   public final Setting<ModeChoice> modeSetting;
   public final Setting<Float> jumpSpeedSetting;
   public final Setting<Boolean> inLiquidSetting;
   public final Setting<Integer> amountSetting;
   public final Setting<Boolean> autoJumpSetting;
   public final Setting<Boolean> useTimerSetting;
   public final Setting<Boolean> autoDisableSetting;
   protected double moveSpeed;
   protected double previousHorizontalDistance;
   protected int movementStage;
   private boolean alternateBoost;
   private boolean jumpRequested;
   private int spearUses;

   private InventoryUtils.SwapSlot findLungeWeapon() {
      Predicate<ItemStack> weaponPredicate = stack -> {
         if (ItemUtils.isSpear(stack)) {
            if (EnchantmentUtils.hasEnchantment(Enchantments.LUNGE, stack)) {
               return true;
            }
         }

         return false;
      };
      return InventoryUtils.findSwapSlot(weaponPredicate, true);
   }

   private void handleSpearLanding() {
      boolean completedJump = this.autoDisableSetting.getValue()
         ? this.jumpRequested
         : this.spearUses > 0;
      if (this.autoDisableSetting.getValue() && completedJump) {
         this.disable();
      } else {
         if (this.autoJumpSetting.getValue()) {
            ClientContext.inputOverrides.requestJump(true);
            this.jumpRequested = true;
         } else {
            this.jumpRequested = false;
         }

         this.spearUses = 0;
      }
   }

   @Override
   public void onEnable() {
      this.jumpRequested = false;
      this.spearUses = 0;
      // A fresh enable must start a fresh plain-jump sequence; stage/motion
      // left over from an interrupted jump corrupted the first tick.
      this.movementStage = 4;
      this.moveSpeed = 0.0D;
      this.previousHorizontalDistance = 0.0D;
      this.alternateBoost = false;
   }

   @EventHandler
   private void onSpearTick(LocalPlayerPreTickEvent event) {
      if (this.modeSetting.getValue() != LongJumpModule.ModeChoice.SPEAR) {
         return;
      }

      int selectedSlot = InventoryUtils.getSelectedSlot();

      InventoryUtils.SwapSlot weapon = this.findLungeWeapon();
      if (!weapon.isFound()) {
         return;
      }
      if (ClientAccess.cnclientMinecraft.player.onGround()) {
         this.handleSpearLanding();
         return;
      }
      if (!this.jumpRequested) {
         return;
      }
      if (ClientAccess.cnclientMinecraft.player.isFallFlying()) {
         return;
      }

      if (PlayerStateUtils.isHungerLimited()) {
         return;
      }
      int usesBeforeLunge = this.spearUses;
      Integer useLimit = this.amountSetting.getValue();
      if (usesBeforeLunge >= useLimit) {
         return;
      }
      if (PlayerStateUtils.isInLiquid(ClientAccess.cnclientMinecraft.player)) {
         return;
      }

      float attackStrength = ClientAccess.cnclientMinecraft.player.getAttackStrengthScale(1.0F);

      if (attackStrength < 1.0F) {
         return;
      }
      this.performSpearLunge(weapon, selectedSlot);
      this.spearUses++;
      if (this.autoDisableSetting.getValue()) {
         int usesAfterLunge = this.spearUses;
         Integer completedUseLimit = this.amountSetting.getValue();
         if (usesAfterLunge >= completedUseLimit) {
            this.disable();
         }
      }
   }

   private void performSpearLunge(InventoryUtils.SwapSlot weapon, int selectedSlot) {
      ItemStack componentStack = weapon.getStack();
      PiercingWeapon piercingWeapon = ((DataComponentHolder)componentStack).get(DataComponents.PIERCING_WEAPON);
      if (weapon.hand() == InteractionHand.OFF_HAND) {
         int containerSlot = InventoryUtils.toMenuSlot(selectedSlot);

//#if MC_1_21_11
         InventoryUtils.clickSlot(containerSlot, 40, ClickType.SWAP);
//#else
         InventoryUtils.clickSlot(containerSlot, 40, ContainerInput.SWAP);
//#endif
      } else {
         InventoryUtils.swapTo(weapon);
      }

      ClientAccess.cnclientMinecraft.gameMode.piercingAttack(piercingWeapon);
      ClientAccess.cnclientMinecraft.player.swing(InteractionHand.MAIN_HAND);
      ClientAccess.cnclientMinecraft.player.resetOnlyAttackStrengthTicker();
      if (weapon.hand() == InteractionHand.OFF_HAND) {
         int convertedRestoreSlot = InventoryUtils.toMenuSlot(selectedSlot);

//#if MC_1_21_11
         InventoryUtils.clickSlot(convertedRestoreSlot, 40, ClickType.SWAP);
//#else
         InventoryUtils.clickSlot(convertedRestoreSlot, 40, ContainerInput.SWAP);
//#endif
      } else {
         InventoryUtils.swapBack(selectedSlot, weapon);
      }
   }

   @EventHandler(priority = 100)
   public void onJumpInput(KeyboardInputTickEvent event) {
      if (event.getInput().keyPresses.jump()) {
         this.jumpRequested = true;
      }
   }

   @EventHandler(priority = 100)
   private void measureHorizontalDistance(LocalPlayerSendPositionEvent event) {
      if (event.getStage() != EventStage.Post) {
         if (this.modeSetting.getValue() == LongJumpModule.ModeChoice.PLAIN) {
            if (!MovementPhysics.isLocalPlayerMoving()) {
               this.movementStage = 4;
            }

            double deltaX = ClientAccess.cnclientMinecraft.player.getX()
               - ClientAccess.cnclientMinecraft.player.xo;
            double deltaZ = ClientAccess.cnclientMinecraft.player.getZ()
               - ClientAccess.cnclientMinecraft.player.zo;
            double distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
            this.previousHorizontalDistance = Math.sqrt(distanceSquared);
         }
      }
   }

   @EventHandler
   private void applyPlainMovement(LocalPlayerMoveEvent event) {
      if (this.modeSetting.getValue() != ModeChoice.PLAIN || this.collidesWithSuffocatingColumn()
         || this.isLiquidBlocked() || ClientAccess.cnclientMinecraft.player.isFallFlying()
         || ClientAccess.cnclientMinecraft.player.isSpectator()) {
         // The timer is requested below only in this handler; when the mode or
         // the movement state changes, no later branch releases it.
         ClientContext.tickRateController.releaseMultiplier(this);
         return;
      }
      double motionY = event.getY();
      if (this.useTimerSetting.getValue()) {
         if (ClientContext.serverStateManager.getSetbackTimer().hasElapsed(250L)) {
            ClientContext.tickRateController.requestMultiplier(this, 1.0888F);
         } else {
            ClientContext.tickRateController.releaseMultiplier(this);
         }
      }
      if (!ClientContext.serverStateManager.getSetbackTimer().hasElapsed(250L) && this.autoDisableSetting.getValue()) {
         this.toggle();
      }
      double jumpSpeedScale = 2.0F * this.jumpSpeedSetting.getValue();
      double baseSpeed = 0.2873D * jumpSpeedScale;
      if (this.movementStage == 1 && MovementPhysics.isLocalPlayerMoving()) {
         this.moveSpeed = 1.35D * MovementPhysics.applySpeedEffects(false, baseSpeed) - 0.01D;
      } else if (this.movementStage == 2 && MovementPhysics.isLocalPlayerMoving()) {
         motionY = 0.42D + MovementPhysics.getJumpBoost();
         this.moveSpeed *= this.alternateBoost ? 1.6835D : 1.395D;
      } else if (this.movementStage == 3) {
         this.moveSpeed = this.previousHorizontalDistance
            - 0.6600000262260437D * (this.previousHorizontalDistance - MovementPhysics.applySpeedEffects(true, baseSpeed));
         this.alternateBoost = !this.alternateBoost;
      } else {
         LocalPlayer player = ClientAccess.cnclientMinecraft.player;
         if (player.verticalCollision
            || !ClientAccess.cnclientMinecraft.level.noCollision(player.getBoundingBox().move(0.0, player.getDeltaMovement().y, 0.0))) {
            if (this.movementStage > 0) {
               this.movementStage = MovementPhysics.isLocalPlayerMoving() ? 1 : 0;
            }
         }
         this.moveSpeed = this.previousHorizontalDistance - this.previousHorizontalDistance / 159.0D;
      }
      this.moveSpeed = Math.max(this.moveSpeed, MovementPhysics.applySpeedEffects(false, baseSpeed));
      double motionX = 0.0;
      double motionZ = 0.0;
      if (MovementPhysics.isLocalPlayerMoving()) {
         LocalPlayer player = ClientAccess.cnclientMinecraft.player;
         float yaw = player.getViewYRot(RenderUtils.getPartialTick());
         double[] horizontal = MovementPhysics.getHorizontalMotion(yaw, player.input, this.moveSpeed);
         motionX = horizontal[0];
         motionZ = horizontal[1];
      }
      Vec3Utils.setComponents(event.getVelocity(), motionX, motionY, motionZ);
      if (MovementPhysics.isLocalPlayerMoving()) {
         this.movementStage++;
      }
   }

   public boolean collidesWithSuffocatingColumn() {
      AABB playerBounds = ClientAccess.cnclientMinecraft.player.getBoundingBox();
      AABB columnBox = new AABB(
         ClientAccess.cnclientMinecraft.player.blockPosition().getX(),
         playerBounds.minY,
         ClientAccess.cnclientMinecraft.player.blockPosition().getZ(),
         ClientAccess.cnclientMinecraft.player.blockPosition().getX() + 1.0D,
         playerBounds.maxY,
         ClientAccess.cnclientMinecraft.player.blockPosition().getZ() + 1.0D
      );

      double inset = 1e-07D;
      AABB collisionBox = columnBox.deflate(inset);
      return ClientAccess.cnclientMinecraft.level.collidesWithSuffocatingBlock(ClientAccess.cnclientMinecraft.player, collisionBox);
   }


   public boolean isLiquidBlocked() {
      if (PlayerStateUtils.isInLiquid(ClientAccess.cnclientMinecraft.player)) {
         if (!this.inLiquidSetting.getValue()) {
            return true;
         }
      }

      return false;
   }

   public LongJumpModule() {
      super("LongJump", "Makes you jump fast 'n far.", ModuleCategory.MOVEMENT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", ModeChoice.PLAIN));
      Predicate<Object> jumpSpeedVisible = ignored -> this.modeSetting.getValue() == ModeChoice.PLAIN;
      this.jumpSpeedSetting = this.add(new NumberSetting<>("JumpSpeed", 1.0F, 0.0F, 5.0F, jumpSpeedVisible));
      Predicate<Object> inLiquidVisible = ignored -> this.modeSetting.getValue() == ModeChoice.PLAIN;
      this.inLiquidSetting = this.add(new BooleanSetting("InLiquid", false, inLiquidVisible));
      Predicate<Object> amountVisible = ignored -> this.modeSetting.getValue() == ModeChoice.SPEAR;
      this.amountSetting = this.add(new NumberSetting<>("Amount", 2, 1, 4, amountVisible));
      Predicate<Object> autoJumpVisible = ignored -> this.modeSetting.getValue() == ModeChoice.SPEAR;
      this.autoJumpSetting = this.add(new BooleanSetting("AutoJump", true, autoJumpVisible));
      this.useTimerSetting = this.add(new BooleanSetting("UseTimer", true));
      this.useTimerSetting.setChangeCallback(() -> {
         if (!this.useTimerSetting.getValue()) {
            ClientContext.tickRateController.releaseMultiplier(this);
         }
      });
      this.autoDisableSetting = this.add(new BooleanSetting("AutoDisable", true));

      this.movementStage = 4;
   }

   public enum ModeChoice implements NamedEntry {
      PLAIN("Plain"),
      SPEAR("Spear");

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
//#endif
