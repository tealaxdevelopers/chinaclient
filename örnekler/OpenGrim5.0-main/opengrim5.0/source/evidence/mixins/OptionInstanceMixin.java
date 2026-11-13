 

















package grim.mixins;

import grim.mixin.Mixin;
import java.util.Objects;
import net.minecraft.client.Minecraft;

@Mixin(target = "net.minecraft.client.OptionInstance")
public abstract class OptionInstanceMixin<T> {
    
    
    public void set(T t) {
        CancellableEvent event = new CancellableEvent(true);
        if (!Minecraft.getInstance().isRunning()) {
            this.value = t;
        } else if (!Objects.equals(this.value, t)) {
            this.value = t;
            this.onValueUpdate.valueChanged(t);
        }
        event.setCancelled(true);
        if (event.isCancelled()) {
            return;
        }
        Object object = this.values.validateValue(t).orElseGet(() -> {
            LOGGER.error("Illegal option value {} for {}", t, (Object)this.caption.getString());
            return this.initialValue;
        });
        if (!Minecraft.getInstance().isRunning()) {
            this.value = object;
            return;
        }
        if (!Objects.equals(this.value, object)) {
            this.value = object;
            this.onValueUpdate.valueChanged(object);
        }
    }

}
