/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.combat.TargetSelector;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.inventory.ItemUtils;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/** Mace aura that only attacks after the configured fall distance. */
public class SpearAuraModule extends Module {
   private final Setting<Float> rangeSetting;
   private final Setting<Float> wallsRangeSetting;
   private final Setting<Float> fallDistanceSetting;
   private final Setting<Integer> delaySetting;
   private final Setting<Boolean> rotateSetting;
   private final Setting<Boolean> playersSetting;
   private final Setting<Boolean> mobsSetting;
   private final Setting<Boolean> animalsSetting;
   private final Setting<Boolean> villagersSetting;
   private final Setting<Boolean> ignoreNakedsSetting;
   private final ElapsedTimer attackTimer = new ElapsedTimer();
   private Entity target;

   public SpearAuraModule() {
      super("SpearAura", "Hits targets with a mace after falling far enough.", ModuleCategory.COMBAT);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 3.0F, 0.0F, 6.0F).withUnit("m"));
      this.wallsRangeSetting = this.add(new NumberSetting<>("WallsRange", 3.0F, 0.0F, 6.0F).withUnit("m"));
      this.fallDistanceSetting = this.add(new NumberSetting<>("FallDistance", 2.0F, 0.0F, 10.0F));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 300, 0, 2000).withUnit("ms"));
      this.rotateSetting = this.add(new BooleanSetting("Rotate", true));
      this.playersSetting = this.add(new BooleanSetting("Players", true));
      this.mobsSetting = this.add(new BooleanSetting("Mobs", false));
      this.animalsSetting = this.add(new BooleanSetting("Animals", false));
      this.villagersSetting = this.add(new BooleanSetting("Villagers", false));
      this.ignoreNakedsSetting = this.add(new BooleanSetting("IgnoreNakeds", false));
      this.attackTimer.reset();
   }

   @Override
   public void onDisable() {
      this.target = null;
   }

   @EventHandler
   private void onLocalPlayerTick(LocalPlayerTickEvent event) {
      if (this.isWorldUnavailable() || ClientAccess.cnclientMinecraft.gameMode == null) {
         return;
      }
      if (ClientAccess.cnclientMinecraft.player.fallDistance < this.fallDistanceSetting.getValue()) {
         return;
      }
      if (!this.attackTimer.hasElapsed(this.delaySetting.getValue())) {
         return;
      }

      TargetSelector selector = new TargetSelector()
         .range(this.rangeSetting.getValue())
         .wallRange(this.wallsRangeSetting.getValue())
         .withPlayers(this.playersSetting.getValue())
         .withHostiles(this.mobsSetting.getValue())
         .withAnimals(this.animalsSetting.getValue())
         .withVillagers(this.villagersSetting.getValue())
         .ignoreNakeds(this.ignoreNakedsSetting.getValue())
         .filter(entity -> ClientContext.socialRegistry == null || !ClientContext.socialRegistry.isFriendEntity(entity));
      Entity selected = selector.select();
      if (selected == null) {
         return;
      }
      this.target = selected;

      if (this.rotateSetting.getValue()) {
         ClientContext.rotationManager.requestRotation(RotationManager.getRotationsToEntity(selected), 70);
      }

      ItemStack held = ClientAccess.cnclientMinecraft.player.getMainHandItem();
      if (ItemUtils.isMace(held)) {
         this.attack(selected);
         return;
      }

      InventoryUtils.SwapSlot maceSlot = InventoryUtils.findSwapSlot(ItemUtils::isMace, true);
      if (!maceSlot.isFound() || maceSlot.hand() == InteractionHand.OFF_HAND) {
         return;
      }
      int previousSlot = InventoryUtils.getSelectedSlot();
      InventoryUtils.runWithSwap(previousSlot, maceSlot, () -> this.attack(selected));
   }

   private void attack(Entity target) {
      ClientAccess.cnclientMinecraft.gameMode.attack(ClientAccess.cnclientMinecraft.player, target);
      ClientAccess.cnclientMinecraft.player.swing(InteractionHand.MAIN_HAND);
      this.attackTimer.reset();
   }

   @Override
   public String getInfo() {
      return this.target == null ? null : this.target.getName().getString();
   }
}
