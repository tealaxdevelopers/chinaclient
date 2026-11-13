 
















package net.minecraft.resources;

import a.s7;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.mojang.logging.LogUtils;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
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
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.ChatType;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.SulfurCubeArchetype;
import net.minecraft.world.entity.animal.chicken.ChickenSoundVariant;
import net.minecraft.world.entity.animal.chicken.ChickenVariant;
import net.minecraft.world.entity.animal.cow.CowSoundVariant;
import net.minecraft.world.entity.animal.cow.CowVariant;
import net.minecraft.world.entity.animal.feline.CatSoundVariant;
import net.minecraft.world.entity.animal.feline.CatVariant;
import net.minecraft.world.entity.animal.frog.FrogVariant;
import net.minecraft.world.entity.animal.nautilus.ZombieNautilusVariant;
import net.minecraft.world.entity.animal.pig.PigSoundVariant;
import net.minecraft.world.entity.animal.pig.PigVariant;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariant;
import net.minecraft.world.entity.animal.wolf.WolfVariant;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.providers.EnchantmentProvider;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerConfig;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPreset;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.timeline.Timeline;
import org.slf4j.Logger;

public class RegistryDataLoader {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Comparator<ResourceKey<?>> ERROR_KEY_COMPARATOR = Comparator.comparing(ResourceKey::registry).thenComparing(ResourceKey::identifier);
    public static final List<RegistryData<?>> WORLDGEN_REGISTRIES = List.of(new RegistryData(Registries.DIMENSION_TYPE, DimensionType.DIRECT_CODEC), new RegistryData(Registries.BIOME, Biome.DIRECT_CODEC), new RegistryData(Registries.CHAT_TYPE, ChatType.DIRECT_CODEC), new RegistryData(Registries.CONFIGURED_CARVER, ConfiguredWorldCarver.DIRECT_CODEC), new RegistryData(Registries.CONFIGURED_FEATURE, ConfiguredFeature.DIRECT_CODEC), new RegistryData(Registries.PLACED_FEATURE, PlacedFeature.DIRECT_CODEC), new RegistryData(Registries.STRUCTURE, Structure.DIRECT_CODEC), new RegistryData(Registries.STRUCTURE_SET, StructureSet.DIRECT_CODEC), new RegistryData(Registries.PROCESSOR_LIST, StructureProcessorType.DIRECT_CODEC), new RegistryData(Registries.TEMPLATE_POOL, StructureTemplatePool.DIRECT_CODEC), new RegistryData(Registries.NOISE_SETTINGS, NoiseGeneratorSettings.DIRECT_CODEC), new RegistryData(Registries.NOISE, NormalNoise.NoiseParameters.DIRECT_CODEC), new RegistryData(Registries.DENSITY_FUNCTION, DensityFunctions.DIRECT_CODEC), new RegistryData(Registries.WORLD_PRESET, WorldPreset.DIRECT_CODEC), new RegistryData(Registries.FLAT_LEVEL_GENERATOR_PRESET, FlatLevelGeneratorPreset.DIRECT_CODEC), new RegistryData(Registries.TRIM_PATTERN, TrimPattern.DIRECT_CODEC), new RegistryData(Registries.TRIM_MATERIAL, TrimMaterial.DIRECT_CODEC), new RegistryData(Registries.TRIAL_SPAWNER_CONFIG, TrialSpawnerConfig.DIRECT_CODEC), new RegistryData(Registries.WOLF_VARIANT, WolfVariant.DIRECT_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.WOLF_SOUND_VARIANT, WolfSoundVariant.DIRECT_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.PIG_VARIANT, PigVariant.DIRECT_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.PIG_SOUND_VARIANT, PigSoundVariant.DIRECT_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.FROG_VARIANT, FrogVariant.DIRECT_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.CAT_VARIANT, CatVariant.DIRECT_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.CAT_SOUND_VARIANT, CatSoundVariant.DIRECT_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.COW_VARIANT, CowVariant.DIRECT_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.COW_SOUND_VARIANT, CowSoundVariant.DIRECT_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.SULFUR_CUBE_ARCHETYPE, SulfurCubeArchetype.DIRECT_CODEC), new RegistryData(Registries.CHICKEN_VARIANT, ChickenVariant.DIRECT_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.CHICKEN_SOUND_VARIANT, ChickenSoundVariant.DIRECT_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.ZOMBIE_NAUTILUS_VARIANT, ZombieNautilusVariant.DIRECT_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.PAINTING_VARIANT, PaintingVariant.DIRECT_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.DAMAGE_TYPE, DamageType.DIRECT_CODEC), new RegistryData(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST, MultiNoiseBiomeSourceParameterList.DIRECT_CODEC), new RegistryData(Registries.BANNER_PATTERN, BannerPattern.DIRECT_CODEC), new RegistryData(Registries.ENCHANTMENT, Enchantment.DIRECT_CODEC), new RegistryData(Registries.ENCHANTMENT_PROVIDER, EnchantmentProvider.DIRECT_CODEC), new RegistryData(Registries.JUKEBOX_SONG, JukeboxSong.DIRECT_CODEC), new RegistryData(Registries.INSTRUMENT, Instrument.DIRECT_CODEC), new RegistryData(Registries.TEST_ENVIRONMENT, TestEnvironmentDefinition.DIRECT_CODEC), new RegistryData(Registries.TEST_INSTANCE, GameTestInstance.DIRECT_CODEC), new RegistryData(Registries.DIALOG, Dialog.DIRECT_CODEC), new RegistryData(Registries.WORLD_CLOCK, WorldClock.DIRECT_CODEC), new RegistryData(Registries.TIMELINE, Timeline.DIRECT_CODEC, Timeline::validateRegistry), new RegistryData(Registries.VILLAGER_TRADE, VillagerTrade.CODEC), new RegistryData(Registries.TRADE_SET, TradeSet.CODEC));
    public static final List<RegistryData<?>> DIMENSION_REGISTRIES = List.of(new RegistryData(Registries.LEVEL_STEM, LevelStem.CODEC));
    public static List<RegistryData<?>> SYNCHRONIZED_REGISTRIES = List.of(new RegistryData(Registries.BIOME, Biome.NETWORK_CODEC), new RegistryData(Registries.CHAT_TYPE, ChatType.DIRECT_CODEC), new RegistryData(Registries.TRIM_PATTERN, TrimPattern.DIRECT_CODEC), new RegistryData(Registries.TRIM_MATERIAL, TrimMaterial.DIRECT_CODEC), new RegistryData(Registries.WOLF_VARIANT, WolfVariant.NETWORK_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.WOLF_SOUND_VARIANT, WolfSoundVariant.NETWORK_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.PIG_VARIANT, PigVariant.NETWORK_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.PIG_SOUND_VARIANT, PigSoundVariant.NETWORK_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.FROG_VARIANT, FrogVariant.NETWORK_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.CAT_VARIANT, CatVariant.NETWORK_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.CAT_SOUND_VARIANT, CatSoundVariant.NETWORK_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.COW_SOUND_VARIANT, CowSoundVariant.DIRECT_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.COW_VARIANT, CowVariant.NETWORK_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.CHICKEN_SOUND_VARIANT, ChickenSoundVariant.DIRECT_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.CHICKEN_VARIANT, ChickenVariant.NETWORK_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.ZOMBIE_NAUTILUS_VARIANT, ZombieNautilusVariant.NETWORK_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.PAINTING_VARIANT, PaintingVariant.DIRECT_CODEC, RegistryValidator.nonEmpty()), new RegistryData(Registries.SULFUR_CUBE_ARCHETYPE, SulfurCubeArchetype.DIRECT_CODEC), new RegistryData(Registries.DIMENSION_TYPE, DimensionType.NETWORK_CODEC), new RegistryData(Registries.DAMAGE_TYPE, DamageType.DIRECT_CODEC), new RegistryData(Registries.BANNER_PATTERN, BannerPattern.DIRECT_CODEC), new RegistryData(Registries.ENCHANTMENT, Enchantment.DIRECT_CODEC), new RegistryData(Registries.JUKEBOX_SONG, JukeboxSong.DIRECT_CODEC), new RegistryData(Registries.INSTRUMENT, Instrument.DIRECT_CODEC), new RegistryData(Registries.TEST_ENVIRONMENT, TestEnvironmentDefinition.DIRECT_CODEC), new RegistryData(Registries.TEST_INSTANCE, GameTestInstance.DIRECT_CODEC), new RegistryData(Registries.DIALOG, Dialog.DIRECT_CODEC), new RegistryData(Registries.WORLD_CLOCK, WorldClock.DIRECT_CODEC), new RegistryData(Registries.TIMELINE, Timeline.NETWORK_CODEC));
    private static final ScopedValue IS_SERVER = ScopedValue.newInstance();

    private static CompletableFuture<RegistryAccess.Frozen> load(LoaderFactory loaderFactory, List<HolderLookup.RegistryLookup<?>> list, List<RegistryData<?>> list2, Executor executor) {
        Executor executor2 = executor;
        Supplier<CompletableFuture> supplier = () -> {
            ConcurrentHashMap concurrentHashMap = s7.v();
            List list3 = list2.stream().map(registryData -> loaderFactory.create(registryData, concurrentHashMap)).collect(Collectors.toUnmodifiableList());
            Object object = list3;
            Object object2 = list;
            RegistryOps.RegistryInfoLookup registryInfoLookup = RegistryDataLoader.wrapOperation$zne000$fabric-registry-sync-v0$beforeLoad((List)object2, object, objectArray -> {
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
            return CompletableFuture.allOf(completableFutureArray).thenApplyAsync(RegistryDataLoader.modify$zne000$fabric-registry-sync-v0$thenApplyAsync((Function)object2), (Executor)object);
        };
        return CompletableFuture.supplyAsync(RegistryDataLoader.modify$zne000$fabric-registry-sync-v0$supplyAsync(supplier), executor2).thenCompose(completableFuture -> completableFuture);
    }

    public static CompletableFuture<RegistryAccess.Frozen> load(Map<ResourceKey<? extends Registry<?>>, NetworkedRegistryData> map, ResourceProvider resourceProvider, List<HolderLookup.RegistryLookup<?>> list, List<RegistryData<?>> list2, Executor executor) {
        2 local5_5 = new  ;
        return RegistryDataLoader.load((LoaderFactory)local5_5, list, list2, executor);
    }

    public static CompletableFuture<RegistryAccess.Frozen> load(ResourceManager resourceManager, List<HolderLookup.RegistryLookup<?>> list, List<RegistryData<?>> list2, Executor executor) {
        1 local4_4 = new  ;
        Executor executor2 = executor;
        List<RegistryData<?>> list3 = list2;
        List<HolderLookup.RegistryLookup<?>> list4 = list;
        1 local5_8 = local4_4;
        return RegistryDataLoader.wrapOperation$zne000$fabric-registry-sync-v0$wrapIsServerCall(local5_8, list4, list3, executor2, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)4, (String)"[net.minecraft.resources.RegistryDataLoader$LoaderFactory, java.util.List, java.util.List, java.util.concurrent.Executor]");
            Object[] objectArray2 = objectArray;
            return RegistryDataLoader.load((LoaderFactory)objectArray[0], (List)objectArray2[1], (List)objectArray2[2], (Executor)objectArray2[3]);
        });
    }

    private static Supplier modify$zne000$fabric-registry-sync-v0$supplyAsync(Supplier supplier) {
        boolean bl = IS_SERVER.orElse(false);
        return () -> RegistryDataLoader.md047630$fabric-registry-sync-v0$lambda$supplyAsync$0$2(bl, (Supplier)supplier);
    }

    
    private static RegistryOps.RegistryInfoLookup wrapOperation$zne000$fabric-registry-sync-v0$beforeLoad(List list, List list2, Operation operation) {
        if (((Boolean)IS_SERVER.get()).booleanValue()) {
            IdentityHashMap identityHashMap = new IdentityHashMap(list2.size());
            for (RegistryLoadTask registryLoadTask : list2) {
                identityHashMap.put(registryLoadTask.registry.key(), registryLoadTask.registry);
            }
            ((DynamicRegistrySetupCallback)DynamicRegistrySetupCallback.EVENT.invoker()).onRegistrySetup((DynamicRegistryView)new DynamicRegistryViewImpl(identityHashMap));
        }
        return (RegistryOps.RegistryInfoLookup)operation.call(new Object[]{list, list2});
    }

    private static Function modify$zne000$fabric-registry-sync-v0$thenApplyAsync(Function function) {
        boolean bl = (Boolean)IS_SERVER.get();
        return void_ -> (RegistryAccess.Frozen)ScopedValue.where(IS_SERVER, bl).call(() -> (RegistryAccess.Frozen)function.apply(void_));
    }

    private static  CompletableFuture md047630$fabric-registry-sync-v0$lambda$supplyAsync$0$2(boolean bl, Supplier supplier) {
        return (CompletableFuture)ScopedValue.where(IS_SERVER, bl).call(((Supplier)supplier)::get);
    }

    private static RegistryOps.RegistryInfoLookup createContext(List<HolderLookup.RegistryLookup<?>> list, List<RegistryLoadTask<?>> list2) {
        HashMap hashMap = new HashMap();
        list.forEach(registryLookup -> hashMap.put(registryLookup.key(), RegistryDataLoader.createInfoForContextRegistry(registryLookup)));
        list2.forEach(registryLoadTask -> hashMap.put(registryLoadTask.registryKey(), registryLoadTask.createRegistryInfo()));
        return new  ;
    }

    private static void printFullDetailsToLog(Map<ResourceKey<?>, Exception> map) {
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        Map<Identifier, Map<Identifier, Exception>> map2 = map.entrySet().stream().collect(Collectors.groupingBy(entry -> ((ResourceKey)entry.getKey()).registry(), Collectors.toMap(entry -> ((ResourceKey)entry.getKey()).identifier(), Map.Entry::getValue)));
        map2.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry2 -> {
            printWriter.printf(Locale.ROOT, "> Errors in registry %s:%n", entry2.getKey());
            ((Map)entry2.getValue()).entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> {
                printWriter.printf(Locale.ROOT, ">> Errors in element %s:%n", entry.getKey());
                ((Exception)entry.getValue()).printStackTrace(printWriter);
            });
        });
        printWriter.flush();
        LOGGER.error("Registry loading errors:\n{}", (Object)stringWriter);
    }

    private static ReportedException createReportWithBriefInfo(Map<ResourceKey<?>, Exception> map) {
        CrashReport crashReport = CrashReport.forThrowable((Throwable)new IllegalStateException("Failed to load registries due to errors"), (String)"Registry Loading");
        CrashReportCategory crashReportCategory = crashReport.addCategory("Loading info");
        crashReportCategory.setDetail("Errors", () -> {
            StringBuilder stringBuilder = new StringBuilder();
            map.entrySet().stream().sorted(Map.Entry.comparingByKey(ERROR_KEY_COMPARATOR)).forEach(entry -> stringBuilder.append("\n\t\t").append(((ResourceKey)entry.getKey()).registry()).append("/").append(((ResourceKey)entry.getKey()).identifier()).append(": ").append(((Exception)entry.getValue()).getMessage()));
            return stringBuilder.toString();
        });
        return new ReportedException(crashReport);
    }

    
    private static CompletableFuture wrapOperation$zne000$fabric-registry-sync-v0$wrapIsServerCall(Object object, List list, List list2, Executor executor, Operation operation) {
        return (CompletableFuture)ScopedValue.where(IS_SERVER, true).call(() -> (CompletableFuture)operation.call(new Object[]{object, list, list2, executor}));
    }

    private static <T> RegistryOps.RegistryInfo<T> createInfoForContextRegistry(HolderLookup.RegistryLookup<T> registryLookup) {
        return new RegistryOps.RegistryInfo(registryLookup, registryLookup, registryLookup.registryLifecycle());
    }

    private static ReportedException logErrors(Map<ResourceKey<?>, Exception> map) {
        RegistryDataLoader.printFullDetailsToLog(map);
        return RegistryDataLoader.createReportWithBriefInfo(map);
    }
}