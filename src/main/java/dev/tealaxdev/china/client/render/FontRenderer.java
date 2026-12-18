package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.client.FontsModule;
import dev.tealaxdev.china.client.modules.player.NameProtectModule;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
//#if MC_1_21_11
//#else
import java.util.LinkedHashMap;
import java.util.Map;
//#endif
import net.minecraft.client.gui.Font.DisplayMode;
//#if MC_1_21_11
//#else
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
//#endif
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.ARGB;

public final class FontRenderer implements ClientAccess {
   private static NameProtectModule nameProtectCache;

   private static NameProtectModule nameProtect() {
      // ClientContext's registry may not exist yet when this class loads; resolve lazily.
      NameProtectModule module = nameProtectCache;
      if (module == null) {
         module = (NameProtectModule)ClientContext.getModule(NameProtectModule.class);
         nameProtectCache = module;
      }
      return module;
   }
//#if MC_1_21_11
//#else
   // 26.1.2 splits extract/apply for the GUI. Vanilla text meshes must reach the
   // same deferred drain as the client quads, otherwise they are either drawn
   // before the quads (hidden under panels) or dropped with the immediate buffer.
   private static final Map<RenderType, MeshBuffer> VANILLA_TEXT_BUFFERS = new LinkedHashMap<>();
   private static final MultiBufferSource VANILLA_TEXT_SOURCE = type -> {
      MeshBuffer buffer = VANILLA_TEXT_BUFFERS.computeIfAbsent(
         type, ignored -> MeshBuffer.create(1024)
      );
      if (!buffer.isBuilding()) {
         //#if MC_26_2
         buffer.begin(type.primitiveTopology(), type.format());
         //#else
         buffer.begin(type.mode(), type.format());
         //#endif
      }
      return buffer;
   };
//#endif
   public static final FontRenderer INSTANCE = new FontRenderer();
   private AtlasTextRenderer renderer;

   public AtlasTextRenderer createRenderer() {
      FontsModule fonts = FontsModule.INSTANCE;
      return AtlasTextRenderer.create(
         fonts.fontSetting.getValue(),
         fonts.sizeSetting.getValue() * 2,
         fonts.styleSetting.getValue(),
         fonts.getLanguages()
      );
   }

   public int getHeight() {
      if (FontsModule.INSTANCE.isToggled()
         && this.renderer != null) {
         return this.getRenderer().getHeight() - 1;
      }
      // Vanilla line height; also the safe fallback before the font exists.
      return 9;
   }

   public void flush() {
//#if MC_1_21_11
      if (this.renderer != null) {
         this.renderer.flush();
      }
//#else
      if (this.renderer != null) {
         this.renderer.flush();
      }
      flushVanillaText();
//#endif
   }

   public boolean isFontLoading() {
      return FontsModule.INSTANCE.hasReloadCooldown();
   }

   public AtlasTextRenderer getRenderer() {
      if (this.renderer == null) {
         this.renderer = this.createRenderer();
      }

      return this.renderer;
   }

   public static int getZOffset() {
      return 0;
   }

   public static int getTranslate() {
      return FontsModule.INSTANCE
         .translateSetting
         .getValue();
   }

   public static int getShift() {
      return FontsModule.INSTANCE.shiftSetting.getValue();
   }

   public static float getShadowOffset() {
      return FontsModule.INSTANCE.shadowSetting.getValue();
   }

   private FontRenderer() {
   }

   public float getWidth(String text) {
      NameProtectModule nameProtect = nameProtect();
      if (nameProtect != null
         && nameProtect.isToggled()
         && !this.isWorldUnavailable()) {
         text = nameProtect.protectNames(text);
      }

      return FontsModule.INSTANCE.isToggled()
            && this.renderer != null
         ? this.getRenderer().getWidth(text)
         : (ClientAccess.mc().font == null ? 0.0F : ClientAccess.mc().font.width(text));
   }

   public static String capitalize(Object value) {
      String text = String.valueOf(value);
      if (text.isEmpty()) {
         return text;
      }
      return Character.toUpperCase(text.charAt(0)) + text.toLowerCase(java.util.Locale.ROOT).substring(1);
   }

   public static String sanitizeFileName(String name) {
      return name.replaceAll("[^a-zA-Z0-9.\\-]", "_");
   }

   public void drawWithoutShadow(
      PoseStack poses, String text, float x, float y, Color color
   ) {
      this.drawWithoutShadow(
         poses, Component.nullToEmpty(text), x, y, color
      );
   }

   public void setRenderer(AtlasTextRenderer renderer) {
      if (renderer != null) {
         this.renderer = renderer;
      }
   }

   public void reloadRenderer() {
      if (this.renderer == null) {
         // Nothing has been uploaded yet (lazy creation). The next getRenderer()
         // picks up the new font settings and runs after the GPU device exists;
         // creating it here during config load crashes on Vulkan ("Can't getDevice()
         // before it was initialized").
         return;
      }
      this.renderer.release();
      this.renderer = null;
      this.renderer = this.createRenderer();
   }

   public static boolean containsCharacter(String text, int character) {
      for (int index = 0; index < text.length(); index++) {
         if (text.charAt(index) == character) {
            return true;
         }
      }
      return false;
   }

   public float getWidth(FormattedCharSequence sequence) {
      StringBuilder text = new StringBuilder();
      sequence.accept((index, style, codePoint) -> {
         text.appendCodePoint(codePoint);
         return true;
      });
      return this.getWidth(text.toString());
   }

   public void drawWithShadow(
      PoseStack poses, Component text, float x, float y, int argb
   ) {
      this.drawWithShadow(poses, text, x, y, argb, DisplayMode.NORMAL);
   }

   public void drawWithShadow(
      PoseStack poses, Component text, float x, float y, int argb, DisplayMode displayMode
   ) {
      if (ARGB.alpha(argb) == 0) {
         return;
      }
      if (FontsModule.INSTANCE.isToggled()) {
         this.getRenderer()
            .draw(
               poses, text.getVisualOrderText(), x, y, argb, true
            );
      } else {
//#if MC_1_21_11
         ClientAccess.mc().font
            .drawInBatch(
               text,
               (int)x,
               (int)y,
               argb,
               true,
               poses.last().pose(),
               this.getRenderer()
                  .getBufferSource(),
               displayMode,
               0,
               15728880
            );
//#else
         drawVanillaText(poses, text, x, y, argb, true, displayMode);
//#endif
      }
   }

   public void drawWithoutShadow(
      PoseStack poses, Component text, float x, float y, Color color
   ) {
      this.drawWithoutShadow(poses, text, x, y, color.hashCode(), DisplayMode.NORMAL);
   }

   public void drawWithoutShadow(
      PoseStack poses, String text, float x, float y, int argb, DisplayMode displayMode
   ) {
      this.drawWithoutShadow(poses, Component.nullToEmpty(text), x, y, argb, displayMode);
   }

   public void drawWithoutShadow(
      PoseStack poses, Component text, float x, float y, int argb, DisplayMode displayMode
   ) {
      if (ARGB.alpha(argb) == 0) {
         return;
      }
      if (FontsModule.INSTANCE.isToggled()) {
         this.getRenderer()
            .draw(
               poses, text.getVisualOrderText(), x, y, argb, false
            );
      } else {
//#if MC_1_21_11
         ClientAccess.mc().font
            .drawInBatch(
               text,
               (int)x,
               (int)y,
               argb,
               false,
               poses.last().pose(),
               this.getRenderer()
                  .getBufferSource(),
               displayMode,
               0,
               15728880
            );
//#else
         drawVanillaText(poses, text, x, y, argb, false, displayMode);
//#endif
      }
   }

   public float getWidth(Component component) {
      return this.getWidth(component.getString());
   }

//#if MC_1_21_11
//#else
   public static void drawVanillaText(
      PoseStack poses, String text, float x, float y, int argb, boolean shadow, DisplayMode displayMode
   ) {
      drawVanillaText(poses, Component.nullToEmpty(text), x, y, argb, shadow, displayMode);
   }

   public static void drawVanillaText(
      PoseStack poses, Component text, float x, float y, int argb, boolean shadow, DisplayMode displayMode
   ) {
      if (ARGB.alpha(argb) == 0 || ClientAccess.mc().font == null) {
         return;
      }
      //#if MC_26_2
      // 26.2 removed Font#drawInBatch: prepare the text and visit its glyphs.
      ClientAccess.mc().font
         .prepareText(
            text.getVisualOrderText(),
            x,
            y,
            argb,
            shadow,
            displayMode == DisplayMode.SEE_THROUGH,
            0
         )
         .visit(new net.minecraft.client.gui.Font.GlyphVisitor() {
            @Override
            public void acceptRenderable(net.minecraft.client.gui.font.TextRenderable renderable) {
               renderable.render(
                  poses.last().pose(),
                  VANILLA_TEXT_SOURCE.getBuffer(renderable.renderType(displayMode)),
                  15728880,
                  false
               );
            }
         });
      //#else
      ClientAccess.mc().font
         .drawInBatch(
            text,
            (int)x,
            (int)y,
            argb,
            shadow,
            poses.last().pose(),
            VANILLA_TEXT_SOURCE,
            displayMode,
            0,
            15728880
         );
      //#endif
      // GUI text must wait for the next GuiDrawUtils.flush so it lands after the
      // quads that share its batch. World text has no such flush point.
      if (!GuiDeferredDraws.deferEnabled) {
         flushVanillaText();
      }
   }

   private static void flushVanillaText() {
      for (Map.Entry<RenderType, MeshBuffer> entry : VANILLA_TEXT_BUFFERS.entrySet()) {
         if (entry.getValue().isBuilding()) {
            MeshDrawContext.setRenderType(entry.getKey());
            MeshBuffer.draw(entry.getValue());
         }
      }
   }

//#endif
   public void drawWithShadow(
      PoseStack poses, Component text, float x, float y, float scale, Color color
   ) {
      poses.pushPose();
      try {
         poses.scale(scale, scale, scale);
         this.drawWithShadow(poses, text, x / scale, y / scale, color);
      } finally {
         poses.popPose();
      }
   }

   public void drawWithShadow(
      PoseStack poses, String text, float x, float y, float scale, Color color
   ) {
      this.drawWithShadow(
         poses, Component.nullToEmpty(text), x, y, scale, color
      );
   }

   public void drawWithShadow(
      PoseStack poses, Component text, float x, float y, Color color
   ) {
      this.drawWithShadow(poses, text, x, y, color.hashCode());
   }

   public void drawWithShadow(
      PoseStack poses, Component text, float x, float y, Color color, DisplayMode displayMode
   ) {
      this.drawWithShadow(poses, text, x, y, color.hashCode(), displayMode);
   }

   public void drawWithShadow(
      PoseStack poses, String text, float x, float y, Color color, DisplayMode displayMode
   ) {
      this.drawWithShadow(poses, Component.nullToEmpty(text), x, y, color.hashCode(), displayMode);
   }

   public void drawWithShadow(
      PoseStack poses, String text, float x, float y, Color color
   ) {
      this.drawWithShadow(
         poses, Component.nullToEmpty(text), x, y, color
      );
   }

   public static String capitalizeWords(Object value) {
//#if MC_1_21_11
//#else
      String text = String.valueOf(value);
      if (text.isEmpty()) {
         return text;
      }
//#endif
      StringBuilder result = new StringBuilder();
//#if MC_1_21_11
      String text = value.toString();

//#else
//#endif
      for (String word : text.split(" ")) {
         result.append(capitalize(word));
         result.append(" ");
      }
      if (result.length() == 0) {
         // " ".split(" ") is empty; truncating below would go out of bounds.
         return "";
      }
//#if MC_1_21_11

      result.deleteCharAt(Math.max(result.length() - 1, 0));
//#else
      result.setLength(result.length() - 1);
//#endif
      return result.toString();
   }
}

