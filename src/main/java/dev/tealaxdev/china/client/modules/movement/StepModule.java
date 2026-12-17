package dev.tealaxdev.china.client.modules.movement;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.StepHeightEvent;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.managers.TickRateController;
import dev.tealaxdev.china.client.managers.HoleManager;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;

public class StepModule extends Module {
   private static HoleSnapModule holeSnap;
   final Setting<ModeChoice> modeSetting;
   private final Setting<Float> heightSetting;
   private final Setting<Boolean> safeDisableSetting;
   final Setting<Boolean> useTimerSetting;
   private final Setting<Float> timerSpeedSetting;
   private final Setting<Boolean> strictSetting;
   private boolean usingStepTimer;
   private int stepCount;

   @Override
   public String getInfo() {
      return FontRenderer.capitalize(this.modeSetting.getValue());
   }

   @Override
   public void onDisable() {
      this.usingStepTimer = false;
      this.stepCount = 0;
   }

   @EventHandler(priority = -100)
   private void onLocalPlayerPreTickEvent(LocalPlayerPreTickEvent event) {
      if (this.stepCount <= 0) {
         return;
      }
      HoleManager holes = ClientContext.holeManager;
      BlockPos position = PlayerStateUtils.getLocalRoundedBlockPosition();
      if (!holes.intersectsHole(position)) {
         return;
      }
      if (this.safeDisableSetting.getValue()) {
         this.disable();
      }
   }

   @EventHandler
   private void onStepHeight(StepHeightEvent event) {
      if (holeSnap != null && holeSnap.shouldPauseStep()) {
         // The timer is requested only in the Post branch below, so a pause
         // must drop the request from an earlier tick just like the other
         // early-return guards in this handler do.
         TickRateController timer = ClientContext.tickRateController;
         timer.releaseMultiplier(this);
         return;
      }
      if (!ClientAccess.mc().player.onGround() || PlayerStateUtils.getTrackedFallDistance() > 0.0F
         || !ClientAccess.mc().player.verticalCollision) {
         TickRateController timer = ClientContext.tickRateController;
         timer.releaseMultiplier(this);
         return;
      }
      if (EventStage.Pre == event.getStage()) {
         Setting<Float> height = this.heightSetting;
         float requestedHeight = height.getValue();
         event.setHeight(requestedHeight);
      }

      if (event.getStage() != EventStage.Post) {
         return;
      }

      double actualHeight = event.getHeight();
      if (actualHeight <= 0.6D) {
         TickRateController timer = ClientContext.tickRateController;
         timer.releaseMultiplier(this);
         return;
      }

      if (this.modeSetting.getValue() == StepModule.ModeChoice.VANILLA) {
         // Switching from NORMAL to VANILLA while a step timer is active left
         // the request in the controller with no later branch to release it.
         ClientContext.tickRateController.releaseMultiplier(this);
         this.stepCount++;
         return;
      }

      ArrayList<Double> offsets = new ArrayList<>();
      if (this.useTimerSetting.getValue()) {
         if (!PlayerStateUtils.isInCobweb(ClientAccess.mc().player)) {
            TickRateController timer = ClientContext.tickRateController;
            float requestedSpeed = this.timerSpeedSetting.getValue();
            timer.requestMultiplier(this, requestedSpeed);
            this.usingStepTimer = true;
         }
      }

      this.stepCount++;
      float height = event.getHeight();
      if (this.strictSetting.getValue()) {
         // Strict sends the ascending NCP confirm ladder instead of the
         // generic one; heights above 1.1661 append the real step so the
         // server sees a continuous climb.
         offsets.addAll(this.buildStrictOffsets(height));
      } else if (height <= 1.0F) {
         offsets.addAll(List.of(0.42D * height, 0.75D * height));
      } else if (height <= 1.5D) {
         offsets.addAll(List.of(0.42D, 0.75D, 1.0D, 1.16D, 1.23D, 1.2D));
      } else if (height <= Math.min(2.0D, this.heightSetting.getValue())) {
         offsets.addAll(List.of(0.42D, 0.78D, 0.63D, 0.51D, 0.9D, 1.21D, 1.45D, 1.43D));
      } else if (height <= this.heightSetting.getValue()) {
         // Tall steps (above 2.0 blocks) need the longer offset ladder from ORH;
         // the 2.0 ladder tops out at 1.43 and never clears the block.
         offsets.addAll(List.of(0.42D, 0.821D, 0.699D, 0.599D, 1.022D, 1.372D, 1.652D, 1.869D, 2.019D, 1.907D));
      }

      if (offsets.isEmpty()) {
         // No offsets means no step was really applied this tick; the timer
         // requested above must not survive until the module is toggled.
         TickRateController timer = ClientContext.tickRateController;
         timer.releaseMultiplier(this);
         return;
      }
      for (Double offset : offsets) {
         double x = ClientAccess.mc().player.getX();
         double baseY = ClientAccess.mc().player.getY();
         double y = baseY + offset;
         double z = ClientAccess.mc().player.getZ();
         // The confirm ladder simulates the ascent, so every intermediate
         // position is airborne. Sending onGround=true at a raised Y makes
         // the server see a ground claim it can disprove and flag the step.
         PacketSender.sendPosition(x, y, z, false);
      }
   }

   /**
    * Builds the strict (NCP confirm) step ladder for a real step height.
    *
    * @param stepHeight Vertical distance the player actually stepped
    * @return Ordered offsets, ending at the real step height
    */
   private List<Double> buildStrictOffsets(float stepHeight) {
      if (stepHeight > 1.1661F) {
         return List.of(0.42D, 0.7532D, 1.001D, 1.1661D, (double)stepHeight);
      }
      if (stepHeight > 1.015F) {
         return List.of(0.42D, 0.7532D, 1.001D, (double)stepHeight);
      }
      return List.of(0.42D * stepHeight, 0.7532D * stepHeight, (double)stepHeight);
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      this.usingStepTimer = false;
   }

   public boolean isUsingTimer() {
      return this.usingStepTimer;
   }

   public static void bindReferencedModules(ModuleRegistry registry) {
      holeSnap = (HoleSnapModule)registry.getModule(HoleSnapModule.class);
   }

   public StepModule() {
      super("Step", "Allows you to step up blocks without jumping.", ModuleCategory.MOVEMENT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", StepModule.ModeChoice.VANILLA));
      this.heightSetting = this.add(new NumberSetting<>("Height", 2.0F, 1.0F, 4.0F).withUnit("m"));
      this.safeDisableSetting = this.add(new BooleanSetting("SafeDisable", false));
      Predicate<Object> timerVisibility = ignored -> this.modeSetting.getValue() == ModeChoice.NORMAL;
      this.useTimerSetting = this.add(new BooleanSetting("UseTimer", true, timerVisibility).markVisibilityDependency());
      Predicate<Object> timerSpeedVisibility = ignored -> this.modeSetting.getValue() == ModeChoice.NORMAL && this.useTimerSetting.isExpanded();
      this.timerSpeedSetting = this.add(new NumberSetting<>("TimerSpeed", 0.3F, 0.01F, 1.0F, timerSpeedVisibility));
      Predicate<Object> strictVisibility = ignored -> this.modeSetting.getValue() == ModeChoice.NORMAL;
      this.strictSetting = this.add(new BooleanSetting("Strict", false, strictVisibility));
      this.stepCount = 0;
   }

   public enum ModeChoice implements NamedEntry {
      VANILLA("Vanilla"),
      NORMAL("Normal");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      ModeChoice(String displayName) {
         this.displayName = displayName;
      }
   }
}
