package me.itsmahir.traceware.api.utils.minecraft;

import com.mojang.authlib.GameProfile;
import me.itsmahir.traceware.api.events.impl.render.RenderWorldEvent;
import me.itsmahir.traceware.api.mixins.accessors.entity.EntityAccessor;
import me.itsmahir.traceware.api.mixins.accessors.entity.LimbAnimatorAccessor;
import me.itsmahir.traceware.api.mixins.accessors.entity.LivingEntityAccessor;
import me.itsmahir.traceware.api.utils.IMinecraft;
import me.itsmahir.traceware.api.utils.graphics.ModelRenderer;
import me.itsmahir.traceware.api.utils.mixins.ILivingEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.awt.*;
import java.util.UUID;

public class StaticPlayerEntity extends OtherClientPlayerEntity implements IMinecraft {

    public StaticPlayerEntity(PlayerEntity player) {
        super(mc.world, new GameProfile(UUID.randomUUID(), player.getName().getString()));

        ((ILivingEntity) this).zen$setStaticPlayerEntity(true);

        copyPositionAndRotation(player);
        prevYaw = getYaw();
        prevPitch = getPitch();
        headYaw = player.headYaw;
        prevHeadYaw = headYaw;
        bodyYaw = player.bodyYaw;
        prevBodyYaw = bodyYaw;

        setPose(player.getPose());
        setSneaking(player.isSneaking());
        setSwimming(player.isSwimming());
        setInvisible(player.isInvisible());
        setGlowing(player.isGlowing());

        limbAnimator.setSpeed(player.limbAnimator.getSpeed());
        ((LimbAnimatorAccessor) limbAnimator).setPos(player.limbAnimator.getPos());

        this.setVelocity(player.getVelocity());
        this.setOnGround(player.isOnGround());
        this.fallDistance = player.fallDistance;
        ((EntityAccessor) this).setTouchingWater(player.isTouchingWater());
        ((LivingEntityAccessor) this).setLeaningPitch(((LivingEntityAccessor) player).getLeaningPitch());
        ((LivingEntityAccessor) this).setLastLeaningPitch(((LivingEntityAccessor) player).getLastLeaningPitch());
    }

    public void render(RenderWorldEvent event, float scale, boolean fill, Color fillColor, boolean outline, Color outlineColor) {
        ModelRenderer.renderModel(this, true, scale, event.getTickDelta(), new ModelRenderer.Render(fill, fillColor, outline, outlineColor, false, false, null));
    }
}