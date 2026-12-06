package dev.tealaxdev.china.mixin;

import com.mojang.authlib.GameProfile;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.combat.RemotePlayerDamageAccess;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RemotePlayer.class)
public abstract class RemotePlayerMixin extends Player implements ClientAccess, RemotePlayerDamageAccess {

   public RemotePlayerMixin(Level level, GameProfile profile) {
//#if MC_1_21_5
      super(level, net.minecraft.core.BlockPos.ZERO, 0.0F, profile);
//#else
      super(level, profile);
//#endif
   }

   @Override
   public boolean damageSuper(DamageSource source, float amount) {
      if (!(this.level() instanceof ServerLevel serverLevel)) {
         // RemotePlayer is client-side: there is no server level to delegate to.
         return false;
      }
      return super.hurtServer(serverLevel, source, amount);
   }
}
