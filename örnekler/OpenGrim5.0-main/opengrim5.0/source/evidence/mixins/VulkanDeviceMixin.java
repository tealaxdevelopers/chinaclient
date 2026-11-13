 

















package grim.mixins;

import a.c0;
import com.mojang.blaze3d.shaders.ShaderSource;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.vulkan.glsl.IntermediaryShaderModule;
import grim.mixin.Mixin;
import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.resources.Identifier;

@Mixin(target = "com.mojang.blaze3d.vulkan.VulkanDevice")
public abstract class VulkanDeviceMixin {
    
    
    protected IntermediaryShaderModule getOrCompileShader(Identifier identifier, ShaderType shaderType, ShaderDefines shaderDefines, ShaderSource shaderSource) {
        CancellableEvent event = new CancellableEvent(true);
        IntermediaryShaderModule intermediaryShaderModule = c0.G((Identifier)identifier, (ShaderType)shaderType, (ShaderDefines)shaderDefines);
        if (intermediaryShaderModule != null) {
            event.setReturnValue((Object)intermediaryShaderModule);
        }
        if (event.isCancelled()) {
            return (IntermediaryShaderModule)event.getReturnValue();
        }
        ShaderCompilationKey shaderCompilationKey = new ShaderCompilationKey(identifier, shaderType, shaderDefines);
        return this.shaderCache.computeIfAbsent(shaderCompilationKey, shaderCompilationKey2 -> this.compileShader(shaderCompilationKey, shaderSource));
    }

}
