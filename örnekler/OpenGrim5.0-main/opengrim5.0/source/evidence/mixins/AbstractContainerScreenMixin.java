 

















package grim.mixins;

import a.km;
import a.po;
import a.zL;
import grim.mixin.Mixin;
import grim.modules.player.MouseTweaks;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.ItemSlotMouseAction;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(target = "net.minecraft.client.gui.screens.inventory.AbstractContainerScreen")
public abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu>
extends Screen
implements MenuAccess<T> {
    
    
    
    public void onExtractRenderState(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f, CallbackInfo callbackInfo) {
        ((ScreenEvents.AfterForeground)ScreenEvents.afterForeground((Screen)this).invoker()).afterForeground((Screen)this, guiGraphicsExtractor, n, n2, f);
    }

    
    
    private void onCallSuperMouseReleased2(MouseButtonEvent mouseButtonEvent, CallbackInfoReturnable callbackInfoReturnable) {
        if (super.mouseReleased(mouseButtonEvent)) {
            callbackInfoReturnable.setReturnValue((Object)true);
        }
    }

    
    
    private void onCallSuperMouseReleased2(MouseButtonEvent mouseButtonEvent, double d, double d2, CallbackInfoReturnable callbackInfoReturnable) {
        if (super.mouseDragged(mouseButtonEvent, d, d2)) {
            callbackInfoReturnable.setReturnValue((Object)true);
        }
    }

    
    
    public void extractRenderState(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f) {
        this.extractContents(guiGraphicsExtractor, n, n2, f);
        this.onExtractRenderState(guiGraphicsExtractor, n, n2, f, null);
        this.extractCarriedItem(guiGraphicsExtractor, n, n2);
        this.extractTooltip(guiGraphicsExtractor, n, n2);
    }

    
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean bl) {
        po po2;
        CancellableEvent event = new CancellableEvent(true);
        AbstractContainerScreen abstractContainerScreen = this;
        MouseTweaks uh2 = (MouseTweaks)GrimBridge.H(MouseTweaks.class);
        if (uh2 != null && uh2.L()) {
            uh2.D((km)new zL(abstractContainerScreen), mouseButtonEvent.x(), mouseButtonEvent.y(), mouseButtonEvent.button());
        }
        if ((po2 = GrimBridge.U()) != null && Minecraft.getInstance().options.keyPickItem.matchesMouse(mouseButtonEvent) && po2.g().x((km)new zL(abstractContainerScreen), mouseButtonEvent.x(), mouseButtonEvent.y())) {
            event.setReturnValue((Object)true);
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        if (super.mouseClicked(mouseButtonEvent, bl)) {
            return true;
        }
        boolean bl2 = this.minecraft.options.keyPickItem.matchesMouse(mouseButtonEvent) && this.minecraft.player.hasInfiniteMaterials();
        Slot slot = this.getHoveredSlot(mouseButtonEvent.x(), mouseButtonEvent.y());
        this.doubleclick = this.lastClickSlot == slot && bl;
        this.skipNextRelease = false;
        if (mouseButtonEvent.button() == 0 || mouseButtonEvent.button() == 1 || bl2) {
            int n = this.leftPos;
            int n2 = this.topPos;
            boolean bl3 = this.hasClickedOutside(mouseButtonEvent.x(), mouseButtonEvent.y(), n, n2);
            int n3 = -1;
            if (slot != null) {
                n3 = slot.index;
            }
            if (bl3) {
                n3 = -999;
            }
            if (n3 != -1 && !this.isQuickCrafting) {
                if (this.menu.getCarried().isEmpty()) {
                    if (bl2) {
                        this.slotClicked(slot, n3, mouseButtonEvent.button(), ContainerInput.CLONE);
                    } else {
                        boolean bl4 = n3 != -999 && mouseButtonEvent.hasShiftDown();
                        ContainerInput containerInput = ContainerInput.PICKUP;
                        if (bl4) {
                            this.lastQuickMoved = slot != null && slot.hasItem() ? slot.getItem().copy() : ItemStack.EMPTY;
                            containerInput = ContainerInput.QUICK_MOVE;
                        } else if (n3 == -999) {
                            containerInput = ContainerInput.THROW;
                        }
                        this.slotClicked(slot, n3, mouseButtonEvent.button(), containerInput);
                    }
                    this.skipNextRelease = true;
                } else {
                    this.isQuickCrafting = true;
                    this.quickCraftingButton = mouseButtonEvent.button();
                    this.quickCraftSlots.clear();
                    if (mouseButtonEvent.button() == 0) {
                        this.quickCraftingType = 0;
                    } else if (mouseButtonEvent.button() == 1) {
                        this.quickCraftingType = 1;
                    } else if (bl2) {
                        this.quickCraftingType = 2;
                    }
                }
            }
        } else {
            this.checkHotbarMouseClicked(mouseButtonEvent);
        }
        this.lastClickSlot = slot;
        return true;
    }

    
    public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
        CancellableEvent event = new CancellableEvent(false);
        MouseTweaks uh2 = (MouseTweaks)GrimBridge.H(MouseTweaks.class);
        if (uh2 != null && uh2.L()) {
            AbstractContainerScreen abstractContainerScreen = this;
            uh2.l((km)new zL(abstractContainerScreen), mouseButtonEvent.x(), mouseButtonEvent.y(), mouseButtonEvent.button());
        }
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("mouseReleased", true);
        this.onCallSuperMouseReleased2(mouseButtonEvent, callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return callbackInfoReturnable.getReturnValueZ();
        }
        Slot slot = this.getHoveredSlot(mouseButtonEvent.x(), mouseButtonEvent.y());
        int n = this.leftPos;
        int n2 = this.topPos;
        boolean bl = this.hasClickedOutside(mouseButtonEvent.x(), mouseButtonEvent.y(), n, n2);
        int n3 = -1;
        if (slot != null) {
            n3 = slot.index;
        }
        if (bl) {
            n3 = -999;
        }
        if (this.doubleclick && slot != null && mouseButtonEvent.button() == 0 && this.menu.canTakeItemForPickAll(ItemStack.EMPTY, slot)) {
            if (mouseButtonEvent.hasShiftDown()) {
                if (!this.lastQuickMoved.isEmpty()) {
                    for (Slot slot2 : ((AbstractContainerMenu)this.menu).slots) {
                        if (slot2 == null || !slot2.mayPickup((Player)this.minecraft.player) || !slot2.hasItem() || slot2.container != slot.container || !AbstractContainerMenu.canItemQuickReplace((Slot)slot2, (ItemStack)this.lastQuickMoved, (boolean)true)) continue;
                        this.slotClicked(slot2, slot2.index, mouseButtonEvent.button(), ContainerInput.QUICK_MOVE);
                    }
                }
            } else {
                this.slotClicked(slot, n3, mouseButtonEvent.button(), ContainerInput.PICKUP_ALL);
            }
            this.doubleclick = false;
        } else {
            if (this.isQuickCrafting && this.quickCraftingButton != mouseButtonEvent.button()) {
                this.isQuickCrafting = false;
                this.quickCraftSlots.clear();
                this.skipNextRelease = true;
                return true;
            }
            if (this.skipNextRelease) {
                this.skipNextRelease = false;
                return true;
            }
            if (this.isQuickCrafting && !this.quickCraftSlots.isEmpty()) {
                this.quickCraftToSlots();
            } else if (!this.menu.getCarried().isEmpty()) {
                if (this.minecraft.options.keyPickItem.matchesMouse(mouseButtonEvent)) {
                    this.slotClicked(slot, n3, mouseButtonEvent.button(), ContainerInput.CLONE);
                } else {
                    boolean bl2;
                    boolean bl3 = bl2 = n3 != -999 && mouseButtonEvent.hasShiftDown();
                    if (bl2) {
                        this.lastQuickMoved = slot != null && slot.hasItem() ? slot.getItem().copy() : ItemStack.EMPTY;
                    }
                    this.slotClicked(slot, n3, mouseButtonEvent.button(), bl2 ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP);
                }
            }
        }
        this.isQuickCrafting = false;
        return super.mouseReleased(mouseButtonEvent);
    }

    
    public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double d, double d2) {
        CancellableEvent event = new CancellableEvent(false);
        MouseTweaks uh2 = (MouseTweaks)GrimBridge.H(MouseTweaks.class);
        if (uh2 != null && uh2.L()) {
            AbstractContainerScreen abstractContainerScreen = this;
            uh2.I((km)new zL(abstractContainerScreen), mouseButtonEvent.x(), mouseButtonEvent.y(), mouseButtonEvent.button());
        }
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("mouseDragged", true);
        this.onCallSuperMouseReleased2(mouseButtonEvent, d, d2, callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return callbackInfoReturnable.getReturnValueZ();
        }
        Slot slot = this.getHoveredSlot(mouseButtonEvent.x(), mouseButtonEvent.y());
        ItemStack itemStack = this.menu.getCarried();
        if (slot != null && this.shouldAddSlotToQuickCraft(slot, itemStack) && this.quickCraftSlots.add(slot)) {
            this.recalculateQuickCraftRemaining();
            return true;
        }
        if (slot == null && this.menu.getCarried().isEmpty()) {
            return super.mouseDragged(mouseButtonEvent, d, d2);
        }
        return true;
    }

    
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        CancellableEvent event = new CancellableEvent(true);
        MouseTweaks uh2 = (MouseTweaks)GrimBridge.H(MouseTweaks.class);
        AbstractContainerScreen abstractContainerScreen = this;
        if (uh2 != null && uh2.L() && uh2.p((km)new zL(abstractContainerScreen), d, d2, d4)) {
            event.setReturnValue((Object)true);
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        if (this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
            for (ItemSlotMouseAction itemSlotMouseAction : this.itemSlotMouseActions) {
                if (!itemSlotMouseAction.matches(this.hoveredSlot) || !itemSlotMouseAction.onMouseScrolled(d3, d4, this.hoveredSlot.index, this.hoveredSlot.getItem())) continue;
                return true;
            }
        }
        return false;
    }

}
