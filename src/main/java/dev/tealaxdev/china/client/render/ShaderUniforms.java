package dev.tealaxdev.china.client.render;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import it.unimi.dsi.fastutil.objects.Object2IntFunction;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.awt.Color;
import java.nio.FloatBuffer;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;

public class ShaderUniforms {
   private static final FloatBuffer MATRIX_BUFFER;
   private final Object2IntMap<String> locations = new Object2IntOpenHashMap<>();
   private final int programId;
   private final VulkanShaderProgram vk;

   public ShaderUniforms(int programId) {
      this.programId = programId;
      this.vk = programId < 0 ? VulkanShaderProgram.byId(programId) : null;
   }

   public boolean isVulkan() {
      return this.programId < 0;
   }

   public void bindDepth(String name, RenderTarget target) {
      if (this.vk != null) {
         this.vk.bindDepth(name, target);
      }
   }

   static {
      MATRIX_BUFFER = BufferUtils.createFloatBuffer(16);
   }

   public void set(String name, int textureUnit, RenderTarget target) {
      if (this.programId < 0) {
         if (this.vk != null) {
            this.vk.bindTarget(name, target);
         }
         return;
      }
      int activeTexture = GL13.GL_TEXTURE0 + textureUnit;
      GL13.glActiveTexture(activeTexture);
      GlTexture colorTexture = (GlTexture)target.getColorTexture();
      int textureId = colorTexture.glId();
      GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
      GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
      GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
      this.set(name, textureUnit);
   }

   public void set(String name, Matrix4f matrix) {
      if (this.programId < 0) {
         if (this.vk != null) {
            this.vk.set(name, matrix);
         }
         return;
      }
      FloatBuffer matrixBuffer = MATRIX_BUFFER;
      // Matrix4f.get() may write at the buffer's current position; without a
      // clear the second upload would overflow the shared 16-float buffer.
      matrixBuffer.clear();
      matrix.get(matrixBuffer);
      int location = getLocation(name);
      GL20.glUniformMatrix4fv(location, false, matrixBuffer);
   }

   public void set(String name, float value) {
      if (this.programId < 0) {
         if (this.vk != null) {
            this.vk.set(name, value);
         }
         return;
      }
      int location = getLocation(name);
      GL20.glUniform1f(location, value);
   }

   public void set(String name, float x, float y) {
      if (this.programId < 0) {
         if (this.vk != null) {
            this.vk.set(name, x, y);
         }
         return;
      }
      int location = getLocation(name);
      GL20.glUniform2f(location, x, y);
   }

   public void set(String name, int value) {
      if (this.programId < 0) {
         if (this.vk != null) {
            this.vk.set(name, value);
         }
         return;
      }
      int location = getLocation(name);
      GL20.glUniform1i(location, value);
   }

   public void set(String name, boolean enabled) {
      if (this.programId < 0) {
         if (this.vk != null) {
            this.vk.set(name, enabled);
         }
         return;
      }
      int location = getLocation(name);
      int booleanValue = enabled ? 1 : 0;
      GL20.glUniform1i(location, booleanValue);
   }

   public void set(String name, Color color) {
      if (this.programId < 0) {
         if (this.vk != null) {
            this.vk.set(name, color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
         }
         return;
      }
      int location = getLocation(name);
      float normalizedRed = color.getRed();
      normalizedRed /= 255.0F;
      float normalizedGreen = color.getGreen() / 255.0F;
      float normalizedBlue = color.getBlue() / 255.0F;
      float alpha = color.getAlpha() / 255.0F;
      GL20.glUniform4f(location, normalizedRed, normalizedGreen, normalizedBlue, alpha);
   }

   private int getLocation(String name) {
      Object2IntMap<String> locationsForCache = this.locations;
      Object2IntFunction<String> resolveLocation = ignored -> {
         int program = this.programId;
         return GL20.glGetUniformLocation(program, name);
      };
      locationsForCache.computeIfAbsent(name, resolveLocation);
      Object2IntMap<String> locationsForRead = this.locations;
      return locationsForRead.getInt(name);
   }
}
