 














package grim.gui;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class HUDGroupContainerNode<M> {

     
    private gM U;

     
    private final PC<?> w;

     
    private final jR B;

     
    private final jU<HUDElementInstance> Q;

     
    private final List<HUDElementInstance> b;

     
    private long P;
    private boolean D;
    private boolean z;
    private long d;
    private boolean a;
    private boolean q;
    private boolean L;
    private int T;

    private HUDGroupContainerNode(HUDSceneLayoutManager r5, gM gM2, PC pC, long l, jR jR2) {
        this.U = gM2;
        this.w = pC;
        this.B = jR2;
        this.Q = new jU<HUDElementInstance>();
        this.b = new java.util.ArrayList<HUDElementInstance>();
    }

     
    public void w(gM model) {
        this.U = model;
    }

     
    public @Nullable Jl Z(LowLevelUIRender oB) {
        return null;
    }

     
    public @Nullable M H(@Nullable LowLevelUIRender oB) {
        return null;
    }

     
    public boolean f() {
        return this.z;
    }

     
    public int U() {
        return this.T;
    }

    public boolean v() {
        return this.D;
    }

    public void b(boolean bl) {
        this.D = bl;
    }

    public int f2() {
        return this.T;
    }

    public void J(int n) {
        this.T = n;
    }

     
    public float L() {
        return (float)this.d;
    }

    public void S(float local1_1) {
        this.d = (long)local1_1;
    }

     
    public float i() {
        return (float)this.P;
    }

    public void y(float local1_1) {
        this.P = (long)local1_1;
    }

    public boolean F() {
        return this.a;
    }

    public void U(boolean bl) {
        this.a = bl;
    }

    public boolean V() {
        return this.q;
    }

    public void s(boolean bl) {
        this.q = bl;
    }

    public void M(@Nullable I6 i6) {
    }

    public boolean o2() {
        return this.L;
    }

    public void j(boolean n) {
        this.L = n;
    }

    public void Z(long l) {
        this.d = l;
    }

    public M V(long local1_1, double local3_2, double local5_3, double local7_4) {
        return null;
    }

     
    public void o() {
    }

     
    public void P() {
        for (HUDElementInstance element : this.b) {
            element.attach();
        }
    }

    private HUDElementInstance L(Object[] objectArray) {
        return null;
    }

    private void l(Object[] objectArray) {
    }

    private void v(Object[] local1_1) {
    }

    private void o(Object[] objectArray) {
    }

    private jR e(Object[] objectArray) {
        return this.B;
    }
}

 




