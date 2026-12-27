package dev.tealaxdev.china.mixin;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import static org.objectweb.asm.Opcodes.ACC_PRIVATE;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class CNClientMixinPlugin implements IMixinConfigPlugin {
    private static final Map<String, OptionalTarget> OPTIONAL_TARGETS = Map.of(
            "VulkanImagePostPassMixin",
            new OptionalTarget("vulkanmod", "net.vulkanmod.vulkan.texture.VulkanImage"),
            "BatchableBufferSourceMixin",
            new OptionalTarget("immediatelyfast", "net.raphimc.immediatelyfast.feature.core.BatchableBufferSource"),
            "ChunkAwareBlockCollisionSweeperVoxelShapeMixin",
            new OptionalTarget("lithium", "net.caffeinemc.mods.lithium.common.entity.movement.ChunkAwareBlockCollisionSweeperVoxelShape"),
            "BaritoneComeCommandMixin",
            new OptionalTarget("baritone", "baritone.command.defaults.ComeCommand"),
            "ClientVehicleStorageMixin",
            new OptionalTarget("viafabricplus", "com.viaversion.viaversion.protocols.v1_21to1_21_2.storage.ClientVehicleStorage"),
            "ProtocolTranslatorMixin",
//#if MC_26_2
            new OptionalTarget("viafabricplus", "com.viaversion.viafabricplus.protocoltranslator.ProtocolTranslationImpl"),
//#else
            new OptionalTarget("viafabricplus", "com.viaversion.viafabricplus.protocoltranslator.ProtocolTranslator"),
//#endif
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
        if (!isTargetModLoaded(target)) {
            return false;
        }
        String resourcePath = target.className.replace('.', '/') + ".class";
        ClassLoader loader = CNClientMixinPlugin.class.getClassLoader();
        if (loader == null || loader.getResource(resourcePath) == null) {
            return false;
        }
        // Read raw bytecode via ASM instead of Class.forName to avoid Mixin transformer re-entrance.
        if ("BatchableBufferSourceMixin".equals(simpleName)) {
            try (InputStream stream = loader.getResourceAsStream(resourcePath)) {
                if (stream == null) {
                    return false;
                }
                ClassNode node = new ClassNode();
                new ClassReader(stream).accept(node, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                // @Shadow can only alias PRIVATE target fields. ImmediatelyFast has
                // shipped builds where dynamicBuffers/activeRenderTypes are public or
                // package-private; applying the mixin then aborts with
                // "Non-private field cannot be aliased" and takes the game down.
                return hasPrivateField(node, "pendingBuffers", "activeLayers")
                        || hasPrivateField(node, "dynamicBuffers", "activeRenderTypes");
            } catch (Throwable ignored) {
                return false;
            }
        }
        return true;
    }

    private static boolean isTargetModLoaded(OptionalTarget target) {
        if (FabricLoader.getInstance().isModLoaded(target.modId)) {
            return true;
        }
        // Meteor's Baritone fork ships under the "baritone-meteor" id while the
        // classes (and the ComeCommand target) stay in the baritone.* packages.
        return "baritone".equals(target.modId)
                && FabricLoader.getInstance().isModLoaded("baritone-meteor");
    }

    private static boolean hasField(ClassNode node, String first, String second) {
        return findDeclaredField(node, first) && findDeclaredField(node, second);
    }

    /** Both fields must exist AND be private: @Shadow cannot alias anything else. */
    private static boolean hasPrivateField(ClassNode node, String first, String second) {
        return isPrivateField(node, first) && isPrivateField(node, second);
    }

    private static boolean isPrivateField(ClassNode node, String name) {
        FieldNode field = findDeclaredFieldNode(node, name);
        return field != null && (field.access & ACC_PRIVATE) != 0;
    }

    private static boolean findDeclaredField(ClassNode node, String name) {
        return findDeclaredFieldNode(node, name) != null;
    }

    private static FieldNode findDeclaredFieldNode(ClassNode node, String name) {
        if (node.fields == null) {
            return null;
        }
        for (FieldNode field : node.fields) {
            if (name.equals(field.name)) {
                return field;
            }
        }
        return null;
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
