package dev.tealaxdev.china.client.render;

import com.mojang.blaze3d.pipeline.RenderTarget;

public interface LevelRendererFramebufferAccess {
   void cnclient$popFramebuffer();

   void cnclient$pushFramebuffer(RenderTarget target);
}
