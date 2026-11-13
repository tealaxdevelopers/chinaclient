 

















package grim.mixins;

import grim.mixin.Mixin;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.Mth;

@Mixin(target = "net.minecraft.client.gui.Font")
public abstract class FontMixin {
    
    
    public int width(FormattedText formattedText) {
        FormattedText formattedText2 = formattedText;
        formattedText = HookBridge.a(formattedText2);
        return Mth.ceil((float)this.splitter.stringWidth(formattedText));
    }

}
