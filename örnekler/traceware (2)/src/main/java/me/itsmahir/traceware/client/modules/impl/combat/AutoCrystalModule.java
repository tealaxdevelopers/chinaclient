package me.itsmahir.traceware.client.modules.impl.combat;

import lombok.AllArgsConstructor;
import lombok.Getter;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.block.DestroyBlockEvent;
import me.itsmahir.traceware.api.events.impl.entity.EntitySpawnEvent;
import me.itsmahir.traceware.api.events.impl.misc.GameLoopEvent;
import me.itsmahir.traceware.api.events.impl.network.ClientConnectEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerDeathEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerUpdateEvent;
import me.itsmahir.traceware.api.events.impl.player.UpdateMovementEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.client.modules.impl.client.anticheat.components.RangeComponent;
import me.itsmahir.traceware.client.modules.impl.player.SpeedMineModule;
import me.itsmahir.traceware.api.settings.impl.*;
import me.itsmahir.traceware.api.utils.color.ColorUtils;
import me.itsmahir.traceware.api.utils.minecraft.DamageUtils;
import me.itsmahir.traceware.api.utils.minecraft.InventoryUtils;
import me.itsmahir.traceware.api.utils.minecraft.PositionUtils;
import me.itsmahir.traceware.api.utils.minecraft.WorldUtils;
import me.itsmahir.traceware.api.utils.rotations.RotationUtils;
import me.itsmahir.traceware.api.utils.system.Counter;
import me.itsmahir.traceware.api.utils.system.Timer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.ExperienceOrbSpawnS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.*;
import net.minecraft.world.RaycastContext;

import java.lang.reflect.Field;
import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RegisterModule(name = "AutoCrystal", description = "Automatically places and attacks crystals to annihilate your opponents.", category = Module.Category.COMBAT)
public class AutoCrystalModule extends Module {

    public CategorySetting breakCategory = new CategorySetting("Break", "The category for settings related to breaking crystals.");
    public BooleanSetting attack = new BooleanSetting("Attack", "Enabled", "Automatically attacks crystals that are deemed safe.", new CategorySetting.Visibility(breakCategory), true);
    public NumberSetting attackSpeed = new NumberSetting("AttackSpeed", "Speed", "The speed at which crystals will be attacked.", new CategorySetting.Visibility(breakCategory), 20.0f, 0.1f, 20.0f);
    public ModeSetting antiWeakness = new ModeSetting("AntiWeakness", "Allows you to attack crystals when weaknessed.", new CategorySetting.Visibility(breakCategory), "None", new String[]{"None", "Normal", "Silent"});
    public BooleanSetting instant = new BooleanSetting("Instant", "Instantly attacks crystals once they spawn.", new CategorySetting.Visibility(breakCategory), true);
    public BooleanSetting inhibit = new BooleanSetting("Inhibit", "Prevents excessive attacks on crystals by blacklisting crystals when attacking them.", new CategorySetting.Visibility(breakCategory), true);
    public BooleanSetting godSync = new BooleanSetting("GodSync", "Makes the attacking way faster by predicting entity IDs.", new CategorySetting.Visibility(breakCategory), false);
    public NumberSetting predictions = new NumberSetting("Predictions", "The amount of predictions that will be done after placing.", new BooleanSetting.Visibility(godSync, true), 10, 1, 20);
    public NumberSetting offset = new NumberSetting("Offset", "The amount that the last entity ID should be offset by.", new BooleanSetting.Visibility(godSync, true), 0, 0, 2);
    public ModeSetting godSwing = new ModeSetting("GodSwing", "Swing", "The swinging that will be done for each predicted attack.", new BooleanSetting.Visibility(godSync, true), "Normal", new String[]{"None", "Normal", "Strict"});
    public BooleanSetting fast = new BooleanSetting("Fast", "Improves the speed of the prediction calculations at the cost of stability.", new BooleanSetting.Visibility(godSync, true), false);

    public CategorySetting placeCategory = new CategorySetting("Place", "The category for settings related to placing crystals.");
    public BooleanSetting place = new BooleanSetting("Place", "Enabled", "Automatically places crystals on positions that are deemed safe and lethal enough.", new CategorySetting.Visibility(placeCategory), true);
    public NumberSetting placeSpeed = new NumberSetting("PlaceSpeed", "Speed", "The speed at which crystals will be placed.", new CategorySetting.Visibility(placeCategory), 20.0f, 0.1f, 20.0f);
    public ModeSetting placements = new ModeSetting("Placements", "The version of the game that will be used for crystal placement calculations.", new CategorySetting.Visibility(placeCategory), "Native", new String[]{"Native", "Protocol"});
    public BooleanSetting blockDestruction = new BooleanSetting("BlockDestruction", "Places crystals on top of mined blocks in order to damage opponents.", new CategorySetting.Visibility(placeCategory), true);
    public ModeSetting autoSwitch = new ModeSetting("Switch", "Automatically switches to a crystal if you aren't currently holding one.", new CategorySetting.Visibility(placeCategory), "None", new String[]{"None", "Normal", "Silent", "AltSwap"});
    public BooleanSetting switchBack = new BooleanSetting("SwitchBack", "Switches back to your previous held item whenever the module is toggled off.", new ModeSetting.Visibility(autoSwitch, "Normal"), false);

    public CategorySetting calculationCategory = new CategorySetting("Calculation", "The category for settings related to damage and prediction calculations.");
    public NumberSetting extrapolation = new NumberSetting("Extrapolation", "Extrapolates the target's position to calculate positions ahead of time.", new CategorySetting.Visibility(calculationCategory), 0, 0, 20);
    public NumberSetting selfExtrapolation = new NumberSetting("SelfExtrapolation", "Extrapolates your own position to calculate self-damage accurately.", new CategorySetting.Visibility(calculationCategory), 0, 0, 20);
    public NumberSetting enemyRange = new NumberSetting("EnemyRange", "The maximum distance at which enemies can be at.", new CategorySetting.Visibility(calculationCategory), 10.0, 0.0, 24.0);
    public BooleanSetting asynchronous = new BooleanSetting("Asynchronous", "Performs calculations on separate threads.", new CategorySetting.Visibility(calculationCategory), true);
    public NumberSetting minimumDamage = new NumberSetting("MinimumDamage", "Minimum", "The minimum damage that has to be dealt to enemies.", new CategorySetting.Visibility(calculationCategory), 6.0, 0.0, 36.0);
    public NumberSetting maximumSelfDamage = new NumberSetting("MaximumSelfDamage", "MaximumSelf", "The maximum damage that can be dealt to you by crystals.", new CategorySetting.Visibility(calculationCategory), 10.0, 0.0, 36.0);
    public BooleanSetting antiSuicide = new BooleanSetting("AntiSuicide", "Prevents crystals from accidentally killing you when you're low on health.", new CategorySetting.Visibility(calculationCategory), true);
    public BooleanSetting ignoreTerrain = new BooleanSetting("IgnoreTerrain", "Ignores terrain that can be destroyed when calculating damage.", new CategorySetting.Visibility(calculationCategory), true);
    public BooleanSetting healthPlace = new BooleanSetting("HealthPlace", "Whether or not to faceplace when the target's health is low.", new CategorySetting.Visibility(calculationCategory), true);
    public NumberSetting health = new NumberSetting("Health", "The health that the target needs to be at in order for the module to start faceplacing.", new BooleanSetting.Visibility(healthPlace, true), 8.0f, 0.0f, 36.0f);
    public BooleanSetting armorPlace = new BooleanSetting("ArmorPlace", "Whether or not to faceplace when the target's armor is low on durability.", new CategorySetting.Visibility(calculationCategory), true);
    public NumberSetting percentage = new NumberSetting("Percentage", "The percentage that one of the target's armor pieces need to be at in order to start faceplacing.", new BooleanSetting.Visibility(armorPlace, true), 10, 1, 100);

    public CategorySetting miscCategory = new CategorySetting("Misc", "The category for all miscellaneous settings.");
    public ModeSetting raytrace = new ModeSetting("Raytrace", "Controls line of sight verification for crystal placement and breaking.", new CategorySetting.Visibility(miscCategory), "None", new String[]{"None", "Place", "Break", "Full"});
    public ModeSetting sequential = new ModeSetting("Sequential", "The sequence that the module's processes will be run in.", new CategorySetting.Visibility(miscCategory), "Strong", new String[]{"None", "Strict", "Strong"});
    public ModeSetting rotate = new ModeSetting("Rotate", "Automatically rotates to the crystal whenever attacking or placing.", new CategorySetting.Visibility(miscCategory), "Normal", new String[]{"None", "Normal", "Packet"});
    public ModeSetting swing = new ModeSetting("Swing", "The hand that will be used for swinging.", new CategorySetting.Visibility(miscCategory), "Default", new String[]{"Default", "None", "Packet", "Mainhand", "Offhand", "Both"});
    public BooleanSetting yawStep = new BooleanSetting("YawStep", "Performs your rotations over multiple ticks.", new CategorySetting.Visibility(miscCategory), false);
    public NumberSetting yawStepThreshold = new NumberSetting("YawStepThreshold", "Threshold", "The threshold in order for yaw to be modified.", new BooleanSetting.Visibility(yawStep, true), 75, 1, 180);
    public BooleanSetting chestBreak = new BooleanSetting("ChestBreak", "Prevents other players from getting obsidian from ender chests by destroying the dropped items.", new CategorySetting.Visibility(miscCategory), false);
    public BooleanSetting gameLoop = new BooleanSetting("GameLoop", "Runs the module on loop instead of ticks.", new CategorySetting.Visibility(miscCategory), false);
    public BooleanSetting antiQuiver = new BooleanSetting("AntiQuiver", "Explodes a crystal near targets that shoots tipped arrows upwards in order to prevent them from benefiting from potion effects.", new CategorySetting.Visibility(miscCategory), false);
    public BooleanSetting whileEating = new BooleanSetting("WhileEating", "Allows the module to place and attack crystals while eating or using items.", new CategorySetting.Visibility(miscCategory), true);

    public CategorySetting renderCategory = new CategorySetting("Render", "Contains all of the settings relating to position rendering.");
    public ModeSetting animationMode = new ModeSetting("Animation", "The animation that will be applied to the rendering.", new CategorySetting.Visibility(renderCategory), "Static", new String[]{"Static", "Slide", "MultiFade"});
    public ModeSetting mode = new ModeSetting("Mode", "The mode for the auto crystal render.", new CategorySetting.Visibility(renderCategory), "Fade", new String[]{"Fade", "Shrink"});
    public NumberSetting duration = new NumberSetting("Duration", "The duration for the place render.", new CategorySetting.Visibility(renderCategory), 300, 0, 1000);
    public NumberSetting slideSmoothness = new NumberSetting("Smoothness", "The smoothness for the slide while place position is changing.", new ModeSetting.Visibility(animationMode, "Slide"), 1, 0, 20);
    public ModeSetting renderMode = new ModeSetting("RenderMode", "The rendering that will be applied to the target position.", new CategorySetting.Visibility(renderCategory), "Both", new String[]{"None", "Fill", "Outline", "Both"});
    public ColorSetting fillColor = new ColorSetting("FillColor", "The color that will be used for the fill rendering.", new ModeSetting.Visibility(renderMode, "Fill", "Both"), ColorUtils.getDefaultFillColor());
    public ColorSetting outlineColor = new ColorSetting("OutlineColor", "The color that will be used for the outline rendering.", new ModeSetting.Visibility(renderMode, "Outline", "Both"), ColorUtils.getDefaultOutlineColor());
    public BooleanSetting renderDamage = new BooleanSetting("RenderDamage", "Damage", "Renders the damage that the position will do to the opponent.", new CategorySetting.Visibility(renderCategory), false);
    public NumberSetting damageScale = new NumberSetting("DamageScale", "The scaling that will be applied to the damage text rendering.", new BooleanSetting.Visibility(renderDamage, true), 1.0, 0.1, 1.0);
    public BooleanSetting icon = new BooleanSetting("Icon", "Renders a customizable crystal icon on the rendered position.", new CategorySetting.Visibility(renderCategory), false);
    public NumberSetting iconScale = new NumberSetting("IconScale", "The scaling that will be applied to the crystal icon rendering.", new BooleanSetting.Visibility(icon, true), 3, 1, 5);
    public NumberSetting iconRadius = new NumberSetting("IconRadius", "The difference between the outer circle and the inner circle.", new BooleanSetting.Visibility(icon, true), 2.0f, 0.0f, 5.0f);
    public ColorSetting iconColor = new ColorSetting("IconColor", "The color that will be used for the crystal icon rendering.", new BooleanSetting.Visibility(icon, true), ColorUtils.getDefaultColor());

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private Runnable attackRunnable = null;
    private Runnable placeRunnable = null;

    private final Map<Integer, Long> attackedCrystals = new ConcurrentHashMap<>();
    private final Map<BlockPos, Long> placedCrystals = new ConcurrentHashMap<>();
    private final Map<BlockPos, Long> countedCrystals = new ConcurrentHashMap<>();
    private final Map<BlockPos, PlaceTarget> mineTargets = new ConcurrentHashMap<>();

    private final Timer attackTimer = new Timer();
    private final Timer placeTimer = new Timer();

    private boolean sequenceAttack = false;
    private boolean sequencePlace = true;

    private boolean attackedSequentially = false;
    private boolean placedSequentially = false;

    @Getter private PlayerEntity target = null;

    private EndCrystalEntity attackTarget = null;
    private PlaceTarget placeTarget = null;

    private String calculationTime = "0.00ms";
    private int calculationCount = 0;
    @Getter private String calculationDamage = "0.0";

    private final Counter crystalCounter = new Counter();
    private int crystalsPerSecond = 0;

    private int highestID = -100000;

    private int initialSlot = -1;

    @SubscribeEvent
    public void onPlayerUpdate(PlayerUpdateEvent event) {
        if (mc.player == null || mc.world == null) return;

        attackedCrystals.entrySet().removeIf(entry -> System.currentTimeMillis() - entry.getValue() > TraceWare.SERVER_MANAGER.getPing() * 2L);
        placedCrystals.entrySet().removeIf(entry -> System.currentTimeMillis() - entry.getValue() > TraceWare.SERVER_MANAGER.getPing() * 2L + (20 - attackSpeed.getValue().floatValue()) * 50L);
        countedCrystals.entrySet().removeIf(entry -> System.currentTimeMillis() - entry.getValue() > TraceWare.SERVER_MANAGER.getPing() * 2L);

        crystalsPerSecond = crystalCounter.getCount();

        Runnable runnable = () -> {
            long startTime = System.nanoTime();

            DamageUtils.clearCache();
            PositionUtils.clearCache();

            attackTarget = calculateCrystals();
            placeTarget = calculatePlacements(null);

            calculationTime = new DecimalFormat("0.00").format((System.nanoTime() - startTime) / 1000000.0) + "ms";
            calculationCount = placeTarget == null ? 0 : placeTarget.getCalculations();
            calculationDamage = placeTarget == null ? "0.0" : new DecimalFormat("0.0").format(placeTarget.getDamage());

            target = placeTarget == null ? null : placeTarget.getPlayer();

            if (blockDestruction.getValue()) {
                SpeedMineModule module = TraceWare.MODULE_MANAGER.getModule(SpeedMineModule.class);
                Map<BlockPos, PlaceTarget> newTargets = new HashMap<>();

                if (module.getPrimary() != null && module.getPrimary().isMining()) {
                    PlaceTarget target = calculatePlacements(module.getPrimary().getPosition());
                    if (target != null && target.getPosition() != null) newTargets.put(module.getPrimary().getPosition(), target);
                }
                if (module.getSecondary() != null && module.getSecondary().isMining()) {
                    PlaceTarget target = calculatePlacements(module.getSecondary().getPosition());
                    if (target != null && target.getPosition() != null) newTargets.put(module.getSecondary().getPosition(), target);
                }

                mineTargets.clear();
                mineTargets.putAll(newTargets);
            } else {
                mineTargets.clear();
            }
        };

        if (asynchronous.getValue()) executor.submit(runnable);
        else runnable.run();

        if (gameLoop.getValue()) return;

        run();
    }

    @SubscribeEvent
    public void onGameLoop(GameLoopEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (!gameLoop.getValue()) return;

        run();

        if (attackRunnable != null) {
            attackRunnable.run();
            attackRunnable = null;
        }

        if (placeRunnable != null) {
            placeRunnable.run();
            placeRunnable = null;
        }
    }

    private void run() {
        attackRunnable = null;
        placeRunnable = null;

        if (sequential.getValue().equalsIgnoreCase("None")) {
            if (attack.getValue()) attackCrystals();
            if (place.getValue()) placeCrystals(false);
        } else if (sequential.getValue().equalsIgnoreCase("Strict")) {
            if (sequenceAttack) {
                sequenceAttack = false;
                sequencePlace = true;
                attackCrystals();
                return;
            }
            if (sequencePlace) {
                sequenceAttack = true;
                sequencePlace = false;
                placeCrystals(false);
            }
        } else { // Strong
            if (attack.getValue()) attackCrystals();
            if (place.getValue()) placeCrystals(false);
        }
    }

    @SubscribeEvent
    public void onUpdateMovement$POST(UpdateMovementEvent.Post event) {
        if (mc.player == null || mc.world == null) return;

        if (attackRunnable != null) attackRunnable.run();
        if (placeRunnable != null) placeRunnable.run();
    }

    @SubscribeEvent
    public void onEntitySpawn(EntitySpawnEvent event) {
        if (mc.player == null || mc.world == null) return;

        if (!attack.getValue() || !instant.getValue()) return;
        if (!attackTimer.hasTimeElapsed(1000.0f - attackSpeed.getValue().floatValue() * 50.0f))
            return;

        if (!(event.getEntity() instanceof EndCrystalEntity crystal)) return;

        if (inhibit.getValue() && attackedCrystals.containsKey(crystal.getId())) return;
        if (!placedCrystals.containsKey(crystal.getBlockPos().down())) return;
        if (crystal.getBoundingBox().squaredMagnitude(mc.player.getEyePos()) > MathHelper.square(RangeComponent.getRange())) return;
        if (!mc.world.getWorldBorder().contains(crystal.getBlockPos())) return;
        
        // Raytrace check for breaking crystals using advanced RaytraceUtil
        if (raytrace.getValue().equalsIgnoreCase("Break") || raytrace.getValue().equalsIgnoreCase("Full")) {
            if (!me.itsmahir.traceware.api.utils.raytrace.RaytraceUtil.canSeeEntityWithRange(
                    crystal, 
                    (float) RangeComponent.getWallsRange(), 
                    (float) RangeComponent.getRange())) {
                return;
            }
        }

        if (rotate.getValue().equalsIgnoreCase("Packet")) {
            // Calculate visible point for the crystal
            Vec3d targetPoint;
            if (raytrace.getValue().equalsIgnoreCase("Break") || raytrace.getValue().equalsIgnoreCase("Full")) {
                targetPoint = me.itsmahir.traceware.api.utils.raytrace.RaytraceUtil.getVisiblePointForEntity(
                    crystal, 
                    (float) RangeComponent.getWallsRange(), 
                    (float) RangeComponent.getRange()
                );
                
                // Fallback to center if no visible point found
                if (targetPoint == null) {
                    targetPoint = crystal.getBoundingBox().getCenter();
                }
            } else {
                // No raytrace, use RotationUtils' algorithm
                targetPoint = RotationUtils.getVisiblePointForEntity(crystal);
            }
            
            TraceWare.ROTATION_MANAGER.packetRotate(RotationUtils.getRotationsTo(mc.player.getEyePos(), targetPoint));
        }
        if (rotate.getValue().equalsIgnoreCase("Normal")) TraceWare.ROTATION_MANAGER.rotate(calculateRotationsToEntity(crystal), TraceWare.ROTATION_MANAGER.getModulePriority(this));

        attack(crystal);

        attackedSequentially = true;
        if (sequential.getValue().equalsIgnoreCase("Strong")) {
            placeCrystals(true);
        }
    }

    @SubscribeEvent
    public void onDestroyBlock(DestroyBlockEvent event) {
        if (mc.player == null || mc.world == null) return;

        if (!blockDestruction.getValue()) return;
        if (!placeTimer.hasTimeElapsed(1000.0f - placeSpeed.getValue().floatValue() * 50.0f)) return;

        BlockPos minedPosition = event.getPosition();
        if (minedPosition == null) return;

        int slot = InventoryUtils.findHotbar(Items.END_CRYSTAL);
        int previousSlot = mc.player.getInventory().selectedSlot;
        boolean switched = false;

        if (!autoSwitch.getValue().equalsIgnoreCase("None") && slot == -1 && (mc.player.getMainHandStack().getItem() != Items.END_CRYSTAL && mc.player.getOffHandStack().getItem() != Items.END_CRYSTAL))
            return;

        PlaceTarget mineTarget = mineTargets.get(minedPosition);
        if (mineTarget == null || mineTarget.getPosition() == null) {
            TraceWare.RENDER_MANAGER.setRenderPosition(null);
            return;
        }

        BlockPos position = mineTarget.getPosition();
        TraceWare.RENDER_MANAGER.setRenderPosition(position);

        if (mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(position)) > MathHelper.square(RangeComponent.getRange())) return;
        if (!mc.world.getWorldBorder().contains(position)) return;
        if (mc.world.getBlockState(position).getBlock() != Blocks.OBSIDIAN && mc.world.getBlockState(position).getBlock() != Blocks.BEDROCK) return;
        if (!mc.world.getBlockState(position.add(0, 1, 0)).isAir() || (placements.getValue().equalsIgnoreCase("Protocol") && !mc.world.getBlockState(position.add(0, 2, 0)).isAir())) return;
        
        // Raytrace check for placing crystals on mined blocks using advanced RaytraceUtil
        // Check if we can see ANY pixel on ANY face of the OBSIDIAN/BEDROCK block
        if (raytrace.getValue().equalsIgnoreCase("Place") || raytrace.getValue().equalsIgnoreCase("Full")) {
            Vec3d visiblePoint = me.itsmahir.traceware.api.utils.raytrace.RaytraceUtil.getVisiblePointForPlacement(
                new Box(position),
                position,
                (float) RangeComponent.getWallsRange(), 
                (float) RangeComponent.getRange()
            );
            if (visiblePoint == null) {
                return;
            }
        }
        if (mc.world.getOtherEntities(null, new Box(position.add(0, 1, 0))).stream().anyMatch(entity -> entity.isAlive() && !(entity instanceof ExperienceOrbEntity) && !(entity instanceof EndCrystalEntity))) return;

        // Calculate target point and rotate BEFORE any other operations
        // CRITICAL: Look at ANY visible pixel on ANY face of the OBSIDIAN block
        Vec3d targetPoint = null;
        if (!rotate.getValue().equalsIgnoreCase("None")) {
            if (raytrace.getValue().equalsIgnoreCase("Place") || raytrace.getValue().equalsIgnoreCase("Full")) {
                targetPoint = me.itsmahir.traceware.api.utils.raytrace.RaytraceUtil.getVisiblePointForPlacement(
                    new Box(position),  // The obsidian block itself
                    position,           // Allow hitting this block (it's our target!)
                    (float) RangeComponent.getWallsRange(),
                    (float) RangeComponent.getRange()
                );
                
                // Fallback to center if no visible point found
                if (targetPoint == null) {
                    targetPoint = new Box(position).getCenter();
                }
            } else {
                // No raytrace, use RotationUtils' algorithm on the obsidian block
                targetPoint = RotationUtils.getVisiblePoint(new Box(position));
            }
        }

        // Rotate NOW before any other operations
        if (rotate.getValue().equalsIgnoreCase("Normal") && targetPoint != null) {
            TraceWare.ROTATION_MANAGER.rotate(RotationUtils.getRotationsTo(mc.player.getEyePos(), targetPoint), TraceWare.ROTATION_MANAGER.getModulePriority(this));
        }
        if (rotate.getValue().equalsIgnoreCase("Packet") && targetPoint != null) {
            TraceWare.ROTATION_MANAGER.packetRotate(RotationUtils.getRotationsTo(mc.player.getEyePos(), targetPoint));
        }

        for (Entity entity : mc.world.getOtherEntities(null, new Box(position.up())).stream().filter(entity -> entity instanceof EndCrystalEntity).toList()) {
            if (!rotate.getValue().equalsIgnoreCase("None")) {
                // Calculate visible point for the crystal entity
                Vec3d entityTargetPoint;
                if (raytrace.getValue().equalsIgnoreCase("Break") || raytrace.getValue().equalsIgnoreCase("Full")) {
                    entityTargetPoint = me.itsmahir.traceware.api.utils.raytrace.RaytraceUtil.getVisiblePointForEntity(
                        entity,
                        (float) RangeComponent.getWallsRange(),
                        (float) RangeComponent.getRange()
                    );
                    
                    // Fallback to center if no visible point found
                    if (entityTargetPoint == null) {
                        entityTargetPoint = entity.getBoundingBox().getCenter();
                    }
                } else {
                    // No raytrace, use RotationUtils' algorithm
                    entityTargetPoint = RotationUtils.getVisiblePointForEntity(entity);
                }
                
                TraceWare.ROTATION_MANAGER.packetRotate(RotationUtils.getRotationsTo(mc.player.getEyePos(), entityTargetPoint));
            }

            mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(entity, mc.player.isSneaking()));
            mc.player.networkHandler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));

            break;
        }

        SpeedMineModule module = TraceWare.MODULE_MANAGER.getModule(SpeedMineModule.class);
        boolean flag = module.switchReset.getValue() && (module.switchMode.getValue().equalsIgnoreCase("Normal") || module.switchMode.getValue().equalsIgnoreCase("AltSwap") || module.switchMode.getValue().equalsIgnoreCase("AltPickup"));

        if (!autoSwitch.getValue().equalsIgnoreCase("None") &&  mc.player.getMainHandStack().getItem() != Items.END_CRYSTAL && mc.player.getOffHandStack().getItem() != Items.END_CRYSTAL) {
            InventoryUtils.switchSlot(flag ? "AltSwap" : autoSwitch.getValue(), slot, previousSlot);
            switched = true;
        }

        place(position, targetPoint);

        if (switched) {
            InventoryUtils.switchBack(flag ? "AltSwap" : autoSwitch.getValue(), slot, previousSlot);
        }
    }

    @SubscribeEvent
    public void onPacketReceive(PacketReceiveEvent event) {
        if (mc.player == null || mc.world == null) return;

        if (event.getPacket() instanceof EntitySpawnS2CPacket packet) {
            if (packet.getEntityId() > highestID) highestID = packet.getEntityId();

            BlockPos position = BlockPos.ofFloored(packet.getX(), packet.getY(), packet.getZ()).add(0, -1, 0);
            if (countedCrystals.containsKey(position)) {
                countedCrystals.remove(position);

                crystalCounter.increment();
                crystalsPerSecond = crystalCounter.getCount();
            }
        }

        if (event.getPacket() instanceof ExperienceOrbSpawnS2CPacket packet) {
            if (packet.getEntityId() > highestID) {
                highestID = packet.getEntityId();
            }
        }
    }

    @SubscribeEvent
    public void onPlayerDeath(PlayerDeathEvent event) {
    }

    @SubscribeEvent
    public void onClientConnect(ClientConnectEvent event) {
        highestID = -100000;
    }

    @Override
    public void onEnable() {
        if (mc.player != null && mc.world != null) {
            initialSlot = mc.player.getInventory().selectedSlot;
        }
    }

    @Override
    public void onDisable() {
        if (mc.player != null && mc.world != null) {
            if (switchBack.getValue() && autoSwitch.getValue().equalsIgnoreCase("Normal") && initialSlot != -1 && initialSlot != mc.player.getInventory().selectedSlot) {
                InventoryUtils.switchSlot("Normal", initialSlot, mc.player.getInventory().selectedSlot);
            }
        }

        initialSlot = -1;

        attackRunnable = null;
        placeRunnable = null;

        TraceWare.RENDER_MANAGER.setRenderPosition(null);
        TraceWare.RENDER_MANAGER.getCrystalFadePositions().clear();

        attackedCrystals.clear();
        placedCrystals.clear();
        countedCrystals.clear();
        mineTargets.clear();

        attackedSequentially = false;
        placedSequentially = false;

        target = null;
        placeTarget = null;

        calculationTime = "0.00ms";
        calculationCount = 0;
        calculationDamage = "0.0";

        crystalCounter.reset();

        highestID = -100000;
    }

    @Override
    public String getMetaData() {
        return calculationTime + ", " + calculationCount + ", " + calculationDamage + ", " + crystalsPerSecond;
    }

    private void attackCrystals() {
        EndCrystalEntity overrideCrystal = null;

        boolean flag = placeTarget != null && placeTarget.obstructions != null && !placeTarget.obstructions.isEmpty();
        for (Entity entity : flag ? placeTarget.obstructions : mc.world.getEntities()) {
            if (!(entity instanceof EndCrystalEntity crystal)) continue;
            if (!crystal.isAlive()) continue;
            if (inhibit.getValue() && attackedCrystals.containsKey(entity.getId())) continue;
            if (!flag && !placedCrystals.containsKey(crystal.getBlockPos().down())) continue;
            if (crystal.getBoundingBox().squaredMagnitude(mc.player.getEyePos()) > MathHelper.square(RangeComponent.getRange())) continue;
            if (!mc.world.getWorldBorder().contains(crystal.getBlockPos())) continue;
            
            // Raytrace check for breaking crystals
            // ONLY check if raytrace is enabled for breaking (not "None" or "Place")
            if (raytrace.getValue().equalsIgnoreCase("Break") || raytrace.getValue().equalsIgnoreCase("Full")) {
                if (!RotationUtils.canSeeAnyPoint(crystal.getBoundingBox())) {
                    double wallsRange = RangeComponent.getWallsRange();
                    if (wallsRange <= 0.0 || crystal.getBoundingBox().squaredMagnitude(mc.player.getEyePos()) > MathHelper.square(wallsRange)) continue;
                }
            }
            // If raytrace is "None" or "Place", skip breaking raytrace check entirely

            overrideCrystal = crystal;
            break;
        }

        EndCrystalEntity crystal = overrideCrystal == null ? attackTarget : overrideCrystal;
        if (crystal == null) return;

        if (rotate.getValue().equalsIgnoreCase("Normal")) TraceWare.ROTATION_MANAGER.rotate(calculateRotationsToEntity(crystal), TraceWare.ROTATION_MANAGER.getModulePriority(this));

        if (!attackTimer.hasTimeElapsed(1000.0f - attackSpeed.getValue().floatValue() * 50.0f) || attackedSequentially) {
            if (attackedSequentially) attackedSequentially = false;
            return;
        }

        Entity entity = mc.world.getEntityById(crystal.getId());
        if (entity == null) return;

        if (!(entity instanceof EndCrystalEntity endCrystal)) return;
        if (!endCrystal.isAlive()) return;
        if (inhibit.getValue() && attackedCrystals.containsKey(entity.getId())) return;
        if (endCrystal.getBoundingBox().squaredMagnitude(mc.player.getEyePos()) > MathHelper.square(RangeComponent.getRange())) return;
        if (!mc.world.getWorldBorder().contains(endCrystal.getBlockPos())) return;
        
        // Raytrace check for breaking crystals
        if (raytrace.getValue().equalsIgnoreCase("Break") || raytrace.getValue().equalsIgnoreCase("Full")) {
            if (!RotationUtils.canSeeAnyPoint(endCrystal.getBoundingBox())) {
                double wallsRange = RangeComponent.getWallsRange();
                if (wallsRange <= 0.0 || endCrystal.getBoundingBox().squaredMagnitude(mc.player.getEyePos()) > MathHelper.square(wallsRange)) return;
            }
        }

        attackRunnable = () -> {
            if (rotate.getValue().equalsIgnoreCase("Packet")) {
                // Calculate visible point for the crystal
                Vec3d targetPoint;
                if (raytrace.getValue().equalsIgnoreCase("Break") || raytrace.getValue().equalsIgnoreCase("Full")) {
                    targetPoint = me.itsmahir.traceware.api.utils.raytrace.RaytraceUtil.getVisiblePointForEntity(
                        crystal,
                        (float) RangeComponent.getWallsRange(),
                        (float) RangeComponent.getRange()
                    );
                    
                    // Fallback to center if no visible point found
                    if (targetPoint == null) {
                        targetPoint = crystal.getBoundingBox().getCenter();
                    }
                } else {
                    // No raytrace, use RotationUtils' algorithm
                    targetPoint = RotationUtils.getVisiblePointForEntity(crystal);
                }
                
                TraceWare.ROTATION_MANAGER.packetRotate(RotationUtils.getRotationsTo(mc.player.getEyePos(), targetPoint));
            }

            attack(crystal);
        };
    }

    private void placeCrystals(boolean sequential) {
        PlaceTarget placeTarget = this.placeTarget == null ? null : this.placeTarget.clone();
        if (placeTarget == null || placeTarget.getPosition() == null) {
            TraceWare.RENDER_MANAGER.setRenderPosition(null);
            return;
        }

        int slot = InventoryUtils.findHotbar(Items.END_CRYSTAL);
        int previousSlot = mc.player.getInventory().selectedSlot;

        if (!autoSwitch.getValue().equalsIgnoreCase("None") && slot == -1 && (mc.player.getMainHandStack().getItem() != Items.END_CRYSTAL && mc.player.getOffHandStack().getItem() != Items.END_CRYSTAL)) {
            return;
        }

        BlockPos position = placeTarget.getPosition();
        TraceWare.RENDER_MANAGER.setRenderPosition(position);

        if (mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(position)) > MathHelper.square(RangeComponent.getRange())) {
            return;
        }
        
        if (!mc.world.getWorldBorder().contains(position)) {
            return;
        }
        
        if (mc.world.getBlockState(position).getBlock() != Blocks.OBSIDIAN && mc.world.getBlockState(position).getBlock() != Blocks.BEDROCK) {
            return;
        }
        
        if (!mc.world.getBlockState(position.add(0, 1, 0)).isAir() || (placements.getValue().equalsIgnoreCase("Protocol") && !mc.world.getBlockState(position.add(0, 2, 0)).isAir())) {
            return;
        }
        
        // Raytrace check for placing crystals using advanced RaytraceUtil
        // Check if we can see ANY pixel on ANY face of the OBSIDIAN/BEDROCK block
        // ONLY if raytrace is enabled (not "None")
        if (raytrace.getValue().equalsIgnoreCase("Place") || raytrace.getValue().equalsIgnoreCase("Full")) {
            // Use getVisiblePointForPlacement to check if ANY part of the block is visible
            Vec3d visiblePoint = me.itsmahir.traceware.api.utils.raytrace.RaytraceUtil.getVisiblePointForPlacement(
                new Box(position),
                position,
                (float) RangeComponent.getWallsRange(), 
                (float) RangeComponent.getRange()
            );
            
            // Only block if we explicitly can't see it
            // If raytrace is None, this check is skipped entirely
            if (visiblePoint == null) {
                return;
            }
        }
        // If raytrace is "None" or "Break", skip placement raytrace check entirely
        
        if (mc.world.getOtherEntities(null, new Box(position.add(0, 1, 0))).stream().anyMatch(entity -> entity.isAlive() && !(entity instanceof ExperienceOrbEntity) && !(entity instanceof EndCrystalEntity))) {
            return;
        }

        // Calculate target point BEFORE anything else
        // CRITICAL: For placement, we need to look at the OBSIDIAN BLOCK (position), 
        // specifically any visible pixel on ANY face of the block
        Vec3d targetPoint = null;
        if (!rotate.getValue().equalsIgnoreCase("None")) {
            if (raytrace.getValue().equalsIgnoreCase("Place") || raytrace.getValue().equalsIgnoreCase("Full")) {
                // Use RaytraceUtil special placement function that allows seeing the target block itself
                targetPoint = me.itsmahir.traceware.api.utils.raytrace.RaytraceUtil.getVisiblePointForPlacement(
                    new Box(position),  // The obsidian block itself
                    position,           // Allow hitting this block (it's our target!)
                    (float) RangeComponent.getWallsRange(),
                    (float) RangeComponent.getRange()
                );
                
                // Fallback to center if no visible point found
                if (targetPoint == null) {
                    targetPoint = new Box(position).getCenter();
                }
            } else {
                // No raytrace, use RotationUtils' algorithm on the obsidian block
                targetPoint = RotationUtils.getVisiblePoint(new Box(position));
            }
        }
        
        // CRITICAL: Rotate BEFORE checking timers or creating runnable
        // This ensures the rotation packet is sent FIRST
        if (rotate.getValue().equalsIgnoreCase("Normal") && targetPoint != null) {
            float[] rotations = RotationUtils.getRotationsTo(mc.player.getEyePos(), targetPoint);
            TraceWare.ROTATION_MANAGER.rotate(rotations, TraceWare.ROTATION_MANAGER.getModulePriority(this));
        }
        if (rotate.getValue().equalsIgnoreCase("Packet") && targetPoint != null) {
            float[] rotations = RotationUtils.getRotationsTo(mc.player.getEyePos(), targetPoint);
            TraceWare.ROTATION_MANAGER.packetRotate(rotations);
        }
        
        // Capture targetPoint in lambda
        final Vec3d finalTargetPoint = targetPoint;
        
        if (!placeTimer.hasTimeElapsed(1000.0f - placeSpeed.getValue().floatValue() * 50.0f)) {
            return;
        }
        
        if (!sequential && placedSequentially) {
            placedSequentially = false;
            return;
        }

        placeRunnable = () -> {
            boolean switched = false;

            if (mc.player.getMainHandStack().getItem() != Items.END_CRYSTAL && mc.player.getOffHandStack().getItem() != Items.END_CRYSTAL) {
                InventoryUtils.switchSlot(autoSwitch.getValue(), slot, previousSlot);
                switched = true;
            }

            place(position, finalTargetPoint);

            if (switched) {
                InventoryUtils.switchBack(autoSwitch.getValue(), slot, previousSlot);
            }

            if (godSync.getValue()) {
                if (!fast.getValue()) {
                    for (Entity entity : mc.world.getEntities()) {
                        if (entity.getId() <= highestID) continue;
                        highestID = entity.getId();
                    }
                }

                for (int i = 1 - offset.getValue().intValue(); i < predictions.getValue().intValue(); ++i) {
                    Entity entity = mc.world.getEntityById(highestID);
                    if (entity == null || entity instanceof EndCrystalEntity) {
                        int id = highestID + i;

                        PlayerInteractEntityC2SPacket packet = PlayerInteractEntityC2SPacket.attack(mc.player, mc.player.isSneaking());
                        try {
                            Field field = PlayerInteractEntityC2SPacket.class.getDeclaredField(FabricLoader.getInstance().isDevelopmentEnvironment() ? "entityId" : "field_12870");
                            field.setAccessible(true);
                            field.setInt(packet, id);
                        } catch (Exception ignored) {
                        }

                        mc.getNetworkHandler().sendPacket(packet);
                        if (godSwing.getValue().equals("Strict")) mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));

                        attackedCrystals.put(id, System.currentTimeMillis());
                    }
                }

                if (godSwing.getValue().equals("Normal")) mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
            }
        };

        if (sequential) {
            placeRunnable.run();
            placeRunnable = null;

            placedSequentially = true;
        }
    }

    private EndCrystalEntity calculateCrystals() {
        if (!attack.getValue()) return null;
        if (shouldPause("Attack")) return null;

        List<PlayerEntity> players = getPlayers();
        if (players.isEmpty()) return null;

        EndCrystalEntity optimalCrystal = null;
        float optimalDamage = 0.0f;

        Box selfBox = selfExtrapolation.getValue().intValue() > 0 ? PositionUtils.extrapolateCached(mc.player, selfExtrapolation.getValue().intValue()) : null;
        Map<PlayerEntity, Box> playerBoxes = new HashMap<>();
        for (PlayerEntity player : players) {
            playerBoxes.put(player, PositionUtils.extrapolateCached(player, extrapolation.getValue().intValue()));
        }

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof EndCrystalEntity crystal)) continue;
            if (!crystal.isAlive()) continue;
            if (inhibit.getValue() && attackedCrystals.containsKey(entity.getId())) continue;
            if (crystal.getBoundingBox().squaredMagnitude(mc.player.getEyePos()) > MathHelper.square(RangeComponent.getRange())) continue;
            if (!mc.world.getWorldBorder().contains(crystal.getBlockPos())) continue;
            
            // Raytrace check for breaking crystals
            // ONLY check if raytrace is enabled for breaking (not "None" or "Place")
            if (raytrace.getValue().equalsIgnoreCase("Break") || raytrace.getValue().equalsIgnoreCase("Full")) {
                if (!RotationUtils.canSeeAnyPoint(crystal.getBoundingBox())) {
                    double wallsRange = RangeComponent.getWallsRange();
                    if (wallsRange <= 0.0 || crystal.getBoundingBox().squaredMagnitude(mc.player.getEyePos()) > MathHelper.square(wallsRange)) continue;
                }
            }
            // If raytrace is "None" or "Place", skip breaking raytrace check entirely

            if (!TraceWare.MODULE_MANAGER.getModule(SuicideModule.class).isToggled()) {
                float damage = DamageUtils.getCrystalDamage(mc.player, selfBox, crystal, ignoreTerrain.getValue());
                if (damage > maximumSelfDamage.getValue().floatValue()) continue;
                if (antiSuicide.getValue() && damage > mc.player.getHealth() + mc.player.getAbsorptionAmount()) continue;
            }

            for (PlayerEntity player : players) {
                float damage = DamageUtils.getCrystalDamage(player, playerBoxes.get(player), crystal, ignoreTerrain.getValue());
                if (damage < getMinimumDamage(player, minimumDamage.getValue().floatValue()) && damage < player.getHealth() + player.getAbsorptionAmount())
                    continue;

                if (damage > optimalDamage || damage > player.getHealth() + player.getAbsorptionAmount()) {
                    optimalCrystal = crystal;
                    optimalDamage = damage;

                    if (damage > player.getHealth() + player.getAbsorptionAmount()) {
                        break;
                    }
                }
            }
        }

        return optimalCrystal;
    }

    private PlaceTarget calculatePlacements(BlockPos exception) {
        if (!place.getValue()) return null;

        if (shouldPause("Place") || ((autoSwitch.getValue().equalsIgnoreCase("None") || InventoryUtils.findHotbar(Items.END_CRYSTAL) == -1) && (mc.player.getMainHandStack().getItem() != Items.END_CRYSTAL && mc.player.getOffHandStack().getItem() != Items.END_CRYSTAL)))
            return null;

        List<PlayerEntity> players = getPlayers();
        if (players.isEmpty()) return null;

        BlockPos optimalPosition = null;
        PlayerEntity optimalPlayer = null;
        List<Entity> obstructions = new ArrayList<>();
        float optimalDamage = 0.0f;
        float optimalSelfDamage = Float.MAX_VALUE;

        int calculations = 0;

        Box selfBox = selfExtrapolation.getValue().intValue() > 0 ? PositionUtils.extrapolateCached(mc.player, selfExtrapolation.getValue().intValue()) : null;
        Map<PlayerEntity, Box> playerBoxes = new HashMap<>();
        for (PlayerEntity player : players) {
            playerBoxes.put(player, PositionUtils.extrapolateCached(player, extrapolation.getValue().intValue()));
        }

        for (int i = 0; i < TraceWare.WORLD_MANAGER.getRadius(Math.max(RangeComponent.getRange(), RangeComponent.getWallsRange())); i++) {
            BlockPos position = mc.player.getBlockPos().add(TraceWare.WORLD_MANAGER.getOffset(i));

            if (mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(position)) > MathHelper.square(RangeComponent.getRange())) continue;
            if (!mc.world.getWorldBorder().contains(position)) continue;
            if (mc.world.getBlockState(position).getBlock() != Blocks.OBSIDIAN && mc.world.getBlockState(position).getBlock() != Blocks.BEDROCK) continue;
            if (!mc.world.getBlockState(position.add(0, 1, 0)).isAir() || (placements.getValue().equalsIgnoreCase("Protocol") && !mc.world.getBlockState(position.add(0, 2, 0)).isAir())) continue;

            // Raytrace check for placing crystals
            // We need to see ANY pixel on ANY face of the OBSIDIAN/BEDROCK block
            if (raytrace.getValue().equalsIgnoreCase("Place") || raytrace.getValue().equalsIgnoreCase("Full")) {
                Vec3d visiblePoint = me.itsmahir.traceware.api.utils.raytrace.RaytraceUtil.getVisiblePointForPlacement(
                    new Box(position),
                    position,
                    (float) RangeComponent.getWallsRange(),
                    (float) RangeComponent.getRange()
                );
                if (visiblePoint == null) continue;
            }

            boolean blocked = false;
            boolean hasObstructingCrystal = false;
            for (Entity entity : mc.world.getOtherEntities(null, new Box(position.add(0, 1, 0)))) {
                if (!entity.isAlive()) continue;
                if (entity instanceof ExperienceOrbEntity) continue;

                if (entity instanceof EndCrystalEntity crystal) {
                    if (exception == null && crystal.age >= (20 - attackSpeed.getValue().intValue()) + 15) {
                        if (!obstructions.contains(crystal)) {
                            obstructions.add(crystal);
                        }
                        hasObstructingCrystal = true;
                    }
                } else {
                    blocked = true;
                    break;
                }
            }

            if (blocked || hasObstructingCrystal) continue;

            float selfDamage = 0.0f;
            if (!TraceWare.MODULE_MANAGER.getModule(SuicideModule.class).isToggled()) {
                selfDamage = DamageUtils.getCrystalDamage(mc.player, selfBox, position, exception, ignoreTerrain.getValue());
                if (selfDamage > maximumSelfDamage.getValue().floatValue()) continue;
                if (antiSuicide.getValue() && selfDamage > mc.player.getHealth() + mc.player.getAbsorptionAmount()) continue;
            }

            for (PlayerEntity player : players) {
                calculations++;
                Box playerBox = playerBoxes.get(player);
                float damage = DamageUtils.getCrystalDamage(player, playerBox, position, exception, ignoreTerrain.getValue());

                float minDmg = getMinimumDamage(player, minimumDamage.getValue().floatValue());
                boolean isLethal = damage >= player.getHealth() + player.getAbsorptionAmount();

                if (damage < minDmg && !isLethal) continue;

                if (damage < selfDamage && !isLethal) continue;

                if (antiQuiver.getValue() && isQuivering(player)) {
                    boolean alreadyPlaced = false;
                    for (BlockPos pos : placedCrystals.keySet()) {
                        if (player.squaredDistanceTo(Vec3d.ofCenter(pos)) < 9.0) {
                            alreadyPlaced = true;
                            break;
                        }
                    }
                    if (alreadyPlaced) continue;
                }

                if (damage > optimalDamage || (Math.abs(damage - optimalDamage) < 0.1f && selfDamage < optimalSelfDamage)) {
                    optimalPosition = position;
                    optimalPlayer = player;
                    optimalDamage = damage;
                    optimalSelfDamage = selfDamage;
                }
            }
        }

        if (optimalPosition == null) return new PlaceTarget(null, null, obstructions, null, 0.0f, calculations);
        return new PlaceTarget(optimalPosition, optimalPlayer, obstructions, exception, optimalDamage, calculations);
    }

    private float[] calculateRotations(Vec3d vec3d) {
        float[] rotations = RotationUtils.getRotations(vec3d);

        if (yawStep.getValue()) {
            float yaw;

            float difference = TraceWare.ROTATION_MANAGER.getServerYaw() - rotations[0];
            if (Math.abs(difference) > 180.0f) difference += difference > 0.0f ? -360.0f : 360.0f;

            float deltaYaw = (difference > 0.0f ? -1 : 1) * yawStepThreshold.getValue().floatValue();

            if (Math.abs(difference) > yawStepThreshold.getValue().floatValue()) yaw = TraceWare.ROTATION_MANAGER.getServerYaw() + deltaYaw;
            else yaw = rotations[0];

            rotations[0] = yaw;
        }

        return rotations;
    }

    /**
     * Calculates rotations to a block position using smart visibility detection.
     * For crystal placement, we need to look at the OBSIDIAN block itself (where we right-click),
     * checking ALL faces of the block for any visible pixel.
     * If raytrace is enabled, uses RaytraceUtil with special placement logic.
     * Otherwise, uses RotationUtils' sampling algorithm.
     */
    private float[] calculateRotationsToBlock(BlockPos pos) {
        // Create a box for the OBSIDIAN block itself (the target of our right-click)
        Box blockBox = new Box(pos);
        Vec3d targetPoint;
        
        // If raytrace is enabled, use RaytraceUtil to get the exact visible point
        if (raytrace.getValue().equalsIgnoreCase("Place") || raytrace.getValue().equalsIgnoreCase("Full")) {
            targetPoint = me.itsmahir.traceware.api.utils.raytrace.RaytraceUtil.getVisiblePointForPlacement(
                blockBox,
                pos,  // Allow hitting this block (it's our target!)
                (float) RangeComponent.getWallsRange(),
                (float) RangeComponent.getRange()
            );
            
            // Fallback to center if no visible point found
            if (targetPoint == null) {
                targetPoint = blockBox.getCenter();
            }
        } else {
            // No raytrace, use RotationUtils' algorithm
            targetPoint = RotationUtils.getVisiblePoint(blockBox);
        }
        
        float[] rotations = RotationUtils.getRotationsTo(mc.player.getEyePos(), targetPoint);

        if (yawStep.getValue()) {
            float yaw;

            float difference = TraceWare.ROTATION_MANAGER.getServerYaw() - rotations[0];
            if (Math.abs(difference) > 180.0f) difference += difference > 0.0f ? -360.0f : 360.0f;

            float deltaYaw = (difference > 0.0f ? -1 : 1) * yawStepThreshold.getValue().floatValue();

            if (Math.abs(difference) > yawStepThreshold.getValue().floatValue()) yaw = TraceWare.ROTATION_MANAGER.getServerYaw() + deltaYaw;
            else yaw = rotations[0];

            rotations[0] = yaw;
        }

        return rotations;
    }

    /**
     * Calculates rotations to an entity using smart visibility detection.
     * If raytrace is enabled, uses RaytraceUtil to find the exact visible point.
     * Otherwise, uses RotationUtils' sampling algorithm.
     */
    private float[] calculateRotationsToEntity(Entity entity) {
        Vec3d targetPoint;
        
        // If raytrace is enabled, use RaytraceUtil to get the exact visible point
        if (raytrace.getValue().equalsIgnoreCase("Break") || raytrace.getValue().equalsIgnoreCase("Full")) {
            targetPoint = me.itsmahir.traceware.api.utils.raytrace.RaytraceUtil.getVisiblePointForEntity(
                entity,
                (float) RangeComponent.getWallsRange(),
                (float) RangeComponent.getRange()
            );
            
            // Fallback to center if no visible point found
            if (targetPoint == null) {
                targetPoint = entity.getBoundingBox().getCenter();
            }
        } else {
            // No raytrace, use RotationUtils' algorithm
            targetPoint = RotationUtils.getVisiblePointForEntity(entity);
        }
        
        float[] rotations = RotationUtils.getRotationsTo(mc.player.getEyePos(), targetPoint);

        if (yawStep.getValue()) {
            float yaw;

            float difference = TraceWare.ROTATION_MANAGER.getServerYaw() - rotations[0];
            if (Math.abs(difference) > 180.0f) difference += difference > 0.0f ? -360.0f : 360.0f;

            float deltaYaw = (difference > 0.0f ? -1 : 1) * yawStepThreshold.getValue().floatValue();

            if (Math.abs(difference) > yawStepThreshold.getValue().floatValue()) yaw = TraceWare.ROTATION_MANAGER.getServerYaw() + deltaYaw;
            else yaw = rotations[0];

            rotations[0] = yaw;
        }

        return rotations;
    }

    private void attack(EndCrystalEntity crystal) {
        int previousSlot = mc.player.getInventory().selectedSlot;
        boolean switched = false;

        if (!antiWeakness.getValue().equalsIgnoreCase("None") && mc.player.hasStatusEffect(StatusEffects.WEAKNESS)) {
            int slot = InventoryUtils.findBestSword(InventoryUtils.HOTBAR_START, InventoryUtils.HOTBAR_END);
            if (slot != -1) {
                InventoryUtils.switchSlot(antiWeakness.getValue(), slot, previousSlot);
                switched = true;
            }
        }

        mc.getNetworkHandler().sendPacket(PlayerInteractEntityC2SPacket.attack(crystal, mc.player.isSneaking()));
        mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));

        if (switched) {
            InventoryUtils.switchBack(antiWeakness.getValue(), 0, previousSlot);
        }

        attackedCrystals.put(crystal.getId(), System.currentTimeMillis());
        attackTimer.reset();
    }

    private void place(BlockPos position) {
        place(position, null);
    }

    private void place(BlockPos position, Vec3d targetPoint) {
        Hand hand = mc.player.getOffHandStack().getItem() == Items.END_CRYSTAL ? Hand.OFF_HAND : Hand.MAIN_HAND;
        
        // Determine hit vector and direction
        Vec3d hitVec;
        Direction direction;
        
        if (targetPoint != null && (raytrace.getValue().equalsIgnoreCase("Place") || raytrace.getValue().equalsIgnoreCase("Full"))) {
            // Using raytrace visible point
            // Crystal is always placed on the UP face of the obsidian block
            hitVec = targetPoint;
            direction = Direction.UP;
        } else {
            // Eski yöntem - use closest direction
            direction = WorldUtils.getClosestDirection(position, true);
            hitVec = WorldUtils.getHitVector(position, direction);
        }

        mc.getNetworkHandler().sendPacket(new PlayerInteractBlockC2SPacket(hand, new BlockHitResult(hitVec, direction, position, false), 0));

        switch (swing.getValue()) {
            case "Default" -> mc.player.swingHand(hand);
            case "Packet" -> mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(hand));
            case "Mainhand" -> mc.player.swingHand(Hand.MAIN_HAND);
            case "Offhand" -> mc.player.swingHand(Hand.OFF_HAND);
            case "Both" -> {
                mc.player.swingHand(Hand.MAIN_HAND);
                mc.player.swingHand(Hand.OFF_HAND);
            }
        }

        placedCrystals.put(position, System.currentTimeMillis());
        countedCrystals.put(position, System.currentTimeMillis());
        placeTimer.reset();
    }

    private List<PlayerEntity> getPlayers() {
        List<PlayerEntity> players = new ArrayList<>();
        if (TraceWare.MODULE_MANAGER.getModule(SuicideModule.class).isToggled()) {
            players.add(mc.player);
            return players;
        }

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player) continue;
            if (!player.isAlive()) continue;
            if (mc.player.squaredDistanceTo(player) > MathHelper.square(enemyRange.getValue().doubleValue())) continue;
            if (TraceWare.FRIEND_MANAGER.contains(player.getName().getString())) continue;

            players.add(player);
        }

        return players;
    }

    private boolean isQuivering(PlayerEntity player) {
        if (player == null || !player.isUsingItem()) return false;
        ItemStack activeStack = player.getActiveItem();
        if (activeStack == null || activeStack.getItem() != Items.BOW) return false;
        return player.getPitch() < -60.0f;
    }

    private boolean shouldPause(String process) {
        return !whileEating.getValue() && mc.player.isUsingItem();
    }

    private float getMinimumDamage(PlayerEntity player, float minimumDamage) {
        if (player == null) return minimumDamage;

        if (antiQuiver.getValue() && isQuivering(player)) {
            return 0.1f;
        }

        if (chestBreak.getValue() && mc.world.getOtherEntities(null, new Box(player.getBlockPos()).expand(1)).stream().anyMatch(entity -> entity instanceof ItemEntity item && item.getStack().getItem() == Items.OBSIDIAN && item.getStack().getCount() >= 8 && item.age <= 2 + TraceWare.SERVER_MANAGER.getPingDelay() + (20 - placeSpeed.getValue().intValue())) && !mc.world.getOtherEntities(null, new Box(mc.player.getBlockPos()).expand(1)).stream().anyMatch(entity -> entity instanceof ItemEntity item && item.getStack().getItem() == Items.OBSIDIAN && item.getStack().getCount() >= 8 && item.age <= 2 + TraceWare.SERVER_MANAGER.getPingDelay() + (20 - placeSpeed.getValue().intValue()))) return 2.0f;

        if (healthPlace.getValue() && (player.getHealth() + player.getAbsorptionAmount()) <= health.getValue().floatValue())
            return Math.min(minimumDamage, 2.0f);
        if (armorPlace.getValue()) {
            for (ItemStack stack : player.getArmorItems()) {
                if (stack == null || !(stack.getItem() instanceof ArmorItem)) continue;
                if (Math.round(((stack.getMaxDamage() - stack.getDamage()) * 100.0) / stack.getMaxDamage()) <= percentage.getValue().intValue()) {
                    return Math.min(minimumDamage, 2.0f);
                }
            }
        }

        return minimumDamage;
    }

    @Getter @AllArgsConstructor
    public static class PlaceTarget {
        private BlockPos position;
        private PlayerEntity player;
        private List<Entity> obstructions;
        private BlockPos exception;
        private float damage;
        private int calculations;

        public PlaceTarget clone() {
            return new PlaceTarget(position, player, obstructions, exception, damage, calculations);
        }
    }
}