 












package grim.modules.player;

import grim.event.PacketEvent;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.ColorSetting;
import grim.settings.GroupSetting;
import grim.settings.ModeSetting;
import grim.settings.SliderSetting;
import grim.util.RotationUtil;

import java.awt.Color;
import java.util.Locale;

public final class Freecam extends Module {
    
    private final BoolSetting renderHand = new BoolSetting("Render Hand", false);
    private final BoolSetting rotate = new BoolSetting("Rotate", false);
    private final BoolSetting disableOnDamage = new BoolSetting("Disable on Damage", false);
    private final SliderSetting speed = new SliderSetting("Speed", 3.0, 1.0, 10.0, 0.1);
    private final GroupSetting renderPosition = new GroupSetting("Render Position");
    private final ModeSetting renderMode = new ModeSetting(this.renderPosition, "Render Mode", "Glow", "Glow", "Textured", "Glow Textured");
    private final ColorSetting positionColor = new ColorSetting(this.renderPosition, "Position Color", new Color(151, 71, 255, 255));

    private static final Vec3d UP = new Vec3d(0.0, 1.0, 0.0);

    private Vec3d cameraPos;
    private Vec3d savedPos;
    private float cameraYaw;
    private float cameraPitch;
    private float savedYaw;
    private float savedPitch;
    private float inputForward;
    private float inputStrafe;
    private float inputVertical;
    private boolean active;

    public Freecam() {
        super("Freecam", "Detaches the camera for free movement", Category.PLAYER);
        registerSettings(renderHand, rotate, disableOnDamage, speed, renderPosition, renderMode, positionColor);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        active = player != null;
        if (player == null) {
            return;
        }
        initializeCamera(player);
    }

    private void initializeCamera(PlayerEntity player) {
        savedPos = player.getPos();
        savedYaw = player.getYaw();
        savedPitch = player.getPitch();
        cameraPos = player.getEyePos();
        cameraYaw = savedYaw;
        cameraPitch = savedPitch;
        inputForward = 0.0f;
        inputStrafe = 0.0f;
        inputVertical = 0.0f;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        active = false;
        inputForward = 0.0f;
        inputStrafe = 0.0f;
        inputVertical = 0.0f;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        active = false;
        cameraPos = null;
        savedPos = null;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        if (player == null || client.getWorld() == null) {
            return;
        }
        if (!active) {
            initializeCamera(player);
            active = true;
        }
        if (disableOnDamage.get() && player.getHurtTime() > 0) {
            setEnabled(false);
            return;
        }
        if (rotate.get()) {
            cameraYaw = player.getYaw();
            cameraPitch = player.getPitch();
        }
        moveCamera();
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || event == null || !event.isIncoming() || !disableOnDamage.get()) {
            return;
        }
        String name = event.getPacketName() == null ? "" : event.getPacketName().toLowerCase(Locale.ROOT);
        if (name.contains("damage") || name.contains("health")) {
            setEnabled(false);
        }
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled() || context == null || savedPos == null) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        Vec3d base = player != null ? player.getPos() : savedPos;
        Box box = new Box(base.x - 0.35, base.y, base.z - 0.35,
                base.x + 0.35, base.y + 1.8, base.z + 0.35);
        Color color = positionColor.get();
        boolean outline = renderMode.is("Glow") || renderMode.is("Glow Textured");
        boolean fill = renderMode.is("Textured") || renderMode.is("Glow Textured");
        context.drawBox(box, color, color, outline, fill);
    }

     
    public void setInput(float forward, float strafe, float vertical) {
        this.inputForward = clamp(forward);
        this.inputStrafe = clamp(strafe);
        this.inputVertical = clamp(vertical);
    }

     
    public void rotateCamera(float yawDelta, float pitchDelta) {
        if (rotate.get()) {
            return;
        }
        cameraYaw += yawDelta;
        cameraPitch = (float) Math.max(-89.0, Math.min(89.0, cameraPitch + pitchDelta));
    }

    public Vec3d getCameraPos() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (cameraPos == null) {
            return player == null ? new Vec3d(0.0, 0.0, 0.0) : player.getEyePos();
        }
        return cameraPos;
    }

    public float getCameraYaw() {
        return cameraYaw;
    }

    public float getCameraPitch() {
        return cameraPitch;
    }

    public boolean isCameraDetached() {
        return isEnabled() && active;
    }

    public boolean shouldRenderHand() {
        return isEnabled() && renderHand.get();
    }

    private void moveCamera() {
        if (cameraPos == null) {
            return;
        }
        float forward = inputForward;
        float strafe = inputStrafe;
        float vertical = inputVertical;
        if (forward == 0.0f && strafe == 0.0f && vertical == 0.0f) {
            return;
        }
        Vec3d look = RotationUtil.lookVector(cameraYaw, cameraPitch);
        Vec3d right = UP.cross(look).normalize();
        Vec3d delta = look.multiply(forward).add(right.multiply(strafe)).add(UP.multiply(vertical));
        if (delta.length() > 1.0) {
            delta = delta.normalize();
        }
        double factor = Math.max(0.01, speed.get() * 0.05);
        cameraPos = cameraPos.add(delta.multiply(factor));
    }

    private float clamp(float value) {
        return Math.max(-1.0f, Math.min(1.0f, value));
    }
}
