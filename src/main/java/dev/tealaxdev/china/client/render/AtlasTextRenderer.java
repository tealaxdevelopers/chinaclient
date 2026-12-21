package dev.tealaxdev.china.client.render;

//#if MC_1_21_11
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
//#else
//#endif
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
//#if MC_1_21_11
import com.mojang.blaze3d.vertex.VertexConsumer;
//#else
//#endif
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import dev.tealaxdev.china.client.modules.client.FontsModule;
import dev.tealaxdev.china.client.settings.options.FontsStyleChoice;
import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.awt.Font;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
//#if MC_1_21_11
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
//#else
//#endif
import net.minecraft.util.FormattedCharSequence;

public final class AtlasTextRenderer {
   private static final float ATLAS_SCALE = 0.25F;
   private static final Map<Character, ChatFormatting> FORMATTING_CODES = new Char2ObjectOpenHashMap<>();
   protected static final MeshBuffer glyphMesh = MeshBuffer.create();
//#if MC_1_21_11
   private static final ByteBufferBuilder byteBuffer = new ByteBufferBuilder(2048);
   private static final BufferSource immediateBuffers = MultiBufferSource.immediate(byteBuffer);
   private static final MultiBufferSource bufferSource = AtlasTextRenderer::getBuffer;
   private static RenderType lastRenderType;
//#else
//#endif

   static {
      for (ChatFormatting format : ChatFormatting.values()) {
         FORMATTING_CODES.put(format.getChar(), format);
      }
   }

   private final AtlasStringSplitter splitter = new AtlasStringSplitter(this);
   private final FontAtlas atlas;
   private float cursorX;
   private float cursorY;

   public AtlasTextRenderer(FontAtlas atlas) {
      this.atlas = atlas;
   }

   public void flush() {
      if (glyphMesh.isBuilding()) {
         boolean antiAlias = FontsModule.INSTANCE.antiAliasSetting.getValue();
         MeshDrawContext.setRenderType(ClientRenderTypes.font(FontAtlas.ATLAS_TEXTURE, antiAlias));
         MeshBuffer.draw(glyphMesh);
      }
//#if MC_1_21_11
      finishBuffers();
//#else
//#endif
   }

   public void release() {
      // Pending glyph quads were built against the old atlas UVs; drawing them
      // after the reload would sample the new atlas at stale coordinates.
      glyphMesh.abort();
      this.atlas.release();
   }

//#if MC_1_21_11
   public MultiBufferSource getBufferSource() {
      return bufferSource;
   }

//#else
//#endif
   public AtlasStringSplitter getSplitter() {
      return this.splitter;
   }

   public int drawCentered(PoseStack poses, String text, double x, double y, int argb) {
      return this.draw(poses, text, (float)x - this.getWidth(text) / 2.0F, (float)y, argb, true);
   }

   public int getHeight() {
      return (int)(this.atlas.getHeight() * ATLAS_SCALE);
   }

//#if MC_1_21_11
   public static void finishBuffers() {
      immediateBuffers.endBatch();
      lastRenderType = null;
   }

//#else
//#endif
   public int draw(PoseStack poses, String text, float x, float y, int argb) {
      return this.draw(poses, text, x, y, argb, true);
   }

   public int draw(PoseStack poses, String text, double x, double y, int argb) {
      return this.draw(poses, text, (float)x, (float)y, argb, true);
   }

   public int draw(PoseStack poses, FormattedCharSequence sequence, float x, float y, int argb, boolean shadow) {
      int endX;
      if (shadow) {
         endX = new FormattedTextRenderer(poses, argb, 0.25F, this.atlas)
            .draw(sequence, x + FontRenderer.getShadowOffset(), y + FontRenderer.getShadowOffset());
         endX = Math.max(endX, new FormattedTextRenderer(poses, argb, 1.0F, this.atlas).draw(sequence, x, y));
      } else {
         endX = new FormattedTextRenderer(poses, argb, 1.0F, this.atlas).draw(sequence, x, y);
      }
      return endX;
   }

   public int draw(PoseStack poses, String text, float x, float y, int argb, boolean shadow) {
      if (!shadow) {
         return this.drawPass(poses, text, x, y, argb, false);
      }
      int shadowEnd = this.drawPass(
         poses, text, x + FontRenderer.getShadowOffset(), y + FontRenderer.getShadowOffset(), argb, true
      );
      return Math.max(shadowEnd, this.drawPass(poses, text, x, y, argb, false));
   }

   public static AtlasTextRenderer create(String fontName, int fontSize, FontsStyleChoice style, Set<FontLanguage> languages) {
      IntOpenHashSet codePoints = new IntOpenHashSet(estimateCharacterCount(languages));
      for (FontLanguage language : languages) {
         language.getRange().forEachCodePoint(codePoints::add);
      }
      int awtStyle = switch (style) {
         case PLAIN -> Font.PLAIN;
         case BOLD -> Font.BOLD;
         case ITALIC -> Font.ITALIC;
         case BOLDITALIC -> Font.BOLD | Font.ITALIC;
      };
      FontAtlas atlas = new FontAtlas(new Font(fontName, awtStyle, fontSize));
      atlas.buildAtlas(codePoints);
      atlas.uploadTexture();
      return new AtlasTextRenderer(atlas);
   }

   private void renderString(PoseStack poses, String text, int baseColor, boolean shadowPass) {
      int color = baseColor;
      poses.pushPose();
      try {
         poses.translate(FontRenderer.getTranslate(), FontRenderer.getShift(), 0.0F);
         poses.scale(ATLAS_SCALE, ATLAS_SCALE, 1.0F);
         if (!glyphMesh.isBuilding()) {
            glyphMesh.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
         }
         boolean formattingCode = false;
         for (int index = 0, length = text.length(); index < length; ) {
            int codePoint = text.codePointAt(index);
            index += Character.charCount(codePoint);
            if (formattingCode) {
               formattingCode = false;
               ChatFormatting format = codePoint <= Character.MAX_VALUE
                  ? FORMATTING_CODES.get(Character.toLowerCase((char)codePoint))
                  : null;
               if (format == null || format == ChatFormatting.RESET) {
                  color = baseColor;
               } else if (format.getColor() != null) {
                  // ChatFormatting colours carry no alpha; keep the caller's alpha
                  // (and the shadow darkening) or the text turns fully transparent.
                  int rgb = format.getColor();
                  if (shadowPass) {
                     rgb = (rgb & 0x00FCFCFC) >>> 2;
                  }
                  color = (baseColor & 0xFF000000) | (rgb & 0x00FFFFFF);
               }
            } else if (codePoint == '\u00a7') {
               formattingCode = true;
            } else {
               this.cursorX += this.atlas.drawGlyph(poses, glyphMesh, codePoint, this.cursorX, this.cursorY, color);
            }
         }
      } finally {
         poses.popPose();
      }
   }

   public float getCharacterWidth(int codePoint) {
      return this.atlas.getGlyphWidth(codePoint) * ATLAS_SCALE;
   }

   private int drawPass(PoseStack poses, String text, float x, float y, int argb, boolean shadowPass) {
      if (text == null) {
         return 0;
      }
      if ((argb >>> 24) == 0) {
         argb |= 0xFF000000;
      }
      if (shadowPass) {
         int alpha = argb & 0xFF000000;
         argb = alpha | ((argb & 0x00FCFCFC) >>> 2);
      }
      this.cursorX = x / ATLAS_SCALE;
      this.cursorY = y / ATLAS_SCALE;
      this.renderString(poses, text, argb, shadowPass);
      return (int)(this.cursorX * ATLAS_SCALE);
   }

   public int drawWithoutShadow(PoseStack poses, String text, float x, float y, int argb) {
      return this.draw(poses, text, x, y, argb, false);
   }

   public int drawWithoutShadow(PoseStack poses, String text, double x, double y, int argb) {
      return this.draw(poses, text, (float)x, (float)y, argb, false);
   }

   private static int estimateCharacterCount(Collection<FontLanguage> languages) {
      int count = 512;
      if (languages.contains(FontLanguage.CHINESE)) {
         count += 2500;
      }
      if (languages.contains(FontLanguage.JAPANESE)) {
         count += 3000;
      }
      return count;
   }

   public int getWidth(String text) {
      if (text == null) {
         return 0;
      }
      float width = 0.0F;
      boolean formattingCode = false;
      for (int index = 0, length = text.length(); index < length; ) {
         int codePoint = text.codePointAt(index);
         index += Character.charCount(codePoint);
         if (formattingCode) {
            formattingCode = false;
         } else if (codePoint == '\u00a7') {
            formattingCode = true;
         } else {
            width += this.atlas.getGlyphWidth(codePoint);
         }
      }
      return (int)(width * ATLAS_SCALE + 1.0F);
   }

   public int drawCenteredWithoutShadow(PoseStack poses, String text, double x, double y, int argb) {
      return this.draw(poses, text, (float)x - this.getWidth(text) / 2.0F, (float)y, argb, false);
   }
//#if MC_1_21_11

   private static VertexConsumer getBuffer(RenderType renderType) {
      if (lastRenderType != null && lastRenderType != renderType) {
         GuiDrawUtils.flush();
      }
      lastRenderType = renderType;
      return immediateBuffers.getBuffer(renderType);
   }
//#else
//#endif
}

