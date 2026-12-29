package dev.tealaxdev.china.client.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
//#if MC_1_21_11
import com.mojang.blaze3d.platform.DepthTestFunction;
//#else
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.platform.CompareOp;
//#endif
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.client.renderer.RenderPipelines;
//#if MC_1_21_11
//#else
import net.minecraft.resources.Identifier;
//#endif

public final class ClientRenderPipelines {
//#if MC_1_21_11
//#else
   private static final DepthStencilState LEQUAL_DEPTH_STENCIL =
      new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, true);
   private static final DepthStencilState NO_DEPTH_STENCIL =
      new DepthStencilState(CompareOp.ALWAYS_PASS, false);
   private static final DepthStencilState LEQUAL_NO_WRITE_DEPTH_STENCIL =
      new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false);
   private static final DepthStencilState NO_DEPTH_WRITE_STENCIL =
      new DepthStencilState(CompareOp.ALWAYS_PASS, true);
   private static final DepthStencilState EQUAL_NO_WRITE_DEPTH_STENCIL =
      new DepthStencilState(CompareOp.EQUAL, false);
   private static final ColorTargetState TRANSLUCENT_COLOR_TARGET =
      new ColorTargetState(BlendFunction.TRANSLUCENT);
   // vanilla removed withBlend/withoutBlend/withDepthBias: those knobs moved into
   // ColorTargetState / DepthStencilState (26.1.2 render pipeline refactor)
   private static final ColorTargetState LIGHTNING_COLOR_TARGET =
      new ColorTargetState(BlendFunction.LIGHTNING);
   private static final ColorTargetState GLINT_COLOR_TARGET =
      new ColorTargetState(BlendFunction.GLINT);
   private static final ColorTargetState PREMULTIPLIED_ALPHA_COLOR_TARGET =
      new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA);
//#endif
   public static final Snippet POSITION_TEX_COLOR_SNIPPET = RenderPipeline.builder(
         RenderPipelines.GUI_TEXTURED_SNIPPET
      )
      .withVertexShader("core/cnclient_pos_tex_color")
      .withFragmentShader("core/cnclient_pos_tex_color")
      .buildSnippet();
   public static final Snippet GUI_LINES_SNIPPET = RenderPipeline.builder(
         RenderPipelines.GUI_SNIPPET
      )
      .withVertexShader("core/gui")
      .withFragmentShader("core/gui")
//#if MC_1_21_11
      .withBlend(BlendFunction.TRANSLUCENT)
//#else
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
//#endif
      .withVertexFormat(DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH, Mode.LINES)
      .buildSnippet();
   public static final Snippet WORLD_LINES_SNIPPET = RenderPipeline.builder(
         RenderPipelines.GUI_SNIPPET
      )
//#if MC_1_21_8
      .withVertexShader("core/position_color")
      .withFragmentShader("core/position_color")
//#else
      .withVertexShader("core/cnclient_lines_smooth")
      .withFragmentShader("core/cnclient_lines_smooth")
//#endif
//#if MC_1_21_11
      .withBlend(BlendFunction.TRANSLUCENT)
//#else
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
//#endif
      .withVertexFormat(DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH, Mode.LINES)
      .withCull(false)
      .buildSnippet();
   public static final Snippet GUI_TRIANGLES_SNIPPET = RenderPipeline.builder(
         RenderPipelines.MATRICES_PROJECTION_SNIPPET
      )
      .withVertexShader("core/gui")
      .withFragmentShader("core/gui")
//#if MC_1_21_11
      .withBlend(BlendFunction.TRANSLUCENT)
//#else
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
//#endif
      .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, Mode.TRIANGLES)
      .buildSnippet();
   public static final Snippet GUI_TRIANGLE_STRIP_SNIPPET = RenderPipeline.builder(
         RenderPipelines.MATRICES_PROJECTION_SNIPPET
      )
      .withVertexShader("core/gui")
      .withFragmentShader("core/gui")
//#if MC_1_21_11
      .withBlend(BlendFunction.TRANSLUCENT)
//#else
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
//#endif
      .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, Mode.TRIANGLE_STRIP)
      .buildSnippet();
   public static final RenderPipeline POSITION_TEX_COLOR = RenderPipeline.builder(
         POSITION_TEX_COLOR_SNIPPET
      )
      .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, Mode.QUADS)
//#if MC_1_21_11
      .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
//#else
      .withDepthStencilState(LEQUAL_DEPTH_STENCIL)
//#endif
      .withLocation("pipeline/cnclient_pos_tex_color")
//#if MC_1_21_11
      .withBlend(BlendFunction.TRANSLUCENT)
//#else
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
      .build();
   // Fix upstream 2fec97aa (inconsistencias del font renderer mio): pipeline dedicado para la
   // fuente, derivado de GUI_TEXTURED_SNIPPET y sin cull, con sampler clamp-to-edge resuelto
   // via RenderSystem.getSamplerCache() (antes GUI_TEXTURED + textureSampler(linearFiltering)).
   public static final RenderPipeline FONT = RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
      .withLocation("pipeline/cnclient_font")
      .withCull(false)
//#endif
      .build();
   public static final RenderPipeline ENTITY_SOLID_TRANSLUCENT = RenderPipeline.builder(
         RenderPipelines.ENTITY_SNIPPET
      )
//#if MC_1_21_11
      .withVertexFormat(DefaultVertexFormat.NEW_ENTITY, Mode.QUADS)
//#else
      .withVertexFormat(DefaultVertexFormat.ENTITY, Mode.QUADS)
//#endif
      .withLocation("pipeline/entity_solid_transparent")
//#if MC_1_21_11
      .withBlend(BlendFunction.TRANSLUCENT)
//#else
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
//#endif
      .withSampler("Sampler1")
      .build();
   public static final RenderPipeline ENTITY_CUTOUT_NO_CULL_TRANSLUCENT = RenderPipeline.builder(
         RenderPipelines.ENTITY_SNIPPET
      )
//#if MC_1_21_11
      .withVertexFormat(DefaultVertexFormat.NEW_ENTITY, Mode.QUADS)
//#else
      .withVertexFormat(DefaultVertexFormat.ENTITY, Mode.QUADS)
//#endif
      .withLocation("pipeline/entity_cutout_no_cull_transparent")
//#if MC_1_21_11
      .withBlend(BlendFunction.TRANSLUCENT)
//#else
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
//#endif
      .withSampler("Sampler1")
      .withCull(false)
      .build();
   public static final RenderPipeline ARMOR_CUTOUT_NO_CULL_TRANSLUCENT = RenderPipeline.builder(
         RenderPipelines.ENTITY_SNIPPET
      )
//#if MC_1_21_11
      .withVertexFormat(DefaultVertexFormat.NEW_ENTITY, Mode.QUADS)
//#else
      .withVertexFormat(DefaultVertexFormat.ENTITY, Mode.QUADS)
//#endif
      .withLocation("pipeline/armor_cutout_no_cull_transparent")
      .withShaderDefine("ALPHA_CUTOUT", 0.1F)
      .withSampler("Sampler1")
      .withCull(false)
//#if MC_1_21_11
      .withBlend(BlendFunction.TRANSLUCENT)
//#else
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
//#endif
      .build();
//#if MC_26_2
   // Vanilla DEBUG_QUADS tests reversed depth on 26.2; the client GUI pass
   // clears depth to 1.0, so its quads need the LEQUAL state.
   public static final RenderPipeline GUI_QUADS = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
      .withLocation("pipeline/cnclient_gui_quads")
      .withCull(false)
      .withDepthStencilState(LEQUAL_DEPTH_STENCIL)
      .build();
//#endif
   public static final RenderPipeline GUI_LINES = RenderPipeline.builder(
         GUI_LINES_SNIPPET
      )
      .withLocation("pipeline/gui_lines")
      .build();
   public static final RenderPipeline GUI_TRIANGLES = RenderPipeline.builder(
         GUI_TRIANGLES_SNIPPET
      )
      .withLocation("pipeline/gui_trigs")
      .build();
//#if MC_1_21_11
   public static final RenderPipeline FONT = RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
      .withLocation("pipeline/cnclient_font")
      .withCull(false)
      .build();
   public static final RenderPipeline WORLD_TAG_QUADS = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
      .withLocation("pipeline/cnclient_world_tag_quads")
//#if MC_1_21_8
      .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, Mode.QUADS)
//#endif
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .withCull(false)
      .build();
//#else
//#endif
   public static final RenderPipeline GUI_TRIANGLE_STRIP = RenderPipeline.builder(
         GUI_TRIANGLE_STRIP_SNIPPET
      )
      // Unique location: GUI_TRIANGLES already owns "pipeline/gui_trigs".
      // RenderPipeline identity/caching is keyed by location, so two pipelines
      // sharing one id can resolve to each other's primitive mode and format.
      .withLocation("pipeline/gui_triangle_strip")
      .build();
   public static final RenderPipeline WORLD_FILL = RenderPipeline.builder(
         RenderPipelines.DEBUG_FILLED_SNIPPET
      )
      .withLocation("pipeline/world_fill_pipeline")
//#if MC_1_21_8
      .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, Mode.QUADS)
//#endif
//#if MC_1_21_11
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withBlend(BlendFunction.TRANSLUCENT)
//#else
      .withDepthStencilState(NO_DEPTH_WRITE_STENCIL)
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
      .withCull(false)
      .build();
   public static final RenderPipeline WORLD_TAG_QUADS = RenderPipeline.builder(
         RenderPipelines.DEBUG_FILLED_SNIPPET
      )
      .withLocation("pipeline/cnclient_world_tag_quads")
//#if MC_1_21_8
      .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, Mode.QUADS)
//#endif
      .withDepthStencilState(NO_DEPTH_STENCIL)
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
//#endif
      .withCull(false)
//#if MC_1_21_11
      .withDepthWrite(true)
//#else
//#endif
      .build();
   public static final RenderPipeline WORLD_FILL_LIGHTNING = RenderPipeline.builder(
         RenderPipelines.DEBUG_FILLED_SNIPPET
      )
      .withLocation("pipeline/world_fill_light_pipeline")
//#if MC_1_21_8
      .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, Mode.QUADS)
//#endif
//#if MC_1_21_11
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withBlend(BlendFunction.LIGHTNING)
//#else
      .withDepthStencilState(NO_DEPTH_WRITE_STENCIL)
      .withColorTargetState(LIGHTNING_COLOR_TARGET)
//#endif
      .withCull(false)
//#if MC_1_21_11
      .withDepthWrite(true)
//#else
//#endif
      .build();
   public static final RenderPipeline WORLD_FILL_DEPTH = RenderPipeline.builder(
         RenderPipelines.DEBUG_FILLED_SNIPPET
      )
      .withLocation("pipeline/world_fill_depth_pipeline")
//#if MC_1_21_8
      .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, Mode.QUADS)
//#endif
//#if MC_1_21_11
      .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
      .withBlend(BlendFunction.TRANSLUCENT)
//#else
      .withDepthStencilState(LEQUAL_DEPTH_STENCIL)
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
//#endif
      .withCull(false)
//#if MC_1_21_11
      .withDepthWrite(true)
//#else
//#endif
      .build();
   public static final RenderPipeline WORLD_LINES = RenderPipeline.builder(
         WORLD_LINES_SNIPPET
      )
      .withLocation("pipeline/world_lines_pipeline")
//#if MC_1_21_11
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withBlend(BlendFunction.TRANSLUCENT)
//#else
      .withDepthStencilState(NO_DEPTH_WRITE_STENCIL)
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
//#endif
      .withCull(false)
//#if MC_1_21_11
      .withDepthWrite(true)
//#else
//#endif
      .build();
   public static final RenderPipeline WORLD_LINES_LIGHTNING = RenderPipeline.builder(
         WORLD_LINES_SNIPPET
      )
      .withLocation("pipeline/world_lines_light_pipeline")
//#if MC_1_21_11
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withBlend(BlendFunction.LIGHTNING)
//#else
      .withDepthStencilState(NO_DEPTH_WRITE_STENCIL)
      .withColorTargetState(LIGHTNING_COLOR_TARGET)
//#endif
      .withCull(false)
//#if MC_1_21_11
      .withDepthWrite(true)
//#else
//#endif
      .build();
   public static final RenderPipeline WORLD_LINES_DEPTH = RenderPipeline.builder(
         WORLD_LINES_SNIPPET
      )
      .withLocation("pipeline/world_lines_depth_pipeline")
//#if MC_1_21_11
      .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
      .withBlend(BlendFunction.TRANSLUCENT)
//#else
      .withDepthStencilState(LEQUAL_DEPTH_STENCIL)
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
//#endif
      .withCull(false)
//#if MC_1_21_11
      .withDepthWrite(true)
//#else
//#endif
      .build();
   public static final RenderPipeline WORLD_LINE_STRIP = RenderPipeline.builder(
         WORLD_LINES_SNIPPET
      )
      .withVertexShader("core/position_color")
      .withFragmentShader("core/position_color")
      .withLocation("pipeline/world_lines_strip_pipeline")
      .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, Mode.DEBUG_LINE_STRIP)
//#if MC_1_21_11
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withBlend(BlendFunction.TRANSLUCENT)
//#else
      .withDepthStencilState(NO_DEPTH_WRITE_STENCIL)
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
//#endif
      .withCull(false)
//#if MC_1_21_11
      .withDepthWrite(true)
//#else
//#endif
      .build();
   public static final RenderPipeline ENTITY_SHADER = RenderPipeline.builder(
         RenderPipelines.ENTITY_SNIPPET
      )
      .withVertexFormat(DefaultVertexFormat.POSITION, Mode.QUADS)
      .withLocation("pipeline/entity_shader_pipeline")
      .withVertexShader("core/position")
      .withFragmentShader("core/position")
//#if MC_1_21_11
      .withBlend(BlendFunction.TRANSLUCENT)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
//#else
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
      .withDepthStencilState(NO_DEPTH_STENCIL)
//#endif
      .withCull(false)
      .build();
//#if MC_1_21_5
   // 1.21.5 has no vertex-id screenquad shader, so the blits use blit_screen with
   // the quad vertex buffer. The no-blend blit, lightmap and glint pipelines stay
   // null here; their consumers no-op on this version.
   public static final RenderPipeline BLIT_TRANSLUCENT = RenderPipeline.builder()
      .withLocation("pipeline/tracy_blit_translucent")
      .withVertexShader("core/blit_screen")
      .withFragmentShader("core/blit_screen")
      .withSampler("InSampler")
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withVertexFormat(DefaultVertexFormat.POSITION, Mode.QUADS)
      .build();
   public static final RenderPipeline BLIT_LIGHTNING = RenderPipeline.builder()
      .withLocation("pipeline/tracy_blit_lightning")
      .withVertexShader("core/blit_screen")
      .withFragmentShader("core/blit_screen")
      .withSampler("InSampler")
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withBlend(BlendFunction.LIGHTNING)
      .withVertexFormat(DefaultVertexFormat.POSITION, Mode.QUADS)
      .build();
   public static final RenderPipeline BLIT_PREMULTIPLIED_ALPHA = RenderPipeline.builder()
      .withLocation("pipeline/tracy_blit_premultiplied")
      .withVertexShader("core/blit_screen")
      .withFragmentShader("core/blit_screen")
      .withSampler("InSampler")
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withBlend(new BlendFunction(com.mojang.blaze3d.platform.SourceFactor.ONE, com.mojang.blaze3d.platform.DestFactor.ONE_MINUS_SRC_ALPHA))
      .withVertexFormat(DefaultVertexFormat.POSITION, Mode.QUADS)
      .build();
   public static final RenderPipeline BLIT_NO_BLEND = null;
   public static final RenderPipeline AMBIENCE = null;
   public static final RenderPipeline OCCLUSION = null;
   public static final RenderPipeline SHINE_GLINT = null;

   public static boolean isGlint(RenderPipeline pipeline) {
      return false;
   }

   public static RenderPipeline getNameTagItemPipeline(RenderPipeline pipeline) {
      return null;
   }
//#else
   public static final RenderPipeline BLIT_TRANSLUCENT = RenderPipeline.builder(

      )
      .withLocation("pipeline/tracy_blit_translucent")
//#if MC_1_21_8
      // 1.21.8 has no vertex-id screenquad shader; blit_screen reads a 0..1 quad.
      .withVertexShader("core/blit_screen")
//#else
      .withVertexShader("core/screenquad")
//#endif
      .withFragmentShader("core/blit_screen")
      .withSampler("InSampler")
//#if MC_1_21_11
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withBlend(BlendFunction.TRANSLUCENT)
//#else
      .withDepthStencilState(NO_DEPTH_STENCIL)
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
//#endif
//#if MC_1_21_8
      .withVertexFormat(DefaultVertexFormat.POSITION, Mode.QUADS)
//#else
      .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
//#endif
      .build();
   public static final RenderPipeline BLIT_LIGHTNING = RenderPipeline.builder(

      )
      .withLocation("pipeline/tracy_blit_lightning")
//#if MC_1_21_8
      // 1.21.8 has no vertex-id screenquad shader; blit_screen reads a 0..1 quad.
      .withVertexShader("core/blit_screen")
//#else
      .withVertexShader("core/screenquad")
//#endif
      .withFragmentShader("core/blit_screen")
      .withSampler("InSampler")
//#if MC_1_21_11
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withBlend(BlendFunction.LIGHTNING)
//#else
      .withDepthStencilState(NO_DEPTH_STENCIL)
      .withColorTargetState(LIGHTNING_COLOR_TARGET)
//#endif
//#if MC_1_21_8
      .withVertexFormat(DefaultVertexFormat.POSITION, Mode.QUADS)
//#else
      .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
//#endif
      .build();
   public static final RenderPipeline BLIT_PREMULTIPLIED_ALPHA = RenderPipeline.builder(

      )
      .withLocation("pipeline/tracy_blit_premultiplied")
//#if MC_1_21_8
      // 1.21.8 has no vertex-id screenquad shader; blit_screen reads a 0..1 quad.
      .withVertexShader("core/blit_screen")
//#else
      .withVertexShader("core/screenquad")
//#endif
      .withFragmentShader("core/blit_screen")
      .withSampler("InSampler")
//#if MC_1_21_11
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)
//#else
      .withDepthStencilState(NO_DEPTH_STENCIL)
      .withColorTargetState(PREMULTIPLIED_ALPHA_COLOR_TARGET)
//#endif
//#if MC_1_21_8
      .withVertexFormat(DefaultVertexFormat.POSITION, Mode.QUADS)
//#else
      .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
//#endif
      .build();
   public static final RenderPipeline BLIT_NO_BLEND = RenderPipeline.builder(

      )
      .withLocation("pipeline/tracy_blit_no_blend")
//#if MC_1_21_8
      // 1.21.8 has no vertex-id screenquad shader; blit_screen reads a 0..1 quad.
      .withVertexShader("core/blit_screen")
//#else
      .withVertexShader("core/screenquad")
//#endif
      .withFragmentShader("core/blit_screen")
      .withSampler("InSampler")
//#if MC_1_21_11
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withoutBlend()
//#else
      .withDepthStencilState(NO_DEPTH_STENCIL)
      .withColorTargetState(ColorTargetState.DEFAULT)
//#endif
//#if MC_1_21_8
      .withVertexFormat(DefaultVertexFormat.POSITION, Mode.QUADS)
//#else
      .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
//#endif
      .build();
   public static final RenderPipeline AMBIENCE = RenderPipeline.builder(

      )
      .withLocation("pipeline/cnclient_ambience")
//#if MC_1_21_8
      // 1.21.8 has no vertex-id screenquad shader; blit_screen reads a 0..1 quad.
      .withVertexShader("core/blit_screen")
//#else
      .withVertexShader("core/screenquad")
//#endif
      .withFragmentShader("core/cnclient_lightmap")
      .withUniform("LightmapInfo", UniformType.UNIFORM_BUFFER)
      .withVertexFormat(DefaultVertexFormat.POSITION, Mode.QUADS)
//#if MC_1_21_11
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
//#else
      .withDepthStencilState(NO_DEPTH_STENCIL)
//#endif
      .build();
   public static final RenderPipeline OCCLUSION = RenderPipeline.builder(

      )
      .withLocation("pipeline/cnclient_occlusion")
//#if MC_1_21_8
      // 1.21.8 has no vertex-id screenquad shader; blit_screen reads a 0..1 quad.
      .withVertexShader("core/blit_screen")
//#else
      .withVertexShader("core/screenquad")
//#endif
      .withFragmentShader("core/cnclient_occlusion")
      .withUniform("LightmapInfo", UniformType.UNIFORM_BUFFER)
      .withVertexFormat(DefaultVertexFormat.POSITION, Mode.QUADS)
//#if MC_1_21_11
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
//#else
      .withDepthStencilState(NO_DEPTH_STENCIL)
//#endif
      .build();
   public static final RenderPipeline SHINE_GLINT = RenderPipeline.builder(
         RenderPipelines.MATRICES_PROJECTION_SNIPPET,
         RenderPipelines.FOG_SNIPPET,
         RenderPipelines.GLOBALS_SNIPPET
      )
      .withLocation("pipeline/cnclient_shine_glint")
      .withVertexShader("core/glint")
      .withFragmentShader("core/glint")
      .withSampler("Sampler0")
//#if MC_1_21_11
      .withDepthWrite(false)
//#else
//#endif
      .withCull(false)
//#if MC_1_21_11
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withBlend(BlendFunction.GLINT)
//#else
      .withDepthStencilState(NO_DEPTH_STENCIL)
      .withColorTargetState(GLINT_COLOR_TARGET)
//#endif
      .withVertexFormat(DefaultVertexFormat.POSITION_TEX, Mode.QUADS)
      .build();
   public static final RenderPipeline NAMETAG_ITEM = RenderPipeline.builder(
         RenderPipelines.MATRICES_FOG_LIGHT_DIR_SNIPPET
      )
      .withLocation("pipeline/cnclient_nametag_item")
//#if MC_1_21_11
      .withVertexShader("core/rendertype_item_entity_translucent_cull")
      .withFragmentShader("core/rendertype_item_entity_translucent_cull")
//#else
      .withVertexShader(new Identifier("cnclient", "core/item_nolight"))
      .withFragmentShader("core/item")
//#endif
      .withSampler("Sampler0")
      .withSampler("Sampler2")
//#if MC_1_21_11
      .withBlend(BlendFunction.TRANSLUCENT)
//#else
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
//#endif
      .withCull(false)
//#if MC_1_21_11
      .withVertexFormat(DefaultVertexFormat.NEW_ENTITY, Mode.QUADS)
      .withDepthBias(1.0F, -500000.0F)
//#else
      .withVertexFormat(DefaultVertexFormat.ENTITY, Mode.QUADS)
      .withDepthStencilState(LEQUAL_NO_WRITE_DEPTH_STENCIL)
      .build();
   public static final RenderPipeline NAMETAG_ITEM_CUTOUT = RenderPipeline.builder(
         RenderPipelines.MATRICES_FOG_LIGHT_DIR_SNIPPET
      )
      .withLocation("pipeline/cnclient_nametag_item_cutout")
      // Replica 1:1 del ITEM_CUTOUT vanilla 26.1.2 (ITEM_SNIPPET + ALPHA_CUTOUT
      // 0.1F, sin color target propio => sin blend, depth DEFAULT).
      .withVertexShader(new Identifier("cnclient", "core/item_nolight"))
      .withFragmentShader("core/item")
      .withSampler("Sampler0")
      .withSampler("Sampler2")
      .withVertexFormat(DefaultVertexFormat.ENTITY, Mode.QUADS)
      .withShaderDefine("ALPHA_CUTOUT", 0.1F)
      .withDepthStencilState(DepthStencilState.DEFAULT)
      .build();
   public static final RenderPipeline NAMETAG_ITEM_TRANSLUCENT = RenderPipeline.builder(
         RenderPipelines.MATRICES_FOG_LIGHT_DIR_SNIPPET
      )
      .withLocation("pipeline/cnclient_nametag_item_translucent")
      // Replica del ITEM_TRANSLUCENT vanilla 26.1.2: ITEM_SNIPPET + ALPHA_CUTOUT
      // + blend TRANSLUCENT + depth LEQUAL sin write.
      .withVertexShader(new Identifier("cnclient", "core/item_nolight"))
      .withFragmentShader("core/item")
      .withSampler("Sampler0")
      .withSampler("Sampler2")
      .withVertexFormat(DefaultVertexFormat.ENTITY, Mode.QUADS)
      .withShaderDefine("ALPHA_CUTOUT", 0.1F)
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
      .withDepthStencilState(LEQUAL_NO_WRITE_DEPTH_STENCIL)
//#endif
      .build();
   public static final RenderPipeline NAMETAG_ITEM_ENTITY = RenderPipeline.builder(
         RenderPipelines.ENTITY_SNIPPET
      )
      .withLocation("pipeline/cnclient_nametag_item_entity")
      .withShaderDefine("ALPHA_CUTOUT", 0.1F)
      .withSampler("Sampler1")
//#if MC_1_21_11
      .withBlend(BlendFunction.TRANSLUCENT)
//#else
      .withColorTargetState(ColorTargetState.DEFAULT)
      .withCull(false)
      .withDepthStencilState(DepthStencilState.DEFAULT)
      .build();
   public static final RenderPipeline NAMETAG_ITEM_ENTITY_TRANSLUCENT = RenderPipeline.builder(
         RenderPipelines.ENTITY_SNIPPET
      )
      .withLocation("pipeline/cnclient_nametag_item_entity_translucent")
      .withShaderDefine("ALPHA_CUTOUT", 0.1F)
      .withSampler("Sampler1")
      .withColorTargetState(TRANSLUCENT_COLOR_TARGET)
//#endif
      .withCull(false)
//#if MC_1_21_11
      .withDepthBias(1.0F, -500000.0F)
//#else
      .withDepthStencilState(LEQUAL_NO_WRITE_DEPTH_STENCIL)
//#endif
      .build();
   public static final RenderPipeline NAMETAG_ITEM_GLINT = RenderPipeline.builder(
         RenderPipelines.MATRICES_PROJECTION_SNIPPET,
         RenderPipelines.FOG_SNIPPET,
         RenderPipelines.GLOBALS_SNIPPET
      )
      .withLocation("pipeline/cnclient_nametag_item_glint")
      .withVertexShader("core/glint")
      .withFragmentShader("core/glint")
      .withSampler("Sampler0")
//#if MC_1_21_11
      .withDepthWrite(false)
//#else
//#endif
      .withCull(false)
//#if MC_1_21_11
      .withDepthTestFunction(DepthTestFunction.EQUAL_DEPTH_TEST)
      .withBlend(BlendFunction.GLINT)
//#else
      .withDepthStencilState(EQUAL_NO_WRITE_DEPTH_STENCIL)
      .withColorTargetState(GLINT_COLOR_TARGET)
//#endif
      .withVertexFormat(DefaultVertexFormat.POSITION_TEX, Mode.QUADS)
//#if MC_1_21_11
      .withDepthBias(1.0F, -500000.0F)
//#else
//#endif
      .build();

   public static boolean isGlint(RenderPipeline pipeline) {
      return pipeline == RenderPipelines.GLINT
         || pipeline == SHINE_GLINT
         || pipeline == NAMETAG_ITEM_GLINT;
   }

   public static RenderPipeline getNameTagItemPipeline(RenderPipeline pipeline) {
//#if MC_1_21_11
      if (pipeline == RenderPipelines.ITEM_ENTITY_TRANSLUCENT_CULL) {
//#else
      if (pipeline == RenderPipelines.ENTITY_TRANSLUCENT_CULL) {
//#endif
         return NAMETAG_ITEM;
      }
      if (pipeline == RenderPipelines.GLINT) {
         return NAMETAG_ITEM_GLINT;
      }
      if (pipeline == RenderPipelines.ENTITY_SOLID
         || pipeline == RenderPipelines.ENTITY_CUTOUT
//#if MC_1_21_11
         || pipeline == RenderPipelines.ENTITY_CUTOUT_NO_CULL
         || pipeline == RenderPipelines.ENTITY_CUTOUT_NO_CULL_Z_OFFSET
         || pipeline == RenderPipelines.ENTITY_SMOOTH_CUTOUT
         || pipeline == RenderPipelines.ENTITY_TRANSLUCENT) {
//#else
         || pipeline == RenderPipelines.ENTITY_CUTOUT
         || pipeline == RenderPipelines.ENTITY_CUTOUT_Z_OFFSET
         || pipeline == RenderPipelines.ENTITY_CUTOUT_DISSOLVE) {
//#endif
         return NAMETAG_ITEM_ENTITY;
      }
//#if MC_1_21_11
//#else
      if (pipeline == RenderPipelines.ENTITY_TRANSLUCENT) {
         return NAMETAG_ITEM_ENTITY_TRANSLUCENT;
      }
      if (pipeline == RenderPipelines.ITEM_CUTOUT) {
         return NAMETAG_ITEM_CUTOUT;
      }
      if (pipeline == RenderPipelines.ITEM_TRANSLUCENT) {
         return NAMETAG_ITEM_TRANSLUCENT;
      }
//#endif
      return null;
   }
//#endif
}

