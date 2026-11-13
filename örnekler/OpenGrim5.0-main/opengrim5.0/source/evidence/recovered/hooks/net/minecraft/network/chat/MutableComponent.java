 
















package net.minecraft.network.chat;

import a.Li;
import b.b;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.util.FormattedCharSequence;

public final class MutableComponent
implements Component {
    private final ComponentContents contents;
    private final List<Component> siblings;
    private Style style;
    private FormattedCharSequence visualOrderText = FormattedCharSequence.EMPTY;
    private Language decomposedWith;

    MutableComponent(ComponentContents componentContents, List<Component> list, Style style) {
        this.contents = componentContents;
        this.siblings = list;
        this.style = style;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof MutableComponent)) return false;
        MutableComponent mutableComponent = (MutableComponent)object;
        if (!this.contents.equals((Object)mutableComponent.contents)) return false;
        if (!this.style.equals((Object)mutableComponent.style)) return false;
        if (!this.siblings.equals(mutableComponent.siblings)) return false;
        return true;
    }

    public String toString() {
        boolean bl;
        StringBuilder stringBuilder = new StringBuilder(this.contents.toString());
        boolean bl2 = !this.style.isEmpty();
        boolean bl3 = bl = !this.siblings.isEmpty();
        if (bl2 || bl) {
            stringBuilder.append('[');
            if (bl2) {
                stringBuilder.append("style=");
                stringBuilder.append(this.style);
            }
            if (bl2 && bl) {
                stringBuilder.append(", ");
            }
            if (bl) {
                stringBuilder.append("siblings=");
                stringBuilder.append(this.siblings);
            }
            stringBuilder.append(']');
        }
        return stringBuilder.toString();
    }

    public MutableComponent append(String string) {
        if (string.isEmpty()) {
            return this;
        }
        return this.append(Component.literal((String)string));
    }

    public MutableComponent append(Component component) {
        this.siblings.add(component);
        return this;
    }

    public int hashCode() {
        int n = 1;
        n = 31 * n + this.contents.hashCode();
        n = 31 * n + this.style.hashCode();
        n = 31 * n + this.siblings.hashCode();
        return n;
    }

    public static MutableComponent create(ComponentContents componentContents) {
        return new MutableComponent(componentContents, Lists.newArrayList(), Style.EMPTY);
    }

    public ComponentContents getContents() {
        return this.contents;
    }

    public MutableComponent withStyle(Style style) {
        this.setStyle(style.applyTo(this.getStyle()));
        return this;
    }

    public MutableComponent withStyle(ChatFormatting ... chatFormattingArray) {
        this.setStyle(this.getStyle().applyFormats(chatFormattingArray));
        return this;
    }

    public MutableComponent withStyle(ChatFormatting chatFormatting) {
        this.setStyle(this.getStyle().applyFormat(chatFormatting));
        return this;
    }

    public MutableComponent withStyle(UnaryOperator<Style> unaryOperator) {
        this.setStyle((Style)unaryOperator.apply(this.getStyle()));
        return this;
    }

    public Style getStyle() {
        return this.style;
    }

    public List<Component> getSiblings() {
        return this.siblings;
    }

    public FormattedCharSequence getVisualOrderText() {
        b b2 = new b(true);
        Component component = this;
        FormattedText formattedText = Li.a((FormattedText)component);
        if (formattedText != component) {
            b2.d((Object)Language.getInstance().getVisualOrder(formattedText));
        }
        if (b2.a()) {
            return (FormattedCharSequence)b2.b();
        }
        Language language = Language.getInstance();
        if (this.decomposedWith != language) {
            this.visualOrderText = language.getVisualOrder((FormattedText)this);
            this.decomposedWith = language;
        }
        return this.visualOrderText;
    }

    public MutableComponent withoutShadow() {
        this.setStyle(this.getStyle().withoutShadow());
        return this;
    }

    public MutableComponent withColor(int n) {
        this.setStyle(this.getStyle().withColor(n));
        return this;
    }

    public MutableComponent withColor(TextColor textColor) {
        this.setStyle(this.getStyle().withColor(textColor));
        return this;
    }

    public MutableComponent setStyle(Style style) {
        this.style = style;
        return this;
    }
}
