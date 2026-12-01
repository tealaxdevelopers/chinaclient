package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
import dev.tealaxdev.china.client.utils.combat.TargetSelector;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Aura that pierces nearby targets with a charged spear. */
public class SpearAuraModule extends Module {
    private static final double LOW_SLICE_HEIGHT = 0.9D;
    private static final double CHARGE_RANGE = 6.0D;

    private final Setting<Float> rangeSetting;
    private final Setting<Float> wallsRangeSetting;
    private final Setting<Integer> delaySetting;
    private final Setting<Boolean> lowHitBoxSetting;
    private final Setting<Boolean> chargeSetting;
    private final Setting<Boolean> rotateSetting;
    private final Setting<Boolean> playersSetting;
    private final Setting<Boolean> mobsSetting;
    private final Setting<Boolean> animalsSetting;
    private final Setting<Boolean> villagersSetting;
    private final Setting<Boolean> ignoreNakedsSetting;
    private final ElapsedTimer attackTimer = new ElapsedTimer();
    private Entity target;
    private boolean spearCharging;

    public SpearAuraModule() {
       super("SpearAura", "Pierces targets with a spear.", ModuleCategory.COMBAT);
       this.rangeSetting = this.add(new NumberSetting<>("Range", 3.0F, 0.0F, 6.0F).withUnit("m"));
       this.wallsRangeSetting = this.add(new NumberSetting<>("WallsRange", 3.0F, 0.0F, 6.0F).withUnit("m"));
       this.delaySetting = this.add(new NumberSetting<>("Delay", 300, 0, 2000).withUnit("ms"));
       this.lowHitBoxSetting = this.add(new BooleanSetting("LowHitBox", true));
       this.chargeSetting = this.add(new BooleanSetting("Charge", true));
       this.rotateSetting = this.add(new BooleanSetting("Rotate", true));
       this.playersSetting = this.add(new BooleanSetting("Players", true));
       this.mobsSetting = this.add(new BooleanSetting("Mobs", false));
       this.animalsSetting = this.add(new BooleanSetting("Animals", false));
       this.villagersSetting = this.add(new BooleanSetting("Villagers", false));
       this.ignoreNakedsSetting = this.add(new BooleanSetting("IgnoreNakeds", false));
       this.attackTimer.reset();
    }

    @Override
    public void onDisable() {
       this.target = null;
       this.stopSpearCharge(null);
    }

    /**
     * Selects a target and drives the spear charge/stab cycle on each tick.
     *
     * @param event tick event dispatched for the local player
     */
    @EventHandler
    private void onLocalPlayerTick(LocalPlayerTickEvent event) {
       // PiercingWeapon and DataComponents.PIERCING_WEAPON arrived after
       // 1.21.8, so there is nothing to charge or stab on this version.
    }

    /**
     * Picks the closest eligible entity using the configured filters.
     *
     * @return the selected entity, or {@code null} when none is in range
     */
    private Entity selectTarget() {
       TargetSelector selector = new TargetSelector()
          .range(this.rangeSetting.getValue())
          .wallRange(this.wallsRangeSetting.getValue())
          .withPlayers(this.playersSetting.getValue())
          .withHostiles(this.mobsSetting.getValue())
          .withAnimals(this.animalsSetting.getValue())
          .withVillagers(this.villagersSetting.getValue())
          .ignoreNakeds(this.ignoreNakedsSetting.getValue())
          .filter(entity -> ClientContext.socialRegistry == null
             || !ClientContext.socialRegistry.isFriendEntity(entity));
       return selector.select();
    }

    /**
     * Computes the ray endpoint for the spear. LowHitBox compresses the target
     * box into its bottom 0.9-block slice and aims at the middle of that slice.
     *
     * @param target entity being attacked
     * @return world-space aim position
     */
    private Vec3 spearAimPoint(Entity target) {
       AABB bounds = target.getBoundingBox();
       if (!this.lowHitBoxSetting.getValue()) {
          return bounds.getCenter();
       }
       AABB lowBox = new AABB(
          bounds.minX, bounds.minY, bounds.minZ,
          bounds.maxX, bounds.minY + LOW_SLICE_HEIGHT, bounds.maxZ
       );
       Vec3 eye = ClientAccess.cnclientMinecraft.player.getEyePosition();
       Vec3 clamped = BoundingBoxUtils.clampToBounds(eye, lowBox);
       return new Vec3(clamped.x, bounds.minY + LOW_SLICE_HEIGHT * 0.5D, clamped.z);
    }


    /**
     * Holds the spear charge while a visible target is close, releases it
     * otherwise so the player is never left in a use-item state.
     */
    private void updateCharge(LocalPlayer player, boolean visible, double distance) {
       if (!this.chargeSetting.getValue() || !visible || distance > CHARGE_RANGE) {
          this.stopSpearCharge(player);
          return;
       }
       if (!player.isUsingItem() && !this.spearCharging) {
          ClientAccess.cnclientMinecraft.gameMode.useItem(player, InteractionHand.MAIN_HAND);
          this.spearCharging = true;
       }
    }

    /**
     * Releases an active spear charge.
     *
     * @param player local player, may be {@code null} during shutdown
     */
    private void stopSpearCharge(LocalPlayer player) {
       if (!this.spearCharging) {
          return;
       }
       this.spearCharging = false;
       // No piercing weapon component exists here; just clear the flag.
    }

    @Override
    public String getInfo() {
       return this.target == null ? null : this.target.getName().getString();
    }
}
