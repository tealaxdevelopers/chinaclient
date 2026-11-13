 
















package grim.mixins;

import a.C0X;
import a.CEq;
import a.CF;
import a.CFa;
import a.CPQ;
import a.CPq;
import a.DV;
import a.Dq;
import a.Dx;
import a.FL;
import a.FR;
import a.Gg;
import a.Ij;
import a.Jt;
import a.Oy;
import a.Pq;
import a.Py;
import a.QD;
import a.R3;
import a.R6;
import a.RX;
import a.SR;
import a.So;
import a.VI;
import a.W1;
import a.ZN;
import a.dv;
import a.dz;
import a.ef;
import a.g8;
import a.gv;
import a.iC;
import a.jI;
import a.jc;
import a.jf;
import a.la;
import a.n_;
import a.r3;
import a.r6;
import a.rq;
import a.s9;
import a.sR;
import a.v0;
import a.v2;
import a.ve;
import a.xE;
import a.xt;
import a.y4;
import a.yB;
import a.yS;
import a.yZ;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import java.lang.invoke.CallSite;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fc;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

public final class LaMixin {
    
    public static final RenderBridge L;
    private static final fe<RenderTarget, CFa> E;
    private static final fe<GpuTextureView, jc> y;
    private static final fe<AbstractTexture, xt> f;
    private final yB l = new yB();
    private final Pq<yS> K = new Pq(yS::new);
    private final Pq<Ij> e = new Pq(Ij::new);
    private final Dx s = new Dx();
    private final W1 C = new CPQ();
    private @Nullable List<String> F;
    private @Nullable GpuDevice Y;
    private @Nullable CEq Z;

    
    
    public static @Nullable rq R(@Nullable RenderTarget renderTarget) {
        rq rq2;
        block10: {
            Object object;
            block8: {
                long l;
                block9: {
                    CallSite callSite;
                    long l2;
                    block6: {
                        block7: {
                            l2 = 0L;
                            l = 0L;
                            callSite = RenderBridge.c("\u00cf", (long)-5983570842347409089L, (long)l2);
                            try {
                                try {
                                    object = renderTarget;
                                    if (callSite == false) break block6;
                                    if (object != null) break block7;
                                }
                                catch (UnsupportedOperationException unsupportedOperationException) {
                                    throw RenderBridge.c("\u00cf", (Object)unsupportedOperationException, (long)-5983350287258971532L, (long)l2);
                                }
                                return null;
                            }
                            catch (UnsupportedOperationException unsupportedOperationException) {
                                throw RenderBridge.c("\u00cf", (Object)unsupportedOperationException, (long)-5983350287258971532L, (long)l2);
                            }
                        }
                        object = renderTarget;
                    }
                    try {
                        if (callSite == false) break block8;
                        if (!(object instanceof jf)) break block9;
                    }
                    catch (UnsupportedOperationException unsupportedOperationException) {
                        throw RenderBridge.c("\u00cf", (Object)unsupportedOperationException, (long)-5983350287258971532L, (long)l2);
                    }
                    jf jf2 = (jf)renderTarget;
                    rq2 = jf2;
                    break block10;
                }
                Object[] objectArray = new Object[2];
                objectArray[1] = renderTarget;
                objectArray[0] = l;
                object = E.s(objectArray);
            }
            rq2 = (rq)object;
        }
        return rq2;
    }

    
    public static RenderTarget g(rq rq2) {
        RenderTarget renderTarget;
        block4: {
            rq rq3;
            block2: {
                block3: {
                    long l = 0L;
                    CallSite callSite = RenderBridge.c("\u00cf", (long)4556888873787384564L, (long)l);
                    try {
                        rq3 = rq2;
                        if (callSite == false) break block2;
                        if (!(rq3 instanceof jf)) break block3;
                    }
                    catch (UnsupportedOperationException unsupportedOperationException) {
                        throw RenderBridge.c("\u00cf", (Object)unsupportedOperationException, (long)4556968622811709887L, (long)l);
                    }
                    jf jf2 = (jf)rq2;
                    renderTarget = jf2;
                    break block4;
                }
                rq3 = rq2;
            }
            renderTarget = ((CFa)rq3).b;
        }
        return renderTarget;
    }

    
    public static @Nullable FR a(@Nullable GpuTextureView gpuTextureView) {
        FR fR2;
        block6: {
            Object object;
            block4: {
                long l;
                block5: {
                    long l2 = 0L;
                    l = 0L;
                    CallSite callSite = RenderBridge.c("\u00cf", (long)-7659715061042034566L, (long)l2);
                    try {
                        try {
                            object = gpuTextureView;
                            if (callSite == false) break block4;
                            if (object != null) break block5;
                        }
                        catch (UnsupportedOperationException unsupportedOperationException) {
                            throw RenderBridge.c("\u00cf", (Object)unsupportedOperationException, (long)-7659513403673892047L, (long)l2);
                        }
                        fR2 = null;
                        break block6;
                    }
                    catch (UnsupportedOperationException unsupportedOperationException) {
                        throw RenderBridge.c("\u00cf", (Object)unsupportedOperationException, (long)-7659513403673892047L, (long)l2);
                    }
                }
                Object[] objectArray = new Object[2];
                objectArray[1] = gpuTextureView;
                objectArray[0] = l;
                object = y.s(objectArray);
            }
            fR2 = (FR)object;
        }
        return fR2;
    }

    
    public static @Nullable GpuTextureView Z(@Nullable FR fR2) {
        GpuTextureView gpuTextureView;
        block6: {
            FR fR3;
            block4: {
                block5: {
                    long l = 0L;
                    CallSite callSite = RenderBridge.c("\u00cf", (long)-3611002231618203606L, (long)l);
                    try {
                        try {
                            fR3 = fR2;
                            if (callSite == false) break block4;
                            if (fR3 != null) break block5;
                        }
                        catch (UnsupportedOperationException unsupportedOperationException) {
                            throw RenderBridge.c("\u00cf", (Object)unsupportedOperationException, (long)-3610782982198201503L, (long)l);
                        }
                        gpuTextureView = null;
                        break block6;
                    }
                    catch (UnsupportedOperationException unsupportedOperationException) {
                        throw RenderBridge.c("\u00cf", (Object)unsupportedOperationException, (long)-3610782982198201503L, (long)l);
                    }
                }
                fR3 = fR2;
            }
            gpuTextureView = ((jc)fR3).f;
        }
        return gpuTextureView;
    }

    
    public static @Nullable yZ a(@Nullable AbstractTexture abstractTexture) {
        yZ yZ2;
        block6: {
            Object object;
            block4: {
                long l;
                block5: {
                    long l2 = 0L;
                    l = 0L;
                    CallSite callSite = RenderBridge.c("\u00cf", (long)-2892635448555271662L, (long)l2);
                    try {
                        try {
                            object = abstractTexture;
                            if (callSite == false) break block4;
                            if (object != null) break block5;
                        }
                        catch (UnsupportedOperationException unsupportedOperationException) {
                            throw RenderBridge.c("\u00cf", (Object)unsupportedOperationException, (long)-2892573222998054567L, (long)l2);
                        }
                        yZ2 = null;
                        break block6;
                    }
                    catch (UnsupportedOperationException unsupportedOperationException) {
                        throw RenderBridge.c("\u00cf", (Object)unsupportedOperationException, (long)-2892573222998054567L, (long)l2);
                    }
                }
                Object[] objectArray = new Object[2];
                objectArray[1] = abstractTexture;
                objectArray[0] = l;
                object = f.s(objectArray);
            }
            yZ2 = (yZ)object;
        }
        return yZ2;
    }

    
    public static @Nullable AbstractTexture L(@Nullable yZ yZ2) {
        AbstractTexture abstractTexture;
        block6: {
            yZ yZ3;
            block4: {
                block5: {
                    long l = 0L;
                    CallSite callSite = RenderBridge.c("\u00cf", (long)7317760278463860334L, (long)l);
                    try {
                        try {
                            yZ3 = yZ2;
                            if (callSite != false) break block4;
                            if (yZ3 != null) break block5;
                        }
                        catch (UnsupportedOperationException unsupportedOperationException) {
                            throw RenderBridge.c("\u00cf", (Object)unsupportedOperationException, (long)7317712148349016847L, (long)l);
                        }
                        abstractTexture = null;
                        break block6;
                    }
                    catch (UnsupportedOperationException unsupportedOperationException) {
                        throw RenderBridge.c("\u00cf", (Object)unsupportedOperationException, (long)7317712148349016847L, (long)l);
                    }
                }
                yZ3 = yZ2;
            }
            abstractTexture = ((xt)yZ3).R;
        }
        return abstractTexture;
    }

    
    public static iC j(Matrix3x2fc matrix3x2fc) {
        return new iC(matrix3x2fc.m00(), matrix3x2fc.m01(), matrix3x2fc.m10(), matrix3x2fc.m11(), matrix3x2fc.m20(), matrix3x2fc.m21());
    }

    
    public static So r(RenderPass renderPass, @Nullable dv dv2) {
        return new y4(renderPass, dv2);
    }

    
    public rq Z() {
        return RenderBridge.R(Minecraft.getInstance().gameRenderer.mainRenderTarget());
    }

    
    public @Nullable rq t(n_ n_2) {
        return RenderBridge.R(a.C.C((RenderPipeline)QD.J((gv)n_2)));
    }

    
    public void S(rq rq2, Runnable runnable) {
        a.C.y((RenderTarget)RenderBridge.g(rq2), (Runnable)runnable);
    }

    
    public jI A(ef ef2, boolean bl) {
        long l = 0L;
        long l2 = 0L;
        Object[] objectArray = new Object[2];
        objectArray[1] = l2;
        objectArray[0] = ef2;
        return new jf(RenderBridge.A(objectArray), bl);
    }

    
    public jI M(ef ef2) {
        long l = 0L;
        long l2 = 0L;
        Object[] objectArray = new Object[2];
        objectArray[1] = l2;
        objectArray[0] = ef2;
        return new jf(RenderBridge.A(objectArray), false, true);
    }

    
    public void h(n_ n_2, rq rq2, Consumer<So> consumer) {
        Object[] objectArray = new Object[2];
        objectArray[1] = consumer;
        objectArray[0] = n_2;
        VI.q((RenderPipeline)QD.J((gv)n_2), (RenderTarget)RenderBridge.g(rq2), (Consumer)this.l.I(objectArray));
    }

    
    public void X(n_ n_2, FR fR2, Consumer<So> consumer) {
        Object[] objectArray = new Object[2];
        objectArray[1] = consumer;
        objectArray[0] = n_2;
        a.C.k((GpuTextureView)RenderBridge.Z(fR2), (RenderPipeline)QD.J((gv)n_2), (Consumer)this.l.I(objectArray));
    }

    
    public void K(n_ n_2, rq rq2, int n, int n2, Consumer<So> consumer) {
        Object[] objectArray = new Object[2];
        objectArray[1] = consumer;
        objectArray[0] = n_2;
        VI.K((RenderPipeline)QD.J((gv)n_2), (RenderTarget)RenderBridge.g(rq2), (int)n, (int)n2, (Consumer)this.l.I(objectArray));
    }

    
    public void v(n_ n_2, int n, Consumer<B7> consumer, @Nullable Consumer<So> consumer2) {
        long l = 0L;
        long l2 = 0L;
        Object[] objectArray = new Object[6];
        objectArray[5] = consumer2;
        objectArray[4] = consumer;
        objectArray[3] = n;
        objectArray[2] = l2;
        objectArray[1] = n_2;
        objectArray[0] = null;
        this.B(objectArray);
    }

    
    public void U(DV dV, n_ n_2, int n, Consumer<B7> consumer, @Nullable Consumer<So> consumer2) {
        long l = 0L;
        long l2 = 0L;
        Object[] objectArray = new Object[6];
        objectArray[5] = consumer2;
        objectArray[4] = consumer;
        objectArray[3] = n;
        objectArray[2] = l2;
        objectArray[1] = n_2;
        objectArray[0] = dV;
        this.B(objectArray);
    }

    
    public void b(n_ n_2, int n, Consumer<ByteBuffer> consumer, String string, Consumer<So> consumer2) {
        long l = 0L;
        long l2 = 0L;
        RenderPipeline renderPipeline = QD.J((gv)n_2);
        int n2 = renderPipeline.getVertexFormatBindings()[0].getVertexSize();
        Gg gg = xE.V((int)(n2 * n), (int)n2, (String)string, consumer);
        Object[] objectArray = new Object[3];
        objectArray[2] = consumer2;
        objectArray[1] = l2;
        objectArray[0] = n_2;
        Object[] objectArray2 = new Object[4];
        objectArray2[3] = this.n(objectArray);
        objectArray2[2] = n;
        objectArray2[1] = gg;
        objectArray2[0] = renderPipeline;
        a.C.z((C0J)((Ij)this.e.K(this.M())).t(objectArray2));
    }

    
    public Oy i(dz dz2, int n, Consumer<ByteBuffer> consumer, String string) {
        int n2 = dz2.F();
        return new SR(xE.V((int)Math.multiplyExact(n, n2), (int)n2, (String)string, consumer), n2, n);
    }

    
    public void c(gv gv2, CPq cPq, Oy oy, g8 g82, Consumer<So> consumer) {
        long l = 0L;
        long l2 = 0L;
        R6 r6 = C0X.X((CPq)cPq);
        SR sR = (SR)oy;
        Object[] objectArray = new Object[3];
        objectArray[2] = consumer;
        objectArray[1] = l2;
        objectArray[0] = gv2;
        a.C.M((RenderPipeline)QD.J((gv)gv2), (Gg)r6.cG(), (GpuBuffer)r6.eJ(), (IndexType)r6.Ee(), (int)r6.z2(), (Gg)sR.Hu(), (int)sR.K(), (Matrix4f)ZN.h((g8)g82), (Consumer)this.n(objectArray));
    }

    
    public void n(n_ n_2, ByteBuffer byteBuffer, int n, int n2, String string, Consumer<So> consumer) {
        long l = 0L;
        long l2 = 0L;
        Object[] objectArray = new Object[3];
        objectArray[2] = consumer;
        objectArray[1] = l2;
        objectArray[0] = n_2;
        a.C.X((RenderPipeline)QD.J((gv)n_2), (Gg)xE.N((ByteBuffer)byteBuffer, (int)n, (String)string), (int)n2, (Consumer)this.n(objectArray));
    }

    
    public List<String> F() {
        RenderBridge la;
        block4: {
            block5: {
                long l = 0L;
                CallSite callSite = RenderBridge.c("\u00cf", (long)-6608833031302443093L, (long)l);
                try {
                    try {
                        la = this;
                        if (callSite != false) break block4;
                        if (la.F != null) break block5;
                    }
                    catch (UnsupportedOperationException unsupportedOperationException) {
                        throw RenderBridge.c("\u00cf", (Object)unsupportedOperationException, (long)-6608785055886894390L, (long)l);
                    }
                    this.F = List.of(QD.p());
                }
                catch (UnsupportedOperationException unsupportedOperationException) {
                    throw RenderBridge.c("\u00cf", (Object)unsupportedOperationException, (long)-6608785055886894390L, (long)l);
                }
            }
            la = this;
        }
        return la.F;
    }

    
    public CEq w() {
        throw new UnsupportedOperationException("not recovered");
    }

    
    public @Nullable yZ c(String string) {
        Identifier identifier;
        Object object = OfflineImageState.gameResource((String)string);
        if (object != null) {
            return (yZ)object;
        }
        try {
            identifier = Identifier.parse((String)string);
        }
        catch (RuntimeException runtimeException) {
            return null;
        }
        return RenderBridge.a(Minecraft.getInstance().getTextureManager().getTexture(identifier));
    }

    
    public yZ E() {
        return RenderBridge.a(Minecraft.getInstance().getTextureManager().getTexture(MissingTextureAtlasSprite.getLocation()));
    }

    
    public yZ n(String string) {
        return RenderBridge.a(Jt.d((String)string));
    }

    
    public yZ y(String string, int n, int n2) {
        R3 r3 = Jt.q((String)string, (int)n, (int)n2);
        r3.I(Dq.G());
        return RenderBridge.a((AbstractTexture)r3);
    }

    
    public void f(rq rq2, rq rq3) {
        RenderTarget renderTarget = RenderBridge.g(rq2);
        ve.U((GpuTexture)renderTarget.getColorTexture(), (GpuTexture)RenderBridge.g(rq3).getColorTexture(), (int)0, (int)0, (int)0, (int)0, (int)0, (int)renderTarget.width, (int)renderTarget.height);
    }

    
    public void A(rq rq2, Runnable runnable) {
        Py.t((RenderTarget)RenderBridge.g(rq2), (Runnable)runnable);
    }

    
    public boolean O(rq rq2, Runnable runnable) {
        return a.C.v((RenderTarget)RenderBridge.g(rq2), (Runnable)runnable);
    }

    
    public void C(Runnable runnable) {
        CF.P((Runnable)runnable);
    }

    
    public boolean t() {
        return RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
    }

    
    public boolean g() {
        return true;
    }

    
    public double P() {
        return GLFW.glfwGetTime();
    }

    
    public long M() {
        return a.C.W();
    }

    
    public W1 l() {
        return this.C;
    }

    
    private void B(Object @Nullable [] local1_1) {
        block48: {
            block47: {
                block45: {
                    block35: {
                        block39: {
                            block38: {
                                block37: {
                                    block36: {
                                        block34: {
                                            local5_2 = (DV)local1_1[0];
                                            local8_3 = (Consumer)local1_1[5];
                                            local2_4 = (n_)local1_1[1];
                                            local3_5 = (Integer)local1_1[3];
                                            local6_6 = (Long)local1_1[2];
                                            local9_7 = 0L;
                                            local12_8 = QD.J((gv)local2_4);
                                            local13_9 = local12_8.getVertexFormatBindings()[0];
                                            local14_10 = s9.B((int)(local13_9.getVertexSize() * local3_5));
                                            local11_11 = RenderBridge.c("\u00cf", (long)8697090774065259899L, (long)local6_6);
                                            local15_12 = new BufferBuilder(local14_10.j(), local12_8.getPrimitiveTopology(), local13_9);
                                            local16_14 = this.s.J;
                                            try {
                                                ((Consumer)local1_1[4]).accept(this.s.T(new Object[]{local15_12}));
                                            }
                                            finally {
                                                this.s.J = local16_14;
                                            }
                                            local17_17 = local15_12.build();
                                            v0 = local17_17;
                                            if (-1044743064924118554L >= local6_6 || local11_11 == false) break block34;
                                            if (v0 != null) break block35;
                                            v0 = local17_17;
                                        }
                                        try {
                                            if (local11_11 == false) break block36;
                                            if (v0 == null) break block37;
                                        }
                                        catch (Throwable v1) {
                                            throw RenderBridge.c("\u00cf", (Object)v1, (long)8697169285995382320L, (long)local6_6);
                                        }
                                        v0 = local17_17;
                                    }
                                    v0.close();
                                }
                                try {
                                    v2 = local14_10;
                                    if (local11_11 == false) break block38;
                                    if (v2 == null) break block39;
                                }
                                catch (Throwable v3) {
                                    throw RenderBridge.c("\u00cf", (Object)v3, (long)8697169285995382320L, (long)local6_6);
                                }
                                v2 = local14_10;
                            }
                            v2.close();
                        }
                        return;
                    }
                    try {
                        block44: {
                            block43: {
                                block42: {
                                    block50: {
                                        block41: {
                                            block40: {
                                                try {
                                                    if (local8_3 != null) break block40;
                                                    v4 = null;
                                                    break block41;
                                                }
                                                catch (Throwable v5) {
                                                    throw RenderBridge.c("\u00cf", (Object)v5, (long)8697169285995382320L, (long)local6_6);
                                                }
                                            }
                                            v6 = new Object[3];
                                            v6[2] = local8_3;
                                            v6[1] = local9_7;
                                            v6[0] = local2_4;
                                            v4 = this.n(v6);
                                        }
                                        local18_18 = v4;
                                        v7 = local5_2;
                                        if (local11_11 == false) break block42;
                                        if (v7 == null) break block50;
                                        catch (Throwable v8) {
                                            throw RenderBridge.c("\u00cf", (Object)v8, (long)8697169285995382320L, (long)local6_6);
                                        }
                                    }
                                    try {
                                        block51: {
                                            a.C.N((RenderPipeline)local12_8, (MeshData)local17_17, local18_18);
                                            if (local6_6 <= 1L || local11_11 != false) break block43;
                                            break block51;
                                            catch (Throwable v9) {
                                                throw RenderBridge.c("\u00cf", (Object)v9, (long)8697169285995382320L, (long)local6_6);
                                            }
                                        }
                                        v7 = local5_2;
                                    }
                                    catch (Throwable v10) {
                                        throw RenderBridge.c("\u00cf", (Object)v10, (long)8697169285995382320L, (long)local6_6);
                                    }
                                }
                                a.C.a((DV)v7, (RenderPipeline)local12_8, (MeshData)local17_17, local18_18);
                                {
                                    catch (Throwable local18_19) {
                                        block46: {
                                            try {
                                                if (local11_11 == false || local17_17 == null) break block46;
                                            }
                                            catch (Throwable v11) {
                                                throw RenderBridge.c("\u00cf", (Object)v11, (long)8697169285995382320L, (long)local6_6);
                                            }
                                            try {
                                                local17_17.close();
                                            }
                                            catch (Throwable local19_20) {
                                                local18_19.addSuppressed(local19_20);
                                            }
                                        }
                                        throw local18_19;
                                    }
                                }
                            }
                            try {
                                v12 = local17_17;
                                if (local11_11 == false) break block44;
                                if (v12 == null) break block45;
                            }
                            catch (Throwable v13) {
                                throw RenderBridge.c("\u00cf", (Object)v13, (long)8697169285995382320L, (long)local6_6);
                            }
                            v12 = local17_17;
                        }
                        v12.close();
                    }
                    catch (Throwable local15_13) {
                        block49: {
                            try {
                                if (local11_11 == false || local14_10 == null) break block49;
                            }
                            catch (Throwable v14) {
                                throw RenderBridge.c("\u00cf", (Object)v14, (long)8697169285995382320L, (long)local6_6);
                            }
                            try {
                                local14_10.close();
                            }
                            catch (Throwable local16_15) {
                                local15_13.addSuppressed(local16_15);
                            }
                        }
                        throw local15_13;
                    }
                }
                try {
                    v15 = local14_10;
                    if (local11_11 == false) break block47;
                    if (v15 == null) break block48;
                }
                catch (Throwable v16) {
                    throw RenderBridge.c("\u00cf", (Object)v16, (long)8697169285995382320L, (long)local6_6);
                }
                v15 = local14_10;
            }
            v15.close();
        }
    }

    
    private Consumer n(Object[] objectArray) {
        dv dv2;
        Consumer consumer;
        block6: {
            gv gv2;
            block4: {
                gv gv3;
                block5: {
                    long l = (Long)objectArray[1];
                    consumer = (Consumer)objectArray[2];
                    gv3 = (gv)objectArray[0];
                    l = 0L;
                    CallSite callSite = RenderBridge.c("\u00cf", (long)1339141124473764214L, (long)l);
                    try {
                        try {
                            gv2 = gv3;
                            if (callSite != false) break block4;
                            if (gv2.s() != null) break block5;
                        }
                        catch (UnsupportedOperationException unsupportedOperationException) {
                            throw RenderBridge.c("\u00cf", (Object)unsupportedOperationException, (long)1339189356544011287L, (long)l);
                        }
                        dv2 = null;
                        break block6;
                    }
                    catch (UnsupportedOperationException unsupportedOperationException) {
                        throw RenderBridge.c("\u00cf", (Object)unsupportedOperationException, (long)1339189356544011287L, (long)l);
                    }
                }
                gv2 = gv3;
            }
            dv2 = FL.R((RX)gv2.s());
        }
        dv dv3 = dv2;
        Object[] objectArray2 = new Object[2];
        objectArray2[1] = consumer;
        objectArray2[0] = dv3;
        return ((yS)this.K.K(this.M())).l(objectArray2);
    }

    
    private static GpuFormat A(Object[] var0) {
        throw new UnsupportedOperationException("not recovered");
    }

    
    private static GpuSampler S(Object[] var0) {
        throw new UnsupportedOperationException("not recovered");
    }

}
