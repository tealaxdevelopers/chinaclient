package dev.tealaxdev.china.client.access;

public interface LocalPlayerTickAccess {
   void sendMovementPacketsWrapper();

   void superTick();

   void resetEvent();

   void cnclient$updateServer(float yaw, float pitch);

   void resetRotations();
}
