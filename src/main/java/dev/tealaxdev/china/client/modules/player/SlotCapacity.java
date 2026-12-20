package dev.tealaxdev.china.client.modules.player;

public final class SlotCapacity {
   private final int slotIndex;
   private final int capacity;
   private int count;

   public SlotCapacity(int slotIndex, int capacity, int count) {
      this.slotIndex = slotIndex;
      this.count = count;
      this.capacity = capacity;
   }

   public int getSlotIndex() {
      return this.slotIndex;
   }

   public int getCapacity() {
      return this.capacity;
   }

   public int getCount() {
      return this.count;
   }

   public void setCount(int count) {
      int capacity = this.getCapacity();
      // A pickup distribution can drive the tracked count below zero when
      // its model and the server disagree; never store a negative count.
      this.count = Math.max(0, Math.min(count, capacity));
   }

}
