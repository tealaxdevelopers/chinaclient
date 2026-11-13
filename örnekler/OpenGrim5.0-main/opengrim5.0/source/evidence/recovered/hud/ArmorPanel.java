 



















package a;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class ArmorPanel
extends UI<c7> {

     
    private final List<CJY> B;

     
    private final List<CJY> A;

    public ArmorPanel() {
        super(1012, De.Nk, "ArmorPanel", c7::new);

        this.B = new ArrayList<CJY>(4);
        this.A = new ArrayList<CJY>(4);
    }

    @Override
    protected void c(c7 local1_1, @Nullable z1 local2_2, boolean local3_3) {
        this.B.clear();

        if (local2_2 != null) {
            List<CJY> items = zP.C(local2_2).A();

            
            for (int i = items.size() - 1; i >= 0; --i) {
                int index = items.size() - 1 - i;

                CJY cached = index < this.A.size() ? this.A.get(index) : null;
                CJY row = cached == null
                        ? CJY.W(index, items.get(i), 0.0f)
                        : cached.H(items.get(i), 0.0f);

                if (cached == null) {
                    this.A.add(row);
                } else {
                    this.A.set(index, row);
                }

                if (!row.it()) {
                    this.B.add(row);
                }
            }
        }

        local1_1.c.N(this.B, CJY::AR);

        
        
        local1_1.J(!this.B.isEmpty() || local3_3);
    }
}

 




