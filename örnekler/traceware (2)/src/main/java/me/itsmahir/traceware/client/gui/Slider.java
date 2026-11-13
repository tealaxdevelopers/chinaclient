package me.itsmahir.traceware.client.gui;

import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import net.minecraft.client.gui.DrawContext;

public class Slider extends Button {

    private final NumberSetting setting;
    private final Number min;
    private final Number max;
    private final int difference;
    private boolean dragging;

    public Slider(NumberSetting setting) {
        super(setting.getName());
        this.setting = setting;
        this.min = setting.getMinimum();
        this.max = setting.getMaximum();
        this.difference = this.max.intValue() - this.min.intValue();
        this.width = 15;
    }

    @Override
    public void drawScreen(DrawContext context, int mouseX, int mouseY, float partialTicks) {
        this.dragSetting(mouseX, mouseY);
        float hf = this.getHoverFactor(mouseX, mouseY);
        boolean atMin = this.setting.getValue().floatValue() <= this.min.floatValue();
        RenderUtil.drawRect(context, this.x, this.y, this.x + this.width + 7.4f, this.y + this.height - 0.5f,
            Style.buttonColor(!atMin, hf));

        int fillColor = Style.lerpColor(
            Style.getColorWithAlpha(GuiScreen.gui().hoverAlpha.getValue()).getRGB(),
            Style.getColorWithAlpha(GuiScreen.gui().alpha.getValue()).getRGB(), hf);
        RenderUtil.drawRect(context, this.x, this.y,
            atMin
                ? this.x
                : this.x + (this.width + 7.4f) * this.partialMultiplier(),
            this.y + this.height - 0.5f,
            fillColor);

        Style.drawStringWithShadow(context,
            this.getName() + " " + "\u00a77" + this.setting.getValue().doubleValue(),
            this.x + 2.3f,
            this.y - 1.7f - GuiScreen.getTextOffset(),
            atMin ? -5592406 : -1);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (this.isHovering((int) mouseX, (int) mouseY)) {
            this.setSettingFromX(mouseX);
            this.dragging = true;
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int releaseButton) {
        this.dragging = false;
    }

    private void dragSetting(int mouseX, int mouseY) {
        if (this.dragging) {
            this.setSettingFromX(mouseX);
        }
    }

    @Override
    public int getHeight() {
        return 14;
    }

    private void setSettingFromX(double mouseX) {
        float percent = (float) (mouseX - this.x) / (this.width + 7.4f);
        switch (this.setting.getType()) {
            case LONG -> {
                long result = this.min.longValue() + (long) ((float) this.difference * percent);
                this.setting.setValue(result);
            }
            case FLOAT -> {
                float result = this.min.floatValue() + (float) this.difference * percent;
                this.setting.setValue(Math.round(result * 10.0f) / 10.0f);
            }
            case DOUBLE -> {
                double result = this.min.doubleValue() + (double) ((float) this.difference * percent);
                this.setting.setValue(Math.round(10.0 * result) / 10.0);
            }
            default -> {
                int result = this.min.intValue() + (int) ((float) this.difference * percent);
                this.setting.setValue(result);
            }
        }
    }

    private float middle() {
        return this.max.floatValue() - this.min.floatValue();
    }

    private float part() {
        return this.setting.getValue().floatValue() - this.min.floatValue();
    }

    private float partialMultiplier() {
        return this.part() / this.middle();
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
    public void toggle() {
    }
}
