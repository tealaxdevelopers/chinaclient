package me.itsmahir.traceware.client.gui;

import me.itsmahir.traceware.api.settings.impl.StringSetting;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public class StringButton extends Button {

    private final StringSetting setting;
    private boolean listening;
    private String currentString = "";

    public StringButton(StringSetting setting) {
        super(setting.getName());
        this.setting = setting;
        this.width = 15;
    }

    @Override
    public void drawScreen(DrawContext context, int mouseX, int mouseY, float partialTicks) {
        float hf = this.getHoverFactor(mouseX, mouseY);
        RenderUtil.drawRect(context, this.x, this.y, this.x + this.width + 7.4f, this.y + this.height - 0.5f,
            Style.buttonColor(this.getState(), hf));

        if (this.listening) {
            Style.drawStringWithShadow(context, this.currentString + "|",
                this.x + 2.3f,
                this.y - 1.7f - GuiScreen.getTextOffset(),
                this.getState() ? -1 : -5592406);
        } else {
            Style.drawStringWithShadow(context,
                this.setting.getName() + " " + "\u00a77" + this.setting.getValue(),
                this.x + 2.3f,
                this.y - 1.7f - GuiScreen.getTextOffset(),
                this.getState() ? -1 : -5592406);
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void onKeyTyped(int keyCode, int scanCode, int modifiers) {
        if (this.listening) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                this.setString("");
                this.listening = false;
            } else if (keyCode == GLFW.GLFW_KEY_ENTER) {
                this.enterString();
            } else if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                this.setString(removeLastChar(this.currentString));
            }
        }
    }

    @Override
    public void onCharTyped(char chr, int modifiers) {
        if (this.listening && isAllowedCharacter(chr)) {
            this.setString(this.currentString + chr);
        }
    }

    private static boolean isAllowedCharacter(char chr) {
        return chr >= ' ' && chr != 127;
    }

    @Override
    public void update() {
        if (this.setting.getVisibility() != null) {
            this.setting.getVisibility().update();
        }
        this.setHidden(!isVisible());
    }

    private boolean isVisible() {
        return this.setting.getVisibility() == null || this.setting.getVisibility().isVisible();
    }

    private void enterString() {
        if (this.currentString.isEmpty()) {
            this.setting.setValue(this.setting.getDefaultValue());
        } else {
            this.setting.setValue(this.currentString);
        }
        this.setString("");
        this.listening = false;
    }

    @Override
    public int getHeight() {
        return 14;
    }

    @Override
    public void toggle() {
        this.listening = !this.listening;
    }

    @Override
    public boolean getState() {
        return !this.listening;
    }

    public void setString(String newString) {
        this.currentString = newString;
    }

    public static String removeLastChar(String str) {
        String output = "";
        if (str != null && str.length() > 0) {
            output = str.substring(0, str.length() - 1);
        }
        return output;
    }
}
