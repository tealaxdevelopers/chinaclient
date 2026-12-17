package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;
import net.minecraft.world.entity.MoverType;

/**
 * NoPush: cancels velocity changes caused by other entities, pushing blocks,
 * liquids and pistons. Entity pushing and bubble/liquid pushes are cancelled in
 * EntityMixin; piston and shulker moves are dropped in LocalPlayerMoveEvent.
 */
public class NoPushModule extends Module {
   public final Setting<Boolean> entityPushSetting;
   public final Setting<Boolean> blockPushSetting;
   public final Setting<Boolean> liquidPushSetting;
   public final Setting<Boolean> pistonPushSetting;

   public NoPushModule() {
      super("NoPush", "Prevents you from being pushed by entities, blocks, liquids and pistons.", ModuleCategory.MOVEMENT);
      this.entityPushSetting = this.add(new BooleanSetting("EntityPush", true));
      this.blockPushSetting = this.add(new BooleanSetting("BlockPush", true));
      this.liquidPushSetting = this.add(new BooleanSetting("LiquidPush", true));
      this.pistonPushSetting = this.add(new BooleanSetting("PistonPush", true));
   }

   @EventHandler
   private void onLocalPlayerMove(LocalPlayerMoveEvent event) {
      MoverType moverType = event.getMoverType();
      if (moverType == MoverType.PISTON && this.pistonPushSetting.getValue()) {
         event.cancel();
         return;
      }
      if (this.blockPushSetting.getValue()
         && (moverType == MoverType.SHULKER || moverType == MoverType.SHULKER_BOX)) {
         event.cancel();
      }
   }
}
