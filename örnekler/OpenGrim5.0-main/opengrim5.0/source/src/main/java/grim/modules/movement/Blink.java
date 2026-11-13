 














package grim.modules.movement;

import grim.event.PacketEvent;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.Timer;

import java.awt.Color;
import java.util.Locale;

public final class Blink extends Module {
    
    private final SliderSetting disablePackets = new SliderSetting("Disable Packets", 17.0, 1.0, 1000.0, 1.0);
    private final KeybindSetting cancelKey = new KeybindSetting("Cancel Key", "Unbound");
    private final BoolSetting pulse = new BoolSetting("Pulse", false);
    private final BoolSetting autoDisable = new BoolSetting("Auto Disable", false);
    private final BoolSetting disableOnVelocity = new BoolSetting("Disable on Velocity", false);
    private final GroupSetting renderPosition = new GroupSetting("Render Position");
    private final ModeSetting renderMode = new ModeSetting(this.renderPosition, "Render Mode", "Glow", "Glow", "Textured", "Glow Textured");
    private final ColorSetting positionColor = new ColorSetting(this.renderPosition, "Position Color", new Color(151, 71, 255, 255));
    private final SliderSetting pulsePackets = new SliderSetting("Pulse Packets", 17.0, 1.0, 1000.0, 1.0);

    private final Timer pulseTimer = new Timer();
    private boolean holding;
    private int heldPackets;
    private Vec3d heldPosition;

    public Blink() {
        super("Blink", "Temporarily stops sending movement packets", Category.MOVEMENT);
        registerSettings(disablePackets, cancelKey, pulse, autoDisable, disableOnVelocity, renderPosition,
                renderMode, positionColor, pulsePackets);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        holding = true;
        heldPackets = 0;
        heldPosition = positionOfPlayer();
        pulseTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        holding = false;
        heldPackets = 0;
        heldPosition = null;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        holding = false;
        heldPackets = 0;
        heldPosition = null;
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
        if (disableOnVelocity.get()
                && (player.getHurtTime() > 0 || player.getVelocity().horizontalLength() > 0.45)) {
            setEnabled(false);
            return;
        }
        if (heldPosition == null) {
            heldPosition = player.getPos();
        }
        if (pulse.get()) {
            long pulsePeriod = Math.max(100L, pulsePackets.getInt() * 5L);
            if (pulseTimer.hasElapsed(pulsePeriod)) {
                pulseTimer.reset();
                holding = !holding;
                if (holding) {
                    heldPosition = player.getPos();
                }
            }
        } else {
            holding = true;
        }
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !event.isOutgoing() || !isMovementPacket(event.getPacketName())) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        if (heldPosition == null) {
            heldPosition = player.getPos();
        }
        if (!holding) {
            heldPosition = player.getPos();
            return;
        }
        if (pulse.get() && heldPackets >= Math.max(1, pulsePackets.getInt())) {
            
            heldPackets = 0;
            heldPosition = player.getPos();
            return;
        }
        event.cancel();
        heldPackets++;
        if (autoDisable.get() && heldPackets >= Math.max(1, disablePackets.getInt())) {
            setEnabled(false);
        }
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled() || heldPosition == null) {
            return;
        }
        Color color = positionColor.get();
        String mode = renderMode.get();
        boolean outline = !mode.equals("Textured");
        boolean fill = !mode.equals("Glow");
        Box box = new Box(heldPosition.x - 0.3, heldPosition.y, heldPosition.z - 0.3,
                heldPosition.x + 0.3, heldPosition.y + 1.8, heldPosition.z + 0.3);
        context.drawBox(box, color, new Color(color.getRed(), color.getGreen(), color.getBlue(), 55),
                outline, fill);
    }

    private boolean isMovementPacket(String packetName) {
        String name = packetName.toLowerCase(Locale.ROOT);
        return name.contains("playermove") || name.contains("playerposition")
                || name.contains("playerlook") || name.contains("lookandonground")
                || name.contains("ongroundonly") || name.contains("playerinput")
                || name.contains("inputpacket");
    }

    private Vec3d positionOfPlayer() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        return player == null ? null : player.getPos();
    }
}
