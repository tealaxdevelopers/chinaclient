package me.itsmahir.traceware.client.gui;

import me.itsmahir.traceware.api.settings.impl.BindSetting;
import me.itsmahir.traceware.api.utils.IMinecraft;
import me.itsmahir.traceware.api.utils.input.KeyboardUtils;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public class BindButton extends Button implements IMinecraft {

    private final BindSetting setting;
    private boolean listening;

    public BindButton(BindSetting setting) {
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
            Style.drawStringWithShadow(context, "Listening...",
                this.x + 2.3f,
                this.y - 1.7f - GuiScreen.getTextOffset(),
                this.getState() ? -1 : -5592406);
        } else {
            // Draw bind key on the left, mode on the right
            String keyName = KeyboardUtils.getKeyName(this.setting.getValue());
            String modeText = "[" + (this.setting.isToggle() ? "Toggle" : "Hold") + "]";
            
            // Calculate text width using Minecraft's text renderer
            float modeWidth = mc.textRenderer.getWidth(modeText);
            
            // Draw key name on the left
            Style.drawStringWithShadow(context, keyName,
                this.x + 2.3f,
                this.y - 1.7f - GuiScreen.getTextOffset(),
                this.getState() ? -1 : -5592406);
            
            // Draw mode on the right side (aligned to right edge)
            Style.drawStringWithShadow(context, "\u00a77" + modeText,
                this.x + this.width + 7.4f - modeWidth - 2.0f,
                this.y - 1.7f - GuiScreen.getTextOffset(),
                this.getState() ? -1 : -5592406);
        }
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

    @Override
    public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (this.isHovering((int) mouseX, (int) mouseY)) {
            if (mouseButton == 0) { // Left click - change bind
                this.listening = !this.listening;
                Style.playClickSound();
            } else if (mouseButton == 1) { // Right click - toggle mode
                this.setting.toggleMode();
                Style.playClickSound();
            }
        }
    }

    @Override
    public void onKeyTyped(int keyCode, int scanCode, int modifiers) {
        if (this.listening) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) {
                // ESC, Backspace, Delete - clear the bind
                this.setting.setValue(0);
                this.listening = false;
                Style.playClickSound();
            } else {
                // Any other key - set as bind
                this.setting.setValue(keyCode);
                this.listening = false;
                Style.playClickSound();
            }
        }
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
}
