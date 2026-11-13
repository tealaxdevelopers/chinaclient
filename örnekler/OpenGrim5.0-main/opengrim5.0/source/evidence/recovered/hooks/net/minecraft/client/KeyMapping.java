 
















package net.minecraft.client;

import a.Yb;
import a.lV;
import b.b;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

public class KeyMapping
implements Comparable<KeyMapping> {
    private static final Map<String, KeyMapping> ALL = Maps.newHashMap();
    private static final Map<InputConstants.Key, List<KeyMapping>> MAP = Maps.newHashMap();
    private final String name;
    private final InputConstants.Key defaultKey;
    private final Category category;
    public InputConstants.Key key;
    private boolean isDown;
    private int clickCount;
    private final int order;

    public String getName() {
        return this.name;
    }

    public KeyMapping(String string, int n, Category category) {
        this(string, InputConstants.Type.KEYSYM, n, category);
    }

    public KeyMapping(String string, InputConstants.Type type, int n, Category category, int n2) {
        this.name = string;
        this.defaultKey = this.key = type.getOrCreate(n);
        this.category = category;
        this.order = n2;
        ALL.put(string, this);
        this.registerMapping(this.key);
    }

    public KeyMapping(String string, InputConstants.Type type, int n, Category category) {
        this(string, type, n, category, 0);
    }

    public static KeyMapping get(String string) {
        return ALL.get(string);
    }

    @Override
    public int compareTo(KeyMapping keyMapping) {
        if (this.category == keyMapping.category) {
            if (this.order == keyMapping.order) {
                return I18n.get((String)this.name, (Object[])new Object[0]).compareTo(I18n.get((String)keyMapping.name, (Object[])new Object[0]));
            }
            return Integer.compare(this.order, keyMapping.order);
        }
        return Integer.compare(Category.SORT_ORDER.indexOf(this.category), Category.SORT_ORDER.indexOf(keyMapping.category));
    }

    public boolean matches(KeyEvent keyEvent) {
        if (keyEvent.key() == InputConstants.UNKNOWN.getValue()) {
            return this.key.getType() == InputConstants.Type.SCANCODE && this.key.getValue() == keyEvent.scancode();
        }
        return this.key.getType() == InputConstants.Type.KEYSYM && this.key.getValue() == keyEvent.key();
    }

    public boolean matches(InputConstants.Key key) {
        return this.key.equals((Object)key);
    }

    public static void set(InputConstants.Key key, boolean bl) {
        KeyMapping.forAllKeyMappings(key, keyMapping -> keyMapping.setDown(bl));
    }

    public boolean isDefault() {
        return this.key.equals((Object)this.defaultKey);
    }

    protected void release() {
        this.clickCount = 0;
        this.setDown(false);
    }

    public static void setAll() {
        Window window = Minecraft.getInstance().getWindow();
        for (KeyMapping keyMapping : ALL.values()) {
            if (!keyMapping.shouldSetOnIngameFocus()) continue;
            keyMapping.setDown(InputConstants.isKeyDown((Window)window, (int)keyMapping.key.getValue()));
        }
    }

    public void setKey(InputConstants.Key key) {
        this.key = key;
    }

    public Category getCategory() {
        return this.category;
    }

    public InputConstants.Key getDefaultKey() {
        return this.defaultKey;
    }

    public boolean same(KeyMapping keyMapping) {
        return this.key.equals((Object)keyMapping.key);
    }

    public boolean isUnbound() {
        return this.key.equals((Object)InputConstants.UNKNOWN);
    }

    public void setDown(boolean bl) {
        this.isDown = bl;
    }

    public boolean isDown() {
        return this.isDown;
    }

    public String saveString() {
        return this.key.getName();
    }

    public static void releaseAll() {
        for (KeyMapping keyMapping : ALL.values()) {
            keyMapping.release();
        }
    }

    public static void click(InputConstants.Key key) {
        b b2 = new b(true);
        Yb yb = new Yb(lV.P(MAP.getOrDefault(key, List.of())));
        yb.R();
        if (yb.w()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        KeyMapping.forAllKeyMappings(key, keyMapping -> ++keyMapping.clickCount);
    }

    public static void restoreToggleStatesOnScreenClosed() {
        for (KeyMapping keyMapping : ALL.values()) {
            ToggleKeyMapping toggleKeyMapping;
            if (!(keyMapping instanceof ToggleKeyMapping) || !(toggleKeyMapping = (ToggleKeyMapping)keyMapping).shouldRestoreStateOnScreenClosed()) continue;
            toggleKeyMapping.setDown(true);
        }
    }

    public int fabric_getTimesPressed() {
        return this.clickCount;
    }

    protected boolean shouldSetOnIngameFocus() {
        return this.key.getType() == InputConstants.Type.KEYSYM && this.key.getValue() != InputConstants.UNKNOWN.getValue();
    }

    public boolean matchesMouse(MouseButtonEvent mouseButtonEvent) {
        return this.key.getType() == InputConstants.Type.MOUSE && this.key.getValue() == mouseButtonEvent.button();
    }

    public static Supplier<Component> createNameSupplier(String string) {
        KeyMapping keyMapping = ALL.get(string);
        if (keyMapping == null) {
            return () -> Component.translatable((String)string);
        }
        return keyMapping::getTranslatedKeyMessage;
    }

    private void registerMapping(InputConstants.Key key2) {
        MAP.computeIfAbsent(key2, key -> new ArrayList()).add(this);
    }

    public static void resetMapping() {
        MAP.clear();
        for (KeyMapping keyMapping : ALL.values()) {
            keyMapping.registerMapping(keyMapping.key);
        }
    }

    public InputConstants.Key fabric_getBoundKey() {
        return this.key;
    }

    public boolean consumeClick() {
        if (this.clickCount == 0) {
            return false;
        }
        --this.clickCount;
        return true;
    }

    private static void forAllKeyMappings(InputConstants.Key key, Consumer<KeyMapping> consumer) {
        List<KeyMapping> list = MAP.get(key);
        if (list != null && !list.isEmpty()) {
            for (KeyMapping keyMapping : list) {
                consumer.accept(keyMapping);
            }
        }
    }

    public static void resetToggleKeys() {
        for (KeyMapping keyMapping : ALL.values()) {
            if (!(keyMapping instanceof ToggleKeyMapping)) continue;
            ToggleKeyMapping toggleKeyMapping = (ToggleKeyMapping)keyMapping;
            toggleKeyMapping.reset();
        }
    }

    public Component getTranslatedKeyMessage() {
        return this.key.getDisplayName();
    }
}
