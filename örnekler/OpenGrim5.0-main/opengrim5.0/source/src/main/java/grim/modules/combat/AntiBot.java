 













package grim.modules.combat;

import grim.event.PacketEvent;
import grim.event.SoundEvent;
import grim.game.Entity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.ModeSetting;
import grim.settings.MultiKeybindSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class AntiBot extends Module {
    
    private final SliderSetting soundDistance = new SliderSetting("Sound Distance", 1.0, 0.0, 1.0, 0.1);
    private final SliderSetting ticksExisted = new SliderSetting("Ticks Existed", 20.0, 0.0, 120.0, 1.0);
    private final MultiKeybindSetting checks = new MultiKeybindSetting("Checks", "Ping", "Ticks Existed");
    private final ModeSetting groundCheckMode = new ModeSetting("Ground Check Mode", "On Ground", "On Ground", "Off Ground");
    private final SliderSetting minimalVolume = new SliderSetting("Minimal Volume", 0.0, 0.0, 1.0, 0.1);
    private final ModeSetting swingMode = new ModeSetting("Swing Mode", "Main Hand", "Main Hand", "Off Hand");

    private final Timer scanTimer = new Timer();
    private final Map<UUID, Long> firstSeen = new HashMap<>();
    private final Map<UUID, Long> lastSound = new HashMap<>();
    private final Set<UUID> confirmed = new HashSet<>();

    public AntiBot() {
        super("Anti Bot", "Distinguishes real players from bots", Category.COMBAT);
        registerSettings(soundDistance, ticksExisted, checks, groundCheckMode, minimalVolume, swingMode);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        firstSeen.clear();
        lastSound.clear();
        confirmed.clear();
        scanTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        firstSeen.clear();
        lastSound.clear();
        confirmed.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        firstSeen.clear();
        lastSound.clear();
        confirmed.clear();
    }

    @Override
    public void onEntitySpawn(Entity entity) {
        if (!isEnabled() || !(entity instanceof PlayerEntity player)) {
            return;
        }
        firstSeen.putIfAbsent(player.getUuid(), System.currentTimeMillis());
    }

    @Override
    public void onPlayerJoin(PlayerEntity player) {
        if (isEnabled()) {
            firstSeen.putIfAbsent(player.getUuid(), System.currentTimeMillis());
        }
    }

    @Override
    public void onPlayerLeave(PlayerEntity player) {
        firstSeen.remove(player.getUuid());
        lastSound.remove(player.getUuid());
        confirmed.remove(player.getUuid());
    }

    @Override
    public void onSound(SoundEvent event) {
        if (!isEnabled() || event == null || event.getPosition() == null) {
            return;
        }
        if (event.getVolume() < minimalVolume.get()) {
            return;
        }
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return;
        }
        PlayerEntity closest = null;
        double best = Double.MAX_VALUE;
        double maxDistance = Math.max(0.5, soundDistance.get() * 16.0);
        for (PlayerEntity player : world.getPlayers()) {
            double distance = player.getPos().distanceTo(event.getPosition());
            if (distance <= maxDistance && distance < best) {
                best = distance;
                closest = player;
            }
        }
        if (closest != null) {
            lastSound.put(closest.getUuid(), System.currentTimeMillis());
            confirmed.add(closest.getUuid());
            closest.setBot(false);
        }
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || event == null) {
            return;
        }
        String name = event.getPacketName().toLowerCase();
        boolean swing = name.contains("swing") || name.contains("animation");
        boolean attack = name.contains("interactentity") || name.contains("useentity") || name.contains("attack");
        if (!swing && !attack) {
            return;
        }
        if (swing) {
            boolean offHand = name.contains("off");
            if (swingMode.is("Off Hand") != offHand) {
                return;
            }
        }
        if (TargetManager.current() instanceof PlayerEntity target && target.isAlive()) {
            confirmed.add(target.getUuid());
            target.setBot(false);
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !scanTimer.hasElapsed(250)) {
            return;
        }
        scanTimer.reset();
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        World world = client.getWorld();
        if (self == null || world == null) {
            return;
        }
        long now = System.currentTimeMillis();
        long minimumLifetime = (long) (ticksExisted.get() * 50.0);
        int inspected = 0;
        for (PlayerEntity player : world.getPlayers()) {
            if (++inspected > 128) {
                break;
            }
            if (player == self) {
                continue;
            }
            long seen = firstSeen.computeIfAbsent(player.getUuid(), key -> now);
            boolean recentSound = now - lastSound.getOrDefault(player.getUuid(), 0L) < 2000L;
            boolean bot = false;
            if (checks.isEnabled("Ping") && player.getPing() <= 0 && !recentSound) {
                bot = true;
            }
            if (checks.isEnabled("Ticks Existed") && now - seen < minimumLifetime && !recentSound) {
                bot = true;
            }
            if (!recentSound && !groundMatch(player)
                    && Math.abs(player.getVelocity().y) < 1.0e-3
                    && now - seen > minimumLifetime) {
                bot = true;
            }
            if (confirmed.contains(player.getUuid())) {
                bot = false;
            }
            player.setBot(bot);
        }
    }

    private boolean groundMatch(PlayerEntity player) {
        return groundCheckMode.is("On Ground") ? player.isOnGround() : !player.isOnGround();
    }
}
