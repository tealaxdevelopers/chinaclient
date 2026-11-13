 

















package grim.mixins;

import grim.mixin.Mixin;
import grim.modules.client.Protect;
import net.minecraft.network.chat.Style;

@Mixin(target = "net.minecraft.util.StringDecomposer")
public abstract class StringDecomposerMixin {
    
    
    public static boolean iterateFormatted(String string, Style style, FormattedCharSink formattedCharSink) {
        String string2;
        FormattedCharSink formattedCharSink2 = formattedCharSink;
        Style style2 = style;
        int n = 0;
        String string3 = string;
        if (string3 == null || string3.isBlank()) {
            string2 = string3;
        } else {
            Protect xx2 = (Protect)GrimBridge.H(Protect.class);
            if (xx2 == null) {
                string2 = string3;
            } else {
                string3 = xx2.o(string3);
                string2 = string3 = xx2.R(string3);
            }
        }
        return StringDecomposer.iterateFormatted(string2, n, style2, formattedCharSink2);
    }

}
