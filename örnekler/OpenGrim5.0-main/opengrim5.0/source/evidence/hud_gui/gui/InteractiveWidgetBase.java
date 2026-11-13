 














package grim.gui;
public abstract class InteractiveWidgetBase {

     
    final GUIWidgetTreeRoot g;

     
    private final BaseGUILayoutWidget[] m;

     
    private final long[] z;

     
    private long H;

     
    private boolean P;

     
    private static int[] G;

     
    abstract void g();

     
    final void a(Object[] objectArray) {
        long revision = (Long)objectArray[0];
        if (revision == this.H) {
            return;
        }
        this.H = revision;
        this.g();
    }

     
    final boolean o(Object[] objectArray) {
        this.P = true;
        this.z[0] = System.nanoTime();
        return true;
    }

     
    final void e(Object[] objectArray) {
        this.P = false;
        this.z[1] = System.nanoTime();
    }

     
    final boolean i(Object[] objectArray) {
        return true;
    }

     
    final boolean f(Object[] objectArray) {
        this.P = false;
        return false;
    }

     
    final boolean w(Object[] objectArray) {
        return false;
    }

     
    final void Y(Object[] objectArray) {
        this.z[2] = System.nanoTime();
    }

     
    final boolean t(Object[] objectArray) {
        return this.P;
    }

    public static void E(int[] nArray) {
        G = nArray;
    }

    public static int[] z() {
        return G;
    }
}

 




