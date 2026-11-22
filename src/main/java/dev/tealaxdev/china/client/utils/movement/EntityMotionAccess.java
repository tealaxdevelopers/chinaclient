package dev.tealaxdev.china.client.utils.movement;

import net.minecraft.world.phys.Vec3;

public interface EntityMotionAccess {
   float getCameraYaw();

   void setCameraPitch(float pitch);

   float getCameraPitch();

   void setCameraYaw(float yaw);

   Vec3 cnclient$getPrevVelocity();
}
