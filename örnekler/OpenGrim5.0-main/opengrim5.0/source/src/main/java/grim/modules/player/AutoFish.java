 












package grim.modules.player;

import grim.event.SoundEvent;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.PlayerInventory;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

import java.util.Locale;

public final class AutoFish extends Module {
    
    private final BoolSetting splashDetectionRange = new BoolSetting("Splash Detection Range", false);
    private final SliderSetting recastDelay = new SliderSetting("Recast Delay", 750.0, 0.0, 5000.0, 50.0);
    private final BoolSetting antiBreak = new BoolSetting("Anti Break", false);
    private final BoolSetting autoCast = new BoolSetting("Auto Cast", false);
    private final SliderSetting throwDelay = new SliderSetting("Throw Delay", 250.0, 0.0, 3000.0, 50.0);
    private final BoolSetting cancelInScreens = new BoolSetting("Cancel In Screens", true);
    private final SliderSetting splashDetection = new SliderSetting("Splash Detection", 5.0, 0.0, 10.0, 0.1);
    private final SliderSetting catchDelay = new SliderSetting("Catch Delay", 250.0, 0.0, 3000.0, 50.0);

    private final Timer castTimer = new Timer();
    private final Timer biteTimer = new Timer();
    private boolean biteDetected;
    private long nextCastDelay = -1L;

    public AutoFish() {
        super("Auto Fish", "Automatically fishes for the player", Category.PLAYER);
        registerSettings(splashDetectionRange, recastDelay, antiBreak, autoCast, throwDelay, cancelInScreens, splashDetection, catchDelay);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        biteDetected = false;
        nextCastDelay = -1L;
        castTimer.reset();
        biteTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        biteDetected = false;
        nextCastDelay = -1L;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        biteDetected = false;
        nextCastDelay = -1L;
    }

    @Override
    public void onSound(SoundEvent event) {
        if (!isEnabled() || event == null || !isHoldingRod()) {
            return;
        }
        String id = event.getIdentifier() == null ? "" : event.getIdentifier().toLowerCase(Locale.ROOT);
        if (!id.contains("fishing_bobber") && !id.contains("splash") && !id.contains("fish")) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null || MinecraftClient.getInstance().getWorld() == null) {
            return;
        }
        Vec3d position = event.getPosition();
        if (splashDetectionRange.get() && position != null
                && position.distanceTo(player.getEyePos()) > splashDetection.get()) {
            return;
        }
        biteDetected = true;
        biteTimer.reset();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (cancelInScreens.get() && client.getCurrentScreen() != null) {
            return;
        }
        PlayerEntity player = client.getPlayer();
        if (player == null || client.getWorld() == null) {
            return;
        }
        if (!isHoldingRod()) {
            int rod = findRodSlot(player);
            if (rod < 0) {
                return;
            }
            player.getInventory().setSelectedSlot(rod);
        }
        if (antiBreak.get() && shouldSwapRod(player)) {
            int replacement = findReplacementRod(player);
            if (replacement >= 0) {
                player.getInventory().setSelectedSlot(replacement);
            } else {
                return;
            }
        }
        if (biteDetected && biteTimer.hasElapsed((long) Math.max(0.0, catchDelay.get()))) {
            useRod(player);
            biteDetected = false;
            nextCastDelay = (long) Math.max(0.0, throwDelay.get());
            castTimer.reset();
            return;
        }
        long castDelay = nextCastDelay >= 0L ? nextCastDelay : (long) Math.max(0.0, recastDelay.get());
        if (autoCast.get() && !player.isUsingItem() && castTimer.hasElapsed(castDelay)) {
            useRod(player);
            nextCastDelay = -1L;
            castTimer.reset();
        }
    }

    private void useRod(PlayerEntity player) {
        PlayerInventory inventory = player.getInventory();
        int slot = inventory.getSelectedSlot();
        ItemStack rod = inventory.getStack(slot);
        if (rod.isEmpty() || !rod.is("fishing_rod")) {
            slot = findRodSlot(player);
            if (slot < 0) {
                return;
            }
            inventory.setSelectedSlot(slot);
            rod = inventory.getStack(slot);
        }
        InteractionManager.getInstance().useItem(rod, slot);
        InteractionManager.getInstance().swingHand(true);
    }

    private boolean isHoldingRod() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return false;
        }
        PlayerInventory inventory = player.getInventory();
        ItemStack selected = inventory.getStack(inventory.getSelectedSlot());
        return !selected.isEmpty() && selected.is("fishing_rod");
    }

    private int findRodSlot(PlayerEntity player) {
        PlayerInventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getMain().size(); i++) {
            ItemStack stack = inventory.getMain().get(i);
            if (!stack.isEmpty() && stack.is("fishing_rod") && isUsable(stack)) {
                return i;
            }
        }
        return -1;
    }

    private int findReplacementRod(PlayerEntity player) {
        PlayerInventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getMain().size(); i++) {
            if (i == inventory.getSelectedSlot()) {
                continue;
            }
            ItemStack stack = inventory.getMain().get(i);
            if (!stack.isEmpty() && stack.is("fishing_rod") && isUsable(stack)) {
                return i;
            }
        }
        return -1;
    }

    private boolean shouldSwapRod(PlayerEntity player) {
        PlayerInventory inventory = player.getInventory();
        ItemStack rod = inventory.getStack(inventory.getSelectedSlot());
        return !rod.isEmpty() && rod.isDamageable() && rod.getMaxDamage() > 0
                && rod.getDamage() >= rod.getMaxDamage() - 1;
    }

    private boolean isUsable(ItemStack stack) {
        if (!antiBreak.get()) {
            return true;
        }
        return !stack.isDamageable() || stack.getMaxDamage() <= 0
                || stack.getDamage() < stack.getMaxDamage() - 1;
    }
}
