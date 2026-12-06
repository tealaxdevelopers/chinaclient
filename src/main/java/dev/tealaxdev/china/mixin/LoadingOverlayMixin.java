package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
//#else
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
//#endif
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.textures.GpuTexture;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.audio.BuiltinSound;
import dev.tealaxdev.china.client.render.LoadingOverlayRenderer;
//#if MC_1_21_11
import dev.tealaxdev.china.client.render.RenderUtils;
//#else
//#endif
import dev.tealaxdev.china.client.render.LoadingOverlayTheme;
import dev.tealaxdev.china.client.modules.client.SettingsModule;
import dev.tealaxdev.china.client.utils.collections.NamedIdentifier;
import java.awt.Color;
import java.util.Calendar;
import java.util.Date;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin extends Overlay {
   @Shadow
   private long fadeOutStart;
   @Shadow
   @Final
   private Minecraft minecraft;
   @Unique
   private LoadingOverlayTheme loadingTheme;
   @Unique
   private static boolean startupSoundPlayed;
   @Unique
   private static boolean loadingRenderStarted;
   @Shadow
   private float currentProgress;
   @Shadow
   private long fadeInStart;

   @Inject(method = "<init>", at = @At("TAIL"))
   private void initializeLoadingTheme(
      Minecraft client, ReloadInstance reload, Consumer onFinish, boolean fadeIn, CallbackInfo callback
   ) {
      this.loadingTheme = LoadingOverlayTheme.DEFAULT;

      Calendar calendar = Calendar.getInstance();
      calendar.setTime(new Date());
      int firstCalendarValue = calendar.get(2);
      int secondCalendarValue = calendar.get(5);
      if (firstCalendarValue == 1
            && secondCalendarValue
               == 23
         || firstCalendarValue
               == 4
            && secondCalendarValue
               == 9) {
         this.loadingTheme = LoadingOverlayTheme.GOOD_DAY;
      }
      if (firstCalendarValue == Calendar.OCTOBER && secondCalendarValue >= 26) {
         this.loadingTheme = LoadingOverlayTheme.HALLOWEEN;
      }
   }

   @Shadow
   private static int replaceAlpha(int color, int alpha) {
      return 0;
   }

//#if MC_1_21_11
   @Inject(method = "render", at = @At("HEAD"))
//#else
   @Inject(method = "extractRenderState", at = @At("HEAD"))
//#endif
   private void handleStartupEffects(
//#if MC_1_21_11
      GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback
//#endif
   ) {
      if (!startupSoundPlayed
         && loadingRenderStarted) {
         if (Boolean.getBoolean("cnclient.maximizedWindow")) {
            long windowHandle = this.minecraft.getWindow().handle();
            if (GLFW.glfwGetWindowMonitor(windowHandle) == 0L) {
               GLFW.glfwMaximizeWindow(windowHandle);
            }
         }

         // Resolve lazily: the overlay can render before the module registry exists.
         SettingsModule settings = cnclient$LoadingOverlayMixin$getSettingsModule();
         NamedIdentifier startupSound = settings != null ? settings.getStartupSound() : BuiltinSound.BLIP.getIdentifier();
         Calendar calendar = Calendar.getInstance();
         calendar.setTime(new Date());
         if (calendar.get(Calendar.MONTH) == Calendar.OCTOBER
            && calendar.get(Calendar.DAY_OF_MONTH) >= 26) {
            startupSound = BuiltinSound.HORROR.getIdentifier();
         }

         if (ClientContext.soundManager != null) {
            ClientContext.soundManager.getSound(startupSound).play(0.5F);
         }
         startupSoundPlayed = true;
      }

      loadingRenderStarted = true;
   }

//#if MC_1_21_11
   @WrapWithCondition(
      method = "render",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/CommandEncoder;clearColorTexture(Lcom/mojang/blaze3d/textures/GpuTexture;I)V")
//#else
   @ModifyExpressionValue(
      method = "extractRenderState",
      at = @At(value = "INVOKE", target = "Ljava/util/function/IntSupplier;getAsInt()I", ordinal = 2)
//#endif
   )
//#if MC_1_21_11
   private boolean replaceDefaultThemeClear(
      CommandEncoder encoder, GpuTexture texture, int originalColor
   ) {
      if (RenderUtils.isVulkan()) {
         return true;
      }
      if (this.loadingTheme == LoadingOverlayTheme.DEFAULT) {
         encoder.clearColorTexture(
            texture,
            1644825
         );
         return false;
      } else {
         return true;
      }
//#else
   private int replaceDefaultThemeClear(int originalColor) {
      return this.loadingTheme == LoadingOverlayTheme.DEFAULT ? 1644825 : originalColor;
//#endif
   }

//#if MC_1_21_11
//#if MC_1_21_5
   // 1.21.5 draws the brand background with fill(RenderType, ...) on the guiOverlay
   // layer, which sits above our own fill, so it has to be cancelled by this signature.
   @WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(Lnet/minecraft/client/renderer/RenderType;IIIII)V"))
//#else
   @WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"))
//#endif
//#else
   @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"))
//#endif
   private boolean allowVanillaBackgroundFill(
//#if MC_1_21_11
//#if MC_1_21_5
      GuiGraphics graphics, net.minecraft.client.renderer.RenderType renderType, int left, int top, int right, int bottom, int color
//#else
      GuiGraphics graphics, int left, int top, int right, int bottom, int color
//#endif
//#else
      GuiGraphicsExtractor graphics, int left, int top, int right, int bottom, int color
//#endif
   ) {
      return this.loadingTheme != LoadingOverlayTheme.DEFAULT;
   }

   @WrapWithCondition(
//#if MC_1_21_11
      method = "render",
//#else
      method = "extractRenderState",
//#endif
      at = @At(
         value = "INVOKE",
//#if MC_1_21_11
//#if MC_1_21_5
         target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Ljava/util/function/Function;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V"
//#else
         target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V"
//#endif
//#else
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V"
//#endif
      )
   )
   private boolean allowVanillaLogoBlit(
//#if MC_1_21_11
      GuiGraphics graphics,
//#else
      GuiGraphicsExtractor graphics,
//#endif
//#if MC_1_21_5
      java.util.function.Function<Identifier, net.minecraft.client.renderer.RenderType> pipeline,
//#else
      RenderPipeline pipeline,
//#endif
      Identifier texture,
      int x,
      int y,
      float u,
      float v,
      int width,
      int height,
      int regionWidth,
      int regionHeight,
      int textureWidth,
      int textureHeight,
      int color
   ) {
      return this.loadingTheme != LoadingOverlayTheme.DEFAULT;
   }

   @Inject(
//#if MC_1_21_11
      method = "render",
//#else
      method = "extractRenderState",
//#endif
      at = @At(
         value = "INVOKE",
//#if MC_1_21_11
//#if MC_1_21_5
         target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Ljava/util/function/Function;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V",
//#else
         target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V",
//#endif
//#else
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V",
//#endif
         ordinal = 0,
         shift = Shift.BEFORE
      )
   )
   private void renderLoadingThemeBackground(
//#if MC_1_21_11
      GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback
//#endif
   ) {
      int screenWidth = this.minecraft.getWindow().getGuiScaledWidth();
      int screenHeight = this.minecraft.getWindow().getGuiScaledHeight();
      long fadeInElapsedMillis = Util.getMillis() - this.fadeInStart;
      int opacityByte;
      if (fadeInElapsedMillis <= 500L) {
         opacityByte = (int)((float)fadeInElapsedMillis / 500.0F * 255.0F);
      } else {
         long fadeOutElapsedMillis = Util.getMillis() - this.fadeOutStart;
         opacityByte = Mth.ceil(
            (1.0F - Mth.clamp((this.fadeOutStart > -1L ? (float)fadeOutElapsedMillis / 1000.0F : -1.0F) - 1.0F, 0.0F, 1.0F)) * 255.0F
         );
      }

      if (this.loadingTheme == LoadingOverlayTheme.DEFAULT) {
         LoadingOverlayRenderer.render(graphics, opacityByte / 255.0F, 1.0F, 0.75F);
      } else {
         for (int stripeIndex = 0;
            stripeIndex
               < this.loadingTheme
                  .getColors()
                  .size();
            stripeIndex++
         ) {
            graphics.fill(
               0,
               stripeIndex
                  * (
                     screenHeight
                        / this.loadingTheme
                           .getColors()
                           .size()
                  ),
               screenWidth,
               (stripeIndex + 1)
                  * (
                     screenHeight
                        / this.loadingTheme
                           .getColors()
                           .size()
                  ),
               replaceAlpha(
                  ((Color)this.loadingTheme
                        .getColors()
                        .get(stripeIndex))
                     .hashCode(),
                  opacityByte
               )
            );
         }
      }
   }

//#if MC_1_21_11
   @Inject(method = "drawProgressBar", at = @At("HEAD"), cancellable = true)
//#else
   @Inject(method = "extractProgressBar", at = @At("HEAD"), cancellable = true)
//#endif
   private void renderDefaultThemeProgressBar(
//#if MC_1_21_11
      GuiGraphics graphics, int left, int top, int right, int bottom, float opacity, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, int left, int top, int right, int bottom, float opacity, CallbackInfo callback
//#endif
   ) {
      if (this.loadingTheme == LoadingOverlayTheme.DEFAULT) {
         int foregroundColor = replaceAlpha(
            -249507,
            (int)(opacity * 255.0F)
         );
         int backgroundColor = replaceAlpha(-1, (int)(opacity * 0.1 * 255.0));
         float progressWidth = graphics.guiWidth() * this.currentProgress * 1.01F;
         graphics.fill(
            0,
            graphics.guiHeight()
               - 3,
            graphics.guiWidth(),
            graphics.guiHeight(),
            backgroundColor
         );
         graphics.fill(
            0,
            graphics.guiHeight()
               - 3,
            (int)progressWidth,
            graphics.guiHeight(),
            foregroundColor
         );
         callback.cancel();
      }
   }
   @Unique
   private static SettingsModule cnclient$LoadingOverlayMixin$getSettingsModule() {
      return ClientContext.getModule(SettingsModule.class);
   }
}

