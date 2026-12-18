package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.ClientAccess;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Window;
import dev.tealaxdev.china.client.render.RenderTargetUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.function.Supplier;

public final class RenderTargetRegistry implements ClientAccess {
   private static final ObjectArrayList<ScaledTarget> renderTargets = new ObjectArrayList<>();

   private RenderTargetRegistry() {
   }

   public static RenderTarget createRenderTarget(String name) {
      return createRenderTarget(name, 1);
   }

   public static RenderTarget createRenderTarget(String name, int scale) {
      if (ClientAccess.mc() == null || ClientAccess.mc().getWindow() == null) {
         throw new IllegalStateException("Cannot create RenderTarget '" + name + "' before Minecraft window is initialized.");
      }
      // Prefer the active render target: with render-resolution mods the
      // window size is not the resolution being drawn at.
      int width = RenderTargetUtils.getRenderWidth();
      int height = RenderTargetUtils.getRenderHeight();
      //#if MC_26_2
      TextureTarget target = new TextureTarget(name, Math.max(1, width / scale), Math.max(1, height / scale), true, com.mojang.blaze3d.GpuFormat.RGBA8_UNORM);
      //#else
      TextureTarget target = new TextureTarget(name, Math.max(1, width / scale), Math.max(1, height / scale), true);
      //#endif
      renderTargets.add(new ScaledTarget(target, scale));
      return target;
   }

   public static Supplier createLazyRenderTarget(String name) {
      RenderTarget[] cachedTarget = new RenderTarget[1];
      return () -> {
         if (cachedTarget[0] == null) {
            cachedTarget[0] = createRenderTarget(name);
         }

         return cachedTarget[0];
      };
   }

   public static void resizeRenderTargets(int width, int height) {
      renderTargets.forEach(entry -> entry.target.resize(Math.max(1, width / entry.scale), Math.max(1, height / entry.scale)));
   }

   private record ScaledTarget(RenderTarget target, int scale) {}
}
