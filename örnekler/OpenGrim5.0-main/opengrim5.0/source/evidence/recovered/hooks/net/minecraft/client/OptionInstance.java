 
















package net.minecraft.client;

import b.b;
import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

public final class OptionInstance<T> {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Enum<Boolean> BOOLEAN_VALUES = new Enum((List)ImmutableList.of((Object)Boolean.TRUE, (Object)Boolean.FALSE), (Codec)Codec.BOOL);
    public static final CaptionBasedToString<Boolean> BOOLEAN_TO_STRING = (component, bl) -> bl != false ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
    public static final ValueUpdateListener<Object> NO_ACTION = object -> {};
    private final TooltipSupplier<T> tooltip;
    private final Function<T, Component> toString;
    private final ValueSet<T> values;
    private final Codec<T> codec;
    private final T initialValue;
    private final ValueUpdateListener<? super T> onValueUpdate;
    private final Component caption;
    private T value;

    public OptionInstance(String string, TooltipSupplier<T> tooltipSupplier, CaptionBasedToString<T> captionBasedToString, ValueSet<T> valueSet, T t, ValueUpdateListener<? super T> valueUpdateListener) {
        this(string, (TooltipSupplier<? super T>)tooltipSupplier, (CaptionBasedToString<? super T>)captionBasedToString, (ValueSet<? super T>)valueSet, (Codec<? super T>)valueSet.codec(), (T)t, valueUpdateListener);
    }

    public OptionInstance(String string, TooltipSupplier<T> tooltipSupplier, CaptionBasedToString<T> captionBasedToString, ValueSet<T> valueSet, Codec<T> codec, T t, ValueUpdateListener<? super T> valueUpdateListener) {
        this.caption = Component.translatable((String)string);
        this.tooltip = tooltipSupplier;
        this.toString = object -> captionBasedToString.toString(this.caption, object);
        this.values = valueSet;
        this.codec = codec;
        this.initialValue = t;
        this.onValueUpdate = valueUpdateListener;
        this.value = this.initialValue;
    }

    public T get() {
        return this.value;
    }

    public String toString() {
        return this.caption.getString();
    }

    public ValueSet<T> values() {
        return this.values;
    }

    public void set(T t) {
        b b2 = new b(true);
        if (!Minecraft.getInstance().isRunning()) {
            this.value = t;
        } else if (!Objects.equals(this.value, t)) {
            this.value = t;
            this.onValueUpdate.valueChanged(t);
        }
        b2.c(true);
        if (b2.a()) {
            return;
        }
        Object object = this.values.validateValue(t).orElseGet(() -> {
            LOGGER.error("Illegal option value {} for {}", t, (Object)this.caption.getString());
            return this.initialValue;
        });
        if (!Minecraft.getInstance().isRunning()) {
            this.value = object;
            return;
        }
        if (!Objects.equals(this.value, object)) {
            this.value = object;
            this.onValueUpdate.valueChanged(object);
        }
    }

    public AbstractWidget createButton(Options options, int n, int n2, int n3, ValueUpdateListener<? super T> valueUpdateListener) {
        return (AbstractWidget)this.values.createButton(this.tooltip, options, n, n2, n3, valueUpdateListener).apply(this);
    }

    public AbstractWidget createButton(Options options, int n, int n2, int n3) {
        return this.createButton(options, n, n2, n3, NO_ACTION);
    }

    public AbstractWidget createButton(Options options) {
        return this.createButton(options, 0, 0, 150);
    }

    public Codec<T> codec() {
        return this.codec;
    }

    public static OptionInstance<Boolean> createBoolean(String string, boolean bl, ValueUpdateListener<? super Boolean> valueUpdateListener) {
        return OptionInstance.createBoolean(string, OptionInstance.noTooltip(), bl, valueUpdateListener);
    }

    public static OptionInstance<Boolean> createBoolean(String string, TooltipSupplier<Boolean> tooltipSupplier, boolean bl) {
        return OptionInstance.createBoolean(string, tooltipSupplier, bl, NO_ACTION);
    }

    public static OptionInstance<Boolean> createBoolean(String string, TooltipSupplier<Boolean> tooltipSupplier, boolean bl, ValueUpdateListener<? super Boolean> valueUpdateListener) {
        return OptionInstance.createBoolean(string, tooltipSupplier, BOOLEAN_TO_STRING, bl, valueUpdateListener);
    }

    public static OptionInstance<Boolean> createBoolean(String string, boolean bl) {
        return OptionInstance.createBoolean(string, OptionInstance.noTooltip(), bl, NO_ACTION);
    }

    public static OptionInstance<Boolean> createBoolean(String string, TooltipSupplier<Boolean> tooltipSupplier, CaptionBasedToString<Boolean> captionBasedToString, boolean bl, ValueUpdateListener<? super Boolean> valueUpdateListener) {
        return new OptionInstance<Boolean>(string, tooltipSupplier, captionBasedToString, (ValueSet<Boolean>)BOOLEAN_VALUES, bl, (ValueUpdateListener<Boolean>)valueUpdateListener);
    }

    public static <T> TooltipSupplier<T> cachedConstantTooltip(Component component) {
        return object -> Tooltip.create((Component)component);
    }

    public static <T> TooltipSupplier<T> noTooltip() {
        return object -> null;
    }
}
