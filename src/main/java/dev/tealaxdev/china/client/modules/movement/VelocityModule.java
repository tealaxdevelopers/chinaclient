package dev.tealaxdev.china.client.modules.movement;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.ClientPacketListenerHandleExplosionEvent;
import dev.tealaxdev.china.client.events.ClientPacketListenerHandleSetEntityMotionEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.FishingHookPullEntityEvent;
import dev.tealaxdev.china.client.events.LocalPlayerMoveTowardsClosestSpaceEvent;
import dev.tealaxdev.china.client.events.LocalPlayerSendPositionEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeUseItemOnEvent;
import dev.tealaxdev.china.client.utils.movement.VelocityModeHandler;
import dev.tealaxdev.china.client.utils.movement.GrimVelocityHandler;
import dev.tealaxdev.china.client.utils.movement.WallsVelocityHandler;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.utils.inventory.EnchantmentUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.math.MathUtils;

import dev.tealaxdev.china.client.managers.RotationManager;
import java.util.function.Predicate;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.item.enchantment.Enchantments;

public class VelocityModule extends Module {
   public final Setting<ModeChoice> modeSetting;
   public final Setting<Integer> horizontalSetting;
   public final Setting<Integer> verticalSetting;
   public final Setting<Boolean> inverseSetting;
   public final Setting<Boolean> reduceSetting;
   public final Setting<Boolean> staticSetting;
   public final Setting<Boolean> sourcesSetting;
   public final Setting<Boolean> explosionsSetting;
   public final Setting<Boolean> pushSetting;
   public final Setting<Boolean> liquidsSetting;
   public final Setting<Boolean> fishingBobberSetting;
   public final Setting<Boolean> ignoreForceVelocitySetting;
   public final Setting<Boolean> antiClimbSetting;
   private final EnumSelectionMap<VelocityModeHandler> modeHandlers;
   private boolean lungeMotionPending;

   @Override
   public String getInfo() {
      if (this.modeSetting.getValue() != ModeChoice.PLAIN) {
         ModeChoice mode = this.modeSetting.getValue();
         return FontRenderer.capitalize(mode.getName());
      }

      float horizontalDisplay = MathUtils.floorToDecimals(this.horizontalSetting.getValue(), 1);
      float verticalDisplay = MathUtils.floorToDecimals(this.verticalSetting.getValue(), 1);
      return "H" + horizontalDisplay + "% V" + verticalDisplay + "%";
   }

   @Override
   public void onDisable() {
      this.modeHandlers.getSelected().onDisable();
      // A STAB packet with Lunge sets this, but it is cleared only when the
      // matching motion packet arrives. If the attack misses or the module is
      // toggled off first, the stale flag would exempt one unrelated knockback
      // from velocity modification after a later re-enable.
      this.lungeMotionPending = false;
   }

   public boolean isLungeMotionPending() {
      return this.lungeMotionPending;
   }

   /**
    * True when Velocity is enabled and climbable physics (ladders, vines,
    * scaffolding, climbable trapdoors) must be bypassed for the local player.
    * {@code LivingEntityMixin} forces {@code onClimbable()} to return false, so
    * climbable blocks cannot clamp knockback or explosion velocity and cannot
    * grant push immunity, while Velocity packet/explosion handling stays
    * active. The Phase layer re-applies the ladder grip that keeps climbing
    * usable (see {@link #isAntiClimbPhaseEnabled()}).
    */
   public boolean isAntiClimbEnabled() {
      return this.isToggled() && this.antiClimbSetting.getValue();
   }

   /**
    * True when the Phase layer on top of AntiClimb is active.
    *
    * <p>AntiClimb stays in force for velocity: {@code onClimbable()} keeps
    * returning false, so climbable blocks cannot clamp the player's knockback
    * or explosion velocity and cannot grant push immunity. Phase only
    * restores the ladder grip that keeps climbing usable, derived from the
    * real block state (fall-distance safety, downward-speed floor, sneak hold
    * and the 0.2 climb boost) - never the horizontal ±0.15 velocity clamp.
    *
    * <p>The separate Phase option was removed; the layer is always active
    * whenever AntiClimb is enabled.
    */
   public boolean isAntiClimbPhaseEnabled() {
      return this.isAntiClimbEnabled();
   }

   @EventHandler
   private void onClientPacketListenerHandleExplosionEvent(
      ClientPacketListenerHandleExplosionEvent event
   ) {
      this.modeHandlers.getSelected().onExplosion(event);
   }

   @EventHandler
   private void onFishingHookPullEntityEvent(FishingHookPullEntityEvent event) {
      if (this.fishingBobberSetting.getValue() && event.getEntity() == ClientAccess.mc().player) {
         event.cancel();
      }
      this.modeHandlers.getSelected().onFishingPull(event);
   }

   @EventHandler
   private void onLocalPlayerMoveTowardsClosestSpaceEvent(
      LocalPlayerMoveTowardsClosestSpaceEvent event
   ) {
      if (this.pushSetting.getValue()) {
         event.cancel();
      }
   }

   @EventHandler
   private void onClientPacketListenerHandleSetEntityMotionEvent(
      ClientPacketListenerHandleSetEntityMotionEvent event
   ) {
      if (event.isForceVelocity() && this.ignoreForceVelocitySetting.getValue()) {
         return;
      }
      this.modeHandlers.getSelected().onEntityMotion(event);
   }

   @EventHandler
   private void onMultiPlayerGameModeUseItemOnEvent(MultiPlayerGameModeUseItemOnEvent event) {
      this.modeHandlers.getSelected().onUseItemOn(event);
   }

   @EventHandler
   private void onConnectionSendPacketEvent(PacketEvent.Send event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      //#if MC_1_21_8
       // Spear/lunge action enchants do not exist on this older protocol.
       //#else
       if (event.getPacket() instanceof ServerboundPlayerActionPacket actionPacket
         && Action.STAB == actionPacket.getAction()
         && EnchantmentUtils.hasEnchantment(Enchantments.LUNGE, ClientAccess.mc().player.getMainHandItem())) {
         this.lungeMotionPending = true;
      }
      //#endif
       this.modeHandlers.getSelected().onSendPacket(event);
   }

   @EventHandler(priority = -200)
   private void onLocalPlayerPreTickEvent(LocalPlayerPreTickEvent event) {
      this.modeHandlers.getSelected().onTick();
   }

   public void setLungeMotionPending(boolean pending) {
      this.lungeMotionPending = pending;
   }

   @EventHandler
   private void onLocalPlayerSendPositionEvent(LocalPlayerSendPositionEvent event) {
      this.modeHandlers.getSelected().onSendPosition(event);
   }

   @EventHandler
   private void onPacketReceive(
      PacketEvent.Receive event
   ) {
      this.modeHandlers.getSelected().onReceivePacket(event);
   }

   public static void bindModules(ModuleRegistry modules) {
      WallsVelocityHandler.bindModules(modules);
   }

   public VelocityModule() {
      super("Velocity", "Cancels all the pushing you receive.", ModuleCategory.MOVEMENT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", VelocityModule.ModeChoice.PLAIN));
      Predicate<Object> horizontalVisibility = ignored -> this.modeSetting.getValue() == ModeChoice.PLAIN;
      this.horizontalSetting = this.add(new NumberSetting<>("Horizontal", 0, 0, 100, horizontalVisibility).withUnit("%"));
      Predicate<Object> verticalVisibility = ignored -> this.modeSetting.getValue() == ModeChoice.PLAIN;
      this.verticalSetting = this.add(new NumberSetting<>("Vertical", 0, 0, 100, verticalVisibility).withUnit("%"));
      Predicate<Object> inverseVisibility = ignored -> this.modeSetting.getValue() == ModeChoice.PLAIN;
      this.inverseSetting = this.add(new BooleanSetting("Inverse", false, inverseVisibility));
      Predicate<Object> reduceVisibility = ignored -> RotationManager.isMovementSyncEnabled() || this.modeSetting.getValue() == ModeChoice.WALLS;
      this.reduceSetting = this.add(new BooleanSetting("Reduce", false, reduceVisibility));
      Predicate<Object> staticVisibility = ignored -> this.modeSetting.getValue() == ModeChoice.WALLS;
      this.staticSetting = this.add(new BooleanSetting("Static", false, staticVisibility).dependsOn(this.reduceSetting));
      this.sourcesSetting = this.add(new BooleanSetting("Sources", false).markAsGroup());
      this.explosionsSetting = this.add(new BooleanSetting("Explosions", true).dependsOn(this.sourcesSetting));
      this.pushSetting = this.add(new BooleanSetting("Push", true).dependsOn(this.sourcesSetting));
      this.liquidsSetting = this.add(new BooleanSetting("Liquids", true).dependsOn(this.sourcesSetting));
      this.fishingBobberSetting = this.add(new BooleanSetting("FishingBobber", true).dependsOn(this.sourcesSetting));
      this.ignoreForceVelocitySetting = this.add(new BooleanSetting("IgnoreForceVelocity", false).dependsOn(this.sourcesSetting));
      this.antiClimbSetting = this.add(new BooleanSetting("AntiClimb", false));
      this.modeHandlers = new EnumSelectionMap<>(this.modeSetting);
      this.modeHandlers.register(ModeChoice.PLAIN, new PlainVelocityHandler(this));
      this.modeHandlers.register(ModeChoice.GRIM, new GrimVelocityHandler(this));
      this.modeHandlers.register(ModeChoice.WALLS, new WallsVelocityHandler(this));
   }

   public enum ModeChoice implements NamedEntry {
      PLAIN("Plain"),
      GRIM("Grim"),
      WALLS("Walls");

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
