package me.itsmahir.traceware.client.gui;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.utils.IMinecraft;
import me.itsmahir.traceware.client.gui.animation.Animation;
import me.itsmahir.traceware.client.gui.animation.Easing;
import me.itsmahir.traceware.client.modules.impl.client.TraceWareGuiModule;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Comparator;

public class Component implements IMinecraft {

    private int x;
    private int y;
    private int x2;
    private int y2;
    private int width;
    private int height;
    private boolean open;
    private boolean drag;
    private final ArrayList<Item> items = new ArrayList<>();
    private boolean hidden = false;
    private final Animation openAnim;

    public Component(String name, int x, int y, boolean open) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.width = 120;
        this.height = 18;
        this.open = open;
        this.openAnim = new Animation(open, 200, Easing.CUBIC_IN_OUT);
        this.setupItems();
    }

    private final String name;

    public void setupItems() {
    }

    private void drag(int mouseX, int mouseY) {
        if (this.drag) {
            this.x = this.x2 + mouseX;
            this.y = this.y2 + mouseY;
        }
    }

    public void drawScreen(DrawContext context, int mouseX, int mouseY, float partialTicks) {
        this.drag(mouseX, mouseY);
        float animF = (float) this.openAnim.getFactor();
        float totalItemHeight = (this.getTotalItemHeight() - 2.0f) * animF;
        int color = -7829368;
        if (GuiScreen.gui().devSettings.getValue()) {
            color = Style.getColorWithAlpha(GuiScreen.gui().topAlpha.getValue()).getRGB();
        }

        RenderUtil.drawRect(context, this.x, this.y - 1.5f, this.x + this.width, this.y + this.height - 6, color);
        if (this.open && TraceWareGuiScreen.isShaderEnabled()) {
            TraceWare.ZEN_GUI.renderShaderQuad(this.x, this.y - 1.5f, this.x + this.width, this.y + this.height - 6);
        }

        float dropdownBottom = (this.y + this.height) + totalItemHeight;
        if (animF > 0.01f) {
            RenderUtil.drawRect(context, this.x, this.y + 12.5f, this.x + this.width, dropdownBottom, 0x77000000);
        }

        Style.drawStringWithShadow(context, this.name, this.x + 3.0f, this.y - 4.0f - GuiScreen.getTextOffset(), -1);

        if (animF > 0.01f) {
            float itemTop = (this.getY() + this.getHeight()) - 3.0f;
            context.enableScissor(this.x, (int) itemTop, this.x + this.width, (int) dropdownBottom);
            float y = itemTop;
            for (Item item : this.getItems()) {
                if (item.isHidden()) continue;
                item.setLocation(this.x + 2.0f, y);
                item.setWidth(this.getWidth() - 4);
                item.drawScreen(context, mouseX, mouseY, partialTicks);
                y += item.getHeight() + 1.5f;
            }
            context.disableScissor();
        }
    }

    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0 && this.isHovering(mouseX, mouseY)) {
            this.x2 = this.x - mouseX;
            this.y2 = this.y - mouseY;
            GuiScreen.getComponents().forEach(component -> {
                if (component.drag) {
                    component.drag = false;
                }
            });
            this.drag = true;
            return;
        }
        if (mouseButton == 1 && this.isHovering(mouseX, mouseY)) {
            this.open = !this.open;
            this.openAnim.setState(this.open);
            Style.playClickSound();
            return;
        }
        if (!this.open) {
            return;
        }
        this.getItems().forEach(item -> item.mouseClicked(mouseX, mouseY, mouseButton));
    }

    public void mouseReleased(int mouseX, int mouseY, int releaseButton) {
        if (releaseButton == 0) {
            this.drag = false;
        }
        if (!this.open) {
            return;
        }
        this.getItems().forEach(item -> item.mouseReleased(mouseX, mouseY, releaseButton));
    }

    public void onKeyTyped(int keyCode, int scanCode, int modifiers) {
        if (!this.open) {
            return;
        }
        this.getItems().forEach(item -> item.onKeyTyped(keyCode, scanCode, modifiers));
    }

    public void onCharTyped(char chr, int modifiers) {
        if (!this.open) {
            return;
        }
        this.getItems().forEach(item -> item.onCharTyped(chr, modifiers));
    }

    public void addButton(Button button) {
        this.items.add(button);
    }

    public String getName() {
        return this.name;
    }

    public int getX() {
        return this.x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return this.y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getWidth() {
        return this.width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return this.height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public void setHidden(boolean hidden) {
        this.hidden = hidden;
    }

    public boolean isHidden() {
        return this.hidden;
    }

    public boolean isOpen() {
        return this.open;
    }

    public boolean isDragging() {
        return this.drag;
    }

    public final ArrayList<Item> getItems() {
        return this.items;
    }

    private boolean isHovering(int mouseX, int mouseY) {
        return mouseX >= this.getX() && mouseX <= this.getX() + this.getWidth()
                && mouseY >= this.getY() && mouseY <= this.getY() + this.getHeight() - (this.open ? 2 : 0);
    }

    private float getTotalItemHeight() {
        float height = 0.0f;
        for (Item item : this.getItems()) {
            height += item.getHeight() + 1.5f;
        }
        return height;
    }

    public void sortItems() {
        this.items.sort(Comparator.comparing(Item::getName));
    }
}
