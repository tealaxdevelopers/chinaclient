package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.RotationRequestEvent;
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
import java.util.Collection;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
//#if MC_1_21_8
//#else
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.PiercingWeapon;
//#endif
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Aura that pierces nearby targets with a charged spear. */
public class SpearAuraModule extends Module {
    private static final double LOW_SLICE_HEIGHT = 0.9D;
    private static final int ROTATION_PRIORITY = 70;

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
    // Written on the game thread, read by getInfo() from the HUD/render path.
    private volatile Entity target;
    // True while the held spear use was started by this module, so disabling
    // it (or losing the target) never cancels a charge the user started.
    private boolean moduleChargeActive;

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
       this.releaseSpearCharge(ClientAccess.mc().player);
       this.target = null;
       this.attackTimer.reset();
    }

    /**
     * Selects the target and feeds the rotation pipeline. Runs inside the
     * rotation collection phase so the request is applied to the outgoing
     * movement packet (or sent as a silent rotation) instead of being dropped
     * at the end of the tick.
     *
     * @param event rotation request event dispatched once per player tick
     */
    @EventHandler
    private void onRotationRequest(RotationRequestEvent event) {
//#if MC_1_21_8
       // PiercingWeapon and DataComponents.PIERCING_WEAPON arrived after
       // 1.21.8, so there is nothing to aim or stab on this version.
//#else
       if (this.isWorldUnavailable() || ClientAccess.mc().gameMode == null) {
          return;
       }
       LocalPlayer player = ClientAccess.mc().player;
       if (!player.getMainHandItem().has(DataComponents.PIERCING_WEAPON)) {
          this.target = null;
          return;
       }
       Entity selected = this.selectTarget();
       this.target = selected;
       if (selected == null || !this.rotateSetting.getValue()) {
          return;
       }
       Vec3 aimPoint = this.spearAimPoint(selected);
       ClientContext.rotationManager.requestRotation(
          RotationManager.getRotationsToPosition(aimPoint), ROTATION_PRIORITY
       );
//#endif
    }

    /**
     * Drives the spear stab/charge cycle on each tick, after the movement
     * packet was sent.
     *
     * @param event tick event dispatched for the local player
     */
    @EventHandler
    private void onLocalPlayerTick(LocalPlayerTickEvent event) {
//#if MC_1_21_8
       // PiercingWeapon and DataComponents.PIERCING_WEAPON arrived after
       // 1.21.8, so there is nothing to charge or stab on this version.
//#else
       if (this.isWorldUnavailable() || ClientAccess.mc().gameMode == null) {
          return;
       }
       LocalPlayer player = ClientAccess.mc().player;
       ItemStack mainHand = player.getMainHandItem();
       if (!mainHand.has(DataComponents.PIERCING_WEAPON)) {
          this.releaseSpearCharge(player);
          this.target = null;
          return;
       }
       Entity selected = this.target;
       if (selected == null || selected.isRemoved() || !selected.isAlive()) {
          this.releaseSpearCharge(player);
          return;
       }

       Vec3 eye = player.getEyePosition();
       Vec3 aimPoint = this.spearAimPoint(selected);
       Vec3 aimOffset = aimPoint.subtract(eye);
       Vec3 aimDirection = aimOffset.lengthSqr() < 1.0E-6D
          ? player.getHeadLookAngle()
          : aimOffset.normalize();
       // With Rotate off the player's own look is what the server will use.
       Vec3 attackDirection = this.rotateSetting.getValue()
          ? aimDirection
          : player.getHeadLookAngle();
       if (this.rotateSetting.getValue()) {
          // Last rotation of the tick: the server updates its head look on the
          // next tick, so the STAB sent below raycasts with this angle.
          PacketSender.sendRotation(
             RotationManager.getRotationsToPosition(aimPoint), player.onGround()
          );
       }
       boolean hittable = this.spearWouldHit(selected, attackDirection);
       if (hittable
          && this.attackTimer.hasElapsed(this.delaySetting.getValue())
          && !player.cannotAttackWithItem(mainHand, 5)) {
          this.stab(player, mainHand);
       }
       this.updateCharge(player, hittable);
//#endif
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
       Vec3 eye = ClientAccess.mc().player.getEyePosition();
       Vec3 clamped = BoundingBoxUtils.clampToBounds(eye, lowBox);
       return new Vec3(clamped.x, bounds.minY + LOW_SLICE_HEIGHT * 0.5D, clamped.z);
    }

//#if MC_1_21_8
//#else
    /**
     * Replays the vanilla piercing raycast for a look direction: the ray starts
     * at the minimum spear reach, ends at the maximum reach plus forward
     * motion, stops at colliding blocks and pierces every entity along it.
     *
     * @param target candidate entity
     * @param direction normalized look direction the stab would use
     * @return whether the spear ray would hit the target
     */
    private boolean spearWouldHit(Entity target, Vec3 direction) {
       LocalPlayer player = ClientAccess.mc().player;
       ClientLevel level = ClientAccess.mc().level;
       if (player == null || level == null || direction.lengthSqr() < 1.0E-6D) {
          return false;
       }
       ItemStack mainHand = player.getMainHandItem();
       AttackRange attackRange = mainHand.get(DataComponents.ATTACK_RANGE);
       if (attackRange == null) {
          attackRange = AttackRange.defaultFor(player);
       }
       Vec3 eye = player.getEyePosition();
       Vec3 start = eye.add(direction.scale(attackRange.effectiveMinRange(player)));
       double forwardMotion = Math.max(0.0D, player.getKnownMovement().dot(direction));
       Vec3 end = eye.add(direction.scale(attackRange.effectiveMaxRange(player) + forwardMotion));
       BlockHitResult blockHit = level.clipIncludingBorder(
          new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)
       );
       if (blockHit.getType() != HitResult.Type.MISS) {
          // Vanilla drops every entity hit once a block is on the spear path.
          return false;
       }
       float margin = attackRange.hitboxMargin();
       AABB searchBox = AABB.ofSize(start, margin, margin, margin)
          .expandTowards(end.subtract(start))
          .inflate(1.0D);
       Collection<EntityHitResult> hits = ProjectileUtil.getManyEntityHitResult(
          level, player, start, end, searchBox, entity -> entity == target, margin,
          ClipContext.Block.COLLIDER, true
       );
       return !hits.isEmpty();
    }

    /**
     * Sends the actual piercing attack.
     *
     * @param player local player
     * @param mainHand spear stack in the main hand
     */
    private void stab(LocalPlayer player, ItemStack mainHand) {
       PiercingWeapon piercing = mainHand.get(DataComponents.PIERCING_WEAPON);
       if (piercing == null) {
          return;
       }
       ClientAccess.mc().gameMode.piercingAttack(piercing);
       player.swing(InteractionHand.MAIN_HAND);
       this.attackTimer.reset();
    }

    /**
     * Holds the spear charge while the target is reachable, and releases the
     * charge started by this module when it is not.
     *
     * @param player local player
     * @param hittable whether the spear ray currently reaches the target
     */
    private void updateCharge(LocalPlayer player, boolean hittable) {
       boolean usingSpear = player.isUsingItem()
          && player.getUseItem().has(DataComponents.PIERCING_WEAPON);
       if (!usingSpear) {
          this.moduleChargeActive = false;
       }
       if (!this.chargeSetting.getValue() || !hittable) {
          this.releaseSpearCharge(player);
          return;
       }
       if (player.isUsingItem()) {
          // Already braced with the spear, or busy with another item that must
          // not be interrupted.
          return;
       }
       if (ClientAccess.mc().gameMode != null) {
          ClientAccess.mc().gameMode.useItem(player, InteractionHand.MAIN_HAND);
          this.moduleChargeActive = true;
       }
    }
//#endif

    /**
     * Releases an active spear charge started by this module.
     *
     * @param player local player, may be {@code null} during shutdown
     */
    private void releaseSpearCharge(LocalPlayer player) {
       if (!this.moduleChargeActive) {
          return;
       }
       this.moduleChargeActive = false;
//#if MC_1_21_8
       // No piercing weapon component exists here; just clear the flag.
//#else
       if (player != null
          && ClientAccess.mc().gameMode != null
          && player.isUsingItem()
          && player.getUseItem().has(DataComponents.PIERCING_WEAPON)) {
          ClientAccess.mc().gameMode.releaseUsingItem(player);
       }
//#endif
    }

    @Override
    public String getInfo() {
       Entity current = this.target;
       return current == null ? null : current.getName().getString();
    }
}
