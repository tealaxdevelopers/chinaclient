 
















package net.minecraft.resources;

import a.s7;
import com.mojang.serialization.Lifecycle;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.ConcurrentHolderGetter;
import net.minecraft.tags.TagKey;

public abstract class RegistryLoadTask<T> {
    private final Object registryWriteLock = new Object();
    protected final RegistryDataLoader.RegistryData<T> data;
    public final WritableRegistry<T> registry;
    protected final ConcurrentHolderGetter<T> concurrentRegistrationGetter;
    protected final Map<ResourceKey<?>, Exception> loadingErrors;
    private volatile boolean elementsRegistered;

    protected RegistryLoadTask(RegistryDataLoader.RegistryData<T> registryData, Lifecycle lifecycle, Map<ResourceKey<?>, Exception> map) {
        this.data = registryData;
        this.registry = new MappedRegistry(registryData.key(), lifecycle);
        this.loadingErrors = map;
        this.concurrentRegistrationGetter = new ConcurrentHolderGetter(this.registryWriteLock, this.registry.createRegistrationLookup());
    }

    public abstract CompletableFuture<?> load(RegistryOps.RegistryInfoLookup var1, Executor var2);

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

    public RegistryOps.RegistryInfo<?> createRegistryInfo() {
        return new RegistryOps.RegistryInfo(this.registry, this.concurrentRegistrationGetter, this.registry.registryLifecycle());
    }

    protected ResourceKey<? extends Registry<T>> registryKey() {
        return this.registry.key();
    }

    protected void registerElements(Stream<PendingRegistration<T>> stream) {
        Object object = this.registryWriteLock;
        synchronized (object) {
            stream.forEach(pendingRegistration -> pendingRegistration.value.ifLeft(object -> this.registry.register(pendingRegistration.key, object, pendingRegistration.registrationInfo)).ifRight(exception -> this.loadingErrors.put(pendingRegistration.key, (Exception)exception)));
            this.elementsRegistered = true;
        }
    }

    protected void registerTags(Map<TagKey<T>, List<Holder<T>>> map) {
        Object object = this.registryWriteLock;
        synchronized (object) {
            this.registry.bindTags(map);
        }
    }

    protected Registry<T> readOnlyRegistry() {
        if (!this.elementsRegistered) {
            throw new IllegalStateException("Elements not registered");
        }
        return this.registry;
    }

    public Optional<Registry<T>> validateRegistry(Map<ResourceKey<?>, Exception> map) {
        HashMap hashMap = new HashMap();
        this.data.validator().validate(this.registry, hashMap);
        if (hashMap.isEmpty()) {
            return Optional.of(this.registry);
        }
        map.putAll(hashMap);
        return Optional.empty();
    }
}