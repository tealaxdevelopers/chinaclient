package me.itsmahir.traceware.client.gui;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.client.gui.animation.Animation;
import me.itsmahir.traceware.client.gui.animation.Easing;
import net.minecraft.client.gui.DrawContext;

public class Button extends Item {

    private boolean state;
    protected final Animation hoverAnim = new Animation(false, 150, Easing.LINEAR);

    public Button(String name) {
        super(name);
        this.height = 15;
    }

    public float getHoverFactor(int mouseX, int mouseY) {
        boolean hovering = this.isHovering(mouseX, mouseY);
        if (hovering != this.hoverAnim.getState()) this.hoverAnim.setState(hovering);
        return (float) this.hoverAnim.getFactor();
    }

    @Override
    public void drawScreen(DrawContext context, int mouseX, int mouseY, float partialTicks) {
        float hf = this.getHoverFactor(mouseX, mouseY);
        int color = Style.buttonColor(this.getState(), hf);
        RenderUtil.drawRect(context, this.x, this.y, this.x + this.width, this.y + this.height - 0.5f, color);
        if (this.getState() && TraceWareGuiScreen.isShaderEnabled()) {
            TraceWare.ZEN_GUI.renderShaderQuad(this.x, this.y, this.x + this.width, this.y + this.height - 0.5f);
        }

        Style.drawStringWithShadow(context, this.getName(),
            this.x + 2.3f,
            this.y - 2.0f - GuiScreen.getTextOffset(),
            this.getState() ? -1 : -5592406);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (mouseButton == 0 && this.isHovering((int) mouseX, (int) mouseY)) {
            this.onMouseClick();
        }
    }

    public void onMouseClick() {
        this.state = !this.state;
        this.toggle();
        Style.playClickSound();
    }

    public void toggle() {
    }

    public boolean getState() {
        return this.state;
    }

    @Override
    public int getHeight() {
        return 14;
    }

    public boolean isHovering(int mouseX, int mouseY) {
        if (GuiScreen.isAnyFrameDragging()) {
            return false;
        }
        return mouseX >= this.getX() && mouseX <= this.getX() + this.getWidth()
            && mouseY >= this.getY() && mouseY <= this.getY() + this.height;
    }
}
