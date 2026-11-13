package me.itsmahir.traceware.client.modules.impl.client.hud.components;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.impl.render.RenderOverlayEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.utils.animations.AnimatedText;
import me.itsmahir.traceware.api.utils.animations.Easing;
import me.itsmahir.traceware.api.utils.minecraft.WorldUtils;
import me.itsmahir.traceware.client.modules.impl.client.hud.HUDModule;
import me.itsmahir.traceware.client.modules.impl.client.hud.IHudComponent;
import net.minecraft.util.Formatting;
import org.apache.commons.lang3.StringUtils;

import java.awt.*;

import static me.itsmahir.traceware.api.utils.IMinecraft.mc;

public class PositionComponent implements IHudComponent {

    private final AnimatedText coordsAnim = new AnimatedText(300, Easing.Method.EASE_OUT_CUBIC);
    private final AnimatedText dirAnim = new AnimatedText(300, Easing.Method.EASE_OUT_CUBIC);

    @Override
    public void onTick(HUDModule hud) {}

    @Override
    public void onRender(HUDModule hud, RenderOverlayEvent event) {
        if (mc.player == null || mc.world == null) return;

        float chatOffset = hud.positionChatOffset.getValue() ? hud.chatOffset : 0;
        int offset = 0;

        boolean coordsVisible = hud.coordinates.getValue();
        String coordsText = "";
        if (coordsVisible) {
            coordsText = hud.getSecondary() + String.valueOf(mc.player.getBlockX()) +
                    (hud.netherCoordinates.getValue() ? Formatting.GRAY + " [" + hud.getSecondary() + WorldUtils.getNetherPosition(mc.player.getBlockX()) + Formatting.GRAY + "]" : "") +
                    (hud.inversion.getValue() || hud.positionSync.getValue() ? Formatting.RESET : Formatting.GRAY) + ", " +
                    hud.getSecondary() + mc.player.getBlockY() + (hud.inversion.getValue() || hud.positionSync.getValue() ? Formatting.RESET : Formatting.GRAY) + ", " +
                    hud.getSecondary() + mc.player.getBlockZ() +
                    (hud.netherCoordinates.getValue() ? Formatting.GRAY + " [" + hud.getSecondary() + WorldUtils.getNetherPosition(mc.player.getBlockZ()) + Formatting.GRAY + "]" : "");
        }

        float coordsWidth = TraceWare.FONT_MANAGER.getWidth(coordsText);
        coordsAnim.update(coordsText, coordsVisible, coordsWidth);

        if (coordsAnim.shouldRender()) {
            float slideOffset = coordsAnim.getLeftOffset(coordsWidth + 10);
            float widthOffset = coordsAnim.getWidthOffset();
            hud.drawText(event.getContext(), coordsAnim.getLastText(), 2 - slideOffset + widthOffset, mc.getWindow().getScaledHeight() - chatOffset - offset - TraceWare.FONT_MANAGER.getHeight() - 2, null);
            offset += TraceWare.FONT_MANAGER.getHeight();
        }

        boolean dirVisible = hud.direction.getValue();
        String dirText = "";
        if (dirVisible) {
            dirText = hud.getPrimary() + StringUtils.capitalize(mc.player.getMovementDirection().getName()) +
                    (hud.inversion.getValue() ? hud.getSecondary() : Formatting.GRAY) + " [" +
                    (hud.inversion.getValue() ? hud.getSecondary() : Formatting.WHITE) + WorldUtils.getMovementDirection(mc.player.getMovementDirection()) +
                    (hud.inversion.getValue() ? hud.getSecondary() : Formatting.GRAY) + "]";
        }

        float dirWidth = TraceWare.FONT_MANAGER.getWidth(dirText);
        dirAnim.update(dirText, dirVisible, dirWidth);

        if (dirAnim.shouldRender()) {
            float slideOffset = dirAnim.getLeftOffset(dirWidth + 10);
            float widthOffset = dirAnim.getWidthOffset();
            hud.drawText(event.getContext(), dirAnim.getLastText(), 2 - slideOffset + widthOffset, mc.getWindow().getScaledHeight() - chatOffset - offset - TraceWare.FONT_MANAGER.getHeight() - 2, hud.positionSync.getValue() ? null : Color.WHITE);
        }
    }
}