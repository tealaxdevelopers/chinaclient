//#if MC_26_1_2
#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:sample_lightmap.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;

uniform sampler2D Sampler2;

out float sphericalVertexDistance;
out float cylindricalVertexDistance;
out vec4 vertexColor;
out vec2 texCoord0;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

    sphericalVertexDistance = fog_spherical_distance(Position);
    cylindricalVertexDistance = fog_cylindrical_distance(Position);

    // Experimento tono apagado nametags: SIN minecraft_mix_light y SIN
    // sample_lightmap. El estado vanilla (Lighting ITEMS_FLAT, lightmap del
    // mundo, pose mundo del billboard) multiplica el color por factores
    // < 1 que en 1.21.11 daban 1.0. La GUI vanilla 26.1.2 hornea los items
    // a planos (GuiItemAtlas) y nunca pasa por core/item en vivo, asi que
    // este shader replica el resultado plano.
    vertexColor = Color;

    texCoord0 = UV0;
}
//#else
// MC 1.21.11 does not use this shader (ClientRenderPipelines uses the vanilla
// core/rendertype_item_entity_translucent_cull program). It must still be a
// valid, non-empty GLSL source: ShaderLoader.prepare reads every file under
// assets/*/shaders and GlImportProcessor.readSource does List.get(0), so an
// empty file crashes resource reload with IndexOutOfBoundsException.
#version 330 core
void main() {
    gl_Position = vec4(0.0, 0.0, 0.0, 1.0);
}
//#endif
