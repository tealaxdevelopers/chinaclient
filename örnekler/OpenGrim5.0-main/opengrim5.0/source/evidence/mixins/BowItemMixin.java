 

















package grim.mixins;

import a.GL;
import a.Pg;
import a.Y9;
import a.su;
import a.zd;
import grim.mixin.Mixin;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

@Mixin(target = "net.minecraft.world.item.BowItem")
public abstract class BowItemMixin {
    
    
    public boolean releaseUsing(ItemStack itemStack, Level level, LivingEntity livingEntity, int n) {
        CancellableEvent event = new CancellableEvent(true);
        if (livingEntity == Minecraft.getInstance().player && livingEntity instanceof Player) {
            int n2;
            float f;
            Player player = (Player)((Object)livingEntity);
            if (!player.getProjectile(itemStack).isEmpty() && !((f = BowItem.getPowerForTime(n2 = this.getUseDuration(itemStack, livingEntity) - n)) < 0.1f)) {
                Y9 y9 = new Y9((Pg)new zd(itemStack), GL.q((Level)level), su.K((Player)player), n, n2, f);
                y9.R();
                if (y9.w()) {
                    event.setReturnValue((Object)false);
                }
            }
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        Player player = (Player)((Object)livingEntity);
        ItemStack itemStack2 = player.getProjectile(itemStack);
        if (itemStack2.isEmpty()) {
            return false;
        }
        int n3 = this.getUseDuration(itemStack, livingEntity) - n;
        float f = BowItem.getPowerForTime(n3);
        if ((double)f < 0.1) {
            return false;
        }
        List list = BowItem.draw((ItemStack)itemStack, (ItemStack)itemStack2, (LivingEntity)((Object)player));
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            if (!list.isEmpty()) {
                this.shoot(serverLevel, (LivingEntity)((Object)player), player.getUsedItemHand(), itemStack, list, f * 3.0f, 1.0f, f == 1.0f, null);
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0f, 1.0f / (level.getRandom().nextFloat() * 0.4f + 1.2f) + f * 0.5f);
        player.awardStat(Stats.ITEM_USED.get((Object)this));
        return true;
    }

}
