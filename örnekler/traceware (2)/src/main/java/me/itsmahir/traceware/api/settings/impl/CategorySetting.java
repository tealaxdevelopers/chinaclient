package me.itsmahir.traceware.api.settings.impl;

import lombok.Getter;
import lombok.Setter;
import me.itsmahir.traceware.api.settings.Setting;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;

@Getter @Setter
public class CategorySetting extends Setting {

    private boolean open = false;

    public CategorySetting(String name, String description) {
        super(name, name, description, new Setting.Visibility());
    }

    public CategorySetting(String name, String tag, String description) {
        super(name, tag, description, new Setting.Visibility());
    }

    public CategorySetting(String name, String description, Setting.Visibility visibility) {
        super(name, name, description, visibility);
    }

    public CategorySetting(String name, String tag, String description, Setting.Visibility visibility) {
        super(name, tag, description, visibility);
    }

    public static class Visibility extends Setting.Visibility {
        private final CategorySetting value;

        public Visibility(CategorySetting value) {
            super(value);
            this.value = value;
        }

        @Override
        public void update() {
            if (value.getVisibility() != null) {
                value.getVisibility().update();
                if (!value.getVisibility().isVisible()) {
                    setVisible(false);
                    return;
                }
            }

            // Always visible in ClickGUI - category doesn't need to be "open"
            setVisible(true);
        }

        public boolean isVisibleIgnoreOpen() {
            if (value.getVisibility() != null) {
                value.getVisibility().update();
                if (!value.getVisibility().isVisible()) {
                    return false;
                }
            }
            return true;
        }
    }

    public static class ChainedVisibility extends Visibility {
        private final BooleanSetting booleanSetting;
        private final boolean targetValue;

        public ChainedVisibility(CategorySetting category, BooleanSetting booleanSetting, boolean targetValue) {
            super(category);
            this.booleanSetting = booleanSetting;
            this.targetValue = targetValue;
        }

        @Override
        public void update() {
            super.update();
            if (isVisible()) {
                setVisible(booleanSetting.getValue() == targetValue);
            }
        }

        @Override
        public boolean isVisibleIgnoreOpen() {
            if (!super.isVisibleIgnoreOpen()) return false;
            return booleanSetting.getValue() == targetValue;
        }
    }
}