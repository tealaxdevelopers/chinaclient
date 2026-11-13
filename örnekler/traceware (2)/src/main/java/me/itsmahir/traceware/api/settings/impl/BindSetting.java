package me.itsmahir.traceware.api.settings.impl;

import lombok.Getter;
import lombok.Setter;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.impl.misc.SettingChangeEvent;
import me.itsmahir.traceware.api.settings.Setting;

@Getter @Setter
public class BindSetting extends Setting {

    public enum Mode {
        TOGGLE,
        HOLD
    }

    private int value;
    private final int defaultValue;
    private Mode mode;

    public BindSetting(String name, String description, int value) {
        super(name, name, description, new Setting.Visibility());
        this.value = value;
        this.defaultValue = value;
        this.mode = Mode.TOGGLE;
    }

    public BindSetting(String name, String tag, String description, int value) {
        super(name, tag, description, new Setting.Visibility());
        this.value = value;
        this.defaultValue = value;
        this.mode = Mode.TOGGLE;
    }

    public BindSetting(String name, String description, Setting.Visibility visibility, int value) {
        super(name, name, description, visibility);
        this.value = value;
        this.defaultValue = value;
        this.mode = Mode.TOGGLE;
    }

    public BindSetting(String name, String tag, String description, Setting.Visibility visibility, int value) {
        super(name, tag, description, visibility);
        this.value = value;
        this.defaultValue = value;
        this.mode = Mode.TOGGLE;
    }

    public void resetValue() {
        value = defaultValue;
    }

    public void setValue(int value) {
        this.value = value;
        TraceWare.EVENT_HANDLER.post(new SettingChangeEvent(this));
    }

    public void toggleMode() {
        this.mode = (this.mode == Mode.TOGGLE) ? Mode.HOLD : Mode.TOGGLE;
        TraceWare.EVENT_HANDLER.post(new SettingChangeEvent(this));
    }

    public boolean isHold() {
        return this.mode == Mode.HOLD;
    }

    public boolean isToggle() {
        return this.mode == Mode.TOGGLE;
    }

    public static class Visibility extends Setting.Visibility {
        private final BindSetting value;
        private final int targetValue;

        public Visibility(BindSetting value, int targetValue) {
            super(value);
            this.value = value;
            this.targetValue = targetValue;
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

            setVisible(value.getValue() == targetValue);
        }
    }
}