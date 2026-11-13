 

















package grim.mixins;

import a.s7;
import grim.mixin.Mixin;
import java.util.Map;
import net.minecraft.core.WritableRegistry;

@Mixin(target = "net.minecraft.resources.RegistryLoadTask")
public abstract class RegistryLoadTaskMixin<T> {
    
    
    public boolean freezeRegistry(Map<ResourceKey<?>, Exception> map) {
        try {
            Object local4_2 = null;
            WritableRegistry<T> writableRegistry = this.registry;
            if (this instanceof NetworkRegistryLoadTask) {
                s7.P(writableRegistry);
            }
            Object[] objectArray = new Object[]{writableRegistry};
            ((WritableRegistry)objectArray[0]).freeze();
            return true;
        }
        catch (Exception exception) {
            map.put(this.registry.key(), exception);
            return false;
        }
    }

}
