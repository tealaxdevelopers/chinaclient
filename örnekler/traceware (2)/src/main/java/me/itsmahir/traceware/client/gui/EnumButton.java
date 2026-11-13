package me.itsmahir.traceware.client.gui;

import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import net.minecraft.client.gui.DrawContext;

public class EnumButton extends Button {

    private final ModeSetting setting;

    public EnumButton(ModeSetting setting) {
        super(setting.getName());
        this.setting = setting;
        this.width = 15;
    }

    @Override
    public void drawScreen(DrawContext context, int mouseX, int mouseY, float partialTicks) {
        float hf = this.getHoverFactor(mouseX, mouseY);
        RenderUtil.drawRect(context, this.x, this.y, this.x + this.width + 7.4f, this.y + this.height - 0.5f,
            Style.buttonColor(this.getState(), hf));

        Style.drawStringWithShadow(context,
            this.setting.getName() + " " + "\u00a77" + this.currentEnumName(),
            this.x + 2.3f,
            this.y - 1.7f - GuiScreen.getTextOffset(),
            this.getState() ? -1 : -5592406);
    }

    private String currentEnumName() {
        return this.setting.getValue();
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
            if (mouseButton == 0) { // Left click - next mode
                int current = this.setting.getModes().indexOf(this.setting.getValue());
                int next = (current + 1) % this.setting.getModes().size();
                this.setting.setValue(this.setting.getModes().get(next));
                Style.playClickSound();
            } else if (mouseButton == 1) { // Right click - previous mode
                int current = this.setting.getModes().indexOf(this.setting.getValue());
                int previous = (current - 1 + this.setting.getModes().size()) % this.setting.getModes().size();
                this.setting.setValue(this.setting.getModes().get(previous));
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
        // Left click handler - kept for compatibility
        int current = this.setting.getModes().indexOf(this.setting.getValue());
        int next = (current + 1) % this.setting.getModes().size();
        this.setting.setValue(this.setting.getModes().get(next));
    }

    @Override
    public boolean getState() {
        return true;
    }
}
