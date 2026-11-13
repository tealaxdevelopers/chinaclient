 

















package grim.mixins;

import grim.mixin.Mixin;
import net.minecraft.locale.Language;
import net.minecraft.util.FormattedCharSequence;

@Mixin(target = "net.minecraft.network.chat.MutableComponent")
public abstract class MutableComponentMixin {
    
    
    public FormattedCharSequence getVisualOrderText() {
        CancellableEvent event = new CancellableEvent(true);
        Component component = this;
        FormattedText formattedText = HookBridge.a((FormattedText)component);
        if (formattedText != component) {
            event.setReturnValue((Object)Language.getInstance().getVisualOrder(formattedText));
        }
        if (event.isCancelled()) {
            return (FormattedCharSequence)event.getReturnValue();
        }
        Language language = Language.getInstance();
        if (this.decomposedWith != language) {
            this.visualOrderText = language.getVisualOrder((FormattedText)this);
            this.decomposedWith = language;
        }
        return this.visualOrderText;
    }

}
