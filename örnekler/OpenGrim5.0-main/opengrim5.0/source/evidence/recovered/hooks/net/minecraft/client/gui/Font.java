 
















package net.minecraft.client.gui;

import a.Li;
import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import java.util.List;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringDecomposer;

public class Font {
    private static final float EFFECT_DEPTH = 0.01f;
    private static final float OVER_EFFECT_DEPTH = 0.01f;
    private static final float UNDER_EFFECT_DEPTH = -0.01f;
    public static final float SHADOW_DEPTH = 0.03f;
    public final int lineHeight;
    private final RandomSource random = RandomSource.create();
    private final Provider provider;
    private final StringSplitter splitter;

    public Font(Provider provider) {
        this.lineHeight = 9;
        this.provider = provider;
        this.splitter = new StringSplitter((n, style) -> this.getGlyphSource(style.getFont()).getGlyph(n).info().getAdvance(style.isBold()));
    }

    public List<FormattedCharSequence> split(FormattedText formattedText, int n) {
        return Language.getInstance().getVisualOrder(this.splitter.splitLines(formattedText, n, Style.EMPTY));
    }

    public int width(String string) {
        return Mth.ceil((float)this.splitter.stringWidth(string));
    }

    public int width(FormattedText formattedText) {
        FormattedText formattedText2 = formattedText;
        formattedText = Li.a(formattedText2);
        return Mth.ceil((float)this.splitter.stringWidth(formattedText));
    }

    public int width(FormattedCharSequence formattedCharSequence) {
        return Mth.ceil((float)this.splitter.stringWidth(formattedCharSequence));
    }

    private GlyphSource getGlyphSource(FontDescription fontDescription) {
        return this.provider.glyphs(fontDescription);
    }

    public boolean isBidirectional() {
        return Language.getInstance().isDefaultRightToLeft();
    }

    public String bidirectionalShaping(String string) {
        try {
            Bidi bidi = new Bidi(new ArabicShaping(8).shape(string), 127);
            bidi.setReorderingMode(0);
            return bidi.writeReordered(2);
        }
        catch (ArabicShapingException arabicShapingException) {
            return string;
        }
    }

    public PreparedText prepareText(FormattedCharSequence formattedCharSequence, float f, float f2, int n, boolean bl, boolean bl2, int n2) {
        PreparedTextBuilder preparedTextBuilder = new PreparedTextBuilder(this, f, f2, n, n2, bl, bl2);
        formattedCharSequence.accept((FormattedCharSink)preparedTextBuilder);
        return preparedTextBuilder;
    }

    public PreparedText prepareText(String string, float f, float f2, int n, boolean bl, int n2) {
        if (this.isBidirectional()) {
            string = this.bidirectionalShaping(string);
        }
        PreparedTextBuilder preparedTextBuilder = new PreparedTextBuilder(this, f, f2, n, n2, bl, false);
        StringDecomposer.iterateFormatted(string, Style.EMPTY, (FormattedCharSink)preparedTextBuilder);
        return preparedTextBuilder;
    }

    public PreparedText prepare8xTextOutline(FormattedCharSequence formattedCharSequence, float f, float f2, int n) {
        PreparedTextBuilder preparedTextBuilder = new PreparedTextBuilder(this, 0.0f, 0.0f, n, false, false);
        for (int i = -1; i <= 1; ++i) {
            for (int j = -1; j <= 1; ++j) {
                if (i == 0 && j == 0) continue;
                float[] fArray = new float[]{f};
                int n2 = i;
                int n3 = j;
                formattedCharSequence.accept((n4, style, n5) -> {
                    boolean bl = style.isBold();
                    BakedGlyph bakedGlyph = this.getGlyph(n5, style);
                    preparedTextBuilder.x = fArray[0] + (float)n2 * bakedGlyph.info().getShadowOffset();
                    preparedTextBuilder.y = f2 + (float)n3 * bakedGlyph.info().getShadowOffset();
                    fArray[0] = fArray[0] + bakedGlyph.info().getAdvance(bl);
                    return preparedTextBuilder.accept(n4, style.withColor(n), bakedGlyph);
                });
            }
        }
        preparedTextBuilder.discardEffects();
        return preparedTextBuilder;
    }

    public StringSplitter getSplitter() {
        return this.splitter;
    }

    public List<FormattedText> splitIgnoringLanguage(FormattedText formattedText, int n) {
        return this.splitter.splitLines(formattedText, n, Style.EMPTY);
    }

    public int wordWrapHeight(FormattedText formattedText, int n) {
        return 9 * this.splitter.splitLines(formattedText, n, Style.EMPTY).size();
    }

    public FormattedText substrByWidth(FormattedText formattedText, int n) {
        return this.splitter.headByWidth(formattedText, n, Style.EMPTY);
    }

    public String plainSubstrByWidth(String string, int n, boolean bl) {
        return bl ? this.splitter.plainTailByWidth(string, n, Style.EMPTY) : this.splitter.plainHeadByWidth(string, n, Style.EMPTY);
    }

    public String plainSubstrByWidth(String string, int n) {
        return this.splitter.plainHeadByWidth(string, n, Style.EMPTY);
    }

    private BakedGlyph getGlyph(int n, Style style) {
        GlyphSource glyphSource = this.getGlyphSource(style.getFont());
        BakedGlyph bakedGlyph = glyphSource.getGlyph(n);
        if (style.isObfuscated() && n != 32) {
            int n2 = Mth.ceil((float)bakedGlyph.info().getAdvance(false));
            bakedGlyph = glyphSource.getRandomGlyph(this.random, n2);
        }
        return bakedGlyph;
    }
}
