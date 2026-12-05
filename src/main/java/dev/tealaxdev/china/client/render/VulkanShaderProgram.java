package dev.tealaxdev.china.client.render;

//#if MC_1_21_11
//#if MC_1_21_8
//#else
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.ShaderSource;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import dev.tealaxdev.china.client.ClientAccess;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import org.lwjgl.system.MemoryStack;

/**
 * Vulkan (VulkanMod, 1.21.11) backend for the cnclient shader system.
 *
 * <p>The shader passes were written against raw OpenGL programs. VulkanMod
 * replaces the GL device with a Vulkan {@code GpuDevice}, so none of that can
 * run there. This class keeps the OpenGL path untouched and adds a second
 * backend that reuses the very same {@code .frag} sources: every GLSL file is
 * rewritten at runtime into the vanilla shader format (all loose uniforms
 * folded into one std140 block, the {@code screenquad} vertex shader, the
 * {@code texCoord} varying) and drawn through a normal {@link RenderPipeline}.
 *
 * <p>A program is exposed to the rest of the client as a
 * {@link CompiledShaderProgram} with a negative id, so passes, stages and
 * {@link ShaderUniforms} keep working without knowing which backend is active.
 */
public final class VulkanShaderProgram {
   private static final Int2ObjectMap<VulkanShaderProgram> PROGRAMS = new Int2ObjectOpenHashMap<>();
   private static final Set<RenderPipeline> VANILLA_COMPILED = new HashSet<>();
   private static final String BLOCK_NAME = "CnParams";
   private static final String ONE_TEXEL = "CnOneTexel";
   private static final Identifier OVERLAY_TEXTURE = Identifier.fromNamespaceAndPath("cnclient-mount", "textures/overlay.png");
   private static final Pattern UNIFORM_LINE = Pattern.compile("^\\s*uniform\\s+(\\w+)\\s+(\\w+)\\s*;.*$");
   private static final Pattern BLOCK_START = Pattern.compile("^\\s*(?:layout\\s*\\([^)]*\\)\\s*)?uniform\\s+\\w+\\s*\\{.*$");
   private static final Pattern MEMBER_LINE = Pattern.compile("^\\s*(\\w+)\\s+(\\w+)\\s*;.*$");
   private static int nextId = -2;

   private final String name;
   private final Identifier fragmentId;
   private final String glsl;
   private final List<String[]> uniforms = new ArrayList<>();
   private final Set<String> samplers = new LinkedHashSet<>();
   private final Map<String, Object> values = new HashMap<>();
   private final Map<String, GpuTextureView> boundViews = new HashMap<>();
   private final RenderPipeline[] pipelines = new RenderPipeline[2];
   private Object compiledDevice;
   private boolean failed;
   private int id;

   public static boolean supported() {
      return RenderUtils.isVulkan();
   }

   public static VulkanShaderProgram byId(int programId) {
      synchronized (PROGRAMS) {
         return PROGRAMS.get(programId);
      }
   }

   public static void delete(int programId) {
      synchronized (PROGRAMS) {
         PROGRAMS.remove(programId);
      }
   }

   public static CompiledShaderProgram compile(String vertexSource, String fragmentSource) {
      VulkanShaderProgram program = new VulkanShaderProgram(fragmentSource);
      synchronized (PROGRAMS) {
         program.id = nextId--;
         PROGRAMS.put(program.id, program);
      }
      // A device only exists after the window is up. When it is available,
      // compile now so a broken custom shader is reported on reload instead of
      // silently failing every frame.
      if (RenderSystem.tryGetDevice() != null) {
         String error = program.tryCompile(false);
         if (error != null) {
            delete(program.id);
            throw new ShaderCompilationException("Failed to compile shader for Vulkan:\n" + error);
         }
      }
      return new CompiledShaderProgram(program.id);
   }

   private VulkanShaderProgram(String fragmentSource) {
      this.name = "p" + Math.abs(nextId) + "_" + Integer.toHexString(fragmentSource.hashCode());
      this.fragmentId = Identifier.fromNamespaceAndPath("minecraft", "core/cnclient_vk_" + this.name);
      this.glsl = this.transform(fragmentSource);
   }

   // ---------------------------------------------------------------- source

   private String transform(String source) {
      String text = source.replace("\r\n", "\n");
      int main = text.indexOf("void main(");
      if (main < 0) {
         main = text.indexOf("void main (");
      }
      if (main >= 0) {
         String utility = RenderTargetUtils.readShaderSource("util/util.frag");
         if (source.contains("u_Overlay")) {
            utility += RenderTargetUtils.readShaderSource("util/blur_util.frag");
         }
         text = text.substring(0, main) + utility.replace("\r\n", "\n") + "\n" + text.substring(main);
      }

      StringBuilder body = new StringBuilder();
      boolean inBlock = false;
      for (String line : text.split("\n", -1)) {
         String trimmed = line.trim();
         if (inBlock) {
            this.collectMember(line);
            if (trimmed.contains("}")) {
               inBlock = false;
            }
            continue;
         }
         if (trimmed.startsWith("#version")) {
            continue;
         }
         if (BLOCK_START.matcher(line).matches()) {
            inBlock = !trimmed.contains("}");
            continue;
         }
         Matcher uniform = UNIFORM_LINE.matcher(line);
         if (uniform.matches()) {
            String type = uniform.group(1);
            String uniformName = uniform.group(2);
            if (type.startsWith("sampler")) {
               this.samplers.add(uniformName);
               body.append(line).append('\n');
            } else {
               this.addUniform(type, uniformName);
            }
            continue;
         }
         if (trimmed.equals("in vec2 v_TexCoord;") || trimmed.equals("in vec2 v_OneTexel;")) {
            continue;
         }
         body.append(line).append('\n');
      }

      String code = body.toString()
         .replaceAll("\\bv_TexCoord\\b", "texCoord")
         .replaceAll("\\bv_OneTexel\\b", ONE_TEXEL);
      for (String[] uniform : this.uniforms) {
         if (uniform[0].equals("bool")) {
            code = code.replaceAll("\\b" + uniform[1] + "\\b", "(" + uniform[1] + "_cnb != 0)");
         }
      }

      StringBuilder header = new StringBuilder("#version 330\n");
      header.append("layout(std140) uniform ").append(BLOCK_NAME).append(" {\n");
      header.append("    vec2 ").append(ONE_TEXEL).append(";\n");
      for (String[] uniform : this.uniforms) {
         if (uniform[0].equals("bool")) {
            header.append("    int ").append(uniform[1]).append("_cnb;\n");
         } else {
            header.append("    ").append(uniform[0]).append(' ').append(uniform[1]).append(";\n");
         }
      }
      header.append("};\n");
      header.append("in vec2 texCoord;\n");
      return header + code;
   }

   private void collectMember(String line) {
      int comment = line.indexOf("//");
      String clean = comment >= 0 ? line.substring(0, comment) : line;
      Matcher member = MEMBER_LINE.matcher(clean);
      if (member.matches()) {
         this.addUniform(member.group(1), member.group(2));
      }
   }

   private void addUniform(String type, String uniformName) {
      for (String[] existing : this.uniforms) {
         if (existing[1].equals(uniformName)) {
            return;
         }
      }
      this.uniforms.add(new String[]{type, uniformName});
   }

   // ---------------------------------------------------------------- values

   public void set(String uniform, float value) {
      this.values.put(uniform, value);
   }

   public void set(String uniform, int value) {
      // Texture unit assignments (u_Texture = 15, u_Overlay = 7 ...) are
      // meaningless on Vulkan; the sampler is bound by name when drawing.
      if (!this.samplers.contains(uniform)) {
         this.values.put(uniform, value);
      }
   }

   public void set(String uniform, boolean value) {
      this.values.put(uniform, value ? 1 : 0);
   }

   public void set(String uniform, float x, float y) {
      this.values.put(uniform, new float[]{x, y});
      if (uniform.equals("u_Size") && x > 0.0F && y > 0.0F) {
         this.values.put(ONE_TEXEL, new float[]{1.0F / x, 1.0F / y});
      }
   }

   public void set(String uniform, float x, float y, float z, float w) {
      this.values.put(uniform, new float[]{x, y, z, w});
   }

   public void bindTarget(String sampler, RenderTarget target) {
      if (target != null && this.samplers.contains(sampler)) {
         this.boundViews.put(sampler, target.getColorTextureView());
      }
   }

   public void bindDepth(String sampler, RenderTarget target) {
      if (target != null && this.samplers.contains(sampler)) {
         GpuTextureView depth = target.getDepthTextureView();
         if (depth != null) {
            this.boundViews.put(sampler, depth);
         }
      }
   }

   private static float number(Object value) {
      return value instanceof Number number ? number.floatValue() : 0.0F;
   }

   private static float component(Object value, int index) {
      return value instanceof float[] array && index < array.length ? array[index] : 0.0F;
   }

   private ByteBuffer pack(MemoryStack stack) {
      Std140Builder builder = Std140Builder.onStack(stack, (this.uniforms.size() + 2) * 16);
      Object texel = this.values.get(ONE_TEXEL);
      if (texel == null) {
         RenderTarget main = ClientAccess.cnclientMinecraft.getMainRenderTarget();
         texel = new float[]{1.0F / Math.max(1, main.width), 1.0F / Math.max(1, main.height)};
      }
      builder.putVec2(component(texel, 0), component(texel, 1));
      for (String[] uniform : this.uniforms) {
         Object value = this.values.get(uniform[1]);
         switch (uniform[0]) {
            case "float" -> builder.putFloat(number(value));
            case "int", "bool", "uint" -> builder.putInt((int)number(value));
            case "vec2" -> builder.putVec2(component(value, 0), component(value, 1));
            case "vec3" -> builder.putVec3(component(value, 0), component(value, 1), component(value, 2));
            case "vec4" -> builder.putVec4(component(value, 0), component(value, 1), component(value, 2), component(value, 3));
            default -> builder.putVec4(0.0F, 0.0F, 0.0F, 0.0F);
         }
      }
      return builder.align(16).get();
   }

   // -------------------------------------------------------------- pipeline

   private RenderPipeline pipeline(boolean blend) {
      int index = blend ? 1 : 0;
      if (this.pipelines[index] == null) {
         RenderPipeline.Builder builder = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("cnclient", "pipeline/vk_" + this.name + (blend ? "_blend" : "_solid")))
            .withVertexShader("core/screenquad")
            .withFragmentShader(this.fragmentId)
            .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
            .withUniform(BLOCK_NAME, UniformType.UNIFORM_BUFFER)
            .withDepthWrite(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withCull(false);
         for (String sampler : this.samplers) {
            builder.withSampler(sampler);
         }
         if (blend) {
            builder.withBlend(com.mojang.blaze3d.pipeline.BlendFunction.TRANSLUCENT);
         } else {
            builder.withoutBlend();
         }
         this.pipelines[index] = builder.build();
      }
      return this.pipelines[index];
   }

   /** Returns null on success, otherwise the failure text. */
   private String tryCompile(boolean blend) {
      GpuDevice device = RenderSystem.getDevice();
      int index = blend ? 1 : 0;
      if (this.compiledDevice == device && this.pipelines[index] != null && !this.failed) {
         return null;
      }
      if (this.compiledDevice != device) {
         this.pipelines[0] = null;
         this.pipelines[1] = null;
         this.failed = false;
      }
      try {
         RenderPipeline pipeline = this.pipeline(blend);
         ShaderSource source = (shaderId, type) -> {
            if (type == ShaderType.FRAGMENT && shaderId.equals(this.fragmentId)) {
               return this.glsl;
            }
            return ClientAccess.cnclientMinecraft.getShaderManager().getShader(shaderId, type);
         };
         device.precompilePipeline(pipeline, source);
         this.compiledDevice = device;
         return null;
      } catch (Throwable failure) {
         this.pipelines[index] = null;
         this.failed = true;
         Throwable root = failure;
         while (root.getCause() != null) {
            root = root.getCause();
         }
         return failure.getMessage() + (root != failure ? " <- " + root.getMessage() : "")
            + "\n--- generated GLSL ---\n" + this.glsl;
      }
   }

   // ----------------------------------------------------------------- draw

   /**
    * Draws this program as a fullscreen triangle into {@code output}
    * (the main target when null), sampling {@code input} as the first sampler.
    */
   public void drawFullscreen(RenderTarget input, RenderTarget output, boolean blend) {
      if (this.failed && this.compiledDevice == RenderSystem.getDevice()) {
         return;
      }
      String error = this.tryCompile(blend);
      if (error != null) {
         ShaderDiagnostics.logError("Vulkan shader '" + this.name + "' failed to compile: " + error);
         return;
      }
      RenderTarget target = output != null ? output : ClientAccess.cnclientMinecraft.getMainRenderTarget();
      GpuTextureView outputView = target.getColorTextureView();
      if (outputView == null) {
         return;
      }

      GpuDevice device = RenderSystem.getDevice();
      GpuTextureView inputView = input != null ? input.getColorTextureView() : null;
      try (MemoryStack stack = MemoryStack.stackPush()) {
         ByteBuffer params = this.pack(stack);
         GpuBuffer buffer = device.createBuffer(() -> "cnclient shader params", GpuBuffer.USAGE_UNIFORM, params);
         try (RenderPass pass = device.createCommandEncoder().createRenderPass(() -> "cnclient shader " + this.name, outputView, OptionalInt.empty())) {
            pass.setPipeline(this.pipeline(blend));
            pass.setUniform(BLOCK_NAME, buffer);
            for (String sampler : this.samplers) {
               GpuTextureView view = sampler.equals("u_Texture") && inputView != null
                  ? inputView
                  : this.boundViews.get(sampler);
               if (view == null && sampler.equals("u_Overlay")) {
                  view = overlayView();
               }
               if (view == null) {
                  // Every declared sampler needs a texture; fall back to the input.
                  view = inputView != null ? inputView : outputView;
               }
               pass.bindTexture(sampler, view, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            }
            pass.draw(0, 3);
         } finally {
            buffer.close();
         }
      }
   }

   private static GpuTextureView overlayView() {
      try {
         AbstractTexture texture = ClientAccess.cnclientMinecraft.getTextureManager().getTexture(OVERLAY_TEXTURE);
         return texture.getTextureView();
      } catch (Throwable ignored) {
         return null;
      }
   }

   // --------------------------------------------------------------- helpers

   public static void clear(RenderTarget target) {
      GpuTexture color = target.getColorTexture();
      if (color == null) {
         return;
      }
      GpuTexture depth = target.getDepthTexture();
      var encoder = RenderSystem.getDevice().createCommandEncoder();
      if (depth != null) {
         encoder.clearColorAndDepthTextures(color, 0x00FFFFFF, depth, 1.0);
      } else {
         encoder.clearColorTexture(color, 0x00FFFFFF);
      }
   }

   /** Vanilla blit pipelines (screenquad + blit_screen) drawn onto the main target. */
   public static void blit(RenderTarget input, RenderPipeline pipeline, FilterMode filter) {
      if (pipeline == null || input == null) {
         return;
      }
      GpuDevice device = RenderSystem.getDevice();
      synchronized (VANILLA_COMPILED) {
         if (VANILLA_COMPILED.add(pipeline)) {
            try {
               device.precompilePipeline(pipeline);
            } catch (Throwable failure) {
               ShaderDiagnostics.logError("Vulkan blit pipeline failed: " + failure.getMessage());
               return;
            }
         }
      }
      GpuTextureView output = ClientAccess.cnclientMinecraft.getMainRenderTarget().getColorTextureView();
      try (RenderPass pass = device.createCommandEncoder().createRenderPass(() -> "cnclient blit", output, OptionalInt.empty())) {
         pass.setPipeline(pipeline);
         pass.bindTexture("InSampler", input.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(filter));
         pass.draw(0, 3);
      }
   }
}
//#endif
//#endif
//#if MC_26_1_2
public final class VulkanShaderProgram {
   private VulkanShaderProgram() {
   }

   public static boolean supported() {
      return false;
   }

   public static VulkanShaderProgram byId(int programId) {
      return null;
   }

   public static void delete(int programId) {
   }

   public static CompiledShaderProgram compile(String vertexSource, String fragmentSource) {
      throw new UnsupportedOperationException("Vulkan shaders are not available on this version");
   }

   public static void clear(com.mojang.blaze3d.pipeline.RenderTarget target) {
   }

   public static void blit(com.mojang.blaze3d.pipeline.RenderTarget input, com.mojang.blaze3d.pipeline.RenderPipeline pipeline, com.mojang.blaze3d.textures.FilterMode filter) {
   }

   public void set(String uniform, float value) {
   }

   public void set(String uniform, int value) {
   }

   public void set(String uniform, boolean value) {
   }

   public void set(String uniform, float x, float y) {
   }

   public void set(String uniform, float x, float y, float z, float w) {
   }

   public void bindTarget(String sampler, com.mojang.blaze3d.pipeline.RenderTarget target) {
   }

   public void bindDepth(String sampler, com.mojang.blaze3d.pipeline.RenderTarget target) {
   }

   public void drawFullscreen(com.mojang.blaze3d.pipeline.RenderTarget input, com.mojang.blaze3d.pipeline.RenderTarget output, boolean blend) {
   }
}
//#endif
//#if MC_1_21_8
public final class VulkanShaderProgram {
   private VulkanShaderProgram() {
   }

   public static boolean supported() {
      return false;
   }

   public static VulkanShaderProgram byId(int programId) {
      return null;
   }

   public static void delete(int programId) {
   }

   public static CompiledShaderProgram compile(String vertexSource, String fragmentSource) {
      throw new UnsupportedOperationException("Vulkan shaders are not available on this version");
   }

   public static void clear(com.mojang.blaze3d.pipeline.RenderTarget target) {
   }

   public static void blit(com.mojang.blaze3d.pipeline.RenderTarget input, com.mojang.blaze3d.pipeline.RenderPipeline pipeline, com.mojang.blaze3d.textures.FilterMode filter) {
   }

   public void set(String uniform, float value) {
   }

   public void set(String uniform, int value) {
   }

   public void set(String uniform, boolean value) {
   }

   public void set(String uniform, float x, float y) {
   }

   public void set(String uniform, float x, float y, float z, float w) {
   }

   public void bindTarget(String sampler, com.mojang.blaze3d.pipeline.RenderTarget target) {
   }

   public void bindDepth(String sampler, com.mojang.blaze3d.pipeline.RenderTarget target) {
   }

   public void drawFullscreen(com.mojang.blaze3d.pipeline.RenderTarget input, com.mojang.blaze3d.pipeline.RenderTarget output, boolean blend) {
   }
}
//#endif
