package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.modules.player.RotationLockModule;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

public final class AngleCommand extends Command {
   private static RotationLockModule rotationLock;

   public AngleCommand() {
      super("angle");
   }

   /**
    * Resolved lazily: a static snapshot taken at class load could run before
    * the module registry is populated and stay null forever.
    */
   private static RotationLockModule getRotationLock() {
      if (rotationLock == null) {
         rotationLock = ClientContext.getModule(RotationLockModule.class);
      }
      return rotationLock;
   }

   @Override
   public void exec(LiteralArgumentBuilder builder) {
      String positionArgumentName = "pos";
      PositionArgument positionArgument = new PositionArgument();
      RequiredArgumentBuilder positionBuilder = Command.argument(positionArgumentName, positionArgument);
      LiteralArgumentBuilder yawLockBuilder = Command.literal("yawlock");
      com.mojang.brigadier.Command<Object> yawLockAction = commandContext -> {
         Vec3 position = (Vec3)commandContext.getArgument("pos", Vec3.class);
         RotationLockModule lock = getRotationLock();
         if (lock == null) {
            ChatUtils.printChat(Component.literal("Rotation lock module is not available."), -1);
            return 0;
         }
         float[] rotations = RotationManager.getRotationsToPosition(position);
         // The value setting only drives the lock while Yaw and Custom are
         // enabled (calculateYaw() otherwise snaps the current yaw), so a
         // bare setValue() left "yawlock" silently doing nothing.
         lock.yawSetting.setValue(true);
         lock.customYawSetting.setValue(true);
         lock.yawValueSetting.setValue(rotations[0]);
         return 1;
      };
      ArgumentBuilder yawLock = yawLockBuilder.executes(yawLockAction);
      RequiredArgumentBuilder positionWithYawLock = (RequiredArgumentBuilder)positionBuilder.then(yawLock);
      com.mojang.brigadier.Command<Object> angleAction = commandContext -> {
         Vec3 position = (Vec3)commandContext.getArgument("pos", Vec3.class);
         float[] rotations = RotationManager.getRotationsToPosition(position);
         String messageText = String.format(java.util.Locale.ROOT, "Calculated angle. Yaw: %.1f, Pitch: %.1f.", rotations[0], rotations[1]);
         Component message = Component.literal(messageText);
         ChatUtils.printChat(message, -1);
         return 1;
      };
      ArgumentBuilder angle = positionWithYawLock.executes(angleAction);
      builder.then(angle);
   }
}
