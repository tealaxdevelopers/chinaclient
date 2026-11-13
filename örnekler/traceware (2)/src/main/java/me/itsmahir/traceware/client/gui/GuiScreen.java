package me.itsmahir.traceware.client.gui;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.impl.client.TraceWareGuiModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class GuiScreen extends Screen {

    private static GuiScreen INSTANCE;
    private final ArrayList<Component> components = new ArrayList<>();
    private final int defaultColor;

    public GuiScreen() {
        super(Text.literal(TraceWare.MOD_ID + "-click-gui"));
        this.setInstance();
        this.load();
        this.defaultColor = -7829368;
    }

    public static GuiScreen getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new GuiScreen();
        }
        return INSTANCE;
    }

    private void setInstance() {
        INSTANCE = this;
    }

    public static GuiScreen getClickGui() {
        return GuiScreen.getInstance();
    }

    private void load() {
        int x = -84;
        for (Module.Category category : Module.Category.values()) {
            this.components.add(new Component(category.getName(), x += 122, 4, true) {
                @Override
                public void setupItems() {
                    TraceWare.MODULE_MANAGER.getModules(category).forEach(module ->
                        this.addButton(new ModuleButton(module)));
                }
            });
        }
        this.components.forEach(components -> components.sortItems());
    }

    public static TraceWareGuiModule gui() {
        return TraceWare.MODULE_MANAGER.getModule(TraceWareGuiModule.class);
    }

    public static ArrayList<Component> getComponents() {
        return GuiScreen.getInstance().components;
    }

    public static boolean isAnyFrameDragging() {
        return GuiScreen.getInstance().components.stream().anyMatch(Component::isDragging);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        this.checkMouseWheel();
        this.components.forEach(component -> component.drawScreen(context, mouseX, mouseY, delta));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        if (this.client.world == null) {
            super.renderBackground(context, mouseX, mouseY, delta);
        } else {
            this.renderDarkening(context);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        this.components.forEach(component -> component.mouseClicked((int) mouseX, (int) mouseY, button));
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.components.forEach(component -> component.mouseReleased((int) mouseX, (int) mouseY, button));
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int dWheel = verticalAmount > 0 ? 1 : (verticalAmount < 0 ? -1 : 0);
        if (dWheel == 0) {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }
        this.components.forEach(component -> component.setY(component.getY() - 10 * dWheel));
        return true;
    }

    private void checkMouseWheel() {
    }

    public static int getTextOffset() {
        return -6;
    }

    public int getDefaultColor() {
        return this.defaultColor;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        this.components.forEach(component -> component.onKeyTyped(keyCode, scanCode, modifiers));
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        gui().setToggled(false);
        super.close();
    }

    public void updateModule(Module module) {
        for (Component component : this.components) {
            for (Item item : component.getItems()) {
                if (!(item instanceof ModuleButton)) continue;
                ModuleButton button = (ModuleButton) item;
                if (module == null || module != button.getModule()) continue;
                button.initSettings();
                break;
            }
        }
    }

    public int getFrameWidth() {
        return 120;
    }

    public int getFrameGap() {
        return 2;
    }
}
