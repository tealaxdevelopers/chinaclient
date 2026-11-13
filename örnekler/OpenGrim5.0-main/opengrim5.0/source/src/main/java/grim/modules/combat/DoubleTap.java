 












package grim.modules.combat;

import grim.game.FriendManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.util.Timer;

public final class DoubleTap extends Module {
    private final Timer tapTimer = new Timer();
    private boolean tapPending;
    private boolean tappedThisAir;
    private long releaseUntil;
    private boolean sprintBeforeTap;

    public DoubleTap() {
        super("Double Tap", "Automatically performs an aerial D-Tap", Category.COMBAT);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSprint();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSprint();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        World world = MinecraftClient.getInstance().getWorld();
        if (self == null || world == null) {
            return;
        }
        if (tapPending) {
            if (System.currentTimeMillis() >= releaseUntil) {
                self.setSprinting(true);
                tapPending = false;
            }
            return;
        }
        if (self.isOnGround()) {
            sprintBeforeTap = false;
            tappedThisAir = false;
            return;
        }
        if (tappedThisAir || !self.isSprinting() || tapTimer.elapsed() < 220L) {
            return;
        }
        if (self.getVelocity().y > 0.1 || self.getSpeed() < 0.05) {
            return;
        }
        if (!enemyNearby(self, world)) {
            return;
        }
        sprintBeforeTap = true;
        self.setSprinting(false);
        tapPending = true;
        tappedThisAir = true;
        releaseUntil = System.currentTimeMillis() + 55L;
        tapTimer.reset();
    }

    private boolean enemyNearby(PlayerEntity self, World world) {
        for (PlayerEntity player : world.getPlayersInRange(self.getPos(), 6.0)) {
            if (player == self || !player.isAlive() || player.isBot()) {
                continue;
            }
            if (FriendManager.isFriend(player) || TeamManager.isTeammate(player)) {
                continue;
            }
            return true;
        }
        return false;
    }

    private void restoreSprint() {
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null && tapPending && sprintBeforeTap) {
            self.setSprinting(true);
        }
        tapPending = false;
        sprintBeforeTap = false;
        tappedThisAir = false;
    }
}
