/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.AbstractClientPlayerTickEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.utils.combat.ExtraBreakTarget;
import dev.tealaxdev.china.client.audio.BuiltinSound;
import dev.tealaxdev.china.client.audio.SoundClip;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.utils.collections.NamedIdentifier;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.player.SpeedMineModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.IdentifierSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public class AutoWalkModule extends Module {
   private static SpeedMineModule speedMineModule;
   private final Setting<Boolean> autoJumpSetting;
   private final Setting<Boolean> stuckNotifySetting;
   private final Setting<NamedIdentifier> soundSetting;
   private final Setting<Float> volumeSetting;
   private final Setting<Boolean> pauseSetting;
   private final Setting<Boolean> miningSetting;
   private final Setting<Boolean> eatingSetting;
   private int stuckTicks;

   private boolean isMining() {
      if (speedMineModule == null || !speedMineModule.isToggled()) {
         return ClientAccess.cnclientMinecraft.gameMode != null
            && ClientAccess.cnclientMinecraft.gameMode.isDestroying();
      }
      BlockPos miningPosition = speedMineModule.getMiningPos();
      ExtraBreakTarget extraTarget = speedMineModule.getExtraBreakTarget();
      return WorldUtils.canMineBlock(miningPosition)
         || extraTarget != null && WorldUtils.canMineBlock(extraTarget.getPosition());
   }

   @Override
   public void onDisable() {
      this.stuckTicks = 0;
      ClientContext.inputOverrides.requestReset();
   }

   static {
      ClientAccess.eventBus.subscribeStatic(AutoWalkModule.class);
   }

   private boolean shouldPauseForAction() {
      return this.eatingSetting.getValue() && ClientAccess.cnclientMinecraft.player.isUsingItem()
         || this.miningSetting.getValue() && this.isMining();
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      if (this.shouldPauseForAction()) {
         return;
      }
      double verticalDistance = Math.abs(ClientAccess.cnclientMinecraft.player.getY() - ClientAccess.cnclientMinecraft.player.yo);
      if (ClientContext.movementSpeedTracker.getCurrentSpeed() != 0.0 || !(verticalDistance < 0.2D)) {
         this.stuckTicks = 0;
         return;
      }
      if (this.stuckTicks == 5 && this.stuckNotifySetting.getValue()) {
         ChatUtils.printChat(Component.literal("You are stuck!"), ChatUtils.moduleSignature(this), ChatUtils.MessagePriority.HIGH);
         SoundClip sound = ClientContext.soundManager.getSound(this.soundSetting.getValue());
         sound.play(this.volumeSetting.getValue());
      }
      this.stuckTicks++;
   }

   @EventHandler
   private void onAbstractClientPlayerTickEvent(AbstractClientPlayerTickEvent event) {
      if (!this.shouldPauseForAction()) {
         ClientContext.inputOverrides.requestForwardMovement(1.0F);
         ClientContext.inputOverrides.requestForward(true);
         if (this.autoJumpSetting.getValue()) {
            ClientContext.inputOverrides.requestJump(true);
         }
      }
   }

   public static void bindReferencedModules(ModuleRegistry registry) {
      speedMineModule = (SpeedMineModule)registry.getModule(SpeedMineModule.class);
   }

   public AutoWalkModule() {
      super("AutoWalk", "Lets your forward key rest.", ModuleCategory.MOVEMENT, new String[0]);
      this.autoJumpSetting = this.add(new BooleanSetting("AutoJump", false));
      this.stuckNotifySetting = this.add(new BooleanSetting("StuckNotify", false).markVisibilityDependency());
      this.soundSetting = this.add(new IdentifierSetting("Sound", BuiltinSound.WARNING.getIdentifier()).dependsOn(this.stuckNotifySetting));
      this.volumeSetting = this.add(new NumberSetting<>("Volume", 1.0F, 0.0F, 1.0F).dependsOn(this.stuckNotifySetting));
      this.pauseSetting = this.add(new BooleanSetting("Pause", false).markAsGroup());
      this.miningSetting = this.add(new BooleanSetting("Mining", false).dependsOn(this.pauseSetting));
      this.eatingSetting = this.add(new BooleanSetting("Eating", false).dependsOn(this.pauseSetting));
   }
}
