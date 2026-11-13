 










package grim.modules.movement;

import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.MultiKeybindSetting;
import grim.settings.RangeSetting;
import grim.settings.SliderSetting;

import java.util.Random;

public final class Sprint extends Module {
    
    private final MultiKeybindSetting ignore = new MultiKeybindSetting("Ignore", "Blindness", "Hunger", "Collision");
    private final RangeSetting motionWhenHurt = new RangeSetting("Motion When Hurt", 0.0, 100.0, 1.0);
    private final RangeSetting hurtTime = new RangeSetting("Hurt Time", 1.0, 10.0, 1.0);
    private final SliderSetting chance = new SliderSetting("Chance", 100.0, 0.0, 100.0, 1.0);
    private final MultiKeybindSetting stopOn = new MultiKeybindSetting("Stop On", "Ground", "Air");
    private final RangeSetting motion = new RangeSetting("Motion", 0.0, 100.0, 1.0);
    private final BoolSetting keepSprint = new BoolSetting("Keep Sprint", false);

    private final Random random = new Random();

    public Sprint() {
        super("Sprint", "Keeps the player sprinting", Category.MOVEMENT);
        registerSettings(ignore, motionWhenHurt, hurtTime, chance, stopOn, motion, keepSprint);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        if ((stopOn.isEnabled("Ground") && player.isOnGround())
                || (stopOn.isEnabled("Air") && !player.isOnGround())) {
            if (!keepSprint.get()) {
                player.setSprinting(false);
            }
            return;
        }
        if (chance.get() < 100.0 && random.nextDouble() * 100.0 > chance.get()) {
            return;
        }
        Vec3d velocity = player.getVelocity();
        double speed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z) * 100.0;
        boolean moving = speed >= motion.getLow() && speed <= motion.getHigh();
        if (!moving && !keepSprint.get()) {
            player.setSprinting(false);
            return;
        }
        if (player.getHealth() < player.getMaxHealth()
                && hurtTime.getLow() <= player.getMaxHealth() - player.getHealth()
                && hurtTime.getHigh() >= player.getMaxHealth() - player.getHealth()) {
            double hurtSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z) * 100.0;
            if (hurtSpeed < motionWhenHurt.getLow() || hurtSpeed > motionWhenHurt.getHigh()) {
                player.setSprinting(false);
                return;
            }
        }
        player.setSprinting(true);
    }
}
