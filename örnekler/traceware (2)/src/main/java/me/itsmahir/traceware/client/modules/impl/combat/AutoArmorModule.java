package me.itsmahir.traceware.client.modules.impl.combat;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.input.KeyInputEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerUpdateEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.minecraft.DamageUtils;
import me.itsmahir.traceware.api.utils.minecraft.EntityUtils;
import me.itsmahir.traceware.api.utils.minecraft.InventoryUtils;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

@RegisterModule(name = "AutoArmor", description = "Automatically equips the best armor.", category = Module.Category.COMBAT)
public class AutoArmorModule extends Module {

    public ModeSetting health = new ModeSetting("Health", "The health priority to apply.", "Highest", new String[]{"Highest", "Lowest", "Any"});
    public BooleanSetting elytraPriority = new BooleanSetting("ElytraPriority", "Prioritizes elytra over armor pieces.", true);
    public BooleanSetting fast = new BooleanSetting("Fast", "Uses shift-click for faster armor swapping.", false);
    public BooleanSetting preserve = new BooleanSetting("Preserve", "Preserve low health armor to avoid it from breaking.", false);
    public NumberSetting preserveHealth = new NumberSetting("PreserveHealth", "The minimum health of armor to preserve it.", 20, 10, 50);
    public BooleanSetting elytra = new BooleanSetting("Elytra", "Equips an elytra instead of a chestplate.", false);
    public BooleanSetting smartElytra = new BooleanSetting("SmartElytra", "Chooses when to enable elytra in a more convenient way.", false);
    public BooleanSetting smartMend = new BooleanSetting("SmartMend", "Mends armor pieces one by one using experience.", false);
    public NumberSetting maxDurability = new NumberSetting("MaxDurability", "The max durability to mend pieces.", 90, 10, 100);
    public NumberSetting enemyRange = new NumberSetting("EnemyRange", "Cancels mending when an enemy is within this range.", 10, 1, 50);
    public NumberSetting delay = new NumberSetting("Delay", "The delay for swaps while mending.", 3, 1, 20);

    private int ticks = 0;
    private boolean mending = false;
    private int mendCooldown = 0;
    private int mendTargetSlot = -1;

    public boolean isSwapping() {
        return ticks > 0 || mendCooldown > 0 || mending || mendTargetSlot != -1;
    }

    @SubscribeEvent
    public void onKeyInput(KeyInputEvent event) {
        if(getNull() || !smartElytra.getValue()) return;

        if(event.getKey() == 32 && !elytra.getValue() && !mc.player.isOnGround() && !EntityUtils.isInWeb(mc.player)) {
            elytra.setValue(true);
        }
    }

    @SubscribeEvent
    public void onPlayerUpdate(PlayerUpdateEvent event) {
        if (mc.player == null || mc.world == null) return;

        maxDurability.getVisibility().setVisible(smartMend.getValue());
        enemyRange.getVisibility().setVisible(smartMend.getValue());
        delay.getVisibility().setVisible(smartMend.getValue());

        if(smartElytra.getValue() && elytra.getValue()) {
            if((mc.player.isOnGround() && !(mc.player.getMainHandStack().getItem() instanceof ExperienceBottleItem) || EntityUtils.isInWeb(mc.player))) elytra.setValue(false);
        }

        if (smartMend.getValue()) {
            boolean absorbing = !mc.world.getEntitiesByClass(ExperienceOrbEntity.class, mc.player.getBoundingBox().expand(2.0), Entity::isAlive).isEmpty();
            if (absorbing) {
                mending = true;
            }

            if (mending && isEnemyNearby()) {
                mending = false;
                mendTargetSlot = -1;
            }

            if (mending) {
                handleMending();
                return;
            } else {
                mendTargetSlot = -1;
            }
        } else {
            mending = false;
            mendTargetSlot = -1;
        }

        if (ticks <= 0) {
            if (InventoryUtils.inInventoryScreen()) return;

            update(EquipmentSlot.HEAD, 5);
            if (!(elytraPriority.getValue() && mc.player.getInventory().getStack(38).getItem() == Items.ELYTRA) || elytra.getValue()) update(EquipmentSlot.CHEST, 6);
            update(EquipmentSlot.LEGS, 7);
            update(EquipmentSlot.FEET, 8);
        }

        ticks--;
    }

    private void handleMending() {
        if (mendCooldown > 0) {
            mendCooldown--;
            return;
        }

        if (InventoryUtils.inInventoryScreen()) return;

        if (mendTargetSlot != -1) {
            ItemStack targetStack = mc.player.getInventory().getStack(mendTargetSlot);

            if (targetStack.isEmpty() || !(targetStack.getItem() instanceof ArmorItem) ||
                    getDurability(mendTargetSlot) >= maxDurability.getValue().floatValue()) {
                int screenSlot = mendTargetSlot == 39 ? 5 : mendTargetSlot == 38 ? 6 : mendTargetSlot == 37 ? 7 : 8;
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, screenSlot, 0, SlotActionType.QUICK_MOVE, mc.player);
                mendTargetSlot = -1;
                mendCooldown = (int) delay.getValue();
                return;
            }

            for (int i = 0; i < 4; i++) {
                int armorIdx = 39 - i;
                if (armorIdx == mendTargetSlot) continue;
                if (mc.player.getInventory().getStack(armorIdx).isEmpty()) continue;

                int screenSlot = 5 + i;
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, screenSlot, 0, SlotActionType.QUICK_MOVE, mc.player);
                mendCooldown = (int) delay.getValue();
                return;
            }
            return;
        }

        int lowestSlot = -1;
        float lowestDurability = maxDurability.getValue().floatValue();

        for (int i = 0; i <= 39; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;
            if (!(stack.getItem() instanceof ArmorItem)) continue;

            float durability = getDurability(i);
            if (durability < lowestDurability) {
                lowestDurability = durability;
                lowestSlot = i;
            }
        }

        if (lowestSlot == -1) {
            mending = false;
            return;
        }

        ItemStack lowestStack = mc.player.getInventory().getStack(lowestSlot);
        EquipmentSlot type = getSlotType(lowestStack);
        int armorSlot = type == EquipmentSlot.HEAD ? 39 : type == EquipmentSlot.CHEST ? 38 : type == EquipmentSlot.LEGS ? 37 : 36;
        int screenSlot = type == EquipmentSlot.HEAD ? 5 : type == EquipmentSlot.CHEST ? 6 : type == EquipmentSlot.LEGS ? 7 : 8;

        if (lowestSlot == armorSlot) {
            mendTargetSlot = armorSlot;
        } else {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, screenSlot, 0, SlotActionType.PICKUP, mc.player);
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, InventoryUtils.indexToSlot(lowestSlot), 0, SlotActionType.PICKUP, mc.player);
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, screenSlot, 0, SlotActionType.PICKUP, mc.player);
            mendTargetSlot = armorSlot;
        }
        mendCooldown = (int) delay.getValue();
    }

    private boolean isEnemyNearby() {
        float range = enemyRange.getValue().floatValue();
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player) continue;
            if (player.getHealth() <= 0.0f || !player.isAlive()) continue;
            if (mc.player.distanceTo(player) <= range) return true;
        }
        return false;
    }

    private void update(EquipmentSlot type, int x) {
        int elytraSlot = findElytra();
        boolean flag = elytra.getValue() && type == EquipmentSlot.CHEST;

        int slot = type == EquipmentSlot.HEAD ? 39 : type == EquipmentSlot.CHEST ? 38 : type == EquipmentSlot.LEGS ? 37 : 36;
        int armor = flag ? elytraSlot : findArmor(type);
        int best = flag ? compareElytra(38, armor) : compare(slot, armor, true);

        if (armor != -1 && best != slot) {
            if (fast.getValue()) {
                mc.interactionManager.clickSlot(
                        mc.player.playerScreenHandler.syncId,
                        InventoryUtils.indexToSlot(armor),
                        0,
                        SlotActionType.QUICK_MOVE,
                        mc.player
                );
            } else {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, x, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, InventoryUtils.indexToSlot(armor), 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, x, 0, SlotActionType.PICKUP, mc.player);
            }
            ticks = 2 + TraceWare.SERVER_MANAGER.getPingDelay();
        }
    }

    private int compare(int x, int y, boolean swap) {
        if (y == -1) return x;
        if (!(mc.player.getInventory().getStack(x).getItem() instanceof ArmorItem)) return y;

        if (DamageUtils.getProtectionAmount(mc.player.getInventory().getStack(x)) < DamageUtils.getProtectionAmount(mc.player.getInventory().getStack(y)))
            return y;

        if (preserve.getValue() && getDurability(x) < preserveHealth.getValue().floatValue())
            return getDurability(x) < getDurability(y) ? y : x;

        if (!swap) {
            if (health.getValue().equals("Highest") && getDurability(x) < getDurability(y)) return y;
            else if (health.getValue().equals("Lowest") && getDurability(x) > getDurability(y)) return y;
        }

        return x;
    }

    private int compareElytra(int x, int y) {
        if(y == -1) return x;
        if (mc.player.getInventory().getStack(x).getItem() != Items.ELYTRA) return y;

        if (health.getValue().equals("Highest") && getDurability(x) < getDurability(y)) return y;
        else if (health.getValue().equals("Lowest") && getDurability(x) > getDurability(y)) return y;

        return x;
    }

    private int findArmor(EquipmentSlot type) {
        int slot = -1;
        for (int i = InventoryUtils.HOTBAR_START; i <= InventoryUtils.INVENTORY_END; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!(stack.getItem() instanceof ArmorItem)) continue;

            if (getSlotType(stack).equals(type)) {
                slot = compare(i, slot, false);
            }
        }

        return slot;
    }

    private int findElytra() {
        int slot = -1;
        for (int i = InventoryUtils.HOTBAR_START; i <= InventoryUtils.INVENTORY_END; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);

            if(stack.getItem() != Items.ELYTRA) continue;;

            slot = compareElytra(i, slot);
        }

        return slot;
    }

    private float getDurability(int slot) {
        ItemStack stack = mc.player.getInventory().getStack(slot);
        return ((stack.getMaxDamage() - stack.getDamage()) * 100.0f) / stack.getMaxDamage();
    }

    private EquipmentSlot getSlotType(ItemStack itemStack) {
        if (itemStack.contains(DataComponentTypes.GLIDER)) return EquipmentSlot.CHEST;
        return itemStack.get(DataComponentTypes.EQUIPPABLE).slot();
    }
}