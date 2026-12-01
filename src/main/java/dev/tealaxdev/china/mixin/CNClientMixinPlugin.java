package dev.tealaxdev.china.mixin;

import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class CNClientMixinPlugin implements IMixinConfigPlugin {
    private static final Map<String, OptionalTarget> OPTIONAL_TARGETS = Map.of(
            "BatchableBufferSourceMixin",
            new OptionalTarget("immediatelyfast", "net.raphimc.immediatelyfast.feature.core.BatchableBufferSource"),
            "ChunkAwareBlockCollisionSweeperVoxelShapeMixin",
            new OptionalTarget("lithium", "net.caffeinemc.mods.lithium.common.entity.movement.ChunkAwareBlockCollisionSweeperVoxelShape"),
            "BaritoneComeCommandMixin",
            new OptionalTarget("baritone", "baritone.command.defaults.ComeCommand"),
            "ClientVehicleStorageMixin",
            new OptionalTarget("viafabricplus", "com.viaversion.viaversion.protocols.v1_21to1_21_2.storage.ClientVehicleStorage"),
            "ProtocolTranslatorMixin",
            new OptionalTarget("viafabricplus", "com.viaversion.viafabricplus.protocoltranslator.ProtocolTranslator"),
            "ProtocolVersionMixin",
            new OptionalTarget("viafabricplus", "com.viaversion.viaversion.api.protocol.version.ProtocolVersion"));

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String simpleName = mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1);
        OptionalTarget target = OPTIONAL_TARGETS.get(simpleName);
        if (target == null) {
            return true;
        }
        if (!FabricLoader.getInstance().isModLoaded(target.modId)) {
            return false;
        }
        try {
            Class<?> targetClass = Class.forName(target.className, false, CNClientMixinPlugin.class.getClassLoader());
            // ImmediatelyFast field renames must soft-skip instead of hard-crashing mixin apply.
            if ("BatchableBufferSourceMixin".equals(simpleName)) {
                return hasField(targetClass, "pendingBuffers", "activeLayers")
                        || hasField(targetClass, "dynamicBuffers", "activeRenderTypes");
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean hasField(Class<?> type, String first, String second) {
        return findDeclaredField(type, first) && findDeclaredField(type, second);
    }

    private static boolean findDeclaredField(Class<?> type, String name) {
        try {
            type.getDeclaredField(name);
            return true;
        } catch (NoSuchFieldException ignored) {
            return false;
        }
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    private record OptionalTarget(String modId, String className) {
    }
}
