package me.itsmahir.traceware.client.modules.impl.miscellaneous;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerUpdateEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.client.modules.impl.combat.AutoArmorModule;
import me.itsmahir.traceware.client.modules.impl.combat.OffhandModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.minecraft.InventoryUtils;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;

@RegisterModule(name = "InvManager", description = "Drops unwanted items and sorts inventory based on presets.", category = Module.Category.MISCELLANEOUS)
public class InvManagerModule extends Module {

    public BooleanSetting sort = new BooleanSetting("Sort", "Whether to sort or not.", true);
    public BooleanSetting autoRegear = new BooleanSetting("AutoRegear", "Automatically take items from containers and replenish.", false);
    public BooleanSetting require = new BooleanSetting("Require", "Only clean inventory when you are in the inventory screen.", false);
    public NumberSetting delay = new NumberSetting("Delay", "Delay for inventory actions.", 5, 1, 50);

    public static String[] activePreset = null;
    private int ticks = 0;

    @SubscribeEvent
    public void onPlayerUpdate(PlayerUpdateEvent event) {
        if (mc.player == null || mc.world == null) return;

        if (ticks > 0) {
            ticks--;
            return;
        }

        AutoArmorModule autoArmor = TraceWare.MODULE_MANAGER.getModule(AutoArmorModule.class);
        OffhandModule offhand = TraceWare.MODULE_MANAGER.getModule(OffhandModule.class);

        if ((autoArmor.isToggled() && autoArmor.isSwapping()) ||
                (offhand.isToggled() && offhand.isSwapping())) {
            return;
        }

        if (mc.currentScreen instanceof CreativeInventoryScreen) return;

        boolean isContainer = mc.currentScreen instanceof GenericContainerScreen || mc.currentScreen instanceof ShulkerBoxScreen;
        boolean isInventory = mc.currentScreen instanceof InventoryScreen;

        if (isContainer) {
            if (autoRegear.getValue() && activePreset != null) {
                handleAutoRegear();
            }
            return;
        }

        if (require.getValue() && !isInventory) return;
        if (!isInventory && mc.currentScreen != null) return;

        if (activePreset != null) {
            if (sort.getValue()) {
                handleStrictPreset();
            } else {
                handleSimpleThrow();
            }
        }
    }

    private boolean isProtected(ItemStack stack) {
        if (stack.isEmpty()) return false;

        if (TraceWare.MODULE_MANAGER.getModule(AutoArmorModule.class).isToggled()) {
            if (stack.getItem() instanceof ArmorItem || stack.getItem() == Items.ELYTRA) return true;
        }

        if (TraceWare.MODULE_MANAGER.getModule(OffhandModule.class).isToggled()) {
            if (stack.getItem() == Items.TOTEM_OF_UNDYING || stack.getItem() == Items.END_CRYSTAL || stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE) return true;
        }

        return false;
    }

    private String normalizeId(String id) {
        if (id.equals("minecraft:ender_chest") || id.equals("minecraft:obsidian")) {
            return "minecraft:obsidian";
        }
        return id;
    }

    private void handleSimpleThrow() {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;
            if (isProtected(stack)) continue;

            String itemId = normalizeId(Registries.ITEM.getId(stack.getItem()).toString());

            boolean isInPreset = false;
            for (String presetItem : activePreset) {
                if (normalizeId(presetItem).equals(itemId)) {
                    isInPreset = true;
                    break;
                }
            }

            if (!isInPreset) {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, InventoryUtils.indexToSlot(i), 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, -999, 0, SlotActionType.PICKUP, mc.player);
                ticks = (int) delay.getValue();
                return;
            }
        }
    }

    private void handleStrictPreset() {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            String rawItemId = stack.isEmpty() ? "minecraft:air" : Registries.ITEM.getId(stack.getItem()).toString();
            if (rawItemId.equals("minecraft:air")) continue;
            if (isProtected(stack)) continue;

            String itemId = normalizeId(rawItemId);
            String expectedId = normalizeId(activePreset[i]);

            if (itemId.equals(expectedId)) {
                continue;
            }

            int targetSlot = -1;
            for (int j = 0; j < 36; j++) {
                String presetJ = normalizeId(activePreset[j]);
                if (presetJ.equals(itemId)) {
                    ItemStack stackJ = mc.player.getInventory().getStack(j);
                    String rawIdJ = stackJ.isEmpty() ? "minecraft:air" : Registries.ITEM.getId(stackJ.getItem()).toString();
                    String idJ = normalizeId(rawIdJ);

                    if (idJ.equals(presetJ)) {
                        continue;
                    }

                    if (stackJ.isEmpty() || !idJ.equals(presetJ)) {
                        targetSlot = j;
                        break;
                    }
                }
            }

            if (targetSlot != -1) {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, InventoryUtils.indexToSlot(i), 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, InventoryUtils.indexToSlot(targetSlot), 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, InventoryUtils.indexToSlot(i), 0, SlotActionType.PICKUP, mc.player);
                ticks = (int) delay.getValue();
                return;
            } else {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, InventoryUtils.indexToSlot(i), 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, -999, 0, SlotActionType.PICKUP, mc.player);
                ticks = (int) delay.getValue();
                return;
            }
        }
    }

    private void handleAutoRegear() {
        int containerSize = mc.player.currentScreenHandler.slots.size() - 36;

        for (int i = 0; i < 36; i++) {
            String expectedId = normalizeId(activePreset[i]);
            if (expectedId.equals("minecraft:air")) continue;

            ItemStack currentStack = mc.player.getInventory().getStack(i);
            String rawCurrentId = currentStack.isEmpty() ? "minecraft:air" : Registries.ITEM.getId(currentStack.getItem()).toString();
            String currentId = normalizeId(rawCurrentId);

            if (currentId.equals(expectedId)) continue;

            for (int j = 0; j < containerSize; j++) {
                ItemStack containerStack = mc.player.currentScreenHandler.getSlot(j).getStack();
                if (containerStack.isEmpty()) continue;
                if (isProtected(containerStack)) continue;

                String rawContainerId = Registries.ITEM.getId(containerStack.getItem()).toString();
                String containerId = normalizeId(rawContainerId);

                if (containerId.equals(expectedId)) {
                    int invSlotInHandler = containerSize + i;

                    mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, j, 0, SlotActionType.PICKUP, mc.player);
                    mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, invSlotInHandler, 0, SlotActionType.PICKUP, mc.player);
                    if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
                        mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, j, 0, SlotActionType.PICKUP, mc.player);
                    }
                    ticks = (int) delay.getValue();
                    return;
                }
            }
        }
    }

    @Override
    public String getMetaData() {
        return activePreset != null ? "Active" : "None";
    }
}