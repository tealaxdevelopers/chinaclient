 
















package com.mojang.blaze3d.vulkan.glsl;

import a.c0;
import b.b;
import com.mojang.blaze3d.vulkan.VulkanBindGroupLayout;
import com.mojang.blaze3d.vulkan.VulkanDevice;
import com.mojang.blaze3d.vulkan.VulkanUtils;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.spvc.Spvc;
import org.lwjgl.util.spvc.SpvcReflectedResource;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkShaderModuleCreateInfo;

public record IntermediaryShaderModule(String name, ByteBuffer spirv, List<SpvUniformBuffer> uniformBuffers, List<SpvSampler> samplers, List<SpvVariable> outputs, List<SpvVariable> inputs) implements AutoCloseable
{
    public static final IntermediaryShaderModule INVALID = new IntermediaryShaderModule("invalid", null, new ArrayList<SpvUniformBuffer>(), new ArrayList<SpvSampler>(), new ArrayList<SpvVariable>(), new ArrayList<SpvVariable>());

    @Override
    public void close() {
        MemoryUtil.memFree((ByteBuffer)this.spirv);
    }

    public void rebind(List<String> list, List<VulkanBindGroupLayout.Entry> list2) throws ShaderCompileException {
        SpvVariable spvVariable;
        String string;
        int n;
        b b2 = new b(true);
        String string2 = c0.v((IntermediaryShaderModule)this);
        if (string2 != null) {
            ArrayList<String> arrayList = new ArrayList<String>(list2.size());
            for (VulkanBindGroupLayout.Entry entry : list2) {
                arrayList.add(entry.name());
            }
            if (!c0.w((String)string2, list, arrayList)) {
                throw new IllegalStateException("Failed to rebind Vulkan shader " + string2);
            }
            b2.c(true);
        }
        if (b2.a()) {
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
            void local8_19;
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
            switch (1.$SwitchMap$com$mojang$blaze3d$vulkan$VulkanBindGroupLayout$VulkanBindGroupEntryType[string.type().ordinal()]) {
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

    private SpvSampler getSampler(String string) {
        for (SpvSampler spvSampler : this.samplers) {
            if (!spvSampler.name().equals(string)) continue;
            return spvSampler;
        }
        return null;
    }

    private SpvUniformBuffer getUniformBuffer(String string) {
        for (SpvUniformBuffer spvUniformBuffer : this.uniformBuffers) {
            if (!spvUniformBuffer.name().equals(string)) continue;
            return spvUniformBuffer;
        }
        return null;
    }

    public static IntermediaryShaderModule createFromSpirv(String string, ByteBuffer byteBuffer) throws ShaderCompileException {
        ArrayList<SpvUniformBuffer> arrayList = new ArrayList<SpvUniformBuffer>();
        ArrayList<SpvSampler> arrayList2 = new ArrayList<SpvSampler>();
        ArrayList<SpvVariable> arrayList3 = new ArrayList<SpvVariable>();
        ArrayList<SpvVariable> arrayList4 = new ArrayList<SpvVariable>();
        try (Object object = MemoryStack.stackPush();){
            PointerBuffer pointerBuffer = object.callocPointer(1);
            IntBuffer intBuffer = object.callocInt(1);
            IntermediaryShaderModule.throwIfError(Spvc.spvc_context_create((PointerBuffer)pointerBuffer), "Couldn't create spvc context");
            long l = pointerBuffer.get(0);
            try {
                int n;
                String string2;
                SpvcReflectedResource spvcReflectedResource;
                IntermediaryShaderModule.throwIfError(Spvc.spvc_context_parse_spirv((long)l, (IntBuffer)byteBuffer.asIntBuffer(), (long)(byteBuffer.remaining() / 4), (PointerBuffer)pointerBuffer), "Couldn't parse spirv");
                long l2 = pointerBuffer.get(0);
                IntermediaryShaderModule.throwIfError(Spvc.spvc_context_create_compiler((long)l, (int)0, (long)l2, (int)1, (PointerBuffer)pointerBuffer), "Couldn't create compiler");
                long l3 = pointerBuffer.get(0);
                IntermediaryShaderModule.throwIfError(Spvc.spvc_compiler_create_shader_resources((long)l3, (PointerBuffer)pointerBuffer), "Couldn't create resource list");
                long l4 = pointerBuffer.get(0);
                PointerBuffer pointerBuffer2 = object.callocPointer(1);
                IntermediaryShaderModule.throwIfError(Spvc.spvc_resources_get_resource_list_for_type((long)l4, (int)1, (PointerBuffer)pointerBuffer, (PointerBuffer)pointerBuffer2), "Couldn't list uniform buffers");
                long l5 = pointerBuffer.get(0);
                long l6 = pointerBuffer2.get(0);
                SpvcReflectedResource.Buffer buffer = SpvcReflectedResource.create((long)l5, (int)((int)l6));
                int n2 = 0;
                while ((long)n2 < l6) {
                    spvcReflectedResource = (SpvcReflectedResource)buffer.get(n2);
                    string2 = spvcReflectedResource.nameString();
                    n = IntermediaryShaderModule.getDecorationOffset(l3, spvcReflectedResource, 33, intBuffer);
                    arrayList.add(new SpvUniformBuffer(string2, n));
                    ++n2;
                }
                IntermediaryShaderModule.throwIfError(Spvc.spvc_resources_get_resource_list_for_type((long)l4, (int)7, (PointerBuffer)pointerBuffer, (PointerBuffer)pointerBuffer2), "Couldn't list sampled images");
                l5 = pointerBuffer.get(0);
                l6 = pointerBuffer2.get(0);
                buffer = SpvcReflectedResource.create((long)l5, (int)((int)l6));
                n2 = 0;
                while ((long)n2 < l6) {
                    spvcReflectedResource = (SpvcReflectedResource)buffer.get(n2);
                    string2 = spvcReflectedResource.nameString();
                    n = IntermediaryShaderModule.getDecorationOffset(l3, spvcReflectedResource, 33, intBuffer);
                    long l7 = Spvc.spvc_compiler_get_type_handle((long)l3, (int)spvcReflectedResource.type_id());
                    int n3 = Spvc.spvc_type_get_image_dimension((long)l7);
                    arrayList2.add(new SpvSampler(string2, n, n3));
                    ++n2;
                }
                IntermediaryShaderModule.throwIfError(Spvc.spvc_resources_get_resource_list_for_type((long)l4, (int)4, (PointerBuffer)pointerBuffer, (PointerBuffer)pointerBuffer2), "Couldn't list output variables");
                l5 = pointerBuffer.get(0);
                l6 = pointerBuffer2.get(0);
                buffer = SpvcReflectedResource.create((long)l5, (int)((int)l6));
                n2 = 0;
                while ((long)n2 < l6) {
                    spvcReflectedResource = (SpvcReflectedResource)buffer.get(n2);
                    string2 = spvcReflectedResource.nameString();
                    n = IntermediaryShaderModule.getDecorationOffset(l3, spvcReflectedResource, 30, intBuffer);
                    arrayList3.add(new SpvVariable(string2, n));
                    ++n2;
                }
                IntermediaryShaderModule.throwIfError(Spvc.spvc_resources_get_resource_list_for_type((long)l4, (int)3, (PointerBuffer)pointerBuffer, (PointerBuffer)pointerBuffer2), "Couldn't list input variables");
                l5 = pointerBuffer.get(0);
                l6 = pointerBuffer2.get(0);
                buffer = SpvcReflectedResource.create((long)l5, (int)((int)l6));
                n2 = 0;
                while ((long)n2 < l6) {
                    spvcReflectedResource = (SpvcReflectedResource)buffer.get(n2);
                    string2 = spvcReflectedResource.nameString();
                    n = IntermediaryShaderModule.getDecorationOffset(l3, spvcReflectedResource, 30, intBuffer);
                    arrayList4.add(new SpvVariable(string2, n));
                    ++n2;
                }
            }
            finally {
                Spvc.spvc_context_destroy((long)l);
            }
        }
        object = byteBuffer.asIntBuffer();
        for (int i = 0; i < arrayList3.size(); ++i) {
            ((IntBuffer)object).put(((SpvVariable)arrayList3.get(i)).locationOffset(), i);
        }
        return new IntermediaryShaderModule(string, byteBuffer, arrayList, arrayList2, arrayList3, arrayList4);
    }

    private SpvVariable getInputVariable(String string) {
        for (SpvVariable spvVariable : this.inputs) {
            if (!spvVariable.name().equals(string)) continue;
            return spvVariable;
        }
        return null;
    }

    private static int getDecorationOffset(long l, SpvcReflectedResource spvcReflectedResource, int n, IntBuffer intBuffer) throws ShaderCompileException {
        if (!Spvc.spvc_compiler_get_binary_offset_for_decoration((long)l, (int)spvcReflectedResource.id(), (int)n, (IntBuffer)intBuffer)) {
            throw new ShaderCompileException("Couldn't find byte offset for location decoration of " + spvcReflectedResource.nameString());
        }
        return intBuffer.get(0);
    }

    private static void throwIfError(int n, String string) throws ShaderCompileException {
        if (n != 0) {
            String string2 = switch (n) {
                case -1 -> "SPVC_ERROR_INVALID_SPIRV";
                case -2 -> "SPVC_ERROR_UNSUPPORTED_SPIRV";
                case -3 -> "SPVC_ERROR_OUT_OF_MEMORY";
                case -4 -> "SPVC_ERROR_INVALID_ARGUMENT";
                default -> Integer.toString(n);
            };
            throw new ShaderCompileException(string + " (" + string2 + ")");
        }
    }

    public long createVulkanShaderModule(VulkanDevice vulkanDevice) {
        b b2 = new b(true);
        String string = c0.v((IntermediaryShaderModule)this);
        if (string != null) {
            long l = c0.a((String)string, (long)vulkanDevice.vkDevice().address());
            if (l == 0L) {
                throw new IllegalStateException("Failed to create Vulkan shader module " + string);
            }
            b2.d((Object)l);
        }
        if (b2.a()) {
            return (Long)b2.b();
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