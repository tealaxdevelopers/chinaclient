 

















package grim.mixins;

import a.c0;
import com.mojang.blaze3d.vulkan.VulkanBindGroupLayout;
import com.mojang.blaze3d.vulkan.VulkanDevice;
import com.mojang.blaze3d.vulkan.VulkanUtils;
import grim.mixin.Mixin;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkShaderModuleCreateInfo;

@Mixin(target = "com.mojang.blaze3d.vulkan.glsl.IntermediaryShaderModule")
public abstract class IntermediaryShaderModuleMixin {
    
    
    public void rebind(List<String> list, List<VulkanBindGroupLayout.Entry> list2) throws ShaderCompileException {
        SpvVariable spvVariable;
        String string;
        int n;
        CancellableEvent event = new CancellableEvent(true);
        String string2 = c0.v((IntermediaryShaderModule)this);
        if (string2 != null) {
            ArrayList<String> arrayList = new ArrayList<String>(list2.size());
            for (VulkanBindGroupLayout.Entry entry : list2) {
                arrayList.add(entry.name());
            }
            if (!c0.w((String)string2, list, arrayList)) {
                throw new IllegalStateException("Failed to rebind Vulkan shader " + string2);
            }
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        if (this.spirv == null) {
            throw new IllegalStateException("Attempt to use invalid shader");
        }
        IntBuffer intBuffer = this.spirv.asIntBuffer();
        HashSet<String> hashSet = new HashSet<String>();
        HashSet<String> hashSet2 = new HashSet<String>();
        HashSet<String> hashSet3 = new HashSet<String>();
        for (SpvVariable spvVariable2 : this.inputs) {
            hashSet.add(spvVariable2.name());
        }
        for (SpvUniformBuffer spvUniformBuffer : this.uniformBuffers) {
            hashSet3.add(spvUniformBuffer.name());
        }
        for (SpvSampler spvSampler : this.samplers) {
            hashSet2.add(spvSampler.name());
        }
        Object object = null;
        boolean bl = false;
        for (n = 0; n < list.size(); ++n) {
            int local8_19 = 0;
            string = list.get(n);
            spvVariable = this.getInputVariable(string);
            if (spvVariable == null) continue;
            if (!string.equals(object)) {
                intBuffer.put(spvVariable.locationOffset(), (int)local8_19);
                hashSet.remove(string);
            }
            ++local8_19;
            object = string;
        }
        block10: for (n = 0; n < list2.size(); ++n) {
            string = list2.get(n);
            switch ($SwitchMap$com$mojang$blaze3d$vulkan$VulkanBindGroupLayout$VulkanBindGroupEntryType[string.type().ordinal()]) {
                case 1: {
                    spvVariable = this.getUniformBuffer(string.name());
                    if (spvVariable == null) continue block10;
                    intBuffer.put(spvVariable.bindingOffset(), n);
                    hashSet3.remove(string.name());
                    continue block10;
                }
                case 2: {
                    spvVariable = this.getSampler(string.name());
                    if (spvVariable == null) continue block10;
                    if (spvVariable.dimensions() != 1 && spvVariable.dimensions() != 3) {
                        throw new ShaderCompileException("Unsupported texture dimensions '" + SpvcUtil.imageDimensionToString((int)spvVariable.dimensions()) + "' for sampler " + string.name());
                    }
                    intBuffer.put(spvVariable.bindingOffset(), n);
                    hashSet2.remove(string.name());
                    continue block10;
                }
                case 3: {
                    spvVariable = this.getSampler(string.name());
                    if (spvVariable == null) continue block10;
                    if (spvVariable.dimensions() != 5) {
                        throw new ShaderCompileException("Unsupported texel buffer dimensions '" + SpvcUtil.imageDimensionToString((int)spvVariable.dimensions()) + "' for sampler " + string.name());
                    }
                    intBuffer.put(spvVariable.bindingOffset(), n);
                    hashSet2.remove(string.name());
                }
            }
        }
        if (!hashSet.isEmpty()) {
            throw new ShaderCompileException("Shader expects input variables which are not being provided: " + String.valueOf(hashSet));
        }
        if (!hashSet3.isEmpty()) {
            throw new ShaderCompileException("Shader expects uniform buffers which are not being provided: " + String.valueOf(hashSet3));
        }
        if (!hashSet2.isEmpty()) {
            throw new ShaderCompileException("Shader expects samplers which are not being provided: " + String.valueOf(hashSet2));
        }
    }

    
    public long createVulkanShaderModule(VulkanDevice vulkanDevice) {
        CancellableEvent event = new CancellableEvent(true);
        String string = c0.v((IntermediaryShaderModule)this);
        if (string != null) {
            long l = c0.a((String)string, (long)vulkanDevice.vkDevice().address());
            if (l == 0L) {
                throw new IllegalStateException("Failed to create Vulkan shader module " + string);
            }
            event.setReturnValue((Object)l);
        }
        if (event.isCancelled()) {
            return (Long)event.getReturnValue();
        }
        if (this.spirv == null) {
            throw new IllegalStateException("Attempt to use invalid shader");
        }
        try (MemoryStack memoryStack = MemoryStack.stackPush();){
            VkShaderModuleCreateInfo vkShaderModuleCreateInfo = VkShaderModuleCreateInfo.calloc((MemoryStack)memoryStack).sType$Default().pCode(this.spirv);
            LongBuffer longBuffer = memoryStack.callocLong(1);
            VulkanUtils.crashIfFailure((VulkanDevice)vulkanDevice, (int)VK12.vkCreateShaderModule((VkDevice)vulkanDevice.vkDevice(), (VkShaderModuleCreateInfo)vkShaderModuleCreateInfo, null, (LongBuffer)longBuffer), (String)("Can't compile " + this.name));
            vulkanDevice.instance().debug().setObjectName(vulkanDevice.vkDevice(), 15, longBuffer.get(0), () -> this.name);
            long l = longBuffer.get(0);
            return l;
        }
    }

}
