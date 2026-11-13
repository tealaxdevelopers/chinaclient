/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.mixin;

import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Input.class)
public interface InputAccessor {
   @Mutable
   @Accessor("shift")
   void cnclient$setSneak(boolean shift);

   @Mutable
   @Accessor("sprint")
   void cnclient$setSprint(boolean sprint);

   @Mutable
   @Accessor("jump")
   void cnclient$setJump(boolean jump);

   @Mutable
   @Accessor("forward")
   void cnclient$setForward(boolean forward);

   @Mutable
   @Accessor("backward")
   void cnclient$setBack(boolean backward);

   @Mutable
   @Accessor("left")
   void cnclient$setLeft(boolean left);

   @Mutable
   @Accessor("right")
   void cnclient$setRight(boolean right);
}
