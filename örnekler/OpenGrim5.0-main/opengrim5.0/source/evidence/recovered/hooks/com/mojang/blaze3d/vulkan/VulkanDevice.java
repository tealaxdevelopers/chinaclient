 
















package com.mojang.blaze3d.vulkan;

import a.c0;
import b.b;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.CompiledRenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.preprocessor.GlslPreprocessor;
import com.mojang.blaze3d.shaders.ShaderSource;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.systems.DeviceFeatures;
import com.mojang.blaze3d.systems.DeviceInfo;
import com.mojang.blaze3d.systems.DeviceLimits;
import com.mojang.blaze3d.systems.GpuDeviceBackend;
import com.mojang.blaze3d.systems.GpuQueryPool;
import com.mojang.blaze3d.systems.GpuSurfaceBackend;
import com.mojang.blaze3d.systems.HintsAndWorkarounds;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vulkan.checkpoints.CheckpointExtension;
import com.mojang.blaze3d.vulkan.glsl.GlslCompiler;
import com.mojang.blaze3d.vulkan.glsl.IntermediaryShaderModule;
import com.mojang.blaze3d.vulkan.glsl.ShaderCompileException;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import java.lang.invoke.CallSite;
import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.resources.Identifier;
import org.lwjgl.util.vma.Vma;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkDevice;
import org.slf4j.Logger;

public class VulkanDevice
implements GpuDeviceBackend {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final ShaderSource defaultShaderSource;
    private final Map<RenderPipeline, VulkanRenderPipeline> pipelineCache = new IdentityHashMap<RenderPipeline, VulkanRenderPipeline>();
    private final Map<ShaderCompilationKey, IntermediaryShaderModule> shaderCache = new HashMap<ShaderCompilationKey, IntermediaryShaderModule>();
    private final VulkanInstance instance;
    private final VkDevice vkDevice;
    private final long vma;
    private final GlslCompiler glslCompiler = new GlslCompiler();
    private final DeviceInfo deviceInfo;
    private final VulkanQueue graphicsQueue;
    private final VulkanQueue computeQueue;
    private final VulkanQueue transferQueue;
    private final boolean isIntegratedIntelMoltenVK;
    private final VulkanCommandEncoder commandEncoder;
    private final CheckpointExtension checkpointExtension;

    public VulkanDevice(ShaderSource shaderSource, VulkanInstance vulkanInstance, VulkanPhysicalDevice vulkanPhysicalDevice, Set<String> set, VkDevice vkDevice, long l, CheckpointExtension checkpointExtension) {
        String string2;
        this.defaultShaderSource = shaderSource;
        this.instance = vulkanInstance;
        this.vkDevice = vkDevice;
        this.vma = l;
        this.checkpointExtension = checkpointExtension;
        HashSet<CallSite> hashSet = new HashSet<CallSite>();
        for (String string2 : vulkanInstance.getEnabledExtensions()) {
            hashSet.add((CallSite)((Object)(string2 + " (I)")));
        }
        for (String string2 : set) {
            hashSet.add((CallSite)((Object)(string2 + " (D)")));
        }
        Iterator<Object> iterator = vulkanPhysicalDevice.vkPhysicalDeviceProperties().limits();
        string2 = vulkanPhysicalDevice.vkPhysicalDeviceVulkan11Properties();
        this.deviceInfo = new DeviceInfo(vulkanPhysicalDevice.deviceName(), vulkanPhysicalDevice.vendorName(), vulkanPhysicalDevice.driverInfo(), true, "Vulkan", iterator.timestampPeriod(), new DeviceLimits((int)iterator.maxSamplerAnisotropy(), (int)iterator.minUniformBufferOffsetAlignment(), iterator.maxImageDimension2D(), string2.maxMemoryAllocationSize() < 0L ? Long.MAX_VALUE : string2.maxMemoryAllocationSize(), vulkanPhysicalDevice.vkPhysicalDeviceMultiDrawPropertiesEXT().maxMultiDrawCount() < 0 ? Integer.MAX_VALUE : vulkanPhysicalDevice.vkPhysicalDeviceMultiDrawPropertiesEXT().maxMultiDrawCount(), iterator.maxColorAttachments()), new DeviceFeatures(true, set.contains("VK_EXT_multi_draw"), false, true, true, true, true), Collections.unmodifiableSet(hashSet), new HintsAndWorkarounds(false, false), vulkanPhysicalDevice.deviceType());
        IntIntPair intIntPair = vulkanPhysicalDevice.graphicsQueueFamilyAndIndex();
        assert (intIntPair != null);
        IntIntPair intIntPair2 = vulkanPhysicalDevice.computeQueueFamilyAndIndex();
        IntIntPair intIntPair3 = vulkanPhysicalDevice.transferQueueFamilyAndIndex();
        this.graphicsQueue = new VulkanQueue(this, intIntPair.leftInt(), intIntPair.rightInt());
        this.computeQueue = intIntPair2 != null ? new VulkanQueue(this, intIntPair2.leftInt(), intIntPair2.rightInt()) : this.graphicsQueue;
        this.transferQueue = intIntPair3 != null ? new VulkanQueue(this, intIntPair3.leftInt(), intIntPair3.rightInt()) : this.computeQueue;
        this.isIntegratedIntelMoltenVK = vulkanPhysicalDevice.vkPhysicalDeviceProperties().deviceType() == 1 && vulkanPhysicalDevice.vkPhysicalDeviceProperties().vendorID() == 32902 && vulkanPhysicalDevice.vkPhysicalDeviceDriverProperties().driverID() == 14;
        vulkanPhysicalDevice.close();
        this.commandEncoder = new VulkanCommandEncoder(this);
    }

    public void close() {
        this.checkpointExtension.close();
        this.commandEncoder.destroy();
        this.clearPipelineCache();
        Vma.vmaDestroyAllocator((long)this.vma);
        VK12.vkDestroyDevice((VkDevice)this.vkDevice, null);
        this.instance.close();
        this.glslCompiler.close();
    }

    public VulkanInstance instance() {
        return this.instance;
    }

    public long vma() {
        return this.vma;
    }

    public CheckpointExtension checkpointExtension() {
        return this.checkpointExtension;
    }

    public VulkanCommandEncoder createCommandEncoder() {
        return this.commandEncoder;
    }

    public GpuSampler createSampler(AddressMode addressMode, AddressMode addressMode2, FilterMode filterMode, FilterMode filterMode2, int n, OptionalDouble optionalDouble) {
        return new VulkanGpuSampler(this, addressMode, addressMode2, filterMode, filterMode2, n, optionalDouble);
    }

    public GpuBuffer createBuffer(Supplier<String> supplier, int n, ByteBuffer byteBuffer) {
        VulkanGpuBuffer vulkanGpuBuffer = this.createBuffer(supplier, n | 8, (long)byteBuffer.remaining());
        this.createCommandEncoder().writeToBuffer(vulkanGpuBuffer.slice(), byteBuffer);
        return vulkanGpuBuffer;
    }

    public VulkanGpuBuffer createBuffer(Supplier<String> supplier, int n, long l) {
        return new VulkanGpuBuffer.Direct(this, supplier, n, l, this.isIntegratedIntelMoltenVK);
    }

    public DeviceInfo getDeviceInfo() {
        return this.deviceInfo;
    }

    public GpuSurfaceBackend createSurface(long l) {
        return new VulkanGpuSurface(this, l);
    }

    public List<String> getLastDebugMessages() {
        return List.of();
    }

    public VkDevice vkDevice() {
        return this.vkDevice;
    }

    public GpuTexture createTexture(String string, int n, GpuFormat gpuFormat, int n2, int n3, int n4, int n5) {
        return new VulkanGpuTexture(this, n, this.isDebuggingEnabled() && string != null ? string : "", gpuFormat, n2, n3, n4, n5);
    }

    public GpuTexture createTexture(Supplier<String> supplier, int n, GpuFormat gpuFormat, int n2, int n3, int n4, int n5) {
        return new VulkanGpuTexture(this, n, this.isDebuggingEnabled() && supplier != null ? supplier.get() : "", gpuFormat, n2, n3, n4, n5);
    }

    public CompiledRenderPipeline precompilePipeline(RenderPipeline renderPipeline, ShaderSource shaderSource) {
        ShaderSource shaderSource2 = shaderSource == null ? this.defaultShaderSource : shaderSource;
        return (CompiledRenderPipeline)this.pipelineCache.computeIfAbsent(renderPipeline, renderPipeline2 -> this.compilePipeline(renderPipeline, shaderSource2));
    }

    public GpuQueryPool createTimestampQueryPool(int n) {
        return new VulkanQueryPool(this, n);
    }

    public GpuTextureView createTextureView(GpuTexture gpuTexture, int n, int n2) {
        return new VulkanGpuTextureView(this, (VulkanGpuTexture)gpuTexture, n, n2);
    }

    public GpuTextureView createTextureView(GpuTexture gpuTexture) {
        return this.createTextureView(gpuTexture, 0, gpuTexture.getMipLevels());
    }

    public void clearPipelineCache() {
        this.graphicsQueue.waitIdle();
        this.pipelineCache.values().forEach(VulkanRenderPipeline::destroy);
        this.pipelineCache.clear();
        this.shaderCache.values().forEach(IntermediaryShaderModule::close);
        this.shaderCache.clear();
    }

    public long getTimestampNow() {
        return this.commandEncoder.getTimestampNow();
    }

    protected IntermediaryShaderModule getOrCompileShader(Identifier identifier, ShaderType shaderType, ShaderDefines shaderDefines, ShaderSource shaderSource) {
        b b2 = new b(true);
        IntermediaryShaderModule intermediaryShaderModule = c0.G((Identifier)identifier, (ShaderType)shaderType, (ShaderDefines)shaderDefines);
        if (intermediaryShaderModule != null) {
            b2.d((Object)intermediaryShaderModule);
        }
        if (b2.a()) {
            return (IntermediaryShaderModule)b2.b();
        }
        ShaderCompilationKey shaderCompilationKey = new ShaderCompilationKey(identifier, shaderType, shaderDefines);
        return this.shaderCache.computeIfAbsent(shaderCompilationKey, shaderCompilationKey2 -> this.compileShader(shaderCompilationKey, shaderSource));
    }

    private IntermediaryShaderModule compileShader(ShaderCompilationKey shaderCompilationKey, ShaderSource shaderSource) {
        String string = shaderSource.get(shaderCompilationKey.id, shaderCompilationKey.type);
        if (string == null) {
            LOGGER.error("Couldn't find source for {} shader ({})", (Object)shaderCompilationKey.type, (Object)shaderCompilationKey.id);
            return IntermediaryShaderModule.INVALID;
        }
        String string2 = GlslPreprocessor.injectDefines((String)string, (ShaderDefines)shaderCompilationKey.defines);
        try {
            return this.glslCompiler.createIntermediary(shaderCompilationKey.id.toDebugFileName(), string2, shaderCompilationKey.type);
        }
        catch (ShaderCompileException shaderCompileException) {
            LOGGER.error("Couldn't compile {} shader {}: {}", new Object[]{shaderCompilationKey.type, shaderCompilationKey.id, shaderCompileException.getMessage()});
            return IntermediaryShaderModule.INVALID;
        }
    }

    private VulkanRenderPipeline compilePipeline(RenderPipeline renderPipeline, ShaderSource shaderSource) {
        IntermediaryShaderModule intermediaryShaderModule = this.getOrCompileShader(renderPipeline.getVertexShader(), ShaderType.VERTEX, renderPipeline.getShaderDefines(), shaderSource);
        IntermediaryShaderModule intermediaryShaderModule2 = this.getOrCompileShader(renderPipeline.getFragmentShader(), ShaderType.FRAGMENT, renderPipeline.getShaderDefines(), shaderSource);
        if (intermediaryShaderModule == IntermediaryShaderModule.INVALID) {
            LOGGER.error("Couldn't compile pipeline {}: vertex shader {} was invalid", (Object)renderPipeline.getLocation(), (Object)renderPipeline.getVertexShader());
            return new VulkanRenderPipeline(renderPipeline, this, 0L, 0L, 0L, VulkanBindGroupLayout.INVALID_LAYOUT, 0L, 0L);
        }
        if (intermediaryShaderModule2 == IntermediaryShaderModule.INVALID) {
            LOGGER.error("Couldn't compile pipeline {}: fragment shader {} was invalid", (Object)renderPipeline.getLocation(), (Object)renderPipeline.getFragmentShader());
            return new VulkanRenderPipeline(renderPipeline, this, 0L, 0L, 0L, VulkanBindGroupLayout.INVALID_LAYOUT, 0L, 0L);
        }
        try {
            GlslCompiler.CompiledModules compiledModules = this.glslCompiler.compile(this, renderPipeline, intermediaryShaderModule, intermediaryShaderModule2);
            return VulkanRenderPipeline.compile((VulkanDevice)this, (VulkanBindGroupLayout)compiledModules.layout(), (RenderPipeline)renderPipeline, (long)compiledModules.vertex(), (long)compiledModules.fragment());
        }
        catch (ShaderCompileException shaderCompileException) {
            LOGGER.error("Couldn't compile pipeline {}: {}", (Object)renderPipeline.getLocation(), (Object)shaderCompileException.getMessage());
            return new VulkanRenderPipeline(renderPipeline, this, 0L, 0L, 0L, VulkanBindGroupLayout.INVALID_LAYOUT, 0L, 0L);
        }
    }

    protected VulkanRenderPipeline getOrCompilePipeline(RenderPipeline renderPipeline) {
        return this.pipelineCache.computeIfAbsent(renderPipeline, renderPipeline2 -> this.compilePipeline(renderPipeline, this.defaultShaderSource));
    }

    public boolean isDebuggingEnabled() {
        return this.instance.debug().enabled();
    }

    public VulkanQueue graphicsQueue() {
        return this.graphicsQueue;
    }

    public VulkanQueue computeQueue() {
        return this.computeQueue;
    }

    public VulkanQueue transferQueue() {
        return this.transferQueue;
    }
}