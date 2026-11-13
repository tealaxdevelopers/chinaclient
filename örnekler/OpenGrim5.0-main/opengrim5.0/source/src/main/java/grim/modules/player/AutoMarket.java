 













package grim.modules.player;

import grim.event.ChatEvent;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.*;
import grim.util.Timer;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AutoMarket extends Module {
    
    private final ActionSetting editMarket = new ActionSetting("Edit Market");
    private final KeybindSetting addRuleKey = new KeybindSetting("Add Rule Key", "Mouse Middle");
    private final KeybindSetting stateKey = new KeybindSetting("State Key", "Unbound");

    private static final int MAX_RULES = 32;
    private static final int MAX_QUEUE = 8;
    private static final Pattern PRICE_PATTERN = Pattern.compile("(?i)(?:price|\\$|for)\\s*[:=]?\\s*(\\d+(?:\\.\\d+)?)");

    public enum Side {
        BUY,
        SELL
    }

    public record MarketRule(Side side, String item, double price, int quantity) {
    }

    private final List<MarketRule> rules = new ArrayList<>();
    private final Deque<String> commandQueue = new ArrayDeque<>();
    private final Timer actionTimer = new Timer();
    private final Timer openTimer = new Timer();
    private boolean running = true;
    private boolean openedOnce;

    public AutoMarket() {
        super("Auto Market", "Automatically buys and sells market items", Category.PLAYER);
        registerSettings(editMarket, addRuleKey, stateKey);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        running = true;
        openedOnce = false;
        commandQueue.clear();
        actionTimer.reset();
        openTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        running = false;
        commandQueue.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        commandQueue.clear();
        openedOnce = false;
        openTimer.reset();
    }

    @Override
    public void onChat(ChatEvent event) {
        if (event == null || event.getMessage() == null) {
            return;
        }
        if (event.isCommand()) {
            String command = event.getCommand().trim();
            if (command.regionMatches(true, 0, "automarket", 0, 10)) {
                event.setCancelled(true);
                handleCommand(command.substring(10).trim());
            }
            return;
        }
        if (isEnabled() && running) {
            handleMarketMessage(stripFormatting(event.getMessage()));
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !running) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        if (player == null || client.getWorld() == null || client.getCurrentScreen() != null) {
            return;
        }
        if (!commandQueue.isEmpty()) {
            if (actionTimer.hasElapsed(700L)) {
                String command = commandQueue.pollFirst();
                if (command != null && !command.isBlank()) {
                    client.sendCommand(command);
                }
                actionTimer.reset();
            }
            return;
        }
        if (openTimer.hasElapsed(openedOnce ? 30_000L : 1_500L)) {
            client.sendCommand("market");
            openedOnce = true;
            openTimer.reset();
        }
    }

    public void addRule(Side side, String item, double price, int quantity) {
        if (side == null || item == null || item.isBlank() || price < 0.0 || quantity <= 0) {
            return;
        }
        String normalized = normalizeItem(item);
        if (normalized.isEmpty() || rules.size() >= MAX_RULES) {
            return;
        }
        rules.removeIf(rule -> rule.side() == side && rule.item().equals(normalized));
        rules.add(new MarketRule(side, normalized, price, Math.max(1, Math.min(64, quantity))));
    }

    public boolean removeRule(int index) {
        if (index < 0 || index >= rules.size()) {
            return false;
        }
        rules.remove(index);
        return true;
    }

    public List<MarketRule> getRules() {
        return List.copyOf(rules);
    }

    public boolean isRunning() {
        return running;
    }

    public void toggleRunning() {
        running = !running;
        if (!running) {
            commandQueue.clear();
        } else {
            actionTimer.reset();
            openTimer.reset();
        }
    }

    private void handleCommand(String body) {
        String[] parts = body.isEmpty() ? new String[0] : body.split("\\s+");
        if (parts.length == 0) {
            feedback("Usage: /automarket add|remove|list|clear|toggle|open");
            return;
        }
        switch (parts[0].toLowerCase(Locale.ROOT)) {
            case "add" -> handleAdd(parts);
            case "remove" -> handleRemove(parts);
            case "list" -> listRules();
            case "clear" -> {
                rules.clear();
                feedback("Market rules cleared");
            }
            case "toggle" -> {
                toggleRunning();
                feedback("Auto Market " + (running ? "enabled" : "paused"));
            }
            case "open" -> {
                enqueue("market");
                feedback("Opening market");
            }
            default -> feedback("Usage: /automarket add|remove|list|clear|toggle|open");
        }
    }

    private void handleAdd(String[] parts) {
        if (parts.length < 5) {
            feedback("Usage: /automarket add <buy|sell> <item> <price> <quantity>");
            return;
        }
        try {
            Side side = parts[1].equalsIgnoreCase("sell") ? Side.SELL : Side.BUY;
            addRule(side, parts[2], Double.parseDouble(parts[3]), Integer.parseInt(parts[4]));
            feedback("Rule added: " + side.name().toLowerCase(Locale.ROOT) + " " + normalizeItem(parts[2]));
        } catch (NumberFormatException exception) {
            feedback("Invalid price or quantity");
        }
    }

    private void handleRemove(String[] parts) {
        if (parts.length < 2) {
            feedback("Usage: /automarket remove <index>");
            return;
        }
        try {
            int index = Integer.parseInt(parts[1]) - 1;
            feedback(removeRule(index) ? "Rule removed" : "Rule index out of range");
        } catch (NumberFormatException exception) {
            feedback("Invalid rule index");
        }
    }

    private void listRules() {
        if (rules.isEmpty()) {
            feedback("No market rules configured");
            return;
        }
        for (int i = 0; i < rules.size(); i++) {
            MarketRule rule = rules.get(i);
            feedback((i + 1) + ". " + rule.side().name().toLowerCase(Locale.ROOT) + " "
                    + rule.item() + " @ " + rule.price() + " x" + rule.quantity());
        }
    }

    private void handleMarketMessage(String message) {
        String lower = message.toLowerCase(Locale.ROOT);
        if (!lower.contains("market") && !lower.contains("buy") && !lower.contains("sell")) {
            return;
        }
        Matcher matcher = PRICE_PATTERN.matcher(message);
        if (!matcher.find()) {
            return;
        }
        double listedPrice;
        try {
            listedPrice = Double.parseDouble(matcher.group(1));
        } catch (NumberFormatException exception) {
            return;
        }
        int queued = 0;
        for (MarketRule rule : rules) {
            if (queued >= 2 || !lower.contains(rule.item())) {
                continue;
            }
            boolean matches = rule.side() == Side.BUY
                    ? listedPrice <= rule.price()
                    : listedPrice >= rule.price();
            if (!matches) {
                continue;
            }
            String command = "market " + rule.side().name().toLowerCase(Locale.ROOT)
                    + " " + rule.item() + " " + rule.quantity();
            if (!commandQueue.contains(command) && commandQueue.size() < MAX_QUEUE) {
                commandQueue.addLast(command);
                queued++;
            }
        }
    }

    private void enqueue(String command) {
        if (commandQueue.size() < MAX_QUEUE) {
            commandQueue.addLast(command);
        }
    }

    private String normalizeItem(String item) {
        String normalized = item.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        int colon = normalized.indexOf(':');
        return colon >= 0 ? normalized.substring(colon + 1) : normalized;
    }

    private String stripFormatting(String message) {
        StringBuilder builder = new StringBuilder(message.length());
        for (int i = 0; i < message.length(); i++) {
            char current = message.charAt(i);
            if (current == '\u00a7' && i + 1 < message.length()) {
                i++;
                continue;
            }
            builder.append(current);
        }
        return builder.toString();
    }

    private void feedback(String message) {
        MinecraftClient.getInstance().sendChat("[Auto Market] " + message);
    }
}
