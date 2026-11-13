package me.itsmahir.traceware.client.modules.impl.client.manager;

import lombok.Getter;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.input.MouseInputEvent;
import me.itsmahir.traceware.api.events.impl.misc.SettingChangeEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.client.modules.impl.client.manager.components.ColorComponent;
import me.itsmahir.traceware.client.modules.impl.client.manager.components.CommandsComponent;
import me.itsmahir.traceware.client.modules.impl.client.manager.components.FriendComponent;

@Getter
@RegisterModule(name = "Manager", description = "Manages the client's global systems.", category = Module.Category.CLIENT, persistent = true, drawn = false)
public class ManagerModule extends Module {

    private final ColorComponent colorComponent;
    private final CommandsComponent commandsComponent;
    private final FriendComponent friendComponent;

    public ManagerModule() {
        colorComponent = new ColorComponent(this);
        commandsComponent = new CommandsComponent(this);
        friendComponent = new FriendComponent(this);
    }

    @SubscribeEvent
    public void onSettingChange(SettingChangeEvent event) {
        friendComponent.onSettingChange(event);
    }

    @SubscribeEvent
    public void onMouseInput(MouseInputEvent event) {
        friendComponent.onMouseInput(event);
    }
}