// 1.21.11 overlay for assets/cnclient/shaders/core/item_nolight.vsh.
// The shared source keeps the real shader behind //#if MC_26_1_2; after
// preprocessing the 1.21.11 variant used to be a zero-byte file. MC 1.21.11
// ShaderLoader.prepare reads every file under assets/*/shaders in every
// namespace and GlImportProcessor.readSource calls List.get(0) on the parsed
// lines, so an empty file threw IndexOutOfBoundsException during resource
// reload on both the OpenGL and the VulkanMod setup. Keep a valid, unused
// vertex shader stub here so the built jar never contains an empty source.
#version 330 core
void main() {
    gl_Position = vec4(0.0, 0.0, 0.0, 1.0);
}
