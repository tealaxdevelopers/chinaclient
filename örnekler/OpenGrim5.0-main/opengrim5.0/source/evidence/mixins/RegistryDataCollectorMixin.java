 

















package grim.mixins;

import a.s7;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import grim.mixin.Mixin;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import net.fabricmc.fabric.impl.registry.sync.DynamicRegistriesImpl;
import net.fabricmc.fabric.mixin.registry.sync.client.RegistryDataCollectorContentsCollectorAccessor;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.tags.TagLoader;
import net.minecraft.tags.TagNetworkSerialization;
import net.minecraft.util.Util;

@Mixin(target = "net.minecraft.client.multiplayer.RegistryDataCollector")
public abstract class RegistryDataCollectorMixin {
    
    
    
    private List wrapSkipEmptyRegistries(Operation operation, ResourceProvider resourceProvider, RegistryDataCollectorContentsCollectorAccessor registryDataCollectorContentsCollectorAccessor, boolean bl) {
        Map map = registryDataCollectorContentsCollectorAccessor.getElements();
        ArrayList<RegistryDataLoader.RegistryData> arrayList = new ArrayList<RegistryDataLoader.RegistryData>((Collection)operation.call(new Object[0]));
        arrayList.removeIf(registryData -> DynamicRegistriesImpl.SKIP_EMPTY_SYNC_REGISTRIES.contains(registryData.key()) && !map.containsKey(registryData.key()));
        return arrayList;
    }

    
    
    public RegistryAccess.Frozen collectGameRegistries(ResourceProvider resourceProvider, RegistryAccess.Frozen frozen, boolean bl) {
        RegistryAccess.Frozen frozen2;
        if (this.contentsCollector != null) {
            frozen2 = this.loadNewElementsAndTags(resourceProvider, this.contentsCollector, bl);
        } else {
            if (this.tagCollector != null) {
                RegistryDataCollector.loadOnlyTags(this.tagCollector, frozen, !bl);
            }
            frozen2 = frozen;
        }
        RegistryAccess.Frozen frozen3 = frozen2.freeze();
        boolean bl2 = !bl;
        RegistryAccess.Frozen frozen4 = frozen3;
        s7.o((RegistryAccess.Frozen)frozen4, (boolean)bl2);
        return frozen3;
    }

    
    private RegistryAccess loadNewElementsAndTags(ResourceProvider resourceProvider, ContentsCollector contentsCollector, boolean bl) {
        RegistryAccess.Frozen frozen;
        LayeredRegistryAccess layeredRegistryAccess = ClientRegistryLayer.createRegistryAccess();
        RegistryAccess.Frozen frozen2 = layeredRegistryAccess.getAccessForLoading((Object)ClientRegistryLayer.REMOTE);
        HashMap hashMap = new HashMap();
        contentsCollector.elements.forEach((resourceKey, list) -> hashMap.put((ResourceKey<? extends Registry<?>>)resourceKey, new RegistryDataLoader.NetworkedRegistryData(list, TagNetworkSerialization.NetworkPayload.EMPTY)));
        ArrayList arrayList = new ArrayList();
        if (this.tagCollector != null) {
            this.tagCollector.forEach((resourceKey2, networkPayload) -> {
                if (networkPayload.isEmpty()) {
                    return;
                }
                if (RegistrySynchronization.isNetworkable((ResourceKey)resourceKey2)) {
                    hashMap.compute((ResourceKey<? extends Registry<?>>)resourceKey2, (resourceKey, networkedRegistryData) -> {
                        List list = networkedRegistryData != null ? networkedRegistryData.elements() : List.of();
                        return new RegistryDataLoader.NetworkedRegistryData(list, networkPayload);
                    });
                } else if (!bl) {
                    arrayList.add(RegistryDataCollector.resolveRegistryTags(frozen2, resourceKey2, networkPayload));
                }
            });
        }
        List list2 = TagLoader.buildUpdatedLookups((RegistryAccess.Frozen)frozen2, arrayList);
        try {
            long l = Util.getMillis();
            frozen = RegistryDataLoader.load(hashMap, resourceProvider, list2, this.wrapSkipEmptyRegistries(objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)0, (String)"[]");
                return RegistryDataLoader.SYNCHRONIZED_REGISTRIES;
            }, resourceProvider, (RegistryDataCollectorContentsCollectorAccessor)contentsCollector, bl), (Executor)Util.backgroundExecutor()).join();
            long l2 = Util.getMillis();
            LOGGER.debug("Loading network data took {} ms", (Object)(l2 - l));
        }
        catch (Exception exception) {
            CrashReport crashReport = CrashReport.forThrowable((Throwable)exception, (String)"Network Registry Load");
            RegistryDataCollector.addCrashDetails(crashReport, hashMap, arrayList);
            throw new ReportedException(crashReport);
        }
        RegistryAccess.Frozen frozen3 = layeredRegistryAccess.replaceFrom((Object)ClientRegistryLayer.REMOTE, new RegistryAccess.Frozen[]{frozen}).compositeAccess();
        arrayList.forEach(Registry.PendingTags::apply);
        return frozen3;
    }

}
