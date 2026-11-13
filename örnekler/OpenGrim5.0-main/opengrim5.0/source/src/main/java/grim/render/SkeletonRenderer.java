package grim.render;

import grim.game.Entity;
import grim.game.PlayerEntity;

import java.awt.Color;

 
public final class SkeletonRenderer {
    private SkeletonRenderer() {
    }

    public static void render(RenderContext context, Entity entity, float tickDelta, Color color, float width) {
        if (!(entity instanceof PlayerEntity player)) {
            return;
        }
        Box box = entity.getBox(tickDelta);
        Vec3d base = entity.getPos();
        double height = box.sizeY();
        double halfWidth = Math.max(0.18, box.sizeX() * 0.25);

        Vec3d feet = base;
        Vec3d hips = base.add(0.0, height * 0.45, 0.0);
        Vec3d chest = base.add(0.0, height * 0.72, 0.0);
        Vec3d head = base.add(0.0, height * 0.96, 0.0);

        Vec3d look = new Vec3d(Math.sin(Math.toRadians(-player.getYaw())), 0.0, Math.cos(Math.toRadians(-player.getYaw())));
        Vec3d shoulderLeft = chest.add(look.z * halfWidth, 0.0, -look.x * halfWidth);
        Vec3d shoulderRight = chest.add(-look.z * halfWidth, 0.0, look.x * halfWidth);
        Vec3d hipLeft = hips.add(look.z * halfWidth * 0.7, 0.0, -look.x * halfWidth * 0.7);
        Vec3d hipRight = hips.add(-look.z * halfWidth * 0.7, 0.0, look.x * halfWidth * 0.7);
        Vec3d footLeft = feet.add(look.z * halfWidth * 0.7, 0.0, -look.x * halfWidth * 0.7);
        Vec3d footRight = feet.add(-look.z * halfWidth * 0.7, 0.0, look.x * halfWidth * 0.7);

        context.drawLine(head, chest, color, width);
        context.drawLine(chest, hips, color, width);
        context.drawLine(shoulderLeft, shoulderRight, color, width);
        context.drawLine(shoulderLeft, hipLeft, color, width);
        context.drawLine(shoulderRight, hipRight, color, width);
        context.drawLine(hipLeft, footLeft, color, width);
        context.drawLine(hipRight, footRight, color, width);
        context.drawLine(shoulderLeft, chest, color, width);
        context.drawLine(shoulderRight, chest, color, width);
    }
}
