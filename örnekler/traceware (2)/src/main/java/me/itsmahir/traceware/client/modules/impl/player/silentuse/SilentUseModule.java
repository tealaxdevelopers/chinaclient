package me.itsmahir.traceware.client.modules.impl.player.silentuse;

import lombok.Getter;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.client.modules.impl.player.silentuse.components.FireworkComponent;
import me.itsmahir.traceware.client.modules.impl.player.silentuse.components.PearlComponent;
import me.itsmahir.traceware.client.modules.impl.player.silentuse.components.XPComponent;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

@RegisterModule(name = "SilentUse", description = "Automatically switches to and uses items via keybinds.", category = Module.Category.PLAYER)
public class SilentUseModule extends Module {

    @Getter
    private final FireworkComponent fireworkComponent;
    @Getter
    private final PearlComponent pearlComponent;
    private final XPComponent xpComponent;

    private final Set<Integer> pressedKeys = new HashSet<>();

    public SilentUseModule() {
        fireworkComponent = new FireworkComponent(this);
        pearlComponent = new PearlComponent(this);
        xpComponent = new XPComponent(this);
    }

    public XPComponent getXPComponent() { return xpComponent; }

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;

        checkKey(fireworkComponent.getBind());
        checkKey(pearlComponent.getBind());
        checkKey(xpComponent.getBind());

        if (xpComponent.isActive()) {
            xpComponent.onTick(event);
        }
    }

    private boolean isKeyDown(int key) {
        if (key == 0 || key == -1) return false;

        if (key < 0) {
            return GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), Math.abs(key) - 1) == GLFW.GLFW_PRESS;
        }

        return InputUtil.isKeyPressed(mc.getWindow().getHandle(), key);
    }

    private void checkKey(int key) {
        boolean isDown = isKeyDown(key);
        if (isDown && !pressedKeys.contains(key)) {
            pressedKeys.add(key);
            onKeyPress(key);
        } else if (!isDown && pressedKeys.contains(key)) {
            pressedKeys.remove(key);
        }
    }

    private void onKeyPress(int key) {
        if (key == fireworkComponent.getBind()) fireworkComponent.trigger();
        if (key == pearlComponent.getBind()) pearlComponent.trigger();
        if (key == xpComponent.getBind()) xpComponent.toggle();
    }

    @Override
    public void onDisable() {
        xpComponent.reset();
        pressedKeys.clear();
    }
}