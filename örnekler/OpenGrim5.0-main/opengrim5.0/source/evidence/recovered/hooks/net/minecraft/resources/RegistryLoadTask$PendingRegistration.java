 
















package net.minecraft.resources;

import a.s7;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import java.io.BufferedReader;
import java.io.Reader;
import java.util.Locale;
import net.fabricmc.fabric.impl.resource.conditions.ResourceConditionsImpl;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.nbt.Tag;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.util.StrictJsonParser;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public record RegistryLoadTask$PendingRegistration<T>(ResourceKey<T> key, Either<T, Exception> value, RegistrationInfo registrationInfo) {
    public static <T> Either<T, Exception> findAndLoadFromResource(Decoder<T> decoder, RegistryOps<JsonElement> registryOps, ResourceKey<T> resourceKey, FileToIdConverter fileToIdConverter, ResourceProvider resourceProvider) {
        Identifier identifier = fileToIdConverter.idToFile(resourceKey.identifier());
        return resourceProvider.getResource(identifier).map(resource -> RegistryLoadTask$PendingRegistration.loadFromResource(decoder, registryOps, resourceKey, resource)).orElseGet(() -> Either.right((Object)new IllegalStateException(String.format(Locale.ROOT, "Failed to find resource %s for element %s", identifier, resourceKey.identifier()))));
    }

    public static <T> Either<T, Exception> loadFromNetwork(Decoder<T> decoder, RegistryOps<Tag> registryOps, ResourceKey<T> resourceKey, Tag tag) {
        Either either;
        try {
            DataResult dataResult = decoder.parse(registryOps, (Object)tag);
            either = Either.left((Object)dataResult.getOrThrow());
        }
        catch (Exception exception) {
            Either either2 = Either.right((Object)new IllegalStateException(String.format(Locale.ROOT, "Failed to parse value %s for key %s from server", tag, resourceKey.identifier()), exception));
            return s7.S((Either)either2, decoder, registryOps, resourceKey, (Tag)tag);
        }
        return s7.S((Either)either, decoder, registryOps, resourceKey, (Tag)tag);
    }

    public static <T> Either<T, Exception> loadFromResource(Decoder<T> decoder, RegistryOps<JsonElement> registryOps, ResourceKey<T> resourceKey, Resource resource) {
        Either either;
        block9: {
            BufferedReader bufferedReader = resource.openAsReader();
            try {
                JsonElement jsonElement = StrictJsonParser.parse((Reader)bufferedReader);
                CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("loadFromResource", true);
                RegistryLoadTask$PendingRegistration.handler$bbh000$fabric-resource-conditions-api-v1$loadFromResource(decoder, registryOps, resourceKey, resource, callbackInfoReturnable, jsonElement);
                if (callbackInfoReturnable.isCancelled()) {
                    return (Either)callbackInfoReturnable.getReturnValue();
                }
                either = Either.left((Object)decoder.parse(registryOps, (Object)jsonElement).getOrThrow());
                if (bufferedReader == null) break block9;
            }
            catch (Throwable throwable) {
                try {
                    if (bufferedReader != null) {
                        try {
                            ((Reader)bufferedReader).close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (Exception exception) {
                    return Either.right((Object)new IllegalStateException(String.format(Locale.ROOT, "Failed to parse %s from pack %s", resourceKey.identifier(), resource.sourcePackId()), exception));
                }
            }
            ((Reader)bufferedReader).close();
        }
        return either;
    }

    
    private static void handler$bbh000$fabric-resource-conditions-api-v1$loadFromResource(Decoder decoder, RegistryOps registryOps, ResourceKey resourceKey, Resource resource, CallbackInfoReturnable callbackInfoReturnable, JsonElement jsonElement) {
        if (jsonElement.isJsonObject() && !ResourceConditionsImpl.applyResourceConditions((JsonObject)jsonElement.getAsJsonObject(), (String)resourceKey.registry().toString(), (Identifier)resourceKey.identifier(), (RegistryOps.RegistryInfoLookup)registryOps.lookupProvider)) {
            callbackInfoReturnable.setReturnValue((Object)Either.right((Object)ResourceConditionsImpl.DISABLED_RESOURCE_EXCEPTION));
        }
    }
}