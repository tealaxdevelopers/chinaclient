/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.movement.NoSlowModule;

import dev.tealaxdev.china.client.utils.KeyUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.ClientInput;
import net.minecraft.world.phys.Vec2;

public class FreecamInput extends ClientInput implements ClientAccess {
   private static NoSlowModule noSlow;

   static {
      noSlow = (NoSlowModule)ClientContext.getModule(NoSlowModule.class);
   }

   private boolean isMovementKeyDown(KeyMapping mapping) {
      if (noSlow.isToggled() && noSlow.isGuiMoveAllowed() && noSlow.guiMoveSetting.getValue()) {
         return KeyUtils.isPhysicallyDown(mapping);
      }
      return mapping.isDown();
   }

   @Override
   public void tick() {
      KeyMapping forwardKey = ClientAccess.cnclientMinecraft.options.keyUp;
      boolean positiveDown = this.isMovementKeyDown(forwardKey);
      KeyMapping backKey = ClientAccess.cnclientMinecraft.options.keyDown;
      boolean negativeDown = this.isMovementKeyDown(backKey);

      float forward = this.getAxisInput(positiveDown, negativeDown);
      KeyMapping leftKey = ClientAccess.cnclientMinecraft.options.keyLeft;
      positiveDown = this.isMovementKeyDown(leftKey);
      KeyMapping rightKey = ClientAccess.cnclientMinecraft.options.keyRight;
      negativeDown = this.isMovementKeyDown(rightKey);

      float sideways = this.getAxisInput(positiveDown, negativeDown);
      this.moveVector = new Vec2(sideways, forward);
   }

   private float getAxisInput(boolean positiveDown, boolean negativeDown) {
      return positiveDown == negativeDown ? 0.0F : positiveDown ? 1.0F : -1.0F;
   }

   public static void bindModules(ModuleRegistry registry) {
      noSlow = (NoSlowModule)registry.getModule(NoSlowModule.class);
   }
}
