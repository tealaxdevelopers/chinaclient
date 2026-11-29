package dev.tealaxdev.china.client.events;

//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif

public class MultiPlayerGameModeHandleInventoryMouseClickEvent extends CancellableEvent {
   private final int containerId;
   private final int slotId;
   private final int button;
//#if MC_1_21_11
   private final ClickType clickType;
//#else
   private final ContainerInput clickType;
//#endif

   public int getContainerId() {
      return this.containerId;
   }

   public int getSlotId() {
      return this.slotId;
   }

   public int getButton() {
      return this.button;
   }

//#if MC_1_21_11
   public ClickType getClickType() {
//#else
   public ContainerInput getContainerInput() {
//#endif
      return this.clickType;
   }

//#if MC_1_21_11
   public MultiPlayerGameModeHandleInventoryMouseClickEvent(int containerId, int slotId, int button, ClickType clickType) {
//#else
   public MultiPlayerGameModeHandleInventoryMouseClickEvent(int containerId, int slotId, int button, ContainerInput clickType) {
//#endif
      this.containerId = containerId;
      this.slotId = slotId;
      this.button = button;
      this.clickType = clickType;
   }

   public static final class After extends MultiPlayerGameModeHandleInventoryMouseClickEvent {
//#if MC_1_21_11
      public After(int containerId, int slotId, int button, ClickType clickType) {
//#else
      public After(int containerId, int slotId, int button, ContainerInput clickType) {
//#endif
         super(containerId, slotId, button, clickType);
      }
   }

   public static final class AfterStackHash extends MultiPlayerGameModeHandleInventoryMouseClickEvent {
//#if MC_1_21_11
      public AfterStackHash(int containerId, int slotId, int button, ClickType clickType) {
//#else
      public AfterStackHash(int containerId, int slotId, int button, ContainerInput clickType) {
//#endif
         super(containerId, slotId, button, clickType);
      }
   }

   public static final class BeforeContainerClick extends CancellableEvent {
   }
}

