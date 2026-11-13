 














package grim.modules.combat;

import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.MathUtil;
import grim.util.Timer;

public final class KnockbackDisplacement extends Module {
    
    private final SliderSetting givenDirection = new SliderSetting("Given Direction", 180.0, -180.0, 180.0, 1.0);
    private final ModeSetting knockbackDirection = new ModeSetting("Knockback Direction", "Dynamic", "Dynamic", "Direction");
    private final SliderSetting angleStep = new SliderSetting("Angle Step", 90.0, 1.0, 180.0, 1.0);
    private final KeybindSetting changeAngleKey = new KeybindSetting("Change Angle Key", "Unbound");
    private final ModeSetting displace = new ModeSetting("Displace", "Always", "Always", "With Knockback Only");
    private final BoolSetting hideRotation = new BoolSetting("Hide Rotation", false);
    private final ModeSetting mode = new ModeSetting("Mode", "Rotation", "Rotation", "Instant");

    
    private final Timer impulseTimer = new Timer();
    private Vec3d lastVelocity = new Vec3d(0, 0, 0);
    private int lastHurtTime;
    private float originalYaw;
    private float originalPitch;
    private boolean rotationStored;
    private float targetYaw;
    private boolean active;

    public KnockbackDisplacement() {
        super("Knockback Displacement", "Pushes targets toward a custom direction", Category.COMBAT);
        registerSettings(givenDirection, knockbackDirection, angleStep, changeAngleKey, displace, hideRotation, mode);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        active = false;
        rotationStored = false;
        lastVelocity = new Vec3d(0, 0, 0);
        lastHurtTime = 0;
        impulseTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreRotation();
        active = false;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreRotation();
        active = false;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self == null) {
            return;
        }
        Vec3d velocity = self.getVelocity();
        boolean knockback = self.getHurtTime() > 0 && (lastHurtTime == 0 || impulseTimer.elapsed() < 350L);
        double horizontal = velocity.horizontalLength();
        double deltaX = velocity.x - lastVelocity.x;
        double deltaZ = velocity.z - lastVelocity.z;
        boolean burst = horizontal > 0.3 && deltaX * deltaX + deltaZ * deltaZ > 0.0025;
        boolean impulse = knockback || (displace.is("Always") && burst);
        if (displace.is("With Knockback Only") && !knockback) {
            if (active && self.getHurtTime() == 0) {
                finishDisplacement();
            }
            lastVelocity = velocity;
            lastHurtTime = self.getHurtTime();
            return;
        }
        if (!impulse) {
            if (active && self.getHurtTime() == 0) {
                finishDisplacement();
            }
            lastVelocity = velocity;
            lastHurtTime = self.getHurtTime();
            return;
        }
        if (!active) {
            originalYaw = self.getYaw();
            originalPitch = self.getPitch();
            rotationStored = hideRotation.get();
            targetYaw = calculateTargetYaw(self, velocity);
            impulseTimer.reset();
            active = true;
        } else if (knockback) {
            targetYaw = calculateTargetYaw(self, velocity);
        }
        if (mode.is("Instant")) {
            self.setRotation(targetYaw, self.getPitch());
        } else {
            float current = self.getYaw();
            float delta = MathUtil.wrapDegrees(targetYaw - current);
            float step = Math.max(1.0f, angleStep.getFloat());
            if (Math.abs(delta) <= step) {
                self.setRotation(targetYaw, self.getPitch());
            } else {
                self.setRotation(current + Math.signum(delta) * step, self.getPitch());
            }
        }
        lastVelocity = velocity;
        lastHurtTime = self.getHurtTime();
    }

    private float calculateTargetYaw(PlayerEntity self, Vec3d velocity) {
        if (knockbackDirection.is("Direction")) {
            return givenDirection.getFloat();
        }
        double horizontal = velocity.horizontalLength();
        float base;
        if (horizontal > 0.04) {
            base = (float) (Math.toDegrees(Math.atan2(velocity.z, velocity.x)) - 90.0);
        } else {
            base = self.getYaw();
        }
        float step = angleStep.getFloat();
        return MathUtil.wrapDegrees(base + step);
    }

    private void finishDisplacement() {
        active = false;
        restoreRotation();
    }

    private void restoreRotation() {
        if (!rotationStored) {
            return;
        }
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null) {
            self.setRotation(originalYaw, originalPitch);
        }
        rotationStored = false;
    }
}
