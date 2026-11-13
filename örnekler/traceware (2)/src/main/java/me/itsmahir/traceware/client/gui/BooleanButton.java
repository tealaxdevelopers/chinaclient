package me.itsmahir.traceware.client.gui;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import net.minecraft.client.gui.DrawContext;

public class BooleanButton extends Button {

    private final BooleanSetting setting;

    public BooleanButton(BooleanSetting setting) {
        super(setting.getName());
        this.setting = setting;
        this.width = 15;
    }

    @Override
    public void drawScreen(DrawContext context, int mouseX, int mouseY, float partialTicks) {
        float hf = this.getHoverFactor(mouseX, mouseY);
        RenderUtil.drawRect(context, this.x, this.y, this.x + this.width + 7.4f, this.y + this.height - 0.5f,
            Style.buttonColor(this.getState(), hf));
        if (this.getState() && TraceWareGuiScreen.isShaderEnabled()) {
            TraceWare.ZEN_GUI.renderShaderQuad(this.x, this.y, this.x + this.width + 7.4f, this.y + this.height - 0.5f);
        }

        Style.drawStringWithShadow(context, this.getName(),
            this.x + 2.3f,
            this.y - 1.7f - GuiScreen.getTextOffset(),
            this.getState() ? -1 : -5592406);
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
    public int getHeight() {
        return 14;
    }

    @Override
    public void toggle() {
        this.setting.setValue(!this.setting.getValue());
    }

    @Override
    public boolean getState() {
        return this.setting.getValue();
    }
}
