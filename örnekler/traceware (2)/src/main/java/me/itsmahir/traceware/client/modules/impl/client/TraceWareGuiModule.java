package me.itsmahir.traceware.client.modules.impl.client;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.client.gui.TraceWareGuiScreen;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.client.modules.impl.client.manager.ManagerModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.ColorSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.settings.impl.StringSetting;
import org.lwjgl.glfw.GLFW;

import java.awt.*;

@RegisterModule(name = "UI", description = "Allows you to change and interact with the client's modules and settings through a GUI.", category = Module.Category.CLIENT, drawn = false, bind = GLFW.GLFW_KEY_RIGHT_SHIFT)
public class TraceWareGuiModule extends Module {

    public CategorySetting generalCategory = new CategorySetting("General", "General settings for the GUI.");
    public ColorSetting color = new ColorSetting("Color", "The color that will be used in the GUI.", new CategorySetting.Visibility(generalCategory), new ColorSetting.Color(new Color(130, 202, 255), true, false));
    public ModeSetting frameDisplay = new ModeSetting("FrameDisplay", "The way categories are displayed in the frame headers.", new CategorySetting.Visibility(generalCategory), "Count", new String[]{"None", "Icons", "Count"});
    public NumberSetting scale = new NumberSetting("Scale", "The scale of the GUI. Requires reopening GUI to apply.", new CategorySetting.Visibility(generalCategory), 1.0f, 0.5f, 3.0f);
    public NumberSetting scrollSpeed = new NumberSetting("ScrollSpeed", "The speed at which the scrolling of the frames will be at.", new CategorySetting.Visibility(generalCategory), 15, 1, 50);
    public BooleanSetting buttonIndicator = new BooleanSetting("ButtonIndicator", "Shows an indicator line on module buttons with open settings.", new CategorySetting.Visibility(generalCategory), true);
    public BooleanSetting showDescription = new BooleanSetting("ShowDescription", "Shows description for hovered elements.", new CategorySetting.Visibility(generalCategory), true);
    public BooleanSetting mouseScroll = new BooleanSetting("MouseScroll", "Enables scrolling the GUI with mouse wheel.", new CategorySetting.Visibility(generalCategory), false);

    public CategorySetting visualsCategory = new CategorySetting("Visuals", "Visual settings for the GUI.");
    public BooleanSetting shader = new BooleanSetting("Shader", "Applies the Smoke shader to active buttons and category headers.", new CategorySetting.Visibility(visualsCategory), false);
    public NumberSetting shaderSpeed = new NumberSetting("ShaderSpeed", "Speed", "The speed of the shader animation.", new CategorySetting.ChainedVisibility(visualsCategory, shader, true), 1.0f, 0.1f, 10.0f);
    public BooleanSetting sounds = new BooleanSetting("Sounds", "Plays Minecraft UI sounds when interacting with the client's GUI.", new CategorySetting.Visibility(visualsCategory), true);
    public NumberSetting hoverAlpha = new NumberSetting("Alpha", "The accent color alpha when not hovering a button.", new CategorySetting.Visibility(visualsCategory), 180, 0, 255);
    public NumberSetting alpha = new NumberSetting("HoverAlpha", "The accent color alpha when hovering a button.", new CategorySetting.Visibility(visualsCategory), 240, 0, 255);
    public BooleanSetting openCloseChange = new BooleanSetting("OpenCloseChange", "Customizes the icon shown on module buttons.", new CategorySetting.Visibility(visualsCategory), false);
    public StringSetting open = new StringSetting("Open", "The icon displayed on module buttons when expanded.", new CategorySetting.ChainedVisibility(visualsCategory, openCloseChange, true), "+");
    public StringSetting close = new StringSetting("Close", "The icon displayed on module buttons when collapsed.", new CategorySetting.ChainedVisibility(visualsCategory, openCloseChange, true), "-");
    public StringSetting moduleButton = new StringSetting("ModuleButton", "The icon always displayed on module buttons.", new CategorySetting.Visibility(visualsCategory), "…");
    public BooleanSetting devSettings = new BooleanSetting("DevSettings", "Uses the manually configured top colors for the frame headers.", new CategorySetting.Visibility(visualsCategory), false);
    public NumberSetting topRed = new NumberSetting("TopRed", "The red component of the frame header color.", new CategorySetting.ChainedVisibility(visualsCategory, devSettings, true), 255, 0, 255);
    public NumberSetting topGreen = new NumberSetting("TopGreen", "The green component of the frame header color.", new CategorySetting.ChainedVisibility(visualsCategory, devSettings, true), 0, 0, 255);
    public NumberSetting topBlue = new NumberSetting("TopBlue", "The blue component of the frame header color.", new CategorySetting.ChainedVisibility(visualsCategory, devSettings, true), 0, 0, 255);
    public NumberSetting topAlpha = new NumberSetting("TopAlpha", "The alpha component of the frame header color.", new CategorySetting.ChainedVisibility(visualsCategory, devSettings, true), 255, 0, 255);
    public ColorSetting topGradient = new ColorSetting("TopGradient", "The top color of the background gradient.", new CategorySetting.Visibility(visualsCategory), new ColorSetting.Color(new Color(0, 0, 0, 80), false, false));
    public ColorSetting bottomGradient = new ColorSetting("BottomGradient", "The bottom color of the background gradient.", new CategorySetting.Visibility(visualsCategory), new ColorSetting.Color(new Color(0, 0, 0, 120), false, false));
    public ColorSetting background = new ColorSetting("Background", "The background color of the frame dropdown areas.", new CategorySetting.Visibility(visualsCategory), new ColorSetting.Color(new Color(0, 0, 0, 100), false, false));

    @Override
    public void onEnable() {
        if (mc.player == null) {
            setToggled(false);
            return;
        }

        // Check if scale has changed, if so recreate the GUI
        if (TraceWare.ZEN_GUI.getCurrentScale() != scale.getValue().floatValue()) {
            TraceWare.ZEN_GUI = new TraceWareGuiScreen();
        }

        TraceWare.ZEN_GUI.resetSlide();
        mc.setScreen(TraceWare.ZEN_GUI);
    }

    @Override
    public void onDisable() {
        if (mc.currentScreen instanceof TraceWareGuiScreen) {
            ((TraceWareGuiScreen) mc.currentScreen).close();
        } else {
            mc.setScreen(null);
        }
    }

    public boolean isRainbow() {
        if(color.isSync()) return TraceWare.MODULE_MANAGER.getModule(ManagerModule.class).getColorComponent().color.isRainbow();
        return color.isRainbow();
    }
}