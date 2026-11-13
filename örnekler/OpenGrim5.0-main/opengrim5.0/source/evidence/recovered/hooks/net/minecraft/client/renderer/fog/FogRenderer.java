 
















package net.minecraft.client.renderer.fog;

import a.Dr;
import a.Ex;
import a._P;
import a.u6;
import b.b;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.List;
import net.caffeinemc.mods.sodium.client.util.FogParameters;
import net.caffeinemc.mods.sodium.client.util.FogStorage;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import net.minecraft.client.renderer.fog.environment.BlindnessFogEnvironment;
import net.minecraft.client.renderer.fog.environment.DarknessFogEnvironment;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.client.renderer.fog.environment.LavaFogEnvironment;
import net.minecraft.client.renderer.fog.environment.PowderedSnowFogEnvironment;
import net.minecraft.client.renderer.fog.environment.WaterFogEnvironment;
import net.minecraft.core.Holder;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.lwjgl.system.MemoryStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class FogRenderer
implements AutoCloseable,
FogStorage {
    public static final int FOG_UBO_SIZE = new Std140SizeCalculator().putVec4().putFloat().putFloat().putFloat().putFloat().putFloat().putFloat().get();
    private static final List<FogEnvironment> FOG_ENVIRONMENTS = Lists.newArrayList((Object[])new FogEnvironment[]{new LavaFogEnvironment(), new PowderedSnowFogEnvironment(), new BlindnessFogEnvironment(), new DarknessFogEnvironment(), new WaterFogEnvironment(), new AtmosphericFogEnvironment()});
    private static boolean fogEnabled = true;
    private final GpuBuffer emptyBuffer;
    private final MappableRingBuffer regularBuffer;
    private FogParameters parameters = FogParameters.NONE;

    public FogRenderer() {
        GpuDevice gpuDevice = RenderSystem.getDevice();
        this.regularBuffer = new MappableRingBuffer(() -> "Fog UBO", 130, FOG_UBO_SIZE);
        try (MemoryStack memoryStack = MemoryStack.stackPush();){
            ByteBuffer byteBuffer = memoryStack.malloc(FOG_UBO_SIZE);
            this.updateBuffer(byteBuffer, 0, new Vector4f(0.0f), Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE);
            this.emptyBuffer = gpuDevice.createBuffer(() -> "Empty fog", 128, byteBuffer.flip());
        }
        RenderSystem.setShaderFog((GpuBufferSlice)this.getBuffer(FogMode.NONE));
    }

    @Override
    public void close() {
        this.emptyBuffer.close();
        this.regularBuffer.close();
    }

    public GpuBufferSlice getBuffer(FogMode fogMode) {
        Ex ex;
        b b2 = new b(true);
        if (Dr.Y()) {
            ex = new Ex();
            FOG_ENVIRONMENTS.addFirst((FogEnvironment)ex);
            FOG_ENVIRONMENTS.add((FogEnvironment)ex);
        }
        if ((ex = (u6)_P.H(u6.class)) != null && ex.L() && ex.b()) {
            b2.d((Object)this.emptyBuffer.slice(0L, (long)FOG_UBO_SIZE));
        }
        if (b2.a()) {
            return (GpuBufferSlice)b2.b();
        }
        if (!fogEnabled) {
            return this.emptyBuffer.slice(0L, (long)FOG_UBO_SIZE);
        }
        return switch (fogMode.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> this.emptyBuffer.slice(0L, (long)FOG_UBO_SIZE);
            case 1 -> this.regularBuffer.currentBuffer().slice(0L, (long)FOG_UBO_SIZE);
        };
    }

    public void updateBuffer(FogData fogData) {
        try (GpuBufferSlice.MappedView mappedView = this.regularBuffer.currentBuffer().map(false, true);){
            this.updateBuffer(mappedView.data(), 0, fogData.color, fogData.environmentalStart, fogData.environmentalEnd, fogData.renderDistanceStart, fogData.renderDistanceEnd, fogData.skyEnd, fogData.cloudEnd);
        }
    }

    private void updateBuffer(ByteBuffer byteBuffer, int n, Vector4f vector4f, float f, float f2, float f3, float f4, float f5, float f6) {
        byteBuffer.position(n);
        Std140Builder.intoBuffer((ByteBuffer)byteBuffer).putVec4((Vector4fc)vector4f).putFloat(f).putFloat(f2).putFloat(f3).putFloat(f4).putFloat(f5).putFloat(f6);
    }

    public FogParameters sodium$getFogParameters() {
        return this.parameters;
    }

    public void endFrame() {
        this.regularBuffer.rotate();
    }

    
    private void handler$bfc000$sodium$storeFogParameters(Camera camera, int n, DeltaTracker deltaTracker, float f, ClientLevel clientLevel, CallbackInfoReturnable callbackInfoReturnable, FogData fogData) {
        this.parameters = new FogParameters(fogData.color.x, fogData.color.y, fogData.color.z, fogData.color.w, fogData.environmentalStart, fogData.environmentalEnd, fogData.renderDistanceStart, fogData.renderDistanceEnd);
    }

    public static boolean toggleFog() {
        fogEnabled = !fogEnabled;
        return fogEnabled;
    }

    private void computeFogColor(Camera camera, float f, ClientLevel clientLevel, int n, float f2, Vector4f vector4f) {
        float f3;
        FogType fogType = this.getFogType(camera);
        Entity entity = camera.entity();
        FogEnvironment fogEnvironment = null;
        FogEnvironment fogEnvironment2 = null;
        for (FogEnvironment fogEnvironment3 : FOG_ENVIRONMENTS) {
            if (!fogEnvironment3.isApplicable(fogType, entity)) continue;
            if (fogEnvironment == null && fogEnvironment3.providesColor()) {
                fogEnvironment = fogEnvironment3;
            }
            if (fogEnvironment2 != null || !fogEnvironment3.modifiesDarkness()) continue;
            fogEnvironment2 = fogEnvironment3;
        }
        if (fogEnvironment == null) {
            throw new IllegalStateException("No color source environment found");
        }
        int n2 = fogEnvironment.getBaseColor(clientLevel, camera, n, f);
        float f4 = clientLevel.getLevelData().voidDarknessOnsetRange();
        float f5 = Mth.clamp((float)((f4 + (float)clientLevel.getMinY() - (float)camera.position().y) / f4), (float)0.0f, (float)1.0f);
        if (fogEnvironment2 != null) {
            LivingEntity livingEntity = (LivingEntity)entity;
            f5 = fogEnvironment2.getModifiedDarkness(livingEntity, f5, f);
        }
        float f6 = ARGB.redFloat((int)n2);
        float f7 = ARGB.greenFloat((int)n2);
        float f8 = ARGB.blueFloat((int)n2);
        if (f5 > 0.0f && fogType != FogType.LAVA && fogType != FogType.POWDER_SNOW) {
            f3 = Mth.square((float)(1.0f - f5));
            f6 *= f3;
            f7 *= f3;
            f8 *= f3;
        }
        if (f2 > 0.0f) {
            f6 = Mth.lerp((float)f2, (float)f6, (float)(f6 * 0.7f));
            f7 = Mth.lerp((float)f2, (float)f7, (float)(f7 * 0.6f));
            f8 = Mth.lerp((float)f2, (float)f8, (float)(f8 * 0.6f));
        }
        if (fogType == FogType.WATER) {
            if (entity instanceof LocalPlayer) {
                LocalPlayer localPlayer = (LocalPlayer)((Object)entity);
                f3 = localPlayer.getWaterVision();
            } else {
                f3 = 1.0f;
            }
        } else {
            LivingEntity livingEntity;
            f3 = entity instanceof LivingEntity && (livingEntity = (LivingEntity)entity).hasEffect((Holder<MobEffect>)MobEffects.NIGHT_VISION) && !livingEntity.hasEffect((Holder<MobEffect>)MobEffects.DARKNESS) ? GameRenderer.nightVisionScale(livingEntity, f) : 0.0f;
        }
        if (f6 != 0.0f && f7 != 0.0f && f8 != 0.0f) {
            float f9 = Math.max(f6, Math.max(f7, f8));
            float f10 = 1.0f / Math.clamp(f9, 0.07f, 1.0f);
            float f11 = 1.0f / f9;
            float f12 = f9 != f6 ? f10 : f11;
            f6 = Mth.lerp((float)f3, (float)f6, (float)(f6 * f12));
            f12 = f9 != f7 ? f10 : f11;
            f7 = Mth.lerp((float)f3, (float)f7, (float)(f7 * f12));
            f12 = f9 != f8 ? f10 : f11;
            f8 = Mth.lerp((float)f3, (float)f8, (float)(f8 * f12));
        }
        vector4f.set(f6, f7, f8, 1.0f);
    }

    public FogData setupFog(Camera camera, int n, DeltaTracker deltaTracker, float f, ClientLevel clientLevel) {
        float f2 = deltaTracker.getGameTimeDeltaPartialTick(false);
        float f3 = n * 16;
        FogType fogType = this.getFogType(camera);
        Entity entity = camera.entity();
        FogData fogData = new FogData();
        this.computeFogColor(camera, f2, clientLevel, n, f, fogData.color);
        for (FogEnvironment fogEnvironment : FOG_ENVIRONMENTS) {
            if (!fogEnvironment.isApplicable(fogType, entity)) continue;
            fogEnvironment.setupFog(fogData, camera, clientLevel, f3, deltaTracker);
            break;
        }
        float f4 = Mth.clamp((float)(f3 / 10.0f), (float)4.0f, (float)64.0f);
        fogData.renderDistanceStart = f3 - f4;
        fogData.renderDistanceEnd = f3;
        this.handler$bfc000$sodium$storeFogParameters(camera, n, deltaTracker, f, clientLevel, null, fogData);
        return fogData;
    }

    private FogType getFogType(Camera camera) {
        FogType fogType = camera.getFluidInCamera();
        if (fogType == FogType.NONE) {
            return FogType.ATMOSPHERIC;
        }
        return fogType;
    }
}
