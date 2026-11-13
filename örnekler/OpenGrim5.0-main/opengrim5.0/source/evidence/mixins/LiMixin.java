 
















package grim.mixins;

import a.BJ;
import a.C02;
import a.C0B;
import a.C0l;
import a.CF;
import a.CI;
import a.CJB;
import a.CJo;
import a.Cq;
import a.Dr;
import a.Ev;
import a.FJ;
import a.G6;
import a.GE;
import a.H9;
import a.J0;
import a.Jn;
import a.K1;
import a.Kh;
import a.M7;
import a.MO;
import a.Ng;
import a.Pg;
import a.Pl;
import a.Q8;
import a.QG;
import a.Qo;
import a.Ri;
import a.SI;
import a.Si;
import a.Te;
import a.UR;
import a.Vk;
import a.W5;
import a.Y8;
import a.YN;
import a.YQ;
import a.Yj;
import a.Yl;
import a.Yq;
import a.Ys;
import a.ZN;
import a._F;
import a._M;
import a.bH;
import a.bl;
import a.dc;
import a.g2;
import a.i9;
import a.ia;
import a.iq;
import a.jE;
import a.jJ;
import a.jX;
import a.k3;
import a.kh;
import a.l6;
import a.m7;
import a.mO;
import a.mz;
import a.oR;
import a.pi;
import a.ri;
import a.rq;
import a.su;
import a.tj;
import a.v0;
import a.v4;
import a.vv;
import a.yN;
import a.yQ;
import a.yj;
import a.yl;
import a.yq;
import a.zd;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.systems.GpuBackend;
import com.mojang.blaze3d.systems.GpuSurface;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.math.Axis;
import grim.modules.client.Protect;
import grim.modules.combat.AutoCrystal;
import grim.modules.combat.Hitbox;
import grim.modules.movement.AntiWeb;
import grim.modules.movement.NoSlow;
import grim.modules.movement.NullMovement;
import grim.modules.movement.Sprint;
import grim.modules.player.AntiInvisible;
import grim.modules.player.FullBright;
import grim.modules.visuals.Ambience;
import grim.modules.visuals.SwingAnimations;
import grim.modules.visuals.XRay;
import java.lang.invoke.CallSite;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.PreferredGraphicsApi;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.timeline.Timeline;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class LiMixin {
    
    private static final AtomicBoolean n;
    private static final CI k;

    
    
    public static FormattedText a(FormattedText var0) {
        block25: {
            block23: {
                block24: {
                    block22: {
                        block21: {
                            block20: {
                                block19: {
                                    local1_1 = 0L;
                                    local4_2 = (Protect)GrimBridge.H(Protect.class);
                                    local3_3 = HookBridge.c("Z", (long)9002526050032099997L, (long)local1_1);
                                    try {
                                        v0 = local4_2;
                                        if (local3_3 == null) break block19;
                                        if (v0 != null) {
                                            return var0;
                                        }
                                    }
                                    catch (Pl v1) {
                                        throw HookBridge.c("Z", (Object)v1, (long)9002364879981545211L, (long)local1_1);
                                    }
                                    v0 = local4_2;
                                }
                                try {
                                    try {
                                        try {
                                            v2 = v0.L();
                                            if (local3_3 == null) break block20;
                                            if (v2) {
                                                return var0;
                                            }
                                        }
                                        catch (Pl v3) {
                                            throw HookBridge.c("Z", (Object)v3, (long)9002364879981545211L, (long)local1_1);
                                        }
                                        v4 = var0;
                                        if (local3_3 == null) break block21;
                                    }
                                    catch (Pl v5) {
                                        throw HookBridge.c("Z", (Object)v5, (long)9002364879981545211L, (long)local1_1);
                                    }
                                    v2 = v4 instanceof Component;
                                }
                                catch (Pl v6) {
                                    throw HookBridge.c("Z", (Object)v6, (long)9002364879981545211L, (long)local1_1);
                                }
                            }
                            try {
                                if (v2) {
                                    v4 = var0;
                                    if (local3_3 == null) break block21;
                                }
                                return var0;
                            }
                            catch (Pl v7) {
                                throw HookBridge.c("Z", (Object)v7, (long)9002364879981545211L, (long)local1_1);
                            }
                            local5_4 = (Component)v4;
                            try {
                                if (local4_2.P(local5_4.getString())) break block22;
                                v4 = var0;
                            }
                            catch (Pl v8) {
                                throw HookBridge.c("Z", (Object)v8, (long)9002364879981545211L, (long)local1_1);
                            }
                        }
                        return v4;
                    }
                    local6_5 = l6.Z((FormattedText)local5_4);
                    local7_6 = local4_2.s(local6_5);
                    try {
                        try {
                            v9 = local7_6;
                            if (local3_3 == null) break block23;
                            if (v9 != local6_5) break block24;
                        }
                        catch (Pl v10) {
                            throw HookBridge.c("Z", (Object)v10, (long)9002364879981545211L, (long)local1_1);
                        }
                        v11 = var0;
                        break block25;
                    }
                    catch (Pl v12) {
                        throw HookBridge.c("Z", (Object)v12, (long)9002364879981545211L, (long)local1_1);
                    }
                }
                v9 = local7_6;
            }
            v11 = l6.X((List)v9);
        }
        return v11;
    }

    
    public static @Nullable SubmitNodeCollector z(EntityRenderState entityRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        SubmitNodeCollector submitNodeCollector2;
        boolean bl;
        long l;
        block21: {
            boolean bl2;
            block22: {
                YQ yQ;
                CallSite callSite;
                block19: {
                    YQ yQ2;
                    block20: {
                        boolean bl3;
                        long l2;
                        block18: {
                            block17: {
                                l = 0L;
                                l2 = 0L;
                                SI sI = su.f((Entity)Dr.H((Object)entityRenderState));
                                callSite = HookBridge.c("Z", (long)-4674138369262100144L, (long)l);
                                try {
                                    if (sI == null) {
                                        return submitNodeCollector;
                                    }
                                }
                                catch (Pl pl) {
                                    throw HookBridge.c("Z", (Object)((Object)pl), (long)-4673705633381989066L, (long)l);
                                }
                                yQ2 = new YQ(sI);
                                try {
                                    try {
                                        yQ2.R();
                                        if (!C0l.X() || submitNodeCollector != Minecraft.getInstance().levelRenderer.submitNodeStorage) break block17;
                                    }
                                    catch (Pl pl) {
                                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-4673705633381989066L, (long)l);
                                    }
                                    bl3 = true;
                                    break block18;
                                }
                                catch (Pl pl) {
                                    throw HookBridge.c("Z", (Object)((Object)pl), (long)-4673705633381989066L, (long)l);
                                }
                            }
                            bl3 = false;
                        }
                        bl2 = bl3;
                        try {
                            try {
                                Object[] objectArray = new Object[5];
                                objectArray[4] = bl2;
                                objectArray[3] = submitNodeCollector;
                                objectArray[2] = l2;
                                objectArray[1] = poseStack;
                                objectArray[0] = yQ2;
                                HookBridge.SAvatar(objectArray);
                                yQ = yQ2;
                                if (callSite == null) break block19;
                                if (!yQ.w()) break block20;
                            }
                            catch (Pl pl) {
                                throw HookBridge.c("Z", (Object)((Object)pl), (long)-4673705633381989066L, (long)l);
                            }
                            return null;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)-4673705633381989066L, (long)l);
                        }
                    }
                    yQ = yQ2;
                }
                try {
                    try {
                        bl = yQ.B();
                        if (callSite == null) break block21;
                        if (bl) break block22;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-4673705633381989066L, (long)l);
                    }
                    return submitNodeCollector;
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)-4673705633381989066L, (long)l);
                }
            }
            bl = bl2;
        }
        try {
            submitNodeCollector2 = bl ? k3.M.q() : null;
        }
        catch (Pl pl) {
            throw HookBridge.c("Z", (Object)((Object)pl), (long)-4673705633381989066L, (long)l);
        }
        return submitNodeCollector2;
    }

    
    private static void SAvatar(Object[] objectArray) {
        block11: {
            SubmitNodeCollector submitNodeCollector;
            EntityRenderDispatcher entityRenderDispatcher;
            Avatar avatar;
            PoseStack poseStack;
            Entity entity;
            SubmitNodeCollector submitNodeCollector2;
            YQ yQ;
            boolean bl;
            PoseStack poseStack2;
            long l;
            block12: {
                YQ yQ2;
                CallSite callSite;
                block10: {
                    l = (Long)objectArray[2];
                    poseStack2 = (PoseStack)objectArray[1];
                    bl = (Boolean)objectArray[4];
                    yQ = (YQ)objectArray[0];
                    submitNodeCollector2 = (SubmitNodeCollector)objectArray[3];
                    l = 0L;
                    callSite = HookBridge.c("Z", (long)1538101383469550378L, (long)l);
                    try {
                        try {
                            yQ2 = yQ;
                            if (callSite == null) break block10;
                            if (yQ2.I() <= 0) break block11;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)1538499997981536076L, (long)l);
                        }
                        yQ2 = yQ;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)1538499997981536076L, (long)l);
                    }
                }
                Entity entity2 = su.b((SI)yQ2.A());
                try {
                    try {
                        entity = entity2;
                        if (callSite == null) break block12;
                        if (!(entity instanceof Avatar)) break block11;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)1538499997981536076L, (long)l);
                    }
                    entity = entity2;
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)1538499997981536076L, (long)l);
                }
            }
            Avatar avatar2 = (Avatar)entity;
            try {
                poseStack = poseStack2;
                avatar = avatar2;
                entityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
                submitNodeCollector = bl ? k3.s.q() : submitNodeCollector2;
            }
            catch (Pl pl) {
                throw HookBridge.c("Z", (Object)((Object)pl), (long)1538499997981536076L, (long)l);
            }
            Si.p((PoseStack)poseStack, (Avatar)avatar, (EntityRenderDispatcher)entityRenderDispatcher, (SubmitNodeCollector)submitNodeCollector, (int)yQ.I(), (boolean)yQ.c());
        }
    }

    
    public static void X(Jn jn) {
        long l = 0L;
        oR.s((String)((Object)HookBridge.a("i", (int)19615, 0L)), () -> C0l.n((Runnable)HookBridge.S(new Object[]{jn})));
    }

    
    public static boolean r(float f, Matrix4fc matrix4fc) {
        Yj yj = new Yj(f, ZN.D((Matrix4fc)matrix4fc));
        yj.R();
        return yj.w();
    }

    
    private static Runnable S(Object[] objectArray) {
        Jn jn = (Jn)objectArray[0];
        return () -> {
            new bH(jn).run();
            K1.v().H();
        };
    }

    
    public static void v(Minecraft minecraft, DeltaTracker deltaTracker) {
        long l = 0L;
        long l2 = 0L;
        CallSite callSite = HookBridge.c("Z", (long)-5108076238036474002L, (long)l);
        try {
            Q8 q8;
            block15: {
                block12: {
                    Screen screen;
                    block11: {
                        Screen screen2 = minecraft.gui.screen();
                        screen = screen2;
                        if (callSite == null) break block11;
                        try {
                            block14: {
                                if (!(screen instanceof Q8)) break block12;
                                break block14;
                                catch (Throwable throwable) {
                                    throw HookBridge.c("Z", (Object)throwable, (long)-5107713996930858232L, (long)l);
                                }
                            }
                            screen = screen2;
                        }
                        catch (Throwable throwable) {
                            throw HookBridge.c("Z", (Object)throwable, (long)-5107713996930858232L, (long)l);
                        }
                    }
                    q8 = (Q8)screen;
                    if (callSite != null) break block15;
                }
                return;
            }
            int n = (int)MouseHandler.getScaledXPos(minecraft.getWindow(), minecraft.mouseHandler.xpos());
            int n2 = (int)MouseHandler.getScaledYPos(minecraft.getWindow(), minecraft.mouseHandler.ypos());
            GuiRenderState guiRenderState = new GuiRenderState();
            GuiGraphicsExtractor guiGraphicsExtractor = new GuiGraphicsExtractor(minecraft, guiRenderState, n, n2);
            RenderSystem.backupProjectionMatrix();
            try {
                oR.s((String)((Object)HookBridge.a("i", (int)22830, 0L)), () -> C0l.A((Runnable)new J0(q8, guiGraphicsExtractor, n, n2, deltaTracker)));
            }
            finally {
                RenderSystem.restoreProjectionMatrix();
            }
        }
        catch (Throwable throwable) {
            Object[] objectArray = new Object[2];
            objectArray[1] = l2;
            objectArray[0] = throwable;
            HookBridge.V(objectArray);
        }
    }

    
    public static void Z(Minecraft var0, DeltaTracker local1_1) {
        if (!Cq.N() || GrimBridge.x() == null) {
            return;
        }
        if (ia.N().D().H() == 0) {
            return;
        }
        int local9_6 = (int)MouseHandler.getScaledXPos(var0.getWindow(), var0.mouseHandler.xpos());
        int local10_8 = (int)MouseHandler.getScaledYPos(var0.getWindow(), var0.mouseHandler.ypos());
        GuiRenderState local11_9 = new GuiRenderState();
        GuiGraphicsExtractor local12_10 = new GuiGraphicsExtractor(var0, local11_9, local9_6, local10_8);
        try {
            CF.P((Runnable)() -> HookBridge.lambda$renderLoadingOverlay$0((GuiGraphicsExtractor)local12_10, (DeltaTracker)local1_1, 0L));
        }
        finally {
            CJB.O();
        }
    }

    
    public static void e(Minecraft var0) {
        if (var0.level == null || GrimBridge.x() == null) {
            return;
        }
        if (ia.N().D().H() == 0) {
            return;
        }
        int local8_5 = (int)MouseHandler.getScaledXPos(var0.getWindow(), var0.mouseHandler.xpos());
        int local9_7 = (int)MouseHandler.getScaledYPos(var0.getWindow(), var0.mouseHandler.ypos());
        GuiRenderer local10_8 = var0.gameRenderer.guiRenderer;
        GuiGraphicsExtractor local12_10 = new GuiGraphicsExtractor(var0, local10_8.renderState, local8_5, local9_7);
        try {
            CF.P((Runnable)() -> HookBridge.lambda$renderHud$0((GuiGraphicsExtractor)local12_10, 0L, (Minecraft)var0));
        }
        finally {
            CJB.O();
        }
    }

    
    private static void V(Object[] objectArray) {
        long l = (Long)objectArray[1];
        l = 0L;
        try {
            if (n.compareAndSet(false, true)) {
                H9.y((Throwable)((Throwable)objectArray[0]));
            }
        }
        catch (Pl pl) {
            throw HookBridge.c("Z", (Object)((Object)pl), (long)-4203946564609032259L, (long)l);
        }
    }

    
    public static AABB h(Entity entity, Entity entity2) {
        long l = 0L;
        AABB aABB = entity2.getBoundingBox();
        CallSite callSite = HookBridge.c("Z", (long)-8071832934181449335L, (long)l);
        try {
            Hitbox hP2;
            block24: {
                Hitbox hP3;
                block25: {
                    block21: {
                        block23: {
                            block22: {
                                block20: {
                                    block26: {
                                        block19: {
                                            Object object;
                                            block18: {
                                                try {
                                                    object = Minecraft.getInstance().player;
                                                    if (callSite == null) break block18;
                                                    if (object == null) break block19;
                                                }
                                                catch (Throwable throwable) {
                                                    throw HookBridge.c("Z", (Object)throwable, (long)-8071963315774065169L, (long)l);
                                                }
                                                object = entity;
                                            }
                                            if (object == Minecraft.getInstance().player) break block26;
                                        }
                                        return aABB;
                                    }
                                    hP3 = (Hitbox)GrimBridge.H(Hitbox.class);
                                    try {
                                        hP2 = hP3;
                                        if (callSite == null) break block20;
                                        if (hP2 == null) break block21;
                                    }
                                    catch (Throwable throwable) {
                                        throw HookBridge.c("Z", (Object)throwable, (long)-8071963315774065169L, (long)l);
                                    }
                                    hP2 = hP3;
                                }
                                if (callSite == null) break block22;
                                try {
                                    block27: {
                                        if (!hP2.L()) break block21;
                                        break block27;
                                        catch (Throwable throwable) {
                                            throw HookBridge.c("Z", (Object)throwable, (long)-8071963315774065169L, (long)l);
                                        }
                                    }
                                    hP2 = hP3;
                                }
                                catch (Throwable throwable) {
                                    throw HookBridge.c("Z", (Object)throwable, (long)-8071963315774065169L, (long)l);
                                }
                            }
                            if (callSite == null) break block23;
                            try {
                                block28: {
                                    if (!hP2.S().P()) break block21;
                                    break block28;
                                    catch (Throwable throwable) {
                                        throw HookBridge.c("Z", (Object)throwable, (long)-8071963315774065169L, (long)l);
                                    }
                                }
                                hP2 = hP3;
                            }
                            catch (Throwable throwable) {
                                throw HookBridge.c("Z", (Object)throwable, (long)-8071963315774065169L, (long)l);
                            }
                        }
                        try {
                            if (callSite == null) break block24;
                            if (hP2.F(su.f((Entity)entity2))) break block25;
                        }
                        catch (Throwable throwable) {
                            throw HookBridge.c("Z", (Object)throwable, (long)-8071963315774065169L, (long)l);
                        }
                    }
                    return aABB;
                }
                hP2 = hP3;
            }
            return pi.n((W5)hP2.r(su.f((Entity)entity2), pi.F((AABB)aABB)));
        }
        catch (Throwable throwable) {
            return aABB;
        }
    }

    
    public static AABB E(Entity entity, Entity entity2) {
        AABB aABB;
        block26: {
            long l = 0L;
            aABB = entity.getBoundingBox();
            CallSite callSite = HookBridge.c("Z", (long)-5638413625344921678L, (long)l);
            try {
                Hitbox hP2;
                block27: {
                    Object object;
                    Hitbox hP3;
                    block25: {
                        ri ri2;
                        block23: {
                            block24: {
                                Hitbox hP4;
                                block21: {
                                    block22: {
                                        block20: {
                                            block19: {
                                                Hitbox hP5;
                                                block18: {
                                                    hP3 = (Hitbox)GrimBridge.H(Hitbox.class);
                                                    try {
                                                        hP5 = hP3;
                                                        if (callSite == null) break block18;
                                                        if (hP5 == null) break block19;
                                                    }
                                                    catch (Throwable throwable) {
                                                        throw HookBridge.c("Z", (Object)throwable, (long)-5637976520962454572L, (long)l);
                                                    }
                                                    hP5 = hP3;
                                                }
                                                try {
                                                    if (hP5.L() && entity == entity2) break block20;
                                                }
                                                catch (Throwable throwable) {
                                                    throw HookBridge.c("Z", (Object)throwable, (long)-5637976520962454572L, (long)l);
                                                }
                                            }
                                            return aABB;
                                        }
                                        try {
                                            hP4 = hP3;
                                            if (callSite == null) break block21;
                                            if (hP4.F(su.f((Entity)entity))) break block22;
                                        }
                                        catch (Throwable throwable) {
                                            throw HookBridge.c("Z", (Object)throwable, (long)-5637976520962454572L, (long)l);
                                        }
                                        return aABB;
                                    }
                                    hP4 = hP3;
                                }
                                try {
                                    ri2 = hP4.S();
                                    if (callSite == null) break block23;
                                    if (!ri2.P()) break block24;
                                }
                                catch (Throwable throwable) {
                                    throw HookBridge.c("Z", (Object)throwable, (long)-5637976520962454572L, (long)l);
                                }
                                return pi.n((W5)hP3.r(su.f((Entity)entity), pi.F((AABB)aABB)));
                            }
                            try {
                                object = hP3;
                                if (callSite == null) break block25;
                                ri2 = object.V();
                            }
                            catch (Throwable throwable) {
                                throw HookBridge.c("Z", (Object)throwable, (long)-5637976520962454572L, (long)l);
                            }
                        }
                        if (!ri2.P()) break block26;
                        try {
                            block28: {
                                hP2 = hP3;
                                if (callSite == null) break block27;
                                break block28;
                                catch (Throwable throwable) {
                                    throw HookBridge.c("Z", (Object)throwable, (long)-5637976520962454572L, (long)l);
                                }
                            }
                            object = hP2.v().f();
                        }
                        catch (Throwable throwable) {
                            throw HookBridge.c("Z", (Object)throwable, (long)-5637976520962454572L, (long)l);
                        }
                    }
                    try {
                        if (!((Boolean)object).booleanValue()) break block26;
                        hP2 = hP3;
                    }
                    catch (Throwable throwable) {
                        throw HookBridge.c("Z", (Object)throwable, (long)-5637976520962454572L, (long)l);
                    }
                }
                return pi.n((W5)hP2.r(su.f((Entity)entity), pi.F((AABB)aABB)));
            }

        }
        return aABB;
    }

    
    public static void Q(Object object, EditBox editBox) {
        CommandSuggestions commandSuggestions;
        block21: {
            Object object2;
            Kh kh;
            CallSite callSite;
            long l;
            long l2;
            block19: {
                block20: {
                    MO mO;
                    dc dc2;
                    block18: {
                        l2 = 0L;
                        l = 0L;
                        dc2 = GrimBridge.a();
                        callSite = HookBridge.c("Z", (long)-2669762870790355839L, (long)l2);
                        try {
                            try {
                                if (dc2 == null) return;
                                mO = GrimBridge.L();
                                if (callSite == null) break block18;
                            }
                            catch (Pl pl) {
                                throw HookBridge.c("Z", (Object)((Object)pl), (long)-2669880006148218649L, (long)l2);
                            }
                            if (mO == null) return;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)-2669880006148218649L, (long)l2);
                        }
                        mO = GrimBridge.L();
                    }
                    try {
                        if (!mO.j()) {
                            return;
                        }
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-2669880006148218649L, (long)l2);
                    }
                    String string = dc2.I();
                    String string2 = editBox.getValue();
                    try {
                        if (!string2.startsWith(string)) {
                            return;
                        }
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-2669880006148218649L, (long)l2);
                    }
                    kh = dc2.y(string2, editBox.getCursorPosition());
                    try {
                        try {
                            object2 = kh;
                            if (callSite == null) break block19;
                            if (!object2.Yp().isEmpty()) break block20;
                            return;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)-2669880006148218649L, (long)l2);
                        }
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-2669880006148218649L, (long)l2);
                    }
                }
                object2 = object;
            }
            CommandSuggestions commandSuggestions2 = (CommandSuggestions)object2;
            try {
                try {
                    commandSuggestions = commandSuggestions2;
                    if (callSite == null) break block21;
                    Object[] objectArray = new Object[2];
                    objectArray[1] = l;
                    objectArray[0] = kh;
                    commandSuggestions.pendingSuggestions = HookBridge.F(objectArray);
                    if (commandSuggestions2.suggestions != null) return;
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)-2669880006148218649L, (long)l2);
                }
                commandSuggestions = commandSuggestions2;
            }
            catch (Pl pl) {
                throw HookBridge.c("Z", (Object)((Object)pl), (long)-2669880006148218649L, (long)l2);
            }
        }
        commandSuggestions.showSuggestions(false);
    }

    
    private static CompletableFuture F(Object[] objectArray) {
        Object object;
        long l = (Long)objectArray[1];
        Kh kh = (Kh)objectArray[0];
        l = 0L;
        StringRange stringRange = StringRange.between((int)kh.xy(), (int)kh.xW());
        ArrayList<Suggestion> arrayList = new ArrayList<Suggestion>(kh.Yp().size());
        Iterator iterator = kh.Yp().iterator();
        CallSite callSite = HookBridge.c("Z", (long)6363969804185503267L, (long)l);
        block0: while (iterator.hasNext()) {
            object = iterator.next();
            do {
                String string = (String)object;
                arrayList.add(new Suggestion(stringRange, string));
                if (callSite != null) continue block0;
                object = new Suggestions(stringRange, arrayList);
            } while (l < -1142722863842726826L);
        }
        return CompletableFuture.completedFuture(object);
    }

    
    public static CompletableFuture<Suggestions> v(CompletableFuture<Suggestions> completableFuture) {
        long l = 0L;
        long l2 = 0L;
        CompletableFuture<Suggestions> completableFuture2 = new CompletableFuture<Suggestions>();
        completableFuture.whenComplete((suggestions, throwable) -> {
            block8: {
                Minecraft minecraft;
                int n;
                long l2;
                block6: {
                    long l3 = 0L;
                    long l4 = 0L;
                    l2 = l4 >>> 32;
                    n = (int)(l4 << 32 >>> 32);
                    long l5 = 0L;
                    CallSite callSite = HookBridge.c("Z", (long)-6964528268466536149L, (long)l2);
                    try {
                        block7: {
                            try {
                                try {
                                    minecraft = Minecraft.getInstance();
                                    if (callSite == null) break block6;
                                    if (!minecraft.isSameThread()) break block7;
                                }
                                catch (Pl pl) {
                                    throw HookBridge.c("Z", (Object)((Object)pl), (long)-6964622316110125747L, (long)l2);
                                }
                                Object[] objectArray = new Object[4];
                                objectArray[3] = throwable;
                                objectArray[2] = l5;
                                objectArray[1] = suggestions;
                                objectArray[0] = completableFuture2;
                                HookBridge.k(objectArray);
                                if (callSite != null) break block8;
                            }
                            catch (Pl pl) {
                                throw HookBridge.c("Z", (Object)((Object)pl), (long)-6964622316110125747L, (long)l2);
                            }
                        }
                        minecraft = Minecraft.getInstance();
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-6964622316110125747L, (long)l2);
                    }
                }
                minecraft.execute(() -> {
                    long l2 = 0L;
                    long l3 = 0L;
                    Object[] objectArray = new Object[4];
                    objectArray[3] = throwable;
                    objectArray[2] = l3;
                    objectArray[1] = suggestions;
                    objectArray[0] = completableFuture2;
                    HookBridge.k(objectArray);
                });
            }
        });
        return completableFuture2;
    }

    
    private static void k(Object[] objectArray) {
        block5: {
            CompletableFuture completableFuture = (CompletableFuture)objectArray[0];
            Throwable throwable = (Throwable)objectArray[3];
            long l = (Long)objectArray[2];
            l = 0L;
            CallSite callSite = HookBridge.c("Z", (long)434606605016717434L, (long)l);
            try {
                block4: {
                    try {
                        if (throwable != null) break block4;
                        completableFuture.complete(objectArray[1]);
                        if (callSite != null) break block5;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)435088778119543836L, (long)l);
                    }
                }
                completableFuture.completeExceptionally(throwable);
            }
            catch (Pl pl) {
                throw HookBridge.c("Z", (Object)((Object)pl), (long)435088778119543836L, (long)l);
            }
        }
    }

    
    public static long q(Holder<WorldClock> holder, long l) {
        Minecraft minecraft;
        Ambience u62;
        long l2;
        block12: {
            block13: {
                Ambience u63;
                CallSite callSite;
                block11: {
                    l2 = 0L;
                    u62 = (Ambience)GrimBridge.H(Ambience.class);
                    callSite = HookBridge.c("Z", (long)-252430010680172019L, (long)l2);
                    try {
                        u63 = u62;
                        if (callSite == null) break block11;
                        if (u63 == null) return l;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-252616464545151381L, (long)l2);
                    }
                    u63 = u62;
                }
                try {
                    try {
                        try {
                            if (!u63.E()) return l;
                            minecraft = Minecraft.getInstance();
                            if (callSite == null) break block12;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)-252616464545151381L, (long)l2);
                        }
                        if (minecraft.level != null) break block13;
                        return l;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-252616464545151381L, (long)l2);
                    }
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)-252616464545151381L, (long)l2);
                }
            }
            minecraft = Minecraft.getInstance();
        }
        HolderSet holderSet = minecraft.level.dimensionType().timelines();
        for (int i = 0; i < holderSet.size(); ++i) {
            try {
                if (!((Timeline)holderSet.get(i).value()).clock().equals(holder)) continue;
                return u62.A();
            }
            catch (Pl pl) {
                throw HookBridge.c("Z", (Object)((Object)pl), (long)-252616464545151381L, (long)l2);
            }
        }
        return l;
    }

    
    public static boolean k(FrameGraphBuilder frameGraphBuilder, LevelTargetBundle levelTargetBundle, GpuBufferSlice gpuBufferSlice) {
        Ambience u62;
        long l;
        block15: {
            boolean bl;
            block14: {
                block13: {
                    Ambience u63;
                    CallSite callSite;
                    block12: {
                        l = 0L;
                        u62 = (Ambience)GrimBridge.H(Ambience.class);
                        callSite = HookBridge.c("Z", (long)4372831997763216093L, (long)l);
                        try {
                            u63 = u62;
                            if (callSite == null) break block12;
                            if (u63 == null) break block13;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)4372675415412491963L, (long)l);
                        }
                        u63 = u62;
                    }
                    try {
                        try {
                            try {
                                try {
                                    try {
                                        bl = u63.L();
                                        if (callSite == null) break block14;
                                        if (!bl) break block13;
                                    }
                                    catch (Pl pl) {
                                        throw HookBridge.c("Z", (Object)((Object)pl), (long)4372675415412491963L, (long)l);
                                    }
                                    bl = (Boolean)u62.i().f();
                                    if (callSite == null) break block14;
                                }
                                catch (Pl pl) {
                                    throw HookBridge.c("Z", (Object)((Object)pl), (long)4372675415412491963L, (long)l);
                                }
                                if (!bl) break block13;
                            }
                            catch (Pl pl) {
                                throw HookBridge.c("Z", (Object)((Object)pl), (long)4372675415412491963L, (long)l);
                            }
                            bl = u62.f();
                            if (callSite == null) break block14;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)4372675415412491963L, (long)l);
                        }
                        if (bl) break block15;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)4372675415412491963L, (long)l);
                    }
                }
                bl = false;
            }
            return bl;
        }
        FramePass framePass = frameGraphBuilder.addPass((String)((Object)HookBridge.a("i", (int)18560, 0L)));
        levelTargetBundle.main = framePass.readsAndWrites(levelTargetBundle.main);
        framePass.executes((Runnable)new Ri(u62, gpuBufferSlice));
        return true;
    }

    
    public static void W(Matrix4fc matrix4fc, CameraRenderState cameraRenderState, DeltaTracker deltaTracker) {
        block8: {
            boolean bl;
            long l;
            block10: {
                block9: {
                    l = 0L;
                    CallSite callSite = HookBridge.c("Z", (long)-7675753379202872568L, (long)l);
                    k3.M.h(matrix4fc);
                    CallSite callSite2 = callSite;
                    HookBridge.G(cameraRenderState);
                    PoseStack poseStack = new PoseStack();
                    try {
                        Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
                        RenderSystem.getModelViewStack().pushMatrix().mul((Matrix4fc)poseStack.last().pose());
                        poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(camera.xRot()));
                        poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(camera.yRot() + 180.0f));
                        Matrix4f matrix4f = new Matrix4f((Matrix4fc)cameraRenderState.projectionMatrix);
                        C02.b((Matrix4f)RenderSystem.getModelViewMatrixCopy(), (Matrix4f)matrix4f, (PoseStack)poseStack);
                        Runnable runnable = HookBridge.S(new Object[]{new Ys(deltaTracker.getGameTimeDeltaPartialTick(true))});
                        oR.s((String)((Object)HookBridge.a("i", (int)19615, 0L)), () -> C0l.n(() -> {
                            k3.s.h(matrix4fc);
                            runnable.run();
                        }));
                    }
                    finally {
                        RenderSystem.getModelViewStack().popMatrix();
                    }
                    try {
                        try {
                            if (callSite2 != null) break block8;
                            if (HookBridge.c("Z", (long)-7675733379121628953L, (long)l) == false) break block9;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)-7675391125749338258L, (long)l);
                        }
                        bl = false;
                        break block10;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-7675391125749338258L, (long)l);
                    }
                }
                bl = true;
            }
            HookBridge.c("Z", (boolean)bl, (long)-7675314463939278076L, (long)l);
        }
    }

    
    public static void k(Minecraft minecraft, DeltaTracker deltaTracker) {
        long l = 0L;
        long l2 = 0L;
        CallSite callSite = HookBridge.c("Z", (long)4244713768124834970L, (long)l);
        try {
            AbstractContainerScreen abstractContainerScreen;
            block21: {
                block15: {
                    Screen screen;
                    block16: {
                        Minecraft minecraft2;
                        block18: {
                            minecraft2 = minecraft;
                            if (callSite == null) break block18;
                            try {
                                block19: {
                                    if (minecraft2.gui.overlay() != null) break block15;
                                    break block19;
                                    catch (Throwable throwable) {
                                        throw HookBridge.c("Z", (Object)throwable, (long)4245194848830210300L, (long)l);
                                    }
                                }
                                minecraft2 = minecraft;
                            }
                            catch (Throwable throwable) {
                                throw HookBridge.c("Z", (Object)throwable, (long)4245194848830210300L, (long)l);
                            }
                        }
                        Screen screen2 = minecraft2.gui.screen();
                        screen = screen2;
                        if (callSite == null) break block16;
                        try {
                            block20: {
                                if (!(screen instanceof AbstractContainerScreen)) break block15;
                                break block20;
                                catch (Throwable throwable) {
                                    throw HookBridge.c("Z", (Object)throwable, (long)4245194848830210300L, (long)l);
                                }
                            }
                            screen = screen2;
                        }
                        catch (Throwable throwable) {
                            throw HookBridge.c("Z", (Object)throwable, (long)4245194848830210300L, (long)l);
                        }
                    }
                    abstractContainerScreen = (AbstractContainerScreen)screen;
                    if (callSite != null) break block21;
                }
                return;
            }
            int n = (int)MouseHandler.getScaledXPos(minecraft.getWindow(), minecraft.mouseHandler.xpos());
            int n2 = (int)MouseHandler.getScaledYPos(minecraft.getWindow(), minecraft.mouseHandler.ypos());
            GuiRenderState guiRenderState = new GuiRenderState();
            GuiGraphicsExtractor guiGraphicsExtractor = new GuiGraphicsExtractor(minecraft, guiRenderState, n, n2);
            RenderSystem.backupProjectionMatrix();
            try {
                CF.n();
                oR.s((String)((Object)HookBridge.a("i", (int)31772, 0L)), () -> C0l.A((Runnable)new Ev(abstractContainerScreen, guiGraphicsExtractor, deltaTracker.getGameTimeDeltaPartialTick(true))));
            }
            finally {
                RenderSystem.restoreProjectionMatrix();
            }
        }
        catch (Throwable throwable) {
            Object[] objectArray = new Object[2];
            objectArray[1] = l2;
            objectArray[0] = throwable;
            HookBridge.V(objectArray);
        }
    }

    
    public static void G(CameraRenderState cameraRenderState) {
        float f;
        float f2;
        Ambience u62;
        block38: {
            CallSite callSite;
            long l;
            block36: {
                LivingEntity livingEntity;
                block37: {
                    Entity entity;
                    block35: {
                        block34: {
                            FogType fogType;
                            block33: {
                                Ambience u63;
                                block32: {
                                    block31: {
                                        l = 0L;
                                        u62 = (Ambience)GrimBridge.H(Ambience.class);
                                        callSite = HookBridge.c("Z", (long)-1003085533853864858L, (long)l);
                                        try {
                                            u63 = u62;
                                            if (callSite == null) break block31;
                                            if (u63 == null) return;
                                        }
                                        catch (Pl pl) {
                                            throw HookBridge.c("Z", (Object)((Object)pl), (long)-1002642925318633472L, (long)l);
                                        }
                                        u63 = u62;
                                    }
                                    try {
                                        try {
                                            if (callSite == null) break block32;
                                            if (!u63.L()) return;
                                        }
                                        catch (Pl pl) {
                                            throw HookBridge.c("Z", (Object)((Object)pl), (long)-1002642925318633472L, (long)l);
                                        }
                                        u63 = u62;
                                    }
                                    catch (Pl pl) {
                                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-1002642925318633472L, (long)l);
                                    }
                                }
                                try {
                                    if (!u63.w()) {
                                        return;
                                    }
                                }
                                catch (Pl pl) {
                                    throw HookBridge.c("Z", (Object)((Object)pl), (long)-1002642925318633472L, (long)l);
                                }
                                FogType fogType2 = Minecraft.getInstance().gameRenderer.mainCamera().getFluidInCamera();
                                try {
                                    try {
                                        fogType = fogType2;
                                        if (callSite == null) break block33;
                                        if (fogType == FogType.NONE) break block34;
                                    }
                                    catch (Pl pl) {
                                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-1002642925318633472L, (long)l);
                                    }
                                    fogType = fogType2;
                                }
                                catch (Pl pl) {
                                    throw HookBridge.c("Z", (Object)((Object)pl), (long)-1002642925318633472L, (long)l);
                                }
                            }
                            try {
                                if (fogType != FogType.ATMOSPHERIC) {
                                    return;
                                }
                            }
                            catch (Pl pl) {
                                throw HookBridge.c("Z", (Object)((Object)pl), (long)-1002642925318633472L, (long)l);
                            }
                        }
                        Entity entity2 = Minecraft.getInstance().gameRenderer.mainCamera().entity();
                        try {
                            try {
                                entity = entity2;
                                if (callSite == null) break block35;
                                if (!(entity instanceof LivingEntity)) break block36;
                            }
                            catch (Pl pl) {
                                throw HookBridge.c("Z", (Object)((Object)pl), (long)-1002642925318633472L, (long)l);
                            }
                            entity = entity2;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)-1002642925318633472L, (long)l);
                        }
                    }
                    LivingEntity livingEntity2 = (LivingEntity)entity;
                    try {
                        try {
                            livingEntity = livingEntity2;
                            if (callSite == null) break block37;
                            if (livingEntity.hasEffect((Holder<MobEffect>)MobEffects.BLINDNESS)) return;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)-1002642925318633472L, (long)l);
                        }
                        livingEntity = livingEntity2;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-1002642925318633472L, (long)l);
                    }
                }
                try {
                    if (livingEntity.hasEffect((Holder<MobEffect>)MobEffects.DARKNESS)) {
                        return;
                    }
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)-1002642925318633472L, (long)l);
                }
            }
            f2 = u62.X().s(0);
            f = u62.X().s(1);
            try {
                try {
                    if (callSite == null) return;
                    if (!(f <= f2)) break block38;
                    return;
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)-1002642925318633472L, (long)l);
                }
            }
            catch (Pl pl) {
                throw HookBridge.c("Z", (Object)((Object)pl), (long)-1002642925318633472L, (long)l);
            }
        }
        jX.h((rq)RenderBridge.L.Z(), (float)f2, (float)f, (float)u62.x().O(), (float)u62.X().O(), (boolean)((Boolean)u62.H().f()), (float)cameraRenderState.depthFar);
    }

    
    public static BakedQuad I(BlockState blockState, BakedQuad bakedQuad, QuadInstance quadInstance) {
        block13: {
            float f;
            block14: {
                XRay uZ;
                CallSite callSite;
                long l;
                block11: {
                    XRay uZ2;
                    block12: {
                        block10: {
                            l = 0L;
                            uZ2 = (XRay)GrimBridge.H(XRay.class);
                            callSite = HookBridge.c("Z", (long)-3467489252492996205L, (long)l);
                            try {
                                uZ = uZ2;
                                if (callSite == null) break block10;
                                if (uZ == null) return bakedQuad;
                            }
                            catch (Pl pl) {
                                throw HookBridge.c("Z", (Object)((Object)pl), (long)-3467571109409966603L, (long)l);
                            }
                            uZ = uZ2;
                        }
                        try {
                            try {
                                if (callSite == null) break block11;
                                if (uZ.L()) break block12;
                                return bakedQuad;
                            }
                            catch (Pl pl) {
                                throw HookBridge.c("Z", (Object)((Object)pl), (long)-3467571109409966603L, (long)l);
                            }
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)-3467571109409966603L, (long)l);
                        }
                    }
                    uZ = uZ2;
                }
                f = uZ.V(FJ.I((BlockState)blockState));
                try {
                    try {
                        if (callSite == null) break block13;
                        if (!(f >= 1.0f)) break block14;
                        return bakedQuad;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-3467571109409966603L, (long)l);
                    }
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)-3467571109409966603L, (long)l);
                }
            }
            quadInstance.multiplyColor(ARGB.colorFromFloat((float)f, (float)1.0f, (float)1.0f, (float)1.0f));
        }
        BakedQuad.MaterialInfo materialInfo = bakedQuad.materialInfo();
        return new BakedQuad(bakedQuad.position0(), bakedQuad.position1(), bakedQuad.position2(), bakedQuad.position3(), bakedQuad.packedUV0(), bakedQuad.packedUV1(), bakedQuad.packedUV2(), bakedQuad.packedUV3(), bakedQuad.direction(), new BakedQuad.MaterialInfo(materialInfo.sprite(), ChunkSectionLayer.TRANSLUCENT, materialInfo.itemRenderType(), materialInfo.tintIndex(), materialInfo.shade(), materialInfo.lightEmission()));
    }

    
    public static int u(uK uK2, BlockPos blockPos, int n) {
        int n2;
        block4: {
            block5: {
                long l = 0L;
                int n3 = LightCoordsUtil.block(n);
                int n4 = uK2.s(blockPos.getX(), blockPos.getY(), blockPos.getZ(), n3);
                CallSite callSite = HookBridge.c("Z", (long)1723031130907232667L, (long)l);
                try {
                    try {
                        n2 = n4;
                        if (callSite == null) break block4;
                        if (n2 <= n3) break block5;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)1722865695940144637L, (long)l);
                    }
                    n2 = LightCoordsUtil.withBlock(n, n4);
                    break block4;
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)1722865695940144637L, (long)l);
                }
            }
            n2 = n;
        }
        return n2;
    }

    
    public static @Nullable ItemStack m(LivingEntity livingEntity) {
        LivingEntity livingEntity2;
        long l;
        block17: {
            block18: {
                CallSite callSite;
                block16: {
                    block15: {
                        l = 0L;
                        callSite = HookBridge.c("Z", (long)7064193569385364603L, (long)l);
                        try {
                            try {
                                livingEntity2 = livingEntity;
                                if (callSite == null) break block15;
                                if (livingEntity2 == Minecraft.getInstance().player) return null;
                            }
                            catch (Pl pl) {
                                throw HookBridge.c("Z", (Object)((Object)pl), (long)7064098361964337181L, (long)l);
                            }
                            livingEntity2 = livingEntity;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)7064098361964337181L, (long)l);
                        }
                    }
                    try {
                        try {
                            if (callSite == null) break block16;
                            if (!livingEntity2.level().isClientSide()) return null;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)7064098361964337181L, (long)l);
                        }
                        livingEntity2 = livingEntity;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)7064098361964337181L, (long)l);
                    }
                }
                try {
                    try {
                        if (callSite == null) break block17;
                        if (livingEntity2.isUsingItem()) break block18;
                        return null;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)7064098361964337181L, (long)l);
                    }
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)7064098361964337181L, (long)l);
                }
            }
            livingEntity2 = livingEntity;
        }
        ItemStack itemStack = livingEntity2.getItemInHand(livingEntity.getUsedItemHand());
        try {
            if (itemStack.isEmpty()) {
                return null;
            }
        }
        catch (Pl pl) {
            throw HookBridge.c("Z", (Object)((Object)pl), (long)7064098361964337181L, (long)l);
        }
        ItemStack itemStack2 = itemStack;
        return itemStack2;
    }

    
    public static boolean k(boolean bl, BlockState blockState) {
        int n;
        block13: {
            block10: {
                block12: {
                    XRay uZ;
                    CallSite callSite;
                    XRay uZ2;
                    long l;
                    block11: {
                        l = 0L;
                        uZ2 = (XRay)GrimBridge.H(XRay.class);
                        callSite = HookBridge.c("Z", (long)-1609926783391320102L, (long)l);
                        try {
                            try {
                                if (!bl) break block10;
                                uZ = uZ2;
                                if (callSite == null) break block11;
                            }
                            catch (Pl pl) {
                                throw HookBridge.c("Z", (Object)((Object)pl), (long)-1609523905468361796L, (long)l);
                            }
                            if (uZ == null) break block12;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)-1609523905468361796L, (long)l);
                        }
                        uZ = uZ2;
                    }
                    try {
                        try {
                            try {
                                n = uZ.L();
                                if (callSite == null) break block13;
                                if (n == 0) break block12;
                            }
                            catch (Pl pl) {
                                throw HookBridge.c("Z", (Object)((Object)pl), (long)-1609523905468361796L, (long)l);
                            }
                            float f = uZ2.V(FJ.I((BlockState)blockState)) - 1.0f;
                            n = f == 0.0f ? 0 : (f > 0.0f ? 1 : -1);
                            if (callSite == null) break block13;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)-1609523905468361796L, (long)l);
                        }
                        if (n < 0) break block10;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-1609523905468361796L, (long)l);
                    }
                }
                n = 1;
                break block13;
            }
            n = 0;
        }
        return n != 0;
    }

    
    public static void U(MultiPlayerGameMode var0, PiercingWeapon local1_1) {
        if (!(Minecraft.getInstance().hitResult instanceof EntityHitResult)) {
            var0.piercingAttack(local1_1);
            return;
        }
        EntityHitResult local7_6 = (EntityHitResult)Minecraft.getInstance().hitResult;
        Entity local8_5 = local7_6.getEntity();
        boolean local9_7 = g2.l((SI)su.f((Entity)local8_5), (boolean)true, (BooleanSupplier)() -> HookBridge.lambda$piercingAttack$0((MultiPlayerGameMode)var0, 0L, (Entity)local8_5));
        if (!local9_7) {
            _M.L();
        }
    }

    
    public static void T(SubmitNodeCollector submitNodeCollector, Model<? super AvatarRenderState> model, AvatarRenderState avatarRenderState, PoseStack poseStack, RenderType renderType, int n, int n2, int n3, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay, PlayerModel playerModel) {
        try {
            if (!Dr.p((PoseStack)poseStack, (SubmitNodeCollector)submitNodeCollector, (int)n, (AvatarRenderState)avatarRenderState, (PlayerModel)playerModel)) {
                submitNodeCollector.submitModel(model, (Object)avatarRenderState, poseStack, renderType, n, n2, n3, crumblingOverlay);
            }
        }
        catch (Pl pl) {
            throw HookBridge.a(pl);
        }
    }

    
    public static void W(EquipmentLayerRenderer equipmentLayerRenderer, EquipmentClientInfo.LayerType layerType, ResourceKey<EquipmentAsset> resourceKey, Model<? super HumanoidRenderState> model, Object object, ItemStack itemStack, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, @Nullable Identifier identifier, int n2, int n3) {
        HumanoidRenderState humanoidRenderState = (HumanoidRenderState)object;
        equipmentLayerRenderer.renderLayers(layerType, resourceKey, model, (Object)humanoidRenderState, itemStack, poseStack, submitNodeCollector, n, Dr.k((HumanoidRenderState)humanoidRenderState, (Identifier)identifier), n2, n3);
    }

    
    public static void f(LocalPlayer localPlayer, InteractionHand interactionHand) {
        try {
            if (!_M.F()) {
                localPlayer.swing(interactionHand);
            }
        }
        catch (Pl pl) {
            throw HookBridge.a(pl);
        }
    }

    
    public static InteractionResult C(MultiPlayerGameMode multiPlayerGameMode, LocalPlayer localPlayer, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        InteractionResult interactionResult = multiPlayerGameMode.useItemOn(localPlayer, interactionHand, blockHitResult);
        Object[] objectArray = new Object[3];
        objectArray[2] = interactionResult;
        objectArray[1] = interactionHand;
        objectArray[0] = localPlayer.getItemInHand(interactionHand).copy();
        HookBridge.a(objectArray);
        return interactionResult;
    }

    
    public static InteractionResult J(MultiPlayerGameMode multiPlayerGameMode, Player player, Entity entity, EntityHitResult entityHitResult, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand).copy();
        InteractionResult interactionResult = multiPlayerGameMode.interact(player, entity, entityHitResult, interactionHand);
        Object[] objectArray = new Object[3];
        objectArray[2] = interactionResult;
        objectArray[1] = interactionHand;
        objectArray[0] = itemStack;
        HookBridge.a(objectArray);
        return interactionResult;
    }

    
    public static InteractionResult m(MultiPlayerGameMode multiPlayerGameMode, Player player, InteractionHand interactionHand) {
        InteractionResult interactionResult = multiPlayerGameMode.useItem(player, interactionHand);
        Object[] objectArray = new Object[3];
        objectArray[2] = interactionResult;
        objectArray[1] = interactionHand;
        objectArray[0] = player.getItemInHand(interactionHand).copy();
        HookBridge.a(objectArray);
        return interactionResult;
    }

    
    private static void a(Object[] objectArray) {
        new Y8((Pg)new zd((ItemStack)objectArray[0]), tj.J((InteractionHand)((InteractionHand)objectArray[1])), vv.H((InteractionResult)((InteractionResult)objectArray[2]))).R();
    }

    
    public static void M(ItemStack var0, int local1_1) {
        block13: {
            block12: {
                block11: {
                    local2_2 = 0L;
                    local5_3 = (AutoCrystal)GrimBridge.H(AutoCrystal.class);
                    local4_4 = HookBridge.c("Z", (long)5678887913287848125L, (long)local2_2);
                    try {
                        v0   = local5_3;
                        if (local4_4 == null) break block11;
                        if (v0   != null) {
                            var0.shrink(local1_1);
                            return;
                        }
                    }
                    catch (Pl v1) {
                        throw HookBridge.c("Z", (Object)v1, (long)5678688316150887643L, (long)local2_2);
                    }
                    v0   = local5_3;
                }
                try {
                    try {
                        if (local4_4 == null) break block12;
                        if (v0  .L()) {
                            var0.shrink(local1_1);
                            return;
                        }
                    }
                    catch (Pl v2) {
                        throw HookBridge.c("Z", (Object)v2, (long)5678688316150887643L, (long)local2_2);
                    }
                    v0   = local5_3.T().f();
                }
                catch (Pl v3) {
                    throw HookBridge.c("Z", (Object)v3, (long)5678688316150887643L, (long)local2_2);
                }
            }
            try {
                if (((Boolean)v0  ).booleanValue()) break block13;
                var0.shrink(local1_1);
            }
            catch (Pl v4) {
                throw HookBridge.c("Z", (Object)v4, (long)5678688316150887643L, (long)local2_2);
            }
        }
    }

    
    public static void g(LocalPlayer localPlayer, boolean bl) {
        boolean bl2;
        LocalPlayer localPlayer2;
        block25: {
            block24: {
                CallSite callSite;
                long l;
                block23: {
                    boolean bl3;
                    block22: {
                        block18: {
                            block21: {
                                boolean bl4;
                                Sprint uD2;
                                block20: {
                                    Sprint uD3;
                                    block19: {
                                        l = 0L;
                                        uD2 = (Sprint)GrimBridge.H(Sprint.class);
                                        callSite = HookBridge.c("Z", (long)-7195586252324224426L, (long)l);
                                        try {
                                            try {
                                                if (!bl) break block18;
                                                uD3 = uD2;
                                                if (callSite == null) break block19;
                                            }
                                            catch (Pl pl) {
                                                throw HookBridge.c("Z", (Object)((Object)pl), (long)-7195183224210168272L, (long)l);
                                            }
                                            if (uD3 == null) break block18;
                                        }
                                        catch (Pl pl) {
                                            throw HookBridge.c("Z", (Object)((Object)pl), (long)-7195183224210168272L, (long)l);
                                        }
                                        uD3 = uD2;
                                    }
                                    try {
                                        try {
                                            try {
                                                bl4 = uD3.L();
                                                if (callSite == null) break block20;
                                                if (!bl4) break block18;
                                            }
                                            catch (Pl pl) {
                                                throw HookBridge.c("Z", (Object)((Object)pl), (long)-7195183224210168272L, (long)l);
                                            }
                                            bl3 = false;
                                            if (callSite == null) break block21;
                                        }
                                        catch (Pl pl) {
                                            throw HookBridge.c("Z", (Object)((Object)pl), (long)-7195183224210168272L, (long)l);
                                        }
                                        bl4 = Dr.a((boolean)bl3, (BJ)BJ.r);
                                    }
                                    catch (Pl pl) {
                                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-7195183224210168272L, (long)l);
                                    }
                                }
                                try {
                                    if (bl4) break block18;
                                    bl3 = uD2.p();
                                }
                                catch (Pl pl) {
                                    throw HookBridge.c("Z", (Object)((Object)pl), (long)-7195183224210168272L, (long)l);
                                }
                            }
                            try {
                                if (callSite == null) break block22;
                                if (!bl3) break block18;
                            }
                            catch (Pl pl) {
                                throw HookBridge.c("Z", (Object)((Object)pl), (long)-7195183224210168272L, (long)l);
                            }
                            bl3 = true;
                            break block22;
                        }
                        bl3 = false;
                    }
                    boolean bl5 = bl3;
                    try {
                        localPlayer2 = localPlayer;
                        bl2 = bl5;
                        if (callSite == null) break block23;
                        if (bl2) break block24;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-7195183224210168272L, (long)l);
                    }
                    bl2 = bl;
                }
                try {
                    if (callSite == null) break block25;
                    if (!bl2) break block24;
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)-7195183224210168272L, (long)l);
                }
                bl2 = true;
                break block25;
            }
            bl2 = false;
        }
        localPlayer2.setSprinting(bl2);
    }

    
    public static boolean m(LocalPlayer localPlayer) {
        boolean bl;
        block12: {
            block11: {
                NoSlow uM2;
                CallSite callSite;
                NoSlow uM3;
                long l;
                block10: {
                    l = 0L;
                    uM3 = (NoSlow)GrimBridge.H(NoSlow.class);
                    callSite = HookBridge.c("Z", (long)1353976695001205944L, (long)l);
                    try {
                        uM2 = uM3;
                        if (callSite == null) break block10;
                        if (uM2 == null) break block11;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)1354453424886376670L, (long)l);
                    }
                    uM2 = uM3;
                }
                try {
                    try {
                        try {
                            try {
                                bl = uM2.L();
                                if (callSite == null) break block12;
                                if (!bl) break block11;
                            }
                            catch (Pl pl) {
                                throw HookBridge.c("Z", (Object)((Object)pl), (long)1354453424886376670L, (long)l);
                            }
                            bl = uM3.S();
                            if (callSite == null) break block12;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)1354453424886376670L, (long)l);
                        }
                        if (!bl) break block11;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)1354453424886376670L, (long)l);
                    }
                    return false;
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)1354453424886376670L, (long)l);
                }
            }
            bl = localPlayer.isUsingItem();
        }
        return bl;
    }

    
    public static Vec3 v(Entity entity, Vec3 vec3, float f, float f2, Vec3 vec32) {
        Vec3 vec33;
        long l = 0L;
        CallSite callSite = HookBridge.c("Z", (long)-5631377065640857685L, (long)l);
        if (entity == Minecraft.getInstance().player) {
            YN yN = new YN(pi.x((Vec3)vec3), f, f2, pi.x((Vec3)vec32), false);
            yN.R();
            vec33 = pi.m((mz)yN.v());
            if (callSite != null) {
                Vec3 vec34 = vec33;
                try {
                    if (vec34 != null) {
                        return vec34;
                    }
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)-5631501800945464371L, (long)l);
                }
            }
        } else {
            vec33 = vec32;
        }
        return vec33;
    }

    
    public static BlockState J(BlockGetter blockGetter, BlockPos blockPos) {
        Yq yq = new Yq(FJ.I((BlockState)blockGetter.getBlockState(blockPos)), pi.B((BlockPos)blockPos));
        yq.R();
        return FJ.K((i9)yq.a());
    }

    
    public static void f(Gui gui, Screen screen, Screen screen2) {
        block8: {
            Gui gui2;
            block6: {
                long l = 0L;
                CallSite callSite = HookBridge.c("Z", (long)-1102991084291969341L, (long)l);
                try {
                    block7: {
                        try {
                            try {
                                gui2 = gui;
                                if (callSite == null) break block6;
                                if (gui2.screen() != screen2) break block7;
                            }
                            catch (Pl pl) {
                                throw HookBridge.c("Z", (Object)((Object)pl), (long)-1103146732624606555L, (long)l);
                            }
                            gui.setScreen(screen);
                            if (callSite != null) break block8;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)-1103146732624606555L, (long)l);
                        }
                    }
                    gui2 = gui;
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)-1103146732624606555L, (long)l);
                }
            }
            gui2.hud.getChat().discardDraft();
        }
    }

    
    public static ItemStack K(Inventory inventory) {
        int n;
        Inventory inventory2;
        block6: {
            jE jE2;
            block4: {
                jE jE3;
                block5: {
                    long l = 0L;
                    jE3 = GrimBridge.P();
                    CallSite callSite = HookBridge.c("Z", (long)-3351118756420940020L, (long)l);
                    try {
                        try {
                            inventory2 = inventory;
                            jE2 = jE3;
                            if (callSite == null) break block4;
                            if (jE2 != null) break block5;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)-3350720277062603926L, (long)l);
                        }
                        n = inventory.getSelectedSlot();
                        break block6;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)-3350720277062603926L, (long)l);
                    }
                }
                jE2 = jE3;
            }
            n = jE2.d();
        }
        return inventory2.getItem(n);
    }

    
    public static void W(GuiGraphicsExtractor guiGraphicsExtractor, LocalPlayer localPlayer, Identifier identifier) {
        long l;
        block5: {
            int n;
            int n2;
            block6: {
                l = 0L;
                n2 = guiGraphicsExtractor.guiWidth() / 2;
                n = localPlayer.getInventory().getSelectedSlot();
                CallSite callSite = HookBridge.c("Z", (long)1470251037796289045L, (long)l);
                jE jE2 = GrimBridge.P();
                try {
                    if (callSite == null) break block5;
                    if (jE2 == null) break block6;
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)1470098794835275379L, (long)l);
                }
                n = jE2.d();
            }
            guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, identifier, n2 - HookBridge.b("r", (int)1051, 0L) - 1 + n * HookBridge.b("r", (int)11701, 0L), guiGraphicsExtractor.guiHeight() - HookBridge.b("r", (int)2427, 0L) - 1, (int)HookBridge.b("r", (int)24934, 0L), (int)HookBridge.b("r", (int)23935, 0L));
        }
        try {
            if (HookBridge.c("Z", (long)1470159572696840698L, (long)l) != false) {
                HookBridge.c("Z", (Object)new String[2], (long)1469913375752775882L, (long)l);
            }
        }
        catch (Pl pl) {
            throw HookBridge.c("Z", (Object)((Object)pl), (long)1470098794835275379L, (long)l);
        }
    }

    
    public static void b(PoseStack var0, Quaternionfc local1_1) {
        block7: {
            block6: {
                local2_2 = 0L;
                local5_3 = (SwingAnimations)GrimBridge.H(SwingAnimations.class);
                local4_4 = HookBridge.c("Z", (long)773632470682129614L, (long)local2_2);
                try {
                    v0 = local5_3;
                    if (local4_4 == null) break block6;
                    if (v0 != null) {
                        var0.mulPose(local1_1);
                        return;
                    }
                }
                catch (Pl v1) {
                    throw HookBridge.c("Z", (Object)v1, (long)773994844378558632L, (long)local2_2);
                }
                v0 = local5_3;
            }
            try {
                if (v0.O()) break block7;
                var0.mulPose(local1_1);
            }
            catch (Pl v2) {
                throw HookBridge.c("Z", (Object)v2, (long)773994844378558632L, (long)local2_2);
            }
        }
    }

    
    public static void T(Screen screen, GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f) {
        Screen screen2;
        block4: {
            block5: {
                long l = 0L;
                CallSite callSite = HookBridge.c("Z", (long)3058520000017757184L, (long)l);
                try {
                    try {
                        screen2 = screen;
                        if (callSite == null) break block4;
                        if (!(screen2 instanceof Q8)) break block5;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)3058996568320495718L, (long)l);
                    }
                    screen.extractBackground(guiGraphicsExtractor, n, n2, f);
                    return;
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)3058996568320495718L, (long)l);
                }
            }
            screen2 = screen;
        }
        screen2.extractRenderStateWithTooltipAndSubtitles(guiGraphicsExtractor, n, n2, f);
    }

    
    public static void I(EntityRenderDispatcher entityRenderDispatcher, EntityRenderState entityRenderState, CameraRenderState cameraRenderState, double d, double d2, double d3, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        entityRenderDispatcher.submit(entityRenderState, cameraRenderState, d, d2, d3, poseStack, submitNodeCollector);
        GE.b.b(entityRenderState, d, d2, d3, poseStack, submitNodeCollector);
    }

    
    public static void c(SubmitNodeCollector submitNodeCollector, Model model, Object object, PoseStack poseStack, RenderType renderType, int n, int n2, int n3, TextureAtlasSprite textureAtlasSprite, int n4, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        long l = 0L;
        long l2 = 0L;
        Object[] objectArray = new Object[3];
        objectArray[2] = l2;
        objectArray[1] = object;
        objectArray[0] = submitNodeCollector;
        HookBridge.G(objectArray).submitModel(model, object, poseStack, renderType, n, n2, n3, textureAtlasSprite, n4, crumblingOverlay);
    }

    
    public static void l(RenderLayer renderLayer, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, EntityRenderState entityRenderState, float f, float f2) {
        long l = 0L;
        long l2 = 0L;
        Object[] objectArray = new Object[3];
        objectArray[2] = l2;
        objectArray[1] = entityRenderState;
        objectArray[0] = submitNodeCollector;
        renderLayer.submit(poseStack, HookBridge.G(objectArray), n, entityRenderState, f, f2);
    }

    
    private static SubmitNodeCollector G(Object[] objectArray) {
        SubmitNodeCollector submitNodeCollector;
        block6: {
            AntiInvisible uH2;
            AntiInvisible uH3;
            long l;
            block5: {
                submitNodeCollector = (SubmitNodeCollector)objectArray[0];
                l = (Long)objectArray[2];
                l = 0L;
                uH3 = (AntiInvisible)GrimBridge.H(AntiInvisible.class);
                CallSite callSite = HookBridge.c("Z", (long)-7184569814411787719L, (long)l);
                try {
                    uH2 = uH3;
                    if (callSite == null) break block5;
                    if (uH2 == null) break block6;
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)-7184664970697611681L, (long)l);
                }
                uH2 = uH3;
            }
            try {
                if (uH2.l(su.f((Entity)Dr.H((Object)objectArray[1])))) {
                    return new CJo(submitNodeCollector, uH3.x());
                }
            }
            catch (Pl pl) {
                throw HookBridge.c("Z", (Object)((Object)pl), (long)-7184664970697611681L, (long)l);
            }
        }
        return submitNodeCollector;
    }

    
    public static void h(Logger logger, String string, Object[] objectArray, String string2) {
        long l = 0L;
        try {
            if (!string2.startsWith((String)((Object)HookBridge.a("i", (int)6284, 0L)))) {
                logger.info(string, objectArray);
            }
        }
        catch (Pl pl) {
            throw HookBridge.c("Z", (Object)((Object)pl), (long)-7354212841797557275L, (long)l);
        }
    }

    
    public static GpuBackend[] F(PreferredGraphicsApi preferredGraphicsApi) {
        GpuBackend[] gpuBackendArray;
        try {
            gpuBackendArray = Te.x() ? PreferredGraphicsApi.VULKAN.getBackendsToTry() : preferredGraphicsApi.getBackendsToTry();
        }
        catch (Pl pl) {
            throw HookBridge.a(pl);
        }
        return gpuBackendArray;
    }

    
    public static void C(GpuSurface gpuSurface) {
        C0l.F((GpuSurface)gpuSurface);
    }

    
    public static void K() {
        block4: {
            Yl yl;
            long l;
            block5: {
                long l2 = 0L;
                l = 0L;
                CallSite callSite = HookBridge.c("Z", (long)8756822382165764084L, (long)l2);
                yl = new Yl();
                try {
                    try {
                        if (callSite == null) break block4;
                        if (!EventBus.j()) break block5;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)8757193504728515474L, (long)l2);
                    }
                    yl.R();
                    return;
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)8757193504728515474L, (long)l2);
                }
            }
            Minecraft.getInstance().execute(() -> {
                block4: {
                    l = 0L;
                    try {
                        try {
                            if (Minecraft.getInstance().level == null || !EventBus.j()) break block4;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)1228340250442197790L, (long)l);
                        }
                        yl.R();
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)1228340250442197790L, (long)l);
                    }
                }
            });
        }
    }

    
    public static boolean F(Entity entity, BlockPos blockPos) {
        block13: {
            AntiWeb hp2;
            CallSite callSite;
            AntiWeb hp3;
            long l;
            block12: {
                l = 0L;
                hp3 = (AntiWeb)GrimBridge.H(AntiWeb.class);
                callSite = HookBridge.c("Z", (long)528725041534032164L, (long)l);
                try {
                    hp2 = hp3;
                    if (callSite == null) break block12;
                    if (hp2 == null) return false;
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)529135608940002626L, (long)l);
                }
                hp2 = hp3;
            }
            try {
                try {
                    try {
                        boolean bl;
                        try {
                            try {
                                bl = hp2.L();
                                if (callSite == null) return bl;
                                if (!bl) return false;
                            }
                            catch (Pl pl) {
                                throw HookBridge.c("Z", (Object)((Object)pl), (long)529135608940002626L, (long)l);
                            }
                            bl = hp3.O().L(0);
                            if (callSite == null) return bl;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)529135608940002626L, (long)l);
                        }
                        if (!bl) return false;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)529135608940002626L, (long)l);
                    }
                    if (entity == Minecraft.getInstance().player) break block13;
                    return false;
                }
                catch (Pl pl) {
                    throw HookBridge.c("Z", (Object)((Object)pl), (long)529135608940002626L, (long)l);
                }
            }
            catch (Pl pl) {
                throw HookBridge.c("Z", (Object)((Object)pl), (long)529135608940002626L, (long)l);
            }
        }
        Qo.W(n -> ia.N().q().s(QG.c, pi.B((BlockPos)blockPos), iq.w, n));
        return true;
    }

    
    public static UR L() {
        UR uR;
        block6: {
            M7 m7;
            block4: {
                M7 m72;
                block5: {
                    long l = 0L;
                    m72 = GrimBridge.P();
                    CallSite callSite = HookBridge.c("Z", (long)3001978201364002779L, (long)l);
                    try {
                        try {
                            m7 = m72;
                            if (callSite == null) break block4;
                            if (m7 != null) break block5;
                        }
                        catch (Pl pl) {
                            throw HookBridge.c("Z", (Object)((Object)pl), (long)3001822681463641021L, (long)l);
                        }
                        uR = null;
                        break block6;
                    }
                    catch (Pl pl) {
                        throw HookBridge.c("Z", (Object)((Object)pl), (long)3001822681463641021L, (long)l);
                    }
                }
                m7 = m72;
            }
            uR = (UR)m7.l(UR.class);
        }
        return uR;
    }

    
    private static boolean lambda$piercingAttack$0(MultiPlayerGameMode var0, long local1_1, Entity local3_2) {
        PiercingWeapon local5_4 = (PiercingWeapon)Minecraft.getInstance().player.getMainHandItem().get(DataComponents.PIERCING_WEAPON);
        if (local5_4 != null) {
            var0.piercingAttack(local5_4);
        } else {
            var0.attack(Minecraft.getInstance().player, local3_2);
        }
        return true;
    }

    
    private static  void lambda$renderHud$0(GuiGraphicsExtractor guiGraphicsExtractor, long l, Minecraft minecraft) {
        long l2 = 0L;
        C0B c0B = G6.f();
        _F _F2 = Vk.W((GuiGraphicsExtractor)guiGraphicsExtractor, (double)c0B.nk(), (double)c0B.nL(), (float)minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true));
        jX.x((CI)k, () -> {
            l2 = 0L;
            oR.s((String)((Object)HookBridge.a("i", (int)18863, 0L)), () -> C0l.Y((Runnable)new Ng(_F2)));
        });
    }

    
    private static  void lambda$renderLoadingOverlay$0(GuiGraphicsExtractor guiGraphicsExtractor, DeltaTracker deltaTracker, long l) {
        l = 0L;
        C0B c0B = G6.f();
        _F _F2 = Vk.W((GuiGraphicsExtractor)guiGraphicsExtractor, (double)c0B.nk(), (double)c0B.nL(), (float)deltaTracker.getGameTimeDeltaPartialTick(true));
        oR.s((String)((Object)HookBridge.a("i", (int)23510, 0L)), () -> C0l.A((Runnable)new jJ(_F2)));
    }

}
