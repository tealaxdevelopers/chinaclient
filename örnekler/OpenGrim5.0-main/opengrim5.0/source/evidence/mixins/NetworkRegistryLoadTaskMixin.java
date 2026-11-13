 

















package grim.mixins;

import a.s7;
import com.mojang.serialization.Lifecycle;
import grim.mixin.Mixin;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.server.packs.resources.ResourceProvider;

@Mixin(target = "net.minecraft.resources.NetworkRegistryLoadTask")
public abstract class NetworkRegistryLoadTaskMixin<T>
extends RegistryLoadTask<T> {
    
    
    private void recovered$init(RegistryDataLoader.RegistryData<T> registryData, Lifecycle lifecycle, Map<ResourceKey<?>, Exception> map, Map<ResourceKey<? extends Registry<?>>, RegistryDataLoader.NetworkedRegistryData> map2, ResourceProvider resourceProvider) {
        
        this.entries = map2;
        this.knownDataSource = resourceProvider;
        CancellableEvent event = new CancellableEvent(false);
        s7.Z(map);
        if (event.isCancelled()) {
            return;
        }
    }

}
