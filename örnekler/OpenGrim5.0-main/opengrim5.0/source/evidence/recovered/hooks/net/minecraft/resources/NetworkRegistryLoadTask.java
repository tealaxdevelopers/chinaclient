 
















package net.minecraft.resources;

import a.s7;
import b.b;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.tags.TagLoader;
import net.minecraft.tags.TagNetworkSerialization;
import net.minecraft.util.Util;

public class NetworkRegistryLoadTask<T>
extends RegistryLoadTask<T> {
    private static final RegistrationInfo NETWORK_REGISTRATION_INFO = new RegistrationInfo(Optional.empty(), Lifecycle.experimental());
    private final Map<ResourceKey<? extends Registry<?>>, RegistryDataLoader.NetworkedRegistryData> entries;
    private final ResourceProvider knownDataSource;

    public NetworkRegistryLoadTask(RegistryDataLoader.RegistryData<T> registryData, Lifecycle lifecycle, Map<ResourceKey<?>, Exception> map, Map<ResourceKey<? extends Registry<?>>, RegistryDataLoader.NetworkedRegistryData> map2, ResourceProvider resourceProvider) {
        super(registryData, lifecycle, map);
        this.entries = map2;
        this.knownDataSource = resourceProvider;
        b b2 = new b(false);
        s7.Z(map);
        if (b2.a()) {
            return;
        }
    }

    @Override
    public CompletableFuture<?> load(RegistryOps.RegistryInfoLookup registryInfoLookup, Executor executor) {
        RegistryDataLoader.NetworkedRegistryData networkedRegistryData = this.entries.get(this.registryKey());
        if (networkedRegistryData == null) {
            return CompletableFuture.completedFuture(null);
        }
        RegistryOps registryOps = RegistryOps.create((DynamicOps)NbtOps.INSTANCE, (RegistryOps.RegistryInfoLookup)registryInfoLookup);
        RegistryOps registryOps2 = RegistryOps.create((DynamicOps)JsonOps.INSTANCE, (RegistryOps.RegistryInfoLookup)registryInfoLookup);
        FileToIdConverter fileToIdConverter = FileToIdConverter.registry(this.registryKey());
        ArrayList<CompletableFuture<RegistryLoadTask.PendingRegistration>> arrayList = new ArrayList<CompletableFuture<RegistryLoadTask.PendingRegistration>>(networkedRegistryData.elements().size());
        for (RegistrySynchronization.PackedRegistryEntry packedRegistryEntry : networkedRegistryData.elements()) {
            ResourceKey resourceKey = ResourceKey.create(this.registryKey(), (Identifier)packedRegistryEntry.id());
            Optional optional = packedRegistryEntry.data();
            if (optional.isPresent()) {
                arrayList.add(CompletableFuture.supplyAsync(() -> new RegistryLoadTask.PendingRegistration(resourceKey, RegistryLoadTask.PendingRegistration.loadFromNetwork(this.data.elementCodec(), (RegistryOps<Tag>)registryOps, resourceKey, (Tag)optional.get()), NETWORK_REGISTRATION_INFO), executor));
                continue;
            }
            arrayList.add(CompletableFuture.supplyAsync(() -> new RegistryLoadTask.PendingRegistration(resourceKey, RegistryLoadTask.PendingRegistration.findAndLoadFromResource(this.data.elementCodec(), (RegistryOps<JsonElement>)registryOps2, resourceKey, fileToIdConverter, this.knownDataSource), NETWORK_REGISTRATION_INFO), executor));
        }
        return Util.sequence(arrayList).thenAcceptAsync(list -> {
            this.registerElements(list.stream());
            Map map = TagLoader.loadTagsFromNetwork((TagNetworkSerialization.NetworkPayload)networkedRegistryData.tags(), this.readOnlyRegistry());
            this.registerTags(map);
        }, executor);
    }
}
