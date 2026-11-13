 












package grim.modules.player;

import grim.event.ChatEvent;
import grim.event.PacketEvent;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.ActionListSetting;
import grim.settings.ActionSetting;
import grim.settings.BoolSetting;
import grim.util.Timer;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

public final class ClickActions extends Module {
    
    private final ActionSetting editActions = new ActionSetting("Edit Actions");
    private final ActionListSetting actions = new ActionListSetting("Actions");
    private final BoolSetting active = new BoolSetting(this.actions, "Active", true);
    private final BoolSetting actionsActive = new BoolSetting(this.actions, "Active", true);
    private final BoolSetting actionsActive2 = new BoolSetting(this.actions, "Active", true);

    private static final int MAX_ACTIONS = 32;
    private final List<String> customActions = new ArrayList<>();
    private final Deque<String> pending = new ArrayDeque<>();
    private final Timer clickTimer = new Timer();

    public ClickActions() {
        super("Click Actions", "Allows to create own actions", Category.PLAYER);
        registerSettings(editActions, actions, active, actionsActive, actionsActive2);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        pending.clear();
        clickTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        pending.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        pending.clear();
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || event == null || !event.isOutgoing() || !actionsEnabled()) {
            return;
        }
        String name = event.getPacketName() == null ? "" : event.getPacketName().toLowerCase(Locale.ROOT);
        if (!name.contains("interact") && !name.contains("playeraction")
                && !name.contains("handswing") && !name.contains("useitem")
                && !name.contains("attackblock") && !name.contains("click")) {
            return;
        }
        if (!clickTimer.hasElapsed(250L) || customActions.isEmpty()) {
            return;
        }
        String action = customActions.remove(0);
        customActions.add(action);
        pending.addLast(action);
        clickTimer.reset();
    }

    @Override
    public void onTick() {
        if (!isEnabled() || pending.isEmpty() || !clickTimer.hasElapsed(120L)) {
            return;
        }
        String action = pending.pollFirst();
        if (action == null || action.isBlank()) {
            return;
        }
        execute(action);
        clickTimer.reset();
    }

    @Override
    public void onChat(ChatEvent event) {
        if (event == null || event.getMessage() == null || !event.isCommand()) {
            return;
        }
        String command = event.getCommand().trim();
        if (!command.regionMatches(true, 0, "clickactions", 0, 12)) {
            return;
        }
        event.setCancelled(true);
        String body = command.substring(12).trim();
        String[] parts = body.isEmpty() ? new String[0] : body.split("\\s+");
        if (parts.length == 0) {
            feedback("Usage: /clickactions add|remove|list|clear|run");
            return;
        }
        switch (parts[0].toLowerCase(Locale.ROOT)) {
            case "add" -> {
                if (parts.length < 2) {
                    feedback("Usage: /clickactions add <command or message>");
                    return;
                }
                addAction(body.substring(body.indexOf(parts[1])).trim());
                feedback("Action added");
            }
            case "remove" -> {
                if (parts.length < 2) {
                    feedback("Usage: /clickactions remove <index>");
                    return;
                }
                try {
                    int index = Integer.parseInt(parts[1]) - 1;
                    if (index >= 0 && index < customActions.size()) {
                        customActions.remove(index);
                        feedback("Action removed");
                    } else {
                        feedback("Action index out of range");
                    }
                } catch (NumberFormatException exception) {
                    feedback("Invalid action index");
                }
            }
            case "list" -> {
                if (customActions.isEmpty()) {
                    feedback("No click actions configured");
                    return;
                }
                for (int i = 0; i < customActions.size(); i++) {
                    feedback((i + 1) + ". " + customActions.get(i));
                }
            }
            case "clear" -> {
                customActions.clear();
                pending.clear();
                feedback("Click actions cleared");
            }
            case "run" -> {
                for (String action : customActions) {
                    pending.addLast(action);
                }
                feedback("Queued " + customActions.size() + " action(s)");
            }
            default -> feedback("Usage: /clickactions add|remove|list|clear|run");
        }
    }

    public void addAction(String action) {
        if (action == null || action.isBlank()) {
            return;
        }
        if (customActions.size() >= MAX_ACTIONS) {
            customActions.remove(0);
        }
        customActions.add(action.trim());
    }

    public List<String> getActions() {
        return List.copyOf(customActions);
    }

    private boolean actionsEnabled() {
        return active.get() && actionsActive.get() && actionsActive2.get();
    }

    private void execute(String rawAction) {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        String action = rawAction;
        if (player != null) {
            action = action.replace("{player}", player.getName())
                    .replace("%player%", player.getName())
                    .replace("{x}", Integer.toString(player.getBlockPos().x()))
                    .replace("{y}", Integer.toString(player.getBlockPos().y()))
                    .replace("{z}", Integer.toString(player.getBlockPos().z()));
        }
        if (action.startsWith("/")) {
            client.sendCommand(action);
        } else {
            client.sendChat(action);
        }
    }

    private void feedback(String message) {
        MinecraftClient.getInstance().sendChat("[Click Actions] " + message);
    }
}
