package dev.tealaxdev.china.client.utils.combat;

public interface EndCrystalState {
   long getSpawnTime();

   void setClientAttacked(boolean attacked);

   boolean isClientAttacked();
}
