 
















package net.minecraft.world.item;

import a.V3;
import a.YK;
import a._P;
import a.ug;
import b.b;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Position;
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
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TridentItem
extends Item
implements ProjectileItem {
    public static final int THROW_THRESHOLD_TIME = 10;
    public static final float BASE_DAMAGE = 8.0f;
    public static final float PROJECTILE_SHOOT_POWER = 2.5f;

    public TridentItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        b b2 = new b(true);
        ug ug2 = (ug)_P.H(ug.class);
        ItemStack itemStack = player.getItemInHand(interactionHand);
        if (EnchantmentHelper.getTridentSpinAttackStrength((ItemStack)itemStack, (LivingEntity)((Object)player)) > 0.0f && !player.isInWaterOrRain() && ug2 != null && ug2.L() && ((Boolean)ug2.c().f()).booleanValue()) {
            player.startUsingItem(interactionHand);
            b2.d((Object)InteractionResult.CONSUME);
        }
        if (b2.a()) {
            return (InteractionResult)b2.b();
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

    public Projectile asProjectile(Level level, Position position, ItemStack itemStack, Direction direction) {
        ThrownTrident thrownTrident = new ThrownTrident(level, position.x(), position.y(), position.z(), itemStack.copyWithCount(1));
        thrownTrident.pickup = AbstractArrow.Pickup.ALLOWED;
        return thrownTrident;
    }

    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder().add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 8.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, (double)-2.9f, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build();
    }

    public static Tool createToolProperties() {
        return new Tool(List.of(), 1.0f, 2, false);
    }

    @Override
    public int getUseDuration(ItemStack itemStack, LivingEntity livingEntity) {
        return 72000;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack itemStack) {
        return ItemUseAnimation.TRIDENT;
    }

    @Override
    public boolean releaseUsing(ItemStack itemStack, Level level, LivingEntity livingEntity, int n) {
        b b2 = new b(true);
        if (livingEntity == V3.p.player && EnchantmentHelper.getTridentSpinAttackStrength((ItemStack)itemStack, (LivingEntity)livingEntity) > 0.0f) {
            YK yK = new YK();
            yK.R();
            if (yK.w()) {
                b2.d((Object)false);
            }
        }
        if (b2.a()) {
            return (Boolean)b2.b();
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
