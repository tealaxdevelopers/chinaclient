package dev.tealaxdev.china.client.modules.exploit;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Automates the classic item frame dupe: fills empty frames with the held item,
 * optionally rotates them, then breaks the filled frame so the server drops the
 * duplicated item.
 */
public class ItemFrameDupeModule extends Module {
   private final Setting<ModeChoice> modeSetting;
   private final Setting<Float> rangeSetting;
   private final Setting<Integer> delaySetting;
   private final Setting<Float> speedSetting;
   private final Setting<Boolean> fillSetting;
   private final Setting<Boolean> aimSetting;
   private final Setting<Boolean> rotateSetting;
   private final Setting<Integer> orientSetting;
   private final Setting<Boolean> replaceSetting;
   private final Setting<Boolean> swingSetting;
   private final Setting<Boolean> autoDisableSetting;
   private final ElapsedTimer actionTimer = new ElapsedTimer();
   private final ElapsedTimer noFrameTimer = new ElapsedTimer();
   private final ElapsedTimer fillCooldown = new ElapsedTimer();
   private ItemFrame targetFrame;
   private int ignoreFrameId = -1;
   private boolean aimed;
   private int rotationsLeft;

   public ItemFrameDupeModule() {
      super("ItemFrameDupe", "Automates the classic item frame dupe.", ModuleCategory.EXPLOIT);
      this.modeSetting = this.add(new EnumSetting<>("Mode", ModeChoice.DUPE));
      this.rangeSetting = this.add(new NumberSetting<>("Range", 4.5F, 1.0F, 6.0F).withUnit("m"));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 100, 0, 1000).withUnit("ms"));
      this.speedSetting = this.add(new NumberSetting<>("Speed", 2.0F, 1.0F, 4.0F).withUnit("x"));
      this.fillSetting = this.add(new BooleanSetting("Fill", true));
      this.aimSetting = this.add(new BooleanSetting("Aim", true));
      this.rotateSetting = this.add(new BooleanSetting("Rotate", false).markVisibilityDependency());
      this.orientSetting = this.add(new NumberSetting<>("Orient", 0, 0, 7).dependsOn(this.rotateSetting));
      this.replaceSetting = this.add(new BooleanSetting("Replace", false));
      this.swingSetting = this.add(new BooleanSetting("Swing", true));
      this.autoDisableSetting = this.add(new BooleanSetting("AutoDisable", false));
      this.actionTimer.reset();
      this.noFrameTimer.reset();
   }

   @Override
   public void onToggle() {
      this.actionTimer.reset();
      this.noFrameTimer.reset();
      this.fillCooldown.reset();
   }

   @Override
   public void onDisable() {
      this.targetFrame = null;
      this.ignoreFrameId = -1;
      this.aimed = false;
      this.rotationsLeft = 0;
   }

   @EventHandler
   private void onLocalPlayerPreTick(LocalPlayerPreTickEvent event) {
      if (this.isWorldUnavailable() || ClientAccess.cnclientMinecraft.gameMode == null) {
         return;
      }
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (player == null || !player.isAlive() || player.isSpectator() || ClientAccess.cnclientMinecraft.screen != null) {
         return;
      }

      if (this.modeSetting.getValue() == ModeChoice.ITEMFRAME_REPLACE) {
         this.handleReplaceMode(player);
         return;
      }

      ItemFrame frame = this.findTargetFrame(player);
      if (frame == null) {
         if (this.autoDisableSetting.getValue() && this.noFrameTimer.hasElapsed(3000L)) {
            this.disable();
         }
         return;
      }
      this.noFrameTimer.reset();

      if (!this.actionTimer.hasElapsed(this.getActionDelay())) {
         return;
      }

      if (this.aimSetting.getValue() && !this.aimed) {
         this.aimed = true;
         ClientContext.rotationManager.requestRotation(RotationManager.getRotationsToEntity(frame), 100);
         return;
      }

      if (frame.getItem().isEmpty()) {
         if (!this.fillSetting.getValue() || player.getMainHandItem().isEmpty()) {
            this.targetFrame = null;
            return;
         }
         this.interact(frame, player);
         this.ignoreFrameId = frame.getId();
         this.fillCooldown.reset();
         this.targetFrame = null;
         this.aimed = false;
         this.actionTimer.reset();
         return;
      }

      if (this.rotateSetting.getValue() && this.orientSetting.getValue() > 0) {
         if (this.rotationsLeft <= 0) {
            this.rotationsLeft = this.orientSetting.getValue();
         }
         if (this.rotationsLeft > 0) {
            this.interact(frame, player);
            this.rotationsLeft--;
            this.actionTimer.reset();
            return;
         }
      }

      ClientAccess.cnclientMinecraft.gameMode.attack(player, frame);
      if (this.replaceSetting.getValue() && !player.getMainHandItem().isEmpty()) {
         this.interact(frame, player);
      }
      if (this.swingSetting.getValue()) {
         player.swing(InteractionHand.MAIN_HAND);
      }

      this.targetFrame = null;
      this.aimed = false;
      this.rotationsLeft = 0;
      this.actionTimer.reset();
   }

   private void handleReplaceMode(LocalPlayer player) {
      if (player.getMainHandItem().isEmpty()) {
         return;
      }

      ItemFrame frame = this.findTargetFrame(player);
      if (frame == null) {
         if (this.autoDisableSetting.getValue() && this.noFrameTimer.hasElapsed(3000L)) {
            this.disable();
         }
         return;
      }
      this.noFrameTimer.reset();

      if (!this.actionTimer.hasElapsed(this.getActionDelay())) {
         return;
      }

      if (this.aimSetting.getValue() && !this.aimed) {
         this.aimed = true;
         ClientContext.rotationManager.requestRotation(RotationManager.getRotationsToEntity(frame), 100);
         return;
      }

      ClientAccess.cnclientMinecraft.gameMode.attack(player, frame);
      this.interact(frame, player);
      if (this.swingSetting.getValue()) {
         player.swing(InteractionHand.MAIN_HAND);
      }

      this.ignoreFrameId = frame.getId();
      this.fillCooldown.reset();
      this.targetFrame = null;
      this.aimed = false;
      this.actionTimer.reset();
   }

   private long getActionDelay() {
      long configuredDelay = this.delaySetting.getValue().longValue();
      float speed = this.speedSetting.getValue();
      return Math.max(0L, (long)(configuredDelay / Math.max(1.0F, speed)));
   }

   private ItemFrame findTargetFrame(LocalPlayer player) {
      if (this.targetFrame != null) {
         if (this.targetFrame.isAlive() && this.inRange(player, this.targetFrame)) {
            return this.targetFrame;
         }
         this.targetFrame = null;
         this.aimed = false;
         this.rotationsLeft = 0;
      }

      List<ItemFrame> frames = ClientAccess.cnclientMinecraft.level.getEntitiesOfClass(
         ItemFrame.class,
         player.getBoundingBox().inflate(this.rangeSetting.getValue()),
         frame -> frame.isAlive() && this.inRange(player, frame)
      );
      boolean replaceMode = this.modeSetting.getValue() == ModeChoice.ITEMFRAME_REPLACE;

      ItemFrame best = null;
      double bestDistance = Double.MAX_VALUE;
      for (ItemFrame frame : frames) {
         if (frame.getId() == this.ignoreFrameId && !this.fillCooldown.hasElapsed(150L)) {
            continue;
         }
         if (replaceMode && frame.getItem().isEmpty()) {
            continue;
         }
         if (frame.getItem().isEmpty()
            && (!this.fillSetting.getValue() || player.getMainHandItem().isEmpty())) {
            continue;
         }
         double distance = player.getEyePosition().distanceToSqr(frame.getBoundingBox().getCenter());
         if (distance < bestDistance) {
            bestDistance = distance;
            best = frame;
         }
      }

      if (best != this.targetFrame) {
         this.targetFrame = best;
         this.aimed = false;
         this.rotationsLeft = 0;
      }
      return best;
   }

   private boolean inRange(LocalPlayer player, ItemFrame frame) {
      Vec3 center = frame.getBoundingBox().getCenter();
      return player.getEyePosition().distanceToSqr(center) <= this.rangeSetting.getValue() * this.rangeSetting.getValue();
   }

   private void interact(ItemFrame frame, LocalPlayer player) {
      EntityHitResult hit = new EntityHitResult(frame, frame.getBoundingBox().getCenter());
      // 1.21.11 Yarn: entity interaction with a hit result is interactAt().
      InteractionResult result = ClientAccess.cnclientMinecraft.gameMode.interactAt(
         player, frame, hit, InteractionHand.MAIN_HAND
      );
      if (this.swingSetting.getValue() && result != null && result.consumesAction()) {
         player.swing(InteractionHand.MAIN_HAND);
      }
   }

   private enum ModeChoice implements NamedEntry {
      DUPE("Dupe"),
      ITEMFRAME_REPLACE("ItemFrameReplace");

      private final String displayName;

      ModeChoice(String displayName) {
         this.displayName = displayName;
      }

      @Override
      public String getName() {
         return this.displayName;
      }
   }
}
