package me.itsmahir.traceware.client.modules;

import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import lombok.Getter;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.input.KeyInputEvent;
import me.itsmahir.traceware.api.events.impl.input.MouseInputEvent;
import me.itsmahir.traceware.api.events.impl.input.UnfilteredKeyInputEvent;
import me.itsmahir.traceware.api.events.impl.input.UnfilteredMouseInputEvent;
import me.itsmahir.traceware.api.events.impl.input.MouseInputEvent;
import me.itsmahir.traceware.api.settings.Setting;
import me.itsmahir.traceware.api.utils.IMinecraft;
import org.reflections.Reflections;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Getter
public class ModuleManager implements IMinecraft {

    private final List<Module> modules = new ArrayList<>();
    private final Map<Class<? extends Module>, Module> moduleClasses = new Reference2ReferenceOpenHashMap<>();

    public ModuleManager() {
        TraceWare.EVENT_HANDLER.subscribe(this);

        try {
            for (Class<?> clazz : new Reflections("me.itsmahir.traceware.client.modules.impl").getSubTypesOf(Module.class)) {
                if (clazz.getAnnotation(RegisterModule.class) == null) continue;
                Module module = (Module) clazz.getDeclaredConstructor().newInstance();

                module.getSettings().add(module.bind);
                module.getSettings().add(module.drawn);

                for (Field field : module.getClass().getDeclaredFields()) {
                    if (!Setting.class.isAssignableFrom(field.getType())) continue;
                    if (!field.canAccess(module)) field.setAccessible(true);

                    module.getSettings().add((Setting) field.get(module));
                }

                modules.add(module);
                moduleClasses.put(module.getClass(), module);
            }
        } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException exception) {
            TraceWare.LOGGER.error("Failed to register the client's modules!", exception);
        }

        modules.sort(Comparator.comparing(Module::getName));
    }

    @SubscribeEvent
    public void onKeyInput(KeyInputEvent event) {
        modules.stream()
                .filter(m -> m.getBind() == event.getKey())
                .filter(m -> m.bind.isToggle()) // Only toggle mode here
                .forEach(m -> m.setToggled(!m.isToggled()));
    }

    @SubscribeEvent
    public void onUnfilteredKeyInput(UnfilteredKeyInputEvent event) {
        // Handle HOLD mode
        modules.stream()
                .filter(m -> m.getBind() == event.getKey())
                .filter(m -> m.bind.isHold())
                .forEach(m -> {
                    if (event.getAction() == 1) { // Key pressed (GLFW_PRESS)
                        if (!m.isToggled()) {
                            m.setToggled(true);
                        }
                    } else if (event.getAction() == 0) { // Key released (GLFW_RELEASE)
                        if (m.isToggled()) {
                            m.setToggled(false);
                        }
                    }
                });
    }

    @SubscribeEvent
    public void onMouseInput(MouseInputEvent event) {
        modules.stream()
                .filter(m -> m.getBind() == (-event.getButton() - 1))
                .filter(m -> m.bind.isToggle()) // Only toggle mode
                .forEach(m -> m.setToggled(!m.isToggled()));
    }

    @SubscribeEvent
    public void onUnfilteredMouseInput(UnfilteredMouseInputEvent event) {
        // Handle HOLD mode for mouse
        modules.stream()
                .filter(m -> m.getBind() == (-event.getButton() - 1))
                .filter(m -> m.bind.isHold())
                .forEach(m -> {
                    if (event.getAction() == 1) { // Mouse button pressed
                        if (!m.isToggled()) {
                            m.setToggled(true);
                        }
                    } else if (event.getAction() == 0) { // Mouse button released
                        if (m.isToggled()) {
                            m.setToggled(false);
                        }
                    }
                });
    }

    public List<Module> getModules(Module.Category category) {
        return modules.stream().filter(m -> m.getCategory() == category).toList();
    }

    public Module getModule(String name) {
        return modules.stream().filter(m -> m.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(Class<T> clazz) {
        return (T) moduleClasses.get(clazz);
    }
}