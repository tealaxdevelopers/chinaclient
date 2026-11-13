 
















package net.minecraft.world.item;

import a.GL;
import a.Pg;
import a.V3;
import a.Y9;
import a.su;
import a.zd;
import b.b;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;

public class BowItem
extends ProjectileWeaponItem {
    public static final int MAX_DRAW_DURATION = 20;
    public static final int DEFAULT_RANGE = 15;

    public BowItem(Item.Properties properties) {
        super(properties);
    }

    public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        boolean bl;
        ItemStack itemStack = player.getItemInHand(interactionHand);
        boolean bl2 = bl = !player.getProjectile(itemStack).isEmpty();
        if (player.hasInfiniteMaterials() || bl) {
            player.startUsingItem(interactionHand);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.FAIL;
    }

    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return ARROW_ONLY;
    }

    public int getDefaultProjectileRange() {
        return 15;
    }

    protected void shootProjectile(LivingEntity livingEntity, Projectile projectile, int n, float f, float f2, float f3, LivingEntity livingEntity2) {
        projectile.shootFromRotation((Entity)livingEntity, livingEntity.getXRot(), livingEntity.getYRot() + f3, 0.0f, f, f2);
    }

    public static float getPowerForTime(int n) {
        float f = (float)n / 20.0f;
        if ((f = (f * f + f * 2.0f) / 3.0f) > 1.0f) {
            f = 1.0f;
        }
        return f;
    }

    public int getUseDuration(ItemStack itemStack, LivingEntity livingEntity) {
        return 72000;
    }

    public ItemUseAnimation getUseAnimation(ItemStack itemStack) {
        return ItemUseAnimation.BOW;
    }

    public boolean releaseUsing(ItemStack itemStack, Level level, LivingEntity livingEntity, int n) {
        b b2 = new b(true);
        if (livingEntity == V3.p.player && livingEntity instanceof Player) {
            int n2;
            float f;
            Player player = (Player)((Object)livingEntity);
            if (!player.getProjectile(itemStack).isEmpty() && !((f = BowItem.getPowerForTime(n2 = this.getUseDuration(itemStack, livingEntity) - n)) < 0.1f)) {
                Y9 y9 = new Y9((Pg)new zd(itemStack), GL.q((Level)level), su.K((Player)player), n, n2, f);
                y9.R();
                if (y9.w()) {
                    b2.d((Object)false);
                }
            }
        }
        if (b2.a()) {
            return (Boolean)b2.b();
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
