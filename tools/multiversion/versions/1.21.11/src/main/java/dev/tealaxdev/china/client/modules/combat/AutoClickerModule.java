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
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.settings.SettingLabelCondition;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.exploit.MultiTaskModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.math.MathUtils;

import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.tealaxdev.china.mixin.MinecraftAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class AutoClickerModule extends Module {
   private static MultiTaskModule multiTaskModule;
   private final Setting<ModeChoice> modeSetting;
   private final Setting<Float> cpsSetting;
   private final Setting<Float> delaySetting;
   private final Setting<Boolean> friendProtectSetting;
   private final ElapsedTimer clickTimer;
   private float delayMultiplier;
   private final List<Long> recentClickTimes;

   static {
      multiTaskModule = (MultiTaskModule)ClientContext.getModule(MultiTaskModule.class);
   }

   @Override
   public String getInfo() {
      int recentClickCount = this.recentClickTimes.size();
      return String.valueOf(recentClickCount);
   }

   @EventHandler
   private void onWorldRender(WorldRenderEvent.BeforeBufferSource event) {
      this.recentClickTimes.removeIf(timestamp -> System.currentTimeMillis() - timestamp >= 1000L);

      float clicksPerSecond = this.cpsSetting.getValue();
      long clickIntervalMillis = (long)(1000.0F / clicksPerSecond);

      if (!this.delaySetting.isAtMinimum()) {

         clickIntervalMillis = (long)(clickIntervalMillis * this.delayMultiplier);
      }

      if (this.clickTimer.hasElapsed(clickIntervalMillis)) {
         this.performClick();
         this.recentClickTimes.add(System.currentTimeMillis());

         this.clickTimer.reset();

         float upperBound = this.delaySetting.getValue();
         this.delayMultiplier = MathUtils.randomFloat(
            1.0F, upperBound
         );
      }
   }

   private void performClick() {
      if (multiTaskModule.isToggled()) {
         if (ClientAccess.cnclientMinecraft.player.isUsingItem() || ClientAccess.cnclientMinecraft.screen != null) {
            (this.modeSetting.getValue()).clickDirectly();
            return;
         }
      }

      Key key = (this.modeSetting.getValue()).getKeyMapping().key;

      KeyMapping.click(key);
   }

   public boolean shouldProtectFriend(Entity target) {
      if (this.isToggled()) {
         if (this.friendProtectSetting.getValue() && target instanceof Player playerTarget) {
            Player friendTarget = playerTarget;

            if (ClientContext.socialRegistry.isFriendPlayer(friendTarget)) {
               return true;
            }
         }
      }

      return false;
   }

   public static void bindModules(ModuleRegistry registry) {
      multiTaskModule = (MultiTaskModule)registry.getModule(
         MultiTaskModule.class
      );
   }

   public AutoClickerModule() {
      super("AutoClicker", "Spam mouse buttons.", ModuleCategory.COMBAT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", AutoClickerModule.ModeChoice.LEFT));
      this.cpsSetting = this.add(new NumberSetting<>("CPS", 8.0F, 1.0F, 20.0F));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 1.0F, 1.0F, 3.0F)
         .withUnit("x").setBoundaryLabel("Off", SettingLabelCondition.MIN));
      this.friendProtectSetting = this.add(new BooleanSetting("FriendProtect", true));
      this.clickTimer = new ElapsedTimer();

      this.delayMultiplier = 1.0F;
      this.recentClickTimes = new ArrayList<>();
   }

   public enum ModeChoice implements NamedEntry {
      LEFT("Left"),
      RIGHT("Right");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      ModeChoice(String displayName) {
         this.displayName = displayName;
      }

      public KeyMapping getKeyMapping() {
         return this == LEFT
            ? ClientAccess.cnclientMinecraft.options.keyAttack
            : ClientAccess.cnclientMinecraft.options.keyUse;
      }

      public void clickDirectly() {
         if (this == LEFT) {
            ((MinecraftAccessor)ClientAccess.cnclientMinecraft).attack();
         } else {
            ((MinecraftAccessor)ClientAccess.cnclientMinecraft).interact();
         }
      }
   }
}
