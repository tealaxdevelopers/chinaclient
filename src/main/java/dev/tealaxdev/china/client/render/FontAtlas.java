package dev.tealaxdev.china.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.tealaxdev.china.client.ClientAccess;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntIterator;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import javax.imageio.ImageIO;
import net.minecraft.resources.Identifier;
import org.lwjgl.BufferUtils;

public final class FontAtlas {
   public static final Identifier ATLAS_TEXTURE = Identifier.fromNamespaceAndPath("cnclient", "textures/font.png");
   public static final String ATLAS_LABEL = ATLAS_TEXTURE.toLanguageKey();
   public static final int LAYOUT_VALUE = 4;
   public static final int SECONDARY_LAYOUT_VALUE = 1;
   public static final float LAYOUT_SCALE = 0.25F;
   private final Int2ObjectOpenHashMap<Glyph> glyphs = new Int2ObjectOpenHashMap<>();
   private final Font font;
   private int fontHeight = -1;
   private int atlasSize = -1;

   public FontAtlas(Font font) {
      this.font = font;
   }

   public void release() {
      this.glyphs.clear();
      ClientAccess.mc().getTextureManager().release(ATLAS_TEXTURE);
   }

   public void buildAtlas(IntCollection codePoints) {
      this.atlasSize = align(this.calculateAtlasSize(codePoints), 2);
      BufferedImage metricsImage = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
      Graphics2D graphics = metricsImage.createGraphics();
      try {
         graphics.setFont(this.font);
         configureGraphics(graphics);
         FontMetrics metrics = graphics.getFontMetrics();
         // calculateAtlasSize is a lower bound: it assumes a perfect square
         // grid and ignores the two-pixel gap between rows, so shelf packing
         // can need more than the estimate. Repack into a larger atlas
         // instead of silently clipping the last rows.
         for (int attempt = 0; attempt < 4; attempt++) {
            int requiredSize = this.layoutGlyphs(codePoints, metrics, graphics);
            if (requiredSize <= this.atlasSize) {
               break;
            }
            this.atlasSize = align(requiredSize, 2);
            if (attempt == 3) {
               // The retry budget ran out while the last layout still
               // overflowed: re-pack once at the enlarged size so the final
               // glyph table matches the atlas instead of clipping a row.
               // Wider rows can only need less height, so this layout fits.
               this.layoutGlyphs(codePoints, metrics, graphics);
            }
         }
         if ("Dialog".equals(this.font.getFamily())) {
            this.fontHeight -= 2;
         }
      } finally {
         graphics.dispose();
         metricsImage.flush();
      }
   }

   private int layoutGlyphs(IntCollection codePoints, FontMetrics metrics, Graphics2D graphics) {
      this.glyphs.clear();
      this.fontHeight = -1;
      int rowHeight = 0;
      int cursorX = 0;
      int cursorY = 0;
      int requiredSize = 0;
      IntIterator iterator = codePoints.iterator();
      while (iterator.hasNext()) {
         int codePoint = iterator.nextInt();
         if (!Character.isValidCodePoint(codePoint)) {
            continue;
         }
         String text = new String(Character.toChars(codePoint));
         Rectangle2D bounds = metrics.getStringBounds(text, graphics);
         int width = align(bounds.getBounds().width + 8, 2);
         int height = align(bounds.getBounds().height, 2);
         if (cursorX + width >= this.atlasSize) {
            cursorX = 0;
            cursorY += rowHeight + 2;
            rowHeight = 0;
         }
         Uv minUv = new Uv((float)cursorX / this.atlasSize, (float)cursorY / this.atlasSize);
         Uv maxUv = new Uv((float)(cursorX + width) / this.atlasSize, (float)(cursorY + height) / this.atlasSize);
         this.glyphs.put(codePoint, new Glyph(cursorX, cursorY, width, height, minUv, maxUv));
         this.fontHeight = Math.max(this.fontHeight, height);
         rowHeight = Math.max(rowHeight, height);
         cursorX += width;
         // Track the horizontal extent too: a glyph wider than the atlas is
         // placed past the right edge, and only a bigger atlas can hold it.
         requiredSize = Math.max(requiredSize, Math.max(cursorX, cursorY + height));
      }
      return requiredSize;
   }

   private int calculateAtlasSize(IntCollection codePoints) {
      double maxWidth = -1.0D;
      double maxHeight = -1.0D;
      FontRenderContext context = new FontRenderContext(new AffineTransform(), true, true);
      IntIterator iterator = codePoints.iterator();
      while (iterator.hasNext()) {
         int codePoint = iterator.nextInt();
         if (!Character.isValidCodePoint(codePoint)) {
            continue;
         }
         Rectangle2D bounds = this.font.getStringBounds(new String(Character.toChars(codePoint)), context);
         maxWidth = Math.max(maxWidth, bounds.getWidth());
         maxHeight = Math.max(maxHeight, bounds.getHeight());
      }
      maxWidth += 8.0D;
      maxHeight += 4.0D;
      double width = Math.ceil(Math.sqrt(maxWidth * maxWidth * codePoints.size()) / maxWidth);
      double height = Math.ceil(Math.sqrt(maxHeight * maxHeight * codePoints.size()) / maxHeight);
      return (int)Math.ceil(Math.max(width, height) * Math.max(maxWidth, maxHeight)) + 1;
   }

   private BufferedImage createMipLevel(int mipLevel, BufferedImage previousLevel) {
      if (mipLevel > 0 && previousLevel != null) {
         // Downsample the previous level instead of rasterizing the text again
         // with a smaller font: bold glyphs overhang their reserved cell and
         // would bleed into neighbouring glyphs at reduced sizes.
         int size = Math.max(1, previousLevel.getWidth() / 2);
         BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
         for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
               image.setRGB(x, y, averagePixel(previousLevel, x * 2, y * 2));
            }
         }
         return image;
      }
      int size = Math.max(1, this.atlasSize);
      BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
      Graphics2D graphics = image.createGraphics();
      try {
         graphics.setFont(this.font);
         graphics.setColor(Color.WHITE);
         configureGraphics(graphics);
         FontMetrics metrics = graphics.getFontMetrics();
         int padding = 2;
         IntIterator codePoints = this.glyphs.keySet().iterator();
         while (codePoints.hasNext()) {
            int codePoint = codePoints.nextInt();
            Glyph glyph = this.glyphs.get(codePoint);
            graphics.drawString(new String(Character.toChars(codePoint)), glyph.x + padding, glyph.y + metrics.getAscent());
         }
      } finally {
         graphics.dispose();
      }
      return image;
   }

   private static int averagePixel(BufferedImage image, int startX, int startY) {
      int alpha = 0;
      int red = 0;
      int green = 0;
      int blue = 0;
      int count = 0;
      for (int y = startY; y < startY + 2 && y < image.getHeight(); y++) {
         for (int x = startX; x < startX + 2 && x < image.getWidth(); x++) {
            int argb = image.getRGB(x, y);
            int pixelAlpha = argb >>> 24;
            // Premultiply so transparent texels do not darken the edges.
            alpha += pixelAlpha;
            red += (argb >>> 16 & 255) * pixelAlpha;
            green += (argb >>> 8 & 255) * pixelAlpha;
            blue += (argb & 255) * pixelAlpha;
            count++;
         }
      }
      if (count == 0 || alpha == 0) {
         return 0;
      }
      return alpha / count << 24 | red / alpha << 16 | green / alpha << 8 | blue / alpha;
   }

   private static void configureGraphics(Graphics2D graphics) {
      graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
      graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
   }

   private static int align(int value, int alignment) {
      return (value + alignment - 1) / alignment * alignment;
   }

   public void uploadTexture() {
      NativeImage[] mipImages = new NativeImage[2];
      try {
         BufferedImage previousLevel = null;
         for (int level = 0; level < mipImages.length; level++) {
            previousLevel = this.createMipLevel(level, previousLevel);
            mipImages[level] = toNativeImage(previousLevel);
         }
         ClientAccess.mc().getTextureManager().register(ATLAS_TEXTURE, new MipmapFontTexture(() -> ATLAS_LABEL, mipImages));
      } catch (Exception exception) {
         for (NativeImage image : mipImages) {
            if (image != null) {
               image.close();
            }
         }
         throw new RuntimeException(exception);
      }
   }

   private static NativeImage toNativeImage(BufferedImage image) throws IOException {
      ByteArrayOutputStream output = new ByteArrayOutputStream();
      if (!ImageIO.write(image, "png", output)) {
         throw new IOException("No PNG writer is available");
      }
      ByteBuffer buffer = BufferUtils.createByteBuffer(output.size()).put(output.toByteArray());
      buffer.flip();
      return NativeImage.read(buffer);
   }

   public float drawGlyph(PoseStack poses, VertexConsumer consumer, int codePoint, float x, float y, int argb) {
      Glyph glyph = this.glyphs.get(codePoint);
      if (glyph == null) {
         // Same fallback as getGlyphWidth: draw the placeholder so the advance
         // that layout reserved for this character is not left as a blank gap.
         glyph = this.glyphs.get('?');
      }
      if (glyph == null) {
         return 0.0F;
      }
      float z = FontRenderer.getZOffset();
      consumer.addVertex(poses.last(), x, y + glyph.height, z).setColor(argb).setUv(glyph.minimumUv.u, glyph.maximumUv.v);
      consumer.addVertex(poses.last(), x + glyph.width, y + glyph.height, z).setColor(argb).setUv(glyph.maximumUv.u, glyph.maximumUv.v);
      consumer.addVertex(poses.last(), x + glyph.width, y, z).setColor(argb).setUv(glyph.maximumUv.u, glyph.minimumUv.v);
      consumer.addVertex(poses.last(), x, y, z).setColor(argb).setUv(glyph.minimumUv.u, glyph.minimumUv.v);
      return this.getAdvance(glyph);
   }

   private float getAdvance(Glyph glyph) {
      // Bold and italic ink overhangs the measured bounds; keeping the full
      // padding as advance makes neighbouring glyphs overlap (visible
      // artifacts), so only reserve half of it for those styles.
      boolean overhangs = this.font.isBold() || this.font.isItalic();
      return glyph.width - (overhangs ? 4.0F : 8.0F);
   }

   public float getGlyphWidth(int codePoint) {
      Glyph glyph = this.glyphs.get(codePoint);
      if (glyph == null) {
         glyph = this.glyphs.get('?');
      }
      return glyph == null ? 0.0F : this.getAdvance(glyph);
   }

   public int getHeight() {
      return this.fontHeight;
   }

   private record Uv(float u, float v) {}
   private record Glyph(int x, int y, int width, int height, Uv minimumUv, Uv maximumUv) {}
}
