package me.itsmahir.traceware.client.gui;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.settings.impl.BindSetting;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.settings.impl.StringSetting;
import me.itsmahir.traceware.client.gui.animation.Animation;
import me.itsmahir.traceware.client.gui.animation.Easing;
import me.itsmahir.traceware.client.modules.Module;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public class ModuleButton extends Button {

    private final Module module;
    private List<Item> items = new ArrayList<>();
    private boolean subOpen;
    private final Animation expandAnim = new Animation(false, 200, Easing.CUBIC_IN_OUT);
    private final Animation toggleAnim;

    public ModuleButton(Module module) {
        super(module.getName());
        this.module = module;
        this.toggleAnim = new Animation(module.isToggled(), 180, Easing.LINEAR);
        this.initSettings();
    }

    public void initSettings() {
        ArrayList<Item> newItems = new ArrayList<>();
        if (!this.module.getSettings().isEmpty()) {
            for (var setting : this.module.getSettings()) {
                if (setting instanceof CategorySetting) {
                    continue;
                }
                if (setting instanceof BooleanSetting booleanSetting) {
                    newItems.add(new BooleanButton(booleanSetting));
                }
                if (setting instanceof BindSetting bindSetting) {
                    newItems.add(new BindButton(bindSetting));
                }
                if (setting instanceof StringSetting stringSetting) {
                    newItems.add(new StringButton(stringSetting));
                }
                if (setting instanceof NumberSetting numberSetting) {
                    newItems.add(new Slider(numberSetting));
                    continue;
                }
                if (setting instanceof ModeSetting modeSetting) {
                    newItems.add(new EnumButton(modeSetting));
                }
            }
        }
        this.items = newItems;
    }

    public float getScaledTime() {
        return (float) this.expandAnim.getFactor();
    }

    @Override
    public void drawScreen(DrawContext context, int mouseX, int mouseY, float partialTicks) {
        float hf = this.getHoverFactor(mouseX, mouseY);
        boolean enabled = this.module.isToggled();
        if (this.toggleAnim.getState() != enabled) this.toggleAnim.setState(enabled);
        float tf = (float) this.toggleAnim.getFactor();

        int dark = Style.lerpColor(0x11555555, -2007673515, hf);
        int accAlpha = Math.round(GuiScreen.gui().hoverAlpha.getValue().intValue()
            + (GuiScreen.gui().alpha.getValue().intValue() - GuiScreen.gui().hoverAlpha.getValue().intValue()) * hf);
        int rowColor = Style.lerpColor(dark, Style.getColorWithAlpha(accAlpha).getRGB(), tf);
        RenderUtil.drawRect(context, this.x, this.y, this.x + this.width, this.y + this.height - 0.5f, rowColor);
        if (this.module.isToggled() && TraceWareGuiScreen.isShaderEnabled()) {
            TraceWare.ZEN_GUI.renderShaderQuad(this.x, this.y, this.x + this.width, this.y + this.height - 0.5f);
        }

        int muted = this.module.isToggled() ? -1 : -5592406;
        Style.drawStringWithShadow(context, this.getName(),
            this.x + 2.3f,
            this.y - 2.0f - GuiScreen.getTextOffset(),
            muted);

        float st = this.getScaledTime();
        if (!this.items.isEmpty()) {
            String icon = GuiScreen.gui().openCloseChange.getValue()
                ? (this.subOpen
                    ? GuiScreen.gui().close.getValue()
                    : GuiScreen.gui().open.getValue())
                : GuiScreen.gui().moduleButton.getValue();
            Style.drawStringWithShadow(context, icon,
                this.x - 1.5f + this.width - 7.4f,
                this.y - 2.0f - GuiScreen.getTextOffset(),
                -1);

            // Update all items BEFORE checking visibility
            for (Item item : this.items) {
                item.update();
            }

            if (st > 0.01f) {
                int cellH = 15;
                int clipTop = (int) this.y + this.height;
                int visH = (int) (this.settingsHeight() * st);
                int clipBottom = clipTop + visH;
                if (visH > 0) {
                    context.enableScissor((int) this.x, clipTop, (int) this.x + this.width, clipBottom);
                    float height = 1.0f;
                    for (Item item : this.items) {
                        if (item.isHidden()) continue;
                        int itemTop = (int) this.y + (int) (height += cellH);
                        if (itemTop >= clipBottom) break;
                        item.setLocation(this.x + 1.0f, itemTop);
                        item.setHeight(cellH);
                        item.setWidth(this.width - 9);
                        item.drawScreen(context, mouseX, mouseY, partialTicks);
                        if (itemTop + cellH >= clipBottom) break;
                    }
                    context.disableScissor();
                }
            }
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (!this.items.isEmpty()) {
            if (mouseButton == 1 && this.isHovering((int) mouseX, (int) mouseY)) {
                this.subOpen = !this.subOpen;
                this.expandAnim.setState(this.subOpen);
                Style.playClickSound();
            }
            if (this.subOpen) {
                for (Item item : this.items) {
                    if (item.isHidden()) continue;
                    item.mouseClicked(mouseX, mouseY, mouseButton);
                }
            }
        }
    }

    @Override
    public void onKeyTyped(int keyCode, int scanCode, int modifiers) {
        if (!this.items.isEmpty() && this.subOpen) {
            for (Item item : this.items) {
                if (item.isHidden()) continue;
                item.onKeyTyped(keyCode, scanCode, modifiers);
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int releaseButton) {
        if (!this.items.isEmpty() && this.subOpen) {
            for (Item item : this.items) {
                if (item.isHidden()) continue;
                item.mouseReleased(mouseX, mouseY, releaseButton);
            }
        }
    }

    @Override
    public void onCharTyped(char chr, int modifiers) {
        if (!this.items.isEmpty() && this.subOpen) {
            for (Item item : this.items) {
                if (item.isHidden()) continue;
                item.onCharTyped(chr, modifiers);
            }
        }
    }

    public int settingsHeight() {
        int height = 0;
        for (Item item : this.items) {
            if (item.isHidden()) continue;
            height += item.getHeight() + 1;
        }
        return height;
    }

    @Override
    public int getHeight() {
        return 14 + (int) ((this.settingsHeight() + 2.0f) * this.getScaledTime());
    }

    public Module getModule() {
        return this.module;
    }

    @Override
    public void toggle() {
        this.module.setToggled(!this.module.isToggled());
    }

    @Override
    public boolean getState() {
        return this.module.isToggled();
    }
}
