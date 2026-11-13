 









package grim.modules.movement;

import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.SliderSetting;
import grim.util.MathUtil;
import grim.util.Timer;

public final class FastAccel extends Module {
    
    private final SliderSetting boost = new SliderSetting("Boost", 100.0, 0.0, 100.0, 1.0);
    private final BoolSetting holdingWeapon = new BoolSetting("Holding Weapon", false);
    private final BoolSetting notDamaged = new BoolSetting("Not Damaged", false);

    private final Timer timer = new Timer();

    public FastAccel() {
        super("Fast Accel", "Speeds up acceleration while moving on the ground", Category.MOVEMENT);
        registerSettings(boost, holdingWeapon, notDamaged);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null || !player.isOnGround()) {
            return;
        }
        if (notDamaged.get() && player.getHealth() < player.getMaxHealth()) {
            return;
        }
        if (holdingWeapon.get() && !isWeapon(player)) {
            return;
        }
        Vec3d velocity = player.getVelocity();
        double horizontal = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
        if (horizontal < 0.01) {
            return;
        }
        double scale = 1.0 + (boost.get() / 100.0) * 0.02;
        player.setVelocity(new Vec3d(velocity.x * scale, velocity.y, velocity.z * scale));
    }

    private boolean isWeapon(PlayerEntity player) {
        String id = player.getMainHandStack().getItemId().path();
        return id.endsWith("_sword") || id.endsWith("_axe") || id.equals("trident") || id.equals("mace");
    }
}
