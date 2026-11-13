package me.itsmahir.traceware.client.modules.impl.miscellaneous;

import com.mojang.authlib.GameProfile;
import lombok.Getter;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.entity.AttackEntityEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerPopEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.*;
import me.itsmahir.traceware.api.mixins.accessors.entity.EntityAccessor;
import me.itsmahir.traceware.api.mixins.accessors.entity.LivingEntityAccessor;
import me.itsmahir.traceware.api.utils.system.Timer;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

import java.util.LinkedList;
import java.util.Queue;
import java.util.UUID;

@RegisterModule(name = "FakePlayer", description = "Spawns a fake player with movement recording/playback, auto totem, and auto gapple.", category = Module.Category.MISCELLANEOUS)
public class FakePlayerModule extends Module {

    private enum State { IDLE, RECORDING, PLAYING }

    private State state = State.IDLE;
    private final Queue<Location> recordedPositions = new LinkedList<>();
    private final LinkedList<Location> recordedList = new LinkedList<>();

    public StringSetting name = new StringSetting("Name", "The ghost's name.", "Cat");
    public NumberSetting health = new NumberSetting("Health", "The ghost's health on spawn.", 36.0f, 1.0f, 36.0f);
    public NumberSetting absorption = new NumberSetting("Absorption", "The ghost's absorption on spawn.", 16.0f, 0.0f, 16.0f);
    public BooleanSetting eatGapple = new BooleanSetting("EatGapple", "Auto-eats enchanted golden apples when health is low.", true);
    public NumberSetting gappleHealth = new NumberSetting("GappleHealth", "Health threshold to eat a gapple.", 20.0f, 0.0f, 36.0f);

    @Getter private OtherClientPlayerEntity player = null;

    private final Timer gappleCooldown = new Timer();
    private boolean isEatingGapple = false;
    private int gappleEatingTicks = 0;
    private boolean crystalAvailable = false;

    private static final String FAKE_UUID = "5300a928-b781-440a-8581-19343b39d29d";

    @Override
    public void onEnable() {
        if (mc.player == null || mc.world == null) {
            setToggled(false);
            return;
        }

        state = State.RECORDING;
        recordedList.clear();
        recordedPositions.clear();
        isEatingGapple = false;
        gappleEatingTicks = 0;
        gappleCooldown.reset();
        TraceWare.CHAT_MANAGER.message("Recording!");
    }

    @Override
    public void onDisable() {
        state = State.IDLE;
        if (player != null) {
            mc.world.removeEntity(player.getId(), Entity.RemovalReason.DISCARDED);
            player = null;
        }
    }

    @Override
    public void setToggled(boolean toggled, boolean notify) {
        if (isPersistent()) return;
        if (toggled == isToggled()) return;

        if (!toggled && state == State.RECORDING) {
            recordedPositions.addAll(recordedList);
            state = State.PLAYING;
            spawnFakePlayer();
            TraceWare.CHAT_MANAGER.message("Playing back ur recorded movements!");
            return;
        }

        super.setToggled(toggled, notify);
    }

    private void spawnFakePlayer() {
        player = new OtherClientPlayerEntity(mc.world, new GameProfile(UUID.fromString(FAKE_UUID), name.getValue()));

        player.copyPositionAndRotation(mc.player);
        player.bodyYaw = mc.player.bodyYaw;
        player.headYaw = mc.player.headYaw;
        player.setHealth(health.getValue().floatValue());
        player.setAbsorptionAmount(absorption.getValue().floatValue());
        player.setStackInHand(Hand.MAIN_HAND, mc.player.getMainHandStack().copy());
        player.getInventory().setStack(36, mc.player.getInventory().getStack(36).copy());
        player.getInventory().setStack(37, mc.player.getInventory().getStack(37).copy());
        player.getInventory().setStack(38, mc.player.getInventory().getStack(38).copy());
        player.getInventory().setStack(39, mc.player.getInventory().getStack(39).copy());
        player.getInventory().setStack(0, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 64));

        mc.world.addEntity(player);
        player.setPose(mc.player.getPose());
        player.setSwimming(mc.player.isSwimming());
        ((EntityAccessor) player).setTouchingWater(mc.player.isTouchingWater());
        ((LivingEntityAccessor) player).setLeaningPitch(((LivingEntityAccessor) mc.player).getLeaningPitch());
        ((LivingEntityAccessor) player).setLastLeaningPitch(((LivingEntityAccessor) mc.player).getLeaningPitch());
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 9999, 2));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 9999, 4));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 9999, 1));
    }

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;

        switch (state) {
            case RECORDING -> {
                recordedList.add(new Location(mc.player));
            }
            case PLAYING -> {
                if (player == null) return;

                if (player.getOffHandStack().getItem() != Items.TOTEM_OF_UNDYING)
                    player.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));

                Location loc = recordedPositions.poll();
                if (loc != null) {
                    travel(loc);
                } else {
                    recordedPositions.addAll(recordedList);
                }

                handleGappleEating();
            }
        }
    }

    private void travel(Location loc) {
        if (mc.player.age % 2 == 0) {
            player.setYaw(loc.yaw);
            player.setPitch(loc.pitch);
            player.setHeadYaw(loc.head);
            player.updateTrackedPositionAndAngles(loc.x, loc.y, loc.z, loc.yaw, loc.pitch, 3);
            player.setVelocity(loc.velocity);
            player.setPose(loc.pose);
            player.setSwimming(loc.pose == EntityPose.SWIMMING);
            ((EntityAccessor) player).setTouchingWater(loc.touchingWater);
            ((LivingEntityAccessor) player).setLeaningPitch(loc.leaningPitch);
            ((LivingEntityAccessor) player).setLastLeaningPitch(loc.leaningPitch);
        }
    }

    private void handleGappleEating() {
        if (isEatingGapple) {
            gappleEatingTicks++;
            if (gappleEatingTicks >= 32) {
                player.clearActiveItem();
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 9999, 2));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 9999, 4));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 9999, 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 9999, 0));
                isEatingGapple = false;
                gappleCooldown.reset();
            }
            return;
        }

        if (!eatGapple.getValue()) return;
        if (!gappleCooldown.hasTimeElapsed(5000)) return;

        float effectiveHealth = player.getHealth() + player.getAbsorptionAmount();
        if (effectiveHealth < gappleHealth.getValue().floatValue()) {
            for (int i = 0; i < player.getInventory().size(); i++) {
                ItemStack stack = player.getInventory().getStack(i);
                if (stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE) {
                    player.setStackInHand(Hand.MAIN_HAND, stack.copy());
                    player.setCurrentHand(Hand.MAIN_HAND);
                    isEatingGapple = true;
                    gappleEatingTicks = 0;
                    stack.decrement(1);
                    if (stack.isEmpty()) {
                        player.getInventory().setStack(i, ItemStack.EMPTY);
                    }
                    break;
                }
            }
        }
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (player == null) return;
        if (event.getTarget() != player || player.hurtTime != 0) return;

        mc.world.playSound(mc.player, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_PLAYER_HURT, SoundCategory.PLAYERS, 1f, 1f);

        if (mc.player.fallDistance > 0)
            mc.world.playSound(mc.player, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 1f, 1f);

        player.onDamaged(mc.world.getDamageSources().generic());
        crystalAvailable = true;

        float damage = getHitDamage(mc.player.getMainHandStack(), player);
        player.setHealth(player.getHealth() + player.getAbsorptionAmount() - damage);

        if (player.isDead()) {
            if (fakeUseTotem()) {
                player.setHealth(10f);
                handleTotemPop();
            }
        }
    }

    @SubscribeEvent
    public void onPacketReceive(PacketReceiveEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (player == null) return;

        if (event.getPacket() instanceof ExplosionS2CPacket explosion) {
            onExplosion(explosion);
        }
    }

    private void onExplosion(ExplosionS2CPacket explosion) {
        if (player.hurtTime == 0 || crystalAvailable) {
            if (!crystalAvailable)
                player.onDamaged(mc.world.getDamageSources().generic());

            Vec3d center = explosion.center();
            float damage = getExplosionDamage(player, center);
            player.setHealth(player.getHealth() + player.getAbsorptionAmount() - damage);
            crystalAvailable = false;

            if (player.isDead()) {
                if (fakeUseTotem()) {
                    player.setHealth(10f);
                    handleTotemPop();
                }
            }
        }
    }

    private void handleTotemPop() {
        int pops = TraceWare.WORLD_MANAGER.getPoppedTotems().getOrDefault(player.getUuid(), 0);
        pops++;
        TraceWare.WORLD_MANAGER.getPoppedTotems().put(player.getUuid(), pops);
        TraceWare.EVENT_HANDLER.post(new PlayerPopEvent(player, pops));
    }

    private boolean fakeUseTotem() {
        if (player.getOffHandStack().getItem() != Items.TOTEM_OF_UNDYING) return false;

        player.getOffHandStack().decrement(1);
        player.clearStatusEffects();
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 900, 1));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 100, 1));
        mc.world.playSound(mc.player, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ITEM_TOTEM_USE, SoundCategory.PLAYERS, 1f, 1f);
        return true;
    }

    private float getHitDamage(ItemStack weapon, PlayerEntity target) {
        float baseDamage = 1f;

        if (weapon.getItem() instanceof net.minecraft.item.SwordItem) baseDamage = 7f;
        else if (weapon.getItem() instanceof net.minecraft.item.AxeItem) baseDamage = 9f;

        if (mc.player.fallDistance > 0) baseDamage += baseDamage / 2f;

        if (mc.player.hasStatusEffect(StatusEffects.STRENGTH)) {
            int strength = mc.player.getStatusEffect(StatusEffects.STRENGTH).getAmplifier() + 1;
            baseDamage += 3 * strength;
        }

        baseDamage = DamageUtil.getDamageLeft(target, baseDamage, mc.world.getDamageSources().generic(),
                target.getArmor(), (float) target.getAttributeInstance(EntityAttributes.ARMOR_TOUGHNESS).getValue());
        return baseDamage;
    }

    private float getExplosionDamage(PlayerEntity target, Vec3d explosionPos) {
        double distance = Math.sqrt(target.squaredDistanceTo(explosionPos));
        double w = distance / 12.0;
        if (w > 1.0) return 0.0f;

        double exposure = 1.0 - w;
        float damage = (int) ((exposure * exposure + exposure) / 2.0 * 7.0 * 12.0 + 1.0);

        damage = DamageUtil.getDamageLeft(target, damage, mc.world.getDamageSources().explosion(null),
                target.getArmor(), (float) target.getAttributeInstance(EntityAttributes.ARMOR_TOUGHNESS).getValue());
        return Math.max(damage, 0.0f);
    }

    @Getter
    private static class Location {
        private final double x;
        private final double y;
        private final double z;
        private final float yaw;
        private final float pitch;
        private final float head;
        private final Vec3d velocity;
        private final EntityPose pose;
        private final boolean touchingWater;
        private final float leaningPitch;

        public Location(PlayerEntity player) {
            this.x = player.getX();
            this.y = player.getY();
            this.z = player.getZ();
            this.yaw = player.getYaw();
            this.pitch = player.getPitch();
            this.head = player.getHeadYaw();
            this.velocity = player.getVelocity();
            this.pose = player.getPose();
            this.touchingWater = player.isTouchingWater();
            this.leaningPitch = ((LivingEntityAccessor) player).getLeaningPitch();
        }
    }
}