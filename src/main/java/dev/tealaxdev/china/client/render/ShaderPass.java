/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.render;

public interface ShaderPass {
   long START_TIME_MILLIS = System.currentTimeMillis();

   CompiledShaderProgram getProgram();

   void updateUniforms();

   void render(Runnable draw);

}
