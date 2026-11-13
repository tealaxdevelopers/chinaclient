 

















package grim.mixins;

import a.s7;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import grim.mixin.Mixin;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.event.registry.DynamicRegistrySetupCallback;
import net.fabricmc.fabric.api.event.registry.DynamicRegistryView;
import net.fabricmc.fabric.impl.registry.sync.DynamicRegistryViewImpl;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.packs.resources.ResourceManager;

@Mixin(target = "net.minecraft.resources.RegistryDataLoader")
public abstract class RegistryDataLoaderMixin {
    
    
    
    private static Supplier modifySupplyAsync(Supplier supplier) {
        boolean bl = IS_SERVER.orElse(false);
        return () -> RegistryDataLoader.md047630$fabric_registry_sync_v0$lambda$supplyAsync$0$2(bl, (Supplier)supplier);
    }

    
    
    private static RegistryOps.RegistryInfoLookup wrapBeforeLoad(List list, List list2, Operation operation) {
        if (((Boolean)IS_SERVER.get()).booleanValue()) {
            IdentityHashMap identityHashMap = new IdentityHashMap(list2.size());
            for (RegistryLoadTask registryLoadTask : list2) {
                identityHashMap.put(registryLoadTask.registry.key(), registryLoadTask.registry);
            }
            ((DynamicRegistrySetupCallback)DynamicRegistrySetupCallback.EVENT.invoker()).onRegistrySetup((DynamicRegistryView)new DynamicRegistryViewImpl(identityHashMap));
        }
        return (RegistryOps.RegistryInfoLookup)operation.call(new Object[]{list, list2});
    }

    
    
    private static Function modifyThenApplyAsync(Function function) {
        boolean bl = (Boolean)IS_SERVER.get();
        return void_ -> (RegistryAccess.Frozen)ScopedValue.where(IS_SERVER, bl).call(() -> (RegistryAccess.Frozen)function.apply(void_));
    }

    
    
    private static CompletableFuture wrapIsServerCall(Object object, List list, List list2, Executor executor, Operation operation) {
        return (CompletableFuture)ScopedValue.where(IS_SERVER, true).call(() -> (CompletableFuture)operation.call(new Object[]{object, list, list2, executor}));
    }

    
    
    private static CompletableFuture<RegistryAccess.Frozen> load(LoaderFactory loaderFactory, List<HolderLookup.RegistryLookup<?>> list, List<RegistryData<?>> list2, Executor executor) {
        Executor executor2 = executor;
        Supplier<CompletableFuture> supplier = () -> {
            ConcurrentHashMap concurrentHashMap = s7.v();
            List list3 = list2.stream().map(registryData -> loaderFactory.create(registryData, concurrentHashMap)).collect(Collectors.toUnmodifiableList());
            Object object = list3;
            Object object2 = list;
            RegistryOps.RegistryInfoLookup registryInfoLookup = RegistryDataLoader.wrapBeforeLoad((List)object2, object, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[java.util.List, java.util.List]");
                return RegistryDataLoader.createContext((List)objectArray[0], (List)objectArray[1]);
            });
            int n = list3.size();
            CompletableFuture[] completableFutureArray = new CompletableFuture[n];
            for (int i = 0; i < n; ++i) {
                completableFutureArray[i] = ((RegistryLoadTask)list3.get(i)).load(registryInfoLookup, executor);
            }
            object = executor;
            object2 = void_ -> {
                List<RegistryLoadTask> list2 = list3.stream().filter(registryLoadTask -> registryLoadTask.freezeRegistry(concurrentHashMap)).toList();
                Map map2 = concurrentHashMap;
                if (!s7.v((Map)map2)) {
                    throw RegistryDataLoader.logErrors(concurrentHashMap);
                }
                List list3 = list2.stream().flatMap(registryLoadTask -> registryLoadTask.validateRegistry(concurrentHashMap).stream()).toList();
                map2 = concurrentHashMap;
                if (!s7.v((Map)map2)) {
                    throw RegistryDataLoader.logErrors(concurrentHashMap);
                }
                return new RegistryAccess.ImmutableRegistryAccess(list3).freeze();
            };
            return CompletableFuture.allOf(completableFutureArray).thenApplyAsync(RegistryDataLoader.modifyThenApplyAsync((Function)object2), (Executor)object);
        };
        return CompletableFuture.supplyAsync(RegistryDataLoader.modifySupplyAsync(supplier), executor2).thenCompose(completableFuture -> completableFuture);
    }

    
    public static CompletableFuture<RegistryAccess.Frozen> load(ResourceManager resourceManager, List<HolderLookup.RegistryLookup<?>> list, List<RegistryData<?>> list2, Executor executor) {
        1 local4_4 = null  ;
        Executor executor2 = executor;
        List<RegistryData<?>> list3 = list2;
        List<HolderLookup.RegistryLookup<?>> list4 = list;
        1 local5_8 = local4_4;
        return RegistryDataLoader.wrapIsServerCall(local5_8, list4, list3, executor2, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)4, (String)"[net.minecraft.resources.RegistryDataLoader$LoaderFactory, java.util.List, java.util.List, java.util.concurrent.Executor]");
            Object[] objectArray2 = objectArray;
            return RegistryDataLoader.load((LoaderFactory)objectArray[0], (List)objectArray2[1], (List)objectArray2[2], (Executor)objectArray2[3]);
        });
    }

}
