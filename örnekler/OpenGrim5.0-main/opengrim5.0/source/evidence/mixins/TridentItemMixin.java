 

















package grim.mixins;

import a.YK;
import grim.mixin.Mixin;
import grim.modules.movement.TridentBoost;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

@Mixin(target = "net.minecraft.world.item.TridentItem")
public abstract class TridentItemMixin {
    
    
    public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        CancellableEvent event = new CancellableEvent(true);
        TridentBoost ug2 = (TridentBoost)GrimBridge.H(TridentBoost.class);
        ItemStack itemStack = player.getItemInHand(interactionHand);
        if (EnchantmentHelper.getTridentSpinAttackStrength((ItemStack)itemStack, (LivingEntity)((Object)player)) > 0.0f && !player.isInWaterOrRain() && ug2 != null && ug2.L() && ((Boolean)ug2.c().f()).booleanValue()) {
            player.startUsingItem(interactionHand);
            event.setReturnValue((Object)InteractionResult.CONSUME);
        }
        if (event.isCancelled()) {
            return (InteractionResult)event.getReturnValue();
        }
        ItemStack itemStack2 = player.getItemInHand(interactionHand);
        if (itemStack2.nextDamageWillBreak()) {
            return InteractionResult.FAIL;
        }
        if (EnchantmentHelper.getTridentSpinAttackStrength((ItemStack)itemStack2, (LivingEntity)((Object)player)) > 0.0f && !player.isInWaterOrRain()) {
            return InteractionResult.FAIL;
        }
        player.startUsingItem(interactionHand);
        return InteractionResult.CONSUME;
    }

    
    public boolean releaseUsing(ItemStack itemStack, Level level, LivingEntity livingEntity, int n) {
        CancellableEvent event = new CancellableEvent(true);
        if (livingEntity == Minecraft.getInstance().player && EnchantmentHelper.getTridentSpinAttackStrength((ItemStack)itemStack, (LivingEntity)livingEntity) > 0.0f) {
            YK yK = new YK();
            yK.R();
            if (yK.w()) {
                event.setReturnValue((Object)false);
            }
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        Player player = (Player)((Object)livingEntity);
        int n2 = this.getUseDuration(itemStack, livingEntity) - n;
        if (n2 < 10) {
            return false;
        }
        float f = EnchantmentHelper.getTridentSpinAttackStrength((ItemStack)itemStack, (LivingEntity)((Object)player));
        if (f > 0.0f && (!player.isInWaterOrRain() || player.isPassenger())) {
            return false;
        }
        if (itemStack.nextDamageWillBreak()) {
            return false;
        }
        Holder holder = EnchantmentHelper.pickHighestLevel((ItemStack)itemStack, (DataComponentType)EnchantmentEffectComponents.TRIDENT_SOUND).orElse(SoundEvents.TRIDENT_THROW);
        player.awardStat(Stats.ITEM_USED.get((Object)this));
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            itemStack.hurtWithoutBreaking(1, player);
            if (f == 0.0f) {
                ItemStack itemStack2 = itemStack.consumeAndReturn(1, (LivingEntity)((Object)player));
                ThrownTrident thrownTrident = (ThrownTrident)Projectile.spawnProjectileFromRotation(ThrownTrident::new, (ServerLevel)serverLevel, (ItemStack)itemStack2, (LivingEntity)((Object)player), (float)0.0f, (float)2.5f, (float)1.0f);
                if (player.hasInfiniteMaterials()) {
                    thrownTrident.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                }
                level.playSound(null, (Entity)thrownTrident, (SoundEvent)holder.value(), SoundSource.PLAYERS, 1.0f, 1.0f);
                return true;
            }
        }
        if (f > 0.0f) {
            float f2 = player.getYRot();
            float f3 = player.getXRot();
            float f4 = -Mth.sin((double)(f2 * ((float)Math.PI / 180))) * Mth.cos((double)(f3 * ((float)Math.PI / 180)));
            float f5 = -Mth.sin((double)(f3 * ((float)Math.PI / 180)));
            float f6 = Mth.cos((double)(f2 * ((float)Math.PI / 180))) * Mth.cos((double)(f3 * ((float)Math.PI / 180)));
            float f7 = Mth.sqrt((float)(f4 * f4 + f5 * f5 + f6 * f6));
            player.push(f4 *= f / f7, f5 *= f / f7, f6 *= f / f7);
            player.startAutoSpinAttack(20, 8.0f, itemStack);
            if (player.onGround()) {
                float f8 = 1.1999999f;
                player.move(MoverType.SELF, new Vec3(0.0, 1.1999999284744263, 0.0));
            }
            level.playSound(null, (Entity)((Object)player), (SoundEvent)holder.value(), SoundSource.PLAYERS, 1.0f, 1.0f);
            return true;
        }
        return false;
    }

}
