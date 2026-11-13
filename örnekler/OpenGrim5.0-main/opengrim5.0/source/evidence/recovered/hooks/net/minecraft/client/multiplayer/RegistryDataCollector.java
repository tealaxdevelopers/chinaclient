 
















package net.minecraft.client.multiplayer;

import a.s7;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import net.fabricmc.fabric.impl.registry.sync.DynamicRegistriesImpl;
import net.fabricmc.fabric.mixin.registry.sync.client.RegistryDataCollectorContentsCollectorAccessor;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.tags.TagLoader;
import net.minecraft.tags.TagNetworkSerialization;
import net.minecraft.util.Util;
import org.slf4j.Logger;

public class RegistryDataCollector {
    private static final Logger LOGGER = LogUtils.getLogger();
    private ContentsCollector contentsCollector;
    private TagCollector tagCollector;

    public void appendTags(Map<ResourceKey<? extends Registry<?>>, TagNetworkSerialization.NetworkPayload> map) {
        if (this.tagCollector == null) {
            this.tagCollector = new TagCollector();
        }
        map.forEach((arg_0, arg_1) -> ((TagCollector)this.tagCollector).append(arg_0, arg_1));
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

    public void appendContents(ResourceKey<? extends Registry<?>> resourceKey, List<RegistrySynchronization.PackedRegistryEntry> list) {
        if (this.contentsCollector == null) {
            this.contentsCollector = new ContentsCollector();
        }
        this.contentsCollector.append(resourceKey, list);
    }

    
    private List wrapOperation$zni000$fabric-registry-sync-v0$skipEmptyRegistries(Operation operation, ResourceProvider resourceProvider, RegistryDataCollectorContentsCollectorAccessor registryDataCollectorContentsCollectorAccessor, boolean bl) {
        Map map = registryDataCollectorContentsCollectorAccessor.getElements();
        ArrayList<RegistryDataLoader.RegistryData> arrayList = new ArrayList<RegistryDataLoader.RegistryData>((Collection)operation.call(new Object[0]));
        arrayList.removeIf(registryData -> DynamicRegistriesImpl.SKIP_EMPTY_SYNC_REGISTRIES.contains(registryData.key()) && !map.containsKey(registryData.key()));
        return arrayList;
    }

    private static void addCrashDetails(CrashReport crashReport, Map<ResourceKey<? extends Registry<?>>, RegistryDataLoader.NetworkedRegistryData> map, List<Registry.PendingTags<?>> list) {
        CrashReportCategory crashReportCategory = crashReport.addCategory("Received Elements and Tags");
        crashReportCategory.setDetail("Dynamic Registries", () -> map.entrySet().stream().sorted(Comparator.comparing(entry -> ((ResourceKey)entry.getKey()).identifier())).map(entry -> String.format(Locale.ROOT, "\n\t\t%s: elements=%d tags=%d", ((ResourceKey)entry.getKey()).identifier(), ((RegistryDataLoader.NetworkedRegistryData)entry.getValue()).elements().size(), ((RegistryDataLoader.NetworkedRegistryData)entry.getValue()).tags().size())).collect(Collectors.joining()));
        crashReportCategory.setDetail("Static Registries", () -> list.stream().sorted(Comparator.comparing(pendingTags -> pendingTags.key().identifier())).map(pendingTags -> String.format(Locale.ROOT, "\n\t\t%s: tags=%d", pendingTags.key().identifier(), pendingTags.size())).collect(Collectors.joining()));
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
            frozen = RegistryDataLoader.load(hashMap, resourceProvider, list2, this.wrapOperation$zni000$fabric-registry-sync-v0$skipEmptyRegistries(objectArray -> {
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

    private static <T> Registry.PendingTags<T> resolveRegistryTags(RegistryAccess.Frozen frozen, ResourceKey<? extends Registry<? extends T>> resourceKey, TagNetworkSerialization.NetworkPayload networkPayload) {
        Registry registry = frozen.lookupOrThrow(resourceKey);
        return registry.prepareTagReload(networkPayload.resolve(registry));
    }

    private static void loadOnlyTags(TagCollector tagCollector, RegistryAccess.Frozen frozen, boolean bl) {
        tagCollector.forEach((resourceKey, networkPayload) -> {
            if (bl || RegistrySynchronization.isNetworkable((ResourceKey)resourceKey)) {
                RegistryDataCollector.resolveRegistryTags(frozen, resourceKey, networkPayload).apply();
            }
        });
    }

    private static void updateComponents(RegistryAccess.Frozen frozen, boolean bl) {
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build((HolderLookup.Provider)frozen).forEach(pendingComponents -> {
            if (bl || RegistrySynchronization.isNetworkable((ResourceKey)pendingComponents.key())) {
                pendingComponents.apply();
            }
        });
    }
}
