package me.itsmahir.traceware.client.modules;

import lombok.Getter;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.impl.misc.ToggleModuleEvent;
import me.itsmahir.traceware.api.settings.Setting;
import me.itsmahir.traceware.client.modules.impl.miscellaneous.AnnouncerModule;
import me.itsmahir.traceware.api.settings.impl.*;
import me.itsmahir.traceware.api.utils.IMinecraft;
import me.itsmahir.traceware.api.utils.animations.Animation;
import me.itsmahir.traceware.api.utils.animations.Easing;
import me.itsmahir.traceware.api.utils.chat.ChatUtils;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

@Getter
public abstract class Module implements IMinecraft {

    private final String name, description;
    private final Category category;

    private final boolean persistent;
    private boolean toggled;
    private final List<Setting> settings;

    public BooleanSetting drawn;
    public BindSetting bind;

    private final Animation animationOffset;

    public Module() {
        RegisterModule annotation = getClass().getAnnotation(RegisterModule.class);

        name = annotation.name();
        description = annotation.description();
        category = annotation.category();
        persistent = annotation.persistent();
        toggled = annotation.toggled();
        settings = new ArrayList<>();
        animationOffset = new Animation(300, Easing.Method.EASE_OUT_CUBIC);

        drawn = new BooleanSetting("Drawn", "Renders the module's name on the HUD's module list.", annotation.drawn());
        bind = new BindSetting("Bind", "The keybind that toggles the module on and off.", annotation.bind());

        if (persistent) toggled = true;
        if (toggled) {
            TraceWare.EVENT_HANDLER.subscribe(this);
        }
    }

    public void addSetting(Setting setting) {
        this.settings.add(setting);
    }

    public boolean getNull() {
        return (mc.player == null || mc.world == null);
    }

    public void onEnable() {}
    public void onDisable() {}

    public String getMetaData() {
        return "";
    }

    public void setToggled(boolean toggled) {
        setToggled(toggled, true);
    }

    public void setToggled(boolean toggled, boolean notify) {
        if (persistent) return;
        if (toggled == this.toggled) return;

        this.toggled = toggled;
        TraceWare.EVENT_HANDLER.post(new ToggleModuleEvent(this, this.toggled));

        if (this.toggled) {
            animationOffset.setEasing(Easing.Method.EASE_OUT_CUBIC);

            if (notify) {
                AnnouncerModule notifications = TraceWare.MODULE_MANAGER.getModule(AnnouncerModule.class);
                if (notifications != null && notifications.isToggled() && notifications.modules.getValue()) {
                    TraceWare.CHAT_MANAGER.message(
                            "" + Formatting.WHITE + Formatting.BOLD + name + Formatting.RESET
                                    + ChatUtils.getSecondary() + " " + Formatting.GREEN + "enabled",
                            "toggle-" + getName().toLowerCase()
                    );
                }
            }

            onEnable();
            if (this.toggled) TraceWare.EVENT_HANDLER.subscribe(this);
        } else {
            animationOffset.setEasing(Easing.Method.EASE_IN_CUBIC);

            TraceWare.EVENT_HANDLER.unsubscribe(this);
            onDisable();

            if (notify) {
                AnnouncerModule notifications = TraceWare.MODULE_MANAGER.getModule(AnnouncerModule.class);
                if (notifications != null && notifications.isToggled() && notifications.modules.getValue()) {
                    TraceWare.CHAT_MANAGER.message(
                            "" + Formatting.WHITE + Formatting.BOLD + name + Formatting.RESET
                                    + ChatUtils.getSecondary() + " " + Formatting.RED + "disabled",
                            "toggle-" + getName().toLowerCase()
                    );
                }
            }
        }
    }

    public int getBind() {
        return bind.getValue();
    }

    public void setBind(int bind) {
        this.bind.setValue(bind);
    }

    public void resetValues() {
        for (Setting uncastedSetting : settings) {
            if (uncastedSetting instanceof BooleanSetting setting) setting.resetValue();
            if (uncastedSetting instanceof NumberSetting setting) setting.resetValue();
            if (uncastedSetting instanceof ModeSetting setting) setting.resetValue();
            if (uncastedSetting instanceof StringSetting setting) setting.resetValue();
            if (uncastedSetting instanceof BindSetting setting) setting.resetValue();
            if (uncastedSetting instanceof WhitelistSetting setting) setting.clear();
            if (uncastedSetting instanceof ColorSetting setting) setting.resetValue();
        }
    }

    public Setting getSetting(String name) {
        return settings.stream().filter(s -> s.getName().equalsIgnoreCase(name) && !(s instanceof CategorySetting)).findFirst().orElse(null);
    }

    @Getter
    public enum Category {
        CLIENT("Client", "\u2749"),
        COMBAT("Combat", "\u2694"),
        MISCELLANEOUS("Misc", "\u2699"), // Miscellaneous
        VISUALS("Render", "\uD83D\uDC41"), // Visuals
        MOVEMENT("Movement", "\uD83C\uDFC3"),
        PLAYER("Player", "\uD83D\uDC64");

        private final String name;
        private final String icon;

        Category(String name, String icon) {
            this.name = name;
            this.icon = icon;
        }
    }
}