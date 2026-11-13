 














package grim.modules.combat;

import grim.event.PacketEvent;
import grim.event.SoundEvent;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.ColorUtil;
import grim.util.MathUtil;
import grim.util.Timer;

import java.awt.Color;
import java.util.Locale;

public final class FakeLag extends Module {
    
    private final SliderSetting resetTime = new SliderSetting("Reset Time", 100.0, 0.0, 1000.0, 5.0);
    private final RangeSetting lagRangeDistance = new RangeSetting("Lag Range Distance", 1.0, 6.0, 0.1);
    private final ModeSetting mode = new ModeSetting("Mode", "Normal", "Normal", "Lag Range");
    private final BoolSetting resetOnExplosion = new BoolSetting("Reset On Explosion", true);
    private final BoolSetting resetOnHealthUpdate = new BoolSetting("Reset On Health Update", false);
    private final RangeSetting packetInterval = new RangeSetting("Packet Interval", 0.0, 2000.0, 5.0);
    private final BoolSetting resetOnKnockback = new BoolSetting("Reset On Knockback", false);
    private final GroupSetting renderPosition = new GroupSetting("Render Position");
    private final ModeSetting renderMode = new ModeSetting(this.renderPosition, "Render Mode", "Glow", "Glow", "Textured", "Glow Textured");
    private final ColorSetting positionColor = new ColorSetting(this.renderPosition, "Position Color", new Color(151, 71, 255, 255));

    
    private final Timer releaseTimer = new Timer();
    private final Timer resendTimer = new Timer();
    private final Timer catchUpTimer = new Timer();
    private Vec3d heldPosition;
    private Vec3d lastVelocity = new Vec3d(0, 0, 0);
    private float lastHealth = -1.0f;
    private boolean lagging;
    private boolean pendingReset;

    public FakeLag() {
        super("Fake Lag", "Creates an artificial lag effect", Category.COMBAT);
        registerSettings(resetTime, lagRangeDistance, mode, resetOnExplosion, resetOnHealthUpdate, packetInterval, resetOnKnockback, renderPosition, renderMode, positionColor);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        heldPosition = null;
        lastHealth = -1.0f;
        lastVelocity = new Vec3d(0, 0, 0);
        lagging = false;
        pendingReset = false;
        releaseTimer.reset();
        resendTimer.reset();
        catchUpTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        lagging = false;
        heldPosition = null;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        lagging = false;
        heldPosition = null;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        World world = client.getWorld();
        if (self == null || world == null) {
            return;
        }
        if (pendingReset) {
            releaseLag(self);
            pendingReset = false;
        }
        if (resetOnHealthUpdate.get() && lastHealth >= 0.0f && Math.abs(self.getHealth() - lastHealth) > 0.5f) {
            releaseLag(self);
        }
        lastHealth = self.getHealth();
        Vec3d velocity = self.getVelocity();
        if (resetOnKnockback.get() && isKnockback(velocity)) {
            releaseLag(self);
        }
        lastVelocity = velocity;
        if (!lagging && !isLagRangeSatisfied(world, self)) {
            heldPosition = null;
            catchUpTimer.reset();
            return;
        }
        if (lagging) {
            if (releaseTimer.hasElapsed(effectiveResetMillis())) {
                releaseLag(self);
            }
            return;
        }
        if (catchUpTimer.hasElapsed(55L)) {
            lagging = true;
            heldPosition = self.getPos();
            releaseTimer.reset();
            resendTimer.reset();
        }
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !lagging || !event.isOutgoing()) {
            return;
        }
        if (!isMovementPacket(event.getPacketName())) {
            return;
        }
        long interval = effectiveIntervalMillis();
        if (resendTimer.hasElapsed(interval)) {
            resendTimer.reset();
            return;
        }
        event.cancel();
    }

    @Override
    public void onSound(SoundEvent event) {
        if (!isEnabled() || !resetOnExplosion.get()) {
            return;
        }
        String id = event.getIdentifier() == null ? "" : event.getIdentifier().toLowerCase(Locale.ROOT);
        if (id.contains("explode") || id.contains("explosion")) {
            pendingReset = true;
        }
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled() || !lagging || heldPosition == null) {
            return;
        }
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self == null) {
            return;
        }
        double width = Math.max(0.6, self.getBox().sizeX());
        double height = Math.max(1.8, self.getBox().sizeY());
        Box box = new Box(heldPosition.x - width * 0.5, heldPosition.y, heldPosition.z - width * 0.5,
                heldPosition.x + width * 0.5, heldPosition.y + height, heldPosition.z + width * 0.5);
        Color color = positionColor.get();
        boolean outline = renderMode.is("Glow") || renderMode.is("Glow Textured");
        boolean fill = renderMode.is("Textured") || renderMode.is("Glow Textured");
        context.drawBox(box, color, ColorUtil.withAlpha(color, 55), outline, fill);
    }

    private void releaseLag(PlayerEntity self) {
        lagging = false;
        heldPosition = self.getPos();
        catchUpTimer.reset();
        resendTimer.reset();
        releaseTimer.reset();
    }

    private boolean isLagRangeSatisfied(World world, PlayerEntity self) {
        if (mode.is("Normal")) {
            return true;
        }
        double range = Math.max(1.0, lagRangeDistance.getHigh());
        return world.getClosestPlayer(self.getPos(), range) != null;
    }

    private boolean isKnockback(Vec3d velocity) {
        double deltaX = velocity.x - lastVelocity.x;
        double deltaZ = velocity.z - lastVelocity.z;
        double horizontal = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
        return horizontal > 0.42 || deltaX * deltaX + deltaZ * deltaZ > 0.09;
    }

    private boolean isMovementPacket(String name) {
        if (name == null) {
            return false;
        }
        String value = name.toLowerCase(Locale.ROOT);
        return value.contains("move") || value.contains("position")
                || value.contains("look") || value.contains("input");
    }

    private long effectiveResetMillis() {
        return Math.max(25L, Math.round(resetTime.get()));
    }

    private long effectiveIntervalMillis() {
        double low = packetInterval.getLow();
        double high = packetInterval.getHigh();
        if (low <= 0.001 && high >= 1999.0) {
            return 125L;
        }
        return Math.max(20L, Math.round(MathUtil.clamp((low + high) * 0.5, 20.0, 2000.0)));
    }
}
