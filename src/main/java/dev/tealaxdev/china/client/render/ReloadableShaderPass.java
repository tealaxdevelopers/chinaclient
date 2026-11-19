/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.utils.chat.ChatUtils;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MutableComponent;

public interface ReloadableShaderPass {
   String RELOAD_FAILURE_MESSAGE = "Failed to compile shader, check Minecraft logs for more details.";

   CompiledShaderProgram compileProgram();

   default void reload(BaseShaderPass pass) {
      CompiledShaderProgram previousProgram = pass.program;
      CompiledShaderProgram compiledProgram;

      try {
         compiledProgram = this.compileProgram();
      } catch (Throwable failure) {
         String errorMessage = RELOAD_FAILURE_MESSAGE;
         String failureMessage = failure.getMessage();
         ShaderDiagnostics.logError(failureMessage);
         MutableComponent plainNotification = Component.literal(errorMessage);
         ChatFormatting errorColor = ChatFormatting.RED;
         MutableComponent coloredNotification = plainNotification.withStyle(errorColor);
         MessageSignature signature = ChatUtils.createSignature(-99);
         ChatUtils.MessagePriority priority = ChatUtils.MessagePriority.HIGH;
         ChatUtils.printChat(coloredNotification, signature, priority);
         String fallbackVertexRead = RenderTargetUtils.readShaderSource(
            pass.vertexResource
         );
         String fallbackFragmentRead = RenderTargetUtils.readShaderSource(
            pass.fragmentResource
         );
         try {
            compiledProgram = CompiledShaderProgram.compile(fallbackVertexRead, fallbackFragmentRead);
         } catch (Throwable fallbackFailure) {
            ShaderDiagnostics.logError(fallbackFailure.getMessage());
            // Keep the last working program instead of installing a deleted
            // program id with stale uniform locations.
            return;
         }
      }

      if (previousProgram != null) {
         previousProgram.delete();
      }
      pass.program = compiledProgram;
      pass.uniforms = new ShaderUniforms(compiledProgram.programId());
   }

}
