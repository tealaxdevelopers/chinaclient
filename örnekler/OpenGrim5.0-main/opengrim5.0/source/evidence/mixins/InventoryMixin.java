 

















package grim.mixins;

import a.jE;
import grim.mixin.Mixin;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

@Mixin(target = "net.minecraft.world.entity.player.Inventory")
public abstract class InventoryMixin {
    
    
    public void tick() {
        for (int i = 0; i < this.items.size(); ++i) {
            jE jE2;
            ItemStack itemStack = this.getItem(i);
            if (itemStack.isEmpty()) continue;
            int n = this.selected;
            itemStack.inventoryTick(this.player.level(), (Entity)((Object)this.player), (EquipmentSlot)(i == (this.player != Minecraft.getInstance().player ? n : ((jE2 = GrimBridge.P()) != null ? jE2.r() : n)) ? EquipmentSlot.MAINHAND : null));
        }
    }

    
    public ItemStack getSelectedItem() {
        jE jE2;
        int n = this.selected;
        return (ItemStack)this.items.get(this.player != Minecraft.getInstance().player ? n : ((jE2 = GrimBridge.P()) != null ? jE2.r() : n));
    }

    
    public ItemStack removeFromSelected(boolean bl) {
        jE jE2;
        ItemStack itemStack = this.getSelectedItem();
        if (itemStack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int n = this.selected;
        return this.removeItem(this.player != Minecraft.getInstance().player ? n : ((jE2 = GrimBridge.P()) != null ? jE2.r() : n), bl ? itemStack.getCount() : 1);
    }

    
    public ItemStack setSelectedItem(ItemStack itemStack) {
        jE jE2;
        int n = this.selected;
        return (ItemStack)this.items.set(this.player != Minecraft.getInstance().player ? n : ((jE2 = GrimBridge.P()) != null ? jE2.r() : n), (Object)itemStack);
    }

}
